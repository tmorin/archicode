package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.TestFolders;
import io.morin.archicode.doc.ShippedFilesTest;
import io.morin.archicode.manifest.Manifest;
import io.morin.archicode.manifest.ManifestKind;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.NodeDeserializer;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.application.Relationship;
import io.morin.archicode.resource.element.technology.Technology;
import io.morin.archicode.resource.plateau.Patch;
import io.morin.archicode.resource.plateau.Plateau;
import io.morin.archicode.resource.workspace.Formatters;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.resource.workspace.Styles;
import io.morin.archicode.resource.workspace.Workspace;
import io.morin.archicode.workspace.WorkspaceFactory;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * {@code archicode export calm} through the command line. What ArchiCode writes in CALM is judged by the official tool of
 * CALM, the devDependency {@code @finos/calm-cli} of {@code package.json}, which {@code npm ci} installs.
 */
@QuarkusTest
class CalmExportTest {

    /** The seven kinds, a declared type, nestings in both layers, the four sorts of links, and the texts that are missing. */
    private static final String EVERY_KIND = """
    settings:
      node-types:
        service:
          label: Service
    application:
      elements:
        - kind: person
          id: customer
          name: Customer
          description: Buys
          relationships:
            - destination: retail.shop.web
              label: orders
              qualifiers: [tls, https]
              tags: { zone: public, auth: "" }
        - kind: solution
          id: retail
          name: ""
          elements:
            - kind: system
              id: shop
              name: Shop
              description: ""
              type: ""
              elements:
                - kind: container
                  id: web
                  type: service
                  relationships:
                    - destination: retail.shop.api
                      label: ""
                - kind: container
                  id: api
                  elements:
                    - kind: component
                      id: cart
                      description: Keeps the cart
    technology:
      elements:
        - kind: environment
          id: prod
          uses: [shared]
          relationships:
            - destination: shared
          elements:
            - kind: node
              id: vm
              applications: [retail.shop.web]
              relationships:
                - destination: prod.db
                  label: queries
            - kind: node
              id: db
        - kind: environment
          id: shared
    """;

    private static final String EVERY_KIND_AS_CALM = """
    {
      "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
      "nodes": [
        { "unique-id": "application:customer", "node-type": "person", "name": "Customer", "description": "Buys" },
        { "unique-id": "application:retail", "node-type": "solution", "name": "retail", "description": "retail" },
        { "unique-id": "application:retail.shop", "node-type": "system", "name": "Shop", "description": "Shop" },
        { "unique-id": "application:retail.shop.api", "node-type": "container", "name": "api", "description": "api" },
        {
          "unique-id": "application:retail.shop.api.cart",
          "node-type": "component",
          "name": "cart",
          "description": "Keeps the cart"
        },
        {
          "unique-id": "application:retail.shop.web",
          "node-type": "service",
          "name": "web",
          "description": "web",
          "metadata": { "kind": "container" }
        },
        { "unique-id": "technology:prod", "node-type": "environment", "name": "prod", "description": "prod" },
        { "unique-id": "technology:prod.db", "node-type": "node", "name": "db", "description": "db" },
        { "unique-id": "technology:prod.vm", "node-type": "node", "name": "vm", "description": "vm" },
        { "unique-id": "technology:shared", "node-type": "environment", "name": "shared", "description": "shared" }
      ],
      "relationships": [
        {
          "unique-id": "composed-of:[\\"application:retail\\",\\"application:retail.shop\\"]",
          "relationship-type": {
            "composed-of": { "container": "application:retail", "nodes": ["application:retail.shop"] }
          }
        },
        {
          "unique-id": "composed-of:[\\"application:retail.shop\\",\\"application:retail.shop.api\\"]",
          "relationship-type": {
            "composed-of": { "container": "application:retail.shop", "nodes": ["application:retail.shop.api"] }
          }
        },
        {
          "unique-id": "composed-of:[\\"application:retail.shop\\",\\"application:retail.shop.web\\"]",
          "relationship-type": {
            "composed-of": { "container": "application:retail.shop", "nodes": ["application:retail.shop.web"] }
          }
        },
        {
          "unique-id": "composed-of:[\\"application:retail.shop.api\\",\\"application:retail.shop.api.cart\\"]",
          "relationship-type": {
            "composed-of": { "container": "application:retail.shop.api", "nodes": ["application:retail.shop.api.cart"] }
          }
        },
        {
          "unique-id": "composed-of:[\\"technology:prod\\",\\"technology:prod.db\\"]",
          "relationship-type": { "composed-of": { "container": "technology:prod", "nodes": ["technology:prod.db"] } }
        },
        {
          "unique-id": "composed-of:[\\"technology:prod\\",\\"technology:prod.vm\\"]",
          "relationship-type": { "composed-of": { "container": "technology:prod", "nodes": ["technology:prod.vm"] } }
        },
        {
          "unique-id": "deployed-in:[\\"technology:prod.vm\\",\\"application:retail.shop.web\\"]",
          "relationship-type": {
            "deployed-in": { "container": "technology:prod.vm", "nodes": ["application:retail.shop.web"] }
          }
        },
        {
          "unique-id": "relationship:[\\"application:customer\\",\\"application:retail.shop.web\\",\\"orders\\",[\\"https\\",\\"tls\\"],{\\"auth\\":\\"\\",\\"zone\\":\\"public\\"}]",
          "relationship-type": {
            "connects": {
              "source": { "node": "application:customer" },
              "destination": { "node": "application:retail.shop.web" }
            }
          },
          "description": "orders",
          "metadata": { "qualifiers": ["https", "tls"], "tags": { "auth": null, "zone": "public" } }
        },
        {
          "unique-id": "relationship:[\\"application:retail.shop.web\\",\\"application:retail.shop.api\\",null,[],{}]",
          "relationship-type": {
            "connects": {
              "source": { "node": "application:retail.shop.web" },
              "destination": { "node": "application:retail.shop.api" }
            }
          }
        },
        {
          "unique-id": "relationship:[\\"technology:prod\\",\\"technology:shared\\",null,[],{}]",
          "relationship-type": {
            "connects": { "source": { "node": "technology:prod" }, "destination": { "node": "technology:shared" } }
          }
        },
        {
          "unique-id": "relationship:[\\"technology:prod.vm\\",\\"technology:prod.db\\",\\"queries\\",[],{}]",
          "relationship-type": {
            "connects": { "source": { "node": "technology:prod.vm" }, "destination": { "node": "technology:prod.db" } }
          },
          "description": "queries"
        },
        {
          "unique-id": "uses:[\\"technology:prod\\",\\"technology:shared\\"]",
          "relationship-type": {
            "connects": { "source": { "node": "technology:prod" }, "destination": { "node": "technology:shared" } }
          },
          "metadata": { "uses": true }
        }
      ]
    }
    """;

    private static final String ACCEPTED = """
    {
      "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
      "nodes": [
        { "unique-id": "application:shop", "node-type": "system", "name": "Shop", "description": "Sells" },
        { "unique-id": "application:bank", "node-type": "system", "name": "Bank", "description": "Pays" }
      ],
      "relationships": [
        {
          "unique-id": "shop-bank",
          "relationship-type": {
            "connects": { "source": { "node": "application:shop" }, "destination": { "node": "application:bank" } }
          }
        }
      ]
    }
    """;

    /** A timeline of one moment, with a date as its {@code valid-from}. */
    private static final String TIMELINE = """
    {
      "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
      "moments": [
        {
          "unique-id": "baseline",
          "node-type": "moment",
          "name": "Baseline",
          "description": "Baseline",
          "details": { "detailed-architecture": "baseline.architecture.json" },
          "valid-from": "2027-03-15"
        }
      ]
    }
    """;

    /** The shipped workspace files the official tool judges: a file the repository gains or loses is told here. */
    private static final List<String> SHIPPED = List.of(
        "docs/architecture/.archicode.yaml",
        "src/doc/examples/domain_application/.archicode.yaml",
        "src/doc/examples/domain_manifest_folders/.archicode.yaml",
        "src/doc/examples/domain_node_types/node-types.archicode.yaml",
        "src/doc/examples/domain_plateaus/.archicode.yaml",
        "src/doc/examples/domain_technology/.archicode.yaml",
        "src/doc/examples/domain_technology_map/.archicode.yaml",
        "src/doc/examples/domain_viewpoint_views/.archicode.yaml",
        "src/doc/examples/domain_workspace/.archicode.yaml",
        "src/doc/examples/facet_example_step_1/.archicode.yaml",
        "src/doc/examples/facet_example_step_2/.archicode.yaml",
        "src/doc/examples/facet_example_step_3/.archicode.yaml",
        "src/doc/examples/facet_example_step_4/.archicode.yaml",
        "src/test/resources/application-typed/twin/.archicode.yaml",
        "src/test/resources/application-typed/twin/twin-deep.archicode.yaml",
        "src/test/resources/application-typed/typed/typed-deep.archicode.yaml",
        "src/test/resources/application-typed/typed/typed.archicode.yaml",
        "src/test/resources/brightcart/layered/.archicode.yaml",
        "src/test/resources/calm/expected/.archicode.yaml",
        "src/test/resources/hyphen-ids/.archicode.yaml",
        "src/test/resources/likec4-expected/.archicode.yaml",
        "src/test/resources/node-types/node-types.archicode.yaml",
        "src/test/resources/plateau-comparison/.archicode.yaml",
        "src/test/resources/plateau-comparison/replaces/.archicode.yaml",
        "src/test/resources/plateau-state-hints/.archicode.yaml",
        "src/test/resources/plateau-state-tags/.archicode.yaml",
        "src/test/resources/replaces-large-pair/.archicode.yaml",
        "src/test/resources/split-relationships/.archicode.yaml",
        "src/test/resources/structurizr/expected/.archicode.yaml",
        "src/test/resources/technology-typed/twin/.archicode.yaml",
        "src/test/resources/technology-typed/typed/typed.archicode.yaml",
        "src/test/resources/viewpoint-kernel/workspace/.archicode.yaml",
        "src/test/workspaces/case_a.yaml",
        "src/test/workspaces/case_b.yaml",
        "src/test/workspaces/case_c.yaml",
        "src/test/workspaces/case_graph_dangling.yaml",
        "src/test/workspaces/case_graph_deployments.yaml",
        "src/test/workspaces/case_graph_deployments_dangling.yaml",
        "src/test/workspaces/case_graph_ok.yaml",
        "src/doc/examples/design_example_step_1/workspace_element.yaml (alone)",
        "src/doc/examples/design_example_step_1/workspace_relationship.yaml (alone)",
        "src/doc/examples/design_example_step_2/workspace_element.yaml (alone)",
        "src/doc/examples/design_example_step_2/workspace_refined.yaml (alone)",
        "src/doc/examples/design_example_step_2/workspace_relationship.yaml (alone)",
        "src/doc/examples/design_example_step_3/workspace_element.yaml (alone)",
        "src/doc/examples/design_example_step_3/workspace_refined.yaml (alone)",
        "src/doc/examples/design_example_step_3/workspace_relationship.yaml (alone)",
        "src/doc/examples/domain_configuration/default_formatters.yaml (alone)",
        "src/doc/examples/domain_configuration/default_settings.yaml (alone)",
        "src/doc/examples/domain_configuration/default_styles.yaml (alone)",
        "src/doc/examples/domain_node_types/node-types.archicode.yaml (alone)",
        "src/doc/examples/domain_workspace/default.yaml (alone)",
        "src/doc/examples/domain_workspace/empty.yaml (alone)",
        "archicode init"
    );

    /** Those, and the hard cases, that the export refuses, each with what it says. */
    private static final Map<String, String> REFUSED = Map.of(
        "src/test/workspaces/case_graph_dangling.yaml",
        "error: `sol.sys_b` has a relationship towards `sol.sys_missing`, which does not exist, at " +
            "`relationships[0].destination`\n",
        "src/test/workspaces/case_graph_deployments_dangling.yaml",
        "error: `env.node_a` hosts `sol.sys_missing`, which does not exist, at `applications[0]`\n",
        "a uses towards nothing",
        "error: `prod` uses `gone`, which does not exist, at `uses[0]`\n"
    );

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @Inject
    WorkspaceFactory workspaceFactory;

    @TempDir
    Path dir;

    /** A folder outside the one of the workspace. */
    @TempDir
    Path elsewhere;

    /** The official CALM tool, run by node from the file at {@code index}. It never skips: a missing tool is a failure. */
    record CalmTool(Path index) {
        CalmTool() {
            this(Path.of("node_modules/@finos/calm-cli/dist/index.js"));
        }

