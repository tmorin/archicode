package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.val;

/**
 * Where a CALM architecture names another thing of it: the ends of a {@code connects} and the interfaces there, the actor and
 * the nodes of an {@code interacts}, the container and the nodes of a {@code composed-of} and of a {@code deployed-in}, the
 * nodes and the relationships of the decisions of {@code options}, and the transitions of the flows of the document.
 * <p>
 * A name is {@code ["node", x]}, {@code ["relationship", x]} or, for the interface of a node,
 * {@code ["interface", node, x]}. The import asks which names of a document name nothing ({@link #unresolved}); the export
 * takes out of what it built those that name nothing and did not at the start ({@link #prune}).
 */
public final class CalmNames {

    /** Why a relationship with members is left out when it has none any more. */
    static final String NO_MEMBER = "no member of it is left";

    private static final String NODE = "node";
    private static final String RELATIONSHIP = "relationship";
    private static final String INTERFACE = "interface";

    private static final String UNIQUE_ID = "unique-id";
    private static final String NODES = "nodes";
    private static final String RELATIONSHIPS = "relationships";
    private static final String RELATIONSHIP_TYPE = "relationship-type";
    private static final String INTERFACES = "interfaces";
    private static final String FLOWS = "flows";
    private static final String OPTIONS = "options";

    /** Whether a name is one to take out. */
    private final Predicate<List<String>> isGone;

    private CalmNames(Predicate<List<String>> isGone) {
        this.isGone = isGone;
    }

    /**
     * @param document an architecture, which is not changed
     * @return the names that name nothing in it, each once: what it declares counts, whatever else it lacks
     */
    public static ArrayNode unresolved(@NonNull ObjectNode document) {
        val declared = nodesAndInterfaces(document);
        declared.addAll(relationshipsOf(document));
        val unresolved = new LinkedHashSet<List<String>>();
        val names = new CalmNames(name -> {
            val isUnknown = !declared.contains(name);
            if (isUnknown) {
                unresolved.add(name);
            }
            return isUnknown;
        });

        // the walk takes out what it finds: on a copy, and with no regard to what is then left
        val copy = document.deepCopy();
        val ignored = new ArrayList<String>();
        entries(copy.path(RELATIONSHIPS)).forEach(relationship -> {
            names.takeNodes(relationship, null, new ArrayList<>());
            names.takeDecided(relationship, ignored);
        });
        names.takeTransitions(copy, ignored);

        val found = JsonNodeFactory.instance.arrayNode();
        unresolved.forEach(name -> name.forEach(found.addArray()::add));
        return found;
    }

    /** The nodes that a relationship names, whatever its shape, in the order of the walk. */
    public static List<String> nodesOf(@NonNull JsonNode relationship) {
        val nodes = new ArrayList<String>();
        val names = new CalmNames(name -> {
            if (NODE.equals(name.getFirst())) {
                nodes.add(name.getLast());
            }
            return false;
        });
        names.takeNodes(relationship, null, new ArrayList<>());
        return nodes;
    }

