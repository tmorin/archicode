package io.morin.archicode.it;

import static io.morin.archicode.it.Shipped.notEmpty;
import static io.morin.archicode.it.Shipped.succeeded;
import static io.morin.archicode.it.Shipped.workspace;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.quarkus.test.junit.main.QuarkusMainIntegrationTest;
import io.quarkus.test.junit.main.QuarkusMainLauncher;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The CALM import of the packaged application: a sample architecture is imported, the imported file is deleted, and
 * {@code export calm} on the workspace written gives back an architecture that says the same thing, that is the same JSON
 * once the order of its {@code nodes} and {@code relationships} is left aside.
 */
@QuarkusMainIntegrationTest
class CalmImportIT {

    private static final ObjectMapper JSON = new ObjectMapper();

    private static final Path SAMPLE = Path.of("src/test/resources/calm/shop.architecture.json");

    @TempDir
    Path dir;

    /** The launcher, handed in before each test, so that each test is reported under its exact name. */
    private QuarkusMainLauncher launcher;

    @BeforeEach
    void keepTheLauncher(QuarkusMainLauncher launcher) {
        this.launcher = launcher;
    }

    @Test
    @SneakyThrows
    void shouldImportAndExportWithThePackagedApplication() {
        val input = Files.copy(SAMPLE, dir.resolve("shop.architecture.json"));
        val folder = dir.resolve("shop");
        succeeded(launcher.launch("import", "calm", input.toString(), "-o", folder.toString()));
        Files.delete(input);

        succeeded(launcher.launch("-w", workspace(folder), "export", "calm"));

        assertEquals(said(SAMPLE), said(folder.resolve("views-calm").resolve("architecture.json")));
    }

    /** What an architecture says: its JSON, with {@code nodes} and {@code relationships} in the order of their ids. */
    @SneakyThrows
    private static JsonNode said(Path file) {
        notEmpty(file);
        val document = (ObjectNode) JSON.readTree(file.toFile());
        for (val list : List.of("nodes", "relationships")) {
            val sorted = StreamSupport.stream(document.path(list).spliterator(), false)
                .sorted(Comparator.comparing(entry -> entry.path("unique-id").asText()))
                .toList();
            document.putArray(list).addAll(sorted);
        }
        return document;
    }
}
