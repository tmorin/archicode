---
type: prg
status: active
run: 0250
wave: 037
---

# Progress Log: Run 0250

## Start points

- repo: .; ref: refs/heads/wav-037-faster-and-leaner; sha: 4eb8dce52404bc02f6aa3956af8a80fc6391b236

## Log
- 2026-12-22: Stage 4: TDD, pln (6 tasks, block-style, parses) and P4 gate confirmed (11 commands, 4 readings); Q-1..Q-5 resolved by the drafting agent, no GATE-CONFLICT; the pln check against the TDD and the repository was done in the same context, not by a separate reviewer
- 2026-12-22: design check of run 0250 ok
- 2026-12-22: Stage 5: KDML review of the TDD and the pln by a reviewer that did not draft: both hosts of the cache, eight test files naming diagramCache, first-visit against revisit timings and DEC-6 threshold fixed; P4 gate checks kept; design check green
- 2026-12-22: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-22: implement workflow stopped, state blocked: task not verified ["task-003: failed twice (reported not done: The memo is built and tree-html-memo.test.js passes (4 of 4). The second criterion, that the whole node suite still passes, is not met: 2 tests fail, and the evidence says they come from other tasks.\n\n**What changed.** `treeHtmlMemo(name, key, build)` is in `left-panel.js`. `renderElementsNavHtml` and `renderMapScopeHtml` use it. The key of each is written in a comment above the call. A shared `treeInputsKey()` holds the common part of the key. The seam `treeMemoOff` and the store `treeHtmlMemos` are in `ui-state.js`. `treeHtmlMemos` is reset in `folder-session.js`.\n- **Side effects.** `resolveNavActive` and `navTabStopGiven` still run before the key is computed. A hit restores `navTabStopGiven`. The net `modelsAreThoseOf` stays on every entry.\n- **Scene key.** The Map key identifies the drawing by object identity, through `treeSceneId()` in `diagram-page.js`, not by a serial. The existing `diagram.test.js` assigns `diagramScene` directly and a serial would have failed it. No existing assertion was changed.\n- **Map key narrower than DEC-3.** The Map key holds the pinned and hidden lists but not `opened` or `mapLinks`, because the rows do not read them.\n- **Names.** `names.json` was regenerated.\n\n**The test.** `tree-html-memo.test.js` replays 22 steps with the memo on and off and requires byte-equal HTML at every step. It also counts row builds: none on a repeated render, some after each changed input.\n- **Mutation check.** I blanked the dirty-references part of the key and rebuilt. Both the replay and the count test failed, then passed again with the key restored. This also exposed a bug in my helper: it stored the result even with `treeMemoOff` on. That is fixed.\n\n**Other checks.** `editor:check`, `format:check` and `lint` are clean. I did not run the suite command, as... [plugin 8.0.6; code: task-not-verified; signature: blocked: task not verified]
- 2026-12-22: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-22: Stage 11: Stage 11 verification: suite green (launched, not reused), tree 7e66e542631e5836f144e1486a91a95105720ee8, exit 0, 1254s, command: the pln suite (test-compile pmd:check, verify -DskipITs=false, test:unit, test:coverage, editor:check, format:check, lint); bench 441 elements 30036 -> 25195 ms, apply_patches 68.70 -> 47.23 ms; byte-identity exception files no diff; W-10 node-type cases 0 removed lines; scene cache holds up to 6 scenes; check_run --before-step-end exit 0; judged met.


## Findings

- Q-1 (hard_judgment): no saved view in the harbour fixture, so a switch between two views is the Applications Map to the Environments Map and back, plus two viewpoint tabs of one element. Resolved by this agent.
- Q-2: six scenes per host, inside the wave's 4 to 8.
- Q-3 (hard_judgment): CodeMirror on demand only when the first drawing is 100 ms or 10 percent faster without it (the smaller), the rule written before any figure.
- Q-4: a first script finds 26 candidate unused classes of 494, some in dynamic families (dg-shape-, matrix-); the wave's 12 is re-derived by a test.
- Q-5: treeQuietCache stays as it is, its key joins the tree memo's.
- No GATE-CONFLICT. Noted: the bench figure of views generate at 441 elements swings between runs (runs 0243, 0244, 0249 record both orders); this run edits nothing the bench reads.
- The review of the pln against the TDD and the repository was done by the drafting agent itself, in the same context (no second agent exists for a leaf): every source_requirements id exists in the TDD, every likely_files entry exists or is a file the task creates.

## Stage 5 review (KDML, by a reviewer that did not draft)

Applied to the TDD and the pln:

- C, S2: ASM-1 and DEC-2 said the two Maps park their own cache; there are two hosts only (`main`, `library`), so both Maps share the one entry of `main`. Rewritten, TS-1 follows.
- C, S2: the tests that name `diagramCache` were five, they are eight files (`editor-odds-and-ends.test.js`, `styles.test.js` section 13 which matches the source text `diagramCache.key === key`, and `reading-changes.test.js` were missing); the pln produces, the verification command and the likely files follow.
- MECE, S2: DEC-1 repeated the moves inside one page, which turns the first visits into revisits from the second repeat on and hides what the cache changes; each repeat is now a fresh load, each move is labelled first or revisit, and the expected effect names the revisits (b, c, e, g) as the ones that move. The move f is split in f and g.
- C, S1: DEC-5 and CON-5 said `editor:check` compares the page with the released page, and that the listeners are added "again": `editor:check` does not, and the same handler functions are registered again at no cost (fourteen calls, not ten). Reworded.
- DRY, S1: the size of the largest scene was owned by task-001 in the pln and by task-002 in the TDD; it is task-002's.
- LUCID, S1: the rule of DEC-6 ("whichever is the smaller") is written as the smaller of 100 ms and 10 percent of the median with the asset; DEC-2 says an entry of the same key is replaced, and that no `null` is read as an array.
- pln, S1: the verification of task-003 claimed the whole node suite and ran one file; its command is now `npm run test:unit`.

Noted, not applied: the gate checks confirmed for P4 stay as they are (the criteria hold no command for the readings of 1, 2 and 3, and `gate-confirm` refuses a command that is not a span of the criterion); the review was by the Stage 5 agent alone, in a fresh context.
2026-12-22: task-003 tree HTML memo (treeHtmlMemo in left-panel.js, keys written above the two builders); tree-html-memo.test.js passes; node suite fails only no-copied-helpers (diagram-scene-cache.test.js defines open) and #118 (scene cache makes compute 0), both from other tasks.
2026-12-22 task-003: closed by the launching session; the two red tests of task-002 fixed (openFleet; the Map budget says 1 compute at the first drawing, 0 when seen again); node suite 3736 pass, 0 fail.
2026-12-22: task-004 removed 14 unused classes from style.css (diagnostics, diagram-tools-sep, move-note, story-view-row/name/list, changes-switch, flex-1, gap-4, overflow-hidden, min-h-10, h-12); kept dg-shape-*, matrix-*, map-chip-pin as built by prefix; test unused-css-classes.test.js added.
2026-12-22: task-006 After section written in run-0250-editor-redraw.md; byte-identity exit 0; exception files no diff against a1d196b; presentation/CLAUDE.md scene cache rule added.
