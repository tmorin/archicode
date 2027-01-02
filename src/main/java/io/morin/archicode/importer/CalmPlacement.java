package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.val;

/**
 * Places the nodes of a CALM architecture in the model: for each one its holder, layer, id, reference and kind, and the
 * applications it hosts. It changes nothing it is given, and writes nothing: that is for {@link CalmImportMapper}.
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
 * <p><b>Timelines.</b> In a moment of one, {@code CalmLayers} says over all the moments which containers are no host and what
 * layer a node is of, whatever this moment holds: no tree joins the two layers, and the hosts of any moment are taken last.
 */
final class CalmPlacement {

    static final String CONNECTS = "connects";
    static final String INTERACTS = "interacts";
    static final String COMPOSED_OF = "composed-of";
    static final String DEPLOYED_IN = "deployed-in";
    static final String OPTIONS = "options";

    static final String UNIQUE_ID = "unique-id";
    static final String NODE_TYPE = "node-type";
    static final String RELATIONSHIP_TYPE = "relationship-type";
    static final String ACTOR = "actor";
    static final String NODES = "nodes";

    /**
     * The ends of a relationship that the model may hold.
     *
     * @param sort the type of the relationship
     * @param from the source, the actor or the container
     * @param to   the destination or the members, each once
     */
    record Ends(String sort, String from, List<String> to) {}

    /**
     * What the {@code deployed-in} relationships of an architecture make of its nodes.
     *
     * @param hosts  the containers that are hosts
     * @param hosted the members of a host that are no host
     */
    record Roles(Set<String> hosts, Set<String> hosted) {}

    /** The place of one node. */
    static final class Place {

        final String uniqueId;
        final ObjectNode node;
        private final int position;
        Place holder;
        private boolean host;
        /** Of a root: whether its tree holds a host. */
        private boolean treeHasHost;
        /** Of a root: whether its tree holds a hosted application. */
        private boolean treeHasHosted;
        String id;
        String reference;
        String kind;
        final List<Place> members = new ArrayList<>();
        final Set<Place> applications = new LinkedHashSet<>();

        private Place(String uniqueId, ObjectNode node, int position) {
            this.uniqueId = uniqueId;
            this.node = node;
            this.position = position;
        }

        boolean isTechnology() {
            return root().treeHasHost;
        }

        boolean isHost() {
            return host;
        }

        private Place root() {
            var place = this;
            while (place.holder != null) {
                place = place.holder;
            }
            return place;
        }
    }

    /** By {@code unique-id}, in the order of the document. */
    private final Map<String, Place> places = new LinkedHashMap<>();

    /** In the order they are walked: the first to name a member holds it. */
    private final Map<String, Ends> ends;

    /** By relationship, the members that the model holds. */
    private final Map<String, Set<String>> held = new HashMap<>();

    private final List<Place> holdersFirst = new ArrayList<>();

    /** In a moment of a timeline, the containers that are hosts in no moment, nothing holding them in one. */
    private Set<String> looseHosts = Set.of();

    private CalmPlacement(Map<String, ObjectNode> nodes, Map<String, Ends> ends) {
        nodes.forEach((uniqueId, node) -> places.put(uniqueId, new Place(uniqueId, node, places.size() + 1)));
        this.ends = ends;
    }

    /**
     * @param relationships by {@code unique-id}
     * @return the ends of those whose shape the model may hold, in the same order
     */
    static Map<String, Ends> ends(Map<String, ObjectNode> relationships) {
        val ends = new LinkedHashMap<String, Ends>();
        relationships.forEach((uniqueId, relationship) -> {
            val found = ends(relationship);
            if (found != null) {
                ends.put(uniqueId, found);
            }
        });
        return ends;
    }

