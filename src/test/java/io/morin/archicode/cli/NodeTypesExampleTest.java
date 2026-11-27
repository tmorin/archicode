package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * The example of the manual that declares node types ({@code src/doc/examples/domain_node_types}, its workspace file named
 * {@code node-types.archicode.yaml} so that the walks of the shipped files and of the byte identity leave it alone) is loaded
 * whole, workspace file and manifests, by the command line under the name {@code .archicode.yaml}: no error and no warning.
 * The page loads the same folder in {@code node-types-example.test.js}.
 */
@QuarkusTest
class NodeTypesExampleTest {

    private static final Path EXAMPLE = Path.of("src/doc/examples/domain_node_types");

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @TempDir
    Path dir;

    @SneakyThrows
    private Path copy() {
        Files.createDirectories(dir.resolve("manifests"));
        Files.copy(EXAMPLE.resolve("node-types.archicode.yaml"), dir.resolve(".archicode.yaml"));
        try (val files = Files.list(EXAMPLE.resolve("manifests"))) {
            for (val file : files.toList()) {
                Files.copy(file, dir.resolve("manifests").resolve(file.getFileName().toString()));
            }
        }
        return dir.resolve(".archicode.yaml");
    }

    @Test
    void shouldLoadTheWholeExampleWithNoErrorAndNoWarning() {
        val workspace = copy().toString();
        for (val command : List.of(
            List.of("views", "generate"),
            List.of("query", "graph"),
            List.of("query", "views")
        )) {
            val args = new ArrayList<String>(List.of("-w", workspace));
            args.addAll(command);
            val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
            assertEquals(0, result.exit(), command + ": " + result.err());
            assertFalse(result.err().contains("error:"), command + ": " + result.err());
            assertFalse(result.err().contains("warning:"), command + ": " + result.err());
        }
    }

    @Test
    void shouldDrawTheNodesWithTheTypesTheExampleDeclares() {
        val workspace = copy().toString();
        val result = CliHarness.run(factory, errorOutput, "-w", workspace, "query", "graph");
        assertEquals(0, result.exit(), result.err());
        for (val id : List.of("bookshop.catalog.search.index", "prod.paris.web.web-1", "reader")) {
            assertTrue(result.out().contains(id), id + " is in the graph: " + result.out());
        }
    }
}
