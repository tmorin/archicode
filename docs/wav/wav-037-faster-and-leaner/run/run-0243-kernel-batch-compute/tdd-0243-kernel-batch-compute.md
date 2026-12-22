---
type: tdd
run: 0243
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: kernel batch compute

## Summary

A new kernel entry, `compute_many`, takes one model and N requests and answers N views, each exactly the answer `compute` would give for the same input. `views generate` sends the model of a layer once for a chunk of the built-in views of one viewpoint instead of once per view, and the editor marks the tabs of an element with one call instead of up to three. `compute` stays as it is, and `CONTRACT_VERSION` stays 5 (the entry is additive).

## Scope

In: `src/main/rust/viewpoint-kernel` (`src/lib.rs`, a new `many_tests.rs`, `README.md`, `CLAUDE.md`), `ViewpointKernel.java`, `KernelViewpointFactory.java`, `ViewpointFactory.java`, `GenerateViewsCommand.java` (the built-in views), `src/main/editor/model/kernel-bridge.js`, `src/main/editor/presentation/diagram-layout.js` (`markElementTabs`), the tests, `docs/architecture/manifests/archicode.yaml`, the folder `CLAUDE.md` files that name the entry points, the run's bench figures.
Out: `apply_patches` (W-5), the views named with `-i`, the maps and the views of `stories generate` (they keep `compute`), the tree marking by `quiet` (it keeps `quiet`: its answer is a set of references, not views), any change of an output, a sentence or a contract version.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-4 and the phase P2 gate of the wave plan: P2-1 (the bench time of `views generate` at 441 elements lower than the base, figures recorded before and after), P2-2 (`compute_many` found in both hosts, `compute` kept, contract version unchanged or raised additively), P2-4 (byte-identity, exception files unchanged), P2-5 (the suites). P2-3 belongs to W-3.

## Technical Goals

- TG-1: `views generate` on the synthetic 441 workspace makes a few dozen kernel calls (one per chunk, layer and viewpoint: at most two viewpoints are drawn there, so about 36) instead of 561 `compute` calls, and its bench time stays below the 0.28.0 base. The run records the before and after figures as measured, with the noise of the machine said, and claims no gain it did not measure.
- TG-2: `grep -rl compute_many src/main/java src/main/editor` lists a file under each folder.
- TG-3: every output stays byte for byte what it is; each answer of `compute_many` equals the answer of `compute` on the merged input (checked by tests in Rust, Java and node).

## Non-Goals

No stateful kernel (the kernel keeps no memory between calls), no change of `compute`, `quiet` or any answer, no `CONTRACT_VERSION` bump, no change of a shared `*.json` case file (cases may be added, none changed).

## Assumptions

- ASM-1: the cost of `views generate` left after W-3 is made mostly of the per-call work around the kernel (serialising the whole layer to a string, copying it into the Wasm memory, parsing it again, once per view; 561 times on the 441 workspace). To be confirmed by task-001 (the before figures, and the number of calls) before any change.
- ASM-2: the built-in views of one layer of one workspace, drawn by one factory (so of one viewpoint), share every input field but `focal` (`default_synthetic_label`, `elements`, `app_elements`, `only_changes`, `application_links`, `hide_unlinked`, `layer`). `KernelViewpointFactory` builds an input per view with the graph of the index as one shared `ArrayNode`, so the shared part is found by comparing the inputs without `focal`.
- ASM-3: the tabs of an element in the editor (`overview`, `detailed`, `deep`) are three inputs equal but for `viewpoint`, since `buildKernelInput(id, reference, { facet })` is called with no fold and no layer option.

## Constraints

- CON-1: byte identity of every output (`scripts/byte-identity.sh`, the shared cases, the saved views). The two exception files stay untouched.
- CON-2: the kernel keeps no memory between calls; `RESULT` is written only through `respond`.
- CON-3: line coverage of the kernel at or above 90 percent, clippy `-D warnings`, rustfmt clean; coverage floors of the Java and editor suites hold.
- CON-4: the editor page opens from a disk: `computeMany` is a plain method of the kernel object, no `import()`, no `fetch`.
- CON-5: nothing built is committed; tests live in the existing test folders (a new `many_tests.rs` follows the `quiet_tests.rs` pattern).

