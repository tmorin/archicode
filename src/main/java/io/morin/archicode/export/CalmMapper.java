package io.morin.archicode.export;

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.morin.archicode.export.WrittenKeys.Declaration;
import io.morin.archicode.manifest.ManifestParser;
import io.morin.archicode.resource.element.AbstractElement;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.Node;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.element.Replaces;
import io.morin.archicode.resource.element.application.Application;
import io.morin.archicode.resource.element.application.Relationship;
import io.morin.archicode.resource.plateau.PlateauTree;
import io.morin.archicode.workspace.ElementIndex;
import io.morin.archicode.workspace.NodeTypes;
import io.morin.archicode.workspace.PlateauStep;
import io.morin.archicode.workspace.Removal;
import io.morin.archicode.workspace.Workspace;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.val;

/**
 * One loaded workspace as a CALM 1.4 architecture: a node for each element of the two layers and a relationship for each
 * link, whether a nesting, a hosted application, a relationship or a {@code uses}. Both lists are sorted by
 * {@code unique-id}, so that one workspace gives the same bytes on each run.
 * <p>
 * An identifier is made only of what the thing is. A node is its layer and reference ({@code application:shop.web}). A link
 * is its sort followed by the SHA-256 of a JSON array: the identifiers of its two ends and, for a relationship, its label,
 * qualifiers and tags. JSON keeps the parts apart whatever characters they hold, and the hash keeps these characters out:
 * {@code calm docify} names a file after the identifier and refuses quotes and brackets.
 * <p>
 * The {@code calm.} tags that {@code import calm} writes are apart: they are no tags of the metadata, and what they keep is
 * put in its place by {@link CalmOverlay}. An element that has some is an imported one, which gets no kind in its metadata.
 * An entry of its {@code replaces} that names an element with the same {@code calm.unique-id} is the node itself, and is not
 * written.
 * <p>
 * Nothing is invented: a missing name is the id and a missing description is that name. An actor that holds or hosts takes
 * its kind as node type, since CALM refuses such an actor. A missing description and such an actor are kept in the
 * {@link Findings}, for the author to be told.
 * <p>
 * The label of a relationship is its description. What CALM has no field for is weakened into metadata, under the names
 * ArchiCode writes: the qualifiers, tags and replaces, the kind of a node whose type is another word, and {@code uses} on
 * the link of one, a {@code connects} like that of a relationship. The {@link Findings} keep what holds each of them.
 * <p>
 * No empty text is written: a name falls back to the id and a type to the kind, an empty label gives no description, and a
 * tag keeps its name, with the value null. The {@link Findings} keep where each empty text was, a missing description
 * apart.
 * <p>
 * Of two declarations with one reference, one is written. The {@link Findings} also keep what each architecture holds and
 * the declarations passed over, and {@link #findLost} then tells the references of which a declaration is in none.
 * <p>
 * A node may be written under the reference of a holder while no {@code composed-of} of its architecture holds it: its
 * parent names nothing, or its holder was declared again without it. The {@link Findings} keep these too.
 * <p>
 * The plateaus of a workspace also make a CALM 1.4 timeline: a moment for each, which names the plateau it overrides as
 * its predecessor and the file of its architecture as its details. A horizon that is a date is the {@code valid-from} of
 * its moment; any other is kept as text in its metadata, and no date is made up from it. What a moment lacks or weakens
 * is kept in the {@link Findings} too.
 */
@ApplicationScoped
public class CalmMapper {

    static final String TIMELINE_FILE = "timeline.json";

    /** The {@code $schema} of an architecture that the export writes. */
    public static final String SCHEMA = "https://calm.finos.org/release/1.4/meta/calm.json";

    /** The {@code $schema} of a timeline that the export writes. */
    public static final String TIMELINE_SCHEMA = "https://calm.finos.org/release/1.4/meta/calm-timeline.json";

    /** The only form of a date: {@link LocalDate#parse} alone also reads signed years of more than four digits. */
    private static final Pattern DAY = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private static final String APPLICATION = "application:";
    private static final String TECHNOLOGY = "technology:";

    /** Not the mapper of the project, which leaves out empty values: CALM wants its two lists even when empty. */
    private final JsonMapper json = JsonMapper.builder().build();

