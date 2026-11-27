package io.morin.archicode.resource.element;

import io.morin.archicode.resource.element.application.Relationship;
import java.util.Map;
import java.util.Set;

public interface Element {
    String getId();

    String getName();

    String getDescription();

    Set<String> getQualifiers();

    Map<String, String> getTags();

    Set<Relationship> getRelationships();

    /**
     * The references of the elements of an earlier plateau that this element replaces (it moved, or was renamed, split
     * or merged). Empty for most elements.
     */
    Set<String> getReplaces();

    /**
     * The kind of the element, a key of {@link NodeKinds}. An element that is no node (a test double) has none.
     *
     * @return the kind, empty for what is no node
     */
    default String getKind() {
        return "";
    }

    /**
     * The nodes the element holds; none for an element whose kind holds nothing.
     *
     * @return the children
     */
    default Set<Node> getElements() {
        return Set.of();
    }

    /**
     * The references of the applications deployed on the element; none for an element whose kind hosts none.
     *
     * @return the references
     */
    default Set<String> getApplications() {
        return Set.of();
    }

    /**
     * The references of the elements the element uses; none for an element whose kind uses none.
     *
     * @return the references
     */
    default Set<String> getUses() {
        return Set.of();
    }
}