## Current State

- `compute_json` reads an `Input`, calls `prepare` (checks the `change`s, applies the facet), then `build` (which makes a `Shared` of the elements), `mark_expandable` (unless `deep`), `add_stereotypes`, and writes `{version, items, links, warnings}`; an error is `{error}` with `dangling` for a map that failed on a list entry.
- `quiet_json` already does the shared part once (parse, `prepare`, one `Shared`) and loops over `focals` that change `viewpoint` and `focal`; it is the pattern to follow.
- `ViewpointKernel.call` allocates, writes and reads one string per call; `KernelViewpointFactory.create` builds the input, calls `compute`, parses the whole answer, and turns it into `Item`s and `Link`s.
- `GenerateViewsCommand.renderBuiltinViews` streams the built-in views of a layer (one per element and viewpoint service) and renders each right after its `create`, on a factory it asks the service for once per view (`createViewpointFactory`); a failing view throws after the views before it are written. On the 441 workspace the views are 441 overview and 120 detailed.
- `markElementTabs` (`diagram-layout.js`) calls `kernel.compute` once per other tab (up to three, one fewer for the current tab and for `detailed` on a leaf kind), each with its own `buildKernelInput`, then builds the ghosts and tests for emptiness; on an error through a facet it asks `facetRemovesElement`.

## Proposed Design

### The entry

DEC-1: `compute_many` (Rust `compute_many_json`, exported `compute_many`, `ViewpointKernel.computeMany`, `kernel.computeMany`).

```
input : the input of `compute` (its `viewpoint` and `focal` are the defaults of a request), and
        requests: [{ focal?, viewpoint? }]                    (each request may name the element and the viewpoint; each defaults to the input's)
output: { version, views: [ <the answer of compute for that request> ] } | { error }
```

An answer of `views` is what `compute` would answer for the input with that `viewpoint` and `focal`: `{version, items, links, warnings}` or `{error}` (with `dangling` for a map). An input that cannot be read, a `change` that is not a word and a facet that fails are the one top-level `{error}`, as they are for `compute` and `quiet`. `warnings` of the facet are said in each view, as `compute` says them. A request that holds any other key is `invalid input` (`deny_unknown_fields`), so the set of overridable fields grows only on purpose.

DEC-2: `compute_json` and `compute_many_json` share one function `view_of(input, shared, warnings)` that builds, marks, adds the stereotypes and returns the `Output` or the error with its `dangling`; `compute_json` calls it with a `Shared` made after `prepare`, exactly as `build` made it. The oracle for the tests is `compute_json` on the merged input.

DEC-3: the model is parsed once, `prepare` runs once, one `Shared` is made, and the loop sets `input.viewpoint` and `input.focal` for each request. `mark_expandable` still makes its own `Shared` (it pushes to `expanded`/`opened` and pops, so the input is back as it was after each request).

DEC-4: additive: `CONTRACT_VERSION` stays 5, the README, the header of `lib.rs` and the folder `CLAUDE.md` that counts the entry points say a seventh one, `states_json` and `compute` are untouched. `ViewpointKernel.CONTRACT_VERSION` and `KERNEL_CONTRACT_VERSION` stay 5.

### The command line

DEC-5: `ViewpointFactory` gains `default void prefetch(Workspace workspace, List<View> views) {}`. `create` builds its input in a method `inputOf(workspace, view)` that `prefetch` calls too, so the two cannot drift. `KernelViewpointFactory.prefetch` takes the views with an `element` (not a map), groups them by their input without `focal` (ASM-2), calls `compute_many` once per group with the first input and `requests: [{focal}]`, and keeps the answer of each view (an `{error}` of one view included) in an identity map; `create` uses and removes the kept answer in place of its own `compute` call, and the rest of `create` (the error sentence, the version check, the translation) is unchanged. A top-level `{error}` keeps nothing, so each view then goes through `compute` and `create` raises at the same point, with the same sentence. The same holds for a map, a view with no `element` and any view the prefetch did not see.

DEC-6: `renderBuiltinViews` collects the views in the order it has today and handles them by chunks of 32 (a constant, which the bench may tune; the figure is recorded): for each chunk, one factory per viewpoint service (the factory is built once for the chunk, since the kept answers live on the instance), `prefetch` of the views of that service, then create and render each view in the original order with the factory of its service. The chunk bounds the memory of the kept answers and keeps the order of the warnings and of the files. The views named with `-i` and those of `stories generate` keep their loop.

