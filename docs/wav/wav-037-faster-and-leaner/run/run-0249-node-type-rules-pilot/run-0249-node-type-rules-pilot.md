---
type: run
run: 0249
status: completed
profile: feature
wave: 037
---

# Run 0249: node-type-rules-pilot

Wave 037, manifest id W-10 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P4).

## Before the pilot

Recorded on 2026-12-22 before any production edit of the run (task-001), on the working tree of branch `wav-037-faster-and-leaner`. The bench workspaces declare no node type (ASM-6), so these figures see the looks only; the typed measure of DEC-7 is taken at task-006.

### Bench

`scripts/bench.sh --base-tag archicode-0.28.0` (3 samples per case and side, median; exit 0).

| case | base ms | new ms |
|---|---|---|
| views generate, synthetic 111 | 3051.23 | 2412.41 |
| views generate, synthetic 221 | 5317.95 | 4108.06 |
| views generate, synthetic 441 | 21257.67 | 27070.33 |
| views generate, docs/architecture | 6515.96 | 4301.25 |
| kernel compute (Brightcart map) | 1.47 | 0.81 |
| kernel quiet (replaces-large-pair) | 99.02 | 98.84 |
| kernel compare (replaces-large-pair) | 141.10 | 124.00 |
| kernel apply_patches (replaces-large-pair) | 74.90 | 52.02 |
| editor kernel decode | 86.17 | 4.16 |
| editor kernel load (decode and instantiate) | 89.11 | 6.86 |

In this first invocation `views generate` at 441 elements printed a new time (27070.33) above the base (21257.67), before any edit. The base column is present and the bench exited 0. The machine was noisy (the base times of the 111 and 221 cases moved by a factor of three between the two invocations), so the bench was run again, `scripts/bench.sh --no-build --runs 5` (5 samples, median; exit 0):

| case | base ms | new ms |
|---|---|---|
| views generate, synthetic 111 | 9406.05 | 7156.94 |
| views generate, synthetic 221 | 16476.67 | 12313.55 |
| views generate, synthetic 441 | 27361.28 | 24156.44 |
| views generate, docs/architecture | 5467.27 | 4208.13 |
| kernel compute (Brightcart map) | 1.41 | 0.75 |
| kernel quiet (replaces-large-pair) | 107.50 | 105.95 |
| kernel compare (replaces-large-pair) | 145.05 | 126.75 |
| kernel apply_patches (replaces-large-pair) | 67.12 | 46.45 |
| editor kernel decode | 82.51 | 4.02 |
| editor kernel load (decode and instantiate) | 85.80 | 7.07 |

In the second invocation every new time is lower than its base, including `views generate` at 441 elements (24156.44 against 27361.28) and `apply_patches` on `replaces-large-pair` (46.45 against 67.12). The margin at 441 elements is small (about 12 percent), so the gate figure is within reach but noisy.

The load time of the kernel in the editor, read from the same bench: decode 4.16 ms and load (decode and instantiate) 6.86 ms in the first invocation; 4.02 ms and 7.07 ms in the second (base 0.28.0: 86.17 and 89.11; 82.51 and 85.80).

### Production line counts (`wc -l`)

| file | lines |
|---|---|
| src/main/java/io/morin/archicode/workspace/NodeTypes.java | 271 |
| src/main/editor/model/node-types.js | 183 |
| src/main/java/io/morin/archicode/workspace/LayerLoader.java | 617 |
| src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java | 794 |
| src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java | 727 |
| src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java | 131 |
| src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java | 439 |
| src/main/java/io/morin/archicode/cli/GetViewsQuery.java | 232 |
| src/main/java/io/morin/archicode/viewpoint/Item.java | 143 |
| src/main/java/io/morin/archicode/viewpoint/ViewpointService.java | 70 |
| src/main/editor/model/kernel-bridge.js | 216 |
| src/main/editor/model/layer-loader.js | 803 |
| src/main/editor/application/move.js | 798 |
| src/main/editor/application/commit-pipeline.js | 582 |
| src/main/editor/presentation/left-panel.js | 642 |
| src/main/editor/presentation/diagram-states.js | 423 |
| src/main/editor/names.json | 1636 |
| src/main/rust/viewpoint-kernel/src/lib.rs | 2693 |
| src/main/rust/viewpoint-kernel/src/node_types.rs | absent (new in task-002) |

Of these, the Java files of the Scope total 3424 lines (NodeTypes.java, its seven callers and `ViewpointKernel.java`), and the JavaScript files total 5283 lines (names.json included).

