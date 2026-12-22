---
type: tdd
run: 0249
status: proposed
wave: 037
date: 2026-12-22
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: node-type rules pilot

## Summary

The rules about the types of nodes (`settings.node-types`) are written twice: `NodeTypes.java` (271 lines) and `src/main/editor/model/node-types.js` (183 lines), each word for word, and held together by two shared cases files (`node-type-cases.json`, `node-type-look-cases.json`). This run moves the family behind one new kernel entry, `node_types`, that both hosts call, and measures what that costs and saves, so that the wave can decide whether the other twinned families (dangling references, comparison words, view recipes) should follow. "Keep them twinned" is a valid outcome: the pilot's code then stays only if it removes lines (wave Risks), and the run says so.

## Scope

In: a new module `src/main/rust/viewpoint-kernel/src/node_types.rs` with its entry in `lib.rs`; `ViewpointKernel.java` (one method) and `NodeTypes.java` plus its callers `LayerLoader`, `WorkspaceFactory`, `KernelViewpointFactory`, `GenerateViewsCommand`, `GetViewsQuery`, `Item`, `ViewpointService`; in the kernel one more row of the table of entries of `abi_tests.rs`; in the editor `kernel-bridge.js`, `node-types.js`, `layer-loader.js` (its `layerProblemsOf` too, which reads the errors of the types), `move.js`, `commit-pipeline.js`, `left-panel.js`, `diagram-states.js`, `names.json`; the tests that read the two cases files (they gain no line, lose none); the notes (`CLAUDE.md` of the kernel, of the command line package, of the workspace package, of the viewpoint package and of the editor and its `application/` folder, which name `shapeProblems`, `lookOf`, `nodeTypeHeldProblem` and the other removed names), the kernel README, and the model `docs/architecture`.
Out: the other rule families (no move beyond the one pilot, wave Non-Goals), any change of a sentence, the YAML reader, the lists `holds` reading in the forms (`typesHeldBy`, `declaredTypeRank`, `typeAbbreviation`: UI queries with no Java twin), a stateful kernel.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-10 and the phase P4 gate of the wave plan, criteria 1 to 5. Criterion 2 is this run's (the decision with its figures, and no removed line of the two cases files). Criteria 1, 4 and 5 are not this run's to make hold but this run can break them: a kernel call added to `views generate` or to a layer load must leave both timings lower than 0.28.0, and byte-identity and every suite must stay green; they are proved by running them (task-006). Criterion 3 belongs to W-11.

No criterion of the phase conflicts with this design. Measured at the start: `NodeTypes.java` 271 lines, `node-types.js` 183 lines; the bench workspaces declare no node type, so the checks cost nothing there and only the looks (one per element drawn) are on the timed path of `views generate`.

## Technical Goals

