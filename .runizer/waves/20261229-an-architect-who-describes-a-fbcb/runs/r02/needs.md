# An architect who describes a system in ArchiCode must be able to have it…: needs

Run `20261229-an-architect-who-describes-a-fbcb-r02`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice. ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them. The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included. What is weakened or lost on the way is always said, never passed over in silence. When a description is missing, the name is used and the user is told: nothing is invented. The identifier of a link is always made in the same way. One version of CALM is aimed at, 1.4, and it is shown. All this is tested at each change of ArchiCode. We do not want to read CALM back into ArchiCode, nor a shared catalogue, an engine of rules or a site of documentation. Points of access and links to decisions and rules come later, if this is really used.

## What this run does of it

For a workspace with plateaus, the same command also writes a CALM 1.4 timeline: each plateau once, with the plateau it overrides as its predecessor (alternative futures where the tree forks) and its own architecture as its details. A horizon that is not a date is never given as one: it is kept as text where CALM takes it, and said. A plateau with no description gets its name, else its identifier, and a warning names it. A workspace with no plateau still gives no timeline. The official tool accepts the timeline, and each architecture is still validated on its own, since validating a timeline does not check them. The packaged program (the jar, and the native binary in CI) writes all these documents for a shipped workspace with plateaus.

- **C2.** The official CALM tool reports no error on any document ArchiCode writes, from each workspace file the repository ships that loads, whatever its name (`.archicode.yaml`, a `*.archicode.yaml` such as those that declare node types, or a file the manual includes under another name), and from workspaces that hold each hard case: no name, no description, an empty text, one reference in both layers, two links between the same ends that differ only by qualifiers or tags, an element that no link touches, plateaus that fork with a free horizon, and a `uses` towards nothing
  - from N3, E4, E5, E6, E8, E9, E10, E13, E14, E15, E22, E23, E32, D2, D8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- **C3.** For a workspace with plateaus, one run gives an architecture for every plateau, forks included, and a CALM timeline that names each plateau once, with the plateau it overrides as its predecessor and its own architecture as its details
  - from N3, E11, E12, E13, E14, D9
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
- **C5.** An element or a plateau with no description gets its name there, or its identifier when it has no name either, a warning names it, and the documents hold no other text or date that the author did not write, apart from identifiers and the fixed words of CALM
  - from N5, E4, E6, E7, E13, D5, D6, D9
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- **C7.** Every document ArchiCode writes names CALM 1.4 as its schema, and the help of what writes it says that 1.4 is the version aimed at
  - from N7, E3, E16
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- **C9.** The packaged program, jar or native binary, writes the CALM documents of a shipped workspace with plateaus
  - from N1, N3, N8, E29
  - seen by a test, `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`

## Functional requirements

- **FR12.** For a workspace with plateaus, `export calm` writes `timeline.json` in the folder of the architectures, `-o` included. Its `$schema` is `https://calm.finos.org/release/1.4/meta/calm-timeline.json`. Its `moments` hold each plateau once, those that only headers name included. A moment has the plateau id as `unique-id`, `moment` as `node-type`, the name of the plateau (else its id) as `name` and as `description`, and `<id>.architecture.json` as `details.detailed-architecture`
  - from C3, C5, C7, D44, D45
- **FR13.** The `predecessor` of a moment is the plateau it overrides, `baseline` when its manifest names none, and `baseline` has no `predecessor`. The moments are in the order of `plateau list` (a plateau, then what overrides it, siblings by id), except that the moments with a `valid-from` share among themselves the places they hold in that order, the earliest date first, equal dates staying in that order
  - from C2, C3, D46
- **FR14.** A horizon written `yyyy-mm-dd`, naming a day that exists, is the `valid-from` of its moment. Any other horizon is kept as written in `metadata.horizon`, with no `valid-from`, and one warning gives the number of such plateaus: `horizons that are not dates, kept as text in the metadata of their moment: <n>`
  - from C5, D4, D9, D47
