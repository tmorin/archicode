package io.morin.archicode.resource.element.application;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.morin.archicode.resource.element.AbstractElement;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import lombok.ToString;
import lombok.Value;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Value
@ToString(onlyExplicitlyIncluded = true)
@SuperBuilder(toBuilder = true)
@Jacksonized
public class Container extends AbstractElement implements Parent<ContainerElement>, SystemElement, ContainerElement {

    @Builder.Default
    @JsonDeserialize(as = LinkedHashSet.class)
    Set<ContainerElement> elements = new LinkedHashSet<>();

    @Override
    public Container withElements(Set<ContainerElement> elements) {
        return toBuilder().elements(elements).build();
    }

    @Override
    public Class<ContainerElement> elementType() {
        return ContainerElement.class;
    }
}