    /**
     * Takes out of an architecture each name of what it does not hold, unless it named nothing at the start. A relationship or
     * a flow from which a name was taken out, and that CALM refuses without it, is left out.
     *
     * @param architecture the architecture to change
     * @param dangling     the names that named nothing at the start
     * @param ifEmpty      the {@code composed-of} and {@code deployed-in} that the export put together, each by itself and
     *                     not by what it equals, with why it is left out when it has no member
     * @param identify     run once the relationships left out are, and before anything is told of those that stay: it
     *                     gives each of them the identifier it is written with
     * @param lines        receives a sentence for each thing left out; none says that a relationship is when another one
     *                     that stays has its {@code unique-id}
     */
    static void prune(
        @NonNull ObjectNode architecture,
        @NonNull Set<List<String>> dangling,
        @NonNull Map<JsonNode, String> ifEmpty,
        @NonNull Runnable identify,
        @NonNull Collection<String> lines
    ) {
        val declared = nodesAndInterfaces(architecture);
        val names = new CalmNames(name -> !declared.contains(name) && !dangling.contains(name));
        // by identifier, why each relationship is left out; and what is to tell of those that stay
        val leftOut = new ArrayList<Map.Entry<String, String>>();
        val told = new ArrayList<Runnable>();
        take(architecture.path(RELATIONSHIPS), relationship -> {
            val taken = new ArrayList<UnaryOperator<String>>();
            val why = names.takeNodes(relationship, ifEmpty.get(relationship), taken);
            why.ifPresentOrElse(
                reason -> leftOut.add(Map.entry(relationship.path(UNIQUE_ID).asText(), reason)),
                () ->
                    told.add(() -> taken.forEach(line -> lines.add(line.apply(relationship.path(UNIQUE_ID).asText()))))
            );
            return why.isPresent();
        });
        identify.run();

        // a decision or a flow cannot name a relationship that was just left out
        val written = relationshipsOf(architecture);
        declared.addAll(written);
        told.forEach(Runnable::run);
        leftOut
            .stream()
            .filter(relationship -> !written.contains(List.of(RELATIONSHIP, relationship.getKey())))
            .forEach(relationship ->
                lines.add(
                    "the relationship `" + relationship.getKey() + "` is left out of CALM: " + relationship.getValue()
                )
            );
        entries(architecture.path(RELATIONSHIPS)).forEach(relationship -> names.takeDecided(relationship, lines));
        names.takeTransitions(architecture, lines);
    }

    /**
     * Takes out of a relationship the names of nodes and interfaces that are gone.
     *
     * @param relationship the relationship to change
     * @param ifEmpty      for one the export put together, why it is left out when it has no member; else null
     * @param lines        receives, for each name taken out, its sentence for the identifier of the relationship
     * @return why CALM refuses what is left of the relationship, or nothing when it stays
     */
    private Optional<String> takeNodes(JsonNode relationship, String ifEmpty, List<UnaryOperator<String>> lines) {
        val type = relationship.path(RELATIONSHIP_TYPE);
        val refusals = new ArrayList<String>();

        for (val side : List.of("source", "destination")) {
            val end = type.path("connects").path(side);
            val node = end.path(NODE);
            if (isGone(node, NODE)) {
                refusals.add(noSuchNode(node));
            }
            val interfaces = end.path(INTERFACES);
            val taken = take(interfaces, name -> node.isTextual() && isGone(name, INTERFACE, node.textValue()));
            taken.forEach(name ->
                lines.add(
                    identifier ->
                        "the interface `" +
                        name.textValue() +
                        "` is left out of the relationship `" +
                        identifier +
                        "`: the node `" +
                        node.textValue() +
                        "` has no such interface"
                )
            );
            if (!taken.isEmpty() && interfaces.isEmpty()) {
                ((ObjectNode) end).remove(INTERFACES);
            }
        }

        for (val sort : List.of("interacts", "composed-of", "deployed-in")) {
            val body = type.path(sort);
            val holder = body.path("interacts".equals(sort) ? "actor" : "container");
            if (isGone(holder, NODE)) {
                refusals.add(noSuchNode(holder));
            }
            val members = body.path(NODES);
            val taken = take(members, name -> isGone(name, NODE));
            taken.forEach(name -> lines.add(identifier -> leftOutOf(identifier, NODE, name)));
            if (members.isArray() && members.isEmpty() && (ifEmpty != null || !taken.isEmpty())) {
                refusals.add(ifEmpty == null ? NO_MEMBER : ifEmpty);
            }
        }

        entries(type.path(OPTIONS)).forEach(decision ->
            take(decision.path(NODES), name -> isGone(name, NODE)).forEach(name ->
                lines.add(identifier -> leftOutOf(identifier, NODE, name))
            )
        );
        return refusals.stream().findFirst();
    }