- **FR15.** Each plateau is told as having no description: `plateaus with no description, the name is written in its place: <n>`, then one line `no description: plateau `\<id\>\`\` for each, in the order of `plateau list` whatever the order of the moments, after the lines about the elements
  - from C5, D6, D48
- **FR16.** An empty plateau name is no name, so the id stands for it. An empty horizon is no horizon: the moment has neither `valid-from` nor `metadata`, and it is not counted
  - from C2, C5, D5
- **FR17.** A workspace has a timeline exactly when its architectures are named by plateau: a workspace whose only plateau is a written `baseline` gets a timeline of one moment, and a workspace with no plateau gets none
  - from C3, D49
- **FR18.** The help of `export calm` and the manual's section on it name `timeline.json`. The manual also says what a horizon becomes, and that checking the timeline (`--timeline`) does not check the architectures, each of which is checked on its own
  - from C2, C3, E14

## Non-functional requirements

None is written.

## Checks

- **K16.** Take `next` over `baseline`, `after` over `next`, `other` over `baseline` and `solo` named by a header only, each adding one element. Is `timeline.json`, compared whole, made of the moments `baseline`, `next`, `after`, `other`, `solo` in this order, with those predecessors, no `current-moment` and no `decision-status`, and does the file each moment names exist and hold the elements of that plateau?
  - from C3, FR12, FR13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
- **K25.** Take `a` (horizon 2028-01-01), `b` (2027-01-01), `d` (no horizon) and `e` (2026-01-01) over `baseline`, and `c` (2027-01-01) over `a`. Are the moments `baseline`, `e`, `c`, `b`, `d`, `a`, each with the predecessor the tree gives it and its own date as `valid-from`, and do the `no description: plateau` lines come in the order `baseline`, `a`, `c`, `b`, `d`, `e`?
  - from FR13, FR15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldListTheDatedPlateausInTheOrderOfTheirDates`
- **K17.** Over every shipped workspace and every hard case, with these added to the cases: a horizon that is a date, day dates that run against the tree (two siblings, and a plateau dated earlier than the one it overrides), an empty plateau name and horizon, and a written `baseline` alone. Does each workspace with plateaus give a `timeline.json`, and does the official tool report no error on it with `--timeline` and on each architecture, on its own, with `-a`?
  - from C2
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- **K18.** Does the test's way of asking the official tool about a timeline refuse one whose `valid-from` is `2027-Q1`, for the reason `must match format "date"`?
  - from C2
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`
- **K19.** With elements that lack a description, a plateau `next` with a name and the horizon `2027-Q1`, and the implicit `baseline`: is the error output exactly the element lines, then the plateau lines naming `baseline` and `next`, then the horizon count of 1, and does the whole timeline hold `baseline` as its name and description, the name of `next` as its name and description, and `2027-Q1` in `metadata.horizon` only?
  - from C5, FR12, FR14, FR15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- **K20.** With plateaus whose horizons are `2027-03-15`, `2027-02-30`, `2027`, `2027-Q1`, `some day`, an empty text (that plateau's name empty too) and none: has only the first a `valid-from`, have the next four their text in `metadata.horizon`, have the last two neither, is the empty name replaced by the id, and does the warning give 4?
  - from FR14, FR16
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`
- **K21.** Does a workspace whose header says `plateau: baseline`, with no other plateau, give `timeline.json` with one moment and no `predecessor`, and does the same workspace without that key, exported to another folder, give no `timeline.json`?
  - from FR17
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`
- **K22.** Is the `$schema` of every document written, `timeline.json` included, the CALM 1.4 one (`calm.json` for an architecture, `calm-timeline.json` for the timeline), and does the help still say that 1.4 is the version aimed at?
  - from C7, FR12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- **K23.** Do the help of `export calm` and the manual's section `export-calm` name `timeline.json`, and does that section name `--timeline` and say that each architecture is checked on its own?
  - from FR18
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeListedInTheGuideAndTheManual`
- **K24.** Does the packaged program, run on a copy of the layered Brightcart, write `timeline.json` with its four moments (`inhouse` and `saas` after `baseline`, `marketplace` after `inhouse`) and the four architectures they name, each with nodes and its CALM 1.4 schema?
  - from C9
  - seen by a test, `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`

## Left out

- **X6.** Removing a `timeline.json` left by an earlier run, after the plateaus of the workspace are gone
  - the export deletes no file, as r01 chose, and the manual already says that files of an earlier run stay

## Chosen, not confirmed

- **D44.** The timeline is `timeline.json`, beside the architectures, and names each of them by its bare file name, so that the folder can be moved
  - from C3, E14
  - set aside: a path from the workspace file or an absolute path
  - set aside: a name taken from the workspace folder
