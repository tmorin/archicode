# An architect who describes a system in ArchiCode must be able to have it…: result

Run `20261229-an-architect-who-describes-a-fbcb-r02`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20261229-an-architect-who-describes-a-fbcb` at 73ac8be9c4a3ceb3ca1fe2108297c1d80f97681a: the initial state of every file is there.

Chosen without you, not confirmed: 7 in [needs](needs.md), 12 in [design](design.md).

## Each demand, and its proof

- **C2. The official CALM tool reports no error on any document ArchiCode writes, from each workspace file the repository ships that loads, whatever its name (`.archicode.yaml`, a `*.archicode.yaml` such as those that declare node types, or a file the manual includes under another name), and from workspaces that hold each hard case: no name, no description, an empty text, one reference in both layers, two links between the same ends that differ only by qualifiers or tags, an element that no link touches, plateaus that fork with a free horizon, and a `uses` towards nothing**
  - FR13, required: The `predecessor` of a moment is the plateau it overrides, `baseline` when its manifest names none, and `baseline` has no `predecessor`. The moments are in the order of `plateau list` (a plateau, then what overrides it, siblings by id), except that the moments with a `valid-from` share among themselves the places they hold in that order, the earliest date first, equal dates staying in that order
    - K16. Take `next` over `baseline`, `after` over `next`, `other` over `baseline` and `solo` named by a header only, each adding one element. Is `timeline.json`, compared whole, made of the moments `baseline`, `next`, `after`, `other`, `solo` in this order, with those predecessors, no `current-moment` and no `decision-status`, and does the file each moment names exist and hold the elements of that plateau? **yes**, the script saw a test pass that has this name: `shouldGiveEveryPlateauAndTheirTreeAsATimeline` (T2)
    - K25. Take `a` (horizon 2028-01-01), `b` (2027-01-01), `d` (no horizon) and `e` (2026-01-01) over `baseline`, and `c` (2027-01-01) over `a`. Are the moments `baseline`, `e`, `c`, `b`, `d`, `a`, each with the predecessor the tree gives it and its own date as `valid-from`, and do the `no description: plateau` lines come in the order `baseline`, `a`, `c`, `b`, `d`, `e`? **yes**, the script saw a test pass that has this name: `shouldListTheDatedPlateausInTheOrderOfTheirDates` (T3)
  - FR16, required: An empty plateau name is no name, so the id stands for it. An empty horizon is no horizon: the moment has neither `valid-from` nor `metadata`, and it is not counted
    - K20. With plateaus whose horizons are `2027-03-15`, `2027-02-30`, `2027`, `2027-Q1`, `some day`, an empty text (that plateau's name empty too) and none: has only the first a `valid-from`, have the next four their text in `metadata.horizon`, have the last two neither, is the empty name replaced by the id, and does the warning give 4? **yes**, the script saw a test pass that has this name: `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt` (T3)
  - FR18, required: The help of `export calm` and the manual's section on it name `timeline.json`. The manual also says what a horizon becomes, and that checking the timeline (`--timeline`) does not check the architectures, each of which is checked on its own
    - K23. Do the help of `export calm` and the manual's section `export-calm` name `timeline.json`, and does that section name `--timeline` and say that each architecture is checked on its own? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldBeListedInTheGuideAndTheManual` (T4)
  - K17. Over every shipped workspace and every hard case, with these added to the cases: a horizon that is a date, day dates that run against the tree (two siblings, and a plateau dated earlier than the one it overrides), an empty plateau name and horizon, and a written `baseline` alone. Does each workspace with plateaus give a `timeline.json`, and does the official tool report no error on it with `--timeline` and on each architecture, on its own, with `-a`? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldWriteOnlyWhatTheOfficialToolAccepts` (T3)
  - K18. Does the test's way of asking the official tool about a timeline refuse one whose `valid-from` is `2027-Q1`, for the reason `must match format "date"`? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong` (T1)
