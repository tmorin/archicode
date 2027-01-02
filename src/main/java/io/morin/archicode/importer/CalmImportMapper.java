package io.morin.archicode.importer;

import static io.morin.archicode.importer.CalmPlacement.ACTOR;
import static io.morin.archicode.importer.CalmPlacement.COMPOSED_OF;
import static io.morin.archicode.importer.CalmPlacement.CONNECTS;
import static io.morin.archicode.importer.CalmPlacement.DEPLOYED_IN;
import static io.morin.archicode.importer.CalmPlacement.INTERACTS;
import static io.morin.archicode.importer.CalmPlacement.NODES;
import static io.morin.archicode.importer.CalmPlacement.NODE_TYPE;
import static io.morin.archicode.importer.CalmPlacement.OPTIONS;
import static io.morin.archicode.importer.CalmPlacement.RELATIONSHIP_TYPE;
import static io.morin.archicode.importer.CalmPlacement.UNIQUE_ID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.morin.archicode.export.CalmMapper;
import io.morin.archicode.export.CalmNames;
import io.morin.archicode.export.CalmTags;
import io.morin.archicode.importer.CalmPlacement.Ends;
import io.morin.archicode.importer.CalmPlacement.Place;
import io.morin.archicode.manifest.Manifest;
import io.morin.archicode.manifest.ManifestKind;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.val;

/**
 * Maps a CALM architecture to the manifests of an ArchiCode workspace. It is pure: it reads no file, writes none and
 * serializes nothing. What the model has no place for is kept in the tags named by {@link CalmTags}.
 *
 * <p>Where each node goes, its layer, kind and holder, is decided by {@code CalmPlacement}; this writes what the elements
 * hold.
 *
 * <p><b>Links.</b> A {@code connects}, or an {@code interacts} as one relationship for each node, is written on its source
 * when all its ends are in one layer. A {@code composed-of} or a {@code deployed-in} is held member by member: its container
 * keeps the relationship with the members that the model does not hold. Any other relationship is kept whole on the first
 * element it names.
 *
 * <p><b>What outlives an element.</b> Every element keeps the id of the workspace and, in {@code calm.imported}, a few keep
 * what an export could not know once an element and its tags are removed: what is kept for the whole document and which
 * relationships tags keep. There too are the names that name nothing in the document, which an export could not tell from
 * those of removed things.
 *
 * <p><b>Warnings.</b> What is kept only in tags, or written another way, is told: one line for each sort, with the number of
 * objects that hold it (the document, nodes and relationships) or of members left out of a nesting or a hosting, then one
 * line for each node whose id differs from its {@code unique-id} by more than the case of letters.
 */
public final class CalmImportMapper {

    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private static final String DESCRIPTION = "description";
    private static final String SCHEMA_KEY = "$schema";

    /** The keys of a document that what it holds elsewhere gives back. */
    private static final Set<String> NOT_OF_THE_DOCUMENT = Set.of(SCHEMA_KEY, NODES, "relationships");

    /** The keys of a node that the model has a place for. */
    private static final Set<String> HELD_OF_A_NODE = Set.of(UNIQUE_ID, "name", DESCRIPTION, NODE_TYPE);

    /** The keys of a relationship that the model has a place for. */
    private static final Set<String> HELD_OF_A_RELATIONSHIP = Set.of(UNIQUE_ID, RELATIONSHIP_TYPE, DESCRIPTION);

    /** The keys that CALM names and the model has no place for, each told by its name. */
    private static final List<String> TOLD_BY_NAME = List.of(
        "interfaces",
        "controls",
        "flows",
        "adrs",
        "details",
        "protocol",
        "metadata"
    );

    /**
     * How many elements of an architecture at most hold what the import alone knows, which is as long as the import is: on every element, it
     * would make the workspace grow as the square of the import.
     */
    private static final int WITNESSES = 10;

    private CalmImportMapper() {}

    /**
     * What the mapping gives.
     *
     * @param manifests     the manifests, parents before their children
     * @param workspace     the content of {@code .archicode.yaml}
     * @param elements      the number of elements written
     * @param relationships the number of relationships written
     * @param warnings      what is kept only in tags or written another way, then the rewritten ids
     */
    public record Mapped(
        List<Planned> manifests,
        WorkspaceFile workspace,
        int elements,
        int relationships,
        List<String> warnings
    ) {}

