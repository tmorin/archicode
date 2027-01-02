package io.morin.archicode.importer;

import static io.morin.archicode.importer.CalmPlacement.NODE_TYPE;
import static io.morin.archicode.importer.CalmPlacement.UNIQUE_ID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.export.CalmMapper;
import io.morin.archicode.export.CalmTags;
import io.morin.archicode.importer.CalmTimelineReader.Moment;
import io.morin.archicode.manifest.Manifest;
import io.morin.archicode.manifest.ManifestKind;
import io.morin.archicode.resource.plateau.Plateau;
import io.morin.archicode.resource.plateau.PlateauTree;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.val;

/**
 * Maps a CALM timeline to the manifests of a workspace with one plateau for each moment. Like {@link CalmImportMapper}, which
 * writes what the elements of each architecture hold, it is pure.
 *
 * <p><b>One element through the plateaus.</b> What a moment does not change, it does not write: each plateau but
 * {@code baseline} is the difference between the manifests of its moment and those of the moment it follows. Relationships
 * are walked in the order of their {@code unique-id}, and the keys of the objects that tags keep are sorted, so that another
 * order in the documents is no change.
 *
 * <p><b>Layers.</b> {@code CalmLayers} gives each node one layer over all the moments, so that a hosting added or removed
 * changes none; only a node that one moment hosts and another makes a host has two.
 *
 * <p><b>Moves and returns.</b> A node that a moment places under another holder or in another layer than the moment it follows,
 * or has again after a moment removed it, is another element there, with the same {@code calm.unique-id}: the plateau removes
 * the old one and adds the new, which says {@code replaces} within one layer. {@code CalmLineage} gives its id and these
 * names.
 *
 * <p><b>What no node holds.</b> What each moment and its whole architecture say is kept in one tag {@code calm.moment.<plateau>}
 * for each, on the first node of the architecture of {@code baseline}. No patch changes them, and they go with that node when
 * it is added again.
 */
final class CalmTimelineMapper {

    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String DETAILS = "details";
    private static final String ARCHITECTURE = "detailed-architecture";
    private static final String VALID_FROM = "valid-from";
    private static final String CURRENT_MOMENT = "current-moment";
    private static final String DECISION_STATUS = "decision-status";
    private static final String DECISION_REASON = "decision-reason";
    private static final String SCHEMA_KEY = "$schema";
    private static final String MANIFESTS = "manifests/";

    /** The keys of a timeline that a line of their own tells, or that hold no value of it. */
    private static final Set<String> NOT_OTHER_OF_A_TIMELINE = Set.of("moments", SCHEMA_KEY, CURRENT_MOMENT);

    /** The keys of a moment that its plateau gives back or that a line of their own tells; {@code details} apart. */
    private static final Set<String> NOT_OTHER_OF_A_MOMENT = Set.of(
        UNIQUE_ID,
        NODE_TYPE,
        NAME,
        DESCRIPTION,
        VALID_FROM,
        "predecessor",
        DECISION_STATUS,
        DECISION_REASON,
        DETAILS
    );

    private static final String REPLACES = "replaces";

    /** The keys of the content of a manifest that a patch changes: all that an import writes, but the id. */
    private static final List<String> PATCHED = List.of(
        NAME,
        DESCRIPTION,
        "type",
        "tags",
        "relationships",
        "applications",
        REPLACES
    );

    private CalmTimelineMapper() {}

    /** A moment, its architecture with its keys sorted, and where the nodes of it go. */
    private record Placed(
        Moment moment,
        CalmModel model,
        Map<String, CalmPlacement.Ends> ends,
        CalmPlacement placement
    ) {}

    /** A node and the containers whose {@code composed-of} name it. */
    private record Claim(String member, Set<String> containers) {}

    /** By node, who held it in a moment and before it: the last one, and the last one for the same containers. */
    private record Holders(Map<String, String> last, Map<Claim, String> claimed) {}

    /** An element as one plateau holds it. */
    private record Element(String holder, boolean isTechnology, String reference, Planned planned) {
        ObjectNode content() {
            return planned.manifest().getContent();
        }
    }