    /**
     * What there is to tell the author. The elements are gathered over the architectures: each element once, under its
     * identifier, which gives the order. The plateaus keep the order the timeline receives them in.
     *
     * @param undescribed         the elements with no description, each as its layer and reference
     * @param actors              the sentences about the actors that are written as their kind
     * @param undescribedPlateaus the plateaus with no description: all of them, since a plateau has no such key
     * @param undatedPlateaus     the plateaus whose horizon is not a date
     * @param leftOut             for each kind of thing that CALM has no place for, how many the workspace holds
     * @param inMetadata          for each key of a metadata, the identifiers of the nodes and relationships that hold it
     * @param emptyValues         the empty texts that are not written, descriptions apart, each as what holds it (the
     *                            identifier of a node or a relationship, or a plateau) and the path to it from there
     * @param documents           what each architecture holds
     * @param passedOver          the declarations that a loaded layer holds beside the one that is written, each as the
     *                            node and the links it would be
     * @param lost                the identifiers of the nodes of which a declaration is in no architecture, as
     *                            {@link #findLost} finds them
     * @param unheld              the identifiers of the nodes declared under a holder that no {@code composed-of} of an
     *                            architecture holds, each with the reference of that holder
     * @param notPutBack          the sentences about what an import kept and no architecture can put back, as
     *                            {@link CalmOverlay} finds them
     * @param ownReplaces         the entries of {@code replaces} that name the node itself, which are not written, by the
     *                            identifier of the node
     */
    record Findings(
        Map<String, String> undescribed,
        Map<String, String> actors,
        List<String> undescribedPlateaus,
        List<String> undatedPlateaus,
        Map<String, Integer> leftOut,
        Map<String, Set<String>> inMetadata,
        Set<List<String>> emptyValues,
        List<Entries> documents,
        Set<Entries> passedOver,
        Set<String> lost,
        Map<String, String> unheld,
        Set<String> notPutBack,
        Map<String, Set<JsonNode>> ownReplaces
    ) {
        Findings() {
            this(
                new TreeMap<>(),
                new TreeMap<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new HashMap<>(),
                new HashMap<>(),
                new HashSet<>(),
                new ArrayList<>(),
                new HashSet<>(),
                new TreeSet<>(),
                new TreeMap<>(),
                new TreeSet<>(),
                new HashMap<>()
            );
        }

        /** Keeps the place of a text if it is empty: once, however many plateaus have it there. */
        void noteIfEmpty(String text, String... place) {
            if ("".equals(text)) {
                emptyValues.add(List.of(place));
            }
        }

        /** The warnings, without {@code warning:} in front of them. */
        List<String> sentences() {
            val sentences = new ArrayList<String>();
            if (!undescribed.isEmpty()) {
                sentences.add("elements with no description, the name is written in its place: " + undescribed.size());
                undescribed.values().forEach(element -> sentences.add("no description: " + element));
            }
            sentences.addAll(actors.values());
            if (!undescribedPlateaus.isEmpty()) {
                sentences.add(
                    "plateaus with no description, the name is written in its place: " + undescribedPlateaus.size()
                );
                undescribedPlateaus.forEach(plateau -> sentences.add("no description: plateau `" + plateau + "`"));
            }
            if (!undatedPlateaus.isEmpty()) {
                sentences.add(
                    "horizons that are not dates, kept as text in the metadata of their moment: " +
                        undatedPlateaus.size()
                );
            }
            for (val kind : List.of("views", "stories", "styles", "formatters", "facets", "settings")) {
                val count = leftOut.getOrDefault(kind, 0);
                if (count > 0) {
                    sentences.add(kind + " left out of CALM: " + count);
                }
            }
            for (val key : List.of("kind", "qualifiers", "tags", "replaces", "uses")) {
                if (inMetadata.containsKey(key)) {
                    sentences.add("`" + key + "` kept only as metadata in CALM: " + inMetadata.get(key).size());
                }
            }
            if (!emptyValues.isEmpty()) {
                sentences.add("empty values not written in CALM: " + emptyValues.size());
            }
            // by identifier: the application before the technology, then by reference
            for (val identifier : lost) {
                sentences.add("not every declaration of " + named(identifier) + " is written in CALM");
            }
            unheld.forEach((identifier, holder) ->
                sentences.add(
                    named(identifier) +
                        " is declared under `" +
                        holder +
                        "`, and a CALM document writes it with nothing that holds it"
                )
            );
            sentences.addAll(notPutBack);
            return sentences;
        }

        /** A node as the warnings name it, from its identifier: its layer and its reference. */
        static String named(String identifier) {
            val colon = identifier.indexOf(':');
            return identifier.substring(0, colon) + " `" + identifier.substring(colon + 1) + "`";
        }
    }

