package io.morin.archicode.importer;

import static io.morin.archicode.importer.CalmPlacement.NODE_TYPE;
import static io.morin.archicode.importer.CalmPlacement.UNIQUE_ID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.export.CalmMapper;
import io.morin.archicode.export.CalmTags;
import io.morin.archicode.importer.CalmPlacement.Place;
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
import lombok.val;

/**
 * Maps a CALM timeline to the manifests of a workspace with one plateau for each moment. Like {@link CalmImportMapper}, which
 * writes what the elements of each architecture hold, it is pure.
 *
 * <p><b>One element through the plateaus.</b> A node has one id, reference and kind in every moment. What a moment does not
 * change, it does not write: each plateau but {@code baseline} is the difference between the manifests of its moment and those
 * of the moment it follows. Relationships are walked in the order of their {@code unique-id}, and the keys of the objects that
 * tags keep are sorted, so that another order in the documents is no change.
 *
 * <p><b>What no node holds.</b> What each moment and its whole architecture say is kept in one tag {@code calm.moment.<plateau>}
 * for each, on the first node of the architecture of {@code baseline}, which no patch changes.
 *
 * <p><b>Not yet imported.</b> A node that two moments place under another holder or in another layer moves, and one that a
 * moment removes and a moment under it has again comes back: both are refused.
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

    /** The keys of the content of a manifest that a patch changes: all that an import writes, but the id. */
    private static final List<String> PATCHED = List.of(
        NAME,
        DESCRIPTION,
        "type",
        "tags",
        "relationships",
        "applications"
    );

    private CalmTimelineMapper() {}

    /** A moment, its architecture with its keys sorted, and where the nodes of it go. */
    private record Placed(
        Moment moment,
        CalmModel model,
        Map<String, CalmPlacement.Ends> ends,
        CalmPlacement placement
    ) {}

    /** What the moments that have a node give it together. */
    private static final class Shared {

        /** Its place in the first moment that has it. */
        private final Place first;

        private String id;
        private String kind;
        /** Whether it holds or hosts in some moment. */
        private boolean holds;

        private Shared(Place first) {
            this.first = first;
        }
    }

    /** The siblings of a node: the members of one holder, or the roots of one layer. */
    private record Siblings(String holder, boolean isTechnology) {}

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
     * @param file        the name of the file of the timeline, for the sentences
     * @param workspaceId the id of the workspace, which every element keeps
     * @return the manifests
     * @throws ArchiCodeException with one sentence, when a node moves or comes back
     */
    static CalmImportMapper.Mapped map(ObjectNode timeline, List<Moment> moments, String file, String workspaceId) {
        val placed = place(moments);
        val nodes = name(placed);
        refuseMovesAndReturns(placed, file);
        val plateaus = plateaus(moments);

        // in the order of first appearance: which node keeps a relationship that names none
        val order = List.copyOf(nodes.keySet());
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

        val records = new LinkedHashMap<String, String>();
        val imported = JSON.objectNode();
        val ofMoments = JSON.objectNode();
        for (var i = 0; i < placed.size(); i++) {
            val moment = placed.get(i).moment();
            val plateau = plateaus.get(moment.position());
            val own = CalmImportMapper.imported(placed.get(i).model(), drafted.get(i));
            if (!own.isEmpty()) {
                ofMoments.set(plateau, own);
            }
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
            }
            records.put(CalmTags.moment(plateau), CalmTags.value(kept));
        }
        if (!ofMoments.isEmpty()) {
            imported.set("moments", ofMoments);
        }

        val keeper = placed.get(0).model().nodes().keySet().iterator().next();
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
            CalmImportMapper.mark(drafts.values(), workspaceId, imported);
            drafts
                .values()
                .forEach(draft ->
                    draft.relationships.forEach(link ->
                        links.add(
                            List.of(
                                link.path("tags").path(CalmTags.UNIQUE_ID).asText(),
                                link.path("destination").asText()
                            )
                        )
                    )
                );

            val own = new LinkedHashMap<String, Element>();
            for (val place : placed.get(i).placement().holdersFirst()) {
                own.put(
                    place.uniqueId,
                    new Element(
                        place.holder == null ? null : place.holder.uniqueId,
                        place.isTechnology(),
                        place.reference,
                        CalmImportMapper.manifest(drafts.get(place.uniqueId), nodes.get(place.uniqueId).holds)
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
                    if (!before.containsKey(uniqueId)) {
                        manifests.add(added(element.planned(), plateau));
                    }
                });
                manifests.add(plateau(moment, plateau, plateaus.get(moment.parent()), patches(before, own)));
            }
        }

        return new CalmImportMapper.Mapped(
            manifests,
            CalmImportMapper.workspace(),
            nodes.size(),
            links.size(),
            report(timeline, placed, drafted, nodes, plateaus)
        );
    }

    /**
     * The warning lines of a timeline: what an architecture alone would tell, counted over all moments, then what only a
     * timeline has to tell.
     */
    private static List<String> report(
        ObjectNode timeline,
        List<Placed> placed,
        List<CalmImportMapper.Drafted> drafted,
        Map<String, Shared> nodes,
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

        nodes.forEach((uniqueId, shared) -> CalmImportMapper.tellTheId(lines, "node", uniqueId, shared.id));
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

    /** Places the nodes of each moment, each node held as it was in the moments before it when that can be. */
    private static List<Placed> place(List<Moment> moments) {
        // by the position of a moment, who held each node in it and before it
        val holders = new HashMap<Integer, Map<String, String>>();
        return moments
            .stream()
            .map(moment -> {
                val architecture = moment.architecture();
                val nodes = new LinkedHashMap<String, ObjectNode>();
                architecture.nodes().forEach((uniqueId, node) -> nodes.put(uniqueId, CalmTags.sorted(node)));
                val relationships = new TreeMap<String, ObjectNode>();
                architecture
                    .relationships()
                    .forEach((uniqueId, relationship) -> relationships.put(uniqueId, CalmTags.sorted(relationship)));
                val model = new CalmModel(CalmTags.sorted(architecture.document()), nodes, relationships);

                val ends = CalmPlacement.ends(relationships);
                val before = holders.getOrDefault(moment.parent(), Map.of());
                val placement = CalmPlacement.ofMoment(nodes, ends, before);
                val held = new HashMap<>(before);
                placement
                    .places()
                    .values()
                    .stream()
                    .filter(place -> place.holder != null)
                    .forEach(place -> held.put(place.uniqueId, place.holder.uniqueId));
                holders.put(moment.position(), held);
                return new Placed(moment, model, ends, placement);
            })
            .toList();
    }

    /**
     * Gives the nodes of every moment their ids, references and kinds.
     *
     * @return the nodes of all moments by {@code unique-id}, in the order of first appearance
     */
    private static Map<String, Shared> name(List<Placed> placed) {
        val nodes = new LinkedHashMap<String, Shared>();
        placed.forEach(moment ->
            moment
                .placement()
                .places()
                .forEach((uniqueId, place) -> {
                    val shared = nodes.computeIfAbsent(uniqueId, absent -> new Shared(place));
                    // a root is a person only when it is one wherever it is
                    val kind = CalmPlacement.kind(place);
                    if (shared.kind == null || "system".equals(kind)) {
                        shared.kind = kind;
                    }
                    shared.holds |= !place.members.isEmpty() || !place.applications.isEmpty();
                })
        );

        val siblings = new LinkedHashMap<Siblings, List<Shared>>();
        nodes.values().forEach(shared -> {
            val holder = shared.first.holder;
            siblings
                .computeIfAbsent(
                    new Siblings(holder == null ? null : holder.uniqueId, shared.first.isTechnology()),
                    absent -> new ArrayList<>()
                )
                .add(shared);
        });
        siblings.values().forEach(group -> {
            val bases = group
                .stream()
                .map(shared -> CalmPlacement.base(shared.first))
                .toList();
            val ids = ImportIds.assign(bases, Collections.nCopies(bases.size(), false)).ids();
            for (var i = 0; i < group.size(); i++) {
                group.get(i).id = ids.get(i);
            }
        });

        placed.forEach(moment ->
            moment.placement().name(
                places ->
                    places
                        .stream()
                        .map(place -> nodes.get(place.uniqueId).id)
                        .toList(),
                place -> nodes.get(place.uniqueId).kind
            )
        );
        return nodes;
    }

    /**
     * Refuses the first node, from the root moment down and holders before their members, that comes back or that is not
     * where an earlier moment put it.
     */
    private static void refuseMovesAndReturns(List<Placed> placed, String file) {
        val where = new HashMap<String, Siblings>();
        // by the position of a moment, the nodes that it or a moment before it in its chain has, and those removed there
        val had = new HashMap<Integer, Set<String>>();
        val removed = new HashMap<Integer, Set<String>>();
        placed.forEach(moment -> {
            val id = moment.moment().value().path(UNIQUE_ID).textValue();
            val hadBefore = had.getOrDefault(moment.moment().parent(), Set.of());
            val removedBefore = removed.getOrDefault(moment.moment().parent(), Set.of());
            for (val place : moment.placement().holdersFirst()) {
                if (removedBefore.contains(place.uniqueId)) {
                    throw new ArchiCodeException(
                        "%s: the node `%s` comes back in the moment `%s`, after a moment removed it: " +
                            "a timeline in which a node comes back is not imported yet",
                        file,
                        place.uniqueId,
                        id
                    );
                }
                val here = new Siblings(place.holder == null ? null : place.holder.uniqueId, place.isTechnology());
                val before = where.putIfAbsent(place.uniqueId, here);
                if (before != null && !before.equals(here)) {
                    throw new ArchiCodeException(
                        "%s: the node `%s` moves in the moment `%s`, to another holder or layer than in another moment: " +
                            "a timeline in which a node moves is not imported yet",
                        file,
                        place.uniqueId,
                        id
                    );
                }
            }

            val nodes = moment.model().nodes().keySet();
            val gone = new HashSet<>(removedBefore);
            hadBefore
                .stream()
                .filter(node -> !nodes.contains(node))
                .forEach(gone::add);
            val all = new HashSet<>(hadBefore);
            all.addAll(nodes);
            removed.put(moment.moment().position(), gone);
            had.put(moment.moment().position(), all);
        });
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
     * What changes the elements of a plateau into those of the next, but for those it adds: each element that is gone and
     * whose holder is not, then each field that differs.
     */
    private static ArrayNode patches(Map<String, Element> before, Map<String, Element> after) {
        val patches = JSON.arrayNode();
        before.forEach((uniqueId, element) -> {
            // one whose holder goes, goes with it
            if (!after.containsKey(uniqueId) && (element.holder() == null || after.containsKey(element.holder()))) {
                patch(patches, "REMOVE", element);
            }
        });
        after.forEach((uniqueId, element) -> {
            val was = before.get(uniqueId);
            if (was == null) {
                return;
            }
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
