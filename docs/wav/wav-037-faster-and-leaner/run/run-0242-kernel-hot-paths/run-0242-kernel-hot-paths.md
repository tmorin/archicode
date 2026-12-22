---
type: run
run: 0242
status: completed
profile: feature
wave: 037
---

# Run 0242: kernel-hot-paths

Wave 037, manifest id W-3 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P2).

## Bench figures

Before any change, `scripts/bench.sh --base-tag archicode-0.28.0` on the unchanged tree (3 samples per side, medians; the 441-element figures vary much from one run to the next on this machine):

```
case | base ms | new ms
views generate, synthetic 111 | 3353.15 | 3220.83
views generate, synthetic 221 | 6451.47 | 5841.73
views generate, synthetic 441 | 37281.59 | 50188.40
views generate, docs/architecture | 9039.37 | 10262.23
kernel compute (Brightcart map) | 1.66 | 1.44
kernel quiet (replaces-large-pair) | 179.25 | 171.01
kernel compare (replaces-large-pair) | 252.05 | 254.70
kernel apply_patches (replaces-large-pair) | 139.22 | 138.26
editor kernel decode | 170.58 | 8.44
editor kernel load (decode and instantiate) | 175.74 | 13.66
```

Rebuild count: on the 441 workspace, `views generate` makes 561 `compute` calls (441 overview, 120 detailed), and `mark_expandable` calls `build_in` 1960 times in all (1400 for the overview views, 560 for the detailed ones), at most 6 per view (5 for an overview, 6 for a detailed); a temporary counter, removed.

## Settings tried

Each setting is built from one tree with `CARGO_PROFILE_RELEASE_OPT_LEVEL=<level> embed.sh --out FILE` and measured with `node scripts/bench.mjs --base ~/.cache/archicode-byte-identity/archicode-0.28.0/src --runs 7 --kernel-only --new-wasm FILE` (new option `--new-wasm FILE`: the kernel of the new side; `--kernel-only`: the kernel rows alone). The bench time is the sum of the medians (ms) of the three heavy kernel rows (quiet, compare, apply_patches, replaces-large-pair) on the new side; the base side of the same run is in the last column, since the machine's load varies from one run to the next (the rows compare each setting with its own base, not with each other). wasm-opt is binaryen version_134.a (`x86_64-linux` archive, sha256 `1d36402f83ccef82f7d53ed5cc4a1f55b73b4e9e141e469397cdcdc33d46f6dd`, checked against the `.sha256` of the release), fetched into its own empty folder outside the repository, only its `bin/wasm-opt` extracted and run, with `-Oz`, `-Os` or `-O3` to match and `--enable-bulk-memory --enable-bulk-memory-opt --enable-sign-ext --enable-nontrapping-float-to-int --enable-mutable-globals` (the compiler emits `memory.copy`). Two runs of wasm-opt on the same input gave the same bytes in each of the three cases.

| opt-level | wasm-opt | kernel bench ms | .wasm bytes | base ms of the run | new / base |
| --- | --- | --- | --- | --- | --- |
| z | none | 2026.99 | 814134 | 2018.43 | 1.00 |
| s | none | 1438.69 | 908075 | 1991.32 | 0.72 |
| 3 | none | 1095.77 | 1101361 | 1865.58 | 0.59 |
| z | -Oz | 1542.01 | 671116 | 1890.22 | 0.82 |
| s | -Os | 1271.62 | 775959 | 1901.60 | 0.67 |
| 3 | -O3 | 984.28 | 988223 | 1802.94 | 0.55 |

Build time of the kernel on this machine: z 41 s, s 52 s, 3 3 min 8 s.

The table measures the kernel in V8 (node), which is not what the command line runs: `views generate` runs the kernel compiled by Chicory into Java classes. The same tree measured through the packaged jar with `views generate` on the synthetic workspace of 441 elements (2 samples each, alternating with the 0.28.0 jar, same machine, same hour):

| opt-level | views generate 441, s | 0.28.0 jar, s |
| --- | --- | --- |
| 3 | 34.4, 34.6 | 28.2, 28.5 |
| s | 32.5, 28.0 | 28.2, 28.5 |
| z | 11.8, 12.3 | 28.2, 28.5 |

Kept: `opt-level = "z"`, no wasm-opt. The first choice, `3`, rested on the kernel rows of the bench and made the command line 22 percent slower than the 0.28.0 jar; `"z"` with the hot-path changes of this run is 2.3 times faster than it. DEC-6 judged the setting by the V8 rows, which is the wrong yardstick for the command line; the rule stays "keep `"z"` unless another setting is faster by 10 percent", measured on `views generate` through the jar. The bench's kernel rows are V8 figures and say nothing about Chicory.

wasm-opt is recorded and not kept: it would have to be fetched at every build, by `embed.sh` on every machine and in CI (`./mvnw` runs it, and the bench builds offline), with a pinned version and checksum, and its output has been shown identical only on this machine. The figures above stay as the record; a later change that vendors a pinned wasm-opt can use them.

## After figures

After the changes of this run (opt-level "z" and the kernel hot paths), `scripts/bench.sh --base-tag archicode-0.28.0` (3 samples per side, medians). The machine's load varies from one run to the next, so each row compares the new side with the base of its own run; the figures of the synthetic 111 and 221 workspaces move by a factor of two or three from one run to the next on both sides and show no difference:

```
case | base ms | new ms
views generate, synthetic 111 | 9263.66 | 9580.91
views generate, synthetic 221 | 16452.48 | 17895.84
views generate, synthetic 441 | 22911.03 | 13243.10
views generate, docs/architecture | 2135.71 | 2171.40
kernel compute (Brightcart map) | 0.91 | 0.51
kernel quiet (replaces-large-pair) | 70.43 | 65.03
kernel compare (replaces-large-pair) | 101.69 | 87.95
kernel apply_patches (replaces-large-pair) | 48.20 | 47.58
editor kernel decode | 56.01 | 2.75
editor kernel load (decode and instantiate) | 58.73 | 4.96
```

Is `views generate` at 441 elements lower than the base? Yes: 13243.10 ms against 22911.03 ms (new / base 0.58), and 11.8 and 12.3 s against 28.2 and 28.5 s in the alternating timings of "Settings tried". The `apply_patches` row is 47.58 ms against 48.20 ms: not lower in any useful sense, and that part of the criterion belongs to W-5.

## Proof of identity

`scripts/byte-identity.sh` exits 0: workspaces 24; commands compared 380; identical 305; accepted by the exceptions 74; unexpected 0; self-check ok. `scripts/byte-identity-exceptions.txt`, `scripts/byte-identity-new-files.txt` and `scripts/byte-identity-stdout-changes.txt` are unchanged since a1d196b (`git diff a1d196b` on them is empty).

## Canonical impact

None for `docs/architecture/`: the run changes the inside of the kernel engine (`mark_expandable`, the Map relationships, the link and highlight parsing, `candidates`) and the `opt-level` of its Cargo profile, with the same inputs, the same outputs and the same byte-identity proof. It adds no element, no relationship and no coupling, and moves none; the elements `archicode.kernel.engine.compute` and `archicode.kernel.engine.compare` keep the same uses. The TDD holds no `CI-arc-n` or `CI-dom-n` item, and the repository has no `docs/bkg` register.
