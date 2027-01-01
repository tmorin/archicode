package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.morin.archicode.TestFolders;
import io.morin.archicode.importer.ImportFiles;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.application.Relationship;
import io.morin.archicode.workspace.NodeTypes;
import io.morin.archicode.workspace.Workspace;
import io.morin.archicode.workspace.WorkspaceFactory;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * {@code archicode import calm} through the command line: what the workspace it writes holds, what it refuses, and where the
 * command is named. The samples are in {@code src/test/resources/calm}.
 */
@QuarkusTest
class CalmImportTest {

    private static final Path SAMPLES = Path.of("src/test/resources/calm");

    private static final Pattern WORKSPACE_ID = Pattern.compile("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @Inject
    WorkspaceFactory workspaceFactory;

    @TempDir
    Path dir;

    @Test
    void shouldHoldAnArchitectureAsElementsLinksAndTags() {
        val folder = dir.resolve("shop");
        val result = importCalm(SAMPLES.resolve("shop.architecture.json"), folder);
        assertEquals(0, result.exit(), result.err());
        assertEquals("imported 7 elements and 3 relationships into " + folder + "\n", result.out());
        assertEquals(
            """
            warning: `interfaces` kept only in tags: 1
            warning: `interacts` relationships written as one relationship for each node: 1
            """,
            result.err()
        );
        assertFalse(read(folder.resolve(".archicode.yaml")).contains("name"), "the workspace has no name");
        val graph = run("query", "graph", "-w", folder.resolve(".archicode.yaml").toString());
        assertEquals(0, graph.exit(), graph.err());
        assertEquals("", graph.err());

        val workspace = load(folder);
        assertEquals(
            Set.of("customer", "shop", "shop.web", "shop.api", "bank"),
            workspace.appIndex.listAllElementReferences(element -> true)
        );
        assertEquals(Set.of("prod", "prod.host"), workspace.techIndex.listAllElementReferences(element -> true));
        assertElement(application(workspace, "customer"), "person", "actor", "Customer", "Buys what the shop sells");
        assertElement(application(workspace, "shop"), "system", "system", "Shop", "Sells online");
        assertElement(application(workspace, "bank"), "system", "system", "Bank", "Takes the payments");
        assertElement(
            application(workspace, "shop.web"),
            "container",
            "webclient",
            "Web site",
            "Where the customer orders"
        );
        assertElement(application(workspace, "shop.api"), "container", "service", "API", "Serves the orders");
        assertElement(technology(workspace, "prod"), "environment", "network", "Production", "Where it all runs");
        assertElement(technology(workspace, "prod.host"), "node", "system", "Host", "One machine");
        assertEquals(Set.of("shop.api"), technology(workspace, "prod.host").getApplications());

        assertEquals(List.of("shop uses", "bank uses"), links(application(workspace, "customer")));
        assertEquals(List.of("shop.api calls"), links(application(workspace, "shop.web")));
        assertEquals(
            Map.of("calm.unique-id", "\"customer-uses\"", "calm.relationship-type", "{\"interacts\":{}}"),
            application(workspace, "customer").getRelationships().iterator().next().getTags()
        );
        assertEquals(
            Map.of("calm.unique-id", "\"web-to-api\""),
            application(workspace, "shop.web").getRelationships().iterator().next().getTags()
        );

        // every element holds the id of the workspace and what the import alone knows
        assertEquals(
            Map.of(
                "calm.unique-id",
                "\"api\"",
                "calm.interfaces",
                "[{\"unique-id\":\"https\"%2C\"port\":443}]",
                "calm.workspace",
                application(workspace, "customer").getTags().get("calm.workspace"),
                "calm.imported",
                "{\"document\":[\"members\"]}"
            ),
            application(workspace, "shop.api").getTags()
        );
        assertEquals(
            "[{\"unique-id\":\"shop-parts\"%2C\"relationship-type\":{\"composed-of\":{\"container\":\"shop\"%2C\"nodes\":[]}}}]",
            application(workspace, "shop").getTags().get("calm.composed-of")
        );
        assertEquals(
            "[{\"unique-id\":\"api-on-host\"%2C\"relationship-type\":{\"deployed-in\":{\"container\":\"host\"%2C\"nodes\":[]}}}]",
            technology(workspace, "prod.host").getTags().get("calm.deployed-in")
        );
        // the first node of the document carries what belongs to no node
        val first = application(workspace, "customer").getTags();
        assertEquals(
            "{\"document\":{}%2C\"members\":{\"customer-uses\":[\"shop\"%2C\"bank\"]%2C\"shop-parts\":[\"web\"%2C\"api\"]}}",
            first.get("calm.moment.baseline")
        );
        val id = first.get("calm.workspace");
        assertEquals("\"" + UUID.fromString(id.substring(1, id.length() - 1)) + "\"", id);

        val again = dir.resolve("again");
        assertEquals(0, importCalm(SAMPLES.resolve("shop.architecture.json"), again).exit());
        assertNotEquals(id, application(load(again), "customer").getTags().get("calm.workspace"));
    }

    @Test
    void shouldHoldEveryHostingOfAnApplication() {
        val sample = read(SAMPLES.resolve("hosting.architecture.json"));
        val swapped = sample.replace("[\"shop\", \"cluster\"]", "[\"cluster\", \"shop\"]");
        assertNotEquals(sample, swapped);
        for (val order : Map.of("as-written", sample, "swapped", swapped).entrySet()) {
            val folder = dir.resolve(order.getKey());
            val result = importCalm(write(order.getKey() + ".json", order.getValue()), folder);
            assertEquals(0, result.exit(), result.err());

            val workspace = load(folder);
            assertEquals(
                Set.of("platform", "platform.shop", "platform.shop.web"),
                workspace.appIndex.listAllElementReferences(element -> true)
            );
            assertEquals(Set.of("cluster"), workspace.techIndex.listAllElementReferences(element -> true));
            assertEquals("node", technology(workspace, "cluster").getKind());
            assertEquals(Set.of("platform.shop.web"), technology(workspace, "cluster").getApplications());
            assertEquals(
                "[{\"unique-id\":\"platform-parts\"%2C\"relationship-type\":{\"composed-of\":{\"container\":\"platform\"%2C\"nodes\":[\"cluster\"]}}}]",
                application(workspace, "platform").getTags().get("calm.composed-of")
            );
            assertEquals(
                "[{\"unique-id\":\"shop-parts\"%2C\"relationship-type\":{\"composed-of\":{\"container\":\"shop\"%2C\"nodes\":[]}}}]",
                application(workspace, "platform.shop").getTags().get("calm.composed-of")
            );
        }
    }

    @Test
    void shouldKeepInTagsWhatTheModelWouldNotGiveBack() {
        val input = write(
            "odd.json",
            """
            {
              "nodes": [
                { "unique-id": "team", "node-type": "actor", "name": "", "absent": "50%, a=b" },
                { "unique-id": "Team", "node-type": 7, "name": "Twin", "description": null, "a key,=%": 1.50 },
                { "unique-id": "part", "node-type": "service", "name": "Part", "description": "Part" },
                { "unique-id": "vm", "node-type": "system", "name": "VM", "description": "VM" },
                { "unique-id": "bot", "node-type": "actor", "name": "Bot", "description": "Bot" }
              ],
              "relationships": [
                { "unique-id": "one", "relationship-type": { "composed-of": { "container": "team", "nodes": ["part"] } } },
                { "unique-id": "two", "relationship-type": { "composed-of": { "container": "Team", "nodes": ["part"] } } },
                { "unique-id": "cycle", "relationship-type": { "composed-of": { "container": "part", "nodes": ["team"] } } },
                { "unique-id": "twice", "relationship-type": { "composed-of": { "container": "vm", "nodes": ["Team", "Team"] } } },
                { "unique-id": "host", "relationship-type": { "deployed-in": { "container": "vm", "nodes": ["Team", "gone"] } } },
                { "unique-id": "across", "relationship-type": { "connects": { "source": { "node": "part" }, "destination": { "node": "vm" } } } },
                { "unique-id": "lost", "relationship-type": { "connects": { "source": { "node": "gone" }, "destination": { "node": "vm" } } } },
                { "unique-id": "same", "relationship-type": { "interacts": { "actor": "team", "nodes": ["part", "part"] } } },
                { "unique-id": "ask", "relationship-type": { "options": [] } },
                { "unique-id": "more", "relationship-type": { "composed-of": { "container": "team", "nodes": ["bot"] } } },
                { "unique-id": "run", "relationship-type": { "deployed-in": { "container": "bot", "nodes": ["part"] } } },
                {
                  "unique-id": "in",
                  "description": "",
                  "protocol": "HTTPS",
                  "relationship-type": {
                    "connects": { "source": { "node": "part", "interfaces": ["i"] }, "destination": { "node": "team" } }
                  }
                }
              ],
              "flows": []
            }
            """
        );
        val folder = dir.resolve("odd");
        val result = importCalm(input, folder);
        assertEquals(0, result.exit(), result.err());
        assertEquals("imported 5 elements and 1 relationships into " + folder + "\n", result.out());

        val workspace = load(folder);
        // `team` and `Team` ask for one id, the second is suffixed
        assertEquals(
            Set.of("team", "team.part", "team.bot", "team_2"),
            workspace.appIndex.listAllElementReferences(element -> true)
        );
        assertEquals(Set.of("vm"), workspace.techIndex.listAllElementReferences(element -> true));
        assertEquals(Set.of("team_2"), technology(workspace, "vm").getApplications());

        val team = application(workspace, "team");
        assertEquals("system", team.getKind());
        assertEquals("actor", team.getType());
        assertEquals(null, team.getName());
        val tags = new TreeMap<>(team.getTags());
        tags.remove("calm.workspace");
        tags.remove("calm.moment.baseline");
        tags.remove("calm.imported");
        val expected = new LinkedHashMap<String, String>();
        expected.put("calm.unique-id", "\"team\"");
        // the model holds the type of an actor that holds, and an export would rewrite it without this
        expected.put("calm.node-type", "\"actor\"");
        expected.put("calm.name", "\"\"");
        expected.put("calm.absent", "[\"description\"]");
        // a key of CALM that has the name of a tag of ArchiCode does not take its place
        expected.put("calm.%61bsent", "\"50%25%2C a=b\"");
        expected.put(
            "calm.composed-of",
            "[{\"unique-id\":\"one\"%2C\"relationship-type\":{\"composed-of\":{\"container\":\"team\"%2C\"nodes\":[]}}}%2C" +
                "{\"unique-id\":\"more\"%2C\"relationship-type\":{\"composed-of\":{\"container\":\"team\"%2C\"nodes\":[]}}}]"
        );
        // `ask` names no node: it goes on the first one
        expected.put(
            "calm.unheld",
            "[{\"unique-id\":\"same\"%2C\"relationship-type\":{\"interacts\":{\"actor\":\"team\"%2C\"nodes\":[\"part\"%2C\"part\"]}}}%2C" +
                "{\"unique-id\":\"ask\"%2C\"relationship-type\":{\"options\":[]}}]"
        );
        assertEquals(expected, tags);
        // each of the two shells of `team` records its members, so that the export does not mix them
        assertEquals(
            // with `options` and no `$schema`, the export is not to write one
            "{\"document\":{\"flows\":[]}%2C\"absent\":[\"$schema\"]%2C\"members\":{\"one\":[\"part\"]%2C\"more\":[\"bot\"]}}",
            team.getTags().get("calm.moment.baseline")
        );
        // every element also holds the names that name nothing, which an export is to give back
        assertTrue(
            team
                .getTags()
                .get("calm.imported")
                .contains("\"dangling\":[[\"node\"%2C\"gone\"]%2C[\"interface\"%2C\"part\"%2C\"i\"]]"),
            team.getTags().get("calm.imported")
        );
        // an actor hosts nothing
        assertTrue(application(workspace, "team.bot").getTags().get("calm.unheld").contains("\"unique-id\":\"run\""));

        val twin = application(workspace, "team_2");
        assertEquals(null, twin.getType());
        assertEquals("7", twin.getTags().get("calm.node-type"));
        assertEquals("null", twin.getTags().get("calm.description"));
        assertEquals("1.50", twin.getTags().get("calm.a%20key%2C%3D%25"));
        assertTrue(twin.getTags().get("calm.unheld").startsWith("[{\"unique-id\":\"two\""));
        assertFalse(twin.getTags().get("calm.unheld").contains("\"unique-id\":\"twice\""));

        val part = application(workspace, "team.part");
        val unheld = part.getTags().get("calm.unheld");
        assertTrue(unheld.startsWith("[{\"unique-id\":\"cycle\""), unheld);
        assertTrue(unheld.contains("{\"unique-id\":\"across\""), unheld);
        assertEquals(List.of("team null"), links(part));
        assertEquals(
            Map.of(
                "calm.unique-id",
                "\"in\"",
                "calm.description",
                "\"\"",
                "calm.protocol",
                "\"HTTPS\"",
                "calm.relationship-type",
                "{\"connects\":{\"source\":{\"interfaces\":[\"i\"]}%2C\"destination\":{}}}"
            ),
            part.getRelationships().iterator().next().getTags()
        );
        val vm = technology(workspace, "vm");
        // `twice` and `lost` name `vm` first
        assertTrue(vm.getTags().get("calm.unheld").startsWith("[{\"unique-id\":\"twice\""));
        assertTrue(vm.getTags().get("calm.unheld").contains("{\"unique-id\":\"lost\""));
        assertTrue(vm.getTags().get("calm.deployed-in").contains("\"nodes\":[\"gone\"]"));
    }

    @Test
    void shouldSayEverySortOfThingItWeakensOrLoses() {
        // `api.v1` is rewritten and `DB` differs by its case only; `web` is composed twice, and `cluster` hosts `job`
        val everything = write(
            "everything.json",
            """
            {
              "$schema": "https://calm.finos.org/release/1.0/meta/calm.json",
              "title": "All",
              "metadata": [{ "owner": "me" }],
              "controls": {},
              "flows": [{ "unique-id": "order" }],
              "adrs": ["adr.md"],
              "nodes": [
                { "unique-id": "customer", "node-type": "actor", "name": "Customer", "description": "Customer" },
                {
                  "unique-id": "shop", "node-type": "system", "name": "Shop", "description": "Shop",
                  "controls": {}, "details": { "detailed-architecture": "shop.json" }
                },
                {
                  "unique-id": "platform", "node-type": "system", "name": "Platform", "description": "Platform",
                  "metadata": { "a": "b" }, "costCenter": 1, "team": "t"
                },
                { "unique-id": "web", "node-type": "service", "name": "Web", "description": "Web" },
                { "unique-id": "DB", "node-type": "database", "name": "DB", "description": "" },
                { "unique-id": "host", "node-type": "system", "name": "Host", "description": "Host" },
                {
                  "unique-id": "api.v1", "node-type": "service", "name": "API", "description": "API",
                  "interfaces": [{ "unique-id": "https", "port": 443 }]
                },
                { "unique-id": "cluster", "node-type": "system", "name": "Cluster", "description": "Cluster" },
                { "unique-id": "job", "node-type": "service", "name": "Job", "description": "Job" }
              ],
              "relationships": [
                {
                  "unique-id": "uses",
                  "relationship-type": { "interacts": { "actor": "customer", "nodes": ["shop", "platform"] } },
                  "controls": {}
                },
                {
                  "unique-id": "shop-parts",
                  "description": "holds",
                  "relationship-type": { "composed-of": { "container": "shop", "nodes": ["web"] } }
                },
                {
                  "unique-id": "platform-parts",
                  "relationship-type": { "composed-of": { "container": "platform", "nodes": ["web", "DB"] } }
                },
                {
                  "unique-id": "on-host",
                  "relationship-type": { "deployed-in": { "container": "host", "nodes": ["api.v1", "cluster"] } }
                },
                {
                  "unique-id": "on-cluster",
                  "relationship-type": { "deployed-in": { "container": "cluster", "nodes": ["job"] } }
                },
                {
                  "unique-id": "web-to-db",
                  "description": "",
                  "protocol": "JDBC",
                  "relationship-type": {
                    "connects": { "source": { "node": "web" }, "destination": { "node": "DB", "interfaces": ["sql"] } }
                  }
                },
                {
                  "unique-id": "across",
                  "relationship-type": {
                    "connects": { "source": { "node": "api.v1" }, "destination": { "node": "host", "weight": 2 } }
                  }
                },
                { "unique-id": "choose", "relationship-type": { "options": [] } }
              ]
            }
            """
        );
        val folder = dir.resolve("everything");
        val result = importCalm(everything, folder);
        assertEquals(0, result.exit(), result.err());
        assertEquals(
            """
            warning: `interfaces` kept only in tags: 2
            warning: `controls` kept only in tags: 3
            warning: `flows` kept only in tags: 1
            warning: `adrs` kept only in tags: 1
            warning: `details` kept only in tags: 1
            warning: `protocol` kept only in tags: 1
            warning: `metadata` kept only in tags: 2
            warning: keys that CALM does not name, kept only in tags: 3
            warning: relationships written only in tags: 2
            warning: `interacts` relationships written as one relationship for each node: 1
            warning: descriptions of `composed-of` and `deployed-in` relationships kept only in tags: 1
            warning: empty or non-text values kept only in tags: 2
            warning: `$schema` that the export replaces with the CALM 1.4 one: 1
            warning: members of `composed-of` relationships written only in tags, their other members being nested: 1
            warning: members of `deployed-in` relationships written only in tags, their other members being hosted: 1
            warning: the id of the CALM node `api.v1` is written as api_v1
            """,
            result.err()
        );

        // nothing else to tell: every member is held, and the ids and the `$schema` are those the export writes
        val interfaces = write(
            "interfaces.json",
            """
            {
              "$schema": "https://calm.finos.org/release/1.4/meta/calm.json",
              "nodes": [
                {
                  "unique-id": "api", "node-type": "service", "name": "API", "description": "API",
                  "interfaces": [{ "unique-id": "https", "port": 443 }]
                },
                { "unique-id": "db", "node-type": "database", "name": "DB", "description": "DB" },
                { "unique-id": "sys", "node-type": "system", "name": "Sys", "description": "Sys" },
                { "unique-id": "host", "node-type": "system", "name": "Host", "description": "Host" }
              ],
              "relationships": [
                { "unique-id": "parts", "relationship-type": { "composed-of": { "container": "sys", "nodes": ["db"] } } },
                { "unique-id": "on", "relationship-type": { "deployed-in": { "container": "host", "nodes": ["api"] } } },
                {
                  "unique-id": "reads",
                  "description": "reads",
                  "relationship-type": { "connects": { "source": { "node": "api" }, "destination": { "node": "db" } } }
                }
              ]
            }
            """
        );
        val only = importCalm(interfaces, dir.resolve("interfaces"));
        assertEquals(0, only.exit(), only.err());
        assertEquals("warning: `interfaces` kept only in tags: 1\n", only.err());
    }

    @Test
    void shouldRefuseWhatItCannotReadAsAnArchitecture() {
        val node = "{\"unique-id\": \"a\", \"node-type\": \"system\", \"name\": \"A\", \"description\": \"A\"}";
        val link = "{\"unique-id\": \"r\", \"relationship-type\": {\"options\": []}}";
        val cases = new LinkedHashMap<String, String>();
        cases.put("{\"moments\": []}", "is a CALM timeline: timelines are not imported yet");
        cases.put("{\"properties\": {\"nodes\": {}}}", "is not a CALM architecture: it has no `nodes` list");
        cases.put("{\"nodes\": {}}", "is not a CALM architecture: it has no `nodes` list");
        cases.put("[]", "is not a CALM architecture: it is not a JSON object");
        cases.put("{\"nodes\": [" + node + ", " + node + "]}", "two entries of `nodes` have the `unique-id` `a`");
        cases.put(
            "{\"nodes\": [" + node + "], \"relationships\": [" + link + ", " + link + "]}",
            "two entries of `relationships` have the `unique-id` `r`"
        );
        cases.put("{\"nodes\": [{\"name\": \"A\"}]}", "entry 1 of `nodes` has no `unique-id` text");
        cases.put("{\"nodes\": [{\"unique-id\": 1}]}", "entry 1 of `nodes` has no `unique-id` text");
        cases.put(
            "{\"nodes\": [" + node + "], \"relationships\": [\"r\"]}",
            "entry 1 of `relationships` is not an object"
        );
        cases.put("{\"nodes\": [" + node + "], \"relationships\": {}}", "its `relationships` is no list");
        cases.put("{\"nodes\": [], \"relationships\": []}", "has no node");
        cases.put("{\"nodes\": [], \"flows\": [{\"unique-id\": \"f\"}]}", "has no node");
        // what a reader would drop without a word
        cases.put("{\"nodes\": [" + node + "]} {}", "cannot be read as JSON");
        cases.put("{\"nodes\": [], \"nodes\": [" + node + "]}", "cannot be read as JSON");
        // valid JSON, but no number Java can hold
        cases.put("{\"nodes\": [" + node + "], \"n\": 1e9999999999}", "cannot be read as JSON");
        // kept on the first node, in a manifest longer than a load reads
        cases.put(
            "{\"nodes\": [" + node + "], \"metadata\": {\"long\": \"" + "x".repeat(3 * 1024 * 1024) + "\"}}",
            "too much to keep on one element"
        );
        cases.forEach((content, why) -> {
            val input = write("refused.json", content);
            val folder = dir.resolve("refused");
            val message = refusal(importCalm(input, folder));
            assertTrue(message.contains(why), content + " -> " + message);
            assertFalse(Files.exists(folder), content);
        });
    }

    @Test
    void shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder() {
        val folder = dir.resolve("out/workspace");
        assertTrue(refusal(importCalm(dir.resolve("none.json"), folder)).contains("cannot read"));
        assertTrue(refusal(importCalm(dir, folder)).contains("is a folder"));
        assertTrue(refusal(importCalm(write("text.json", "nodes:"), folder)).contains("cannot be read as JSON"));
        assertFalse(Files.exists(dir.resolve("out")), "nothing is written");

        val sample = SAMPLES.resolve("shop.architecture.json");
        val file = write("taken.txt", "mine");
        assertTrue(refusal(importCalm(sample, file)).contains("is a file"));
        assertEquals("mine", read(file));
        val filled = write("filled/mine.txt", "mine").getParent();
        assertTrue(refusal(importCalm(sample, filled)).contains("is not empty"));
        assertEquals(List.of("mine.txt"), files(filled));

        val before = files(dir);
        val input = write(
            "paths.json",
            """
            {"nodes": [
              {"unique-id": "../../x", "node-type": "system", "name": "A", "description": "A"},
              {"unique-id": "/etc/x", "node-type": "system", "name": "B", "description": "B"},
              {"unique-id": "..", "node-type": "system", "name": "C", "description": "C"}
            ]}
            """
        );
        val result = importCalm(input, folder);
        assertEquals(0, result.exit(), result.err());
        // no `$schema` to replace: only the rewritten ids are told
        assertEquals(
            """
            warning: the id of the CALM node `../../x` is written as x
            warning: the id of the CALM node `/etc/x` is written as etc_x
            warning: the id of the CALM node `..` is written as node_3
            """,
            result.err()
        );
        assertEquals(
            List.of(
                "out/workspace/.archicode.yaml",
                "out/workspace/manifests/application/etc_x.yaml",
                "out/workspace/manifests/application/node_3.yaml",
                "out/workspace/manifests/application/x.yaml"
            ),
            files(dir)
                .stream()
                .filter(path -> !before.contains(path) && !"paths.json".equals(path))
                .toList()
        );
        assertFalse(Files.exists(Path.of("/etc/x.yaml")));
        // a document with no `relationships` key says so, and the export is not to add one
        assertEquals(
            "{\"document\":{}%2C\"absent\":[\"relationships\"]}",
            application(load(folder), "x").getTags().get("calm.moment.baseline")
        );

        // a kept value cut short by hand: the export names the element and the tag, and writes nothing
        val shop = dir.resolve("cut");
        assertEquals(0, importCalm(sample, shop).exit());
        val manifest = shop.resolve("manifests/application/shop.api.yaml");
        val kept = read(manifest);
        val cut = kept.replace("443}]", "443");
        assertNotEquals(kept, cut);
        write("cut/manifests/application/shop.api.yaml", cut);
        val exported = dir.resolve("exported");
        val message = refusal(
            run("-w", shop.resolve(".archicode.yaml").toString(), "export", "calm", "-o", exported.toString())
        );
        assertTrue(message.startsWith("error: the tag `calm.interfaces` of application `shop.api` "), message);
        assertFalse(Files.exists(exported), "nothing is written");
    }

    @Test
    void shouldListImportCalmInTheGuideAndTheManual() {
        val guide = run("guide");
        assertEquals(0, guide.exit(), guide.err());
        assertTrue(guide.out().contains("\n- `archicode import calm` `<architecture>`: "), "the guide");
        val size = guide.out().getBytes(StandardCharsets.UTF_8).length;
        assertTrue(size <= GuideTest.BUDGET, "the guide is " + size + " bytes, the budget " + GuideTest.BUDGET);
        assertTrue(
            read(Path.of("src/doc/README.adoc")).lines().anyMatch(".archicode import calm"::equals),
            "the command reference of the manual"
        );
    }

    /**
     * The workspace that the editor test {@code calm-import-workspace.test.js} opens is what the command writes. Only the
     * id of the workspace differs from one import to the next. To regenerate it after a change of the importer that is
     * meant, run {@code ./mvnw test -Dtest=CalmImportTest -Darchicode.golden.regenerate=true}, read the diff, and commit
     * it: the id stays.
     */
    @Test
    @SneakyThrows
    void shouldWriteTheExpectedWorkspaceThatTheEditorOpens() {
        val expected = SAMPLES.resolve("expected");
        val folder = dir.resolve("kept");
        val result = importCalm(SAMPLES.resolve("kept.architecture.json"), folder);
        assertEquals(0, result.exit(), result.err());

        // every element holds the id: the one drawn gives way, wherever it is, to that of the expected files
        val holder = "manifests/application/web.yaml";
        if (Files.exists(expected.resolve(holder))) {
            val drawn = workspaceId(read(folder.resolve(holder)));
            val kept = workspaceId(read(expected.resolve(holder)));
            for (val name : files(folder)) {
                Files.writeString(folder.resolve(name), read(folder.resolve(name)).replace(drawn, kept));
            }
        }
        if (Boolean.getBoolean("archicode.golden.regenerate")) {
            ImportFiles.disk().deleteTree(expected);
            TestFolders.copyTree(folder, expected);
        }

        assertEquals(files(expected), files(folder), "the files of the expected workspace");
        for (val name : files(folder)) {
            assertArrayEquals(
                Files.readAllBytes(expected.resolve(name)),
                Files.readAllBytes(folder.resolve(name)),
                "the bytes of " + name
            );
        }
    }

    private static String workspaceId(String manifest) {
        return WORKSPACE_ID.matcher(manifest).results().findFirst().orElseThrow().group();
    }

    private CliHarness.Result run(String... arguments) {
        return CliHarness.run(factory, errorOutput, arguments);
    }

    private CliHarness.Result importCalm(Path input, Path folder) {
        return run("import", "calm", input.toString(), "--output", folder.toString());
    }

    /** The one `error:` line of a command that failed, with no stack trace. */
    private static String refusal(CliHarness.Result result) {
        assertEquals(1, result.exit(), result.err());
        assertEquals("", result.out());
        assertTrue(result.err().startsWith("error: "), result.err());
        assertEquals(1, result.err().strip().lines().count(), result.err());
        return result.err();
    }

    private Workspace load(Path folder) {
        return workspaceFactory.create(folder.resolve(".archicode.yaml"));
    }

    private static Node application(Workspace workspace, String reference) {
        return (Node) workspace.appIndex.getElementByReference(reference);
    }

    private static Node technology(Workspace workspace, String reference) {
        return (Node) workspace.techIndex.getElementByReference(reference);
    }

    private static void assertElement(Node element, String kind, String type, String name, String description) {
        assertEquals(kind, element.getKind(), element.getId());
        assertEquals(type, NodeTypes.effectiveType(element), element.getId());
        assertEquals(name, element.getName(), element.getId());
        assertEquals(description, element.getDescription(), element.getId());
    }

    private static List<String> links(Node element) {
        return element.getRelationships().stream().map(CalmImportTest::link).toList();
    }

    private static String link(Relationship relationship) {
        return relationship.getDestination() + " " + relationship.getLabel();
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

    /** The files below a folder, as paths relative to it, sorted. */
    @SneakyThrows
    private static List<String> files(Path folder) {
        try (var paths = Files.walk(folder)) {
            return paths
                .filter(Files::isRegularFile)
                .map(path -> folder.relativize(path).toString().replace('\\', '/'))
                .sorted()
                .toList();
        }
    }
}
