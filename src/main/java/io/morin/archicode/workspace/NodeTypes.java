package io.morin.archicode.workspace;

import io.morin.archicode.resource.element.AbstractElement;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.workspace.Settings;
import io.morin.archicode.resource.workspace.Settings.NodeType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;
import lombok.val;

/**
 * The types of nodes of a workspace and what is said about them, in three sentences the editor says word for word
 * ({@code node-types.js}; the cases, which both read, are in {@code node-type-cases.json}): a warning for a
 * type that is not declared, an error for an element held by a type that does not hold it, an error for a declared type with no
 * label. A fourth sentence, an error, says a declared shape that is not one of {@link #SHAPES}; {@link #lookOf} gives the
 * label, the bracket and the shape a type draws with (the cases are in {@code node-type-look-cases.json}).
 *
 * <p>The table holds the seven built-in types (the kinds) and the types of {@code settings.node-types}. The type of an
 * element is its {@code type} when it writes one, else the name of its kind. A workspace that declares no type is checked for
 * nothing. The settings are the workspace's: a plateau does not patch them.
 */
@UtilityClass
public class NodeTypes {

    /** The built-in types, which are the kinds of the elements. */
    public static final List<String> BUILT_IN = List.copyOf(NodeKinds.kinds().keySet());

    /** The words a declared shape may be, in any letter case (the words of {@code RenderingShape}, which a test compares). */
    public static final List<String> SHAPES = List.of("database", "node", "person", "queue", "rectangle");

    /**
     * What a type draws with.
     *
     * @param name    the effective type, the word of the stereotype
     * @param label   the name shown to people (titles of generated views)
     * @param bracket the word of the bracket of a box
     * @param shape   the declared shape, lower-cased, or null when the type declares none
     */
    public record Look(String name, String label, String bracket, String shape) {}

    /** What a check finds: the sentences of the errors and of the warnings, each sorted by element and then by sentence. */
    public record Problems(List<String> errors, List<String> warnings) {
        static final Problems NONE = new Problems(List.of(), List.of());
    }

    private record Found(String element, String sentence) {}

    /**
     * The table of types: the built-in ones, overlaid by the declared ones.
     *
     * @param settings the settings of the workspace
     * @return the types by name
     */
    public static Map<String, NodeType> table(Settings settings) {
        val table = new LinkedHashMap<String, NodeType>();
        for (val name : BUILT_IN) {
            table.put(
                name,
                NodeType.builder()
                    .label(name)
                    .shape("person".equals(name) ? "person" : null)
                    .build()
            );
        }
        table.putAll(declared(settings));
        return table;
    }

    private static Map<String, NodeType> declared(Settings settings) {
        return settings.getNodeTypes() == null ? Map.of() : settings.getNodeTypes();
    }

    /**
     * The type of an element: the one it writes, else the name of its kind.
     *
     * @param element the element
     * @return the type
     */
    public static String effectiveType(Element element) {
        val written = element instanceof AbstractElement abstractElement ? abstractElement.getType() : null;
        return written == null ? kindName(element) : written;
    }

    /**
     * The name of the kind of an element, read from the name of its model class, lower-cased.
     *
     * @param element the element
     * @return the name of the kind (empty for a class with no name)
     */
    public static String kindName(Element element) {
        val kind = element.getKind();
        return kind.isEmpty() ? element.getClass().getSimpleName().toLowerCase(Locale.ROOT) : kind;
    }

    /**
     * What an element draws with: the label, the bracket and the shape of its type. A built-in kind that the workspace does
     * not declare gives the strings of the kinds (name, capitalised name, name, no shape).
     *
     * @param settings the settings of the workspace
     * @param element  the element
     * @return the look
     */
    public static Look lookOf(Settings settings, Element element) {
        return lookOf(settings, effectiveType(element));
    }

    /**
     * The look of a type.
     *
     * @param settings the settings of the workspace
     * @param type     the effective type
     * @return the look
     */
    public static Look lookOf(Settings settings, String type) {
        val declared = declared(settings).get(type);
        val labelled = declared != null && declared.getLabel() != null;
        val label = labelled ? declared.getLabel() : BUILT_IN.contains(type) ? capitalised(type) : type;
        val shape =
            declared == null || declared.getShape() == null ? null : declared.getShape().toLowerCase(Locale.ROOT);
        return new Look(type, label, labelled ? declared.getLabel() : type, shape);
    }

