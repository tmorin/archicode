package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.morin.archicode.export.CalmMapper;
import io.morin.archicode.export.CalmNames;
import io.morin.archicode.export.CalmTags;
import io.morin.archicode.manifest.Manifest;
import io.morin.archicode.manifest.ManifestKind;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.val;

/**
 * Maps a CALM architecture to the manifests of an ArchiCode workspace. It is pure: it reads no file, writes none and
 * serializes nothing. What the model has no place for is kept in the tags named by {@link CalmTags}.
 *
 * <p><b>Layers and kinds.</b> A host is a node that a {@code deployed-in} names as its container, unless its
 * {@code node-type} is {@code actor}. The tree that holds a host is of the technology layer: an element of it is a node, but a
 * root that is no host is an environment. Elsewhere a root with members is a system, a root without is a person when its type
 * is {@code actor} and a system otherwise, and what is below is a container.
 *
 * <p><b>Nesting and hosting.</b> A hosting wins over a nesting: a member of a {@code composed-of} is nested only when it
 * would not put a host and a hosted application in one tree, and the members that are no host are taken before the hosts, so
 * that the host is the one left out. A member is held once, and no cycle is made.
 *
 * <p><b>Links.</b> A {@code connects}, or an {@code interacts} as one relationship for each node, is written on its source
 * when all its ends are in one layer. A {@code composed-of} or a {@code deployed-in} is held member by member: its container
 * keeps the relationship with the members that the model does not hold. Any other relationship is kept whole on the first
 * element it names.
 *
 * <p><b>What every element keeps.</b> The id of the workspace and, in {@code calm.imported}, what an export could not know
 * once an element and its tags are removed: what is kept for the whole document and which relationships tags keep. There too
 * are the names that name nothing in the document, which an export could not tell from those of removed things.
 *
 * <p><b>Warnings.</b> What is kept only in tags, or written another way, is told: one line for each sort, with the number of
 * objects that hold it (the document, nodes and relationships) or of members left out of a nesting or a hosting, then one
 * line for each node whose id differs from its {@code unique-id} by more than the case of letters.
 */
public final class CalmImportMapper {

    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private static final String CONNECTS = "connects";
    private static final String INTERACTS = "interacts";
    private static final String COMPOSED_OF = "composed-of";
    private static final String DEPLOYED_IN = "deployed-in";
    private static final String OPTIONS = "options";

    private static final String UNIQUE_ID = "unique-id";
    private static final String NODE_TYPE = "node-type";
    private static final String DESCRIPTION = "description";
    private static final String RELATIONSHIP_TYPE = "relationship-type";
    private static final String ACTOR = "actor";
    private static final String NODES = "nodes";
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

    /**
     * The ends of a relationship that the model may hold.
     *
     * @param sort the type of the relationship
     * @param from the source, the actor or the container
     * @param to   the destination or the members, each once
     */
    private record Ends(String sort, String from, List<String> to) {}

    /** A node on its way to an element. */
    private static final class Draft {

        private final ObjectNode node;
        private final int position;
        private Draft holder;
        private boolean host;
        /** Of a root: whether its tree holds a host. */
        private boolean treeHasHost;
        /** Of a root: whether its tree holds a hosted application. */
        private boolean treeHasHosted;
        private String reference;
        private String id;
        private final List<Draft> members = new ArrayList<>();
        private final Set<Draft> applications = new LinkedHashSet<>();
        private final Map<String, String> tags = new LinkedHashMap<>();
        private final ArrayNode relationships = JSON.arrayNode();
        private final ArrayNode composedOf = JSON.arrayNode();
        private final ArrayNode deployedIn = JSON.arrayNode();
        private final ArrayNode unheld = JSON.arrayNode();

        private Draft(ObjectNode node, int position) {
            this.node = node;
            this.position = position;
        }

        private Draft root() {
            var draft = this;
            while (draft.holder != null) {
                draft = draft.holder;
            }
            return draft;
        }