        /**
         * Fails, with the output of the tool, when it reports an error on the document; its warnings pass.
         * A file named {@code timeline.json} is judged as a timeline, any other as an architecture.
         */
        void accept(Path document) {
            accept(document, null);
        }

        /**
         * As {@link #accept(Path)}, for a document that names others by URL.
         *
         * @param mapping the file that maps URLs to local paths, or null
         */
        void accept(Path document, Path mapping) {
            assertTrue(Files.isRegularFile(index), "the official CALM tool is missing (" + index + "): run `npm ci`");
            val kind = "timeline.json".equals(document.getFileName().toString()) ? "--timeline" : "-a";
            val arguments = new ArrayList<>(List.of("validate", kind, document.toString(), "-f", "pretty"));
            if (mapping != null) {
                arguments.addAll(List.of("-u", mapping.toString()));
            }
            val said = judge(Path.of(""), arguments);
            assertEquals(0, said.required("exit").asInt(), said.required("output").asText());
        }

        /**
         * The errors the tool reports on a document, each as its code, its place and its message; its warnings are left
         * out. Empty when it writes no report, as when it cannot load the schema that the document names. A file whose name
         * ends with {@code timeline.json} is judged as a timeline, any other as an architecture.
         *
         * @param report the file the tool writes its report in, replaced if it is there
         * @param folder the folder the tool runs in, from which it reads the files that the document names
         */
        @SneakyThrows
        Optional<List<String>> errors(Path document, Path report, Path folder) {
            assertTrue(Files.isRegularFile(index), "the official CALM tool is missing (" + index + "): run `npm ci`");
            Files.deleteIfExists(report);
            val kind = document.getFileName().toString().endsWith("timeline.json") ? "--timeline" : "-a";
            judge(
                folder,
                List.of(
                    "validate",
                    kind,
                    document.toAbsolutePath().toString(),
                    "-f",
                    "json",
                    "-o",
                    report.toAbsolutePath().toString()
                )
            );
            if (!Files.exists(report)) {
                return Optional.empty();
            }
            val read = new ObjectMapper().readTree(report.toFile());
            val errors = new ArrayList<String>();
            for (val list : read) {
                for (val entry : list) {
                    if ("error".equals(entry.path("severity").asText())) {
                        errors.add(
                            String.join(
                                " | ",
                                entry.path("code").asText(),
                                entry.path("path").asText(),
                                entry.path("message").asText()
                            )
                        );
                    }
                }
            }
            // a report of another shape would show no error
            assertEquals(read.required("hasErrors").asBoolean(), !errors.isEmpty(), read.toString());
            return Optional.of(errors);
        }

        /** Writes the documentation site of an architecture in a folder; fails, with the output of the tool, if it cannot. */
        void docify(Path architecture, Path site) {
            run("docify", "-a", architecture.toString(), "-o", site.toString());
        }

        /** The process that judges for all the tests: it ends with them, when what it reads is closed. */
        private static Process judge;

        @SneakyThrows
        private JsonNode judge(Path folder, List<String> arguments) {
            val mapper = new ObjectMapper();
            synchronized (CalmTool.class) {
                if (judge == null) {
                    judge = new ProcessBuilder("node", "src/test/resources/calm/judge.mjs", index.toString())
                        .redirectError(ProcessBuilder.Redirect.INHERIT)
                        .start();
                }
                val question = mapper.writeValueAsString(
                    Map.of("cwd", folder.toAbsolutePath().toString(), "args", arguments)
                );
                judge.getOutputStream().write((question + "\n").getBytes(StandardCharsets.UTF_8));
                judge.getOutputStream().flush();
                val answer = judge.inputReader(StandardCharsets.UTF_8).readLine();
                assertNotNull(answer, "the official CALM tool stopped while it judged: " + arguments);
                return mapper.readTree(answer);
            }
        }

