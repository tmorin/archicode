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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.NonNull;
import lombok.val;

/**
 * What an imported workspace keeps for its plateaus: the records that the tags {@code calm.moment.<plateau>} of an element
 * of {@code baseline} hold, the parts of the {@code calm.imported} tags, and for an imported timeline the one they give
 * with the plateaus. A timeline keeps a record for each moment, which holds a {@code moment}; an architecture keeps that
 * of {@code baseline} alone, which holds none.
 * <p>
 * The records are read from {@code baseline}, so that a value of a moment or of a whole architecture is written even in a
 * plateau that does not have the element that keeps it. The parts are read there too while there is a record. The
 * architecture of a plateau with no record, such as one added since the import, takes that of the nearest plateau under
 * it that has one.
 * <p>
 * A moment is what was kept of it, then what its plateau says: its name, its horizon and the plateau it overrides. A
 * plateau with no record of its own gives its moment as one of a workspace that no import wrote, after the imported ones.
 * Then the dated moments take the order of their dates, unless the import found them out of order, which the record of
 * {@code baseline} says under {@code unsorted}, and no plateau and no date has changed since. Once the moments no longer
 * follow each other as imported, each but that of {@code baseline} names its predecessor.
 * <p>
 * A record that no plateau has is that of a moment whose plateau was removed or given another id: the moment is left out
 * and told. With no plateau left at all, there is no timeline, and every moment is.
 * <p>
 * The records are all on one element. Once it is removed, the {@code calm.imported} tags of the others still say that
 * there were moments, even when only a later plateau than {@code baseline} holds one of them: that what they said is gone
 * is told, the timeline is that of a workspace that no import wrote, and each plateau takes the parts of the nearest
 * plateau at or under it that has one.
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
    private static final String CURRENT_MOMENT = "current-moment";

    private final PlateauTree tree;

    /** By plateau, what its tag holds. */
    private final Map<String, JsonNode> records;

    /** By plateau, its parts of the {@code calm.imported} tags. */
    private final Map<String, List<JsonNode>> imported;

    /** Whether a {@code calm.imported} tag has parts by moment, which only the import of a timeline writes. */
    private final boolean hadMoments;

    private CalmMoments(
        PlateauTree tree,
        Map<String, JsonNode> records,
        Map<String, List<JsonNode>> imported,
        boolean hadMoments
    ) {
        this.tree = tree;
        this.records = records;
        this.imported = imported;
        this.hadMoments = hadMoments;
    }

    /**
     * @param baseline the workspace as {@code baseline} loads it
     * @param tree     its plateaus
     * @return the names of the tags of moments to read: in a workspace imported from a timeline, one for each plateau and one
     *     for each other record, whose plateau is gone; none in any other
     */
    static Set<String> tags(@NonNull Workspace baseline, @NonNull PlateauTree tree) {
        val tags = Stream.of(baseline.appIndex, baseline.techIndex)
            .flatMap(index -> index.elementByReferenceIndex.values().stream())
            .flatMap(element -> element.getTags().entrySet().stream())
            .filter(tag -> tag.getKey().startsWith(CalmTags.MOMENTS))
            .toList();
        // a tag that cannot be read says nothing here: the overlay refuses it
        val isOfATimeline = tags.stream().anyMatch(
            tag ->
                CalmTags.MOMENT_BASELINE.equals(tag.getKey()) &&
                CalmTags.read(tag.getValue())
                    .filter(record -> record.has(MOMENT))
                    .isPresent()
        );
        if (!isOfATimeline) {
            return Set.of();
        }
        // one that cannot be read may be a record: it is read, so that it is refused
        val records = tags
            .stream()
            .filter(tag ->
                CalmTags.read(tag.getValue())
                    .map(record -> record.has(MOMENT))
                    .orElse(true)
            )
            .map(Map.Entry::getKey);
        return Stream.concat(tree.ids().stream().map(CalmTags::moment), records).collect(Collectors.toSet());
    }

    /**
     * @param plateaus the tags of the elements of each plateau, those of {@code baseline} first
     * @param tree     the plateaus
     * @return what the tags keep for them
     * @throws io.morin.archicode.ArchiCodeException when a tag cannot be read back, with its name and what holds it
     */
    static CalmMoments read(@NonNull List<CalmOverlay.Kept> plateaus, @NonNull PlateauTree tree) {
        val baseline = values(plateaus.getFirst()).toList();
        val records = new HashMap<String, JsonNode>();
        // the record of an architecture, which that of a moment for `baseline` comes before
        val ofArchitecture = new HashMap<String, JsonNode>();
        baseline.forEach(tags -> {
            tags.forEach((name, record) -> {
                if (name.startsWith(CalmTags.MOMENTS) && record.has(MOMENT)) {
                    records.putIfAbsent(name.substring(CalmTags.MOMENTS.length()), record);
                }
            });
            val whole = tags.get(CalmTags.MOMENT_BASELINE);
            if (whole != null && !whole.has(MOMENT)) {
                ofArchitecture.putIfAbsent(Plateau.BASELINE, whole);
            }
        });
        ofArchitecture.forEach(records::putIfAbsent);

        // with no record, `baseline` may hold no element of the import, while a later plateau still does
        val ofImports = (records.isEmpty() ? plateaus.stream().flatMap(CalmMoments::values) : baseline.stream())
            .map(tags -> tags.get(CalmTags.IMPORTED))
            .filter(Objects::nonNull)
            .toList();
        val imported = new HashMap<String, List<JsonNode>>();
        ofImports.forEach(ofImport -> {
            // a timeline has a part for each plateau that has something to keep; an architecture has one, that of
            // `baseline`
            final Set<Map.Entry<String, JsonNode>> parts = ofImport.has("moments")
                ? ofImport.path("moments").properties()
                : Map.of(Plateau.BASELINE, ofImport).entrySet();
            parts.forEach(part ->
                imported.computeIfAbsent(part.getKey(), absent -> new ArrayList<>()).add(part.getValue())
            );
        });
        val hadMoments = ofImports.stream().anyMatch(ofImport -> ofImport.has("moments"));
        return new CalmMoments(tree, records, imported, hadMoments);
    }

    /** What the tags of each element hold, by identifier: of two records for one plateau, the same is read on every run. */
    private static Stream<Map<String, JsonNode>> values(CalmOverlay.Kept plateau) {
        return new TreeMap<>(plateau.nodes())
            .entrySet()
            .stream()
            .map(element -> CalmOverlay.values(element.getValue(), element.getKey()));
    }

    /**
     * What the overlay of a plateau takes from the nearest plateau at or under it that has a record; null when none has.
     * For a timeline whose records are gone, what it takes from the nearest that has a part of {@code calm.imported}, with
     * no record.
     */
    CalmOverlay.Moment moment(String plateau) {
        val holders = isGone() ? imported.keySet() : records.keySet();
        return tree
            .chain(plateau)
            .stream()
            .map(PlateauTree.Node::id)
            .filter(holders::contains)
            // the chain starts at `baseline`: the last is the nearest
            .reduce((under, nearer) -> nearer)
            .map(id -> new CalmOverlay.Moment(records.get(id), imported.getOrDefault(id, List.of())))
            .orElse(null);
    }

    /** Whether the workspace was imported from a timeline, and no record of it is left. */
    boolean isGone() {
        return hadMoments && records.isEmpty();
    }

    /** Tells, for a timeline whose records are gone, that what they said is. */
    void tellGone(@NonNull Set<String> notPutBack) {
        if (isGone()) {
            notPutBack.add(
                "what the moments, the timeline and the whole documents said is gone with the element that held it"
            );
        }
    }

    /** Whether {@code baseline} has the record of a moment, so that the timeline is made from the records. */
    boolean isOfATimeline() {
        return hasMoment(Plateau.BASELINE);
    }

    /**
     * @param plateaus the plateaus of a workspace imported from a timeline, in the order of {@code plateau list}
     * @param mapper   gives the moment of a plateau that has no record
     * @param findings receives what there is to tell about them
     * @return the timeline: the imported moments in the order they had, then the others in that of their plateaus, and once
     *     a plateau or a date has changed since the import, the dated ones in the order of their dates
     */
    ObjectNode timeline(
        @NonNull List<PlateauTree.Node> plateaus,
        @NonNull CalmMapper mapper,
        @NonNull CalmMapper.Findings findings
    ) {
        val imported = plateaus
            .stream()
            .filter(plateau -> hasMoment(plateau.id()))
            .sorted(Comparator.comparingInt(plateau -> position(plateau.id())))
            .toList();
        val added = plateaus
            .stream()
            .filter(plateau -> !hasMoment(plateau.id()))
            .toList();
        val uniqueIds = uniqueIds(imported, added, findings);
        val listed = Stream.concat(imported.stream(), added.stream()).toList();
        // an import may list its dates out of order: that order stands while no plateau and no date has changed
        val ordered = isAsUnsorted(plateaus) ? listed : CalmMapper.inDateOrder(listed);
        if (
            !ordered
                .stream()
                .filter(plateau -> hasMoment(plateau.id()))
                .toList()
                .equals(imported)
        ) {
            findings.notPutBack().add("the dated moments are written in the order of their dates");
        }

        // with no predecessor, the order of the moments is the order of the timeline
        val hadPredecessors = records
            .values()
            .stream()
            .anyMatch(record -> record.path(MOMENT).path("values").has(PREDECESSOR));
        val namesPredecessors =
            hadPredecessors ||
            !added.isEmpty() ||
            !ordered.equals(listed) ||
            imported
                .stream()
                .anyMatch(
                    plateau -> plateau.parent() != null && position(plateau.parent()) != position(plateau.id()) - 1
                );
        if (namesPredecessors && !hadPredecessors) {
            findings.notPutBack().add("the moments now name their predecessors");
        }

        val timeline = timelineKeys(tellLeftOut(tree::contains, findings.notPutBack()), findings.notPutBack());
        timeline.put("$schema", CalmMapper.TIMELINE_SCHEMA);
        val moments = timeline.putArray("moments");
        // built as listed, so that what there is to tell is in that order
        val built = new HashMap<String, ObjectNode>();
        listed.forEach(plateau -> {
            val moment = hasMoment(plateau.id()) ? moment(plateau, findings) : mapper.toMoment(plateau, findings);
            moment.set(UNIQUE_ID, uniqueIds.get(plateau.id()));
            if (namesPredecessors && plateau.parent() != null) {
                moment.set(PREDECESSOR, uniqueIds.get(plateau.parent()));
            }
            built.put(plateau.id(), moment);
        });
        ordered.forEach(plateau -> moments.add(built.get(plateau.id())));
        return timeline;
    }

    /**
     * Tells what the timeline said, for a workspace imported from one that has no plateau left, so that none is written.
     *
     * @param notPutBack receives a sentence for each thing left out
     */
    void tellNoTimeline(@NonNull Set<String> notPutBack) {
        val keys = timelineKeys(tellLeftOut(plateau -> false, notPutBack), notPutBack);
        if (!keys.isEmpty()) {
            notPutBack.add(
                "the values of the timeline are left out of CALM, as there is no plateau: " +
                    keys
                        .properties()
                        .stream()
                        .map(key -> "`" + key.getKey() + "`")
                        .sorted()
                        .collect(Collectors.joining(", "))
            );
        }
    }

    /**
     * Tells each imported moment that is not written.
     *
     * @param isWritten whether the moment of a plateau is
     * @return the {@code unique-id} of each that is not
     */
    private List<JsonNode> tellLeftOut(Predicate<String> isWritten, Set<String> notPutBack) {
        return records
            .keySet()
            .stream()
            .filter(plateau -> hasMoment(plateau) && !isWritten.test(plateau))
            .map(plateau -> {
                val uniqueId = uniqueId(plateau);
                notPutBack.add(
                    "the moment `%s` is left out of CALM: there is no plateau `%s`".formatted(
                        uniqueId.asText(),
                        plateau
                    )
                );
                return uniqueId;
            })
            .toList();
    }

    /**
     * The keys of the imported timeline, without a {@code current-moment} that names a moment left out, which is told.
     */
    private ObjectNode timelineKeys(List<JsonNode> leftOut, Set<String> notPutBack) {
        val keys =
            records.getOrDefault(Plateau.BASELINE, JSON.missingNode()).path("timeline") instanceof ObjectNode kept
                ? kept.deepCopy()
                : JSON.objectNode();
        val current = keys.path(CURRENT_MOMENT);
        if (leftOut.contains(current)) {
            keys.remove(CURRENT_MOMENT);
            notPutBack.add(
                "`current-moment` is left out of CALM: the moment `%s` is not written".formatted(current.asText())
            );
        }
        return keys;
    }

    /**
     * Whether the import found dates out of order, and the plateaus are still those of its moments, with those dates.
     */
    private boolean isAsUnsorted(List<PlateauTree.Node> plateaus) {
        val dates = JSON.objectNode();
        plateaus
            .stream()
            .filter(plateau -> CalmMapper.isDate(plateau.horizon()))
            .forEach(plateau -> dates.put(plateau.id(), plateau.horizon()));
        val ids = plateaus.stream().map(PlateauTree.Node::id).collect(Collectors.toSet());
        return records.keySet().equals(ids) && dates.equals(records.get(Plateau.BASELINE).path("unsorted"));
    }

    private boolean hasMoment(String plateau) {
        return records.getOrDefault(plateau, JSON.missingNode()).has(MOMENT);
    }

    /** The place that the moment of an imported plateau had in the array. */
    private int position(String plateau) {
        return records.get(plateau).path(MOMENT).path("position").asInt();
    }

    /** The {@code unique-id} that the moment of an imported plateau had. */
    private JsonNode uniqueId(String plateau) {
        val kept = records.get(plateau).path(MOMENT).path("values").path(UNIQUE_ID);
        return kept.isMissingNode() ? TextNode.valueOf(plateau) : kept;
    }

    /**
     * @return by plateau, the {@code unique-id} of its moment: an imported one keeps its own, and an added one has the id of
     *     its plateau, with a number when an imported one has it
     */
    private Map<String, JsonNode> uniqueIds(
        List<PlateauTree.Node> imported,
        List<PlateauTree.Node> added,
        CalmMapper.Findings findings
    ) {
        val uniqueIds = new HashMap<String, JsonNode>();
        imported.forEach(plateau -> uniqueIds.put(plateau.id(), uniqueId(plateau.id())));
        val ofImported = uniqueIds.values().stream().map(JsonNode::asText).collect(Collectors.toSet());
        // the added plateaus whose id is free keep it, so a number is never one of theirs
        val taken = new HashSet<>(ofImported);
        added.forEach(plateau -> taken.add(plateau.id()));
        added.forEach(plateau -> {
            var written = plateau.id();
            if (ofImported.contains(written)) {
                written = CalmOverlay.free(written, taken);
                findings
                    .notPutBack()
                    .add(
                        "the added plateau `%s` is written as the moment `%s`: an imported moment has that `unique-id`".formatted(
                            plateau.id(),
                            written
                        )
                    );
            }
            uniqueIds.put(plateau.id(), TextNode.valueOf(written));
        });
        return uniqueIds;
    }

    /**
     * @return the warnings of the load of the plateaus about horizons that are as the import found them: each earlier than
     *     the one of the plateau it overrides, as the {@code valid-from} of their moments were
     */
    Stream<String> horizonsAsImported() {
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

    /** The moment of an imported plateau, without its {@code unique-id} and predecessor, which the others decide. */
    private ObjectNode moment(PlateauTree.Node plateau, CalmMapper.Findings findings) {
        val record = records.get(plateau.id()).path(MOMENT);
        val moment = JSON.objectNode();
        if (record.path("values") instanceof ObjectNode values) {
            moment.setAll(values.deepCopy());
        }
        val absent = StreamSupport.stream(record.path("absent").spliterator(), false).map(JsonNode::textValue).toList();
        findings.noteIfEmpty(plateau.name(), plateau.id(), NAME);
        findings.noteIfEmpty(plateau.horizon(), plateau.id(), "horizon");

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
        return moment;
    }
}