    /** What an element is to hold, beside its place. */
    static final class Draft {

        final Place place;
        final Map<String, String> tags = new LinkedHashMap<>();
        final ArrayNode relationships = JSON.arrayNode();
        private final ArrayNode composedOf = JSON.arrayNode();
        private final ArrayNode deployedIn = JSON.arrayNode();
        private final ArrayNode unheld = JSON.arrayNode();

        private Draft(Place place) {
            this.place = place;
        }

        private ArrayNode shells(String sort) {
            return COMPOSED_OF.equals(sort) ? composedOf : deployedIn;
        }
    }

    /**
     * Map an architecture.
     *
     * @param model       the architecture the reader gave, with at least one node
     * @param workspaceId the id of the workspace, which every element keeps
     * @return the manifests
     */
    public static Mapped map(CalmModel model, String workspaceId) {
        val ends = CalmPlacement.ends(model.relationships());
        val placement = CalmPlacement.of(model.nodes(), ends);
        val drafted = draft(model, ends, placement, model.nodes().keySet().iterator().next());
        val drafts = drafted.drafts();
        val first = drafts.values().iterator().next();
        first.tags.put(CalmTags.MOMENT_BASELINE, CalmTags.value(drafted.baseline()));
        mark(drafts, workspaceId, imported(model, drafted), witnesses(model.nodes().keySet()));

        val manifests = placement
            .holdersFirst()
            .stream()
            .map(place -> manifest(drafts.get(place.uniqueId), !place.members.isEmpty()))
            .toList();
        val tally = new Tally();
        tally.document(model);
        tally.elements(model, ends, drafted);
        val warnings = tally.lines(Set.of());
        drafts.forEach((uniqueId, draft) -> tellTheId(warnings, "node", uniqueId, draft.place.id));
        return new Mapped(manifests, workspace(), manifests.size(), drafted.relationships(), warnings);
    }

    /** The workspace file of an import. */
    static WorkspaceFile workspace() {
        return new WorkspaceFile(
            new WorkspaceFile.Settings(null, new WorkspaceFile.Manifests(List.of("manifests/**")))
        );
    }

    /**
     * What an architecture puts on its elements, before what belongs to the whole workspace.
     *
     * @param drafts        by {@code unique-id}, in the order of the document
     * @param relationships the number of relationships of the model
     * @param baseline      what belongs to no node and no relationship
     * @param split         the {@code unique-id}s of the relationships that are not kept whole
     */
    record Drafted(Map<String, Draft> drafts, int relationships, ObjectNode baseline, List<String> split) {}

    /**
     * Writes what the elements of an architecture hold, each one where the placement put its node.
     *
     * @param fallback the node that keeps a relationship that names none, or null when there is no node
     */
    static Drafted draft(CalmModel model, Map<String, Ends> ends, CalmPlacement placement, String fallback) {
        // in the order of the document
        val drafts = new LinkedHashMap<String, Draft>();
        placement.places().forEach((uniqueId, place) -> drafts.put(uniqueId, new Draft(place)));
        return link(drafts, model, ends, placement, fallback);
    }

    /**
     * Puts on each element the id of the workspace, and on the witnesses what the import alone knows, when there is some.
     *
     * @param witnesses the {@code unique-id}s of the nodes that hold it, see {@link #witnesses}
     */
    static void mark(Map<String, Draft> drafts, String workspaceId, ObjectNode imported, Collection<String> witnesses) {
        drafts
            .values()
            .forEach(draft -> draft.tags.put(CalmTags.WORKSPACE, CalmTags.value(TextNode.valueOf(workspaceId))));
        if (imported.isEmpty()) {
            return;
        }
        val value = CalmTags.value(imported);
        witnesses
            .stream()
            .filter(drafts::containsKey)
            .forEach(uniqueId -> drafts.get(uniqueId).tags.put(CalmTags.IMPORTED, value));
    }

