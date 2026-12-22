---
type: tdd
run: 0247
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: java tests faster

## Summary

The Java unit tests run in one JVM, one class after the other (171 report files; `MistakeSweepTest` alone takes 75 s, then `BrightcartLayeredViewsTest` 38 s, `ComparisonLoadTest` 22 s, `PlateauFoldBeforeAfterTest` 22 s). Fourteen test files build their own `new CommandLine(ArchiCode.class, factory)` with the same fifteen lines (swap `System.out`, set the error writer, install `ErrorOutput`, execute, restore) though `CliHarness` does that. At least eight files copy a folder tree with their own `Files.walk` loop. `HyphenIdViewsTest.plantumlRendersEveryViewOfTheFixtures` is skipped in CI because nothing gives it a PlantUML jar. This run moves every CLI test onto `CliHarness` with one shared copy helper, runs Surefire in two forks with the JaCoCo data of every fork in the one report, keeps the generated kernel classes out of the coverage instrumentation, splits `MistakeSweepTest` per workspace, and gives the Java CI job a PlantUML jar so the render test runs there. No program output changes: only `pom.xml`, `src/test`, `.github/workflows/ci-build.yaml` and `src/test/CLAUDE.md` are touched.

## Scope

In: `pom.xml` (Surefire, and JaCoCo only if the merge needs it), `src/test/java/**`, `src/test/resources/application.properties`, `.github/workflows/ci-build.yaml`, `src/test/CLAUDE.md` (and `.github/CLAUDE.md` if it describes the Java job's steps).
Out: `src/main/**`, the kernel, the editor, the integration tests `*IT` (they run through Failsafe in their own JVM), the coverage floors (0.90, unchanged), every output of the command line.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-8 and the phase P3 gate of the wave plan, criteria numbered 1 to 6. Criterion 3 is this run's (every CLI test through `CliHarness`, forks, the report covering every fork, the render test in CI). Criteria 5 (byte-identity exits 0, no exception file touched) and 6 (the suites) hold for it and are proved by running them. Criteria 1, 2 and 4 belong to W-6, W-7 and W-9.

No gate conflict. Measured at the start: `grep -rl "new CommandLine(" src/test/java | grep -vc CliHarness` prints 14 (the fifteen files listed, one of which is `CliHarness` itself); `grep -c forkCount pom.xml` prints 0. The migration of the fourteen files makes the first print 0, and a `forkCount` element makes the second print 1 or more.

## Technical Goals

- TG-1: no test file but `CliHarness` contains `new CommandLine(`.
- TG-2: Surefire runs the unit tests in two forks (`forkCount` set), and `target/jacoco-report` covers the tests of both forks: the three coverage figures after the change equal those before (within the noise of timing-dependent branches, none expected), and `jacoco:check` passes.
- TG-3: the generated kernel classes (`io/morin/archicode/viewpoint/kernel/ViewpointKernelModule*`) are not instrumented by `quarkus-jacoco` (they are already out of the report).
- TG-4: `MistakeSweepTest` is no longer the one 75 s test: its work is divided per shipped workspace into classes or dynamic tests that the two forks can share.
- TG-5: `plantumlRendersEveryViewOfTheFixtures` runs in the Java CI job, with a pinned PlantUML jar.
- TG-6: one shared tree-copy helper replaces the private copies of the files that are migrated.
- TG-7: the wall time of `./mvnw verify` (the one command that also writes the coverage figures, run the same way before and after, caches warm) and the Surefire time of the unit tests are lower than before; the before and after figures are written in the run document.

## Non-Goals

No change to what a test asserts; no new coverage; no parallel execution inside a JVM (JUnit's parallel mode: the tests swap `System.out`); no change of the Failsafe or native profile; no change of the floors.

## Assumptions

- ASM-1: the 14 files are the ones the `grep` lists: `PlateauModelTest`, `ManifestDiscoveryTest` (two sites), `ServeEditorCommandTest`, `StoriesNotEmptyTest`, `ArchitectureGraph`, `CleanFailuresTest`, `PlateauCliTest`, `Brightcart`, `StateTagRuleTest`, `ImpactQueryTest`, `PlateauComparisonTest`, `ReplacedElementsViewsTest`, `MistakeSweepTest` and `CommandReferenceTest`. Nine of them hold the swap-execute-restore block that `CliHarness.run` is; the other five need less or something else (`CommandReferenceTest` reads the command tree, `CleanFailuresTest` calls `handleExecutionException`, `ServeEditorCommandTest` runs on a thread, `ManifestDiscoveryTest` and `StoriesNotEmptyTest` want only an exit code).
- ASM-2: `CliHarness` is package-private in `io.morin.archicode.cli`, and nine of the files are in other packages (`manifest`, `doc`, `brightcart`, `workspace`): it becomes `public`, with a public `Result` record and public static methods. `ErrorOutput` and `ArchiCode` are already public.
- ASM-3: the tests of one class write only under their own `@TempDir` or under `target/<ClassName>` (`ArchiCodeTest` does), so two forks do not write the same file. Checked by reading the `Path.of("target...")` uses (the list above shows one writer per class); the first parallel run is the proof, and a collision found is fixed by giving the class its own folder.
- ASM-4: the JaCoCo agent (`prepare-agent`, `append=true`) and `quarkus-jacoco` (`reuse-data-file=true`) both write `target/jacoco-quarkus.exec`; JaCoCo locks the file while it appends, so two JVMs adding to it merge their data. Not yet proved: it is the first thing the run measures (DEC-3).
- ASM-5: the CI Java job already installs `wget` and `curl` (step "Install apt dependencies") and graphviz, and has network access; the PlantUML jar is on Maven Central at `net/sourceforge/plantuml/plantuml/1.2024.7/plantuml-1.2024.7.jar`, whose `.sha1` Central publishes as `cb57b315d96413d55622edaa8c4b234e2ebf4b1f` (read from Central on 2026-12-21, HTTP 200).
- ASM-6: Quarkus tests boot once per JVM per test profile; two forks make two boots of the same application, with no shared port (the tests that serve start on a free port, `ServeEditorCommandTest` mocks the server).

## Constraints

- CON-1: Lombok conventions; PMD (`./mvnw test-compile pmd:check`) passes on the tests too (`includeTests` is true), with no `// NOPMD`.
- CON-2: Prettier formats the Java (`npm run format:check`).
- CON-3: the coverage floors (0.90 on lines, instructions, branches) and the report in `target/jacoco-report` stay what the job `Java` uploads.
- CON-4: one verification builds into the shared `target/`: the tasks run in one chain, each Maven or npm command through `flock /tmp/archicode-gate.lock`, and the shell's JDK is 21 so `JAVA_HOME` names the JDK 25.
- CON-5: a test that asserts an error sentence keeps its assertion: moving it onto `CliHarness` installs the same `ErrorOutput`, so the stream seen is the same.

## Current State

`CliHarness.run(IFactory, ErrorOutput, String...)` builds the command line, installs the error path, captures stdout and stderr, returns `Result(exit, out, err)`. `pom.xml` configures Surefire with an `argLine` of `@{argLine} -XX:+EnableDynamicAgentLoading` (the `@{argLine}` is the property the JaCoCo `prepare-agent` sets) and no fork setting (one fork, reused). JaCoCo's agent execution writes `target/jacoco-quarkus.exec` with `append=true` and `exclClassLoaders=*QuarkusClassLoader`; the report excludes `ViewpointKernelModule*`. `src/test/resources/application.properties` sets `quarkus.jacoco.reuse-data-file=true`, `quarkus.jacoco.data-file=jacoco-quarkus.exec` and `quarkus.jacoco.report=false`, and has no `quarkus.jacoco.excludes`. The Java CI job runs `./mvnw verify --batch-mode --update-snapshots` with no `PLANTUML_JAR`, so `Assumptions.assumeTrue` skips the render test.

## Proposed Design

DEC-1 (CliHarness). `CliHarness` becomes `public final`, `Result` a public record, and it gains three entries beside `run`: `commandLine(IFactory factory)` returning a bare `new CommandLine(ArchiCode.class, factory)` (for `CommandReferenceTest`, and for `CleanFailuresTest` which sets its own error writer); `commandLine(IFactory, ErrorOutput)` returning the same with the error path installed (for `ServeEditorCommandTest`, whose command runs on a thread and so cannot use the capture of `run`); and `run` unchanged. Files whose block is the swap-execute-restore (`PlateauModelTest`, `ArchitectureGraph`, `PlateauCliTest`, `Brightcart`, `StateTagRuleTest`, `ImpactQueryTest`, `PlateauComparisonTest`, `ReplacedElementsViewsTest`, `MistakeSweepTest`: nine) delete their block and call `run`, adapting the result to their own return type. `ManifestDiscoveryTest` and `StoriesNotEmptyTest` call `run(...).exit()`; `StoriesNotEmptyTest` injects `ErrorOutput` for it. The only literal `new CommandLine(` left is in `CliHarness`.

DEC-2 (copy helper). One test class `io.morin.archicode.TestFolders` (a public final class in the test root, next to `ResourceFixtures`) holds `static void copyTree(Path from, Path to)` (walk, create directories, copy files, no replace). The private copies in `MistakeSweepTest`, `StoriesNotEmptyTest`, `ArchitectureDriftTest`, `ViewpointKernelFixtureTest`, `HyphenIdViewsTest`, `TomlManifestTest` and `ShippedFilesTest`, which do exactly that, call it; a copy that also filters or renames stays (it is not the same function). The `it` package has its own `Shipped` helper that the integration tests share: it is left.

DEC-3 (forks and coverage). Surefire gets `<forkCount>2</forkCount>` and `<reuseForks>true</reuseForks>` (the CI runner has 4 vCPUs, the author's machine 8; two forks keep the per-fork Quarkus boot and memory low and halve the longest chain). First try: the data file stays the shared `target/jacoco-quarkus.exec`, relying on ASM-4. The run measures the three figures from `target/jacoco-report/jacoco.csv` on the same tree before the change (run once, kept in the run document) and after, and the number of lines of `jacoco-quarkus.exec`'s sessions. Fallback if the figures differ or the file is corrupt: each fork writes its own file (the agent's `destFile` and `quarkus.jacoco.data-file` carry `${surefire.forkNumber}` through the `argLine`, set by system property per fork), and a `jacoco:merge` execution at `prepare-package`/`post-integration-test`, before `report`, folds them into `jacoco-quarkus.exec`; `maven-clean-plugin`'s fileset then covers the pattern `jacoco-quarkus*.exec`. The fallback is a design choice taken only on a measured failure, not a hedge to write first.

DEC-4 (kernel classes out of the instrumentation). `quarkus.jacoco.excludes=io/morin/archicode/viewpoint/kernel/ViewpointKernelModule*` in `src/test/resources/application.properties`, and `excludes` on the agent execution in `pom.xml` (`<excludes><exclude>io/morin/archicode/viewpoint/kernel/ViewpointKernelModule*</exclude></excludes>` in the `prepare-agent` configuration, as the plugin's report already has). The report's own exclusion stays. The gain (no probe in the generated module) is measured in the same before/after run, and kept only if the figures and the tests stay the same.

DEC-5 (MistakeSweepTest). It loops over the shipped workspaces and, for each, over its mutations, in one `@Test`. It is split by workspace: a `@TestFactory` returning one `DynamicTest` per workspace is not parallel across forks (Surefire distributes classes, not dynamic tests), so the split is by class: `MistakeSweepTest`'s body moves to a package-private base class `MistakeSweep` (the mutation and verdict code) and one thin `@QuarkusTest` subclass per group of workspaces, the groups chosen from the measured time of each workspace so that none takes more than about a third of the 75 s: `MistakeSweepExamplesTest` (the manual examples), `MistakeSweepBrightcartTest`, `MistakeSweepModelTest` (the other shipped workspaces, including `docs/architecture` and the importer goldens). The base's list of workspaces is partitioned by a predicate each subclass supplies, and a guard test in the base asserts that the partitions together equal the full list, so a new shipped workspace cannot be left out. The sweep also asserts that every case of `known-traces.json` still fails (`unused`): each subclass restricts `known` to the labels of its own workspaces (a label starts with the workspace path), or the first class to run would report the cases of the other two as no longer failing. The printed figures of the sweep stay per class. If the base class runs as a test itself it is `abstract` (the subclasses are the tests); PMD and Surefire's naming (`*Test`) both agree because the base is named `MistakeSweep`, with no `Test` suffix.

DEC-6 (PlantUML in CI). The Java job gets one step before "Build artifacts", named "Get PlantUML for the render test": it downloads `plantuml-1.2024.7.jar` from Maven Central into `${{ runner.temp }}`, checks its SHA-1 against the value of ASM-5 with `sha1sum -c`, and exports `PLANTUML_JAR` through `$GITHUB_ENV`. The test is not changed (it already reads `PLANTUML_JAR`), except that when `GITHUB_ACTIONS` is set and the jar is missing it fails instead of skipping, so the job cannot silently lose the check again (`Assumptions` stays for a developer's machine). The alternative, moving the test to an `*IT` class, is rejected: the integration tests run on the Native job's runner too, which does not install graphviz (see the comment in `pom.xml`), and the render test needs it.

DEC-7 (notes). `src/test/CLAUDE.md` says, as the present state: every CLI test runs the command through `CliHarness` (with the three entries), the tree copy is `TestFolders.copyTree`, Surefire runs two forks and how the JaCoCo data of both forks reach the one report, the kernel classes are out of the instrumentation, the sweep is three classes with a partition guard, and the Java job gets a PlantUML jar (the render test fails in CI when it is missing). `.github/CLAUDE.md` is read and changed only if it describes the Java job's steps.

### Tests (Test Strategy)

- TS-1: the existing tests, moved, stay green and assert what they asserted; for the migrated files `./mvnw test -Dtest=<those classes>` passes before and after.
- TS-2: the partition guard of DEC-5, the `known` filter by partition (no class reports a case of another as unused) and a count check: the three sweep classes together visit the same number of workspaces as the one class did (the run records the figure printed by the old class first).
- TS-3: coverage equality (DEC-3): the three figures of `jacoco.csv` summed over the bundle before and after, recorded in the run document; `./mvnw verify` passes the floors.
- TS-4: the render test runs, not skips: in the Surefire report of the run with `PLANTUML_JAR` set locally to the pinned jar, `HyphenIdViewsTest` reports no skipped test; in CI the same is read on the pull request (the run says it was not provable offline, only the shape of the workflow is checked here by `actionlint` if present, or by reading it).
- TS-5: the full suite of the wave gate (the Verification Plan of the pln).

## Security

The CI step downloads one jar over HTTPS from Maven Central and verifies a pinned SHA-1 before using it; the job has `contents: read`, no secret is read by the step. SHA-1 is Central's published checksum; the version is pinned, so a changed file fails the step.

## Risks

- RISK-1: the shared JaCoCo file loses data under two writers (ASM-4). Guard: the before/after figures of TG-2; the fallback of DEC-3.
- RISK-2: two forks write the same path under `target` (ASM-3) or share a port. Guard: the first parallel `./mvnw test` run; a failure is fixed by a folder per class, not by `forkCount=1`.
- RISK-3: the moved tests change a verdict because `CliHarness.run` installs `ErrorOutput` where a test used none (`StoriesNotEmptyTest`). Guard: that test asserts exit 0 only; CON-5.
- RISK-4: the time does not fall, because the longest class still dominates (`BrightcartLayeredViewsTest` 38 s) or the second Quarkus boot costs as much as the gain. Guard: TG-7 records the figures; the run reports a gain that is smaller than hoped, and `forkCount` stays at 2 if the time is lower at all.
- RISK-5: the PlantUML jar of Central renders a view the old local jar did not, or the render test fails in CI on a view PlantUML refuses. Guard: the run executes the render test locally against the same pinned jar first; a refused view is a real finding and is reported as a blocker, not skipped.
- RISK-6: PMD flags the new base class or the helper. Guard: `pmd:check` is a task.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-3): shared JaCoCo file or one file per fork and a merge. Resolved by this agent as a stated order: the shared file first, since the agent's `append=true` and `reuse-data-file` already target it and JaCoCo locks the file; the per-fork files and `jacoco:merge` on a measured failure. Not a tradeoff with a better answer decided in advance; the figures decide.
- Q-2 (resolved, DEC-6): `PLANTUML_JAR` in the Java job, or the test moved to the integration tests. Resolved from the repository: the Native job does not install graphviz, so the integration tests cannot render, and the Java job already installs graphviz and `wget`; the jar and its checksum come from Central (ASM-5, read from the source, not from memory).
- Q-3 (resolved, DEC-5): how to split `MistakeSweepTest` so the forks share it. Resolved: by class, since Surefire's unit of distribution is the class; three subclasses on a base with a partition guard. The exact grouping is fixed by the measured time per workspace in task-001 (the property `archicode.sweep.only` sweeps one workspace) and checked in task-004.
- Q-4 (resolved, DEC-1): whether the thread-based `ServeEditorCommandTest` can use `run`. Resolved from the code: its command runs on a thread and is stopped later, so it takes the installed command line from `commandLine(factory, errorOutput)` and keeps its own capture.
