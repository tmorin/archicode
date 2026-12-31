package io.morin.archicode.it;

import static io.morin.archicode.it.Shipped.EXAMPLES;
import static io.morin.archicode.it.Shipped.workspace;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.EditorFiles;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code editor serve} of the packaged application: it starts, prints its address, answers one request with the editor page
 * (a resource of the jar and of the native image) and stops.
 *
 * <p>The application stays up until it is stopped, which {@code QuarkusMainLauncher} (it waits for the end of the process)
 * cannot do, so the test starts the same artifact the extension launches, as the build wrote it in
 * {@code target/quarkus-artifact.properties}: {@code java -jar} for a jar, the runner for a native image. It takes a free
 * port from the application ({@code --port 0}), waits a bounded time for the address and says what the application printed
 * when it does not come.
 */
class EditorServeIT {

    private static final Duration START_TIMEOUT = Duration.ofSeconds(90);
    private static final Duration STOP_TIMEOUT = Duration.ofSeconds(20);
    private static final Pattern ADDRESS = Pattern.compile("http://127\\.0\\.0\\.1:(\\d+)/\\?token=([0-9a-zA-Z_-]+)");

    @TempDir
    Path dir;

    /** The command that runs the packaged application, from the artifact of the build. */
    @SneakyThrows
    private static List<String> command() {
        val properties = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("target/quarkus-artifact.properties"))) {
            properties.load(in);
        }
        val artifact = Path.of("target").resolve(properties.getProperty("path", "")).toAbsolutePath();
        assertTrue(Files.isRegularFile(artifact), () -> "the packaged application is not at " + artifact);
        val command = new ArrayList<String>();
        switch (properties.getProperty("type", "")) {
            case "jar" -> {
                command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
                command.add("-jar");
                command.add(artifact.toString());
            }
            case "native" -> command.add(artifact.toString());
            default -> fail(
                "the artifact is of type " + properties.getProperty("type") + ", not a jar or a native image"
            );
        }
        return command;
    }

    /** What a test asks of the server while it is up. */
    @FunctionalInterface
    private interface Visit {
        void of(HttpClient client, String base, String token) throws Exception;
    }

    /** Starts {@code editor serve} on the workspace of the folder, lets the test visit it, and stops it. */
    @SneakyThrows
    private void serving(Path folder, Visit visit) {
        val log = dir.resolve("editor.log");
        val command = command();
        command.addAll(List.of("-w", workspace(folder), "editor", "serve", "--host", "127.0.0.1", "--port", "0"));
        val process = new ProcessBuilder(command)
            .redirectErrorStream(true)
            .redirectOutput(log.toFile())
            .directory(dir.toFile())
            .start();
        try (var client = HttpClient.newHttpClient()) {
            val address = awaitAddress(process, log);
            visit.of(client, "http://127.0.0.1:" + address.group(1) + "/", address.group(2));
        } finally {
            process.destroy();
            if (!process.waitFor(STOP_TIMEOUT.toSeconds(), java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly();
                fail(
                    "editor serve did not stop within " +
                        STOP_TIMEOUT.toSeconds() +
                        " s of a termination signal\n" +
                        Files.readString(log)
                );
            }
        }
    }

    @Test
    void servesTheEditorAndStops() {
        val folder = Shipped.copy(EXAMPLES.resolve("domain_workspace"), dir, "workspace");
        serving(folder, (client, base, token) -> {
            val page = get(client, base + "?token=" + token);
            assertEquals(200, page.statusCode(), () -> "the editor page: " + page.body());
            assertTrue(page.body().contains("<html"), () -> "not the editor page: " + page.body());
            assertTrue(
                page.body().contains("archicode-asset:viewpoint_kernel.js"),
                "it is the standalone editor, with the kernel beside it"
            );

            assertTrue(page.body().contains("<link rel=\"icon\""), "the page declares its own icon");

            val icon = get(client, base + "favicon.ico");
            assertEquals(204, icon.statusCode(), "the icon a browser asks for is answered, without a token and a 404");
            assertEquals("", icon.body(), "the icon route has no body");

            val refused = get(client, base);
            assertEquals(403, refused.statusCode(), "the page is not served without the token");

            // the sample of the hosted editor is a resource of the jar and of the native image, served with the proof
            val sample = EditorFiles.text(EditorFiles.SAMPLES.resolve("brightcart.yaml"));
            val served = get(client, base + "samples/brightcart.yaml", token);
            assertEquals(200, served.statusCode(), () -> "the sample: " + served.body());
            assertEquals(sample, served.body(), "the bytes of the built sample");
            assertEquals(
                "text/yaml; charset=utf-8",
                served.headers().firstValue("Content-Type").orElse(""),
                "the sample is YAML text"
            );
            assertEquals(403, get(client, base + "samples/brightcart.yaml").statusCode(), "no proof, no sample");
            assertEquals(404, get(client, base + "samples/other.yaml", token).statusCode());

            // the two libraries and the kernel of the page are resources of the jar and of the native image, served with the same proof
            for (val name : new String[] { "codemirror.js", "elk.js", "viewpoint_kernel.js" }) {
                val file = EditorFiles.ASSETS.resolve(name);
                val asset = client.send(
                    HttpRequest.newBuilder(URI.create(base + "assets/" + name))
                        .header("X-ArchiCode-Token", token)
                        .GET()
                        .build(),
                    HttpResponse.BodyHandlers.ofByteArray()
                );
                assertEquals(200, asset.statusCode(), () -> "the asset " + name);
                assertArrayEquals(EditorFiles.bytes(file), asset.body(), "the bytes of the built " + name);
                assertEquals(
                    "text/javascript; charset=utf-8",
                    asset.headers().firstValue("Content-Type").orElse(""),
                    name
                );
                assertEquals(403, get(client, base + "assets/" + name).statusCode(), "no proof, no " + name);
            }
            assertEquals(404, get(client, base + "assets/other.js", token).statusCode());
        });
    }

    /** The route the page asks, with its method, its token and its origin: the export of the jar and of the native image. */
    @Test
    void exportsCalmFromThePackagedApplication() {
        val folder = Shipped.copy(EXAMPLES.resolve("domain_plateaus"), dir, "workspace");
        serving(folder, (client, base, token) -> {
            val request = HttpRequest.newBuilder(URI.create(base + "api/fs/export-calm"))
                .timeout(Duration.ofSeconds(60))
                .header("X-ArchiCode-Token", token)
                .header("Origin", base.substring(0, base.length() - 1))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

            val response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            assertEquals(200, response.statusCode(), () -> "the export: " + response.body());
            val answer = new ObjectMapper().readTree(response.body());
            assertEquals("views-calm", answer.path("folder").asText(), response.body());
            assertTrue(answer.path("warnings").isArray(), response.body());
            for (val name : new String[] { "baseline.architecture.json", "to-be.architecture.json", "timeline.json" }) {
                Shipped.notEmpty(folder.resolve("views-calm").resolve(name));
            }
        });
    }

    /** Polls the output of the application until it says where it listens; a bounded wait that fails with what it printed. */
    @SneakyThrows
    private static java.util.regex.Matcher awaitAddress(Process process, Path log) {
        val deadline = System.nanoTime() + START_TIMEOUT.toNanos();
        while (System.nanoTime() < deadline) {
            val text = readLog(log);
            val matcher = ADDRESS.matcher(text);
            if (matcher.find()) {
                return matcher;
            }
            if (!process.isAlive()) {
                fail(
                    "editor serve ended with exit code " +
                        process.exitValue() +
                        " before it printed its address\n" +
                        text
                );
            }
            Thread.sleep(200);
        }
        process.destroyForcibly();
        return fail("editor serve printed no address within " + START_TIMEOUT.toSeconds() + " s\n" + readLog(log));
    }

    private static String readLog(Path log) throws IOException {
        return Files.exists(log) ? Files.readString(log, StandardCharsets.UTF_8) : "";
    }

    @SneakyThrows
    private static HttpResponse<String> get(HttpClient client, String url) {
        val request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /** A GET that carries the token of the server in its header, as the page's own requests do. */
    @SneakyThrows
    private static HttpResponse<String> get(HttpClient client, String url, String token) {
        val request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("X-ArchiCode-Token", token)
            .GET()
            .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