### The editor

DEC-7: `markElementTabs` builds one input (the first tab asked), sets `requests` to `[{viewpoint}]` of the tabs to ask (the input keeps its `focal`), and calls `kernel.computeMany` once, and not at all when no tab is to be asked; the loop over the tabs reads `out.views[i]` as it read the result of `compute`. A top-level `error` is read as every tab being an error with that sentence (the same branch as today: through a facet, `facetRemovesElement`). The warnings of the kernel are shown by `computeMany` as `compute` shows them, once each.

DEC-8: the tree marking keeps `quiet`: it needs only references, and its tests fix at most one call per layer.

DEC-9: `ViewpointKernel` counts its calls by entry (`calls(String function)`, a read-only count of the `call` method; no behaviour depends on it), so that a test states the saving and not only the bench: the bench is noisy, a count is not.

### Tests (Test Strategy)

- TS-1 (Rust): `many_tests.rs`: for each fixture input of `quiet_tests.rs` and `lib_tests.rs` shapes (overview, detailed, deep, a facet, a comparison, a map), `compute_many` equals `compute` on the merged input for every request, including an error one (unknown focal) and a facet error; the top-level errors; the unknown key of a request; the ABI export in `abi_tests.rs`.
- TS-2 (Java): a unit test of `KernelViewpointFactory` that prefetches the built-in views of a shared fixture and compares the `Viewpoint`s with those of `create` alone, and the sentence of a failing view with and without the prefetch (a top-level error and a view-level one); a test that the kernel calls of `views generate` on a workspace of N elements are fewer than N (DEC-9); `byte-identity.sh` as the guard.
- TS-3 (node): `kernel.computeMany` equals `kernel.compute` on the conformance inputs; `markElementTabs` on a fixture marks the same tabs as before, with one call of `computeMany` and none of `compute` (the counting pattern of `quiet-references.test.js`).
- TS-4: the shared cases files are unchanged (`git diff` of `src/test/javascript/viewpoint-kernel/*-cases.json` shows no removed line).

## Security

No new input source: the entry parses JSON from its own host with the same reader as `compute`. The size of a request list is the host's own; no limit is added.

## Risks

- RISK-1: a result of `compute_many` that differs from `compute` (state carried from one request to the next: `expanded`, `opened`, a facet applied twice). Guard: DEC-3 (the facet is applied once, before the loop, and `compute_json` does the same work on the same data), TS-1 on every request of every fixture.
- RISK-2: the memory of a chunk of 32 answers in Java for a large layer. Guard: the chunk; the figure of a 441 run is recorded.
- RISK-3: the time of `views generate` at 441 is not lower than the base (the machine's noise is large, see the figures of W-3). Guard: the bench alternates the sides and takes medians; the run records the figures it gets and, if not lower, says so and stops at Stage 11 as a blocker, never weakened.
- RISK-4: a fake kernel in a node test lacks `computeMany`. Guard: grep the tests that replace `compute` or `quiet` on the kernel object, and give the fake the method (task-004).
- RISK-5: the model of ArchiCode (`docs/architecture`) drifts. Guard: the element `compute_many` is added next to `quiet`, with the `calls` relationships of the viewpoint adapter, of the editor model layer (the bridge) and of the editor presentation layer (`markElementTabs`), and `ArchitectureDriftTest` and `ArchitectureImpactTest` run in the suite.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-5): where the batch sits in Java. `prefetch` on the factory, with a fallback to `compute`, keeps the error order and every sentence; a batch API that replaces `create` would change when a failing view throws. Resolved from the code of `renderBuiltinViews`.
- Q-2 (resolved, DEC-1): what a request may override. `focal` and `viewpoint` only, the two keys the two hosts vary; a request with another key is refused, so widening it later is additive. Resolved from ASM-2 and ASM-3.
- Q-3 (resolved, DEC-8): whether the tree marking moves to `compute_many`. No: `quiet` answers for a whole layer in one call with less data than N views, and the wave allows "or `quiet`, where the semantics match". The tab marking is the editor's user of `compute_many`.
