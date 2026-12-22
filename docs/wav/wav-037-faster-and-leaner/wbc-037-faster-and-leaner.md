---
type: wbc
wave: 037
status: completed
date: 2026-12-20
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - https://claude.ai/artifact/VeTiNp8VVirZBHkir2VTj2
---

# Wave 037 — Faster and leaner — Business Case

## Context

ArchiCode 0.28.0 is released with no known defect. A read-only review of the code base (four agents, one per area: the Java command line, the editor, the Rust kernel, the build and CI) measured where time goes and where lines could go. Its report is the artifact linked above. This wave turns that report into work. No backlog or analysis register exists in this repository (follow-ups are GitHub issues), so `sources` is empty. Issue #216 (the hash order of `query graph`) is not in scope.

What the review measured on commit `a1d196b`:

- `views generate` spends 90% of its time in the kernel (JFR, 5,112 of 5,677 samples on a 441-element synthetic workspace). The time per view grows with the model: 17 ms at 111 elements, 28 ms at 441. Each view sends and parses the whole model again.
- The kernel rebuilds a map view once per closed box with children (`lib.rs:2133-2179`). It is compiled for size (`opt-level = "z"`, no `wasm-opt`).
- The editor turns the embedded kernel from base64 into bytes in 113 ms at every boot. A plain loop does it in 8 ms.
- On the 591-element fixture `replaces-large-pair`, any edit rebuilds every plateau, which takes 250 to 700 ms. Most of that time is spent inside the kernel's `apply_patches`.
- The CI pipeline on main takes about 10.5 min. The Firefox end-to-end job (525 s) sets that pace; the same tests take 274 s in Chromium.
- The product code is lean: the editor has no unused function. The lines that can go are mostly repeated test setup (3,150 verbatim duplicate lines in the node tests), three viewpoint services that differ by 4 lines, and small repeats in the kernel and the CI file.

## Problems / Opportunities

Facts measured on 2026-12-20 at commit `a1d196b`, each with its cause.

| Problem | Measured fact | Cause |
|---|---|---|
| Large workspaces render slowly, and worse than linearly | 90% of `views generate` is in the kernel; 17 ms per view at 111 elements, 28 ms at 441 | One kernel call per view, each sending the whole model (`KernelViewpointFactory.java:324`, driven by the loops of `GenerateViewsCommand.java:238-300`) |
| A map view costs one build per closed box | 1 + K builds for K closed boxes with children (read from the code, not timed) | `mark_expandable` rebuilds the view for each box (`lib.rs:2156-2171`) |
| The kernel is compiled for size | Setting read; its cost in time is not measured | `opt-level = "z"` (`src/main/rust/viewpoint-kernel/Cargo.toml:15`) |
| Every boot of the editor waits | 113 ms to decode the kernel, 8 ms with a plain loop | A callback per byte (`kernel-bridge.js:28`) |
| The editor stalls after an edit on a large workspace | 250 to 700 ms at 591 elements | Any text change empties the cache of every plateau (`layer-loader.js:672-686`). Most of the time is inside `apply_patches`, whose slow part is **not located yet**: W-5 profiles it first |
| Every pull request waits on one browser | 525 s for the Firefox job on main, 274 s of tests in Chromium | One unsharded job per browser (`ci-build.yaml:279-281`), and `Build` waits for all of them (`ci-build.yaml:363`) |
| Tests are longer to write and to change | 3,150 verbatim duplicate lines in the node tests; `open` redefined 51 times | Each test file declares its own helpers (`add-to-story-plateaus.test.js:31`, `brightcart-negative.test.js:43`); the support modules export no `open` |

## Options & Recommendation

**Objective.** `scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time, both for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`.

Costs are estimates of the production lines changed (documents and tests excluded), not measures. No option supersedes an ADR; the repository rule that each option supersedes is named where there is one.

| Option | Removes the causes | Cost | Supersedes | Verdict |
|---|---|---|---|---|
| 1. Measure first, then speed, then lines | Yes, all of the table | About 3,000 lines, 11 runs | Nothing | **Recommended** |
| 2. Lines first, then speed | Yes | About 3,300 lines, 11 runs: the speed runs redo part of the tidy-up in `lib.rs` and the Java kernel adapter | Nothing | Rejected: same result, more rework |
| 3. Move all the twinned rules into the kernel now | No: it removes lines but none of the speed causes, which would still need their runs | About 4,200 lines more (2.7k removed, 1.5k Rust added), about 6 runs more | The shared cases files as the way the two hosts agree | Rejected as a first step: every sentence is a contract, and the editor would need the kernel before its first verdict. W-10 pilots the smallest family |
| 4. A stateful kernel (load once, then small calls) instead of a batch call | Yes for the render cause | About 500 lines in place of W-4's 300, 11 runs | "The kernel keeps nothing between calls", and a contract bump for both hosts | Rejected: `compute_many` removes the same cause, follows the existing `quiet` entry and costs less |

Option 1 writes a benchmark against the released 0.28.0 jar before any change, so each speed run proves its gain. Line reductions follow, so they do not churn code the speed runs are about to change.

## Vision

On the same machine, `views generate` and the editor's post-edit rebuild on large workspaces run faster than the 0.28.0 jar, and the benchmark records the figures before and after. The editor boots without the 0.1 s decode. The Firefox job no longer sets the pace of the CI pipeline. The test suites share their helpers, the viewpoint plug-in layer is one table, and the kernel reports the links and highlights it drops, so the hosts no longer filter them. A pilot decides, with figures, whether the rules written in both Java and JavaScript move into the kernel. Every output of every shipped workspace is byte for byte what 0.28.0 writes, and every warning and error sentence is unchanged.
