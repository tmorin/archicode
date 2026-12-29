package io.morin.archicode.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * A manifest of {@code kind: plateau} and a manifest with a {@code plateau} in its header are the layered plateaus of wave 014
 * (run 0077): the place-holder refusal that wave 013 put in their place (#30) is gone, and the command line reads them. The
 * cases of the tree itself are in {@code PlateauModelTest}; this class holds what is the command line's alone: the kinds read
 * in any case, the sentences of the other unknown keys and kinds, which now know the plateau, and the order of the checks. The
 * editor says the same sentences ({@code shipped-files-layered-plateau.test.js} runs the same cases).
 */
@QuarkusTest
class LayeredPlateauTest {

    private static final String KINDS =
        "archicode.morin.io/component, archicode.morin.io/container, archicode.morin.io/environment, " +
        "archicode.morin.io/node, archicode.morin.io/person, archicode.morin.io/plateau, " +
        "archicode.morin.io/solution, archicode.morin.io/story, archicode.morin.io/system, " +
        "archicode.morin.io/view";

    @Inject
    CommandLine.IFactory factory;

    @Inject
    ErrorOutput errorOutput;

    @TempDir
    Path dir;

    @SneakyThrows
    private CliHarness.Result run(String kind, String headerKey, String... command) {
        Files.createDirectories(dir.resolve("manifests"));
        Files.writeString(
            dir.resolve("manifests/shop.yaml"),
            """
            header:
              kind: "%s"
            %s  version: "1"
            content:
              id: "shop"
              name: "Shop"
            """.formatted(kind, headerKey)
        );
        Files.writeString(dir.resolve(".archicode.yaml"), "settings: {}\n");
        val args = new ArrayList<>(List.of("-w", dir.resolve(".archicode.yaml").toString()));
        args.addAll(List.of(command));
        return CliHarness.run(factory, errorOutput, args.toArray(String[]::new));
    }

    @SneakyThrows
    private CliHarness.Result runManifest(String manifest) {
        Files.createDirectories(dir.resolve("manifests"));
        Files.writeString(dir.resolve("manifests/shop.yaml"), manifest);
        Files.writeString(dir.resolve(".archicode.yaml"), "settings: {}\n");
        return CliHarness.run(factory, errorOutput, "-w", dir.resolve(".archicode.yaml").toString(), "query", "graph");
    }

    private static void assertOneLine(CliHarness.Result result, String expected) {
        assertEquals(1, result.exit(), result.err());
        assertEquals(List.of(expected), result.err().lines().toList(), result.err());
        assertFalse(result.err().contains("\tat "), "no stack trace: " + result.err());
        assertFalse(result.err().contains("Exception"), "no class name: " + result.err());
        assertEquals("", result.out());
    }

    @Test
    @SneakyThrows
    void shouldDrawPlateausThatHoldATagWithNoValue() {
        // on an element and on relationships, one inherited from the baseline and one that the patched plateau adds; the
        // view kernel, which is not given such a tag, reads the two links of `a` as the same
        Files.createDirectories(dir.resolve("manifests"));
        Files.writeString(
            dir.resolve(".archicode.yaml"),
            """
            application:
              elements:
                - kind: system
                  id: a
                  tags: { critical: , rendering-shape: }
                  relationships: [{ destination: b, tags: { critical: } }, { destination: b }]
                - { kind: system, id: b }
            """
        );
        Files.writeString(
            dir.resolve("manifests/next.yaml"),
            """
            header: { kind: "archicode.morin.io/plateau", version: "1" }
            content: { id: next, patches: [{ operator: SET, target: b, field: name, value: B }] }
            """
        );
        Files.writeString(
            dir.resolve("manifests/late.yaml"),
            """
            header: { kind: "archicode.morin.io/system", version: "1", plateau: next }
            content: { id: late, relationships: [{ destination: b, tags: { critical: } }] }
            """
        );
        Files.writeString(
            dir.resolve("manifests/view.yaml"),
            """
            header: { kind: "archicode.morin.io/view", version: "1" }
            content: { id: around_b, viewpoint: overview, layer: application, properties: { element: b } }
            """
        );

        for (val plateau : List.of("baseline", "next")) {
            val result = CliHarness.run(
                factory,
                errorOutput,
                "-w",
                dir.resolve(".archicode.yaml").toString(),
                "views",
                "generate",
                "--plateau",
                plateau
            );
            assertEquals(0, result.exit(), result.err());
        }
    }

    @Test
    @SneakyThrows
    void shouldSeeATagWithNoValueThatAPlateauAddsOrRemoves() {
        // `gains` and `loses` are elements, `calls` is a link: each gains or loses a tag with no value, `keeps` does neither
        Files.createDirectories(dir.resolve("manifests"));
        Files.writeString(
            dir.resolve(".archicode.yaml"),
            """
            application:
              elements:
                - { kind: system, id: keeps, tags: { critical: }, relationships: [{ destination: gains, tags: { critical: } }] }
                - { kind: system, id: gains }
                - { kind: system, id: loses, tags: { critical: } }
                - { kind: system, id: calls, relationships: [{ destination: gains }] }
            """
        );
        Files.writeString(
            dir.resolve("manifests/next.yaml"),
            """
            header: { kind: "archicode.morin.io/plateau", version: "1" }
            content:
              id: next
              patches:
                - { operator: SET, target: gains, field: tags, value: { critical: } }
                - { operator: REMOVE, target: loses, field: tags }
                - { operator: SET, target: calls, field: relationships, value: [{ destination: gains, tags: { critical: } }] }
            """
        );
        Files.writeString(
            dir.resolve("manifests/view.yaml"),
            """
            header: { kind: "archicode.morin.io/view", version: "1" }
            content: { id: around_gains, viewpoint: overview, layer: application, properties: { element: gains } }
            """
        );
        val workspace = dir.resolve(".archicode.yaml").toString();

        val diff = CliHarness.run(
            factory,
            errorOutput,
            "-w",
            workspace,
            "diff",
            "--plateau",
            "next",
            "--fail-on",
            "changed",
            "-f",
            "json"
        );

        assertEquals(ErrorOutput.CHANGES_FOUND, diff.exit(), diff.out() + diff.err());
        val changes = new ArrayList<String>();
        for (val row : new ObjectMapper().readTree(diff.out()).path("changes")) {
            changes.add(
                "%s %s %s %s".formatted(
                    row.path("change").asText(),
                    row.path("thing").asText(),
                    row.path("reference").asText(),
                    row.path("natures")
                )
            );
        }
        assertEquals(
            List.of(
                "changed element calls [\"relationships-changed\"]",
                "changed element gains [\"tags\"]",
                "changed element loses [\"tags\"]",
                "changed relationship calls [\"tags\"]"
            ),
            changes,
            diff.out()
        );
        // the views of the comparison find the declaration of each link again, the tag given as the kernel reads it
        val views = CliHarness.run(factory, errorOutput, "-w", workspace, "views", "generate", "--plateau", "next");
        assertEquals(0, views.exit(), views.err());
    }

    @Test
    void shouldReadTheKindPlateau() {
        for (val command : List.of(List.of("query", "graph"), List.of("views", "generate"))) {
            val result = run("archicode.morin.io/plateau", "", command.toArray(String[]::new));
            assertEquals(0, result.exit(), result.err());
            assertEquals("", result.err());
        }
    }

    @Test
    void shouldReadThePlateauKeyOfTheHeaderAndWarnThatOnlyTheHeaderNamesIt() {
        for (val command : List.of(List.of("query", "graph"), List.of("views", "generate"))) {
            val result = run("archicode.morin.io/system", "  plateau: \"later\"\n", command.toArray(String[]::new));
            assertEquals(0, result.exit(), result.err());
            assertEquals(
                List.of(
                    "warning: the plateau `later` exists only through the `plateau` key of the header of `manifests/shop.yaml`: it has no manifest of kind `archicode.morin.io/plateau`, so it overrides `baseline` and has no name"
                ),
                result.err().lines().toList()
            );
        }
    }

    @Test
    void shouldKeepTheMessageOfAnotherUnknownKey() {
        val result = run("archicode.morin.io/system", "  nothing: \"x\"\n", "query", "graph");
        assertOneLine(
            result,
            "error: `manifests/shop.yaml` is not valid: unknown key `nothing` (known: kind, parent, plateau, version) at `header.nothing` (line 3, column 15)"
        );
    }

    @Test
    void shouldSayAnotherUnknownKindInOneSentenceThatTheEditorSaysToo() {
        val result = run("archicode.morin.io/nothing", "", "query", "graph");
        assertEquals(1, result.exit(), result.err());
        assertEquals(
            "error: `manifests/shop.yaml` is not valid: unrecognized `header.kind` \"archicode.morin.io/nothing\" (known: " +
                KINDS +
                ") (line 2, column 9)\n",
            result.err()
        );
        assertFalse(result.err().contains("io.morin.archicode."), "no Java class name: " + result.err());
    }

    @Test
    void shouldTellTheVersionThatIsMissingOfAPlateauAsOfAnyKind() {
        // the kind is read like any other: the reader finds the end of the header, where the version would be
        assertOneLine(
            runManifest("header:\n  kind: \"archicode.morin.io/plateau\"\ncontent:\n  id: \"shop\"\n"),
            "error: `manifests/shop.yaml` is not valid: Missing header.version"
        );
        assertOneLine(
            runManifest(
                "header:\n  kind: \"archicode.morin.io/system\"\n  plateau: \"later\"\ncontent:\n  id: \"shop\"\n"
            ),
            "error: `manifests/shop.yaml` is not valid: Missing header.version"
        );
    }

    @Test
    void shouldTreatAPlateauKeyOfTheContentAsAnyUnknownKey() {
        assertOneLine(
            runManifest(
                "header:\n  kind: \"archicode.morin.io/system\"\n  version: \"1\"\ncontent:\n  id: \"shop\"\n  plateau: \"later\"\n"
            ),
            "error: `manifests/shop.yaml` is not valid: unknown key `plateau` (known: description, elements, id, name, qualifiers, relationships, replaces, tags, type) at `plateau`"
        );
    }

    @Test
    void shouldAcceptAKindInAnyCaseAndWithSpacesAroundItAsTheEditorDoes() {
        val result = runManifest(
            "header:\n  kind: \"  ARCHICODE.Morin.IO/System \"\n  version: \"1\"\ncontent:\n  id: \"shop\"\n"
        );
        assertEquals(0, result.exit(), result.err());
    }
}