        @SneakyThrows
        private void run(String... arguments) {
            val command = new ArrayList<>(List.of("node", index.toString()));
            command.addAll(List.of(arguments));
            val process = new ProcessBuilder(command).redirectErrorStream(true).start();
            val output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.waitFor(), output);
        }
    }

    @SneakyThrows
    private Path write(String name, String content) {
        val file = dir.resolve(name);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, content);
    }

    /** Runs a command on the workspace of the folder, expecting it to succeed (it may warn), and returns what it printed. */
    private String succeeded(String... command) {
        return result(command).out();
    }

    /** As {@link #succeeded}, with what the command said on the error output too. */
    private CliHarness.Result result(String... command) {
        val args = new ArrayList<>(List.of("-w", dir.resolve(".archicode.yaml").toString()));
        args.addAll(List.of(command));
        val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
        assertEquals(0, result.exit(), result.err());
        return result;
    }

    /**
     * An expected document, in which the identifier of a link is written with its parts readable: they are hashed here, and
     * the relationships sorted again.
     */
    @SneakyThrows
    private static JsonNode calm(String text) {
        val document = (ObjectNode) new ObjectMapper().readTree(text);
        val links = new TreeMap<String, JsonNode>();
        for (val relationship : document.get("relationships")) {
            val readable = relationship.get("unique-id").asText();
            val colon = readable.indexOf(':');
            val hash = MessageDigest.getInstance("SHA-256").digest(
                readable.substring(colon + 1).getBytes(StandardCharsets.UTF_8)
            );
            val identifier = readable.substring(0, colon + 1) + HexFormat.of().formatHex(hash);
            links.put(identifier, ((ObjectNode) relationship).put("unique-id", identifier));
        }
        document.putArray("relationships").addAll(links.values());
        return document;
    }

    /** Every file below the folder of the workspace, by its path from there, with its bytes as text. */
    private Map<String, String> files() {
        return files(dir);
    }

    /** Every file below a folder, by its path from there, with its bytes as text. */
    @SneakyThrows
    private static Map<String, String> files(Path folder) {
        try (Stream<Path> paths = Files.walk(folder)) {
            val files = new LinkedHashMap<String, String>();
            for (val path : paths.filter(Files::isRegularFile).sorted().toList()) {
                files.put(
                    folder.relativize(path).toString().replace('\\', '/'),
                    Files.readString(path, StandardCharsets.ISO_8859_1)
                );
            }
            return files;
        }
    }

    @Test
    @SneakyThrows
    void shouldGiveEveryElementAndEveryLinkOfTheWorkspace() {
        write(".archicode.yaml", EVERY_KIND);

        val out = succeeded("export", "calm");

        val folder = dir.resolve("views-calm");
        assertEquals("wrote " + folder + "\n", out);
        val architecture = folder.resolve("architecture.json");
        val text = Files.readString(architecture);
        val mapper = new ObjectMapper();
        assertEquals(
            calm(EVERY_KIND_AS_CALM).toPrettyString(),
            mapper.readTree(text).toPrettyString(),
            "the whole document, nodes and relationships sorted by unique-id"
        );
        assertTrue(text.endsWith("}\n") && !text.contains("\r"), "line feeds only");
        // rules that others write name the identifiers, so one is here as it is written
        assertTrue(text.contains("\"uses:fcea596249edb17d11e1f894077bb96acc01fb87a24f54fdf1477a96d1e57d5f\""), text);
        new CalmTool().accept(architecture);
        new CalmTool().docify(architecture, elsewhere);
        try (Stream<Path> pages = Files.list(elsewhere.resolve("docs/relationships"))) {
            assertEquals(12, pages.count(), "a page for each link, of the four sorts");
        }
    }

    @Test
    @SneakyThrows
    void shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts() {
        // `shop` and its link hold all that CALM has no field for; `bank` and its link hold nothing of it
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  type: service
                  name: Shop
                  description: Sells
                  qualifiers: [b, a]
                  tags: { zone: public, critical: }
                  replaces: [old]
                  relationships:
                    - { destination: bank, label: pays, qualifiers: [https], tags: { auth: token } }
                - { kind: system, id: bank, name: Bank, description: Pays, relationships: [{ destination: shop }] }
            """
        );

        val result = result("export", "calm");

        assertEquals(
            """
            warning: `kind` kept only as metadata in CALM: 1
            warning: `qualifiers` kept only as metadata in CALM: 2
            warning: `tags` kept only as metadata in CALM: 2
            warning: `replaces` kept only as metadata in CALM: 1
            """,
            result.err()
        );
        val architecture = dir.resolve("views-calm/architecture.json");
        val mapper = new ObjectMapper();
        assertEquals(
            calm(
                """
                {
                  "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
                  "nodes": [
                    { "unique-id": "application:bank", "node-type": "system", "name": "Bank", "description": "Pays" },
                    {
                      "unique-id": "application:shop",
                      "node-type": "service",
                      "name": "Shop",
                      "description": "Sells",
                      "metadata": {
                        "kind": "system",
                        "qualifiers": ["a", "b"],
                        "tags": { "critical": null, "zone": "public" },
                        "replaces": ["old"]
                      }
                    }
                  ],
                  "relationships": [
                    {
                      "unique-id": "relationship:[\\"application:bank\\",\\"application:shop\\",null,[],{}]",
                      "relationship-type": {
                        "connects": {
                          "source": { "node": "application:bank" },
                          "destination": { "node": "application:shop" }
                        }
                      }
                    },
                    {
                      "unique-id": "relationship:[\\"application:shop\\",\\"application:bank\\",\\"pays\\",[\\"https\\"],{\\"auth\\":\\"token\\"}]",
                      "relationship-type": {
                        "connects": {
                          "source": { "node": "application:shop" },
                          "destination": { "node": "application:bank" }
                        }
                      },
                      "description": "pays",
                      "metadata": { "qualifiers": ["https"], "tags": { "auth": "token" } }
                    }
                  ]
                }
                """
            ).toPrettyString(),
            mapper.readTree(architecture.toFile()).toPrettyString()
        );
        new CalmTool().accept(architecture);
    }

    @Test
    @SneakyThrows
    void shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport() {
        // no import wrote this workspace: its tags are tags, whatever CALM names them
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  name: Shop
                  description: Sells
                  tags:
                    interfaces: '[{"unique-id":"https","port":443}]'
                    controls: audit
                    flows: checkout
                    adrs: adr-1
                    protocol: HTTPS
                    metadata: owner
                  relationships:
                    - destination: bank
                      label: pays
                      tags:
                        interfaces: https
                        controls: audit
                        flows: checkout
                        adrs: adr-1
                        protocol: HTTPS
                        metadata: owner
                - { kind: system, id: bank, name: Bank, description: Pays }
            """
        );

        val first = result("export", "calm");

        assertEquals("warning: `tags` kept only as metadata in CALM: 2\n", first.err());
        val folder = dir.resolve("views-calm");
        val document = Files.readString(folder.resolve("architecture.json"));
        assertEquals(
            calm(
                """
                {
                  "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
                  "nodes": [
                    { "unique-id": "application:bank", "node-type": "system", "name": "Bank", "description": "Pays" },
                    {
                      "unique-id": "application:shop",
                      "node-type": "system",
                      "name": "Shop",
                      "description": "Sells",
                      "metadata": {
                        "tags": {
                          "adrs": "adr-1",
                          "controls": "audit",
                          "flows": "checkout",
                          "interfaces": "[{\\"unique-id\\":\\"https\\",\\"port\\":443}]",
                          "metadata": "owner",
                          "protocol": "HTTPS"
                        }
                      }
                    }
                  ],
                  "relationships": [
                    {
                      "unique-id": "relationship:[\\"application:shop\\",\\"application:bank\\",\\"pays\\",[],{\\"adrs\\":\\"adr-1\\",\\"controls\\":\\"audit\\",\\"flows\\":\\"checkout\\",\\"interfaces\\":\\"https\\",\\"metadata\\":\\"owner\\",\\"protocol\\":\\"HTTPS\\"}]",
                      "relationship-type": {
                        "connects": {
                          "source": { "node": "application:shop" },
                          "destination": { "node": "application:bank" }
                        }
                      },
                      "description": "pays",
                      "metadata": {
                        "tags": {
                          "adrs": "adr-1",
                          "controls": "audit",
                          "flows": "checkout",
                          "interfaces": "https",
                          "metadata": "owner",
                          "protocol": "HTTPS"
                        }
                      }
                    }
                  ]
                }
                """
            ).toPrettyString(),
            new ObjectMapper().readTree(document).toPrettyString(),
            "the whole document: no field of CALM is made of a tag"
        );

        val second = result("export", "calm");

        assertEquals(first.err(), second.err());
        assertEquals(
            Map.of("architecture.json", document),
            files(folder),
            "the same document, and no other file, hidden ones included"
        );
    }

    @Test
    @SneakyThrows
    void shouldWriteNoEmptyTextInTheMetadata() {
        // a `replaces` is kept as written, whatever it is, without what is empty in it; `gone` has nothing left
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: deep
                  qualifiers: ["", a]
                  replaces: [old, "", { a: "" }, { b: [null, ""] }, [c, ""], 5]
                - { kind: system, id: gone, qualifiers: [""], replaces: [""] }
                - { kind: system, id: word, replaces: old }
            """
        );

        val said = result("export", "calm").err();

        // each empty text on its own, however deep: five of `deep`, two of `gone`
        assertTrue(said.endsWith("\nwarning: empty values not written in CALM: 7\n"), said);
        val metadata = new LinkedHashMap<String, String>();
        architecture("architecture.json")
            .get("nodes")
            .forEach(node -> metadata.put(node.get("unique-id").asText(), node.path("metadata").toString()));
        assertEquals(
            Map.of(
                "application:deep",
                "{\"qualifiers\":[\"a\"],\"replaces\":[\"old\",[\"c\"],5]}",
                "application:gone",
                "",
                "application:word",
                "{\"replaces\":\"old\"}"
            ),
            metadata
        );
    }

    @Test
    @SneakyThrows
    void shouldSayEachEmptyValueItDoesNotWrite() {
        // eight empty texts: six of `shop` and its link, two of `next`, whose patch has both written and read again. The
        // empty description is none of them, nor is what has nothing after its key, an empty list or map, a tag with no value
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  name: ""
                  description: ""
                  type: ""
                  qualifiers: [""]
                  tags: { note: "", critical: }
                  replaces: [""]
                  relationships: [{ destination: bank, label: "" }]
                - { kind: system, id: bank, name: Bank, description: Pays, type: , qualifiers: [], tags: {}, replaces: }
            """
        );
        writePlateau(
            "",
            "next",
            ", name: \"\", horizon: \"\", patches: [{ operator: SET, target: bank, field: description, value: Lends }]"
        );

        val result = result("export", "calm");

        assertEquals(
            """
            warning: elements with no description, the name is written in its place: 1
            warning: no description: application `shop`
            warning: plateaus with no description, the name is written in its place: 2
            warning: no description: plateau `baseline`
            warning: no description: plateau `next`
            warning: `tags` kept only as metadata in CALM: 1
            warning: empty values not written in CALM: 8
            """,
            result.err()
        );
        val baseline = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "nodes": [
            { "unique-id": "application:bank", "node-type": "system", "name": "Bank", "description": "Pays" },
            {
              "unique-id": "application:shop",
              "node-type": "system",
              "name": "shop",
              "description": "shop",
              "metadata": { "tags": { "critical": null, "note": null } }
            }
          ],
          "relationships": [
            {
              "unique-id": "relationship:[\\"application:shop\\",\\"application:bank\\",null,[],{}]",
              "relationship-type": {
                "connects": { "source": { "node": "application:shop" }, "destination": { "node": "application:bank" } }
              }
            }
          ]
        }
        """;
        assertEquals(calm(baseline), architecture("baseline.architecture.json"));
        assertEquals(calm(baseline.replace("Pays", "Lends")), architecture("next.architecture.json"));
        val moment = architecture("timeline.json").get("moments").get(1);
        assertEquals("next", moment.get("name").asText());
        assertFalse(moment.has("valid-from") || moment.has("metadata"), moment.toString());
        for (val document : List.of("baseline.architecture.json", "next.architecture.json", "timeline.json")) {
            val path = dir.resolve("views-calm").resolve(document);
            val text = Files.readString(path);
            assertFalse(text.contains("\"\""), text);
            new CalmTool().accept(path);
        }
    }

    /** Copies a shipped workspace into the folder of the test. */
    @SneakyThrows
    private void copy(Path source) {
        try (Stream<Path> paths = Files.walk(source)) {
            for (val path : paths.filter(Files::isRegularFile).toList()) {
                write(source.relativize(path).toString(), Files.readString(path));
            }
        }
    }

    /** The document written under this name in the default folder: an architecture, or the timeline. */
    @SneakyThrows
    private JsonNode architecture(String name) {
        return new ObjectMapper().readTree(dir.resolve("views-calm").resolve(name).toFile());
    }

    /** The nodes and the relationships of an architecture, each whole, after checking that no identifier is used twice. */
    private static Set<JsonNode> entries(JsonNode architecture) {
        val entries = new ArrayList<JsonNode>();
        architecture.get("nodes").forEach(entries::add);
        architecture.get("relationships").forEach(entries::add);
        val identifiers = entries
            .stream()
            .map(entry -> entry.get("unique-id").asText())
            .toList();
        assertEquals(new HashSet<>(identifiers).size(), identifiers.size(), "used twice: " + identifiers);
        return new HashSet<>(entries);
    }

    /** Each relationship of an architecture as the sort of its link and its two ends, the holder or the source first. */
    private static List<String> links(JsonNode architecture) {
        val links = new ArrayList<String>();
        architecture.get("relationships").forEach(relationship -> links.add(link(relationship)));
        links.sort(null);
        return links;
    }

    /** A relationship as the sort of its link and its two ends, the holder or the source first. */
    private static String link(JsonNode relationship) {
        val identifier = relationship.get("unique-id").asText();
        val sort = identifier.substring(0, identifier.indexOf(':'));
        val type = relationship.get("relationship-type");
        if (type.has("connects")) {
            val connects = type.get("connects");
            return (
                sort +
                " " +
                connects.get("source").get("node").asText() +
                " " +
                connects.get("destination").get("node").asText()
            );
        }
        val held = type.elements().next();
        return sort + " " + held.get("container").asText() + " " + held.get("nodes").get(0).asText();
    }

    @Test
    void shouldWriteOneArchitectureForEveryPlateau() {
        copy(Path.of("src/test/resources/brightcart/layered"));
        // neither of the two may take anything away: a plateau chosen by default, and a facet that removes elements
        val settings = files().get(".archicode.yaml");
        val changed = settings.replace("settings:\n", "settings:\n  current: \"inhouse\"\n").replace(
            "    customs:\n",
            """
                customs:
                  - name: "no-customer"
                    actions:
                      - operator: REMOVE
                        json-path: "$.application..elements[?(@.id == 'customer')]"
            """
        );
        assertTrue(changed.contains("current: \"inhouse\"") && changed.contains("no-customer"), changed);
        write(".archicode.yaml", changed);
        val written = files();

        assertEquals("wrote " + dir.resolve("views-calm") + "\n", succeeded("export", "calm"));

        val after = files();
        written.forEach((file, bytes) -> assertEquals(bytes, after.remove(file), file));
        val plateaus = List.of("baseline", "inhouse", "marketplace", "saas");
        assertEquals(
            Stream.concat(
                plateaus.stream().map(plateau -> "views-calm/" + plateau + ".architecture.json"),
                Stream.of("views-calm/timeline.json")
            ).toList(),
            List.copyOf(after.keySet())
        );
        for (val plateau : plateaus) {
            val graph = GetGraphQuery.buildGraph(
                workspaceFactory.create(dir.resolve(".archicode.yaml"), null, plateau)
            );
            val nodes = new TreeSet<String>();
            val links = new ArrayList<String>();
            for (val entry : graph.getElements()) {
                val layer = entry.getLayer().name().toLowerCase(Locale.ROOT) + ":";
                val node = layer + entry.getReference();
                nodes.add(node);
                if (entry.getReference().contains(".")) {
                    links.add("composed-of " + node.substring(0, node.lastIndexOf('.')) + " " + node);
                }
                if (NodeKinds.usesElements(entry.getElement().getKind())) {
                    entry
                        .getElement()
                        .getUses()
                        .forEach(used -> links.add("uses " + node + " " + layer + used));
                }
            }
            for (val relationship : graph.getRelationships()) {
                val layer = relationship.getLayer().name().toLowerCase(Locale.ROOT) + ":";
                links.add(
                    "relationship " +
                        layer +
                        relationship.getSource() +
                        " " +
                        layer +
                        relationship.getRelationship().getDestination()
                );
            }
            for (val deployment : graph.getDeployments()) {
                links.add(
                    "deployed-in technology:" + deployment.getNode() + " application:" + deployment.getApplication()
                );
            }
            links.sort(null);

            val architecture = architecture(plateau + ".architecture.json");
            entries(architecture);
            val identifiers = new TreeSet<String>();
            architecture.get("nodes").forEach(node -> identifiers.add(node.get("unique-id").asText()));
            assertEquals(nodes, identifiers, plateau);
            assertTrue(identifiers.contains("application:customer"), "no facet is applied: " + plateau);
            assertEquals(links, links(architecture), plateau);
            new CalmTool().accept(dir.resolve("views-calm/" + plateau + ".architecture.json"));
        }
    }

    @Test
    @SneakyThrows
    void shouldMakeTheSameIdentifiersWhateverElseIsThere() {
        // the ids of the four elements would confuse two links whose ends are joined with `>`
        val odd = List.of(
            "- { kind: system, id: a, relationships: [{ destination: \"b>application:c\" }] }",
            "- { kind: system, id: \"a>application:b\", relationships: [{ destination: c }] }",
            "- { kind: system, id: \"b>application:c\" }",
            "- { kind: system, id: c }"
        );
        val header = "header: { kind: \"archicode.morin.io/system\", version: \"1\" }\n";
        write(".archicode.yaml", "application:\n  elements:\n    " + String.join("\n    ", odd) + "\n");
        val first = write(
            "manifests/shop.yaml",
            header +
                """
                content:
                  id: shop
                  elements:
                    - kind: container
                      id: web
                      relationships:
                        - { destination: shop.api, qualifiers: ["a,b"] }
                        - { destination: shop.api, qualifiers: [a, b] }
                        - { destination: shop.api, tags: { zone: public, tier: front } }
                        - { destination: shop.api, label: "" }
                        - { destination: shop.api }
                    - kind: container
                      id: api
                """
        );
        succeeded("export", "calm");
        val alone = architecture("architecture.json");
        assertEquals(7, alone.get("nodes").size(), alone.toString());
        // two nestings, the two links of the odd ids, and four from web to api: an empty label is no label
        assertEquals(8, alone.get("relationships").size(), alone.toString());

        // the same things, in other files and in another order, among others; then one plateau more
        val reversed = new ArrayList<>(odd);
        Collections.reverse(reversed);
        write(".archicode.yaml", "application:\n  elements:\n    " + String.join("\n    ", reversed) + "\n");
        Files.delete(first);
        write(
            "manifests/z-store.yaml",
            header +
                """
                content:
                  id: shop
                  elements:
                    - kind: container
                      id: api
                    - kind: container
                      id: web
                      relationships:
                        - { destination: shop.api }
                        - { destination: shop.api, tags: { tier: front, zone: public } }
                        - { destination: shop.api, qualifiers: [b, a] }
                        - { destination: shop.api, qualifiers: ["a,b"] }
                """
        );
        // `bank.api` is the twin of `shop.api`: nothing but its holder tells them apart
        write(
            "manifests/bank.yaml",
            header +
                """
                content:
                  id: bank
                  relationships: [{ destination: shop }]
                  elements: [{ kind: container, id: api }]
                """
        );
        write(
            "manifests/later.yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1", plateau: next }
            content:
              id: later
              relationships: [{ destination: bank }]
            """
        );
        succeeded("export", "calm");

        val baseline = entries(architecture("baseline.architecture.json"));
        val next = entries(architecture("next.architecture.json"));
        assertTrue(baseline.containsAll(entries(alone)), baseline.toString());
        assertEquals(entries(alone).size() + 4, baseline.size(), "bank, bank.api and their two links");
        assertTrue(next.containsAll(baseline), next.toString());
        assertEquals(baseline.size() + 2, next.size(), "later and its link");

        // a plateau with a patch writes its elements and reads them back: a tag with no value comes back, and the link
        // that has it is not taken for the one that differs by that tag only
        write(
            "manifests/tagged.yaml",
            header +
                """
                content:
                  id: tagged
                  relationships:
                    - { destination: bank, tags: { critical: , zone: "" } }
                    - { destination: bank, tags: { zone: "" } }
                """
        );
        write(
            "manifests/next.yaml",
            """
            header: { kind: "archicode.morin.io/plateau", version: "1" }
            content: { id: next, patches: [{ operator: SET, target: bank, field: name, value: Bank }] }
            """
        );
        succeeded("export", "calm");

        val unpatched = architecture("baseline.architecture.json");
        val patched = architecture("next.architecture.json");
        assertTrue(patched.toString().contains("\"name\":\"Bank\""), "the patch is applied: " + patched);
        assertEquals(2, taggedLinks(unpatched).size(), unpatched.toString());
        assertEquals(taggedLinks(unpatched), taggedLinks(patched));
    }

    /** The relationships that start at {@code tagged}, each whole. */
    private static List<JsonNode> taggedLinks(JsonNode architecture) {
        val links = new ArrayList<JsonNode>();
        for (val relationship : architecture.get("relationships")) {
            if ("application:tagged".equals(relationship.at("/relationship-type/connects/source/node").asText())) {
                links.add(relationship);
            }
        }
        return links;
    }

    @Test
    @SneakyThrows
    void shouldNameCalm14InEveryDocumentAndInItsHelp() {
        write(".archicode.yaml", "");
        write(
            "manifests/shop.yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\" }\ncontent: { id: shop }\n"
        );
        succeeded("export", "calm");
        write(
            "manifests/bank.yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\", plateau: next }\ncontent: { id: bank }\n"
        );
        succeeded("export", "calm");

        // the file of the first run, with no plateau, stays beside those of the two plateaus and their timeline
        val architectureSchema = "https://calm.finos.org/release/1.4/meta/calm.json";
        val schemas = new TreeMap<>(
            Map.of(
                "architecture.json",
                architectureSchema,
                "baseline.architecture.json",
                architectureSchema,
                "next.architecture.json",
                architectureSchema,
                "timeline.json",
                "https://calm.finos.org/release/1.4/meta/calm-timeline.json"
            )
        );
        try (Stream<Path> paths = Files.list(dir.resolve("views-calm"))) {
            assertEquals(
                List.copyOf(schemas.keySet()),
                paths
                    .map(path -> path.getFileName().toString())
                    .sorted()
                    .toList()
            );
        }
        schemas.forEach((document, schema) ->
            assertEquals(schema, architecture(document).path("$schema").asText(), document)
        );

        val help = succeeded("export", "calm", "--help").replaceAll("\\s+", " ");
        assertTrue(help.contains("CALM 1.4 is the version aimed at"), help);
    }

    /** A manifest that adds one system to a plateau, in a file named after it. */
    private void writeSystem(String id, String plateau) {
        write(
            "manifests/" + id + ".yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1", plateau: %s }
            content: { id: %s }
            """.formatted(plateau, id)
        );
    }

    @Test
    @SneakyThrows
    void shouldGiveEveryPlateauAndTheirTreeAsATimeline() {
        write(".archicode.yaml", "application:\n  elements:\n    - { kind: system, id: shop }\n");
        // `next` has a name, `after` an empty one, `other` none, and `solo` has no manifest of its own
        for (val content : List.of(
            "{ id: next, name: Later }",
            "{ id: after, name: \"\", override: next }",
            "{ id: other, override: baseline }"
        )) {
            write(
                "manifests/plateau-" + content.substring(6, content.indexOf(',')) + ".yaml",
                "header: { kind: \"archicode.morin.io/plateau\", version: \"1\" }\ncontent: " + content + "\n"
            );
        }
        writeSystem("mail", "next");
        writeSystem("cart", "after");
        writeSystem("crm", "other");
        writeSystem("bank", "solo");

        succeeded("export", "calm");

        val mapper = new ObjectMapper();
        val timeline = architecture("timeline.json");
        assertEquals(
            mapper
                .readTree(
                    """
                    {
                      "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
                      "moments": [
                        {
                          "unique-id": "baseline",
                          "node-type": "moment",
                          "name": "baseline",
                          "description": "baseline",
                          "details": { "detailed-architecture": "baseline.architecture.json" }
                        },
                        {
                          "unique-id": "next",
                          "node-type": "moment",
                          "name": "Later",
                          "description": "Later",
                          "details": { "detailed-architecture": "next.architecture.json" },
                          "predecessor": "baseline"
                        },
                        {
                          "unique-id": "after",
                          "node-type": "moment",
                          "name": "after",
                          "description": "after",
                          "details": { "detailed-architecture": "after.architecture.json" },
                          "predecessor": "next"
                        },
                        {
                          "unique-id": "other",
                          "node-type": "moment",
                          "name": "other",
                          "description": "other",
                          "details": { "detailed-architecture": "other.architecture.json" },
                          "predecessor": "baseline"
                        },
                        {
                          "unique-id": "solo",
                          "node-type": "moment",
                          "name": "solo",
                          "description": "solo",
                          "details": { "detailed-architecture": "solo.architecture.json" },
                          "predecessor": "baseline"
                        }
                      ]
                    }
                    """
                )
                .toPrettyString(),
            timeline.toPrettyString()
        );
        val elements = new LinkedHashMap<String, Set<String>>();
        for (val moment : timeline.get("moments")) {
            val architecture = architecture(moment.get("details").get("detailed-architecture").asText());
            elements.put(moment.get("unique-id").asText(), nodeTypes(architecture).keySet());
        }
        assertEquals(
            Map.of(
                "baseline",
                Set.of("application:shop"),
                "next",
                Set.of("application:shop", "application:mail"),
                "after",
                Set.of("application:shop", "application:mail", "application:cart"),
                "other",
                Set.of("application:shop", "application:crm"),
                "solo",
                Set.of("application:shop", "application:bank")
            ),
            elements
        );
    }

    @Test
    @SneakyThrows
    void shouldWriteATimelineOnlyForAWorkspaceWithPlateaus() {
        write(".archicode.yaml", "");
        writeSystem("shop", "baseline");

        succeeded("export", "calm");

        val moments = architecture("timeline.json").get("moments");
        assertEquals(1, moments.size(), moments.toString());
        assertEquals("baseline", moments.get(0).get("unique-id").asText());
        assertFalse(moments.get(0).has("predecessor"), moments.toString());

        write(
            "manifests/shop.yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\" }\ncontent: { id: shop }\n"
        );
        succeeded("export", "calm", "-o", elsewhere.toString());

        assertEquals(Set.of("architecture.json"), files(elsewhere).keySet());
    }

    /**
     * A manifest of kind {@code plateau} in the workspace of {@code folder} ({@code ""} or one that ends with {@code /}),
     * whose content is the id followed by {@code keys}.
     */
    private void writePlateau(String folder, String id, String keys) {
        write(
            folder + "manifests/plateau-" + id + ".yaml",
            "header: { kind: \"archicode.morin.io/plateau\", version: \"1\" }\ncontent: { id: " + id + keys + " }\n"
        );
    }

    /**
     * A workspace whose day dates run against its tree: between siblings, and {@code c} dated earlier than {@code a},
     * which it overrides. Returns its {@code .archicode.yaml}.
     */
    private Path writeDatesAgainstTheTree(String folder) {
        writePlateau(folder, "a", ", horizon: \"2028-01-01\"");
        writePlateau(folder, "b", ", horizon: \"2027-01-01\"");
        writePlateau(folder, "c", ", horizon: \"2027-01-01\", override: a");
        writePlateau(folder, "d", "");
        writePlateau(folder, "e", ", horizon: \"2026-01-01\"");
        return write(folder + ".archicode.yaml", "");
    }

    @Test
    @SneakyThrows
    void shouldListTheDatedPlateausInTheOrderOfTheirDates() {
        writeDatesAgainstTheTree("");

        val result = result("export", "calm");

        // each moment as its id, its predecessor and its date
        val moments = new ArrayList<String>();
        for (val moment : architecture("timeline.json").get("moments")) {
            moments.add(
                moment.path("unique-id").asText() +
                    " " +
                    moment.path("predecessor").asText("-") +
                    " " +
                    moment.path("valid-from").asText("-")
            );
        }
        assertEquals(
            List.of(
                "baseline - -",
                "e baseline 2026-01-01",
                "c a 2027-01-01",
                "b baseline 2027-01-01",
                "d baseline -",
                "a baseline 2028-01-01"
            ),
            moments
        );
        // the load warns of `c` first; the lines of the export keep the order of `plateau list`, not that of the moments
        assertEquals(
            """
            warning: the horizon `2027-01-01` of the plateau `c` is earlier than the horizon `2028-01-01` of the plateau it overrides, `a`
            warning: plateaus with no description, the name is written in its place: 6
            warning: no description: plateau `baseline`
            warning: no description: plateau `a`
            warning: no description: plateau `c`
            warning: no description: plateau `b`
            warning: no description: plateau `d`
            warning: no description: plateau `e`
            """,
            result.err()
        );
    }

    @Test
    @SneakyThrows
    void shouldKeepAHorizonThatIsNoDateAsTextAndSayIt() {
        write(".archicode.yaml", "");
        writePlateau("", "day", ", horizon: \"2027-03-15\"");
        writePlateau("", "noday", ", horizon: \"2027-02-30\"");
        writePlateau("", "year", ", horizon: \"2027\"");
        writePlateau("", "quarter", ", horizon: \"2027-Q1\"");
        writePlateau("", "words", ", horizon: \"some day\"");
        writePlateau("", "empty", ", name: \"\", horizon: \"\"");
        writePlateau("", "none", "");

        val result = result("export", "calm");

        // what each moment has of a horizon, and its name and description
        val horizons = new LinkedHashMap<String, String>();
        val names = new LinkedHashMap<String, String>();
        for (val moment : architecture("timeline.json").get("moments")) {
            val id = moment.get("unique-id").asText();
            names.put(id, moment.get("name").asText() + " " + moment.get("description").asText());
            horizons.put(id, ((ObjectNode) moment).retain("valid-from", "metadata").toString());
        }
        assertEquals(
            Map.of(
                "baseline",
                "{}",
                "day",
                "{\"valid-from\":\"2027-03-15\"}",
                "noday",
                "{\"metadata\":{\"horizon\":\"2027-02-30\"}}",
                "year",
                "{\"metadata\":{\"horizon\":\"2027\"}}",
                "quarter",
                "{\"metadata\":{\"horizon\":\"2027-Q1\"}}",
                "words",
                "{\"metadata\":{\"horizon\":\"some day\"}}",
                "empty",
                "{}",
                "none",
                "{}"
            ),
            horizons
        );
        assertEquals("empty empty", names.get("empty"));
        assertEquals(
            """
            warning: plateaus with no description, the name is written in its place: 8
            warning: no description: plateau `baseline`
            warning: no description: plateau `day`
            warning: no description: plateau `empty`
            warning: no description: plateau `noday`
            warning: no description: plateau `none`
            warning: no description: plateau `quarter`
            warning: no description: plateau `words`
            warning: no description: plateau `year`
            warning: horizons that are not dates, kept as text in the metadata of their moment: 4
            warning: empty values not written in CALM: 2
            """,
            result.err()
        );
    }

    /** A manifest that declares the plateau {@code next}, with a name and a horizon that no architecture takes. */
    private void writeNextPlateau() {
        write(
            "manifests/next.yaml",
            """
            header: { kind: "archicode.morin.io/plateau", version: "1" }
            content: { id: next, name: Later, horizon: "2027-Q1" }
            """
        );
    }

    @Test
    @SneakyThrows
    void shouldPutTheNameForAMissingDescriptionAndSayIt() {
        // `shop` is a reference of both layers; `crm` lacks a name only; `mail` is in one plateau, the others in two
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - { kind: person, id: customer, relationships: [{ destination: shop }] }
                - { kind: system, id: shop, name: Shop }
                - { kind: system, id: bank, name: Bank, description: "" }
                - { kind: system, id: crm, description: Keeps the customers }
            technology:
              elements:
                - { kind: environment, id: shop }
            """
        );
        writeNextPlateau();
        write(
            "manifests/mail.yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1", plateau: next }
            content: { id: mail }
            """
        );

        val result = result("export", "calm");

        assertEquals(
            """
            warning: elements with no description, the name is written in its place: 5
            warning: no description: application `bank`
            warning: no description: application `customer`
            warning: no description: application `mail`
            warning: no description: application `shop`
            warning: no description: technology `shop`
            warning: plateaus with no description, the name is written in its place: 2
            warning: no description: plateau `baseline`
            warning: no description: plateau `next`
            warning: horizons that are not dates, kept as text in the metadata of their moment: 1
            """,
            result.err()
        );
        val mapper = new ObjectMapper();
        assertEquals(
            mapper
                .readTree(
                    """
                    {
                      "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json",
                      "moments": [
                        {
                          "unique-id": "baseline",
                          "node-type": "moment",
                          "name": "baseline",
                          "description": "baseline",
                          "details": { "detailed-architecture": "baseline.architecture.json" }
                        },
                        {
                          "unique-id": "next",
                          "node-type": "moment",
                          "name": "Later",
                          "description": "Later",
                          "details": { "detailed-architecture": "next.architecture.json" },
                          "predecessor": "baseline",
                          "metadata": { "horizon": "2027-Q1" }
                        }
                      ]
                    }
                    """
                )
                .toPrettyString(),
            architecture("timeline.json").toPrettyString()
        );
        val baseline = """
        {
          "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
          "nodes": [
            { "unique-id": "application:bank", "node-type": "system", "name": "Bank", "description": "Bank" },
            { "unique-id": "application:crm", "node-type": "system", "name": "crm", "description": "Keeps the customers" },
            { "unique-id": "application:customer", "node-type": "person", "name": "customer", "description": "customer" },
            { "unique-id": "application:shop", "node-type": "system", "name": "Shop", "description": "Shop" },
            { "unique-id": "technology:shop", "node-type": "environment", "name": "shop", "description": "shop" }
          ],
          "relationships": [
            {
              "unique-id": "relationship:[\\"application:customer\\",\\"application:shop\\",null,[],{}]",
              "relationship-type": {
                "connects": { "source": { "node": "application:customer" }, "destination": { "node": "application:shop" } }
              }
            }
          ]
        }
        """;
        val next = baseline.replace(
            "{ \"unique-id\": \"application:shop\"",
            """
            { "unique-id": "application:mail", "node-type": "system", "name": "mail", "description": "mail" },
            { "unique-id": "application:shop\""""
        );
        assertEquals(calm(baseline), architecture("baseline.architecture.json"));
        assertEquals(calm(next), architecture("next.architecture.json"));
    }

    @Test
    void shouldGiveTheKindToAnActorThatHoldsAndSayIt() {
        // `desk` and `kiosk` hold in both plateaus, `stall` in `next` only, `clerk` in none
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: desk
                  type: actor
                  description: Sells
                  elements: [{ kind: container, id: till, description: Counts }]
                - { kind: system, id: stall, type: actor, description: Waits }
                - { kind: person, id: clerk, type: actor, description: Serves }
            technology:
              elements:
                - kind: environment
                  id: prod
                  description: Live
                  elements:
                    - { kind: node, id: kiosk, type: actor, description: Stands, applications: [desk.till] }
            """
        );
        writeNextPlateau();
        write(
            "manifests/queue.yaml",
            """
            header: { kind: "archicode.morin.io/container", version: "1", parent: stall, plateau: next }
            content: { id: queue, description: Queues }
            """
        );

        val result = result("export", "calm");

        assertEquals(
            """
            warning: the type `actor` of application `desk` is written `system`: CALM lets no actor hold or host
            warning: the type `actor` of application `stall` is written `system`: CALM lets no actor hold or host
            warning: the type `actor` of technology `prod.kiosk` is written `node`: CALM lets no actor hold or host
            warning: plateaus with no description, the name is written in its place: 2
            warning: no description: plateau `baseline`
            warning: no description: plateau `next`
            warning: horizons that are not dates, kept as text in the metadata of their moment: 1
            warning: `kind` kept only as metadata in CALM: 2
            """,
            result.err()
        );
        val baseline = new LinkedHashMap<>(
            Map.of(
                "application:clerk",
                "actor",
                "application:desk",
                "system",
                "application:desk.till",
                "container",
                "application:stall",
                "actor",
                "technology:prod",
                "environment",
                "technology:prod.kiosk",
                "node"
            )
        );
        assertEquals(baseline, nodeTypes(architecture("baseline.architecture.json")));
        val next = new LinkedHashMap<>(baseline);
        next.put("application:stall", "system");
        next.put("application:stall.queue", "container");
        assertEquals(next, nodeTypes(architecture("next.architecture.json")));
        new CalmTool().accept(dir.resolve("views-calm/baseline.architecture.json"));
        new CalmTool().accept(dir.resolve("views-calm/next.architecture.json"));
    }

    /** The node type of each node, by its identifier. */
    private static Map<String, String> nodeTypes(JsonNode architecture) {
        val types = new LinkedHashMap<String, String>();
        architecture
            .get("nodes")
            .forEach(node -> types.put(node.get("unique-id").asText(), node.get("node-type").asText()));
        return types;
    }

    @Test
    @SneakyThrows
    void shouldCountWhatItLeavesOutOrWeakensOnce() {
        // `shop` and its qualifier are in both plateaus, the view `all` is declared twice, and the composite style is
        // written with the values it has by default; what is written empty counts for nothing
        write(
            ".archicode.yaml",
            """
            settings:
              name:
              facets:
                customs: []
            styles:
              composite: { background-color: transparent, line-color: darkgray, line-style: 5, font-style: normal }
            formatters: {}
            application:
              elements:
                - { kind: system, id: shop, description: Sells, qualifiers: [https] }
            views:
              - { id: all, viewpoint: overview, properties: { element: shop } }
            """
        );
        write(
            "manifests/all.yaml",
            """
            header: { kind: "archicode.morin.io/view", version: "1" }
            content: { id: all, viewpoint: detailed, properties: { element: shop } }
            """
        );
        writePlateau("", "next", ", patches: [{ operator: SET, target: shop, field: description, value: Lends }]");
        write(
            "manifests/bank.yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1", plateau: next }
            content: { id: bank, description: Pays }
            """
        );

        val result = result("export", "calm");

        assertEquals(
            """
            warning: plateaus with no description, the name is written in its place: 2
            warning: no description: plateau `baseline`
            warning: no description: plateau `next`
            warning: views left out of CALM: 1
            warning: styles left out of CALM: 1
            warning: `qualifiers` kept only as metadata in CALM: 1
            """,
            result.err()
        );

        // then one kind after the other, each counted as what the author wrote: two stories, five styles, three
        // formatters, two facets and ten settings; the folders of the views and of the manifests are none
        write(
            ".archicode.yaml",
            """
            settings:
              name: Shop
              current: next
              manifests: { paths: [manifests] }
              relationships: { default-synthetic-label: uses }
              node-types: { service: { label: Service }, queue: { label: Queue } }
              views:
                path: views
                labels: { overview: All }
                properties: { overview: { wrap: 1 }, deep: {} , detailed: { wrap: 2 } }
              facets:
                global-enabled: true
                directory-name-template: "%s-%s"
                customs:
                  - { name: a, actions: [] }
                  - { name: b }
            styles:
              atomic: { line-color: red }
              composite: { line-color: red }
              by-qualifiers: { https: { line-color: red }, tls: { line-color: red }, none: {} }
              by-tags: { zone: { line-color: red } }
            formatters:
              atomic: { name: "%s" }
              composite: { name: "%s" }
              link: { label: "%s" }
            application:
              elements:
                - { kind: system, id: shop, description: Sells }
            stories:
              - { id: tour, steps: [] }
              - { id: visit, steps: [] }
            """
        );
        Files.delete(dir.resolve("manifests/all.yaml"));

        val said = result("export", "calm").err();

        assertTrue(
            said.endsWith(
                """
                warning: stories left out of CALM: 2
                warning: styles left out of CALM: 5
                warning: formatters left out of CALM: 3
                warning: facets left out of CALM: 2
                warning: settings left out of CALM: 10
                """
            ),
            said
        );
        assertFalse(said.contains("views left out"), said);
    }

    @Test
    @SneakyThrows
    void shouldGiveNoWarningForAPlainWorkspace() {
        write(
            ".archicode.yaml",
            """
            settings:
              manifests: { paths: [manifests] }
              views: { path: drawings }
            application:
              elements:
                - kind: person
                  id: customer
                  name: Customer
                  description: Buys
                  relationships: [{ destination: shop.web, label: orders }]
                - { kind: system, id: shop, name: Shop, description: Sells }
            technology:
              elements:
                - kind: environment
                  id: prod
                  name: Production
                  description: Live
                  elements: [{ kind: node, id: vm, name: Server, description: Runs, applications: [shop.web] }]
            """
        );
        write(
            "manifests/web.yaml",
            """
            header: { kind: "archicode.morin.io/container", version: "1", parent: shop }
            content: { id: web, name: Web, description: Serves }
            """
        );

        val result = result("export", "calm");

        assertEquals("", result.err());
        val labelled = new ArrayList<String>();
        for (val relationship : new ObjectMapper()
            .readTree(dir.resolve("drawings-calm/architecture.json").toFile())
            .get("relationships")) {
            if (relationship.has("description")) {
                labelled.add(relationship.get("description").asText());
            }
        }
        assertEquals(List.of("orders"), labelled);
    }

    /**
     * Runs the export on the workspace of a folder, {@code ""} or one that ends with {@code /}, expecting it to succeed,
     * and returns what it said on the error output.
     */
    private String said(String folder) {
        val result = CliHarness.run(
            factory,
            errorOutput,
            "-w",
            dir.resolve(folder + ".archicode.yaml").toString(),
            "export",
            "calm"
        );
        assertEquals(0, result.exit(), result.err());
        return result.err();
    }

    /**
     * Each key the program reads, as {@code class.key}, by what {@code export calm} does with it. A key that a class gains
     * fails the test until it is here: carried into a CALM field; weakened, kept as metadata, and said; left out, and said;
     * or one that only shapes the loading, whose whole effect is found in the documents. The keys inside a view, a story,
     * a style, a formatter, a facet or a node type are under a key that is left out. The groups of the styles and of the
     * formatters are listed too: they are counted one by one, so a new one would not be said by itself.
     */
    private static final Map<String, String> FATES = Map.of(
        "carried",
        """
        Workspace.application Workspace.technology Application.elements Technology.elements Manifest.content
        Node.id Node.type Node.name Node.description Node.relationships Node.elements Node.applications
        Relationship.destination Relationship.label Plateau.id Plateau.name Plateau.override
        ManifestKind.component ManifestKind.container ManifestKind.person ManifestKind.solution ManifestKind.system
        ManifestKind.environment ManifestKind.node ManifestKind.plateau
        """,
        // `kind` is the node type unless a `type` is, `horizon` the date of its moment when it is one, and `uses` a link that
        // only its metadata tells from a relationship
        "weakened",
        """
        Node.kind Node.qualifiers Node.tags Node.replaces Node.uses Relationship.qualifiers Relationship.qualifier
        Relationship.tags Plateau.horizon
        """,
        "left out",
        """
        Workspace.views Workspace.view Workspace.stories Workspace.story Workspace.styles Workspace.formatters
        Settings.name Settings.current Settings.relationships Settings.facets Settings.node-types
        Relationships.default-synthetic-label Views.labels Views.properties
        Facets.global-enabled Facets.directory-name-template Facets.customs
        Styles.atomic Styles.composite Styles.by-qualifiers Styles.by-tags
        Formatters.atomic Formatters.composite Formatters.link
        ManifestKind.view ManifestKind.story
        """,
        "only loading",
        """
        Workspace.settings Settings.manifests Manifests.paths Settings.views Views.path
        Manifest.header Header.kind Header.version Header.parent Header.plateau
        Plateau.patches Patch.operator Patch.target Patch.layer Patch.json-path Patch.expect Patch.field Patch.where
        Patch.value Where.destination Where.label
        """
    );

    /** The keys that the reader of a class lists when it refuses one it does not know, hidden from a schema or not. */
    private static Stream<String> keysRead(Class<?> type, String yaml) {
        val reader = new MapperFactory()
            .create(MapperFormat.YAML)
            .readerFor(type)
            .withAttribute(NodeDeserializer.LAYER, NodeDeserializer.ANY);
        val refusal = assertThrows(UnrecognizedPropertyException.class, () -> reader.readValue(yaml));
        return refusal
            .getKnownPropertyIds()
            .stream()
            .map(String::valueOf)
            .filter(key -> !key.startsWith("$"))
            .map(key -> type.getSimpleName() + "." + key);
    }

    /** Every key the program reads from the workspace file and the manifests, taken from the classes it reads them into. */
    private static Set<String> keysRead() {
        val keys = new TreeSet<String>();
        Stream.of(
            Workspace.class,
            Settings.class,
            Settings.Manifests.class,
            Settings.Relationships.class,
            Settings.Views.class,
            Settings.Facets.class,
            Styles.class,
            Formatters.class,
            Manifest.class,
            Manifest.Header.class,
            Application.class,
            Technology.class,
            Relationship.class,
            Plateau.class,
            Patch.class,
            Patch.Where.class
        ).forEach(type -> keysRead(type, "{ zzz: 1 }").forEach(keys::add));
        NodeKinds.kinds()
            .keySet()
            .forEach(kind -> keysRead(Node.class, "{ kind: " + kind + ", zzz: 1 }").forEach(keys::add));
        // the reader of a node takes its `kind` before it lists the keys of that kind
        keys.add("Node.kind");
        Stream.of(ManifestKind.values()).forEach(kind -> keys.add("ManifestKind." + kind.getSubTypeName()));
        return keys;
    }

    /** A manifest of the given kind in {@code manifests/}, with what its header says beyond its kind and version. */
    private void writeManifest(String name, String kind, String header, String content) {
        write(
            "manifests/" + name + ".yaml",
            "header: { kind: \"archicode.morin.io/" +
                kind +
                "\", version: \"1\"" +
                header +
                " }\ncontent: " +
                content +
                "\n"
        );
    }

    /**
     * What a document of {@code drawings-calm} writes of each node, after its identifier, and of each relationship, after
     * its sort and its two ends: every field but the identifier and the {@code relationship-type}.
     */
    @SneakyThrows
    private List<String> written(String document) {
        val architecture = new ObjectMapper().readTree(dir.resolve("drawings-calm/" + document).toFile());
        val written = new ArrayList<String>();
        for (val node : architecture.get("nodes")) {
            val fields = ((ObjectNode) node).deepCopy();
            written.add(fields.remove("unique-id").asText() + " " + fields);
        }
        // sorted as they read: their order in the document is that of hashes
        val links = new ArrayList<String>();
        for (val relationship : architecture.get("relationships")) {
            val fields = ((ObjectNode) relationship).deepCopy();
            fields.remove(List.of("unique-id", "relationship-type"));
            links.add(link(relationship) + " " + fields);
        }
        links.sort(null);
        written.addAll(links);
        return written;
    }

    @Test
    @SneakyThrows
    void shouldSayEveryThingItLeavesOutOrWeakens() {
        val classed = FATES.values()
            .stream()
            .flatMap(keys -> Stream.of(keys.strip().split("\\s+")))
            .sorted()
            .toList();
        assertEquals(
            List.copyOf(keysRead()),
            classed,
            "each key the program reads has one fate in FATES: a new one is carried by the export, or said"
        );

        write(
            ".archicode.yaml",
            """
            settings:
              name: Shop
              current: next
              manifests: { paths: [manifests] }
              relationships: { default-synthetic-label: calls }
              views:
                path: drawings
                labels: { overview: All }
                properties: { overview: { wrap: 1 } }
              facets:
                global-enabled: false
                directory-name-template: "%s_%s"
                customs:
                  - name: slim
                    hide-unlinked: true
                    actions: [{ operator: REMOVE, json-path: "$.application..elements[?(@.id == 'bank')]" }]
              node-types:
                service: { label: Service, shape: queue, holds: [component], layer: application }
                team: { label: Team }
            styles:
              atomic: { background-color: white, line-color: red, line-style: 1, line-gap: 2, line-thickness: 3 }
              composite: { round-corner: 4, font-color: red, font-style: bold, shadowing: true }
              by-qualifiers: { https: { line-color: red } }
              by-tags: { zone: { line-color: red } }
            formatters:
              atomic: { name: "%s", qualifiers: "%s", description: "%s" }
              composite: { name: "%s", qualifiers: "%s" }
              link: { label: "%s", qualifiers: "%s" }
            application:
              elements:
                - kind: person
                  id: customer
                  name: Customer
                  description: Buys
                  relationships:
                    - destination: retail.shop.web
                      label: orders
                      qualifiers: [tls]
                      qualifier: https
                      tags: { zone: public }
                - { kind: system, id: bank, name: Bank, description: Pays }
            technology:
              elements:
                - kind: environment
                  id: prod
                  name: Production
                  description: Live
                  uses: [spare]
                  elements:
                    - kind: node
                      id: vm
                      name: Server
                      description: Runs
                      applications: [retail.shop.web]
                      elements: [{ kind: node, id: jvm, name: Jvm, description: Executes }]
            views:
              - id: landscape
                viewpoint: overview
                layer: application
                name: Landscape
                description: All of it
                properties: { element: retail.shop }
            view: { id: close, viewpoint: detailed, properties: { element: retail.shop } }
            stories:
              - id: tour
                name: Tour
                description: A tour
                steps:
                  - view: landscape
                    text: Here
                    at: next
                    against: baseline
                    highlight: [{ source: customer, destination: retail.shop.web, label: orders }]
                  - { viewpoint: overview, layer: application, name: Inside, properties: { element: retail.shop } }
            story: { id: visit, steps: [] }
            """
        );
        writeManifest("solution", "solution", "", "{ id: retail, name: Retail, description: Trades }");
        writeManifest(
            "system",
            "system",
            ", parent: retail",
            """
            { id: shop, name: Shop, description: Sells,
              elements: [{ kind: container, id: api, name: Api, description: Answers }] }"""
        );
        writeManifest(
            "container",
            "container",
            ", parent: retail.shop",
            """
            { id: web, type: service, name: Web, description: Serves, qualifiers: [b, a],
              tags: { critical: , zone: public }, replaces: [old], relationships: [{ destination: retail.shop.api }] }"""
        );
        writeManifest(
            "component",
            "component",
            ", parent: retail.shop.web",
            "{ id: cart, name: Cart, description: Keeps }"
        );
        writeManifest("person", "person", "", "{ id: clerk, name: Clerk, description: Serves }");
        writeManifest("environment", "environment", "", "{ id: spare, name: Spare, description: Waits }");
        writeManifest("node", "node", ", parent: prod", "{ id: db, name: Db, description: Stores }");
        writeManifest("view", "view", "", "{ id: drawn, viewpoint: overview, properties: { element: retail.shop } }");
        writeManifest("story", "story", "", "{ id: walk, steps: [] }");
        writeManifest("mail", "system", ", plateau: next", "{ id: mail, name: Mail, description: Writes }");
        writeManifest(
            "next",
            "plateau",
            "",
            """
            { id: next, name: Soon, horizon: "2027-03-15", override: baseline, patches: [
              { operator: SET, target: bank, layer: application, field: description, value: Lends },
              { operator: SET, json-path: "$.application..elements[?(@.id == 'clerk')]", expect: 1, field: name,
                value: Teller },
              { operator: SET, target: customer, field: relationships,
                where: { destination: retail.shop.web, label: orders }, value: { label: buys } }] }"""
        );
        writeManifest("last", "plateau", "", "{ id: last, name: Last, horizon: \"2028-Q1\", override: next }");
        // so that a key the table gains is also one this workspace has to set
        val workspace = String.join("\n", files().values());
        for (val name : classed) {
            val key = name.substring(name.indexOf('.') + 1);
            val set = name.startsWith("ManifestKind.")
                ? "archicode\\.morin\\.io/" + key + "\""
                : "(?<![\\w-])" + key + ":";
            assertTrue(Pattern.compile(set).matcher(workspace).find(), "the workspace of this test sets " + name);
        }

        val result = result("export", "calm");

        // the lines on the plateaus are those of any workspace with some; a key that only shapes the loading has none
        assertEquals(
            """
            warning: plateaus with no description, the name is written in its place: 3
            warning: no description: plateau `baseline`
            warning: no description: plateau `next`
            warning: no description: plateau `last`
            warning: horizons that are not dates, kept as text in the metadata of their moment: 1
            warning: views left out of CALM: 3
            warning: stories left out of CALM: 3
            warning: styles left out of CALM: 4
            warning: formatters left out of CALM: 3
            warning: facets left out of CALM: 1
            warning: settings left out of CALM: 9
            warning: `kind` kept only as metadata in CALM: 1
            warning: `qualifiers` kept only as metadata in CALM: 3
            warning: `tags` kept only as metadata in CALM: 3
            warning: `replaces` kept only as metadata in CALM: 1
            warning: `uses` kept only as metadata in CALM: 1
            """,
            result.err()
        );
        val baseline = """
        application:bank {"node-type":"system","name":"Bank","description":"Pays"}
        application:clerk {"node-type":"person","name":"Clerk","description":"Serves"}
        application:customer {"node-type":"person","name":"Customer","description":"Buys"}
        application:retail {"node-type":"solution","name":"Retail","description":"Trades"}
        application:retail.shop {"node-type":"system","name":"Shop","description":"Sells"}
        application:retail.shop.api {"node-type":"container","name":"Api","description":"Answers"}
        application:retail.shop.web {"node-type":"service","name":"Web","description":"Serves",\
        "metadata":{"kind":"container","qualifiers":["a","b"],"tags":{"critical":null,"zone":"public"},\
        "replaces":["old"]}}
        application:retail.shop.web.cart {"node-type":"component","name":"Cart","description":"Keeps"}
        technology:prod {"node-type":"environment","name":"Production","description":"Live"}
        technology:prod.db {"node-type":"node","name":"Db","description":"Stores"}
        technology:prod.vm {"node-type":"node","name":"Server","description":"Runs"}
        technology:prod.vm.jvm {"node-type":"node","name":"Jvm","description":"Executes"}
        technology:spare {"node-type":"environment","name":"Spare","description":"Waits"}
        composed-of application:retail application:retail.shop {}
        composed-of application:retail.shop application:retail.shop.api {}
        composed-of application:retail.shop application:retail.shop.web {}
        composed-of application:retail.shop.web application:retail.shop.web.cart {}
        composed-of technology:prod technology:prod.db {}
        composed-of technology:prod technology:prod.vm {}
        composed-of technology:prod.vm technology:prod.vm.jvm {}
        deployed-in technology:prod.vm application:retail.shop.web {}
        relationship application:customer application:retail.shop.web {"description":"orders",\
        "metadata":{"qualifiers":["https","tls"],"tags":{"zone":"public"}}}
        relationship application:retail.shop.web application:retail.shop.api {}
        uses technology:prod technology:spare {"metadata":{"uses":true}}
        """;
        // what the plateau `next` adds by the header of a manifest, and changes by its patches
        val next = baseline
            .replace("\"Pays\"", "\"Lends\"")
            .replace("\"Clerk\"", "\"Teller\"")
            .replace("\"orders\"", "\"buys\"")
            .replace(
                "application:retail {",
                """
                application:mail {"node-type":"system","name":"Mail","description":"Writes"}
                application:retail {"""
            );
        assertEquals(baseline.lines().toList(), written("baseline.architecture.json"));
        assertEquals(next.lines().toList(), written("next.architecture.json"));
        assertEquals(next.lines().toList(), written("last.architecture.json"));
        val moments = new ArrayList<String>();
        new ObjectMapper()
            .readTree(dir.resolve("drawings-calm/timeline.json").toFile())
            .get("moments")
            .forEach(moment -> moments.add(((ObjectNode) moment).without("details").toString()));
        assertEquals(
            """
            {"unique-id":"baseline","node-type":"moment","name":"baseline","description":"baseline"}
            {"unique-id":"next","node-type":"moment","name":"Soon","description":"Soon","predecessor":"baseline",\
            "valid-from":"2027-03-15"}
            {"unique-id":"last","node-type":"moment","name":"Last","description":"Last","predecessor":"next",\
            "metadata":{"horizon":"2028-Q1"}}
            """
                .lines()
                .toList(),
            moments
        );
    }

    /** The lines of the export on the declarations that no document holds. */
    private static List<String> lost(String said) {
        return said
            .lines()
            .filter(line -> line.startsWith("warning: not every declaration of "))
            .toList();
    }

    /** The line that tells a reference, after its layer. */
    private static String notEvery(String layer, String reference) {
        return "warning: not every declaration of " + layer + " `" + reference + "` is written in CALM";
    }

    /** The lines of the export on the nestings that a document does not hold. */
    private static List<String> unheld(String said) {
        return said
            .lines()
            .filter(line -> line.endsWith(" with nothing that holds it"))
            .toList();
    }

    /** The line that tells a reference, after its layer, and the holder it is declared under. */
    private static String declaredUnder(String layer, String reference, String holder) {
        return (
            "warning: " +
            layer +
            " `" +
            reference +
            "` is declared under `" +
            holder +
            "`, and a CALM document writes it with nothing that holds it"
        );
    }

    /** A manifest of a system, in the workspace of {@code folder}: in a plateau, or with no {@code plateau} key. */
    private void writeSystemManifest(String folder, String name, String plateau, String content) {
        write(
            folder + "manifests/" + name + ".yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\"" +
                (plateau == null ? "" : ", plateau: " + plateau) +
                " }\ncontent: " +
                content +
                "\n"
        );
    }

    /** The node type that each architecture of the folder gives to a node. */
    @SneakyThrows
    private String nodeType(String folder, String plateau, String node) {
        val file = dir.resolve(folder + "views-calm/" + plateau + ".architecture.json");
        return nodeTypes(new ObjectMapper().readTree(file.toFile())).get(node);
    }

    @Test
    @SneakyThrows
    void shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference() {
        // two containers `web` that differ, two `api` that do not, and `bank` declared once more by a manifest
        write(
            "twins/.archicode.yaml",
            """
            application:
              elements:
                - kind: system
                  id: shop
                  elements:
                    - { kind: container, id: web, name: One }
                    - { kind: container, id: web, name: Two }
                    - { kind: container, id: api }
                    - { kind: container, id: api }
                - { kind: system, id: bank, description: Pays }
            """
        );
        writeSystemManifest("twins/", "bank", null, "{ id: bank, description: Lends }");
        val twins = said("twins/");
        assertEquals(List.of(notEvery("application", "bank"), notEvery("application", "shop.web")), lost(twins), twins);

        // the only difference is a tag with no value, which the manifest, whose declaration is written, lacks
        write("tag/.archicode.yaml", "application:\n  elements:\n    - { kind: system, id: bank, tags: { old: } }\n");
        writeSystemManifest("tag/", "bank", null, "{ id: bank }");
        val tag = said("tag/");
        assertEquals(List.of(notEvery("application", "bank")), lost(tag), tag);

        // the first declaration is written in the baseline, which is enough; in `next`, the system that replaces it has no
        // container, so `core` is written there with nothing that holds it
        write(
            "renamed/.archicode.yaml",
            """
            application:
              elements:
                - { kind: system, id: bank, elements: [{ kind: container, id: core }] }
            """
        );
        writeSystemManifest("renamed/", "bank", "next", "{ id: bank, name: Bank }");
        val renamed = said("renamed/");
        assertEquals(List.of(), lost(renamed), renamed);
        assertEquals(List.of(declaredUnder("application", "bank.core", "bank")), unheld(renamed), renamed);

        // equality does not see the type: the declaration of the manifest is in no document
        write(
            "actor/.archicode.yaml",
            "application:\n  elements:\n    - { kind: system, id: desk, description: Sells }\n"
        );
        writeSystemManifest("actor/", "desk", "next", "{ id: desk, description: Sells, type: actor }");
        val actor = said("actor/");
        assertEquals(List.of(notEvery("application", "desk")), lost(actor), actor);
        assertEquals("system", nodeType("actor/", "baseline", "application:desk"));
        assertEquals("system", nodeType("actor/", "next", "application:desk"));

        // an empty type is no type: it is an empty value, not a declaration that is left out
        write(
            "blank/.archicode.yaml",
            "application:\n  elements:\n    - { kind: system, id: desk, description: Sells }\n"
        );
        writeSystemManifest("blank/", "desk", "next", "{ id: desk, description: Sells, type: \"\" }");
        val blank = said("blank/");
        assertEquals(List.of(), lost(blank), blank);
        assertTrue(blank.contains("\nwarning: empty values not written in CALM: 1\n"), blank);

        // the type alone tells the two apart, in one list of the workspace file
        write(
            "types/.archicode.yaml",
            """
            application:
              elements:
                - { kind: system, id: desk }
                - { kind: system, id: desk, type: service }
            """
        );
        val types = said("types/");
        assertEquals(List.of(notEvery("application", "desk")), lost(types), types);

        // nothing holds `payments`, which is written under the parent it names: that is no declaration left out. Its
        // container is held by it, and the dot in the id of a system at the top names no holder
        write("orphan/.archicode.yaml", "application:\n  elements:\n    - { kind: system, id: v1.2 }\n");
        write(
            "orphan/manifests/payments.yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1", parent: retial }
            content: { id: payments, elements: [{ kind: container, id: core }] }
            """
        );
        val orphan = said("orphan/");
        assertEquals(List.of(), lost(orphan), orphan);
        assertEquals(List.of(declaredUnder("application", "retial.payments", "retial")), unheld(orphan), orphan);

        // what a plateau declares and removes with its own patch is the effect of the patch
        write("gone/.archicode.yaml", "");
        writeSystemManifest("gone/", "bank", "next", "{ id: bank }");
        writePlateau("gone/", "next", ", patches: [{ operator: REMOVE, target: bank }]");
        val gone = said("gone/");
        assertEquals(List.of(), lost(gone), gone);

        // a child declared by its own manifest, under a system declared twice with no difference: it joins the
        // declaration of the system that the tree of the layer does not keep, so no architecture has it
        write("child/.archicode.yaml", "application:\n  elements:\n    - { kind: system, id: bank }\n");
        writeSystemManifest("child/", "bank", null, "{ id: bank }");
        write(
            "child/manifests/core.yaml",
            """
            header: { kind: "archicode.morin.io/container", version: "1", parent: bank }
            content: { id: core }
            """
        );
        writePlateau("child/", "next", "");
        val child = said("child/");
        assertEquals(List.of(notEvery("application", "bank.core")), lost(child), child);

        // both layers, once whatever the plateaus, the application first, after every line on what is written; the lines
        // on what nothing holds come last, `env.vm` and `zoo.core` each once although two plateaus have them so
        write(
            "order/.archicode.yaml",
            """
            application:
              elements:
                - { kind: system, id: web, description: Sells, name: "" }
                - { kind: system, id: web, description: Sells, name: Web }
                - { kind: system, id: api, description: Sells, qualifiers: [a] }
                - { kind: system, id: api, description: Pays, type: daemon }
                - { kind: system, id: zoo, elements: [{ kind: container, id: core }] }
            technology:
              elements:
                - { kind: environment, id: abc, description: Live }
                - { kind: environment, id: abc, description: Gone }
                - { kind: environment, id: env, elements: [{ kind: node, id: vm }] }
            """
        );
        writeSystemManifest("order/", "bank", "next", "{ id: bank, description: Pays }");
        writeSystemManifest("order/", "zoo", "next", "{ id: zoo, name: Zoo }");
        write(
            "order/manifests/env.yaml",
            """
            header: { kind: "archicode.morin.io/environment", version: "1", plateau: next }
            content: { id: env, name: Env }
            """
        );
        writePlateau("order/", "later", ", override: next");
        val order = said("order/");
        assertTrue(
            order.endsWith(
                String.join(
                    "\n",
                    "warning: empty values not written in CALM: 1",
                    notEvery("application", "api"),
                    notEvery("application", "web"),
                    notEvery("technology", "abc"),
                    declaredUnder("application", "zoo.core", "zoo"),
                    declaredUnder("technology", "env.vm", "env"),
                    ""
                )
            ),
            order
        );
    }

    /** Runs the export on the workspace of the folder, expecting it to refuse, and returns the error output. */
    private String refused() {
        val said = refusal();
        assertFalse(Files.exists(dir.resolve("views-calm")), "no file of any plateau is written");
        return said;
    }

    @Test
    @SneakyThrows
    void shouldWriteNothingWhenALinkLeadsNowhere() {
        // in .archicode.yaml, which the sentences name no file for
        write(
            ".archicode.yaml",
            """
            application:
              elements:
                - { kind: system, id: shop, relationships: [{ destination: nowhere }] }
            """
        );
        assertEquals(
            "error: `shop` has a relationship towards `nowhere`, which does not exist, at `relationships[0].destination`\n",
            refused()
        );

        // without plateaus, the load reads neither a `uses` nor a hosted application: all are told, one line each
        write(".archicode.yaml", "");
        write(
            "manifests/prod.yaml",
            """
            header: { kind: "archicode.morin.io/environment", version: "1" }
            content:
              id: prod
              uses: [gone]
              elements: [{ kind: node, id: vm, applications: [lost] }]
            """
        );
        assertEquals(
            """
            error: `prod` uses `gone`, which does not exist, in `manifests/prod.yaml` at `uses[0]`
            error: `prod.vm` hosts `lost`, which does not exist, in `manifests/prod.yaml` at `applications[0]`
            """,
            refused()
        );

        // in one plateau only, read after the baseline, which is whole
        Files.delete(dir.resolve("manifests/prod.yaml"));
        writeNextPlateau();
        val header = "header: { kind: \"archicode.morin.io/environment\", version: \"1\", plateau: next }\n";
        for (val link : List.of(
            Map.entry(
                "relationships: [{ destination: gone }]",
                "has a relationship towards `gone`, which does not exist, in `manifests/prod.yaml` at " +
                    "`relationships[0].destination`"
            ),
            Map.entry("uses: [gone]", "uses `gone`, which does not exist, in `manifests/prod.yaml` at `uses[0]`"),
            Map.entry(
                "elements: [{ kind: node, id: vm, applications: [gone] }]",
                "hosts `gone`, which does not exist, in `manifests/prod.yaml` at `applications[0]`"
            )
        )) {
            write("manifests/prod.yaml", header + "content: { id: prod, " + link.getKey() + " }\n");
            val holder = link.getValue().startsWith("hosts") ? "prod.vm" : "prod";
            assertEquals("error: in the plateau `next`, `" + holder + "` " + link.getValue() + "\n", refused());
        }
    }

    @Test
    @SneakyThrows
    void shouldRefuseAnElementWithAnEmptyId() {
        write(".archicode.yaml", "");
        write(
            "manifests/shop.yaml",
            """
            header: { kind: "archicode.morin.io/system", version: "1" }
            content:
              id: shop
              elements: [{ kind: container, id: "" }]
            """
        );
        assertEquals(
            "error: an element of the application layer has an empty `id`, in `manifests/shop.yaml`: write one\n",
            refused()
        );

        // no file is told for an element of .archicode.yaml; the empty id is told before the link towards nothing
        write(".archicode.yaml", "technology:\n  elements:\n    - { kind: environment, id: \"\", uses: [gone] }\n");
        Files.delete(dir.resolve("manifests/shop.yaml"));
        assertEquals("error: an element of the technology layer has an empty `id`: write one\n", refused());

        // in a plateau read after the baseline, which is whole
        write(".archicode.yaml", "");
        writeNextPlateau();
        write(
            "manifests/shop.yaml",
            "header: { kind: \"archicode.morin.io/system\", version: \"1\", plateau: next }\ncontent: { id: \"\" }\n"
        );
        assertEquals("error: an element of the application layer has an empty `id`: write one\n", refused());
    }

    @Test
    @SneakyThrows
    void shouldLeaveTheWorkspaceAsItWas() {
        write(
            "shop.yaml",
            """
            header:
              kind: "archicode.morin.io/system"
              version: "1"
            content:
              id: "shop"
            """
        );
        // the default views folder, then three ways to name the folder of the workspace itself
        for (val views : List.of("views", ".", "./", "")) {
            write(
                ".archicode.yaml",
                "settings:\n  views:\n    path: \"%s\"\n  manifests:\n    paths: [\"./**\"]\n".formatted(views)
            );
            val written = files();
            val graph = succeeded("query", "graph");

            succeeded("export", "calm");
            succeeded("export", "calm");

            assertEquals(graph, succeeded("query", "graph"), views);
            val after = files();
            val document = ("views".equals(views) ? "views-calm" : ".-calm") + "/architecture.json";
            assertTrue(after.remove(document) != null, views + ": " + after.keySet());
            assertEquals(written, after, views);
            Files.delete(dir.resolve(document));
        }
    }

    @Test
    @SneakyThrows
    void shouldWriteTheFilesInTheFolderOfTheOutputOption() {
        write(".archicode.yaml", EVERY_KIND);
        write("out/calm/architecture.json", ACCEPTED);
        write("out/calm/removed.architecture.json", "of a plateau that is gone");

        assertEquals("wrote " + dir.resolve("out/calm") + "\n", succeeded("export", "calm", "-o", "out/calm"));
        assertEquals("wrote " + elsewhere + "\n", succeeded("export", "calm", "--output", elsewhere.toString()));

        val relative = Files.readString(dir.resolve("out/calm/architecture.json"));
        assertTrue(relative.contains("\"application:customer\""), relative);
        assertEquals(relative, Files.readString(elsewhere.resolve("architecture.json")));
        assertEquals("of a plateau that is gone", Files.readString(dir.resolve("out/calm/removed.architecture.json")));
        assertFalse(Files.exists(dir.resolve("views-calm")));

        val help = succeeded("export", "calm", "--help").replaceAll("\\s+", " ");
        assertTrue(help.contains("`settings.manifests.paths`"), help);
        assertTrue(help.contains("`/**` manifests path and not a views folder, is read as manifests."), help);
    }

    @Test
    @SneakyThrows
    void shouldWriteOverNoFileButThoseOfAnExport() {
        write(".archicode.yaml", "application:\n  elements:\n    - { kind: system, id: shop, description: Sells }\n");
        writeNextPlateau();
        // a manifest, an architecture and a timeline written by hand, each under the name of a file of the export
        val manifest = """
        { "header": { "kind": "archicode.morin.io/system", "version": "1" }, "content": { "id": "bank" } }
        """;
        write("manifests/baseline.architecture.json", manifest);
        write("byhand/next.architecture.json", ACCEPTED.replace("application:", ""));
        write("byhand/timeline.json", TIMELINE.replace("baseline.architecture", "today"));
        val before = files();

        assertEquals(notOfAnExport("manifests/baseline.architecture.json"), refusal("-o", "manifests"));
        assertEquals(
            notOfAnExport("byhand/next.architecture.json") + notOfAnExport("byhand/timeline.json"),
            refusal("-o", "byhand"),
            "all are told"
        );
        assertEquals(before, files(), "nothing is written, the files that are not there included");

        // through a link: the workspace file is refused, the file of an export and one that is not there are not
        succeeded("export", "calm", "-o", "kept");
        val exported = Files.readString(dir.resolve("kept/next.architecture.json"));
        val links = Files.createDirectory(dir.resolve("views-calm"));
        Files.createSymbolicLink(links.resolve("next.architecture.json"), Path.of("../kept/next.architecture.json"));
        Files.createSymbolicLink(links.resolve("timeline.json"), Path.of("../kept/later.json"));
        val link = Files.createSymbolicLink(links.resolve("baseline.architecture.json"), Path.of("../.archicode.yaml"));
        // a second name of the exported file: it tells a file that is replaced from one that is emptied, then filled
        val earlier = Files.createLink(dir.resolve("earlier.json"), dir.resolve("kept/next.architecture.json"));
        assertEquals(notOfAnExport("views-calm/baseline.architecture.json"), refusal());
        assertEquals(before.get(".archicode.yaml"), files().get(".archicode.yaml"));
        assertFalse(Files.exists(dir.resolve("kept/later.json")));

        Files.delete(link);
        write(".archicode.yaml", before.get(".archicode.yaml").replace("Sells", "Trades"));
        succeeded("export", "calm");
        assertEquals(
            exported.replace("Sells", "Trades"),
            Files.readString(dir.resolve("kept/next.architecture.json")),
            "written through the link"
        );
        assertTrue(Files.isSymbolicLink(links.resolve("next.architecture.json")), "the link stays");
        assertEquals(
            exported,
            Files.readString(earlier),
            "the earlier file is whole until the new one takes its place"
        );
        for (val folder : List.of("kept", "views-calm")) {
            try (val names = Files.list(dir.resolve(folder))) {
                assertEquals(List.of(), names.filter(name -> name.toString().endsWith(".tmp")).toList());
            }
        }
        assertTrue(Files.exists(dir.resolve("kept/later.json")));
    }

    private static String notOfAnExport(String file) {
        return (
            "error: `" +
            file +
            "` is not a file of an earlier export, and would be written over: move it, or write in another folder\n"
        );
    }

    /** Runs the export with these options, expecting it to refuse, and returns the error output. */
    private String refusal(String... options) {
        val args = new ArrayList<>(List.of("-w", dir.resolve(".archicode.yaml").toString(), "export", "calm"));
        args.addAll(List.of(options));
        val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
        assertEquals(1, result.exit(), result.err());
        assertEquals("", result.out());
        return result.err();
    }

    @Test
    @SneakyThrows
    void shouldBeListedInTheGuideAndTheManual() {
        val guide = succeeded("guide");
        assertTrue(guide.contains("- `archicode export calm`: "), guide);
        val size = guide.getBytes(StandardCharsets.UTF_8).length;
        assertTrue(size <= GuideTest.BUDGET, "the guide is " + size + " bytes, the budget " + GuideTest.BUDGET);

        val manual = Files.readString(Path.of("src/doc/README.adoc"));
        assertTrue(manual.contains("[[export-calm]]"), "the manual has a section on the export");
        assertTrue(manual.contains("\n.archicode export calm\n"), "the command reference lists the command");

        val help = succeeded("export", "calm", "--help");
        assertTrue(help.contains("timeline.json"), help);
        val section = manual.substring(manual.indexOf("[[export-calm]]"), manual.indexOf("[[errors-and-warnings]]"));
        assertTrue(section.contains("timeline.json"), section);
        assertTrue(section.contains("--timeline"), section);
        assertTrue(section.contains("each architecture is checked on its own"), section);
    }

    /**
     * The workspace files the repository ships, each by its path, with the file to give to {@code -w} in a copy of its
     * whole folder, since manifests are beside it. A file the manual includes under another name is alone in its folder,
     * as the {@code .archicode.yaml}; the workspace that {@code init} writes comes last.
     */
    @SneakyThrows
    private Map<String, Path> shippedWorkspaces() {
        val sources = new TreeSet<String>();
        for (val root : List.of("docs/architecture", "src/doc/examples", "src/test/resources", "src/test/workspaces")) {
            try (Stream<Path> paths = Files.walk(Path.of(root))) {
                paths
                    .map(path -> path.toString().replace('\\', '/'))
                    .filter(path ->
                        "src/test/workspaces".equals(root)
                            ? path.endsWith(".yaml") && Path.of(path).getParent().equals(Path.of(root))
                            : path.endsWith(".archicode.yaml")
                    )
                    .forEach(sources::add);
            }
        }
        val workspaces = new LinkedHashMap<String, Path>();
        for (val source : sources) {
            val copy = dir.resolve("shipped/" + workspaces.size());
            TestFolders.copyTree(Path.of(source).getParent(), copy);
            workspaces.put(source, copy.resolve(Path.of(source).getFileName()));
        }
        for (val source : ShippedFilesTest.workspaceFilesUnderAnotherName()) {
            val alone = "alone/" + workspaces.size() + "/.archicode.yaml";
            workspaces.put(source + " (alone)", write(alone, Files.readString(Path.of(source))));
        }
        val init = CliHarness.run(factory, errorOutput, "init", dir.resolve("init").toString());
        assertEquals(0, init.exit(), init.err());
        workspaces.put("archicode init", dir.resolve("init/.archicode.yaml"));
        return workspaces;
    }

    /** What a workspace can hold that CALM could refuse, each case as a workspace of its own. */
    private Map<String, Path> hardWorkspaces() {
        val workspaces = new LinkedHashMap<String, Path>();
        // no name, no description, empty texts, `shop` in both layers, links told apart by qualifiers or tags only,
        // and `lonely`, which no link touches
        workspaces.put(
            "texts",
            write(
                "texts/.archicode.yaml",
                """
                application:
                  elements:
                    - kind: system
                      id: shop
                      relationships:
                        - { destination: bank, label: "" }
                        - { destination: bank, qualifiers: [""] }
                        - { destination: bank, qualifiers: [https] }
                        - { destination: bank, qualifiers: [amqp] }
                        - { destination: bank, tags: { "": nameless } }
                        - { destination: bank, tags: { zone: "" } }
                        - { destination: bank, tags: { zone: public } }
                    - { kind: system, id: bank, name: "", description: "", type: "" }
                    - { kind: system, id: lonely }
                technology:
                  elements:
                    - { kind: environment, id: shop }
                """
            )
        );
        workspaces.put(
            "no link",
            write("no-link/.archicode.yaml", "application:\n  elements:\n    - { kind: system, id: shop }\n")
        );
        workspaces.put("no element", write("no-element/.archicode.yaml", ""));
        workspaces.put(
            "a fork",
            write(
                "fork/.archicode.yaml",
                """
                application:
                  elements:
                    - { kind: system, id: desk, type: actor, elements: [{ kind: container, id: till }] }
                """
            )
        );
        // plateaus over the baseline: two with a horizon that is no date, one with a date, one whose name and horizon are
        // empty
        writePlateau("fork/", "next", ", horizon: \"2027-Q1\"");
        writePlateau("fork/", "other", ", horizon: \"some day\"");
        writePlateau("fork/", "dated", ", horizon: \"2027-03-15\"");
        writePlateau("fork/", "blank", ", name: \"\", horizon: \"\"");
        workspaces.put("dates against the tree", writeDatesAgainstTheTree("dates/"));
        writePlateau("only-baseline/", "baseline", "");
        workspaces.put("a written baseline alone", write("only-baseline/.archicode.yaml", ""));
        workspaces.put(
            "a uses towards nothing",
            write(
                "uses/.archicode.yaml",
                "technology:\n  elements:\n    - { kind: environment, id: prod, uses: [gone] }\n"
            )
        );
        return workspaces;
    }

    /** The file names of the documents. */
    private static List<String> names(List<Path> documents) {
        return documents
            .stream()
            .map(document -> document.getFileName().toString())
            .toList();
    }

    @Test
    @SneakyThrows
    void shouldWriteOnlyWhatTheOfficialToolAccepts() {
        val shipped = shippedWorkspaces();
        assertEquals(SHIPPED, List.copyOf(shipped.keySet()), "the shipped workspace files that are checked");
        val workspaces = new LinkedHashMap<>(shipped);
        workspaces.putAll(hardWorkspaces());

        val refused = new TreeMap<String, String>();
        val written = new LinkedHashMap<String, List<Path>>();
        for (val workspace : workspaces.entrySet()) {
            val folder = workspace.getValue().getParent();
            val before = files(folder);
            val result = CliHarness.run(factory, errorOutput, "-w", workspace.getValue().toString(), "export", "calm");
            if (result.exit() == 0) {
                try (Stream<Path> documents = Files.list(Path.of(result.out().substring("wrote ".length()).strip()))) {
                    written.put(
                        workspace.getKey(),
                        documents
                            // the record of the files written for an imported workspace is no CALM document
                            .filter(document -> !document.endsWith(".archicode-calm.json"))
                            .sorted()
                            .toList()
                    );
                }
                assertFalse(written.get(workspace.getKey()).isEmpty(), workspace.getKey());
            } else {
                assertEquals(1, result.exit(), workspace.getKey() + ": " + result.err());
                assertEquals(before, files(folder), "nothing is written: " + workspace.getKey());
                refused.put(workspace.getKey(), result.err());
            }
        }
        assertEquals(REFUSED, refused);
        // the hard cases are what they say: no link of `texts` is lost, and the fork has its five plateaus
        val texts = new ObjectMapper().readTree(written.get("texts").get(0).toFile());
        assertEquals(7, texts.get("relationships").size(), texts.toString());
        assertEquals(
            List.of(
                "baseline.architecture.json",
                "blank.architecture.json",
                "dated.architecture.json",
                "next.architecture.json",
                "other.architecture.json",
                "timeline.json"
            ),
            names(written.get("a fork"))
        );
        // architectures named by plateau have a timeline, and only those
        written.forEach((workspace, documents) -> {
            val names = names(documents);
            assertEquals(
                names.stream().anyMatch(name -> name.endsWith(".architecture.json")),
                names.contains("timeline.json"),
                workspace + ": " + names
            );
        });

        // the judgement depends on the text only, so each text is judged once; a call takes one file
        val documents = new LinkedHashMap<String, Map.Entry<String, Path>>();
        for (val workspace : written.entrySet()) {
            for (val document : workspace.getValue()) {
                documents.putIfAbsent(Files.readString(document), Map.entry(workspace.getKey(), document));
            }
        }
        val tool = new CalmTool();
        val errors = documents
            .values()
            .parallelStream()
            .map(document -> {
                try {
                    tool.accept(document.getValue());
                    return null;
                } catch (AssertionError e) {
                    return document.getKey() + ", " + document.getValue().getFileName() + ": " + e.getMessage();
                }
            })
            .filter(Objects::nonNull)
            .toList();
        assertEquals(List.of(), errors);
    }

    @Test
    void shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong() {
        val tool = new CalmTool();
        tool.accept(write("accepted.json", ACCEPTED));

        val wrong = ACCEPTED.replace(", \"description\": \"Pays\"", "");
        assertNotEquals(ACCEPTED, wrong);
        val architecture = write("wrong.json", wrong);
        val refusal = assertThrows(AssertionError.class, () -> tool.accept(architecture));
        assertTrue(refusal.getMessage().contains("must have required property 'description'"), refusal.getMessage());

        tool.accept(write("timeline/accepted/timeline.json", TIMELINE));
        val wrongDate = TIMELINE.replace("2027-03-15", "2027-Q1");
        assertNotEquals(TIMELINE, wrongDate);
        val timeline = write("timeline/wrong/timeline.json", wrongDate);
        val dateRefusal = assertThrows(AssertionError.class, () -> tool.accept(timeline));
        assertTrue(dateRefusal.getMessage().contains("must match format \"date\""), dateRefusal.getMessage());
    }

    @Test
    void shouldFailInCiWhenTheOfficialToolIsMissing() {
        val tool = new CalmTool(dir.resolve("index.js"));
        val architecture = write("accepted.json", ACCEPTED);
        val failure = assertThrows(AssertionError.class, () -> tool.accept(architecture));
        assertTrue(failure.getMessage().contains("run `npm ci`"), failure.getMessage());
    }
}
