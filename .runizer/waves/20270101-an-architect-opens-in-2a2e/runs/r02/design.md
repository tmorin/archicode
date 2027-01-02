# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r02`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

No change to the program is expected: the 36 documents already import, export the same and open (E87). The run adds the copy, its provenance, the stored workspaces and four tests. If a test fails on a document, the fix goes in `src/main/java/io/morin/archicode/importer/` or `export/` (`CalmMapper`, `CalmOverlay`), never in the copied document.

The copy. The task fetches with the one allowed command into `.runizer/local/try/aac` (E85; that folder does not last from one step to the next) and copies with a `node` script kept in `.runizer/local/try/` (`fs.copyFileSync`, E93; no document is retyped) into `src/test/resources/calm/official/<path in the repository>`: the documents of D119, `LICENSE` and `NOTICE` (D121). It writes `PROVENANCE.md` there (D123). Nothing of the clone is run. If the fetch fails, the run hands back. If the head is no longer 29d6e17, D119 is applied to the new head, `PROVENANCE.md` names it and the test of K57 pins its figures.

The workspaces. `official-workspaces.json` (D122), beside `official/` and not inside it, is written by the test of K60 with `-Darchicode.golden.regenerate=true`, never by hand.

Tests:

- `CalmImportRoundTripTest`: `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` (K57) and `shouldGiveBackEveryOfficialExample` (K56).

- `CalmImportTest`: `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` (K60).

- `calm-import-workspace.test.js`: `the editor opens the workspace of every official CALM example` (K59). `problemsOf` moves from `shipped-files.test.js` to a module `viewpoint-kernel/problems-of.js` that both tests require, so the rule of "no mistake" is written once.

- `CalmExportTest.CalmTool` gains the method of D124.

`src/test/CLAUDE.md` gains a short paragraph beside "The CALM import golden": where the copy is, how it is renewed, how the stored workspaces are regenerated. Beyond the files of the run's line, this touches `CalmImportTest.java`, `CalmExportTest.java`, `shipped-files.test.js`, the new module and `src/test/CLAUDE.md`. `ShippedFilesTest`, the `SHIPPED` list, the mistake sweep and `byte-identity.sh` see no new workspace.

Load and failure. The official tool runs at most three times for each document (108 runs for 36; their time was not measured). Each Java and editor test names every document that fails. Where calm.finos.org is reachable, the tool may load patterns and requirements from it; start and export are judged the same way, and only a fetch that fails for one of the two would make the test fail wrongly.

## How each check is answered

- **K56.** The test takes every `.json` file under `calm/official/` and requires 36, so an empty folder cannot pass. For each: it imports a copy, deletes the copy, exports, and applies the existing `assertSaysTheSame` (D2, with the 1.4 `$schema`). It then judges as D120 says with the report of D124: when the start as it stands gives a report with no error, the export has no error; otherwise the start with the 1.4 `$schema` must give a report, and the export has no error beyond its errors. E87 and E88 measured that this holds at 29d6e17. E87 read numbers as JavaScript does, while this test reads decimals as written: if that shows a difference, the program is fixed
- **K57.** The test walks `calm/official/`, `PROVENANCE.md` aside, computes each git blob id (SHA-1 of `blob <length>`, a zero byte and the bytes), and compares the lines `<id> <path>` with the block of D123. It also asserts 36 documents, the SHA-256 of their sorted lines and the ids of `LICENSE` and `NOTICE`, as K57 gives them. A file copied with `fs.copyFileSync` keeps its bytes, and no Prettier pattern of the project covers these files
- **K58.** `PROVENANCE.md` names https://github.com/finos/architecture-as-code, the commit, Apache-2.0 (`LICENSE` and `NOTICE` beside it) and the rule of D119 in words. It lists what is left out with its true reason: the two `bad-rest-api.json`, by path (nodes with no `unique-id`, which CALM 1.4 requires); `conference-secure-signup-amended.arch.json` (the 1.4 schema refuses its flows); `calm/architecture/calm.timeline.json` (a timeline, not an architecture; the architectures it names are copied); the test and fixture folders (files made to test the tools, not published as examples); patterns, control requirements and flow files (only architectures are imported)
- **K59.** The test reads `official-workspaces.json`, requires 36 entries, opens each one with `memFolder` and `openLayered`, and requires `problemsOf(state)` to be empty: no fatal error, no manifest in error, no reference declared twice, no file left unread. E87 opened these workspaces with no mistake
- **K60.** The test imports every document of `calm/official/` into a temporary folder, replaces the id read from the `calm.workspace` tag by the fixed one, and compares the whole map with `official-workspaces.json`: the same documents, the same files, the same texts. It also loads each imported folder with `workspaceFactory.create`, so the command line loads what the project ships (E33)

