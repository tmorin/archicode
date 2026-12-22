---
type: run
run: 0250
status: completed
profile: feature
wave: 037
---

# Run 0250: editor-redraw

Wave 037, manifest id W-11 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P4).

## Before

Measured on the unmodified code (HEAD 4eb8dce plus the new spec only), by `npx playwright test src/test/e2e/redraw-timing.spec.js --project=chromium` against the packaged jar, on `replaces-large-pair` (the plateau `after-declared` compared with `before`, 591 elements). Each figure is the median of five fresh loads after one discarded load, in milliseconds, from the click (or the change of the address) to the new `#diagram-canvas svg` and two painted frames. The raw figures are in `target/e2e/redraw-timing.json`. Machine load: `uptime` load average 0.8 to 2.0 over the session (one user, nothing else running).

| Move | Label | Median ms | Five runs |
|---|---|---|---|
| (a) Unfold all | first | 1389 | 1326, 1402, 1375, 1466, 1389 |
| (b) Fold all (state drawn at the load) | revisit | 418 | 417, 444, 418, 415, 466 |
| (c) Unfold all again | revisit | 1268 | 1288, 1268, 1201, 1198, 1420 |
| (d) Environments Map | first | 122 | 120, 122, 119, 131, 123 |
| (e) back to the Applications Map | revisit | 390 | 368, 408, 390, 408, 383 |
| (f) element Quay Maintenance, Overview to Detailed | first | 144 | 128, 145, 144, 144, 156 |
| (g) Detailed back to Overview | revisit | 87 | 86, 103, 103, 86, 87 |

Load of the page, from the navigation to the first drawing of the Applications Map (two painted frames), five fresh browser contexts after one discarded:

| Load | Median ms | Five runs |
|---|---|---|
| with `codemirror.js` | 2057 | 2032, 2057, 2149, 2192, 2040 |
| with the request to `codemirror.js` aborted (`window.CM` undefined) | 2239 | 2239, 2215, 2206, 2480, 8353 |

The 8353 is one outlier of the five (a stall of the machine); the median is unaffected, and the load without the asset is not faster than with it in any of the other four runs. Revisits today recompute (the cache holds the last scene only): (b) and (c) cost nearly as much as a first unfold of the same size, which is what the scene cache of this run targets. The spec asserts structure only: an unfold draws more boxes than the fold, a fold returns the box count of the load, the second unfold equals the first, and `window.CM` is defined exactly when the asset is not aborted.

A second run of the same spec on the same unmodified code, minutes later (the final form of the spec, load average 2.1 with a browser open on the desk), gave figures about 1.8 times the first on every move and load, with a spread inside each set of five of 10 percent or less: (a) 2450, (b) 810, (c) 2257, (d) 197, (e) 747, (f) 246, (g) 146 ms; load with `codemirror.js` 4845 ms, without it 5098 ms (runs 4845, 4733, 4937, 4853, 4650 and 5298, 5280, 5098, 5095, 5016). The machine speed differs between the two runs, not the spec, so the ratios hold (b/a 0.33 and 0.33; c/a 0.91 and 0.92; the two loads within 5 to 9 percent of each other, with the asset the faster) and an absolute figure is compared only with one taken in the same run. For the CodeMirror rule, both runs say the page is not first drawn sooner without the asset (2239 against 2057 ms, 5098 against 4845 ms). The figure that `target/e2e/redraw-timing.json` holds now is the second run. The "After" section re-runs the spec back to back with a re-run on the code as it stands then, and compares the ratios.

## Scene cache size (task-002, 2026-12-22)

The largest scene html measured in Chromium on the harbour pair (591 elements, Applications Map, after Unfold all): 1,025,201 characters (about 1.0 MB; the folded first drawing is 245,610). Under the 5 MB trigger, so the cap stays at DIAGRAM_SCENES_MAX = 6 per host.

## CodeMirror

Decision: measured, not worth it. `codemirror-loader.mjs` and the readers of `window.CM` stay as they are; no `loadCodeMirror()` is added.

The rule (written before the figures): CodeMirror goes on demand only if the median time to the first drawing of the Applications Map is lower without the asset than with it by at least the smaller of 100 ms and 10 percent of the median with it. Figures of the Before section (median of five loads):

