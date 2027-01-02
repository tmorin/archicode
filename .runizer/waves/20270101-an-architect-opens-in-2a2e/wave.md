# An architect opens in ArchiCode an architecture written in CALM, without…
**Closed, objective reached.**

**Left out of the need:** X1, A button in the editor to import CALM; X2, Checking or enforcing CALM controls and flows in ArchiCode: they are kept and given back only; X3, Importing into an existing workspace, or bringing a later version of a CALM document into a workspace already imported; X4, CALM patterns, standards, control or flow files on their own, and documents that are not CALM 1.4 architectures or timelines; what a document only names by URL is not fetched and is kept as the URL; X5, Drawing or editing interfaces, controls and flows in ArchiCode as anything other than tags.

Wave `20270101-an-architect-opens-in-2a2e`, profile LOW, with claude-code. It looked at `main` at 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1. On the branch `runizer/20270101-an-architect-opens-in-2a2e`: the commits of 7 runs, then that of the closing.

## What was asked

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What must be true at the end

- C1, **confirmed**. After `import calm` of an architecture, the new workspace loads with the command line and holds each CALM node as an element with its name, its description and its `node-type` as its kind or `type`, each `composed-of`, `deployed-in` and `connects` that the model of ArchiCode can hold as a nesting, a hosted application or a relationship, each `interacts` that it can hold as a relationship from the element of the actor to each node named, and what ArchiCode has no place for in tags of its manifests
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; and comes from E6, E7, E8, E9, E27, E28, D1
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
  - before: no such test; `import calm` is a usage error (E1); not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K1 yes, K3 yes
  - at the end: the script saw it pass, among all the tests
- C2, **confirmed**. After `import calm` of a timeline with its architectures, the workspace has a plateau for each moment, and the elements and links of each plateau are those of the architecture of that moment, without what only another moment has
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; and comes from E11, E12, D1
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
  - before: no such test; `import calm` is a usage error (E1); not yet, the script saw no test of this name pass
  - promised by [r04](runs/r04/result.md), done: K26 yes, K27 yes, K29 yes, K35 yes
  - at the end: the script saw it pass, among all the tests
- C3, **confirmed**. An architecture imported and then exported by `export calm`, from the workspace alone, is accepted by the official tool and says the same thing as at the start, when it holds interfaces, controls, flows, adrs, details, protocols and metadata, `interacts` and `options` relationships, a node both `composed-of` one node and `deployed-in` another, and `unique-id`s with dots or slashes
  - asked by: N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from E2, E3, E4, E9, E10, E14, E18, D2
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
  - before: no such test and no import; a workspace written by hand exports new identifiers and leaves these values under `metadata.tags` (E17); not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K2 yes, K3 yes, K4 yes, K5 yes, K6 yes
  - at the end: the script saw it pass, among all the tests
- C4, **confirmed**. A timeline imported with its architectures and then exported gives a timeline and one architecture for each moment that the official tool accepts and that say the same thing as at the start: `unique-id`s, order of the moments, predecessors or their absence, current moment, decisions, dates, adrs, metadata and the content of each architecture
  - asked by: N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from E7, E11, E12, E20, E23, D2, D3
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
  - before: no such test and no import; the timeline of the export is built from the plateaus alone (E20); not yet, the script saw no test of this name pass
  - promised by [r04](runs/r04/result.md), done: K27 yes, K28 yes, K35 yes
  - at the end: the script saw it pass, among all the tests
- C5, **confirmed**. Each official example of CALM, copied unchanged into the project with its licence, is imported and then exported with a result that says the same thing as at the start and that the official tool accepts
  - asked by: N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from E13, E22, D4, D5
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
  - before: no such test, no import and no copy of an official example in the project (E22); not yet, the script saw no test of this name pass
  - promised by [r02](runs/r02/result.md), done: K56 yes, K57 yes, K58 yes
  - promised by [r07](runs/r07/result.md), done: K61 yes, K62 yes, K63 yes
  - at the end: the script saw it pass, among all the tests
- C6, **confirmed**. After the architect changes a description and adds a relationship in a workspace imported from an architecture or a timeline and already exported, a new `export calm` into the same folder succeeds and shows both changes, with the rest as before
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; and comes from E4, E21, E30
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
  - before: no such test and no import; not yet, the script saw no test of this name pass
  - promised by [r03](runs/r03/result.md), done: K18 yes, K20 yes, K21 yes, K23 yes
  - promised by [r06](runs/r06/result.md), done: K46 yes, K48 yes, K50 yes, K52 yes
  - at the end: the script saw it pass, among all the tests
- C7, **confirmed**. `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name
  - asked by: N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; N4 “What is weakened or lost is always told to the user, in both directions.”; and comes from E6, E8, E9, E16, D14
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
  - before: no such test and no import; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K9 yes
  - promised by [r04](runs/r04/result.md), done: K30 yes, K36 yes
  - promised by [r05](runs/r05/result.md), done: K42 yes, K44 yes
  - at the end: the script saw it pass, among all the tests
- C8, **confirmed**. The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`
  - asked by: N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; N4 “What is weakened or lost is always told to the user, in both directions.”; and comes from E5, D6
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
  - before: no such test; the export writes every tag as metadata and says so (E3); not yet, the script saw no test of this name pass
  - promised by [r03](runs/r03/result.md), done: K19 yes, K20 yes, K21 yes, K22 yes, K23 yes, K24 yes
  - promised by [r04](runs/r04/result.md), done: K31 yes
  - promised by [r05](runs/r05/result.md), done: K38 yes, K39 yes, K43 yes
  - promised by [r06](runs/r06/result.md), done: K47 yes, K48 yes, K49 yes, K50 yes, K51 yes, K52 yes, K53 yes, K54 yes, K55 yes
  - at the end: the script saw it pass, among all the tests
- C9, **confirmed**. A mistake of the author (a file that is no CALM architecture or timeline, a moment whose architecture is in no local file, an output folder that is not empty, a kept value broken by hand before an export) is `error:` lines with exit 1, no stack trace and nothing written, and no `unique-id` or file reference makes the import write outside its output folder
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; and comes from E10, E16, D1, D7
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
  - before: no such test; `import calm` is a usage error with exit 2 (E1); not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K10 yes, K11 yes
  - promised by [r04](runs/r04/result.md), done: K32 yes, K34 yes, K36 yes
  - at the end: the script saw it pass, among all the tests
- C10, **confirmed**. A workspace that no import wrote exports as it does today, also when its tags are named like fields of CALM (`interfaces`, `controls`, `flows`, `adrs`, `protocol`, `metadata`): they stay under `metadata.tags`
  - asked by: N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; and comes from E3, E4
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
  - before: true, to be kept; no such test yet; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K12 yes
  - at the end: the script saw it pass, among all the tests
- C11, **confirmed**. `export calm -o` into the folder of the files that were imported refuses to write over them
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; and comes from E21
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
  - before: no such test and no import; hand-written documents with other identifiers are refused today, to be kept; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K7 yes, K8 yes, K17 yes
  - promised by [r04](runs/r04/result.md), done: K33 yes
  - at the end: the script saw it pass, among all the tests
- C12, **confirmed**. A tag added in the editor to an imported relationship is saved with every kept value unchanged
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; N4 “What is weakened or lost is always told to the user, in both directions.”; and comes from E15
  - to be seen by the test `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
  - before: no such test; the editor splits the tags of a relationship at every comma when they are edited (E15); not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K13 yes
  - at the end: the script saw it pass, among all the tests
- C13, **confirmed**. ArchiCode has the same kinds of manifest and of element as at the start
  - asked by: N5 “It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.”
  - to be seen by the command `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json`
  - before: true, to be kept; **already true**, the script saw this test pass
  - promised by [r01](runs/r01/result.md), done: K14 yes
  - promised by [r04](runs/r04/result.md), done: K37 yes
  - at the end: the script ran the command git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json, and saw it give what was announced
- C14, **confirmed**. The packaged application, as users get it, imports a CALM architecture and exports the workspace it wrote
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from D1
  - to be seen by the test `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
  - before: no such test and no import; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K15 yes
  - at the end: the script saw it pass, among all the tests
- C15, **confirmed**. In an imported timeline, `diff` between two moments whose architectures say the same of the whole document names as changed no element and no link whose node or relationship is the same in both
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; and comes from E12, E29, D13
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
  - before: no such test and no import; not yet, the script saw no test of this name pass
  - promised by [r04](runs/r04/result.md), done: K26 yes, K29 yes
  - promised by [r05](runs/r05/result.md), done: K41 yes
  - at the end: the script saw it pass, among all the tests
- C16, **confirmed**. The editor opens with no mistake the workspace that the import writes from each official example
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; and comes from E33, D4
  - to be seen by the test `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`
  - before: no such test, no import and no official example in the project (E22); not yet, the script saw no test of this name pass
  - promised by [r02](runs/r02/result.md), done: K59 yes, K60 yes
  - promised by [r07](runs/r07/result.md), done: K64 yes, K65 yes
  - at the end: the script saw it pass, among all the tests
