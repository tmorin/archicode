package io.morin.archicode.export;

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.resource.element.Element;
import io.morin.archicode.resource.element.NodeKinds;
import io.morin.archicode.resource.element.application.Relationship;
import io.morin.archicode.resource.plateau.PlateauTree;
import io.morin.archicode.workspace.NodeTypes;
import io.morin.archicode.workspace.Workspace;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.val;

/**
 * One loaded workspace as a CALM 1.4 architecture: a node for each element of the two layers and a relationship for each
 * link, whether a nesting, a hosted application, a relationship or a {@code uses}. Both lists are sorted by
 * {@code unique-id}, so that one workspace gives the same bytes on each run.
 * <p>
 * An identifier is made only of what the thing is. A node is its layer and reference ({@code application:shop.web}). A link
 * is its sort followed by a JSON array: the identifiers of its two ends and, for a relationship, its label, qualifiers and
 * tags. JSON keeps the parts apart whatever characters they hold.
 * <p>
 * Nothing is invented: a missing name is the id and a missing description is that name. An actor that holds or hosts takes
 * its kind as node type, since CALM refuses such an actor. A missing description and such an actor are kept in the
 * {@link Findings}, for the author to be told.
 * <p>
 * The plateaus of a workspace also make a CALM 1.4 timeline: a moment for each, which names the plateau it overrides as
 * its predecessor and the file of its architecture as its details. A horizon that is a date is the {@code valid-from} of
 * its moment; any other is kept as text in its metadata, and no date is made up from it. What a moment lacks or weakens
 * is kept in the {@link Findings} too.
 */
@ApplicationScoped
public class CalmMapper {

    static final String SCHEMA = "https://calm.finos.org/release/1.4/meta/calm.json";

    private static final String TIMELINE_SCHEMA = "https://calm.finos.org/release/1.4/meta/calm-timeline.json";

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
     */
    record Findings(
        Map<String, String> undescribed,
        Map<String, String> actors,
        List<String> undescribedPlateaus,
        List<String> undatedPlateaus
    ) {
        Findings() {
            this(new TreeMap<>(), new TreeMap<>(), new ArrayList<>(), new ArrayList<>());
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
            return sentences;
        }
    }

    /**
     * @param workspace a loaded workspace
     * @param findings  receives what there is to tell about its elements
     * @return the architecture
     */
    ObjectNode toTree(@NonNull Workspace workspace, @NonNull Findings findings) {
        val nodes = new TreeMap<String, JsonNode>();
        val links = new TreeMap<String, JsonNode>();
        workspace.appIndex.elementByReferenceIndex.forEach((reference, element) ->
            add(APPLICATION, reference, element, nodes, links, findings)
        );
        workspace.techIndex.elementByReferenceIndex.forEach((reference, element) ->
            add(TECHNOLOGY, reference, element, nodes, links, findings)
        );

        val architecture = json.createObjectNode();
        architecture.put("$schema", SCHEMA);
        architecture.putArray("nodes").addAll(nodes.values());
        architecture.putArray("relationships").addAll(links.values());
        return architecture;
    }