        private boolean isTechnology() {
            return root().treeHasHost;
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
        val drafts = new LinkedHashMap<String, Draft>();
        model.nodes().forEach((uniqueId, node) -> drafts.put(uniqueId, new Draft(node, drafts.size() + 1)));
        val ends = new LinkedHashMap<String, Ends>();
        model.relationships().forEach((uniqueId, relationship) -> {
            val found = ends(relationship);
            if (found != null) {
                ends.put(uniqueId, found);
            }
        });

        findHosts(drafts, ends.values());
        // by relationship, the members that the model holds
        val held = new HashMap<String, Set<String>>();
        nest(drafts, ends, false, held);
        nest(drafts, ends, true, held);
        host(drafts, ends, held);
        val placed = place(drafts);

        val written = link(drafts, model, ends, held);
        val first = drafts.values().iterator().next();
        first.tags.put(CalmTags.MOMENT_BASELINE, CalmTags.value(written.baseline()));
        val imported = imported(model, drafts, written.baseline());
        drafts.values().forEach(draft -> {
            draft.tags.put(CalmTags.WORKSPACE, CalmTags.value(TextNode.valueOf(workspaceId)));
            if (!imported.isEmpty()) {
                draft.tags.put(CalmTags.IMPORTED, CalmTags.value(imported));
            }
        });

        val manifests = placed.stream().map(CalmImportMapper::manifest).toList();
        val workspace = new WorkspaceFile(
            new WorkspaceFile.Settings(null, new WorkspaceFile.Manifests(List.of("manifests/**")))
        );
        val warnings = report(model, drafts, ends, written.split());
        return new Mapped(manifests, workspace, placed.size(), written.relationships(), warnings);
    }

    /** The ends of a relationship, or null when its shape is not one the model may hold. */
    private static Ends ends(ObjectNode relationship) {
        val type = relationship.path(RELATIONSHIP_TYPE);
        val sorts = Stream.of(CONNECTS, INTERACTS, COMPOSED_OF, DEPLOYED_IN, OPTIONS).filter(type::has).toList();
        if (sorts.size() != 1 || OPTIONS.equals(sorts.get(0))) {
            return null;
        }
        val sort = sorts.get(0);
        val body = type.get(sort);
        if (CONNECTS.equals(sort)) {
            val source = body.path("source").path("node").textValue();
            val destination = body.path("destination").path("node").textValue();
            return source == null || destination == null ? null : new Ends(sort, source, List.of(destination));
        }
        val from = body.path(INTERACTS.equals(sort) ? ACTOR : "container").textValue();
        val list = body.path(NODES);
        if (from == null || !list.isArray() || list.isEmpty()) {
            return null;
        }
        val to = new LinkedHashSet<String>();
        for (val entry : list) {
            if (!entry.isTextual() || !to.add(entry.textValue())) {
                return null;
            }
        }
        return new Ends(sort, from, List.copyOf(to));
    }

    /** Marks the hosts, then the applications they are to host: a host is never one of these. */
    private static void findHosts(Map<String, Draft> drafts, Iterable<Ends> ends) {
        for (val e : ends) {
            val container = DEPLOYED_IN.equals(e.sort()) ? drafts.get(e.from()) : null;
            if (container != null && !ACTOR.equals(container.node.path(NODE_TYPE).textValue())) {
                container.host = true;
                container.treeHasHost = true;
            }
        }
        for (val e : ends) {
            val container = DEPLOYED_IN.equals(e.sort()) ? drafts.get(e.from()) : null;
            if (container != null && container.host) {
                e.to()
                    .stream()
                    .map(drafts::get)
                    .filter(member -> member != null && !member.host)
                    .forEach(member -> member.treeHasHosted = true);
            }
        }
    }

    /**
     * Nests the members of the {@code composed-of} relationships, in the order of the document.
     *
     * @param hosts whether the members that are hosts are the ones taken
     */
    private static void nest(
        Map<String, Draft> drafts,
        Map<String, Ends> ends,
        boolean hosts,
        Map<String, Set<String>> held
    ) {
        ends.forEach((relationship, e) -> {
            val container = COMPOSED_OF.equals(e.sort()) ? drafts.get(e.from()) : null;
            if (container == null) {
                return;
            }
            for (val uniqueId : e.to()) {
                val member = drafts.get(uniqueId);
                if (member == null || member.host != hosts || member.holder != null) {
                    continue;
                }
                // the member has no holder: it is the root of its tree
                val root = container.root();
                val isMixed = (root.treeHasHost || member.treeHasHost) && (root.treeHasHosted || member.treeHasHosted);
                if (!root.equals(member) && !isMixed) {
                    member.holder = container;
                    root.treeHasHost |= member.treeHasHost;
                    root.treeHasHosted |= member.treeHasHosted;
                    held.computeIfAbsent(relationship, absent -> new HashSet<>()).add(uniqueId);
                }
            }
        });
    }

