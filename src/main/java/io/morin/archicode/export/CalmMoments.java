package io.morin.archicode.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.morin.archicode.resource.plateau.Plateau;
import io.morin.archicode.resource.plateau.PlateauTree;
import io.morin.archicode.workspace.Workspace;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.val;

/**
 * The moments of a workspace imported from a CALM timeline: what the tags {@code calm.moment.<plateau>} of an element of
 * {@code baseline} keep of each, and the timeline they give with the plateaus. Such a workspace is one where the tag of
 * {@code baseline} holds a {@code moment}.
 * <p>
 * They are all read from {@code baseline}, so that a value of a moment or of a whole architecture is written even in a
 * moment that does not have the element that keeps it.
 * <p>
 * A moment is what was kept of it, then what its plateau says: its name, its horizon and the plateau it overrides.
 */
final class CalmMoments {

    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private static final String UNIQUE_ID = "unique-id";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String NODE_TYPE = "node-type";
    private static final String METADATA = "metadata";
    private static final String DETAILS = "details";
    private static final String ARCHITECTURE = "detailed-architecture";
    private static final String VALID_FROM = "valid-from";
    private static final String PREDECESSOR = "predecessor";
    private static final String MOMENT = "moment";

    /** By plateau, what its tag holds. */
    private final Map<String, JsonNode> records;

    /** By plateau, its parts of the {@code calm.imported} tags. */
    private final Map<String, List<JsonNode>> imported;

    private CalmMoments(Map<String, JsonNode> records, Map<String, List<JsonNode>> imported) {
        this.records = records;
        this.imported = imported;
    }

    /**
     * @param baseline the workspace as {@code baseline} loads it
     * @param tree     its plateaus
     * @return the names of the tags of moments to read: one for each plateau in a workspace imported from a timeline, none in
     *     any other
     */
    static Set<String> tags(@NonNull Workspace baseline, @NonNull PlateauTree tree) {
        // a tag that cannot be read says nothing here: the overlay refuses it
        val isOfATimeline =
            tree.isLayered() &&
            Stream.of(baseline.appIndex, baseline.techIndex)
                .flatMap(index -> index.elementByReferenceIndex.values().stream())
                .anyMatch(element ->
                    CalmTags.read(element.getTags().get(CalmTags.MOMENT_BASELINE))
                        .filter(record -> record.has(MOMENT))
                        .isPresent()
                );
        return isOfATimeline ? tree.ids().stream().map(CalmTags::moment).collect(Collectors.toSet()) : Set.of();
    }

    /**
     * @param baseline the tags of the elements of {@code baseline}
     * @param plateaus the ids of the plateaus
     * @return what the tags keep of each moment
     * @throws io.morin.archicode.ArchiCodeException when a tag cannot be read back, with its name and what holds it
     */
    static CalmMoments read(@NonNull CalmOverlay.Kept baseline, @NonNull List<String> plateaus) {
        val records = new HashMap<String, JsonNode>();
        val imported = new HashMap<String, List<JsonNode>>();
        // by identifier, so that of two elements with a record for one plateau, the same one is read on every run
        new TreeMap<>(baseline.nodes()).forEach((identifier, element) -> {
            val tags = CalmOverlay.values(element, identifier);
            for (val plateau : plateaus) {
                val record = tags.get(CalmTags.moment(plateau));
                if (record != null && record.has(MOMENT)) {
                    records.putIfAbsent(plateau, record);
                }
            }
            val ofImport = tags.get(CalmTags.IMPORTED);
            if (ofImport != null) {
                ofImport
                    .path("moments")
                    .properties()
                    .forEach(part ->
                        imported.computeIfAbsent(part.getKey(), absent -> new ArrayList<>()).add(part.getValue())
                    );
            }
        });
        return new CalmMoments(records, imported);
    }

    /** What the overlay of a plateau takes from its moment; null for a plateau with no record. */
    CalmOverlay.Moment moment(String plateau) {
        val record = records.get(plateau);
        return record == null ? null : new CalmOverlay.Moment(record, imported.getOrDefault(plateau, List.of()));
    }

    /** Whether every plateau has a record, so that the timeline is made from them. */
    boolean covers(@NonNull List<PlateauTree.Node> plateaus) {
        return plateaus.stream().allMatch(plateau -> records.containsKey(plateau.id()));
    }

