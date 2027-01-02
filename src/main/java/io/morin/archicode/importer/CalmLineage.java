package io.morin.archicode.importer;

import io.morin.archicode.importer.CalmPlacement.Place;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.val;

/**
 * Follows the nodes of a timeline from one plateau to the next: the id a node takes in each, its kind, and what its
 * {@code replaces} names there.
 *
 * <p><b>Ids.</b> A reference is declared once in a chain of plateaus, and a patch changes no id. A node therefore keeps its
 * element while its layer and the reference of its holder stay; when it moves or comes back it is another element, which
 * takes the id the node asks for if no plateau under it declared that reference, and {@code -2}, {@code -3} otherwise.
 *
 * <p><b>Replaces.</b> A new element names the one the node was in the plateau under it, and every element the node was in
 * that layer before a plateau without it. The comparison of two plateaus does not follow what an element only inherits
 * across such a gap, so each plateau after it says its names again, with another value than the one under it.
 */
final class CalmLineage {

    private static final String SYSTEM = "system";

    /** The members of one holder, or the roots of one layer. */
    private record Siblings(String holder, boolean isTechnology) {}

    /** A node in one layer. */
    private record In(String uniqueId, boolean isTechnology) {}

    /** A reference, which each layer gives on its own. */
    private record Reference(String reference, boolean isTechnology) {}

    /** A node as a plateau holds it. */
    private record Held(
        boolean isTechnology,
        String holderReference,
        String id,
        String reference,
        List<String> replaces
    ) {}

    /**
     * What a chain of plateaus says, up to one of them.
     *
     * @param held     by node, how the last plateau holds it
     * @param last     by node, where the last plateau that had it held it
     * @param declared the references that its plateaus have declared
     * @param run      the references a node has had since the last plateau without it in that layer
     * @param former   the references it had before that
     */
    private record Chain(
        Map<String, Held> held,
        Map<String, Reference> last,
        Set<Reference> declared,
        Map<In, Set<String>> run,
        Map<In, Set<String>> former
    ) {}

    /** What the moments that have a node give it together. */
    private static final class Node {

        /** Its place in the first moment that has it. */
        private final Place first;

        /** The id it asks for, among those that the first moment of each gives the same holder. */
        private String id;

        /** Whether it is a system in some moment, and so is no person in any. */
        private boolean isSystem;

        /** Whether it holds or hosts in some moment. */
        private boolean holds;

        /** Where the plateaus hold it, all chains together. */
        private final Set<Reference> places = new HashSet<>();

        private Node(Place first) {
            this.first = first;
        }
    }

    /** By {@code unique-id}, in the order of first appearance. */
    private final Map<String, Node> nodes = new LinkedHashMap<>();

    /** The ids that the nodes of any moment ask for under one holder: no suffix takes one of these. */
    private final Map<Siblings, Set<String>> asked = new HashMap<>();

    /** By the position of a moment. */
    private final Map<Integer, Chain> chains = new HashMap<>();

    /** One line for each node that a plateau holds elsewhere than the last under it that had it. */
    private final List<String> changes = new ArrayList<>();

    /**
     * @param placements of every moment, from the root down
     */
    CalmLineage(List<CalmPlacement> placements) {
        placements.forEach(placement ->
            placement.places().forEach((uniqueId, place) -> {
                val node = nodes.computeIfAbsent(uniqueId, absent -> new Node(place));
                node.isSystem |= SYSTEM.equals(CalmPlacement.kind(place));
                node.holds |= !place.members.isEmpty() || !place.applications.isEmpty();
            })
        );

        val siblings = new LinkedHashMap<Siblings, List<Node>>();
        nodes
            .values()
            .forEach(node -> siblings.computeIfAbsent(siblingsOf(node.first), absent -> new ArrayList<>()).add(node));
        siblings.values().forEach(group -> {
            val bases = group
                .stream()
                .map(node -> CalmPlacement.base(node.first))
                .toList();
            val ids = ImportIds.assign(bases, Collections.nCopies(bases.size(), false)).ids();
            for (var i = 0; i < group.size(); i++) {
                group.get(i).id = ids.get(i);
            }
        });

        placements.forEach(placement ->
            placement
                .places()
                .forEach((uniqueId, place) ->
                    asked.computeIfAbsent(siblingsOf(place), absent -> new HashSet<>()).add(nodes.get(uniqueId).id)
                )
        );
    }

    /** The {@code unique-id}s of the nodes of all moments, in the order of first appearance. */
    Set<String> nodes() {
        return nodes.keySet();
    }

    /** Whether a node holds or hosts in some moment. */
    boolean holds(String uniqueId) {
        return nodes.get(uniqueId).holds;
    }

    /** The id a node has where it first appears. */
    String firstId(String uniqueId) {
        return nodes.get(uniqueId).id;
    }