- C17, **confirmed**. A timeline in which a node leaves and comes back in a later moment, or moves to another holder and back, is imported into a workspace that loads and is exported saying the same thing as at the start
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from E26, D2, D14
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereANodeComesBackOrMoves`
  - before: no such test and no import; a reference declared again over a plateau that removed it does not load (E26); not yet, the script saw no test of this name pass
  - promised by [r05](runs/r05/result.md), done: K38 yes, K39 yes, K40 yes
  - at the end: the script saw it pass, among all the tests
- C18, **confirmed**. A timeline that names its architectures by URL is imported from local files through a mapping, and its export names each of them by the same URL
  - asked by: N1 “An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace.”; N2 “What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM.”; N3 “So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too.”; and comes from E31, D7, D15
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
  - before: no such test and no import; the export names only the files it writes (E20, E30); not yet, the script saw no test of this name pass
  - promised by [r04](runs/r04/result.md), done: K27 yes, K28 yes, K36 yes
  - at the end: the script saw it pass, among all the tests

## Not proven by a test, in the runs done

- [r01](runs/r01/result.md): K17 is read by an agent, not by a test: Does the manual say what `import calm` reads and refuses, a document with no node included, and is what it says about the files an export writes over still true for an imported workspace, a folder that another workspace exported included?
- [r03](runs/r03/result.md): K25 is read by an agent, not by a test: Does the manual's section on `export calm` give every new warning line and say what a new export of a changed imported workspace leaves out?
- [r04](runs/r04/result.md): K36 is read by an agent, not by a test: Does the section on `import calm` give the timeline command with the mapping option, its warning lines and its refusals, including the `baseline` architecture with no node and a node that moves or comes back, and no longer say that a timeline is not imported?
- [r05](runs/r05/result.md): K44 is read by an agent, not by a test: Do the sections on `import calm` and the command reference of the manual say what FR23 asks of them, with no sentence left that announces the refusal?
- [r06](runs/r06/result.md): K55 is read by an agent, not by a test: Does the manual say what a changed imported timeline keeps and loses, give each new `warning:` line as the program writes it, state the limit of a host at the top, and no longer say that an added plateau or a removed holder is silent?
- [r02](runs/r02/result.md): K58 is read by an agent, not by a test: Does `PROVENANCE.md` name the repository, the commit and the licence, and give for each thing left out a reason that is true of it, none being that it was hard?
- [r07](runs/r07/result.md): K63 is read by an agent, not by a test: Does the provenance give the rule by which a timeline is taken, and no longer name `calm.timeline.json` among what is left out?

## Time of the tests

All the tests: about 9 min 18 s before, 26 min 31 s now; 53 names more.

Slowest tests: `shouldGiveBackEveryOfficialExample`, 2 min 15 s; `shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine`, 86 s; `shouldWriteOnlyWhatTheOfficialToolAccepts`, 59 s.

## To try by hand

- Your own CALM documents, which no test covers. Build with `./mvnw package`; below, `archicode` is `java -jar target/quarkus-app/quarkus-run.jar`, and `calm` is `node node_modules/@finos/calm-cli/dist/index.js` (after `npm ci`), both run from the root of the project. Run `archicode import calm <your file> --output <empty folder>` (for a timeline that names URLs, add `--url-to-local-file-mapping <json>`), then `archicode -w <that folder>/.archicode.yaml export calm`. You should see `warning:` lines at the import for what is only kept in tags or written another way, no `warning:` at the export of a valid document, and in `<that folder>/views-calm/` your nodes, relationships, interfaces, controls and flows back in their places (the order of keys, nodes and relationships may differ, and `$schema` is the CALM 1.4 one). `calm validate -a <architecture>`, or `calm validate --timeline <timeline>`, should say of the export what it says of your file; if your file names detail files by a relative path, run it from the folder that holds them
- In the editor: import `src/test/resources/calm/official/docs/docs/tutorials/intermediate/architectures/ecommerce-platform-flows.calm.json` into an empty folder, run `archicode editor serve -w <that folder>/.archicode.yaml` and open the address it prints. Choose Elements, then Admin, then Edit; at the end of the tags field of its relationship type `, reviewed=yes`, choose Save all changes, then Export as CALM. The report says `tags` kept only as metadata in CALM: 1, and in `views-calm/architecture.json` the relationship `admin-to-gateway` is still an `interacts`, with `reviewed` under `metadata.tags`. Judge also whether the `calm.` tags, shown as JSON text, are acceptable to read in the editor
- Change, then export again: import `src/test/resources/calm/official/docs/static/calm-example/trading-system.architecture.json` into an empty folder and export it. In `manifests/application/trader.yaml` change the description and, under `relationships`, add `- destination: "user-directory"` with `label: "Added by hand"`. In `manifests/application/trading-system.web-gui.yaml` remove the whole relationship to `trading-system.security-master`. Export again: two `warning:` lines say that `web-gui-security-master` is left out of a transition of the flows `bootstrap-security-master-flow` and `submit-trade-flow`, and `views-calm/architecture.json` holds the new description and the new relationship. `calm validate -a` reports two errors about `example.com`, a host the tool does not allow, as it does on the original file
- A timeline: import `src/test/resources/calm/official/calm/architecture/calm.timeline.json` into an empty folder. `archicode -w <that folder>/.archicode.yaml plateau list` shows baseline and calm-2 to calm-5 with the names of the moments; `archicode -w <that folder>/.archicode.yaml diff --plateau calm-4 --against calm-3` shows CalmStudio and its link removed. Export, then `calm validate --timeline <that folder>/views-calm/timeline.json` says `No issues found`
- Mistakes, after the timeline above: `archicode import calm <that folder>/views-calm/timeline.json --output <second folder>`, then run the same command again: one `error:` line says the folder is not empty. `archicode import calm package.json --output <third folder>` says it has no `nodes` list and writes nothing. `archicode -w <second folder>/.archicode.yaml export calm -o <full path of <that folder>/views-calm>` refuses with one `error:` line for each file it would write over, and leaves them as they were

## Why it was so when the work began

- U1. Nothing in ArchiCode reads CALM, so neither an architecture nor a timeline can become a workspace: the only readers of `import` are for Structurizr and LikeC4
- U2. The export makes CALM from the ArchiCode model alone: it chooses the identifiers and the shape itself and reads no tag as a CALM field, so what a workspace keeps for CALM does not go back to its place, even once it is there

## The way chosen

- O1, set aside. Do nothing. Leaves C1 to C9, C12 and C14 to C18 false: an architect still has to write by hand in ArchiCode what CALM already says
- O2, set aside. Import only: `import calm` writes the model and keeps the rest in tags, and the export stays as it is. Makes C1, C2, C7, C12, C14, C15, C16 and most of C9 reachable, and leaves C3 to C6, C8, C17 and C18 false
- O3, set aside. Keep the imported CALM files whole in the workspace, with only each `unique-id` in a tag, and have the export lay the model over these copies
- O4, **chosen**. Import and overlay: `import calm` writes what the model has a place for as elements, links and plateaus, and everything else as `calm.` tags; `export calm` builds from the model as today and, for what carries these tags, puts each kept value back in its place. Can make C1 to C12 and C14 to C18 true (C15 read as D10 says), C13 staying true
- O5, set aside. With what exists: a template bundle for the official tool's `calm template` command writes the ArchiCode manifests from a CALM document, and only the export changes in ArchiCode

## The runs, in order

A run is one piece of work, whose result can be checked on its own. A light one is coded at once; a full one is designed and cut into tasks first. C1, C2… are said above.

- r01. `archicode import calm <architecture> --output <folder>` writes a workspace from which `export calm` alone gives back an architecture that says the same thing (D2), accepted by the official tool, with no `warning:` on an unchanged import of a valid document. A second export into the same folder succeeds and the imported file is never written over. The import tells what it keeps only in tags, writes another way or drops. A mistake, a kept value broken by hand included, is `error:` lines with nothing written. A tag added in the editor to an imported relationship keeps every kept value. The packaged application imports and exports, a workspace that no import wrote exports as today, and the manual and the guide name the command. A document with values of the whole architecture to keep and no node (D10) gets an `error:` line that says why, and the manual names this case. Not in this run: timelines (one `error:` line until r04), edits of the imported model (r03) and the official examples (r02, r07).
  - Done. See [r01](runs/r01/result.md).
  - its commit: feat: import a CALM 1.4 architecture into a new workspace
  - for C1, C3, C7, C9, C10, C11, C12, C13, C14
  - full: a new command and a format of data (`calm.` tags, record of the exported files), more than five files
- r03. After the architect changes a workspace imported from an architecture (a description, a new relationship, a removed element or relationship) and exports again into the same folder, the export succeeds, shows the changes with the rest as before, and stays accepted by the official tool. A `warning:` names each thing it cannot put back, such as a flow that names a removed relationship or values gone with the element that held them, and nothing that it did put back (D6, D10). Imported timelines, and a first plateau added to an imported architecture, are r06's.
  - Done. See [r03](runs/r03/result.md).
  - its commit: feat: export a changed CALM import again and say what is left out
  - for C6, C8
  - full: the answer of the export changes (what it writes and warns of), and it writes over earlier files
  - after r01: it edits and exports again what r01 imports
- r04. `import calm` of a timeline with its architectures, named by relative paths or by URLs through `--url-to-local-file-mapping`, writes a plateau for each moment. `export calm` gives back a timeline and architectures that say the same thing, with the same URLs, accepted by the official tool; a second export succeeds and no imported file is written over. An unchanged import of a valid timeline exports with no `warning:`: today's warnings about plateaus with no description do not appear for imported plateaus. Of C8, only this unchanged case is asked here; edits are r06's. `baseline` is the moment with no predecessor, or the first of the array when none has one (D10's `first architecture` is that one too), and a test lists it second. With values to keep and no node in that architecture, an `error:` line says why, and the manual names the case. `diff` of a moment against one it stands on names as changed only what the two architectures change (C15 is read in this direction). Until r05, a timeline in which a node moves or comes back is one `error:` line.
  - Done. See [r04](runs/r04/result.md).
  - its commit: feat: import a CALM timeline as plateaus and export it again
  - for C2, C4, C7, C8, C9, C11, C13, C15, C18
  - full: a format of data, a new option of the command, more than five files
  - after r01: each moment is imported and exported as an architecture, with the same kept tags and record of files
  - after r03: both change the export, its service, the round trip test and the manual
- r05. A timeline in which a node leaves and comes back, or moves to another holder and back, is imported into a workspace that loads and is exported saying the same thing, accepted by the official tool; the import says when a later plateau holds the node under another reference (D14). An unchanged import of such a valid timeline exports with no `warning:`. `diff` against a moment that a plateau stands on names no change that the architectures lack. In the other direction, or between alternative moments, it can after a move, as for any moved element: C15 is not asked there, and the manual and an import warning say so. The tests use timelines written for them: nothing here needs the official repository.
  - Done. See [r05](runs/r05/result.md).
  - its commit: feat: import a CALM timeline in which a node moves or comes back
  - for C7, C8, C15, C17
  - full: a format of data (other element ids and `replaces` in the plateaus), more than five files
  - after r04: it extends the import of timelines and changes the same files
- r06. After the architect changes an imported timeline and exports again into the same folder, the export succeeds, shows the change, stays accepted by the official tool and warns of what it cannot put back. Once a plateau is added or re-parented, each moment but that of `baseline` names the predecessor of its plateau, with a warning (D11); a test adds a plateau to an imported timeline with no predecessor and validates the export. A date edited on an imported plateau does not give a refused timeline either: the dated moments are put back in date order, with a warning (D11 does not name this case, and the official tool refuses `moments-must-be-sorted-by-valid-from`). An imported architecture that gets its first plateau exports into the same folder as a timeline with one architecture for each plateau: a test shows that the added plateau's architecture keeps the values of the whole document and of `composed-of` and `deployed-in` (D11), that the official tool accepts the result, and that the warnings name what is lost and nothing else (D6).
  - Done. See [r06](runs/r06/result.md). What it made is kept in refs/runizer/20270101-an-architect-opens-in-2a2e/r06.
  - its commit: feat: keep an imported CALM timeline when its plateaus change
  - for C6, C8
  - full: the answer of the export changes (predecessors, order of the moments, warnings)
  - after r03: it applies to each moment the rules for what cannot be put back
  - after r04: it edits and exports again what r04 imports
  - after r05: both change the export and the round trip test
- r02. Each official CALM 1.4 architecture example, copied unchanged from finos/architecture-as-code at one commit with its licence and a provenance that lists what is left out and why (D4), imports, opens in the editor with no mistake, and exports saying the same thing, accepted by the official tool (in the sense of D5 for one it refuses at the start). What the mapping had not foreseen is fixed. The copy is a read-only fetch, into the folder for tries first. If the repository cannot be reached, the run says so and hands back: no document written by hand takes the place of an official one. Timeline examples are r07's.
  - Done. See [r02](runs/r02/result.md).
  - its commit: test: import and export every official CALM architecture example
  - for C5, C16
  - full: more than five files: third-party documents enter the repository under their licence
  - after r06: it may fix the same importer, export and round trip test; it comes after the other runs so that a fetch that fails blocks none of them
- r07. Each official CALM 1.4 timeline example, copied unchanged with its architectures at the commit of r02, under the same licence and provenance, imports, opens in the editor with no mistake, and exports saying the same thing, accepted by the official tool (in the sense of D5 for one it refuses at the start). What the mapping had not foreseen is fixed. If the repository publishes no such timeline at that commit, the provenance says so. If the repository cannot be reached, the run says so and hands back: no document written by hand takes the place of an official one.
  - Done. See [r07](runs/r07/result.md).
  - its commit: test: import and export the official CALM timeline example
  - for C5, C16
  - full: third-party documents enter the repository under their licence, possibly more than five files
  - after r02: the timelines are copied at its commit, under its licence and provenance, and checked by the same tests
  - after r05: an official timeline may move a node or bring one back

## Around the change, asked by nobody

- Those who already export a hand-written workspace, and write CALM rules that name its identifiers, must see no change, even if their tags are named like CALM fields.: C10
- The architect's own CALM files could be written over by an export, which cannot be undone.: C11, C9
- Documents written by others come in: their texts must not become paths outside the output folder, and the import must not go to the network for the URLs they name.: C9, X4, C18
- An architect who edits the imported workspace in the editor could cut the kept values without knowing it.: C12
- An architect who compares two moments of an imported timeline must not be told of changes that the architectures do not have.: C15
- ArchiCode's plateaus cannot declare a reference again over the plateau that holds it, which a timeline where a node comes back or moves would need.: E26, C17
- The existing Export as CALM button of the served editor also exports imported workspaces.: E24, C6
- Those who download the binary must have the command too, not only those who run the classes in tests.: C14
- The official examples are the work and data of others, enter the repository under their licence, are not there yet, and must open in the editor as every shipped file does.: E22, C5, C16
- Those who read the manual and the guide must find the new command there.: E25

## Refused on the way, and noted by the readers

- L3, objective: refused by the script
  - fields.around.2.by: D7 is not a criterion (C), a fact (E) or an exclusion (X)
  - fields.around.6.by: D4 is not a criterion (C), a fact (E) or an exclusion (X)
- L6, review-analysis: **refused**
  - F1, serious: C1 asks the model to hold `composed-of`, `deployed-in` and `connects`, and says nothing of `interacts` or of the node type. ArchiCode has a place for both: a relationship from the actor's element to each node named, and the kind or `type` of an element. An import that leaves every `interacts` in a tag, and the node types too, would pass the criteria, since the round trip (C3) gives them back from the tags. The architect would then open a workspace where actors are linked to nothing and would draw those links again. The need says 'without describing anything twice', and sends to tags only what 'ArchiCode has no place for'. Right when C1 says that each `interacts` the model can hold is a relationship from the actor to each of its nodes, and that each element shows the `node-type` of its node, as its kind or `type`. (objective, C1)
  - F2, serious: The chain of plateaus of D11 cannot bring a reference back. `PlateauTree.redeclared` (PlateauTree.java:699, called at ManifestParser.java:192) refuses a reference declared in a plateau and again in any ancestor, whatever patches lie between, and no patch can add an element (patch.rs:41-43). Tried in the folder for tries: system `x` in `baseline`, removed by the plateau `second`, declared again in `third` over `second`. The load stops with "error: the reference `x` is declared in the plateau `third` (`manifests/a3.yaml`) and again in its ancestor `baseline` (`manifests/a.yaml`)". So a timeline where a node leaves and comes back, or moves to another holder and back, would give a workspace that does not load, and C2 and C4 would be false. Right when D11 says how such a node is written (for example another element id in the later plateau, its `unique-id` kept in the tag, and the user told), or takes the form it set aside (moments forked from an empty `baseline`), and this is tried first. (solution, D11)
  - F3, serious: Nothing says how a timeline that names its architectures by URL is imported. The guide shipped with the official tool says `detailed-architecture` is a 'Fully qualified address/URL' (node\_modules/@finos/calm-cli/dist/calm-ai/tools/moment-creation.md:173, example at 208), and the tool resolves URLs to local files with `--url-to-local-file-mapping` (calm-cli-instructions.md:171-191). D7 forbids fetching, D1 gives the command one file and an output folder, and no statement says which local file stands for a URL. Such a timeline would be refused under C9 even when the user has every architecture. N1 would fail for it, C5 too if an official timeline is written so (none was seen), or the run would invent a matching rule. Right when D1 or D7 says how a URL is matched to a local file (for example the mapping file the official tool takes), and what the export then writes in `detailed-architecture`. (solution, D7 with D1)
  - F4, noted: D10 and D11 put the fields of each moment (`unique-id`, predecessor and the rest) in tags on the first node of its architecture, so these tags differ from one plateau to the next. The comparison counts every tag not named `rendering-*` as a change (compare.rs:285-369). In an imported timeline, `diff`, `gap.md` and the comparison views would call that node `changed` when nothing of it changed. This is the harm D10 gives as its reason against an added element. Right when the moment fields are kept where they make no false change, or this cost is stated in the choice and told to the user by the import. (solution, D10)
  - F5, noted: CLAUDE.md:77 requires every file, example or fixture that the repository ships to be loaded by the command line and by the editor in a test. C5 ships the official examples, and C12 speaks of one imported workspace. An official example whose workspace the editor refuses would pass the criteria. Right when C12, or the plan, opens in the editor the workspace imported from each official example. (objective, C12)
- L9, review-analysis: **refused**
  - F6, serious: D11 writes a move as a `REMOVE` and an addition, with no `replaces`. Tried in the folder for tries: container `y`, hosted by the node `prod.host`, moved from system `a` to `b`. `diff` says `a.y` removed, `b.y` new, and `prod.host` changed (`applications: +b.y -a.y`), although its node and its `deployed-in` are the same in both. A node that returns as `x-2` does the same to its host, between the moments before and after. So C15 is false for a hosted node that moves or returns, which C17 asks to import, and a move reads as a deletion and a creation. The project's way to say a move is `replaces` (src/doc/README.adoc, step 4, 'Say what moved'). With `replaces: ["a.y"]` on the addition, the same trial says `moved` and names no change on the host. `replaces: ["a.x"]` on `x-2` does the same between `baseline` and `third` (against `second` it only warns that the entry is ignored). Right when D11 writes `replaces` on such an addition, and the export does not give it back as `metadata.replaces` on an imported node (it does today, with a warning, which C3 and C8 forbid). (solution, D11)
  - F7, noted: C15 says no element whose node is the same in both moments is named changed. D10 keeps on an element's tags a relationship that the model cannot hold, and each `composed-of` and `deployed-in`, and `diff` counts every tag not named `rendering-*` (compare.rs:364). So when such a relationship is added or differs in a moment, such as a `connects` across the two layers, the element that keeps it is named changed while its own node is the same. That is a real change of the architecture, but C15 as written fails on it. Right when C15 speaks of an element or link whose node or relationship, and what it keeps for other relationships, are the same in both. (objective, C15)
  - F8, noted: Nothing says how the export writes a plateau that the architect adds to an imported timeline whose moments have no predecessor. If the imported moments keep none and the new one gets its `predecessor`, the official tool refuses the timeline (tried: three moments, one with a predecessor, error at `#/then/properties/moments/contains`). D6 promises an accepted export, but C6 and C8 only observe a description, an added and a removed relationship. Right when D10 or D11 says what is written for an added plateau, and a test of the run observes it. (solution, D10 and D11)
