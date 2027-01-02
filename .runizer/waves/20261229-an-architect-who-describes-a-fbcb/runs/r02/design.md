# An architect who describes a system in ArchiCode must be able to have it…: design

Run `20261229-an-architect-who-describes-a-fbcb-r02`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

`CalmExportService.export`, after its loop over the plateaus and only when `tree.isLayered()`, adds one more text, `timeline.json`, to the map it already writes: `calmMapper.toText(calmMapper.toTimeline(tree.nodes(), findings))`. It is added last (D55). Every check and build still happens before the first write, so a refused workspace writes nothing, timeline included. The folder, `-o` included, is the one of the architectures.

`CalmMapper` (export/):

- `toTimeline` returns `$schema` (the CALM 1.4 `calm-timeline.json`) and `moments`, one for each plateau received.

- Order (D60): the official tool refuses a `valid-from` earlier than one listed before it, whatever the predecessors say. So the dated plateaus (D53) are sorted by date, stably, and put back in turn into the places that dated plateaus hold in `plateau list` order. Undated ones stay in place. The text `yyyy-mm-dd` sorts as the date does. `predecessor` alone carries the tree, so a child may come before its parent.

- A moment has `unique-id` = plateau id, `node-type` = `moment`, `name` = `written(node.name())` else the id, `description` = that name, and `details.detailed-architecture` = the file name from the shared function (D54).

- `predecessor` is `node.parent()` when not null.

- A non-empty `node.horizon()` gives `valid-from` when it is a date, else `metadata.horizon`. An empty or absent one gives neither.

- There is no `current-moment` and no `decision-status`.

- `Findings` gains two lists: the plateau ids with no description (all of them) and the ids whose horizon is not a date, both filled in `plateau list` order, in a pass over the list as received. `sentences()` appends their lines after those about the elements (D56), in the words of FR14 and FR15.

- The class comment says it also makes the timeline.

`ExportCalmCommand`: one sentence after the first of the description says that a workspace with plateaus also gets `timeline.json` (D57).

Data: `timeline.json` is a new file. One of that name in the folder is written over; one left by an earlier run stays (X6). The architectures do not change. No component, technology or setting is added.

`src/doc/README.adoc`:

- Section `[[export-calm]]`: the timeline (one moment for each plateau, predecessor, architecture; the order of `plateau list`, dated moments by date), what a horizon becomes, that `validate --timeline` does not check the architectures and each is checked on its own, the plateau warnings, and `timeline.json` in \*The files\*.

- The bullet on `export calm` in `[[errors-and-warnings]]` adds plateaus and horizons.

- The command reference is regenerated with `ARCHICODE_MANUAL_REGENERATE=1 ./mvnw test -Dtest=CommandReferenceTest` (JDK 25).

Tests, `CalmExportTest` (new test methods take no parameter, so that each is reported under its exact name):

- `CalmTool.accept` picks the flag by file name (D58).

- New: `shouldGiveEveryPlateauAndTheirTreeAsATimeline`, `shouldListTheDatedPlateausInTheOrderOfTheirDates`, `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`, `shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`.

- `shouldWriteOneArchitectureForEveryPlateau` lists `views-calm/timeline.json` last.

- `shouldNameCalm14InEveryDocumentAndInItsHelp` adds the timeline and its own schema.

- `shouldPutTheNameForAMissingDescriptionAndSayIt` and `shouldGiveTheKindToAnActorThatHoldsAndSayIt` gain the plateau lines and the horizon count (both have `baseline` and `next`: 2 plateaus, 1 horizon).

- `shouldWriteOnlyWhatTheOfficialToolAccepts`, `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong` and `shouldBeListedInTheGuideAndTheManual` are extended as in K17, K18 and K23.

- A test that compares the whole error output of a workspace with plateaus also meets the lines of the load, which come first (E43).

New `src/test/java/io/morin/archicode/it/CalmExportIT.java`, on the model of `PlateauMatrixIT`: copy the layered Brightcart, launch `export calm`, read the files.

In the same commit, although the run's line does not list them: the `export calm` section of `src/main/java/io/morin/archicode/CLAUDE.md` (timeline, `toTimeline`, date rule, order of the moments) and the sentence of `src/test/CLAUDE.md` on `CalmExportTest` (it judges timelines too).

