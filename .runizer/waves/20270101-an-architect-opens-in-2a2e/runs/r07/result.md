# An architect opens in ArchiCode an architecture written in CALM, without…: result

Run `20270101-an-architect-opens-in-2a2e-r07`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20270101-an-architect-opens-in-2a2e` at 8fba7b38475e66455128694bf81e52bde95dd34b: the initial state of every file is there.

Chosen without you, not confirmed: 2 in [needs](needs.md), 5 in [design](design.md).

## Not proven

- K63 is read by an agent, not by a test: Does the provenance give the rule by which a timeline is taken, and no longer name `calm.timeline.json` among what is left out?

## Each demand, and its proof

- **C5. Each official example of CALM, copied unchanged into the project with its licence, is imported and then exported with a result that says the same thing as at the start and that the official tool accepts**
  - FR24, required: The copy of the official examples holds `calm/architecture/calm.timeline.json`, byte for byte from commit 29d6e17, at its path in the repository, under the `LICENSE` and `NOTICE` already there, and listed with its blob id in the provenance
    - K62. Does the copy hold the official timeline at `calm/architecture/calm.timeline.json` beside the 36 architectures, each file with the blob id that the provenance lists for it, and no file more? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` (T1)
  - FR25, required: The provenance says by which rule a timeline is taken (a `.json` file with a top-level `moments` list, under no folder of tests or fixtures, that is a CALM 1.4 document) and no longer lists the official timeline as left out
    - K63. Does the provenance give the rule by which a timeline is taken, and no longer name `calm.timeline.json` among what is left out? **yes**, judged by an agent (L146), who read `src/test/resources/calm/official/PROVENANCE.md:19-20 gives the rule for a timeline; lines 22-33, what is left out, no longer name calm.timeline.json, which line 50 lists as copied` (T1)
  - FR26, required: The official timeline, imported and exported, says the same thing as at the start: the timeline and the architecture of each of its five moments
    - K61. Imported and then exported, do the official timeline with its five architectures and each of the 36 architectures say the same as at the start, and does the official tool, run where the detail files they name are, accept the export (with no error for the timeline, its architectures and each start it accepts there; with no error beyond the start's otherwise)? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldGiveBackEveryOfficialExample` (T1)
  - FR27, required: The official tool accepts the exported timeline and each of its five architectures with no error
    - K61, above
  - FR28, required: Each official architecture that names a detail file is judged, at the start and after export, from a folder that holds that file
    - K61, above
  - X8, **left out**: The timelines of the test fixtures of the official repository, its draft schemas and the timeline extracts written in its documentation pages are not copied (they are not documents published as examples)
- **C16. The editor opens with no mistake the workspace that the import writes from each official example**
  - FR29, required: The editor opens the workspace that the import writes from the official timeline with no mistake, in each of its five plateaus
    - K64. Beside the 36 workspaces of the architectures, does the editor open the workspace of the official timeline and draw each of its plateaus `baseline`, `calm-2`, `calm-3`, `calm-4` and `calm-5` with no mistake? **yes**, and it was before the change, the script saw a test pass that has this name: `the editor opens the workspace of every official CALM example` (T1)
    - K65. Is the stored workspace that the editor test opens for the official timeline, plateaus included, what the command writes from the copied timeline? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` (T1)

## Tests

Before the change: 6110 passed, 0 failed; on the change: 6110 passed, 0 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 20 min 44 s before, 24 min 16 s now; as many names.

Slowest tests: `shouldGiveBackEveryOfficialExample`, 88 s; `theFoldIsWrittenAndTheWorkspaceStillOpens(QuarkusMainLauncher)`, 73 s; `shouldWriteOnlyWhatTheOfficialToolAccepts`, 56 s.

## What changed

In the words of its authors:

- T1: The official CALM timeline is now in the copy and the existing tests judge it. Only tests and test data changed; `src/main` is as it was. Commit subject: `test(calm): judge the official CALM timeline beside the architectures`.
- Copy: the head of the cloned repository is still 29d6e17086ecd98952d7cc9c879a38c00d78a57f. A node script checked the blob id 00ec9947ac27ebdb65a870bf3ea6884975941955 and copied the file; nothing was retyped. `PROVENANCE.md` gives the rule for a timeline and lists the file.
- Tests, by their existing names: `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` (37 files, new SHA-256), `shouldGiveBackEveryOfficialExample` (36 architectures and the timeline, each judged from the folder of its copy), `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` (37; the stored file gains 23 lines and loses none) and `the editor opens the workspace of every official CALM example` (37, and the five plateaus of the timeline drawn one by one). `CalmTool.errors` now takes the folder to run in and judges a timeline as one.
- The timeline names release 1.2. The export writes the CALM 1.4 timeline `$schema`, which the comparison leaves out, as D2 says.
- Seen failing: the provenance and stored-workspace tests before the list and the stored file were updated; the editor test at 36 against 37. With the export made to drop the moments' descriptions, only the timeline failed in `shouldGiveBackEveryOfficialExample`. With one patch of the stored plateau `calm-3` broken, the editor test named `calm-3`, `calm-4` and `calm-5`. Both breaks were undone by hand. Not seen failing on their own: the official tool's judgement of the timeline, the count and name of the timeline in the Java round-trip test, and the editor test's checks of the plateau list, of the plateau drawn and of the timeline's presence.
- Passing on the final code: `CalmImportTest` (14), `CalmImportRoundTripTest` (30), `CalmExportTest` (27), `ShippedFilesTest` (6), `calm-import-workspace.test.js` (2), `test-compile pmd:check`, Prettier and ESLint. `shipped-files.test.js` passed too. `shouldGiveBackEveryOfficialExample` took 99 s in the class run.
- The proxy refused calm.finos.org during the test runs, so the behaviour with that host answering was not measured.
- Not run: the whole suites, `verify` (coverage floors), `CalmImportIT` and the native image.
- `jacoco-quarkus.exec` shows as modified after my test runs (the knowledge item on that file, seen here). It is no part of this work; I left it for the script to put back.
- For the retrospective: the knowledge item on `errors()` says that `CalmExportTest.CalmTool.errors(document, report)` always runs `validate -a`. It now takes a third argument, the folder, and uses `--timeline` for a file whose name ends with `timeline.json`. What it says of the private `errors(Path)` of the round-trip test still holds.

Seen by the script:

- `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, changed, planned for T1
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, changed, planned for T1
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, changed, planned for T1
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js`, changed, planned for T1
- `src/test/resources/calm/official-workspaces.json`, changed, planned for T1
- `src/test/resources/calm/official/PROVENANCE.md`, changed, planned for T1
- `src/test/resources/calm/official/calm/architecture/calm.timeline.json`, added, planned for T1

One commit, on the branch `runizer/20270101-an-architect-opens-in-2a2e`; its last line is `Runizer: 20270101-an-architect-opens-in-2a2e-r07 run`.

## Refused on the way, and noted by the readers

- L142, review-plan: **refused**
  - F1, serious: T1 says to clone into "a new folder of `.runizer/local/try/`" and gives no name. `.claude/settings.local.json` allows one clone command only, by its exact text, with the destination `.runizer/local/try/aac`. The agent of T1 sees only its task. With another folder name the clone needs an approval that nobody gives, the agent may not try again another way, and it hands back as if the repository could not be reached: nothing is copied. The rest of the design holds on the project as it is (tried today: head 29d6e17, the blob id and the 37-document pin as written, same content after import and export, no error from the official tool run from the copy folder, five plateaus drawn with no problem). Right when T1 gives the command word for word, `git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/local/try/aac`, and says that the node script itself computes the blob id (`git hash-object` needs an approval, E85). (planning, T1 (1); .claude/settings.local.json:1)
- L144, review-plan: passed
- L146, verification: passed
  - F6, noted: The design asked that the two lines of `src/test/CLAUDE.md` on the official copy say architectures and timeline, and the file is unchanged. Line 65 still says that the folder holds the official CALM architecture examples. Someone renewing the copy from this rule could look for architectures only; the pinned counts and `PROVENANCE.md` would show the gap, hence noted. Right when line 65 names the timeline too (src/test/CLAUDE.md:65)
  - F7, noted: In the editor test, the `assert.deepEqual` on the plateau list is inside the success callback of `openLayered(...).then`, whose error callback does not catch it. If the timeline's plateaus are wrong or its workspace does not load, the loop stops there: the later documents are not opened, and the message shows the plateau list without the document's name or the loading problem, against the comment that every workspace is opened before the test fails. The test still fails. Right when this mismatch is pushed to `problems` with what `problemsOf` says (src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js:118)
  - F8, noted: K61 holds as D121 reads it, with the tool run beside the start's detail files. The export folder alone does not hold them: after importing and exporting the official timeline, `validate -a out/calm-3.architecture.json` run from the project root exits 1 with `Could not load detailed-architecture 'calm-hub-detail.architecture.json'`, and the export printed no warning. An architect could take this for a faulty export. The design already lists it among its other needs. Right when the manual or a warning says that the named detail files must be put beside the export (src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java:2795)
- L147, retrospective: refused by the script
  - fields.operations.0.why: Too big: expected string to have \<=200 characters
- L149, review-knowledge: passed
  - F9, noted: `calm validate looks for a relative details.detailed-architecture from its working folder` is true for the nodes of an architecture, not for the moments of a timeline, which use the same key: with `--timeline` the tool loads none of them (tried: `calm.timeline.json` judged from a folder holding no file, exit 0). An agent could take a timeline with no error, judged from that folder, to cover the architectures it names. Right when the sentence says a node's `details.detailed-architecture`, or adds that `--timeline` loads no architecture, so each is judged on its own. (P2, text, first sentence)

## Knowledge

- `operational/errors-of-the-calm-round-trip-test-finds-no-error-when-the`: corrected, This run changed `CalmTool.errors`: it now takes the folder to run in and judges `timeline.json` as a timeline. The item said two parameters, always `-a`.
- `operational/the-official-calm-tool-reads-a-relative-detail-file-from-the`: added
- `operational/the-calm-tool-fetches-from-calm-finos-org-the-patterns-that`: seen again

## Met on the way, not done when it was said

- The export folder lacks the files that nodes name by a relative path: The export writes a relative `detailed-architecture` as it was (the official `calm-3`, `calm-4` and `calm-5` name `calm-hub-detail.architecture.json` or `calm-hub-5-detail.architecture.json`) and does not put that file beside the export, and no warning says so. The official tool accepts the export when run from a folder that holds the file, and reports `Could not load detailed-architecture` when run from one that does not. An architect who runs it from the export folder would meet that error until they copy the files there (supposed from the runs from other folders, not run from the export folder itself). (`runizer start needs/20270101-the-export-folder-lacks-the-files-that-n-2cb1.md`)
- The official tool reports errors when run in the export folder of a document that names a detail file: The export writes no detail file and says nothing of it. Measured on the official timeline: run from the export folder, the tool reports on the exported `calm-3`, `calm-4` and `calm-5` `Could not load detailed-architecture`, until the detail files are put beside them. The names are given back as they were, and D121 set aside copying the files. An architect could still take these errors for a fault of the export: a sentence in the manual, or a `warning:` line, could say so. (`runizer start needs/20270101-the-official-tool-reports-errors-when-ru-d872.md`)
- `src/test/CLAUDE.md` will speak of architecture examples only: The design asks that its two lines on the official copy say architectures and timeline. It is a file that sets up an agent, so no task may edit it. After the run, its line `holds the official CALM architecture examples` will not mention the timeline: a person can add it by hand. (`runizer start needs/20270101-src-test-claude-md-will-speak-of-archite-2419.md`)
- The official tool reports an error on the export of a document that names a detail file: The export writes no detail file and gives no warning about it. Seen with the official `calm-3.json`: imported and exported, the export folder holds only `architecture.json` and `.archicode-calm.json`, and the official tool, run where no detail file is, reports `Could not load detailed-architecture 'calm-hub-detail.architecture.json'`. An architect can take this for a faulty export. A sentence in the manual, or a `warning:` line, could say that the named files must be put beside the export. (`runizer start needs/20270101-the-official-tool-reports-an-error-on-th-0e25.md`)
- `src/test/CLAUDE.md` says that the official copy holds architectures only: Its line on `src/test/resources/calm/official/` says that the folder holds the official CALM architecture examples. It now also holds the official timeline, `calm/architecture/calm.timeline.json`, and `PROVENANCE.md` there gives the rule by which a timeline is taken. Someone renewing the copy from that line alone could look for architectures only. (`runizer start needs/20270101-src-test-claude-md-says-that-the-officia-742b.md`)

## Also

- L140: 2 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `target/kernel/cargo/wasm32-unknown-unknown/release/libviewpoint_kernel.d`, `target/kernel/cargo/wasm32-unknown-unknown/release/viewpoint_kernel.d`
- L145: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L145`
- L145: 14645 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L139 | needs | 5 min 5 s | 3,614,291 | 36,211 |
| L140 | design | 6 min 25 s | 3,089,068 | 41,365 |
| L141 | planning | 113 s | 1,083,581 | 18,644 |
| L142 | review-plan | 4 min 0 s | 2,681,490 | 32,265 |
| L143 | planning | 33 s | 202,789 | 5,758 |
| L144 | review-plan | 55 s | 580,193 | 8,231 |
| L145 | T1, task | 19 min 28 s | 4,788,502 | 26,562 |
| P98 | T1, `shouldGiveBackEveryOfficialExample`, seen to pass | 2 min 15 s | | |
| P99 | T1, `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem`, seen to pass | 44 s | | |
| P100 | T1, `the editor opens the workspace of every official CALM example`, seen to pass | 5.9 s | | |
| P101 | T1, `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens`, seen to pass | 47 s | | |
| P102 | all the tests: 6110 passed, 0 failed | 24 min 16 s | | |
| P103 | the command of C13, as announced | 0.0 s | | |
| L146 | verification | 97 s | 1,283,005 | 13,440 |
| L147 | retrospective | 101 s | 1,064,711 | 15,671 |
| L148 | retrospective | 49 s | 653,821 | 7,073 |
| L149 | review-knowledge | 82 s | 942,539 | 11,783 |
| P104 | the command of P1, as announced | 1.1 s | | |
| P105 | the command of P2, as announced | 0.9 s | | |
| P106 | the command of P3, as announced | 1.2 s | | |

- T1: 23 min 19 s; 4,788,502 tokens read, 26,562 written

In all: 71 min 59 s; 19,983,990 tokens read, 217,003 written.

## What this version does not do

An agent that gives no result, or a wrong form, is asked once more. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
