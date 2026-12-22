---
type: tdd
run: 0245
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: shared node test helpers

## Summary

The node tests under `src/test/javascript` copy the same helpers from file to file: an `open` that builds a sandbox on a folder (52 definitions in 50 distinct bodies), `fakeLayout` (15 copies, 3 bodies), `walk` (18, 4), `filesOf` (19, 10), `click` (18, 5), `lineDiff` (8, 3) and `loadEmbeddedKernel` (5, 5). This run moves each into the support modules that already exist (`harness.js`, `library-page.js`, `layered-folders.js`, `mem-folder.js`, `kernel-wasm.js`), makes every test use them, then sweeps the other verbatim blocks until the net deletion the wave asks for is measured. No test loses an assertion; no product code changes.

## Scope

In: `src/test/javascript/**` (the support modules and the test files that copy a helper), a new node test that fails when a helper is defined again in a test file.
Out: `src/main`, `src/test/java`, `src/test/resources`, the shared `*-cases.json` files (not one line changes), the end-to-end suite `src/test/e2e`, the editor build.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-6 and the phase P3 gate of the wave plan, whose criteria are numbered 1 to 6: criterion 1 (net deletion of 1,000 lines under `src/test/javascript`) is this run's; criterion 6 (the suites) holds for it; criteria 2 to 5 belong to W-7, W-8 and W-9 (criterion 5, byte identity, is untouched here because no output changes, and is proved again by the phase gate).

No gate criterion conflicts with this design: criterion 1 is judged holding below, and no line of the wave plan has to be amended.

Figures at the start of the run: `git diff --shortstat origin/main -- src/test/javascript` prints 272 insertions and 4 deletions (earlier runs of the wave). The criterion reads the whole difference with `origin/main`, so the changes of this run alone must delete 1,772 more lines than they insert for the whole to reach 1,000 net. The seven named helpers hold about 1,700 lines of copies (688 for `open`, 282 `fakeLayout`, 140 `walk`, 184 `filesOf`, 157 `click`, 160 `lineDiff`, 93 `loadEmbeddedKernel`; measured by a scan of top-level definitions), of which the new shared bodies (about 150 lines) and one import line per file (about 120 files) are to be taken off: that alone gives about 1,400, short of 1,772. A scan of 6-line windows finds 6,465 lines in blocks shared by two files or more, so the rest comes from DEC-5 (the other verbatim blocks). The criterion is judged holding by design; task-005 measures it and stops with an escalation if the material is not there.

## Technical Goals

- TG-1: `git diff --shortstat origin/main...HEAD -- src/test/javascript` shows at least 1,000 more lines deleted than inserted once the run is committed (before the commit, the same figure for the working tree is read after `git add -N src/test/javascript`, which makes the new files count: `git diff` leaves a file that is not tracked out, and the two new tests of this run are inserted lines). The sweep aims at 1,600: the runs W-7 to W-9 of the same phase may insert lines under `src/test/javascript` before the gate reads the figure.
- TG-2: no copy of the seven helpers is defined in a test file; each lives once in a support module. A function of the same name that does something else is renamed to say what it does (`textsOf(mem)`, not `filesOf(mem)`), so the guard of DEC-6 has no allow-list for it.
- TG-3: the number of tests and their assertions are unchanged: `npm run test:unit` reports the same count of tests as before the run plus the tests added by DEC-6.

## Non-Goals

No change of what a test checks; no change of a helper's observable behaviour for the files that already use it; no new dependency; no change of the `package.json` scripts; no rewrite of the harness.

## Assumptions