    /**
     * Nodes, each under its identifier, and the identifiers of links: those of an architecture, or those one declaration
     * would be. With them, the {@code calm.} tags of the nodes: a node does not show them, as an export reads them apart.
     */
    record Entries(Map<String, JsonNode> nodes, Set<String> links, Map<String, CalmOverlay.KeptNode> kept) {
        /** Whether all of the other is here: its nodes, each equal and with the same kept tags, and its links. */
        boolean holds(Entries other) {
            return (
                nodes.entrySet().containsAll(other.nodes().entrySet()) &&
                links.containsAll(other.links()) &&
                kept.entrySet().containsAll(other.kept().entrySet())
            );
        }
    }

    /**
     * @param workspace a loaded workspace
     * @param findings  receives what there is to tell about its elements
     * @param kept      receives the {@code calm.} tags of its elements and relationships, which the architecture does not
     *                  show: {@link CalmOverlay} puts what they keep in its place
     * @return the architecture
     */
    ObjectNode toTree(@NonNull Workspace workspace, @NonNull Findings findings, @NonNull CalmOverlay.Kept kept) {
        val nodes = new TreeMap<String, JsonNode>();
        val links = new TreeMap<String, JsonNode>();
        val calmIds = calmIds(workspace);
        // by reference: `kept` takes its links in this order, which says who claims an identifier first
        new TreeMap<>(workspace.appIndex.elementByReferenceIndex).forEach((reference, element) ->
            add(APPLICATION, reference, element, nodes, links, findings, kept, calmIds)
        );
        new TreeMap<>(workspace.techIndex.elementByReferenceIndex).forEach((reference, element) ->
            add(TECHNOLOGY, reference, element, nodes, links, findings, kept, calmIds)
        );
        findings.documents().add(new Entries(nodes, links.keySet(), kept.nodes()));
        findUnheld(APPLICATION, workspace.appIndex, links.keySet(), findings);
        findUnheld(TECHNOLOGY, workspace.techIndex, links.keySet(), findings);
        passOver(
            APPLICATION,
            "",
            workspace.getApplication().getElements(),
            referencesByObject(workspace.appIndex),
            findings,
            kept.moments(),
            calmIds
        );
        passOver(
            TECHNOLOGY,
            "",
            workspace.getTechnology().getElements(),
            referencesByObject(workspace.techIndex),
            findings,
            kept.moments(),
            calmIds
        );

        val architecture = json.createObjectNode();
        architecture.put("$schema", SCHEMA);
        architecture.putArray("nodes").addAll(nodes.values());
        architecture.putArray("relationships").addAll(links.values());
        return architecture;
    }

    /**
     * Keeps the nodes of an index that are written under the reference of a holder with no {@code composed-of} from it.
     * The holder is what the reference has before the id of the element: an id that holds a dot is not cut.
     */
    private void findUnheld(String layer, ElementIndex index, Set<String> links, Findings findings) {
        index.elementByReferenceIndex.forEach((reference, element) -> {
            val step = "." + element.getId();
            if (!reference.endsWith(step)) {
                return;
            }
            val holder = reference.substring(0, reference.length() - step.length());
            if (!links.contains(identifier("composed-of", ends(layer + holder, layer + reference)))) {
                findings.unheld().put(layer + reference, holder);
            }
        });
    }

    /**
     * @return by identifier, what the {@code calm.unique-id} tags hold of the elements that have it, in the plateau of the
     *     workspace and in those under it: an element that a plateau removed is still in one under it
     */
    private static Map<String, Set<JsonNode>> calmIds(Workspace workspace) {
        val ids = new HashMap<String, Set<JsonNode>>();
        Stream.concat(
            Stream.of(new PlateauStep(null, workspace.appIndex, workspace.techIndex)),
            workspace.getSteps().stream()
        ).forEach(step ->
            Map.of(APPLICATION, step.application(), TECHNOLOGY, step.technology()).forEach((layer, index) ->
                index.elementByReferenceIndex.forEach((reference, element) ->
                    CalmTags.read(element.getTags().get(CalmTags.UNIQUE_ID)).ifPresent(id ->
                        ids.computeIfAbsent(layer + reference, absent -> new HashSet<>()).add(id)
                    )
                )
            )
        );
        return ids;
    }

    /** Each element of an index, as the object it is, with its reference: two equal ones stay two. */
    private static Map<Element, String> referencesByObject(ElementIndex index) {
        val references = new IdentityHashMap<Element, String>();
        index.elementByReferenceIndex.forEach((reference, element) -> references.put(element, reference));
        return references;
    }