- **C3. For a workspace with plateaus, one run gives an architecture for every plateau, forks included, and a CALM timeline that names each plateau once, with the plateau it overrides as its predecessor and its own architecture as its details**
  - FR12, required: For a workspace with plateaus, `export calm` writes `timeline.json` in the folder of the architectures, `-o` included. Its `$schema` is `https://calm.finos.org/release/1.4/meta/calm-timeline.json`. Its `moments` hold each plateau once, those that only headers name included. A moment has the plateau id as `unique-id`, `moment` as `node-type`, the name of the plateau (else its id) as `name` and as `description`, and `<id>.architecture.json` as `details.detailed-architecture`
    - K16, above
    - K19. With elements that lack a description, a plateau `next` with a name and the horizon `2027-Q1`, and the implicit `baseline`: is the error output exactly the element lines, then the plateau lines naming `baseline` and `next`, then the horizon count of 1, and does the whole timeline hold `baseline` as its name and description, the name of `next` as its name and description, and `2027-Q1` in `metadata.horizon` only? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldPutTheNameForAMissingDescriptionAndSayIt` (T3)
    - K22. Is the `$schema` of every document written, `timeline.json` included, the CALM 1.4 one (`calm.json` for an architecture, `calm-timeline.json` for the timeline), and does the help still say that 1.4 is the version aimed at? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldNameCalm14InEveryDocumentAndInItsHelp` (T2)
  - FR13, above
  - FR17, required: A workspace has a timeline exactly when its architectures are named by plateau: a workspace whose only plateau is a written `baseline` gets a timeline of one moment, and a workspace with no plateau gets none
    - K21. Does a workspace whose header says `plateau: baseline`, with no other plateau, give `timeline.json` with one moment and no `predecessor`, and does the same workspace without that key, exported to another folder, give no `timeline.json`? **yes**, the script saw a test pass that has this name: `shouldWriteATimelineOnlyForAWorkspaceWithPlateaus` (T2)
  - FR18, above