    /**
     * The moments are in the order of the plateaus received, except that the official tool refuses a {@code valid-from}
     * earlier than one listed before it, whatever the predecessors say: the dated plateaus, in the order of their dates,
     * take in turn the places that dated plateaus hold. The tree is in the predecessors, so a moment may come before its
     * predecessor.
     *
     * @param plateaus the plateaus of the workspace, in the order of {@code plateau list}
     * @param findings receives what there is to tell about the plateaus, in the order received
     * @return the timeline, whose details are beside it under the names of {@link #architectureFile}
     */
    ObjectNode toTimeline(@NonNull List<PlateauTree.Node> plateaus, @NonNull Findings findings) {
        for (val plateau : plateaus) {
            findings.undescribedPlateaus().add(plateau.id());
            if (written(plateau.horizon()).isPresent() && !isDate(plateau.horizon())) {
                findings.undatedPlateaus().add(plateau.id());
            }
        }

        // the sort is stable: equal dates stay in the order received; `yyyy-mm-dd` sorts as the date does
        val dated = plateaus
            .stream()
            .filter(plateau -> isDate(plateau.horizon()))
            .sorted(Comparator.comparing(PlateauTree.Node::horizon))
            .iterator();

        val timeline = json.createObjectNode();
        timeline.put("$schema", TIMELINE_SCHEMA);
        val moments = timeline.putArray("moments");
        for (val place : plateaus) {
            val plateau = isDate(place.horizon()) ? dated.next() : place;
            val name = written(plateau.name()).orElseGet(plateau::id);
            val moment = moments
                .addObject()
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
                    moment.putObject("metadata").put("horizon", horizon);
                }
            });
        }
        return timeline;
    }

    /** A day that exists, written {@code yyyy-mm-dd}: a year, a month, a quarter or a half is not a date. */
    private static boolean isDate(String horizon) {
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
    static String architectureFile(String plateau) {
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

    /** The node of an element, and the links the element is the start of. */
    private void add(
        String layer,
        String reference,
        Element element,
        Map<String, JsonNode> nodes,
        Map<String, JsonNode> links,
        Findings findings
    ) {
        val id = layer + reference;
        // the element as the warnings name it: its layer and its reference
        val told = layer.substring(0, layer.length() - 1) + " `" + reference + "`";
        val name = written(element.getName()).orElse(element.getId());
        val description = written(element.getDescription());
        if (description.isEmpty()) {
            findings.undescribed().put(id, told);
        }
        // the keys are read by kind, as DanglingReferences does
        val applications = NodeKinds.hostsApplications(element.getKind())
            ? element.getApplications()
            : List.<String>of();
        var type = written(NodeTypes.effectiveType(element)).orElseGet(element::getKind);
        if ("actor".equals(type) && !(element.getElements().isEmpty() && applications.isEmpty())) {
            type = element.getKind();
            val sentence =
                "the type `actor` of " + told + " is written `" + type + "`: CALM lets no actor hold or host";
            findings.actors().put(id, sentence);
        }
        nodes.put(
            id,
            json
                .createObjectNode()
                .put("unique-id", id)
                .put("node-type", type)
                .put("name", name)
                .put("description", description.orElse(name))
        );

        // the child is told from the reference of its holder, never looked up from the object: equal twins would collide
        for (val child : element.getElements()) {
            contain("composed-of", id, id + "." + child.getId(), links);
        }
        for (val application : applications) {
            contain("deployed-in", id, APPLICATION + application, links);
        }
        for (val relationship : element.getRelationships()) {
            val destination = layer + relationship.getDestination();
            connect(identifierOfRelationship(id, destination, relationship), id, destination, links);
        }
        if (NodeKinds.usesElements(element.getKind())) {
            for (val used : element.getUses()) {
                val destination = layer + used;
                connect(identifier("uses", ends(id, destination)), id, destination, links);
            }
        }
    }

    private void contain(String sort, String container, String contained, Map<String, JsonNode> links) {
        val type = json.createObjectNode();
        type.putObject(sort).put("container", container).putArray("nodes").add(contained);
        link(identifier(sort, ends(container, contained)), type, links);
    }

    private void connect(String identifier, String source, String destination, Map<String, JsonNode> links) {
        val type = json.createObjectNode();
        val connects = type.putObject("connects");
        connects.putObject("source").put("node", source);
        connects.putObject("destination").put("node", destination);
        link(identifier, type, links);
    }

    private void link(String identifier, ObjectNode type, Map<String, JsonNode> links) {
        val link = json.createObjectNode().put("unique-id", identifier);
        link.set("relationship-type", type);
        links.put(identifier, link);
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

    private static String identifier(String sort, ArrayNode parts) {
        return sort + ":" + parts;
    }

    /** An empty text counts as missing. */
    private static Optional<String> written(String text) {
        return Optional.ofNullable(text).filter(value -> !value.isEmpty());
    }
}
