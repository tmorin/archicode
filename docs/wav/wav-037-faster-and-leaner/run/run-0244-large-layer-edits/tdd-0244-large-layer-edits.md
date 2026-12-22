---
type: tdd
run: 0244
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: large layer edits

## Summary

`apply_patches` (the kernel entry the editor calls once per plateau that has patches) takes time that grows faster than the number of elements: on `replaces-large-pair` (591 elements, 216 patches on the plateau `after`, 110 `REMOVE` and 106 `SET`) every patch walks the whole document more than once. This run finds that work with a measure, removes it with no change of any answer, tightens the ratio of `performance-budget.test.js` to what the fix reaches, and, only if more than 100 ms remains at 591 elements in the harness after the kernel fix, makes `layer-loader.js` keep across an edit the states of the plateaus whose manifests did not change (today its cache of states and models is dropped whole by any edit). No sentence, output or contract changes.

## Scope

In: `src/main/rust/viewpoint-kernel/src/patch.rs` (and `facet.rs` where `remove_nodes`, `References::of` and `RefCounts` live, if the profile points there), its tests (`patch_tests.rs`), `src/test/javascript/viewpoint-kernel/performance-budget.test.js`, `src/main/editor/model/layer-loader.js` (only under DEC-5), the run's bench figures.
Out: the YAML reader, the text patching, any other kernel entry, any change of an answer, of a sentence or of a shared cases file line, `CONTRACT_VERSION`, the Java side (the command line applies patches through the same kernel entry and gains the speed with no change).

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-5 and the phase P2 gate of the wave plan, whose criteria are numbered 1 to 5 in the manifest: criterion 1 (the bench time of `apply_patches` on `replaces-large-pair` lower than the base, figures recorded before and after; its `views generate` at 441 elements half is W-3's and W-4's), criterion 4 (byte-identity, exception files untouched), criterion 5 (the suites). Criterion 2 belongs to W-4 and criterion 3 to W-3. The gate has no GATE-CONFLICT with this design: nothing here changes `compute`, `compute_many`, the contract version or the wasm setting.

## Technical Goals

- TG-1: `scripts/bench.sh --base-tag archicode-0.28.0` prints a new time for `kernel apply_patches (replaces-large-pair)` lower than its base time (43.9 ms base against 43.3 ms new at the start of this run, per the figures of run 0243, which is inside the noise: W-3 and W-4 did not touch this entry).
- TG-2: the ratio of `apply_patches` at 591 to 82 elements (16 today in `TIME_BUDGET`) is lowered to a figure measured after the fix, with the margin the file already uses (the limit sits between the kernel's best ratio and the old kernel's), and `npm run test:timing` passes on a quiet machine.
- TG-3: every answer stays what it is: the `patch_tests.rs` cases, the shared `*-cases.json`, `scripts/byte-identity.sh` and the saved views are the guard.

## Non-Goals

No change of an answer, a sentence or an order of `touched`, `removed` or `dropped`; no change of the shared cases (cases may be added); no stateful kernel; no bump of `CONTRACT_VERSION`; no rewrite of the patch semantics.

## Assumptions

- ASM-1: the super-linear work of `apply_patches` is a full pass over the document per patch, not the cost of the one parse and the one serialisation of the document. Candidates seen in `patch.rs`: `select` with a `json-path` evaluates `query_located` over the whole document for each patch, sorts and deduplicates the located paths; a patch with no `field` (the `SET` of a node itself) reads `References::of(doc)` before and after, twice per patch, each a walk of the two layers that builds a `HashSet<String>` of every reference; `remove_nodes` of `facet.rs` reads the references (cached in `known` between two `REMOVE`, dropped by every other patch: `*known = None`), then drops what points at the removed elements with another walk of the document. With 216 patches over 591 elements these are about 216 walks. To be confirmed by task-001 with a measure, before any change (a timing harness in a Rust test or a counter around each of these steps, removed afterwards).
- ASM-2: the 43 ms of the bench is mostly this work; if the profile shows the parse or the serialisation dominates, the fix is to reduce those (DEC-3) and TG-1 is still judged on the figure.
- ASM-3: `performance-budget.test.js` judges the time only under `ARCHICODE_TIMING=1` (`npm run test:timing`, a CI step on a quiet machine); in the suite the time test is skipped and the counts run.

