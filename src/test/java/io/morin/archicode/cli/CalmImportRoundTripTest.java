package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.export.CalmExportService;
import io.morin.archicode.export.CalmMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * {@code import calm} then {@code export calm} through the command line, with the imported file deleted in between: the
 * architecture exported says the same thing as the one imported. Two documents say the same thing when, read as JSON, they are
 * equal once the order of their {@code nodes} and {@code relationships} is left aside, and their {@code $schema}, which is the
 * one the export writes. The official tool of CALM judges as in {@link CalmExportTest}.
 */
@QuarkusTest
class CalmImportRoundTripTest {

    /** Keeps decimals as they are written, so that a number that lost a digit is seen. */
    private static final ObjectMapper JSON = JsonMapper.builder()
        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .disable(JsonNodeFeature.STRIP_TRAILING_BIGDECIMAL_ZEROES)
        .build();

    /** The file the export of an imported workspace keeps beside what it wrote. */
    private static final String RECORD = ".archicode-calm.json";

    /** Two systems, the first of which gets the id of the workspace. */
    private static final String SHOP = """
    {
      "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
      "nodes": [
        { "unique-id": "shop", "node-type": "system", "name": "Shop", "description": "Sells" },
        { "unique-id": "bank", "node-type": "system", "name": "Bank", "description": "Pays" }
      ],
      "relationships": []
    }
    """;

    /** A schema that the official tool carries, and that asks nothing of the configuration of a control. */
    private static final String REQUIREMENT = "https://calm.finos.org/release/1.4/meta/core.json";

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @Inject
    CalmExportService calmExportService;

    @TempDir
    Path dir;

    @Test
    void shouldGiveBackAnArchitectureThatSaysTheSame() {
        val tool = new CalmExportTest.CalmTool();
        val start = everyField();
        val roundTrip = roundTrip("valid", start);
        tool.accept(write("valid.architecture.json", start));
        assertSaysTheSame(start, roundTrip.text());
        tool.accept(roundTrip.file());

        // the official tool stops on any `options` relationship, so it is judged by what it says of the start
        val decided = withOptions(start);
        val other = roundTrip("decided", decided);
        assertSaysTheSame(decided, other.text());
        val atStart = failure(write("decided.architecture.json", decided));
        assertFalse(atStart.isEmpty(), "the tool accepts `options` now: judge the export with `accept`");
        assertEquals(atStart, failure(other.file()));

        // a start with `options` that the tool accepts names no schema of CALM: none, or a pattern of its own
        val pattern = write(
            "own.pattern.json",
            "{\"$schema\": \"" +
                CalmMapper.SCHEMA +
                "\", \"type\": \"object\", \"properties\": {\"nodes\": {}, \"relationships\": {}}}"
        );
        for (val schema : Arrays.asList(null, pattern.toString().replace('\\', '/'))) {
            val name = schema == null ? "no-schema" : "own-schema";
            val accepted = withSchema(decided, schema);
            tool.accept(write(name + ".architecture.json", accepted));
            val back = roundTrip(name, accepted);
            assertEquals(json(accepted).get("$schema"), json(back.text()).get("$schema"));
            assertEquals(said(accepted), said(back.text()));
            assertFalse(back.told().contains("$schema"), back.told());
            assertEquals("", back.warnings());
            tool.accept(back.file());
        }
    }

    @Test
    void shouldExportAnUnchangedImportWithNoWarning() {
        assertEquals("", roundTrip("unchanged", withOptions(everyField())).warnings());
    }

