package io.morin.archicode.resource.element;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DatabindContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver;
import com.fasterxml.jackson.databind.jsontype.impl.TypeIdResolverBase;
import io.morin.archicode.resource.Reference;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import lombok.NonNull;
import lombok.ToString;
import lombok.Value;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

/**
 * A node of the application layer or of the technology layer: one class for every kind of {@link NodeKinds}. The kind says
 * what the node holds and which keys it takes beyond those of every element; {@link NodeDeserializer} checks both when a
 * file is read. A manifest still writes the kind as the type id of the element ({@code kind} in JSON, the tag in YAML),
 * which the property {@code kind} does not duplicate.
 * <p>
 * {@code equals} compares the kind, {@code hashCode} does not: the order in which some outputs list elements follows the hash,
 * which is the one the class of each kind had, that is the hash of {@link AbstractElement} then the fields of the kind in the
 * order they were declared.
 */
@Value
@ToString(onlyExplicitlyIncluded = true)
@SuperBuilder(toBuilder = true)
@Jacksonized
@JsonTypeInfo(use = JsonTypeInfo.Id.CUSTOM, include = JsonTypeInfo.As.PROPERTY, property = "kind", visible = true)
@JsonTypeIdResolver(Node.KindResolver.class)
public class Node extends AbstractElement implements Parent {

    /** The kind of the node, one of the keys of {@link NodeKinds}. It is the type id when the node is written. */
    @NonNull
    @JsonProperty(value = "kind", access = JsonProperty.Access.WRITE_ONLY)
    String kind;

    /** The references of the applications deployed on the node (the kind {@code node}). */
    @Builder.Default
    @JsonDeserialize(as = LinkedHashSet.class)
    @Reference(Reference.To.ELEMENT)
    Set<String> applications = new LinkedHashSet<>();

    /** The nodes it holds. */
    @Builder.Default
    @JsonDeserialize(as = LinkedHashSet.class)
    Set<Node> elements = new LinkedHashSet<>();

    /** The references of the elements an environment uses (the kind {@code environment}). */
    @Builder.Default
    @JsonDeserialize(as = LinkedHashSet.class)
    @Reference(Reference.To.ELEMENT)
    Set<String> uses = new LinkedHashSet<>();

    @Override
    public Node withElements(Set<Node> elements) {
        return toBuilder().elements(elements).build();
    }

    @Override
    public boolean equals(Object other) {
        if (other == null || other.getClass() != Node.class) {
            return false;
        }
        final Node node = (Node) other;
        return (
            super.equals(node) &&
            kind.equals(node.kind) &&
            Objects.equals(applications, node.applications) &&
            Objects.equals(elements, node.elements) &&
            Objects.equals(uses, node.uses)
        );
    }

    @Override
    public int hashCode() {
        final int prime = 59;
        int result = super.hashCode();
        switch (kind) {
            case "solution", "system", "container" -> result = result * prime + hashOf(elements);
            case "environment" -> {
                result = result * prime + hashOf(elements);
                result = result * prime + hashOf(uses);
            }
            case "node" -> {
                result = result * prime + hashOf(applications);
                result = result * prime + hashOf(elements);
            }
            default -> {
                // a component, a person: no field of its own
            }
        }
        return result;
    }

    /** The hash of a field that may be null, as the one Lombok wrote for each class of kind did. */
    private static int hashOf(Object field) {
        return field == null ? 43 : field.hashCode();
    }

    /** Tells the writer the type id of a node: its kind. The reader never asks it, {@link NodeDeserializer} reads the kind itself. */
    public static final class KindResolver extends TypeIdResolverBase {

        @Override
        public String idFromValue(Object value) {
            return ((Node) value).getKind();
        }

        @Override
        public String idFromValueAndType(Object value, Class<?> suggestedType) {
            return idFromValue(value);
        }

        @Override
        public JavaType typeFromId(DatabindContext context, String id) {
            return context.constructType(Node.class);
        }

        @Override
        public JsonTypeInfo.Id getMechanism() {
            return JsonTypeInfo.Id.CUSTOM;
        }
    }
}
