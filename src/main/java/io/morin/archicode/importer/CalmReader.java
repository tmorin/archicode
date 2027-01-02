package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.export.CalmTags;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.val;

/**
 * Reads a CALM architecture, or the document of a timeline. It refuses only what cannot be read or told apart, not everything
 * the official tool of CALM refuses: whatever else is odd is kept by the mapper.
 */
public final class CalmReader {

    private CalmReader() {}

    /**
     * @param input the file
     * @param file  the name of the file, as the author knows it, for the sentences
     * @return the object the file holds: an architecture or a timeline
     * @throws ArchiCodeException with one sentence
     */
    public static ObjectNode document(Path input, String file) {
        val root = parse(input, file);
        if (!(root instanceof ObjectNode document)) {
            throw new ArchiCodeException("%s is not a CALM architecture: it is not a JSON object", file);
        }
        return document;
    }

    /** Whether a document is a timeline: it has moments, and no list of nodes. */
    public static boolean isTimeline(ObjectNode document) {
        return !document.path("nodes").isArray() && document.has("moments");
    }

    /**
     * An architecture imported alone, which has a node.
     *
     * @param document what {@link #document} gave
     * @param file     the name of the file, for the sentences
     * @return the architecture
     * @throws ArchiCodeException with one sentence
     */
    public static CalmModel architecture(ObjectNode document, String file) {
        val model = model(document, file);
        if (model.nodes().isEmpty()) {
            throw new ArchiCodeException(
                "%s has no node: what an import writes is held by elements, so there is nothing to import it into",
                file
            );
        }
        return model;
    }

    /**
     * An architecture, which may have no node, as that of a moment.
     *
     * @param document what {@link #document} gave
     * @param file     the name of the file, for the sentences
     * @return the architecture
     * @throws ArchiCodeException with one sentence
     */
    static CalmModel model(ObjectNode document, String file) {
        if (!document.path("nodes").isArray()) {
            throw new ArchiCodeException("%s is not a CALM architecture: it has no `nodes` list", file);
        }
        if (document.has("relationships") && !document.get("relationships").isArray()) {
            throw new ArchiCodeException("%s is not a CALM architecture: its `relationships` is no list", file);
        }
        val nodes = entries(document, "nodes", file);
        val relationships = entries(document, "relationships", file);
        return new CalmModel(document, nodes, relationships);
    }

    /**
     * @return what the JSON file holds, whatever it is
     * @throws ArchiCodeException with one sentence
     */
    static JsonNode parse(Path input, String file) {
        if (Files.isDirectory(input)) {
            throw new ArchiCodeException("%s is a folder: import reads a JSON file", file);
        }
        final byte[] bytes;
        try {
            bytes = Files.readAllBytes(input);
        } catch (IOException e) {
            throw new ArchiCodeException("cannot read %s: %s", file, ImportSupport.reason(e));
        }
        try {
            // not the reader the other importers share: what is read here is given back by an export
            return CalmTags.parse(bytes);
        } catch (IOException e) {
            throw new ArchiCodeException("%s cannot be read as JSON: %s", file, ImportSupport.reason(e));
        } catch (NumberFormatException ignored) {
            // such as 1e9999999999, which is JSON and which no decimal holds
            throw new ArchiCodeException("%s cannot be read as JSON: it holds a number that is too large", file);
        }
    }

    /** The entries of a list of the document by their {@code unique-id}; none when the list is absent. */
    static Map<String, ObjectNode> entries(ObjectNode document, String list, String file) {
        val entries = new LinkedHashMap<String, ObjectNode>();
        var position = 0;
        for (val entry : document.path(list)) {
            position++;
            if (!(entry instanceof ObjectNode object)) {
                throw new ArchiCodeException("%s: the entry %d of `%s` is not an object", file, position, list);
            }
            val id = object.path("unique-id");
            if (!id.isTextual()) {
                throw new ArchiCodeException("%s: the entry %d of `%s` has no `unique-id` text", file, position, list);
            }
            if (entries.put(id.textValue(), object) != null) {
                throw new ArchiCodeException(
                    "%s: two entries of `%s` have the `unique-id` `%s`",
                    file,
                    list,
                    id.textValue()
                );
            }
        }
        return entries;
    }
}