    /**
     * Map a timeline.
     *
     * @param timeline    the document of the timeline
     * @param moments     its moments from the root down, the first of which has a node
     * @param workspaceId the id of the workspace, which every element keeps
     * @return the manifests
     */
    static CalmImportMapper.Mapped map(ObjectNode timeline, List<Moment> moments, String workspaceId) {
        val placed = place(moments);
        val lineage = new CalmLineage(placed.stream().map(Placed::placement).toList());
        // by the position of a moment, what the `replaces` of each node names there
        val replaces = new HashMap<Integer, Map<String, List<String>>>();
        val plateaus = plateaus(moments);
        // from the root down: a moment is named after the one it follows
        placed.forEach(moment -> {
            val position = moment.moment().position();
            val parent = moment.moment().parent();
            replaces.put(position, lineage.follow(moment.placement(), position, parent, plateaus.get(position)));
        });

        // in the order of first appearance: which node keeps a relationship that names none
        val order = List.copyOf(lineage.nodes());
        val drafted = placed
            .stream()
            .map(moment ->
                CalmImportMapper.draft(
                    moment.model(),
                    moment.ends(),
                    moment.placement(),
                    order.stream().filter(moment.model().nodes()::containsKey).findFirst().orElse(null)
                )
            )
            .toList();

        val unsorted = unsorted(moments, plateaus);
        val records = new LinkedHashMap<String, String>();
        val imported = JSON.objectNode();
        val ofMoments = JSON.objectNode();
        for (var i = 0; i < placed.size(); i++) {
            val moment = placed.get(i).moment();
            val plateau = plateaus.get(moment.position());
            // an entry for every plateau, even with nothing to keep: once the records are gone, it is what says that
            // there were moments
            ofMoments.set(plateau, CalmImportMapper.imported(placed.get(i).model(), drafted.get(i)));
            val kept = drafted.get(i).baseline();
            if (kept.path("document").isEmpty()) {
                kept.remove("document");
            }
            val followed = moments
                .stream()
                .filter(other -> other.position() == moment.parent())
                .findFirst()
                .map(Moment::value)
                .orElse(null);
            kept.set("moment", record(moment, plateau, followed));
            if (i == 0) {
                val rest = CalmTags.sorted(timeline).without(List.of("moments", "$schema"));
                if (!rest.isEmpty()) {
                    kept.set("timeline", rest);
                }
                if (!unsorted.isEmpty()) {
                    kept.set("unsorted", unsorted);
                }
            }
            records.put(CalmTags.moment(plateau), CalmTags.value(kept));
        }
        imported.set("moments", ofMoments);

        val keeper = placed.get(0).model().nodes().keySet().iterator().next();
        // some in the first moment too, which may be small beside the others: it is the one that stays when a plan is dropped
        val witnesses = new HashSet<>(CalmImportMapper.witnesses(placed.get(0).model().nodes().keySet()));
        witnesses.addAll(CalmImportMapper.witnesses(lineage.nodes()));
        val manifests = new ArrayList<Planned>();
        val links = new HashSet<List<String>>();
        // by the position of the moment
        val elements = new HashMap<Integer, Map<String, Element>>();
        for (var i = 0; i < placed.size(); i++) {
            val moment = placed.get(i).moment();
            val drafts = drafted.get(i).drafts();
            if (drafts.containsKey(keeper)) {
                drafts.get(keeper).tags.putAll(records);
            }
            CalmImportMapper.mark(drafts, workspaceId, imported, witnesses);
            addLinks(links, placed.get(i).ends(), drafted.get(i).split());

            val own = new LinkedHashMap<String, Element>();
            for (val place : placed.get(i).placement().holdersFirst()) {
                val planned = CalmImportMapper.manifest(drafts.get(place.uniqueId), lineage.holds(place.uniqueId));
                val names = replaces.get(moment.position()).get(place.uniqueId);
                if (!names.isEmpty()) {
                    names.forEach(planned.manifest().getContent().putArray(REPLACES)::add);
                }
                own.put(
                    place.uniqueId,
                    new Element(
                        place.holder == null ? null : place.holder.uniqueId,
                        place.isTechnology(),
                        place.reference,
                        planned
                    )
                );
            }
            elements.put(moment.position(), own);

            val plateau = plateaus.get(moment.position());
            val before = elements.get(moment.parent());
            if (before == null) {
                own.values().forEach(element -> manifests.add(element.planned()));
                manifests.add(plateau(moment, plateau, null, JSON.arrayNode()));
            } else {
                own.forEach((uniqueId, element) -> {
                    if (!stays(before, own, uniqueId)) {
                        manifests.add(added(element.planned(), plateau));
                    }
                });
                manifests.add(plateau(moment, plateau, plateaus.get(moment.parent()), patches(before, own)));
            }
        }

        return new CalmImportMapper.Mapped(
            manifests,
            CalmImportMapper.workspace(),
            lineage.nodes().size(),
            links.size(),
            report(timeline, placed, drafted, lineage, plateaus)
        );
    }

