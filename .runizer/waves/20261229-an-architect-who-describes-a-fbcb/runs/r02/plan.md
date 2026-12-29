# An architect who describes a system in ArchiCode must be able to have it…: plan

Run `20261229-an-architect-who-describes-a-fbcb-r02`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Teach the test's official tool to judge a timeline, before any timeline is written. In `CalmExportTest`, `CalmTool.accept` runs `validate --timeline <file>` for a file named `timeline.json` and `validate -a <file>` for any other (same `-f pretty`, still never skipping). Extend `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`: a hand-written `timeline.json` (`$schema` `https://calm.finos.org/release/1.4/meta/calm-timeline.json`, one moment with `unique-id`, `node-type` `moment`, `name`, `description`, `details.detailed-architecture` and `valid-from` `2027-03-15`) is accepted, and the same text with `2027-Q1` is refused with `must match format "date"` in the failure. Keep the assertions already there on architectures.
  - makes true K18
  - work: mechanical
  - files: `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T2, done.** Write `timeline.json` for a workspace with plateaus. `CalmMapper.toTimeline(tree.nodes(), findings)` returns `$schema` (the CALM 1.4 `calm-timeline.json`) and `moments`, one per tree node, in the order received, which is that of `plateau list`. A moment holds, in this order, `unique-id` (the plateau id), `node-type` `moment`, `name` (the plateau name, else its id; an empty name is none), `description` (that same text), `details.detailed-architecture`, then `predecessor` (the node's parent) when there is one. No `current-moment` and no `decision-status`. One static function of `CalmMapper` names a plateau's architecture file, used for both the file written and `detailed-architecture`. `CalmExportService.export` adds the timeline last to its texts, only when `tree.isLayered()`, so it is written in the same folder (`-o` included), after the architectures, and a refused workspace writes none. No new class. Update the two class comments. Horizons (`valid-from`, `metadata`), what they change in the order of the moments, and the warnings about plateaus belong to the next task: leave them out.

  Tests in `CalmExportTest` (new test methods take no parameter, so that each is reported under its exact name). New `shouldGiveEveryPlateauAndTheirTreeAsATimeline`: `next` over `baseline`, `after` over `next`, `other` over `baseline`, `solo` named by a header only, each adding one element (a plateau manifest names its parent with `override`); compare the whole `timeline.json` (moments `baseline`, `next`, `after`, `other`, `solo`), and check that each file a moment names exists and holds the elements of that plateau. New `shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`: a header `plateau: baseline` with no other plateau gives one moment with no `predecessor`; the same workspace without that key, exported to another folder, gives no `timeline.json`. Extend `shouldNameCalm14InEveryDocumentAndInItsHelp` with `timeline.json` and its own schema. Add `views-calm/timeline.json`, last, to the files of `shouldWriteOneArchitectureForEveryPlateau`, and `timeline.json` to the file list of `a fork` in `shouldWriteOnlyWhatTheOfficialToolAccepts`. Run the whole class.
  - makes true K16, K21, K22
  - after T1
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T3, done.** Keep the horizons in the timeline, order the dated moments, and say what the timeline fills or weakens. In `CalmMapper.toTimeline`, which receives the plateaus in `plateau list` order:

  - A horizon that matches `\d{4}-\d{2}-\d{2}` as written (not trimmed) and that `LocalDate.parse` accepts becomes `valid-from`. Any other non-empty one becomes `"metadata": {"horizon": <text as written>}` with no `valid-from`. An absent or empty one gives neither. Either key comes after `predecessor`.

  - Order of the moments: the official tool refuses, as an error, a `valid-from` earlier than one listed before it, whatever the predecessors say. So the dated plateaus, sorted stably by their date, take in turn the places that dated plateaus hold in the list received; the others stay in their places. Each moment keeps its own `predecessor`, so a child may come before its parent. `plateau list` itself does not change.

  - `Findings` gains the plateaus (all of them, since none has a description) and those whose horizon is not a date, both gathered from the list as received, not in the order of the moments. `sentences()` appends, after the lines about elements and actors: `plateaus with no description, the name is written in its place: <n>`, one line \`\`no description: plateau `<id>` \`\` for each, then `horizons that are not dates, kept as text in the metadata of their moment: <n>` (no line for a count of 0, so a workspace with no plateau says nothing new).

  Tests in `CalmExportTest` (new test methods take no parameter). New `shouldListTheDatedPlateausInTheOrderOfTheirDates`: `a` (horizon `2028-01-01`), `b` (`2027-01-01`), `d` (no horizon) and `e` (`2026-01-01`) over `baseline`, and `c` (`2027-01-01`) over `a`. The moments are `baseline`, `e`, `c`, `b`, `d`, `a`, each with the predecessor the tree gives it and its own date as `valid-from`; the `no description: plateau` lines come in the order `baseline`, `a`, `c`, `b`, `d`, `e` (the load's own warnings about horizons come before the lines of the export). New `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`: horizons `2027-03-15`, `2027-02-30`, `2027`, `2027-Q1`, `some day`, an empty text (that plateau's name empty too) and none; only the first has `valid-from`, the next four have `metadata.horizon`, the last two neither, the empty name is replaced by the id, and the count said is 4. Extend `shouldPutTheNameForAMissingDescriptionAndSayIt`: the exact error output (element lines, then the plateau lines for `baseline` and `next`, then the horizon count of 1) and the whole `timeline.json` (`baseline` as its own name and description, the name of `next` as its name and description, `2027-Q1` in `metadata.horizon` only). `shouldGiveTheKindToAnActorThatHoldsAndSayIt` gains the same plateau lines and horizon count after its actor lines. Extend `shouldWriteOnlyWhatTheOfficialToolAccepts`: to `a fork` add a plateau with the horizon `2027-03-15` and one with an empty name and horizon (its file list follows); add a hard case with the plateaus of the first new test (day dates that run against the tree: between siblings, and a plateau dated earlier than the one it overrides); add a hard case whose only plateau is a written `baseline`; and require a `timeline.json` for a workspace exactly where a `<plateau>.architecture.json` was written, without loading the workspace a second time. Run the whole class.
  - makes true K17, K19, K20, K25
  - after T2
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T4, done.** Say in the help and the documents that `export calm` writes a timeline. In `ExportCalmCommand`, add one sentence after the first of the command description: a workspace with plateaus also gets `timeline.json`. Keep the first sentence (so the guide and its golden file do not change) and `CALM 1.4 is the version aimed at`; update the class comment. In `src/doc/README.adoc`, section `[[export-calm]]`: the timeline (one moment for each plateau, the plateau it overrides as predecessor, its architecture as details), the order of the moments (that of `plateau list`, except that the dated ones take, among the places they hold, the order of their dates), what a horizon becomes, that `validate --timeline` does not check the architectures and each is checked on its own, the warnings about plateaus and horizons, and `timeline.json` under \*The files\*. The bullet on `export calm` in `[[errors-and-warnings]]` adds plateaus and horizons. Regenerate the command reference with `ARCHICODE_MANUAL_REGENERATE=1 ./mvnw test -Dtest=CommandReferenceTest` (JDK 25). In the `export calm` section of `src/main/java/io/morin/archicode/CLAUDE.md`, add the timeline, `toTimeline`, the date rule and the order of the moments; in `src/test/CLAUDE.md`, say that `CalmExportTest` judges timelines too. Extend `CalmExportTest › shouldBeListedInTheGuideAndTheManual`: the help of `export calm` names `timeline.json`; the manual text from `[[export-calm]]` to `[[errors-and-warnings]]` names `timeline.json` and `--timeline` and says each architecture is checked on its own.
  - makes true K23
  - after T3
  - work: other
  - files: `src/main/java/io/morin/archicode/cli/ExportCalmCommand.java`, `src/doc/README.adoc`, `src/main/java/io/morin/archicode/CLAUDE.md`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/CLAUDE.md`
