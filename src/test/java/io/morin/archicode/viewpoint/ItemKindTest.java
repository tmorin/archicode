package io.morin.archicode.viewpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.Nodes;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.application.Relationship;
import io.morin.archicode.workspace.NodeTypes;
import java.util.Map;
import java.util.Set;
import lombok.val;
import org.junit.jupiter.api.Test;

/** The kind of an item is the kind of its element, and its label is what the diagrams write in brackets. */
class ItemKindTest {

    @Test
    void shouldTellTheKindOfEachElement() {
        assertEquals(Item.Kind.PERSON, Item.Kind.from(Nodes.person().id("p").build()));
        assertEquals(Item.Kind.SOLUTION, Item.Kind.from(Nodes.solution().id("s").build()));
        assertEquals(Item.Kind.SYSTEM, Item.Kind.from(Nodes.system().id("s").build()));
        assertEquals(Item.Kind.CONTAINER, Item.Kind.from(Nodes.container().id("c").build()));
        assertEquals(Item.Kind.COMPONENT, Item.Kind.from(Nodes.component().id("c").build()));
        assertEquals(Item.Kind.ENVIRONMENT, Item.Kind.from(Nodes.environment().id("e").build()));
        assertEquals(Item.Kind.NODE, Item.Kind.from(Nodes.node().id("n").build()));
    }

    @Test
    void shouldReadTheKindNameFromTheClassOfTheElement() {
        assertEquals("person", NodeTypes.kindName(Nodes.person().id("p").build()));
        assertEquals("system", NodeTypes.kindName(Nodes.system().id("s").build()));
        assertEquals("node", NodeTypes.kindName(Nodes.node().id("n").build()));
        assertEquals("environment", NodeTypes.kindName(Nodes.environment().id("e").build()));
    }

    @Test
    void shouldLabelEachKindWithItsName() {
        assertEquals("Person", Item.Kind.PERSON.getLabel());
        assertEquals("Node", Item.Kind.NODE.getLabel());
    }

    @Test
    void shouldRefuseAnElementThatIsOfNoKnownKind() {
        val stranger = new Element() {
            @Override
            public String getId() {
                return "x";
            }

            @Override
            public String getName() {
                return null;
            }

            @Override
            public String getDescription() {
                return null;
            }

            @Override
            public Set<String> getQualifiers() {
                return Set.of();
            }

            @Override
            public Map<String, String> getTags() {
                return Map.of();
            }

            @Override
            public Set<Relationship> getRelationships() {
                return Set.of();
            }

            @Override
            public Set<String> getReplaces() {
                return Set.of();
            }
        };
        assertEquals(
            "unable to find a matching for",
            assertThrows(ArchiCodeException.class, () -> Item.Kind.from(stranger)).getMessage()
        );
    }
}