    /**
     * At most {@link #WITNESSES} of these nodes: the first, which keeps the values of the whole document, and others spread
     * over them, since those that follow each other are often removed together.
     */
    static List<String> witnesses(Collection<String> nodes) {
        val all = List.copyOf(nodes);
        return IntStream.iterate(0, at -> at < all.size(), at -> at + Math.ceilDiv(all.size(), WITNESSES))
            .mapToObj(all::get)
            .toList();
    }

    /** Puts each relationship on the drafts, as a relationship of the model or as a tag. */
    private static Drafted link(
        Map<String, Draft> drafts,
        CalmModel model,
        Map<String, Ends> ends,
        CalmPlacement placement,
        String fallback
    ) {
        var count = 0;
        // the relationships whose list of members the export has to put together again
        val split = new ArrayList<String>();
        // those that no element can keep, there being none
        val loose = JSON.arrayNode();
        for (val entry : model.relationships().entrySet()) {
            val relationship = entry.getValue();
            val e = ends.get(entry.getKey());
            if (e != null && (COMPOSED_OF.equals(e.sort()) || DEPLOYED_IN.equals(e.sort()))) {
                val members = placement.held(entry.getKey());
                if (members != null) {
                    drafts
                        .get(e.from())
                        .shells(e.sort())
                        .add(shell(relationship, e, members));
                    split.add(entry.getKey());
                    continue;
                }
            } else if (e != null && isInOneLayer(drafts, e)) {
                for (val destination : e.to()) {
                    drafts
                        .get(e.from())
                        .relationships.add(
                            relationship(relationship, e.sort(), drafts.get(destination).place.reference)
                        );
                    count++;
                }
                split.add(entry.getKey());
                continue;
            }
            val keeper = firstNamed(drafts, relationship, fallback);
            (keeper == null ? loose : keeper.unheld).add(relationship);
        }

        val baseline = JSON.objectNode();
        val document = ofTheDocument(model.document());
        baseline.set("document", document);
        if (!model.document().has("relationships")) {
            baseline.putArray("absent").add("relationships");
        }
        if (keepsItsSchema(model)) {
            // there are `options`, so there are relationships: no list of what is absent is there yet
            val schema = model.document().get(SCHEMA_KEY);
            if (schema == null) {
                baseline.putArray("absent").add(SCHEMA_KEY);
            } else {
                document.set(SCHEMA_KEY, schema);
            }
        }
        val members = JSON.objectNode();
        for (val uniqueId : split) {
            val e = ends.get(uniqueId);
            val isOneOfSeveralShells =
                (COMPOSED_OF.equals(e.sort()) || DEPLOYED_IN.equals(e.sort())) &&
                drafts.get(e.from()).shells(e.sort()).size() > 1;
            if (isOneOfSeveralShells || !e.to().equals(e.to().stream().sorted().toList())) {
                e.to().forEach(members.putArray(uniqueId)::add);
            }
        }
        if (!members.isEmpty()) {
            baseline.set("members", members);
        }
        if (!loose.isEmpty()) {
            baseline.set("unheld", loose);
        }
        return new Drafted(drafts, count, baseline, split);
    }

    /** What the witnesses keep of the import of an architecture, each part only when it is not empty. */
    static ObjectNode imported(CalmModel model, Drafted drafted) {
        val drafts = drafted.drafts();
        val baseline = drafted.baseline();
        val document = JSON.arrayNode();
        baseline
            .get("document")
            .fieldNames()
            .forEachRemaining(name -> document.add("members".equals(name) ? CalmTags.KEY_NAMED_MEMBERS : name));
        if (baseline.has("members")) {
            document.add("members");
        }
        val tagged = JSON.arrayNode();
        baseline.path("unheld").forEach(relationship -> tagged.add(relationship.get(UNIQUE_ID)));
        drafts.values().forEach(draft -> {
            draft.unheld.forEach(relationship -> tagged.add(relationship.get(UNIQUE_ID)));
            Stream.of(COMPOSED_OF, DEPLOYED_IN).forEach(sort ->
                entries(draft.shells(sort))
                    .filter(shell -> !shell.path(RELATIONSHIP_TYPE).path(sort).path(NODES).isEmpty())
                    .forEach(shell -> tagged.add(shell.get(UNIQUE_ID)))
            );
        });

        val imported = JSON.objectNode();
        if (!document.isEmpty()) {
            imported.set("document", document);
        }
        if (!tagged.isEmpty()) {
            imported.set("tagged", tagged);
        }
        // an export is to give back a name that named nothing, not to take it for one of a removed thing
        val dangling = CalmNames.unresolved(model.document());
        if (!dangling.isEmpty()) {
            imported.set("dangling", dangling);
        }
        // keys that the document did not have and that the export is not to write: nothing of them can be lost
        val absent = JSON.arrayNode();
        if (!model.document().has("relationships")) {
            absent.add("relationships");
        }
        if (keepsItsSchema(model) && !model.document().has(SCHEMA_KEY)) {
            absent.add(SCHEMA_KEY);
        }
        if (!absent.isEmpty()) {
            imported.set("absent", absent);
        }
        return imported;
    }

