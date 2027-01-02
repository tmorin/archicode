package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.morin.archicode.ArchiCodeException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.val;

/**
 * Puts back in their places in CALM what the {@code calm.} tags of a workspace keep, on the architecture that
 * {@link CalmMapper} built from the model. What the model holds (names, descriptions, node types, nestings, hostings, ends and
 * labels of links) is what is written: a kept name, description or node type only while the element has none of its own.
 * <p>
 * The identifiers kept replace those of the export, at the ends of the links too. A {@code composed-of} or a
 * {@code deployed-in} kept on its container takes again the members the model holds, in the order recorded. The links of one
 * {@code interacts} become one again; those that differ by their label or by a tag are written apart, and told.
 * <p>
 * The tags of a removed element went with it. What the {@code calm.imported} tags of the others say was there, and is not
 * written, is told: the values of the whole document, and each relationship that tags kept. What names a removed thing is
 * then taken out and told ({@link CalmNames}).
 * <p>
 * In an imported workspace with plateaus, or one imported from a timeline that has none left, each is overlaid with its
 * record, or with that of the nearest plateau under it ({@link CalmMoments}), whether or not the elements that hold the
 * record are in it. Once the records of a timeline are gone, each is overlaid with the parts of {@code calm.imported}
 * alone, and the export tells the loss of the values of the whole document with that of the moments.
 * <p>
 * No two nodes, and no two relationships, are written with one {@code unique-id}: when the tags of several give the same one,
 * as after a copy, one keeps it, the same on every run, and the others are written under another, which is told.
 */
final class CalmOverlay {

    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private static final String UNIQUE_ID = "unique-id";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String NODE_TYPE = "node-type";
    private static final String METADATA = "metadata";
    private static final String RELATIONSHIP_TYPE = "relationship-type";
    private static final String NODES = "nodes";
    private static final String RELATIONSHIPS = "relationships";
    private static final String CONNECTS = "connects";
    private static final String INTERACTS = "interacts";
    private static final String COMPOSED_OF = "composed-of";
    private static final String DEPLOYED_IN = "deployed-in";
    private static final String CONTAINER = "container";
    private static final String INTERFACES = "interfaces";

    /** What a tag of an element must hold, for those whose value the export looks into. */
    private static final Map<String, Predicate<JsonNode>> ELEMENT_SHAPES = Map.of(
        CalmTags.UNIQUE_ID,
        JsonNode::isTextual,
        CalmTags.WORKSPACE,
        JsonNode::isTextual,
        CalmTags.ABSENT,
        CalmOverlay::isTexts,
        CalmTags.COMPOSED_OF,
        value -> isShells(value, COMPOSED_OF),
        CalmTags.DEPLOYED_IN,
        value -> isShells(value, DEPLOYED_IN),
        CalmTags.UNHELD,
        CalmOverlay::isRelationships,
        CalmTags.IMPORTED,
        CalmOverlay::isImported
    );

    /** As {@link #ELEMENT_SHAPES}, for a tag of a relationship. */
    private static final Map<String, Predicate<JsonNode>> LINK_SHAPES = Map.of(
        CalmTags.UNIQUE_ID,
        JsonNode::isTextual,
        CalmTags.WORKSPACE,
        JsonNode::isTextual,
        CalmTags.tag(RELATIONSHIP_TYPE),
        CalmOverlay::isType
    );

    /** The tags of an element that keep no key of CALM, beside those of the moments. */
    private static final Set<String> OF_NO_KEY = Set.of(
        CalmTags.ABSENT,
        CalmTags.COMPOSED_OF,
        CalmTags.DEPLOYED_IN,
        CalmTags.UNHELD,
        CalmTags.WORKSPACE,
        CalmTags.IMPORTED
    );

    /**
     * What an imported workspace keeps for a plateau, wherever the elements that hold it are: that of the nearest plateau at
     * or under it that has a record.
     *
     * @param record   what the tag {@code calm.moment.<plateau>} of that plateau holds; null for a timeline whose records
     *                 are gone
     * @param imported the parts of the {@code calm.imported} tags that are of that plateau
     */
    record Moment(JsonNode record, List<JsonNode> imported) {}

    /**
     * The tags of an element that an export reads.
     *
     * @param tags by their name
     * @param own  which of {@code name}, {@code description} and {@code node-type} the element has of its own
     */
    record KeptNode(Map<String, String> tags, Set<String> own) {
        /** Whether the tags say what is written for a key, be it nothing. */
        boolean gives(String key) {
            return (
                tags.containsKey(CalmTags.tag(key)) ||
                CalmTags.read(tags.get(CalmTags.ABSENT))
                    .filter(absent -> entries(absent).anyMatch(entry -> key.equals(entry.textValue())))
                    .isPresent()
            );
        }
    }