    /**
     * Adds the links of the model that the relationships of a moment give, each told apart by its {@code unique-id} and that
     * of its destination: a node that moves gives its links no other.
     */
    private static void addLinks(Set<List<String>> links, Map<String, CalmPlacement.Ends> ends, List<String> split) {
        split.forEach(uniqueId -> {
            val e = ends.get(uniqueId);
            if (CalmPlacement.CONNECTS.equals(e.sort()) || CalmPlacement.INTERACTS.equals(e.sort())) {
                e.to().forEach(destination -> links.add(List.of(uniqueId, destination)));
            }
        });
    }

    /**
     * The warning lines of a timeline: what an architecture alone would tell, counted over all moments, then what only a
     * timeline has to tell.
     */
    private static List<String> report(
        ObjectNode timeline,
        List<Placed> placed,
        List<CalmImportMapper.Drafted> drafted,
        CalmLineage lineage,
        Map<Integer, String> plateaus
    ) {
        val tally = new CalmImportMapper.Tally();
        val files = new HashSet<Path>();
        // the relationships of the hosts that nothing holds
        val ofLooseHosts = new HashSet<String>();
        for (var i = 0; i < placed.size(); i++) {
            val moment = placed.get(i);
            if (files.add(moment.moment().file().toAbsolutePath().normalize())) {
                tally.document(moment.model());
            }
            tally.elements(moment.model(), moment.ends(), drafted.get(i));
            val looseHosts = moment.placement().looseHosts();
            moment.ends().forEach((uniqueId, ends) -> {
                if (CalmPlacement.DEPLOYED_IN.equals(ends.sort()) && looseHosts.contains(ends.from())) {
                    ofLooseHosts.add(uniqueId);
                }
            });
        }

        val schema = timeline.get(SCHEMA_KEY);
        tally.timeline(
            CalmImportMapper.otherKeys(timeline, NOT_OTHER_OF_A_TIMELINE).collect(Collectors.toSet()),
            schema != null && !CalmMapper.TIMELINE_SCHEMA.equals(schema.textValue())
        );
        val moments = placed
            .stream()
            .map(moment -> moment.moment().value())
            .toList();
        moments.forEach(moment -> {
            val keys = CalmImportMapper.otherKeys(moment, NOT_OTHER_OF_A_MOMENT).collect(Collectors.toSet());
            // a path of an architecture alone is not kept
            if (details(moment.get(DETAILS)) != null) {
                keys.add(DETAILS);
            }
            tally.moment(keys, CalmImportMapper.hasOddValue(moment, NAME, NODE_TYPE, VALID_FROM));
        });

        val lines = tally.lines(ofLooseHosts);
        ImportSupport.add(lines, "descriptions of moments kept only in tags: %d", having(moments, DESCRIPTION));
        ImportSupport.add(lines, "`current-moment` kept only in tags: %d", timeline.has(CURRENT_MOMENT) ? 1 : 0);
        ImportSupport.add(lines, "`decision-status` kept only in tags: %d", having(moments, DECISION_STATUS));
        ImportSupport.add(lines, "`decision-reason` kept only in tags: %d", having(moments, DECISION_REASON));
        ImportSupport.add(
            lines,
            "`deployed-in` relationships written only in tags, their host being held by nothing: %d",
            ofLooseHosts.size()
        );
        val documents = placed.stream().map(moment -> CalmImportMapper.ofTheDocument(moment.model().document()));
        if (documents.distinct().count() > 1) {
            lines.add(
                "`diff` shows no change of the flows, controls, adrs and metadata of a whole architecture: " +
                    "they differ between the moments"
            );
        }
        lines.addAll(lineage.lines());

        lineage
            .nodes()
            .forEach(uniqueId -> CalmImportMapper.tellTheId(lines, "node", uniqueId, lineage.firstId(uniqueId)));
        placed.forEach(moment -> {
            val value = moment.moment().value();
            val name = value.path(DETAILS).path(ARCHITECTURE).textValue();
            val written = CalmMapper.architectureFile(plateaus.get(moment.moment().position()));
            if (!CalmTimelineReader.isUrl(name) && !written.equals(name)) {
                lines.add(
                    String.format(
                        "the architecture `%s` of the moment `%s` is written as `%s` by an export",
                        name,
                        value.path(UNIQUE_ID).textValue(),
                        written
                    )
                );
            }
        });
        placed.forEach(moment ->
            CalmImportMapper.tellTheId(
                lines,
                "moment",
                moment.moment().value().path(UNIQUE_ID).textValue(),
                plateaus.get(moment.moment().position())
            )
        );
        return lines;
    }

