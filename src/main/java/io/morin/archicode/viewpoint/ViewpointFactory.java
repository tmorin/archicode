package io.morin.archicode.viewpoint;

import io.morin.archicode.resource.view.View;
import io.morin.archicode.workspace.Workspace;
import java.util.List;
import lombok.NonNull;

public interface ViewpointFactory {
    Viewpoint create(@NonNull Workspace workspace, @NonNull View view);

    /**
     * Get ready for the creation of these views, which are then created with {@link #create} in any order: a factory may ask its
     * engine for all of them at once. {@code create} stays the one place that turns an answer into a viewpoint or fails.
     */
    default void prefetch(@NonNull Workspace workspace, @NonNull List<View> views) {
        // nothing to get ready: create does all the work
    }
}
