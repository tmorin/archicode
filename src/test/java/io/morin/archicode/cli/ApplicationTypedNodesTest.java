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
 * An application tree whose nodes carry free types ({@code application-typed/typed}), three deep (solution, system,
 * container, component), and its twin with no type and no declaration ({@code application-typed/twin}): the two draw the same
 * boxes and links, and the folders differ only by the keys {@code type} and {@code settings.node-types}. The typed workspace
 * file is not named {@code .archicode.yaml} in the repository (it declares {@code node-types}); it is copied under that name
 * here.
 */
@QuarkusTest
class ApplicationTypedNodesTest {

    private static final Path ROOT = Path.of("src/test/resources/application-typed");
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
        for (val folder : List.of("manifests", "manifests-deep")) {
            if (!Files.isDirectory(source.resolve(folder))) {
                continue;
            }
            Files.createDirectories(target.resolve(folder));
            try (val files = Files.list(source.resolve(folder))) {
                for (val file : files.toList()) {
                    Files.copy(file, target.resolve(folder).resolve(file.getFileName().toString()));
                }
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

    private static final List<String> SAVED = List.of(
        "shop-summary",
        "catalog-detail",
        "search-deep",
        "app-map",
        "app-map-open"
    );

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
    void shouldListTheTypesAndTheSameRelationshipsAsTheTwin() {
        val typedGraph = JSON.readTree(run(typed(), "query", "graph").out());
        val twinGraph = JSON.readTree(run(twin(), "query", "graph").out());

        val types = new TreeMap<String, String>();
        for (val element : typedGraph.path("elements")) {
            if (element.path("element").has("type")) {
                types.put(element.path("reference").asText(), element.path("element").path("type").asText());
            }
        }
        assertEquals(
            Map.ofEntries(
                Map.entry("customer", "actor"),
                Map.entry("shop", "partition"),
                Map.entry("shop.catalog", "domain"),
                Map.entry("shop.billing", "domain"),
                Map.entry("shop.catalog.search", "service"),
                Map.entry("shop.catalog.pricing", "service"),
                Map.entry("shop.billing.invoicing", "service"),
                Map.entry("shop.catalog.search.index", "module"),
                Map.entry("shop.catalog.search.robot", "actor"),
                Map.entry("shop.catalog.pricing.rules", "module"),
                Map.entry("shop.billing.invoicing.ledger", "module")
            ),
            types
        );
        for (val element : twinGraph.path("elements")) {
            assertFalse(element.path("element").has("type"), element.toString());
        }
        assertEquals(twinGraph.path("deployments"), typedGraph.path("deployments"));
        assertEquals(twinGraph.path("relationships"), typedGraph.path("relationships"));
        assertEquals(twinGraph, withoutTypes(typedGraph));
    }

    @SneakyThrows
    private Map<String, String> generated(Path folder) {
        assertEquals(0, run(folder, "views", "generate").exit());
        val args = new ArrayList<String>(List.of("views", "generate"));
        SAVED.forEach(id -> args.addAll(List.of("-i", id)));
        val result = run(folder, args.toArray(String[]::new));
        assertEquals(0, result.exit(), result.err());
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
        assertTrue(drawnTwin.size() >= 30, drawnTwin.keySet().toString());
        for (val id : SAVED) {
            assertTrue(drawnTwin.containsKey("plantuml/application/" + id + ".puml"), id);
        }
        assertEquals(drawnTwin.keySet(), drawnTyped.keySet());
        for (val name : drawnTwin.keySet()) {
            assertEquals(structure(drawnTwin.get(name)), structure(drawnTyped.get(name)), name);
        }
        assertNotEquals(drawnTwin, drawnTyped);
    }

    @Test
    void shouldDrawTheDepthOfThePathInTheDeepViewAndTheDetailedView() {
        val typed = generated(typed());
        val deep = structure(typed.get("plantuml/application/search-deep.puml"));
        for (val id : List.of(
            "shop",
            "shop.catalog",
            "shop.catalog.search",
            "shop.catalog.search.index",
            "shop.catalog.search.robot",
            "shop.billing.invoicing.ledger"
        )) {
            assertTrue(deep.contains("box " + id + "\n") || deep.contains("box " + id), id + ": " + deep);
        }
        assertTrue(deep.contains("shop.catalog.search.robot --> shop.catalog.search.index"), deep);
        val detailed = structure(typed.get("plantuml/application/catalog-detail.puml"));
        assertTrue(detailed.contains("box shop.catalog.pricing"), detailed);
        assertFalse(detailed.contains("box shop.catalog.search.index"), detailed);
    }

    @Test
    void shouldDrawTheStereotypeTheBracketTheShapeAndTheTitleOfTheTypes() {
        val typed = generated(typed());
        val twin = generated(twin());
        val file = "plantuml/application/shop_catalog_search-deep.puml";

        // the title says the label of the type
        assertTrue(typed.get(file).contains("title Service - Search - Deep View\n"), typed.get(file));
        assertTrue(twin.get(file).contains("title Container - Search - Deep View\n"), twin.get(file));
        // an opened box has the bracket of its type, the twin the one of its kind
        val deep = typed.get("plantuml/application/search-deep.puml");
        assertTrue(deep.contains("rectangle shop as \"Online shop\\n[Partition]\" <<composite>> {"), deep);
        assertTrue(deep.contains("\"Product catalog\\n[Business domain]\" <<composite>> {"), deep);
        assertTrue(deep.contains("\"Search\\n[Service]\" <<composite>> {"), deep);
        val twinDeep = twin.get("plantuml/application/search-deep.puml");
        assertTrue(twinDeep.contains("\"Search\\n[container]\" <<composite>> {"), twinDeep);
        assertTrue(twinDeep.contains("rectangle shop as \"Online shop\\n[solution]\" <<composite>> {"), twinDeep);
        // an atomic box of a type: its stereotype, its label
        assertTrue(
            deep.contains("rectangle shop.catalog.search.index <<module>> <<atomic>> [\nIndex\n[Module]\n]"),
            deep
        );
        assertTrue(twinDeep.contains("rectangle shop.catalog.search.index <<component>> <<atomic>> ["), twinDeep);
        val summary = typed.get("plantuml/application/shop-summary.puml");
        assertTrue(summary.contains("rectangle shop <<partition>> <<atomic>> ["), summary);
        assertTrue(summary.contains("\n[Partition]\n"), summary);
        assertTrue(
            typed.get("plantuml/application/shop-overview.puml").contains("title Partition - Online shop - Overview\n")
        );
    }

    @Test
    void shouldDrawAPersonShapedLeafAsAPerson() {
        val typed = generated(typed());
        val twin = generated(twin());

        // a component of a type that declares the shape person
        val deep = typed.get("plantuml/application/search-deep.puml");
        assertTrue(deep.contains("person shop.catalog.search.robot <<actor>> <<atomic>> ["), deep);
        assertTrue(deep.contains("\n[Actor]\n"), deep);
        assertTrue(
            twin
                .get("plantuml/application/search-deep.puml")
                .contains("rectangle shop.catalog.search.robot <<component>> <<atomic>> ["),
            twin.get("plantuml/application/search-deep.puml")
        );
        // the built-in person is drawn as a person, typed or not
        assertTrue(deep.contains("person customer <<actor>> <<atomic>> ["), deep);
        assertTrue(
            twin.get("plantuml/application/search-deep.puml").contains("person customer <<person>> <<atomic>> [")
        );
    }

    @Test
    @SneakyThrows
    void shouldSayTheLabelInTheDescriptionsOfTheGeneratedViews() {
        val typed = run(typed(), "query", "views").out();
        val twin = run(twin(), "query", "views").out();
        assertTrue(typed.contains("Business domain - Product catalog - Detailed View"), typed);
        assertTrue(typed.contains("Service - Search - Deep View"), typed);
        assertTrue(twin.contains("System - Product catalog - Detailed View"), twin);
        assertFalse(twin.contains("Business domain"), twin);
    }

    @Test
    @SneakyThrows
    void shouldDrawTheSameBoxesAndLinksOfTheMapsAsTheTwin() {
        val typed = workspaceFactory.create(typed().resolve(".archicode.yaml"), null, null);
        val twin = workspaceFactory.create(twin().resolve(".archicode.yaml"), null, null);
        for (val id : List.of("app-map", "app-map-open")) {
            val fromTyped = drawn(typed, id);
            val fromTwin = drawn(twin, id);
            assertFalse(fromTwin.boxes().isEmpty(), id);
            assertEquals(fromTwin, fromTyped, id);
        }
        val opened = drawn(twin, "app-map-open");
        assertTrue(opened.boxes().contains("shop.catalog.search"), opened.boxes().toString());
        assertFalse(drawn(twin, "app-map").boxes().contains("shop.catalog"));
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

    private Path typedDeep() {
        return copy("typed", "typed-deep.archicode.yaml");
    }

    private Path twinDeep() {
        return copy("twin", "twin-deep.archicode.yaml");
    }

    @Test
    @SneakyThrows
    void shouldLoadAContainerUnderAContainerFiveIdsDeepAndListTheTypes() {
        val typedGraph = JSON.readTree(run(typedDeep(), "query", "graph").out());
        val twinGraph = JSON.readTree(run(twinDeep(), "query", "graph").out());
        val types = new TreeMap<String, String>();
        val references = new ArrayList<String>();
        for (val element : typedGraph.path("elements")) {
            references.add(element.path("reference").asText());
            if (element.path("element").has("type")) {
                types.put(element.path("reference").asText(), element.path("element").path("type").asText());
            }
        }
        assertTrue(references.contains("shop.catalog.search.engine.shard"), references.toString());
        assertTrue(references.contains("shop.catalog.search.engine.shard.cell"), references.toString());
        assertEquals("module", types.get("shop.catalog.search.engine"));
        assertEquals("partition", types.get("shop.catalog.search.engine.shard"));
        assertEquals("module", types.get("shop.catalog.search.engine.shard.cell"));
        assertEquals(twinGraph, withoutTypes(typedGraph));
    }

    @Test
    void shouldDrawTheDeepChainAsTheTwinDoes() {
        val typedFolder = typedDeep();
        val twinFolder = twinDeep();
        for (val folder : List.of(typedFolder, twinFolder)) {
            for (val command : List.of(List.of("views", "generate"), List.of("query", "views"))) {
                val result = run(folder, command.toArray(String[]::new));
                assertEquals(0, result.exit(), folder.getFileName() + " " + command + ": " + result.err());
                assertFalse(result.err().contains("error:"), result.err());
            }
        }
        val typed = generated(typedFolder);
        val twin = generated(twinFolder);
        assertEquals(twin.keySet(), typed.keySet());
        for (val name : twin.keySet()) {
            assertEquals(structure(twin.get(name)), structure(typed.get(name)), name);
        }
        val deep = structure(typed.get("plantuml/application/search-deep.puml"));
        assertTrue(deep.contains("box shop.catalog.search.engine.shard.cell"), deep);
        assertTrue(deep.contains("shop.catalog.search.engine.shard.cell --> shop.billing.invoicing.ledger"), deep);
    }

    @Test
    @SneakyThrows
    void shouldRoundTripAContainerUnderAContainer() {
        val mappers = new io.morin.archicode.MapperFactory();
        for (val name : List.of("typed", "twin")) {
            val file = ROOT.resolve(name).resolve("manifests-deep/deep.yaml");
            val format = io.morin.archicode.MapperFormat.YAML;
            val manifest = mappers
                .create(format)
                .readValue(Files.readString(file), io.morin.archicode.manifest.Manifest.class);
            val written = mappers.forWriting(format).writeValueAsString(manifest);
            assertEquals(
                manifest,
                mappers.create(format).readValue(written, io.morin.archicode.manifest.Manifest.class),
                name
            );
        }
        val workspace = workspaceFactory.create(twinDeep().resolve(".archicode.yaml"), null, null);
        assertTrue(workspace.appIndex.searchElement("shop.catalog.search.engine").isPresent());
        assertTrue(workspace.appIndex.searchElement("shop.catalog.search.engine.shard.cell").isPresent());
    }

    private static final String SHOP =
        "header:\n  kind: \"archicode.morin.io/system\"\n  version: \"1\"\ncontent:\n  id: \"shop\"\n  elements:\n    - kind: \"container\"\n      id: \"web\"\n      elements:\n        - kind: \"component\"\n          id: \"ui\"\n";

    @SneakyThrows
    private Path refusing(String name, String kind, String parent) {
        val folder = dir.resolve(name);
        Files.createDirectories(folder.resolve("manifests"));
        Files.writeString(
            folder.resolve(".archicode.yaml"),
            "settings:\n  manifests:\n    paths: [\"manifests/**\"]\n"
        );
        Files.writeString(folder.resolve("manifests/shop.yaml"), SHOP);
        Files.writeString(
            folder.resolve("manifests/odd.yaml"),
            "header:\n  kind: \"archicode.morin.io/" +
                kind +
                "\"\n  version: \"1\"\n  parent: \"" +
                parent +
                "\"\ncontent:\n  id: \"odd\"\n"
        );
        return folder;
    }

    private void assertRefused(Path folder, String sentence) {
        val result = run(folder, "query", "graph");
        assertEquals(1, result.exit(), result.err());
        assertEquals("error: " + sentence, result.err().strip(), "one error line, no stack trace");
    }

    @Test
    void shouldStillRefuseAComponentUnderAComponentWithTheSentenceOfToday() {
        assertRefused(
            refusing("component-component", "component", "shop.web.ui"),
            "`manifests/odd.yaml` is not valid: unknown kind `component` under `shop.web.ui` (known: none) at `header.kind`"
        );
    }

    @Test
    void shouldStillRefuseASystemUnderAContainerWithTheSentenceOfToday() {
        assertRefused(
            refusing("system-container", "system", "shop.web"),
            "`manifests/odd.yaml` is not valid: unknown kind `system` under `shop.web` (known: component, container) at `header.kind`"
        );
    }

    /** The layered case K55 of layer-checks-cases.json, with the types declared: a plateau that SETs the type of two application elements. */
    @Test
    @SneakyThrows
    void shouldKeepTheTypeThatALayeredSetWritesOnAnApplicationElement() {
        val folder = dir.resolve("layered");
        for (val c : JSON.readTree(
            Path.of("src/test/javascript/viewpoint-kernel/layer-checks-cases.json").toFile()
        ).get("cases")) {
            if ("K55".equals(c.path("id").asText())) {
                for (val e : c.get("files").properties()) {
                    Files.createDirectories(folder.resolve(e.getKey()).getParent());
                    Files.writeString(folder.resolve(e.getKey()), e.getValue().asText());
                }
            }
        }
        Files.writeString(
            folder.resolve(".archicode.yaml"),
            "settings:\n  manifests:\n    paths: [\"manifests/**\"]\n  node-types:\n    module:\n      label: Module\n    service:\n      label: Service\n    widget:\n      label: Widget\n"
        );
        assertEquals(Map.of("shop.web.ui", "module"), typesOf(folder, "baseline"));
        assertEquals(Map.of("shop.web", "service", "shop.web.ui", "widget"), typesOf(folder, "p1"));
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
}