    /**
     * Whether the export has to give back the {@code $schema} of the document, or its lack, in place of writing its own. The
     * official tool stops on an architecture with {@code options} that names a schema of CALM, and accepts it with none or with
     * a pattern of its own.
     */
    private static boolean keepsItsSchema(CalmModel model) {
        return (
            !model.document().path(SCHEMA_KEY).asText().startsWith("https://calm.finos.org/") &&
            model
                .relationships()
                .values()
                .stream()
                .anyMatch(relationship -> relationship.path(RELATIONSHIP_TYPE).has(OPTIONS))
        );
    }

    /** What a document holds for the whole of it: all but what its elements give back, and its {@code $schema}. */
    static ObjectNode ofTheDocument(ObjectNode document) {
        return document.deepCopy().without(NOT_OF_THE_DOCUMENT);
    }

    /** A {@code composed-of} or a {@code deployed-in} with, for its members, those that the model does not hold. */
    private static ObjectNode shell(ObjectNode relationship, Ends ends, Set<String> held) {
        val shell = relationship.deepCopy();
        val nodes = ((ObjectNode) shell.get(RELATIONSHIP_TYPE).get(ends.sort())).putArray(NODES);
        ends.to()
            .stream()
            .filter(member -> !held.contains(member))
            .forEach(nodes::add);
        return shell;
    }

    private static boolean isInOneLayer(Map<String, Draft> drafts, Ends ends) {
        val from = drafts.get(ends.from());
        return (
            from != null &&
            ends
                .to()
                .stream()
                .map(drafts::get)
                .allMatch(to -> to != null && to.place.isTechnology() == from.place.isTechnology())
        );
    }

    /** One relationship of the model, for a {@code connects} or for one node of an {@code interacts}. */
    private static ObjectNode relationship(ObjectNode relationship, String sort, String destination) {
        val tags = new LinkedHashMap<String, String>();
        tags.put(CalmTags.UNIQUE_ID, CalmTags.value(relationship.get(UNIQUE_ID)));
        // what the type holds beyond the ids of the nodes
        val type = (ObjectNode) relationship.get(RELATIONSHIP_TYPE).deepCopy();
        val body = (ObjectNode) type.get(sort);
        var isMore = true;
        if (CONNECTS.equals(sort)) {
            val source = (ObjectNode) body.get("source");
            val target = (ObjectNode) body.get("destination");
            source.remove("node");
            target.remove("node");
            isMore = type.size() > 1 || body.size() > 2 || !source.isEmpty() || !target.isEmpty();
        } else {
            body.remove(ACTOR);
            body.remove(NODES);
        }
        // always for an `interacts`: it tells it from a `connects`
        if (isMore) {
            tags.put(CalmTags.tag(RELATIONSHIP_TYPE), CalmTags.value(type));
        }

        val link = JSON.objectNode().put("destination", destination);
        val description = relationship.get(DESCRIPTION);
        if (isText(description)) {
            link.put("label", description.textValue());
        } else if (description != null) {
            tags.put(CalmTags.tag(DESCRIPTION), CalmTags.value(description));
        }
        keepTheOtherKeys(relationship, HELD_OF_A_RELATIONSHIP, tags);
        val object = link.putObject("tags");
        tags.forEach(object::put);
        return link;
    }