    /**
     * What the mapper collects of an architecture.
     *
     * @param nodes the elements that have tags to read, by the identifier of their node
     * @param links the tags to read of the relationships that have some, by the identifier of their link
     * @param moments the names of the tags of moments to read on the elements: none but in a workspace imported from a
     *                timeline
     */
    record Kept(Map<String, KeptNode> nodes, Map<String, Map<String, String>> links, Set<String> moments) {
        /** The links keep the order in which they are added: that of their elements, then their place there. */
        Kept(Set<String> moments) {
            this(new HashMap<>(), new LinkedHashMap<>(), moments);
        }

        boolean isEmpty() {
            return nodes.isEmpty() && links.isEmpty();
        }

        /** The ids that the {@code calm.workspace} tags of the elements hold, without those that cannot be read. */
        Set<String> workspaces() {
            return nodes
                .values()
                .stream()
                .flatMap(node -> CalmTags.read(node.tags().get(CalmTags.WORKSPACE)).stream())
                .map(JsonNode::textValue)
                .collect(Collectors.toSet());
        }
    }

    /**
     * What the tags of one element or relationship hold.
     *
     * @param tags by their name, those that keep no key of CALM
     * @param keys the keys of CALM kept
     */
    private record Values(Map<String, JsonNode> tags, Map<String, JsonNode> keys) {}

    /** The nesting or the hosting that a node is the container of. */
    private record Nesting(String sort, String container) {}

    /**
     * One link of an {@code interacts}.
     *
     * @param link         the link of the model, as the export wrote it: its identifier, its label and its metadata
     * @param node         the node it goes to, by the identifier kept
     * @param relationship the relationship it gives alone, without its type and its metadata
     * @param keys         the keys of CALM that its tags keep
     * @param tags         all its tags, kept or not, by their name
     */
    private record Interaction(
        ObjectNode link,
        String node,
        ObjectNode relationship,
        Map<String, JsonNode> keys,
        Map<String, JsonNode> tags
    ) {
        /** Whether both may be one relationship: the same label, or none, and no tag with two values. */
        boolean agrees(Interaction other) {
            return (
                Objects.equals(link.get(DESCRIPTION), other.link.get(DESCRIPTION)) &&
                tags
                    .entrySet()
                    .stream()
                    .allMatch(tag -> tag.getValue().equals(other.tags.getOrDefault(tag.getKey(), tag.getValue())))
            );
        }
    }

    /**
     * A thing that is to have a {@code unique-id} of its own.
     *
     * @param kept the one that its tags give, or null
     * @param own  the one that the export gives a thing with no kept one
     * @param give receives the one it has
     */
    private record Claim(String kept, String own, Consumer<String> give) {}

    /** By the identifier that the export gives a node, the one it is written with. */
    private final Map<String, String> ids = new HashMap<>();
    /** By the identifier of a link, its place among those that have tags to read. */
    private final Map<String, Integer> places = new HashMap<>();
    /** The relationships that tags give an identifier: those of links, by the place of the first, then those of tags. */
    private final Map<Integer, ObjectNode> ofLinks = new TreeMap<>();
    private final List<ObjectNode> ofTags = new ArrayList<>();
    /** What {@link #claim} needs of these relationships, each by itself and not by what it equals. */
    private final Map<ObjectNode, Claim> claims = new IdentityHashMap<>();
    /** By relationship, its members in the order they had. */
    private final Map<String, List<String>> members = new HashMap<>();
    private final Map<Nesting, Set<String>> held = new HashMap<>();
    private final List<ObjectNode> relationships = new ArrayList<>();
    /** By shell, as the object it is, why it is left out when it has no member. */
    private final Map<JsonNode, String> ifEmpty = new IdentityHashMap<>();

    private CalmOverlay() {}

    /**
     * @param architecture the architecture built from the model, which is not changed
     * @param kept         the tags that the mapper collected with it
     * @param moment       what is kept for the plateau of this architecture, in place of what the elements that are in it
     *                     say of the whole document and of the import; null when no record is kept, or for an architecture with no plateau
     * @param notPutBack   receives a sentence for each thing that the import kept and that cannot be put back
     * @return the architecture with what the tags keep
     * @throws ArchiCodeException when a tag cannot be read back, with its name and what holds it
     */
    static ObjectNode apply(
        @NonNull ObjectNode architecture,
        @NonNull Kept kept,
        Moment moment,
        @NonNull Set<String> notPutBack
    ) {
        return new CalmOverlay().overlay(architecture.deepCopy(), kept, moment, notPutBack);
    }

