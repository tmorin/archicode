# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r07`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

Test data and tests only: nothing under `src/main` changes, since the official timeline already imports, exports saying the same, is accepted and opens (E86, E93, E95).

Copy: clone https://github.com/finos/architecture-as-code with `git clone --depth 1 --no-tags` into a new folder of `.runizer/local/try/`; a node script kept in another folder copies `calm/architecture/calm.timeline.json` with `fs.copyFileSync` to `src/test/resources/calm/official/calm/architecture/`, and its blob id is checked (D126). No repository reached: hand back. `LICENSE` and `NOTICE` are already there.

`official/PROVENANCE.md`: the title and introduction say architectures and timelines; `What is copied` adds: each `.json` file with a top-level `moments` list, under no folder of tests or fixtures, that is a CALM 1.4 document (with the CALM 1.4 timeline `$schema` the official tool reports no `json-schema` error). The line that leaves `calm.timeline.json` out goes; the list of what is left out says that only architectures and timelines are imported, and that the draft timeline schema and the extracts written in documentation pages are not copied (X8). The fenced block gains `00ec9947ac27ebdb65a870bf3ea6884975941955 calm/architecture/calm.timeline.json`.

`CalmExportTest.CalmTool.errors` takes the working folder and judges a timeline as one (D124).

`CalmImportRoundTripTest`: the provenance test counts 37 and pins the SHA-256 of E94. `shouldGiveBackEveryOfficialExample` tells a timeline by its top-level `moments`, asserts 36 architectures and that the one timeline is `calm/architecture/calm.timeline.json`, all in the same `assertAll`. Architectures: as today, judged as D123 says. Timeline: copy the files of its folder into a temporary folder, import from there, delete it, export with `assertExportsWithNoWarning`; compare `saidOfTimeline` of the copy with that of the export; check the exported `$schema` (`CalmMapper.TIMELINE_SCHEMA`, and `CalmMapper.SCHEMA` for each architecture); then require a report with no error for the timeline and each architecture it names, at the start and after export (D123).

`CalmImportTest.shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens`: 37; it already takes every `.json` file of the copy. Regenerate `official-workspaces.json` by running that test alone: `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false -Dtest=\*#shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens -Darchicode.golden.regenerate=true`. The diff adds one document; the 36 others do not change.

`calm-import-workspace.test.js`: 37 workspaces, the plateaus of the timeline drawn one by one (D125), its header comment says timeline too. `src/test/CLAUDE.md`: its two lines on the official copy say architectures and timeline.

Not run here: the Java and JavaScript tests as they will be written. The measures were made with the packaged jar, the official tool and the editor harness.

## How each check is answered

- **K61.** `shouldGiveBackEveryOfficialExample` keeps the 36 architectures, now judged from the folder of their copy, and adds the timeline: same `saidOfTimeline` at start and after export, no export warning, and no error from the official tool on the timeline and its five architectures on either side (D123, D124). Measured on the jar: same (E86, and again in this step), 36 with nothing beyond and no error for the timeline (E93)
- **K62.** the file is copied with `copyFileSync` at its path in the repository and listed with its blob id; the provenance test compares the block with every file of the copy, so no file more, and pins 37 documents (E94, D126)
- **K63.** `PROVENANCE.md` states the rule for a timeline, which the official one meets (E92), and no longer lists `calm.timeline.json` as left out
- **K64.** the editor test opens 37 stored workspaces and draws each of the five plateaus of the timeline, checking which one is drawn and that `problemsOf` is empty (D125); all five were seen to draw with no problem (E95)
- **K65.** the Java test imports the copied timeline from its folder and compares every written file, those under `manifests/plateaus/` included, with the stored ones; the import is the same from run to run apart from the id (E96)

## Chosen, not confirmed

- **D123.** Every judgement of `shouldGiveBackEveryOfficialExample` runs the official tool with the folder of the copy of the document as its working folder, the document given by its path: for an architecture, its start, its judged 1.4 start and its export; for the timeline and its five architectures, start and export alike from `official/calm/architecture/`. Nothing is copied beside an export
  - from D121, E93, K61
  - set aside: a temporary folder holding the export and copies of the two detail files: it passes too (measured), with files to copy and keep in step
  - set aside: judging from the project root as today: D121 rules it out
- **D124.** `CalmExportTest.CalmTool.errors` becomes `errors(Path document, Path report, Path folder)`: it runs the tool in `folder` with the script, document and report as absolute paths, with `--timeline` when the file name ends with `timeline.json` and `-a` otherwise; an empty result still means no report. Its only caller changes with it, and `accept` stays as it is
  - from E92, D123, K61
  - set aside: copying the start to a file named `timeline.json` to use `accept`: it runs from the project root
  - set aside: the private `errors(Path)` of the round-trip test: it finds no error when the tool stops
