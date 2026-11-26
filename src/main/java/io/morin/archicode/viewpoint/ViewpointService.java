package io.morin.archicode.viewpoint;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.view.View;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.viewpoint.kernel.Comparison;
import io.morin.archicode.workspace.NodeTypes;
import java.util.Optional;
import lombok.NonNull;

public interface ViewpointService {
    String getName();

    ViewpointFactory createViewpointFactory();

    /**
     * The factory of the views of a comparison of two plateaus.
     *
     * @param comparison  what changed between the two plateaus, or null for the views of one workspace
     * @param onlyChanges keep only what changed, with the context it needs
     * @return the factory; for a viewpoint that knows no comparison, the one of {@link #createViewpointFactory()}
     */
    default ViewpointFactory createViewpointFactory(Comparison comparison, boolean onlyChanges) {
        return createViewpointFactory();
    }

    /**
     * The view of an element that this viewpoint draws by default, named by the label of the element's type.
     *
     * @param reference  the reference of the element
     * @param element    the element
     * @param views      the settings of the views
     * @param properties the properties the author gave on the command line, or null
     * @param look       what the type of the element draws with (see {@link NodeTypes#lookOf(Settings, Element)})
     * @return the builder of the view, empty for an element this viewpoint draws no view of
     */
    default Optional<View.ViewBuilder> createViewBuilder(
        @NonNull String reference,
        @NonNull Element element,
        @NonNull Settings.Views views,
        ObjectNode properties,
        @NonNull NodeTypes.Look look
    ) {
        return Optional.empty();
    }

    /**
     * The same for a workspace that declares no type: the element is named by the label of its own type.
     */
    default Optional<View.ViewBuilder> createViewBuilder(
        @NonNull String reference,
        @NonNull Element element,
        @NonNull Settings.Views views,
        ObjectNode properties
    ) {
        return createViewBuilder(
            reference,
            element,
            views,
            properties,
            NodeTypes.lookOf(Settings.builder().build(), element)
        );
    }

    default void setMapperFactory(@NonNull MapperFactory mapperFactory) {
        // most viewpoints read no document: nothing to do
    }
}
