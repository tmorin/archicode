package io.morin.archicode.resource.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.technology.Technology;
import java.util.List;
import lombok.val;
import org.junit.jupiter.api.Test;

/** The table of kinds says what {@link Node} does when a file is read: what a kind holds, what the top holds, the keys. */
class NodeKindsTest {

    private static final List<String> ORDER = List.of(
        "solution",
        "system",
        "container",
        "component",
        "person",
        "environment",
        "node"
    );

    private static final ObjectMapper YAML = new MapperFactory().create(MapperFormat.YAML);

    private static boolean readsAsNode(String yaml) {
        try {
            YAML.readerFor(Node.class).withAttribute(NodeDeserializer.LAYER, NodeDeserializer.ANY).readValue(yaml);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    private static boolean readsAtTheTop(String layer, String kind) {
        val yaml = "elements:\n  - kind: " + kind + "\n    id: a\n";
        try {
            if ("application".equals(layer)) {
                YAML.readValue(yaml, Application.class);
            } else {
                YAML.readValue(yaml, Technology.class);
            }
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    @Test
    void shouldListTheSevenKindsInTheOrderOfTheBuiltIns() {
        assertEquals(ORDER, List.copyOf(NodeKinds.kinds().keySet()));
        assertEquals(io.morin.archicode.workspace.NodeTypes.BUILT_IN, List.copyOf(NodeKinds.kinds().keySet()));
    }

    @Test
    void shouldHoldWhatNodeAcceptsAsChildren() {
        for (val kind : ORDER) {
            for (val child : ORDER) {
                val yaml = "kind: " + kind + "\nid: p\nelements:\n  - kind: " + child + "\n    id: c\n";
                if (NodeKinds.holdsAnything(kind)) {
                    assertEquals(NodeKinds.holds(kind).contains(child), readsAsNode(yaml), kind + " holds " + child);
                } else {
                    assertFalse(readsAsNode(yaml), kind + " holds nothing, so not " + child);
                }
            }
        }
    }

    @Test
    void shouldHoldAtTheTopWhatTheLayersAccept() {
        for (val layer : List.of("application", "technology")) {
            for (val kind : ORDER) {
                assertEquals(
                    NodeKinds.heldAtTheTop(layer).contains(kind),
                    readsAtTheTop(layer, kind),
                    kind + " at the top of " + layer
                );
            }
        }
        for (val kind : ORDER) {
            val layer = NodeKinds.layerOf(kind);
            assertEquals(NodeKinds.kinds().get(kind).top(), NodeKinds.heldAtTheTop(layer).contains(kind), kind);
        }
    }

    @Test
    void shouldTakeTheKeysThatTheTableGivesBesidesElements() {
        for (val kind : ORDER) {
            for (val key : List.of("applications", "uses")) {
                val yaml = "kind: " + kind + "\nid: p\n" + key + ": [x]\n";
                assertEquals(NodeKinds.keysOf(kind).contains(key), readsAsNode(yaml), key + " of " + kind);
            }
            val elements = "kind: " + kind + "\nid: p\nelements: []\n";
            assertEquals(NodeKinds.holdsAnything(kind), readsAsNode(elements), "elements of " + kind);
        }
    }

    @Test
    void shouldRefuseAKeyThatNoKindTakes() {
        for (val kind : ORDER) {
            assertFalse(readsAsNode("kind: " + kind + "\nid: p\ncolour: red\n"), kind);
        }
    }

    @Test
    void shouldAnswerNothingForAWordThatIsNotAKind() {
        assertEquals(null, NodeKinds.layerOf("group"));
        assertEquals(List.of(), NodeKinds.holds("group"));
        assertEquals(List.of(), NodeKinds.keysOf("group"));
        assertFalse(NodeKinds.holdsAnything("group"));
        assertThrows(Exception.class, () -> YAML.readerFor(Node.class).readValue("kind: group\nid: p\n"));
    }
}