## Constraints

- CON-1: byte identity of every output (`scripts/byte-identity.sh`, the shared cases, the saved views); the two exception files stay untouched.
- CON-2: the kernel keeps no memory between calls; any cache lives inside one `run` call.
- CON-3: line coverage of the kernel at or above 90 percent, clippy `-D warnings`, rustfmt clean; coverage floors of the Java and editor suites hold; `npm run format:check` and `npm run lint` pass on any JavaScript changed (`layer-loader.js` and the budget test), then `npm run editor:build` so that the page and its tests read the change.
- CON-4: the editor page opens from a disk (no `import()`, no `fetch`).
- CON-5: a number is claimed only when measured; the run records the bench before and after, with the noise of the machine said.

## Current State

- `patch.rs::run` parses the request, then for each patch calls `Patch::deserialize`, `apply_one` and builds the report; `known: Option<RefCounts>` is the one cache between patches, valid between `REMOVE`s and cleared by a patch that read the references as sets.
- `apply_one`: `check`, `select` (a `target` is `find_element`, cheap; a `json-path` is `JsonPath::parse` then `query_located` on the whole document), `element_of` for each selected node (a walk down the path, building the reference string), then by operator: field `REMOVE`, `REMOVE` through `remove_nodes`, or the change with `References::of` before and after when there is no `field`.
- `layer-loader.js` calls `context.kernel.applyPatches` once per plateau with patches, with the whole graph as `workspace`. A cache already exists (`layerCache`, filled by `ensureLayerCache`): it holds the states and the models of the plateaus (`layerStateOf`, `layerModelOf`) of one tree and one text of the manifests, and `layerCacheHolds` drops all of it as soon as the text of any manifest, the tree, the settings or the kernel is not the one it was built on. Any edit builds a new tree, so after an edit every plateau is resolved again, the ones below the edited layer too.
- `performance-budget.test.js` asserts counts in the suite and the time ratio of `first quiet` and of `apply_patches` of the plateau drawn at 16 each under `test:timing`; its test `#125` on the arithmetic of the budget feeds `TIME_BUDGET` a ratio of 8 (it must pass) and of 19 (it must fail). `npm run test:timing` has no `pre` script: it reads `target/editor-webapp` and the kernel as built, so a run that follows a change of the kernel builds first (`npm run editor:build`).

## Proposed Design

DEC-1: measure first. task-001 records the bench table before any change, then profiles `apply_patches` on `replaces-large-pair` by step (parse, `select`, `element_of`, the `References::of` pairs, `remove_nodes`, the serialisation of the answer), with a temporary timer that is removed, and writes the shares in the run document. The fix of DEC-2 is chosen from those shares; a share under 10 percent is left alone.

DEC-2: remove the per-patch full-document work, in this order of expected return, each kept only if the profile shows it and each with identical answers:
- the pair of `References::of` of a patch with no `field` becomes work proportional to what the patch changed: the references can change only if a selected node or its subtree holds an element (a node with `id` under `elements`), so the sets are compared on the selected subtrees, or computed once and kept in `known`-like state and updated by the patch, the error sentence (`would change the reference ...`) being built from the same `differing` rule so that its text and its tie-break (layer, then name) are unchanged;
- `select` with a `json-path` keeps `query_located` (RFC 9535 is the contract), but nothing else on the path is repeated per node (`element_of` builds a reference per located node; it may reuse a prefix);
- `remove_nodes` drops what points at the removed elements in one pass for a batch of consecutive `REMOVE` patches only if the order of `removed` and `dropped` stays what it is; if the order cannot be kept, the batch is not done.

DEC-3: if ASM-2 is false (parse or serialisation dominates), the fix is bounded to what changes no byte: one parse (no copy of `workspace` before the loop), and the answer built without a second copy of the document.

