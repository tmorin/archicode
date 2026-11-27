package io.morin.archicode.rendering.plantuml;

import io.morin.archicode.Nodes;
import io.morin.archicode.ViewpointFixtures;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.workspace.Formatters;
import io.morin.archicode.viewpoint.Viewpoint;
import io.morin.archicode.workspace.Workspace;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

@Slf4j
class ItemRendererForCompositeTest {

    Node.NodeBuilder<?, ?> solutionBuilder;
    Workspace workspace;
    Viewpoint viewpoint;

    @BeforeEach
    void setUp() {
        workspace = Mockito.mock(Workspace.class);
        viewpoint = Mockito.mock(Viewpoint.class);
        Mockito.when(viewpoint.getWorkspace()).thenReturn(workspace);
        Mockito.when(workspace.getFormatters()).thenReturn(Formatters.builder().build());

        solutionBuilder = Nodes.solution().id("sol_id");
    }

    @Test
    void shouldRender() {
        val element = solutionBuilder.build();
        val item = ViewpointFixtures.createItemBuilder(element).build();
        val puml = ItemRenderer.CompositeItemRenderer.builder()
            .build()
            .render(viewpoint, PlantumlNames.of(viewpoint), item);
        log.info("linkAsPuml {}", puml);
        Assertions.assertEquals(
            """
            rectangle sol_id as "sol_id\\n[solution]" <<composite>> {
            }
            """,
            puml
        );
    }

    @Test
    void shouldRenderWithName() {
        val element = solutionBuilder.name("Name").build();
        val item = ViewpointFixtures.createItemBuilder(element).build();
        val puml = ItemRenderer.CompositeItemRenderer.builder()
            .build()
            .render(viewpoint, PlantumlNames.of(viewpoint), item);
        log.info("linkAsPuml {}", puml);
        Assertions.assertEquals(
            """
            rectangle sol_id as "Name\\n[solution]" <<composite>> {
            }
            """,
            puml
        );
    }

    @Test
    void shouldRenderWithQualifier() {
        val element = solutionBuilder.build();
        element.getQualifiers().add("q1");
        element.getQualifiers().add("q2");
        val item = ViewpointFixtures.createItemBuilder(element).stereotypes(List.of("q1", "q2")).build();
        val puml = ItemRenderer.CompositeItemRenderer.builder()
            .build()
            .render(viewpoint, PlantumlNames.of(viewpoint), item);
        log.info("linkAsPuml {}", puml);
        Assertions.assertEquals(
            """
            rectangle sol_id as "sol_id\\n[solution: q1, q2]" <<q2>> <<q1>> <<composite>> {
            }
            """,
            puml
        );
    }

    @Test
    void shouldRenderWithElements() {
        val system = Nodes.system().id("sys_id").build();
        val element = solutionBuilder.elements(Set.of(system)).build();
        val item = ViewpointFixtures.createItemBuilder(element).build();
        val puml = ItemRenderer.CompositeItemRenderer.builder()
            .build()
            .render(viewpoint, PlantumlNames.of(viewpoint), item);
        log.info("linkAsPuml {}", puml);
        Assertions.assertEquals(
            """
            rectangle sol_id as "sol_id\\n[solution]" <<composite>> {
            rectangle sys_id <<system>> <<atomic>> [
            sys_id
            [system]
            ]
            }
            """,
            puml
        );
    }

    @Test
    void shouldNameACompositeAndItsChildrenWithNamesThatPlantumlReads() {
        val child = ViewpointFixtures.createItem(Nodes.solution().id("shop.web-front").build());
        val item = ViewpointFixtures.createItem(Nodes.solution().id("shop.back-office").build());
        item.getChildren().add(child);
        val puml = ItemRenderer.builder().build().render(viewpoint, PlantumlNames.of(viewpoint), item);
        Assertions.assertEquals(
            """
            rectangle shop.back_office as "shop.back-office\\n[solution]" <<composite>> {
            rectangle shop.web_front <<solution>> <<atomic>> [
            shop.web-front
            [solution]
            ]
            }
            """,
            puml
        );
    }
}
