package io.morin.archicode;

import io.morin.archicode.resource.element.Node;
import lombok.experimental.UtilityClass;

/** Builds the nodes of the tests: one class, the kind says what the node is. */
@UtilityClass
public class Nodes {

    public Node.NodeBuilder<?, ?> builder(String kind) {
        return Node.builder().kind(kind);
    }

    public Node.NodeBuilder<?, ?> solution() {
        return builder("solution");
    }

    public Node.NodeBuilder<?, ?> system() {
        return builder("system");
    }

    public Node.NodeBuilder<?, ?> container() {
        return builder("container");
    }

    public Node.NodeBuilder<?, ?> component() {
        return builder("component");
    }

    public Node.NodeBuilder<?, ?> person() {
        return builder("person");
    }

    public Node.NodeBuilder<?, ?> environment() {
        return builder("environment");
    }

    public Node.NodeBuilder<?, ?> node() {
        return builder("node");
    }
}