    /**
     * @param nodes by {@code unique-id}, in the order of the document
     * @param ends  what {@link #ends(Map)} gives, in the order to walk it
     * @return the places of the nodes
     */
    static CalmPlacement of(Map<String, ObjectNode> nodes, Map<String, Ends> ends) {
        val placement = new CalmPlacement(nodes, ends);
        placement.findHosts(roles(nodes, ends, Set.of()));
        placement.nestAll(member -> member.host);
        placement.host();
        placement.gather();
        placement.name(siblings -> {
            val bases = siblings.stream().map(CalmPlacement::base).toList();
            return ImportIds.assign(bases, Collections.nCopies(bases.size(), false)).ids();
        }, CalmPlacement::kind);
        return placement;
    }

    /**
     * Places the nodes of a moment of a timeline, which are then to be named with {@link #name}: ids and kinds are given
     * over all the moments, by {@code CalmLineage}. The {@code deployed-in} of a container that is no host by the marks is
     * held by no element of the model.
     *
     * @param nodes   as for {@link #of}
     * @param ends    as for {@link #of}
     * @param holders by node, the one that the earlier moments ask to hold it, which is taken before any other
     * @param marks   what all the moments say of these nodes
     * @return the places of the nodes, with their holders and members, and no name
     */
    static CalmPlacement ofMoment(
        Map<String, ObjectNode> nodes,
        Map<String, Ends> ends,
        Map<String, String> holders,
        CalmLayers.Marks marks
    ) {
        val placement = new CalmPlacement(nodes, ends);
        placement.findHosts(roles(nodes, ends, marks.notHosts()));
        placement.places.forEach((uniqueId, place) -> {
            place.treeHasHost |= marks.technology().contains(uniqueId);
            place.treeHasHosted |= marks.application().contains(uniqueId);
        });
        placement.nest((container, member) -> container.uniqueId.equals(holders.get(member.uniqueId)));
        // the hosts of any moment, so that equal nestings give equal holders
        placement.nestAll(member -> marks.hosts().contains(member.uniqueId));
        placement.host();
        placement.gather();
        placement.looseHosts = marks.notHosts();
        return placement;
    }

    /** The places by {@code unique-id}, in the order of the document. */
    Map<String, Place> places() {
        return places;
    }

    /** The containers of a {@code deployed-in} that are hosts in no moment because nothing holds them in one. */
    Set<String> looseHosts() {
        return looseHosts;
    }

    /** The places, each holder before its members. */
    List<Place> holdersFirst() {
        return holdersFirst;
    }

