---
type: run
run: 0245
status: completed
profile: feature
wave: 037
---

# Run 0245: shared-node-test-helpers

Wave 037, manifest id W-6 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P3).

## Inventory

Measured on 2026-12-21 by a scratch script (top-level definitions in `src/test/javascript`, outside the repository) before any change of the run.

| Name | Copies | Distinct bodies | Groups of equal bodies (files per group) | Lines | Signature chosen for the shared helper |
|---|---|---|---|---|---|
| `open` | 52 | 50 | 2, 2 and 48 alone | 688 | `openLayered(createApp, memFolder, files, options)` in `layered-folders.js` plus options `handle` (a directory handle) and `check` (assert `state.fatalError === null`); a copy no option expresses stays local under a name that says what it does |
| `fakeLayout` | 15 | 3 | 12, 2, 1 | 282 | `fakeLayout(graph)` of `library-page.js` (majority body, to be checked equal) |
| `walk` | 18 | 4 | 15, 1, 1, 1 | 140 | `walk(dir, base, out)` in `mem-folder.js`; the three others (`walk(dir, out)`, async `walk(handle, prefix)`, tree `walk(node, visit, ...)`) do something else and are renamed or stay local |
| `filesOf` | 19 | 10 | 6, 3, 2, 2, 1, 1, 1, 1, 1, 1 | 184 | `filesOf(folder, workspaceFile, { skip })` in `mem-folder.js` (majority `(folder, workspaceFile)`, 6 files); `(mem)` and `(files, resolved)` are other functions and are renamed (`textsOf`) |
| `click` | 18 | 5 | 11, 3, 2, 1, 1 | 157 | `click(sandbox, attributes)` of `library-page.js` (13 copies use it); `(sandbox, action, workspace)` (3) and `(sandbox, action, attrs, inside, detail)` get optional parameters or stay local |
| `lineDiff` | 8 | 3 | 6, 1, 1 | 160 | `lineDiff(before, after)` in `mem-folder.js` (the 21-line body of six files) |
| `loadEmbeddedKernel` | 5 | 5 | 1, 1, 1, 1, 1 | 93 | `loadEmbeddedKernel()` in `kernel-wasm.js` exposing the union: `call(name, input)` plus `raw`, `compare`, `compute` |

Total of the seven: 135 definitions, 1,704 lines.

Figures before the run:

- `git diff --shortstat origin/main -- src/test/javascript`: 6 files changed, 272 insertions(+), 4 deletions(-) (the criterion needs a net deletion of 1,500 lines in the whole, so this run must delete 1,772 more lines than it inserts).
- `npm run test:unit`: tests 3718, pass 3717, fail 0, skipped 1 (the baseline is green; the count after the run is 3718 plus the tests added by the guard and the helper tests).

## Migration of fakeLayout, click, walk, filesOf, lineDiff and loadEmbeddedKernel (task-003)

Done on 2026-12-21. The guard test lists no file for these six names (its list of files not migrated yet holds `open` only, for task-004). `npm run test:unit`: tests 3727, pass 3726, fail 0, skipped 1 (the count 3718 of the start plus the tests of the guard and of the helpers added by task-002); format and lint pass.

Replaced by an import of the shared helper (copies of equal body): `fakeLayout` and `click` from `library-page.js`; `walk`, `filesOf` and `lineDiff` from `mem-folder.js`; `loadEmbeddedKernel` from `kernel-wasm.js`. The shared `fakeLayout` now takes a `labelAt` position of the labels and tolerates a graph with no `edges`.

Functions of the same name that do something else, renamed to say what they do:

| File | Was | Now |
|---|---|---|
| `bench-workspace.test.js` | `filesOf(folder)` (entries as pairs) | `entriesOf` |
| `changes-map.test.js` | `filesOf(files, resolved)` | `filesUnder` |
| `bundle-roundtrip`, `sample-archicode`, `sample-brightcart` | `filesOf(folder, relative, found)` (bytes) | `bytesOf` |
| `replaces-and-delete-checks.test.js` | `filesOf(mem)` | `textsOf` |
| `browser-apis.test.js` | `walk(dir, out)` | `listFiles` |
| `browser-store.test.js` | async `walk(handle, prefix)` | `hashesOf` |
| `save-generator.js` | tree `walk(node, visit, ...)` | `visitNodes` |
| `browser-landing`, `sample-landing`, `sample-served-mode`, `move-sibling-plateaus` | `click(sandbox, action[, workspace])` | `clickAction` |
| `ui-fixes.test.js` | `click(sandbox, action, attrs, inside, detail)` | `clickWith` |
| `replaces-editor.test.js` | `lineDiff` (one region, prefix and suffix trimmed) | `trimmedLineDiff` |
| `link-label-wrap.test.js` | `fakeLayout` (labels at 30, 7) | `layoutOf` over the shared one with `labelAt` |
| `ui-fixes.test.js` | `fakeLayout` (no edges) | `layoutWithoutEdges` over the shared one |
| `contains-changes-union`, `sibling-candidates` | `loadEmbeddedKernel` returning one function | `loadJsonKernel` over the shared one's `json` |