- L11, review-analysis: passed
  - F9, noted: D11 keeps the imported order of moments while the plateaus are those imported, and sorts by date only once one is added or re-parented. A date edited on an imported plateau (a horizon the model holds, so the export writes it as `valid-from`) can then fall before one listed earlier. The official tool refuses that: tried `dates.timeline.json`, error `moments-must-be-sorted-by-valid-from`. D6 would be false after such an edit, and neither C6 nor C8 looks at it. Right when dated moments stay in date order after any edit of a date too, or D11 names a changed horizon among the cases that re-order, with a warning. (solution, D11)
  - F10, noted: D11 says `the first is baseline`, then `the moment before it`, which reads as the first of the `moments` array. With predecessors the root need not be first: the schema sets no order, and today's export may list a moment before its predecessor (CalmMapper.java:452-455, dated plateaus). Taken literally, `baseline` would be a moment that has a predecessor, and such a timeline would import wrongly or fail. D10's `first architecture` has the same ambiguity. Right when `baseline` is the moment with no predecessor, or the first of the array when none has one, and a test lists the root second. (solution, D11)
  - F11, noted: C15 speaks of `diff` between any two moments, but `diff` reads `replaces` from the plateau compared only, not from the one it is compared against (compare.rs, rule 6). Tried: baseline against third, where both hold the same nodes under the same `calm.unique-id`, names `a.x`, `a.y` new, `a.x-2`, `a.y-2` removed, and `b.caller` and `prod.host` changed. By the same rule this happens between two alternative moments after a move. This is how ArchiCode compares any moved element, and the default comparison (against the parent) is right. A test of C15 in the other direction could not pass. Right when C15 is read for a moment compared with one it stands on, and the manual or an import warning says so. (objective, C15; solution, D11)
  - F12, noted: D10 refuses a timeline or architecture whose first architecture has fields to keep and no node, such as a greenfield first moment. It may be valid CALM, which the need asks to import; no exclusion records the refusal, and C9 speaks of mistakes of the author. The architect would learn of the limit only from the error. Right when an exclusion or the manual names this case and the `error:` line says why. (solution, D10)
- L13, review-roadmap: **refused**
  - F1, serious: No run asks that an unchanged imported timeline exports with no `warning:` (C8). r01 says it while timelines are still refused. r04 neither says it nor has C8 in `from`, r05 does not either, and r06 is about edits. Today's export warns for every plateau, whatever it holds: `export calm` on src/doc/examples/domain\_plateaus (output to the folder for tries) printed `plateaus with no description, the name is written in its place: 2` and one line per plateau (CalmMapper.java:462-463 and 165-170). r04 could pass its checks while every imported timeline exports with false warnings, so the user is told of losses that did not happen and C8 is not met at the end of the wave. Right when the line of r04, and of the run that imports moves and returns, says that an unchanged import of a valid timeline exports with no `warning:`, with C8 in `from`. (r04, r05)
  - F2, serious: r05 holds two subjects: moves and returns in a timeline (C17, D14), which need no official file, and the official timeline examples (C5, C16), which need r02's copy. Through `after: r02`, the first waits for a fetch from GitHub that was already refused once to this work (`not_observed` of the findings), and on which r02 hands back. r05 would then never start, and a timeline in which a node moves or comes back would stay the one `error:` line of r04, although nothing about it needed the official repository. Right when moves and returns are a run that does not depend on r02, and the official timeline examples are a separate run after r02 and that one. (r05, `after`)
  - F3, serious: r02, r03 and r04 each come after r01 only, and all three change export/CalmMapper.java and CalmImportRoundTripTest.java (r03 and r04 also CalmExportService.java and the manual, r02 and r04 also importer/). r05 and r06 overlap in the same way. Started at once, they rewrite the same export overlay side by side: their commits collide, and what r02 fixes in the mapping is not seen by r03 and r04. Right when runs that change these files are chained by `after`, with the runs that need the official repository last so that a hand-back blocks no other, for example r01, r03, r04, moves and returns, r06, then the official examples. (`after` of r02, r03, r04, r05, r06)
  - F4, noted: No run covers an imported architecture that gets its first plateau. r03 lists a description, a relationship and removals, and r06 takes only an imported timeline. The export then changes from one `architecture.json` to a timeline with one architecture for each plateau, and nothing checks that the kept values of the whole document and of `composed-of` and `deployed-in` reach the added plateau (D11), that the official tool accepts the result, or that a loss is told (D6). Right when r06, or r03, adds a plateau to an imported architecture in a test that validates the export and reads its warnings. (r03, r06)
- L15, review-roadmap: passed
  - F5, noted: Only r07 asks that the editor opens a workspace imported from a timeline, and only for official examples. r04 and r05 write timeline documents for their tests into src/test/resources/calm/ and have no editor check, and calm-import-workspace.test.js is not in their files. The project's CLAUDE.md (line 77) says that every fixture shipped is loaded by the command line and by the editor in a test, and that the plan of the wave names that test for each form. D11 says the editor was not measured on such a workspace (plateaus with moves, `replaces`, a SET of the whole tag map, `calm.moment.` keys). r07 waits on r02, which hands back if the official repository cannot be reached, and the repository may publish no timeline: an editor that refuses an imported timeline would then go unseen. Right when r04 and r05 ask that the editor opens with no mistake the workspace imported from their timeline documents, in calm-import-workspace.test.js. (r04, r05 (`text` and `files`))
