package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.morin.archicode.EditorFiles;
import io.morin.archicode.TestFolders;
import io.morin.archicode.Warnings;
import io.morin.archicode.export.CalmExportService;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.Socket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import lombok.SneakyThrows;
import lombok.val;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import picocli.CommandLine;

/**
 * Exercises {@link EditorHttpServer} over real HTTP against a temporary workspace: it serves the editor with its
 * token, gives the folder to the editor, and refuses what could turn a local server into a way to write elsewhere.
 */
@QuarkusTest
class EditorHttpServerTest {

    @Inject
    EditorHttpServer editorHttpServer;

    @ConfigProperty(name = "quarkus.application.version", defaultValue = "dev")
    String version;

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @Inject
    Warnings warnings;

    EditorHttpServer.Running running;
    Path folder;
    Path outside;
    HttpClient client = HttpClient.newHttpClient();

    @SneakyThrows
    @BeforeEach
    void start() {
        val base = Files.createTempDirectory("editor_server");
        folder = Files.createDirectories(base.resolve("architecture"));
        outside = Files.createDirectories(base.resolve("outside"));
        Files.writeString(folder.resolve(".archicode.yaml"), "application: {}\n");
        Files.createDirectories(folder.resolve("manifests"));
        Files.writeString(folder.resolve("manifests/app.yaml"), "header: {kind: person}\n");
        Files.writeString(folder.resolve("notes.txt"), "not a manifest");
        Files.writeString(outside.resolve("secret.yaml"), "secret: true\n");
        running = editorHttpServer.start("127.0.0.1", 0, folder.resolve(".archicode.yaml"), Set.of());
    }

    @AfterEach
    void stop() {
        editorHttpServer.stop(running);
    }

    private String base() {
        return "http://127.0.0.1:" + running.server().getAddress().getPort();
    }

    @SneakyThrows
    private HttpResponse<String> call(String method, String path, String body, String token, String origin) {
        val builder = HttpRequest.newBuilder(URI.create(base() + path));
        if (token != null) builder.header(EditorHttpServer.TOKEN_HEADER, token);
        if (origin != null) builder.header("Origin", origin);
        builder.method(
            method,
            body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)
        );
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> api(String method, String route, String path, String body) {
        return call(
            method,
            "/api/fs/" + route + "?path=" + URLEncoder.encode(path, StandardCharsets.UTF_8),
            body,
            running.token(),
            null
        );
    }

    @Test
    void servesTheEditorWithTheTokenOfTheServer() {
        val response = call("GET", "/?token=" + running.token(), null, null, null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("<meta name=\"archicode-server\" content=\"" + running.token() + "\">"));
        assertTrue(response.body().contains("archicode-asset:viewpoint_kernel.js"), "it is the standalone editor");
        assertTrue(
            response.body().contains("<meta name=\"archicode-version\" content=\"" + version + "\">"),
            "the page says which ArchiCode serves it"
        );
        assertEquals("no-store", response.headers().firstValue("Cache-Control").orElse(""));
        assertEquals(404, call("GET", "/other", null, null, null).statusCode());
    }

    @Test
    void answersTheIconOfTheBrowserWithoutContentAndWithoutTheToken() {
        val response = call("GET", "/favicon.ico", null, null, null);
        assertEquals(204, response.statusCode());
        assertEquals("", response.body());
        assertFalse(response.headers().firstValue("Set-Cookie").isPresent());
        assertEquals(405, call("POST", "/favicon.ico", "x", null, null).statusCode());
        assertEquals(403, status(rawGet("/favicon.ico", "attacker.example")), "the host is checked first");
        assertEquals(404, call("GET", "/other", null, null, null).statusCode());
    }

    @Test
    void doesNotReleaseTheEditorWithoutTheTokenOfTheServer() {
        for (val path : new String[] { "/", "/?token=", "/?token=wrong", "/index.html?other=1" }) {
            val response = call("GET", path, null, null, null);
            assertEquals(403, response.statusCode(), path);
            assertFalse(response.body().contains(running.token()));
            assertFalse(response.body().contains("archicode-asset:viewpoint_kernel.js"));
        }
        assertEquals(400, status(rawGet("/?token=%zz", "127.0.0.1")), "malformed escape");
        assertTrue(call("GET", "/", null, null, null).body().contains("archicode editor serve"));
        assertEquals(200, call("GET", "/index.html?token=" + running.token(), null, null, null).statusCode());
    }

    @Test
    void letsAReloadInWithTheSessionCookieOnly() {
        val page = "/?token=" + running.token();
        val first = rawGet(page, "127.0.0.1");
        val cookie = first
            .lines()
            .filter(l -> l.toLowerCase(Locale.ROOT).startsWith("set-cookie:"))
            .findFirst()
            .orElseThrow()
            .substring("set-cookie:".length())
            .trim();
        assertEquals(
            EditorHttpServer.SESSION_COOKIE + "=" + running.token() + "; HttpOnly; SameSite=Strict; Path=/",
            cookie
        );

        val session = "Cookie: other=1; " + EditorHttpServer.SESSION_COOKIE + "=" + running.token() + "\r\n";
        val reload = rawGet("/", "127.0.0.1", session);
        assertEquals(200, status(reload), "the cookie alone opens the page");
        assertTrue(reload.contains("archicode-asset:viewpoint_kernel.js"));
        assertFalse(reload.toLowerCase(Locale.ROOT).contains("set-cookie"), "only the token in the address sets it");

        assertEquals(403, status(rawGet("/", "127.0.0.1")), "no token, no cookie");
        assertEquals(
            403,
            status(rawGet("/", "127.0.0.1", "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=wrong\r\n"))
        );
        assertEquals(403, status(rawGet("/", "127.0.0.1", "Cookie: other=" + running.token() + "\r\n")));
        assertEquals(403, status(rawGet("/", "attacker.example", session)), "the host is still checked");
        assertEquals(401, status(rawGet("/api/fs/info", "127.0.0.1", session)), "the cookie does not open the API");
        assertFalse(first.toLowerCase(Locale.ROOT).contains("set-cookie: wrong"));
        assertFalse(rawGet("/", "127.0.0.1").toLowerCase(Locale.ROOT).contains("set-cookie"), "refusals set none");
    }

