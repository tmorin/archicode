package io.morin.archicode.viewpoint;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.view.View;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.viewpoint.kernel.Comparison;
import io.morin.archicode.viewpoint.kernel.KernelViewpointFactory;
import io.morin.archicode.workspace.NodeTypes;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.NonNull;
import lombok.val;

/**
 * The four viewpoints the command line generates, one row each: the name, the default title of the views and the
 * elements that get a view of their own. A new viewpoint is a row here and an entry of the kernel.
 */
public final class TableViewpointService implements ViewpointService {

    /** What distinguishes one viewpoint from another: its name, its default title and which elements it draws a view of. */
    private record Row(String name, String title, Predicate<Element> drawsView) {}

    private static final List<Row> ROWS = List.of(
        new Row("overview", "Overview", element -> true),
        new Row(
            "detailed",
            "Detailed View",
            element -> NodeKinds.holdsAnything(element.getKind()) && !element.getElements().isEmpty()
        ),
        new Row("deep", "Deep View", element -> true),
        // The map of a layer is a view the author names: the command line draws no map of its own accord, so no
        // element gets one.
        new Row(KernelViewpointFactory.MAP, "", element -> false)
    );

    private final Row row;
    private final MapperFactory mapperFactory;

    private TableViewpointService(Row row, MapperFactory mapperFactory) {
        this.row = row;
        this.mapperFactory = mapperFactory;
    }

    /** A fresh service for each viewpoint, in the order of the table. */
    public static List<TableViewpointService> all(@NonNull MapperFactory mapperFactory) {
        return ROWS.stream()
            .map(row -> new TableViewpointService(row, mapperFactory))
            .toList();
    }

    public static Optional<TableViewpointService> named(@NonNull String name, @NonNull MapperFactory mapperFactory) {
        return ROWS.stream()
            .filter(row -> row.name().equals(name))
            .findFirst()
            .map(row -> new TableViewpointService(row, mapperFactory));
    }

    @Override
    public String getName() {
        return row.name();
    }

    @Override
    public Optional<View.ViewBuilder> createViewBuilder(
        @NonNull String reference,
        @NonNull Element element,
        @NonNull Settings.Views views,
        ObjectNode properties,
        @NonNull NodeTypes.Look look
    ) {
        if (!row.drawsView().test(element)) {
            return Optional.empty();
        }
        val name = row.name();
        val om = mapperFactory.create(MapperFormat.JSON);

        val newProperties = om.createObjectNode();
        newProperties.put("element", reference);
        newProperties.setAll(views.getProperties().getOrDefault(name, om.createObjectNode()));
        newProperties.setAll(Optional.ofNullable(properties).orElseGet(om::createObjectNode));

        return Optional.of(
            View.builder()
                .viewpoint(name)
                .id(String.format("%s-%s", reference.replace("/", "_"), name))
                .description(
                    String.format(
                        "%s - %s - %s",
                        look.label(),
                        Optional.ofNullable(element.getName()).orElse(element.getId()),
                        views.getLabels().getOrDefault(name, row.title())
                    )
                )
                .properties(newProperties)
        );
    }

    @Override
    public ViewpointFactory createViewpointFactory() {
        return new KernelViewpointFactory(row.name(), mapperFactory.createLazy(MapperFormat.JSON));
    }

    @Override
    public ViewpointFactory createViewpointFactory(Comparison comparison, boolean onlyChanges) {
        return new KernelViewpointFactory(
            row.name(),
            mapperFactory.createLazy(MapperFormat.JSON),
            comparison,
            onlyChanges
        );
    }
}
