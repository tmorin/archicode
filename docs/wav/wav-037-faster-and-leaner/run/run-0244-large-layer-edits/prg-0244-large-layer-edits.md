---
type: prg
status: active
run: 0244
wave: 037
---

# Progress Log: Run 0244

## Start points

- repo: .; ref: refs/heads/wav-037-faster-and-leaner; sha: b7f3d0d75625f9821e5c00e801b1fd00372283aa

## Log
- 2026-12-21: Stage 4: TDD drafted (measure then remove the per-patch full-document walks of apply_patches, tighten the budget ratio, layer cache only if over 100 ms remain), 3 questions resolved (cache by measure, hot spot by profile, ratio by measure), 5-task pln parses, checked against TDD and repository by this agent (the drafter, no independent review), gate P2 confirmed (12 commands, 3 readings), no gate conflict
- 2026-12-21: design check of run 0244 ok
- 2026-12-21: Stage 5: KDML review of the TDD and pln by an agent that did not draft them: DEC-5 corrected (the layer cache already holds per-plateau states but is dropped whole by any edit, so the carry-over is what may be added), task-003 builds the editor before test:timing and keeps the budget's arithmetic test true, Q-2/Q-3 folded, gate P2 checks kept (each command is a whole span of its criterion, the lower-than-base figure and the W-3/W-4 records stay readings), no gate conflict
- 2026-12-21: implement workflow generated with cost profile low-cost. Overrides of declared tiers (3): settings from .claude/run-management.yaml: repos=main:per-run | stage-11 and final-check: the run holds a sensitive task, both take the elevated pair sonnet/high | task-002 declared standard: verifier raised to sonnet/high (risk high); executor kept at sonnet/medium; no human gate. Human gate required for: no task. Autonomy override: none.

- 2026-12-21: task-002: remove_nodes now reads once what the entries of the elements point at (a superset, kept in RefCounts, forgotten by any patch that writes entries) and walks the document for drop_references_to only when a removed reference is among them; order of removed/dropped, error sentences and CONTRACT_VERSION untouched, no shared cases file changed; 2 tests added in patch_tests.rs; cargo test (339), clippy, fmt, llvm-cov (98.97 percent lines) green; speed-up not yet measured on the bench (task-003 measures the ratio)
- 2026-12-21: task-003: ratio of apply_patches 591/82 measured 5 times on the new kernel after editor:build: 8.3, 8.4, 8.7, 8.7, 8.9 (old kernel 18); first quiet 10.3 to 10.9 (limit stays 16); limit of apply_patches set to 12 in performance-budget.test.js, comment rewritten, arithmetic test unchanged and true; test:timing and the budget file pass
- 2026-12-21: task-004: layers of an edit measured at 591 elements, unchanged layers cost about 6 ms (chain about 24 ms) so the layer cache carry-over is not added; figure and decision in run-0244-large-layer-edits.md; layer-loader.js unchanged
- 2026-12-21: Stage 11: Stage 11: judged met. Suite (the manifest suite command, tree 030863db02b5e7df44d0ee6137566575afb8c0ad) launched anew, green, exit 0, 1256s. byte-identity.sh exit 0 (24 workspaces, 380 commands, 305 identical, 74 accepted, 0 unexpected), exception files unchanged since a1d196b. bench.sh --base-tag archicode-0.28.0 run twice: the first run under machine load had the 441 row slower than the base (26627 against 11880 ms, noise: the base of that row moves from 11880 to 28983 ms between runs), the second shows views generate 441 at 7475 against 11886 ms and apply_patches 32.14 against 47.00 ms, both lower; apply_patches was lower in every run (48.55 against 70.80 ms on the first). Canonical impact section added to the run document (none). check_run.py --before-step-end exit 0.
