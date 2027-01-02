# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r07`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Add the official CALM timeline to the copy of the official examples and have the existing tests judge it. Only test data and tests change, nothing under `src/main`. Do not edit `src/test/CLAUDE.md`, although the approach of the design names it: it sets up an agent.

  (1) Copy. From the project root, run this command alone, word for word (the permissions allow this exact line only, so another folder name or option needs an approval that nobody gives):

  `git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/local/try/aac`

  Then write a node script in `.runizer/local/try/scripts/`, outside the clone, and run it with `node`. The script itself computes the git blob id of the bytes of `.runizer/local/try/aac/calm/architecture/calm.timeline.json` (with `node:crypto`: the SHA-1 of `blob <byte length>`, one NUL byte, then the bytes); do not use `git hash-object`, which needs an approval. Only if the id is `00ec9947ac27ebdb65a870bf3ea6884975941955` does the script copy the file with `fs.copyFileSync` to `src/test/resources/calm/official/calm/architecture/calm.timeline.json`. If the id differs, commit `29d6e17086ecd98952d7cc9c879a38c00d78a57f` itself has to be fetched. If the repository or that commit cannot be reached, or a command for it is refused, hand back. Never write or retype the file.

  (2) `official/PROVENANCE.md`. The title and introduction say architectures and timelines. `What is copied` adds the rule for a timeline: each `.json` file with a top-level `moments` list, under no folder of tests or fixtures, that is a CALM 1.4 document (with the CALM 1.4 timeline `$schema` the official tool reports no `json-schema` error). Remove the line that leaves `calm.timeline.json` out. The list of what is left out says that only architectures and timelines are imported, and that the timelines of test fixtures, the draft timeline schema and the timeline extracts written in documentation pages are not copied. The fenced block gains `00ec9947ac27ebdb65a870bf3ea6884975941955 calm/architecture/calm.timeline.json`.

  (3) `CalmExportTest.CalmTool.errors` becomes `errors(Path document, Path report, Path folder)`. It runs the tool in `folder`, with the script, document and report as absolute paths, with `--timeline` when the file name ends with `timeline.json` and `-a` otherwise. An empty result still means no report. Update its Javadoc and its caller. `accept` stays as it is.

  (4) `CalmImportRoundTripTest`. `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` counts 37 and pins the SHA-256 `62987422c1a0da23e672c585f752437ff280f0673a5b6ad564e94ffedc1b9ab9`. `shouldGiveBackEveryOfficialExample` tells a timeline by its top-level `moments` and asserts, in the same `assertAll`, that there are 36 architectures and that the one timeline is `calm/architecture/calm.timeline.json`. For each architecture, its start, its judged 1.4 start and its export are judged as today, with the folder of its copy as the working folder. For the timeline: copy the files of its folder into a temporary folder, import from there, delete it, and export with `assertExportsWithNoWarning`. Compare `saidOfTimeline` of the official copy with that of the export. Check the exported `$schema` (`CalmMapper.TIMELINE_SCHEMA` for the timeline, `CalmMapper.SCHEMA` for each architecture). Then require a report with no error for the timeline and for each architecture it names, at the start and after export, all run from `official/calm/architecture/`. The official tool does not load the architectures of a timeline, so each is judged on its own. Copy nothing beside an export, and write nothing into the official folder.

  (5) `CalmImportTest.shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` counts 37. Regenerate `src/test/resources/calm/official-workspaces.json` by running that test alone: `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false -Dtest=\*#shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens -Darchicode.golden.regenerate=true`. The diff adds the timeline only: the 36 other workspaces do not change.

  (6) `calm-import-workspace.test.js`, test `the editor opens the workspace of every official CALM example`: 37 workspaces. For `calm/architecture/calm.timeline.json` only, assert that the plateaus of the opened workspace are exactly `baseline`, `calm-2`, `calm-3`, `calm-4`, `calm-5`, and draw each with `drawPlateau`. It is a failure when the band does not show that plateau as drawn (`layered-folders.js` reads the band) or when `problemsOf` says something. The header comment of the file says architectures and timeline.

  No assertion of the four tests is removed or loosened: the counts rise by one, the SHA-256 pin follows the copy, and the judging from the folder of the copy replaces the judging from the project root. The 36 copied documents, `LICENSE` and `NOTICE` do not change.
  - makes true K61, K62, K63, K64, K65
  - work: other
  - files: `src/test/resources/calm/official/calm/architecture/calm.timeline.json`, `src/test/resources/calm/official/PROVENANCE.md`, `src/test/resources/calm/official-workspaces.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldHoldTheOfficialExamplesAsTheProvenanceListsThem`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`

## Tests that the change can break

Its effect: known.

- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
