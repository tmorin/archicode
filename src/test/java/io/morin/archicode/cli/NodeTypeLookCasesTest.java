package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.rendering.RenderingShape;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.application.Container;
import io.morin.archicode.resource.element.technology.Environment;
import io.morin.archicode.resource.element.technology.Node;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.workspace.NodeTypes;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The look of a type (its name, label, bracket and shape): the cases are in {@code node-type-look-cases.json}, which the
 * page runs too ({@code node-type-looks.test.js}). A built-in kind that the workspace does not declare gives the strings of
 * the kinds; a declared type gives its label, its bracket and its shape.
 */
@QuarkusTest
class NodeTypeLookCasesTest {

    private static final Path CASES = Path.of("src/test/javascript/viewpoint-kernel/node-type-look-cases.json");

    @Inject
    MapperFactory mapperFactory;

    @SneakyThrows
    private static JsonNode cases() {
        return new ObjectMapper().readTree(Files.readString(CASES)).get("cases");
    }

    static Stream<String> ids() {
        val ids = new ArrayList<String>();
        cases().forEach(c -> ids.add(c.get("id").asText()));
        return ids.stream();
    }

    private static String text(JsonNode node) {
        return node == null || node.isNull() ? null : node.asText();
    }

    private static Element element(String kind, String type) {
        return switch (kind) {
            case "node" -> Node.builder().id("x").type(type).build();
            case "environment" -> Environment.builder().id("x").type(type).build();
            case "container" -> Container.builder().id("x").type(type).build();
            default -> throw new IllegalArgumentException(kind);
        };
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ids")
    @SneakyThrows
    void shouldGiveTheLookOfTheCase(String id) {
        JsonNode c = null;
        for (val candidate : cases()) {
            if (candidate.get("id").asText().equals(id)) {
                c = candidate;
            }
        }
        val yaml = c
            .get("settings")
            .asText()
            .lines()
            .map(line -> line.startsWith("  ") ? line.substring(2) : line)
            .collect(Collectors.joining("\n"));
        val settings = yaml.isBlank()
            ? Settings.builder().build()
            : mapperFactory.create(MapperFormat.YAML).readValue(yaml, Settings.class);
        val look = NodeTypes.lookOf(
            settings,
            element(c.get("element").get("kind").asText(), text(c.get("element").get("type")))
        );
        val expected = c.get("look");
        assertEquals(expected.get("name").asText(), look.name(), id);
        assertEquals(expected.get("label").asText(), look.label(), id);
        assertEquals(expected.get("bracket").asText(), look.bracket(), id);
        assertEquals(text(expected.get("shape")), look.shape(), id);
    }

    @Test
    void shouldListTheWordsOfTheShapesOfTheRenderer() {
        val renderer = Arrays.stream(RenderingShape.values())
            .map(shape -> shape.name().toLowerCase(Locale.ROOT))
            .sorted()
            .toList();
        assertEquals(renderer, NodeTypes.SHAPES.stream().sorted().toList());
        assertTrue(NodeTypes.shapeProblems(Settings.builder().build()).isEmpty());
    }
}