    /**
     * @param element    the tags of an element
     * @param identifier the identifier that the export gives its node
     * @return by their name, what the tags that keep no key of CALM hold
     * @throws ArchiCodeException when a tag cannot be read back, as {@link #apply} does
     */
    static Map<String, JsonNode> values(@NonNull KeptNode element, @NonNull String identifier) {
        return read(element.tags(), OF_NO_KEY, ELEMENT_SHAPES, CalmMapper.Findings.named(identifier)).tags();
    }

    private ObjectNode overlay(ObjectNode architecture, Kept kept, Moment moment, Set<String> notPutBack) {
        val nodes = new ArrayList<ObjectNode>();
        architecture.get(NODES).forEach(node -> nodes.add((ObjectNode) node));
        // by the identifier that the export gives each node
        val values = new LinkedHashMap<String, Values>();
        // the keys of the document that it did not have, and that the export would write
        val absentKeys = new ArrayList<String>();
        // what the import says it kept: the names of the values of the whole document, and the relationships in tags
        val documentNames = new TreeSet<String>();
        val tagged = new TreeSet<String>();
        // the keys that the document did not have, and that the export is not to write even without its baseline
        val neverThere = new TreeSet<String>();
        // the names that named nothing in the imported document
        val dangling = new HashSet<List<String>>();
        // what the import says it kept, and what is kept for the whole document: of the moment, else of the elements
        val imports = new ArrayList<JsonNode>();
        val documents = new ArrayList<JsonNode>();
        for (val node : nodes) {
            val id = node.get(UNIQUE_ID).textValue();
            val element = kept.nodes().getOrDefault(id, new KeptNode(Map.of(), Set.of()));
            val read = read(element.tags(), OF_NO_KEY, ELEMENT_SHAPES, CalmMapper.Findings.named(id));
            values.put(id, read);
            if (moment == null) {
                Optional.ofNullable(read.tags().get(CalmTags.IMPORTED)).ifPresent(imports::add);
                Optional.ofNullable(read.tags().get(CalmTags.MOMENT_BASELINE)).ifPresent(documents::add);
            }
        }
        if (moment != null) {
            imports.addAll(moment.imported());
            Optional.ofNullable(moment.record()).ifPresent(documents::add);
        }
        imports.forEach(imported -> {
            documentNames.addAll(texts(imported.path("document")));
            tagged.addAll(texts(imported.path("tagged")));
            neverThere.addAll(texts(imported.path("absent")));
            entries(imported.path("dangling")).forEach(name -> dangling.add(texts(name)));
        });
        documents.forEach(document -> {
            document
                .path("document")
                .properties()
                .forEach(key -> architecture.set(key.getKey(), key.getValue().deepCopy()));
            entries(document.path("absent")).forEach(key -> absentKeys.add(key.textValue()));
            document
                .path("members")
                .properties()
                .forEach(list -> members.put(list.getKey(), texts(list.getValue())));
        });
        val hasBaseline = !documents.isEmpty();
        // the nodes are in the order of the identifiers that the export gives them
        claim(
            values
                .entrySet()
                .stream()
                .map(node ->
                    new Claim(keptId(node.getValue().keys()), node.getKey(), given -> ids.put(node.getKey(), given))
                )
                .toList(),
            "node",
            notPutBack
        );

        val nestings = new ArrayList<ObjectNode>();
        kept.links()
            .keySet()
            .forEach(identifier -> places.put(identifier, places.size()));
        link(architecture.get(RELATIONSHIPS), kept, nestings, notPutBack);

        val written = new LinkedHashSet<Nesting>();
        for (val node : nodes) {
            val id = node.get(UNIQUE_ID).textValue();
            val read = values.get(id);
            val own = kept.nodes().containsKey(id) ? kept.nodes().get(id).own() : Set.<String>of();
            // the record of members went with the baseline
            shells(COMPOSED_OF, id, read.tags().get(CalmTags.COMPOSED_OF), written, !hasBaseline);
            shells(DEPLOYED_IN, id, read.tags().get(CalmTags.DEPLOYED_IN), written, !hasBaseline);
            entries(read.tags().getOrDefault(CalmTags.UNHELD, JSON.arrayNode())).forEach(unheld ->
                keptByTags((ObjectNode) unheld, id)
            );
            putBack(node, read, own);
            node.put(UNIQUE_ID, id(id));
        }
        // those of an architecture with no node, which no element of it can keep
        if (moment != null && moment.record() != null) {
            entries(moment.record().path("unheld")).forEach(unheld ->
                keptByTags(unheld.<ObjectNode>deepCopy(), "moment")
            );
        }
        // a nesting or a hosting that no kept relationship takes is written as the export writes it
        for (val link : nestings) {
            val sort = link.get(RELATIONSHIP_TYPE).fieldNames().next();
            val body = (ObjectNode) link.get(RELATIONSHIP_TYPE).get(sort);
            if (!written.contains(new Nesting(sort, body.get(CONTAINER).textValue()))) {
                body.put(CONTAINER, id(body.get(CONTAINER).textValue()));
                val member = id(body.get(NODES).get(0).textValue());
                body.putArray(NODES).add(member);
                relationships.add(link);
            }
        }

        if (!hasBaseline) {
            // an `options` architecture that the official tool accepts only without the `$schema` of the export
            if (neverThere.contains("$schema") || documentNames.contains("$schema")) {
                absentKeys.add("$schema");
            }
            if (neverThere.contains(RELATIONSHIPS)) {
                absentKeys.add(RELATIONSHIPS);
            }
            // a moment with no record is of a timeline whose records are gone: one line of the export tells them all
            if (moment == null && !documentNames.isEmpty()) {
                notPutBack.add(
                    "the values of the whole document are gone with the element that held them: " + told(documentNames)
                );
            }
        }
        relationships.forEach(relationship -> tagged.remove(relationship.path(UNIQUE_ID).textValue()));
        tagged.forEach(identifier ->
            notPutBack.add("the relationship `" + identifier + "` is gone with the element that held it in its tags")
        );

        ownInterfaces(values, nodes, notPutBack);

        architecture.putArray(NODES).addAll(sorted(nodes));
        val all = architecture.putArray(RELATIONSHIPS).addAll(relationships);
        // what is left out claims no identifier, and what is told of the others names the one they have
        CalmNames.prune(architecture, dangling, ifEmpty, () -> identify(all, notPutBack), notPutBack);
        architecture.putArray(RELATIONSHIPS).addAll(sorted(entries(all).map(ObjectNode.class::cast).toList()));
        if (architecture.get(RELATIONSHIPS).isEmpty() && absentKeys.contains(RELATIONSHIPS)) {
            architecture.remove(RELATIONSHIPS);
        }
        if (absentKeys.contains("$schema")) {
            architecture.remove("$schema");
        }
        return architecture;
    }

