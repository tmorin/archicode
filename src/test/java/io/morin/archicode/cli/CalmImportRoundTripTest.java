package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import io.morin.archicode.export.CalmExportService;
import io.morin.archicode.export.CalmMapper;
import io.morin.archicode.importer.ImportFiles;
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
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
              "absent": false, "moment.baseline": "no moment", "workspace": "w", "unheld": [], "composed-of": 1,
              "imported": 1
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
            "calm.imported: '[]'",
            "calm.imported: '{\"document\":{}}'",
            "calm.imported: '{\"tagged\":[1]}'",
            "calm.imported: '{\"absent\":1}'",
            "calm.imported: '{\"dangling\":[1]}'",
            "calm.imported: '{\"tagged\":[\"x\"'",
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

        // an entry of `replaces` that names the element itself is not written, and no declaration is lost for it: not one
        // passed over either, which `pay` and `shop` have, whichever of their two declarations is read first
        val tags = "tags: { calm.unique-id: '\"%s\"' }";
        val replacing = "replaces: [%1$s], " + tags.replace("%s", "%1$s");
        val unnamed = "name: '', " + tags.replace("%s", "%1$s");
        write(
            "itself/.archicode.yaml",
            ("application:\n  elements:\n    - { kind: system, id: bank, " + replacing + " }\n").formatted("bank") +
                ("    - { kind: system, id: pay, " + replacing + " }\n").formatted("pay") +
                ("    - { kind: system, id: shop, " + unnamed + " }\n").formatted("shop") +
                // no list: its one entry
                "    - { kind: system, id: till, replaces: till, " +
                tags.formatted("till") +
                " }\n"
        );
        for (val manifest : Map.of("bank", replacing, "pay", unnamed, "shop", replacing).entrySet()) {
            write(
                "itself/manifests/" + manifest.getKey() + ".yaml",
                ("header: { kind: \"archicode.morin.io/system\", version: \"1\" }\ncontent: { id: %1$s, " +
                    manifest.getValue() +
                    " }\n").formatted(manifest.getKey())
            );
        }
        val own = run(
            "-w",
            dir.resolve("itself/.archicode.yaml").toString(),
            "export",
            "calm",
            "-o",
            dir.resolve("itself-out").toString()
        );
        assertFalse(read(dir.resolve("itself-out/architecture.json")).contains("replaces"));
        assertFalse(own.err().contains("replaces") || own.err().contains("not every declaration"), own.err());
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

        // a timeline and its architectures, named as an export of the workspace names its files
        val timeline = write(
            "timeline/in/timeline.json",
            """
            { "moments": [
              { "unique-id": "one", "details": { "detailed-architecture": "baseline.architecture.json" } },
              { "unique-id": "two", "details": { "detailed-architecture": "two.architecture.json" } }
            ] }
            """
        );
        write("timeline/in/baseline.architecture.json", SHOP);
        write("timeline/in/two.architecture.json", SHOP);
        assertNotWrittenOver(
            imported(timeline, "timeline/workspace"),
            timeline.getParent(),
            "baseline.architecture.json",
            "two.architecture.json",
            "timeline.json"
        );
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
    void shouldShowAnEditOfTheWorkspaceInTheNextExport() {
        val earlier = roundTrip("edited", everyField());
        val workspace = dir.resolve("edited/workspace/.archicode.yaml");
        val manifest = workspace.resolveSibling("manifests/application/shop.yaml");

        // a description changed, and a relationship added at the end of the content of a manifest that had none
        Files.writeString(
            manifest,
            read(manifest).replace("\"Sells\"", "\"Trades\"") +
                "  relationships:\n    - destination: \"customer\"\n      label: \"bills\"\n"
        );
        export(workspace, earlier.file().getParent());
        new CalmExportTest.CalmTool().accept(earlier.file());

        val written = read(earlier.file());
        val added = StreamSupport.stream(json(written).get("relationships").spliterator(), false)
            .filter(relationship -> "bills".equals(relationship.path("description").asText()))
            .findFirst()
            .orElseThrow();
        val expected = (ObjectNode) json(earlier.text());
        for (val node : expected.get("nodes")) {
            if ("shop".equals(node.get("unique-id").asText())) {
                ((ObjectNode) node).put("description", "Trades");
            }
        }
        val link = (ObjectNode) json(
            """
            {
              "description": "bills",
              "relationship-type": { "connects": { "source": { "node": "shop" }, "destination": { "node": "customer" } } }
            }
            """
        );
        ((ArrayNode) expected.get("relationships")).add(link.set("unique-id", added.get("unique-id")));
        assertEquals(json(earlier.text()).get("$schema"), json(written).get("$schema"));
        assertEquals(said(JSON.writeValueAsString(expected)), said(written));
    }

    @Test
    @SneakyThrows
    void shouldExportAgainAfterTheFirstNodeIsRemoved() {
        val tool = new CalmExportTest.CalmTool();
        // nothing names the first node; `members` is a key of the document that has the name of the record of their order
        val start = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "adrs": ["docs/adr/0001.md"],
          "flows": [
            {
              "unique-id": "order",
              "name": "Order",
              "description": "A customer orders",
              "transitions": [{ "relationship-unique-id": "web-to-db", "sequence-number": 1, "description": "reads" }]
            }
          ],
          "members": "of the team",
          "nodes": [
            { "unique-id": "spare", "node-type": "system", "name": "Spare", "description": "Not used" },
            { "unique-id": "user", "node-type": "actor", "name": "User", "description": "Buys" },
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" },
            { "unique-id": "suite", "node-type": "system", "name": "Suite", "description": "Tools" },
            { "unique-id": "a", "node-type": "service", "name": "A", "description": "A" },
            { "unique-id": "b", "node-type": "service", "name": "B", "description": "B" }
          ],
          "relationships": [
            { "unique-id": "uses", "relationship-type": { "interacts": { "actor": "user", "nodes": ["web", "db"] } } },
            { "unique-id": "first-parts", "relationship-type": { "composed-of": { "container": "suite", "nodes": ["b"] } } },
            { "unique-id": "second-parts", "relationship-type": { "composed-of": { "container": "suite", "nodes": ["a"] } } },
            {
              "unique-id": "web-to-db",
              "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "db" } } }
            }
          ]
        }
        """;
        val earlier = roundTrip("first", start);
        val result = exportWithout(earlier, "application/spare");

        val expected = (ObjectNode) json(earlier.text());
        expected.remove(List.of("adrs", "flows", "members"));
        without(expected.get("nodes"), "spare");
        // the order and grouping of the members went with the values of the whole document: they come out in the order of
        // their identifiers, and the first `composed-of` of a node takes them all
        ((ObjectNode) entry(expected, "uses").at("/relationship-type/interacts"))
            .putArray("nodes")
            .add("db")
            .add("web");
        ((ObjectNode) entry(expected, "first-parts").at("/relationship-type/composed-of"))
            .putArray("nodes")
            .add("a")
            .add("b");
        without(expected.get("relationships"), "second-parts");
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
        assertEquals(
            "warning: the relationship `second-parts` is left out of CALM: the record of the grouping is gone, and every " +
                "member of the node `suite` is written in another relationship\n" +
                "warning: the values of the whole document are gone with the element that held them: " +
                "`adrs`, `flows`, `members`, the order and grouping of the members\n",
            result.err()
        );
        tool.accept(earlier.file());

        // a list of relationships that the document did not have is not added once the first node is gone
        val bare = roundTrip(
            "bare",
            """
            {
              "nodes": [
                { "unique-id": "spare", "node-type": "system", "name": "Spare", "description": "Not used" },
                { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" }
              ]
            }
            """
        );
        assertEquals("", exportWithout(bare, "application/spare").err());
        assertFalse(json(read(bare.file())).has("relationships"), read(bare.file()));

        // an `options` architecture that the official tool accepts with no schema of CALM only: the export writes none, and
        // only a `$schema` that the start held is lost
        val decided = """
        {
          "nodes": [
            { "unique-id": "spare", "node-type": "system", "name": "Spare", "description": "Not used" },
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" }
          ],
          "relationships": [
            {
              "unique-id": "choose",
              "relationship-type": {
                "options": [{ "description": "With the web", "nodes": ["web"], "relationships": [] }]
              }
            }
          ]
        }
        """;
        for (val schema : Arrays.asList(null, "own.pattern.json")) {
            val other = roundTrip(schema == null ? "options" : "options-own", withSchema(decided, schema));
            val told = exportWithout(other, "application/spare");
            val lost =
                "warning: the values of the whole document are gone with the element that held them: `$schema`\n";
            assertEquals(schema == null ? "" : lost, told.err());
            assertFalse(json(read(other.file())).has("$schema"), read(other.file()));
            tool.accept(other.file());
        }
    }

    @Test
    @SneakyThrows
    void shouldWarnOfWhatItCannotPutBackAndOfNothingElse() {
        val tool = new CalmExportTest.CalmTool();
        val start = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "flows": [
            {
              "unique-id": "order",
              "name": "Order",
              "description": "A customer orders",
              "transitions": [
                { "relationship-unique-id": "web-to-api", "sequence-number": 1, "description": "sends" },
                { "relationship-unique-id": "api-to-db", "sequence-number": 2, "description": "writes" }
              ]
            }
          ],
          "nodes": [
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" },
            { "unique-id": "api", "node-type": "service", "name": "API", "description": "Serves" },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" }
          ],
          "relationships": [
            {
              "unique-id": "web-to-api",
              "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "api" } } }
            },
            {
              "unique-id": "api-to-db",
              "relationship-type": { "connects": { "source": { "node": "api" }, "destination": { "node": "db" } } }
            }
          ]
        }
        """;
        tool.accept(write("flow.architecture.json", start));
        val earlier = roundTrip("flow", start);
        assertEquals("", earlier.warnings());

        edit(earlier, "application/web", content -> content.remove("relationships"));
        assertEquals(
            "warning: the relationship `web-to-api` is left out of a transition of the flow `order`: " +
                "there is no such relationship\n",
            exportWithout(earlier).err()
        );
        val expected = (ObjectNode) json(earlier.text());
        without(expected.get("relationships"), "web-to-api");
        ((ArrayNode) expected.at("/flows/0/transitions")).remove(0);
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
        tool.accept(earlier.file());

        edit(earlier, "application/api", content -> content.remove("relationships"));
        assertEquals(
            "warning: the flow `order` is left out of CALM: no transition of it names a relationship that is left\n",
            exportWithout(earlier).err()
        );
        without(expected.get("relationships"), "api-to-db");
        expected.remove("flows");
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
        tool.accept(earlier.file());

        // a timeline with a fork, metadata and a moment dated before the one it follows: nothing to tell
        val timeline = write(
            "dated/in/timeline.json",
            """
            {
              "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
              "metadata": { "owner": "me" },
              "moments": [
                {
                  "unique-id": "before", "node-type": "moment", "name": "Before", "description": "Before",
                  "predecessor": "now", "valid-from": "2026-01-01", "metadata": { "a": 1 },
                  "details": { "detailed-architecture": "a.json" }
                },
                {
                  "unique-id": "now", "node-type": "moment", "name": "Now", "description": "Now",
                  "valid-from": "2027-01-01", "details": { "detailed-architecture": "a.json" }
                },
                {
                  "unique-id": "other", "node-type": "moment", "name": "Other", "description": "Other",
                  "predecessor": "now", "details": { "detailed-architecture": "a.json" }
                }
              ]
            }
            """
        );
        tool.accept(timeline);
        write("dated/in/a.json", SHOP);
        val workspace = imported(timeline, "dated/workspace");
        val out = dir.resolve("dated/out");
        assertExportsWithNoWarning(workspace.getParent(), out);
        tool.accept(out.resolve("timeline.json"));

        // the other commands still tell the dates that the export says nothing about
        val earlierHorizon = "is earlier than the horizon `2027-01-01` of the plateau it overrides, `baseline`";
        val read = run("query", "graph", "-w", workspace.toString(), "--plateau", "before");
        assertTrue(read.err().contains(earlierHorizon), read.err());

        // a date changed since the import is told
        val plateau = workspace.resolveSibling("manifests/plateaus/before.yaml");
        val manifest = read(plateau);
        Files.writeString(plateau, manifest.replace("2026-01-01", "2025-01-01"));
        assertNotEquals(manifest, read(plateau));
        val told = run("-w", workspace.toString(), "export", "calm", "-o", out.toString());
        assertTrue(told.err().contains(earlierHorizon), told.err());

        // a horizon that is no date joins the metadata that was kept, and a plateau with no name gives its id
        Files.writeString(plateau, manifest.replace("2026-01-01", "2025-H1").replaceFirst(" +name: .*\\R", ""));
        val undated = run("-w", workspace.toString(), "export", "calm", "-o", out.toString());
        assertTrue(
            undated.err().contains("horizons that are not dates, kept as text in the metadata of their moment: 1\n"),
            undated.err()
        );
        val moment = json(read(out.resolve("timeline.json"))).at("/moments/0");
        assertEquals("before", moment.get("name").asText(), moment.toString());
        assertEquals("Before", moment.get("description").asText(), moment.toString());
        assertEquals(json("{\"a\": 1, \"horizon\": \"2025-H1\"}"), moment.get("metadata"));
    }

    @Test
    @SneakyThrows
    void shouldLeaveOutWhatNamesARemovedThingAndNothingElse() {
        val tool = new CalmExportTest.CalmTool();
        // three names name nothing from the start: the node `nobody`, the relationship `no-link` and the interface `sql`
        val start = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "flows": [
            {
              "unique-id": "order",
              "name": "Order",
              "description": "A customer orders",
              "transitions": [
                { "relationship-unique-id": "web-to-api", "sequence-number": 1, "description": "sends" },
                { "relationship-unique-id": "no-link", "sequence-number": 2, "description": "is lost" }
              ]
            }
          ],
          "nodes": [
            { "unique-id": "user", "node-type": "actor", "name": "User", "description": "Buys" },
            { "unique-id": "suite", "node-type": "system", "name": "Suite", "description": "Tools" },
            { "unique-id": "part1", "node-type": "service", "name": "One", "description": "One" },
            { "unique-id": "part2", "node-type": "service", "name": "Two", "description": "Two" },
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" },
            {
              "unique-id": "api", "node-type": "service", "name": "API", "description": "Serves",
              "interfaces": [{ "unique-id": "https", "port": 443 }]
            },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" },
            { "unique-id": "box", "node-type": "system", "name": "Box", "description": "Box" },
            { "unique-id": "job", "node-type": "service", "name": "Job", "description": "Job" },
            { "unique-id": "rack", "node-type": "system", "name": "Rack", "description": "Rack" },
            { "unique-id": "cron", "node-type": "service", "name": "Cron", "description": "Cron" }
          ],
          "relationships": [
            {
              "unique-id": "suite-parts",
              "relationship-type": { "composed-of": { "container": "suite", "nodes": ["part1", "part2"] } }
            },
            { "unique-id": "on-box", "relationship-type": { "deployed-in": { "container": "box", "nodes": ["job"] } } },
            { "unique-id": "on-rack", "relationship-type": { "deployed-in": { "container": "rack", "nodes": ["cron"] } } },
            {
              "unique-id": "across",
              "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "rack" } } }
            },
            { "unique-id": "asks", "relationship-type": { "interacts": { "actor": "user", "nodes": ["web", "rack"] } } },
            { "unique-id": "visits", "relationship-type": { "interacts": { "actor": "user", "nodes": ["rack"] } } },
            {
              "unique-id": "web-to-api",
              "relationship-type": {
                "connects": { "source": { "node": "web" }, "destination": { "node": "api", "interfaces": ["https"] } }
              }
            },
            {
              "unique-id": "web-to-db",
              "relationship-type": {
                "connects": { "source": { "node": "web" }, "destination": { "node": "db", "interfaces": ["sql"] } }
              }
            },
            {
              "unique-id": "from-nobody",
              "relationship-type": { "connects": { "source": { "node": "nobody" }, "destination": { "node": "api" } } }
            }
          ]
        }
        """;
        val earlier = roundTrip("removed", start);
        assertEquals("", earlier.warnings());
        edit(earlier, "technology/box", content -> content.remove("applications"));
        edit(earlier, "application/web", content -> {
            for (val relationship : content.get("relationships")) {
                if ("\"web-to-api\"".equals(relationship.at("/tags/calm.unique-id").asText())) {
                    ((ObjectNode) relationship).put("destination", "db");
                }
            }
        });
        val result = exportWithout(
            earlier,
            "application/suite.part1",
            "application/suite.part2",
            "application/job",
            "technology/rack"
        );
        assertEquals(
            """
            warning: the interface `https` is left out of the relationship `web-to-api`: the node `db` has no such interface
            warning: the node `rack` is left out of the relationship `asks`: there is no such node
            warning: the relationship `across` is left out of CALM: it names `rack`, and there is no such node
            warning: the relationship `on-box` is left out of CALM: no member of it is left
            warning: the relationship `suite-parts` is left out of CALM: no member of it is left
            warning: the relationship `visits` is left out of CALM: no member of it is left
            """,
            result.err()
        );
        val expected = (ObjectNode) json(earlier.text());
        without(expected.get("nodes"), "part1", "part2", "job", "rack");
        without(expected.get("relationships"), "suite-parts", "on-box", "on-rack", "across", "visits");
        ((ObjectNode) entry(expected, "asks").at("/relationship-type/interacts")).putArray("nodes").add("web");
        ((ObjectNode) entry(expected, "web-to-api").at("/relationship-type/connects"))
            .putObject("destination")
            .put("node", "db");
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
        // the removals move the places of the errors, so their messages alone are compared
        val atStart = messages(write("removed.architecture.json", start));
        // the tool says two things of `sql`
        assertEquals(4, atStart.size(), atStart.toString());
        assertEquals(atStart, messages(earlier.file()));

        // the official tool does not check the names of a decision, and accepts `options` with no schema of CALM only
        val decided = """
        {
          "nodes": [
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" },
            { "unique-id": "api", "node-type": "service", "name": "API", "description": "Serves" },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" }
          ],
          "relationships": [
            {
              "unique-id": "web-to-api",
              "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "api" } } }
            },
            {
              "unique-id": "api-to-db",
              "relationship-type": { "connects": { "source": { "node": "api" }, "destination": { "node": "db" } } }
            },
            {
              "unique-id": "choose",
              "relationship-type": {
                "options": [
                  { "description": "All", "nodes": ["web", "db"], "relationships": ["web-to-api", "api-to-db"] },
                  { "description": "Store", "nodes": ["db"], "relationships": ["api-to-db"] }
                ]
              }
            }
          ]
        }
        """;
        val options = roundTrip("decision", decided);
        edit(options, "application/api", content -> content.remove("relationships"));
        assertEquals(
            """
            warning: the node `db` is left out of the relationship `choose`: there is no such node
            warning: the relationship `api-to-db` is left out of the relationship `choose`: there is no such relationship
            """,
            exportWithout(options, "application/db").err()
        );
        assertEquals(
            json(
                """
                [
                  { "description": "All", "nodes": ["web"], "relationships": ["web-to-api"] },
                  { "description": "Store", "nodes": [], "relationships": [] }
                ]
                """
            ),
            entry((ObjectNode) json(read(options.file())), "choose").at("/relationship-type/options")
        );
        tool.accept(options.file());

        // what was already empty at the start is no removal
        val empty = """
        {
          "flows": [{ "unique-id": "none", "name": "None", "description": "Nothing yet", "transitions": [] }],
          "nodes": [
            { "unique-id": "user", "node-type": "actor", "name": "User", "description": "Buys" },
            { "unique-id": "shop", "node-type": "system", "name": "Shop", "description": "Sells" }
          ],
          "relationships": [
            { "unique-id": "asks", "relationship-type": { "interacts": { "actor": "user", "nodes": [] } } },
            { "unique-id": "parts", "relationship-type": { "composed-of": { "container": "shop", "nodes": [] } } },
            { "unique-id": "on", "relationship-type": { "deployed-in": { "container": "shop", "nodes": [] } } }
          ]
        }
        """;
        val unchanged = roundTrip("empty", empty);
        assertSaysTheSame(empty, unchanged.text());
        assertEquals("", unchanged.warnings());
    }

    @Test
    void shouldNameTheRelationshipThatOnlyARemovedElementKept() {
        val start = """
        {
          "nodes": [
            { "unique-id": "customer", "node-type": "actor", "name": "Customer", "description": "Buys" },
            { "unique-id": "gone", "node-type": "system", "name": "Gone", "description": "Gone" },
            { "unique-id": "vm", "node-type": "system", "name": "VM", "description": "VM" },
            { "unique-id": "spare", "node-type": "system", "name": "Spare", "description": "Spare" },
            { "unique-id": "app", "node-type": "service", "name": "App", "description": "App" },
            { "unique-id": "job", "node-type": "service", "name": "Job", "description": "Job" }
          ],
          "relationships": [
            {
              "unique-id": "across",
              "relationship-type": { "connects": { "source": { "node": "gone" }, "destination": { "node": "vm" } } }
            },
            {
              "unique-id": "says",
              "relationship-type": { "connects": { "source": { "node": "gone" }, "destination": { "node": "customer" } } }
            },
            { "unique-id": "on", "relationship-type": { "deployed-in": { "container": "vm", "nodes": ["app", "nobody"] } } },
            { "unique-id": "on-spare", "relationship-type": { "deployed-in": { "container": "spare", "nodes": ["job"] } } }
          ]
        }
        """;
        val earlier = roundTrip("kept", start);
        assertEquals("", earlier.warnings());

        // `across`, between the two layers, is only in the tags of `gone`; `says` is a link of the model, removed with it
        val across = "warning: the relationship `across` is gone with the element that held it in its tags\n";
        assertEquals(across, exportWithout(earlier, "application/gone").err());
        assertFalse(read(earlier.file()).contains("\"across\""), read(earlier.file()));

        // `on` has one member only in the tags of `vm`; all those of `on-spare` are hosted by the model
        assertEquals(
            across + "warning: the relationship `on` is gone with the element that held it in its tags\n",
            exportWithout(earlier, "technology/vm", "technology/spare").err()
        );
    }

    @Test
    @SneakyThrows
    void shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer() {
        val tool = new CalmExportTest.CalmTool();
        // the order of the members is not that of their identifiers
        val start = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "nodes": [
            { "unique-id": "customer", "node-type": "actor", "name": "Customer", "description": "Buys" },
            { "unique-id": "shop", "node-type": "system", "name": "Shop", "description": "Sells" },
            { "unique-id": "bank", "node-type": "system", "name": "Bank", "description": "Pays" },
            { "unique-id": "mail", "node-type": "system", "name": "Mail", "description": "Sends" }
          ],
          "relationships": [
            {
              "unique-id": "customer-uses",
              "description": "uses",
              "protocol": "HTTPS",
              "metadata": [{ "owner": "team" }],
              "relationship-type": { "interacts": { "actor": "customer", "nodes": ["shop", "bank", "mail"] } }
            }
          ]
        }
        """;
        val earlier = roundTrip("interacts", start);
        assertEquals("", earlier.warnings());
        val apart = "warning: the links of the relationship `customer-uses` differ: it is written as 2 relationships\n";
        val kept = """
        "protocol": "HTTPS", "metadata": [{ "owner": "team" }],
        "relationship-type": { "interacts": { "actor": "customer", "nodes": [%s] } }
        """;
        val usesWithoutBank = "{ \"description\": \"uses\", " + kept.formatted("\"shop\", \"mail\"") + "}";

        edit(earlier, "application/customer", content -> linkTo(content, "bank").put("label", "pays"));
        assertEquals(apart, exportWithout(earlier).err());
        assertInteracts(earlier, usesWithoutBank, "{ \"description\": \"pays\", " + kept.formatted("\"bank\"") + "}");
        tool.accept(earlier.file());

        // the first member keeps the identifier, whatever its label
        edit(earlier, "application/customer", content -> {
            linkTo(content, "bank").put("label", "uses");
            linkTo(content, "shop").put("label", "pays");
        });
        assertEquals(apart, exportWithout(earlier).err());
        assertInteracts(
            earlier,
            "{ \"description\": \"pays\", " + kept.formatted("\"shop\"") + "}",
            "{ \"description\": \"uses\", " + kept.formatted("\"bank\", \"mail\"") + "}"
        );

        // no label is not the label of the others
        edit(earlier, "application/customer", content -> {
            linkTo(content, "shop").put("label", "uses");
            linkTo(content, "bank").remove("label");
        });
        assertEquals(apart, exportWithout(earlier).err());
        assertInteracts(earlier, usesWithoutBank, "{ " + kept.formatted("\"bank\"") + "}");

        // equal labels, one kept tag with two values
        edit(earlier, "application/customer", content -> {
            linkTo(content, "bank").put("label", "uses");
            ((ObjectNode) linkTo(content, "bank").get("tags")).put("calm.protocol", "\"FTP\"");
        });
        assertEquals(apart, exportWithout(earlier).err());
        assertInteracts(
            earlier,
            usesWithoutBank,
            "{ \"description\": \"uses\", " + kept.formatted("\"bank\"").replace("HTTPS", "FTP") + "}"
        );
        tool.accept(earlier.file());

        // the same for a tag that keeps nothing of CALM; a link without the tag has no other value
        edit(earlier, "application/customer", content -> {
            ((ObjectNode) linkTo(content, "bank").get("tags")).put("calm.protocol", "\"HTTPS\"").put("team", "data");
            ((ObjectNode) linkTo(content, "shop").get("tags")).put("team", "web");
        });
        assertEquals("warning: `tags` kept only as metadata in CALM: 2\n" + apart, exportWithout(earlier).err());
        val tagged = "[{ \"owner\": \"team\" }, { \"tags\": { \"team\": \"%s\" } }]";
        assertInteracts(
            earlier,
            usesWithoutBank.replace("[{ \"owner\": \"team\" }]", tagged.formatted("web")),
            ("{ \"description\": \"uses\", " + kept.formatted("\"bank\"") + "}").replace(
                "[{ \"owner\": \"team\" }]",
                tagged.formatted("data")
            )
        );

        // links that agree stay one relationship, with what each of them has
        edit(earlier, "application/customer", content -> {
            ((ObjectNode) linkTo(content, "bank").get("tags")).remove("team");
            ((ObjectNode) linkTo(content, "shop").get("tags")).remove("team");
            ((ObjectNode) linkTo(content, "shop").get("tags")).put("calm.first", "1");
            ((ObjectNode) linkTo(content, "mail").get("tags")).put("calm.last", "2");
        });
        assertEquals("", exportWithout(earlier).err());
        val expected = (ObjectNode) json(earlier.text());
        entry(expected, "customer-uses").put("first", 1).put("last", 2);
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
    }

    @Test
    @SneakyThrows
    void shouldGiveEachThingItsOwnIdentifier() {
        val tool = new CalmExportTest.CalmTool();
        val start = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "nodes": [
            { "unique-id": "suite", "node-type": "system", "name": "Suite", "description": "Tools" },
            { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Shows" },
            {
              "unique-id": "api", "node-type": "service", "name": "API", "description": "Serves",
              "interfaces": [{ "unique-id": "https", "port": 443 }]
            },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" }
          ],
          "relationships": [
            { "unique-id": "parts", "relationship-type": { "composed-of": { "container": "suite", "nodes": ["web"] } } },
            { "unique-id": "also", "relationship-type": { "composed-of": { "container": "db", "nodes": ["web"] } } },
            {
              "unique-id": "web-to-api",
              "relationship-type": {
                "connects": { "source": { "node": "web" }, "destination": { "node": "api", "interfaces": ["https"] } }
              }
            }
          ]
        }
        """;
        val earlier = roundTrip("shared", start);
        assertEquals("", earlier.warnings());

        // the link copied to another destination, tags and all, and manifests copied under new ids, the container alone;
        // `db` holds `also` in its tags
        edit(earlier, "application/suite.web", content -> {
            val links = (ArrayNode) content.get("relationships");
            for (val destination : List.of("db", "api_copy")) {
                links.add(((ObjectNode) links.get(0).deepCopy()).put("destination", destination));
            }
        });
        for (val id : List.of("api", "db", "suite")) {
            copy(earlier, "application/" + id, "application/" + id + "_copy", content ->
                content.put("id", id + "_copy")
            );
        }

        val told = exportWithout(earlier).err();
        val written = StreamSupport.stream(
            json(read(earlier.file())).get("relationships").spliterator(),
            false
        ).toList();
        val toDb = copyTo(written, "db");
        val toCopy = copyTo(written, "application:api_copy");
        val held = written
            .stream()
            .map(relationship -> relationship.path("unique-id").asText())
            .filter(identifier -> identifier.matches("composed-of:[0-9a-f]{64}"))
            .findFirst()
            .orElseThrow();
        val shared = "warning: more than one %s has the `unique-id` `%s` in its tags: one keeps it\n";
        // the empty `composed-of` of the copied container is not told: `parts` is written
        assertEquals(
            shared.formatted("node", "api") +
                shared.formatted("node", "db") +
                shared.formatted("node", "suite") +
                shared.formatted("relationship", "also") +
                shared.formatted("relationship", "web-to-api") +
                "warning: the interface `https` is left out of the relationship `" +
                toDb +
                "`: the node `db` has no such interface\n" +
                "warning: the interface `https` of the node `application:api_copy` is written as " +
                "`https:application:api_copy`: another node has that `unique-id`\n",
            told
        );
        val expected = (ObjectNode) json(earlier.text());
        val nodes = (ArrayNode) expected.get("nodes");
        val api = entry(expected, "api").deepCopy().put("unique-id", "application:api_copy");
        ((ObjectNode) api.at("/interfaces/0")).put("unique-id", "https:application:api_copy");
        nodes.add(api);
        nodes.add(entry(expected, "db").deepCopy().put("unique-id", "application:db_copy"));
        nodes.add(entry(expected, "suite").deepCopy().put("unique-id", "application:suite_copy"));
        val copiedToDb = entry(expected, "web-to-api").deepCopy().put("unique-id", toDb);
        ((ObjectNode) copiedToDb.at("/relationship-type/connects")).putObject("destination").put("node", "db");
        // a link that ends on the copy follows its interface
        val copiedToCopy = entry(expected, "web-to-api").deepCopy().put("unique-id", toCopy);
        ((ObjectNode) copiedToCopy.at("/relationship-type/connects"))
            .putObject("destination")
            .put("node", "application:api_copy")
            .putArray("interfaces")
            .add("https:application:api_copy");
        ((ArrayNode) expected.get("relationships"))
            .add(copiedToDb)
            .add(copiedToCopy)
            .add(entry(expected, "also").deepCopy().put("unique-id", held));
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
        tool.accept(earlier.file());

        // the same one keeps each on every run
        val text = read(earlier.file());
        assertEquals(told, exportWithout(earlier).err());
        assertEquals(text, read(earlier.file()));

        // by hand: a link keeps an identifier before what tags hold, and the first source before the next; what was added
        // since has no claim on an identifier that a tag gives
        val workspace = write(
            "by-hand/.archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: a
                  tags:
                    calm.unique-id: '"application:c"'
                    calm.unheld: '[{"unique-id":"x"}]'
                  relationships:
                    - destination: c
                      tags: { calm.unique-id: '"x"' }
                - kind: system
                  id: b
                  tags:
                    calm.unique-id: '"application:c"'
                  relationships:
                    - destination: c
                      tags: { calm.unique-id: '"x"' }
                - kind: system
                  id: c
            """
        );
        val result = run("-w", workspace.toString(), "export", "calm", "-o", dir.resolve("by-hand-out").toString());
        val byHand = json(read(dir.resolve("by-hand-out/architecture.json")));
        assertEquals(
            List.of("application:b", "application:c", "application:c-2"),
            byHand.get("nodes").findValuesAsText("unique-id")
        );
        // each relationship as its identifier, without its hash, and the nodes at its ends
        assertEquals(
            List.of(
                "relationship []",
                "relationship [application:b, application:c-2]",
                "x [application:c, application:c-2]"
            ),
            StreamSupport.stream(byHand.get("relationships").spliterator(), false)
                .map(
                    relationship ->
                        relationship.path("unique-id").asText().replaceFirst(":[0-9a-f]{64}$", "") +
                        " " +
                        relationship.findValuesAsText("node")
                )
                .sorted()
                .toList()
        );
        assertTrue(result.err().contains(shared.formatted("node", "application:c")), result.err());
        assertTrue(result.err().contains(shared.formatted("relationship", "x")), result.err());
    }

    /** The identifier of the relationship, other than {@code web-to-api}, that connects to a node. */
    private static String copyTo(List<JsonNode> relationships, String node) {
        return relationships
            .stream()
            .filter(relationship ->
                node.equals(relationship.at("/relationship-type/connects/destination/node").asText())
            )
            .map(relationship -> relationship.path("unique-id").asText())
            .filter(identifier -> !"web-to-api".equals(identifier))
            .findFirst()
            .orElseThrow();
    }

    /** A new manifest beside that of an element, with its content changed: the tags go with it. */
    @SneakyThrows
    private static void copy(RoundTrip earlier, String element, String copy, Consumer<ObjectNode> change) {
        val manifests = earlier.file().getParent().resolveSibling("workspace/manifests");
        Files.copy(manifests.resolve(element + ".yaml"), manifests.resolve(copy + ".yaml"));
        edit(earlier, copy, change);
    }

    /** The link of the content of a manifest that goes to a destination. */
    private static ObjectNode linkTo(ObjectNode content, String destination) {
        return (ObjectNode) StreamSupport.stream(content.get("relationships").spliterator(), false)
            .filter(link -> destination.equals(link.path("destination").asText()))
            .findFirst()
            .orElseThrow();
    }

    /**
     * The export has two relationships, and the nodes of the earlier one: the first kept {@code customer-uses}, and the
     * second has an identifier of the export.
     */
    @SneakyThrows
    private static void assertInteracts(RoundTrip earlier, String first, String second) {
        val written = json(read(earlier.file()));
        val other = StreamSupport.stream(written.get("relationships").spliterator(), false)
            .map(relationship -> relationship.path("unique-id").asText())
            .filter(identifier -> !"customer-uses".equals(identifier))
            .findFirst()
            .orElseThrow();
        assertTrue(other.matches("relationship:[0-9a-f]{64}"), other);
        val expected = (ObjectNode) json(earlier.text());
        expected
            .putArray("relationships")
            .add(((ObjectNode) json(first)).put("unique-id", "customer-uses"))
            .add(((ObjectNode) json(second)).put("unique-id", other));
        assertSaysTheSame(JSON.writeValueAsString(expected), read(earlier.file()));
    }

    @Test
    @SneakyThrows
    void shouldRefuseToExportAgainWithoutOneWorkspaceId() {
        val workspace = imported(write("in/architecture.json", SHOP), "workspace");
        val shop = workspace.resolveSibling("manifests/application/shop.yaml");
        val bank = workspace.resolveSibling("manifests/application/bank.yaml");
        val tagged = read(shop);
        val taggedBank = read(bank);
        val out = dir.resolve("out");
        export(workspace, out);

        // the tag is lost: a file that is gone is written again, and the record no longer claims it
        for (val manifest : List.of(shop, bank)) {
            val untagged = read(manifest)
                .lines()
                .filter(line -> !line.contains("calm.workspace"))
                .collect(Collectors.joining("\n", "", "\n"));
            assertFalse(untagged.equals(read(manifest)), untagged);
            Files.writeString(manifest, untagged);
        }
        Files.delete(out.resolve("architecture.json"));
        export(workspace, out);
        assertEquals(json("{\"files\": {}}"), json(read(out.resolve(RECORD))));
        assertNotWrittenOver(workspace, out, "architecture.json");

        export(workspace, dir.resolve("new"));
        assertNotWrittenOver(workspace, dir.resolve("new"), "architecture.json");

        // two ids are not one
        Files.writeString(shop, tagged);
        val twice = taggedBank.replaceFirst("(?m)^( *calm\\.workspace: ).*$", "$1'\"another\"'");
        assertTrue(twice.contains("another"), twice);
        Files.writeString(bank, twice);
        export(workspace, dir.resolve("two"));
        assertNotWrittenOver(workspace, dir.resolve("two"), "architecture.json");
    }

    @Test
    void shouldGiveBackATimelineThatSaysTheSame() {
        // `spare`, the first node of the first architecture, is what keeps the values of every moment
        val now = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "metadata": [{ "owner": "team/a, 50%" }],
          "controls": {
            "security": {
              "description": "Encrypted",
              "requirements": [{ "requirement-url": "REQUIREMENT", "config": { "ratio": 1.50 } }]
            }
          },
          "flows": [
            {
              "unique-id": "order",
              "name": "Order",
              "description": "A customer orders",
              "transitions": [{ "relationship-unique-id": "web/db", "sequence-number": 1, "description": "reads" }]
            }
          ],
          "adrs": ["docs/adr/0001.md"],
          "nodes": [
            { "unique-id": "spare", "node-type": "system", "name": "Spare", "description": "Not used" },
            { "unique-id": "user", "node-type": "actor", "name": "User", "description": "Buys" },
            {
              "unique-id": "web",
              "node-type": "service",
              "name": "Web",
              "description": "Shows",
              "interfaces": [{ "unique-id": "https", "port": 443 }]
            },
            { "unique-id": "db", "node-type": "database", "name": "DB", "description": "Stores" },
            { "unique-id": "suite", "node-type": "system", "name": "Suite", "description": "Tools" },
            { "unique-id": "part", "node-type": "service", "name": "Part", "description": "Part" },
            { "unique-id": "prod", "node-type": "network", "name": "Production", "description": "Runs" },
            { "unique-id": "host", "node-type": "system", "name": "Host", "description": "Machine" }
          ],
          "relationships": [
            { "unique-id": "uses", "relationship-type": { "interacts": { "actor": "user", "nodes": ["web", "db"] } } },
            {
              "unique-id": "web/db",
              "protocol": "HTTPS",
              "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "db" } } }
            },
            { "unique-id": "parts", "relationship-type": { "composed-of": { "container": "suite", "nodes": ["part"] } } },
            { "unique-id": "racks", "relationship-type": { "composed-of": { "container": "prod", "nodes": ["host"] } } },
            { "unique-id": "on-host", "relationship-type": { "deployed-in": { "container": "host", "nodes": ["part"] } } }
          ]
        }
        """.replace("REQUIREMENT", REQUIREMENT);

        val chosen = (ObjectNode) json(now);
        ((ObjectNode) entry(chosen, "web")).put("description", "Shows and sells");
        ((ArrayNode) chosen.get("nodes")).add(
            json("{ \"unique-id\": \"cache\", \"node-type\": \"database\", \"name\": \"C\", \"description\": \"C\" }")
        );
        ((ArrayNode) chosen.get("relationships")).add(
            json(
                """
                {
                  "unique-id": "web-to-cache",
                  "relationship-type": { "connects": { "source": { "node": "web" }, "destination": { "node": "cache" } } }
                }
                """
            )
        );

        val rejected = (ObjectNode) json(now);
        ((ObjectNode) entry(rejected, "db")).put("name", "Ledger");
        rejected.remove("metadata");

        // without the first node of `baseline`, and with flows, adrs and metadata of its own
        val later = chosen.deepCopy();
        without(later.get("nodes"), "spare");
        ((ObjectNode) later.at("/flows/0")).put("description", "A customer orders again");
        later.set("adrs", json("[\"docs/adr/0002.md\"]"));
        later.set("metadata", json("{ \"owner\": \"team/b\" }"));

        // no node is left: an `options` relationship that the official tool accepts with no `$schema` only
        val empty = """
        {
          "nodes": [],
          "adrs": ["docs/adr/0003.md"],
          "relationships": [
            {
              "unique-id": "choose",
              "relationship-type": { "options": [{ "description": "Nothing", "nodes": [], "relationships": [] }] }
            }
          ]
        }
        """;

        // listed neither from the root down nor by id
        val fork = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
          "current-moment": "Now 2026",
          "title": "Shop roadmap",
          "metadata": { "owner": "team/a" },
          "moments": [
            {
              "unique-id": "zeta", "node-type": "moment", "name": "Zeta", "description": "A future",
              "predecessor": "Now 2026", "decision-status": "rejected", "decision-reason": "Too dear, and late",
              "details": { "detailed-architecture": "zeta.json" }
            },
            {
              "unique-id": "Now 2026", "node-type": "moment", "name": "Now", "description": "As it is",
              "valid-from": "2026-01-01", "adrs": ["docs/adr/0001.md"], "metadata": [{ "a": 1 }],
              "details": { "detailed-architecture": "arch/now.json" }
            },
            {
              "unique-id": "alpha", "node-type": "moment", "name": "Alpha", "description": "Alpha",
              "predecessor": "Now 2026", "decision-status": "chosen", "valid-from": "2027-01-01",
              "details": { "detailed-architecture": "alpha.json" }
            },
            {
              "unique-id": "later", "node-type": "moment", "name": "Later", "description": "After that",
              "predecessor": "alpha", "valid-from": "2028-01-01", "metadata": { "horizon": "2028-H1" },
              "details": { "detailed-architecture": "later.json" }
            },
            {
              "unique-id": "empty", "node-type": "moment", "name": "Empty", "description": "Nothing left",
              "predecessor": "later", "details": { "detailed-architecture": "empty.json" }
            }
          ]
        }
        """;
        val out = assertGivesBack(
            "fork",
            fork,
            Map.of(
                "arch/now.json",
                now,
                "alpha.json",
                chosen.toString(),
                "zeta.json",
                rejected.toString(),
                "later.json",
                later.toString(),
                "empty.json",
                empty
            )
        );
        assertEquals(
            List.of(
                RECORD,
                "alpha.architecture.json",
                "baseline.architecture.json",
                "empty.architecture.json",
                "later.architecture.json",
                "timeline.json",
                "zeta.architecture.json"
            ),
            files(out).keySet().stream().sorted().toList()
        );
        assertEquals(
            CalmMapper.SCHEMA,
            json(read(out.resolve("later.architecture.json")))
                .path("$schema")
                .asText()
        );
        assertFalse(json(read(out.resolve("empty.architecture.json"))).has("$schema"));

        // no predecessor: a chain in the order of the array; the last moment has no node and no date
        val chain = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
          "moments": [
            {
              "unique-id": "one", "node-type": "moment", "name": "One", "description": "First",
              "valid-from": "2026-01-01", "details": { "detailed-architecture": "one.json" }
            },
            {
              "unique-id": "two", "node-type": "moment", "name": "Two", "description": "Second",
              "valid-from": "2026-06-01", "details": { "detailed-architecture": "two.json" }
            },
            {
              "unique-id": "three", "node-type": "moment", "name": "Three", "description": "Third",
              "details": { "detailed-architecture": "three.json" }
            }
          ]
        }
        """;
        val nothing = "{\"nodes\": [], \"relationships\": []}";
        assertGivesBack("chain", chain, Map.of("one.json", now, "two.json", chosen.toString(), "three.json", nothing));

        val single = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
          "moments": [
            {
              "unique-id": "only", "node-type": "moment", "name": "Only", "description": "Only", "metadata": {},
              "details": { "detailed-architecture": "only.json" }
            }
          ]
        }
        """;
        assertGivesBack("single", single, Map.of("only.json", SHOP));

        // the official tool refuses it as it stands: no name, description or type, and a `valid-from` that is no date
        val odd = write(
            "odd/in/timeline.json",
            """
            {
              "moments": [
                { "unique-id": "??", "valid-from": "2027-Q1", "details": { "detailed-architecture": "a.json" } }
              ]
            }
            """
        );
        write("odd/in/a.json", SHOP);
        val start = saidOfTimeline(odd, Map.of());
        val workspace = imported(odd, "odd/workspace");
        assertExportsWithNoWarning(workspace.getParent(), dir.resolve("odd/out"));
        assertEquals(start, saidOfTimeline(dir.resolve("odd/out/timeline.json"), Map.of()));
    }

    @Test
    @SneakyThrows
    void shouldGiveBackTheUrlsOfATimeline() {
        val tool = new CalmExportTest.CalmTool();
        val second = "https://calm.example.com/second.architecture.json";
        val third = "https://calm.example.com/third.architecture.json";
        val timeline = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
          "moments": [
            {
              "unique-id": "one", "node-type": "moment", "name": "One", "description": "One",
              "details": { "detailed-architecture": "first.json" }
            },
            {
              "unique-id": "two", "node-type": "moment", "name": "Two", "description": "Two",
              "details": { "detailed-architecture": "SECOND" }
            },
            {
              "unique-id": "three", "node-type": "moment", "name": "Three", "description": "Three",
              "details": { "detailed-architecture": "THIRD" }
            }
          ]
        }
        """
            .replace("SECOND", second)
            .replace("THIRD", third);
        val input = write("urls/in/timeline.json", timeline);
        write("urls/in/first.json", SHOP);
        write("urls/files/second.json", SHOP.replace("Sells", "Trades"));
        write("urls/files/third.json", SHOP.replace("Sells", "Keeps"));
        // its relative paths are read from its own folder
        val mapping = write(
            "urls/maps/mapping.json",
            "{\"%s\": \"../files/second.json\", \"%s\": \"../files/third.json\"}".formatted(second, third)
        );
        tool.accept(input, mapping);
        val start = saidOfTimeline(
            input,
            Map.of(second, dir.resolve("urls/files/second.json"), third, dir.resolve("urls/files/third.json"))
        );

        val workspace = dir.resolve("urls/workspace");
        run(
            "import",
            "calm",
            input.toString(),
            "--output",
            workspace.toString(),
            "--url-to-local-file-mapping",
            mapping.toString()
        );
        for (val imported : List.of("urls/in", "urls/files", "urls/maps")) {
            ImportFiles.disk().deleteTree(dir.resolve(imported));
        }
        val out = dir.resolve("urls/out");
        assertExportsWithNoWarning(workspace, out);

        // each URL as at the start, the written file for the relative path
        val written = json(read(out.resolve("timeline.json"))).get("moments");
        assertEquals("baseline.architecture.json", written.at("/0/details/detailed-architecture").asText());
        assertEquals(second, written.at("/1/details/detailed-architecture").asText());
        assertEquals(third, written.at("/2/details/detailed-architecture").asText());
        val files = Map.of(second, out.resolve("two.architecture.json"), third, out.resolve("three.architecture.json"));
        assertEquals(start, saidOfTimeline(out.resolve("timeline.json"), files));
        val back = write(
            "urls/back/mapping.json",
            "{\"%s\": \"../out/two.architecture.json\", \"%s\": \"../out/three.architecture.json\"}".formatted(
                second,
                third
            )
        );
        tool.accept(out.resolve("timeline.json"), back);
        files.values().forEach(tool::accept);
        tool.accept(out.resolve("baseline.architecture.json"));

        val first = files(out);
        assertExportsWithNoWarning(workspace, out);
        assertEquals(first, files(out));
    }

    @Test
    void shouldGiveBackATimelineWhereANodeComesBackOrMoves() {
        // `spare`, the first node of the first architecture, is what keeps the values of every moment
        val nodes = "spare hall a web:service page:service caller box env";
        // `web` holds `page`, is called and is hosted, wherever it is
        val always = new String[] {
            holding("composed-of", "env", "box"),
            holding("deployed-in", "box", "web"),
            holding("composed-of", "web", "page"),
            calls("caller", "web"),
        };
        val underA = architecture(nodes + " b", always, holding("composed-of", "a", "web"));
        val underB = architecture(nodes + " b", always, holding("composed-of", "b", "web"));
        val moved = architecture(
            nodes + " b",
            always,
            holding("composed-of", "b", "web"),
            holding("composed-of", "hall", "spare")
        );
        val without = architecture(nodes, always, holding("composed-of", "a", "web"));

        // `web` moves and comes back, then `b` leaves and comes back twice, with `web` in it the second time
        val out = assertGivesBack(
            "moves",
            timeline("one", "two", "three", "four", "five", "six", "seven", "eight", "nine"),
            Map.of(
                "one.json",
                underA,
                "two.json",
                moved,
                "three.json",
                underA,
                "four.json",
                without,
                "five.json",
                underA,
                "six.json",
                without,
                "seven.json",
                underB,
                // inherits what came back
                "eight.json",
                underB,
                "nine.json",
                underA
            )
        );
        assertWritesNoReplaces(out);
    }

    @Test
    void shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes() {
        val nodes = "env box cell x:service part:service api:service site rack job:service a b w:service svc:service";
        val always = new String[] {
            holding("composed-of", "env", "box", "cell", "x"),
            holding("composed-of", "x", "part"),
            holding("deployed-in", "rack", "job"),
        };
        val team = holding("composed-of", "team", "tool");
        val inA = holding("composed-of", "a", "svc");
        val inB = holding("composed-of", "b", "svc");
        val onBox = holding("deployed-in", "box", "svc");
        val site = holding("composed-of", "site", "rack");
        val teamed = nodes + " team tool:service";
        // `rack` is at the top, where it hosts
        val zero = architecture(teamed, always, team, inA, onBox);
        // `site` then holds it
        val held = architecture(teamed, always, team, inA, onBox, site);
        val left = nodes + " tool:service";

        val out = assertGivesBack(
            "hostings",
            timeline(
                "zero",
                "one<zero",
                "two<one",
                "three<two",
                "four<three",
                "five<four",
                "six<five",
                "seven<six",
                "left<seven",
                "right<seven"
            ),
            Map.ofEntries(
                Map.entry("zero.json", zero),
                // a hosting added on nodes already there, then removed
                Map.entry(
                    "one.json",
                    architecture(teamed, always, team, inA, onBox, holding("deployed-in", "cell", "api"))
                ),
                Map.entry("two.json", zero),
                Map.entry("three.json", held),
                // `x` is hosted, then a host
                Map.entry(
                    "four.json",
                    architecture(teamed, always, team, inA, holding("deployed-in", "box", "svc", "x"), site)
                ),
                Map.entry(
                    "five.json",
                    architecture(teamed, always, team, inA, onBox, site, holding("deployed-in", "x", "api"))
                ),
                // the hosted `svc` moves
                Map.entry("six.json", architecture(teamed, always, team, inB, onBox, site)),
                // `tool` leaves `team` as `team` leaves
                Map.entry("seven.json", architecture(left, always, inB, onBox, site)),
                // two alternatives place `w` under two holders
                Map.entry(
                    "left.json",
                    architecture(left, always, inB, onBox, site, holding("composed-of", "a", "w"))
                ),
                Map.entry(
                    "right.json",
                    architecture(left, always, onBox, site, holding("composed-of", "b", "svc", "w"))
                )
            )
        );
        assertWritesNoReplaces(out);
    }

    @Test
    @SneakyThrows
    void shouldStillWriteAReplacesThatTheArchitectWrote() {
        val input = write("own/in/timeline.json", timeline("one", "two"));
        write(
            "own/in/one.json",
            architecture("a b web:service old:service", new String[0], holding("composed-of", "a", "web"))
        );
        write(
            "own/in/two.json",
            architecture("a b web:service new:service", new String[0], holding("composed-of", "b", "web"))
        );
        val workspace = imported(input, "own/workspace");
        // `b.web` names `a.web`, which is `web` itself, and now `old`, which is not
        val manifest = workspace.resolveSibling("manifests/plateaus/two/application/b.web.yaml");
        val yaml = new YAMLMapper();
        val tree = yaml.readTree(read(manifest));
        val replaces = (ArrayNode) tree.at("/content/replaces");
        assertEquals("[\"a.web\"]", replaces.toString());
        replaces.add("old");
        Files.writeString(manifest, yaml.writeValueAsString(tree));

        val out = dir.resolve("own/out");
        val result = run("-w", workspace.toString(), "export", "calm", "-o", out.toString());

        assertEquals("warning: `replaces` kept only as metadata in CALM: 1\n", result.err());
        val architecture = (ObjectNode) json(read(out.resolve("two.architecture.json")));
        assertEquals(json("[\"old\"]"), entry(architecture, "web").at("/metadata/replaces"));
        assertEquals(1, read(out.resolve("two.architecture.json")).split("\"replaces\"", -1).length - 1);
    }

    /** No architecture of an export holds a {@code replaces}. */
    private static void assertWritesNoReplaces(Path out) {
        files(out).forEach((name, text) -> assertFalse(text.contains("\"replaces\""), name));
    }

    /**
     * A timeline of these moments, each of which names {@code <id>.json}, and after a {@code <} its predecessor when it
     * gives one.
     */
    private static String timeline(String... moments) {
        return Stream.of(moments)
            .map(moment -> {
                val parts = moment.split("<");
                val predecessor = parts.length > 1 ? ", \"predecessor\": \"" + parts[1] + "\"" : "";
                return (
                    "{\"unique-id\": \"%1$s\", \"node-type\": \"moment\", \"name\": \"%1$s\", \"description\": \"%1$s\", " +
                    "\"details\": {\"detailed-architecture\": \"%1$s.json\"}%2$s}"
                ).formatted(parts[0], predecessor);
            })
            .collect(
                Collectors.joining(
                    ", ",
                    "{\"$schema\": \"" + CalmMapper.TIMELINE_SCHEMA + "\", \"moments\": [",
                    "]}"
                )
            );
    }

    /**
     * @param nodes their ids, each a system unless its type follows a colon
     * @param always the relationships beside these
     */
    private static String architecture(String nodes, String[] always, String... relationships) {
        val written = Stream.of(nodes.split(" "))
            .map(node -> {
                val parts = node.split(":");
                val type = parts.length > 1 ? parts[1] : "system";
                return "{\"unique-id\": \"%1$s\", \"node-type\": \"%2$s\", \"name\": \"%1$s\", \"description\": \"%1$s\"}"
                    .formatted(parts[0], type);
            })
            .collect(Collectors.joining(", "));
        return "{\"$schema\": \"%s\", \"nodes\": [%s], \"relationships\": [%s]}".formatted(
            CalmMapper.SCHEMA,
            written,
            Stream.concat(Stream.of(always), Stream.of(relationships)).collect(Collectors.joining(", "))
        );
    }

    /** A {@code composed-of} or a {@code deployed-in}, named after its sort and its container. */
    private static String holding(String sort, String container, String... nodes) {
        return (
            "{\"unique-id\": \"%1$s-%2$s\", \"relationship-type\": {\"%1$s\": {\"container\": \"%2$s\", " +
            "\"nodes\": [\"%3$s\"]}}}"
        ).formatted(sort, container, String.join("\", \"", nodes));
    }

    private static String calls(String source, String destination) {
        return (
            "{\"unique-id\": \"%1$s-%2$s\", \"relationship-type\": {\"connects\": {\"source\": {\"node\": \"%1$s\"}, " +
            "\"destination\": {\"node\": \"%2$s\"}}}}"
        ).formatted(source, destination);
    }

    private void assertExportsWithNoWarning(Path workspace, Path out) {
        val arguments = new String[] {
            "-w",
            workspace.resolve(".archicode.yaml").toString(),
            "export",
            "calm",
            "-o",
            out.toString()
        };
        assertEquals("", run(arguments).err());
    }

    /**
     * Writes a timeline and its architectures, which the official tool accepts, imports them, deletes them and exports the
     * workspace twice into one folder: no warning, documents that the official tool accepts and that say the same, and the
     * same bytes the second time.
     *
     * @param architectures by their path from the folder of the timeline
     * @return the folder of the export
     */
    @SneakyThrows
    private Path assertGivesBack(String name, String timeline, Map<String, String> architectures) {
        val tool = new CalmExportTest.CalmTool();
        val input = write(name + "/in/timeline.json", timeline);
        tool.accept(input);
        architectures.forEach((path, content) -> tool.accept(write(name + "/in/" + path, content)));
        val start = saidOfTimeline(input, Map.of());

        val workspace = dir.resolve(name).resolve("workspace");
        run("import", "calm", input.toString(), "--output", workspace.toString());
        ImportFiles.disk().deleteTree(input.getParent());
        val out = dir.resolve(name).resolve("out");
        assertExportsWithNoWarning(workspace, out);

        val exported = out.resolve("timeline.json");
        tool.accept(exported);
        assertEquals(CalmMapper.TIMELINE_SCHEMA, json(read(exported)).path("$schema").asText());
        assertEquals(start, saidOfTimeline(exported, Map.of()));
        json(read(exported))
            .get("moments")
            .forEach(moment -> tool.accept(out.resolve(moment.at("/details/detailed-architecture").asText())));

        val first = files(out);
        assertExportsWithNoWarning(workspace, out);
        assertEquals(first, files(out));
        return out;
    }

    /**
     * What a timeline and its architectures say: the timeline with, in each moment, what its architecture says in place of
     * the name of a file, which may differ. A URL stays.
     *
     * @param ofUrls the file of each URL
     */
    private static JsonNode saidOfTimeline(Path timeline, Map<String, Path> ofUrls) {
        val document = (ObjectNode) json(read(timeline));
        document.remove("$schema");
        for (val moment : document.get("moments")) {
            val details = (ObjectNode) moment.get("details");
            val name = details.get("detailed-architecture").asText();
            val isUrl = name.contains("://");
            val architecture = read(isUrl ? ofUrls.get(name) : timeline.resolveSibling(name));
            ((ObjectNode) moment).set("architecture", said(architecture));
            if (!isUrl) {
                details.remove("detailed-architecture");
            }
        }
        return document;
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

    /** Removes elements of an imported workspace, each as its layer and reference, and exports into the same folder. */
    @SneakyThrows
    private CliHarness.Result exportWithout(RoundTrip earlier, String... elements) {
        val workspace = earlier.file().getParent().resolveSibling("workspace");
        for (val element : elements) {
            Files.delete(workspace.resolve("manifests/" + element + ".yaml"));
        }
        return run(
            "-w",
            workspace.resolve(".archicode.yaml").toString(),
            "export",
            "calm",
            "-o",
            earlier.file().getParent().toString()
        );
    }

    /** Changes the content of the manifest of an element of an imported workspace, given as its layer and reference. */
    @SneakyThrows
    private static void edit(RoundTrip earlier, String element, Consumer<ObjectNode> change) {
        val manifest = earlier
            .file()
            .getParent()
            .resolveSibling("workspace/manifests/" + element + ".yaml");
        val yaml = new YAMLMapper();
        val tree = yaml.readTree(read(manifest));
        change.accept((ObjectNode) tree.get("content"));
        Files.writeString(manifest, yaml.writeValueAsString(tree));
    }

    /** The node or the relationship of a document that has this {@code unique-id}. */
    private static ObjectNode entry(ObjectNode document, String uniqueId) {
        return (ObjectNode) Stream.of("nodes", "relationships")
            .flatMap(list -> StreamSupport.stream(document.get(list).spliterator(), false))
            .filter(found -> uniqueId.equals(found.path("unique-id").asText()))
            .findFirst()
            .orElseThrow();
    }

    /** Takes out of a list the entries that have one of these {@code unique-id}s, each of which must be there. */
    private static void without(JsonNode list, String... uniqueIds) {
        val entries = (ArrayNode) list;
        val size = entries.size();
        for (var i = size - 1; i >= 0; i--) {
            if (List.of(uniqueIds).contains(entries.get(i).path("unique-id").asText())) {
                entries.remove(i);
            }
        }
        assertEquals(size - uniqueIds.length, entries.size(), List.of(uniqueIds).toString());
    }

    /** The messages of the errors the official tool reports on a document, without their places. */
    private static List<String> messages(Path document) {
        return errors(document)
            .stream()
            .map(error -> error.substring(0, error.indexOf(" path: ")))
            .sorted()
            .toList();
    }

    /** An export into a folder is refused for some of its files, and everything there stays as it was. */
    private void assertNotWrittenOver(Path workspace, Path folder, String... refused) {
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
            Stream.of(refused)
                .map(
                    file ->
                        "error: `" +
                        folder.resolve(file).toString().replace('\\', '/') +
                        "` is not a file of an earlier export, and would be written over: move it, or write in another " +
                        "folder\n"
                )
                .collect(Collectors.joining()),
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