    /** Gives each host the applications its {@code deployed-in} relationships name. */
    private static void host(Map<String, Draft> drafts, Map<String, Ends> ends, Map<String, Set<String>> held) {
        ends.forEach((relationship, e) -> {
            val container = DEPLOYED_IN.equals(e.sort()) ? drafts.get(e.from()) : null;
            if (container == null || !container.host) {
                return;
            }
            for (val uniqueId : e.to()) {
                val member = drafts.get(uniqueId);
                if (member != null && !member.host && container.applications.add(member)) {
                    held.computeIfAbsent(relationship, absent -> new HashSet<>()).add(uniqueId);
                }
            }
        });
    }

    /** Gives each draft its id and its reference, and returns them with each holder before its members. */
    private static List<Draft> place(Map<String, Draft> drafts) {
        val application = new ArrayList<Draft>();
        val technology = new ArrayList<Draft>();
        for (val draft : drafts.values()) {
            if (draft.holder != null) {
                draft.holder.members.add(draft);
            } else if (draft.isTechnology()) {
                technology.add(draft);
            } else {
                application.add(draft);
            }
        }
        val groups = new ArrayDeque<List<Draft>>(List.of(application, technology));
        val placed = new ArrayList<Draft>();
        while (!groups.isEmpty()) {
            val siblings = groups.poll();
            val bases = siblings.stream().map(CalmImportMapper::base).toList();
            val ids = ImportIds.assign(bases, Collections.nCopies(bases.size(), false)).ids();
            for (var i = 0; i < siblings.size(); i++) {
                val draft = siblings.get(i);
                draft.id = ids.get(i);
                draft.reference = draft.holder == null ? draft.id : draft.holder.reference + "." + draft.id;
                placed.add(draft);
                if (!draft.members.isEmpty()) {
                    groups.add(draft.members);
                }
            }
        }
        return placed;
    }

    /** The id a node asks for. */
    private static String base(Draft draft) {
        val slug = ImportIds.slug(draft.node.get(UNIQUE_ID).textValue());
        return ImportIds.hasAlphanumeric(slug) ? slug : "node_" + draft.position;
    }

    /**
     * What writing the relationships gives.
     *
     * @param relationships the number of relationships of the model
     * @param baseline      what belongs to no node and no relationship
     * @param split         the {@code unique-id}s of the relationships that are not kept whole
     */
    private record Written(int relationships, ObjectNode baseline, List<String> split) {}

    /** Puts each relationship on the drafts, as a relationship of the model or as a tag. */
    private static Written link(
        Map<String, Draft> drafts,
        CalmModel model,
        Map<String, Ends> ends,
        Map<String, Set<String>> held
    ) {
        var count = 0;
        // the relationships whose list of members the export has to put together again
        val split = new ArrayList<String>();
        for (val entry : model.relationships().entrySet()) {
            val relationship = entry.getValue();
            val e = ends.get(entry.getKey());
            if (e != null && (COMPOSED_OF.equals(e.sort()) || DEPLOYED_IN.equals(e.sort()))) {
                val members = held.get(entry.getKey());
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
                        .relationships.add(relationship(relationship, e.sort(), drafts.get(destination).reference));
                    count++;
                }
                split.add(entry.getKey());
                continue;
            }
            firstNamed(drafts, relationship).unheld.add(relationship);
        }

        val baseline = JSON.objectNode();
        val document = baseline.putObject("document");
        model
            .document()
            .properties()
            .stream()
            .filter(field -> !NOT_OF_THE_DOCUMENT.contains(field.getKey()))
            .forEach(field -> document.set(field.getKey(), field.getValue()));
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
        return new Written(count, baseline, split);
    }