    /**
     * Takes each link of the model: a nesting or a hosting is set aside until its container is written, and any other becomes
     * a relationship, alone or with the other links of its {@code interacts}.
     */
    private void link(JsonNode links, Kept kept, List<ObjectNode> nestings, Set<String> notPutBack) {
        // the links of each `interacts` from each actor
        val interactions = new LinkedHashMap<List<String>, List<Interaction>>();
        for (val entry : links) {
            val link = (ObjectNode) entry;
            val identifier = link.get(UNIQUE_ID).textValue();
            val type = (ObjectNode) link.get(RELATIONSHIP_TYPE);
            val sort = type.fieldNames().next();
            val body = (ObjectNode) type.get(sort);
            if (!CONNECTS.equals(sort)) {
                held.computeIfAbsent(new Nesting(sort, body.get(CONTAINER).textValue()), absent -> new TreeSet<>()).add(
                    id(body.get(NODES).get(0).textValue())
                );
                nestings.add(link);
                continue;
            }
            val source = body.get("source").get("node").textValue();
            val destination = body.get("destination").get("node").textValue();
            val tags = kept.links().get(identifier);
            ((ObjectNode) body.get("source")).put("node", id(source));
            ((ObjectNode) body.get("destination")).put("node", id(destination));
            if (tags == null) {
                relationships.add(link);
                continue;
            }
            val read = read(
                tags,
                Set.of(CalmTags.WORKSPACE),
                LINK_SHAPES,
                "the relationship from " +
                    CalmMapper.Findings.named(source) +
                    " to " +
                    CalmMapper.Findings.named(destination)
            );
            val uniqueId = read.keys().containsKey(UNIQUE_ID) ? read.keys().get(UNIQUE_ID).textValue() : identifier;
            val keptType = read.keys().getOrDefault(RELATIONSHIP_TYPE, JSON.objectNode());
            val added = (ObjectNode) link.get(METADATA);
            val relationship = JSON.objectNode().put(UNIQUE_ID, uniqueId);
            if (link.has(DESCRIPTION)) {
                relationship.set(DESCRIPTION, link.get(DESCRIPTION));
            }
            val own = link.has(DESCRIPTION) ? Set.of(DESCRIPTION) : Set.<String>of();
            read.keys().forEach((key, value) -> {
                if (!Set.of(UNIQUE_ID, RELATIONSHIP_TYPE, METADATA).contains(key) && !own.contains(key)) {
                    relationship.set(key, value);
                }
            });
            if (keptType.has(INTERACTS)) {
                val all = new HashMap<String, JsonNode>();
                tags.forEach((name, text) -> all.put(name, TextNode.valueOf(text)));
                link.path(METADATA)
                    .path("tags")
                    .properties()
                    .forEach(tag -> all.put(tag.getKey(), tag.getValue()));
                interactions
                    .computeIfAbsent(List.of(uniqueId, source), absent -> new ArrayList<>())
                    .add(new Interaction(link, id(destination), relationship, read.keys(), all));
            } else {
                relationship.set(RELATIONSHIP_TYPE, merged(keptType, type));
                attach(relationship, added, read.keys().get(METADATA));
                relationships.add(relationship);
                if (read.keys().containsKey(UNIQUE_ID)) {
                    ofLink(relationship, identifier, List.of(identifier));
                }
            }
        }
        interactions.forEach((key, ofOne) -> interact(key.get(0), id(key.get(1)), ofOne, notPutBack));
    }

