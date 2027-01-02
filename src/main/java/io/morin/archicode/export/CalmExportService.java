package io.morin.archicode.export;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.Utilities;
import io.morin.archicode.Warnings;
import io.morin.archicode.resource.plateau.Plateau;
import io.morin.archicode.workspace.DanglingReferences;
import io.morin.archicode.workspace.ElementIndex;
import io.morin.archicode.workspace.Removal;
import io.morin.archicode.workspace.Workspace;
import io.morin.archicode.workspace.WorkspaceFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;

/**
 * {@code archicode export calm}: loads the workspace as the other commands do, one plateau after the other when it has
 * some, builds the whole text of every CALM document, then writes them, so that a plateau that is refused leaves no
 * file of any. It writes over the files of an earlier export and over no other: for an imported workspace, over those
 * that an export of this same workspace recorded ({@link CalmExportRecord}). A workspace with plateaus gets an
 * architecture for each and, written after them, their timeline: for a workspace imported from a timeline, with what its
 * tags keep of each moment, and a moment whose plateau is gone is told. Once the element that keeps the moments is gone,
 * that is told, and the timeline is that of a workspace that no import wrote. In an imported workspace, each architecture
 * takes what was kept for the whole architecture of its plateau or of one under it ({@link CalmMoments}). No file is
 * deleted.
 */
@ApplicationScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CalmExportService {

    WorkspaceFactory workspaceFactory;

    CalmMapper calmMapper;

    WrittenKeys writtenKeys;

    Warnings warnings;

    /** As {@link #export(Path, Path, Consumer)}, with no file refused. */
    public void export(@NonNull Path workspacePath, Path output) {
        export(workspacePath, output, file -> {});
    }

    /**
     * @param workspacePath the workspace file, absolute
     * @param output        the folder to write in, relative to the folder of the workspace file or absolute, or null for the
     *                      folder of the views followed by {@code -calm}
     * @param beforeWriting given every file about to be written, all of them before the folder is made: what it throws
     *                      stops the export with nothing on disk
     * @return the folder written
     */
    @SneakyThrows
    public Path export(@NonNull Path workspacePath, Path output, @NonNull Consumer<Path> beforeWriting) {
        // the manifests as parsed, which no load has merged: what they declare is compared with what is written
        val parsed = workspaceFactory.facts(workspacePath).parsed();
        val tree = parsed.plateaus();
        // every plateau is named to the load, so `settings.current` chooses none; a workspace without any has none to name
        val plateaus = tree.isLayered() ? tree.ids() : Collections.singletonList((String) null);
        val texts = new LinkedHashMap<String, String>();
        var views = "";
        val findings = new CalmMapper.Findings();
        // one view or story is in every plateau, so they are counted by their ids
        val viewIds = new HashSet<String>();
        val storyIds = new HashSet<String>();
        val removed = new HashSet<Removal.Ref>();
        // a workspace with `calm.` tags is an imported one, and its tags hold the id the import drew
        var isImported = false;
        val workspaceIds = new HashSet<String>();
        // imported from a timeline: the tags of moments to read
        Set<String> momentTags = Set.of();
        // every plateau is loaded before any is overlaid: once `baseline` has lost what is kept for them, a later one alone
        // may still say that it was there
        val architectures = new ArrayList<ObjectNode>();
        val loads = new ArrayList<CalmOverlay.Kept>();
        for (val plateau : plateaus) {
            // the folder of --output is not handed to the load: a manifest below it must not be left out of the documents
            val workspace = workspaceFactory.create(workspacePath, null, plateau);
            requireWritable(workspace);
            workspace.getViews().forEach(view -> viewIds.add(view.getId()));
            workspace.getStories().forEach(story -> storyIds.add(story.getId()));
            workspace.getRemovals().forEach(removal -> removed.addAll(removal.removed()));
            // a plateau reads the views folder as views-<plateau>: the path of the settings is what is before that
            val path = workspace.getSettings().getViews().getPath();
            views = plateau == null ? path : path.substring(0, path.length() - plateau.length() - 1);
            // `baseline` is loaded first
            if (loads.isEmpty()) {
                momentTags = CalmMoments.tags(workspace, tree);
            }
            val kept = new CalmOverlay.Kept(momentTags);
            architectures.add(calmMapper.toTree(workspace, findings, kept));
            loads.add(kept);
        }
        // imported with plateaus, or from a timeline: what is kept for them, or has been lost
        CalmMoments moments = null;
        if (loads.stream().anyMatch(kept -> !kept.isEmpty())) {
            val read = CalmMoments.read(loads, tree);
            // with no plateau, only a timeline has something to say of its moments: what was kept, or that it is gone
            if (tree.isLayered() || !momentTags.isEmpty() || read.isGone()) {
                moments = read;
            }
        }
        for (var i = 0; i < plateaus.size(); i++) {
            val plateau = plateaus.get(i);
            val kept = loads.get(i);
            var architecture = architectures.get(i);
            // with no plateau, the one load is that of `baseline`
            val moment = moments == null ? null : moments.moment(plateau == null ? Plateau.BASELINE : plateau);
            // only a workspace with `calm.` tags is overlaid: any other is written as the model gives it. A plateau for which
            // a record is kept is, even with no element that has such a tag
            if (moment != null || !kept.isEmpty()) {
                architecture = CalmOverlay.apply(architecture, kept, moment, findings.notPutBack());
                isImported = true;
                workspaceIds.addAll(kept.workspaces());
            }
            texts.put(CalmMapper.architectureFile(plateau), calmMapper.toText(architecture));
        }
        // last, so that it is written after every architecture it names
        if (tree.isLayered()) {
            val timeline =
                moments != null && moments.isOfATimeline()
                    ? moments.timeline(tree.nodes(), calmMapper, findings)
                    : calmMapper.toTimeline(tree.nodes(), findings);
            texts.put(CalmMapper.TIMELINE_FILE, calmMapper.toText(timeline));
        } else if (moments != null) {
            moments.tellNoTimeline(findings.notPutBack());
        }
        if (moments != null) {
            moments.tellGone(findings.notPutBack());
            // the loads told these horizons, which say what the imported timeline said
            moments.horizonsAsImported().forEach(warnings::withdraw);
        }
        findings.leftOut().put("views", viewIds.size());
        findings.leftOut().put("stories", storyIds.size());
        findings.leftOut().putAll(writtenKeys.count(workspacePath));
        calmMapper.findLost(writtenKeys.declarations(workspacePath), parsed, removed, findings);

        // `-calm` is added to the path as written: it names the folder as the plateaus name theirs, so it is no manifest. A
        // path that names the folder of the workspace itself (`.`, `./`, empty) is taken as `.`: `.-calm` is hidden
        val base = Path.of(views).normalize().toString().isEmpty() ? "." : views;
        val folder = workspacePath
            .getParent()
            .resolve(output == null ? Path.of(base + "-calm") : output)
            .normalize();
        val targets = new ArrayList<>(texts.keySet().stream().map(folder::resolve).toList());
        if (isImported) {
            targets.add(folder.resolve(CalmExportRecord.FILE));
        }
        targets.forEach(beforeWriting);
        // read once `beforeWriting` has let the folder through
        val record = isImported ? CalmExportRecord.read(folder, workspaceIds) : null;
        requireReplaceable(
            workspacePath.getParent().normalize(),
            targets,
            record == null ? calmMapper::isExported : record::allows
        );
        Files.createDirectories(folder);
        for (val text : texts.entrySet()) {
            write(folder.resolve(text.getKey()), text.getValue().getBytes(StandardCharsets.UTF_8));
        }
        // after the documents: one that is written and not recorded is refused the next time, and nothing is lost
        if (record != null) {
            val recorded = calmMapper.toText(record.with(texts));
            write(folder.resolve(CalmExportRecord.FILE), recorded.getBytes(StandardCharsets.UTF_8));
        }
        warnings.warnAll(findings.sentences());
        // printed to System.out: application.properties sets quarkus.log.level=ERROR
        System.out.println("wrote " + folder);
        return folder;
    }

    /** Writes a file whole or leaves the earlier one, through a link too: the link stays and its file is replaced. */
    private static void write(Path file, byte[] bytes) throws IOException {
        if (Files.exists(file)) {
            Utilities.replace(file.toRealPath(), bytes);
        } else if (Files.isSymbolicLink(file)) {
            Files.write(file, bytes); // a link towards nothing has no real path, and no earlier file to lose
        } else {
            Utilities.replace(file, bytes);
        }
    }

    /**
     * Refuses to write over a file that is not of an earlier export, whether it is there or at the end of a link: a
     * manifest, the workspace file. A link towards a file of an export, or towards nothing, is written through.
     *
     * @param isExported whether what a file holds under its name is of an earlier export: by what it looks like, or for an
     *                   imported workspace by its {@link CalmExportRecord}
     */
    private static void requireReplaceable(
        Path workspaceFolder,
        List<Path> files,
        BiPredicate<String, byte[]> isExported
    ) {
        val refusals = files
            .stream()
            .filter(file -> Files.exists(file) && !isOfAnExport(file, isExported))
            .map(file -> file.startsWith(workspaceFolder) ? workspaceFolder.relativize(file) : file)
            .map(
                file ->
                    "`" +
                    file.toString().replace(File.separatorChar, '/') +
                    "` is not a file of an earlier export, and would be written over: move it, or write in another folder"
            )
            .toList();
        if (!refusals.isEmpty()) {
            throw new ArchiCodeException("%s", String.join("\n", refusals));
        }
    }

    private static boolean isOfAnExport(Path file, BiPredicate<String, byte[]> isExported) {
        try {
            return (
                Files.isRegularFile(file) && isExported.test(file.getFileName().toString(), Files.readAllBytes(file))
            );
        } catch (IOException e) {
            // what cannot be read cannot be told from what would be lost
            return false;
        }
    }

    /**
     * Refuses a workspace that cannot be written whole: an element with an empty id, a link towards nothing. The load of a
     * workspace with plateaus stops at the second on its own; without any, it reads none of the three sorts of references.
     */
    private static void requireWritable(Workspace workspace) {
        requireIds("application", workspace.appIndex);
        requireIds("technology", workspace.techIndex);
        val problems = DanglingReferences.find(
            workspace.appIndex,
            workspace.techIndex,
            workspace.appIndex.sourceByReference,
            workspace.techIndex.sourceByReference
        );
        if (!problems.isEmpty()) {
            throw new ArchiCodeException("%s", String.join("\n", DanglingReferences.sentences(problems, null)));
        }
    }

    /** One element with an empty id is told, the first by reference: it has nothing to be named by but its file. */
    private static void requireIds(String layer, ElementIndex index) {
        new TreeMap<>(index.elementByReferenceIndex)
            .entrySet()
            .stream()
            .filter(entry -> entry.getValue().getId().isEmpty())
            .findFirst()
            .ifPresent(entry -> {
                // a workspace with plateaus and `.archicode.yaml` keep no file for an element
                val file = index.sourceByReference.get(entry.getKey());
                throw new ArchiCodeException(
                    "an element of the %s layer has an empty `id`%s: write one",
                    layer,
                    file == null ? "" : ", in `" + file + "`"
                );
            });
    }
}
