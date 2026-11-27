package io.morin.archicode.resource.element;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.val;

/**
 * The seven built-in kinds of nodes and the structural rule of each: the layer it belongs to, the kinds it holds, whether its
 * layer holds it at the top and the keys it takes beyond those every element takes. The rule is written once, in
 * {@code node-kinds.json} (beside this class), and read once; the editor embeds the same file.
 */
@UtilityClass
public class NodeKinds {

    private static final String RESOURCE = "node-kinds.json";

    private static final Map<String, Kind> KINDS = read();

    /**
     * One row of the table.
     *
     * @param layer the layer of the kind, {@code application} or {@code technology}
     * @param holds the kinds it holds, in the order of the file
     * @param top   whether its layer holds it at the top, with no parent
     * @param keys  the keys it takes beyond those of every element, {@code elements} apart
     */
    public record Kind(String layer, List<String> holds, boolean top, List<String> keys) {
        public Kind {
            holds = List.copyOf(holds);
            keys = List.copyOf(keys);
        }
    }

    /**
     * The table, in the order of the file (the order of the built-in types).
     *
     * @return the rows by kind name, unmodifiable
     */
    public static Map<String, Kind> kinds() {
        return KINDS;
    }

    /**
     * The layer of a kind.
     *
     * @param kind the kind
     * @return {@code application} or {@code technology}, or null for a word that is not a kind
     */
    public static String layerOf(String kind) {
        val row = KINDS.get(kind);
        return row == null ? null : row.layer();
    }

    /**
     * The kinds a kind holds.
     *
     * @param kind the kind
     * @return the kinds, none for a kind that holds nothing or a word that is not a kind
     */
    public static List<String> holds(String kind) {
        val row = KINDS.get(kind);
        return row == null ? List.of() : row.holds();
    }

    /**
     * Whether a kind holds any kind.
     *
     * @param kind the kind
     * @return true when it holds at least one kind
     */
    public static boolean holdsAnything(String kind) {
        return !holds(kind).isEmpty();
    }

    /**
     * Whether a kind says which applications are deployed on it (the key {@code applications}).
     *
     * @param kind the kind
     * @return true for the kind that hosts applications
     */
    public static boolean hostsApplications(String kind) {
        return keysOf(kind).contains("applications");
    }

    /**
     * Whether a kind says which elements it uses (the key {@code uses}).
     *
     * @param kind the kind
     * @return true for the kind that uses elements
     */
    public static boolean usesElements(String kind) {
        return keysOf(kind).contains("uses");
    }

    /**
     * The kinds a layer holds at its top.
     *
     * @param layer {@code application} or {@code technology}
     * @return the kinds, in the order of the table
     */
    public static List<String> heldAtTheTop(String layer) {
        return KINDS.entrySet()
            .stream()
            .filter(entry -> entry.getValue().top() && entry.getValue().layer().equals(layer))
            .map(Map.Entry::getKey)
            .toList();
    }

    /**
     * The keys a kind takes beyond those of every element.
     *
     * @param kind the kind
     * @return the keys, none for a word that is not a kind
     */
    public static List<String> keysOf(String kind) {
        val row = KINDS.get(kind);
        return row == null ? List.of() : row.keys();
    }

    @SneakyThrows
    private static Map<String, Kind> read() {
        try (InputStream in = NodeKinds.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IOException("the resource " + RESOURCE + " is not in the application");
            }
            val rows = JsonMapper.builder().build().readValue(in, new TypeReference<Map<String, Kind>>() {});
            return Collections.unmodifiableMap(rows);
        }
    }
}