    /**
     * Writes the links of one {@code interacts} from one actor: as one relationship while they agree, else as one for each
     * set of links that do. In the order of the members, each link joins the first set all of which it agrees with. The
     * first set keeps the {@code unique-id}, and each other takes the identifier of its first link.
     */
    private void interact(String uniqueId, String actor, List<Interaction> links, Set<String> notPutBack) {
        val record = members.getOrDefault(uniqueId, List.of());
        val order = ordered(record, links.stream().map(Interaction::node).collect(Collectors.toSet()));
        val sets = new ArrayList<List<Interaction>>();
        links
            .stream()
            .sorted(Comparator.comparingInt(link -> order.indexOf(link.node())))
            .forEach(link ->
                sets
                    .stream()
                    .filter(set -> set.stream().allMatch(link::agrees))
                    .findFirst()
                    .orElseGet(() -> {
                        val set = new ArrayList<Interaction>();
                        sets.add(set);
                        return set;
                    })
                    .add(link)
            );

        var isFirst = true;
        for (val set : sets) {
            val relationship = JSON.objectNode();
            set.forEach(link -> relationship.setAll(link.relationship()));
            if (!isFirst) {
                relationship.set(UNIQUE_ID, set.get(0).link().get(UNIQUE_ID));
            } else if (set.get(0).keys().containsKey(UNIQUE_ID)) {
                ofLink(
                    relationship,
                    set.get(0).link().get(UNIQUE_ID).textValue(),
                    set
                        .stream()
                        .map(link -> link.link().get(UNIQUE_ID).textValue())
                        .toList()
                );
            }
            isFirst = false;
            val type = JSON.objectNode();
            type.putObject(INTERACTS).put("actor", actor);
            val written = (ObjectNode) merged(set.get(0).keys().get(RELATIONSHIP_TYPE), type);
            val nodes = ((ObjectNode) written.get(INTERACTS)).putArray(NODES);
            ordered(record, set.stream().map(Interaction::node).collect(Collectors.toSet())).forEach(nodes::add);
            relationship.set(RELATIONSHIP_TYPE, written);
            val added = set
                .stream()
                .map(link -> (ObjectNode) link.link().get(METADATA))
                .filter(Objects::nonNull)
                .reduce(JSON.objectNode(), (first, second) -> (ObjectNode) merged(first, second));
            val keptMetadata = set
                .stream()
                .map(link -> link.keys().get(METADATA))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
            attach(relationship, added.isEmpty() ? null : added, keptMetadata);
            relationships.add(relationship);
        }
        if (sets.size() > 1) {
            notPutBack.add(
                "the links of the relationship `%s` differ: it is written as %d relationships".formatted(
                    uniqueId,
                    sets.size()
                )
            );
        }
    }

    /**
     * Writes the relationships of one sort that a container keeps, each with the members that only the tags have and those the
     * model holds. A member that no record names goes to the first of them.
     */
    private void shells(String sort, String container, JsonNode shells, Set<Nesting> written, boolean isRecordGone) {
        if (shells == null) {
            return;
        }
        val nesting = new Nesting(sort, container);
        written.add(nesting);
        val children = held.getOrDefault(nesting, Set.of());
        var unrecorded = new TreeSet<>(children);
        for (val shell : shells) {
            unrecorded.removeAll(members.getOrDefault(shell.get(UNIQUE_ID).textValue(), List.of()));
        }
        var isFirst = true;
        for (val shell : shells) {
            val body = (ObjectNode) shell.get(RELATIONSHIP_TYPE).get(sort);
            val record = members.getOrDefault(shell.get(UNIQUE_ID).textValue(), List.of());
            val own = new LinkedHashSet<>(texts(body.get(NODES)));
            record.stream().filter(children::contains).forEach(own::add);
            own.addAll(unrecorded);
            unrecorded = new TreeSet<>();
            body.put(CONTAINER, id(container));
            val nodes = body.putArray(NODES);
            ordered(record, own).forEach(nodes::add);
            keptByTags((ObjectNode) shell, container);
            // without the record, the first took every member the model holds
            ifEmpty.put(
                shell,
                isRecordGone && !isFirst && !children.isEmpty()
                    ? "the record of the grouping is gone, and every member of the node `" +
                          id(container) +
                          "` is written in another relationship"
                    : CalmNames.NO_MEMBER
            );
            isFirst = false;
        }
    }

