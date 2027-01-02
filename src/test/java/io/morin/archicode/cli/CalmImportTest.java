package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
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

        sayEverySortOfThingOfATimeline();
        countEachArchitectureFileOfATimelineOnce();
        sayWhereNodesChangeReferenceOrLayer();
    }

    /**
     * One line for each node and plateau that holds it elsewhere than the last plateau under it that did, then what this
     * does to `diff`.
     */
    private void sayWhereNodesChangeReferenceOrLayer() {
        val changes =
            "warning: nodes change reference or layer: `diff` against a moment that is not stood on can show changes " +
            "the architectures do not have\n";
        val systems = List.of(node("a", "system"), node("b", "system"));
        val all = List.of(node("a", "system"), node("b", "system"), node("web", "service"));
        val alone = architecture(systems, List.of());
        val underA = architecture(all, List.of(composedOf("of", "a", "web")));
        val underB = architecture(all, List.of(composedOf("of", "b", "web")));

        // `three` only inherits what `two` moved
        assertEquals(
            """
            warning: the node `web` changes place: in the plateau two it is `b.web` of the application layer
            warning: the node `web` changes place: in the plateau four it is `a.web-2` of the application layer
            """ + changes,
            told(
                "there-and-back",
                false,
                Map.entry("baseline", underA),
                Map.entry("two", underB),
                Map.entry("three", underB),
                Map.entry("four", underA)
            )
        );
        val onlyA = architecture(List.of(node("a", "system")), List.of());
        assertEquals(
            "warning: the node `b` changes place: in the plateau four it is `b-2` of the application layer\n" + changes,
            told(
                "gone-and-back",
                false,
                Map.entry("baseline", alone),
                Map.entry("two", onlyA),
                Map.entry("three", onlyA),
                Map.entry("four", alone),
                Map.entry("five", alone)
            )
        );

        // neither future stands on the other, and no plateau under them has `web`
        assertEquals(
            changes,
            told(
                "two-places",
                true,
                Map.entry("baseline", alone),
                Map.entry("left", underA),
                Map.entry("right", underB)
            )
        );
        assertEquals(
            "",
            told("one-place", true, Map.entry("baseline", alone), Map.entry("left", underA), Map.entry("right", underA))
        );

        val hosted = List.of(node("env", "system"), node("box", "system"), node("api", "service"));
        val parts = composedOf("parts", "env", "box");
        assertEquals(
            "",
            told(
                "hosting-added",
                false,
                Map.entry("baseline", architecture(hosted, List.of(parts))),
                Map.entry("two", architecture(hosted, List.of(parts, deployedIn("run", "box", "api"))))
            )
        );

        // `x` is hosted, and so of the application layer, where `env` cannot compose it; then it is a host
        val nodes = List.of(node("env", "system"), node("box", "system"), node("x", "service"), node("api", "service"));
        val envParts = composedOf("env-parts", "env", "box", "x");
        assertEquals(
            """
            warning: members of `composed-of` relationships written only in tags, their other members being nested: 1
            warning: the node `x` changes place: in the plateau two it is `env.x` of the technology layer
            """ +
                changes +
                "warning: nodes change layer: `diff` shows them as removed and new\n",
            told(
                "two-layers",
                false,
                Map.entry("baseline", architecture(nodes, List.of(envParts, deployedIn("run", "box", "x")))),
                Map.entry("two", architecture(nodes, List.of(envParts, deployedIn("own", "x", "api"))))
            )
        );
    }

    /**
     * What the import of a timeline says on its error output. Its first moment is {@code baseline} and each architecture
     * has the name an export writes, so that no line is about an id or a file.
     *
     * @param areAlternatives whether each later moment follows the first, and not the one before it
     * @param moments         each with the text of its architecture
     */
    @SafeVarargs
    private String told(String name, boolean areAlternatives, Map.Entry<String, String>... moments) {
        val listed = new ArrayList<String>();
        for (val moment : moments) {
            val file = moment.getKey() + ".architecture.json";
            write(name + "/" + file, moment.getValue());
            val predecessor = areAlternatives && !listed.isEmpty() ? moments[0].getKey() : null;
            listed.add(moment(moment.getKey(), predecessor, file));
        }
        val timeline = write(name + "/timeline.json", timeline(listed.toArray(String[]::new)));
        val result = importCalm(timeline, dir.resolve(name + "-workspace"));
        assertEquals(0, result.exit(), result.err());
        return result.err();
    }

    /**
     * Two moments name one file and a third adds to what it holds, so that each node, relationship and file is met more
     * than once; the last has no node.
     */
    private void sayEverySortOfThingOfATimeline() {
        val url = "https://calm.example.com/second.json";
        val timeline = write(
            "told/timeline.json",
            """
            {
              "$schema": "https://calm.finos.org/release/1.0/meta/calm-timeline.json",
              "current-moment": "First Step",
              "metadata": { "owner": "me" },
              "team": "t",
              "moments": [
                { "unique-id": "First Step", "node-type": "moment", "name": "First", "description": "The first",
                  "adrs": ["adr.md"], "decision-status": "chosen", "decision-reason": "why",
                  "details": { "detailed-architecture": "a.json" } },
                { "unique-id": "second", "node-type": "moment", "name": "", "description": "",
                  "predecessor": "First Step", "decision-status": "proposed", "controls": {}, "metadata": { "a": 1 },
                  "note": "n", "details": { "detailed-architecture": "%s" } },
                { "unique-id": "Third", "node-type": "moment", "name": "Third", "predecessor": "second",
                  "valid-from": 7, "details": { "detailed-architecture": "a.json", "required-pattern": "p.json" } },
                { "unique-id": "step.4", "node-type": "moment", "name": "Fourth", "predecessor": "Third",
                  "details": { "detailed-architecture": "step_4.architecture.json" } }
              ]
            }
            """.formatted(url)
        );
        // `lone` is held by nothing; `cluster`, held by `env`, is a host that `box` cannot host
        val nodes = List.of(
            node("customer", "actor"),
            node("shop", "system"),
            with(node("platform", "system"), "\"metadata\": { \"a\": \"b\" }, \"team\": \"t\""),
            with(node("web", "service"), "\"interfaces\": [ { \"unique-id\": \"https\" } ]"),
            node("DB", "database").replace("\"description\": \"DB\"", "\"description\": \"\""),
            node("api.v1", "service"),
            node("env", "system"),
            node("box", "system"),
            node("cluster", "system"),
            node("job", "service"),
            node("lone", "system")
        );
        val relationships = List.of(
            with(interacts("uses", "customer", "shop", "platform"), "\"controls\": {}"),
            with(composedOf("a-shop-parts", "shop", "web"), "\"description\": \"holds\""),
            composedOf("b-platform-parts", "platform", "web", "DB"),
            composedOf("env-parts", "env", "box", "cluster"),
            deployedIn("on-box", "box", "api.v1", "cluster"),
            deployedIn("on-cluster", "cluster", "job"),
            deployedIn("idle", "lone", "web"),
            with(
                connects("web-to-db", "web", "DB").replace(
                    "\"node\": \"DB\"",
                    "\"node\": \"DB\", \"interfaces\": [\"sql\"]"
                ),
                "\"description\": \"\", \"protocol\": \"JDBC\""
            ),
            connects("across", "api.v1", "box").replace("\"node\": \"box\"", "\"node\": \"box\", \"weight\": 2")
        );
        val release =
            "\"$schema\": \"https://calm.finos.org/release/1.4/meta/calm.json\", \"metadata\": { \"v\": 1 }, ";
        write(
            "told/a.json",
            with(architecture(nodes, relationships), release + "\"flows\": [ { \"unique-id\": \"f\" } ]")
        );
        val more = new ArrayList<>(nodes);
        more.set(0, with(nodes.get(0), "\"controls\": {}"));
        more.add(node("cache", "database"));
        write(
            "told/second.json",
            with(architecture(more, relationships), release + "\"flows\": [ { \"unique-id\": \"g\" } ]")
        );
        write("told/step_4.architecture.json", architecture(List.of(), List.of(connects("gone", "web", "DB"))));
        val mapping = write("told/mapping.json", "{ \"%s\": \"second.json\" }".formatted(url));

        val result = run(
            "import",
            "calm",
            timeline.toString(),
            "--output",
            dir.resolve("told-workspace").toString(),
            "--url-to-local-file-mapping",
            mapping.toString()
        );

        assertEquals(0, result.exit(), result.err());
        assertEquals(
            """
            warning: `interfaces` kept only in tags: 2
            warning: `controls` kept only in tags: 3
            warning: `flows` kept only in tags: 2
            warning: `adrs` kept only in tags: 1
            warning: `details` kept only in tags: 2
            warning: `protocol` kept only in tags: 1
            warning: `metadata` kept only in tags: 5
            warning: keys that CALM does not name, kept only in tags: 4
            warning: relationships written only in tags: 2
            warning: `interacts` relationships written as one relationship for each node: 1
            warning: descriptions of `composed-of` and `deployed-in` relationships kept only in tags: 1
            warning: empty or non-text values kept only in tags: 4
            warning: `$schema` that the export replaces with the CALM 1.4 one: 1
            warning: members of `composed-of` relationships written only in tags, their other members being nested: 1
            warning: members of `deployed-in` relationships written only in tags, their other members being hosted: 1
            warning: descriptions of moments kept only in tags: 2
            warning: `current-moment` kept only in tags: 1
            warning: `decision-status` kept only in tags: 2
            warning: `decision-reason` kept only in tags: 1
            warning: `deployed-in` relationships written only in tags, their host being held by nothing: 1
            warning: `diff` shows no change of the flows, controls, adrs and metadata of a whole architecture: \
            they differ between the moments
            warning: the id of the CALM node `api.v1` is written as api_v1
            warning: the architecture `a.json` of the moment `First Step` is written as `baseline.architecture.json` \
            by an export
            warning: the architecture `a.json` of the moment `Third` is written as `third.architecture.json` by an export
            warning: the id of the CALM moment `First Step` is written as baseline
            warning: the id of the CALM moment `step.4` is written as step_4
            """,
            result.err()
        );
    }

    /**
     * Equal values of the whole document, though the files name other releases; paths only, and one file for two moments.
     * The timeline names the 1.4 `$schema`, which is not replaced.
     */
    private void countEachArchitectureFileOfATimelineOnce() {
        val timeline = write(
            "same/timeline.json",
            """
            { "$schema": "https://calm.finos.org/release/1.4/meta/calm-timeline.json", "moments": [
              { "unique-id": "one", "node-type": "moment", "name": "One",
                "details": { "detailed-architecture": "same.json" } },
              { "unique-id": "two", "node-type": "moment", "name": "Two",
                "details": { "detailed-architecture": "same.json" } },
              { "unique-id": "three", "node-type": "moment", "name": "Three",
                "details": { "detailed-architecture": "three.architecture.json" } }
            ] }
            """
        );
        val flows = "\"$schema\": \"https://calm.finos.org/release/%s/meta/calm.json\", \"flows\": []";
        write("same/same.json", with(architecture(List.of(node("shop", "system")), List.of()), flows.formatted("1.0")));
        write(
            "same/three.architecture.json",
            with(
                architecture(List.of(node("shop", "system"), node("db", "database")), List.of()),
                flows.formatted("1.1")
            )
        );

        val result = importCalm(timeline, dir.resolve("same-workspace"));

        assertEquals(0, result.exit(), result.err());
        assertEquals(
            """
            warning: `flows` kept only in tags: 2
            warning: `$schema` that the export replaces with the CALM 1.4 one: 2
            warning: the architecture `same.json` of the moment `one` is written as `baseline.architecture.json` by an export
            warning: the architecture `same.json` of the moment `two` is written as `two.architecture.json` by an export
            warning: the id of the CALM moment `one` is written as baseline
            """,
            result.err()
        );
    }

    @Test
    void shouldMakeAPlateauOfEachMomentOfATimeline() {
        // the root is listed second, two futures follow `Second Step`, and one of them has the id `baseline`
        val forked = write(
            "forked/timeline.json",
            """
            {
              "current-moment": "start",
              "metadata": { "owner": "me" },
              "moments": [
                { "unique-id": "Second Step", "node-type": "moment", "name": "Second", "description": "Second",
                  "predecessor": "start", "details": { "detailed-architecture": "second.json" } },
                { "unique-id": "start", "node-type": "moment", "name": "Start", "description": "The start",
                  "valid-from": "2026-01-01", "adrs": ["adr.md"], "details": { "detailed-architecture": "start.json" } },
                { "unique-id": "baseline", "node-type": "moment", "name": "Keep", "description": "Keep",
                  "predecessor": "Second Step", "details": { "detailed-architecture": "keep.json" } },
                { "unique-id": "??", "predecessor": "Second Step",
                  "details": { "detailed-architecture": "ledger.json" } }
              ]
            }
            """
        );
        val guest = node("guest", "actor");
        val shop = node("shop", "system");
        val web = node("web", "service");
        val api = node("api", "service");
        val db = node("db", "database");
        val prod = node("prod", "system");
        val box = node("box", "system");
        val spare = node("spare", "system");
        val audit = node("audit", "system");
        val uses = interacts("uses", "user", "shop");
        val reads = connects("reads", "web", "db");
        val calls = connects("calls", "web", "api");
        // `also` is walked before `parts`: `web` keeps the holder it had all the same
        val also = composedOf("also", "db", "web");
        val parts = composedOf("parts", "shop", "web", "api");
        val env = composedOf("env", "prod", "box", "spare");
        val run = deployedIn("run", "box", "web", "api");
        val idle = deployedIn("idle", "spare", "db");
        write(
            "forked/start.json",
            architecture(
                List.of(node("user", "actor"), guest, shop, web, db, node("mail", "system"), prod, box, spare),
                List.of(
                    composedOf("parts", "shop", "web"),
                    uses,
                    reads,
                    connects("sends", "shop", "mail"),
                    env,
                    deployedIn("run", "box", "web"),
                    idle
                )
            )
        );
        write(
            "forked/second.json",
            architecture(
                List.of(spare, box, api, db, web, shop, node("user", "system"), prod, guest),
                List.of(idle, run, env, calls, reads, uses, parts, also)
            )
        );
        write(
            "forked/keep.json",
            architecture(
                List.of(
                    node("user", "system"),
                    guest,
                    shop,
                    web,
                    api,
                    node("cache", "database"),
                    audit,
                    prod,
                    box,
                    spare
                ),
                List.of(parts, uses, calls, connects("stores", "api", "cache"), env, run)
            )
        );
        write(
            "forked/ledger.json",
            architecture(
                List.of(node("user", "system"), guest, shop, web, api, db, node("ledger", "system"), audit, prod, box),
                List.of(
                    parts,
                    uses,
                    calls,
                    reads,
                    connects("writes", "api", "ledger"),
                    composedOf("env", "prod", "box"),
                    run,
                    also
                )
            )
        );
        val folder = dir.resolve("forked-workspace");
        val result = importCalm(forked, folder);
        assertEquals(0, result.exit(), result.err());
        assertEquals("imported 13 elements and 6 relationships into " + folder + "\n", result.out());

        assertEquals(
            List.of(
                "baseline Start 2026-01-01 null",
                "second_step Second null baseline",
                "baseline_2 Keep null second_step",
                "plateau_4 null null second_step"
            ),
            plateaus(folder)
        );
        // `guest` is an actor with no member wherever it is; `user` is a system in one moment, so it is one everywhere
        val always = List.of("guest person actor", "shop system system", "shop.web container service");
        val hosted = List.of("prod environment system", "prod.box node system", "prod.box hosts shop.web");
        assertEquals(
            graph(
                always,
                hosted,
                List.of("user system actor", "db system database", "mail system system", "prod.spare node system"),
                List.of("user -> shop", "shop.web -> db", "shop -> mail", "prod.spare hosts db")
            ),
            graph(folder, "baseline")
        );
        val later = List.of("user system system", "shop.api container service", "prod.box hosts shop.api");
        val calling = List.of("user -> shop", "shop.web -> shop.api");
        assertEquals(
            graph(
                always,
                hosted,
                later,
                calling,
                List.of("db system database", "shop.web -> db", "prod.spare node system", "prod.spare hosts db")
            ),
            graph(folder, "second_step")
        );
        assertEquals(
            graph(
                always,
                hosted,
                later,
                calling,
                List.of("cache system database", "audit system system", "shop.api -> cache", "prod.spare node system")
            ),
            graph(folder, "baseline_2")
        );
        assertEquals(
            graph(
                always,
                hosted,
                later,
                calling,
                List.of(
                    "db system database",
                    "shop.web -> db",
                    "ledger system system",
                    "audit system system",
                    "shop.api -> ledger"
                )
            ),
            graph(folder, "plateau_4")
        );

        // the first node of the first architecture keeps what each moment says, and no patch changes that
        val imported = new TreeSet<String>();
        for (val plateau : List.of("baseline", "second_step", "baseline_2", "plateau_4")) {
            val workspace = load(folder, plateau);
            val tags = application(workspace, "user").getTags();
            assertEquals(
                json(
                    """
                    { "moment": { "position": 1,
                        "values": { "adrs": ["adr.md"], "description": "The start", "unique-id": "start" } },
                      "timeline": { "current-moment": "start", "metadata": { "owner": "me" } } }
                    """
                ),
                kept(tags.get("calm.moment.baseline")),
                plateau
            );
            assertEquals(
                json(
                    """
                    { "members": { "parts": ["web", "api"], "run": ["web", "api"] },
                      "moment": { "position": 0,
                        "values": { "description": "Second", "predecessor": "start", "unique-id": "Second Step" } } }
                    """
                ),
                kept(tags.get("calm.moment.second_step")),
                plateau
            );
            assertEquals(
                json(
                    """
                    { "members": { "parts": ["web", "api"], "run": ["web", "api"] },
                      "moment": { "position": 3, "values": { "predecessor": "Second Step", "unique-id": "??" },
                        "absent": ["name", "description", "node-type"] } }
                    """
                ),
                kept(tags.get("calm.moment.plateau_4")),
                plateau
            );
            for (val index : List.of(workspace.appIndex, workspace.techIndex)) {
                for (val reference : index.listAllElementReferences(element -> true)) {
                    val kept = ((Node) index.getElementByReference(reference)).getTags().get("calm.imported");
                    if (kept != null) {
                        imported.add(kept);
                    }
                }
            }
        }
        // what an export could not know, of every moment, is the same text wherever it is, in every plateau
        assertEquals(1, imported.size(), imported.toString());
        assertEquals(
            json(
                """
                { "moments": {
                    "baseline": {},
                    "second_step": { "document": ["members"], "tagged": ["also"] },
                    "baseline_2": { "document": ["members"] },
                    "plateau_4": { "document": ["members"], "tagged": ["also"] } } }
                """
            ),
            kept(imported.first())
        );

        // with no predecessor the moments follow one another; two are named by URL, and the last one has no node
        val start = "https://calm.example.com/start.json";
        val end = "https://calm.example.com/end.json";
        val chain = write(
            "chain/timeline.json",
            """
            { "moments": [
              { "unique-id": "one", "node-type": "moment", "name": "One", "details": { "detailed-architecture": "%s" } },
              { "unique-id": "two", "node-type": "moment", "name": "Two",
                "details": { "detailed-architecture": "two.json" } },
              { "unique-id": "three", "node-type": "moment", "name": "Three",
                "details": { "detailed-architecture": "%s" } }
            ] }
            """.formatted(start, end)
        );
        // nothing holds `host`: it hosts nothing here
        // and `app` goes with what it holds: one patch removes both
        val alone = architecture(
            List.of(node("app", "system"), node("web", "service"), node("host", "system")),
            List.of(composedOf("of", "app", "web"), connects("talks", "web", "host"), deployedIn("on", "host", "web"))
        );
        write("files/start.json", alone);
        write("chain/two.json", alone);
        write("files/end.json", architecture(List.of(), List.of(connects("talks", "web", "host"))));
        val mapping = write(
            "maps/mapping.json",
            "{ \"%s\": \"../files/start.json\", \"%s\": \"../files/end.json\" }".formatted(start, end)
        );
        val chained = dir.resolve("chain-workspace");
        val mapped = run(
            "import",
            "calm",
            chain.toString(),
            "--output",
            chained.toString(),
            "--url-to-local-file-mapping",
            mapping.toString()
        );
        assertEquals(0, mapped.exit(), mapped.err());
        assertEquals("imported 3 elements and 1 relationships into " + chained + "\n", mapped.out());
        assertEquals(
            List.of("baseline One null null", "two Two null baseline", "three Three null two"),
            plateaus(chained)
        );
        val held = graph(
            List.of("app system system", "app.web container service", "host system system", "app.web -> host")
        );
        assertEquals(held, graph(chained, "baseline"));
        assertEquals(held, graph(chained, "two"));
        assertEquals(Set.of(), graph(chained, "three"));
        val records = application(load(chained, "two"), "app").getTags();
        assertTrue(application(load(chained, "two"), "host").getTags().get("calm.unheld").contains("\"on\""));
        assertEquals(
            json("{ \"detailed-architecture\": \"%s\" }".formatted(start)),
            kept(records.get("calm.moment.baseline")).at("/moment/values/details")
        );
        // no element can keep the relationships of an architecture with no node: the record of its moment does
        assertEquals(
            json(
                """
                [ { "unique-id": "talks", "relationship-type":
                    { "connects": { "source": { "node": "web" }, "destination": { "node": "host" } } } } ]
                """
            ),
            kept(records.get("calm.moment.three")).get("unheld")
        );
        assertEquals(json("[\"talks\"]"), kept(records.get("calm.imported")).at("/moments/three/tagged"));

        // a timeline of one moment has its plateau
        val single = write(
            "single/timeline.json",
            """
            { "moments": [ { "unique-id": "only", "name": "Only",
              "details": { "detailed-architecture": "only.json" } } ] }
            """
        );
        write("single/only.json", architecture(List.of(node("shop", "system")), List.of()));
        val one = dir.resolve("single-workspace");
        val only = importCalm(single, one);
        assertEquals(0, only.exit(), only.err());
        assertEquals(List.of("baseline Only null null"), plateaus(one));
        assertEquals(graph(List.of("shop system system")), graph(one, "baseline"));

        // an architecture alone has no URL to map: the mapping is not read
        val unread = run(
            "import",
            "calm",
            dir.resolve("single/only.json").toString(),
            "--output",
            dir.resolve("only-workspace").toString(),
            "--url-to-local-file-mapping",
            dir.resolve("none.json").toString()
        );
        assertEquals(0, unread.exit(), unread.err());
    }

    @Test
    void shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange() {
        val timeline = write(
            "steps/timeline.json",
            """
            {
              "metadata": { "owner": "me" },
              "moments": [
                { "unique-id": "now", "node-type": "moment", "name": "Now", "description": "Today",
                  "valid-from": "2026-01-01", "details": { "detailed-architecture": "now.json" } },
                { "unique-id": "next", "node-type": "moment", "name": "Next", "description": "Tomorrow",
                  "valid-from": "2027-01-01", "predecessor": "now", "adrs": ["next.md"], "metadata": { "a": 1 },
                  "details": { "detailed-architecture": "next.json" } }
              ]
            }
            """
        );
        val customer = node("customer", "actor");
        val shop = node("shop", "system");
        val web = with(node("web", "service"), "\"metadata\": { \"a\": 1, \"b\": { \"c\": 2, \"d\": 3 } }");
        // the same, its keys written in another order
        val reordered = with(node("web", "service"), "\"metadata\": { \"b\": { \"d\": 3, \"c\": 2 }, \"a\": 1 }");
        val api = node("api", "service");
        val db = node("db", "database");
        val prod = node("prod", "system");
        val box = node("box", "system");
        val uses = interacts("uses", "customer", "shop");
        val reads = connects("reads", "api", "db");
        // the model holds neither: one goes from a layer to the other, the other names no node
        val across = connects("across", "api", "box");
        val ask = relationship(
            "ask",
            "\"options\": [ { \"description\": \"d\", \"nodes\": [], \"relationships\": [] } ]"
        );
        val parts = composedOf("parts", "shop", "web", "api");
        val env = composedOf("env", "prod", "box");
        val run = deployedIn("run", "box", "web", "api");
        write(
            "steps/now.json",
            with(
                architecture(
                    List.of(customer, shop, web, api, db, prod, box),
                    List.of(parts, uses, reads, across, ask, env, run)
                ),
                "\"metadata\": { \"v\": 1 }, \"flows\": [ { \"unique-id\": \"f\" } ], \"adrs\": [\"one.md\"]"
            )
        );
        write(
            "steps/next.json",
            with(
                architecture(
                    List.of(
                        node("cache", "database"),
                        box,
                        prod,
                        db,
                        api,
                        reordered,
                        shop.replace("\"description\": \"shop\"", "\"description\": \"Sells more\""),
                        customer
                    ),
                    List.of(run, env, ask, across, connects("stores", "api", "cache"), reads, uses, parts)
                ),
                "\"metadata\": { \"v\": 2 }, \"flows\": [ { \"unique-id\": \"g\" } ], \"adrs\": [\"two.md\"], \"controls\": {}"
            )
        );
        val folder = dir.resolve("steps-workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());

        val diff = run("diff", "-w", folder.resolve(".archicode.yaml").toString(), "--plateau", "next", "-f", "json");
        assertEquals(0, diff.exit(), diff.err());
        assertEquals("", diff.err());
        val changes = new TreeSet<String>();
        for (val row : json(diff.out()).path("changes")) {
            changes.add(
                Stream.of("thing", "layer", "reference", "destination", "change", "natures")
                    .filter(row::has)
                    .map(key -> row.get(key).isArray() ? row.get(key).toString() : row.get(key).asText())
                    .collect(Collectors.joining(" "))
            );
        }
        assertEquals(
            Set.of(
                "element application cache new []",
                "element application shop changed [\"description\"]",
                "element application shop.api changed [\"relationships-added\"]",
                "relationship application shop.api cache new []"
            ),
            changes
        );

        nameOnlyWhatDiffersAfterMovesAndReturns();
        nameOnlyWhatDiffersWhenHostingsChange();
    }

    /**
     * A hosting is added on nodes already there then removed, and a host at the top gains a holder: no node is new or
     * removed, and the hosting that every moment says alike is no change of the deployment.
     */
    private void nameOnlyWhatDiffersWhenHostingsChange() {
        val nodes = List.of(
            node("env", "system"),
            node("box", "system"),
            node("api", "service"),
            node("site", "system"),
            node("rack", "system"),
            node("job", "service")
        );
        val parts = composedOf("env-parts", "env", "box");
        val added = deployedIn("run", "box", "api");
        // said alike in every moment, while `rack` is at the top only in the first
        val alike = deployedIn("own", "rack", "job");
        val held = composedOf("site-parts", "site", "rack");
        write("hostings/m0.json", architecture(nodes, List.of(parts, alike)));
        write("hostings/m1.json", architecture(nodes, List.of(parts, added, alike, held)));
        write("hostings/m2.json", architecture(nodes, List.of(parts, alike, held)));
        val timeline = write(
            "hostings/timeline.json",
            timeline(moment("m0", null, "m0.json"), moment("m1", null, "m1.json"), moment("m2", null, "m2.json"))
        );
        val folder = dir.resolve("hostings-workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());
        // counted once, although `rack` has a holder in the later moments
        assertTrue(
            result.err().contains("relationships written only in tags, their host being held by nothing: 1\n"),
            result.err()
        );

        val plateaus = List.of("baseline", "m1", "m2");
        val references = plateaus
            .stream()
            .map(plateau -> references(folder, plateau))
            .toList();
        BiFunction<Integer, Integer, Set<String>> changed = (base, target) ->
            changes(folder, plateaus.get(base), references.get(base), plateaus.get(target), references.get(target));
        // the tags of a container say which relationship names its members
        val hosting = "element box changed [\"tags\",\"deployment\"]";
        val holder = "element site changed [\"tags\"]";
        val gained = "element rack moved []";
        assertEquals(Set.of(hosting, holder, gained), changed.apply(0, 1), "the hosting is added");
        assertEquals(Set.of(holder, gained), changed.apply(0, 2), "the host has gained a holder");
        assertEquals(Set.of(hosting), changed.apply(1, 2), "the hosting is removed");
    }

    /**
     * A moment of the timeline of moves.
     *
     * @param holders  by node, the one that holds it, or empty, in the order of the document
     * @param claimers the containers that each name `s` in a {@code composed-of} of their own
     */
    private record Shown(Map<String, String> holders, List<String> claimers) {
        /** Each node as its id, followed by {@code :} and its holder when it has one. */
        static Shown of(String nodes, String... claimers) {
            val holders = new LinkedHashMap<String, String>();
            for (val node : nodes.split(" ")) {
                val parts = node.split(":");
                holders.put(parts[0], parts.length > 1 ? parts[1] : "");
            }
            return new Shown(holders, List.of(claimers));
        }

        boolean has(String node) {
            return holders.containsKey(node);
        }

        List<String> links() {
            return Stream.of("caller>web", "user>c")
                .filter(link -> has(link.split(">")[1]))
                .toList();
        }

        Set<String> hosted() {
            return Stream.of("job", "web").filter(this::has).collect(Collectors.toSet());
        }

        /** What the tags of a node say of its {@code composed-of} relationships. */
        String composing(String node) {
            val parts = holders
                .entrySet()
                .stream()
                .anyMatch(held -> !"s".equals(held.getKey()) && held.getValue().equals(node));
            if (!claimers.contains(node)) {
                return parts ? "parts" : "";
            }
            return node.equals(holders.get("s")) ? "holds s" : "names s";
        }

        String architecture() {
            val nodes = holders
                .keySet()
                .stream()
                .map(id -> node(id, Set.of("web", "page", "s", "job").contains(id) ? "service" : "system"))
                .toList();
            val members = new LinkedHashMap<String, List<String>>();
            holders.forEach((node, holder) -> {
                if (!holder.isEmpty() && !"s".equals(node)) {
                    members.computeIfAbsent(holder, absent -> new ArrayList<>()).add(node);
                }
            });
            val relationships = new ArrayList<String>();
            members.forEach((holder, held) ->
                relationships.add(composedOf(holder + "-parts", holder, held.toArray(String[]::new)))
            );
            claimers.forEach(claimer -> relationships.add(composedOf("claim-" + claimer, claimer, "s")));
            links().forEach(link -> relationships.add(connects(link, link.split(">")[0], link.split(">")[1])));
            relationships.add(
                deployedIn(
                    "run",
                    "box",
                    hosted()
                        .stream()
                        .sorted()
                        .toArray(String[]::new)
                )
            );
            return CalmImportTest.architecture(nodes, relationships);
        }
    }

    /**
     * Nodes move, leave and come back, several times over. Each moment is compared with each one it stands on: only what
     * the two architectures differ in shows, and a node under another reference is `moved`.
     */
    private void nameOnlyWhatDiffersAfterMovesAndReturns() {
        val rest = " caller user p q s:p env box:env job";
        val start = Shown.of("first a b web:a page:web c" + rest, "p", "q");
        // `web` is under `b`, the first node under `a`, `c` is gone, and `p` no longer names `s`
        val moved = Shown.of("first:a a b web:b page:web caller user p q s:q env box:env job", "q");
        val again = Shown.of("first a b web:a page:web c:a" + rest, "p", "q");
        val without = Shown.of("first a c:a" + rest, "p", "q");
        val returned = Shown.of("first a b web:b page:web c:a" + rest, "p", "q");
        // `c` comes back, is inherited by a moment that changes nothing of it, then moves under `a`
        val moments = List.of(start, moved, start, start, again, again, without, returned, without, again);
        val named = new ArrayList<String>();
        for (var i = 0; i < moments.size(); i++) {
            write("walk/m" + i + ".json", moments.get(i).architecture());
            named.add(moment("m" + i, null, "m" + i + ".json"));
        }
        val folder = dir.resolve("walk-workspace");
        val result = importCalm(write("walk/timeline.json", timeline(named.toArray(String[]::new))), folder);
        assertEquals(0, result.exit(), result.err());

        val plateaus = new ArrayList<String>();
        val references = new ArrayList<Map<String, String>>();
        for (var i = 0; i < moments.size(); i++) {
            plateaus.add(i == 0 ? "baseline" : "m" + i);
            references.add(references(folder, plateaus.get(i)));
            assertEquals(moments.get(i).holders(), holders(references.get(i)), "the holders in the moment " + i);
        }
        for (var i = 1; i < moments.size(); i++) {
            for (var j = 0; j < i; j++) {
                assertEquals(
                    expectedChanges(moments.get(j), references.get(j), moments.get(i), references.get(i)),
                    changes(folder, plateaus.get(j), references.get(j), plateaus.get(i), references.get(i)),
                    "the moment " + i + " against the moment " + j
                );
            }
        }
    }

    /** By layer and reference, the {@code unique-id} of each element of a plateau. */
    private Map<String, String> references(Path folder, String plateau) {
        val workspace = load(folder, plateau);
        val references = new LinkedHashMap<String, String>();
        Map.of("application", workspace.appIndex, "technology", workspace.techIndex).forEach((layer, index) ->
            index
                .listAllElementReferences(element -> true)
                .forEach(reference -> {
                    val node = (Node) index.getElementByReference(reference);
                    references.put(layer + " " + reference, kept(node.getTags().get("calm.unique-id")).asText());
                })
        );
        return references;
    }

    /** By node, the one that holds it in a plateau, or empty. */
    private static Map<String, String> holders(Map<String, String> references) {
        val holders = new LinkedHashMap<String, String>();
        references.forEach((reference, node) -> {
            val dot = reference.lastIndexOf('.');
            holders.put(node, dot < 0 ? "" : references.get(reference.substring(0, dot)));
        });
        return holders;
    }

    private static Set<String> expectedChanges(
        Shown base,
        Map<String, String> baseReferences,
        Shown target,
        Map<String, String> targetReferences
    ) {
        val changes = new TreeSet<String>();
        base.holders()
            .keySet()
            .stream()
            .filter(node -> !target.has(node))
            .forEach(node -> changes.add("element " + node + " removed []"));
        target
            .holders()
            .keySet()
            .stream()
            .filter(node -> !base.has(node))
            .forEach(node -> changes.add("element " + node + " new []"));
        val before = base.links();
        val after = target.links();
        before
            .stream()
            .filter(link -> !after.contains(link))
            .forEach(link -> changes.add("relationship " + link + " removed []"));
        after
            .stream()
            .filter(link -> !before.contains(link))
            .forEach(link -> changes.add("relationship " + link + " new []"));
        target
            .holders()
            .keySet()
            .stream()
            .filter(base::has)
            .forEach(node -> {
                val natures = new ArrayList<String>();
                if (!base.composing(node).equals(target.composing(node))) {
                    natures.add("\"tags\"");
                }
                if ("box".equals(node) && !base.hosted().equals(target.hosted())) {
                    natures.add("\"deployment\"");
                }
                if (after.stream().anyMatch(link -> link.startsWith(node + ">") && !before.contains(link))) {
                    natures.add("\"relationships-added\"");
                }
                if (before.stream().anyMatch(link -> link.startsWith(node + ">") && !after.contains(link))) {
                    natures.add("\"relationships-removed\"");
                }
                val isMoved = !referenceOf(baseReferences, node).equals(referenceOf(targetReferences, node));
                if (isMoved || !natures.isEmpty()) {
                    changes.add(
                        "element " + node + (isMoved ? " moved [" : " changed [") + String.join(",", natures) + "]"
                    );
                }
            });
        return changes;
    }

    private static String referenceOf(Map<String, String> references, String node) {
        return references
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue().equals(node))
            .map(Map.Entry::getKey)
            .findFirst()
            .orElseThrow();
    }

    /**
     * The rows of {@code diff}, each element said as its {@code unique-id}. The `kind` of a node that moves to or from
     * the top is left out: it follows from its holder.
     */
    private Set<String> changes(
        Path folder,
        String base,
        Map<String, String> baseReferences,
        String target,
        Map<String, String> targetReferences
    ) {
        val diff = run(
            "diff",
            "-w",
            folder.resolve(".archicode.yaml").toString(),
            "--plateau",
            target,
            "--against",
            base,
            "-f",
            "json"
        );
        assertEquals(0, diff.exit(), diff.err());
        // a node under another reference may leave an entry of `replaces` that says nothing of this base
        assertTrue(
            diff
                .err()
                .lines()
                .allMatch(line -> line.contains("replaces of ") && line.endsWith("ignored")),
            diff.err()
        );

        // no reference is given twice in a chain of plateaus
        val nodes = new LinkedHashMap<String, String>(baseReferences);
        nodes.putAll(targetReferences);
        val changes = new TreeSet<String>();
        for (val row : json(diff.out()).path("changes")) {
            val layer = row.path("layer").asText() + " ";
            val node = nodes.get(layer + row.path("reference").asText());
            val natures = new ArrayList<String>();
            row.path("natures").forEach(nature -> natures.add(nature.toString()));
            val isElement = "element".equals(row.path("thing").asText());
            val change = row.path("change").asText();
            if (
                isElement &&
                "moved".equals(change) &&
                referenceOf(baseReferences, node).contains(".") != referenceOf(targetReferences, node).contains(".")
            ) {
                natures.remove("\"kind\"");
            }
            changes.add(
                row.path("thing").asText() +
                    " " +
                    node +
                    (isElement ? "" : ">" + nodes.get(layer + row.path("destination").asText())) +
                    " " +
                    change +
                    " [" +
                    String.join(",", natures) +
                    "]"
            );
        }
        return changes;
    }

    @Test
    void shouldRefuseATimelineWhereANodeMovesOrComesBack() {
        val a = node("a", "system");
        val b = node("b", "system");
        val web = node("web", "service");
        write("moves/both.json", architecture(List.of(a, b), List.of()));
        write("moves/only-a.json", architecture(List.of(a), List.of()));
        write("moves/under-a.json", architecture(List.of(a, b, web), List.of(composedOf("of", "a", "web"))));
        write("moves/under-b.json", architecture(List.of(a, b, web), List.of(composedOf("of", "b", "web"))));
        // a hosting makes the tree of `env` one of the technology layer
        val hosted = List.of(node("env", "system"), node("box", "system"), node("api", "service"));
        val parts = composedOf("parts", "env", "box");
        write("moves/plain.json", architecture(hosted, List.of(parts)));
        write("moves/hosting.json", architecture(hosted, List.of(parts, deployedIn("run", "box", "api"))));

        val alone = graph(List.of("a system system", "b system system"));
        val underA = graph(List.of("a system system", "b system system", "a.web container service"));
        val underB = graph(List.of("a system system", "b system system", "b.web container service"));
        importsTheMoves(
            "moved",
            timeline(moment("one", null, "under-a.json"), moment("two", null, "under-b.json")),
            Map.of("baseline", underA, "two", underB)
        );
        // two futures, neither of which stands on the other
        importsTheMoves(
            "futures",
            timeline(
                moment("now", null, "both.json"),
                moment("left", "now", "under-a.json"),
                moment("right", "now", "under-b.json")
            ),
            Map.of("baseline", alone, "left", underA, "right", underB)
        );
        // `env` and `box` are of the technology layer before the hosting too
        val technology = List.of("env environment system", "env.box node system", "api system service");
        importsTheMoves(
            "layers",
            timeline(moment("one", null, "plain.json"), moment("two", null, "hosting.json")),
            Map.of("baseline", graph(technology), "two", graph(technology, List.of("env.box hosts api")))
        );
        // `box` is at the top before it hosts anything: nothing holds it there, but it is no host there either
        write("moves/nothing.json", architecture(hosted, List.of()));
        importsTheMoves(
            "late",
            timeline(moment("one", null, "nothing.json"), moment("two", null, "hosting.json")),
            Map.of(
                "baseline",
                graph(List.of("env environment system", "box environment system", "api system service")),
                "two",
                graph(technology, List.of("env.box hosts api"))
            )
        );
        importsTheMoves(
            "back",
            timeline(
                moment("one", null, "both.json"),
                moment("two", null, "only-a.json"),
                moment("three", null, "only-a.json"),
                moment("four", null, "both.json")
            ),
            Map.of(
                "baseline",
                alone,
                "two",
                graph(List.of("a system system")),
                "three",
                graph(List.of("a system system")),
                "four",
                graph(List.of("a system system", "b-2 system system"))
            )
        );

        // two futures add a node at the same place, and what a third removes, the others keep
        val folder = dir.resolve("added");
        val futures = write(
            "moves/timeline.json",
            timeline(
                moment("now", null, "both.json"),
                moment("less", "now", "only-a.json"),
                moment("left", "now", "under-a.json"),
                moment("right", "now", "under-a.json")
            )
        );
        val result = importCalm(futures, folder);
        assertEquals(0, result.exit(), result.err());
        assertEquals(underA, graph(folder, "left"));
        assertEquals(underA, graph(folder, "right"));
        assertEquals(graph(List.of("a system system")), graph(folder, "less"));
    }

    /**
     * A timeline of the folder {@code moves} is imported, writes nothing but below its output folder, and each plateau
     * named holds what is said of it.
     */
    private void importsTheMoves(String name, String content, Map<String, Set<String>> plateaus) {
        val input = write("moves/" + name + ".json", content);
        val before = files(dir);
        val folder = dir.resolve(name);
        val result = importCalm(input, folder);
        assertEquals(0, result.exit(), result.err());
        val written = files(dir)
            .stream()
            .filter(path -> !before.contains(path))
            .toList();
        assertTrue(written.stream().allMatch(path -> path.startsWith(name + "/")), written.toString());
        plateaus.forEach((plateau, held) -> assertEquals(held, graph(folder, plateau), name + " " + plateau));
    }

    @Test
    void shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack() {
        val a = node("a", "system");
        val b = node("b", "system");
        // a node that has the id a suffix would give to `b`
        val other = node("b-2", "system");
        val web = node("web", "service");
        val caller = node("caller", "system");
        val team = node("team", "system");
        val tool = node("tool", "service");
        val env = node("env", "system");
        val box = node("box", "system");
        val job = node("job", "service");
        val calls = connects("calls", "caller", "web");
        val parts = composedOf("env-parts", "env", "box");
        val run = deployedIn("run", "box", "web", "job");
        val teamParts = composedOf("team-parts", "team", "tool");
        write(
            "held/one.json",
            architecture(
                List.of(a, b, other, web, caller, team, tool, env, box, job),
                List.of(composedOf("a-parts", "a", "web"), calls, parts, run, teamParts)
            )
        );
        write(
            "held/two.json",
            architecture(
                List.of(a, b, other, web, caller, team, tool, env, box, job),
                List.of(composedOf("b-parts", "b", "web"), calls, parts, run, teamParts)
            )
        );
        // `b` goes with `web`, and `team` goes while `tool` stays
        write(
            "held/three.json",
            architecture(
                List.of(a, other, caller, tool, env, box, job),
                List.of(parts, deployedIn("run", "box", "job"))
            )
        );
        write(
            "held/four.json",
            architecture(
                List.of(a, b, other, web, caller, tool, env, box, job),
                List.of(composedOf("b-parts", "b", "web"), calls, parts, run)
            )
        );
        val timeline = write(
            "held/timeline.json",
            timeline(
                moment("one", null, "one.json"),
                moment("two", null, "two.json"),
                moment("three", null, "three.json"),
                moment("four", null, "four.json")
            )
        );
        val folder = dir.resolve("held-workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());
        // a link is one link wherever its destination is
        assertEquals("imported 10 elements and 1 relationships into " + folder + "\n", result.out());

        val always = List.of(
            "a system system",
            "b-2 system system",
            "caller system system",
            "env environment system",
            "env.box node system",
            "job system service",
            "env.box hosts job"
        );
        val teamed = List.of("team system system", "team.tool container service");
        assertEquals(
            graph(
                always,
                teamed,
                List.of("b system system", "a.web container service", "caller -> a.web", "env.box hosts a.web")
            ),
            graph(folder, "baseline")
        );
        assertEquals(
            graph(
                always,
                teamed,
                List.of("b system system", "b.web container service", "caller -> b.web", "env.box hosts b.web")
            ),
            graph(folder, "two")
        );
        assertEquals(graph(always, List.of("tool system service")), graph(folder, "three"));
        assertEquals(
            graph(
                always,
                List.of(
                    "tool system service",
                    "b-3 system system",
                    "b-3.web container service",
                    "caller -> b-3.web",
                    "env.box hosts b-3.web"
                )
            ),
            graph(folder, "four")
        );
        assertEquals("\"b\"", application(load(folder, "four"), "b-3").getTags().get("calm.unique-id"));

        holdANodeOfTwoLayers();
    }

    /**
     * `x` is hosted in one moment and a host in another, and so has two layers: a moment where it is neither takes that
     * of the nearest moment under it that says one, else of the first that does. `part`, which it holds, keeps one.
     */
    private void holdANodeOfTwoLayers() {
        val nodes = List.of(
            node("env", "system"),
            node("box", "system"),
            node("x", "service"),
            node("part", "service"),
            node("api", "service")
        );
        val envParts = composedOf("env-parts", "env", "box", "x");
        val xParts = composedOf("x-parts", "x", "part");
        write("layered/neither.json", architecture(nodes, List.of(envParts, xParts)));
        write("layered/hosted.json", architecture(nodes, List.of(envParts, xParts, deployedIn("run", "box", "x"))));
        write("layered/host.json", architecture(nodes, List.of(envParts, xParts, deployedIn("own", "x", "api"))));
        val timeline = write(
            "layered/timeline.json",
            timeline(
                moment("zero", null, "neither.json"),
                moment("one", null, "hosted.json"),
                moment("two", null, "neither.json"),
                moment("three", null, "host.json"),
                moment("four", null, "neither.json"),
                moment("five", null, "hosted.json")
            )
        );
        val folder = dir.resolve("layered-workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());

        val always = List.of("env environment system", "env.box node system", "api system service");
        val application = List.of("x system service", "part environment service");
        val technology = List.of("env.x node service", "env.x.part node service");
        assertEquals(graph(always, application), graph(folder, "baseline"));
        assertEquals(graph(always, application, List.of("env.box hosts x")), graph(folder, "one"));
        assertEquals(graph(always, application), graph(folder, "two"));
        assertEquals(graph(always, technology, List.of("env.x hosts api")), graph(folder, "three"));
        assertEquals(graph(always, technology), graph(folder, "four"));
        // back in the layer it left
        assertEquals(
            graph(always, List.of("x-2 system service", "part-2 environment service", "env.box hosts x-2")),
            graph(folder, "five")
        );
    }

    @Test
    void shouldRefuseWhatItCannotReadAsAnArchitecture() {
        val node = "{\"unique-id\": \"a\", \"node-type\": \"system\", \"name\": \"A\", \"description\": \"A\"}";
        val link = "{\"unique-id\": \"r\", \"relationship-type\": {\"options\": []}}";
        val cases = new LinkedHashMap<String, String>();
        cases.put("{\"moments\": []}", "has no moment");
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
        val none = dir.resolve("none.json");
        assertEquals("error: cannot read " + none + ": no such file\n", refusal(importCalm(none, folder)));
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

        refuseTheMistakesOfATimeline();
        writeNothingOutsideTheFolderOfATimeline();
        refuseTheValuesOfATimelineCutByHand();
    }

    /** A kept value of a later moment cut by hand, on an element and in the record of the moment. */
    private void refuseTheValuesOfATimelineCutByHand() {
        val shop = node("shop", "system");
        write("broken/one.json", architecture(List.of(shop), List.of()));
        write(
            "broken/two.json",
            architecture(List.of(shop, with(node("web", "service"), "\"interfaces\": [443]")), List.of())
        );
        val timeline = write(
            "broken/timeline.json",
            timeline(moment("one", null, "one.json"), moment("two", null, "two.json"))
        );
        val folder = dir.resolve("broken-workspace");
        assertEquals(0, importCalm(timeline, folder).exit());
        val exported = dir.resolve("broken-exported");

        Stream.of(
            // the element that only the second moment has
            new String[] {
                "manifests/plateaus/two/application/web.yaml",
                "[443]",
                "[443",
                "the tag `calm.interfaces` of application `web` "
            },
            // the record of the second moment, on the first node of the first
            new String[] {
                "manifests/application/shop.yaml",
                "calm.moment.two: \"{",
                "calm.moment.two: \"",
                "the tag `calm.moment.two` of application `shop` "
            }
        ).forEach(cut -> {
            val manifest = folder.resolve(cut[0]);
            val kept = read(manifest);
            val broken = kept.replace(cut[1], cut[2]);
            assertNotEquals(kept, broken, kept);
            write("broken-workspace/" + cut[0], broken);
            val message = refusal(
                run("-w", folder.resolve(".archicode.yaml").toString(), "export", "calm", "-o", exported.toString())
            );
            assertTrue(message.startsWith("error: " + cut[3]), message);
            assertFalse(Files.exists(exported), "nothing is written");
            write("broken-workspace/" + cut[0], kept);
        });
    }

    @Test
    void shouldImportATimelineWhoseHostNothingHolds() {
        val hosting = deployedIn("on", "host", "web");
        val alone = architecture(
            List.of(node("app", "system"), node("web", "service"), node("host", "system")),
            List.of(composedOf("of", "app", "web"), hosting)
        );
        write("loose/one.json", alone);
        write("loose/two.json", alone.replace("\"description\": \"web\"", "\"description\": \"Shows\""));
        val timeline = write(
            "loose/timeline.json",
            timeline(moment("one", null, "one.json"), moment("two", null, "two.json"))
        );
        val folder = dir.resolve("loose-workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());
        assertTrue(
            result
                .err()
                .contains(
                    "warning: `deployed-in` relationships written only in tags, their host being held by nothing: 1\n"
                ),
            result.err()
        );
        val held = graph(List.of("app system system", "app.web container service", "host system system"));
        assertEquals(held, graph(folder, "baseline"));
        assertEquals(held, graph(folder, "two"));

        val out = dir.resolve("loose-exported");
        val export = run("-w", folder.resolve(".archicode.yaml").toString(), "export", "calm", "-o", out.toString());
        assertEquals(0, export.exit(), export.err());
        assertEquals("", export.err());
        for (val plateau : List.of("baseline", "two")) {
            val relationships = json(read(out.resolve(plateau + ".architecture.json"))).get("relationships");
            assertTrue(
                StreamSupport.stream(relationships.spliterator(), false).anyMatch(json(hosting)::equals),
                plateau + ": " + relationships
            );
        }
    }

    /** Each mistake of a timeline is one line that names what is at fault, and writes nothing. */
    private void refuseTheMistakesOfATimeline() {
        val architecture = architecture(List.of(node("shop", "system")), List.of());
        write("timelines/a.json", architecture);
        write("timelines/empty.json", architecture(List.of(), List.of()));
        write("timelines/list.json", "[]");
        val url = "https://calm.example.com/a.json";
        val one = moment("one", null, "a.json");
        val cases = new LinkedHashMap<String, String>();
        cases.put("{\"moments\": {}}", "its `moments` is no list");
        cases.put(timeline(), "has no moment");
        cases.put(timeline(one, "[]"), "the entry 2 of `moments` is not an object");
        cases.put(timeline(one, "{\"unique-id\": 2}"), "the entry 2 of `moments` has no `unique-id` text");
        cases.put(timeline(one, one), "two entries of `moments` have the `unique-id` `one`");
        cases.put(
            timeline(one, moment("two", "zero", "a.json")),
            "the moment `two` names a `predecessor` that is no moment"
        );
        cases.put(
            timeline(one, with(moment("two", null, "a.json"), "\"predecessor\": 1")),
            "the moment `two` names a `predecessor` that is no moment"
        );
        // a cycle beside the first moment, and one with no first moment
        cases.put(
            timeline(one, moment("two", "three", "a.json"), moment("three", "two", "a.json")),
            "the moment `two` follows itself"
        );
        cases.put(timeline(moment("two", "two", "a.json")), "the moment `two` follows itself");
        cases.put(
            timeline(one, moment("two", null, "a.json"), moment("three", "one", "a.json")),
            "the moments `one`, `two` have no `predecessor`"
        );
        cases.put(timeline("{\"unique-id\": \"one\"}"), "the moment `one` has no `detailed-architecture`");
        cases.put(
            timeline("{\"unique-id\": \"one\", \"details\": {\"detailed-architecture\": 1}}"),
            "the moment `one` has no `detailed-architecture`"
        );
        cases.put(timeline(moment("one", null, "")), "the moment `one` has no `detailed-architecture`");
        cases.put(
            timeline(moment("one", null, "absent.json")),
            "error: %s: the moment `one`: cannot read %s: no such file\n".formatted(
                dir.resolve("timelines/timeline.json"),
                dir.resolve("timelines/absent.json")
            )
        );
        cases.put(timeline(moment("one", null, "\\u0000")), "the moment `one` is at no valid path");
        cases.put(timeline(moment("one", null, "list.json")), "list.json is not a CALM architecture");
        cases.put(
            timeline(moment("one", null, url)),
            "no local file is given for the URL `" + url + "` of the moment `one`"
        );
        cases.put(
            timeline(moment("one", null, "empty.json")),
            "empty.json, the architecture of the first moment `one`, has no node"
        );
        val folder = dir.resolve("mistaken");
        cases.forEach((content, why) -> {
            val message = refusal(importCalm(write("timelines/timeline.json", content), folder));
            assertTrue(message.contains(why), content + " -> " + message);
            assertFalse(Files.exists(folder), content);
        });

        val named = write("timelines/timeline.json", timeline(moment("one", null, url)));
        val mappings = new LinkedHashMap<String, String>();
        mappings.put("{}", "no local file is given for the URL `" + url + "`");
        mappings.put("[]", "is not a mapping of URLs to local files");
        // one that no moment asks for is no text either
        mappings.put("{\"" + url + "\": \"a.json\", \"b\": 1}", "is not a mapping of URLs to local files");
        mappings.put("a.json", "cannot be read as JSON");
        mappings.put("{\"" + url + "\": \"\\u0000\"}", "the moment `one` is at no valid path");
        // an empty file would name the folder of the mapping
        mappings.put("{\"" + url + "\": \"\"}", "an empty file is given for the URL `" + url + "` of the moment `one`");
        mappings.put(null, "cannot read ");
        mappings.forEach((content, why) -> {
            val mapping = content == null ? dir.resolve("no-mapping.json") : write("timelines/mapping.json", content);
            val message = refusal(
                run(
                    "import",
                    "calm",
                    named.toString(),
                    "--output",
                    folder.toString(),
                    "--url-to-local-file-mapping",
                    mapping.toString()
                )
            );
            assertTrue(message.contains(why), content + " -> " + message);
            assertFalse(Files.exists(folder), content);
        });
    }

    /** A moment id and a file reference that climb out of a folder: the reference is read, and nothing is written there. */
    private void writeNothingOutsideTheFolderOfATimeline() {
        val architecture = architecture(List.of(node("shop", "system")), List.of());
        write("x", architecture);
        write("in/deep/a.json", architecture);
        val timeline = write(
            "in/deep/timeline.json",
            timeline(moment("start", null, "a.json"), moment("../../x", null, "../../x"))
        );
        val before = files(dir);
        val folder = dir.resolve("climbing/workspace");
        val result = importCalm(timeline, folder);
        assertEquals(0, result.exit(), result.err());
        val written = files(dir)
            .stream()
            .filter(path -> !before.contains(path))
            .toList();
        assertTrue(written.contains("climbing/workspace/manifests/plateaus/x.yaml"), written.toString());
        assertTrue(written.stream().allMatch(path -> path.startsWith("climbing/workspace/")), written.toString());
    }

    private static String timeline(String... moments) {
        return "{ \"moments\": [%s] }".formatted(String.join(", ", moments));
    }

    /** A moment that names its architecture, and its predecessor unless that is null. */
    private static String moment(String id, String predecessor, String architecture) {
        val moment = "{ \"unique-id\": \"%s\", \"details\": { \"detailed-architecture\": \"%s\" } }".formatted(
            id,
            architecture
        );
        return predecessor == null ? moment : with(moment, "\"predecessor\": \"%s\"".formatted(predecessor));
    }

    @Test
    void shouldListImportCalmInTheGuideAndTheManual() {
        val guide = run("guide");
        assertEquals(0, guide.exit(), guide.err());
        assertTrue(guide.out().contains("\n- `archicode import calm` `<file>`:"), "the guide");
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

    /**
     * The editor test {@code calm-import-workspace.test.js} opens the workspace of each official example from one stored
     * file, which holds what the command writes. To regenerate it after a change of the importer or of the copy that is
     * meant, run {@code ./mvnw test
     * -Dtest=CalmImportTest#shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens
     * -Darchicode.golden.regenerate=true}, read the diff, and commit it.
     */
    @Test
    @SneakyThrows
    void shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens() {
        val stored = SAMPLES.resolve("official-workspaces.json");
        val documents = files(SAMPLES.resolve("official"))
            .stream()
            .filter(name -> name.endsWith(".json"))
            .toList();
        assertEquals(37, documents.size());

        // by document, then by file of its workspace, the text of the file
        val written = new TreeMap<String, Map<String, String>>();
        assertAll(documents.stream().map(document -> () -> written.put(document, workspaceOfTheExample(document))));
        if (Boolean.getBoolean("archicode.golden.regenerate")) {
            Files.writeString(
                stored,
                new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(written) + "\n"
            );
        }

        val expected = new ObjectMapper().readValue(
            read(stored),
            new TypeReference<Map<String, Map<String, String>>>() {}
        );
        val differing = Stream.concat(expected.keySet().stream(), written.keySet().stream())
            .distinct()
            .filter(document -> !Objects.equals(expected.get(document), written.get(document)))
            .sorted()
            .toList();
        assertEquals(List.of(), differing, "the documents whose stored workspace is not what the import writes");
    }

    /**
     * The files that the import of an official example writes, which the command line loads, with an id of zeros in place
     * of the one drawn for the workspace.
     */
    private Map<String, String> workspaceOfTheExample(String document) {
        val folder = dir.resolve("official").resolve(document);
        val result = importCalm(SAMPLES.resolve("official").resolve(document), folder);
        assertEquals(0, result.exit(), document + ": " + result.err());

        val workspace = load(folder);
        val drawn = Stream.of(workspace.appIndex, workspace.techIndex)
            .flatMap(index ->
                index
                    .listAllElementReferences(element -> true)
                    .stream()
                    .map(reference -> (Node) index.getElementByReference(reference))
            )
            .map(element -> kept(element.getTags().get("calm.workspace")).asText())
            .findFirst()
            .orElseThrow();
        val texts = new TreeMap<String, String>();
        for (val name : files(folder)) {
            texts.put(name, read(folder.resolve(name)).replace(drawn, "00000000-0000-0000-0000-000000000000"));
        }
        return texts;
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

    private Workspace load(Path folder, String plateau) {
        return workspaceFactory.create(folder.resolve(".archicode.yaml"), null, plateau);
    }

    /** Each plateau as its id, name, horizon and the one it overrides. */
    private List<String> plateaus(Path folder) {
        return load(folder, "baseline")
            .getPlateauTree()
            .nodes()
            .stream()
            .map(node -> node.id() + " " + node.name() + " " + node.horizon() + " " + node.parent())
            .toList();
    }

    @SafeVarargs
    private static Set<String> graph(List<String>... lines) {
        return Stream.of(lines).flatMap(List::stream).collect(Collectors.toSet());
    }

    /** What a plateau holds, which `query graph` reads with nothing to say: its elements, their links and hostings. */
    private Set<String> graph(Path folder, String plateau) {
        val read = run("query", "graph", "-w", folder.resolve(".archicode.yaml").toString(), "--plateau", plateau);
        assertEquals(0, read.exit(), read.err());
        assertEquals("", read.err());

        val workspace = load(folder, plateau);
        val lines = new TreeSet<String>();
        for (val index : List.of(workspace.appIndex, workspace.techIndex)) {
            for (val reference : index.listAllElementReferences(element -> true)) {
                val node = (Node) index.getElementByReference(reference);
                lines.add(reference + " " + node.getKind() + " " + NodeTypes.effectiveType(node));
                node.getRelationships().forEach(link -> lines.add(reference + " -> " + link.getDestination()));
                node.getApplications().forEach(application -> lines.add(reference + " hosts " + application));
            }
        }
        return lines;
    }

    @SneakyThrows
    private static JsonNode json(String text) {
        return new ObjectMapper().readTree(text);
    }

    /** The value a `calm.` tag keeps. */
    private static JsonNode kept(String tag) {
        return json(tag.replace("%2C", ",").replace("%25", "%"));
    }

    private static String node(String id, String type) {
        return with(
            "{ \"unique-id\": \"%s\", \"node-type\": \"%s\" }".formatted(id, type),
            "\"name\": \"%s\", \"description\": \"%1$s\"".formatted(id)
        );
    }

    /** A JSON object with more fields, after those it has. */
    private static String with(String object, String fields) {
        return object.substring(0, object.lastIndexOf('}')) + ", " + fields + " }";
    }

    private static String relationship(String id, String type) {
        return "{ \"unique-id\": \"%s\", \"relationship-type\": { %s } }".formatted(id, type);
    }

    private static String connects(String id, String from, String to) {
        return relationship(
            id,
            "\"connects\": { \"source\": { \"node\": \"%s\" }, \"destination\": { \"node\": \"%s\" } }".formatted(
                from,
                to
            )
        );
    }

    private static String interacts(String id, String actor, String... nodes) {
        return relationship(id, "\"interacts\": { \"actor\": \"%s\", \"nodes\": %s }".formatted(actor, texts(nodes)));
    }

    private static String composedOf(String id, String container, String... nodes) {
        return relationship(
            id,
            "\"composed-of\": { \"container\": \"%s\", \"nodes\": %s }".formatted(container, texts(nodes))
        );
    }

    private static String deployedIn(String id, String container, String... nodes) {
        return relationship(
            id,
            "\"deployed-in\": { \"container\": \"%s\", \"nodes\": %s }".formatted(container, texts(nodes))
        );
    }

    private static String texts(String... texts) {
        return Stream.of(texts)
            .map(text -> "\"" + text + "\"")
            .collect(Collectors.joining(", ", "[", "]"));
    }

    private static String architecture(List<String> nodes, List<String> relationships) {
        return "{ \"nodes\": [%s], \"relationships\": [%s] }".formatted(
            String.join(", ", nodes),
            String.join(", ", relationships)
        );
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
