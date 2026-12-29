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
import io.morin.archicode.workspace.NodeTypes;
import io.morin.archicode.workspace.Workspace;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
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
 */
@ApplicationScoped
public class CalmMapper {

    static final String SCHEMA = "https://calm.finos.org/release/1.4/meta/calm.json";

    private static final String APPLICATION = "application:";
    private static final String TECHNOLOGY = "technology:";

    /** Not the mapper of the project, which leaves out empty values: CALM wants its two lists even when empty. */
    private final JsonMapper json = JsonMapper.builder().build();

    /**
     * What there is to tell the author about the elements, gathered over the architectures: each element once, under its
     * identifier, which gives the order.
     *
     * @param undescribed the elements with no description, each as its layer and reference
     * @param actors      the sentences about the actors that are written as their kind
     */
    record Findings(Map<String, String> undescribed, Map<String, String> actors) {
        Findings() {
            this(new TreeMap<>(), new TreeMap<>());
        }

        /** The warnings, without {@code warning:} in front of them. */
        List<String> sentences() {
            val sentences = new ArrayList<String>();
            if (!undescribed.isEmpty()) {
                sentences.add("elements with no description, the name is written in its place: " + undescribed.size());
                undescribed.values().forEach(element -> sentences.add("no description: " + element));
            }
            sentences.addAll(actors.values());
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
     * @param architecture the architecture
     * @return its text, indented, with line feeds on every system
     */
    @SneakyThrows
    public String toText(@NonNull ObjectNode architecture) {
        val indenter = new DefaultIndenter("  ", "\n");
        val printer = new DefaultPrettyPrinter().withObjectIndenter(indenter).withArrayIndenter(indenter);
        return json.writer(printer).writeValueAsString(architecture) + "\n";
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
