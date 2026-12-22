package io.morin.archicode.viewpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.morin.archicode.MapperFactory;
import io.morin.archicode.Nodes;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.workspace.Settings;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The view that each of the four viewpoints builds for an element, got through the repository the way the commands get
 * it, without Quarkus: the id, the description (default title or the one of {@code views.labels}), the properties, and
 * which elements get a view.
 */
class TableViewpointServiceTest {

    private final ViewpointServiceRepository repository = new ViewpointServiceRepository(new MapperFactory());

    static Stream<String[]> drawingViewpoints() {
        return Stream.of(
            new String[] { "overview", "Overview" },
            new String[] { "detailed", "Detailed View" },
            new String[] { "deep", "Deep View" }
        );
    }

    private static Node parent() {
        return Nodes.system()
            .id("shop")
            .name("Shop")
            .elements(java.util.Set.of(Nodes.container().id("web").build()))
            .build();
    }

    private static Node leaf() {
        return Nodes.system().id("lone").name("Lone").build();
    }

    @ParameterizedTest
    @MethodSource("drawingViewpoints")
    void shouldBuildTheViewOfAParentWithTheDefaultTitle(String name, String title) {
        val builder = repository
            .get(name)
            .createViewBuilder("app/shop", parent(), Settings.Views.builder().build(), null);

        assertTrue(builder.isPresent());
        val view = builder.get().build();
        assertEquals(name, view.getViewpoint());
        assertEquals("app_shop-" + name, view.getId());
        assertEquals(look("system") + " - Shop - " + title, view.getDescription());
        assertEquals(
            List.of("element"),
            java.util.stream.StreamSupport.stream(
                ((Iterable<String>) view.getProperties()::fieldNames).spliterator(),
                false
            ).toList()
        );
        assertEquals("app/shop", view.getProperties().get("element").asText());
    }

    @ParameterizedTest
    @MethodSource("drawingViewpoints")
    void shouldTakeTheTitleOfTheLabelsOfTheViews(String name, String ignored) {
        val views = Settings.Views.builder().labels(Map.of(name, "Custom")).build();
        val view = repository.get(name).createViewBuilder("shop", parent(), views, null).orElseThrow().build();
        assertEquals(look("system") + " - Shop - Custom", view.getDescription());
    }

    @ParameterizedTest
    @MethodSource("drawingViewpoints")
    void shouldNameTheElementByItsIdWhenItHasNoName(String name, String ignored) {
        val element = Nodes.system()
            .id("shop")
            .elements(java.util.Set.of(Nodes.container().id("web").build()))
            .build();
        val view = repository
            .get(name)
            .createViewBuilder("shop", element, Settings.Views.builder().build(), null)
            .orElseThrow()
            .build();
        assertTrue(view.getDescription().contains(" - shop - "), view.getDescription());
    }

    @ParameterizedTest
    @MethodSource("drawingViewpoints")
    void shouldTakeTheDefaultPropertiesOfTheViewpointThenTheOnesGiven(String name, String ignored) {
        val om = new MapperFactory().create(io.morin.archicode.MapperFormat.JSON);
        val defaults = om.createObjectNode().put("depth", 1).put("shared", "default");
        val given = om.createObjectNode().put("shared", "given");
        val views = Settings.Views.builder().properties(Map.of(name, defaults)).build();

        val view = repository.get(name).createViewBuilder("shop", parent(), views, given).orElseThrow().build();

        assertEquals("shop", view.getProperties().get("element").asText());
        assertEquals(1, view.getProperties().get("depth").asInt());
        assertEquals("given", view.getProperties().get("shared").asText());
    }

    @Test
    void shouldBuildAViewForALeafOnlyForOverviewAndDeep() {
        val views = Settings.Views.builder().build();
        assertTrue(repository.get("overview").createViewBuilder("lone", leaf(), views, null).isPresent());
        assertTrue(repository.get("deep").createViewBuilder("lone", leaf(), views, null).isPresent());
        assertTrue(repository.get("detailed").createViewBuilder("lone", leaf(), views, null).isEmpty());
    }

    @Test
    void shouldBuildNoDetailedViewForAKindThatHoldsNothing() {
        val views = Settings.Views.builder().build();
        val person = Nodes.person().id("ann").build();
        assertTrue(repository.get("detailed").createViewBuilder("ann", person, views, null).isEmpty());
    }

    @Test
    void shouldBuildNoViewForTheMap() {
        val views = Settings.Views.builder().build();
        assertTrue(repository.get("map").createViewBuilder("shop", parent(), views, null).isEmpty());
        assertEquals("map", repository.get("map").getName());
    }

    @Test
    void shouldKnowTheFourViewpointsAndNoOther() {
        for (val name : List.of("overview", "detailed", "deep", "map")) {
            assertTrue(repository.has(name), name);
            assertEquals(name, repository.get(name).getName());
        }
        assertEquals(4, repository.getAll().size());
        assertFalse(repository.has("nope"));
    }

    @Test
    void shouldGiveAFactoryForEachViewpoint() {
        for (val service : repository.getAll()) {
            assertTrue(service.createViewpointFactory() != null, service.getName());
            assertTrue(service.createViewpointFactory(null, false) != null, service.getName());
        }
    }

    private static String look(String kind) {
        return io.morin.archicode.workspace.NodeTypes.lookOf(
            Settings.builder().build(),
            Nodes.builder(kind).id("x").build()
        ).label();
    }
}