Not tried here: the packaged jar writing a timeline (the code does not exist yet) and the native binary, which only CI's Native job builds. The timeline uses only Jackson tree nodes and `java.time`, so no reflection entry is expected (supposed).

## How each check is answered

- **K16.** `tree.nodes()` is already `baseline`, `next`, `after`, `other`, `solo` for this tree (siblings by id, each followed by what overrides it), with `solo` over `baseline`, and no horizon moves any of them. `predecessor` is its `parent`, and nothing writes `current-moment` or `decision-status`. Each moment names its file by the same function that names the written file (D54). The new test compares the whole timeline and the node identifiers of each file.
- **K25.** `plateau list` order is `baseline`, `a`, `c`, `b`, `d`, `e`. The dated ones `a`, `c`, `b`, `e` hold places 2, 3, 4 and 6. Sorted stably by date they are `e`, `c`, `b`, `a`, so the moments are `baseline`, `e`, `c`, `b`, `d`, `a` (D60). Each keeps its own `parent` and horizon. The `no description: plateau` lines are filled from the list as received, so they stay in `plateau list` order. The load first warns that the horizon of `c` is earlier than that of `a` (E43). E38 tried this very sequence with the official tool.
- **K17.** Every layered load goes through the same branch, so each gets `timeline.json`. Moments have a non-empty name and description, `valid-from` only for a real day, never going back along the array (D60), and the form E38 accepted. The hard cases add to `a fork` a plateau with the horizon `2027-03-15` and one with empty name and horizon; a new workspace `dates against the tree` with the plateaus of K25 (siblings, and a child dated earlier than its parent); and a new workspace with a written `baseline` alone. The file list of `a fork` follows, sorted by name. The loop judges each distinct text, a timeline with `--timeline` and an architecture with `-a` (D58), and requires the timeline where architectures are named by plateau (D59).
- **K18.** The test writes a file named `timeline.json` with a real date, which `CalmTool.accept` passes. It then replaces the date with `2027-Q1` and asserts that the refusal holds `must match format "date"`.
- **K19.** The element lines come first as today, then the plateau count with `baseline` and `next`, then the horizon count of 1 (D56). `baseline` has no manifest, so its id is its name and description. `next` uses its name `Later` for both, and `2027-Q1` goes to `metadata.horizon` only. The test compares the whole error output and the whole timeline.
- **K20.** D53 makes only `2027-03-15` a date: `2027-02-30` is refused by `LocalDate.parse`, and `2027`, `2027-Q1` and `some day` do not match the pattern. Those four go to `metadata.horizon` and are counted. `written()` treats the empty horizon and name as absent, so that plateau takes its id and has neither key.
- **K21.** A header that says `plateau: baseline` makes the tree layered, with `baseline` alone: one moment, whose parent is null. Without the key the tree is not layered and no timeline text is added.
- **K22.** Architectures keep `CalmMapper.SCHEMA`; the timeline has a second constant ending in `calm-timeline.json`. The sentence `CALM 1.4 is the version aimed at` stays in the help.
- **K23.** The new help sentence and the section `export-calm` both name `timeline.json`; the section names `--timeline` and says each architecture is checked on its own. The test reads the section from `[[export-calm]]` to `[[errors-and-warnings]]`.
- **K24.** `CalmExportIT.shouldWriteCalmFromThePackagedProgram` runs the jar, or the native runner in CI, on a copy of the layered Brightcart. It reads `views-calm/timeline.json`: moments `baseline`, `inhouse`, `marketplace`, `saas` (its horizons are all quarters, so none moves), predecessors none, `baseline`, `inhouse`, `baseline`. It then reads each file named, and asserts non-empty `nodes` and the `calm.json` 1.4 schema.

## Chosen, not confirmed

- **D51.** Contract: `CalmMapper.toTimeline(tree.nodes(), findings)` takes the plateaus in `plateau list` order and returns the timeline tree, written by the existing `toText`. No new class, so `reflect-config.json` does not change
  - from E37, FR12, FR13
  - set aside: a class of its own for the timeline
  - set aside: gathering the moments from the loaded workspaces inside the loop
