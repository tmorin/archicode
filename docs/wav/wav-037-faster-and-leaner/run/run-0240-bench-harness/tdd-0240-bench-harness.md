---
type: tdd
run: 0240
status: proposed
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: bench harness and kernel decode

## Summary

`scripts/bench.sh` compares the working tree with a released tag on each slow path of wave 037, and the editor decodes its kernel with a plain loop instead of `Uint8Array.from(atob(...), fn)`. No output, sentence or contract changes.

## Scope

In: `scripts/bench.sh`, `scripts/bench.mjs`, `scripts/bench-workspace.mjs`, the decode in `src/main/editor/model/kernel-bridge.js`, a small option of the test harness, a node test of the generator, the command in `src/test/CLAUDE.md`.
Out: CI (W-2), any speed work of the kernel, the command line or the layer cache (W-3 to W-5), thresholds inside the bench.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-1 and the P1 gate of the wave plan: P1-1 (the bench and its cases), P1-2 (the decode), P1-4 (byte identity, no exception file changed), P1-5 (the suites). P1-3 belongs to W-2.

## Technical Goals

- TG-1: one command prints base and new time for every case of P1-1.
- TG-2: the decode of the kernel takes under 15 ms in the bench.

## Non-Goals

No statistics beyond the median, no stored history of results, no CI job, no change of `scripts/byte-identity.sh`.

## Assumptions

- ASM-1: the tag `archicode-0.28.0` builds with `./mvnw -o package` from `git archive` and writes `target/quarkus-app`, `target/kernel/viewpoint_kernel.wasm` and `target/editor-webapp`. Validated by running the bench.
- ASM-2: `npm ci` works from the local npm cache for the base and new builds (the Maven build runs it).

## Constraints

- CON-1: `JAVA_HOME` names a JDK 25, as for `scripts/byte-identity.sh`; rustup and Node are installed.
- CON-2: `scripts/**/*.mjs` is linted and formatted (`npm run lint`, `npm run format:check`).
- CON-3: nothing generated or built is committed; synthetic workspaces live in a temp folder removed on exit.

## Current State

- `scripts/byte-identity.sh` builds a tag into `~/.cache/archicode-byte-identity/<tag>/src` and reuses `src/target/quarkus-app/quarkus-run.jar`.
- `kernel-bridge.js` decodes with `Uint8Array.from(atob(encoded), (c) => c.charCodeAt(0))`. Measured on 2026-12-20 on this machine in a Node `vm` context with the current asset (1,085,085 bytes of script), median of 7: 54.9 ms; with a plain loop 2.4 ms.
- `performance-budget.test.js` already drives the real page on `brightcart/layered` and `replaces-large-pair` and wraps the entries of `loadedKernel`.
- `harness.js` `createApp` accepts `options.html` (another page) but always reads the kernel script of the working tree.

## Proposed Design

- DEC-1, base program: `bench.sh` uses the cache folder and the build commands of `byte-identity.sh` (`git archive <tag> | tar -x`, `./mvnw -o -q package -DskipTests -DskipITs`), so the two scripts share the base build of a tag. The few lines are repeated: `byte-identity.sh` is the oracle of P1-4 and is left as it is. Alternative rejected: a shared sourced file.
- DEC-2, two files: `bench.sh` parses the options, builds base and new, then runs `node scripts/bench.mjs`, which measures everything and prints the table. Alternative rejected: timing in shell (no sub-millisecond clock, and the kernel needs Node).
- DEC-3, synthetic workspaces: `bench-workspace.mjs` exports a function that writes a deterministic workspace (no random numbers) of exactly N = 1 + 11k elements: one person, and k blocks of 11 elements (1 system, 2 containers, 8 components), each component with two relationships to other components. N = 111, 221, 441 gives k = 10, 20, 40. Application layer only, no saved view: `views generate` draws the built-in views of every element.
- DEC-4, kernel inputs: recorded once by driving the working-tree page as the budget test does, then replayed as the same JSON strings on the base and the new `.wasm`. A row is the sum of the calls it names:
  - `compute`: the one call of the application Map of `brightcart/layered`, on the plateau the page opens on.
  - `replaces-large-pair`, in the order of the budget test's scenario: `apply_patches` is the two calls of drawing `after` (they resolve every patched plateau; drawing `after-declared` next makes none); `compare` is the one call of comparing it with `before`; `quiet` is the two calls (one per layer) of the first render of `berth-allocation` through the facet `budget-facet`.
  - `bench.mjs` holds its own copy of `budget-facet`: it is defined inside `performance-budget.test.js`, and loading that file would run its tests.

  Alternative rejected: recording each side with its own page, which would compare different inputs and depend on the released page's functions.