    /**
     * Keeps the declarations of a layer that are not written from its index, since another one has their reference. An
     * element of the index keeps the reference found there, which the tree alone does not tell: one whose parent names
     * nothing is at the top of the tree.
     *
     * @param prefix the reference of the holder followed by a dot, or nothing at the top of the layer
     * @param moments the tags of moments that are read, as in {@link CalmOverlay.Kept}
     * @param calmIds as {@link #calmIds} finds them
     */
    private void passOver(
        String layer,
        String prefix,
        Set<Node> elements,
        Map<Element, String> indexed,
        Findings findings,
        Set<String> moments,
        Map<String, Set<JsonNode>> calmIds
    ) {
        for (val element : elements) {
            var reference = indexed.get(element);
            if (reference == null) {
                reference = prefix + element.getId();
                val nodes = new TreeMap<String, JsonNode>();
                val links = new TreeMap<String, JsonNode>();
                val aside = new Findings();
                val kept = new CalmOverlay.Kept(moments);
                add(layer, reference, element, nodes, links, aside, kept, calmIds);
                findings.emptyValues().addAll(aside.emptyValues());
                aside.ownReplaces().forEach((identifier, entries) ->
                    findings
                        .ownReplaces()
                        .computeIfAbsent(identifier, absent -> new HashSet<>())
                        .addAll(entries)
                );
                findings.passedOver().add(new Entries(nodes, links.keySet(), kept.nodes()));
            }
            passOver(layer, reference + ".", element.getElements(), indexed, findings, moments, calmIds);
        }
    }

    /**
     * Finds the declarations that no architecture holds, once all of them are made. Three things give one away: a
     * declaration passed over that no architecture holds; a {@code type} or an entry of {@code replaces} that equality of
     * elements does not see, among the declarations of one reference; a reference that a manifest declares and that has no
     * node.
     *
     * @param inFile   the declarations of the workspace file, by the identifier of their node
     * @param parsed   what the manifests declare, in every plateau
     * @param removed  the elements that the patches of the plateaus removed
     * @param findings the findings the architectures were made with; receives what is lost
     */
    void findLost(
        @NonNull Map<String, List<Declaration>> inFile,
        @NonNull ManifestParser.Parsed parsed,
        @NonNull Set<Removal.Ref> removed,
        @NonNull Findings findings
    ) {
        for (val declaration : findings.passedOver()) {
            if (
                findings
                    .documents()
                    .stream()
                    .noneMatch(document -> document.holds(declaration))
            ) {
                findings.lost().addAll(declaration.nodes().keySet());
            }
        }

        val inManifests = declarationsOf(parsed);
        inFile.forEach((identifier, declarations) ->
            findUnheldValues(
                identifier,
                Stream.concat(declarations.stream(), inManifests.getOrDefault(identifier, List.of()).stream()).toList(),
                findings
            )
        );

        val written = findings
            .documents()
            .stream()
            .flatMap(document -> document.nodes().keySet().stream())
            .collect(Collectors.toSet());
        findings.lost().addAll(unwritten(parsed.declared(), written, removed));
    }

    /**
     * @param declared the references that the manifests declare, by layer
     * @param written  the identifiers of the nodes of every architecture
     * @param removed  the elements that patches removed
     * @return the identifiers of the declared references that have no node and were not removed
     */
    static Set<String> unwritten(Map<String, Set<String>> declared, Set<String> written, Set<Removal.Ref> removed) {
        return declared
            .entrySet()
            .stream()
            .flatMap(layer ->
                layer
                    .getValue()
                    .stream()
                    .filter(reference -> !removed.contains(new Removal.Ref(layer.getKey(), reference)))
                    .map(reference -> layer.getKey() + ":" + reference)
            )
            .filter(identifier -> !written.contains(identifier))
            .collect(Collectors.toSet());
    }

    /** What the manifests declare of each element, nested ones included, by the identifier of its node. */
    private static Map<String, List<Declaration>> declarationsOf(ManifestParser.Parsed parsed) {
        val declarations = new HashMap<String, List<Declaration>>();
        parsed.elements().forEach((category, candidates) -> {
            val layer = category == Application.class ? APPLICATION : TECHNOLOGY;
            candidates.forEach(candidate ->
                declare(layer + candidate.getReference(), (Node) candidate.getElement(), declarations)
            );
        });
        return declarations;
    }

    private static void declare(String identifier, Node element, Map<String, List<Declaration>> declarations) {
        val replaces = element.getReplaces() instanceof Replaces kept ? kept.getWritten() : null;
        declarations
            .computeIfAbsent(identifier, absent -> new ArrayList<>())
            .add(new Declaration(element.getType(), replaces));
        element.getElements().forEach(child -> declare(identifier + "." + child.getId(), child, declarations));
    }