- TG-1: one kernel entry `node_types` says, for a set of declared types, the sentences of the declarations (label, shape), of the elements of a graph (errors, warnings), of a type held where it is not held, and the look of a type. The sentences are those of today, word for word.
- TG-2: `NodeTypes.java` and `node-types.js` no longer hold the rules they hold twice; every caller reads the kernel.
- TG-3: `node-type-cases.json` and `node-type-look-cases.json` lose no line (`git diff a1d196b HEAD -- ... | grep -c "^-[^-]"` prints 0), and the Java and node tests that read them pass through the kernel.
- TG-4: a recorded decision in the run document on the other families (move them, move some, or keep them twinned), with the lines removed and added in production code (Java, JavaScript, Rust, tests apart) and the bench time of the pilot.
- TG-5: the bench still prints, for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`, a new time lower than the base time of 0.28.0; byte-identity exits 0 with the two exception files unchanged; every suite of criterion 5 is green.

## Non-Goals

No change of any sentence, output or order. No stateful kernel: the entry is a pure function, additive, `compute` and the others stay. No move of the other rule families. No change of the contract version (5).

## Assumptions

- ASM-1: the contract `version` stays 5, as for `compute_many` and `lenient_links`: the entry is new, no existing key moves. Resolved from `ViewpointKernel.CONTRACT_VERSION` and the kernel README.
- ASM-2: the settings reach the kernel as the declarations only: `{ "<type>": { label?, shape?, holds? } | null }` in the order written (`serde_json` has the feature `preserve_order` on in `Cargo.toml`, checked). A value that is not an object is read as no declaration, as `declaredNodeTypesOf` does. Java builds the object from `Settings.NodeType` (label, shape, holds), the editor from `settings.nodeTypes`.
- ASM-3: the sort of the sentences is by UTF-16 code unit, as Java `String.compareTo` and the editor's `compareUnits` do. A Rust `str` sorts by code point, which differs for a supplementary character against one at or above U+E000, so the kernel sorts on `encode_utf16()`. The shape word is lower-cased as Java's `toLowerCase(Locale.ROOT)` and JavaScript's `toLowerCase()` do (Unicode default case mapping, which Rust's `to_lowercase` follows; the one difference, the final sigma, is in neither list of the five words and the shape is echoed lower-cased: a case of it is added to the Rust tests, and the implementer reports it if the three disagree).
- ASM-4: the editor draws left-panel rows and diagram boxes synchronously, possibly before the kernel is loaded (the kernel is loaded lazily by the diagram page, the story scene and the Plateaus page; `loadedKernel` is null until then). `layer-loader.js` already receives `kernel` in its context and rebuilds its cache when `loadedKernel` changes (`layerCacheHolds`), so the checks can wait for the kernel as the patches of a plateau do. The synchronous look and held readers cannot wait without a fallback rule, which would be a third copy of the rule. This is the pilot's finding to measure, not to hide (DEC-5).
- ASM-5: Java reaches the looks of a whole workspace in one call: the distinct effective types of the elements are few, so one call with the list of types gives every look. Per-element calls would put a Chicory call per box on the timed path of `views generate` (441 elements), which TG-5 forbids.
- ASM-6: the bench synthetic workspaces declare no type, so criterion 1 cannot see the checks, only the looks. The pilot's own time is therefore also read on a workspace that declares types (DEC-7).

## Constraints

- CON-1: the contract stays 5, the entry is additive (as `compute_many` was).
- CON-2: Lombok, PMD (`./mvnw test-compile pmd:check`, no `// NOPMD`), Prettier, ESLint, `cargo fmt` and `cargo clippy -D warnings` conventions of the repository; the new Rust code is covered by `cargo test` above the floor of 90 % of `cargo llvm-cov`.
- CON-3: the page is built (`npm run editor:build`) and the `.wasm` rebuilt (`./mvnw` or `npm run kernel:build`) before a Java or node test sees the new kernel; each Maven or npm command that builds goes through `flock /tmp/archicode-gate.lock`; the tasks run in one chain.
- CON-4: the two cases files are not edited except to add a case; no removed line. A Rust test does not copy their cases (they carry YAML and manifests the kernel does not read): the Rust tests are on the entry's own JSON, the cases files are proved through the hosts.
- CON-5: the editor opens from a disk (`file://`): the kernel is already a classic script beside the page, so no import or fetch is added. A new name in the page is added to `names.json` and a removed one deleted from it (`editor:check`).
- CON-6: no sentence is edited: `NodeTypeCasesTest`, `NodeTypeLookCasesTest`, `NodeTypesFixtureTest`, `NodeTypesExampleTest`, `node-types.test.js`, `node-type-looks.test.js`, `node-types-fixture.test.js` and `node-types-example.test.js` pass with their assertions unchanged (a helper they use may change to load the kernel).
- CON-7: the existing Rust tests keep every assertion; `abi_tests.rs` lists each entry in one table (`requests()`) that its three tests walk, so the new entry is one new row there (a new input, no changed line), and that row is the only edit of an existing Rust test file.

## Current State