DEC-4: the budget test. After the fix, task-003 builds the editor (`npm run editor:build`), measures the ratio of `apply_patches` (591 to 82) with `npm run test:timing` on a quiet machine, several runs, and sets `ratio` of the `apply_patches` row of `TIME_BUDGET` to the figure that sits between the new kernel's worst warm ratio and the old kernel's ratio, as the comments of the file already reason; the comment is rewritten to state the figures as they are now (no wave or run id in a comment that is a rule; the file's history comments keep their style). The row of `quiet` is not changed. The test `#125` on the arithmetic keeps its two claims (a growth the budget tolerates passes, nineteen times fails): if the new limit falls under its 8, its tolerated case is lowered with it. If the best ratio gain is small, the limit is lowered only as far as the margin allows, and the figure is recorded.

DEC-5: the carry-over of plateau states in `layer-loader.js`. The existing cache is per plateau but is dropped whole by any edit; what DEC-5 may add is keeping, across an edit, the state of a plateau whose own layer manifests and those of all its ancestors have the text they had, while the settings, the kernel and the default label are the same. The question is answered by the measure, not by a decision now: after DEC-2, task-004 runs the harness at 591 elements (`performance-budget.test.js` steps `draw` and the layer build, the wall time of `drawPlateau('after')` and of an edit that rebuilds the layers) and records it. If the time attributable to the layers that did not change is more than 100 ms, the carry-over is added (the key is the plateau id and the texts of the manifests of its layer and of its ancestors, compared as `layerCacheSignature` compares them; it carries `state` only, the models being rebuilt; it is held outside the cache that an edit drops, since an edit builds a new tree, and it is dropped whole when the settings, the kernel or the default label change); otherwise it is not added and the run says so with the figure, in a sentence that holds the words "layer cache". Q-1 resolves to this rule, which is the wave's default.

### Tests (Test Strategy)

- TS-1 (Rust): `patch_tests.rs` keeps every case; cases are added for what DEC-2 touches: a patch with no `field` that would change a reference (the error sentence and its tie-break), a `SET` of a node that holds nested elements, a run of `REMOVE` patches with a cascade (the order of `removed` and `dropped`), and an unchanged-references `SET`.
- TS-2 (node): `performance-budget.test.js` tightened (DEC-4); the counts of calls are unchanged (the number of `applyPatches` calls per plateau does not move).
- TS-3: the shared cases files are unchanged (`git diff` shows no removed line), `scripts/byte-identity.sh` exits 0 and the two exception files are unchanged since a1d196b.
- TS-4: the bench before and after is in the run document.

## Security

No new input source; the entry reads the same JSON as before. No change of what a patch may select or change.

## Risks

- RISK-1: an answer differs after the fix (the order of `touched`, `removed` or `dropped`, the text of an error). Guard: TS-1 on those orders, the shared cases, byte-identity, and the rule that a speed-up that cannot keep the order is not made.
- RISK-2: the time of `apply_patches` is not lower than the base (the gap of the figures of run 0243 is inside the noise, and the machine's load moves both columns). Guard: DEC-1 finds the work before any change, the bench takes medians and alternates the sides, and the figures of the machine's noise are said. If the profile shows no work left to remove and the figure is not lower, the run stops at Stage 11 as a blocker with the figures; the criterion is not weakened.
- RISK-3: a tightened ratio that fails on a loaded machine. Guard: the margin of DEC-4 and `CI_SLACK`; the time is judged only under `test:timing`.
- RISK-4: the carry-over returns a stale state (an edit of a layer not seen by a plateau above it). Guard: the key holds the texts of the plateau's ancestors too; it is added only under the measure, with a node test that an edit of a manifest of a lower layer changes the answer of the plateaus above it.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-5): whether the carry-over of plateau states is added. By the rule of the wave's default, decided by the measure of task-004 (more than 100 ms remaining at 591 elements after the kernel fix). The measure is a bounded factual lookup, not a tradeoff.

Where the time goes (DEC-1) and which ratio the budget gets (DEC-4) are decided by their measures, not here; ASM-1 is the hypothesis from the code.