    private static String capitalised(String name) {
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

    /**
     * The declared shapes that are not one of {@link #SHAPES} (the error is told with the label ones, before any element).
     *
     * @param settings the settings of the workspace
     * @return the sentences, sorted by type
     */
    public static List<String> shapeProblems(Settings settings) {
        return new TreeMap<>(declared(settings))
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue() != null && entry.getValue().getShape() != null)
            .filter(entry -> !SHAPES.contains(entry.getValue().getShape().toLowerCase(Locale.ROOT)))
            .map(
                entry ->
                    "the shape `" +
                    entry.getValue().getShape() +
                    "` of the type `" +
                    entry.getKey() +
                    "` of `settings.node-types` is not one of " +
                    quoted(SHAPES)
            )
            .toList();
    }

    /**
     * The declared types that have no label (the error is told before any element is looked at).
     *
     * @param settings the settings of the workspace
     * @return the sentences, sorted by type
     */
    public static List<String> labelProblems(Settings settings) {
        return new TreeMap<>(declared(settings))
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue() == null || entry.getValue().getLabel() == null)
            .map(entry -> "the type `" + entry.getKey() + "` of `settings.node-types` has no `label`")
            .toList();
    }

    /**
     * What is said about the types of the elements of a graph. Nothing when the workspace declares no type.
     *
     * @param settings         the settings of the workspace
     * @param application      the elements of the application layer
     * @param technology       the elements of the technology layer
     * @param applicationFiles the file that declares each element of the application layer, by reference (none known: no file is told)
     * @param technologyFiles  the same for the technology layer
     * @return the errors and the warnings of the elements (the labels are {@link #labelProblems})
     */
    public static Problems problems(
        Settings settings,
        ElementIndex application,
        ElementIndex technology,
        Map<String, String> applicationFiles,
        Map<String, String> technologyFiles
    ) {
        if (declared(settings).isEmpty()) {
            return Problems.NONE;
        }
        val table = table(settings);
        val names = declared(settings)
            .keySet()
            .stream()
            .filter(name -> !BUILT_IN.contains(name))
            .sorted()
            .toList();
        val errors = new ArrayList<Found>();
        val warnings = new ArrayList<Found>();
        for (val layer : List.of(application, technology)) {
            val files = layer == application ? applicationFiles : technologyFiles;
            layer.elementByReferenceIndex.forEach((reference, element) -> {
                val file = files.get(reference);
                val type = effectiveType(element);
                if (!table.containsKey(type)) {
                    warnings.add(
                        new Found(
                            reference,
                            "the type `" +
                                type +
                                "` of `" +
                                reference +
                                "` " +
                                where(file) +
                                "is not declared in `settings.node-types`" +
                                (names.isEmpty() ? "" : " (declared: " + quoted(names) + ")")
                        )
                    );
                }
                val cut = reference.lastIndexOf('.');
                val holder = cut < 0 ? null : layer.elementByReferenceIndex.get(reference.substring(0, cut));
                val holds =
                    holder == null
                        ? null
                        : table.getOrDefault(effectiveType(holder), NodeType.builder().build()).getHolds();
                if (holds != null && !holds.contains(type)) {
                    errors.add(
                        new Found(
                            reference,
                            "the type `" +
                                type +
                                "` of `" +
                                reference +
                                "` " +
                                where(file) +
                                "cannot be held by `" +
                                reference.substring(0, cut) +
                                "` of type `" +
                                effectiveType(holder) +
                                "`, which holds " +
                                quoted(holds.stream().sorted().toList())
                        )
                    );
                }
            });
        }
        return new Problems(sentences(errors), sentences(warnings));
    }

    private static String where(String file) {
        return file == null ? "" : "(in `" + file + "`) ";
    }

    private static String quoted(List<String> names) {
        return names
            .stream()
            .map(name -> "`" + name + "`")
            .collect(Collectors.joining(", "));
    }

    private static List<String> sentences(List<Found> found) {
        return found
            .stream()
            .sorted(Comparator.comparing(Found::element).thenComparing(Found::sentence))
            .map(Found::sentence)
            .toList();
    }
}