- **C5. An element or a plateau with no description gets its name there, or its identifier when it has no name either, a warning names it, and the documents hold no other text or date that the author did not write, apart from identifiers and the fixed words of CALM**
  - FR12, above
  - FR14, required: A horizon written `yyyy-mm-dd`, naming a day that exists, is the `valid-from` of its moment. Any other horizon is kept as written in `metadata.horizon`, with no `valid-from`, and one warning gives the number of such plateaus: `horizons that are not dates, kept as text in the metadata of their moment: <n>`
    - K19, above
    - K20, above
  - FR15, required: Each plateau is told as having no description: `plateaus with no description, the name is written in its place: <n>`, then one line `no description: plateau `\<id\>\`\` for each, in the order of `plateau list` whatever the order of the moments, after the lines about the elements
    - K25, above
    - K19, above
  - FR16, above
- **C7. Every document ArchiCode writes names CALM 1.4 as its schema, and the help of what writes it says that 1.4 is the version aimed at**
  - FR12, above
- **C9. The packaged program, jar or native binary, writes the CALM documents of a shipped workspace with plateaus**
  - K24. Does the packaged program, run on a copy of the layered Brightcart, write `timeline.json` with its four moments (`inhouse` and `saas` after `baseline`, `marketplace` after `inhouse`) and the four architectures they name, each with nodes and its CALM 1.4 schema? **yes**, the script saw a test pass that has this name: `shouldWriteCalmFromThePackagedProgram` (T5)
- **Tied to no criterion that this run promises**
  - X6, **left out**: Removing a `timeline.json` left by an earlier run, after the plateaus of the workspace are gone (the export deletes no file, as r01 chose, and the manual already says that files of an earlier run stay)

## Tests

Before the change: 6009 passed, 2 failed; on the change: 6014 passed, 2 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 9 min 26 s before, 9 min 11 s now; 5 names more.

## What changed

In the words of its authors:

- T1: `CalmTool.accept` now takes the document path and picks the flag by the file name: `--timeline` for a file named `timeline.json`, `-a` for any other, with the same `-f pretty` and the same never-skip assertion on the tool's presence. A new constant `TIMELINE` holds a one-moment timeline with `$schema` calm-timeline.json, `unique-id`, `node-type` `moment`, `name`, `description`, `details.detailed-architecture` and `valid-from` 2027-03-15. `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong` keeps its architecture assertions, then accepts the timeline (written under `timeline/accepted/timeline.json`) and refuses the same text with `2027-Q1` (written under `timeline/wrong/timeline.json`), asserting the message contains `must match format "date"`. Each timeline sits in a folder of its own so that its file name, which picks the flag, stays `timeline.json`. Only src/test/java/io/morin/archicode/cli/CalmExportTest.java was changed by this run. Not run: the whole Java suite, the integration tests, PMD (`test-compile pmd:check`), jacoco. Not seen failing first: the helper and the test were changed in one edit, so the timeline assertion was not watched failing under the old `-a` flag; E34 records that the tool refuses a timeline given as `-a` (no nodes and relationships), which is what the old helper would have hit.
- T2: Design: `CalmMapper.toTimeline` turns the plateau tree, in `plateau list` order, into `$schema` and `moments`. `CalmExportService` adds `timeline.json` after the architectures, only when the tree is layered. Subject of the commit: `feat: write the timeline of the plateaus with export calm`.
- \*\*Did:\*\* `export calm` now writes `timeline.json` for a workspace with plateaus, in the folder of the architectures. One static function, `CalmMapper.architectureFile`, names each architecture, both as a file and as `detailed-architecture`. `toTimeline` takes `findings` as the task asks but adds nothing to it yet. Horizons and the plateau warnings are left to T3. Both class comments are updated.
- \*\*Tests written:\*\* `CalmExportTest › shouldGiveEveryPlateauAndTheirTreeAsATimeline` (the whole timeline, key order included, and the elements of each file it names; `after` has an empty name and takes its id), `CalmExportTest › shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`. Extended: `shouldNameCalm14InEveryDocumentAndInItsHelp`, `shouldWriteOneArchitectureForEveryPlateau` and `shouldWriteOnlyWhatTheOfficialToolAccepts`, as the task lists. The javadoc of the test helper `architecture` now says it also reads the timeline.
- \*\*Seen failing first:\*\* the two new tests and the three extended ones failed because no `timeline.json` was written.
- \*\*Seen passing:\*\* `CalmExportTest` (16), PMD (`test-compile pmd:check`), and Prettier left the three files unchanged. The whole Java unit suite ran; the only failure found in its reports is `ManifestDiscoveryTest.shouldRunTheCaseTheEditorRunsToo` \[17\], already red.
- \*\*Not run:\*\* the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Refused:\*\* a `sed` command that would have renamed the test helper. I did not make the rename by other means; the helper keeps its name and nothing is missing from the task.
- \*\*Documents:\*\* the help, the manual and the two `CLAUDE.md` files do not name the timeline yet; T4 does that.
- T3: Design: `CalmMapper.toTimeline` gives a horizon that is a real `yyyy-mm-dd` day as `valid-from`, keeps any other as `metadata.horizon`, puts the dated moments in date order in the places dated plateaus hold, and records in `Findings` what the service already turns into warnings. Subject of the commit: `feat: keep the horizons in the CALM timeline and say what it lacks`.
- \*\*Did:\*\* all of the task, in `CalmMapper` and `CalmExportTest`. `export calm` now also warns of each plateau with no description and counts the horizons that are not dates. A workspace with no plateau says nothing new.
- \*\*Tests written:\*\* `CalmExportTest › shouldListTheDatedPlateausInTheOrderOfTheirDates`, `CalmExportTest › shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`. Extended: `shouldPutTheNameForAMissingDescriptionAndSayIt` (exact error output and whole timeline, key order included), `shouldGiveTheKindToAnActorThatHoldsAndSayIt` (plateau lines and horizon count), `shouldWriteOnlyWhatTheOfficialToolAccepts` (two more plateaus in `a fork`, the new cases `dates against the tree` and `a written baseline alone`, the latter declared by a plateau manifest, and a `timeline.json` required exactly where architectures are named by plateau). No expectation was removed or loosened.
- \*\*Seen failing first:\*\* the two new tests and the two error-output tests failed before the code. For the tool test, I took the date ordering out for a moment: the official tool refused the timeline with `moments-must-be-sorted-by-valid-from`. The line is restored.
- \*\*Seen passing:\*\* `CalmExportTest` (18), `test-compile pmd:check`, Prettier on both files.
- \*\*Not run:\*\* the other Java tests (`NativeReflectionConfigTest` included; no class was added), the node suite and `lint` (no JavaScript changed), the integration tests, `jacoco:check` and the native image.
- \*\*Documents:\*\* the help, the manual and the two `CLAUDE.md` files do not yet speak of the horizons or the plateau warnings; T4 does that.
- T4: The help of `export calm` now has a second sentence: `A workspace with plateaus also gets timeline.json, the CALM timeline of its plateaus.` The first sentence and `CALM 1.4 is the version aimed at` are unchanged, and the class comment follows. The manual's section `export-calm` now covers the timeline, the order of the moments, what a horizon becomes, how to check each file, the plateau and horizon warnings, and `timeline.json` under \*The files\* (including that an earlier one stays). \*What a file holds\* is now \*What an architecture holds\*. The bullet in `errors-and-warnings` and the `horizon` row of the plateau table follow. The command reference was regenerated with `CommandReferenceTest`. The `export calm` section of the Java `CLAUDE.md` and the `CalmExportTest` line of `src/test/CLAUDE.md` follow.
- Subject of the commit: `docs: say that export calm writes a timeline`.
- \*\*Tests written:\*\* `CalmExportTest › shouldBeListedInTheGuideAndTheManual` (extended as the task asks; nothing removed).
- \*\*Seen failing first:\*\* it failed on the help, which did not name `timeline.json`.
- \*\*Seen passing:\*\* `CalmExportTest` (18), `GuideTest`, `CommandReferenceTest`, `ShippedFilesTest`, `test-compile pmd:check`, Prettier on the two Java files, and the node tests of the manual, the site and the CI workflow. After a last one-phrase wording fix in the manual, I ran the three tests of `CalmExportTest` that read the help or the output folder, `CommandReferenceTest` and the manual and site node tests again.
- \*\*Not run:\*\* the rest of the Java tests, the integration tests, the rest of the node suite, `lint` (no JavaScript changed), `jacoco:check` and the native image. The manual was not rendered with Asciidoctor. The `calm validate` commands it gives were not typed as written; the tests run the same tool and flags through `node`.
- T5: Added `src/test/java/io/morin/archicode/it/CalmExportIT.java` (`@QuarkusMainIntegrationTest`, modelled on `PlateauMatrixIT`), with the test `shouldWriteCalmFromThePackagedProgram`. It copies the layered Brightcart with `Shipped.copy`, runs `-w <workspace> export calm` through the launcher, then reads `views-calm/timeline.json`: the moments are `baseline`, `inhouse`, `marketplace`, `saas` with predecessors none, `baseline`, `inhouse`, `baseline`. For each moment it reads the architecture named by `details.detailed-architecture` and checks that `nodes` is a non-empty array and that `$schema` is `https://calm.finos.org/release/1.4/meta/calm.json`. It talks to the program only through its command line and its files. Prettier reformatted one long assertion line; `format` was applied to this file only. The integration run (`-DskipITs=false`, filtered to this test) passed: the failsafe text report has 1 test, 0 failures, 0 errors. Not seen failing first: the feature was already in place, so I did not break the export to watch the test fail; its assertions are on the exact ids, predecessors and schema, and a missing file fails through `Shipped.notEmpty`. The run's output is in `.runizer/local/try/calm-it.log`, which is not on disk here; the statement E48 rests on the text report. The XML report of the run is not on disk either, so the earlier quote from it is replaced by the text report's line. Renumbering: the statements of the first result are E48 to E51 and D62, since E1 to E4 and D1 are names of the wave. Not run: the native image (CI's Native job runs `*IT` on it), and the Java unit suite, which this run does not change.

