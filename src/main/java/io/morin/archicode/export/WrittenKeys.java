package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.MapperFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;

/**
 * What the author wrote of the styles, the formatters, the facets and the settings, which CALM has no place for, and of
 * the elements the workspace file declares, of which the loaded model keeps one of two that are equal. It is read again
 * from the workspace file, since the loaded model holds defaults that nobody wrote and not all that was written. A key
 * with nothing after it, an empty list and an empty map are not written; a key written with its default value is.
 * <p>
 * The folders of the views and of the manifests only say where to read and write: they are not counted.
 */
@ApplicationScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class WrittenKeys {

    MapperFactory mapperFactory;

    /**
     * What one declaration of an element writes of what equality of elements does not see.
     *
     * @param type     the {@code type}, or null when it is not written
     * @param replaces the {@code replaces} as written, or null when it is not
     */
    record Declaration(String type, JsonNode replaces) {}

    /**
     * @param workspacePath a workspace file that the load accepts
     * @return for each element the file declares, nested ones included, by the identifier of its node
     *         ({@code application:shop.web}), one entry for each time it is declared
     */
    Map<String, List<Declaration>> declarations(@NonNull Path workspacePath) {
        val file = read(workspacePath);
        val declarations = new HashMap<String, List<Declaration>>();
        for (val layer : List.of("application", "technology")) {
            declare(layer + ":", file.path(layer).path("elements"), declarations);
        }
        return declarations;
    }

    private static void declare(String prefix, JsonNode elements, Map<String, List<Declaration>> declarations) {
        for (val element : elements) {
            val identifier = prefix + element.path("id").asText();
            declarations
                .computeIfAbsent(identifier, absent -> new ArrayList<>())
                .add(
                    new Declaration(element.has("type") ? element.get("type").asText() : null, element.get("replaces"))
                );
            declare(identifier + ".", element.path("elements"), declarations);
        }
    }

    /** The workspace file as written, without the nulls and the lists and maps that are empty. */
    @SneakyThrows
    private JsonNode read(Path workspacePath) {
        val file = mapperFactory.create(workspacePath).readTree(workspacePath.toFile());
        prune(file);
        return file;
    }

    /**
     * @param workspacePath a workspace file that the load accepts
     * @return for each of {@code styles}, {@code formatters}, {@code facets} and {@code settings}, how many the file writes
     */
    Map<String, Integer> count(@NonNull Path workspacePath) {
        val file = read(workspacePath);
        return Map.of(
            "styles",
            present(file, "/styles/atomic", "/styles/composite") +
                entries(file, "/styles/by-qualifiers", "/styles/by-tags"),
            "formatters",
            present(file, "/formatters/atomic", "/formatters/composite", "/formatters/link"),
            "facets",
            entries(file, "/settings/facets/customs"),
            "settings",
            present(
                file,
                "/settings/name",
                "/settings/current",
                "/settings/relationships/default-synthetic-label",
                "/settings/facets/global-enabled",
                "/settings/facets/directory-name-template"
            ) + entries(file, "/settings/node-types", "/settings/views/labels", "/settings/views/properties")
        );
    }

    /** Takes out the nulls, then the lists and maps that are left empty, at any depth. */
    private static void prune(JsonNode value) {
        value.forEach(WrittenKeys::prune);
        if (value instanceof ObjectNode map) {
            map.properties().removeIf(entry -> isNothing(entry.getValue()));
        } else if (value instanceof ArrayNode list) {
            for (var index = list.size() - 1; index >= 0; index--) {
                if (isNothing(list.get(index))) {
                    list.remove(index);
                }
            }
        }
    }

    private static boolean isNothing(JsonNode value) {
        return value.isNull() || (value.isContainerNode() && value.isEmpty());
    }

    /** How many of these keys are written. */
    private static int present(JsonNode file, String... pointers) {
        return (int) Stream.of(pointers)
            .filter(pointer -> !file.at(pointer).isMissingNode())
            .count();
    }

    /** How many entries the lists and maps at these keys hold, together. */
    private static int entries(JsonNode file, String... pointers) {
        return Stream.of(pointers)
            .mapToInt(pointer -> file.at(pointer).size())
            .sum();
    }
}
