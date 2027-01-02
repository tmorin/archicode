# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r07`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

Each official CALM 1.4 timeline example, copied unchanged with its architectures at the commit of r02, under the same licence and provenance, imports, opens in the editor with no mistake, and exports saying the same thing, accepted by the official tool (in the sense of D5 for one it refuses at the start). What the mapping had not foreseen is fixed. If the repository publishes no such timeline at that commit, the provenance says so. If the repository cannot be reached, the run says so and hands back: no document written by hand takes the place of an official one.

- **C5.** Each official example of CALM, copied unchanged into the project with its licence, is imported and then exported with a result that says the same thing as at the start and that the official tool accepts
  - from N3, E13, E22, D4, D5
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
- **C16.** The editor opens with no mistake the workspace that the import writes from each official example
  - from N1, E33, D4
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`

## Functional requirements

- **FR24.** The copy of the official examples holds `calm/architecture/calm.timeline.json`, byte for byte from commit 29d6e17, at its path in the repository, under the `LICENSE` and `NOTICE` already there, and listed with its blob id in the provenance
  - from C5
- **FR25.** The provenance says by which rule a timeline is taken (a `.json` file with a top-level `moments` list, under no folder of tests or fixtures, that is a CALM 1.4 document) and no longer lists the official timeline as left out
  - from C5
- **FR26.** The official timeline, imported and exported, says the same thing as at the start: the timeline and the architecture of each of its five moments
  - from C5
- **FR27.** The official tool accepts the exported timeline and each of its five architectures with no error
  - from C5, D121
- **FR28.** Each official architecture that names a detail file is judged, at the start and after export, from a folder that holds that file
  - from C5, D121
- **FR29.** The editor opens the workspace that the import writes from the official timeline with no mistake, in each of its five plateaus
  - from C16, D122

## Non-functional requirements

None is written.

## Checks

- **K61.** Imported and then exported, do the official timeline with its five architectures and each of the 36 architectures say the same as at the start, and does the official tool, run where the detail files they name are, accept the export (with no error for the timeline, its architectures and each start it accepts there; with no error beyond the start's otherwise)?
  - from C5, FR26, FR27, FR28
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
- **K62.** Does the copy hold the official timeline at `calm/architecture/calm.timeline.json` beside the 36 architectures, each file with the blob id that the provenance lists for it, and no file more?
  - from C5, FR24
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldHoldTheOfficialExamplesAsTheProvenanceListsThem`
- **K63.** Does the provenance give the rule by which a timeline is taken, and no longer name `calm.timeline.json` among what is left out?
  - from FR25
  - seen by a reading of src/test/resources/calm/official/PROVENANCE.md: a rule and a list of what is left out are written in prose
- **K64.** Beside the 36 workspaces of the architectures, does the editor open the workspace of the official timeline and draw each of its plateaus `baseline`, `calm-2`, `calm-3`, `calm-4` and `calm-5` with no mistake?
  - from C16, FR29
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`
- **K65.** Is the stored workspace that the editor test opens for the official timeline, plateaus included, what the command writes from the copied timeline?
  - from FR29
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens`

## Left out

- **X8.** The timelines of the test fixtures of the official repository, its draft schemas and the timeline extracts written in its documentation pages are not copied
  - they are not documents published as examples

## Chosen, not confirmed

- **D121.** Where an official document names a detail architecture by a relative path, the official tool judges it from a folder that holds that file, the start and the export from the same folder: for the timeline, a folder with the documents it leads to; for an architecture, the folder of its copy. A start that the tool accepts there asks for an export with no error there
  - from C5, N3, E87, E88, E89
  - set aside: judging from the project root as today: D5 would tolerate, on an example the tool accepts in its own folder, errors that come only from where it is run
  - set aside: having the export copy the files that nodes name: the import does not read them, and the need asks that what CALM holds be given back
- **D122.** The editor opens the workspace of a timeline with no mistake when each of its plateaus, once drawn, has none
  - from C16, N1, E90
  - set aside: looking only at the plateau the page opens first: four of the five architectures would not be looked at

## Facts

- **E85.** The official repository publishes one CALM timeline as an example at the commit of r02: `calm/architecture/calm.timeline.json`. It names release 1.2 and five moments (`calm-1.json` to `calm-4.json` and `calm-5.architecture.json`). Those five architectures and the two detail architectures they name are already in the copy. It could be fetched today, and the head read in `.git/shallow` of the clone is still 29d6e17. A search of the clone's JSON and YAML files for a `moments` key found, besides it, only three files under `cli/test_fixtures` and a draft schema (`calm/draft/2026-03/meta/timeline.json`, where `moments` is an object). The blob id of the timeline was not computed: `git hash-object` needed an approval
  - command:git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/loc…, repo:src/test/resources/calm/official/PROVENANCE.md “- Commit: `29d6e17086ecd98952d7cc9c879a38c00d78a57f`”, repo:src/test/resources/calm/official/PROVENANCE.md “- `calm/architecture/calm.timeline.json`: a timeline, not an architecture. The architectures it names are copied.”
- **E86.** The application built today already imports the official timeline (15 elements, 19 relationships, with warnings) and exports it with no warning. The timeline, `$schema` and architecture file names aside, and the five architectures say the same as at the start (D2, D3). Nothing the mapping had not foreseen was seen
  - command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/aac/calm/archite…, command:node .runizer/local/try/cmp.js .runizer/local/try/aac/calm/architecture/calm.timeline.json .…
- **E87.** Run from a folder that holds the timeline, its five architectures and the two detail architectures, the official tool accepts the start and the export with no error and no warning: the timeline and each of the five architectures, on both sides. So the timeline is a CALM 1.4 document in the sense of D4, and is not one the tool refuses at the start
  - command:node .runizer/local/try/judge.js
- **E88.** The official tool reads a relative `detailed-architecture` from its working folder, not from the folder of the document. Run from the project root, as the test of the examples runs it, it reports an error on the official `calm-3.json` as it stands. Seven of the 36 copied architectures name such a file (`calm-3`, `calm-4`, `calm-5` and four of `qcon`), and the test then tolerates that error on their export too
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a src/test/resources/calm/official…, repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “val asItStands = tool.errors(example, report);”
- **E89.** Judged each from its own folder, `calm-3`, `calm-4` and `calm-5` have no error at the start nor after import and export. The four `qcon` documents that name a detail file give no report at the start here: the tool fetches from calm.finos.org, which the proxy refused (seen, as the knowledge item on that host says). Their comparison under the 1.4 `$schema` from their own folder was not measured
  - command:node .runizer/local/try/details.js
- **E90.** In the editor harness the workspace imported from the official timeline opens with no mistake with each of its five plateaus drawn, and the command line loads the plateau `calm-5`
  - command:node .runizer/local/try/draw.js .runizer/local/try/ws
- **E91.** The four tests that prove C5 and C16 take each `.json` file of the copy for an architecture and count 36, and the provenance lists the timeline as left out. Each of these tests has to change on purpose with the copy, and still proves the same criterion
  - repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “assertEquals(36, examples.size());”, repo:src/test/java/io/morin/archicode/cli/CalmImportTest.java “assertEquals(36, documents.size());”, repo:src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js “assert.equal(workspaces.length, 36);”