Seen by the script:

- `src/doc/README.adoc`, changed, planned for T4
- `src/main/java/io/morin/archicode/CLAUDE.md`, changed, planned for T4
- `src/main/java/io/morin/archicode/cli/ExportCalmCommand.java`, changed, planned for T4
- `src/main/java/io/morin/archicode/export/CalmExportService.java`, changed, planned for T2
- `src/main/java/io/morin/archicode/export/CalmMapper.java`, changed, planned for T2, T3
- `src/test/CLAUDE.md`, changed, planned for T4
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, changed, planned for T1, T2, T3, T4
- `src/test/java/io/morin/archicode/it/CalmExportIT.java`, added, planned for T5

One commit, on the branch `runizer/20261229-an-architect-who-describes-a-fbcb`; its last line is `Runizer: 20261229-an-architect-who-describes-a-fbcb-r02 run`.

## Refused on the way, and noted by the readers

- L32, review-plan: **refused**
  - F8, serious: The official tool refuses the timeline as specified when day-date horizons run against the tree order. Its rule `moments-must-be-sorted-by-valid-from` has severity error and compares the `valid-from` values in the order of the `moments` array, whatever the `predecessor` links say (node\_modules/@finos/calm-cli/dist/index.js:74381-74405 and 74517-74524). FR13 and D46 list the moments in tree order, siblings by id, and FR14 makes each day-date horizon a `valid-from`. Tried: under `baseline`, sibling `a` dated 2028-01-01 listed before sibling `b` dated 2027-01-01 gives `ERROR moments-must-be-sorted-by-valid-from`, exit 1. A plateau dated earlier than the one it overrides does the same, and ArchiCode only warns about that. An ordinary workspace would then export with exit 0 a `timeline.json` that the tool rejects, against C2 and N3. No check would see it: no shipped horizon is a day date, K20 does not ask the tool, K17 adds one date, and the tries of E35 and E38 held one date each. Right when FR13 and D46 order the moments so that dates never go back along the array, by a fixed rule (`predecessor` alone carries the tree: a child listed before its parent was tried and has no error once the dates ascend), when the design and T2/T3 follow, when FR15's 'order of the moments' still holds under that rule, and when K16 or K17 has two siblings and a parent and child whose dates run against the tree order, judged with `--timeline`. (needs FR13, FR14, D46; design `toTimeline` ('in the order given') and answer K17; T2, T3)