- L151, review-observation: passed
  - F1, noted: The timeline step says that `calm validate --timeline <that folder>/views-calm/timeline.json` says `No issues found`. With `calm` as the list defines it, the default format is JSON: I ran that command on the export of the official timeline and got `"hasErrors": false` and `"hasWarnings": false`, with no such sentence. `No issues found.` appears only with `-f pretty`. If it stays, the human looks for a line that never comes. Right when the command ends with `-f pretty`, or the step says to expect `"hasErrors": false` (to\_try, the item "A timeline")
  - F2, noted: The first item defines `calm` as `node node_modules/@finos/calm-cli/dist/index.js`, run from the root of the project, then says to run it from the folder that holds the detail files. From that folder the relative path to `index.js` does not resolve, so the command does not start. The same item builds with `./mvnw package`, which also runs the unit tests and, by the knowledge item on `jacoco-quarkus.exec`, can leave that tracked file modified. Right when the list gives the full path to `index.js` for that case, and builds with `-DskipTests` (to\_try, the item "Your own CALM documents")
- [r01](runs/r01/result.md): 1 not acted on, told on its page
- [r05](runs/r05/result.md): 6 not acted on, told on its page
- [r02](runs/r02/result.md): 3 not acted on, told on its page
- [r07](runs/r07/result.md): 3 not acted on, told on its page

## Links that are missing between all this, seen by the script

- C13: its test already passes today: would it see the work not done?

## Chosen without you, not confirmed

- **D1.** The command is `archicode import calm <file> --output <folder>`, one command for an architecture or a timeline, with `--url-to-local-file-mapping <json>` for a timeline that names URLs, and like the other importers it writes only into an empty or absent folder
  - from N1, E1, E16, E31
  - set aside: one command for each sort of document
  - set aside: importing into an existing workspace
- **D2.** Two CALM documents say the same thing when, read as JSON, they are equal once the order of the keys of objects and of the `nodes` and `relationships` lists is left aside (every other list keeps its order, and `$schema` is the CALM 1.4 one the export writes), and a warning does not excuse a difference on an unchanged import
  - from N3, N2, E23
  - set aside: the same nodes and links with new identifiers
  - set aside: differences allowed when a warning names them
- **D3.** The names of the architecture files that a timeline names by a relative path may differ from those at the start, as long as each moment names the file the export writes for its own architecture
  - from N3, E12
  - set aside: keeping the file names of the start
- **D4.** The official examples are every architecture, and every timeline with its architectures, published as an example in the official CALM repository (finos/architecture-as-code) that is a CALM 1.4 document whatever release it names, at least one architecture among them, copied at one commit with their licence and a provenance that lists each example left out and why, none being left out for being hard
  - from N3, N1, E22
  - set aside: small documents written for the tests in place of the official ones
- **D5.** For a document that the official tool refuses as it stands, such as one with a URL on a host that is not allowed, the export is accepted in the sense that the tool reports no error on it that it does not report at the start
  - from N3, E13
  - set aside: leaving such an example out
  - set aside: changing its URL on export
- **D6.** After the architect changes an imported workspace, the export stays accepted by the official tool, and what it drops to stay so is told
  - from N3, N4, E5
  - set aside: writing the dangling reference as it was
  - set aside: refusing to export
- **D7.** The import reads local files only and opens no network connection: an architecture that a timeline names by a relative path is read from the folder of the timeline, and one it names by URL from the file that the mapping gives for that URL, a JSON object of URL to path as the official tool takes
  - from N1, E31
  - set aside: fetching the URLs a timeline or a document names
  - set aside: guessing the local file from the end of the URL
- **D13.** What a moment says of itself, such as its name or its date, makes no change in the comparison of two moments of an imported timeline
  - from N2, E12, E29
  - set aside: letting the comparison call an element changed and telling the user so
- **D14.** A timeline in which a node comes back or moves is imported and the plateau rules of ArchiCode stay as they are: a later plateau may then hold the node under another reference, its `unique-id` kept, and the import says so
  - from N1, N4, E26
  - set aside: refusing such a timeline
  - set aside: letting a plateau declare again a reference that a plateau under it holds
- **D15.** An architecture that a timeline names by URL keeps that URL in the exported timeline, and the export writes the file of the architecture under its own name beside it
  - from N2, N3, E31, E32
  - set aside: writing the file name of the export in place of the URL and telling the user
- **D8.** O4. It is the only way that does what two sentences of the need say: the rest 'is kept in the tags of ArchiCode, and the existing export puts it back', through 'a command'. Two rules come with it. What the model holds (name, description, node type, nesting, hosting, link ends and label, each `interacts` as one link for each node) is what the export writes, so an edit shows; the export groups the links of one CALM relationship back into one, and adds no `metadata.kind` to an imported node. The import keeps every key or value the model would not give back as it was, not a list of known CALM fields, since CALM allows any other property. Not measured: no round trip, since no import exists, and no official example is at hand
  - from O4, N1, N2, N3, U1, U2, E14, E18, E28, C1, C3, C6
  - set aside: O1: the need asks for the command
  - set aside: O2: goes against 'the existing export puts it back in its place in CALM'
  - set aside: O3: goes against 'is kept in the tags of ArchiCode', and holds two descriptions of one thing
  - set aside: O5: the importers of the project are subcommands of `archicode import`, and the need says 'a command imports'
- **D9.** A kept value is a tag whose key begins with `calm.`, as the other importers name theirs (`structurizr.id`, `likec4.id`). Its value is JSON text with `%` written `%25` and `,` written `%2C`; its key holds no comma and no `=`. Measured in the round before with a script that runs the editor's three tag-field functions on one value with a tag added: raw JSON was cut to `[{"unique-id":"https"`, the encoded value came back equal once decoded. Cost: a kept value reads with `%2C` in the editor. Not measured: the editor's save of that value to YAML
  - from O4, E6, E15, C12, C10
  - set aside: raw JSON: cut as soon as the tags of a relationship are edited, so C12 false
  - set aside: changing how the editor reads its tags field: a new quoting syntax for every workspace
  - set aside: keeping the values of a link on its source element: removing the link would leave them behind
