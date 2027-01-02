# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r02`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

Each official CALM 1.4 architecture example, copied unchanged from finos/architecture-as-code at one commit with its licence and a provenance that lists what is left out and why (D4), imports, opens in the editor with no mistake, and exports saying the same thing, accepted by the official tool (in the sense of D5 for one it refuses at the start). What the mapping had not foreseen is fixed. The copy is a read-only fetch, into the folder for tries first. If the repository cannot be reached, the run says so and hands back: no document written by hand takes the place of an official one. Timeline examples are r07's.

- **C5.** Each official example of CALM, copied unchanged into the project with its licence, is imported and then exported with a result that says the same thing as at the start and that the official tool accepts
  - from N3, E13, E22, D4, D5
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
- **C16.** The editor opens with no mistake the workspace that the import writes from each official example
  - from N1, E33, D4
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`

## Functional requirements

- **FR24.** The project holds every example of D119, byte for byte, from one commit of the official repository: 29d6e17, or the later one that the fetch of that day gets
  - from C5, D119, D121, E85
- **FR25.** The `LICENSE` and `NOTICE` of that commit are with the copy, byte for byte
  - from C5, D121
- **FR26.** `PROVENANCE.md` names the repository, the commit, the licence and each copied file with its git blob id. It also lists what is left out and why: at 29d6e17, the two files whose nodes have no `unique-id`, the workshop document whose flows the 1.4 schema refuses, the timeline, and the test and fixture folders
  - from C5, D119, E86
- **FR27.** Each workspace that the editor test opens is what the import writes today from a copied document, the workspace id aside, and no copied document lacks one
  - from C16, E89

## Non-functional requirements

None is written.

## Checks

- **K56.** Does each architecture example of the copy (36 at 29d6e17; timeline examples are r07's) import, then export a document that says the same thing (D2) and that the official tool accepts as D120 says?
  - from C5, D120
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryOfficialExample`
- **K57.** Are the documents of the copy exactly those that `PROVENANCE.md` lists, each with the git blob id it gives, `LICENSE` and `NOTICE` too? For 29d6e17: 36 documents; the SHA-256 of their lines `<blob id> <path>` (one space, a line feed after each, sorted by repository path) is 121e503da8052418ecb9e074a497d3ecbfb8bf7f7884f148bcc9c70fcc858e06; `LICENSE` is f24de98ce747e0ad8264491113b12444772b0f6b and `NOTICE` 87d9b875cd71e821a51c9cfd6b3bbc97e78d92de.
  - from FR24, FR25
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldHoldTheOfficialExamplesAsTheProvenanceListsThem`
- **K58.** Does `PROVENANCE.md` name the repository, the commit and the licence, and give for each thing left out a reason that is true of it, none being that it was hard?
  - from FR26
  - seen by a reading of src/test/resources/calm/official/PROVENANCE.md: no test can say that a reason given for leaving a file out is true
- **K59.** Does the editor open the workspace of every copied architecture with no mistake: no fatal error, no manifest in error, no reference declared twice, no file left unread?
  - from C16
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › the editor opens the workspace of every official CALM example`
- **K60.** Is each workspace that K59 opens what the import writes today from its document, the workspace id aside, with one for each copied document?
  - from FR27
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens`

## Left out

- **X8.** The timeline example `calm/architecture/calm.timeline.json` as a timeline; the architectures it names are copied here as architectures
  - timeline examples are r07's
- **X9.** Copying the patterns, control requirements and flow files that an example names
  - only architectures are imported, and the tool reports the same missing file on the start and on the export

## Chosen, not confirmed

- **D119.** An official architecture example is each `.json` file of the repository that has a top-level `nodes` list, lies under no folder named `test`, `tests`, `test_fixtures`, `test-fixtures`, `fixtures` or `__fixtures__`, and is a CALM 1.4 document: with the 1.4 `$schema`, the official tool reports no `json-schema` error on it. At 29d6e17 these are 36 files: 6 of `examples/`, 12 of `docs/`, 7 of `calm/architecture/`, 10 of `conferences/` and the sample of the VS Code plug-in.
  - from C5, E86
  - set aside: only `examples/` and documentation pages chosen by hand: no rule would say what was passed over
  - set aside: copying the test and fixture files too: they are made to test the tools, not published as examples
  - set aside: copying the workshop document whose flows the 1.4 schema refuses: it imports and exports the same, but D4 asks for CALM 1.4 documents
- **D120.** For the judgement only, the start is judged with its `$schema` replaced by the 1.4 one that the export writes. Where the tool accepts the copy as it stands, it must accept the export with no error; otherwise the export has no error that the judged start lacks. Errors are matched by what they say and the thing they are about, not by its place in a list. A judgement that gives no report fails.
  - from C5, E88
  - set aside: judging every start only as it stands: the tool gives no report on 10 of the 36, and 5 of their exports would count errors that the start was never judged for
  - set aside: mapping each `$schema` address to its pattern with `-u`: the export names the 1.4 schema, so only the start would be checked against the pattern
- **D121.** The copy is in `src/test/resources/calm/official/`, each document at the path it has in the repository, with `LICENSE`, `NOTICE` and `PROVENANCE.md` at the top of that folder
  - from C5
  - set aside: one flat folder: several documents of the repository have the same file name

## Facts

- **E85.** The official repository can be fetched with the one command that the project's permission settings allow. On 2027-01-02 its head was commit 29d6e17086ecd98952d7cc9c879a38c00d78a57f, under Apache-2.0 with a NOTICE file. `git ls-remote` and `git -C … log` needed approval and were not run; the commit was read in the clone's `.git/shallow`. The folder for tries is removed after this step, so whoever writes the copy fetches again and gets the head of that day.
  - command:git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/loc…, repo:.claude/settings.local.json “Bash(git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/local/try/aac)”
- **E86.** At that commit, 39 `.json` files outside test and fixture folders have a top-level `nodes` list, and 83 more are inside such folders. Of the 39, two (`bad-rest-api.json`, twice) have nodes with no `unique-id` and the import refuses them, and the 1.4 schema refuses the flows of one (`conference-secure-signup-amended.arch.json`). That leaves 36.
  - command:node .runizer/local/try/try-examples.js
- **E87.** The program already handles these documents: the 36, and the workshop one left out, import, then export with no warning, with no difference in the sense of D2, and the editor opens each of the 37 workspaces with no mistake. Nothing was found that the mapping had not foreseen. What is missing is the copy, its provenance and the tests. Measured with throwaway scripts on a jar packaged from the current code; the comparison read numbers as JavaScript does.
  - command:node .runizer/local/try/try-examples.js, command:node .runizer/local/try/editor.js
- **E88.** As they stand, the official tool gives no report on 10 of the 36, whose `$schema` is a pattern or a `calm://` address that it could not load here (the session's proxy refused calm.finos.org). With the 1.4 `$schema` put on the start, it judges all 36, and each start and its export have the same errors: 26 have none, 10 have some (files named by a relative path, which the tool looks for from its working folder, and hosts it does not allow). The import already warns that the export replaces such a `$schema`.
  - command:node .runizer/local/try/as14.js, command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/aac/conferences/…
- **E89.** No JavaScript test starts Java, so the workspaces that the editor test opens have to be files of the project. The 36 workspaces are 340 files (385 KB). As shipped `.archicode.yaml` folders they would also enter `shouldWriteOnlyWhatTheOfficialToolAccepts`, which, as supposed from E88 and not run, would fail on the exports of the documents with errors. A stored form with no `.archicode.yaml` file would avoid that.
  - repo:src/test/CLAUDE.md “`shouldWriteOnlyWhatTheOfficialToolAccepts` exports every workspace file the repository ships (`src/test/workspaces` and `docs/architecture` included) and lists them in `SHIPPED`, those the export refuses in `REFUSED` with what it says”, command:node .runizer/local/try/size.js
