package io.morin.archicode.doc;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.morin.archicode.TestFolders;
import io.morin.archicode.cli.CliHarness;
import io.morin.archicode.cli.ErrorOutput;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * V-A of wave 023 (run 0164, T8): no mistake of the author in one key of a manifest ends in a stack trace.
 *
 * <p>Each workspace the repository ships is copied to a scratch folder; then, one manifest at a time, one key is removed, a
 * list or a map is emptied, or a key is set to {@code null} (in the header and in the content, down to {@link #DEPTH}
 * levels), the mutated manifest is written, and the workspace is read by {@code query graph} and {@code views generate}
 * (and by {@code views generate -i} for a view, {@code stories generate} for a story). The verdict of a command is a
 * success, or {@code error:} lines with exit code 1 and nothing else. A stack trace, {@code unexpected} or another exit code
 * fails, except the mistakes listed in {@code known-traces.json} (each with the issue that tracks it: a mistake whose fix is
 * for the author to decide).
 *
 * <p>The sweep is split by group of workspaces into thin {@code @QuarkusTest} subclasses, each naming the workspaces it owns
 * ({@link #owned()}); {@code MistakeSweepPartitionTest} checks that the groups together are the shipped workspaces.
 *
 * <p>The commands run in this process, as the other tests of the command line do; the figures printed at the end say what
 * was swept.
 */
abstract class MistakeSweep {

    /** How many levels of keys under the header and the content are mutated (1: the keys of the header and the content). */
    private static final int DEPTH = 3;

    private static final int PER_KIND = 1;

    private static final Path KNOWN = Path.of("src/test/resources/known-traces.json");

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @TempDir
    Path scratch;

    record Verdict(int exit, String err) {
        /** Whether this is a success or an author error told as lines, which is all a command may say. */
        boolean clean() {
            if (exit != 0 && exit != 1) {
                return false;
            }
            for (val line : err.lines().toList()) {
                val told =
                    line.startsWith("warning: ") ||
                    (exit == 1 && line.startsWith("error: ") && !line.startsWith("error: unexpected "));
                if (!told) {
                    return false;
                }
            }
            return exit == 0 || err.contains("error: ");
        }
    }

    private Verdict run(Path workspace, String... args) {
        val all = new ArrayList<String>(List.of("--workspace", workspace.toString()));
        all.addAll(List.of(args));
        val result = CliHarness.run(factory, errorOutput, all.toArray(String[]::new));
        return new Verdict(result.exit(), result.err());
    }

    /** One mutation: where it is, and the document after it. */
    record Mutation(String path, String kind, JsonNode document) {}

    static List<Mutation> mutationsOf(JsonNode original) {
        val out = new ArrayList<Mutation>();
        for (val part : List.of("header", "content")) {
            if (original.path(part).isContainerNode()) {
                visit(original, original.path(part), part, 1, out);
            }
        }
        return out;
    }

    private static void visit(JsonNode root, JsonNode node, String path, int level, List<Mutation> out) {
        if (node.isObject()) {
            val names = new ArrayList<String>();
            node.fieldNames().forEachRemaining(names::add);
            for (val name : names) {
                out.add(new Mutation(path + "." + name, "removed", edit(root, path + "." + name, Edit.REMOVE)));
                out.add(new Mutation(path + "." + name, "null", edit(root, path + "." + name, Edit.NULL)));
                if (node.get(name).isContainerNode() && !node.get(name).isEmpty()) {
                    out.add(new Mutation(path + "." + name, "emptied", edit(root, path + "." + name, Edit.EMPTY)));
                }
                if (level < DEPTH && node.get(name).isContainerNode()) {
                    visit(root, node.get(name), path + "." + name, level + 1, out);
                }
            }
        } else if (node.isArray()) {
            // the first item stands for the others: the sweep is of kinds of mistakes, not of every item
            if (!node.isEmpty() && level < DEPTH && node.get(0).isContainerNode()) {
                visit(root, node.get(0), path + "[0]", level + 1, out);
            }
            if (!node.isEmpty() && node.get(0).isValueNode()) {
                out.add(new Mutation(path + "[0]", "null", edit(root, path + "[0]", Edit.NULL)));
            }
        }
    }

    private enum Edit {
        REMOVE,
        NULL,
        EMPTY
    }

    /** The longest key of the object that starts the rest of the path (a key may hold a dot, as {@code structurizr.id}). */
    private static String keyAt(JsonNode object, String rest) {
        String best = null;
        val names = new ArrayList<String>();
        object.fieldNames().forEachRemaining(names::add);
        for (val name : names) {
            val end = name.length();
            if (!rest.startsWith(name)) {
                continue;
            }
            val boundary = rest.length() == end || rest.charAt(end) == '.' || rest.charAt(end) == '[';
            if (boundary && (best == null || end > best.length())) {
                best = name;
            }
        }
        return best;
    }

    /** A copy of the document with the node at the path edited. */
    private static JsonNode edit(JsonNode root, String path, Edit edit) {
        val copy = root.deepCopy();
        JsonNode parent = copy;
        var rest = path;
        while (true) {
            val step = keyAt(parent, rest);
            rest = rest.substring(step.length());
            var index = -1;
            if (rest.startsWith("[")) {
                index = Integer.parseInt(rest.substring(1, rest.indexOf(']')));
                rest = rest.substring(rest.indexOf(']') + 1);
            }
            if (rest.isEmpty()) {
                if (index >= 0) {
                    ((ArrayNode) parent.get(step)).set(index, NullNode.getInstance());
                    return copy;
                }
                val object = (ObjectNode) parent;
                switch (edit) {
                    case REMOVE -> object.remove(step);
                    case NULL -> object.set(step, NullNode.getInstance());
                    case EMPTY -> object.set(
                        step,
                        object.get(step).isArray() ? object.arrayNode() : object.objectNode()
                    );
                }
                return copy;
            }
            parent = parent.get(step);
            if (index >= 0) {
                parent = parent.get(index);
            }
            rest = rest.substring(1);
        }
    }

    /**
     * The manifests of a workspace that are swept: all of them with {@code -Darchicode.sweep.all=true} (8,611 mutated
     * workspaces, about eight minutes, swept once by the run that wrote this test and by anyone who changes a loader), else
     * the {@link #PER_KIND} richest of each kind (the most keys), which is every shape of manifest the repository ships.
     */
    private static List<ManifestCorpus.Entry> chosen(List<ManifestCorpus.Entry> all) {
        if (Boolean.getBoolean("archicode.sweep.all")) {
            return all;
        }
        val byKind = new java.util.TreeMap<String, List<ManifestCorpus.Entry>>();
        for (val entry : all) {
            byKind
                .computeIfAbsent(entry.document().path("header").path("kind").asText(), k -> new ArrayList<>())
                .add(entry);
        }
        val out = new ArrayList<ManifestCorpus.Entry>();
        for (val entries : byKind.values()) {
            entries.sort(
                java.util.Comparator.comparingInt(
                    (ManifestCorpus.Entry e) -> -e.document().toString().length()
                ).thenComparing(ManifestCorpus.Entry::file)
            );
            out.addAll(entries.subList(0, Math.min(PER_KIND, entries.size())));
        }
        return out;
    }

    @SneakyThrows
    private static Set<String> known() {
        val out = new TreeSet<String>();
        for (val entry : new ObjectMapper().readTree(KNOWN.toFile()).path("traces")) {
            out.add(entry.path("case").asText());
        }
        return out;
    }

    private static final String DOC = "src/doc/examples/";

    private static final String RES = "src/test/resources/";

    /** The workspace of the kernel's cases alone: it takes as long as all the other groups' halves (about 25 s). */
    static final List<String> MODEL = List.of(RES + "viewpoint-kernel/workspace/.archicode.yaml");

    /** The Brightcart and the plateau fixtures (about 15 s). */
    static final List<String> BRIGHTCART = List.of(
        RES + "brightcart/layered/.archicode.yaml",
        RES + "plateau-comparison/.archicode.yaml",
        RES + "plateau-comparison/replaces/.archicode.yaml",
        RES + "plateau-state-hints/.archicode.yaml",
        RES + "plateau-state-tags/.archicode.yaml",
        RES + "replaces-large-pair/.archicode.yaml"
    );

    /** The examples of the manual and the small fixtures (about 18 s). */
    static final List<String> EXAMPLES = List.of(
        DOC + "domain_application/.archicode.yaml",
        DOC + "domain_manifest_folders/.archicode.yaml",
        DOC + "domain_plateaus/.archicode.yaml",
        DOC + "domain_technology/.archicode.yaml",
        DOC + "domain_technology_map/.archicode.yaml",
        DOC + "domain_viewpoint_views/.archicode.yaml",
        DOC + "domain_workspace/.archicode.yaml",
        DOC + "facet_example_step_1/.archicode.yaml",
        DOC + "facet_example_step_2/.archicode.yaml",
        DOC + "facet_example_step_3/.archicode.yaml",
        DOC + "facet_example_step_4/.archicode.yaml",
        RES + "application-typed/twin/.archicode.yaml",
        RES + "calm/expected/.archicode.yaml",
        RES + "hyphen-ids/.archicode.yaml",
        RES + "likec4-expected/.archicode.yaml",
        RES + "split-relationships/.archicode.yaml",
        RES + "structurizr/expected/.archicode.yaml",
        RES + "technology-typed/twin/.archicode.yaml"
    );

    /** The shipped workspaces (as {@code ShippedFilesTest.workspaces()} lists them) that this class sweeps. */
    abstract List<String> owned();

    @Test
    @SneakyThrows
    void shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine() {
        // the test profile logs every rendered item at DEBUG, which is most of the time of 8,000 reads
        val logger = java.util.logging.Logger.getLogger("io.morin.archicode");
        val level = logger.getLevel();
        logger.setLevel(java.util.logging.Level.OFF);
        try {
            sweep();
        } finally {
            logger.setLevel(level);
        }
    }

    @SneakyThrows
    private void sweep() {
        val started = System.nanoTime();
        val owned = owned();
        val known = new TreeSet<String>();
        for (val label : known()) {
            if (owned.stream().anyMatch(w -> label.startsWith(w + " "))) {
                known.add(label);
            }
        }
        val stillFailing = new TreeSet<String>();
        val failures = new LinkedHashMap<String, String>();
        var swept = 0;
        var ran = 0;
        val only = System.getProperty("archicode.sweep.only", "");
        for (val shipped : owned) {
            if (!shipped.contains(only)) {
                continue; // a developer's way to sweep one workspace; the build sweeps them all
            }
            val source = Path.of(shipped).getParent();
            val copy = scratch.resolve(String.valueOf(swept));
            Files.createDirectories(copy);
            TestFolders.copyTree(source, copy);
            val workspace = copy.resolve(".archicode.yaml");
            for (val entry : chosen(ManifestCorpus.manifestsUnder(source, shipped))) {
                val file = copy.resolve(entry.file());
                val name = file.getFileName().toString();
                if (!(name.endsWith(".yaml") || name.endsWith(".yml") || name.endsWith(".json"))) {
                    continue; // only the formats the page writes back as they are read
                }
                val mapper = ManifestCorpus.mapperOf(file);
                val original = Files.readString(file);
                val kind = entry.document().path("header").path("kind").asText();
                val id = entry.document().path("content").path("id").asText("");
                try {
                    for (val mutation : mutationsOf(entry.document())) {
                        Files.writeString(file, mapper.writeValueAsString(mutation.document()));
                        val label = shipped + " " + entry.file() + " " + mutation.path() + " " + mutation.kind();
                        val verdicts = new ArrayList<Verdict>();
                        verdicts.add(run(workspace, "query", "graph"));
                        verdicts.add(run(workspace, "views", "generate"));
                        if (kind.endsWith("/view") && !id.isBlank()) {
                            verdicts.add(run(workspace, "views", "generate", "-i", id));
                        }
                        if (kind.endsWith("/story")) {
                            verdicts.add(run(workspace, "stories", "generate"));
                        }
                        ran++;
                        if (ran % 200 == 0) {
                            System.err.println(
                                getClass().getSimpleName() + ": " + ran + " at " + shipped + " " + entry.file()
                            );
                        }
                        for (val verdict : verdicts) {
                            if (!verdict.clean()) {
                                if (known.contains(label)) {
                                    stillFailing.add(label);
                                } else {
                                    failures.putIfAbsent(label, firstLines(verdict));
                                }
                            }
                        }
                    }
                } finally {
                    Files.writeString(file, original);
                }
            }
            swept++;
        }
        System.out.println(
            getClass().getSimpleName() +
                ": " +
                swept +
                " workspaces, " +
                ran +
                " mutated workspaces read in " +
                (System.nanoTime() - started) / 1_000_000_000 +
                " s"
        );
        val unused = new TreeSet<>(known);
        unused.removeAll(stillFailing);
        assertTrue(failures.isEmpty(), "a mistake ends in a stack trace or a bad exit code:\n" + describe(failures));
        assertTrue(unused.isEmpty(), "known-traces.json lists a case that no longer fails (delete it): " + unused);
    }

    private static String firstLines(Verdict verdict) {
        return (
            "exit " +
            verdict.exit() +
            ": " +
            verdict
                .err()
                .lines()
                .limit(3)
                .reduce((a, b) -> a + " | " + b)
                .orElse("")
        );
    }

    private static String describe(Map<String, String> failures) {
        val out = new StringBuilder();
        failures.forEach((k, v) -> out.append(k).append(" -> ").append(v).append('\n'));
        return out.toString();
    }
}
