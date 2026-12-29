package io.morin.archicode.it;

import static io.morin.archicode.it.Shipped.BRIGHTCART;
import static io.morin.archicode.it.Shipped.notEmpty;
import static io.morin.archicode.it.Shipped.succeeded;
import static io.morin.archicode.it.Shipped.workspace;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.main.QuarkusMainIntegrationTest;
import io.quarkus.test.junit.main.QuarkusMainLauncher;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The CALM export of the packaged application, on a copy of the layered Brightcart: the timeline of its four plateaus, and
 * each architecture that the timeline names, read back from the files {@code export calm} writes.
 */
@QuarkusMainIntegrationTest
class CalmExportIT {

    private static final ObjectMapper JSON = new ObjectMapper();

    private static final String CALM_1_4 = "https://calm.finos.org/release/1.4/meta/calm.json";

    @TempDir
    Path dir;

    /** The launcher, handed in before each test, so that each test is reported under its exact name. */
    private QuarkusMainLauncher launcher;

    @BeforeEach
    void keepTheLauncher(QuarkusMainLauncher launcher) {
        this.launcher = launcher;
    }

    @Test
    void shouldWriteCalmFromThePackagedProgram() {
        val folder = Shipped.copy(BRIGHTCART, dir, "brightcart");
        succeeded(launcher.launch("-w", workspace(folder), "export", "calm"));
        val views = folder.resolve("views-calm");

        val moments = read(views.resolve("timeline.json")).path("moments");
        assertEquals(List.of("baseline", "inhouse", "marketplace", "saas"), ids(moments));
        assertEquals(Arrays.asList(null, "baseline", "inhouse", "baseline"), predecessors(moments));

        for (val moment : moments) {
            val file = moment.path("details").path("detailed-architecture").asText();
            val architecture = read(views.resolve(file));
            assertTrue(
                architecture.path("nodes").isArray() && architecture.path("nodes").size() > 0,
                () -> file + " has no nodes"
            );
            assertEquals(CALM_1_4, architecture.path("$schema").asText(), () -> file + " is not CALM 1.4");
        }
    }

    private static List<String> ids(JsonNode moments) {
        val found = new ArrayList<String>();
        moments.forEach(moment -> found.add(moment.path("unique-id").asText()));
        return found;
    }

    private static List<String> predecessors(JsonNode moments) {
        val found = new ArrayList<String>();
        moments.forEach(moment -> {
            val predecessor = moment.get("predecessor");
            found.add(predecessor == null ? null : predecessor.asText());
        });
        return found;
    }

    @SneakyThrows
    private static JsonNode read(Path file) {
        notEmpty(file);
        return JSON.readTree(file.toFile());
    }
}
