package io.morin.archicode.resource.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.technology.Technology;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;

/**
 * The class {@link Node} and its reader, beside the classes of each kind: for the same file the two read the same elements and,
 * when the file is refused, the sentence of {@link ArchiCodeException} is the same, place included.
 */
class NodeDeserializerTest {

    /** What a layer holds, read as the new class. */
    public static class Layer {

        public Set<Node> elements;
    }

    private static final MapperFactory FACTORY = new MapperFactory();

    private static ObjectMapper old(boolean strict) {
        return strict ? FACTORY.create(MapperFormat.YAML) : FACTORY.createLazy(MapperFormat.YAML);
    }

    private static ObjectMapper fresh(boolean strict) {
        return old(strict).copy().registerModule(NodeDeserializer.module());
    }

    /** The sentence the author reads for a file read as the classes of each kind. */
    private static String sentenceOfTheOldClasses(String layer, String yaml, boolean strict) {
        try {
            if ("application".equals(layer)) {
                old(strict).readValue(yaml, Application.class);
            } else {
                old(strict).readValue(yaml, Technology.class);
            }
            return null;
        } catch (JsonProcessingException e) {
            return withoutTheBuilder(ArchiCodeException.unreadable("f", e, true).getMessage());
        }
    }

    /**
     * A required key that is missing is told with the name of the class the reader failed to build, which is the builder of the
     * kind for the old classes and the builder of {@link Node} for the new one: the sentence is compared without the name.
     */
    private static String withoutTheBuilder(String sentence) {
        return sentence.replaceAll("`io\\.morin\\.archicode\\.[\\w.]+\\$\\w+BuilderImpl`", "`the builder`");
    }

    /** The sentence the author reads for a file read as the one class. */
    private static String sentenceOfTheNode(String layer, String yaml, boolean strict) {
        try {
            fresh(strict).readerFor(Layer.class).withAttribute(NodeDeserializer.LAYER, layer).readValue(yaml);
            return null;
        } catch (JsonProcessingException e) {
            return withoutTheBuilder(ArchiCodeException.unreadable("f", e, true).getMessage());
        }
    }

    private static void sameSentence(String layer, String yaml) {
        val expected = sentenceOfTheOldClasses(layer, yaml, true);
        assertTrue(expected != null, "the old classes should refuse:\n" + yaml);
        assertEquals(expected, sentenceOfTheNode(layer, yaml, true), yaml);
    }

    private static final List<String> APPLICATION_REFUSALS = List.of(
        // a kind that is unknown, held by the other layer, or held by an element and not by the top
        "elements:\n  - kind: nothing\n    id: a\n",
        "elements:\n  - kind: component\n    id: a\n",
        "elements:\n  - kind: container\n    id: a\n",
        "elements:\n  - kind: environment\n    id: a\n",
        "elements:\n  - kind: node\n    id: a\n",
        "elements:\n  - id: a\n    kind: nothing\n",
        "elements:\n  - id: ok\n    kind: solution\n  - kind: nothing\n    id: a\n",
        // no kind, a kind that is not a text
        "elements:\n  - id: a\n",
        "elements:\n  - id: a\n    kind:\n",
        "elements:\n  - id: a\n    kind: [solution]\n",
        "elements:\n  - kind: 5\n    id: a\n",
        "elements:\n  - kind: Solution\n    id: a\n",
        // a group is gone
        "elements:\n  - kind: group\n    id: a\n",
        // a kind that is not held by the parent
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: component\n        id: b\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: nothing\n        id: b\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: system\n        id: b\n        elements:\n          - kind: system\n            id: c\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: system\n        id: b\n        elements:\n          - kind: container\n            id: c\n            elements:\n              - kind: container\n                id: d\n                elements:\n                  - kind: container\n                    id: e\n                  - id: f\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - id: b\n",
        // a key the kind does not take
        "elements:\n  - kind: solution\n    id: a\n    colour: red\n",
        "elements:\n  - kind: solution\n    id: a\n    uses: [b]\n",
        "elements:\n  - kind: solution\n    id: a\n    applications: [b]\n",
        "elements:\n  - kind: person\n    id: a\n    elements: []\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: system\n        id: b\n        colour: red\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: system\n        id: b\n        elements:\n          - kind: container\n            id: c\n            uses: [d]\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: system\n        id: b\n        elements:\n          - kind: container\n            id: c\n            elements:\n              - kind: component\n                id: d\n                elements: []\n",
        "elements:\n  - kind: solution\n    hideUnlinked: true\n    id: a\n",
        "elements:\n  - colour: red\n    id: a\n    kind: solution\n",
        // not an object
        "elements:\n  - [solution, {id: a}]\n",
        "elements:\n  - solution\n",
        "elements:\n  - 5\n",
        "elements: solution\n",
        "elements:\n  - kind: solution\n    id: a\n    elements:\n      - [system]\n",
        // the plain fields, as the bean reads them
        "elements:\n  - kind: solution\n",
        "elements:\n  - kind: solution\n    id: a\n    name: [x]\n",
        "elements:\n  - kind: solution\n    id: a\n    qualifiers: x\n",
        "elements:\n  - kind: solution\n    id: a\n    tags: x\n",
        "elements:\n  - kind: solution\n    id: a\n    relationships: x\n",
        "elements:\n  - kind: solution\n    id: a\n    elements: x\n"
    );