- **D45.** The `unique-id` of a moment is the plateau id as it is, the word that `--plateau` and `override` already use
  - from C3
  - set aside: `plateau:<id>`, in the manner of the node identifiers
- **D46.** The moments are in the order in which ArchiCode already lists the plateaus, except that the dated ones take, among the places they hold there, the order of their dates: the official tool refuses a date earlier than one listed before it, and the tree is carried by `predecessor`
  - from C2, C3, E41, E42
  - set aside: the order of the tree alone, which the tool refuses when dates run against it
  - set aside: leaving out a `valid-from` that runs against the tree and keeping it as text, which weakens a date the tool can take
  - set aside: every moment sorted by date, the undated ones apart, which moves more of the listing than the tool asks
- **D47.** Only a horizon written `yyyy-mm-dd` for a day that exists is a date. A year, a month, a quarter or a half is not
  - from C5, D9, E13
  - set aside: the first or last day of the period a label reads as
- **D48.** The plateaus have a count and lines of their own, after those about the elements, in the words r01 uses for elements
  - from C5, D6
  - set aside: one count for elements and plateaus together
- **D49.** A workspace with plateaus is one the export already writes by plateau, a written `baseline` alone included
  - from C3, E33
  - set aside: a timeline only from two plateaus
- **D50.** The timeline has no `current-moment` and no `decision-status`: the author writes neither, and the tool's warning for the first is allowed
  - from C2, C5, D2, D3, E35, E36
  - set aside: `current-moment` taken from `settings.current`
  - set aside: `baseline` as the current moment

## Facts

- **E33.** Since r01, `export calm` writes one architecture for each plateau and no other document: it gathers architecture texts only, so no timeline is written today
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “plateau == null ? FILE : plateau + "." + FILE,”
- **E34.** The official tool judges a timeline with `--timeline`. Given as an architecture (`-a`), a timeline is refused for having no nodes and relationships, so the test that judges every written file with `-a` has to tell the two apart
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/tl-quarter.js… “ERROR architecture-has-nodes-relationships: Should have nodes and relationships as top level properties on the CALM document”
- **E35.** The official tool reports no error on a hand-written timeline with a fork and a third level, where one moment has a date and another keeps its horizon in its metadata. Without `current-moment` it gives one warning
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/tl-fo… “- Errors: no (0)”, command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/tl-fo… “WARN current-moment-required-when-moments-non-empty: Timeline has moments but no current-moment is set.”
- **E36.** `settings.current` is the plateau drawn when a command is asked for none, not a statement of which architecture is in effect
  - repo:src/main/java/io/morin/archicode/resource/workspace/Settings.java “The id of the plateau that is drawn when none is asked for.”
- **E41.** The official tool refuses, as an error, a timeline whose `valid-from` dates go back along the `moments` array, whatever the `predecessor` links say: two siblings dated 2028-01-01 then 2027-01-01 are refused
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/tl-ag… “ERROR moments-must-be-sorted-by-valid-from: Moment with unique-id "b" has valid-from "2027-01-01" which is before the previous valid-from "2028-01-01".”
- **E42.** Once a moment has a predecessor, the tree is carried by `predecessor`, and the order of the array says nothing of it: a timeline with ascending dates, two equal dates, an undated moment between them and a child listed before its parent has no error
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/tl-so… “- Errors: no (0)”, command:grep -o "If one moment in a timeline\[^\\"\]\*" node\_modules/@finos/calm-cli/dist/calm/release/1… “If no moment has a predecessor, the order of the moments array is the order of the timeline.”

## Changed on purpose

- On a workspace with plateaus, `export calm` writes one file more, `timeline.json`, in the same folder. A file of that name there is written over
- On a workspace with plateaus, `export calm` says more warnings: each plateau with no description, and the number of horizons that are not dates. The exit code stays 0
- The help of `export calm` and the manual name the timeline
- Tests of r01 that list the written files or compare the whole error output of a workspace with plateaus (`shouldWriteOneArchitectureForEveryPlateau`, `shouldNameCalm14InEveryDocumentAndInItsHelp`, `shouldPutTheNameForAMissingDescriptionAndSayIt`, `shouldGiveTheKindToAnActorThatHoldsAndSayIt`, `shouldWriteOnlyWhatTheOfficialToolAccepts`) gain the timeline or its lines, and keep what they prove
