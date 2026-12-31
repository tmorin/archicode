package io.morin.archicode.cli;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.MapperFactory;
import io.morin.archicode.MapperFormat;
import io.morin.archicode.Warnings;
import io.morin.archicode.export.CalmExportService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * The local HTTP server behind {@code editor serve}: it serves the standalone editor ({@code standalone.html}) and
 * gives it the folder of the workspace, so that the page opens it by itself, in any browser, without the File System
 * Access API.
 * <p>
 * Routes:
 * <ul>
 *   <li>{@code GET /?token=} — the editor, with the token of this server in a {@code <meta name="archicode-server">};
 *       refused (403) without the right {@code token}, which {@code editor serve} prints in the URL to open. The page
 *       is also given in a {@code archicode-session} cookie, which lets a reload in (the page removes the token from
 *       the address bar); the cookie opens {@code GET /} only, never the API.</li>
 *   <li>{@code GET /api/fs/info} — the name of the folder served.</li>
 *   <li>{@code GET /api/fs/list?path=} — the entries of a directory of the folder ({@code name}, {@code kind}, and {@code link} when the entry is a symbolic link).</li>
 *   <li>{@code GET|PUT|DELETE /api/fs/file?path=} — read (with its last modification time in
 *       {@code X-ArchiCode-Modified}), write (parents are created) or delete a {@code .yaml}, {@code .yml} or
 *       {@code .json} file of the folder. A file is UTF-8, as GET declares it; PUT refuses (400) a body that is not
 *       valid UTF-8, caps it at {@value #MAX_BODY_BYTES} bytes (413), and replaces the file atomically.</li>
 *   <li>{@code POST /api/fs/export-calm} (no body) — {@code archicode export calm} with no option, on the workspace of
 *       this server ({@link CalmExportService}). 200 answers {@code {"folder", "warnings"}}, {@code folder} being where
 *       the files went, relative to the folder served; a failed export answers 422 {@code {"warnings", "errors"}}. The
 *       sentences are those of the command line, without {@code warning:} or {@code error:}, in its order. Unlike the
 *       command, it refuses, writing nothing, an export that would put a file outside the folder.</li>
 *   <li>{@code GET /samples/brightcart.yaml} — the sample of the hosted editor, the bundle of Brightcart (and
 *       {@code GET /samples/archicode.yaml}, the bundle of the model of ArchiCode), a resource of
 *       the application (UTF-8, {@code text/yaml}). The routes under {@code /samples/} are a table of two entries
 *       ({@link #SAMPLES}): any other path there is 404, and a request never names a resource. It has the {@code Host}
 *       check of the page and wants the token in the header or the session cookie, never in the query (403).</li>
 *   <li>{@code GET /assets/codemirror.js}, {@code GET /assets/elk.js} and {@code GET /assets/viewpoint_kernel.js} —
 *       the two libraries and the kernel (the script that holds its WebAssembly as base64) the editor page loads beside itself,
 *       resources of the application, three classic scripts ({@code text/javascript; charset=utf-8}) so that a page opened
 *       from a disk loads them too. The routes
 *       under {@code /assets/} are a table of three entries ({@link #ASSETS}): any other path there is 404, a query such as
 *       {@code ?v=} is ignored, and a request never names a resource. Same {@code Host} check and same proof as the
 *       samples: the token in the header or the session cookie, never in the query (403).</li>
 * </ul>
 * The API writes to the disk, and this server may listen on every address (that is what a Docker {@code -p} mapping
 * needs), so it does not trust the network: the page and every {@code /api} call must carry the token (a page of
 * another origin cannot read it), the {@code Host} must be a loopback name or one given with {@code --allowed-host} (DNS rebinding),
 * a {@code Origin}, when present, must be the server itself, and a path can neither leave the folder, nor reach a
 * hidden entry, nor go through a symbolic link that leaves it (a file that is itself a link is never reached).
 */
@Slf4j
@ApplicationScoped
public class EditorHttpServer {

    static final String TOKEN_HEADER = "X-ArchiCode-Token";

    /** The time a file was last modified on disk, in milliseconds: how the editor notices a file changed under it. */
    static final String MODIFIED_HEADER = "X-ArchiCode-Modified";

    static final String SESSION_COOKIE = "archicode-session";

    /**
     * The workspace file: hidden, and the one hidden file the API reaches, at the root of the folder and only there (a hidden
     * file in a folder below is the workspace file of another workspace, which the editor never opens).
     */
    static final String WORKSPACE_FILE = ".archicode.yaml";

    private static final String API_PREFIX = "/api/fs/";
    private static final String SAMPLES_PREFIX = "/samples/";
    private static final String ASSETS_PREFIX = "/assets/";

    /**
     * The samples the server gives, by the name after {@code /samples/}: the one table of the route. A request is looked up
     * in it and never used to build a path, so it can name no other resource.
     */
    static final Map<String, String> SAMPLES = Map.of(
        "brightcart.yaml",
        "/editor-webapp/samples/brightcart.yaml",
        "archicode.yaml",
        "/editor-webapp/samples/archicode.yaml"
    );

    /** A resource of the application the server gives, and the type it declares. */
    record Asset(String resource, String contentType) {}

    /**
     * The assets the server gives, by the name after {@code /assets/}: the one table of the route. A request is looked up
     * in it and never used to build a path, so it can name no other resource.
     */
    static final Map<String, Asset> ASSETS = Map.of(
        "codemirror.js",
        new Asset("/editor-webapp/assets/codemirror.js", "text/javascript; charset=utf-8"),
        "elk.js",
        new Asset("/editor-webapp/assets/elk.js", "text/javascript; charset=utf-8"),
        "viewpoint_kernel.js",
        new Asset("/editor-webapp/assets/viewpoint_kernel.js", "text/javascript; charset=utf-8")
    );

    private static final String SAMPLE_TYPE = "text/yaml; charset=utf-8";

    private static final String WEBAPP_RESOURCE = "/editor-webapp/standalone.html";
    private static final String TOKEN_MARKER = "<head>";
    private static final String VERSION_MARKER = "<meta name=\"archicode-version\" content=\"dev\">";
    private static final Set<String> LOOPBACK_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]");
    private static final Set<String> EDITABLE_EXTENSIONS = Set.of("yaml", "yml", "json");
    private static final int HANDLER_THREADS = 4;
    static final int MAX_BODY_BYTES = 10 * 1024 * 1024;

    /** One write at a time: a PUT, a DELETE or an export never interleaves with another. */
    private final Object writeLock = new Object();

    @Inject
    MapperFactory mapperFactory;

    @Inject
    CalmExportService calmExportService;

    @Inject
    Warnings warnings;

    /** The release of this ArchiCode, which the editor shows in its help. */
    @ConfigProperty(name = "quarkus.application.version", defaultValue = "dev")
    String version;

    /**
     * Start the server.
     *
     * @param host              the address to bind to
     * @param port              the port to bind to (0 for an ephemeral port, used by tests)
     * @param workspaceFilePath the workspace file; its folder is the one the editor opens
     * @param allowedHosts      host names, besides the loopback ones, a request may be addressed to
     * @return the started, already-bound {@link Running} server
     */
    public Running start(
        @NonNull String host,
        int port,
        @NonNull Path workspaceFilePath,
        @NonNull Set<String> allowedHosts
    ) {
        return start(host, port, workspaceFilePath, allowedHosts, MAX_BODY_BYTES);
    }

    @SneakyThrows
    Running start(
        @NonNull String host,
        int port,
        @NonNull Path workspaceFilePath,
        @NonNull Set<String> allowedHosts,
        int maxBodyBytes
    ) {
        // the path `export calm` hands to the export
        val workspace = workspaceFilePath.toAbsolutePath();
        val root = workspace.getParent().toRealPath();
        val token = newToken();
        val hosts = new HashSet<>(LOOPBACK_HOSTS);
        allowedHosts.stream().map(EditorHttpServer::normalizeHost).forEach(hosts::add);

        val server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.setExecutor(Executors.newFixedThreadPool(HANDLER_THREADS));
        server.createContext("/", exchange -> handleRoot(exchange, token, hosts));
        server.createContext(API_PREFIX, exchange -> handleApi(exchange, root, workspace, token, hosts, maxBodyBytes));
        server.createContext(SAMPLES_PREFIX, exchange ->
            handleStatic(exchange, token, hosts, SAMPLES_PREFIX, name -> sampleOf(SAMPLES.get(name)))
        );
        server.createContext(ASSETS_PREFIX, exchange ->
            handleStatic(exchange, token, hosts, ASSETS_PREFIX, ASSETS::get)
        );
        server.start();
        if (log.isInfoEnabled()) {
            log.info("editor http server listening on {}:{}", host, server.getAddress().getPort());
        }
        return new Running(server, token);
    }

    /** A started server and the token its pages carry. */
    public record Running(HttpServer server, String token) {}

    /** Stop the server, releasing its port immediately and shutting down its handler pool. */
    public void stop(@NonNull Running running) {
        running.server().stop(0);
        // shutdownNow, not close: the handlers are cut short, close would wait for them
        if (running.server().getExecutor() instanceof ExecutorService) {
            ((ExecutorService) running.server().getExecutor()).shutdownNow();
        }
    }

    private static String newToken() {
        val bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @SneakyThrows
    private void handleRoot(HttpExchange exchange, String token, Set<String> hosts) {
        try {
            if (!hostAllowed(exchange, hosts)) {
                text(exchange, 403, "this host name is not allowed: start the server with --allowed-host to serve it");
                return;
            }
            val path = exchange.getRequestURI().getPath();
            if ("/favicon.ico".equals(path)) {
                // a browser asks for it on its own, without the token: no icon, and no 404 in its console
                if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    write(exchange, 204, "image/x-icon", new byte[0]);
                } else {
                    text(exchange, 405, "method not allowed");
                }
                return;
            }
            if (!"/".equals(path) && !"/index.html".equals(path)) {
                text(exchange, 404, "not found");
                return;
            }
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                text(exchange, 405, "method not allowed");
                return;
            }
            val fromQuery = tokenEquals(query(exchange).get("token"), token);
            if (!fromQuery && !tokenEquals(sessionCookie(exchange), token)) {
                text(exchange, 403, "open the URL printed by archicode editor serve");
                return;
            }
            try (val stream = getClass().getResourceAsStream(WEBAPP_RESOURCE)) {
                if (stream == null) {
                    text(exchange, 500, "the editor is missing from the classpath: " + WEBAPP_RESOURCE);
                    return;
                }
                val html = new String(stream.readAllBytes(), StandardCharsets.UTF_8).replace(
                    VERSION_MARKER,
                    "<meta name=\"archicode-version\" content=\"" + version + "\">"
                );
                val meta = TOKEN_MARKER + "<meta name=\"archicode-server\" content=\"" + token + "\">";
                val index = html.indexOf(TOKEN_MARKER);
                val served =
                    index < 0 ? html : html.substring(0, index) + meta + html.substring(index + TOKEN_MARKER.length());
                val headers = exchange.getResponseHeaders();
                headers.set("Cache-Control", "no-store");
                headers.set("Referrer-Policy", "no-referrer");
                headers.set("X-Content-Type-Options", "nosniff");
                // the page drops the token from the address bar: a reload or a bookmark is let in by this cookie
                if (fromQuery) {
                    headers.set("Set-Cookie", SESSION_COOKIE + "=" + token + "; HttpOnly; SameSite=Strict; Path=/");
                }
                write(exchange, 200, "text/html; charset=utf-8", served.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            fail(exchange, e);
        }
    }

    private static Asset sampleOf(String resource) {
        return resource == null ? null : new Asset(resource, SAMPLE_TYPE);
    }

    /**
     * {@code GET <prefix><name>}: a sample or an asset, for the page that holds the token or its cookie. The name is a key
     * of the lookup, never a path.
     */
    @SneakyThrows
    private void handleStatic(
        HttpExchange exchange,
        String token,
        Set<String> hosts,
        String prefix,
        Function<String, Asset> lookup
    ) {
        try {
            if (!hostAllowed(exchange, hosts)) {
                text(exchange, 403, "this host name is not allowed: start the server with --allowed-host to serve it");
                return;
            }
            val asset = lookup.apply(exchange.getRequestURI().getPath().substring(prefix.length()));
            if (asset == null) {
                text(exchange, 404, "not found");
                return;
            }
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                text(exchange, 405, "method not allowed");
                return;
            }
            val header = exchange.getRequestHeaders().getFirst(TOKEN_HEADER);
            if (!tokenEquals(header, token) && !tokenEquals(sessionCookie(exchange), token)) {
                text(exchange, 403, "missing or wrong token: reload the page served by this server");
                return;
            }
            try (val stream = getClass().getResourceAsStream(asset.resource())) {
                if (stream == null) {
                    text(exchange, 500, "the resource is missing from the classpath: " + asset.resource());
                    return;
                }
                val headers = exchange.getResponseHeaders();
                headers.set("Cache-Control", "no-store");
                headers.set("X-Content-Type-Options", "nosniff");
                write(exchange, 200, asset.contentType(), stream.readAllBytes());
            }
        } catch (Exception e) {
            fail(exchange, e);
        }
    }

    /** The value of the session cookie, if the request has one. */
    private static String sessionCookie(HttpExchange exchange) {
        val headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) return null;
        for (val header : headers) {
            for (val cookie : header.split(";")) {
                val pair = cookie.trim();
                if (pair.startsWith(SESSION_COOKIE + "=")) return pair.substring(SESSION_COOKIE.length() + 1);
            }
        }
        return null;
    }

    private static boolean tokenEquals(String given, String token) {
        return (
            given != null &&
            MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))
        );
    }

    /** Answer an error, unless the response is already started: the connection is then all that is left to close. */
    @SneakyThrows
    private void fail(HttpExchange exchange, Exception e) {
        val started = exchange.getResponseCode() != -1;
        if (e instanceof Refusal refusal) {
            if (!started) text(exchange, refusal.status, refusal.getMessage());
            return;
        }
        if (log.isErrorEnabled()) {
            log.error("the editor server failed on {}", exchange.getRequestURI().getRawPath(), e);
        }
        if (!started) text(exchange, 500, "the editor server failed, see its log");
    }

    @SneakyThrows
    private void handleApi(
        HttpExchange exchange,
        Path root,
        Path workspace,
        String token,
        Set<String> hosts,
        int maxBodyBytes
    ) {
        try {
            if (!hostAllowed(exchange, hosts)) {
                text(exchange, 403, "this host name is not allowed: start the server with --allowed-host to serve it");
                return;
            }
            if (!originAllowed(exchange)) {
                text(exchange, 403, "cross-origin requests are not accepted");
                return;
            }
            if (!tokenEquals(exchange.getRequestHeaders().getFirst(TOKEN_HEADER), token)) {
                text(exchange, 401, "missing or wrong token: reload the page served by this server");
                return;
            }
            val route = exchange.getRequestURI().getPath().substring(API_PREFIX.length());
            val method = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
            val query = query(exchange);
            switch (route) {
                case "info" -> {
                    if (!"GET".equals(method)) text(exchange, 405, "method not allowed");
                    else json(exchange, 200, info(root));
                }
                case "list" -> {
                    if (!"GET".equals(method)) text(exchange, 405, "method not allowed");
                    else json(exchange, 200, list(root, query.getOrDefault("path", "")));
                }
                case "file" -> file(exchange, root, method, query.getOrDefault("path", ""), maxBodyBytes);
                case "export-calm" -> {
                    if (!"POST".equals(method)) text(exchange, 405, "method not allowed");
                    else exportCalm(exchange, root, workspace);
                }
                default -> text(exchange, 404, "unknown route: " + route);
            }
        } catch (Exception e) {
            fail(exchange, e);
        }
    }

    private Object info(Path root) {
        val node = JsonNodeFactory.instance.objectNode();
        node.put("folder", String.valueOf(root.getFileName()));
        return node;
    }

    @SneakyThrows
    private Object list(Path root, String relative) {
        val directory = resolve(root, relative, false);
        if (!Files.isDirectory(directory)) {
            throw new Refusal(404, "not a directory: " + relative);
        }
        val entries = JsonNodeFactory.instance.arrayNode();
        try (val stream = Files.list(directory)) {
            val sorted = stream
                .filter(
                    p ->
                        !p.getFileName().toString().startsWith(".") ||
                        (directory.equals(root) && WORKSPACE_FILE.equals(p.getFileName().toString()))
                )
                .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                .toList();
            for (Path entry : sorted) {
                if (!stayInside(root, entry)) continue; // a link out of the folder is not part of it
                val node = entries.addObject();
                node.put("name", entry.getFileName().toString());
                node.put("kind", Files.isDirectory(entry) ? "directory" : "file");
                if (Files.isSymbolicLink(entry)) {
                    node.put("link", true); // the editor does not follow a link to a folder when it reads manifests recursively
                }
            }
        }
        return entries;
    }

    @SneakyThrows
    private void file(HttpExchange exchange, Path root, String method, String relative, int maxBodyBytes) {
        val target = resolve(root, relative, true);
        switch (method) {
            case "GET" -> {
                if (!Files.isRegularFile(target)) throw new Refusal(404, "not found: " + relative);
                exchange
                    .getResponseHeaders()
                    .set(MODIFIED_HEADER, String.valueOf(Files.getLastModifiedTime(target).toMillis()));
                write(exchange, 200, "text/plain; charset=utf-8", Files.readAllBytes(target));
            }
            case "PUT" -> {
                val bytes = body(exchange, maxBodyBytes);
                synchronized (writeLock) {
                    val existed = Files.exists(target);
                    if (Files.isDirectory(target)) throw new Refusal(409, "a directory is in the way: " + relative);
                    try {
                        Files.createDirectories(target.getParent());
                        // the parent now exists: check again that it is still inside the folder
                        if (!stayInside(root, target.getParent())) {
                            throw new Refusal(403, "path leaves the folder: " + relative);
                        }
                        replace(target, bytes);
                    } catch (FileAlreadyExistsException | NotDirectoryException e) {
                        throw new Refusal(409, "a file is in the way: " + relative, e);
                    }
                    text(exchange, existed ? 200 : 201, "ok");
                }
            }
            case "DELETE" -> {
                synchronized (writeLock) {
                    if (!Files.isRegularFile(target)) throw new Refusal(404, "not found: " + relative);
                    Files.delete(target);
                }
                text(exchange, 200, "ok");
            }
            default -> text(exchange, 405, "method not allowed");
        }
    }

    /**
     * The export of the workspace as CALM. It runs under the lock of the writes: no save changes a file while the export
     * reads it, and the warnings are one set for the whole process, so each export empties it and takes its own.
     */
    @SneakyThrows
    private void exportCalm(HttpExchange exchange, Path root, Path workspace) {
        val answer = JsonNodeFactory.instance.objectNode();
        Exception failure = null;
        synchronized (writeLock) {
            warnings.drain();
            try {
                val folder = calmExportService.export(workspace, null, file ->
                    requireExportInside(root, workspace.getParent().normalize(), file)
                );
                answer.put("folder", root.relativize(folder.toRealPath()).toString().replace(File.separatorChar, '/'));
            } catch (Exception e) {
                failure = e;
            } finally {
                val sentences = answer.putArray("warnings");
                warnings.drain().forEach(line -> sentences.add(line.substring(Warnings.PREFIX.length())));
            }
        }
        if (failure != null) {
            val errors = answer.putArray("errors");
            errorsOf(failure).forEach(errors::add);
        }
        json(exchange, failure == null ? 200 : 422, answer);
    }

    /**
     * Refuses a file the export would write outside the folder served: by {@code ..}, an absolute views path or a link. A
     * link that stays inside is written through, as the command does.
     */
    private void requireExportInside(Path root, Path workspaceFolder, Path file) {
        val existing = closestExisting(file);
        if (!stayInside(root, existing)) {
            // a file on another drive has no path from the workspace folder
            val named = file.startsWith(workspaceFolder.getRoot()) ? workspaceFolder.relativize(file) : file;
            throw new ArchiCodeException(
                "`%s` %s: change `settings.views.path` or remove the link",
                named.toString().replace(File.separatorChar, '/'),
                // a dangling link is refused wherever it points, so nothing is said of where that is
                Files.exists(existing)
                    ? "would be written outside the served folder"
                    : "goes through a link that leads nowhere"
            );
        }
    }

    /** The {@code error:} lines the command line prints for a failure, without {@code error:}. */
    private static Stream<String> errorsOf(Exception failure) {
        val message = ErrorOutput.message(failure);
        if (message != null) return message.lines();
        if (log.isErrorEnabled()) {
            log.error("the editor server failed to export the workspace", failure);
        }
        return Stream.of("unexpected " + failure);
    }

    /** The body of a PUT: at most {@code maxBodyBytes} bytes, and valid UTF-8, which is what GET declares. */
    @SneakyThrows
    private byte[] body(HttpExchange exchange, int maxBodyBytes) {
        val declared = exchange.getRequestHeaders().getFirst("Content-Length");
        if (declared != null && declared.trim().matches("\\d+") && Long.parseLong(declared.trim()) > maxBodyBytes) {
            throw new Refusal(413, "the file is larger than " + maxBodyBytes + " bytes");
        }
        val bytes = exchange.getRequestBody().readNBytes(maxBodyBytes + 1);
        if (bytes.length > maxBodyBytes) {
            throw new Refusal(413, "the file is larger than " + maxBodyBytes + " bytes");
        }
        try {
            StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes));
        } catch (CharacterCodingException e) {
            throw new Refusal(400, "the file is not valid UTF-8", e);
        }
        return bytes;
    }

    /** Write next to the target, then move over it: a reader, or a crash, never sees half a file. */
    @SneakyThrows
    private void replace(Path target, byte[] bytes) {
        val temporary = target.resolveSibling(".archicode-" + UUID.randomUUID() + ".tmp");
        try {
            Files.write(temporary, bytes, StandardOpenOption.CREATE_NEW);
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * The path of a request, inside the folder or refused: relative, no {@code ..}, no hidden segment, no link that
     * leaves the folder, and for a file, one of the extensions the editor edits.
     */
    private Path resolve(Path root, String relative, boolean isFile) {
        if (relative.contains("\u0000") || relative.startsWith("/") || relative.contains("\\")) {
            throw new Refusal(400, "invalid path");
        }
        val segments = new ArrayList<String>();
        val named = Arrays.stream(relative.split("/"))
            .filter(x -> !x.isEmpty() && !".".equals(x))
            .toList();
        val isWorkspaceFile = isFile && named.size() == 1 && WORKSPACE_FILE.equals(named.get(0));
        for (String segment : relative.split("/")) {
            if (segment.isEmpty() || ".".equals(segment)) continue;
            if ("..".equals(segment) || (segment.startsWith(".") && !isWorkspaceFile)) {
                throw new Refusal(400, "path is not allowed: " + relative);
            }
            segments.add(segment);
        }
        if (isFile) {
            if (segments.isEmpty()) throw new Refusal(400, "missing file path");
            val name = segments.get(segments.size() - 1);
            val dot = name.lastIndexOf('.');
            val extension = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
            if (!EDITABLE_EXTENSIONS.contains(extension)) {
                throw new Refusal(400, "only .yaml, .yml and .json files can be reached: " + name);
            }
        }
        val target = root.resolve(String.join("/", segments)).normalize();
        val existing = closestExisting(target);
        if (!target.startsWith(root) || !stayInside(root, existing)) {
            throw new Refusal(403, "path leaves the folder: " + relative);
        }
        if (isFile && Files.isSymbolicLink(target)) {
            throw new Refusal(403, "a link is not a file of the folder: " + relative);
        }
        if (!existing.equals(target) && !Files.isDirectory(existing)) {
            throw new Refusal(409, "a file is in the way: " + relative);
        }
        return target;
    }

    /**
     * The closest part of the path that exists (a dangling link does): it decides where a link would take the path, so it
     * is checked before anything is created.
     */
    private static Path closestExisting(Path path) {
        var existing = path;
        while (!Files.exists(existing, LinkOption.NOFOLLOW_LINKS) && existing.getParent() != null) {
            existing = existing.getParent();
        }
        return existing;
    }

    @SneakyThrows
    private boolean stayInside(Path root, Path path) {
        if (!Files.exists(path)) return !Files.isSymbolicLink(path); // a dangling link may be written through
        return path.toRealPath().startsWith(root);
    }

    private boolean hostAllowed(HttpExchange exchange, Set<String> hosts) {
        val header = exchange.getRequestHeaders().getFirst("Host");
        return header != null && hosts.contains(normalizeHost(header));
    }

    /** A host name as compared: lower-case, without its port nor its trailing dot, an IPv6 address in brackets. */
    private static String normalizeHost(String host) {
        val lower = host.trim().toLowerCase(Locale.ROOT);
        val name = lower.startsWith("[")
            ? lower.substring(0, lower.indexOf(']') + 1)
            : lower.replaceFirst(":\\d+$", "");
        return name.endsWith(".") ? name.substring(0, name.length() - 1) : name;
    }

    private boolean originAllowed(HttpExchange exchange) {
        val origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin == null) return true; // a request of the page itself carries none on a same-origin GET
        val host = exchange.getRequestHeaders().getFirst("Host");
        return host != null && (origin.equals("http://" + host) || origin.equals("https://" + host));
    }

    private Map<String, String> query(HttpExchange exchange) {
        val result = new HashMap<String, String>();
        val raw = exchange.getRequestURI().getRawQuery();
        if (raw == null) return result;
        for (String pair : raw.split("&")) {
            val eq = pair.indexOf('=');
            try {
                val key = URLDecoder.decode(eq < 0 ? pair : pair.substring(0, eq), StandardCharsets.UTF_8);
                val value = eq < 0 ? "" : URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                result.put(key, value);
            } catch (IllegalArgumentException e) {
                throw new Refusal(400, "malformed query", e);
            }
        }
        return result;
    }

    @SneakyThrows
    private void json(HttpExchange exchange, int status, Object payload) {
        val json = mapperFactory.create(MapperFormat.JSON).writeValueAsString(payload);
        write(exchange, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private void text(HttpExchange exchange, int status, String message) throws IOException {
        write(exchange, status, "text/plain; charset=utf-8", message.getBytes(StandardCharsets.UTF_8));
    }

    private void write(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) {
            try (val out = exchange.getResponseBody()) {
                out.write(body);
            }
        } else {
            exchange.close();
        }
    }

    /** A request this server refuses, with the status to answer. */
    private static final class Refusal extends RuntimeException {

        final int status;

        Refusal(int status, String message) {
            super(message);
            this.status = status;
        }

        Refusal(int status, String message, Throwable cause) {
            super(message, cause);
            this.status = status;
        }
    }
}