    /** The first node that a relationship names, whatever its shape, else the fallback; null when there is no node. */
    private static Draft firstNamed(Map<String, Draft> drafts, ObjectNode relationship, String fallback) {
        return CalmNames.nodesOf(relationship)
            .stream()
            .map(drafts::get)
            .filter(Objects::nonNull)
            .findFirst()
            .orElseGet(() -> drafts.get(fallback));
    }

    private static Stream<JsonNode> entries(JsonNode list) {
        return StreamSupport.stream(list.spliterator(), false);
    }

    /** Tells an id that differs from the {@code unique-id} it was made from by more than the case of letters. */
    static void tellTheId(List<String> lines, String thing, String uniqueId, String id) {
        if (!id.equalsIgnoreCase(uniqueId)) {
            lines.add(String.format("the id of the CALM %s `%s` is written as %s", thing, uniqueId, id));
        }
    }

    /**
     * What an import keeps only in tags or writes another way. An architecture alone gives its document and its elements; a
     * timeline gives the document of each file once, the elements of each moment, and what it and its moments say. A node, a
     * relationship and a member left out are counted once by their {@code unique-id}, however often they are given.
     */
    static final class Tally {

        /** By {@code unique-id}, the keys that the model has no place for. */
        private final Map<String, Set<String>> nodeKeys = new HashMap<>();
        private final Map<String, Set<String>> relationshipKeys = new HashMap<>();
        /** The same, of each object that is no node and no relationship: a document, a timeline, a moment. */
        private final List<Set<String>> otherObjects = new ArrayList<>();
        private final Set<String> unheld = new HashSet<>();
        private final Set<String> interacts = new HashSet<>();
        private final Set<String> describedShells = new HashSet<>();
        private final Set<String> oddNodes = new HashSet<>();
        private final Set<String> oddLabels = new HashSet<>();
        /** Each as the relationship and the member. */
        private final Set<List<String>> leftInNestings = new HashSet<>();
        private final Set<List<String>> leftInHostings = new HashSet<>();
        private int oddMoments;
        private int replacedSchemas;

        /** What the document of an architecture says of itself. */
        void document(CalmModel model) {
            otherObjects.add(otherKeys(model.document(), NOT_OF_THE_DOCUMENT).collect(Collectors.toSet()));
            val schema = model.document().get(SCHEMA_KEY);
            if (schema != null && !CalmMapper.SCHEMA.equals(schema.textValue()) && !keepsItsSchema(model)) {
                replacedSchemas++;
            }
        }

        /** What the nodes and relationships of an architecture say, and how they were written. */
        void elements(CalmModel model, Map<String, Ends> ends, Drafted drafted) {
            model.nodes().forEach((uniqueId, node) -> {
                nodeKeys
                    .computeIfAbsent(uniqueId, absent -> new HashSet<>())
                    .addAll(otherKeys(node, HELD_OF_A_NODE).toList());
                if (hasOddValue(node, "name", DESCRIPTION, NODE_TYPE)) {
                    oddNodes.add(uniqueId);
                }
            });
            model
                .relationships()
                .forEach((uniqueId, relationship) ->
                    relationshipKeys
                        .computeIfAbsent(uniqueId, absent -> new HashSet<>())
                        .addAll(otherKeysOfRelationship(relationship))
                );
            drafted.split().forEach(uniqueId -> {
                val sort = ends.get(uniqueId).sort();
                if (INTERACTS.equals(sort)) {
                    interacts.add(uniqueId);
                }
                // the description of a link would be its label; that of a shell is told apart
                val isLink = CONNECTS.equals(sort) || INTERACTS.equals(sort);
                if (isLink && hasOddValue(model.relationships().get(uniqueId), DESCRIPTION)) {
                    oddLabels.add(uniqueId);
                }
            });
            drafted
                .baseline()
                .path("unheld")
                .forEach(relationship -> unheld.add(relationship.get(UNIQUE_ID).asText()));
            drafted
                .drafts()
                .values()
                .forEach(draft -> {
                    draft.unheld.forEach(relationship -> unheld.add(relationship.get(UNIQUE_ID).asText()));
                    shells(draft.composedOf, COMPOSED_OF, leftInNestings);
                    shells(draft.deployedIn, DEPLOYED_IN, leftInHostings);
                });
        }