Java: `NodeTypes` (workspace package) holds `BUILT_IN`, `SHAPES`, `Look`, `Problems`, `table`, `effectiveType`, `kindName`, `lookOf` (two overloads), `shapeProblems`, `labelProblems` and `problems` (errors and warnings of both layers). Callers: `WorkspaceFactory.tellTypes` (a workspace with no plateau), `LayerLoader.load`/`tellTypes` (each plateau of the chain), `KernelViewpointFactory:505`, `GenerateViewsCommand:406`, `GetViewsQuery:223`, `Item.getLook` and `ViewpointService` (the look of a kind with no settings). Editor: `node-types.js` holds `nodeTypeLabelProblems`, `nodeTypeShapeProblems`, `nodeTypeDeclarationProblems`, `nodeTypeProblemsOf` (layer by layer), `nodeTypeHeldProblem` (used by `move.js` and `commit-pipeline.js` for one element), `nodeTypeLookOf` (used per row by `left-panel.js` and per box by `diagram-states.js`), and the UI queries `typesHeldBy`, `declaredTypeRank`, `typeAbbreviation`, `declaredNodeTypesOf`, `effectiveNodeType`, `NODE_TYPE_SHAPES`. The kernel has six entries (`compute`, `apply_facet`, `compare`, `quiet`, `compute_many`, `apply_patches`) plus `states`, one module per family (`facet.rs`, `compare.rs`, `patch.rs`), the `export!` macro for the wrappers, and one test module per area declared in `lib.rs`. `abi_tests.rs` has one row per entry; `ViewpointKernel.java` has one method per entry; `kernel-bridge.js` one method per entry on its `kernel` object. `docs/architecture` models each entry as an element of `archicode.kernel.engine`.

## Proposed Design

DEC-1: the entry. `node_types` takes `{ node_types: {type: {label?, shape?, holds?} | null}, layers?: [{layer, elements: [{reference, kind, type?, file?}]}], held?: [{holder_reference, holder_kind, holder_type?, reference, type, file?}], looks?: [{kind, type?}] }` and answers `{ version, declaration: [sentence], errors: [sentence], warnings: [sentence], held: [sentence | null], looks: [{name, label, bracket, shape}] }`. Each key of the answer is present, the lists empty when nothing is asked or said. `declaration` is the label sentences then the shape sentences, each sorted by type (what both hosts tell before any element); `errors` and `warnings` are sorted by element and then by sentence over all the layers given, in the order the layers are given, as `nodeTypeProblemsOf` and `NodeTypes.problems` do; nothing when no type is declared (the early return of both); `held[i]` is the sentence of `held[i]`, or null (also null when the holder's type declares no `holds`); `looks[i]` follows `looks[i]` of the input. A holder is found from the references of its layer (the part before the last dot), as both hosts do. The module `node_types.rs` is one file with `node_types_json` pub'd from `lib.rs` and one `export!` line; its tests are `node_types_tests.rs`, declared in the module as the neighbours.

DEC-2: Java. `ViewpointKernel.nodeTypes(String json)` is one method (the call counter and the version check as the others). `NodeTypes` keeps `BUILT_IN`, `SHAPES` (a test compares them with `RenderingShape`), `Look`, `Problems`, `effectiveType` and `kindName` (they read the model classes), and its methods become thin: `declarationProblems(settings)` replaces `labelProblems` and `shapeProblems` (one call), `problems(...)` builds the `layers` from the two indexes and reads `errors` and `warnings`, `looks(settings, types)` gives the looks of a list of types in one call (ASM-5) and `lookOf(settings, type)` is its one-element form with a small cache keyed on the settings object, so that `KernelViewpointFactory` and the two commands do not call the kernel per element. `table` and the rules (`declared`, `where`, `quoted`, `sentences`, `Found`, `capitalised`) go. The look of a kind with no settings (`Item.getLook`, `ViewpointService`) is the same call with empty settings, cached per kind, so the strings of the kinds are said once, by the kernel.

DEC-3: the editor, the checks. `kernel-bridge.js` gets `kernel.nodeTypes(input)`. `layer-loader.js` asks it once per layer step, with the declared types and the layer's graph, and reads `declaration`, `errors` and `warnings` where it called `nodeTypeDeclarationProblems` and `nodeTypeProblemsOf` (the step's call at line 571 and 642, and `layerProblemsOf`, which takes the answer of the step in its `options` instead of calling the rule itself, so that one step is one kernel call); with no kernel in the context the step tells no type sentence (the cache is rebuilt when the kernel arrives, as the patches of a plateau do, ASM-4). `node-types.js` loses `nodeTypeLabelProblems`, `nodeTypeShapeProblems`, `nodeTypeDeclarationProblems`, `nodeTypeProblemsOf` and `quotedNames`; it keeps the UI queries.