    /**
     * What every element keeps of the import, each part only when it is not empty.
     *
     * @param baseline what belongs to no node and no relationship
     */
    private static ObjectNode imported(CalmModel model, Map<String, Draft> drafts, ObjectNode baseline) {
        val document = JSON.arrayNode();
        baseline
            .get("document")
            .fieldNames()
            .forEachRemaining(name -> document.add("members".equals(name) ? CalmTags.KEY_NAMED_MEMBERS : name));
        if (baseline.has("members")) {
            document.add("members");
        }
        val tagged = JSON.arrayNode();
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
                .allMatch(to -> to != null && to.isTechnology() == from.isTechnology())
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

    /** The first node that a relationship names, whatever its shape, else the first node of the document. */
    private static Draft firstNamed(Map<String, Draft> drafts, ObjectNode relationship) {
        val type = relationship.path(RELATIONSHIP_TYPE);
        val named = Stream.of(
            Stream.of(type.path(CONNECTS).path("source").path("node")),
            Stream.of(type.path(CONNECTS).path("destination").path("node")),
            Stream.of(type.path(INTERACTS).path(ACTOR)),
            entries(type.path(INTERACTS).path(NODES)),
            Stream.of(type.path(COMPOSED_OF).path("container")),
            entries(type.path(COMPOSED_OF).path(NODES)),
            Stream.of(type.path(DEPLOYED_IN).path("container")),
            entries(type.path(DEPLOYED_IN).path(NODES)),
            entries(type.path(OPTIONS)).flatMap(decision -> entries(decision.path(NODES)))
        ).flatMap(ids -> ids);
        return named
            .map(id -> drafts.get(id.textValue()))
            .filter(Objects::nonNull)
            .findFirst()
            .orElseGet(() -> drafts.values().iterator().next());
    }

    private static Stream<JsonNode> entries(JsonNode list) {
        return StreamSupport.stream(list.spliterator(), false);
    }

    /** The warning lines of a mapping. */
    private static List<String> report(
        CalmModel model,
        Map<String, Draft> drafts,
        Map<String, Ends> ends,
        List<String> split
    ) {
        val lines = new ArrayList<String>();
        tellTheOtherKeys(model, lines);
        ImportSupport.add(
            lines,
            "relationships written only in tags: %d",
            drafts
                .values()
                .stream()
                .mapToInt(draft -> draft.unheld.size())
                .sum()
        );
        ImportSupport.add(
            lines,
            "`interacts` relationships written as one relationship for each node: %d",
            count(split.stream().filter(uniqueId -> INTERACTS.equals(ends.get(uniqueId).sort())))
        );
        ImportSupport.add(
            lines,
            "descriptions of `composed-of` and `deployed-in` relationships kept only in tags: %d",
            count(
                drafts
                    .values()
                    .stream()
                    .flatMap(draft -> Stream.concat(entries(draft.composedOf), entries(draft.deployedIn)))
                    .filter(shell -> shell.has(DESCRIPTION))
            )
        );
        val oddNodes = model
            .nodes()
            .values()
            .stream()
            .filter(node -> Stream.of("name", DESCRIPTION, NODE_TYPE).map(node::get).anyMatch(CalmImportMapper::isOdd));
        // the description of a link would be its label; that of a composed-of or a deployed-in is told above
        val oddLabels = split
            .stream()
            .filter(uniqueId -> List.of(CONNECTS, INTERACTS).contains(ends.get(uniqueId).sort()))
            .map(uniqueId -> model.relationships().get(uniqueId).get(DESCRIPTION))
            .filter(CalmImportMapper::isOdd);
        ImportSupport.add(
            lines,
            "empty or non-text values kept only in tags: %d",
            count(Stream.concat(oddNodes, oddLabels))
        );
        val schema = model.document().get(SCHEMA_KEY);
        ImportSupport.add(
            lines,
            "`$schema` that the export replaces with the CALM 1.4 one: %d",
            schema == null || CalmMapper.SCHEMA.equals(schema.textValue()) || keepsItsSchema(model) ? 0 : 1
        );
        ImportSupport.add(
            lines,
            "members of `composed-of` relationships written only in tags, their other members being nested: %d",
            leftInShells(drafts, COMPOSED_OF)
        );
        ImportSupport.add(
            lines,
            "members of `deployed-in` relationships written only in tags, their other members being hosted: %d",
            leftInShells(drafts, DEPLOYED_IN)
        );
        drafts.forEach((uniqueId, draft) -> {
            if (!draft.id.equalsIgnoreCase(uniqueId)) {
                lines.add(String.format("the id of the CALM node `%s` is written as %s", uniqueId, draft.id));
            }
        });
        return lines;
    }

    /** Tells the keys that the model has no place for, with the number of objects that hold each sort. */
    private static void tellTheOtherKeys(CalmModel model, List<String> lines) {
        // of each object, its keys that the model does not hold
        val holders = Stream.of(
            Stream.of(otherKeys(model.document(), NOT_OF_THE_DOCUMENT).collect(Collectors.toSet())),
            model
                .nodes()
                .values()
                .stream()
                .map(node -> otherKeys(node, HELD_OF_A_NODE).collect(Collectors.toSet())),
            model.relationships().values().stream().map(CalmImportMapper::otherKeysOfRelationship)
        )
            .flatMap(objects -> objects)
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

    private static Stream<String> otherKeys(JsonNode object, Set<String> held) {
        return object
            .properties()
            .stream()
            .map(Map.Entry::getKey)
            .filter(key -> !held.contains(key));
    }

    private static int leftInShells(Map<String, Draft> drafts, String sort) {
        return drafts
            .values()
            .stream()
            .flatMap(draft -> entries(draft.shells(sort)))
            .mapToInt(shell -> shell.path(RELATIONSHIP_TYPE).path(sort).path(NODES).size())
            .sum();
    }

    private static int count(Stream<?> items) {
        return Math.toIntExact(items.count());
    }

    private static Planned manifest(Draft draft) {
        val kind = kind(draft);
        val content = JSON.objectNode().put("id", draft.id);
        draft.tags.put(CalmTags.UNIQUE_ID, CalmTags.value(draft.node.get(UNIQUE_ID)));
        val absent = JSON.arrayNode();
        for (val key : List.of("name", DESCRIPTION, NODE_TYPE)) {
            val value = draft.node.get(key);
            if (value == null) {
                absent.add(key);
            } else if (!isText(value)) {
                draft.tags.put(CalmTags.tag(key), CalmTags.value(value));
            } else if (!NODE_TYPE.equals(key)) {
                content.put(key, value.textValue());
            } else {
                if (!kind.equals(value.textValue())) {
                    content.put("type", value.textValue());
                }
                // an export writes an actor that holds as its kind, unless this says what was written
                if (ACTOR.equals(value.textValue()) && !draft.members.isEmpty()) {
                    draft.tags.put(CalmTags.tag(key), CalmTags.value(value));
                }
            }
        }
        if (!absent.isEmpty()) {
            draft.tags.put(CalmTags.ABSENT, CalmTags.value(absent));
        }
        keepTheOtherKeys(draft.node, HELD_OF_A_NODE, draft.tags);
        keep(draft, CalmTags.COMPOSED_OF, draft.composedOf);
        keep(draft, CalmTags.DEPLOYED_IN, draft.deployedIn);
        keep(draft, CalmTags.UNHELD, draft.unheld);

        val tags = content.putObject("tags");
        draft.tags.forEach(tags::put);
        if (!draft.applications.isEmpty()) {
            val applications = content.putArray("applications");
            draft.applications.forEach(application -> applications.add(application.reference));
        }
        if (!draft.relationships.isEmpty()) {
            content.set("relationships", draft.relationships);
        }

        val layer = draft.isTechnology() ? "technology" : "application";
        return new Planned(
            "manifests/" + layer + "/" + draft.reference + ".yaml",
            Manifest.builder()
                .header(
                    Manifest.Header.builder()
                        .kind(ManifestKind.valueOf(kind.toUpperCase(Locale.ROOT)))
                        .version("1")
                        .parent(draft.holder == null ? null : draft.holder.reference)
                        .build()
                )
                .content(content)
                .build()
        );
    }

    private static String kind(Draft draft) {
        if (draft.isTechnology()) {
            return draft.holder == null && !draft.host ? "environment" : "node";
        }
        if (draft.holder != null) {
            return "container";
        }
        if (draft.members.isEmpty() && ACTOR.equals(draft.node.path(NODE_TYPE).textValue())) {
            return "person";
        }
        return "system";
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

    /** Whether a value is there and the model would not give it back. */
    private static boolean isOdd(JsonNode value) {
        return value != null && !isText(value);
    }

    /** Whether the model gives a value back as it is: a text, and not an empty one. */
    private static boolean isText(JsonNode value) {
        return value != null && value.isTextual() && !value.textValue().isEmpty();
    }
}