    private static int having(List<ObjectNode> moments, String key) {
        return Math.toIntExact(
            moments
                .stream()
                .filter(moment -> moment.has(key))
                .count()
        );
    }

    /** Places the nodes of each moment, in the layers that all moments give them. */
    private static List<Placed> place(List<Moment> moments) {
        val models = moments
            .stream()
            .map(moment -> sorted(moment.architecture()))
            .toList();
        val shapes = IntStream.range(0, moments.size())
            .mapToObj(i ->
                new CalmLayers.Shape(
                    moments.get(i).position(),
                    moments.get(i).parent(),
                    models.get(i).nodes(),
                    CalmPlacement.ends(models.get(i).relationships())
                )
            )
            .toList();
        val placements = CalmLayers.place(shapes, marks -> hold(shapes, marks));
        return IntStream.range(0, moments.size())
            .mapToObj(i -> new Placed(moments.get(i), models.get(i), shapes.get(i).ends(), placements.get(i)))
            .toList();
    }

    /** An architecture with its keys and its relationships sorted. */
    private static CalmModel sorted(CalmModel architecture) {
        val nodes = new LinkedHashMap<String, ObjectNode>();
        architecture.nodes().forEach((uniqueId, node) -> nodes.put(uniqueId, CalmTags.sorted(node)));
        val relationships = new TreeMap<String, ObjectNode>();
        architecture
            .relationships()
            .forEach((uniqueId, relationship) -> relationships.put(uniqueId, CalmTags.sorted(relationship)));
        return new CalmModel(CalmTags.sorted(architecture.document()), nodes, relationships);
    }

    /**
     * Places the nodes of each moment under its marks, each node held, when that can be, as in the nearest moment under it in
     * which the same containers named it, and else as it was last held.
     */
    private static List<CalmPlacement> hold(List<CalmLayers.Shape> moments, List<CalmLayers.Marks> marks) {
        // by the position of a moment
        val holders = new HashMap<Integer, Holders>();
        return IntStream.range(0, moments.size())
            .mapToObj(i -> {
                val moment = moments.get(i);
                val before = holders.getOrDefault(moment.parent(), new Holders(Map.of(), Map.of()));
                val claims = claims(moment.nodes().keySet(), moment.ends());
                val preferred = new HashMap<>(before.last());
                claims.forEach((uniqueId, claim) -> {
                    val holder = before.claimed().get(claim);
                    if (holder != null) {
                        preferred.put(uniqueId, holder);
                    }
                });
                val placement = CalmPlacement.ofMoment(moment.nodes(), moment.ends(), preferred, marks.get(i));
                val last = new HashMap<>(before.last());
                val claimed = new HashMap<>(before.claimed());
                placement
                    .places()
                    .values()
                    .stream()
                    .filter(place -> place.holder != null)
                    .forEach(place -> {
                        last.put(place.uniqueId, place.holder.uniqueId);
                        claimed.put(claims.get(place.uniqueId), place.holder.uniqueId);
                    });
                holders.put(moment.position(), new Holders(last, claimed));
                return placement;
            })
            .toList();
    }