DEC-4: the editor, the held sentence. `move.js` and `commit-pipeline.js` ask `kernel.nodeTypes({node_types, held: [one]})` through `loadedKernel`. Opening a workspace does not load the kernel today: only the pages that draw (`diagram-page.js`, `story-scene.js`, `pages-plateaus-files.js`, `plateau-choice.js`) call `loadViewpointKernel()`, so a Move or a create commit on the Files or Elements page can come before it. Resolution: the code that installs a workspace in `AppState` also calls `loadViewpointKernel()` (the promise is shared, a second call costs nothing), so the kernel is loading from the first moment the workspace is there; while `loadedKernel` is still null the held check says no problem, which is the answer of a workspace that declares no type. This is the one behaviour the move changes, only in the interval between opening a folder and the end of the load of the script; the interval and the time to load are recorded in the run document, and the extra load on a page that never draws is named there as a cost of the pilot.

DEC-5 (hard judgment, resolved by this agent): the look in the editor. `nodeTypeLookOf` is read synchronously per row and per box, and the kernel may not be loaded yet (ASM-4). Resolution: the pilot moves the look in Java (DEC-2) and tries it in the editor by memoising, per settings object, the answers of one `looks` call for the types of the workspace (the types are the keys of `nodeTypes` plus the kinds), and by redrawing when the kernel is loaded; if, once built, the editor needs a fallback look for the interval before the kernel is loaded, the fallback is a third copy of the rule, and the look stays twinned in the editor: the decision of the run is then "move some" (the checks move, the look moves in Java and stays in JavaScript), the cases file `node-type-look-cases.json` keeps both readers, and the run says so with the lines. The implementer applies the first form; it reverts to the second only when a node test or a drawn page needs the fallback (escalation trigger of task-004), never by editing a test to make it pass. Chosen over keeping the look twinned from the start because the pilot exists to learn this.

DEC-6 (hard judgment, resolved by this agent): the rule of the decision, written before the figures so that it does not follow them. The decision on the other families is `move` when the pilot, all of it kept, removes more production lines than it adds (Java, JavaScript and Rust summed, `*_tests.rs`, tests and cases files left out) and the editor needed no fallback and both timings of criterion 1 stay lower than the base; `move some` when only a part of the pilot is kept (the look stays twinned in the editor, DEC-5; or one of the hosts adds more than it removes and the kernel holds the rule alone for the other); `keep twinned` when the pilot adds more production lines than it removes, or a timing of criterion 1 would no longer be lower than the base. In the third case the pilot's code is reverted (`git checkout` of the production files of tasks 001 to 004, nothing of the cases files), and the run document says so with the figures: the wave allows it. The run document gives the figures either way: lines removed and added per file, and the bench times before and after the pilot.

DEC-7: the figures of the pilot. Before the first production edit (task-001) the run records the bench (`scripts/bench.sh --base-tag archicode-0.28.0`) and the production line counts of the files named in Scope; after the pilot (task-006) it records them again. Because the bench workspaces declare no type (ASM-6), the run also times, with a throwaway node script (not committed) over the kernel of `target/kernel/viewpoint_kernel.wasm`, the entry `node_types` on the 441-element synthetic workspace given a declaration of three types, and the Java path of `views generate` on it with and without the declaration. The medians of three runs are what is recorded, and the machine noise noted in the wave Risks (the bench reports base and new in one invocation) is stated with them.

DEC-8: the model and the notes. `docs/architecture/manifests/archicode.yaml` gets an element `node_types` in `archicode.kernel.engine` (the entry), called by the workspace package, the viewpoint package and the editor model layer, as `quiet` and `compute_many` are; `impact-questions.json` gets a question for it if the drift test needs it. The `CLAUDE.md` of the kernel, of the workspace package and of the editor, and the kernel README, say what is true now: the entry, its keys, who calls it, where the rules live; no wave, run or date.

### Tests (Test Strategy)