    @Test
    void shouldGiveBackWhatTheModelCannotHold() {
        val start = """
        {
          "nodes": [
            { "unique-id": "shop", "node-type": "system", "name": "Shop", "description": "Shop" },
            { "unique-id": "other", "node-type": "system", "name": "Other", "description": "Other" },
            { "unique-id": "part", "node-type": "service", "name": "Part", "description": "Part" },
            { "unique-id": "vm", "node-type": "system", "name": "VM", "description": "VM" },
            { "unique-id": "app", "node-type": "service", "name": "App", "description": "App" },
            { "unique-id": "bot", "node-type": "actor", "name": "Bot", "description": "Bot" }
          ],
          "relationships": [
            { "unique-id": "one", "relationship-type": { "composed-of": { "container": "shop", "nodes": ["part"] } } },
            { "unique-id": "second-holder", "relationship-type": { "composed-of": { "container": "other", "nodes": ["part"] } } },
            { "unique-id": "cycle", "relationship-type": { "composed-of": { "container": "part", "nodes": ["shop"] } } },
            { "unique-id": "itself", "relationship-type": { "composed-of": { "container": "other", "nodes": ["other"] } } },
            { "unique-id": "on", "relationship-type": { "deployed-in": { "container": "vm", "nodes": ["app", "nobody"] } } },
            { "unique-id": "again", "relationship-type": { "deployed-in": { "container": "vm", "nodes": ["app"] } } },
            { "unique-id": "on-actor", "relationship-type": { "deployed-in": { "container": "bot", "nodes": ["part"] } } },
            {
              "unique-id": "between-layers",
              "relationship-type": { "connects": { "source": { "node": "part" }, "destination": { "node": "vm" } } }
            },
            { "unique-id": "ask", "relationship-type": { "interacts": { "actor": "bot", "nodes": ["shop", "vm"] } } },
            {
              "unique-id": "from-nobody",
              "relationship-type": { "connects": { "source": { "node": "nobody" }, "destination": { "node": "vm" } } }
            },
            { "unique-id": "no-type" },
            {
              "unique-id": "two-types",
              "relationship-type": {
                "composed-of": { "container": "shop", "nodes": ["bot"] },
                "deployed-in": { "container": "shop", "nodes": ["bot"] }
              }
            }
          ]
        }
        """;
        assertSaysTheSame(start, roundTrip("unheld", start).text());
    }

