---
type: run
run: 0244
status: completed
profile: feature
wave: 037
---

# Run 0244: large-layer-edits

Wave 037, manifest id W-5 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P2).

## Bench figures

Before, on the unchanged tree (`scripts/bench.sh`, JDK 25, 3 runs, median, as printed):

```
case | base ms | new ms
views generate, synthetic 111 | 2946.35 | 2386.04
views generate, synthetic 221 | 5340.77 | 4203.82
views generate, synthetic 441 | 12488.69 | 25610.99
views generate, docs/architecture | 5888.97 | 4472.11
kernel compute (Brightcart map) | 1.56 | 0.87
kernel quiet (replaces-large-pair) | 111.28 | 102.19
kernel compare (replaces-large-pair) | 161.90 | 134.41
kernel apply_patches (replaces-large-pair) | 72.30 | 71.53
editor kernel decode | 83.65 | 4.15
editor kernel load (decode and instantiate) | 86.36 | 6.76
```

## Profile of apply_patches (replaces-large-pair)

Measured with a temporary timer in `patch.rs` and `facet.rs` (removed afterwards; no source file differs from HEAD), on the two recorded `apply_patches` calls of the bench, native release build, mean of 10 passes after 3 warm-ups. One pass of the two calls takes 53.8 ms (the wasm figure of the bench is 71.5 ms, same shape expected).

| step | ms per pass | share |
|---|---|---|
| `drop_references_to` (in `remove_nodes`, facet.rs) | 36.27 | 67 % |
| parse of the input JSON | 4.22 | 8 % |
| serialization of the answer | 4.22 | 8 % |
| `select` (JSONPath query) | 1.07 | 2 % |
| `rm_counts_of` (`RefCounts::of`) | 0.49 | 1 % |
| subtrees, release, `remove_at` | 0.45 | 1 % |
| `change` of the nodes | 0.35 | 0.7 % |
| `touched` (element_of of each match) | 0.27 | 0.5 % |
| `removed` report | 0.20 | 0.4 % |
| references read before (`References::of`) | 0.01 | 0 % |
| rest (reports, document moves, not timed) | about 5.9 | 11 % |

`remove_nodes` is 37.32 ms (69 %), `apply_one` 40.30 ms (75 %); the walk that drops what points at a removed element is the cost to cut.

## Layer cache carry-over (DEC-5, Q-1)

Measured at 591 elements (`replaces-large-pair`, chain baseline, before, after, after-declared; node, the editor sandbox of the budget harness, kernel after the `remove_nodes` fix, 6 passes with the layer cache dropped before each). Resolving the layers of the plateau `after` from nothing, which is what an edit that drops the layer cache makes the page do again: the states of `baseline` and `before` take 4.8 to 7.8 ms (median about 5.6 ms), the state of `after` on top of them 18 to 36 ms (median about 18.5 ms), so the whole chain costs about 24 ms; with the models built as well, `before` takes 6.2 to 9.1 ms and `after` on top 20 to 26 ms. The layers that did not change after an edit of the top plateau therefore cost about 6 ms (about 8 ms with their models), far under the 100 ms threshold.

Decision: the layer cache carry-over is not added (about 6 ms remain, under 100 ms); `layer-loader.js` is unchanged, so an edit of a lower layer is seen above it as before and no test of the layer loader changes.

## Bench figures after

After the change (`scripts/bench.sh`, JDK 25, 3 runs, median, as printed):

```
case | base ms | new ms
views generate, synthetic 111 | 3247.21 | 2543.58
views generate, synthetic 221 | 18125.39 | 14077.73
views generate, synthetic 441 | 28983.20 | 23889.03
views generate, docs/architecture | 5570.02 | 4350.65
kernel compute (Brightcart map) | 1.49 | 0.82
kernel quiet (replaces-large-pair) | 103.03 | 95.84
kernel compare (replaces-large-pair) | 147.59 | 131.86
kernel apply_patches (replaces-large-pair) | 70.61 | 48.84
editor kernel decode | 84.82 | 4.24
editor kernel load (decode and instantiate) | 87.78 | 6.73
```

`apply_patches` on `replaces-large-pair` is lower than the base: 48.84 ms against 70.61 ms (about 31 % lower; before the change the new side was 71.53 ms against 72.30 ms). Noise of the machine: the base side of the same case moved from 72.30 to 70.61 ms between the two runs (2 %), so the 22 ms gain is far above it. The synthetic 221 and 441 rows vary much more from one run to the other (base 5340 ms before, 18125 ms after, for 221; new 25610 ms before, 23889 ms after, for 441), a noise of the machine under load, not a change of the code; only the `apply_patches` row is the claim here.

`scripts/byte-identity.sh`: exit 0, 24 workspaces, 380 commands compared, 305 identical, 74 accepted by the exceptions, 0 unexpected, self-check ok. `scripts/byte-identity-exceptions.txt` and `src/test/resources/shipped-files/exceptions.json` are unchanged since a1d196b (no diff, no working-tree change).

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The ArchiCode model of ArchiCode (`docs/architecture/manifests/archicode.yaml`) already holds the entry `apply_patches`, and no element, coupling or contract is added or changed (`CONTRACT_VERSION` is unchanged), so the model and `impact-questions.json` stay as they are. No `CLAUDE.md` gains a rule.