    private String id(String identifier) {
        return ids.getOrDefault(identifier, identifier);
    }

    /**
     * Takes note that the tags of links give a relationship its identifier.
     *
     * @param own   the identifier of the export, for one that does not keep it
     * @param links the identifiers of its links, the first of which in the model says when it claims
     */
    private void ofLink(ObjectNode relationship, String own, List<String> links) {
        ofLinks.put(links.stream().mapToInt(places::get).min().orElseThrow(), relationship);
        claimBy(relationship, own);
    }

    /**
     * Writes a relationship that the tags of an element keep whole or as a shell, or that the record of a moment keeps.
     *
     * @param holder the identifier that the export gives the element, or {@code moment} for a record
     */
    private void keptByTags(ObjectNode relationship, String holder) {
        val sorts = relationship.path(RELATIONSHIP_TYPE).fieldNames();
        val parts = JSON.arrayNode().add(holder).add(relationship.get(UNIQUE_ID));
        relationships.add(relationship);
        ofTags.add(relationship);
        claimBy(relationship, CalmMapper.identifier(sorts.hasNext() ? sorts.next() : "relationship", parts));
    }

    private void claimBy(ObjectNode relationship, String own) {
        val kept = relationship.get(UNIQUE_ID).textValue();
        claims.put(relationship, new Claim(kept, own, given -> relationship.put(UNIQUE_ID, given)));
    }

    /** Gives the relationships that are written their identifiers: those of links claim first, then those of tags. */
    private void identify(ArrayNode written, Set<String> notPutBack) {
        val left = Collections.<JsonNode>newSetFromMap(new IdentityHashMap<>());
        written.forEach(left::add);
        val claimed = Stream.concat(ofLinks.values().stream(), ofTags.stream()).filter(left::contains).map(claims::get);
        val others = entries(written)
            .map(ObjectNode.class::cast)
            .filter(relationship -> !claims.containsKey(relationship))
            .map(relationship ->
                new Claim(null, relationship.get(UNIQUE_ID).textValue(), given -> relationship.put(UNIQUE_ID, given))
            );
        claim(Stream.concat(claimed, others).toList(), "relationship", notPutBack);
    }

    /**
     * Gives each an identifier that no other has. Of those whose tags give one identifier, the first keeps it. The others,
     * and those whose tags give none, then take their own, with a number while it is taken.
     */
    private static void claim(List<Claim> claims, String what, Set<String> notPutBack) {
        val taken = new HashSet<String>();
        val others = new ArrayList<Claim>();
        for (val claim : claims) {
            if (claim.kept() != null && taken.add(claim.kept())) {
                claim.give().accept(claim.kept());
                continue;
            }
            if (claim.kept() != null) {
                notPutBack.add(
                    "more than one %s has the `unique-id` `%s` in its tags: one keeps it".formatted(what, claim.kept())
                );
            }
            others.add(claim);
        }
        others.forEach(claim -> claim.give().accept(free(claim.own(), taken)));
    }

    /** The identifier, or the first of its numbered ones that is not taken; it is then taken. */
    static String free(String identifier, Set<String> taken) {
        var free = identifier;
        for (var number = 2; !taken.add(free); number++) {
            free = identifier + "-" + number;
        }
        return free;
    }

    private static String keptId(Map<String, JsonNode> keys) {
        return keys.containsKey(UNIQUE_ID) ? keys.get(UNIQUE_ID).textValue() : null;
    }

    /**
     * On a node that did not keep its {@code unique-id}, as the copy of another, writes under its own name each interface
     * that the keeper also has, and the links that end there name it so.
     *
     * @param values what the tags of each node hold, by the identifier that the export gives it
     * @param nodes  the nodes, with the identifiers they are written with
     */
    private void ownInterfaces(Map<String, Values> values, List<ObjectNode> nodes, Set<String> notPutBack) {
        val byId = nodes.stream().collect(Collectors.toMap(node -> node.get(UNIQUE_ID).textValue(), node -> node));
        val taken = nodes.stream().flatMap(CalmOverlay::interfaceIds).collect(Collectors.toCollection(HashSet::new));
        values.forEach((own, read) -> {
            val kept = keptId(read.keys());
            val id = id(own);
            if (kept == null || kept.equals(id)) {
                return;
            }
            val ofKeeper = interfaceIds(byId.get(kept)).collect(Collectors.toSet());
            for (val entry : byId.get(id).path(INTERFACES)) {
                val name = entry.path(UNIQUE_ID);
                if (name.isTextual() && ofKeeper.contains(name.textValue())) {
                    val written = free(name.textValue() + ":" + id, taken);
                    ((ObjectNode) entry).put(UNIQUE_ID, written);
                    rename(id, name.textValue(), written);
                    notPutBack.add(
                        "the interface `%s` of the node `%s` is written as `%s`: another node has that `unique-id`".formatted(
                            name.textValue(),
                            id,
                            written
                        )
                    );
                }
            }
        });
    }