## Decision on the other rule families

Measured on 2026-12-22 on the working tree with tasks 002 to 005 applied (`git diff HEAD --numstat -- src/main`, `wc -l`).

Rule of DEC-6: `keep twinned` when the pilot adds more production lines than it removes (Java, JavaScript and Rust, tests and cases files left out).

### Production lines, added and removed

| file | added | removed |
|---|---|---|
| src/main/rust/viewpoint-kernel/src/node_types.rs (new) | 320 | 0 |
| src/main/rust/viewpoint-kernel/src/lib.rs | 9 | 0 |
| src/main/java/io/morin/archicode/workspace/NodeTypes.java (271 to 274) | 149 | 146 |
| src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java | 11 | 0 |
| src/main/java/io/morin/archicode/workspace/LayerLoader.java | 1 | 3 |
| src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java | 1 | 2 |
| src/main/editor/model/node-types.js (183 to 99) | 47 | 131 |
| src/main/editor/model/layer-loader.js | 31 | 7 |
| src/main/editor/model/kernel-bridge.js | 4 | 0 |
| src/main/editor/persistence/workspace-loading.js | 8 | 0 |
| src/main/editor/presentation/diagram-states.js | 5 | 2 |
| src/main/editor/names.json | 4 | 6 |
| total | 590 | 297 |

Rust adds 329, Java adds 162 and removes 151 (net +11), JavaScript adds 99 and removes 146 (net -47). The pilot adds 293 more production lines than it removes. The Java side did not shrink: the rules left but the request and answer builders stayed.

### Bench after the pilot against before it

`scripts/bench.sh --base-tag archicode-0.28.0 --runs 5` with the pilot applied (exit 0):

| case | base ms | new ms |
|---|---|---|
| views generate, synthetic 111 | 9525.01 | 7114.40 |
| views generate, synthetic 221 | 5301.32 | 4055.84 |
| views generate, synthetic 441 | 28360.69 | 24254.24 |
| views generate, docs/architecture | 5539.65 | 4204.78 |
| kernel compute (Brightcart map) | 1.51 | 0.80 |
| kernel quiet (replaces-large-pair) | 103.83 | 102.22 |
| kernel compare (replaces-large-pair) | 143.84 | 122.39 |
| kernel apply_patches (replaces-large-pair) | 70.20 | 47.20 |
| editor kernel decode | 84.75 | 4.16 |
| editor kernel load (decode and instantiate) | 87.94 | 6.98 |

Every new time is lower than its base, `views generate` at 441 elements (24254.24 against 28360.69) and `apply_patches` (47.20 against 70.20) included. Against the table before the pilot (second invocation: 24156.44 and 46.45) the pilot changes nothing measurable: the bench workspaces declare no node type. Machine noise is large (the base of the 111 case moved from 3051 to 9525 ms between invocations), so only base and new of one invocation compare.

Typed-workspace timing (DEC-7), throwaway node script over `target/kernel/viewpoint_kernel.wasm`: the entry `node_types` on 441 elements with three declared types and 441 looks asked took 9.34, 4.41 and 3.67 ms (median 4.41 ms). The Java path of `views generate` with and without a declaration was not timed.

### Other checks

- Removed lines of `node-type-cases.json` and `node-type-look-cases.json` against `a1d196b`: 0.
- `git diff a1d196b --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt`: no diff.
- The editor needed no fallback look (DEC-5 first form kept).
- `scripts/byte-identity.sh` was not run on the pilot tree: the decision makes the pilot tree void. After the revert it exits 0 (24 workspaces, 380 commands, 0 unexpected).

### Decision

keep twinned. The pilot adds 293 more production lines than it removes (590 added, 297 removed), so by DEC-6 the other families (dangling references, comparison words, view recipes) stay twinned in Java and JavaScript, held by their shared cases files, and the pilot's production code is to be reverted (the production files of tasks 002 to 005, `src/test` edits of the harness route and the `docs/architecture` element; no cases file). The operator approved the revert on 2026-12-22 and it is done: `src` and `docs/architecture` are those of the commit before the run. The whole pilot, tests included, is kept on the local branch `pilot-node-type-rules`.

## Canonical impact

None. The pilot is reverted: no rule moved, no contract, sentence or note changed, and the model of ArchiCode is as before. The decision itself (the twinned rules stay twinned, held by their shared cases files) is what the notes already say.