    /**
     * Holds the declarations of one reference to the nodes written for it: equality of elements sees neither
     * {@code type} nor how {@code replaces} is written, so one of two that differ by these only is dropped with no trace.
     * A reference declared once is what is written, and one with no node is told otherwise.
     */
    private void findUnheldValues(String identifier, List<Declaration> declarations, Findings findings) {
        val nodes = findings
            .documents()
            .stream()
            .map(document -> document.nodes().get(identifier))
            .filter(Objects::nonNull)
            .toList();
        if (declarations.size() < 2 || nodes.isEmpty()) {
            return;
        }
        val types = nodes
            .stream()
            .map(node -> node.get("node-type").asText())
            .collect(Collectors.toCollection(HashSet::new));
        // told as written another way, which its own line says
        if (findings.actors().containsKey(identifier)) {
            types.add("actor");
        }
        val replaced = nodes
            .stream()
            .flatMap(node -> entriesOf(node.path("metadata").get("replaces")))
            .collect(Collectors.toCollection(HashSet::new));
        // left out on purpose, so no declaration is lost for them
        replaced.addAll(findings.ownReplaces().getOrDefault(identifier, Set.of()));
        for (val declaration : declarations) {
            // an empty type is no type: it is counted with the empty values, once for the node
            findings.noteIfEmpty(declaration.type(), identifier, "type");
            val isTypeHeld = written(declaration.type()).map(types::contains).orElse(true);
            // without what is empty in it, as the metadata is written
            val areReplacesHeld = entriesOf(declaration.replaces())
                .flatMap(entry -> pruned(entry, List.of(), new Findings()).stream())
                .allMatch(replaced::contains);
            if (!isTypeHeld || !areReplacesHeld) {
                findings.lost().add(identifier);
            }
        }
    }

    /** The entries of a {@code replaces}: a value that is no list is its one entry, and none has none. */
    private static Stream<JsonNode> entriesOf(JsonNode replaces) {
        if (replaces == null) {
            return Stream.empty();
        }
        return replaces.isArray() ? StreamSupport.stream(replaces.spliterator(), false) : Stream.of(replaces);
    }

    /**
     * The moments are in the order of the plateaus received, with the dated ones {@link #inDateOrder}. The tree is in the
     * predecessors, so a moment may come before its predecessor.
     *
     * @param plateaus the plateaus of the workspace, in the order of {@code plateau list}
     * @param findings receives what there is to tell about the plateaus, in the order received
     * @return the timeline, whose details are beside it under the names of {@link #architectureFile}
     */
    ObjectNode toTimeline(@NonNull List<PlateauTree.Node> plateaus, @NonNull Findings findings) {
        // all of them first, so that what there is to tell is in the order received
        val built = new HashMap<String, ObjectNode>();
        plateaus.forEach(plateau -> built.put(plateau.id(), toMoment(plateau, findings)));

        val timeline = json.createObjectNode();
        timeline.put("$schema", TIMELINE_SCHEMA);
        val moments = timeline.putArray("moments");
        inDateOrder(plateaus).forEach(plateau -> moments.add(built.get(plateau.id())));
        return timeline;
    }

    /**
     * The official tool refuses a {@code valid-from} earlier than one listed before it, whatever the predecessors say.
     *
     * @param plateaus plateaus, in the order their moments would have with no date
     * @return the same, where the dated plateaus, in the order of their dates, take in turn the places that dated plateaus
     *     hold
     */
    static List<PlateauTree.Node> inDateOrder(@NonNull List<PlateauTree.Node> plateaus) {
        // the sort is stable: equal dates stay in the order received; `yyyy-mm-dd` sorts as the date does
        val dated = plateaus
            .stream()
            .filter(plateau -> isDate(plateau.horizon()))
            .sorted(Comparator.comparing(PlateauTree.Node::horizon))
            .iterator();
        return plateaus
            .stream()
            .map(place -> isDate(place.horizon()) ? dated.next() : place)
            .toList();
    }