- **T5, done.** Prove that the packaged program writes the documents of a shipped workspace with plateaus. New `src/test/java/io/morin/archicode/it/CalmExportIT.java`, on the model of `PlateauMatrixIT` (`@QuarkusMainIntegrationTest`), with the test `shouldWriteCalmFromThePackagedProgram`: copy the layered Brightcart with `Shipped.copy(BRIGHTCART, ...)`, launch `export calm`, read `views-calm/timeline.json` and check its four moments `baseline`, `inhouse`, `marketplace`, `saas`, with the predecessors none, `baseline`, `inhouse`, `baseline`; then read each architecture a moment names and check that it has non-empty `nodes` and the `$schema` `https://calm.finos.org/release/1.4/meta/calm.json`. Talk to the program through its command line and its files only. Run it with the integration test command (`-DskipITs=false`).
  - makes true K24
  - after T2
  - work: mechanical
  - files: `src/test/java/io/morin/archicode/it/CalmExportIT.java`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOneArchitectureForEveryPlateau`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldFailInCiWhenTheOfficialToolIsMissing`
- `src/test/javascript/ci-workflow.test.js › the official CALM tool checks every change that can alter what ArchiCode writes`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldMakeTheSameIdentifiersWhateverElseIsThere`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldLeaveTheWorkspaceAsItWas`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteNothingWhenALinkLeadsNowhere`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldRefuseAnElementWithAnEmptyId`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveTheKindToAnActorThatHoldsAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteTheFilesInTheFolderOfTheOutputOption`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeListedInTheGuideAndTheManual`
- `src/test/resources/guide/golden.md`
