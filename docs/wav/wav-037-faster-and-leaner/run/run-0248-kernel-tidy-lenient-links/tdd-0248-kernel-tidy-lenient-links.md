---
type: tdd
run: 0248
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: kernel tidy and lenient links

## Summary

A Map view may name relationships (`links`, `highlight`). When the workspace is a plateau or a facet, or the editor draws a comparison, an entry may name a relationship the model drawn lacks. Today both hosts filter such entries before the kernel runs: Java in `MapLinks.exists`/`existsInUnion` (called by `KernelViewpointFactory.mapLinks`/`mapHighlight` and by `ViewInPlateau`), the editor in `drawnLinkEntries` (called by `map-state.js`, `diagram-page.js`, `story-scene.js`). The kernel only refuses (`check_entries_match`). This run adds one input key, `lenient_links`, and one output key, `dropped`: with the key true the kernel drops the entries whose relationship is not declared by the elements it was given, and says which in `dropped`. The hosts pass everything they were asked and stop filtering. The same run removes three repeated blocks of the kernel: the insert into a `Groomed` (3 copies), `find_egress`/`find_ingress` (one function with the `Direction`), and the six identical `extern "C"` wrappers (one macro). No sentence and no output changes without the key.

## Scope

In: `src/main/rust/viewpoint-kernel/src/lib.rs` (and a new test module there), `src/main/java/io/morin/archicode/viewpoint/kernel/{MapLinks,KernelViewpointFactory}.java`, `src/main/java/io/morin/archicode/cli/ViewInPlateau.java` (the two filters), `src/main/editor/names.json` (the name `drawnLinkEntries` leaves the list: `node scripts/check-editor.mjs --write-names`, which `editor:check` of criterion 6 checks), `src/main/editor/model/{map-links,comparison}.js` (`buildKernelInput` sends the key beside `links` or `highlight`), `src/main/editor/presentation/{map-state,diagram-page,story-scene}.js`, `src/test/**` (the tests of what moves), the `CLAUDE.md` of the kernel, of the viewpoint package and of the editor presentation, and the manual where it lists the kernel input.
Out: the lists `pinned`, `opened`, `hidden` and the loop `computeMapThroughFacet` (see DEC-6), `linkEntryExists` and the other readers of an entry (the editor's pills, `viewLinksProblem`, the story actions, which ask a question of the model and not of the kernel), the sentences of the command line and the editor, the `version` of the contract (stays 5, the change is additive), `scripts/byte-identity*.txt`.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-9 and the phase P3 gate of the wave plan, criteria 1 to 6. Criterion 4 is this run's. Criteria 5 and 6 hold for it and are proved by running them. Criterion 1 (the net deletion under `src/test/javascript`, measured at 1,017 on `origin/main...HEAD` before this run, so with a margin of 17 lines) is not weakened by this run: see CON-5. Criteria 2 and 3 belong to W-7 and W-8.

No criterion of the phase conflicts with this design. Measured at the start: `MapLinks.java` 142 lines, `map-links.js` 110 lines; this design deletes `exists`, `existsInUnion`, `names` and the second `wellFormed` overload from the first (about 45 lines) and `drawnLinkEntries` from the second (5 lines with its comment); `map-links-cases.json` only gains lines if at all (CON-5 pushes the new cases elsewhere).

## Technical Goals

- TG-1: with `lenient_links: true` the kernel drops, from `links` and `highlight`, each entry whose relationship is not declared by an element of the input (a source or a destination the input lacks is the same case; in the technology layer the entries that no element backs are dropped as well, those that one backs stay and are refused as today), and the output says `dropped: {links: [...], highlight: [...]}` (a list left out when empty, `dropped` left out when both are empty).
- TG-2: the Java and the editor hosts give the kernel every entry the view names and do not filter its input: `MapLinks.exists`, `MapLinks.existsInUnion` and `drawnLinkEntries` are gone. What a host still asks of the model before a draw (the editor's sentence "none of the relationships ticked is in this plateau", the screen-reader sentence of a step, `viewLinksProblem`) is a question of the model through `linkEntryExists`, not a filter of what the kernel receives (DEC-4).
- TG-3: `MapLinks.java` is shorter than 142 lines and `map-links.js` shorter than 110; `map-links-cases.json` has no removed line.
- TG-4: the kernel code loses its three repeated blocks (ASM-5); its outputs do not change.
- TG-5: `scripts/byte-identity.sh` exits 0, the two exception files are untouched, and every suite of criterion 6 is green.

## Non-Goals

No change to what is drawn, to a warning or an error sentence, to the order of the warnings. No leniency for `pinned`, `opened`, `hidden` (DEC-6). No new viewpoint, no new entry point of the module.

## Assumptions

- ASM-1: today a missing relationship is dropped by the host only in a workspace of a plateau or a facet (Java: `filtered`) and, for the editor, always (it filters on the models drawn); in any other case the kernel refuses with ``links[n] names a relationship from ... which does not exist``. The hosts therefore send `lenient_links: true` exactly where they filtered, and without the key the refusal is unchanged (the shared cases of `map-links-cases.json` stay green with no edit).
- ASM-2: in a comparison the elements the host gives the kernel are the union of both plateaus (Java: `Comparison.unionElements`; the editor: the comparison model), so "declared by an element of the input" equals the present `existsInUnion` (a relationship that only the plateau compared with had can be named). Java filters `links` only when there is no comparison (`comparison == null && ...`) and `highlight` always in a plateau or a facet: the host keeps that choice by the key it sends. This is checked by task-001 (a test with a removed relationship) and by byte-identity.
- ASM-3: an asked `links` list that is all dropped draws what the hosts draw today, the whole map: the host filtered, then sent no `links` (Java sends the key only when entries remain, the editor's `buildKernelInput` sends none for an empty list), and `ViewInPlateau` or the editor's pre-draw sentence stops the case before a draw only where a plateau or a page says so (a faceted workspace with no plateau reaches the draw and draws the whole map today). So `selecting` is whether the kept `links` are non-empty, exactly as when the host filtered; "all dropped draws nothing" would change that output and is not done. The dropped entries are listed in `dropped` either way.
- ASM-4: the hosts' warnings and skips stay in the hosts: they read `dropped` and phrase it. `ViewInPlateau` is called before the view is drawn (`GenerateViewsCommand`, `GenerateStoriesCommand`), so the warning order cannot move after the draw without a change of stderr; it therefore asks the factory for `dropped` through one dry kernel call for a map view of the application layer in a plateau that has `links` or `highlight` entries, and for none other (a map without entries costs no call). The dry call is built from the same input as the draw; when it fails (a refusal is the draw's to say), it reports nothing and the draw that follows refuses with the same sentence, so an error is never said before the warnings that preceded it today.
- ASM-5: the repeated blocks are the three `or_insert_with(|| Groomed {..})` followed by the `synthetic`/`natural` inserts (`groom`, and the two sites of `map`), `find_egress` and `find_ingress` (same loop, the test and the `MetaLink` build differ), and the identical `unsafe extern "C"` wrappers `compute`, `apply_facet`, `compare`, `quiet`, `compute_many`, `apply_patches` (six, not five: `states` reads no input and stays alone). A macro keeps the doc comment and the `# Safety` section of each, so `clippy::missing_safety_doc` stays satisfied.
- ASM-6: `Output.dropped` is read by no host that is not changed here (Java reads the output by field name; an unknown field is ignored). Checked by task-003.
- ASM-7: the technology layer refuses `links` and `highlight` (`read_link_refs`). In a plateau Java dropped every entry the technology index lacked, and the entries the index had were sent and refused. With the key the kernel splits first and refuses only the kept entries, so both cases are as they were. `ViewInPlateau` asks for `dropped` of the application layer only, as it filters today (it returns for the technology layer).

## Constraints

- CON-1: the contract `version` stays 5; the change is additive (as the `highlight` and the `compute_many` were).
- CON-2: Lombok, PMD (`./mvnw test-compile pmd:check`), Prettier and ESLint conventions of the repository; no `// NOPMD`.
- CON-3: the page is built (`npm run editor:build`) before a node test reads it, and each Maven or npm command that builds goes through `flock /tmp/archicode-gate.lock`; the tasks run in one chain.
- CON-4: the Rust tests of the kernel are the place for the cases of `lenient_links` and `dropped`: Rust tests are not under `src/test/javascript`.
- CON-5: the net deletion under `src/test/javascript` is 1,017 lines now and the gate asks 1,000. This run adds no more lines than it deletes there: no test names `drawnLinkEntries` (the node tests of the Map pages cover it), so nothing is freed by its deletion; the new coverage is in Rust and Java, and a JavaScript test or a line of a cases file is changed in place or added only against lines removed in the same files. The figure is measured at the end (task-006).
- CON-6: the `.wasm` is built from the Rust by the build (`embed.sh`); a Java or node test sees the new kernel only after `./mvnw` or `npm run editor:build` has rebuilt it.

## Current State

Rust: `Input.links` and `Input.highlight` are `Vec<serde_json::Value>`; `read_link_refs` shapes them; `map` requires the ends known, then `check_entries_match` refuses an entry with no relationship; `selecting = !link_refs.is_empty()`; `mark_highlighted` marks links. `Output` has `version`, `items`, `links`, `warnings`. Java: `MapLinks` (142 lines) has `entries`, `wellFormed` (two overloads), `exists`, `existsInUnion`, `names`, `hasShape`. `KernelViewpointFactory.mapLinks`/`mapHighlight` filter with them. `ViewInPlateau.partsCanBeDrawn`/`linksCanBeDrawn` filter the entries again to warn. Editor: `drawnLinkEntries(entries, indexes)` in `map-links.js` filters, called at 4 sites; `linkEntryExists` is also the question of the pills and the problem sentences (kept).

## Proposed Design

DEC-1: the kernel. `Input` gets `lenient_links: bool` (`#[serde(default, deserialize_with = "null_as_default")]`). A function `split_entries(refs, input) -> (Vec<LinkRef>, Vec<LinkRef>)` returns the entries whose relationship an element of `input.elements` declares (the `check_entries_match` test, label compared as `normal_label` does) and the others. `Shared` caches the kept and the dropped lists, as it caches `links` and `highlight` today (`OnceCell`). `read_link_refs` takes the key: with it true it splits before the technology refusal (ASM-7). With the key false nothing changes: the refusal stays, `dropped` is never written. With it true, `map` requires the ends of the kept entries only, `check_entries_match` has nothing to refuse, `selecting` is whether the kept `links` are non-empty (ASM-3), and `mark_highlighted` reads the kept highlight. `dangling_in_lists` (it calls `map_links` and `map_highlight` without a `Shared`, to name the dangling ends for the facet loop) goes through the same split, so a dropped end is not reported dangling.

DEC-2: the output. `Output` gets `dropped: Option<Dropped>` with `Dropped { links: Vec<LinkRef>, highlight: Vec<LinkRef> }` (each list skipped when empty, the whole key skipped when none): the entries are echoed as given, the label unchanged. `LinkRef` gets `Serialize`. `compute_many` returns it per view because it builds the same `Output`. The module header comment lists the key and the output key in the same style as `highlight`.

DEC-3: Java. `KernelViewpointFactory.mapLinks` and `mapHighlight` put every entry (`MapLinks.entries`, shape checked as now) in the input, and set `lenient_links: true` where they filtered: `workspace.isFaceted() || workspace.getPlateau() != null` for `highlight`, and the same with `comparison == null` for `links` (ASM-1, ASM-2). `MapLinks` keeps `KEY`, `HIGHLIGHT`, `entries`, `wellFormed` and `hasShape`; `exists`, `existsInUnion` and `names` go, with the second `wellFormed` overload when nothing needs it. `ViewInPlateau` replaces its two filters with `KernelViewpointFactory`'s `droppedEntries(...)` (one dry `compute` of the map with its lists, per ASM-4) and keeps its sentences and its order; the factory it asks is the one the draw uses, built with the comparison `ViewInPlateau` already receives as suppliers, and the smallest wiring that does this is chosen (if it needs more code than the filters it removes, the task stops and says so).

DEC-4: the editor. Two sites build a kernel input: `map-state.js` (`mapState.links`, `mapState.highlight`) and the recipe of `diagram-page.js`; they keep the entries asked (`linkEntriesOf(...).entries`, or the ticked ones) and `buildKernelInput` (`model/comparison.js`, which already omits an empty list) sends `lenient_links: true` beside a non-empty `links` or `highlight`, so a node test that compares a whole kernel input gains that one key; `drawnLinkEntries` is deleted from `map-links.js`. Two things the page says need the model before a draw and cannot wait for a kernel answer: the "nothing drawn" scene of `diagram-page.js` (`none of the relationships ticked is in this plateau.`, which stops the call) and `stepHighlightSentence` of `story-scene.js` (a sentence for a screen reader; it draws nothing, so it is no kernel input). They ask `linkEntryExists` over the indexes drawn (an `some`, and the filter inline in the sentence), as `viewLinksProblem` does, and the choice is the smallest that leaves every sentence and every existing test unchanged. `result.dropped` is read by a site only where a sentence needs it after a draw and the test pins one.

DEC-5: the tidy of the kernel. (a) one helper `Groomed::add(&mut self, rel: &Rel, declared: OutRel, synthetic: bool)` for the three insert blocks (the `by_key.entry(..).or_insert_with(..)` stays in a second helper `groomed_entry(by_key, from, to)`); (b) one `find_links(shared, root, Direction)` replacing `find_egress` and `find_ingress` (the two callers pass the direction); (c) one macro `export!` for the six wrappers, taking the attributes (the doc comment and the `# Safety` section), the name and the function. No behaviour change: the existing Rust tests, the shared cases and byte-identity prove it.

DEC-6 (hard judgment, resolved by this agent): the lists `pinned`, `opened`, `hidden` and `computeMapThroughFacet` do not move. The wave text says the loop and the list filters "can go", but the gate says links and highlights, and the list filters are the facet's contract (`map-facet-lists.test.js`, `dangling-reference-cases.json`: the kernel names every dangling reference so that the host asks once). Making those lenient too would change an error the shared cases pin (a reference that is in no list stays an error), which is a sentence change; the cost is the loop and the list filters stay, and a later run may take them with its own cases.

DEC-7 (hard judgment, resolved by this agent): the dry call of ASM-4 over restructuring the warnings to come after the draw. The dry call costs one more kernel computation for a map in a plateau that names links, which is rare; moving the warnings after the draw changes the order of stderr, and byte-identity compares it. If byte-identity shows a difference the call is made in the order of today.

DEC-8: the tests. Rust `lenient_tests.rs` (module in `lib.rs` as the neighbours): the key off keeps the refusal; on, an entry with no relationship is dropped and listed, one with an unknown end is dropped and not an error, a removed relationship in a union input is kept, all dropped draws the whole map as an input without `links` does and lists them all, a highlight entry dropped is listed and marks nothing, the technology layer drops what no element backs and refuses what one does, `dangling_in_lists` does not name a dropped end, `compute_many` carries `dropped` per view. Java: `MapLinksTest`/`MapLinksSharedTest` and a plateau test through `GenerateViewsCommand` that checks the warnings are the same sentences in the same order; the tests of the deleted `exists`/`existsInUnion` are replaced by a test of `droppedEntries`. Node: no test names `drawnLinkEntries`; the tests that draw a Map run unchanged, and a test that compares a whole kernel input takes the one new key by an edit in place (CON-5).

### Tests (Test Strategy)

- TS-1: Rust `lenient_tests` as in DEC-8, `cargo test` and `cargo clippy --all-targets -- -D warnings`.
- TS-2: the shared cases `map-links-cases.json` pass unchanged in Java and node (no removed line).
- TS-3: `MapLinksTest`, `MapLinksSharedTest`, `GenerateStoriesTest`, the plateau and facet tests that generate maps, green.
- TS-4: the node tests that draw a Map (`map-links-*.test.js`, `map-highlight-*.test.js`, `viewpoint-kernel/map-facet-lists.test.js`, `inspection-links.test.js`) green after `npm run editor:build`.
- TS-5: `scripts/byte-identity.sh` exits 0, the two exception files show no diff against `a1d196b`.
- TS-6: `wc -l` of `MapLinks.java` and `map-links.js` are below 142 and 110; `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/map-links-cases.json | grep -c "^-[^-]"` prints 0; `git diff --shortstat origin/main...HEAD -- src/test/javascript` still shows 1,000 more deletions than insertions.
- TS-7: the suite of the Verification Plan, once, at Stage 11.

## Security

None: no input source, no secret, no network. An entry the kernel drops is data the author wrote, echoed back to the same process.

## Risks

- RISK-1: a stderr or a drawn view changes in a plateau (the order of the warnings, ASM-2, ASM-4). Guard: byte-identity over every shipped workspace and the plateau tests; DEC-7 gives the fallback.
- RISK-2: the editor shows a count or a sentence from the list it filtered (DEC-4). Guard: the existing node tests of the Map pages and the saved views run unchanged; a site that needs the old answer keeps `linkEntryExists`.
- RISK-3: net deletion under `src/test/javascript` falls under 1,000 (margin 17). Guard: CON-5 and a measure in task-004 and task-006.
- RISK-4: `clippy::missing_safety_doc` fails on the macro. Guard: the attributes (the doc and the `# Safety`) are passed through the macro; `cargo clippy --all-targets -- -D warnings` is a task check.
- RISK-5: the macro or the merged finder changes the order of the links (sorted sets hide it, the vector of `find_*` does not). Guard: the finder keeps the one loop order of each original; the Rust tests and byte-identity.
- RISK-6: the dry call of `ViewInPlateau` costs a kernel computation per map that names entries, or its wiring is larger than the filter it replaces, or a faceted workspace with no plateau (no `ViewInPlateau`) changes its output when all `links` are dropped (ASM-3). Guard: ASM-3 keeps the whole-map output, byte-identity, and the escalation trigger of task-003.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-6, hard_judgment): whether the lists `pinned`, `opened`, `hidden` and the loop go with the links. Resolved by this agent: no, for the reason in DEC-6.
- Q-2 (resolved, DEC-7, hard_judgment): the warnings of `ViewInPlateau` before or after the draw. Resolved: before, through a dry call.
- Q-3 (resolved, ASM-5): how many export wrappers. The wave says 5, the file has 6 of the same shape (`states` differs). Resolved from `lib.rs`.
- Q-4 (resolved, ASM-1, ASM-2): which hosts filter where. Resolved from `KernelViewpointFactory` and `view-recipe.js`; the key is sent where the host filtered.