    @Test
    void shouldGiveBackEveryValueAsItWasWritten() {
        // a key that CALM does not name and an odd value for each key that it does, at every depth
        val values = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "title": "",
          "extra": { "deep": [{ "er": null, "list": [], "map": {}, "text": "" }] },
          "metadata": [{ "codes": "50%, %2C, %25 and a=b" }, {}],
          "nodes": [
            {
              "unique-id": "a", "node-type": "My Type, v2", "name": "true", "description": "123",
              "a key, = % é": 1, "big": 9007199254740993, "ratio": 1.50, "huge": 123456789012345678901234567890,
              "absent": false, "moment.baseline": "no moment", "workspace": "w", "unheld": [], "composed-of": 1
            },
            { "unique-id": "b" },
            { "unique-id": "c", "node-type": "", "name": "", "description": "" },
            { "unique-id": "d", "node-type": null, "name": null, "description": null },
            { "unique-id": "e", "node-type": 7, "name": ["x"], "description": {} },
            { "unique-id": "f", "node-type": "actor", "name": "null", "description": "~", "metadata": {} },
            { "unique-id": "g", "node-type": "system", "name": " spaced ", "description": "two\\nlines: # {x}" },
            { "unique-id": "", "node-type": "service", "name": "- dash", "description": "\\u2028 \\" \\\\" }
          ],
          "relationships": [
            { "unique-id": "parts", "relationship-type": { "composed-of": { "container": "f", "nodes": ["g"] } } },
            {
              "unique-id": "first",
              "description": "same",
              "relationship-type": { "connects": { "source": { "node": "a" }, "destination": { "node": "b" } } }
            },
            {
              "unique-id": "second",
              "description": "same",
              "relationship-type": { "connects": { "source": { "node": "a" }, "destination": { "node": "b" } } }
            },
            {
              "unique-id": "odd",
              "description": "",
              "name": "a name",
              "node-type": 1,
              "metadata": [],
              "relationship-type": {
                "kind": "sync",
                "connects": {
                  "via": "x",
                  "source": { "node": "a", "interfaces": [] },
                  "destination": { "node": "c", "weight": 1.0 }
                }
              }
            },
            {
              "unique-id": "number",
              "description": 7,
              "relationship-type": { "connects": { "source": { "node": "c" }, "destination": { "node": "d" } } }
            },
            {
              "unique-id": "true",
              "description": "true",
              "relationship-type": { "interacts": { "actor": "a", "nodes": ["e", "c", "d"], "how": null } }
            }
          ]
        }
        """;
        assertSaysTheSame(values, roundTrip("values", values).text());

        // lists keep their order and their grouping: members out of the order of the alphabet, several lists for one holder
        val lists = """
        {
          "nodes": [
            { "unique-id": "sys", "node-type": "system", "name": "Sys", "description": "Sys" },
            { "unique-id": "z", "node-type": "service", "name": "Z", "description": "Z" },
            { "unique-id": "m", "node-type": "service", "name": "M", "description": "M" },
            { "unique-id": "B", "node-type": "service", "name": "B", "description": "B" },
            { "unique-id": "a", "node-type": "service", "name": "A", "description": "A" },
            { "unique-id": "vm", "node-type": "system", "name": "VM", "description": "VM" },
            { "unique-id": "y", "node-type": "service", "name": "Y", "description": "Y" },
            { "unique-id": "x", "node-type": "service", "name": "X", "description": "X" },
            { "unique-id": "user", "node-type": "actor", "name": "User", "description": "User" }
          ],
          "relationships": [
            { "unique-id": "late", "relationship-type": { "composed-of": { "container": "sys", "nodes": ["z", "a"] } } },
            { "unique-id": "early", "relationship-type": { "composed-of": { "container": "sys", "nodes": ["m", "z", "B"] } } },
            { "unique-id": "run", "relationship-type": { "deployed-in": { "container": "vm", "nodes": ["y", "x"] } } },
            { "unique-id": "use", "relationship-type": { "interacts": { "actor": "user", "nodes": ["z", "sys", "a"] } } }
          ]
        }
        """;
        assertSaysTheSame(lists, roundTrip("lists", lists).text());

        // a list of relationships that is not there is not added, and an empty one stays
        val alone =
            "{\"nodes\": [{\"unique-id\": \"a\", \"node-type\": \"system\", \"name\": \"A\", \"description\": \"A\"}]}";
        assertSaysTheSame(alone, roundTrip("alone", alone).text());
        val none = alone.replace("]}", "], \"relationships\": []}");
        assertSaysTheSame(none, roundTrip("none", none).text());

        // what an export wrote from a workspace written by hand: its identifiers and its metadata are now the start
        write(
            "hand/.archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  type: service
                  tags:
                    owner: a team
                  elements:
                    - kind: container
                      id: web
                      qualifiers: [public]
                      relationships:
                        - destination: shop.api
                          label: calls
                          tags:
                            port: "443"
                    - kind: container
                      id: api
            technology:
              elements:
                - kind: environment
                  id: prod
                  elements:
                    - kind: node
                      id: host
                      applications: [shop.api]
            """
        );
        run(
            "-w",
            dir.resolve("hand/.archicode.yaml").toString(),
            "export",
            "calm",
            "-o",
            dir.resolve("by-hand").toString()
        );
        val exported = read(dir.resolve("by-hand/architecture.json"));
        assertTrue(exported.contains("\"application:shop\"") && exported.contains("\"kind\" : \"system\""), exported);
        assertSaysTheSame(exported, roundTrip("exported", exported).text());
    }

    @Test
    void shouldAddNoErrorToADocumentTheOfficialToolRefuses() {
        val start = """
        {
          "nodes": [
            { "unique-id": "a", "node-type": "system", "name": "A", "description": "" },
            { "unique-id": "b", "node-type": "system", "name": "B", "description": "B" }
          ],
          "relationships": [
            {
              "unique-id": "a-b",
              "relationship-type": { "connects": { "source": { "node": "a" }, "destination": { "node": "b" } } },
              "controls": {
                "tls": {
                  "description": "TLS",
                  "requirements": [{ "requirement-url": "https://example.com/tls.json", "config": {} }]
                }
              }
            }
          ]
        }
        """;
        val roundTrip = roundTrip("refused", start);
        assertSaysTheSame(start, roundTrip.text());

        val atStart = errors(write("refused.architecture.json", start));
        assertTrue(atStart.stream().anyMatch(error -> error.contains("example.com")), atStart.toString());
        val atEnd = errors(roundTrip.file());
        assertTrue(atStart.containsAll(atEnd), atStart + " -> " + atEnd);
    }

    @Test
    void shouldReadCalmTagsWrittenByHand() {
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  name: Shop of the model
                  tags:
                    calm.unique-id: '"the-shop"'
                    calm.name: '"Shop of the tag"'
                    calm.description: '"kept"'
                    calm.metadata: '{"owner":"a"%2C"tags":{"old":"1"}}'
                    calm.moment.next: not read
                    team: web
                  relationships:
                    - destination: pay
                      label: label of the model
                      tags:
                        calm.description: '"label of the tag"'
                        calm.metadata: '[{"owner":"b"}]'
                        calm.unheld: not read on a relationship
                - kind: system
                  id: pay
            """
        );
        val workspace = dir.resolve(".archicode.yaml").toString();
        val result = run("-w", workspace, "export", "calm", "-o", dir.resolve("out").toString());
        val architecture = json(read(dir.resolve("out/architecture.json")));

        val shop = architecture.get("nodes").get(1);
        assertEquals("the-shop", shop.get("unique-id").asText());
        // what the model holds wins over the tags
        assertEquals("Shop of the model", shop.get("name").asText());
        assertEquals("kept", shop.get("description").asText());
        // what was added since is merged with what was kept
        assertEquals(
            json("{\"owner\":\"a\",\"tags\":{\"old\":\"1\",\"calm.moment.next\":\"not read\",\"team\":\"web\"}}"),
            shop.get("metadata")
        );
        val link = architecture.get("relationships").get(0);
        assertEquals("label of the model", link.get("description").asText());
        assertEquals("the-shop", link.at("/relationship-type/connects/source/node").asText());
        assertEquals(
            json("[{\"owner\":\"b\"},{\"tags\":{\"calm.unheld\":\"not read on a relationship\"}}]"),
            link.get("metadata")
        );
        assertTrue(result.err().contains("warning: `tags` kept only as metadata in CALM: 2\n"), result.err());

        // a value that cannot be read back, or that has not the shape an export can put back
        List.of(
            "calm.unique-id: '1'",
            "calm.absent: '{}'",
            "calm.composed-of: '[{\"unique-id\":\"x\"}]'",
            "calm.deployed-in: '{}'",
            "calm.unheld: '[1]'",
            "calm.moment.baseline: '{\"document\":{\"nodes\":[]}}'",
            "calm.moment.baseline: '{\"members\":{\"x\":1}}'",
            "calm.workspace: '7'",
            "calm.protocol: '50%'",
            "calm.protocol: '1 2'",
            "calm.protocol: ''",
            "calm.protocol: null",
            "calm.a%zz: '1'"
        ).forEach(tag -> assertRefused(tag, "application `shop`", "tags:\n        " + tag));
        val onLink =
            "relationships:\n        - destination: shop\n          tags:\n            calm.relationship-type: '";
        assertRefused(
            "calm.relationship-type: {\"connects\":1}",
            "the relationship from application `shop` to application `shop`",
            onLink + "{\"connects\":1}'"
        );

        // two declarations of one reference that a kept tag alone tells apart: the one left out is told
        write(
            "twice/.archicode.yaml",
            "application:\n  elements:\n    - { kind: system, id: bank, tags: { calm.protocol: '\"a\"' } }\n"
        );
        write(
            "twice/manifests/bank.yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\" }\ncontent: { id: bank }\n"
        );
        val twice = run(
            "-w",
            dir.resolve("twice/.archicode.yaml").toString(),
            "export",
            "calm",
            "-o",
            dir.resolve("twice-out").toString()
        );
        assertTrue(
            twice.err().contains("warning: not every declaration of application `bank` is written in CALM\n"),
            twice.err()
        );
    }

    @Test
    void shouldNeverWriteOverTheDocumentsThatWereImported() {
        val byHand = write("hand/in/architecture.json", SHOP);
        assertNotWrittenOver(imported(byHand, "hand/workspace"), byHand.getParent(), "architecture.json");

        // identifiers as an export makes them: a workspace that no import wrote would take this file for one of its own
        val alike = write(
            "alike/in/architecture.json",
            SHOP.replace("\"shop\"", "\"application:shop\"").replace("\"bank\"", "\"application:bank\"")
        );
        assertNotWrittenOver(imported(alike, "alike/workspace"), alike.getParent(), "architecture.json");

        // what another imported workspace exported, its record beside it
        val first = imported(write("first/in/architecture.json", SHOP), "first/workspace");
        val shared = dir.resolve("shared");
        export(first, shared);
        assertTrue(Files.exists(shared.resolve(RECORD)), "the first export keeps its record");
        val second = imported(shared.resolve("architecture.json"), "second/workspace");
        assertNotWrittenOver(second, shared, "architecture.json");
    }

    @Test
    @SneakyThrows
    void shouldExportAgainIntoTheSameFolder() {
        val workspace = imported(write("in/architecture.json", SHOP), "workspace");
        val manifest = workspace.resolveSibling("manifests/application/shop.yaml");

        run("-w", workspace.toString(), "export", "calm");
        run("-w", workspace.toString(), "export", "calm");
        assertTrue(Files.exists(workspace.resolveSibling("views-calm").resolve(RECORD)), "in the default folder too");

        val out = dir.resolve("out");
        export(workspace, out);
        val record = out.resolve(RECORD);
        val withAnother = (ObjectNode) json(read(record));
        ((ObjectNode) withAnother.get("files")).putObject("other.json").put("workspace", "w").put("sha256", "0");
        Files.writeString(record, withAnother.toString());

        // what changed in the workspace is written over the earlier file, and recorded
        Files.writeString(manifest, read(manifest).replace("Sells", "Trades"));
        export(workspace, out);
        export(workspace, out);
        val architecture = out.resolve("architecture.json");
        val exported = read(architecture);
        assertTrue(exported.contains("Trades"), exported);
        val written = json(read(record));
        val digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(architecture));
        assertEquals(HexFormat.of().formatHex(digest), written.at("/files/architecture.json/sha256").asText());
        assertFalse(written.at("/files/architecture.json/workspace").asText().isEmpty(), written.toString());
        assertEquals("w", written.at("/files/other.json/workspace").asText(), "the entry of another file stays");

        Files.writeString(architecture, exported.replace("Trades", "Keeps"));
        assertNotWrittenOver(workspace, out, "architecture.json");
        Files.writeString(architecture, exported);
        Files.delete(record);
        assertNotWrittenOver(workspace, out, "architecture.json");

        // a file of that name that is no record is refused as any other
        for (val text : List.of(
            "mine",
            "{}",
            "{\"files\": {}, \"mine\": 1}",
            "{\"files\": {\"a\": {\"workspace\": \"w\"}}}"
        )) {
            write("other/" + RECORD, text);
            assertNotWrittenOver(workspace, dir.resolve("other"), RECORD);
        }

        // the served editor refuses by this what would be written outside its folder
        val asked = new ArrayList<String>();
        calmExportService.export(workspace, dir.resolve("asked"), file -> asked.add(file.getFileName().toString()));
        assertEquals(List.of("architecture.json", RECORD), asked);
    }

    @Test
    @SneakyThrows
    void shouldRefuseToExportAgainWithoutOneWorkspaceId() {
        val workspace = imported(write("in/architecture.json", SHOP), "workspace");
        val shop = workspace.resolveSibling("manifests/application/shop.yaml");
        val bank = workspace.resolveSibling("manifests/application/bank.yaml");
        val tagged = read(shop);
        val out = dir.resolve("out");
        export(workspace, out);

        // the tag is lost: a file that is gone is written again, and the record no longer claims it
        val untagged = tagged
            .lines()
            .filter(line -> !line.contains("calm.workspace"))
            .collect(Collectors.joining("\n", "", "\n"));
        assertFalse(untagged.equals(tagged), tagged);
        Files.writeString(shop, untagged);
        Files.delete(out.resolve("architecture.json"));
        export(workspace, out);
        assertEquals(json("{\"files\": {}}"), json(read(out.resolve(RECORD))));
        assertNotWrittenOver(workspace, out, "architecture.json");

        export(workspace, dir.resolve("new"));
        assertNotWrittenOver(workspace, dir.resolve("new"), "architecture.json");

        // two ids are not one
        Files.writeString(shop, tagged);
        val twice = read(bank).replaceFirst(
            "(?m)^( *)(calm\\.unique-id: .*)$",
            "$1$2\n$1calm.workspace: '\"another\"'"
        );
        assertTrue(twice.contains("another"), twice);
        Files.writeString(bank, twice);
        export(workspace, dir.resolve("two"));
        assertNotWrittenOver(workspace, dir.resolve("two"), "architecture.json");
    }

    /** The workspace file that the import of a document writes in a folder. */
    private Path imported(Path document, String folder) {
        val workspace = dir.resolve(folder);
        run("import", "calm", document.toString(), "--output", workspace.toString());
        return workspace.resolve(".archicode.yaml");
    }

    private void export(Path workspace, Path folder) {
        run("-w", workspace.toString(), "export", "calm", "-o", folder.toString());
    }

    /** An export into a folder is refused for one of its files, and everything there stays as it was. */
    private void assertNotWrittenOver(Path workspace, Path folder, String file) {
        val before = files(folder);
        val result = CliHarness.run(
            factory,
            errorOutput,
            "-w",
            workspace.toString(),
            "export",
            "calm",
            "-o",
            folder.toString()
        );
        assertEquals(1, result.exit(), result.err());
        assertEquals(
            "error: `" +
                folder.resolve(file).toString().replace('\\', '/') +
                "` is not a file of an earlier export, and would be written over: move it, or write in another folder\n",
            result.err()
        );
        assertEquals(before, files(folder), "nothing is written");
    }

    /** What a folder holds, hidden files included. */
    @SneakyThrows
    private static Map<String, String> files(Path folder) {
        try (val paths = Files.list(folder)) {
            return paths.collect(
                Collectors.toMap(path -> path.getFileName().toString(), CalmImportRoundTripTest::read)
            );
        }
    }

    /** The export of a system that has these lines is refused, and names the element and the tag. */
    private void assertRefused(String tag, String holder, String lines) {
        val workspace = write(
            "broken/.archicode.yaml",
            "application:\n  elements:\n    - kind: system\n      id: shop\n      " + lines + "\n"
        );
        val out = dir.resolve("broken-out");
        val result = CliHarness.run(
            factory,
            errorOutput,
            "-w",
            workspace.toString(),
            "export",
            "calm",
            "-o",
            out.toString()
        );
        assertEquals(1, result.exit(), tag + " " + result.err());
        val name = tag.substring(0, tag.indexOf(':'));
        assertTrue(result.err().startsWith("error: the tag `" + name + "` of " + holder + " "), result.err());
        assertEquals(1, result.err().strip().lines().count(), result.err());
        assertFalse(Files.exists(out), tag);
    }

    /** A valid architecture with everything the model has no place for. */
    private String everyField() {
        // the official tool reads the detailed architecture of a node: a file, named with its whole path
        val detail = write(
            "detail.architecture.json",
            "{\"$schema\": \"" + CalmMapper.SCHEMA + "\", \"nodes\": [], \"relationships\": []}"
        );
        return """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "metadata": [{ "owner": "team/a" }],
          "controls": {
            "security": {
              "description": "Encrypted",
              "requirements": [{ "requirement-url": "REQUIREMENT", "config": { "min": "1.3", "ratio": 1.50 } }]
            }
          },
          "flows": [
            {
              "unique-id": "order",
              "name": "Order",
              "description": "A customer orders",
              "transitions": [{ "relationship-unique-id": "web/api", "sequence-number": 1, "description": "sends" }]
            }
          ],
          "adrs": ["docs/adr/0001.md"],
          "nodes": [
            { "unique-id": "customer", "node-type": "actor", "name": "Customer", "description": "Buys" },
            {
              "unique-id": "shop",
              "node-type": "system",
              "name": "Shop",
              "description": "Sells",
              "details": { "detailed-architecture": "DETAIL" },
              "controls": {
                "audit": {
                  "description": "Audited",
                  "requirements": [{ "requirement-url": "REQUIREMENT", "config": {} }]
                }
              }
            },
            {
              "unique-id": "api.v1",
              "node-type": "service",
              "name": "API",
              "description": "Serves",
              "interfaces": [{ "unique-id": "https", "host": "api.local", "port": 443 }],
              "metadata": { "tier": 1 }
            },
            { "unique-id": "team/db", "node-type": "database", "name": "DB", "description": "Stores" },
            { "unique-id": "web", "node-type": "webclient", "name": "Web", "description": "Shows" },
            { "unique-id": "prod", "node-type": "network", "name": "Production", "description": "Runs" },
            { "unique-id": "host", "node-type": "system", "name": "Host", "description": "Machine" }
          ],
          "relationships": [
            {
              "unique-id": "uses",
              "description": "uses",
              "relationship-type": { "interacts": { "actor": "customer", "nodes": ["web", "shop"] } },
              "metadata": { "often": true }
            },
            {
              "unique-id": "shop-parts",
              "description": "made of",
              "relationship-type": { "composed-of": { "container": "shop", "nodes": ["web", "api.v1", "team/db"] } }
            },
            {
              "unique-id": "web/api",
              "description": "calls",
              "protocol": "HTTPS",
              "relationship-type": {
                "connects": { "source": { "node": "web" }, "destination": { "node": "api.v1", "interfaces": ["https"] } }
              },
              "controls": {
                "tls": { "description": "TLS", "requirements": [{ "requirement-url": "REQUIREMENT", "config": {} }] }
              },
              "metadata": [{ "a": "1, 2" }]
            },
            {
              "unique-id": "prod.parts",
              "relationship-type": { "composed-of": { "container": "prod", "nodes": ["host"] } }
            },
            {
              "unique-id": "on-host",
              "relationship-type": { "deployed-in": { "container": "host", "nodes": ["api.v1"] } }
            }
          ]
        }
        """
            .replace("REQUIREMENT", REQUIREMENT)
            .replace("DETAIL", detail.toString().replace('\\', '/'));
    }

    /** The document with an `options` relationship too. */
    @SneakyThrows
    private static String withOptions(String document) {
        val decided = (ObjectNode) json(document);
        ((ArrayNode) decided.get("relationships")).add(
            json(
                """
                {
                  "unique-id": "choose",
                  "relationship-type": {
                    "options": [{ "description": "With the web", "nodes": ["web"], "relationships": ["web/api"] }]
                  }
                }
                """
            )
        );
        return JSON.writeValueAsString(decided);
    }

    /** The document naming a schema, or none. */
    @SneakyThrows
    private static String withSchema(String document, String schema) {
        val changed = (ObjectNode) json(document);
        if (schema == null) {
            changed.remove("$schema");
        } else {
            changed.put("$schema", schema);
        }
        return JSON.writeValueAsString(changed);
    }

    /** What the import of a document tells, and what the export of the workspace gives. */
    private record RoundTrip(Path file, String text, String told, String warnings) {}

    /** Imports a document, deletes it and exports the workspace. */
    @SneakyThrows
    private RoundTrip roundTrip(String name, String document) {
        val input = write(name + "/in/architecture.json", document);
        val workspace = dir.resolve(name).resolve("workspace");
        val told = run("import", "calm", input.toString(), "--output", workspace.toString()).err();
        Files.delete(input);
        val out = dir.resolve(name).resolve("out");
        val result = run("-w", workspace.resolve(".archicode.yaml").toString(), "export", "calm", "-o", out.toString());
        val file = out.resolve("architecture.json");
        return new RoundTrip(file, read(file), told, result.err());
    }

    private static void assertSaysTheSame(String start, String end) {
        assertEquals(CalmMapper.SCHEMA, json(end).path("$schema").asText());
        assertEquals(said(start), said(end));
    }

    private static JsonNode said(String text) {
        val document = (ObjectNode) json(text);
        document.remove("$schema");
        for (val list : List.of("nodes", "relationships")) {
            if (document.has(list)) {
                val sorted = StreamSupport.stream(document.get(list).spliterator(), false)
                    .sorted(Comparator.comparing(entry -> entry.path("unique-id").asText()))
                    .toList();
                document.putArray(list).addAll(sorted);
            }
        }
        return document;
    }

    @SneakyThrows
    private static JsonNode json(String text) {
        return JSON.readTree(text);
    }

    /** What the official tool says when it stops on a document; nothing when it accepts it. */
    private static List<String> failure(Path document) {
        return report(document)
            .lines()
            .filter(line -> line.contains("An error occurred while validating"))
            .toList();
    }

    /** Each error the official tool reports on a document: the first line of its message and the place it gives. */
    private static List<String> errors(Path document) {
        val errors = new ArrayList<String>();
        String message = null;
        for (val line : report(document).lines().map(String::strip).toList()) {
            if (line.startsWith("ERROR ")) {
                message = line;
            } else if (message != null && line.startsWith("path: ")) {
                errors.add(message + " " + line);
                message = null;
            }
        }
        return errors;
    }

    private static String report(Path document) {
        val tool = new CalmExportTest.CalmTool();
        return assertThrows(AssertionError.class, () -> tool.accept(document)).getMessage();
    }

    private CliHarness.Result run(String... arguments) {
        val result = CliHarness.run(factory, errorOutput, arguments);
        assertEquals(0, result.exit(), result.err());
        return result;
    }

    @SneakyThrows
    private static String read(Path file) {
        return Files.readString(file);
    }

    @SneakyThrows
    private Path write(String name, String content) {
        val file = dir.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, content);
    }
}