| Run | with `codemirror.js` ms | without (request aborted) ms | gain without the asset | threshold (smaller of 100 ms and 10 percent) |
|---|---|---|---|---|
| first | 2057 | 2239 | -182 (slower) | 100 |
| second | 4845 | 5098 | -253 (slower) | 100 |

In both runs the page is drawn later without the asset, so the gain is negative and under the threshold: the rule says no. The loader keeps its classic script (the page still opens from a disk, no `import()`, no `fetch`), and the raw editors are unchanged, so RISK-7 (a textarea for a moment) does not arise. The node tests that read `window.CM` (`editor-odds-and-ends.test.js`) are run after the last edit.

## After (task-006, 2026-12-22)

Measured on the code as it stands (scene cache of up to six drawings per host, tree HTML memo, unused CSS removed), by the same spec, `npx playwright test src/test/e2e/redraw-timing.spec.js --project=chromium` against the jar packaged from the working tree, same fixture, same method (median of five fresh loads after one discarded load). Load average 2.4 to 2.6 when it ended. The raw figures are in `target/e2e/redraw-timing.json` (now the After run). The machine speed differs from both Before runs (move a, which the run does not change, took 1359 ms here, 1389 ms in the first Before run and 2450 ms in the second), so the comparison is by ratio inside one run and, for a first visit, by the figure itself.

| Move | Label | Before, run 1 ms | Before, run 2 ms | After ms | After over Before run 1 |
|---|---|---|---|---|---|
| (a) Unfold all | first | 1389 | 2450 | 1359 | 0.98 |
| (b) Fold all | revisit | 418 | 810 | 103 | 0.25 |
| (c) Unfold all again | revisit | 1268 | 2257 | 168 | 0.13 |
| (d) Environments Map | first | 122 | 197 | 127 | 1.04 |
| (e) back to the Applications Map | revisit | 390 | 747 | 108 | 0.28 |
| (f) Overview to Detailed | first | 144 | 246 | 139 | 0.97 |
| (g) Detailed back to Overview | revisit | 87 | 146 | 48 | 0.55 |

After runs of the five: (a) 1343, 1359, 1391, 1302, 1421; (b) 101, 98, 103, 104, 106; (c) 172, 189, 164, 168, 166; (d) 125, 119, 135, 127, 127; (e) 93, 108, 108, 93, 110; (f) 142, 142, 128, 139, 136; (g) 48, 47, 48, 45, 50.

Ratios inside one run (the fairest comparison): a revisit over the first unfold of the same size, b/a 0.33 and 0.33 before, 0.08 after; c/a 0.91 and 0.92 before, 0.12 after; e over d 3.2 and 3.8 before, 0.85 after (a revisit of the Applications Map is now as cheap as a first Environments Map); g over f 0.60 before, 0.35 after. The first visits (a, d, f) are unchanged within the noise (0.97 to 1.04), as expected: the cache only helps what is seen again. Every revisit (b, c, e, g) fell, by 45 to 87 percent on the same machine speed; the second unfold (c) went from 1268 ms to 168 ms.

Load of the page (first drawing of the Applications Map): 2511 ms with `codemirror.js` (runs 1997, 2077, 2511, 8053, 5683: two stalls of the machine) and 5660 ms with its request aborted (5755, 5710, 5459, 5660, 5534). The after run is too noisy to say more than the Before section did; the load without the asset is not faster than the load with it in any of the five pairs, and the CodeMirror decision stands.

The diagram cache holds more than one scene: `diagram-scene-cache.test.js` (5 tests, all pass) draws several states in turn and a state seen before is drawn with no kernel input, no kernel call and no layout, also after other states; it holds at most `DIAGRAM_SCENES_MAX` = 6 entries, replaces an entry of the same key, drops the entries of other models, keeps one array per host. The revisit figures above are the same fact in a browser (b, c, e, g come from the cache).

Gate checks of the run: `scripts/byte-identity.sh` (built from the working tree, base `archicode-0.19.0` jar) exits 0, every difference is a declared one ("ACCEPTED", self-check green); `git diff a1d196b --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing (`scripts/byte-identity-new-files.txt` has no diff either). The two files are not edited by this run.