    private static final List<String> TECHNOLOGY_REFUSALS = List.of(
        "elements:\n  - kind: nothing\n    id: a\n",
        "elements:\n  - kind: node\n    id: a\n",
        "elements:\n  - kind: solution\n    id: a\n",
        "elements:\n  - kind: person\n    id: a\n",
        "elements:\n  - id: a\n",
        "elements:\n  - kind: group\n    id: a\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: environment\n        id: b\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: container\n        id: b\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: node\n        id: b\n        elements:\n          - kind: component\n            id: c\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - id: b\n",
        "elements:\n  - kind: environment\n    id: a\n    applications: [b]\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: node\n        id: b\n        uses: [c]\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: node\n        id: b\n        elements:\n          - kind: node\n            id: c\n            colour: red\n",
        "elements:\n  - kind: environment\n    id: a\n    uses: x\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - kind: node\n        id: b\n        applications: x\n",
        "elements:\n  - kind: environment\n    id: a\n    elements:\n      - [node]\n"
    );

    @Test
    void shouldRefuseWhatTheClassesOfTheApplicationLayerRefuse() {
        for (val yaml : APPLICATION_REFUSALS) {
            sameSentence("application", yaml);
        }
    }

    @Test
    void shouldRefuseWhatTheClassesOfTheTechnologyLayerRefuse() {
        for (val yaml : TECHNOLOGY_REFUSALS) {
            sameSentence("technology", yaml);
        }
    }

    @Test
    void shouldGiveTheKindsOfTheParentWhenAKindIsNotHeld() {
        assertEquals(
            "`f` is not valid: unknown kind `component` (known: person, solution, system) at `elements[0]` (line 2, column 11)",
            sentenceOfTheNode("application", "elements:\n  - kind: component\n    id: a\n", true)
        );
        assertEquals(
            "`f` is not valid: unknown kind `solution` (known: environment) at `elements[0]` (line 2, column 11)",
            sentenceOfTheNode("technology", "elements:\n  - kind: solution\n    id: a\n", true)
        );
        assertTrue(
            sentenceOfTheNode(
                "application",
                "elements:\n  - kind: solution\n    id: a\n    elements:\n      - kind: component\n        id: b\n",
                true
            ).startsWith("`f` is not valid: unknown kind `component` (known: system) at `elements[0].elements[0]`")
        );
    }

    @Test
    void shouldSayTheGroupIsGone() {
        assertTrue(
            sentenceOfTheNode("application", "elements:\n  - kind: group\n    id: a\n", true).contains(
                "a group is no kind any more"
            )
        );
    }

    @Test
    @SneakyThrows
    void shouldLeaveOutAKeyTheKindDoesNotTakeWhenUnknownKeysAreNotRefused() {
        // the lazy mappers (the editor's reading of a file it only looks at) ignore a key they do not know, and so does the class
        val yaml =
            "elements:\n  - kind: solution\n    id: a\n    uses: [x]\n    colour: red\n    elements:\n      - kind: system\n        id: b\n        applications: [y]\n";
        val expected = old(false).readValue(yaml, Application.class).getElements().iterator().next();
        val actual = readLayer(fresh(false), "application", yaml).iterator().next();
        assertEquals("a", actual.getId());
        assertEquals("solution", actual.getKind());
        assertTrue(actual.getUses().isEmpty());
        assertEquals(expected.getId(), actual.getId());
        assertEquals(1, actual.getElements().size());
        assertTrue(actual.getElements().iterator().next().getApplications().isEmpty());
    }