- ASM-1: the copies of one name are not all equal (50 bodies of `open`, 10 of `filesOf`), and a name may cover several functions: `filesOf` is `(dir, prefix)` in `story-player-scene` and two more tests, `(folder, relative, found)` in three, `(folder, workspaceFile)` in six, `(mem)` in `replaces-and-delete-checks` (memory folder to texts), `(files, resolved)` in `changes-map` and `(dir)` skipping the folders named `views*` in `map-links-support`. The first two of these last three (`(mem)`, `(files, resolved)`) are other functions and are renamed, not merged; the third is the shared reader with a `skip`, see DEC-2. Some of the others differ by a name of folder, a plateau drawn, a `confirm` stub, a check `state.fatalError`. The shared helper takes those as options; a body that differs in what it does stays local under a name that says what it does, with a comment of why, and is not counted as a copy.
- ASM-2: `layered-folders.js::openLayered(createApp, memFolder, files, options)` already is the `open` of about a half of the copies (memory folder, `drawn`, `compared`, `hash`, `app`); the others read a directory with `makeDirHandle` and need the same function with a `handle` option.
- ASM-3: `library-page.js` already exports `fakeLayout`, `click`, `run` and `plain`; its `fakeLayout` and `click` are equal to the majority copies (to be checked by task-001 before the copies are removed).
- ASM-4: `harness.js` cannot require `mem-folder.js` or `layered-folders.js` for a cycle: `openLayered` takes `createApp` and `memFolder` as arguments for that reason, which the design keeps.

## Constraints

- CON-1: Node's built-in test runner, CommonJS, no dependency; the files are read by `node --test "src/test/javascript/**/*.test.js"`, so a support file must not be named `*.test.js`.
- CON-2: Prettier and ESLint (`npm run format:check`, `npm run lint`, `--max-warnings 0`) pass on every file touched; Prettier may need two `--write` passes.
- CON-3: the coverage of the editor (`npm run test:coverage`) is unchanged in kind: tests keep reaching the same code.
- CON-4: the page opens from a disk is a product rule and not touched; the helpers only read `target/editor-webapp` as before.
- CON-5: one verification builds into the shared `target/`: the tasks run in one chain.

## Current State

The seven helpers and their copies are measured in the Summary. `viewpoint-kernel/harness.js` (557 lines) holds `createApp`, `makeDirHandle`, `openFixture`; `library-page.js` (283) holds `startPage`, `fakeLayout`, `click`, `run`, `plain`; `layered-folders.js` (138) holds `openLayered`, `compareWith`; `mem-folder.js` (143) holds `memFolder`, `fixtureFiles`; `kernel-wasm.js` (16) holds `readKernelWasm`. The top-level `map-links-support.js` holds its own `filesOf` and `walk`. The tests of the Map at the top level (`map-links-*`, `map-highlight-*`) copy `open`, `fakeLayout` and `walk`.

## Proposed Design

DEC-1: inventory first. task-001 writes a scratch script (not committed, kept in the scratchpad) that lists every definition of the seven names with its body, groups equal bodies and records, in the run document, the counts and the figure of `git diff --shortstat origin/main -- src/test/javascript`. It decides, per name, the signature of the shared helper from the groups (ASM-1).

DEC-2: where each helper goes, by dependency order so that no cycle appears:
- `loadEmbeddedKernel` (the instantiate-and-call wrapper with `raw`, `compare`, `compute`) into `kernel-wasm.js`, the module that already reads the bytes. The copies differ in the entries they expose (`compare`, `change`, `patches`, `sibling-candidates`); the shared one exposes the union (`call(name, input)` plus the three wrappers), so a test uses the entry it needs.
- `lineDiff` into `mem-folder.js` beside `fixtureFiles`, or into a new `text-diff.js` if task-001 shows it has no relation with folders; one body (the 21-line one used by six files).
- `filesOf(dir, prefix)` and `walk(dir, base, out)` into `mem-folder.js` (they read a directory into the object `memFolder` takes); the shared reader takes an optional `skip(name)` so that `map-links-support.js::filesOf`, which leaves out the folders named `views*`, is deleted and `openWorkspace` calls the shared reader with that `skip` (a plain re-export would change what it reads); no test imports that `filesOf`, so its export goes too and the guard of DEC-6 sees no definition in that file.
- `fakeLayout`, `click` stay in `library-page.js`; the copies are deleted and the files import them. The variants of `click` with a different set of arguments (`ui-fixes.test.js` has `detail`, `inside`) get optional parameters or stay local if they differ in what they do.
- `open` becomes `openLayered` with two additions: `handle` (a directory handle instead of memory files) and `check` (assert `state.fatalError === null`), or a thin `openApp` beside it if the signature gets unclear. The copies that do something no option expresses stay local.

