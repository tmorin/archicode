package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import picocli.CommandLine;

/**
 * The three sentences about the types of nodes: a type that is not declared (a warning, only when the workspace declares a
 * type), a node held by a type that does not hold it and a declared type with no label (errors). The cases are in
 * {@code node-type-cases.json}, which the page runs too ({@code node-types.test.js}): both tools tell the same sentences.
 * A workspace that declares no type says nothing, and a layered load tells each sentence once.
 */
@QuarkusTest
class NodeTypeCasesTest {

    private static final Path CASES = Path.of("src/test/javascript/viewpoint-kernel/node-type-cases.json");

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @TempDir
    Path dir;

    @SneakyThrows
    private static JsonNode cases() {
        return new ObjectMapper().readTree(Files.readString(CASES)).get("cases");
    }

    static Stream<String> ids() {
        val ids = new ArrayList<String>();
        cases().forEach(c -> ids.add(c.get("id").asText()));
        return ids.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ids")
    @SneakyThrows
    void shouldTellWhatTheCaseSays(String id) {
        JsonNode c = null;
        for (val candidate : cases()) {
            if (candidate.get("id").asText().equals(id)) {
                c = candidate;
            }
        }
        val folder = dir.resolve(id);
        Files.createDirectories(folder);
        Files.writeString(
            folder.resolve(".archicode.yaml"),
            "settings:\n  manifests:\n    paths: [\"manifests/**\"]\n" + c.get("settings").asText()
        );
        for (val file : c.get("files").properties()) {
            val target = folder.resolve(file.getKey());
            Files.createDirectories(target.getParent());
            Files.writeString(target, file.getValue().asText());
        }
        for (val command : c.get("cli").properties()) {
            val args = new ArrayList<>(List.of("-w", folder.resolve(".archicode.yaml").toString()));
            args.addAll(List.of(command.getKey().split(" ")));
            if (!c.get("plateau").isNull()) {
                args.addAll(List.of("--plateau", c.get("plateau").asText()));
            }
            val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
            val label = id + ": " + command.getKey() + ": " + result.err();
            val warningLines = result
                .err()
                .lines()
                .filter(line -> line.startsWith("warning: "))
                .toList();
            val expectedWarnings = new ArrayList<String>();
            c.get("editor")
                .get("warnings")
                .forEach(line -> expectedWarnings.add("warning: " + line.asText()));
            assertEquals(expectedWarnings, warningLines, label);
            if (command.getValue().isNull()) {
                assertEquals(0, result.exit(), label);
                continue;
            }
            assertEquals(1, result.exit(), label);
            val expected = new ArrayList<String>();
            command.getValue().forEach(line -> expected.add(line.asText()));
            val lines = result
                .err()
                .lines()
                .filter(line -> !line.startsWith("warning: "))
                .toList();
            assertTrue(lines.stream().allMatch(line -> line.startsWith("error: ")), label);
            assertEquals(
                expected,
                lines
                    .stream()
                    .map(line -> line.substring("error: ".length()))
                    .toList(),
                label
            );
            assertFalse(result.err().contains("\tat "), "no stack trace: " + label);
        }
    }
}