- **D52.** Data: a moment holds, in this order, `unique-id`, `node-type`, `name`, `description`, `details`, then `predecessor` if any, then `valid-from` or `metadata`. `metadata` is the object `{"horizon": <text>}`
  - from FR12, FR14, E38
  - set aside: `metadata` as a list of objects, which CALM also takes
- **D53.** A horizon is a date when the text as written matches `\d{4}-\d{2}-\d{2}` and `LocalDate.parse` accepts it. It is not trimmed
  - from FR14, D47, E39
  - set aside: opening `PlateauTree.horizonPeriod`, which also reads periods
  - set aside: `LocalDate.parse` alone, which also accepts signed years of more than four digits
  - set aside: trimming the text first
- **D54.** Contract: one static function of `CalmMapper` names the architecture file of a plateau (`architecture.json` without one), for both the file written and `detailed-architecture`
  - from D44, FR12
  - set aside: building the name in two places
- **D55.** `timeline.json` is added last to the texts, so it is written after every architecture it names, and a write that fails leaves no new timeline that points to a file not written
  - from FR12, E37
  - set aside: writing the timeline first
- **D56.** The order of the lines of the export is: elements with no description, actor lines, plateaus with no description, then the number of horizons that are not dates
  - from FR15, FR14
  - set aside: the plateau lines before the actor lines, which are also about elements
- **D57.** The help names `timeline.json` in a sentence after the first of the command's description, so the guide and its golden file do not change
  - from FR18, E40
  - set aside: rewording the first sentence
- **D58.** The test helper `CalmTool.accept` asks with `--timeline` for a file named `timeline.json` and with `-a` for any other
  - from E34, K17, K18
  - set aside: a second method, with the choice made again by each caller
- **D59.** The test over all workspaces requires `timeline.json` exactly where a `<plateau>.architecture.json` was written, without loading the workspace a second time
  - from K17, FR17
  - set aside: asking `WorkspaceFactory.plateauTree`, whose warnings would reach the error output of the next command of the test
  - set aside: a second pinned list of the workspaces with plateaus
- **D60.** `toTimeline` orders the moments itself: the plateaus whose horizon is a date, sorted stably by that text, fill in turn the places such plateaus hold in the list received. What there is to tell is gathered from the list as received, not in the order of the moments
  - from FR13, FR15, D46, D53, E41, E42
  - set aside: ordering in `PlateauTree`, which would change `plateau list`
  - set aside: one comparator over the whole list, which cannot leave the undated plateaus in their places
  - set aside: gathering the plateau lines while the moments are built, which would give them the order of the moments

## Ways set aside

- a class of its own for the timeline
  - it would repeat the JSON mapper, the empty-text rule and the findings of `CalmMapper`, and may need a reflection entry, for one method
- reading dates with `PlateauTree.horizonPeriod`
  - it reads periods as dates and trims the text, and opening it changes a file outside this run
- listing the moments in `plateau list` order, dates or not
  - the official tool refuses, as an error, a date earlier than one listed before it

## Chosen while coding, not confirmed

- **D61.** The manual also corrects the `horizon` row of the plateau table, outside the export section: it said ArchiCode interprets a horizon only to order plateaus in the editor and to warn, and `export calm` now gives a `yyyy-mm-dd` day as a date
  - by T4
  - from FR14, FR18
  - set aside: changing only the export section, which would leave that row false
- **D62.** The test method takes no parameter: the launcher is received by a @BeforeEach method and kept in a field, so that the report and the check name the test exactly as the task does
  - by T5
  - from T5, E49
  - set aside: the launcher as a parameter of the test, as PlateauMatrixIT takes it, which reports the name with `(QuarkusMainLauncher)` appended

## Facts

- **E37.** The plateau tree that `CalmExportService` already reads lists the plateaus in `plateau list` order, which FR13 starts from and FR15 keeps, and each entry holds the id, name, horizon and parent
  - repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “The plateaus in the order of the tree: \{@code baseline\}, then what overrides it, each plateau followed by what”, repo:src/main/java/io/morin/archicode/export/CalmExportService.java “val tree = workspaceFactory.plateauTree(workspacePath);”
