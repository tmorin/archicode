package io.morin.archicode.importer;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.importer.CalmPlacement.Ends;
import io.morin.archicode.importer.CalmPlacement.Place;
import io.morin.archicode.importer.CalmPlacement.Roles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.val;

/**
 * Decides, over all the moments of a timeline, which containers of a {@code deployed-in} are hosts and which layer each node
 * takes, so that a hosting added or removed changes no layer.
 *
 * <p><b>Layers.</b> A node that some moment has as a host is of the technology layer, and one that some moment has hosted is
 * of the application layer, in every moment. A tree never joins the two, and every node of a tree of the technology layer is
 * of that layer in all moments. Only a node that one moment hosts and another makes a host has two layers: a moment where it
 * is neither takes that of the nearest moment under it that says one, else of the first from the root down that does.
 *
 * <p><b>Hosts.</b> A host that some moment has held by nothing is a host in no moment, since a layer that has plateaus holds
 * no node at its top.
 */
final class CalmLayers {

    /**
     * A moment, as far as its layers go.
     *
     * @param position its place in the array of the timeline
     * @param parent   the position of the moment it follows, which is none for the root
     * @param nodes    by {@code unique-id}, in the order of the document
     * @param ends     of its relationships, in the order to walk them
     */
    record Shape(int position, int parent, Map<String, ObjectNode> nodes, Map<String, Ends> ends) {}

    /**
     * What all the moments say of the nodes of one.
     *
     * @param notHosts    the containers of a {@code deployed-in} that are hosts in no moment
     * @param hosts       the nodes that are a host in some moment
     * @param technology  the nodes that are of the technology layer in this moment, whatever holds them
     * @param application those of the application layer
     */
    record Marks(Set<String> notHosts, Set<String> hosts, Set<String> technology, Set<String> application) {}

    private CalmLayers() {}

    /**
     * @param moments  from the root down
     * @param placeAll places every moment, from the root down, under the marks of each
     * @return the places of the nodes of each moment, in the same order
     */
    static List<CalmPlacement> place(List<Shape> moments, Function<List<Marks>, List<CalmPlacement>> placeAll) {
        val notHosts = new HashSet<String>();
        while (true) {
            val placements = layer(moments, Set.copyOf(notHosts), placeAll);
            val loose = places(placements)
                .stream()
                .filter(place -> place.isHost() && place.holder == null)
                .map(place -> place.uniqueId)
                .toList();
            // computed again without them, which may leave another host with no holder
            if (loose.isEmpty()) {
                return placements;
            }
            notHosts.addAll(loose);
        }
    }

    /** Places the moments until no tree gives the technology layer to a node that did not have it. */
    private static List<CalmPlacement> layer(
        List<Shape> moments,
        Set<String> notHosts,
        Function<List<Marks>, List<CalmPlacement>> placeAll
    ) {
        val roles = moments
            .stream()
            .map(moment -> CalmPlacement.roles(moment.nodes(), moment.ends(), notHosts))
            .toList();
        val hosts = roles
            .stream()
            .flatMap(role -> role.hosts().stream())
            .collect(Collectors.toSet());
        val hosted = roles
            .stream()
            .flatMap(role -> role.hosted().stream())
            .collect(Collectors.toSet());
        val twoLayers = hosts.stream().filter(hosted::contains).collect(Collectors.toSet());
        val technology = new HashSet<>(hosts);
        technology.removeAll(twoLayers);
        val application = new HashSet<>(hosted);
        application.removeAll(twoLayers);
        val layersOfTwo = layersOfTwo(moments, roles, twoLayers);

        while (true) {
            val marks = layersOfTwo
                .stream()
                .map(isTechnology ->
                    new Marks(
                        notHosts,
                        hosts,
                        with(technology, isTechnology, true),
                        with(application, isTechnology, false)
                    )
                )
                .toList();
            val placements = placeAll.apply(marks);
            val found = places(placements)
                .stream()
                .filter(place -> place.isTechnology() && !twoLayers.contains(place.uniqueId))
                .map(place -> place.uniqueId)
                .toList();
            if (!technology.addAll(found)) {
                return placements;
            }
        }
    }

    /** By moment, and by node of two layers, whether it is of the technology one there. */
    private static List<Map<String, Boolean>> layersOfTwo(
        List<Shape> moments,
        List<Roles> roles,
        Set<String> twoLayers
    ) {
        // what the first moment from the root down that says one says
        val first = new HashMap<String, Boolean>();
        roles.forEach(role -> said(role, twoLayers).forEach(first::putIfAbsent));
        // by the position of a moment, which comes after the one it follows
        val byPosition = new HashMap<Integer, Map<String, Boolean>>();
        val layers = new ArrayList<Map<String, Boolean>>();
        for (var i = 0; i < moments.size(); i++) {
            val own = new HashMap<>(byPosition.getOrDefault(moments.get(i).parent(), first));
            own.putAll(said(roles.get(i), twoLayers));
            byPosition.put(moments.get(i).position(), own);
            layers.add(own);
        }
        return layers;
    }

    /** What a moment says of the layer of the nodes of two: that of a host is the technology one. */
    private static Map<String, Boolean> said(Roles role, Set<String> twoLayers) {
        return twoLayers
            .stream()
            .filter(node -> role.hosts().contains(node) || role.hosted().contains(node))
            .collect(Collectors.toMap(node -> node, node -> role.hosts().contains(node)));
    }

    /** The nodes of one layer, with those of two that are of it in a moment. */
    private static Set<String> with(Set<String> nodes, Map<String, Boolean> isTechnology, boolean ofTechnology) {
        val all = new HashSet<>(nodes);
        isTechnology.forEach((node, is) -> {
            if (is == ofTechnology) {
                all.add(node);
            }
        });
        return all;
    }

    private static List<Place> places(List<CalmPlacement> placements) {
        return placements
            .stream()
            .flatMap(placement -> placement.places().values().stream())
            .toList();
    }
}