    /**
     * @param plateaus the plateaus of the workspace, each with a record
     * @param findings receives what there is to tell about them
     * @return the timeline, whose moments are in the order they had
     */
    ObjectNode timeline(@NonNull List<PlateauTree.Node> plateaus, @NonNull CalmMapper.Findings findings) {
        val uniqueIds = plateaus
            .stream()
            .map(PlateauTree.Node::id)
            .collect(
                Collectors.toMap(Function.identity(), id -> {
                    val kept = records.get(id).path(MOMENT).path("values").path(UNIQUE_ID);
                    return kept.isMissingNode() ? TextNode.valueOf(id) : kept;
                })
            );

        val timeline = JSON.objectNode();
        if (records.get(Plateau.BASELINE).path("timeline") instanceof ObjectNode kept) {
            timeline.setAll(kept);
        }
        timeline.put("$schema", CalmMapper.TIMELINE_SCHEMA);
        val moments = timeline.putArray("moments");
        plateaus
            .stream()
            .sorted(Comparator.comparingInt(plateau -> records.get(plateau.id()).path(MOMENT).path("position").asInt()))
            .forEach(plateau -> moments.add(moment(plateau, uniqueIds, findings)));
        return timeline;
    }

    /**
     * @param tree the plateaus of the workspace
     * @return the warnings of their load about horizons that are as the import found them: each earlier than the one of the
     *     plateau it overrides, as the {@code valid-from} of their moments were
     */
    Stream<String> horizonsAsImported(@NonNull PlateauTree tree) {
        return tree
            .nodes()
            .stream()
            .filter(plateau -> plateau.parent() != null && records.containsKey(plateau.id()))
            .filter(plateau -> {
                // the horizon of the moment and that of the one it followed, kept when the first was the earlier
                val earlier = records.get(plateau.id()).path(MOMENT).path("earlier");
                return (
                    earlier.path(0).asText().equals(plateau.horizon()) &&
                    earlier.path(1).asText().equals(tree.node(plateau.parent()).horizon())
                );
            })
            .flatMap(plateau -> tree.horizonWarning(plateau.id()).stream());
    }

    private ObjectNode moment(PlateauTree.Node plateau, Map<String, JsonNode> uniqueIds, CalmMapper.Findings findings) {
        val record = records.get(plateau.id()).path(MOMENT);
        val moment = JSON.objectNode();
        if (record.path("values") instanceof ObjectNode values) {
            moment.setAll(values.deepCopy());
        }
        val absent = StreamSupport.stream(record.path("absent").spliterator(), false).map(JsonNode::textValue).toList();
        findings.noteIfEmpty(plateau.name(), plateau.id(), NAME);
        findings.noteIfEmpty(plateau.horizon(), plateau.id(), "horizon");

        moment.set(UNIQUE_ID, uniqueIds.get(plateau.id()));
        if (!moment.has(NODE_TYPE) && !absent.contains(NODE_TYPE)) {
            moment.put(NODE_TYPE, MOMENT);
        }
        val name = CalmMapper.written(plateau.name());
        if (name.isPresent()) {
            moment.put(NAME, name.get());
        } else if (!moment.has(NAME) && !absent.contains(NAME)) {
            moment.put(NAME, plateau.id());
        }
        if (!moment.has(DESCRIPTION) && !absent.contains(DESCRIPTION) && moment.has(NAME)) {
            moment.set(DESCRIPTION, moment.get(NAME));
        }

        // a URL was kept; a path was not, since an export writes the file under its own name
        val details = moment.get(DETAILS) instanceof ObjectNode kept ? kept : moment.putObject(DETAILS);
        if (!details.has(ARCHITECTURE)) {
            details.put(ARCHITECTURE, CalmMapper.architectureFile(plateau.id()));
        }

        // a horizon that is no date is a `valid-from` kept as it was, or else a text of the metadata
        if (CalmMapper.isDate(plateau.horizon())) {
            moment.put(VALID_FROM, plateau.horizon());
        } else {
            CalmMapper.written(plateau.horizon())
                .filter(horizon -> !horizon.equals(moment.path(VALID_FROM).textValue()))
                .ifPresent(horizon -> {
                    findings.undatedPlateaus().add(plateau.id());
                    CalmOverlay.attach(moment, JSON.objectNode().put("horizon", horizon), moment.get(METADATA));
                });
        }

        if (moment.has(PREDECESSOR) && plateau.parent() != null) {
            moment.set(PREDECESSOR, uniqueIds.get(plateau.parent()));
        }
        return moment;
    }
}
