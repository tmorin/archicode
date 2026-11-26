package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * The fixture that declares node types ({@code node-types.archicode.yaml}, left out of the walks of the shipped files and of
 * the byte identity by its name) is loaded by the command line under the name {@code .archicode.yaml}, and a node held by a
 * type that does not hold it is refused with one {@code error:} line and no stack trace. The page loads the same folder in
 * {@code node-types-fixture.test.js}.
 */
@QuarkusTest
class NodeTypesFixtureTest {

    private static final Path FIXTURE = Path.of("src/test/resources/node-types");

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @TempDir
    Path dir;

    @SneakyThrows
    private Path copy(String into) {
        val target = dir.resolve(into);
        Files.createDirectories(target.resolve("manifests"));
        Files.copy(FIXTURE.resolve("node-types.archicode.yaml"), target.resolve(".archicode.yaml"));
        try (val files = Files.list(FIXTURE.resolve("manifests"))) {
            for (val file : files.toList()) {
                Files.copy(file, target.resolve("manifests").resolve(file.getFileName().toString()));
            }
        }
        return target;
    }

    @Test
    @SneakyThrows
    void shouldLoadTheFixture() {
        val workspace = copy("ok").resolve(".archicode.yaml").toString();
        for (val command : List.of(
            List.of("views", "generate"),
            List.of("query", "graph"),
            List.of("query", "views")
        )) {
            val args = new java.util.ArrayList<String>(List.of("-w", workspace));
            args.addAll(command);
            val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
            assertEquals(0, result.exit(), command + ": " + result.err());
            assertFalse(result.err().contains("error:"), command + ": " + result.err());
            assertFalse(result.err().contains("warning:"), command + ": " + result.err());
        }
    }

    @Test
    @SneakyThrows
    void shouldRefuseANodeHeldByATypeThatDoesNotHoldIt() {
        val folder = copy("refused");
        // `box` is a datacentre inside the cluster `c1`, which holds `vm` only
        Files.writeString(
            folder.resolve("manifests/prod.yaml"),
            Files.readString(FIXTURE.resolve("manifests/prod.yaml")) +
                "            - kind: node\n              id: box\n              type: datacentre\n"
        );
        val result = CliHarness.run(
            factory,
            errorOutput,
            "-w",
            folder.resolve(".archicode.yaml").toString(),
            "query",
            "graph"
        );
        assertEquals(1, result.exit(), result.err());
        assertEquals(
            "error: the type `datacentre` of `prod.dc1.c1.box` (in `manifests/prod.yaml`) cannot be held by `prod.dc1.c1` of type `cluster`, which holds `vm`",
            result.err().strip()
        );
        assertFalse(result.err().contains("\tat "), result.err());
    }

    @Test
    @SneakyThrows
    void shouldRefuseADeclaredShapeThatIsNotOneOfTheFive() {
        val folder = copy("shape");
        val file = folder.resolve(".archicode.yaml");
        Files.writeString(
            file,
            Files.readString(file).replaceFirst("label: Cluster", "label: Cluster\n      shape: cloud")
        );
        for (val command : List.of(List.of("views", "generate"), List.of("query", "graph"))) {
            val args = new java.util.ArrayList<String>(List.of("-w", file.toString()));
            args.addAll(command);
            val result = CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
            assertEquals(1, result.exit(), command + ": " + result.err());
            assertEquals(
                "error: the shape `cloud` of the type `cluster` of `settings.node-types` is not one of `database`, `node`, `person`, `queue`, `rectangle`",
                result.err().strip(),
                command.toString()
            );
            assertFalse(result.err().contains("\tat "), result.err());
        }
    }
}