## Chosen, not confirmed

- **D122.** The workspaces the editor test opens are held in one file, `src/test/resources/calm/official-workspaces.json`: `{"<path of the document>": {"<path of a file of its workspace>": "<text>"}}`, with the workspace id replaced by `00000000-0000-0000-0000-000000000000`. No `.archicode.yaml` file is added to the project
  - from FR27, E89, E33
  - set aside: a folder for each workspace, as `calm/expected/`: 36 more shipped workspaces in the lists and the mistake sweep, and the test of the official tool on shipped workspaces would, as supposed, fail on some
  - set aside: 36 folders with the workspace file under another name: about 340 files in a form nothing opens
- **D123.** Contract of `PROVENANCE.md`: one fenced block holds a line `<git blob id> <path in the repository>` for each copied file, `LICENSE` and `NOTICE` included, and nothing else; the test of K57 reads that block
  - from FR26, K57
  - set aside: a second file for the list: it would be written twice
  - set aside: a Markdown table: more to parse for the same lines
- **D124.** The judgement of D120 reads the JSON report of the tool, through a new method of `CalmExportTest.CalmTool` that runs `validate -f json -o <file>`. An error is an entry of severity `error`, compared as (code, path, message), and all documents are judged from the same working folder. No report fails the test for the judged start and for the export; for the start as it stands it means "not accepted"
  - from D120, E91, K56
  - set aside: the `errors()` helper, which reads the printed report: with no report it finds no error and the test passes

## Ways set aside

- the editor test imports the documents itself
  - no JavaScript test starts Java (E89)
- copying the documents with the tool that writes files
  - it would retype about 36 third-party documents, with no assurance of the same bytes
- judging every start only as it stands
  - set aside by D120: the tool gives no report on 10 of the 36

## Chosen while coding, not confirmed

- **D125.** Errors are counted when compared: an error that the export has more often than the judged start is one beyond it
  - by T2
  - from D120, D124
  - set aside: comparing them as sets: a second copy of the same error would pass
- **D126.** A report whose `hasErrors` does not agree with the errors read from it fails the test
  - by T2
  - from D124
  - set aside: trusting the lists alone: a report of another shape would show no error and the test would pass
- **D127.** `official-workspaces.json` is indented JSON with its documents and file paths sorted and a final line feed. The test compares it after parsing, so its layout alone makes no failure
  - by T3
  - from D122
  - set aside: comparing the bytes of the file: a line-end or layout difference would fail with no difference in what the import writes

## Facts

- **E90.** In this step (2027-01-02) the head of the official repository was still 29d6e17086ecd98952d7cc9c879a38c00d78a57f, read in the clone's `.git/shallow`, so the figures of K57 are those a fetch gets today
  - command:git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/loc…
- **E91.** The JSON report of the official tool names a node or a relationship in `path` by its `unique-id`, not by its place in a list, and `-o <file>` writes the report alone, apart from the log lines
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/m/probe.archi…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/m/schema.arch…
- **E92.** Judged against its own pattern (the URL mapped to the local file), the qcon scenario2 `trades-api-and-mcp` example has errors as it stands, one of them of the pattern (`required-pattern`). Where calm.finos.org serves that pattern, this start is therefore not accepted and the export is compared with the start under the 1.4 `$schema`. Only this one of the 10 documents was tried, and what the address serves was not measured
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/aac/conferenc…
- **E93.** The project's permission settings let an agent run `node`, and do not list `cp`, so files can be copied byte for byte by a `node` script
  - repo:.claude/settings.local.json “"Bash(node:\*)"”
- **E94.** This step did not recompute the list of the 36 documents, its digest or their sizes: running a Python script for it needed an approval, and no other way was tried. They rest on E86 and K57
  - command:python3 -I .runizer/local/try/m/list.py .runizer/local/try/aac .runizer/local/try/m/kept.jso…
- **E95.** 10 examples name a pattern in `$schema`. Under the 1.4 `$schema`, 5 of them have no error and 5 have some, and those 5 also have errors against the pattern file of their own scenario in the repository. So K56 should end the same where calm.finos.org can be reached, supposing it serves those same pattern files (not measured)
  - by T2
  - command:node .runizer/local/try/patterns.js, command:node .runizer/local/try/own.js