    /**
     * @param plateau  a plateau of the workspace
     * @param findings receives what there is to tell about it
     * @return the moment that the plateau gives on its own: nothing of an import is in it
     */
    ObjectNode toMoment(@NonNull PlateauTree.Node plateau, @NonNull Findings findings) {
        findings.undescribedPlateaus().add(plateau.id());
        findings.noteIfEmpty(plateau.name(), plateau.id(), "name");
        findings.noteIfEmpty(plateau.horizon(), plateau.id(), "horizon");

        val name = written(plateau.name()).orElseGet(plateau::id);
        val moment = json
            .createObjectNode()
            .put("unique-id", plateau.id())
            .put("node-type", "moment")
            .put("name", name)
            .put("description", name);
        moment.putObject("details").put("detailed-architecture", architectureFile(plateau.id()));
        if (plateau.parent() != null) {
            moment.put("predecessor", plateau.parent());
        }
        written(plateau.horizon()).ifPresent(horizon -> {
            if (isDate(horizon)) {
                moment.put("valid-from", horizon);
            } else {
                findings.undatedPlateaus().add(plateau.id());
                moment.putObject("metadata").put("horizon", horizon);
            }
        });
        return moment;
    }

    /** A day that exists, written {@code yyyy-mm-dd}: a year, a month, a quarter or a half is not a date. */
    public static boolean isDate(String horizon) {
        if (horizon == null || !DAY.matcher(horizon).matches()) {
            return false;
        }
        try {
            LocalDate.parse(horizon);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * @param plateau the id of a plateau, or null for a workspace with none
     * @return the name of the file of its architecture
     */
    public static String architectureFile(String plateau) {
        return plateau == null ? "architecture.json" : plateau + ".architecture.json";
    }

    /**
     * @param document an architecture or a timeline
     * @return its text, indented, with line feeds on every system
     */
    @SneakyThrows
    public String toText(@NonNull ObjectNode document) {
        val indenter = new DefaultIndenter("  ", "\n");
        val printer = new DefaultPrettyPrinter().withObjectIndenter(indenter).withArrayIndenter(indenter);
        return json.writer(printer).writeValueAsString(document) + "\n";
    }

    /**
     * Whether a file holds what an export writes under its name, so that another export may write over it. The schema alone
     * does not tell: a CALM document written by hand names it too, but not its nodes and moments as {@link #toTree} and
     * {@link #toTimeline} do.
     *
     * @param name  the name of the file
     * @param bytes what it holds
     */
    boolean isExported(@NonNull String name, byte @NonNull [] bytes) {
        final JsonNode document;
        try {
            document = json.reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readTree(bytes);
        } catch (IOException e) {
            return false;
        }
        val isTimeline = TIMELINE_FILE.equals(name);
        val entries = document.path(isTimeline ? "moments" : "nodes");
        return (
            (isTimeline ? TIMELINE_SCHEMA : SCHEMA).equals(document.path("$schema").asText()) &&
            entries.isArray() &&
            StreamSupport.stream(entries.spliterator(), false).allMatch(entry -> {
                val identifier = entry.path("unique-id").asText();
                return isTimeline
                    ? architectureFile(identifier).equals(entry.at("/details/detailed-architecture").asText())
                    : identifier.startsWith(APPLICATION) || identifier.startsWith(TECHNOLOGY);
            })
        );
    }

    /** The node of an element, and the links the element is the start of. */
    private void add(
        String layer,
        String reference,
        Element element,
        Map<String, JsonNode> nodes,
        Map<String, JsonNode> links,
        Findings findings,
        CalmOverlay.Kept kept,
        Map<String, Set<JsonNode>> calmIds
    ) {
        val id = layer + reference;
        // the element as the warnings name it: its layer and its reference
        val told = layer.substring(0, layer.length() - 1) + " `" + reference + "`";
        findings.noteIfEmpty(element.getName(), id, "name");
        // the type as written, else the kind, which is never empty
        findings.noteIfEmpty(NodeTypes.effectiveType(element), id, "type");
        val name = written(element.getName()).orElse(element.getId());
        val description = written(element.getDescription());
        // the `calm.` tags of an imported element say what is written for it: no tags of its metadata, and no warning
        val own = new HashSet<String>();
        written(element.getName()).ifPresent(value -> own.add("name"));
        description.ifPresent(value -> own.add("description"));
        if (element instanceof AbstractElement typed && written(typed.getType()).isPresent()) {
            own.add("node-type");
        }
        val calm = new CalmOverlay.KeptNode(
            only(element.getTags(), tag -> CalmTags.isReadOnElement(tag) || kept.moments().contains(tag)),
            own
        );
        val isImported = !calm.tags().isEmpty();
        if (isImported) {
            kept.nodes().put(id, calm);
        }
        if (description.isEmpty() && !calm.gives("description")) {
            findings.undescribed().put(id, told);
        }
        // the keys are read by kind, as DanglingReferences does
        val applications = NodeKinds.hostsApplications(element.getKind())
            ? element.getApplications()
            : List.<String>of();
        var type = written(NodeTypes.effectiveType(element)).orElseGet(element::getKind);
        // CALM held or hosted by this actor, when the kept tag says so: what was imported is written as it was
        val isKeptActor = CalmTags.value(TextNode.valueOf("actor")).equals(calm.tags().get(CalmTags.tag("node-type")));
        if ("actor".equals(type) && !isKeptActor && !(element.getElements().isEmpty() && applications.isEmpty())) {
            type = element.getKind();
            val sentence =
                "the type `actor` of " + told + " is written `" + type + "`: CALM lets no actor hold or host";
            findings.actors().put(id, sentence);
        }
        val node = json
            .createObjectNode()
            .put("unique-id", id)
            .put("node-type", type)
            .put("name", name)
            .put("description", description.orElse(name));
        val metadata = json.createObjectNode();
        if (!isImported && !type.equals(element.getKind())) {
            metadata.put("kind", element.getKind());
        }
        qualify(id, element.getQualifiers(), except(element.getTags(), calm.tags()), metadata, findings);
        // as written, which the set of the references is not
        val replaces = element.getReplaces();
        JsonNode written = replaces instanceof Replaces asWritten ? asWritten.getWritten() : json.valueToTree(replaces);
        val calmId = CalmTags.read(element.getTags().get(CalmTags.UNIQUE_ID));
        if (calmId.isPresent()) {
            written = withoutItself(written, layer, id, calmId.get(), calmIds, findings);
        }
        pruned(written, List.of(id, "replaces"), findings).ifPresent(value -> metadata.set("replaces", value));
        attach(node, metadata, findings);
        nodes.put(id, node);

        // the child is told from the reference of its holder, never looked up from the object: equal twins would collide
        for (val child : element.getElements()) {
            contain("composed-of", id, id + "." + child.getId(), links);
        }
        for (val application : applications) {
            contain("deployed-in", id, APPLICATION + application, links);
        }
        for (val relationship : element.getRelationships()) {
            val destination = layer + relationship.getDestination();
            val identifier = identifierOfRelationship(id, destination, relationship);
            val link = connect(identifier, id, destination, links);
            findings.noteIfEmpty(relationship.getLabel(), identifier, "label");
            written(relationship.getLabel()).ifPresent(label -> link.put("description", label));
            val qualified = json.createObjectNode();
            val keptTags = only(relationship.getTags(), CalmTags::isReadOnRelationship);
            if (!keptTags.isEmpty()) {
                kept.links().put(identifier, keptTags);
            }
            qualify(
                identifier,
                relationship.getQualifiers(),
                except(relationship.getTags(), keptTags),
                qualified,
                findings
            );
            attach(link, qualified, findings);
        }
        if (NodeKinds.usesElements(element.getKind())) {
            for (val used : element.getUses()) {
                val destination = layer + used;
                val link = connect(identifier("uses", ends(id, destination)), id, destination, links);
                attach(link, json.createObjectNode().put("uses", true), findings);
            }
        }
    }

    /**
     * A {@code replaces} without the entries that name an element with the {@code calm.unique-id} of the node: the node
     * under another reference, as an import of a timeline writes it for one that moved or came back, which says nothing in
     * CALM. Each is kept in the findings, and gives its place to a null, which is not written, so that the other entries
     * keep theirs. A value that is no list is its one entry.
     */
    private JsonNode withoutItself(
        JsonNode replaces,
        String layer,
        String identifier,
        JsonNode calmId,
        Map<String, Set<JsonNode>> calmIds,
        Findings findings
    ) {
        val entries = entriesOf(replaces)
            .map(entry -> {
                if (!entry.isTextual() || !calmIds.getOrDefault(layer + entry.textValue(), Set.of()).contains(calmId)) {
                    return entry;
                }
                findings
                    .ownReplaces()
                    .computeIfAbsent(identifier, absent -> new HashSet<>())
                    .add(entry);
                return json.nullNode();
            })
            .toList();
        return replaces.isArray() ? json.createArrayNode().addAll(entries) : entries.get(0);
    }

    /** The tags whose name passes the test. */
    private static Map<String, String> only(Map<String, String> tags, Predicate<String> name) {
        val kept = new HashMap<>(tags);
        kept.keySet().removeIf(name.negate());
        return kept;
    }

    private static Map<String, String> except(Map<String, String> tags, Map<String, String> taken) {
        val left = new HashMap<>(tags);
        left.keySet().removeAll(taken.keySet());
        return left;
    }

    private void contain(String sort, String container, String contained, Map<String, JsonNode> links) {
        val type = json.createObjectNode();
        type.putObject(sort).put("container", container).putArray("nodes").add(contained);
        link(identifier(sort, ends(container, contained)), type, links);
    }

    private ObjectNode connect(String identifier, String source, String destination, Map<String, JsonNode> links) {
        val type = json.createObjectNode();
        val connects = type.putObject("connects");
        connects.putObject("source").put("node", source);
        connects.putObject("destination").put("node", destination);
        return link(identifier, type, links);
    }

    private ObjectNode link(String identifier, ObjectNode type, Map<String, JsonNode> links) {
        val link = json.createObjectNode().put("unique-id", identifier);
        link.set("relationship-type", type);
        links.put(identifier, link);
        return link;
    }

    /** The qualifiers in their order and the tags in the order of their keys, as far as there are any. */
    private static void qualify(
        String owner,
        Set<String> qualifiers,
        Map<String, String> tags,
        ObjectNode metadata,
        Findings findings
    ) {
        val sorted = new TreeSet<>(qualifiers);
        // a set holds the empty text once at most, so it needs no place in the list
        if (sorted.remove("")) {
            findings.noteIfEmpty("", owner, "qualifiers");
        }
        tags.forEach((key, value) -> findings.noteIfEmpty(value, owner, "tags", key));
        if (!sorted.isEmpty()) {
            sorted.forEach(metadata.putArray("qualifiers")::add);
        }
        if (!tags.isEmpty()) {
            val object = metadata.putObject("tags");
            new TreeMap<>(tags).forEach((key, value) -> object.put(key, written(value).orElse(null)));
        }
    }

    /**
     * A value without the empty texts, nulls, lists and maps it holds at any depth; empty when nothing is left. Each empty
     * text is kept in the findings, under the path to the value followed by its place in the value.
     */
    private Optional<JsonNode> pruned(JsonNode value, List<String> path, Findings findings) {
        if (value.isArray()) {
            val list = json.createArrayNode();
            for (var index = 0; index < value.size(); index++) {
                pruned(value.get(index), below(path, String.valueOf(index)), findings).ifPresent(list::add);
            }
            return Optional.<JsonNode>of(list).filter(kept -> !kept.isEmpty());
        }
        if (value.isObject()) {
            val map = json.createObjectNode();
            value
                .properties()
                .forEach(entry ->
                    pruned(entry.getValue(), below(path, entry.getKey()), findings).ifPresent(kept ->
                        map.set(entry.getKey(), kept)
                    )
                );
            return Optional.<JsonNode>of(map).filter(kept -> !kept.isEmpty());
        }
        // `textValue` is null for what is no text
        findings.noteIfEmpty(value.textValue(), path.toArray(String[]::new));
        return value.isNull() || "".equals(value.textValue()) ? Optional.empty() : Optional.of(value);
    }

    private static List<String> below(List<String> path, String step) {
        return Stream.concat(path.stream(), Stream.of(step)).toList();
    }

    /** Gives a node or a relationship its metadata, if it has any, and records what it holds there. */
    private static void attach(ObjectNode entry, ObjectNode metadata, Findings findings) {
        if (metadata.isEmpty()) {
            return;
        }
        entry.set("metadata", metadata);
        val identifier = entry.get("unique-id").asText();
        metadata.fieldNames().forEachRemaining(key ->
            findings
                .inMetadata()
                .computeIfAbsent(key, absent -> new HashSet<>())
                .add(identifier)
        );
    }

    private ArrayNode ends(String first, String second) {
        return json.createArrayNode().add(first).add(second);
    }

    /** An empty label is no label, and the order in which qualifiers and tags are written does not count. */
    private String identifierOfRelationship(String source, String destination, Relationship relationship) {
        val parts = ends(source, destination);
        parts.add(written(relationship.getLabel()).orElse(null));
        val qualifiers = parts.addArray();
        new TreeSet<>(relationship.getQualifiers()).forEach(qualifiers::add);
        val tags = parts.addObject();
        new TreeMap<>(relationship.getTags()).forEach(tags::put);
        return identifier("relationship", parts);
    }

    /** The identifier of a thing that has none of its own: its sort and the hash of what it is. */
    @SneakyThrows
    static String identifier(String sort, ArrayNode parts) {
        val digest = MessageDigest.getInstance("SHA-256").digest(parts.toString().getBytes(StandardCharsets.UTF_8));
        return sort + ":" + HexFormat.of().formatHex(digest);
    }

    /** An empty text counts as missing. */
    static Optional<String> written(String text) {
        return Optional.ofNullable(text).filter(value -> !value.isEmpty());
    }
}