    @SneakyThrows
    private static Set<Node> readLayer(ObjectMapper mapper, String layer, String yaml) {
        return mapper
            .readerFor(Layer.class)
            .<Layer>withAttribute(NodeDeserializer.LAYER, layer)
            .<Layer>readValue(yaml)
            .elements;
    }

    @Test
    void shouldReadTheKindAsAFieldOfTheNodeAtEveryDepth() {
        val yaml = """
        elements:
          - kind: solution
            id: shop
            name: Shop
            qualifiers: [Core]
            tags: {shape: box}
            relationships:
              - destination: other
                label: calls
            elements:
              - id: web
                kind: system
                elements:
                  - kind: container
                    id: api
                    type: service
                    elements:
                      - kind: container
                        id: inner
                      - kind: component
                        id: handler
          - kind: person
            id: customer
        """;
        val nodes = readLayer(fresh(true), "application", yaml);
        assertEquals(2, nodes.size());
        val shop = nodes.iterator().next();
        assertEquals("solution", shop.getKind());
        assertEquals("Shop", shop.getName());
        assertEquals(1, shop.getRelationships().size());
        val web = shop.getElements().iterator().next();
        assertEquals("system", web.getKind());
        val api = web.getElements().iterator().next();
        assertEquals("container", api.getKind());
        assertEquals("service", api.getType());
        assertEquals(
            Set.of("inner", "handler"),
            Set.of(
                api
                    .getElements()
                    .stream()
                    .map(Node::getId)
                    .toArray(String[]::new)
            )
        );

        val technology = readLayer(
            fresh(true),
            "technology",
            """
            elements:
              - kind: environment
                id: prod
                uses: [other]
                elements:
                  - kind: node
                    id: host
                    applications: [api]
                    elements:
                      - kind: node
                        id: vm
            """
        );
        val prod = technology.iterator().next();
        assertEquals(Set.of("other"), prod.getUses());
        val host = prod.getElements().iterator().next();
        assertEquals(Set.of("api"), host.getApplications());
        assertEquals("vm", host.getElements().iterator().next().getId());
    }

    @Test
    void shouldReadWhatAnElementIsWrittenAsAndWriteItBack() {
        val mapper = fresh(true);
        val written = resource("written.yaml");
        for (val section : written.split("(?m)^# kind: ")) {
            if (section.isBlank()) {
                continue;
            }
            val kind = section.substring(0, section.indexOf('\n'));
            val text = section.substring(section.indexOf('\n') + 1);
            val node = read(mapper, kind, text);
            assertEquals(kind, node.getKind());
            assertEquals(text, write(mapper, node), "written again: " + kind);
            assertEquals(node, read(mapper, kind, write(mapper, node)), "read again: " + kind);
        }
    }

    @SneakyThrows
    private static Node read(ObjectMapper mapper, String kind, String text) {
        val layer = NodeKinds.layerOf(kind);
        val top = NodeKinds.kinds().get(kind).top();
        val reader = mapper.readerFor(Node.class);
        // a node that is not held at the top is read under a parent that holds it
        val parent = top
            ? null
            : NodeKinds.kinds()
                  .entrySet()
                  .stream()
                  .filter(e -> e.getValue().holds().contains(kind))
                  .findFirst()
                  .orElseThrow()
                  .getKey();
        val configured =
            parent == null
                ? reader.withAttribute(NodeDeserializer.LAYER, layer)
                : reader.withAttribute(NodeDeserializer.PARENT, parent);
        return configured.readValue(text);
    }

    @SneakyThrows
    private static String write(ObjectMapper mapper, Node node) {
        return mapper.writerFor(Node.class).writeValueAsString(node);
    }

    @Test
    void shouldNotEqualANodeOfAnotherKindButHashLikeIt() {
        val component = Node.builder().kind("component").id("a").build();
        val person = Node.builder().kind("person").id("a").build();
        assertNotEquals(component, person);
        assertEquals(component.hashCode(), person.hashCode());
        assertEquals(component, Node.builder().kind("component").id("a").build());
    }

    @SneakyThrows
    private static String resource(String name) {
        try (InputStream in = NodeDeserializerTest.class.getResourceAsStream("/node-model/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
