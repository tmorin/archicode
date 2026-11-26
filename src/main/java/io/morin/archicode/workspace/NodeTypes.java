package io.morin.archicode.workspace;

import io.morin.archicode.resource.element.AbstractElement;
import io.morin.archicode.resource.element.Element;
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
 * label.
 *
 * <p>The table holds the seven built-in types (the kinds) and the types of {@code settings.node-types}. The type of an
 * element is its {@code type} when it writes one, else the name of its kind. A workspace that declares no type is checked for
 * nothing. The settings are the workspace's: a plateau does not patch them.
 */
@UtilityClass
public class NodeTypes {

    /** The built-in types, which are the kinds of the elements. */
    public static final List<String> BUILT_IN = List.of(
        "solution",
        "system",
        "container",
        "component",
        "person",
        "environment",
        "node"
    );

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
        return written == null ? element.getClass().getSimpleName().toLowerCase(Locale.ROOT) : written;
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