    /** By node, what the {@code composed-of} relationships of an architecture claim of it. */
    private static Map<String, Claim> claims(Set<String> nodes, Map<String, CalmPlacement.Ends> ends) {
        val containers = new HashMap<String, Set<String>>();
        ends.values()
            .stream()
            .filter(e -> CalmPlacement.COMPOSED_OF.equals(e.sort()) && nodes.contains(e.from()))
            .forEach(e ->
                e.to().forEach(member -> containers.computeIfAbsent(member, absent -> new HashSet<>()).add(e.from()))
            );
        return nodes
            .stream()
            .collect(Collectors.toMap(node -> node, node -> new Claim(node, containers.getOrDefault(node, Set.of()))));
    }

    /**
     * The ids of the plateaus by the position of their moments: {@code baseline} for the root, and for another the id its
     * {@code unique-id} asks for, by the rule of the nodes.
     */
    private static Map<Integer, String> plateaus(List<Moment> moments) {
        val inArray = new ArrayList<>(moments.subList(1, moments.size()));
        inArray.sort(Comparator.comparingInt(Moment::position));
        // the root first, so that no other takes its id
        inArray.add(0, moments.get(0));

        val bases = new ArrayList<String>();
        bases.add(Plateau.BASELINE);
        inArray
            .stream()
            .skip(1)
            .forEach(moment -> {
                val slug = ImportIds.slug(moment.value().path(UNIQUE_ID).asText());
                bases.add(ImportIds.hasAlphanumeric(slug) ? slug : "plateau_" + (moment.position() + 1));
            });
        val ids = ImportIds.assign(bases, Collections.nCopies(bases.size(), false)).ids();

        val plateaus = new HashMap<Integer, String>();
        for (var i = 0; i < inArray.size(); i++) {
            plateaus.put(inArray.get(i).position(), ids.get(i));
        }
        return plateaus;
    }

    /**
     * By plateau, the date of each dated moment when the array does not list them in the order of their dates, so that an
     * export can give that order back; else nothing.
     */
    private static ObjectNode unsorted(List<Moment> moments, Map<Integer, String> plateaus) {
        val dated = moments
            .stream()
            .sorted(Comparator.comparingInt(Moment::position))
            .filter(moment -> CalmMapper.isDate(moment.value().path(VALID_FROM).textValue()))
            .toList();
        val dates = dated
            .stream()
            .map(moment -> moment.value().path(VALID_FROM).textValue())
            .toList();
        val unsorted = JSON.objectNode();
        // `yyyy-mm-dd` sorts as the date does
        if (!dates.equals(dates.stream().sorted().toList())) {
            dated.forEach(moment -> unsorted.set(plateaus.get(moment.position()), moment.value().get(VALID_FROM)));
        }
        return unsorted;
    }

    /**
     * What is kept of a moment: its place in the array, and what its plateau does not give back. When its date is earlier
     * than that of the moment it follows, both are kept too: an export does not tell of the horizons that are still these.
     *
     * @param followed the moment it follows, or null for the first
     */
    private static ObjectNode record(Moment moment, String plateau, ObjectNode followed) {
        val record = JSON.objectNode().put("position", moment.position());
        val values = JSON.objectNode();
        CalmTags.sorted(moment.value())
            .properties()
            .forEach(field -> {
                val value = notHeld(field.getKey(), field.getValue(), plateau);
                if (value != null) {
                    values.set(field.getKey(), value);
                }
            });
        if (!values.isEmpty()) {
            record.set("values", values);
        }
        val absent = JSON.arrayNode();
        List.of(NAME, DESCRIPTION, NODE_TYPE)
            .stream()
            .filter(key -> !moment.value().has(key))
            .forEach(absent::add);
        if (!absent.isEmpty()) {
            record.set("absent", absent);
        }
        if (followed != null) {
            val date = moment.value().path(VALID_FROM).textValue();
            val above = followed.path(VALID_FROM).textValue();
            if (PlateauTree.isEarlier(date, above)) {
                record.putArray("earlier").add(date).add(above);
            }
        }
        return record;
    }