    /** Takes out of the decisions of a relationship the names of relationships that are gone: a decision stays. */
    private void takeDecided(JsonNode relationship, Collection<String> lines) {
        val identifier = relationship.path(UNIQUE_ID).asText();
        entries(relationship.path(RELATIONSHIP_TYPE).path(OPTIONS)).forEach(decision ->
            take(decision.path(RELATIONSHIPS), name -> isGone(name, RELATIONSHIP)).forEach(name ->
                lines.add(leftOutOf(identifier, RELATIONSHIP, name))
            )
        );
    }

    /** Takes out of the flows the transitions of relationships that are gone, and the flows this leaves with none. */
    private void takeTransitions(ObjectNode architecture, Collection<String> lines) {
        val flows = architecture.path(FLOWS);
        val emptied = take(flows, flow -> {
            val identifier = flow.path(UNIQUE_ID).asText();
            val transitions = flow.path("transitions");
            val taken = take(transitions, transition ->
                isGone(transition.path("relationship-unique-id"), RELATIONSHIP)
            );
            val isLeftOut = !taken.isEmpty() && transitions.isEmpty();
            if (isLeftOut) {
                lines.add(
                    "the flow `" +
                        identifier +
                        "` is left out of CALM: no transition of it names a relationship that is left"
                );
            } else {
                taken.forEach(transition ->
                    lines.add(
                        "the relationship `" +
                            transition.path("relationship-unique-id").textValue() +
                            "` is left out of a transition of the flow `" +
                            identifier +
                            "`: there is no such relationship"
                    )
                );
            }
            return isLeftOut;
        });
        if (!emptied.isEmpty() && flows.isEmpty()) {
            architecture.remove(FLOWS);
        }
    }

    /**
     * Whether a value is a name, and one to take out.
     *
     * @param of what comes before the value in the name
     */
    private boolean isGone(JsonNode value, String... of) {
        return value.isTextual() && isGone.test(Stream.concat(Stream.of(of), Stream.of(value.textValue())).toList());
    }

    private static String noSuchNode(JsonNode name) {
        return "it names `" + name.textValue() + "`, and there is no such node";
    }

    private static String leftOutOf(String relationship, String what, JsonNode name) {
        return (
            "the " +
            what +
            " `" +
            name.textValue() +
            "` is left out of the relationship `" +
            relationship +
            "`: there is no such " +
            what
        );
    }

    private static Set<List<String>> nodesAndInterfaces(JsonNode architecture) {
        val declared = new HashSet<List<String>>();
        entries(architecture.path(NODES)).forEach(node -> {
            val identifier = node.path(UNIQUE_ID);
            if (identifier.isTextual()) {
                declared.add(List.of(NODE, identifier.textValue()));
                entries(node.path(INTERFACES))
                    .map(entry -> entry.path(UNIQUE_ID))
                    .filter(JsonNode::isTextual)
                    .forEach(name -> declared.add(List.of(INTERFACE, identifier.textValue(), name.textValue())));
            }
        });
        return declared;
    }

    private static Set<List<String>> relationshipsOf(JsonNode architecture) {
        val declared = new HashSet<List<String>>();
        entries(architecture.path(RELATIONSHIPS))
            .map(relationship -> relationship.path(UNIQUE_ID))
            .filter(JsonNode::isTextual)
            .forEach(name -> declared.add(List.of(RELATIONSHIP, name.textValue())));
        return declared;
    }

    /** The entries of a list; what is no list has none. */
    private static Stream<JsonNode> entries(JsonNode list) {
        return list.isArray() ? StreamSupport.stream(list.spliterator(), false) : Stream.empty();
    }

    /** Takes out of a list the entries that pass the test, and returns them; what is no list is left as it is. */
    private static List<JsonNode> take(JsonNode list, Predicate<JsonNode> test) {
        val taken = new ArrayList<JsonNode>();
        if (list instanceof ArrayNode array) {
            for (var entries = array.elements(); entries.hasNext(); ) {
                val entry = entries.next();
                if (test.test(entry)) {
                    entries.remove();
                    taken.add(entry);
                }
            }
        }
        return taken;
    }
}
