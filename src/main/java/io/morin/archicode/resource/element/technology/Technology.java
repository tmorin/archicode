package io.morin.archicode.resource.element.technology;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.Parent;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import lombok.ToString;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@ToString(onlyExplicitlyIncluded = true)
@Builder(toBuilder = true)
@Jacksonized
public class Technology implements Parent {

    @Builder.Default
    @JsonDeserialize(as = LinkedHashSet.class)
    Set<Node> elements = new LinkedHashSet<>();

    @Override
    public Technology withElements(Set<Node> elements) {
        return toBuilder().elements(elements).build();
    }
}
