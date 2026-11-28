package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.morin.archicode.viewpoint.Item;
import io.morin.archicode.viewpoint.ViewpointServiceRepository;
import io.morin.archicode.workspace.WorkspaceFactory;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * A technology tree whose nodes carry free types ({@code technology-typed/typed}) and its twin with no type and no
 * declaration ({@code technology-typed/twin}): the two draw the same boxes and links, list the same deployments and
 * derive the same dependencies, and the folders differ only by the keys {@code type} and {@code settings.node-types}.
 * The typed workspace file is not named {@code .archicode.yaml} in the repository (it declares {@code node-types}); it is
 * copied under that name here.
 */
@QuarkusTest
class TechnologyTypedNodesTest {

    private static final Path ROOT = Path.of("src/test/resources/technology-typed");
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());
    private static final ObjectMapper JSON = new ObjectMapper();

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @Inject
    WorkspaceFactory workspaceFactory;

    @Inject
    ViewpointServiceRepository viewpoints;

    @TempDir
    Path dir;

    @SneakyThrows
    private Path copy(String name, String workspaceFile) {
        val source = ROOT.resolve(name);
        val target = dir.resolve(name);
        Files.createDirectories(target.resolve("manifests"));
        Files.copy(source.resolve(workspaceFile), target.resolve(".archicode.yaml"));
        try (val files = Files.list(source.resolve("manifests"))) {
            for (val file : files.toList()) {
                Files.copy(file, target.resolve("manifests").resolve(file.getFileName().toString()));
            }
        }
        return target;
    }

    private Path typed() {
        return copy("typed", "typed.archicode.yaml");
    }

    private Path twin() {
        return copy("twin", ".archicode.yaml");
    }

    private CliHarness.Result run(Path folder, String... command) {
        val args = new ArrayList<String>(List.of("-w", folder.resolve(".archicode.yaml").toString()));
        args.addAll(List.of(command));
        return CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
    }

    @SneakyThrows
    private static Map<String, String> filesUnder(Path folder) {
        val out = new TreeMap<String, String>();
        try (val files = Files.walk(folder)) {
            for (val file : files.filter(Files::isRegularFile).toList()) {
                out.put(folder.relativize(file).toString(), Files.readString(file));
            }
        }
        return out;
    }

    private static JsonNode withoutTypes(JsonNode node) {
        if (node.isObject()) {
            val copy = JSON.createObjectNode();
            node.properties().forEach(entry -> {
                if (!"type".equals(entry.getKey())) {
                    copy.set(entry.getKey(), withoutTypes(entry.getValue()));
                }
            });
            return copy;
        }
        if (node.isArray()) {
            val copy = JSON.createArrayNode();
            node.forEach(item -> copy.add(withoutTypes(item)));
            return copy;
        }
        return node;
    }

    @Test
    void shouldLoadBothFoldersWithTheThreeCommands() {
        for (val folder : List.of(typed(), twin())) {
            for (val command : List.of(
                List.of("views", "generate"),
                List.of("query", "graph"),
                List.of("query", "views")
            )) {
                val result = run(folder, command.toArray(String[]::new));
                assertEquals(0, result.exit(), folder.getFileName() + " " + command + ": " + result.err());
                assertFalse(
                    result.err().contains("error:"),
                    folder.getFileName() + " " + command + ": " + result.err()
                );
                assertFalse(
                    result.err().contains("warning:"),
                    folder.getFileName() + " " + command + ": " + result.err()
                );
            }
        }
    }

    @Test
    @SneakyThrows
    void shouldListTheTypesAndTheSameDeploymentsAndRelationshipsAsTheTwin() {
        val typedGraph = JSON.readTree(run(typed(), "query", "graph").out());
        val twinGraph = JSON.readTree(run(twin(), "query", "graph").out());

        val types = new TreeMap<String, String>();
        for (val element : typedGraph.path("elements")) {
            if (element.path("element").has("type")) {
                types.put(element.path("reference").asText(), element.path("element").path("type").asText());
            }
        }
        assertEquals(
            Map.of(
                "prod.dc",
                "datacentre",
                "prod.dc.k8s",
                "cluster",
                "prod.dc.k8s.web-vm",
                "vm",
                "prod.dc.k8s.app-vm",
                "vm",
                "prod.dc.db-vm",
                "vm",
                "partners.region",
                "datacentre",
                "partners.region.psp-vm",
                "vm",
                "shop.api",
                "service"
            ),
            types
        );
        for (val element : twinGraph.path("elements")) {
            assertFalse(element.path("element").has("type"), element.toString());
        }

        assertTrue(typedGraph.path("deployments").size() == 4, typedGraph.path("deployments").toString());
        assertEquals(twinGraph.path("deployments"), typedGraph.path("deployments"));
        assertEquals(twinGraph.path("relationships"), typedGraph.path("relationships"));
        assertEquals(twinGraph, withoutTypes(typedGraph));
    }

    /**
     * What a drawing places, without how it says it: the boxes in order (their ids), the closing braces of the opened ones
     * and the links. The stereotype, the bracket, the shape keyword and the title are the type's.
     */
    private static String structure(String puml) {
        val out = new ArrayList<String>();
        for (val line : puml.split("\n")) {
            val box = BOX.matcher(line);
            if (box.find()) {
                out.add("box " + box.group(1));
            } else if ("}".equals(line) || line.contains(" --> ")) {
                out.add(line);
            }
        }
        return String.join("\n", out);
    }

    private static final java.util.regex.Pattern BOX = java.util.regex.Pattern.compile(
        "^(?:rectangle|node|person|queue|database) (\\S+)"
    );

    @SneakyThrows
    private Map<String, String> generated(Path folder) {
        assertEquals(0, run(folder, "views", "generate").exit());
        val out = new TreeMap<String, String>();
        for (val entry : filesUnder(folder.resolve("views")).entrySet()) {
            if (entry.getKey().endsWith(".puml")) {
                out.put(entry.getKey(), entry.getValue());
            }
        }
        return out;
    }

    @Test
    void shouldDrawTheSameBoxesAndLinksInTheSameFilesAsTheTwin() {
        val drawnTyped = generated(typed());
        val drawnTwin = generated(twin());
        assertTrue(drawnTwin.size() >= 4, drawnTwin.keySet().toString());
        assertEquals(drawnTwin.keySet(), drawnTyped.keySet());
        for (val name : drawnTwin.keySet()) {
            assertEquals(structure(drawnTwin.get(name)), structure(drawnTyped.get(name)), name);
        }
        assertNotEquals(drawnTwin, drawnTyped);
    }

    @Test
    void shouldFollowTheDepthOfThePathOfIdsInTheDetailedAndTheDeepViews() {
        for (val folder : List.of(typed(), twin())) {
            val drawn = generated(folder);
            val prefix = "plantuml/technology/";
            // `prod.dc.k8s.web-vm` is the path of four ids: two levels below `prod.dc`
            val detailed = structure(drawn.get(prefix + "prod_dc-detailed.puml"));
            assertTrue(detailed.contains("box prod.dc.k8s"), detailed);
            assertTrue(detailed.contains("box prod.dc.db_vm"), detailed);
            assertFalse(detailed.contains("prod.dc.k8s.web_vm"), detailed);
            val deep = structure(drawn.get(prefix + "prod_dc-deep.puml"));
            assertTrue(deep.contains("box prod.dc.k8s.web_vm"), deep);
            assertTrue(deep.contains("box prod.dc.k8s.app_vm"), deep);
        }
    }

    @Test
    void shouldDrawTheStereotypeTheBracketTheShapeAndTheTitleOfTheTypes() {
        val typed = generated(typed());
        val twin = generated(twin());

        // an atomic box of a type with a shape: the shape of the type, its word, its label
        val production = typed.get("plantuml/technology/prod-detailed.puml");
        assertTrue(production.contains("node prod.dc <<datacentre>> <<atomic>> ["), production);
        assertTrue(production.contains("\n[Data centre]\n"), production);
        assertTrue(
            twin.get("plantuml/technology/prod-detailed.puml").contains("rectangle prod.dc <<node>> <<atomic>> [")
        );
        // a built-in kind that the workspace does not declare is drawn as before
        assertTrue(production.contains("rectangle partners <<environment>> <<atomic>> ["), production);
        assertTrue(production.contains("\n[environment]\n"), production);
        assertTrue(production.contains("title Environment - Production - Detailed View\n"), production);

        // an atomic box of a type with the shape rectangle
        val machine = typed.get("plantuml/technology/prod_dc_k8s_web-vm-overview.puml");
        assertTrue(machine.contains("rectangle prod.dc.k8s.web_vm <<vm>> <<atomic>> ["), machine);
        assertTrue(machine.contains("title Virtual machine - Web VM - Overview\n"), machine);

        // an opened box has the bracket of its type and no shape of its own
        assertTrue(
            machine.contains("rectangle prod.dc as \"Main data centre\\n[Data centre]\" <<composite>> {"),
            machine
        );
        assertTrue(machine.contains("[Kubernetes cluster]\" <<composite>> {"), machine);

        // the titles of generated views say the label of the type
        for (val view : List.of("detailed", "deep")) {
            val title =
                "title Data centre - Main data centre - " + ("deep".equals(view) ? "Deep" : "Detailed") + " View\n";
            assertTrue(typed.get("plantuml/technology/prod_dc-" + view + ".puml").contains(title), view);
            assertTrue(
                twin
                    .get("plantuml/technology/prod_dc-" + view + ".puml")
                    .contains(title.replace("Data centre", "Node")),
                view
            );
        }

        // an application element with a type is drawn with it as well
        val deep = typed.get("plantuml/technology/prod_dc-deep.puml");
        assertTrue(deep.contains("rectangle app_vm_shop_api <<service>> <<atomic>> ["), deep);
        assertTrue(deep.contains("\n[Service]\n"), deep);
        assertTrue(twin.get("plantuml/technology/prod_dc-deep.puml").contains("<<container>> <<atomic>> ["));
    }

    @Test
    @SneakyThrows
    void shouldSayTheLabelInTheDescriptionsOfTheGeneratedViews() {
        val typed = run(typed(), "query", "views").out();
        val twin = run(twin(), "query", "views").out();
        assertTrue(typed.contains("Data centre - Main data centre - Detailed View"), typed);
        assertTrue(typed.contains("Kubernetes cluster - Cluster - Overview"), typed);
        assertTrue(twin.contains("Node - Main data centre - Detailed View"), twin);
        assertFalse(twin.contains("Data centre"), twin);
    }

    @Test
    @SneakyThrows
    void shouldLetTheTagWinOverTheShapeOfTheType() {
        val folder = typed();
        val file = folder.resolve("manifests/prod.yaml");
        val text = Files.readString(file);
        val tagged = text.replace(
            "      type: datacentre\n",
            "      type: datacentre\n      tags:\n        rendering-shape: \"queue\"\n"
        );
        assertNotEquals(text, tagged);
        Files.writeString(file, tagged);
        val drawn = generated(folder).get("plantuml/technology/prod-detailed.puml");
        assertTrue(drawn.contains("queue prod.dc <<datacentre>> <<atomic>> ["), drawn);
    }

    @Test
    @SneakyThrows
    void shouldWriteACleanStereotypeForATypeWithASpaceOrASymbol() {
        val folder = typed();
        val file = folder.resolve("manifests/prod.yaml");
        val text = Files.readString(file);
        val renamed = text.replace("type: cluster", "type: \"my cluster/v2\"");
        assertNotEquals(text, renamed);
        Files.writeString(file, renamed);
        val drawn = generated(folder).get("plantuml/technology/prod_dc-detailed.puml");
        assertTrue(drawn.contains("<<my-cluster-v2>> <<atomic>> ["), drawn);
        assertTrue(drawn.contains("\n[my cluster/v2]\n"), drawn);
        assertFalse(drawn.contains("<<my cluster"), drawn);
    }

    @Test
    @SneakyThrows
    void shouldDrawTheSameBoxesAndLinksOfTheMapsAsTheTwin() {
        val typed = workspaceFactory.create(typed().resolve(".archicode.yaml"), null, null);
        val twin = workspaceFactory.create(twin().resolve(".archicode.yaml"), null, null);
        var opened = 0;
        for (val id : List.of("tech-map", "tech-map-open")) {
            val fromTyped = drawn(typed, id);
            val fromTwin = drawn(twin, id);
            assertFalse(fromTwin.boxes().isEmpty(), id);
            assertEquals(fromTwin, fromTyped, id);
            if (fromTwin.boxes().contains("prod.dc.k8s.web-vm")) {
                opened++;
                assertTrue(
                    fromTwin
                        .links()
                        .stream()
                        .anyMatch(link -> link.endsWith("-> partners.region.psp-vm")),
                    fromTwin.links().toString()
                );
            }
        }
        assertEquals(1, opened);
    }

    private record Drawing(List<String> boxes, List<String> links) {}

    @SneakyThrows
    private Drawing drawn(io.morin.archicode.workspace.Workspace workspace, String id) {
        val view = workspace.viewIndex.searchView(id).orElseThrow();
        val drawn = viewpoints.get("map").createViewpointFactory().create(workspace, view);
        val boxes = new ArrayList<String>();
        collect(drawn.getItems(), boxes);
        val links = drawn
            .getLinks()
            .stream()
            .map(link -> link.getFrom().getItemId() + " -> " + link.getTo().getItemId())
            .sorted()
            .toList();
        return new Drawing(boxes.stream().sorted().toList(), links);
    }

    private static void collect(Iterable<Item> items, List<String> out) {
        for (val item : items) {
            out.add(item.getItemId());
            collect(item.getChildren(), out);
        }
    }

    @Test
    @SneakyThrows
    void shouldDifferFromTheTwinByTheTypeAndTheNodeTypesOnly() {
        val typed = typed();
        val twin = twin();
        val typedFiles = filesUnder(typed);
        val twinFiles = filesUnder(twin);
        assertEquals(twinFiles.keySet(), typedFiles.keySet());
        for (val name : twinFiles.keySet()) {
            val fromTyped = YAML.readTree(typedFiles.get(name));
            if (".archicode.yaml".equals(name)) {
                val settings = (ObjectNode) fromTyped.path("settings");
                assertTrue(settings.has("node-types"));
                settings.remove("node-types");
            }
            assertEquals(YAML.readTree(twinFiles.get(name)), withoutTypes(fromTyped), name);
        }
    }

    /** The layered case K50 of layer-checks-cases.json, with the types declared: a plateau that SETs the type of a node. */
    @SneakyThrows
    private Path layered() {
        val folder = dir.resolve("layered");
        for (val c : JSON.readTree(
            Path.of("src/test/javascript/viewpoint-kernel/layer-checks-cases.json").toFile()
        ).get("cases")) {
            if ("K50".equals(c.path("id").asText())) {
                c.get("files")
                    .properties()
                    .forEach(e -> write(folder.resolve(e.getKey()), e.getValue().asText()));
            }
        }
        write(
            folder.resolve(".archicode.yaml"),
            "settings:\n  manifests:\n    paths: [\"manifests/**\"]\n  node-types:\n    vm:\n      label: VM\n    cluster:\n      label: Cluster\n    queue:\n      label: Queue\n"
        );
        return folder;
    }

    @SneakyThrows
    private static void write(Path file, String text) {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private Map<String, String> typesOf(Path folder, String plateau) throws Exception {
        val graph = JSON.readTree(run(folder, "query", "graph", "--plateau", plateau).out());
        val types = new TreeMap<String, String>();
        for (val element : graph.path("elements")) {
            if (element.path("element").has("type")) {
                types.put(element.path("reference").asText(), element.path("element").path("type").asText());
            }
        }
        return types;
    }

    @Test
    @SneakyThrows
    void shouldSayTheTypeThatALayeredSetWritesInQueryGraph() {
        val folder = layered();
        assertEquals(Map.of("prod.vm", "vm"), typesOf(folder, "baseline"));
        assertEquals(Map.of("prod.vm", "cluster", "prod.bare", "queue"), typesOf(folder, "p1"));
    }
}