    /** The members of a relationship that the model holds, or null when it holds none. */
    Set<String> held(String relationship) {
        return held.get(relationship);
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

    /**
     * The hosts, then the applications they are to host: a host is never one of these.
     *
     * @param notHosts the containers of a {@code deployed-in} that are not to be hosts
     */
    static Roles roles(Map<String, ObjectNode> nodes, Map<String, Ends> ends, Set<String> notHosts) {
        val hostings = ends
            .values()
            .stream()
            .filter(e -> DEPLOYED_IN.equals(e.sort()))
            .toList();
        val hosts = hostings
            .stream()
            .map(Ends::from)
            .filter(
                from ->
                    nodes.containsKey(from) &&
                    !notHosts.contains(from) &&
                    !ACTOR.equals(nodes.get(from).path(NODE_TYPE).textValue())
            )
            .collect(Collectors.toSet());
        val hosted = hostings
            .stream()
            .filter(e -> hosts.contains(e.from()))
            .flatMap(e -> e.to().stream())
            .filter(member -> nodes.containsKey(member) && !hosts.contains(member))
            .collect(Collectors.toSet());
        return new Roles(hosts, hosted);
    }

    /** Marks the hosts and the applications they are to host. */
    private void findHosts(Roles roles) {
        roles.hosts().forEach(uniqueId -> {
            places.get(uniqueId).host = true;
            places.get(uniqueId).treeHasHost = true;
        });
        roles.hosted().forEach(uniqueId -> places.get(uniqueId).treeHasHosted = true);
    }

    /** Nests the members of the {@code composed-of} relationships, those that are last after the others. */
    private void nestAll(Predicate<Place> isLast) {
        nest((container, member) -> !isLast.test(member));
        nest((container, member) -> isLast.test(member));
    }

    /**
     * Nests members of the {@code composed-of} relationships.
     *
     * @param isTaken of a container and a member, whether this pass takes them
     */
    private void nest(BiPredicate<Place, Place> isTaken) {
        ends.forEach((relationship, e) -> {
            val container = COMPOSED_OF.equals(e.sort()) ? places.get(e.from()) : null;
            if (container == null) {
                return;
            }
            for (val uniqueId : e.to()) {
                val member = places.get(uniqueId);
                if (member != null && isTaken.test(container, member)) {
                    hold(relationship, container, member);
                }
            }
        });
    }

    /** Nests a member under a container, unless it has a holder, or a cycle or a mixed tree would result. */
    private void hold(String relationship, Place container, Place member) {
        if (member.holder != null) {
            return;
        }
        // the member has no holder: it is the root of its tree
        val root = container.root();
        val isMixed = (root.treeHasHost || member.treeHasHost) && (root.treeHasHosted || member.treeHasHosted);
        if (!root.equals(member) && !isMixed) {
            member.holder = container;
            root.treeHasHost |= member.treeHasHost;
            root.treeHasHosted |= member.treeHasHosted;
            held.computeIfAbsent(relationship, absent -> new HashSet<>()).add(member.uniqueId);
        }
    }

    /** Gives each host the applications its {@code deployed-in} relationships name. */
    private void host() {
        ends.forEach((relationship, e) -> {
            val container = DEPLOYED_IN.equals(e.sort()) ? places.get(e.from()) : null;
            if (container == null || !container.host) {
                return;
            }
            for (val uniqueId : e.to()) {
                val member = places.get(uniqueId);
                if (member != null && !member.host && container.applications.add(member)) {
                    held.computeIfAbsent(relationship, absent -> new HashSet<>()).add(uniqueId);
                }
            }
        });
    }

    /** Gives each holder its members, in the order of the document. */
    private void gather() {
        places
            .values()
            .stream()
            .filter(place -> place.holder != null)
            // not a method reference: the list is that of the holder of each place
            .collect(Collectors.groupingBy(place -> place.holder, LinkedHashMap::new, Collectors.toList()))
            .forEach((holder, members) -> holder.members.addAll(members));
    }

    /**
     * Gives each node its id, its reference and its kind, holders before their members.
     *
     * @param ids   of the roots of a layer, or of the members of one holder, the ids in the same order
     * @param kinds the kind of a node
     */
    void name(Function<List<Place>, List<String>> ids, Function<Place, String> kinds) {
        val roots = places
            .values()
            .stream()
            .filter(place -> place.holder == null)
            .collect(Collectors.partitioningBy(Place::isTechnology));
        val groups = new ArrayDeque<List<Place>>(List.of(roots.get(false), roots.get(true)));
        while (!groups.isEmpty()) {
            val siblings = groups.poll();
            val given = ids.apply(siblings);
            for (var i = 0; i < siblings.size(); i++) {
                val place = siblings.get(i);
                place.id = given.get(i);
                place.reference = place.holder == null ? place.id : place.holder.reference + "." + place.id;
                place.kind = kinds.apply(place);
                holdersFirst.add(place);
                if (!place.members.isEmpty()) {
                    groups.add(place.members);
                }
            }
        }
    }

    /** The id a node asks for. */
    static String base(Place place) {
        val slug = ImportIds.slug(place.uniqueId);
        return ImportIds.hasAlphanumeric(slug) ? slug : "node_" + place.position;
    }

    static String kind(Place place) {
        if (place.isTechnology()) {
            return place.holder == null && !place.host ? "environment" : "node";
        }
        if (place.holder != null) {
            return "container";
        }
        if (place.members.isEmpty() && ACTOR.equals(place.node.path(NODE_TYPE).textValue())) {
            return "person";
        }
        return "system";
    }
}
