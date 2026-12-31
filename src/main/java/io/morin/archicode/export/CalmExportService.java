package io.morin.archicode.export;

import io.morin.archicode.ArchiCodeException;
import io.morin.archicode.Warnings;
import io.morin.archicode.workspace.DanglingReferences;
import io.morin.archicode.workspace.ElementIndex;
import io.morin.archicode.workspace.Removal;
import io.morin.archicode.workspace.Workspace;
import io.morin.archicode.workspace.WorkspaceFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.TreeMap;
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
 * file of any. A workspace with plateaus gets an architecture for each and, written after them, their timeline. No file
 * is deleted.
 */
@ApplicationScoped
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CalmExportService {

    private static final String TIMELINE_FILE = "timeline.json";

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
            texts.put(CalmMapper.architectureFile(plateau), calmMapper.toText(calmMapper.toTree(workspace, findings)));
        }
        // last, so that it is written after every architecture it names
        if (tree.isLayered()) {
            texts.put(TIMELINE_FILE, calmMapper.toText(calmMapper.toTimeline(tree.nodes(), findings)));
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
        texts.keySet().forEach(name -> beforeWriting.accept(folder.resolve(name)));
        Files.createDirectories(folder);
        for (val text : texts.entrySet()) {
            Files.writeString(folder.resolve(text.getKey()), text.getValue(), StandardCharsets.UTF_8);
        }
        warnings.warnAll(findings.sentences());
        // printed to System.out: application.properties sets quarkus.log.level=ERROR
        System.out.println("wrote " + folder);
        return folder;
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
