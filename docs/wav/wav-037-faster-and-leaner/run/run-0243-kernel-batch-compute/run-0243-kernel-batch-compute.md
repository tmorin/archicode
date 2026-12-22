---
type: run
run: 0243
status: completed
profile: feature
wave: 037
---

# Run 0243: kernel-batch-compute

Wave 037, manifest id W-4 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P2).

## Bench figures

Before any change, `scripts/bench.sh` (base archicode-0.28.0, median of 3, exit 0):

```
case | base ms | new ms
views generate, synthetic 111 | 2923.39 | 3023.24
views generate, synthetic 221 | 5379.35 | 5597.75
views generate, synthetic 441 | 17302.15 | 29691.41
views generate, docs/architecture | 5386.98 | 5421.07
kernel compute (Brightcart map) | 1.61 | 0.84
kernel quiet (replaces-large-pair) | 103.45 | 97.08
kernel compare (replaces-large-pair) | 147.64 | 133.25
kernel apply_patches (replaces-large-pair) | 68.05 | 68.83
editor kernel decode | 83.12 | 4.98
editor kernel load (decode and instantiate) | 86.17 | 7.57
```

Kernel calls of `views generate` on the synthetic workspace of 441 elements: 1002 calls, all of `compute` (counted with a temporary line in `ViewpointKernel.call`, removed; no source file differs from HEAD).

## After figures

After the change, `scripts/bench.sh` (base archicode-0.28.0, median of 3, exit 0). The machine was busier than for the before table, so the base column moved too (441 elements: 17302 ms then, 27573 ms now); compare the two columns of one table, not across tables.

```
case | base ms | new ms
views generate, synthetic 111 | 10240.69 | 8004.88
views generate, synthetic 221 | 17485.42 | 13100.35
views generate, synthetic 441 | 27572.81 | 23724.41
views generate, docs/architecture | 5222.39 | 4146.55
kernel compute (Brightcart map) | 1.60 | 0.85
kernel quiet (replaces-large-pair) | 103.04 | 94.38
kernel compare (replaces-large-pair) | 143.33 | 124.47
kernel apply_patches (replaces-large-pair) | 43.89 | 43.30
editor kernel decode | 50.89 | 2.80
editor kernel load (decode and instantiate) | 53.35 | 4.41
```

`views generate` at 441 elements is lower than the base: 23724 ms against 27573 ms (before the change it was 29691 ms against 17302 ms).

## Proof of identity

`scripts/byte-identity.sh` (base archicode-0.19.0) exit 0: workspaces 24; commands compared 380; identical 305; accepted by the exceptions 74; unexpected 0; self-check ok. `scripts/byte-identity-exceptions.txt`, `scripts/byte-identity-stdout-changes.txt` and `scripts/byte-identity-new-files.txt` have no difference from a1d196b. `compute_many` is found under `src/main` and `src/test`.

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The ArchiCode model of ArchiCode (`docs/architecture/manifests/archicode.yaml`) gained the element `compute_many` in task-005.