- DEC-5, editor load: for each side the page (`options.html`) and its kernel script (new option `options.kernelScriptPath`) are loaded in the harness. In the `vm` context a configurable accessor on `ArchiCodeKernelWasm` (the page deletes the property) marks the read of the string, and a wrapper of `WebAssembly.instantiate` marks its call and its result. So the figures are those of the code of each page: `decode` = read to call, `load` = read to result. A fresh page per sample. Alternative rejected: timing a copy of the decode in the bench, which would not measure the page; a browser run, which needs Playwright for one figure.
- DEC-6, decode: `const binary = atob(encoded)`, a `Uint8Array` of its length, an index loop with `charCodeAt`. `Uint8Array.fromBase64` is not used: the browsers the page targets do not all have it.

## Repository Impact

| Path | Change |
|---|---|
| `scripts/bench.sh` | new, executable |
| `scripts/bench.mjs` | new |
| `scripts/bench-workspace.mjs` | new |
| `src/main/editor/model/kernel-bridge.js` | modify: the decode |
| `src/test/javascript/bench-workspace.test.js` | new: the generator gives N elements and the editor loads them |
| `src/test/javascript/viewpoint-kernel/harness.js` | additive: `options.kernelScriptPath` |
| `src/test/CLAUDE.md` | additive: the command and what it needs |

## Canonical Impact

Not applicable: no canonical registers declared. `docs/architecture` needs no change: the bench couples nothing that must change together.

## Data Model and Contracts

No data model, kernel contract or file format changes.

## Interfaces and Behavior

`scripts/bench.sh [--base-tag TAG] [--runs N] [--no-build]`; `--base-tag` defaults to `archicode-0.28.0`, `--runs` to 3; `--no-build` takes the working tree's `target/` as it is (a missing base is still built). The table is one header line, `case | base ms | new ms`, then one line per case that starts with its name and holds the two times as plain numbers in the same three columns; no other line of the output holds `|`. The cases:

1. `views generate, synthetic 111`
2. `views generate, synthetic 221`
3. `views generate, synthetic 441`
4. `views generate, docs/architecture`
5. `kernel compute (Brightcart map)`
6. `kernel quiet (replaces-large-pair)`
7. `kernel compare (replaces-large-pair)`
8. `kernel apply_patches (replaces-large-pair)`
9. `editor kernel decode`
10. `editor kernel load (decode and instantiate)`

Exit 0 when every case was measured on both sides, whatever the figures. Exit 2, with one line, on a usage error or a failed build; exit 1, with one line that names the case, when a command exits non-zero, a kernel answers with `error` or a page does not load. Each `views generate` sample runs on a fresh copy of the workspace, with the working-tree copy of `docs/architecture` for both sides. Sides alternate within one invocation; the figure is the median.

## Flows and Processing Logic

Options, base build (skipped if the jar, the wasm and the page are cached), new build, temp folder, `views generate` cases, record kernel inputs, replay them (one warm-up call, then the samples), load the pages, print the table, remove the temp folder.

## Reliability, Performance, and Scalability

The machine's noise was ±30% during the review: medians and alternation limit it, and no case has a ceiling. A full run is some minutes, mostly `views generate` at 441 elements.

## Security and Privacy

None: local files only.

## Validation

- `scripts/bench.sh --base-tag archicode-0.28.0` prints the ten rows; row 9 new is under 15 ms.
- `grep -c "Uint8Array.from(atob" src/main/editor/model/kernel-bridge.js` prints 0.
- `load-kernel.test.js` passes unchanged; the P1 suites and `scripts/byte-identity.sh` pass.

## Risks

- RISK-1: a later wave changes a kernel input so that the 0.28.0 kernel refuses it. The bench then fails with the entry's name; the wave's kernel changes are additive.
- RISK-2: `bench.mjs` uses the test support modules (`harness.js`, `library-page.js`, `layered-folders.js`); W-6 moves helpers into them and must keep these exports.
- RISK-3: a later change of `docs/architecture` that 0.28.0 cannot load fails row 4; the row would then need the tag's copy.

## Open Questions

None open. Resolved here:

- Q-1 (how to get the base jar): DEC-1, from reading `scripts/byte-identity.sh` and the wave's default.
- Q-2 (where the synthetic workspaces come from): DEC-3, the wave's default.
- Q-3 (which fixture each kernel entry uses; the gate's wording admits two readings): DEC-4, `compute` on the Brightcart map and the three others on the large pair, the fixture the gate and the budget test name for edits.
- Q-4 (can the 15 ms hold): yes, measured 2.4 ms (Current State). No gate conflict.

## Deferred

TBD — none.