        private void shells(ArrayNode shells, String sort, Set<List<String>> left) {
            shells.forEach(shell -> {
                val uniqueId = shell.get(UNIQUE_ID).asText();
                if (shell.has(DESCRIPTION)) {
                    describedShells.add(uniqueId);
                }
                shell
                    .path(RELATIONSHIP_TYPE)
                    .path(sort)
                    .path(NODES)
                    .forEach(member -> left.add(List.of(uniqueId, member.asText())));
            });
        }

        /**
         * The document of a timeline.
         *
         * @param keys            its keys that no plateau gives back and no line of their own tells
         * @param replacesSchema  whether it names a {@code $schema} that the export does not write
         */
        void timeline(Set<String> keys, boolean replacesSchema) {
            otherObjects.add(keys);
            if (replacesSchema) {
                replacedSchemas++;
            }
        }

        /**
         * A moment.
         *
         * @param keys        its keys that its plateau does not give back and no line of their own tells
         * @param hasOddValue whether a value that its plateau should give back is one it cannot
         */
        void moment(Set<String> keys, boolean hasOddValue) {
            otherObjects.add(keys);
            if (hasOddValue) {
                oddMoments++;
            }
        }

        /**
         * @param toldApart the relationships written only in tags that another line tells
         * @return the lines, each only for a count above zero, in a list that takes more
         */
        List<String> lines(Set<String> toldApart) {
            val lines = new ArrayList<String>();
            val holders = Stream.of(nodeKeys.values(), relationshipKeys.values(), otherObjects)
                .flatMap(Collection::stream)
                .toList();
            for (val key : TOLD_BY_NAME) {
                ImportSupport.add(
                    lines,
                    "`" + key + "` kept only in tags: %d",
                    count(holders.stream().filter(keys -> keys.contains(key)))
                );
            }
            ImportSupport.add(
                lines,
                "keys that CALM does not name, kept only in tags: %d",
                count(holders.stream().filter(keys -> !TOLD_BY_NAME.containsAll(keys)))
            );
            ImportSupport.add(
                lines,
                "relationships written only in tags: %d",
                count(unheld.stream().filter(uniqueId -> !toldApart.contains(uniqueId)))
            );
            ImportSupport.add(
                lines,
                "`interacts` relationships written as one relationship for each node: %d",
                interacts.size()
            );
            ImportSupport.add(
                lines,
                "descriptions of `composed-of` and `deployed-in` relationships kept only in tags: %d",
                describedShells.size()
            );
            ImportSupport.add(
                lines,
                "empty or non-text values kept only in tags: %d",
                oddNodes.size() + oddLabels.size() + oddMoments
            );
            ImportSupport.add(lines, "`$schema` that the export replaces with the CALM 1.4 one: %d", replacedSchemas);
            ImportSupport.add(
                lines,
                "members of `composed-of` relationships written only in tags, their other members being nested: %d",
                leftInNestings.size()
            );
            ImportSupport.add(
                lines,
                "members of `deployed-in` relationships written only in tags, their other members being hosted: %d",
                leftInHostings.size()
            );
            return lines;
        }
    }

    /**
     * The keys of a relationship that the model has no place for, those inside its type included: all but the sorts, the
     * ids of the nodes and the decisions.
     */
    private static Set<String> otherKeysOfRelationship(ObjectNode relationship) {
        val type = relationship.path(RELATIONSHIP_TYPE);
        val connects = type.path(CONNECTS);
        return Stream.of(
            otherKeys(relationship, HELD_OF_A_RELATIONSHIP),
            otherKeys(type, Set.of(CONNECTS, INTERACTS, COMPOSED_OF, DEPLOYED_IN, OPTIONS)),
            otherKeys(connects, Set.of("source", "destination")),
            otherKeys(connects.path("source"), Set.of("node")),
            otherKeys(connects.path("destination"), Set.of("node")),
            otherKeys(type.path(INTERACTS), Set.of(ACTOR, NODES)),
            otherKeys(type.path(COMPOSED_OF), Set.of("container", NODES)),
            otherKeys(type.path(DEPLOYED_IN), Set.of("container", NODES))
        )
            .flatMap(keys -> keys)
            .collect(Collectors.toSet());
    }