- **E38.** A hand-written timeline in the form chosen here, with the moments of K25 in the order of FR13 (a child listed before its parent, an undated moment with `metadata.horizon` between dated ones, two equal dates, no `current-moment`), has no error under `--timeline`
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/timel… “- Errors: no (0)”
- **E39.** The project's reader of horizons is private to its package and also reads years, months, quarters and halves as periods
  - repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “static long\[\] horizonPeriod(String label) \{”, repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “private static final Pattern HORIZON\_QUARTER”
- **E40.** The guide takes only the first sentence of the help of a command and of each option
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “every command and option with the first sentence of its help, at most 220 characters”
- **E43.** Reading the plateau tree already queues its warnings, among them one for a horizon earlier than the one of the plateau it overrides and one for a plateau that only headers name, so they come before the lines of the export on the error output
  - repo:src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java “warnings.warnAll(parsed.plateaus().warnings());”, repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “The warning for a horizon earlier than the one of the plateau it overrides”
- **E44.** The whole class CalmExportTest runs its 14 tests and all pass, the refusal test included, with the official tool judging a timeline by --timeline and a date refused as 'must match format "date"'
  - by T1
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …, repo:target/surefire-reports/TEST-io.morin.archicode.cli.CalmExportTest.xml “\<testcase name="shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong" classname="io.morin.archicode.cli.CalmExportTest" time="2.214"/\>”, command:npx prettier --check src/test/java/io/morin/archicode/cli/CalmExportTest.java
- **E45.** With the timeline written, the 16 tests of CalmExportTest pass, among them the one where the official tool judges, with --timeline, the timelines of the shipped workspaces with plateaus and of the fork case
  - by T2
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …, repo:target/surefire-reports/io.morin.archicode.cli.CalmExportTest.txt “Tests run: 16, Failures: 0, Errors: 0, Skipped: 0”
- **E46.** With the horizons, the order of the dated moments and the plateau warnings in place, the 18 tests of CalmExportTest pass, the one where the official tool judges every document of the shipped workspaces and hard cases included
  - by T3
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …, repo:target/surefire-reports/io.morin.archicode.cli.CalmExportTest.txt “Tests run: 18, Failures: 0, Errors: 0, Skipped: 0”
- **E47.** With the new help sentence and manual text, CalmExportTest, GuideTest, CommandReferenceTest (in check mode) and ShippedFilesTest pass together; the guide and its golden file did not change
  - by T4
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …, repo:target/surefire-reports/io.morin.archicode.cli.GuideTest.txt “Tests run: 8, Failures: 0, Errors: 0, Skipped: 0”
- **E48.** The packaged program, run by the integration test on a copy of the layered Brightcart, writes the timeline and the architectures that K24 names, and the test that checks them passes
  - by T5
  - repo:target/failsafe-reports/io.morin.archicode.it.CalmExportIT.txt “Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.289 s -- in io.morin.archicode.it.CalmExportIT”, command:./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=f…
- **E49.** The test is reported under its exact name, with no parameter in it: the launcher is received by a @BeforeEach method, not by the test
  - by T5
  - repo:src/test/java/io/morin/archicode/it/CalmExportIT.java “void shouldWriteCalmFromThePackagedProgram() \{”, repo:src/test/java/io/morin/archicode/it/CalmExportIT.java “void keepTheLauncher(QuarkusMainLauncher launcher) \{”
- **E50.** PMD over the test sources reports no finding on the new class
  - by T5
  - command:./mvnw -o test-compile pmd:check -B -q
- **E51.** In the same failsafe folder, the one failing test is GuideIT.theGuideIsTheGoldenFile(QuarkusMainLauncher), which the task lists as already red
  - by T5
  - repo:target/failsafe-reports/io.morin.archicode.it.GuideIT.txt “io.morin.archicode.it.GuideIT.theGuideIsTheGoldenFile(QuarkusMainLauncher) -- Time elapsed: 0.973 s \<\<\< FAILURE!”

## Architecture

Written in `src/main/java/io/morin/archicode/CLAUDE.md`, in the project.
