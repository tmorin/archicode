package io.morin.archicode.resource.element.application;

import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.element.Parent;
import io.morin.archicode.resource.element.technology.Technology;
import java.util.List;
import java.util.Optional;
import lombok.experimental.UtilityClass;

/**
 * Which kind of element a parent holds. The table of the kinds ({@link NodeKinds}) says it once; the reader of the
 * files and the check made when an element is declared under a parent with {@code header.parent} both read it here. The editor reads the same table ({@code NODE_KINDS} in {@code standalone.html}); {@code EditorFileKeysTest}
 * compares the keys of the other types of the page ({@code FILE_KEYS}) with the classes.
 */
@UtilityClass
public class Nesting {

    /**
     * Whether an element can be a child of another one.
     *
     * @param parent the element that would hold it
     * @param child  the element
     * @return true when {@code parent} is a node whose kind holds the kind of {@code child}
     */
    public boolean holds(Element parent, Element child) {
        return NodeKinds.holds(kindOf(parent)).contains(kindOf(child));
    }

    /**
     * The kinds an element can hold, in alphabetical order; none for an element that cannot hold any (a person, a component).
     *
     * @param parent the element
     * @return the names of the kinds, as a manifest or a nested element writes them
     */
    public List<String> kindsHeldBy(Element parent) {
        return NodeKinds.holds(kindOf(parent)).stream().sorted().toList();
    }

    /**
     * Whether a layer holds an element at its top, with no parent (issue #106): {@code Application} holds the kinds of
     * {@code ApplicationElement}, {@code Technology} those of {@code TechnologyElement}. A container, a component and a node are
     * held by an element, never by a layer.
     *
     * @param layer the application layer or the technology layer
     * @param child the element
     * @return true when {@code child} can be declared with no {@code header.parent}
     */
    public boolean holdsAtTheTop(Parent layer, Element child) {
        return NodeKinds.heldAtTheTop(layerOf(layer)).contains(kindOf(child));
    }

    /**
     * The kinds a layer holds at its top, in alphabetical order.
     *
     * @param layer the application layer or the technology layer
     * @return the names of the kinds, as a manifest writes them
     */
    public List<String> kindsHeldAtTheTop(Parent layer) {
        return NodeKinds.heldAtTheTop(layerOf(layer)).stream().sorted().toList();
    }

    /**
     * The element as a parent.
     *
     * @param element the element
     * @return the element when its kind holds any kind, empty for a person, a component or what is no node
     */
    public Optional<Parent> parentOf(Element element) {
        return NodeKinds.holdsAnything(element.getKind()) ? Optional.of(Node.class.cast(element)) : Optional.empty();
    }

    private static String kindOf(Element element) {
        return element.getKind();
    }

    private static String layerOf(Parent layer) {
        return layer.getClass() == Application.class
            ? "application"
            : layer.getClass() == Technology.class
              ? "technology"
              : "";
    }
}