    @Test
    void tellsWhichFolderIsServed() {
        val response = call("GET", "/api/fs/info", null, running.token(), null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"folder\":\"architecture\""));
    }

    @Test
    void listsTheEntriesOfADirectoryWithoutTheHiddenOnes() throws Exception {
        Files.createDirectories(folder.resolve(".git"));
        val root = api("GET", "list", "", null);
        assertEquals(200, root.statusCode());
        assertTrue(root.body().contains("\"name\":\".archicode.yaml\",\"kind\":\"file\""));
        assertTrue(root.body().contains("\"name\":\"manifests\",\"kind\":\"directory\""));
        assertFalse(root.body().contains(".git"));
        assertTrue(api("GET", "list", "manifests", null).body().contains("app.yaml"));
        assertEquals(404, api("GET", "list", "nowhere", null).statusCode());
    }

    @Test
    void readsWritesAndDeletesAFile() throws Exception {
        val read = api("GET", "file", "manifests/app.yaml", null);
        assertEquals("header: {kind: person}\n", read.body());
        assertEquals(
            String.valueOf(Files.getLastModifiedTime(folder.resolve("manifests/app.yaml")).toMillis()),
            read.headers().firstValue(EditorHttpServer.MODIFIED_HEADER).orElse(""),
            "the editor tells a file changed on disk by this time"
        );

        val created = api("PUT", "file", "manifests/new/app.platform.yaml", "header: {kind: system}\n");
        assertEquals(201, created.statusCode(), "a new file, in a directory that did not exist");
        assertEquals("header: {kind: system}\n", Files.readString(folder.resolve("manifests/new/app.platform.yaml")));

        assertEquals(200, api("PUT", "file", "manifests/app.yaml", "header: {kind: container}\n").statusCode());
        assertEquals("header: {kind: container}\n", Files.readString(folder.resolve("manifests/app.yaml")));

        assertEquals(200, api("DELETE", "file", "manifests/new/app.platform.yaml", null).statusCode());
        assertFalse(Files.exists(folder.resolve("manifests/new/app.platform.yaml")));
        assertEquals(404, api("DELETE", "file", "manifests/new/app.platform.yaml", null).statusCode());
        assertEquals(404, api("GET", "file", "manifests/missing.yaml", null).statusCode());
    }

    @Test
    void refusesACallWithoutTheTokenOrFromAnotherOrigin() {
        assertEquals(401, call("GET", "/api/fs/info", null, null, null).statusCode());
        assertEquals(401, call("GET", "/api/fs/info", null, "wrong", null).statusCode());
        assertEquals(403, call("GET", "/api/fs/info", null, running.token(), "https://evil.example").statusCode());
        assertEquals(200, call("GET", "/api/fs/info", null, running.token(), base()).statusCode());
        assertEquals(401, call("PUT", "/api/fs/file?path=manifests/app.yaml", "x: 1", null, null).statusCode());
        assertEquals("header: {kind: person}\n", readQuietly("manifests/app.yaml"), "nothing was written");
    }

    @Test
    void refusesAHostNameThatIsNotLoopbackUnlessAllowed() {
        assertEquals(403, status(rawGet("/", "attacker.example:48080")));
        assertEquals(403, status(rawGet("/api/fs/info", "attacker.example")));
        val page = "/?token=" + running.token();
        assertEquals(403, status(rawGet(page, "attacker.example:48080")), "the token does not open every host");
        assertEquals(200, status(rawGet(page, "localhost:48080")));
        assertEquals(200, status(rawGet(page, "127.0.0.1")));
        assertEquals(200, status(rawGet(page, "LOCALHOST.:48080")), "a trailing dot is the same name");
        assertEquals(200, status(rawGet(page, "[::1]:48080")));
        editorHttpServer.stop(running);
        running = editorHttpServer.start(
            "127.0.0.1",
            0,
            folder.resolve(".archicode.yaml"),
            Set.of("Editor.Example", "other.example:8080", "dotted.example.")
        );
        val allowedPage = "/?token=" + running.token();
        assertEquals(200, status(rawGet(allowedPage, "editor.example:80")), "a host given with --allowed-host");
        assertEquals(200, status(rawGet(allowedPage, "other.example")), "the port of a configured host is ignored");
        assertEquals(200, status(rawGet(allowedPage, "dotted.example:8080")), "so is its trailing dot");
        assertEquals(403, status(rawGet(allowedPage, "attacker.example")));
    }

    @Test
    void refusesWhatLeavesTheFolderOrIsNotAManifest() throws Exception {
        assertEquals(400, api("GET", "file", "../outside/secret.yaml", null).statusCode());
        assertEquals(400, api("PUT", "file", "manifests/../../outside/new.yaml", "x: 1").statusCode());
        assertFalse(Files.exists(outside.resolve("new.yaml")));
        assertEquals(400, api("GET", "file", "/etc/passwd.yaml", null).statusCode());
        assertEquals(400, api("GET", "file", ".git/config.yaml", null).statusCode(), "a hidden segment");
        assertEquals(400, api("GET", "file", "notes.txt", null).statusCode(), "only the files the editor edits");
        assertEquals(400, api("PUT", "file", "run.sh", "x").statusCode());
        assertEquals(400, api("GET", "file", "", null).statusCode());
        assertEquals(400, api("GET", "list", "../outside", null).statusCode());
    }

    @Test
    void saysWhichEntriesAreLinksSoThatTheEditorDoesNotFollowThemWhenItReadsManifestsRecursively() throws Exception {
        try {
            Files.createSymbolicLink(folder.resolve("manifests/loop"), folder.resolve("manifests"));
        } catch (UnsupportedOperationException | java.io.IOException e) {
            return; // no symbolic links here
        }
        val body = api("GET", "list", "manifests", null).body();
        assertTrue(body.contains("\"name\":\"loop\",\"kind\":\"directory\",\"link\":true"), body);
        assertFalse(
            body.contains("\"name\":\"app.yaml\",\"kind\":\"file\",\"link\""),
            "a file that is not a link says nothing of links"
        );
    }

    @Test
    void doesNotFollowALinkOutOfTheFolder() throws Exception {
        try {
            Files.createSymbolicLink(folder.resolve("manifests/link"), outside);
            Files.createSymbolicLink(folder.resolve("manifests/leak.yaml"), outside.resolve("secret.yaml"));
        } catch (UnsupportedOperationException | java.io.IOException e) {
            return; // no symbolic links here
        }
        assertEquals(403, api("GET", "file", "manifests/leak.yaml", null).statusCode());
        assertEquals(403, api("PUT", "file", "manifests/link/new.yaml", "x: 1").statusCode());
        assertFalse(Files.exists(outside.resolve("new.yaml")));
        assertEquals(403, api("PUT", "file", "manifests/link/deeper/new.yaml", "x: 1").statusCode());
        assertFalse(Files.exists(outside.resolve("deeper")), "nothing is created through the link");
        assertFalse(api("GET", "list", "manifests", null).body().contains("link"), "a link out is not listed");
    }

    @Test
    void refusesALinkAsAFileEvenWhenItDangles() throws Exception {
        try {
            Files.createSymbolicLink(folder.resolve("manifests/dangling.yaml"), outside.resolve("created.yaml"));
            Files.createSymbolicLink(folder.resolve("manifests/inside.yaml"), folder.resolve("manifests/app.yaml"));
            Files.createSymbolicLink(folder.resolve("manifests/dangling-dir"), outside.resolve("nowhere"));
        } catch (UnsupportedOperationException | java.io.IOException e) {
            return; // no symbolic links here
        }
        assertEquals(403, api("PUT", "file", "manifests/dangling.yaml", "x: 1").statusCode());
        assertFalse(Files.exists(outside.resolve("created.yaml")), "nothing is written through the dangling link");
        assertEquals(403, api("GET", "file", "manifests/dangling.yaml", null).statusCode());
        assertEquals(403, api("DELETE", "file", "manifests/dangling.yaml", null).statusCode());
        assertTrue(Files.isSymbolicLink(folder.resolve("manifests/dangling.yaml")), "the link is left alone");
        assertEquals(403, api("PUT", "file", "manifests/inside.yaml", "x: 1").statusCode(), "even inside the folder");
        assertEquals("header: {kind: person}\n", readQuietly("manifests/app.yaml"));
        assertEquals(403, api("PUT", "file", "manifests/dangling-dir/new.yaml", "x: 1").statusCode());
        assertFalse(Files.exists(outside.resolve("nowhere")), "no directory is created through a dangling link");
    }

    @Test
    void writesAtomicallyAndLeavesNoTemporaryFile() throws Exception {
        assertEquals(200, api("PUT", "file", "manifests/app.yaml", "a: 1\n").statusCode());
        assertEquals(201, api("PUT", "file", "manifests/other.yaml", "b: 2\n").statusCode());
        try (val stream = Files.list(folder.resolve("manifests"))) {
            assertEquals(2, stream.count(), "app.yaml and other.yaml only");
        }
    }

    @Test
    void refusesABodyThatIsTooLargeOrNotUtf8() throws Exception {
        editorHttpServer.stop(running);
        running = editorHttpServer.start("127.0.0.1", 0, folder.resolve(".archicode.yaml"), Set.of(), 16);
        assertEquals(201, api("PUT", "file", "manifests/small.yaml", "a".repeat(16)).statusCode(), "at the limit");
        assertEquals(413, api("PUT", "file", "manifests/big.yaml", "a".repeat(17)).statusCode(), "by its length");
        val chunked = HttpRequest.newBuilder(URI.create(base() + "/api/fs/file?path=manifests/big.yaml"))
            .header(EditorHttpServer.TOKEN_HEADER, running.token())
            .PUT(HttpRequest.BodyPublishers.ofInputStream(() -> new ByteArrayInputStream(new byte[17])))
            .build();
        assertEquals(413, client.send(chunked, HttpResponse.BodyHandlers.ofString()).statusCode(), "without a length");
        assertFalse(Files.exists(folder.resolve("manifests/big.yaml")));

        val request = HttpRequest.newBuilder(URI.create(base() + "/api/fs/file?path=manifests/app.yaml"))
            .header(EditorHttpServer.TOKEN_HEADER, running.token())
            .PUT(HttpRequest.BodyPublishers.ofByteArray(new byte[] { 'a', ':', ' ', (byte) 0xE9, '\n' })) // latin-1 é
            .build();
        assertEquals(400, client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        assertEquals("header: {kind: person}\n", readQuietly("manifests/app.yaml"), "nothing was written");
        assertEquals(200, api("PUT", "file", "manifests/app.yaml", "name: é\n").statusCode());
        assertEquals("name: é\n", readQuietly("manifests/app.yaml"));
        assertTrue(
            api("GET", "file", "manifests/app.yaml", null)
                .headers()
                .firstValue("Content-Type")
                .orElse("")
                .contains("utf-8")
        );
    }

    @Test
    void answersABadRequestWithoutLeakingThePathOfTheServer() throws Exception {
        val token = EditorHttpServer.TOKEN_HEADER + ": " + running.token() + "\r\n";
        assertEquals(400, status(rawGet("/api/fs/file?path=%zz", "127.0.0.1", token)), "malformed escape");
        assertEquals(400, status(rawGet("/api/fs/list?path=%", "127.0.0.1", token)));

        Files.createDirectories(folder.resolve("manifests/dir.yaml"));
        val directory = api("PUT", "file", "manifests/dir.yaml", "x: 1");
        assertEquals(409, directory.statusCode(), "a directory is in the way");
        val parent = api("PUT", "file", "manifests/app.yaml/deeper/new.yaml", "x: 1");
        assertEquals(409, parent.statusCode(), "a file is where a directory should be");
        assertEquals(409, api("PUT", "file", "manifests/app.yaml/new.yaml", "x: 1").statusCode());
        for (val response : new HttpResponse<?>[] { directory, parent }) {
            assertFalse(String.valueOf(response.body()).contains(folder.toString()), "no absolute path");
        }
    }

    @SneakyThrows
    private String readQuietly(String relative) {
        return Files.readString(folder.resolve(relative));
    }

    /** A request with the Host header of our choice, which the JDK client does not allow. */
    @SneakyThrows
    private String rawGet(String path, String host) {
        return rawGet(path, host, "");
    }

    @SneakyThrows
    private String rawGet(String path, String host, String extraHeaders) {
        try (val socket = new Socket("127.0.0.1", running.server().getAddress().getPort())) {
            socket
                .getOutputStream()
                .write(
                    (
                        "GET " +
                        path +
                        " HTTP/1.1\r\nHost: " +
                        host +
                        "\r\n" +
                        extraHeaders +
                        "Connection: close\r\n\r\n"
                    ).getBytes(StandardCharsets.UTF_8)
                );
            socket.getOutputStream().flush();
            val buffer = new ByteArrayOutputStream();
            socket.getInputStream().transferTo(buffer);
            return buffer.toString(StandardCharsets.UTF_8);
        }
    }

    private int status(String rawResponse) {
        return Integer.parseInt(rawResponse.split(" ")[1]);
    }

    @Test
    void refusesAMethodThatTheRouteDoesNotTake() {
        assertEquals(405, call("POST", "/?token=" + running.token(), "x", null, null).statusCode());
        assertEquals("method not allowed", call("POST", "/?token=" + running.token(), "x", null, null).body());
        assertEquals("method not allowed", api("POST", "info", "", "x").body());
        assertEquals("method not allowed", api("PUT", "list", "", "x").body());
        val file = api("POST", "file", "manifests/app.yaml", "x: 1");
        assertEquals(405, file.statusCode());
        assertEquals("method not allowed", file.body());
        assertEquals("header: {kind: person}\n", readQuietly("manifests/app.yaml"), "nothing was written");
    }

    @Test
    void saysWhichRouteIsUnknown() {
        val response = call("GET", "/api/fs/nothing?path=a", null, running.token(), null);
        assertEquals(404, response.statusCode());
        assertEquals("unknown route: nothing", response.body());
        assertEquals(404, call("GET", "/api/fs/", null, running.token(), null).statusCode());
    }

    @Test
    void answersAnEmptyFileWithAnEmptyBody() throws Exception {
        Files.writeString(folder.resolve("manifests/empty.yaml"), "");
        val response = api("GET", "file", "manifests/empty.yaml", null);
        assertEquals(200, response.statusCode());
        assertEquals("", response.body());
        assertTrue(response.headers().firstValue(EditorHttpServer.MODIFIED_HEADER).isPresent());

        // and it takes an empty body as a file
        assertEquals(201, api("PUT", "file", "manifests/created-empty.yaml", "").statusCode());
        assertEquals("", readQuietly("manifests/created-empty.yaml"));
    }

    @Test
    void failsWithoutSayingWhyWhenTheFileCannotBeRead() throws Exception {
        val locked = folder.resolve("manifests/locked.yaml");
        Files.writeString(locked, "secret: true\n");
        locked.toFile().setReadable(false, false);
        try {
            Assumptions.assumeFalse(Files.isReadable(locked), "this user reads a file whatever its mode");
            val response = api("GET", "file", "manifests/locked.yaml", null);
            assertEquals(500, response.statusCode());
            assertEquals("the editor server failed, see its log", response.body());
            assertFalse(response.body().contains(folder.toString()), "no absolute path");
        } finally {
            locked.toFile().setReadable(true, false);
        }
    }

    /** The request of the page and the answers to it, shared with the tests of the page. */
    private static final Path CALM_CASES = Path.of("src/test/javascript/viewpoint-kernel/calm-export-cases.json");

    /** One system with no description, which the export tells: the smallest workspace that loses something. */
    private static final Map<String, String> WITH_A_LOSS = Map.of(
        ".archicode.yaml",
        "application:\n  elements:\n    - { kind: system, id: shop }\n"
    );

    /** Two plateaus whose dates run against their tree: the load says it, before the export says anything. */
    private static final String PLATEAU_A = """
    header: { kind: "archicode.morin.io/plateau", version: "1" }
    content: { id: a, horizon: "2028-01-01" }
    """;

    private static final String PLATEAU_C = """
    header: { kind: "archicode.morin.io/plateau", version: "1" }
    content: { id: c, horizon: "2027-01-01", override: a }
    """;

    /** The served folder holds these files and nothing else: the export reads the disk when it is asked. */
    @SneakyThrows
    private void holds(Map<String, String> files) {
        try (val paths = Files.walk(folder)) {
            for (val path : paths.sorted(Comparator.reverseOrder()).toList()) {
                if (!path.equals(folder)) Files.delete(path);
            }
        }
        for (val file : files.entrySet()) {
            val path = folder.resolve(file.getKey());
            Files.createDirectories(path.getParent());
            Files.writeString(path, file.getValue());
        }
    }

    /** The export as the page of this server asks for it. */
    private HttpResponse<String> exportCalm() {
        return call("POST", "/api/fs/export-calm", null, running.token(), base());
    }

    @SneakyThrows
    private static JsonNode json(String text) {
        return new ObjectMapper().readTree(text);
    }

    /** Every file below a folder, by its path from there, with its bytes as text. */
    @SneakyThrows
    private static Map<String, String> files(Path root) {
        try (val paths = Files.walk(root)) {
            val files = new TreeMap<String, String>();
            for (val path : paths.filter(Files::isRegularFile).toList()) {
                files.put(root.relativize(path).toString(), Files.readString(path, StandardCharsets.ISO_8859_1));
            }
            return files;
        }
    }

    private CliHarness.Result exportCalmByTheCommand(Path workspaceFolder) {
        return CliHarness.run(
            factory,
            errorOutput,
            "-w",
            workspaceFolder.resolve(".archicode.yaml").toString(),
            "export",
            "calm"
        );
    }

    @Test
    void exportsCalmWithTheFilesAndWarningsOfTheCommand() {
        holds(
            Map.of(
                ".archicode.yaml",
                """
                settings:
                  views:
                    path: drawings
                application:
                  elements:
                    - { kind: system, id: shop, name: Shop, qualifiers: [https], relationships: [{ destination: bank }] }
                    - { kind: system, id: bank, name: Bank, description: Pays }
                views:
                  - { id: all, viewpoint: overview, properties: { element: shop } }
                """,
                "manifests/a.yaml",
                PLATEAU_A,
                "manifests/c.yaml",
                PLATEAU_C
            )
        );
        val copy = folder.resolveSibling("copy");
        TestFolders.copyTree(folder, copy);
        val command = exportCalmByTheCommand(copy);
        assertEquals(0, command.exit(), command.err());

        val response = exportCalm();

        assertEquals(200, response.statusCode(), response.body());
        assertEquals("drawings-calm", json(response.body()).get("folder").asText());
        val sentences = new ArrayList<String>();
        json(response.body())
            .get("warnings")
            .forEach(sentence -> sentences.add("warning: " + sentence.asText()));
        assertEquals(command.err().lines().toList(), sentences);
        assertTrue(sentences.get(0).startsWith("warning: the horizon "), "said by the load: " + sentences);
        assertTrue(sentences.contains("warning: views left out of CALM: 1"), "said by the export: " + sentences);
        assertEquals(files(copy), files(folder), "the same files, byte for byte");
        assertTrue(Files.exists(folder.resolve("drawings-calm/c.architecture.json")));
        assertTrue(Files.exists(folder.resolve("drawings-calm/timeline.json")));
    }

    @Test
    void answersEachCalmExportWithItsOwnSentencesOnly() {
        holds(WITH_A_LOSS);
        warnings.warn("said before the request");
        assertEquals(
            json(
                """
                { "folder": "views-calm", "warnings": [
                  "elements with no description, the name is written in its place: 1",
                  "no description: application `shop`"
                ] }
                """
            ),
            json(exportCalm().body())
        );

        holds(
            Map.of(
                ".archicode.yaml",
                "application:\n  elements:\n    - { kind: system, id: \"\" }\n",
                "manifests/a.yaml",
                PLATEAU_A,
                "manifests/c.yaml",
                PLATEAU_C
            )
        );
        assertEquals(
            json(
                """
                {
                  "warnings": [
                    "the horizon `2027-01-01` of the plateau `c` is earlier than the horizon `2028-01-01` of the plateau it overrides, `a`"
                  ],
                  "errors": ["an element of the application layer has an empty `id`: write one"]
                }
                """
            ),
            json(exportCalm().body())
        );

        holds(
            Map.of(
                ".archicode.yaml",
                "application:\n  elements:\n    - { kind: system, id: shop, description: Sells }\n"
            )
        );
        assertEquals(json("{ \"folder\": \"views-calm\", \"warnings\": [] }"), json(exportCalm().body()));
    }

    @Test
    void refusesACalmExportWithTheErrorOfTheCommand() {
        holds(
            Map.of(
                ".archicode.yaml",
                "",
                "manifests/prod.yaml",
                """
                header: { kind: "archicode.morin.io/environment", version: "1" }
                content: { id: prod, uses: [gone], elements: [{ kind: node, id: vm, applications: [lost] }] }
                """
            )
        );
        val command = exportCalmByTheCommand(folder);
        assertEquals(1, command.exit(), command.err());

        val response = exportCalm();

        assertEquals(422, response.statusCode(), response.body());
        val errors = new ArrayList<String>();
        json(response.body())
            .get("errors")
            .forEach(sentence -> errors.add("error: " + sentence.asText()));
        assertEquals(2, errors.size(), "one for each line: " + errors);
        assertEquals(command.err().lines().toList(), errors);
        assertFalse(json(response.body()).has("folder"), response.body());
        assertFalse(Files.exists(folder.resolve("views-calm")));
    }

    @Test
    void namesAFailureOfTheCalmExportThatNobodyExpected() {
        val broken = Mockito.mock(CalmExportService.class);
        Mockito.when(broken.export(Mockito.any(), Mockito.isNull(), Mockito.any())).thenThrow(
            new IllegalStateException("broken")
        );
        QuarkusMock.installMockForType(broken, CalmExportService.class);

        val response = exportCalm();

        assertEquals(422, response.statusCode(), response.body());
        assertEquals(
            json("{ \"warnings\": [], \"errors\": [\"unexpected java.lang.IllegalStateException: broken\"] }"),
            json(response.body())
        );
    }

    @Test
    void refusesACalmExportNotAskedByThePageOfTheServer() {
        holds(WITH_A_LOSS);
        val route = "/api/fs/export-calm";
        assertEquals(401, call("POST", route, null, null, base()).statusCode(), "no token");
        assertEquals(401, call("POST", route, null, "wrong", base()).statusCode());
        assertEquals(403, call("POST", route, null, running.token(), "https://evil.example").statusCode());
        val read = call("GET", route, null, running.token(), base());
        assertEquals(405, read.statusCode());
        assertEquals("method not allowed", read.body());
        assertFalse(Files.exists(folder.resolve("views-calm")), "nothing was written");
        assertEquals(200, exportCalm().statusCode(), "the request of the page does export this workspace");
    }

    @Test
    void writesNoCalmFileOutsideTheServedFolder() throws Exception {
        holds(
            Map.of(
                ".archicode.yaml",
                "settings:\n  views:\n    path: ../drawings\napplication:\n  elements:\n    - { kind: system, id: shop }\n"
            )
        );
        // named from the folder of the workspace, so that the answer shows the way out
        assertRefusedAsLeavingTheFolder("../drawings-calm/architecture.json");
        assertFalse(Files.exists(folder.resolveSibling("drawings-calm")), "not even the folder");

        holds(WITH_A_LOSS);
        val link = folder.resolve("views-calm");
        // the folder of the export is a link out, then a dangling one, out or in; then one of its files is a link out
        Files.createSymbolicLink(link, outside);
        assertRefusedAsLeavingTheFolder("views-calm/architecture.json");
        Files.delete(link);
        for (val target : new Path[] { outside.resolve("nowhere"), folder.resolve("nowhere") }) {
            Files.createSymbolicLink(link, target);
            assertCalmExportRefused("`views-calm/architecture.json` goes through a link that leads nowhere");
            Files.delete(link);
        }
        Files.createDirectory(link);
        Files.createSymbolicLink(link.resolve("architecture.json"), outside.resolve("secret.yaml"));
        assertRefusedAsLeavingTheFolder("views-calm/architecture.json");

        assertEquals(Map.of("secret.yaml", "secret: true\n"), files(outside));
        assertFalse(Files.exists(outside.resolve("nowhere")));
        assertFalse(Files.exists(folder.resolve("nowhere")));

        // a link that stays inside the folder is written through, as the command does
        holds(WITH_A_LOSS);
        Files.createSymbolicLink(link, Files.createDirectory(folder.resolve("kept")));
        val response = exportCalm();
        assertEquals(200, response.statusCode(), response.body());
        assertEquals("kept", json(response.body()).get("folder").asText());
        assertTrue(Files.exists(folder.resolve("kept/architecture.json")));
    }

    @Test
    @SneakyThrows
    void writesACalmExportOverNoFileOfTheWorkspace() {
        holds(WITH_A_LOSS);
        val workspace = folder.resolve(".archicode.yaml");
        val before = Files.readString(workspace);
        Files.createSymbolicLink(
            Files.createDirectory(folder.resolve("views-calm")).resolve("architecture.json"),
            Path.of("../.archicode.yaml")
        );

        val response = exportCalm();

        assertEquals(422, response.statusCode(), response.body());
        assertEquals(
            json(
                """
                { "warnings": [], "errors": [
                  "`views-calm/architecture.json` is not a file of an earlier export, and would be written over: move it, or write in another folder"
                ] }
                """
            ),
            json(response.body())
        );
        assertEquals(before, Files.readString(workspace));
    }

    private void assertRefusedAsLeavingTheFolder(String file) {
        assertCalmExportRefused("`" + file + "` would be written outside the served folder");
    }

    private void assertCalmExportRefused(String reason) {
        val response = exportCalm();
        assertEquals(422, response.statusCode(), response.body());
        assertEquals(
            json(
                "{ \"warnings\": [], \"errors\": [\"" +
                    reason +
                    ": change `settings.views.path` or remove the link\"] }"
            ),
            json(response.body())
        );
    }

    @Test
    void answersACalmExportAsTheSharedCaseSays() throws Exception {
        val shared = json(Files.readString(CALM_CASES));
        val request = shared.get("request");
        assertFalse(shared.get("cases").isEmpty());
        for (val testCase : shared.get("cases")) {
            val id = testCase.get("id").asText();
            val files = new TreeMap<String, String>();
            testCase
                .get("files")
                .properties()
                .forEach(file -> files.put(file.getKey(), file.getValue().asText()));
            holds(files);

            val response = call(
                request.get("method").asText(),
                request.get("path").asText(),
                null,
                running.token(),
                base()
            );

            assertEquals(testCase.get("status").asInt(), response.statusCode(), id + ": " + response.body());
            assertEquals(testCase.get("body"), json(response.body()), id);
        }
    }

    private static final Path SAMPLE = EditorFiles.SAMPLES.resolve("brightcart.yaml");

    @SneakyThrows
    private HttpResponse<byte[]> sample(String path, String token) {
        val builder = HttpRequest.newBuilder(URI.create(base() + path));
        if (token != null) builder.header(EditorHttpServer.TOKEN_HEADER, token);
        return client.send(builder.GET().build(), HttpResponse.BodyHandlers.ofByteArray());
    }

    /** The body of a raw response: what follows the blank line after its headers. */
    private static String bodyOf(String rawResponse) {
        return rawResponse.substring(rawResponse.indexOf("\r\n\r\n") + 4);
    }

    @SneakyThrows
    @Test
    void servesTheSampleWithTheTokenHeader() {
        val response = sample("/samples/brightcart.yaml", running.token());
        assertEquals(200, response.statusCode());
        assertArrayEquals(EditorFiles.bytes(SAMPLE), response.body(), "the bytes of the resource, as built");
        assertEquals("text/yaml; charset=utf-8", response.headers().firstValue("Content-Type").orElse(""));
        assertEquals("no-store", response.headers().firstValue("Cache-Control").orElse(""));
        assertEquals("nosniff", response.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertFalse(response.headers().firstValue("Set-Cookie").isPresent(), "only the page sets the session");
    }

    @SneakyThrows
    @Test
    void servesTheModelOfArchiCodeAsAnotherSample() {
        val response = sample("/samples/archicode.yaml", running.token());
        assertEquals(200, response.statusCode());
        assertArrayEquals(
            EditorFiles.bytes(EditorFiles.SAMPLES.resolve("archicode.yaml")),
            response.body(),
            "the bytes of the resource, as built"
        );
        assertEquals(
            403,
            sample("/samples/archicode.yaml", null).statusCode(),
            "the token is wanted as for the other sample"
        );
    }

    @SneakyThrows
    @Test
    void servesTheSampleWithTheSessionCookie() {
        val cookie = "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=" + running.token() + "\r\n";
        val raw = rawGet("/samples/brightcart.yaml", "127.0.0.1", cookie);
        assertEquals(200, status(raw));
        assertEquals(EditorFiles.text(SAMPLE), bodyOf(raw));
        assertFalse(raw.toLowerCase(Locale.ROOT).contains("set-cookie"), "the cookie is not set again");
    }

    @Test
    void doesNotServeTheSampleWithoutAProof() {
        assertEquals(403, sample("/samples/brightcart.yaml", null).statusCode(), "no header, no cookie");
        assertEquals(403, sample("/samples/brightcart.yaml", "wrong").statusCode());
        assertEquals(403, sample("/samples/brightcart.yaml", "").statusCode());
        assertEquals(
            403,
            status(rawGet("/samples/brightcart.yaml?token=" + running.token(), "127.0.0.1")),
            "the query token is the page's first request only"
        );
        assertEquals(
            403,
            status(
                rawGet(
                    "/samples/brightcart.yaml",
                    "127.0.0.1",
                    "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=wrong\r\n"
                )
            )
        );
        assertEquals(
            403,
            status(rawGet("/samples/brightcart.yaml", "127.0.0.1", "Cookie: other=" + running.token() + "\r\n"))
        );
        val refused = new String(sample("/samples/brightcart.yaml", null).body(), StandardCharsets.UTF_8);
        assertFalse(refused.contains("--- # file:"), "a refusal says nothing of the sample");
    }

    @Test
    void doesNotServeTheSampleToAHostThatIsNotAllowed() {
        val header = EditorHttpServer.TOKEN_HEADER + ": " + running.token() + "\r\n";
        val cookie = "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=" + running.token() + "\r\n";
        assertEquals(403, status(rawGet("/samples/brightcart.yaml", "attacker.example", header)));
        assertEquals(403, status(rawGet("/samples/brightcart.yaml", "attacker.example:48080", cookie)));
        assertEquals(200, status(rawGet("/samples/brightcart.yaml", "localhost:48080", header)));
        assertEquals(200, status(rawGet("/samples/brightcart.yaml", "[::1]:48080", header)));
    }

    @Test
    void takesOnlyGetOnTheSample() {
        for (val method : new String[] { "POST", "PUT", "DELETE" }) {
            val builder = HttpRequest.newBuilder(URI.create(base() + "/samples/brightcart.yaml"))
                .header(EditorHttpServer.TOKEN_HEADER, running.token())
                .method(method, HttpRequest.BodyPublishers.ofString("x"));
            val response = send(builder.build());
            assertEquals(405, response.statusCode(), method);
            assertEquals("method not allowed", response.body(), method);
        }
        assertTrue(Files.exists(SAMPLE), "nothing was written over the resource");
    }

    @SneakyThrows
    private HttpResponse<String> send(HttpRequest request) {
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void answers404ForAnyOtherPathUnderSamples() {
        val header = EditorHttpServer.TOKEN_HEADER + ": " + running.token() + "\r\n";
        for (val path : new String[] {
            "/samples/other.yaml",
            "/samples/",
            "/samples",
            "/samples/brightcart.yaml/",
            "/samples/brightcart.yml",
            "/samples/Brightcart.yaml",
            "/samples/notes.txt",
            "/samples/.archicode.yaml",
            "/samples/manifests/app.yaml",
            "/samples/../application.properties",
            "/samples/%2e%2e/application.properties",
            "/samples/..%2fapplication.properties",
            "/samples/brightcart.yaml/../../application.properties",
            "/samples/%00brightcart.yaml"
        }) {
            val status = status(rawGet(path, "127.0.0.1", header));
            assertTrue(status == 404, path + " answered " + status);
        }
        assertEquals(404, call("GET", "/samples/other.yaml", null, running.token(), null).statusCode());
        assertEquals("not found", call("GET", "/samples/other.yaml", null, running.token(), null).body());
    }

    @Test
    void leavesThePageAndTheApiAsTheyWere() {
        assertEquals(404, call("GET", "/samples", null, null, null).statusCode(), "the root still knows no such page");
        assertEquals(
            404,
            call("GET", "/api/fs/samples/brightcart.yaml", null, running.token(), null).statusCode(),
            "the API has no sample route"
        );
    }

    private static final Path CODEMIRROR = EditorFiles.ASSETS.resolve("codemirror.js");
    private static final Path ELK = EditorFiles.ASSETS.resolve("elk.js");
    private static final Path KERNEL = EditorFiles.ASSETS.resolve("viewpoint_kernel.js");

    @SneakyThrows
    @Test
    void servesTheAssetsWithTheTokenHeader() {
        val types = Map.of(
            "/assets/codemirror.js",
            "text/javascript; charset=utf-8",
            "/assets/elk.js",
            "text/javascript; charset=utf-8",
            "/assets/viewpoint_kernel.js",
            "text/javascript; charset=utf-8"
        );
        val files = Map.of(
            "/assets/codemirror.js",
            CODEMIRROR,
            "/assets/elk.js",
            ELK,
            "/assets/viewpoint_kernel.js",
            KERNEL
        );
        for (val entry : files.entrySet()) {
            val response = sample(entry.getKey(), running.token());
            assertEquals(200, response.statusCode(), entry.getKey());
            assertArrayEquals(EditorFiles.bytes(entry.getValue()), response.body(), "the bytes, as built");
            assertEquals(types.get(entry.getKey()), response.headers().firstValue("Content-Type").orElse(""));
            assertEquals("no-store", response.headers().firstValue("Cache-Control").orElse(""));
            assertEquals("nosniff", response.headers().firstValue("X-Content-Type-Options").orElse(""));
            assertFalse(response.headers().firstValue("Set-Cookie").isPresent(), "only the page sets the session");
        }
        assertEquals(200, sample("/assets/elk.js?v=abc123", running.token()).statusCode(), "the query is ignored");
        assertEquals(
            200,
            sample("/assets/viewpoint_kernel.js?v=abc123", running.token()).statusCode(),
            "the query is ignored"
        );
    }

    @SneakyThrows
    @Test
    void servesTheAssetsWithTheSessionCookie() {
        val cookie = "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=" + running.token() + "\r\n";
        val raw = rawGet("/assets/elk.js", "127.0.0.1", cookie);
        assertEquals(200, status(raw));
        assertEquals(Files.readString(ELK, StandardCharsets.UTF_8), bodyOf(raw));
    }

    @Test
    void holdsThreeAssets() {
        assertEquals(Set.of("codemirror.js", "elk.js", "viewpoint_kernel.js"), EditorHttpServer.ASSETS.keySet());
        assertEquals(
            "text/javascript; charset=utf-8",
            EditorHttpServer.ASSETS.get("viewpoint_kernel.js").contentType()
        );
    }

    @Test
    void doesNotServeTheKernelWithoutAProof() {
        assertEquals(403, sample("/assets/viewpoint_kernel.js", null).statusCode());
        assertEquals(403, sample("/assets/viewpoint_kernel.js", "wrong").statusCode());
    }

    @Test
    void doesNotServeAnAssetWithoutAProof() {
        assertEquals(403, sample("/assets/elk.js", null).statusCode(), "no header, no cookie");
        assertEquals(403, sample("/assets/elk.js", "wrong").statusCode());
        assertEquals(403, sample("/assets/elk.js", "").statusCode());
        assertEquals(403, status(rawGet("/assets/elk.js?token=" + running.token(), "127.0.0.1")), "not in the query");
        assertEquals(
            403,
            status(rawGet("/assets/elk.js", "127.0.0.1", "Cookie: " + EditorHttpServer.SESSION_COOKIE + "=wrong\r\n"))
        );
    }

    @Test
    void doesNotServeAnAssetToAHostThatIsNotAllowed() {
        val header = EditorHttpServer.TOKEN_HEADER + ": " + running.token() + "\r\n";
        assertEquals(403, status(rawGet("/assets/elk.js", "attacker.example", header)));
        assertEquals(403, status(rawGet("/assets/nothing.js", "attacker.example", header)), "the host comes first");
        assertEquals(200, status(rawGet("/assets/elk.js", "localhost:48080", header)));
    }

    @Test
    void takesOnlyGetOnTheAssets() {
        for (val method : new String[] { "POST", "PUT", "DELETE" }) {
            val builder = HttpRequest.newBuilder(URI.create(base() + "/assets/elk.js"))
                .header(EditorHttpServer.TOKEN_HEADER, running.token())
                .method(method, HttpRequest.BodyPublishers.ofString("x"));
            val response = send(builder.build());
            assertEquals(405, response.statusCode(), method);
            assertEquals("method not allowed", response.body(), method);
        }
    }

    @Test
    void answers404ForAnyOtherPathUnderAssets() {
        val header = EditorHttpServer.TOKEN_HEADER + ": " + running.token() + "\r\n";
        for (val path : new String[] {
            "/assets",
            "/assets/",
            "/assets/elk.js/",
            "/assets/ELK.js",
            "/assets/elk.mjs",
            "/assets/elk.wasm",
            "/assets/viewpoint_kernel.js/",
            "/assets/viewpoint_kernel.js.map",
            "/assets/viewpoint_kernel.wasm",
            "/assets/THIRD-PARTY-NOTICES.txt",
            "/assets/../standalone.html",
            "/assets/%2e%2e/standalone.html",
            "/assets/..%2fstandalone.html",
            "/assets/elk.js/../../application.properties",
            "/assets/%00elk.js",
            "/assets/other.js"
        }) {
            val status = status(rawGet(path, "127.0.0.1", header));
            assertTrue(status == 404, path + " answered " + status);
        }
        assertEquals("not found", call("GET", "/assets/other.js", null, running.token(), null).body());
        assertEquals(404, call("GET", "/assets/other.js", null, null, null).statusCode(), "the name is checked first");
    }
}