- L36, review-plan: passed
- L41, T5, task: refused by the script
  - E1: this name is given twice
  - E2: this name is given twice
  - E3: this name is given twice
  - E4: this name is given twice
  - D1: this name is given twice
- L43, verification: passed
  - F1, noted: The model of ArchiCode still describes the container `export` as writing 'a CALM architecture'. It now writes one architecture for each plateau and a timeline, so a reader of the model, or of its sample in the hosted editor, learns less than the command does. No coupling changes and no test is affected. Right when the description names the architectures and the timeline. (docs/architecture/manifests/archicode.yaml:165)

## Met on the way, not done when it was said

- The model's description of the export is narrower than what it does: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing 'a CALM architecture'. After this run it writes one for each plateau and a timeline. No coupling changes, and the model is not among this run's files.
- The model's description of the export is narrower than what it does: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing 'a CALM architecture'. It already writes one for each plateau, and after this run a timeline too. No coupling changes, and the model is not among this run's files.
- The model's description of the export is narrower than what it does: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing 'a CALM architecture'. It now writes one for each plateau and a timeline. No coupling changes, and the model is not among this run's files.
- GuideIT.theGuideIsTheGoldenFile is red: The already-red `GuideIT.theGuideIsTheGoldenFile(QuarkusMainLauncher)` appears in the failsafe folder of this run. It is not in the file list of this task and was not touched.

## Also

- L42: 14939 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `jacoco-quarkus.exec`, `node_modules/.bin/acorn`, `node_modules/.bin/calm`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L29 | needs | 2 min 34 s | 998,905 | 24,649 |
| L30 | design | 2 min 31 s | 1,195,272 | 24,574 |
| L31 | planning | 94 s | 745,031 | 15,502 |
| L32 | review-plan | 103 s | 1,505,779 | 15,444 |
| L33 | needs | 116 s | 817,171 | 19,632 |
| L34 | design | 2 min 0 s | 1,132,483 | 20,040 |
| L35 | planning | 57 s | 295,193 | 9,746 |
| L36 | review-plan | 109 s | 1,186,372 | 16,631 |
| L37 | T1, task | 2 min 36 s | 1,200,892 | 10,486 |
| P25 | T1, `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`, seen to pass | 36 s | | |
| L38 | T2, task | 8 min 7 s | 1,640,769 | 17,852 |
| P26 | T2, `shouldGiveEveryPlateauAndTheirTreeAsATimeline`, seen to pass | 37 s | | |
| P27 | T2, `shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`, seen to pass | 35 s | | |
| P28 | T2, `shouldNameCalm14InEveryDocumentAndInItsHelp`, seen to pass | 34 s | | |
| L39 | T3, task | 7 min 0 s | 1,807,624 | 20,093 |
| P29 | T3, `shouldListTheDatedPlateausInTheOrderOfTheirDates`, seen to pass | 36 s | | |
| P30 | T3, `shouldWriteOnlyWhatTheOfficialToolAccepts`, seen to pass | 63 s | | |
| P31 | T3, `shouldPutTheNameForAMissingDescriptionAndSayIt`, seen to pass | 37 s | | |
| P32 | T3, `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`, seen to pass | 38 s | | |
| L40 | T4, task | 4 min 28 s | 1,350,108 | 14,743 |
| P33 | T4, `shouldBeListedInTheGuideAndTheManual`, seen to pass | 32 s | | |
| L41 | T5, task | 2 min 21 s | 909,841 | 17,801 |
| L42 | T5, task | 27 s | 400,549 | 6,274 |
| P34 | T5, `shouldWriteCalmFromThePackagedProgram`, seen to pass | 41 s | | |
| P35 | all the tests: 6014 passed, 2 failed | 9 min 11 s | | |
| L43 | verification | 91 s | 1,637,650 | 13,567 |

- T1: 3 min 13 s; 1,200,892 tokens read, 10,486 written
- T2: 9 min 53 s; 1,640,769 tokens read, 17,852 written
- T3: 9 min 54 s; 1,807,624 tokens read, 20,093 written
- T4: 4 min 59 s; 1,350,108 tokens read, 14,743 written
- T5: 3 min 29 s; 1,310,390 tokens read, 24,075 written

In all: 57 min 14 s; 16,823,639 tokens read, 247,034 written.

## What this version does not do

No retrospective, no knowledge. An agent that gives no result, or a wrong form, is asked once more. All the tests are run each time. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
