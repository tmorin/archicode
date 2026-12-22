---
type: tdd
run: 0242
status: proposed
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: kernel hot paths

## Summary

One view costs less inside the viewpoint kernel: the compiler setting is chosen by the bench, `mark_expandable` stops rebuilding the whole view for every closed box, the technology/application map reuses the relationship sets of `Shared` and parses its link references once, and `compare::candidates` and `parts()` do less work per pair. No output, no sentence and no contract changes.

## Scope

In: `src/main/rust/viewpoint-kernel/` (`src/lib.rs`, `src/compare.rs`, `Cargo.toml`, `embed.sh`, their `*_tests.rs`), an optional `--new-wasm FILE` option of `scripts/bench.mjs`, the run's figures.
Out: the batch entry `compute_many` (W-4), `apply_patches` and the editor layer cache (W-5), any host (Java or editor) change, any output change.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-3 and the phase P2 gate of the wave plan: P2-1 (bench times lower than the base, figures recorded before and after), P2-3 (the kept setting with each tried setting's time and size), P2-4 (byte-identity, exception files unchanged), P2-5 (the suites). P2-2 belongs to W-4.

## Technical Goals

- TG-1: the `views generate, synthetic 441` row of `scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time (39.4 s against 39.9 s at P1, a 1.5 % gap inside the noise of the machine): the run records the gain in percent next to the rebuild count, and does not claim a gain it did not measure.
- TG-2: the setting kept is recorded with the bench time and the `.wasm` size of every setting tried.
- TG-3: every output stays byte for byte what it is.

## Non-Goals

No stateful kernel, no new entry, no new field, no `CONTRACT_VERSION` change, no rewrite of the view assembly, no change of any `*.json` shared case (cases may be added, none changed).

## Assumptions

- ASM-1: the bench figures of P1 (`views generate` 441: 39.97 s base, 39.39 s new; `apply_patches`: 119.6 ms base, 115.4 ms new; the kernel `compute` on the Brightcart map 1.1 ms) show that the cost of `views generate` is many calls of `compute`, each costly on a large layer, not the JVM. To be confirmed by counting rebuilds in task-001 before any change.
- ASM-2: `CARGO_PROFILE_RELEASE_OPT_LEVEL` overrides `opt-level` for one `embed.sh` run without editing `Cargo.toml`, so the three settings can be built from one tree into three `--out` files.
- ASM-3: a pinned `wasm-opt` may be unobtainable offline on this machine (none is installed). Then the settings are tried without it and the run document says why; "no wasm-opt" is then the recorded value, not a skipped column.

## Constraints

- CON-1: byte identity of every output (`scripts/byte-identity.sh`, the saved views, `src/test/resources/technology-map/expected-boxes.json`, the shared cases). The two exception files stay untouched.
- CON-2: the kernel keeps no memory between calls; `RESULT` is not touched outside `abi_tests.rs`.
- CON-3: line coverage of the kernel stays at or above 90 %; clippy `-D warnings`, rustfmt clean.
- CON-4: nothing built is committed; the toolchain is the one of `rust-toolchain.toml`.
- CON-5: tests live in the existing `*_tests.rs` files.

## Current State

- `mark_expandable` (`lib.rs`) copies the items, builds one `Shared` for the whole run, then for every leaf item with children pushes its id on `expanded`/`opened`, calls `build_in` (a full view assembly) and compares items and links with the shown ones. The cost is candidates times one full build.
- `Shared::rels()` caches the distinct sorted relationships per element; the function `map` still computes `e.relationships.iter().collect::<BTreeSet<_>>()` itself (`lib.rs` near line 1219), and `map_links`/`map_highlight` parse the JSON `links` and `highlight` entries (`serde_json::from_value` with a clone per entry) up to four times in one computation (`map`, `mark_highlighted`, and `dangling_in_lists` on failure).
- `parts(r)` returns a `Vec<&str>` and is called for each pair in `is_ancestor_of`, `visible` and `project` of `map`.
- `compare::candidates` computes `norm_text(&fp.kind)` twice per pair and `norm_text(&fp.name).to_lowercase()` per pair inside the double loop over removed and new elements, and clones `kind` for the sibling lookup.
- The compiler setting is `opt-level = "z"`, `lto`, `codegen-units = 1`, `panic = "abort"`, `strip`. `target/kernel/viewpoint_kernel.wasm` is 813,720 bytes in the working tree. `wasm-opt` is not installed.
- `scripts/bench.mjs` reads the new kernel from `target/kernel/viewpoint_kernel.wasm`.

## Proposed Design

- DEC-1, order of work: measure first (before figures and the count of rebuilds per view), then change the code, then try the settings on the changed code, then measure after. The settings are tried last because the code decides which cost is left.
- DEC-2, `mark_expandable`: keep the observable rule ("a box is expandable when opening it changes the shown items or links") and replace the rebuild by a structural test where the rule can be decided from the input without building, and rebuild only for the candidates the test cannot decide. The test is added as a precondition that returns "does not open anything" or "undecided", never "opens" on its own, so a wrong test can only cost time, not a mark; the exact conditions (children all hidden by `hidden`, the focal element, a fold, a facet removal, `applications: false`) are found by the implementer from the profile of task-001. Proof of equality: the old rebuild stays as a `#[cfg(test)]` function, and under `cfg(test)` `compute_json` asserts that the marks of the new code equal the marks of the old on every call, so every input any Rust test feeds it (the shared cases files that `lib_tests.rs` reads included) is compared; the saved views and the maps of `expected-boxes.json` are covered by `scripts/byte-identity.sh` and the Java and node tests. A new case in `lib_tests.rs` for each condition the test decides. Alternative rejected: one build with every candidate opened (the links regroup, so the answer per box differs).
- DEC-3, `map`: take the distinct sorted relationships from `shared.rels()`; parse `links` and `highlight` into `Vec<LinkRef>` once per computation and pass them to `mark_highlighted` and `check_entries_match`. The error sentences and the order of the checks (the lists first, then the ends of the links) do not move. `dangling_in_lists` keeps its own parse, it runs only on failure.
- DEC-4, `parts()`: callers that only walk the segments use an iterator or index the string (`r.split('.')`, `rfind('.')`), no `Vec` per call; `is_ancestor_of` becomes the mirror of `is_descendant_of` (`starts_with` plus the byte after). `parts()` itself stays for the callers that index segments.
- DEC-5, `compare::candidates`: hoist per element what the double loop recomputes (`norm_text(kind)`, the lowercased name, the parent) into the `gone` and `fresh` vectors, computed once per element, before the loop. The order of `out` and the `reasons` do not move.
- DEC-6, compiler setting: build `"z"`, `"s"` and `3` from one tree with `CARGO_PROFILE_RELEASE_OPT_LEVEL` and `embed.sh --out`, each also through a pinned `wasm-opt` when one can be obtained (ASM-3), and measure each with `scripts/bench.mjs --new-wasm FILE` (new option, default unchanged). Keep `"z"` unless another setting is faster by at least 10 % on the kernel rows (the wave default). The bench time and the `.wasm` size of each setting are recorded in the run document; a setting that is kept is written in `Cargo.toml` with its reason in a comment. A `wasm-opt` is kept only when `embed.sh` can obtain it pinned (version and checksum) on a machine and in CI without a change under `.github/`, since `./mvnw` and CI both run `embed.sh`; otherwise its figures are recorded and the kept value is "no wasm-opt".
- DEC-7, bench scope: the before figures are taken on the tree as it is at the start (`scripts/bench.sh --base-tag archicode-0.28.0`), the after figures at the end. The run document holds the table of both.

## Interfaces and Behavior

None changes: `compute`, `quiet`, `compare`, `apply_patches` and their JSON are as they are; `CONTRACT_VERSION` unchanged. `scripts/bench.mjs` gains the optional `--new-wasm FILE`.

## Flows

task-001 before figures and rebuild counts, task-002 `mark_expandable`, task-003 map, `parts()` and `candidates`, task-004 the compiler setting, task-005 after figures and the full proof. One chain: each step builds into the same `target/`.

## Error Handling

An error sentence that differs by one character is a failure of CON-1. The shared cases files (`src/test/javascript/viewpoint-kernel/`, `src/test/resources/`) are read by Java and node tests and detect it.

## Security, Privacy and Compliance

A downloaded `wasm-opt` (if any) is untrusted: it is fetched into its own empty folder outside the repository, from the project's release page, its version and checksum are written in `embed.sh`, and nothing from that folder is run as a script.

## Test Strategy

- Rust: the oracle comparison of DEC-2 (asserted on every `compute_json` call under `cfg(test)`) and one case per decided condition in `lib_tests.rs`; a map case where `links` and `highlight` name the same relationship (DEC-3); `compare_tests.rs` stays unchanged and green (DEC-5).
- `scripts/byte-identity.sh` (380 comparisons at the last run), the node suite and the Java tests that read the shared cases.
- The bench, before and after.

## Observability

The run document holds the table of bench figures, before and after, and the table of settings (opt-level, wasm-opt, bench times, size).

## Rollout and Compatibility

Nothing to migrate. The kernel is rebuilt by `./mvnw` and `embed.sh`; the `.wasm` is not in git.

## Risks

- RISK-1: the structural test of DEC-2 marks or unmarks a box that the rebuild did not. Mitigation: it can only answer "no" or "undecided", and the oracle comparison runs on every fixture.
- RISK-2: the 441-element time is dominated by something else (the JVM, the YAML reader, the number of calls). Mitigation: task-001 counts rebuilds first; if `mark_expandable` is under 20 % of a view, the run says so and records what the gain is; the criterion compares with the base, not with a target.
- RISK-3: `wasm-opt` is unobtainable, needs a CI change, or its output differs between machines. Mitigation: ASM-3 and DEC-6; a setting that is not reproducible or that needs a change under `.github/` is not kept.
- RISK-4: `"3"` makes the `.wasm` much larger (the editor embeds it as base64). Mitigation: size recorded; the 10 % rule is the default and the size is part of the recorded choice.

## Open Questions

None open. Resolved:

- Q-1 resolved: where the time of `views generate` goes. Decision DEC-1 and RISK-2: the first task counts the rebuilds, nothing is assumed (the figures of P1 give ASM-1 only).
- Q-2 resolved: how to prove the structural test equal. DEC-2: the rebuild kept as a test oracle, answers limited to "no" or "undecided".
- Q-3 resolved: whether a pinned `wasm-opt` can be tried. ASM-3: none is installed (`ls ~/.cargo/bin` shows no `wasm-opt`); the task tries to obtain it and records the outcome.
- Q-4 resolved: how to try three settings from one tree. ASM-2 and DEC-6 (a cargo environment override of the profile, one `--out` per setting).

## Task Breakdown

1. task-001: before figures and the count of rebuilds per view.
2. task-002: `mark_expandable` without a rebuild per closed box.
3. task-003: map relationships, link references once, `parts()`, `candidates`.
4. task-004: compiler setting by the bench.
5. task-005: after figures, byte identity and the suite.

No gate conflict: the figures of P1 do not show that a P2 criterion cannot hold. Criterion P2-2 is carried by W-4 and the `apply_patches` part of P2-1 by W-5; this run records its own figures for both and may not claim them.
