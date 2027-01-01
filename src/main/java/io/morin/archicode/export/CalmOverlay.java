package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.ArchiCodeException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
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
 * {@code interacts} become one again.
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
        CalmTags.MOMENT_BASELINE,
        CalmOverlay::isBaseline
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

    /** The tags of an element that keep no key of CALM. */
    private static final Set<String> OF_NO_KEY = Set.of(
        CalmTags.ABSENT,
        CalmTags.COMPOSED_OF,
        CalmTags.DEPLOYED_IN,
        CalmTags.UNHELD,
        CalmTags.WORKSPACE,
        CalmTags.MOMENT_BASELINE
    );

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
     */
    record Kept(Map<String, KeptNode> nodes, Map<String, Map<String, String>> links) {
        Kept() {
            this(new HashMap<>(), new HashMap<>());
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

    /** The links of one {@code interacts} from one actor, on their way to one relationship. */
    private record Interaction(ObjectNode relationship, Set<String> nodes, ObjectNode added, JsonNode kept) {}

    /** By the identifier that the export gives a node, the one that was kept. */
    private final Map<String, String> ids = new HashMap<>();
    /** By relationship, its members in the order they had. */
    private final Map<String, List<String>> members = new HashMap<>();
    private final Map<Nesting, Set<String>> held = new HashMap<>();
    private final List<ObjectNode> relationships = new ArrayList<>();

    private CalmOverlay() {}

    /**
     * @param architecture the architecture built from the model, which is not changed
     * @param kept         the tags that the mapper collected with it
     * @return the architecture with what the tags keep
     * @throws ArchiCodeException when a tag cannot be read back, with its name and what holds it
     */
    static ObjectNode apply(@NonNull ObjectNode architecture, @NonNull Kept kept) {
        return new CalmOverlay().overlay(architecture.deepCopy(), kept);
    }

    private ObjectNode overlay(ObjectNode architecture, Kept kept) {
        val nodes = new ArrayList<ObjectNode>();
        architecture.get(NODES).forEach(node -> nodes.add((ObjectNode) node));
        // by the identifier that the export gives each node
        val values = new LinkedHashMap<String, Values>();
        // the keys of the document that it did not have, and that the export would write
        val absentKeys = new ArrayList<String>();
        for (val node : nodes) {
            val id = node.get(UNIQUE_ID).textValue();
            val element = kept.nodes().getOrDefault(id, new KeptNode(Map.of(), Set.of()));
            val read = read(element.tags(), OF_NO_KEY, ELEMENT_SHAPES, CalmMapper.Findings.named(id));
            values.put(id, read);
            if (read.keys().containsKey(UNIQUE_ID)) {
                ids.put(id, read.keys().get(UNIQUE_ID).textValue());
            }
            val baseline = read.tags().get(CalmTags.MOMENT_BASELINE);
            if (baseline != null) {
                baseline
                    .path("document")
                    .properties()
                    .forEach(key -> architecture.set(key.getKey(), key.getValue()));
                entries(baseline.path("absent")).forEach(key -> absentKeys.add(key.textValue()));
                baseline
                    .path("members")
                    .properties()
                    .forEach(list -> members.put(list.getKey(), texts(list.getValue())));
            }
        }

        val nestings = new ArrayList<ObjectNode>();
        link(architecture.get(RELATIONSHIPS), kept, nestings);

        val written = new LinkedHashSet<Nesting>();
        for (val node : nodes) {
            val id = node.get(UNIQUE_ID).textValue();
            val read = values.get(id);
            val own = kept.nodes().containsKey(id) ? kept.nodes().get(id).own() : Set.<String>of();
            shells(COMPOSED_OF, id, read.tags().get(CalmTags.COMPOSED_OF), written);
            shells(DEPLOYED_IN, id, read.tags().get(CalmTags.DEPLOYED_IN), written);
            entries(read.tags().getOrDefault(CalmTags.UNHELD, JSON.arrayNode())).forEach(unheld ->
                relationships.add((ObjectNode) unheld)
            );
            putBack(node, read, own);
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

        architecture.putArray(NODES).addAll(sorted(nodes));
        if (relationships.isEmpty() && absentKeys.contains(RELATIONSHIPS)) {
            architecture.remove(RELATIONSHIPS);
        } else {
            architecture.putArray(RELATIONSHIPS).addAll(sorted(relationships));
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
    private void link(JsonNode links, Kept kept, List<ObjectNode> nestings) {
        val interactions = new LinkedHashMap<List<String>, Interaction>();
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
                val interaction = interactions.computeIfAbsent(List.of(uniqueId, source), absent -> {
                    val actor = JSON.objectNode();
                    actor.putObject(INTERACTS).put("actor", id(source));
                    relationship.set(RELATIONSHIP_TYPE, merged(keptType, actor));
                    return new Interaction(
                        relationship,
                        new LinkedHashSet<>(),
                        JSON.objectNode(),
                        read.keys().get(METADATA)
                    );
                });
                interaction.nodes().add(id(destination));
                if (added != null) {
                    interaction.added().setAll((ObjectNode) merged(interaction.added(), added));
                }
            } else {
                relationship.set(RELATIONSHIP_TYPE, merged(keptType, type));
                attach(relationship, added, read.keys().get(METADATA));
                relationships.add(relationship);
            }
        }
        interactions.forEach((key, interaction) -> {
            val body = (ObjectNode) interaction.relationship().get(RELATIONSHIP_TYPE).get(INTERACTS);
            val nodes = body.putArray(NODES);
            ordered(members.getOrDefault(key.get(0), List.of()), interaction.nodes()).forEach(nodes::add);
            attach(
                interaction.relationship(),
                interaction.added().isEmpty() ? null : interaction.added(),
                interaction.kept()
            );
            relationships.add(interaction.relationship());
        });
    }

    /**
     * Writes the relationships of one sort that a container keeps, each with the members that only the tags have and those the
     * model holds. A member that no record names goes to the first of them.
     */
    private void shells(String sort, String container, JsonNode shells, Set<Nesting> written) {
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
            relationships.add((ObjectNode) shell);
        }
    }

    private String id(String identifier) {
        return ids.getOrDefault(identifier, identifier);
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
    private static void attach(ObjectNode entry, ObjectNode added, JsonNode kept) {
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
            val isOfNoKey = ofNoKey.contains(name);
            val key = isOfNoKey ? name : CalmTags.key(name).orElse(null);
            val value = CalmTags.read(text).orElse(null);
            val shape = key == null ? null : shapes.get(isOfNoKey ? name : CalmTags.tag(key));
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