    /** Renames an interface of a node at the ends of the links. */
    private void rename(String node, String name, String written) {
        for (val relationship : relationships) {
            for (val side : List.of("source", "destination")) {
                val end = relationship.path(RELATIONSHIP_TYPE).path(CONNECTS).path(side);
                if (node.equals(end.path("node").textValue()) && end.path(INTERFACES) instanceof ArrayNode interfaces) {
                    for (var i = 0; i < interfaces.size(); i++) {
                        if (name.equals(interfaces.get(i).textValue())) {
                            interfaces.set(i, TextNode.valueOf(written));
                        }
                    }
                }
            }
        }
    }

    private static Stream<String> interfaceIds(JsonNode node) {
        return entries(node.path(INTERFACES))
            .map(entry -> entry.path(UNIQUE_ID))
            .filter(JsonNode::isTextual)
            .map(JsonNode::textValue);
    }

    /** The names of the values of the whole document as a sentence lists them: the keys, then the order of members. */
    private static String told(Set<String> names) {
        val keys = names
            .stream()
            .filter(name -> !"members".equals(name))
            .map(name -> CalmTags.KEY_NAMED_MEMBERS.equals(name) ? "members" : name)
            .sorted()
            .map(name -> "`" + name + "`");
        val order = names.contains("members")
            ? Stream.of("the order and grouping of the members")
            : Stream.<String>empty();
        return Stream.concat(keys, order).collect(Collectors.joining(", "));
    }

    /** The members in the order recorded, then those of no record; with no record, in the order of their identifiers. */
    private static List<String> ordered(List<String> record, Set<String> members) {
        return Stream.concat(
            record.stream().filter(members::contains),
            members
                .stream()
                .filter(member -> !record.contains(member))
                .sorted()
        ).toList();
    }

    /** The identifier of a node, its kept keys and its kept metadata. */
    private static void putBack(ObjectNode node, Values read, Set<String> own) {
        val absent = read.tags().getOrDefault(CalmTags.ABSENT, JSON.arrayNode());
        entries(absent)
            .map(JsonNode::textValue)
            .filter(key -> Set.of(NAME, DESCRIPTION, NODE_TYPE).contains(key) && !own.contains(key))
            .forEach(node::remove);
        read.keys().forEach((key, value) -> {
            if (!METADATA.equals(key) && !own.contains(key)) {
                node.set(key, value);
            }
        });
        attach(node, (ObjectNode) node.get(METADATA), read.keys().get(METADATA));
    }

    /** Gives an entry the metadata that was kept with what was added since: an object gets the keys, a list one more object. */
    static void attach(ObjectNode entry, ObjectNode added, JsonNode kept) {
        if (kept == null) {
            if (added != null) {
                entry.set(METADATA, added);
            }
        } else if (added == null) {
            entry.set(METADATA, kept);
        } else if (kept.isObject()) {
            entry.set(METADATA, merged(kept, added));
        } else {
            val list = kept.isArray() ? (ArrayNode) kept.deepCopy() : JSON.arrayNode().add(kept);
            entry.set(METADATA, list.add(added));
        }
    }

    /** Two values as one: the keys of two objects, the entries of two lists; else the second. */
    private static JsonNode merged(JsonNode first, JsonNode second) {
        if (first.isObject() && second.isObject()) {
            val object = (ObjectNode) first.deepCopy();
            second
                .properties()
                .forEach(field ->
                    object.set(
                        field.getKey(),
                        object.has(field.getKey())
                            ? merged(object.get(field.getKey()), field.getValue())
                            : field.getValue()
                    )
                );
            return object;
        }
        if (first.isArray() && second.isArray()) {
            val list = (ArrayNode) first.deepCopy();
            entries(second)
                .filter(value -> entries(first).noneMatch(value::equals))
                .forEach(list::add);
            return list;
        }
        return second;
    }

