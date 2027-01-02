package io.morin.archicode.export;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import lombok.NonNull;
import lombok.val;

/**
 * The tags that keep in a workspace what CALM holds and the model of ArchiCode has no place for: their names and their coding,
 * which {@code import calm} writes and {@code export calm} reads.
 *
 * <p>Each key of a CALM node or relationship that the model does not hold is one tag, {@code calm.<key>}. The value is
 * compact JSON text with {@code %} written {@code %25} and {@code ,} written {@code %2C}: the editor splits the tags of a
 * relationship at every comma. In the key, what the editor or the reserved names would take for their own is
 * percent-encoded.
 */
public final class CalmTags {

    private static final String PREFIX = "calm.";

    /** The {@code unique-id}, on every imported element and relationship. */
    public static final String UNIQUE_ID = PREFIX + "unique-id";

    /** Which of {@code name}, {@code description} and {@code node-type} a node lacked. */
    public static final String ABSENT = PREFIX + "absent";

    /** The {@code composed-of} relationships of a container, each with the members that the model does not hold. */
    public static final String COMPOSED_OF = PREFIX + "composed-of";

    /** The {@code deployed-in} relationships of a container, each with the members that the model does not hold. */
    public static final String DEPLOYED_IN = PREFIX + "deployed-in";

    /** The relationships that the model does not hold, whole. */
    public static final String UNHELD = PREFIX + "unheld";

    /** The id that the import drew for the workspace, on every imported element. */
    public static final String WORKSPACE = PREFIX + "workspace";

    /**
     * What the import alone knows of the document, the same on a few of the imported elements, the one that holds
     * {@link #MOMENT_BASELINE} among them, so that it outlives any of them: the names of what is kept for the whole
     * document, under {@code document}, the identifiers of the relationships that tags keep, whole or for some members,
     * under {@code tagged}, under {@code dangling} the names that named nothing in the document (as {@link CalmNames}
     * writes them), and under {@code absent} the keys that the document did not have and that an export is not to write:
     * {@code $schema} or {@code relationships}. For a timeline, it holds {@code moments}: one such object for each plateau.
     */
    public static final String IMPORTED = PREFIX + "imported";

    /**
     * In the {@code document} list of {@link #IMPORTED}, a key of the document named {@code members}: that name alone says
     * that the order of members is recorded.
     */
    public static final String KEY_NAMED_MEMBERS = "%6Dembers";

    /** What the name of a tag of {@link #moment} starts with. */
    static final String MOMENTS = PREFIX + "moment.";

    /** What belongs to no node and no relationship of the architecture of the root plateau. */
    public static final String MOMENT_BASELINE = MOMENTS + "baseline";

    /** The names that are no key of CALM after the prefix; {@code moment.} starts others. */
    private static final Set<String> RESERVED = Set.of(
        "absent",
        "composed-of",
        "deployed-in",
        "imported",
        "unheld",
        "workspace"
    );

    /** The reserved tags that an export reads on an element only: on a relationship, each stays a tag like another. */
    private static final Set<String> OF_AN_ELEMENT = Set.of(
        ABSENT,
        COMPOSED_OF,
        DEPLOYED_IN,
        UNHELD,
        IMPORTED,
        MOMENT_BASELINE
    );

    /** A {@code %} that starts none of the two codes of a value. */
    private static final Pattern NO_CODE = Pattern.compile("%(?!25|2C)");

    /**
     * How JSON that is to be given back is read: a second value of a key or a text after the document is not dropped
     * without a word, and a decimal stays as it is written.
     */
    private static final ObjectReader JSON = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .disable(JsonNodeFeature.STRIP_TRAILING_BIGDECIMAL_ZEROES)
        .build()
        .reader();

    private CalmTags() {}

    /**
     * @param bytes a JSON text
     * @return what it holds
     * @throws IOException           when it cannot be read
     * @throws NumberFormatException when it holds a number such as {@code 1e9999999999}, which no decimal holds
     */
    public static JsonNode parse(byte @NonNull [] bytes) throws IOException {
        return JSON.readTree(bytes);
    }

    /**
     * @param plateau the id of the plateau of a moment
     * @return the name of the tag that keeps what belongs to no node and no relationship of that moment
     */
    public static String moment(@NonNull String plateau) {
        return MOMENTS + plateau;
    }

    /**
     * What a timeline keeps is coded from this, so that an object whose keys are written in another order in the next
     * moment is no change.
     *
     * @param value a value as CALM holds it
     * @return the same value, the keys of each of its objects sorted
     */
    @SuppressWarnings("unchecked")
    public static <T extends JsonNode> T sorted(@NonNull T value) {
        if (value instanceof ObjectNode object) {
            val copy = JsonNodeFactory.instance.objectNode();
            val keys = new TreeSet<String>();
            object.fieldNames().forEachRemaining(keys::add);
            keys.forEach(key -> copy.set(key, sorted(object.get(key))));
            return (T) copy;
        }
        if (value instanceof ArrayNode array) {
            val copy = JsonNodeFactory.instance.arrayNode();
            array.forEach(entry -> copy.add(sorted(entry)));
            return (T) copy;
        }
        return value;
    }

    /** Whether an export reads this tag of an element, which is then no tag of the CALM node. */
    static boolean isReadOnElement(String name) {
        // of the moments, only that of the root plateau is read in any workspace: the others in one imported from a timeline
        return name.startsWith(PREFIX) && (!name.startsWith(MOMENTS) || MOMENT_BASELINE.equals(name));
    }

    /** As {@link #isReadOnElement}, for a tag of a relationship. */
    static boolean isReadOnRelationship(String name) {
        return isReadOnElement(name) && !OF_AN_ELEMENT.contains(name);
    }

    /**
     * @param name the name of a tag that keeps a key of CALM
     * @return the key, or nothing when the name cannot be decoded
     */
    static Optional<String> key(@NonNull String name) {
        try {
            // a `+` is itself here, not the space of a form
            return Optional.of(
                URLDecoder.decode(name.substring(PREFIX.length()).replace("+", "%2B"), StandardCharsets.UTF_8)
            );
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    /**
     * @param value the text of a tag, which may be null
     * @return the value it keeps, or nothing when it cannot be read back
     */
    static Optional<JsonNode> read(String value) {
        if (value == null || NO_CODE.matcher(value).find()) {
            return Optional.empty();
        }
        try {
            val decoded = value.replace("%2C", ",").replace("%25", "%");
            return Optional.of(parse(decoded.getBytes(StandardCharsets.UTF_8))).filter(node -> !node.isMissingNode());
        } catch (IOException | NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    /**
     * @param key a key of a CALM node or relationship
     * @return the name of the tag that keeps it
     */
    public static String tag(String key) {
        val reserved = RESERVED.contains(key) || key.startsWith("moment.");
        val name = new StringBuilder(PREFIX);
        for (var i = 0; i < key.length(); i++) {
            val c = key.charAt(i);
            if (
                (i == 0 && reserved) ||
                c == '%' ||
                c == ',' ||
                c == '=' ||
                Character.isWhitespace(c) ||
                Character.isSpaceChar(c) ||
                Character.isISOControl(c)
            ) {
                for (val octet : String.valueOf(c).getBytes(StandardCharsets.UTF_8)) {
                    name.append('%').append(HexFormat.of().withUpperCase().toHexDigits(octet));
                }
            } else {
                name.append(c);
            }
        }
        return name.toString();
    }

    /**
     * @param value a value as CALM holds it
     * @return the text of the tag that keeps it
     */
    public static String value(JsonNode value) {
        return value.toString().replace("%", "%25").replace(",", "%2C");
    }
}
