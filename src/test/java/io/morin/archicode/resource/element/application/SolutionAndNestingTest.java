package io.morin.archicode.resource.element.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.morin.archicode.Nodes;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.Parent;
import java.util.List;
import java.util.Set;
import lombok.val;
import org.junit.jupiter.api.Test;

/** What a parent holds is said once, in the model: the kinds its elements can take. */
class SolutionAndNestingTest {

    @Test
    void shouldGiveACopyOfASolutionWithOtherElements() {
        val system = Nodes.system().id("shop").build();
        val solution = Nodes.solution().id("commerce").name("Commerce").build();

        val copy = solution.withElements(Set.of(system));

        assertEquals(Set.of(system), copy.getElements());
        assertEquals("commerce", copy.getId());
        assertEquals("Commerce", copy.getName());
        assertTrue(solution.getElements().isEmpty(), "the solution is not changed");
    }

    @Test
    void shouldListTheKindsAParentHoldsInAlphabeticalOrder() {
        assertEquals(List.of("system"), Nesting.kindsHeldBy(Nodes.solution().id("s").build()));
        assertEquals(List.of("container"), Nesting.kindsHeldBy(Nodes.system().id("s").build()));
        assertEquals(List.of("component", "container"), Nesting.kindsHeldBy(Nodes.container().id("c").build()));
        assertEquals(List.of(), Nesting.kindsHeldBy(Nodes.person().id("p").build()), "a person holds nothing");
        assertEquals(List.of(), Nesting.kindsHeldBy(Nodes.component().id("c").build()), "nor does a component");
    }

    @Test
    void shouldSayWhichKindsALayerHoldsAtItsTop() {
        assertEquals(List.of("person", "solution", "system"), Nesting.kindsHeldAtTheTop(Application.builder().build()));
    }

    @Test
    void shouldHoldNoKindWhenTheParentIsNotALayer() {
        // a parent that is neither of the two layers: no table says what it holds at its top
        val bare = new Parent() {
            @Override
            public Set<Node> getElements() {
                return Set.of();
            }

            @Override
            public Parent withElements(Set<Node> elements) {
                return this;
            }
        };
        assertEquals(List.of(), Nesting.kindsHeldAtTheTop(bare));
    }
}