DEC-3: migration is mechanical and by name, one name at a time, each followed by `npm run test:unit` on the files touched (`node --test` with the list), so a failing file is attributable. A copy is replaced by an import only if its body equals the shared one after ASM-1's options; otherwise it is renamed to say what it does, or left, and noted in the run document.

DEC-4: a copy that differs only by identifiers (a name of folder, a plateau) is replaced by a call with options; the call lines are kept short (one line per file where possible) so that the deletion is real, not moved.

DEC-5: the second sweep. After the seven names, task-005 re-runs the scan of 6-line windows over `src/test/javascript`, takes the blocks that repeat in five files or more (for instance `const plain`, `const run`, the `LAYERED` constant with its `makeDirHandle`, the `fakeLayout` fragments, the `sandbox.handleAppClick({...})` blocks, `memFolder(files)` set-ups) and moves them into the same support modules with the same rules, until TG-1 is measured. Constants repeated verbatim (`LAYERED`, `HARBOUR`, paths) move once into `editor-files.js` or `mem-folder.js`.

DEC-6: a guard test, `src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js`, reads every `*.test.js` and fails with the file and the name when one defines `open`, `fakeLayout`, `walk`, `filesOf`, `click`, `lineDiff` or `loadEmbeddedKernel` at the top level, as `function`, `async function` or `const`/`let` (a local function of another name or a call is not caught); it reads the test files of the whole tree, `viewpoint-kernel/` and the top level, and the support modules that are not `*.test.js` (`map-links-support.js`, `story-player-page.js`). It carries an allow-list of files named with a reason, empty if possible. A test of the test: it is run on a string with and without a copy.

DEC-7: nothing else of the tests is touched: no assertion is rewritten; a file keeps its describe and test names, so `npm run test:unit` lists the same tests.

### Tests (Test Strategy)

- TS-1: before the migration, `npm run test:unit` is run once and its test count and failures recorded in the run document; after each task the count is the same (plus the tests of TS-2).
- TS-2: the guard test of DEC-6, with its test of the test; one small test per shared helper that was not tested by its callers (`lineDiff` on two texts, `filesOf` on a temporary directory, `loadEmbeddedKernel` returns `compute`).
- TS-3: `npm run format:check`, `npm run lint`, `npm run test:coverage` pass.
- TS-4: `git diff --shortstat origin/main -- src/test/javascript` (after `git add -N src/test/javascript`) is recorded before and after in the run document; the criterion is the difference.

## Security

None: tests only; no input source, no secret, no network.

## Risks

- RISK-1: the bodies are less equal than the names suggest (ASM-1), so the net deletion falls short. Guard: DEC-5's sweep and the measure of task-001; if the material is not there, the run stops with an escalation naming the figure and the criterion is raised to the operator.
- RISK-2: a shared helper changes the behaviour a test relied on (a `confirm` stub, an unchecked `fatalError`). Guard: options, DEC-3's per-name test run, a body that differs in behaviour stays local.
- RISK-3: a cycle of `require` between support modules (ASM-4). Guard: the dependency order of DEC-2; `openLayered` keeps its injected arguments.
- RISK-4: Prettier reformats and gives back lines. Guard: `npm run format` is run before the figure is taken.
- RISK-5: the 272 insertions of earlier runs count against this run's figure. Guard: stated in the PRD Traceability; the figure is the whole difference with `origin/main`, as the criterion reads.
- RISK-6: the figure under-counts the insertions because the new test files are not tracked. Guard: TG-1's `git add -N` before every measure.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-2, DEC-4): where a helper lives and whether to take options. Resolved from the repository: the support modules and their exports were read; the choice avoids a cycle (ASM-4) and follows `openLayered`, which already takes options. The bodies are compared by task-001 before any signature is fixed.
- Q-2 (resolved, risk RISK-1 and DEC-5): whether the seven names suffice for 1,000 net lines. Resolved by the scan of PRD Traceability: they do not, the 6-line windows show the material for the rest; decided by the measure of task-005, not here.