    /** Reads every tag, whether the export writes its value or not: one that cannot be read back is never dropped. */
    private static Values read(
        Map<String, String> tags,
        Set<String> ofNoKey,
        Map<String, Predicate<JsonNode>> shapes,
        String holder
    ) {
        val values = new Values(new HashMap<>(), new TreeMap<>());
        new TreeMap<>(tags).forEach((name, text) -> {
            // of the tags of a relationship, none of a moment is read
            val isOfMoment = name.startsWith(CalmTags.MOMENTS);
            val isOfNoKey = isOfMoment || ofNoKey.contains(name);
            val key = isOfNoKey ? name : CalmTags.key(name).orElse(null);
            val value = CalmTags.read(text).orElse(null);
            final Predicate<JsonNode> shape;
            if (isOfMoment) {
                shape = CalmOverlay::isRecord;
            } else {
                shape = key == null ? null : shapes.get(isOfNoKey ? name : CalmTags.tag(key));
            }
            if (key == null || value == null || (shape != null && !shape.test(value))) {
                throw new ArchiCodeException(
                    "the tag `%s` of %s cannot be read back: restore the value it had, or remove the tag",
                    name,
                    holder
                );
            }
            (isOfNoKey ? values.tags() : values.keys()).put(key, value);
        });
        return values;
    }

    private static boolean isTexts(JsonNode value) {
        return value.isArray() && entries(value).allMatch(JsonNode::isTextual);
    }

    private static boolean isRelationships(JsonNode value) {
        return value.isArray() && entries(value).allMatch(entry -> entry.path(UNIQUE_ID).isTextual());
    }

    private static boolean isShells(JsonNode value, String sort) {
        return (
            isRelationships(value) &&
            entries(value).allMatch(shell -> isTexts(shell.path(RELATIONSHIP_TYPE).path(sort).path(NODES)))
        );
    }

    /** What an architecture alone keeps, or one such part for each plateau of a timeline. */
    private static boolean isImported(JsonNode value) {
        val moments = value.path("moments");
        return (
            isImportedOfOne(value) &&
            (moments.isMissingNode() || (moments.isObject() && entries(moments).allMatch(CalmOverlay::isImportedOfOne)))
        );
    }

    private static boolean isImportedOfOne(JsonNode value) {
        val dangling = value.path("dangling");
        return (
            value.isObject() &&
            Stream.of("document", "tagged", "absent").allMatch(part -> !value.has(part) || isTexts(value.get(part))) &&
            (dangling.isMissingNode() || (dangling.isArray() && entries(dangling).allMatch(CalmOverlay::isTexts)))
        );
    }

    /** What a tag of a moment holds: of an architecture alone, only what {@link #isBaseline} tells. */
    private static boolean isRecord(JsonNode value) {
        val timeline = value.path("timeline");
        val moment = value.path("moment");
        val unsorted = value.path("unsorted");
        return (
            isBaseline(value) &&
            (unsorted.isMissingNode() || (unsorted.isObject() && entries(unsorted).allMatch(JsonNode::isTextual))) &&
            (!value.has("unheld") || isRelationships(value.get("unheld"))) &&
            (timeline.isMissingNode() || (timeline.isObject() && !timeline.has("moments"))) &&
            (moment.isMissingNode() || isOfMoment(moment))
        );
    }

    private static boolean isOfMoment(JsonNode moment) {
        val values = moment.path("values");
        val earlier = moment.path("earlier");
        return (
            moment.path("position").isInt() &&
            (values.isMissingNode() || values.isObject()) &&
            (!moment.has("absent") || isTexts(moment.get("absent"))) &&
            (earlier.isMissingNode() || (isTexts(earlier) && earlier.size() == 2))
        );
    }

    private static boolean isBaseline(JsonNode value) {
        val document = value.path("document");
        val members = value.path("members");
        return (
            value.isObject() &&
            (document.isMissingNode() || document.isObject()) &&
            Stream.of(NODES, RELATIONSHIPS).noneMatch(document::has) &&
            (!value.has("absent") || isTexts(value.get("absent"))) &&
            (members.isMissingNode() || (members.isObject() && entries(members).allMatch(CalmOverlay::isTexts)))
        );
    }

    private static boolean isType(JsonNode value) {
        return (
            value.isObject() &&
            Stream.of(
                value.path(CONNECTS),
                value.path(INTERACTS),
                value.path(CONNECTS).path("source"),
                value.path(CONNECTS).path("destination")
            ).allMatch(part -> part.isMissingNode() || part.isObject())
        );
    }

    private static Stream<JsonNode> entries(JsonNode list) {
        return StreamSupport.stream(list.spliterator(), false);
    }

    private static List<String> texts(JsonNode list) {
        return entries(list).map(JsonNode::textValue).toList();
    }

    private static List<ObjectNode> sorted(List<ObjectNode> entries) {
        return entries
            .stream()
            .sorted(Comparator.comparing(entry -> entry.path(UNIQUE_ID).asText()))
            .toList();
    }
}