    static Stream<String> otherKeys(JsonNode object, Set<String> held) {
        return object
            .properties()
            .stream()
            .map(Map.Entry::getKey)
            .filter(key -> !held.contains(key));
    }

    private static int count(Stream<?> items) {
        return Math.toIntExact(items.count());
    }

    /**
     * The manifest of an element, in the files of the root plateau.
     *
     * @param holds whether the node holds other nodes, here or, in a timeline, in any moment
     */
    static Planned manifest(Draft draft, boolean holds) {
        val place = draft.place;
        val content = JSON.objectNode().put("id", place.id);
        draft.tags.put(CalmTags.UNIQUE_ID, CalmTags.value(place.node.get(UNIQUE_ID)));
        val absent = JSON.arrayNode();
        for (val key : List.of("name", DESCRIPTION, NODE_TYPE)) {
            val value = place.node.get(key);
            if (value == null) {
                absent.add(key);
            } else if (!isText(value)) {
                draft.tags.put(CalmTags.tag(key), CalmTags.value(value));
            } else if (!NODE_TYPE.equals(key)) {
                content.put(key, value.textValue());
            } else {
                if (!place.kind.equals(value.textValue())) {
                    content.put("type", value.textValue());
                }
                // an export writes an actor that holds as its kind, unless this says what was written
                if (ACTOR.equals(value.textValue()) && holds) {
                    draft.tags.put(CalmTags.tag(key), CalmTags.value(value));
                }
            }
        }
        if (!absent.isEmpty()) {
            draft.tags.put(CalmTags.ABSENT, CalmTags.value(absent));
        }
        keepTheOtherKeys(place.node, HELD_OF_A_NODE, draft.tags);
        keep(draft, CalmTags.COMPOSED_OF, draft.composedOf);
        keep(draft, CalmTags.DEPLOYED_IN, draft.deployedIn);
        keep(draft, CalmTags.UNHELD, draft.unheld);

        val tags = content.putObject("tags");
        draft.tags.forEach(tags::put);
        if (!place.applications.isEmpty()) {
            val applications = content.putArray("applications");
            place.applications.forEach(application -> applications.add(application.reference));
        }
        if (!draft.relationships.isEmpty()) {
            content.set("relationships", draft.relationships);
        }

        val layer = place.isTechnology() ? "technology" : "application";
        return new Planned(
            "manifests/" + layer + "/" + place.reference + ".yaml",
            Manifest.builder()
                .header(
                    Manifest.Header.builder()
                        .kind(ManifestKind.valueOf(place.kind.toUpperCase(Locale.ROOT)))
                        .version("1")
                        .parent(place.holder == null ? null : place.holder.reference)
                        .build()
                )
                .content(content)
                .build()
        );
    }

    private static void keep(Draft draft, String tag, ArrayNode relationships) {
        if (!relationships.isEmpty()) {
            draft.tags.put(tag, CalmTags.value(relationships));
        }
    }

    private static void keepTheOtherKeys(ObjectNode entry, Set<String> held, Map<String, String> tags) {
        entry
            .properties()
            .stream()
            .filter(field -> !held.contains(field.getKey()))
            .forEach(field -> tags.put(CalmTags.tag(field.getKey()), CalmTags.value(field.getValue())));
    }

    /** Whether an object holds, under one of these keys, a value that the model would not give back. */
    static boolean hasOddValue(JsonNode object, String... keys) {
        return Stream.of(keys).map(object::get).anyMatch(CalmImportMapper::isOdd);
    }

    /** Whether a value is there and the model would not give it back. */
    private static boolean isOdd(JsonNode value) {
        return value != null && !isText(value);
    }

    /** Whether the model gives a value back as it is: a text, and not an empty one. */
    static boolean isText(JsonNode value) {
        return value != null && value.isTextual() && !value.textValue().isEmpty();
    }
}
