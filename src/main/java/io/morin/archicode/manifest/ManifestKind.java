package io.morin.archicode.manifest;

import com.fasterxml.jackson.annotation.JsonValue;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.technology.Technology;
import io.morin.archicode.resource.plateau.Plateau;
import io.morin.archicode.resource.story.Story;
import io.morin.archicode.resource.view.View;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.val;

@Getter
public enum ManifestKind {
    // APPLICATION
    COMPONENT(Node.class),
    CONTAINER(Node.class),
    PERSON(Node.class),
    SOLUTION(Node.class),
    SYSTEM(Node.class),
    // TECHNOLOGY
    ENVIRONMENT(Node.class),
    NODE(Node.class),
    // NOT ELEMENTS: a view to put in stories, a story, and a plateau (a layer of the architecture)
    VIEW(View.class),
    STORY(Story.class),
    PLATEAU(Plateau.class);

    private static final Map<String, List<ManifestKind>> INDEX = Arrays.stream(values()).collect(
        Collectors.groupingBy(ManifestKind::getId)
    );
    private final Class<?> type;
    private final Class<?> category;

    ManifestKind(Class<?> type) {
        this.type = type;
        // an element is of the layer its kind has in the table; a view, a story and a plateau are their own category
        val layer = NodeKinds.layerOf(name().toLowerCase(Locale.ROOT));
        this.category = "application".equals(layer)
            ? Application.class
            : "technology".equals(layer)
              ? Technology.class
              : type;
    }

    @JsonValue
    public String getId() {
        return "archicode.morin.io/" + this.name().toLowerCase(Locale.ROOT).replace("_", "-");
    }

    public String getSubTypeName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