    /** What of a value of a moment its plateau does not give back, or null when it gives all of it. */
    private static JsonNode notHeld(String key, JsonNode value, String plateau) {
        return switch (key) {
            case UNIQUE_ID -> plateau.equals(value.textValue()) ? null : value;
            case NAME -> CalmImportMapper.isText(value) ? null : value;
            case NODE_TYPE -> "moment".equals(value.textValue()) ? null : value;
            case "valid-from" -> CalmMapper.isDate(value.textValue()) ? null : value;
            case DETAILS -> details(value);
            default -> value;
        };
    }

    /** The {@code details} of a moment without the path of its architecture, which an export writes anew. A URL stays. */
    private static JsonNode details(JsonNode details) {
        if (!(details instanceof ObjectNode object)) {
            return details;
        }
        val kept = object.deepCopy();
        if (!CalmTimelineReader.isUrl(kept.path(ARCHITECTURE).asText())) {
            kept.remove(ARCHITECTURE);
        }
        return kept.isEmpty() ? null : kept;
    }

    /**
     * The manifest of a plateau.
     *
     * @param override the plateau it overrides, or null for {@code baseline}
     */
    private static Planned plateau(Moment moment, String id, String override, ArrayNode patches) {
        val content = JSON.objectNode().put("id", id);
        val name = moment.value().get(NAME);
        if (CalmImportMapper.isText(name)) {
            content.set(NAME, name);
        }
        val date = moment.value().get("valid-from");
        if (CalmImportMapper.isText(date)) {
            content.set("horizon", date);
        }
        if (override != null) {
            content.put("override", override);
        }
        if (!patches.isEmpty()) {
            content.set("patches", patches);
        }
        return new Planned(
            MANIFESTS + "plateaus/" + id + ".yaml",
            Manifest.builder()
                .header(Manifest.Header.builder().kind(ManifestKind.PLATEAU).version("1").build())
                .content(content)
                .build()
        );
    }

    /** The manifest of an element that a plateau adds. */
    private static Planned added(Planned planned, String plateau) {
        val manifest = planned.manifest();
        return new Planned(
            MANIFESTS + "plateaus/" + plateau + "/" + planned.path().substring(MANIFESTS.length()),
            manifest.toBuilder().header(manifest.getHeader().toBuilder().plateau(plateau).build()).build()
        );
    }

    /**
     * Whether a node is the same element in a plateau as in the one it overrides: in the same layer, under the same
     * reference. A node that moved is not.
     */
    private static boolean stays(Map<String, Element> before, Map<String, Element> after, String uniqueId) {
        val was = before.get(uniqueId);
        val is = after.get(uniqueId);
        return (
            was != null &&
            is != null &&
            was.isTechnology() == is.isTechnology() &&
            was.reference().equals(is.reference())
        );
    }

    /**
     * What changes the elements of a plateau into those of the next, but for those it adds: each element that does not stay
     * and whose holder does, then each field that differs in those that stay.
     */
    private static ArrayNode patches(Map<String, Element> before, Map<String, Element> after) {
        val patches = JSON.arrayNode();
        before.forEach((uniqueId, element) -> {
            // one whose holder goes, goes with it
            if (
                !stays(before, after, uniqueId) && (element.holder() == null || stays(before, after, element.holder()))
            ) {
                patch(patches, "REMOVE", element);
            }
        });
        after.forEach((uniqueId, element) -> {
            if (!stays(before, after, uniqueId)) {
                return;
            }
            val was = before.get(uniqueId);
            for (val field : PATCHED) {
                val value = element.content().get(field);
                if (!Objects.equals(was.content().get(field), value)) {
                    val patch = patch(patches, value == null ? "REMOVE" : "SET", element).put("field", field);
                    if (value != null) {
                        patch.set("value", value);
                    }
                }
            }
        });
        return patches;
    }

    private static ObjectNode patch(ArrayNode patches, String operator, Element element) {
        val patch = patches.addObject().put("operator", operator).put("target", element.reference());
        return element.isTechnology() ? patch.put("layer", "technology") : patch;
    }
}
