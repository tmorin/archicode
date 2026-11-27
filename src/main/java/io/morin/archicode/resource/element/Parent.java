package io.morin.archicode.resource.element;

import java.util.Set;

/**
 * What holds nodes: a layer ({@code Application}, {@code Technology}) and a {@link Node}. Whether a node can hold any is the
 * table of the kinds ({@link NodeKinds#holdsAnything}), not this type.
 */
public interface Parent {
    Set<Node> getElements();

    /**
     * The same parent with another set of children, every other property as it is (the parent itself is not changed).
     *
     * @param elements the children of the copy
     * @return the copy
     */
    Parent withElements(Set<Node> elements);
}