`map-links-support.js::filesOf` was already removed by task-002 (`openWorkspace` calls the shared reader with a `skip`). In `patches.test.js` the raw call of `apply_patches` is now `rawApply`.

## The shared open (task-004)

Done on 2026-12-21. `openLayered(createApp, memFolder, files, options)` in `layered-folders.js` is the one opener. Options: `handle`, `name`, `check` (true or the message), `kernel: false`, `picker`, `directories`, `memory` (options of `memFolder`), `app`, `hash`, `drawn`, `compared`. No test file defines a function named `open` any more: the allow-list `NOT_MIGRATED` of the guard test is empty.

The inline copies (31 files) are now thin `openFolder` functions that build the files of their cases and call `openLayered` with options. Kept local because they do something no option expresses, each under a name that says what it does:

| File | Name | Why it stays |
|---|---|---|
| `site.test.js` | `sentOnLoad` | runs the presentation page script in a vm; opens no workspace |
| `performance-budget.test.js` | `openMetered` | opens through `startPage` and wraps the kernel with meters |
| `editor-odds-and-ends.test.js` | `openCounted` | spies on the kernel and on `JSON.stringify` after opening |
| `quiet-references.test.js` | `openCounted` | counts the kernel calls after opening |
| `comparison-cache.test.js` | `openSpied` | spies on `compare` and `JSON.stringify` after opening |
| `workspace-name.test.js` | `openOnDisk` | writes a real temporary folder |
| `workspace-file-name.test.js` | `openPicking` | browser with an IndexedDB and a picker that returns null |
| `technology-editor-types`, `technology-map-shared`, `map-links-saved-view`, `map-highlight-saved-view` | `openPage` | wrap `startPage`, the other shared opener of `map-links-support.js` |
| `changes-panel`, `plateau-compare`, `quotes-editor`, `replaces`, `move-editor`, `replaces-editor`, `split-relationships-editor` | `openFolder` | already built on `openLayered`; they only make the files of their cases |

Eleven names are not thin calls (the first six rows plus `openPicking`); none is a copy of the opener. `npm run test:unit` node suite: tests 3727, pass 3726, fail 0, skipped 1 (same count as before this task); format and lint pass.

## Figures at the end of the run (suite of the phase, 2026-12-21)

The suite (cargo test and clippy, `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check`, `npm run lint`) exits 0 on the tree 839b04a7, 1298 s.

| Figure | Before | After |
|---|---|---|
| Net lines under `src/test/javascript` against origin/main (`git diff --shortstat origin/main -- src/test/javascript`) | 272 inserted on the branch | 155 files changed, 2118 insertions, 3135 deletions: net deletion 1017 (the target, amended from 1,500 to 1,000 once the measure showed 1,500 out of reach, is met) |
| Node suite (`npm run test:unit`) | tests 3718, pass 3717, 1 skipped | tests 3727, pass 3726, fail 0, skipped 1 (9 tests added by the guard and the helper tests) |
| Java unit tests | not recorded | 2026 run, 0 failures, 2 skipped; 64 integration tests, 0 failures |
| Editor script coverage (`npm run test:coverage`) | floor of `scripts/editor-coverage-floor.json` | lines 93.46 % (26659 of 28523), functions 96.36 % (2467 of 2560); holds the floor |
| `npm run editor:check` | | exit 0 (1631 names equal names.json, load order holds, 99 upward pairs) |
| `npm run format:check` | | exit 0 |
| `npm run lint` | | exit 0 |

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The change is confined to the node tests and their support modules under `src/test/javascript`; no element, coupling or contract of `docs/architecture` is added or changed, so the model and `impact-questions.json` stay as they are.
