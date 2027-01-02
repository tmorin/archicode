package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.ArchiCodeException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.val;

/**
 * Reads the moments of a CALM timeline as a tree, with the architecture of each. A moment follows its {@code predecessor};
 * when no moment has one, each follows the moment before it in the array.
 *
 * <p>It reads local files only: an architecture that a moment names by a path, from the folder of the timeline, and one it
 * names by a URL (a name that holds {@code ://}) from the file that the mapping gives for that URL, a relative one from the
 * folder of the mapping.
 *
 * <p>It refuses only what it cannot read as a tree of moments, each with an architecture: any other odd value is kept by the
 * mapper.
 */
final class CalmTimelineReader {

    private CalmTimelineReader() {}

    /**
     * A moment and its architecture.
     *
     * @param value        the moment as the timeline writes it
     * @param position     its place in the array of the timeline, from 0
     * @param parent       the position of the moment it follows, or -1 for the root
     * @param file         the file of its architecture
     * @param architecture its architecture
     */
    record Moment(ObjectNode value, int position, int parent, Path file, CalmModel architecture) {}

    /**
     * @param document the timeline
     * @param input    its file
     * @param mapping  the file that maps URLs to local paths, or null
     * @return the moments, from the root down: each after the one it follows
     * @throws ArchiCodeException with one sentence, which names the file, moment or URL at fault
     */
    static List<Moment> read(ObjectNode document, Path input, Path mapping) {
        val file = input.toString();
        if (!document.path("moments").isArray()) {
            throw new ArchiCodeException("%s is not a CALM timeline: its `moments` is no list", file);
        }
        val values = List.copyOf(CalmReader.entries(document, "moments", file).values());
        if (values.isEmpty()) {
            throw new ArchiCodeException("%s has no moment: a timeline is imported from its moments", file);
        }
        val urls = mapping == null ? JsonNodeFactory.instance.objectNode() : mapping(mapping);
        val parents = parents(values, file);
        val moments = fromTheRoot(values, parents, file)
            .stream()
            .map(position -> {
                val moment = values.get(position);
                val path = architecture(moment, input, mapping, urls);
                try {
                    val architecture = CalmReader.model(CalmReader.document(path, path.toString()), path.toString());
                    return new Moment(moment, position, parents.get(position), path, architecture);
                } catch (ArchiCodeException e) {
                    val why = new ArchiCodeException("%s: the moment `%s`: %s", file, id(moment), e.getMessage());
                    why.initCause(e);
                    throw why;
                }
            })
            .toList();
        val root = moments.get(0);
        if (root.architecture().nodes().isEmpty()) {
            throw new ArchiCodeException(
                "%s, the architecture of the first moment `%s`, has no node: what the timeline says is kept on an element of it",
                architecture(root.value(), input, mapping, urls),
                id(root.value())
            );
        }
        return moments;
    }

    /** Whether the name of an architecture is a URL, which the mapping gives a file for. */
    static boolean isUrl(String name) {
        return name.contains("://");
    }

    /** The mapping of URLs to local paths, as the official tool of CALM takes it. */
    private static ObjectNode mapping(Path mapping) {
        val file = mapping.toString();
        if (
            !(CalmReader.parse(mapping, file) instanceof ObjectNode urls) ||
            !urls
                .properties()
                .stream()
                .allMatch(entry -> entry.getValue().isTextual())
        ) {
            throw new ArchiCodeException(
                "%s is not a mapping of URLs to local files: it is not a JSON object of texts",
                file
            );
        }
        return urls;
    }

    /** The file of the architecture that a moment names. */
    private static Path architecture(ObjectNode moment, Path input, Path mapping, ObjectNode urls) {
        val name = moment.path("details").path("detailed-architecture");
        if (!name.isTextual() || name.textValue().isEmpty()) {
            throw new ArchiCodeException(
                "%s: the moment `%s` has no `detailed-architecture`: a moment is imported from its architecture",
                input,
                id(moment)
            );
        }
        try {
            if (!isUrl(name.textValue())) {
                return input.resolveSibling(name.textValue());
            }
            val path = urls.path(name.textValue());
            if (!path.isTextual()) {
                throw new ArchiCodeException(
                    "%s: no local file is given for the URL `%s` of the moment `%s`: " +
                        "give one with `--url-to-local-file-mapping`",
                    input,
                    name.textValue(),
                    id(moment)
                );
            }
            if (path.textValue().isEmpty()) {
                // resolved, it would be the folder of the mapping
                throw new ArchiCodeException(
                    "%s: an empty file is given for the URL `%s` of the moment `%s`",
                    mapping,
                    name.textValue(),
                    id(moment)
                );
            }
            return mapping.resolveSibling(path.textValue());
        } catch (InvalidPathException ignored) {
            // the path is not written in the sentence: what makes it invalid is not to be printed
            throw new ArchiCodeException(
                "%s: the architecture of the moment `%s` is at no valid path",
                input,
                id(moment)
            );
        }
    }

    /** By position, the position of the moment that each one follows, or -1 for one that follows none. */
    private static List<Integer> parents(List<ObjectNode> moments, String file) {
        if (moments.stream().noneMatch(moment -> moment.has("predecessor"))) {
            return IntStream.range(-1, moments.size() - 1)
                .boxed()
                .toList();
        }
        val ids = moments.stream().map(CalmTimelineReader::id).toList();
        val parents = moments
            .stream()
            .map(moment -> {
                if (!moment.has("predecessor")) {
                    return -1;
                }
                // a value that is no text has no text value, which is the id of no moment
                val parent = ids.indexOf(moment.get("predecessor").textValue());
                if (parent < 0) {
                    throw new ArchiCodeException(
                        "%s: the moment `%s` names a `predecessor` that is no moment",
                        file,
                        id(moment)
                    );
                }
                return parent;
            })
            .toList();
        val first = followers(parents, -1);
        if (first.size() > 1) {
            throw new ArchiCodeException(
                "%s: the moments %s have no `predecessor` while others have one: only the first moment has none",
                file,
                first
                    .stream()
                    .map(position -> "`" + ids.get(position) + "`")
                    .collect(Collectors.joining(", "))
            );
        }
        return parents;
    }

    /**
     * The positions of the moments from the root down, those that follow one moment in the order of the array. Only a cycle
     * keeps a moment from being reached.
     */
    private static List<Integer> fromTheRoot(List<ObjectNode> moments, List<Integer> parents, String file) {
        val order = new ArrayList<Integer>();
        val reached = new ArrayDeque<>(followers(parents, -1));
        while (!reached.isEmpty()) {
            val followed = reached.poll();
            order.add(followed);
            reached.addAll(followers(parents, followed));
        }
        if (order.size() < moments.size()) {
            var position = IntStream.range(0, moments.size())
                .filter(left -> !order.contains(left))
                .findFirst()
                .orElseThrow();
            // back from a moment that is left, the first one met twice is on the cycle
            val met = new HashSet<Integer>();
            while (met.add(position)) {
                position = parents.get(position);
            }
            throw new ArchiCodeException(
                "%s: the moment `%s` follows itself: its predecessors make a cycle",
                file,
                id(moments.get(position))
            );
        }
        return order;
    }

    private static List<Integer> followers(List<Integer> parents, int followed) {
        return IntStream.range(0, parents.size())
            .filter(position -> parents.get(position) == followed)
            .boxed()
            .toList();
    }

    private static String id(ObjectNode moment) {
        return moment.path("unique-id").textValue();
    }
}