- **D10.** What has no tags of its own goes on an element that the source holds. `composed-of` and `deployed-in` go on the container, without their list of members; a relationship the model cannot hold goes on the first element it names. So when such a relationship is new or differs in a moment, `diff` names that element changed: a real change, shown as for any link, since `diff` judges an element also on the links it starts (compare.rs, rule 2; tried: a system given one new link is `changed`, `relationships-added`). For the same reason the words of C15 cannot hold for a link that changes; it is read as: node, and what is kept for its relationships, the same in both. What belongs to no node or relationship (the fields of the timeline, of each moment with its URL, and of each whole architecture, and the order or grouping of members where the model's differs) goes on one element of `baseline`, the first node of the first architecture, in tags named by moment (`calm.moment.<plateau>`) that no patch changes, so `diff` names nothing as changed for them. Costs: long tags on one element; removing it loses these values for every moment; `diff` shows no change of a flow, control or adr of a whole architecture, and the import says so. The import always writes these tags, so the export can tell that they are gone. No element is made up. A first architecture with such fields to keep and no node is refused
  - from O4, E7, E8, E9, E29, D13, D15, C8, C15, N4, N5
  - set aside: a relationship the model cannot hold kept in the tags of its moment: `diff` would hide a real change of the architecture
  - set aside: the fields of each moment on the first node of its own architecture: they differ between plateaus, and `diff` would call that node changed
  - set aside: keys under `rendering-`, which `diff` ignores: the project keeps that prefix for how a thing is drawn
  - set aside: an added element that only carries the document: it would show in views, queries and plateau comparisons as part of the architecture, and the export would have to leave it out
  - set aside: settings of the workspace or keys of a plateau: they have no tags, and adding some changes what ArchiCode holds
- **D11.** A timeline becomes a chain of plateaus as ArchiCode writes them: the first is `baseline`, and each other is a layer of additions and patches over its predecessor, else over the moment before it. A node that moves is a `REMOVE` and an addition under its new holder that says `replaces` with its old reference, as does each element it holds; patches give the new reference to the links and hosts that pointed at the old one. Where a node comes back, or moves back, to a reference that a plateau under it declared, it takes another element id (`x-2`), keeps its `unique-id` in its tag, says `replaces` with its last reference, and the import says so. The export leaves out of `metadata.replaces` an entry that names an element with the same `calm.unique-id`; any other is written with today's warning. A new `node-type` is a `SET` of `type`, and new tags a `SET` of the whole map (`kind` cannot be patched across element kinds: refused in the round before). Tried with `diff` in `.runizer/local/try/ws`, three plateaus: second against first, the moved node and its child are `moved`, and neither its caller nor its host is changed by the move; third against first, with moves back and returns, 5 `moved`, 0 new, changed or removed; third against second, a returned node is `new` and `diff` warns that its `replaces` entry is ignored. Without the rule above, `export calm` writes these entries as `metadata.replaces` (7 in the trial). The export keeps the imported order of moments and their predecessors, or their absence, while the plateaus are those imported. Once the architect adds or re-parents a plateau, each moment but that of `baseline` names the predecessor its plateau has, dated moments are ordered by date as today, and a warning says so; an added plateau takes the values of a whole architecture from the plateau it overrides. Tried with the official tool: one predecessor among three moments is refused (`#/then/properties/moments/contains`), one on all but the first, with a branch, is accepted. A test adds a plateau to an imported timeline that has no predecessor and validates the export. Not measured: the editor on such a workspace
  - from O4, E11, E12, E23, E26, D6, D10, D14, C2, C4, C6, C8, C15, C17
  - set aside: each moment a whole copy forked from an empty `baseline`: each thing is described once for each moment, and an edit reaches one moment only
  - set aside: a move with no `replaces`: `diff` reads it as a removal and an addition, and names the host changed
  - set aside: a predecessor on an added moment only: the official tool refuses the timeline
  - set aside: keeping no predecessor when the added plateau ends the chain: a second rule, and another for a branch or an earlier date
- **D12.** For an imported workspace, the export writes in its folder a hidden record of the files it wrote, with a digest of each, and writes over a file only when its bytes are those recorded. This also lets it write again over a timeline that names URLs, which today's rule would refuse. A lost record or a hand-edited export is refused with the existing `error:` line, and nothing is lost. A workspace that no import wrote keeps today's rule and gets no record
  - from O4, E21, E30, C6, C10, C11, C18
  - set aside: accepting any file whose identifiers are those kept in the workspace: the imported originals have them and would be written over
  - set aside: a mark inside the documents: they would no longer say the same thing as at the start
- [r01](runs/r01/result.md): 6 in [needs](runs/r01/needs.md), 32 in [design](runs/r01/design.md)
- [r03](runs/r03/result.md): 6 in [needs](runs/r03/needs.md), 20 in [design](runs/r03/design.md)
- [r04](runs/r04/result.md): 9 in [needs](runs/r04/needs.md), 23 in [design](runs/r04/design.md)
- [r05](runs/r05/result.md): 6 in [needs](runs/r05/needs.md), 14 in [design](runs/r05/design.md)
- [r06](runs/r06/result.md): 6 in [needs](runs/r06/needs.md), 9 in [design](runs/r06/design.md)
- [r02](runs/r02/result.md): 3 in [needs](runs/r02/needs.md), 6 in [design](runs/r02/design.md)
- [r07](runs/r07/result.md): 2 in [needs](runs/r07/needs.md), 5 in [design](runs/r07/design.md)

## Left out of the need, and why

- X1. the need rules it out
- X2. the need asks for no engine of rules
- X3. the need asks for a new workspace
- X4. the need names CALM 1.4 architectures and timelines only
- X5. the need keeps them in tags and adds no kind of thing

## Met on the way, not done when it was said

- Editing the tags of a relationship in the editor cuts values that hold a comma: The tags of a relationship are one `k=v, comma-separated` field (src/main/editor/presentation/element-form.js). Once the user edits it, every value is split at its commas, so a hand-written tag such as `ports=80,443` is cut. The import avoids this by writing no comma in its own values; hand-written tags are still affected. (`runizer start needs/20270101-editing-the-tags-of-a-relationship-in-th-2976.md`)
- [r01](runs/r01/result.md), The editor cuts a relationship tag that holds a comma: In any workspace, editing the tags of a relationship in the editor splits the text at every comma, so a value that holds one is cut (`src/main/editor/presentation/element-form.js`, `parseCommaKvList`). This run avoids it for kept values by encoding them, and does not fix it. (`runizer start needs/20270101-the-editor-cuts-a-relationship-tag-that--dacb.md`)
- [r01](runs/r01/result.md), The existing importers may drop text of a JSON file without a word: `ImportSupport.parse`, used by `import structurizr` and `import likec4`, reads with a plain `ObjectMapper`. It is supposed, not measured, that a key written twice then keeps one value only and that text after the document is ignored, with no warning. (`runizer start needs/20270101-the-existing-importers-may-drop-text-of--d807.md`)
- [r01](runs/r01/result.md), The notes on the tests will not mention the CALM import golden: `src/test/CLAUDE.md` has a section for each import golden (Structurizr, LikeC4). The new golden `src/test/resources/calm/expected/` will have none: a task may not touch a file that sets up an agent, and only `src/main/java/io/morin/archicode/CLAUDE.md` is the architecture document of the design. It is left to a human or to the retrospective. (`runizer start needs/20270101-the-notes-on-the-tests-will-not-mention--3292.md`)
- [r01](runs/r01/result.md), The manual gives an old size for the guide: The `[[guide]]` section of `src/doc/README.adoc` says the guide is about 24 KB; its golden file is 30683 bytes, just under the 30 KB budget. (`runizer start needs/20270101-the-manual-gives-an-old-size-for-the-gui-b4ee.md`)
- [r01](runs/r01/result.md), The model of ArchiCode is at its element limit: `docs/architecture` holds 50 elements by a count of its ids, and `architecture-model.test.js` allows at most 50: the next command or part cannot be added as an element without raising the limit or merging elements. (`runizer start needs/20270101-the-model-of-archicode-is-at-its-element-472d.md`)
- [r03](runs/r03/result.md), For r06: `calm.imported` on timelines: `dangling`, `document` and `tagged` are made here for one architecture. With moments, r06 has to say whether they are kept for each moment, and what an element added in a plateau carries (no `calm.workspace` of its own). (`runizer start needs/20270101-for-r06-calm-imported-on-timelines-aacd.md`)
- [r03](runs/r03/result.md), The notes of the package for agents become stale: `src/main/java/io/morin/archicode/CLAUDE.md` describes the `calm.` tags and `export calm`, and says `calm.workspace` is on the first node. The design lists it among the files, but it sets up an agent, so no task may touch it. After this run it lacks `calm.imported`, the id on every element, `export/CalmNames`, and what a new export leaves out, splits or renames. Someone allowed to edit it should correct it. (`runizer start needs/20270101-the-notes-of-the-package-for-agents-beco-b4a3.md`)
- [r03](runs/r03/result.md), Warn when two nodes of an export share an interface `unique-id`: The manual says of `export calm` on an imported workspace: "two nodes with two `unique-id`s and one interface of the same `unique-id` are written as they are, and the official tool refuses them". This can follow, for instance, from a manifest copied and given another `calm.unique-id`. The export then writes a refused document, and no warning line covers this case, while the wave promises that a changed imported workspace stays accepted (D6, C8). (`runizer start needs/20270101-warn-when-two-nodes-of-an-export-share-a-05d0.md`)
- [r03](runs/r03/result.md), Stop tracking the coverage file that the tests rewrite: `jacoco-quarkus.exec` is tracked at the root and rewritten by test runs, and the script had to put it back several times in this wave. `application.properties` names `jacoco-quarkus.exec`, while `pom.xml` and `src/test/CLAUDE.md` speak of `target/jacoco-quarkus.exec`. Whether the coverage figure of `verify` includes the `@QuarkusTest` classes was not checked. (`runizer start needs/20270101-stop-tracking-the-coverage-file-that-the-0a32.md`)
- [r04](runs/r04/result.md), An imported architecture with an unnested host stops loading once it has a plateau: `import calm` of an architecture alone writes a host that nothing nests as a `node` at the top. After one plateau manifest is added by hand, `query graph --plateau baseline` exits 1: unknown kind `node` with no `header.parent` (known: environment). Seen in this step. This run settles it for timelines only (D63). (`runizer start needs/20270101-an-imported-architecture-with-an-unneste-4641.md`)
- [r04](runs/r04/result.md), Default plateau of a timeline with alternative futures: The import writes no `settings.current`, and the default plateau is the last one only when the plateaus form one line. I did not check what commands run without `--plateau` do on a forked import, nor whether `current-moment` should choose the plateau. (`runizer start needs/20270101-default-plateau-of-a-timeline-with-alter-9575.md`)
- [r04](runs/r04/result.md), The instruction file of the sources will not describe the timeline import: `src/main/java/io/morin/archicode/CLAUDE.md` describes `import calm` of an architecture and the overlay of `export calm`, and the design asks to update it. It is a file that sets up an agent, so no task may touch it; after this run it lacks the timeline import, the mapping option and the moment records. (`runizer start needs/20270101-the-instruction-file-of-the-sources-will-e303.md`)
- [r04](runs/r04/result.md), Related tests that `partial` cannot name: These can be broken by the change (help of `import calm`, guide, manual) but are left out of `partial`, which is why the effect is `wide`: `HelpIT.helpOfTheCalmImportCommandStartsWithItsPath`, `GuideIT.theGuideIsTheGoldenFile`, `GuideIT.itIsUnderItsBudgetAndStartsWithTheVersion`, `AgentWalkIT.anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint` (their whole names end with `(QuarkusMainLauncher)`), and `manual-howto.test.js`, test `the Commands part is found (the test is not vacuous)`. A search over the whole project also matched lines of earlier results under `.runizer/`, one saying that no command may be given such a name; those files were only read. (`runizer start needs/20270101-related-tests-that-partial-cannot-name-dec9.md`)
- [r04](runs/r04/result.md), A plateau cannot be added to an imported architecture with a host at the top: `import calm` of an architecture writes a host that nothing nests as a `node` at the top. An architect who then adds a first plateau gets a workspace that no longer loads. Timelines are handled by this run; an architecture alone is not. (`runizer start needs/20270101-a-plateau-cannot-be-added-to-an-imported-d154.md`)
- [r04](runs/r04/result.md), Integration tests fail where `JAVA_TOOL_OPTIONS` is set: Java prints `Picked up JAVA_TOOL_OPTIONS` on the error output of the packaged application, and the integration tests that expect that output empty, or starting with the program's message, fail. The tests could clear the variable for the processes they launch. (`runizer start needs/20270101-integration-tests-fail-where-java-tool-o-5c03.md`)
- [r04](runs/r04/result.md), The coverage file `jacoco-quarkus.exec` is tracked: The file at the root is tracked by git and test runs modify it, so it can be committed by accident. It could be removed from git and ignored. (`runizer start needs/20270101-the-coverage-file-jacoco-quarkus-exec-is-1592.md`)
- [r05](runs/r05/result.md), Line 84 of the command line's instruction file must be corrected before the next run: Line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` still announces that `CalmTimelineMapper` refuses a node that moves or comes back. This run leaves it: it is corrected by hand after the run, and must be before the next run of the wave reads it. Line 94 of the same file also says that `metadata` holds `replaces` as written, which FR22 changes for an entry that names the same node of an imported workspace: correct it at the same time. (`runizer start needs/20270101-line-84-of-the-command-line-s-instructio-23a2.md`)
- [r05](runs/r05/result.md), `diff` cannot say that an element changed layer: The comparison identifies an element by its reference within one layer, so an element that goes from the application layer to the technology layer, or back, shows as removed and new even with `replaces`. (`runizer start needs/20270101-diff-cannot-say-that-an-element-changed--37bc.md`)
- [r05](runs/r05/result.md), Correct `src/main/java/io/morin/archicode/CLAUDE.md` by hand before the next run of the wave: Line 84 still announces the refusal and must be corrected before the next run of the wave reads it: "`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back." This run does not change the file (X8). The same change makes two other lines of that file incomplete: line 83 lists the classes of the package `importer` and would not name `CalmLayers` nor `CalmLineage`; line 94 says a node's `replaces` is in `metadata` "as written", while `export calm` of an imported workspace will leave out the entries that name the same `calm.unique-id` (D101). (`runizer start needs/20270101-correct-src-main-java-io-morin-archicode-e97d.md`)
- [r05](runs/r05/result.md), `diff` loses a `replaces` written after a gap: In any layered workspace, hand-written ones included: when an element is removed, comes back under another id with `replaces`, and a later plateau only inherits it, `diff` of that later plateau against one before the removal shows it removed and new (E73). The import works around it (D99); the comparison itself is unchanged. (`runizer start needs/20270101-diff-loses-a-replaces-written-after-a-ga-bec1.md`)
- [r05](runs/r05/result.md), Correct line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` before the next run of the wave reads it: Line 84 still announces the refusal: "`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back." It must be corrected by hand after this run and before the next one starts, as decided (human:q-2: "I will correct it myself after the run, from what was actually built."). No task touches the file. The correction can also name `importer/CalmLayers` and `importer/CalmLineage`, and say that `export calm` of an imported workspace leaves out of `metadata.replaces` the entries that name the same `calm.unique-id`. (`runizer start needs/20270101-correct-line-84-of-src-main-java-io-mori-a905.md`)
- [r05](runs/r05/result.md), The import line on a node of two layers does not say that what holds or links to it can show as changed: `import calm` prints "nodes change layer: `diff` shows them as removed and new". The verification of r05 reproduced, for moments neither, hosted, host, neither: `diff` of the fourth plateau against `baseline`, whose architectures are the same, also names the container of the node as changed (`tags: calm.composed-of`). The manual says it; the line does not. Not run again here. (`runizer start needs/20270101-the-import-line-on-a-node-of-two-layers--c04b.md`)
- [r05](runs/r05/result.md), The import can give a wrong cause for a `deployed-in` kept only in tags: Reproduced by the verification of r05: moment one has `env composed-of [svc, box]` and `box deployed-in api`, moment two adds `box deployed-in svc`. The import says the host is held by nothing, although `env` holds `box`: the host was left out because one tree cannot hold both a host and a hosted application. The line is in `importer/CalmTimelineMapper`; the manual should name this cause too. Not run again here. (`runizer start needs/20270101-the-import-can-give-a-wrong-cause-for-a--5036.md`)
- [r05](runs/r05/result.md), The manual says `plateau fold` can refuse a timeline where a node comes back, and not one where nodes only move: The verification of r05 reproduced a refusal with moves only: `p` holds `q`, which holds `r`, the order is inverted, restored, kept and inverted again, no moment removes a node, and `plateau fold m1 --dry-run` exits 1. The sentence in `[[import-calm]]` of `src/doc/README.adoc` should say a node that moves or comes back. Not run again here. (`runizer start needs/20270101-the-manual-says-plateau-fold-can-refuse--6268.md`)
- [r06](runs/r06/result.md), CLAUDE.md will be wrong on added plateaus: `src/main/java/io/morin/archicode/CLAUDE.md`, line 106, says that with a plateau added the timeline is that of `toTimeline`. This run makes it false. In r05 no task could edit this file, and the human corrected it by hand; line 84 is now right. (`runizer start needs/20270101-claude-md-will-be-wrong-on-added-plateau-5e30.md`)
- [r06](runs/r06/result.md), An imported architecture with a host at the top takes no plateau: Its first plateau stops every load until the architect puts the host under an environment (E97). This run only documents it (D115). The human may want the import or the plateau rules changed. (`runizer start needs/20270101-an-imported-architecture-with-a-host-at--ba8c.md`)
- [r06](runs/r06/result.md), A host that nothing holds still blocks a first plateau: An architecture imported alone writes such a host as a `node` at the top (`importer/CalmPlacement.java:386`). After a first plateau the workspace no longer loads, so the export writes nothing. The import says nothing about it: only the manual does, once this run is taken back (D115, not confirmed by you), and no check covers this shape. If you want a `warning:` line at import, that is a new need. (`runizer start needs/20270101-a-host-that-nothing-holds-still-blocks-a-3ba9.md`)
- [r06](runs/r06/result.md), Two lines of the instruction file stay wrong: In `src/main/java/io/morin/archicode/CLAUDE.md`, also in the kept version: the list of the `importer` classes under `## import calm` does not give `CalmLayers` and `CalmLineage`, and the `metadata` sentence of `## export calm` says `replaces` is there as written, while the export of an imported workspace leaves out the entries that name the same `calm.unique-id`. T8 does not correct them. (`runizer start needs/20270101-two-lines-of-the-instruction-file-stay-w-a63c.md`)
- [r06](runs/r06/result.md), Your correction of the instruction file comes back from the kept commit: The working tree now equals `HEAD`, whose paragraph still says a node that moves or comes back is refused. `refs/keep/r06` has that paragraph corrected, and T8 takes it from there, so the commit of this run will carry it. I did not open the copy saved under `.runizer/local/waves/`: if your own wording differs from the one in `refs/keep/r06`, compare them. (`runizer start needs/20270101-your-correction-of-the-instruction-file--9faa.md`)
- [r06](runs/r06/result.md), What was not checked at planning: No test of the kept code was run here. `git apply --check` needed an approval, so T8 brings the code back with the edit tools and checks it with `git diff refs/keep/r06`. That the kept commit fits comes from its parent being `HEAD`. (`runizer start needs/20270101-what-was-not-checked-at-planning-8300.md`)
- [r06](runs/r06/result.md), An imported architecture with a host at the top cannot take a first plateau: `import calm` of an architecture alone writes a host that nothing holds as a `node` with no parent. Once a plateau is added, the workspace no longer loads and `export calm` writes nothing, until the architect puts the host under an environment by hand. The wave left this as it is: only the manual tells it, and no check covers that shape. The human may accept the limit, or ask for a `warning:` line at import or for another placement. (`runizer start needs/20270101-an-imported-architecture-with-a-host-at--c180.md`)
- [r02](runs/r02/result.md), The export drops the pattern that an architecture names as `$schema`: 10 of the 36 official examples, all conference ones, name a pattern as their `$schema`. The export writes the CALM 1.4 schema in its place, which D2 allows and the import warns about, so the official tool no longer checks the exported document against its pattern. D2 was not confirmed by the human: if 'says the same thing' should keep the pattern, that is a change to the export. (`runizer start needs/20270101-the-export-drops-the-pattern-that-an-arc-803c.md`)
- [r02](runs/r02/result.md), `src/test/CLAUDE.md` will lack the paragraph on the official examples: The design asks for a short paragraph beside "The CALM import golden", but no task may edit a file that sets up an agent, and no check needs it. To add by hand after the run: the copy of the official examples is in `src/test/resources/calm/official/`, with `PROVENANCE.md`. To renew it, fetch finos/architecture-as-code, copy byte for byte, and update `PROVENANCE.md` and the figures that `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` pins. `calm/official-workspaces.json` is regenerated with `./mvnw test -Dtest=CalmImportTest#shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens -Darchicode.golden.regenerate=true`. (`runizer start needs/20270101-src-test-claude-md-will-lack-the-paragra-a270.md`)
- [r02](runs/r02/result.md), The human's two earlier answers are already carried out: The commit 33326e8d holds the code of `refs/keep/r06` plus a later fix (`CalmMoments`, `CalmExportService`, one test case), and `src/main/java/io/morin/archicode/CLAUDE.md` no longer announces the refusal of a node that moves or comes back. So no task of this run takes `refs/keep/r06` back: doing so would undo that fix. (`runizer start needs/20270101-the-human-s-two-earlier-answers-are-alre-ca52.md`)
- [r02](runs/r02/result.md), Decide whether an export keeps the pattern that an imported architecture names in `$schema`: For the human: 10 of the 36 official examples name a pattern, not a CALM release, in `$schema` (9 qcon documents and conference-signup). The export writes the CALM 1.4 schema in its place, so the exported document no longer says which pattern it follows, and the official tool no longer checks it against that pattern. The import says so only with the line it prints for an older release. The round-trip test passes because D2, which you have not confirmed, leaves `$schema` out of "says the same thing". Either confirm this, or ask for the pattern to be kept and given back. (`runizer start needs/20270101-decide-whether-an-export-keeps-the-patte-db41.md`)
- [r02](runs/r02/result.md), Make the test of the official examples independent of calm.finos.org: `shouldGiveBackEveryOfficialExample` lets the official tool load what the examples name on calm.finos.org. It was run with that host refused only, so where the host answers, or answers for one judgement and not for the other, the Java suite may fail with no change of the project. Run it once with the host reachable, or have it load nothing from the network. (`runizer start needs/20270101-make-the-test-of-the-official-examples-i-31f8.md`)
- [r07](runs/r07/result.md), The export folder lacks the files that nodes name by a relative path: The export writes a relative `detailed-architecture` as it was (the official `calm-3`, `calm-4` and `calm-5` name `calm-hub-detail.architecture.json` or `calm-hub-5-detail.architecture.json`) and does not put that file beside the export, and no warning says so. The official tool accepts the export when run from a folder that holds the file, and reports `Could not load detailed-architecture` when run from one that does not. An architect who runs it from the export folder would meet that error until they copy the files there (supposed from the runs from other folders, not run from the export folder itself). (`runizer start needs/20270101-the-export-folder-lacks-the-files-that-n-2cb1.md`)
- [r07](runs/r07/result.md), The official tool reports errors when run in the export folder of a document that names a detail file: The export writes no detail file and says nothing of it. Measured on the official timeline: run from the export folder, the tool reports on the exported `calm-3`, `calm-4` and `calm-5` `Could not load detailed-architecture`, until the detail files are put beside them. The names are given back as they were, and D121 set aside copying the files. An architect could still take these errors for a fault of the export: a sentence in the manual, or a `warning:` line, could say so. (`runizer start needs/20270101-the-official-tool-reports-errors-when-ru-d872.md`)
- [r07](runs/r07/result.md), `src/test/CLAUDE.md` will speak of architecture examples only: The design asks that its two lines on the official copy say architectures and timeline. It is a file that sets up an agent, so no task may edit it. After the run, its line `holds the official CALM architecture examples` will not mention the timeline: a person can add it by hand. (`runizer start needs/20270101-src-test-claude-md-will-speak-of-archite-2419.md`)
- [r07](runs/r07/result.md), The official tool reports an error on the export of a document that names a detail file: The export writes no detail file and gives no warning about it. Seen with the official `calm-3.json`: imported and exported, the export folder holds only `architecture.json` and `.archicode-calm.json`, and the official tool, run where no detail file is, reports `Could not load detailed-architecture 'calm-hub-detail.architecture.json'`. An architect can take this for a faulty export. A sentence in the manual, or a `warning:` line, could say that the named files must be put beside the export. (`runizer start needs/20270101-the-official-tool-reports-an-error-on-th-0e25.md`)
- [r07](runs/r07/result.md), `src/test/CLAUDE.md` says that the official copy holds architectures only: Its line on `src/test/resources/calm/official/` says that the folder holds the official CALM architecture examples. It now also holds the official timeline, `calm/architecture/calm.timeline.json`, and `PROVENANCE.md` there gives the rule by which a timeline is taken. Someone renewing the copy from that line alone could look for architectures only. (`runizer start needs/20270101-src-test-claude-md-says-that-the-officia-742b.md`)

## Not seen when the work began, and why

- The official examples of CALM: I saw none in the project or in the installed tool, and reading the official repository was refused (`git ls-remote https://github.com/finos/architecture-as-code HEAD` needs approval). What they hold (node types, nesting, controls, remote URLs, timelines), and whether the official tool accepts them as they are, is unknown. Those who verify N3 need a copy of them.
- No round trip was run, since nothing imports CALM. The samples given to the official tool were small architectures written for this step; no timeline was given to it.
- How the generated views and the editor show a tag with a long JSON value.
- The program run was the one already in `target/`; I did not rebuild it from the starting commit.

## Knowledge

- r01, A rule proposed: Domain, proposed. What is imported from CALM and then exported must be accepted by the official tool of CALM and say the same thing as at the start, so that an architect never has to describe anything twice. Evidence, the human: "So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too."
- r01, A rule proposed: Domain, proposed. Tell the user whatever an import or an export weakens or loses, so that nothing goes missing in silence. Evidence, the human: "What is weakened or lost is always told to the user, in both directions."
- r01, Advice for what comes next: r04 and r06: `import calm` writes a host that nothing nests as a `node` with no `header.parent`, and such a workspace stops loading once it has a plateau. Tried on a node `host` with `api` deployed in it: after adding one manifest with `plateau: "next"`, `query graph` exits 1 with "unknown kind `node` with no `header.parent` (known: environment)". Settle this before writing the plateaus of a timeline, or adding the first plateau to an imported architecture.
- r01, Advice for what comes next: r03 (read in `export/CalmOverlay`, not run): when the links of one `interacts` get different labels, only the first label met is written; a kept `composed-of` or `deployed-in` with no member left is written with an empty `nodes` list. C8 asks that what cannot be put back is told.
- r01, Advice for what comes next: r04: `src/test/resources/guide/golden.md` is now 30647 bytes with `@VERSION@`, and `GuideTest` caps the guide at 30720. The line for `--url-to-local-file-mapping` will not fit unless other words of `src/main/resources/guide/guide.md` are shortened (D20), so count `guide.md` among the files of the run.
- r03, Reported: src/test/CLAUDE.md: « Java coverage » says that the plain tests and the `@QuarkusTest` ones both write into `target/jacoco-quarkus.exec`. For the `@QuarkusTest` ones this is false: `src/test/resources/application.properties` has `quarkus.jacoco.data-file=jacoco-quarkus.exec`, and test runs rewrite the tracked file of that name at the root. The comment in `pom.xml` says the same as the document. Nothing was changed; see the need about the tracked file.
- r03, Advice for what comes next: r04: `CalmImportMapper` now writes `calm.workspace` and `calm.imported`, alike, on every element of one architecture. With moments, an element that two plateaus hold must keep the same values, or `diff` names it changed (every tag not named `rendering-*` counts, `compare.rs`). A patch of tags sets the whole map (D11), so it has to carry both tags. Decide what `calm.imported` holds for a timeline before writing the plateaus.
- r03, Advice for what comes next: Every run that changes Java: the suites given to a task skip PMD or stop before `verify`. Run `./mvnw -o test-compile pmd:check` before handing over, test files included: in r03 a reader refused a task for three `LiteralsFirstInComparisons` in its tests.
- r04, `operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec`: added
- r04, `operational/integration-tests-fail-where-java-tool-options-is-set`: added
- r04, `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: added
- r04, Advice for what comes next: r06: a plateau with no moment record, such as one the architect added, makes `CalmMoments.covers` false, and `CalmExportService` then builds the whole timeline with `toTimeline`: every moment loses what its tags keep (description, adrs, decisions, URLs, `current-moment`), not only the added one. Read in the code, not run.
- r04, Advice for what comes next: r06: all moment records are on one element of `baseline`. Once it is removed, the workspace is no longer seen as imported from a timeline, and no line says that the values of the moments and of the whole documents are gone, which C8 asks to be told. Read, not run.
- r04, Advice for what comes next: r05: the refusal of a node that moves or comes back is also told in the help of `import calm` (hence in the generated command reference), in `[[import-calm]]` and in `src/main/java/io/morin/archicode/CLAUDE.md`: count these files in the run.
- r05, `architecture/diff-loses-a-replaces-that-a-plateau-only-inherits-after-a`: added
- r05, `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: seen again
- r05, `operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec`: seen again
- r05, `operational/integration-tests-fail-where-java-tool-options-is-set`: seen again
- r05, A decision proposed: Proposed, not confirmed by the human (D14, D93). Context: ArchiCode declares a reference once in a chain of plateaus, and `diff` identifies an element by its reference within one layer. Decision: the import of a CALM timeline keeps these rules as they are; a node that moves or comes back is added again as another element with the same `calm.unique-id` and a `replaces`, and a node has one layer over the whole timeline, except one that is hosted in one moment and a host in another. Rejected: letting a plateau declare a reference again, or `diff` follow a node from one layer to the other; deciding the layer moment by moment, which makes `diff` show as removed and new what both architectures say alike. Evidence: `src/main/rust/viewpoint-kernel/src/compare.rs`: "\*\*Identity is the dotted reference, per layer.\*\*"; `src/main/java/io/morin/archicode/importer/CalmLayers.java`: "takes, so that a hosting added or removed changes no layer".
- r05, Advice for what comes next: `src/main/java/io/morin/archicode/CLAUDE.md` line 84 still says that `CalmTimelineMapper` refuses a node that moves or comes back. The human said they will correct it by hand before the next run; if it is still there, it is not a rule. Line 83 also lacks `CalmLayers` and `CalmLineage`, and line 94 says `replaces` is in `metadata` as written, while `export calm` of an imported workspace now leaves out the entries that name the same `calm.unique-id`.
- r05, Advice for what comes next: r06: in an imported timeline, a node that moved or came back is several elements with one `calm.unique-id`, each added by its own manifest with its own `name`, `description` and tags (seen in `plateaus/<plateau>/application/b-2.yaml` of a trial import). An edit made to the node in an earlier plateau does not reach the later element: test edits of such a node, and what the next export says.
- r06, `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: seen again
- r06, A decision proposed: Decision, architecture (not confirmed by the human): an imported architecture keeps a host that nothing holds as a `node` at the top. Context: such a workspace stops loading once it has a plateau, and `export calm` then writes nothing. Decision: the import of an architecture alone and the plateau rules stay as they are, and the manual says what to do before the first plateau. Rejected: not making such a host a host at that import (every such import would lose its hosting in the model, with or without plateaus); letting a workspace with plateaus hold a `node` at the top (changes the plateau rules). Evidence: `src/doc/README.adoc`: "An architecture imported alone writes a host that nothing holds as a `node` with no parent."
- r06, Reported: src/main/java/io/morin/archicode/CLAUDE.md: Under `## export calm`, the bullet on `metadata` says a node's `replaces` is written as written. That is incomplete for an imported workspace: `export calm` leaves out each entry that names an element with the same `calm.unique-id` as the node (`export/CalmMapper.withoutItself`, read, not run here), and no other line of the file says so.
- r02, `operational/the-calm-tool-fetches-from-calm-finos-org-the-patterns-that`: added
- r02, `operational/errors-of-the-calm-round-trip-test-finds-no-error-when-the`: added
- r02, Advice for what comes next: r07: four tests take every `.json` file of `src/test/resources/calm/official/` for an architecture and count 36: `shouldGiveBackEveryOfficialExample`, `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` (which also pins a SHA-256), `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` and the editor test of `calm-import-workspace.test.js`. A timeline copied there touches all four, and `PROVENANCE.md` must then stop listing `calm.timeline.json` as left out.
- r02, Advice for what comes next: r07: the fetch that the permission settings allow is `git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/local/try/aac`, which gets the head of that day. The copy names one commit, 29d6e17: if the head has moved, renew the whole copy rather than add files of another commit. Copy with a `node` script, never by retyping.
- r07, `operational/errors-of-the-calm-round-trip-test-finds-no-error-when-the`: corrected, This run changed `CalmTool.errors`: it now takes the folder to run in and judges `timeline.json` as a timeline. The item said two parameters, always `-a`.
- r07, `operational/the-official-calm-tool-reads-a-relative-detail-file-from-the`: added
- r07, `operational/the-calm-tool-fetches-from-calm-finos-org-the-patterns-that`: seen again
- Nothing is learnt: what remains under the limit of cost cannot pay it and its reader

## Facts

- **E1.** No command imports CALM today: `import` has only `structurizr` and `likec4`, and `import calm` is a usage error (exit 2)
  - command:java -jar target/quarkus-app/quarkus-run.jar import --help, command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/full.architectur…, repo:src/main/java/io/morin/archicode/cli/ImportGroup.java “subcommands = \{ ImportStructurizrCommand.class, ImportLikeC4Command.class \}”
- **E2.** The export writes an architecture as `$schema`, `nodes` and `relationships` only (no interfaces, controls, flows, adrs, details or document metadata), and its relationships are only `composed-of` (one for each child), `deployed-in` (one for each hosted application) and `connects`, never `interacts` or `options`
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “`export/CalmMapper` turns one loaded workspace into `$schema`, `nodes` and `relationships`”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “contain("composed-of", id, id + "." + child.getId(), links);”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “contain("deployed-in", id, APPLICATION + application, links);”
- **E3.** The export writes every tag under `metadata.tags` as a text, even one named like a CALM field: a system with the tags `interfaces` (JSON text) and `adrs` gave a node with both under `metadata.tags` and no `interfaces` field
  - repo:src/main/java/io/morin/archicode/export/CalmMapper.java “val object = metadata.putObject("tags");”, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ws/.archicode.yaml export…
- **E4.** The export makes each `unique-id` from what the thing is in ArchiCode (layer and reference for a node, a hash for a link), so the identifiers of an imported document would be replaced
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “An identifier is made only of what the thing is (the layer and reference of a node; the sort, ends, label, qualifiers and tags of a link)”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “val id = layer + reference;”
- **E5.** The official tool refuses a document in which a `connects` names a node, or a flow transition names a relationship, whose `unique-id` does not exist
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/broken.archit…
- **E6.** Only elements and relationships have tags, and a tag is a text under a text, so a CALM list or object kept there has to be written as text
  - command:grep -rn "Map\<String, String\> tags" src/main/java/io/morin/archicode/resource
- **E7.** The workspace as a whole and a plateau have no tags: flows, controls, adrs and metadata of a whole document, and the fields of a timeline or of a moment, have no tags of their own to go into
  - repo:src/main/java/io/morin/archicode/resource/workspace/Settings.java “Map\<String, NodeType\> nodeTypes;”, repo:src/main/java/io/morin/archicode/resource/plateau/Plateau.java “List\<Patch\> patches;”
- **E8.** Nesting, hosted applications and `uses` carry no tags (the export builds the first two from an id or a reference alone), so the identifier, description, controls or metadata of a `composed-of` or `deployed-in` have no tags of their own
  - repo:src/main/java/io/morin/archicode/export/CalmMapper.java “private void contain(String sort, String container, String contained, Map\<String, JsonNode\> links) \{”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “: List.\<String\>of();”
- **E9.** ArchiCode nests by kind in one tree for each layer, keeps a relationship within one layer and lets only a technology node host applications, while the official tool accepted a node that is both `composed-of` one node and `deployed-in` another
  - repo:src/main/resources/io/morin/archicode/resource/element/node-kinds.json “"holds": \["component", "container"\],”, repo:src/main/java/io/morin/archicode/resource/element/application/Relationship.java “The reference of the destination element within the same layer.”, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/full.architec…
- **E10.** An element id of ArchiCode holds no dot, while a CALM `unique-id` is any text (the official tool accepted `api.v1`)
  - repo:src/main/java/io/morin/archicode/resource/Identifier.java “"^\[^.\]+$",”, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/full.architec…
- **E11.** A plateau id holds only `a-z`, `0-9`, `_` and `-`, the root plateau is always `baseline`, and the export writes the plateau id as the `unique-id` of its moment
  - repo:src/main/java/io/morin/archicode/resource/Identifier.java “"^\[a-z0-9\_-\]+$",”, repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “\{@code baseline\} is the implicit root: it exists without anything naming it”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “.put("unique-id", plateau.id())”
- **E12.** A plateau is a layer of additions and patches over its parent and has no description, while each CALM moment names a whole architecture of its own
  - repo:src/main/java/io/morin/archicode/resource/plateau/Plateau.java “as a layer over the plateau it overrides.”, repo:src/doc/README.adoc “A plateau has no description, so one line gives the number of plateaus”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “moment.putObject("details").put("detailed-architecture", architectureFile(plateau.id()));”
- **E13.** The official tool can refuse a document as it stands: a control whose `requirement-url` is on a host that is not allowed (`example.com` here) is an error
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/full.architec…
- **E14.** CALM 1.4 lets a node or a relationship hold properties its schema does not name; `protocol` on a relationship is one, which the guide shipped with the tool says not to add in 1.4 but to keep when it is there
  - repo:node\_modules/@finos/calm-cli/dist/calm/release/1.4/meta/core.json “"additionalProperties": true”, repo:node\_modules/@finos/calm-cli/dist/calm-ai/tools/relationship-creation.md “Keep an existing value”
- **E15.** In the editor, a relationship's tags are one `k=v, comma-separated` field: when the user edits it, the text is split at every comma, so a tag value that holds a comma, such as JSON, is cut
  - repo:src/main/editor/presentation/element-form.js “for (const pair of parseCommaList(text)) \{”, repo:src/main/editor/presentation/element-form.js “tags: edited(tagsInput) ? parseCommaKvList(tagsInput ? tagsInput.value : '') : undefined”
- **E16.** The two existing importers write a new workspace only into a folder that is empty or absent, write nothing on a mistake of the author, and tell what they drop as `warning:` lines
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “A mistake of the author is one `error:` line, exit 1, nothing written: a missing input, a folder, a `.dsl` name, a JSON with no `model`, an element with no name, an output folder that is not empty or is a file.”
- **E17.** A workspace written by hand in place of an import, holding the interfaces, protocol, flow and relationship identifier of a small CALM architecture in tags, exports with new identifiers (`web` becomes `application:web`, `web-to-api` a hash) and with those values still texts under `metadata.tags`
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/hand/.archicode.yaml expo…, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “val id = layer + reference;”
- **E18.** The export adds `metadata.kind` to a node whose `node-type` is not its ArchiCode kind: the nodes of type `webclient` and `service` came out with a `metadata.kind` of `system` that the starting document did not have
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/hand/.archicode.yaml expo…, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “metadata.put("kind", element.getKind());”
- **E19.** Neither existing importer reads a CALM architecture that the official tool accepts: `import structurizr` refuses it for want of a `model`, and `import likec4` for want of elements
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/start.archite…, command:java -jar target/quarkus-app/quarkus-run.jar import structurizr .runizer/local/try/start.arc…, command:java -jar target/quarkus-app/quarkus-run.jar import likec4 .runizer/local/try/start.architec…
- **E20.** The export builds the timeline from the plateaus alone: it is given no element and so no tag
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “texts.put(CalmMapper.TIMELINE\_FILE, calmMapper.toText(calmMapper.toTimeline(tree.nodes(), findings)));”
- **E21.** The export takes a file as one of its own only when its node identifiers begin with `application:` or `technology:`, so its output with the identifiers of an imported document would be refused the next time
  - repo:src/main/java/io/morin/archicode/export/CalmMapper.java “: identifier.startsWith(APPLICATION) \|\| identifier.startsWith(TECHNOLOGY);”
- **E22.** No official example of CALM is at hand: the installed tool has only an empty template for an architecture and for a timeline, and the files of `src` that name a CALM address are code and the manual, so whoever does the work needs a copy
  - command:find node\_modules/@finos/calm-cli/dist/templates/architecture node\_modules/@finos/calm-cli/d… “node\_modules/@finos/calm-cli/dist/templates/architecture/empty.hbs”, command:grep -rl "calm.finos.org" src “src/test/java/io/morin/archicode/cli/CalmExportTest.java”
- **E23.** In a CALM 1.4 timeline whose moments have no predecessor, the order of the moments is the order of the timeline
  - repo:node\_modules/@finos/calm-cli/dist/calm/release/1.4/meta/timeline.json “If no moment has a predecessor, the order of the moments array is the order of the timeline.”
- **E24.** The button of the served editor, Export as CALM, runs the same service as the command, so it needs nothing of its own for an imported workspace
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “`editor serve` runs the same service for its page”
- **E25.** The project already holds the guide and the command reference of the manual to the live commands by tests, so a new command cannot be left out of them
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “A change to a command, an option or its description changes the generated block of `[[command-reference]]` in `src/doc/README.adoc`, and `CommandReferenceTest` fails until it is regenerated”, repo:src/main/java/io/morin/archicode/CLAUDE.md “A command, an option or a key that changes the guide changes the golden file in the same commit.”
- **E26.** A reference declared in a plateau cannot be declared again in a plateau over it, even after a removal, and no patch changes an id: a system removed by the second plateau and declared again in the third stops the load, and loads under another id
  - repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “declared once in a chain of plateaus: a reference declared in a plateau and”, repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “stack (two alternatives) may each declare the same reference”, repo:src/main/java/io/morin/archicode/resource/plateau/Patch.java “a patch never changes an \{@code id\}”, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/back/.archicode.yaml expo…
- **E27.** An element of ArchiCode has a kind and may write a `type` that differs from it, so the `node-type` of a CALM node has a place on the element
  - repo:src/main/java/io/morin/archicode/resource/element/AbstractElement.java “The type of the element when it is not the kind: a built-in type or one declared in \{@code settings.node-types\}.”
- **E28.** A CALM `interacts` names one actor and a list of nodes, and a relationship of ArchiCode goes from its element to one destination in the same layer, so an `interacts` within one layer has a place as one relationship for each node
  - repo:node\_modules/@finos/calm-cli/dist/calm/release/1.4/meta/core.json “"interacts-type": \{”, repo:src/main/java/io/morin/archicode/resource/element/application/Relationship.java “The reference of the destination element within the same layer.”
- **E29.** The comparison of two plateaus counts every tag not named `rendering-*`, so a tag that differs from one plateau to the next makes its element or link `changed`
  - repo:src/main/rust/viewpoint-kernel/src/compare.rs “`tags` (a map, every `rendering-*` tag ignored)”
- **E30.** The export takes a timeline as one of its own only when each moment names the file the export writes for it, so a timeline it wrote with URLs would be refused the next time
  - repo:src/main/java/io/morin/archicode/export/CalmMapper.java “? architectureFile(identifier).equals(entry.at("/details/detailed-architecture").asText())”
- **E31.** The guide of the official tool gives the architecture of a moment as a URL, and the tool takes a JSON file that maps URLs to local paths, read from the folder of that file
  - repo:node\_modules/@finos/calm-cli/dist/calm-ai/tools/moment-creation.md “Fully qualified address/URL to a detailed architecture document (use `.architecture.json` suffix)”, repo:node\_modules/@finos/calm-cli/dist/calm-ai/tools/calm-cli-instructions.md “Paths are resolved relative to the mapping file's location.”
- **E32.** The official tool accepts a timeline whose moment names its architecture by a URL that serves nothing (`https://calm.example.com/first.architecture.json`)
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/url.t…
- **E33.** The project requires every file it ships, examples and fixtures included, to be loaded by the command line and by the editor in a test
  - repo:CLAUDE.md “Every file, example or fixture the repository ships is loaded by the command line and by the editor in a test.”

## Suites with no test that can be run alone: they count only as a whole (CG-AE)

- `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, in `.`

## Put back after an agent that had to change nothing, or was stopped

- L54: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L54`
- L82: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L82`

## Also

- Changed by the tests or a command, and put back: `jacoco-quarkus.exec`. What was written: `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/P3-written`
- L32: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L32`
- L35: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L35`
- L36: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L36`
- L50: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L50`
- L51: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L51`
- L52: 14573 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L53: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L53`
- L54: 14577 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L56: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L56`
- L57: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L57`
- L70: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L70`
- L71: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L71`
- L72: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L72`
- L74: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L74`
- L75: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L75`
- L81: 14658 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L82: 14585 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L95: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L95`
- L96: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L96`
- L97: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L97`
- L98: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L98`
- L99: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L99`
- Changed during the stop, and left alone: src/main/java/io/morin/archicode/CLAUDE.md
- L109: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L109`
- L110: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L110`
- L111: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L111`
- L112: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L112`
- L113: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L113`
- L114: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L114`
- What r06 left is put back; it is kept in refs/runizer/20270101-an-architect-opens-in-2a2e/r06.
- Changed during the stop, and left alone: src/main/java/io/morin/archicode/CLAUDE.md
- L121: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L121`
- L126: 14667 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `.claude/settings.local.json`, `node_modules/.bin/acorn`, `node_modules/.bin/calm`…
- L131: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L131`
- L132: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L132`
- L133: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L133`
- L140: 2 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `target/kernel/cargo/wasm32-unknown-unknown/release/libviewpoint_kernel.d`, `target/kernel/cargo/wasm32-unknown-unknown/release/viewpoint_kernel.d`
- L145: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L145`
- L145: 14645 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L150: 14708 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L151: 14708 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- what remains under the limit of cost cannot pay it and its reader

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| P2 | all the tests: 6057 passed, 0 failed | 9 min 18 s | | |
| P3 | one test, to try: 204 passed, 0 failed | 2 min 7 s | | |
| L1 | findings | 3 min 0 s | 2,046,102 | 28,681 |
| L2 | cause | 90 s | 545,250 | 13,208 |
| L3 | objective | 3 min 57 s | 1,195,762 | 35,545 |
| L4 | objective | 76 s | 136,098 | 12,206 |
| L5 | solution | 3 min 14 s | 1,663,535 | 26,992 |
| L6 | review-analysis | 3 min 19 s | 2,168,900 | 29,353 |
| L7 | objective | 3 min 20 s | 1,204,738 | 30,610 |
| L8 | solution | 2 min 51 s | 848,981 | 23,848 |
| L9 | review-analysis | 4 min 19 s | 2,651,833 | 35,286 |
| L10 | solution | 3 min 14 s | 1,079,835 | 28,655 |
| L11 | review-analysis | 3 min 13 s | 1,345,870 | 28,432 |
| P4 | the command of E1#1, as announced | 0.7 s | | |
| P5 | the command of E6, as announced | 0.0 s | | |
| P6 | the command of E22#1, as announced | 0.0 s | | |
| P7 | the command of E22#2, as announced | 0.8 s | | |
| P8 | the command of C13, as announced | 0.0 s | | |
| L12 | roadmap | 2 min 4 s | 276,686 | 18,087 |
| L13 | review-roadmap | 2 min 40 s | 571,843 | 22,980 |
| L14 | roadmap | 59 s | 86,262 | 9,667 |
| L15 | review-roadmap | 96 s | 179,073 | 14,731 |
| P107 | `shouldHoldAnArchitectureAsElementsLinksAndTags`, seen to pass | 59 s | | |
| P108 | `shouldMakeAPlateauOfEachMomentOfATimeline`, seen to pass | 61 s | | |
| P109 | `shouldGiveBackAnArchitectureThatSaysTheSame`, seen to pass | 70 s | | |
| P110 | `shouldGiveBackATimelineThatSaysTheSame`, seen to pass | 82 s | | |
| P111 | `shouldGiveBackEveryOfficialExample`, seen to pass | 2 min 54 s | | |
| P112 | `shouldShowAnEditOfTheWorkspaceInTheNextExport`, seen to pass | 81 s | | |
| P113 | `shouldSayEverySortOfThingItWeakensOrLoses`, seen to pass | 67 s | | |
| P114 | `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`, seen to pass | 73 s | | |
| P115 | `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`, seen to pass | 2 min 6 s | | |
| P116 | `shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`, seen to pass | 2 min 45 s | | |
| P117 | `shouldNeverWriteOverTheDocumentsThatWereImported`, seen to pass | 110 s | | |
| P118 | `a tag added to an imported relationship keeps every kept value`, seen to pass | 14 s | | |
| P119 | `shouldImportAndExportWithThePackagedApplication`, seen to pass | 2 min 16 s | | |
| P120 | `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`, seen to pass | 3 min 0 s | | |
| P121 | `the editor opens the workspace of every official CALM example`, seen to pass | 11 s | | |
| P122 | `shouldGiveBackATimelineWhereANodeComesBackOrMoves`, seen to pass | 2 min 11 s | | |
| P123 | `shouldGiveBackTheUrlsOfATimeline`, seen to pass | 3 min 9 s | | |
| P124 | the command of C13, as announced | 0.0 s | | |
| L150 | observation | 9 min 2 s | 2,296,669 | 24,070 |
| L151 | review-observation | 17 min 21 s | 2,626,348 | 25,117 |
| P125 | all the tests: 6110 passed, 0 failed | 26 min 31 s | | |

- [r01](runs/r01/result.md): 157 min 45 s; 70,738,386 tokens read, 833,546 written
- [r03](runs/r03/result.md): 119 min 1 s; 39,129,742 tokens read, 619,916 written
- [r04](runs/r04/result.md): 162 min 13 s; 71,229,094 tokens read, 797,401 written
- [r05](runs/r05/result.md): 133 min 43 s; 56,436,423 tokens read, 742,587 written
- [r06](runs/r06/result.md): 266 min 53 s; 64,012,069 tokens read, 691,171 written
- [r02](runs/r02/result.md): 101 min 8 s; 30,348,488 tokens read, 327,530 written
- [r07](runs/r07/result.md): 71 min 59 s; 19,983,990 tokens read, 217,003 written

In all: 1146 min 25 s; 372,801,977 tokens read, 4,636,622 written. Stopped 9 times before the end, then gone on. What L77 and L103 and L116 had used is not known. Cost: 149.186032 $, unknown for 3 launches more. Limit: 70.00 $; raised to 120.00 $ by q-1, passed on by an assistant, then to 150.00 $ by q-4, passed on by an assistant.

## To keep the work, or to drop it

Origin `main`, as known on this machine: no commit that this work lacks.

To keep it:

    git switch main && git merge --no-edit runizer/20270101-an-architect-opens-in-2a2e

To drop it:

    git switch main && git branch -D runizer/20270101-an-architect-opens-in-2a2e