- **D125.** In the editor test, for `calm/architecture/calm.timeline.json` only: the plateaus of the opened workspace are exactly `baseline`, `calm-2`, `calm-3`, `calm-4`, `calm-5`; each is drawn with `drawPlateau`, and it is a failure when the band does not show it as drawn or `problemsOf` says something
  - from D122, E95, K64
  - set aside: drawing whatever plateaus the workspace has: an import that made one only would pass
  - set aside: drawing the plateaus of the 36 architectures too: they have `baseline` alone, already looked at on opening
- **D126.** The timeline is copied from a fresh clone by a script kept outside it, and taken only if its blob id is the one of E94: it then is, byte for byte, the file of commit 29d6e17, even if the head of the repository has moved. If the id differs, commit 29d6e17 itself has to be fetched; if that cannot be done, the task hands back
  - from FR24, E94
  - set aside: renewing the whole copy at a newer head: the run asks for the commit of r02
  - set aside: taking the file of the newer head: it is not the file of that commit
  - set aside: writing the file by hand: the run rules it out

## Ways set aside

- renaming the copied timeline `timeline.json` so that the helper judges it as one
  - the copy keeps each document at its path in the repository
- the existing `assertGivesBack` for the official timeline
  - it judges with `accept`, from the project root, where the start of `calm-3` already has an error (E88), and it would judge `calm.timeline.json` as an architecture
- a second test, and a second stored file, for the timeline
  - the checks name the existing tests, which already walk the whole copy

## Chosen while coding, not confirmed

- **D127.** The editor test fails if no stored workspace is the official timeline's, besides counting 37, so that the five plateaus cannot go undrawn in silence
  - by T1
  - from K64, D125
  - set aside: the count of 37 alone: a renamed or replaced document would be opened on `baseline` only and pass

## Facts

- **E92.** The official tool judges the timeline only with `--timeline`: judged as an architecture with `-a`, the official timeline gets an error. `--timeline` writes a JSON report and does not load the architectures that the moments name (a timeline naming a missing file has no error), so each architecture is judged on its own. Under the CALM 1.4 timeline `$schema` the official timeline has no error, so it is a CALM 1.4 document by the rule used for architectures
  - command:node .runizer/local/try/scripts/timeline.js ., command:node .runizer/local/try/scripts/timeline.js ., repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java “val kind = "timeline.json".equals(document.getFileName().toString()) ? "--timeline" : "-a";”
- **E93.** With each judgement run from the folder of the copy of the document, none of the 36 architectures, imported alone and exported, has an error beyond what K61 allows, and the copy folder is left as it was. The exported official timeline and its five architectures, judged by path from `official/calm/architecture/` of the copy, have no error. calm.finos.org was refused here, as the knowledge item on that host says, so the documents that name a pattern were compared under the 1.4 `$schema`; with the host answering it was not measured
  - command:node .runizer/local/try/scripts/examples.js ., command:node .runizer/local/try/scripts/from-copy.js .
- **E94.** The official timeline at the head 29d6e17 is 3916 bytes with no carriage return, and the blob id computed from these bytes is `00ec9947ac27ebdb65a870bf3ea6884975941955` (not compared with git's tree: `git ls-tree` needed an approval). With it, the SHA-256 that the provenance test pins over the documents becomes `62987422c1a0da23e672c585f752437ff280f0673a5b6ad564e94ffedc1b9ab9`; the same script gives today's pin for the 36
  - command:node .runizer/local/try/scripts/timeline.js ., command:node .runizer/local/try/scripts/examples.js .
- **E95.** In the editor harness the five plateaus of the official timeline draw with no problem. Asked for a plateau that does not exist, `drawPlateau` returns without drawing and reports nothing, so a test has to check which plateau is drawn, not only that there is no problem
  - command:node .runizer/local/try/scripts/draw.js ., repo:src/main/editor/application/plateau-choice.js “if (!layers \|\| !AppState.workspace \|\| !AppState.plateauTree \|\| !AppState.plateauTree.nodes.has(id) \|\| layers.blocked)”
- **E96.** Two imports of the official timeline write the same 21 files once the workspace id is set aside, and each import holds one id, so the workspace can be stored and compared as those of the architectures are (about 71 KB more in the stored file)
  - command:node .runizer/local/try/scripts/twice.js .
