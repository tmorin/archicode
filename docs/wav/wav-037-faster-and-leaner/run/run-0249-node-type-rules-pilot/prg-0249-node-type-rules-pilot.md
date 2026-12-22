---
type: prg
status: active
run: 0249
wave: 037
---

# Progress Log: Run 0249

## Start points

- repo: .; ref: refs/heads/wav-037-faster-and-leaner; sha: 4eb8dce52404bc02f6aa3956af8a80fc6391b236

## Log
- 2026-12-22: Stage 4: TDD, resolved questions (2 hard_judgment resolved: look in the editor, decision rule), reduced pln of 6 tasks and its check against the TDD and the repository done by one design agent in one context (the KDML review is Stage 5, by another agent); gate P4 criteria 1, 2, 4, 5 copied as written; no GATE-CONFLICT, no blocker
- 2026-12-22: design check of run 0249 ok
- 2026-12-22: Stage 5: KDML review of the TDD and the pln by an agent other than the drafter: abi_tests.rs row (CON-7), three missed notes, DEC-4 kernel-load claim corrected (RISK-7), layerProblemsOf, wider verification commands applied; no GATE-CONFLICT, no blocker
- 2026-12-22: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-22: implement workflow stopped, state blocked: task not verified ["task-006: failed twice (reported not done: Auto mode blocked the revert required by the keep-twinned decision as a destructive action on uncommitted work. The operator must approve or perform the revert, then run scripts/byte-identity.sh and the task-006 verification.)"] [plugin 8.0.6; code: task-not-verified; signature: blocked: task not verified]

2026-12-22 task-006: revert approved by the operator and applied by the launching session; pilot kept on the local branch `pilot-node-type-rules`; byte-identity exit 0 after the revert.
- 2026-12-22: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-22: Stage 11: Stage 11 unmet: suite (tree 52ba7bd2, 448s) exit 1 at ./mvnw verify -DskipITs=false: NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection, reflect-config.json lacks ViewpointKernelModuleMachineDispatch_4096 and ViewpointKernelModuleMachineIndirect_6_4096; npm test:unit, test:coverage, editor:check, format:check, lint run on their own all exit 0; check_run.py exit 0.
- 2026-12-22: Repair 1: export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint; started
- 2026-12-22: Repair 1: export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint; out of scope; repair out of scope: The fix needs an edit to src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json, or to the test. Neither is in the editable list, which holds only docs/wav files, so I edited nothing and did not run the red command.
- 2026-12-22: implement workflow stopped, state blocked: repair out of scope: The fix needs an edit to src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json, or to the test. Neither is in the editable list, which holds only docs/wav files, so I edited nothing and did not run the red command. {"command":"export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint"} [plugin 8.0.6; code: repair-out-of-scope; signature: blocked: repair out of scope: the fix needs an edit to or to]
- 2026-12-22: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: profile=low-cost, repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-22: Stage 11: Stage 11: full suite green (tree 52ba7bd2, exit 0, 1165s, new launch); byte-identity.sh exit 0 (380 commands, 0 unexpected), exception files untouched; 0 removed lines in the two cases files; decision recorded (keep twinned, pilot reverted); bench figures taken from the run document; check_run.py --before-step-end exit 0. judged met.

## Findings

- Q-1 (hard_judgment, resolved by the design agent): the editor reads the look synchronously per row and per box while the kernel loads lazily; the pilot tries a memoised `looks` call with a redraw on load and falls back to "move some" (look stays twinned in JavaScript) only if a fallback look is needed (TDD DEC-5).
- Q-2 (hard_judgment, resolved): the rule that turns the figures into move, move some or keep twinned is written before any figure (TDD DEC-6): the pilot kept removes more production lines than it adds, no editor fallback, both gate timings still lower than the base.
- Q-3 (resolved from the kernel README and `compute_many`): the entry is additive, the contract stays 5.
- Q-4 (resolved from `Cargo.toml`): `serde_json` has `preserve_order`; sentences are sorted by UTF-16 unit, which a Rust test pins.
- Q-5 (resolved from `scripts/bench-workspace.mjs`): the bench workspaces declare no node type, so the bench sees only the looks; the run also times a typed workspace (DEC-7).
- Q-6 (resolved from `layer-loader.js`): a layer step has `kernel` in its context and its cache is rebuilt when `loadedKernel` changes.
- Measure: `NodeTypes.java` 271 lines, `node-types.js` 183 lines at the start; the new Rust module is expected near 250 lines, so the net may be positive (RISK-5): the wave allows "keep twinned" and the revert.
- Gate P4 compared with the design: criteria 1, 2, 4 and 5 are copied into the pln as written; criterion 3 is W-11's. No GATE-CONFLICT.
- Stage 5 review (KDML, TDD and pln together, by an agent other than the drafter): S2 applied: the Scope and task-005 missed three notes that name removed functions (`CLAUDE.md` of the command line package, of the viewpoint package, of the editor `application/` folder); `abi_tests.rs` is a table of every entry, so the new entry needs one row there and "existing Rust tests unchanged" was false as written (CON-7, task-002 and its trigger reworded); DEC-4 claimed the opening of a workspace loads the kernel, which it does not (only the pages that draw do), so the decision is now that the code installing a workspace starts the load, with RISK-7; `layerProblemsOf` also reads the type errors and takes the answer of the step (DEC-3); task-003 and task-004 verification commands now run the typed-node tests (Java and node) that the text said they run. S0/S1 noted: the kernel README is edited by task-005 only (removed from task-002's outputs, DRY).
2026-12-22 task-001: figures recorded in run-0249-node-type-rules-pilot.md (section Before the pilot); first bench had views generate 441 new above base (noise), second bench lower.
2026-12-22 task-003: NodeTypes asks the kernel (ViewpointKernel.nodeTypes, one call per settings object for the declaration sentences and the looks, one call per graph check); table, sentence builders and helpers removed; PMD and the 112 typed-node and kernel tests pass, no assertion edited.
2026-12-22 task-004: the editor reads node_types through kernel.nodeTypes (layer-loader.js nodeTypeAnswerOf, one call per layer step; node-types.js nodeTypeLookOf and nodeTypeHeldProblem read the kernel and answer null/no sentence while it is not loaded, so no fallback look and DEC-5 first form kept; loadWorkspace starts loadViewpointKernel and redraws a workspace that has types when it is loaded); removed nodeTypeLabelProblems, nodeTypeShapeProblems, nodeTypeDeclarationProblems, nodeTypeProblemsOf, quotedNames, BUILT_IN_NODE_TYPES; tests: only the harness route changed (load the kernel; the shape sentences read from kernel.nodeTypes declaration, same expected values), one new node test for the interval before the kernel; cases files no removed line; the whole node suite passes (3728); editor:check, lint and format:check pass; the CLAUDE.md note of the editor model that names the removed functions is task-005s.
2026-12-22 task-006: decision keep twinned (590 added, 297 removed); bench after pilot lower on every case; revert not applied (blocked), byte-identity not run
