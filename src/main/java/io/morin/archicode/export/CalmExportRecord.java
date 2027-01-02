package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.val;

/**
 * {@code .archicode-calm.json}, which the export of an imported workspace keeps in the folder it writes in: for each file, the
 * id of the workspace that wrote it and the digest of what it wrote. Such a workspace writes over a file only when both are
 * those of the record, whatever the file looks like: an imported document looks like what an export of its workspace writes.
 * <pre>{@code {"files": {"<file name>": {"workspace": "<id>", "sha256": "<hex>"}}}}</pre>
 * The id is the one the import drew, in the {@code calm.workspace} tag. A workspace whose tags do not hold exactly one has no
 * entry that is its own, and records none.
 */
final class CalmExportRecord {

    static final String FILE = ".archicode-calm.json";

    private static final String FILES = "files";
    private static final String WORKSPACE = "workspace";
    private static final String SHA256 = "sha256";

    /** The entries by file name. */
    private final ObjectNode files;

    /** Null when the tags do not hold exactly one id. */
    private final String workspace;

    private CalmExportRecord(ObjectNode files, String workspace) {
        this.files = files;
        this.workspace = workspace;
    }

    /**
     * @param folder     the folder the export writes in
     * @param workspaces the ids that the tags of the workspace hold
     * @return the record of the folder, with no entry when it has none or its file of that name is no record
     */
    static CalmExportRecord read(@NonNull Path folder, @NonNull Set<String> workspaces) {
        val file = folder.resolve(FILE);
        Optional<ObjectNode> files = Optional.empty();
        if (Files.isRegularFile(file)) {
            try {
                files = files(Files.readAllBytes(file));
            } catch (IOException ignored) {
                // what cannot be read holds no entry, and is refused as a file to be written over
            }
        }
        return new CalmExportRecord(
            files.orElseGet(JsonNodeFactory.instance::objectNode),
            workspaces.size() == 1 ? workspaces.iterator().next() : null
        );
    }

    /**
     * @param name  the name of a file of the folder
     * @param bytes what it holds
     * @return whether the export may write over it: the record itself when it is one, any other file when this workspace
     *     recorded these bytes
     */
    boolean allows(@NonNull String name, byte @NonNull [] bytes) {
        if (FILE.equals(name)) {
            return files(bytes).isPresent();
        }
        val entry = files.path(name);
        return (
            workspace != null &&
            workspace.equals(entry.path(WORKSPACE).textValue()) &&
            digest(bytes).equals(entry.path(SHA256).textValue())
        );
    }

    /**
     * @param written the texts the export wrote, by file name
     * @return the record with them, and with the entries of the other files
     */
    ObjectNode with(@NonNull Map<String, String> written) {
        val record = JsonNodeFactory.instance.objectNode();
        val entries = record.putObject(FILES);
        entries.setAll(files);
        written.forEach((name, text) -> {
            if (workspace == null) {
                entries.remove(name);
            } else {
                entries
                    .putObject(name)
                    .put(WORKSPACE, workspace)
                    .put(SHA256, digest(text.getBytes(StandardCharsets.UTF_8)));
            }
        });
        return record;
    }

    /** The entries of a record; nothing when the bytes are no record, which holds nothing that a rewrite would lose. */
    private static Optional<ObjectNode> files(byte[] bytes) {
        final JsonNode record;
        try {
            record = CalmTags.parse(bytes);
        } catch (IOException | NumberFormatException ignored) {
            return Optional.empty();
        }
        val files = record.path(FILES);
        val isRecord =
            record.size() == 1 &&
            files.isObject() &&
            StreamSupport.stream(files.spliterator(), false).allMatch(
                entry -> entry.size() == 2 && entry.path(WORKSPACE).isTextual() && entry.path(SHA256).isTextual()
            );
        return isRecord ? Optional.of((ObjectNode) files) : Optional.empty();
    }

    @SneakyThrows
    private static String digest(byte[] bytes) {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