- TS-1: Rust, the row of `node_types` in `abi_tests.rs` (the answer is the bytes of `node_types_json`, says the version, and a non-UTF-8 input is refused), and `node_types_tests.rs`: the declaration sentences (no label, a null declaration, a shape of any case that is not one of the five), the order of the sentences by UTF-16 unit (a supplementary character against U+FF5E), a type not declared (warning, with and without the list of declared names, with and without a file), a held problem (with and without `holds`, with the holder's `holds` repeated, with no holder, with a file), nothing when no type is declared, the looks of a built-in kind, a declared type with and without label and shape, a shape in upper case, a null declaration, and an input that is not an object (an `error`). `cargo test`, `cargo clippy --all-targets -- -D warnings`, `cargo fmt --check` and the coverage floor.
- TS-2: Java: `NodeTypeCasesTest`, `NodeTypeLookCasesTest`, `NodeTypesFixtureTest`, `NodeTypesExampleTest`, `ArchitectureDriftTest` and `ArchitectureImpactTest` pass with their cases unchanged; a Java test on the kernel entry checks the version and the call count (one call for the looks of a workspace).
- TS-3: node: `node-types.test.js`, `node-type-looks.test.js`, `node-types-fixture.test.js`, `node-types-example.test.js` and every test that draws a typed row or box pass with the kernel loaded in their harness; the new node test checks the `loadedKernel`-null interval of DEC-4.
- TS-4: `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json | grep -c "^-[^-]"` prints 0.
- TS-5: `scripts/byte-identity.sh` exits 0 and the two exception files show no diff against `a1d196b`; the bench prints a new time lower than the base for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`.
- TS-6: the suite of the Verification Plan, once, at Stage 11.

## Security

None: no input source, no secret, no network. The kernel reads the author's own settings and elements, which the hosts already read.

## Risks

- RISK-1: a sentence differs in an edge the cases do not pin (the order of two sentences of the same element, a supplementary character, the case of a shape). Guard: ASM-3, TS-1, byte-identity over the shipped workspaces with types (the example `NodeTypesExampleTest` reads).
- RISK-2: a kernel call per element in `views generate` makes it slower than 0.28.0 (criterion 1). Guard: ASM-5, the cache of DEC-2, the bench at task-001 and task-006; the escalation trigger of task-003 and the `keep twinned` outcome of DEC-6.
- RISK-3: the editor draws a typed row or box before the kernel is loaded (ASM-4) and shows another abbreviation or bracket until the redraw. Guard: DEC-5 names this as the pilot's finding and its fallback; the new node test; no test edited to pass.
- RISK-4: the order of the declared types is lost on the way (ASM-2); the warning lists them sorted, so only a host that reads the order (`declaredTypeRank`, which stays in the editor) cares. Guard: `preserve_order` is on, and a Rust test pins the sorted list.
- RISK-5: the pilot adds more lines than it removes (a new Rust module of about 250 lines against about 250 removed from Java and 100 from the editor). Guard: DEC-6 states the rule and the revert; the wave accepts the outcome.
- RISK-6: the editor's `names.json` or the `editor:check` byte comparison of the page fails on removed names. Guard: CON-5, a check in task-004.
- RISK-7: a call to `loadViewpointKernel()` at the opening of a workspace loads the one-megabyte script on a page that did not need it (the Files page), and a node test that opens a workspace reads `globalThis.ArchiCodeKernelWasm` that its harness does not define. Guard: the harness helpers that already load the kernel (`loadEmbeddedKernel`) are used by the tests that open a typed workspace; if a test needs an assertion edited, the escalation trigger of task-004 holds.

## Canonical impact

None to the registers: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The model of ArchiCode of ArchiCode (`docs/architecture`) gains one element, the entry `node_types` (DEC-8, task-005).

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-5, hard_judgment): whether the look moves in the editor given that it is read synchronously and the kernel loads lazily. Resolved by this agent: try it with a memoised `looks` call and a redraw on load; fall back to "move some" only if a fallback look is needed.
- Q-2 (resolved, DEC-6, hard_judgment): the rule that turns the figures into the decision (move, move some, keep twinned). Resolved by this agent, before any figure, so that it does not follow them.
- Q-3 (resolved, ASM-1): whether the entry moves the contract number. Resolved from the kernel README and `compute_many`: no.
- Q-4 (resolved, ASM-3): the sort and case rules across Java, JavaScript and Rust. Resolved by reading the three: UTF-16 order is required, and a Rust test pins it.
- Q-5 (resolved, ASM-6): whether the bench sees the pilot. Resolved from `scripts/bench-workspace.mjs`: its workspaces declare no type, so DEC-7 adds a typed measure.
- Q-6 (resolved, ASM-4): whether a layer step has the kernel. Resolved from `layer-loader.js`: its context carries `kernel` and its cache is rebuilt when `loadedKernel` changes.