    /**
     * Names the nodes of a moment, after the moment it follows.
     *
     * @param placement the places of its nodes, which take their ids, references and kinds
     * @param position  the position of the moment
     * @param parent    the position of the moment it follows, which is none for the root
     * @param plateau   the id of the plateau of the moment
     * @return by node, what the {@code replaces} of its element names in the plateau of the moment
     */
    Map<String, List<String>> follow(CalmPlacement placement, int position, int parent, String plateau) {
        val before = chains.getOrDefault(parent, new Chain(Map.of(), Map.of(), Set.of(), Map.of(), Map.of()));
        placement.name(siblings -> ids(siblings, before), this::kind);

        val held = new HashMap<String, Held>();
        val last = new HashMap<>(before.last());
        val declared = new HashSet<>(before.declared());
        val run = new HashMap<>(before.run());
        val former = new HashMap<>(before.former());
        // the run of a node in a layer ends with a plateau that does not hold it there
        before
            .run()
            .keySet()
            .forEach(in -> {
                val place = placement.places().get(in.uniqueId());
                if (place == null || place.isTechnology() != in.isTechnology()) {
                    former.merge(in, run.remove(in), CalmLineage::union);
                }
            });

        val replaces = new HashMap<String, List<String>>();
        placement.holdersFirst().forEach(place -> {
            val in = new In(place.uniqueId, place.isTechnology());
            val names = replaces(place, before.held().get(place.uniqueId), former.getOrDefault(in, Set.of()));
            val holderReference = place.holder == null ? null : place.holder.reference;
            held.put(place.uniqueId, new Held(in.isTechnology(), holderReference, place.id, place.reference, names));
            val now = new Reference(place.reference, in.isTechnology());
            declared.add(now);
            nodes.get(place.uniqueId).places.add(now);
            val was = last.put(place.uniqueId, now);
            if (was != null && !was.equals(now)) {
                changes.add(
                    String.format(
                        "the node `%s` changes place: in the plateau %s it is `%s` of the %s layer",
                        place.uniqueId,
                        plateau,
                        now.reference(),
                        now.isTechnology() ? "technology" : "application"
                    )
                );
            }
            run.merge(in, Set.of(place.reference), CalmLineage::union);
            replaces.put(place.uniqueId, names);
        });

        chains.put(position, new Chain(held, last, declared, run, former));
        return replaces;
    }

    /**
     * The warning lines of the nodes that are not in one place over the timeline: each change, in the order the moments
     * were named, then what these do to the comparison of plateaus.
     */
    List<String> lines() {
        val lines = new ArrayList<>(changes);
        if (
            nodes
                .values()
                .stream()
                .anyMatch(node -> node.places.size() > 1)
        ) {
            lines.add(
                "nodes change reference or layer: `diff` against a moment that is not stood on can show changes " +
                    "the architectures do not have"
            );
        }
        val isOfTwoLayers = nodes
            .values()
            .stream()
            .anyMatch(node -> node.places.stream().map(Reference::isTechnology).distinct().count() > 1);
        if (isOfTwoLayers) {
            lines.add("nodes change layer: `diff` shows them as removed and new");
        }
        return lines;
    }

    /**
     * What the {@code replaces} of the element of a place names, sorted but for its own reference, which comes last.
     *
     * @param at     how the plateau under it holds the node, or null when it does not
     * @param former the references the node had in this layer before a plateau without it
     */
    private static List<String> replaces(Place place, Held at, Set<String> former) {
        val isThere = at != null && at.isTechnology() == place.isTechnology();
        if (isThere && at.reference().equals(place.reference)) {
            if (former.isEmpty()) {
                return at.replaces();
            }
            val names = List.copyOf(new TreeSet<>(former));
            // another value than the one under it, or the comparison takes the word to be that of the plateau under it
            return names.equals(at.replaces())
                ? Stream.concat(names.stream(), Stream.of(place.reference)).toList()
                : names;
        }
        val names = new TreeSet<>(former);
        if (isThere) {
            names.add(at.reference());
        }
        return List.copyOf(names);
    }

    /** The ids of the members of one holder, or of the roots of one layer, in a plateau over those of a chain. */
    private List<String> ids(List<Place> siblings, Chain before) {
        if (siblings.isEmpty()) {
            return List.of();
        }
        val first = siblings.get(0);
        val isTechnology = first.isTechnology();
        val holderReference = first.holder == null ? null : first.holder.reference;
        val prefix = holderReference == null ? "" : holderReference + ".";

        val ids = new ArrayList<String>();
        val taken = new HashSet<String>();
        // those that stay where they were keep their ids, which are given first
        siblings.forEach(place -> {
            val at = before.held().get(place.uniqueId);
            val stays =
                at != null &&
                at.isTechnology() == isTechnology &&
                Objects.equals(at.holderReference(), holderReference);
            ids.add(stays ? at.id() : null);
            if (stays) {
                taken.add(at.id());
            }
        });

        // neither a sibling's nor one that a plateau under this one declared
        Predicate<String> isFree = id ->
            !taken.contains(id) && !before.declared().contains(new Reference(prefix + id, isTechnology));
        val reserved = asked.get(siblingsOf(first));
        for (var i = 0; i < siblings.size(); i++) {
            if (ids.get(i) != null) {
                continue;
            }
            val base = nodes.get(siblings.get(i).uniqueId).id;
            var id = base;
            for (var suffix = 2; !isFree.test(id) || (!id.equals(base) && reserved.contains(id)); suffix++) {
                id = base + "-" + suffix;
            }
            ids.set(i, id);
            taken.add(id);
        }
        return ids;
    }

    private String kind(Place place) {
        val kind = CalmPlacement.kind(place);
        // a root is a person only when it is one wherever it is
        return "person".equals(kind) && nodes.get(place.uniqueId).isSystem ? SYSTEM : kind;
    }

    private static Siblings siblingsOf(Place place) {
        return new Siblings(place.holder == null ? null : place.holder.uniqueId, place.isTechnology());
    }

    private static Set<String> union(Set<String> one, Set<String> other) {
        val all = new TreeSet<>(one);
        all.addAll(other);
        return all;
    }
}
