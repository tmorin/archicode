---
title: Free node types in the application layer of the editor
type: tdd
status: draft
run: 0238
wave: 036
owner: tmorin
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/run/run-0236-technology-editor-types/tdd-0236-technology-editor-types.md
  - docs/wav/wav-036-free-node-types/run/run-0237-application-typed-nodes/tdd-0237-application-typed-nodes.md
---

# Free node types in the application layer of the editor

# Summary

Run 0238 (wave 036, W-5) lets the author edit an application tree of free types in the editor, as run 0236 did for the technology layer. Run 0237 made the command line and the page read, check, draw and nest it (a `container` holds containers, `READ_SCHEMA` mirrors it). What the page still does not do for the application layer is write a `type`: its create forms have no Type row (`typeFieldShownFor` answers true for `technology` only), the create commits judge a held type for `technology` only (`createdTypeProblem`), and its left tree says `SYS`, `CON`, `COM` and orders rows by kind and name for every type. After this run, on the pages of the application layer, the author creates a node with a type under any holder, the page refuses a type the holder does not hold with the sentence of the command line, a move is judged by type as well as by kind, rename and delete are proved on a typed tree, and the left tree says the type of a row and orders the siblings of a kind by the declared types.

The work is three conditions of "technology only" removed from the page, and tests. `nodeTypeHeldProblem`, `typesHeldBy`, `declaredTypeRank`, `typeAbbreviation` and the Move check exist since run 0236 and read no layer; the Rust kernel, the Java sources, `READ_SCHEMA` and `settings.node-types` are not changed.

# Scope

In scope: the Type row of the create forms (child and top-level mode) for the application layer; the held check of the create commits for that layer; the abbreviation, the tooltip and the order of the rows of the left tree for application rows; node tests for create, rename, move and delete on the application fixture of run 0237; the two existing tests that pin "no Type row" and "application rows say their kind" (they move with their reason); the lines of the folder `CLAUDE.md` files.

Out of scope: retyping a node on its Details form (run 0236 DEF-1); a type at the top of the application layer, since the kinds `solution`, `system` and `person` stay the top (run 0237 DEC-1); the trees of the Maps (`diagram-page.js`: DEC-4, DEF-2); declaring or editing `settings.node-types` in a form; one class of node, `READ_SCHEMA.kinds` read from the table of types, the manual and `archicode guide` (W-6); any change of Java, of the kernel or of `READ_SCHEMA`.

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the clauses of the wave manifest, taken as sourced from `docs/wav/wav-036-free-node-types/wav-036-free-node-types.md` and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | W-5 focus and Phase P2 gate, criterion 4: the editor creates a node of a free type in the application layer, in a node test | addressed (DEC-1, DEC-2, FLOW-1) |
| R-2 | Criterion 4: renames a node of a free type in the application layer | addressed by a test only (DEC-3, FLOW-3, ASM-2) |
| R-3 | Criterion 4: moves a node of a free type in the application layer | addressed by tests; the code is the one of run 0236 (DEC-3, FLOW-2, ASM-3) |
| R-4 | Criterion 4: deletes a node of a free type in the application layer | addressed by a test only (DEC-3, FLOW-3, ASM-2) |
| R-5 | Criterion 4 and W-5 focus: keeps the order of the navigation of the declared types | addressed (DEC-4) |
| R-6 | Criterion 4: `npm run test:unit` and `npm run test:coverage` exit 0, `git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json` shows no number lower than before | addressed (CON-4, Observability and Verification) |
| R-7 | Criterion 4: `EditorReadSchemaTest` passes | addressed: nothing in `READ_SCHEMA` changes (CTR-3) |
| R-8 | Criterion 5: `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check` and `npm run lint` exit 0 | addressed (Observability and Verification) |
| R-9 | Wave root rule and criterion 1 of P1: the two tools say the same sentences about types | addressed: the sentence is the single builder of run 0236, not copied (CON-1, DEC-2) |
| R-10 | Wave decision: a workspace that declares no type is checked for nothing | addressed (CON-3, DEC-1, DEC-2, DEC-4) |
| R-11 | First non-goal of the wave and criterion 3 of P2: the built-in kinds read, save and show as before; `scripts/byte-identity.sh` green with the exceptions files unchanged since d1894e9 | addressed: no output of the command line moves (CON-6, Observability and Verification) |
| R-12 | W-4 hand-off (run 0237 DEC-7, IF-2): "W-5 turns the Type field on for the application layer and orders the rows by the declared types" | addressed (DEC-1, DEC-4) |

# Technical Goals

- TG-1: the page writes a `type` on an application node it creates and refuses a type the holder does not hold, with the sentence of `NodeTypes.java` (R-1, R-9).
- TG-2: a move of a typed application node keeps its `type` by every route and is refused, with the same sentence, when the new parent does not hold the type (R-3).
- TG-3: rename and delete of a typed application node are proved by tests, with the `applications` of the technology layer and the relationships that name it rewritten or listed as today (R-2, R-4).
- TG-4: the left tree of the application layer shows the type of a typed row and orders the siblings of a kind by the declared types; a workspace that declares no type, and an application row with no `type`, keep today's rows and order (R-5, R-10, R-11).
- TG-5: the coverage floor does not fall (R-6).

# Non-Goals

- No new key in a manifest, in `settings` or in `READ_SCHEMA`; no change of Java, of the kernel or of `CONTRACT_VERSION`.
- No change in what is saved for a workspace that declares no type, or when the Type is left blank: a node is written as today.
- No form to declare, rename or remove a type, and no retype on the Details form.
- No change of the trees of the Maps and of the Map pages, which keep `kindAbbreviation` and the order by kind (DEC-4).

# Assumptions

- ASM-1: `typeFieldShownFor` (`presentation/element-form.js:771`), `createdTypeProblem` (`application/commit-pipeline.js:202`) and, in `presentation/left-panel.js`, the typed-look condition of `renderTreeNodeHtml` (line 151) and the flag of the `sortedForNav` calls (lines 174, 233, 259 and 261; 262 already passes true for the technology tree, so six sites, five edited) are the only places where the type is gated by layer. Validate: `grep -n "'technology'" src/main/editor/presentation/element-form.js src/main/editor/presentation/left-panel.js src/main/editor/application/commit-pipeline.js src/main/editor/application/move.js` read before the first edit (the lines were read for this document; the others, `commit-pipeline.js:371,516,526` and `move.js:39,281,283,310`, are about `uses`, `applications` and the schema field, not the type).
- ASM-2: rename and delete of a typed application node need no change: `readElementDraft` leaves `type` alone; the rename rewrites references and the `applications` of technology manifests by text; `computeDeletedReferenceSet` and `scanDanglingRelationshipsFor` (`commit-pipeline.js:325-380`, with an `application` branch at 356) read references and never the kind or the type. Validate: node tests on the fixture rename `shop.catalog.search` (descendants `index` and `robot`, the relationship that names `shop.catalog.search.index`, the `applications` of `prod.cluster.search-vm`, the relationship of `customer`) and delete it. If one fails, the plan adds the fix in `application/` and says so.
- ASM-3: the Move dialog needs no change: `moveParentVerdict` (`application/move.js:97-135`) calls `nodeTypeHeldProblem` with no layer condition, and `moveKindFits` reads `READ_SCHEMA`, which holds `container` under `container` since run 0237. Validate: the first move test moves `shop.catalog.pricing` (type `service`) under `shop.catalog.search` (type `service`, holds `module` and `actor`) and reads the refusal.
- ASM-4: in a workspace with no plateau layers `syncLayers()` tells no warning after an edit, so a type that is not declared is told by the form's hint only (run 0236 Q-2, `model/layer-loader.js`). Validate: a test creates a node of an undeclared type and reads what the page says.
- ASM-5: the existing tests pass with no change when no type is declared, and, for a workspace that declares types, all but the two named in IMP-4, because every new branch begins with "this record has a `type`" or "the workspace declares at least one type". Validate: the plan runs `npm run test:unit` first, unchanged, after the three edits, and reads the red tests.
- ASM-6: a row of the application layer whose `type` is a built-in word that no declaration names (for example `type: container` on a container) draws the label of the built-in (`Container`, `CON`), the same as its kind letters (`nodeTypeLookOf`: a built-in kind that the workspace does not declare gives the strings of the kinds). Validate: a test pins it; a `grep` of the YAML under `src/doc`, `src/main`, `src/site` and `docs/architecture` found no element with a `type`, so only the test fixtures carry one (the plan re-runs it, and reads `src/test/resources` for the rest).

# Constraints

- CON-1: the root rule: the sentence of a type that a holder does not hold is the one of `NodeTypes.java`, read by `NodeTypeCasesTest` and `node-types.test.js` from `src/test/javascript/viewpoint-kernel/node-type-cases.json`; this run writes no second copy of it (DEC-2).
- CON-2: the page is opened from `file://` (the parts are classic scripts); a name that crosses to Java is in `src/main/editor/java-names.json`, a new top-level name in `src/main/editor/names.json`; `layers.json` and the ratchet are unchanged (no new function is planned, so `names.json` is expected not to change).
- CON-3: a workspace that declares no type is checked for nothing: every branch is silent there, and the Type row shows no list and no hint (as run 0236 CON-3).
- CON-4: `scripts/editor-coverage-floor.json` must not fall; every function touched is covered by the new tests.
- CON-5: no part of the page over 1,600 lines (`element-form.js` 912, `left-panel.js` 643, `commit-pipeline.js` under that); this run adds a few lines.
- CON-6: the built-in kinds read, save and show as before (wave first non-goal): `scripts/byte-identity.sh` is green with `scripts/byte-identity-exceptions.txt` and `scripts/byte-identity-stdout-changes.txt` unchanged since d1894e9. The page is built, so the sources are edited and `npm run editor:build` is run before any command that does not go through the `pre` scripts. Prettier and ESLint rules apply (`npm run format:check`, `npm run lint`).
- CON-7: the fixtures of `src/test/resources/application-typed/` are read, never changed; a case that needs another shape is built in the test from the fixture's files in memory.

# Current State

- Run 0236 (committed) made the technology half: `renderCreateTypeRowHtml` and `typeFieldShownFor(category)` (`element-form.js:771-840`), `createdTypeProblem` called by `commitCreateChildElement` and `commitCreateTopLevelElement`, `commitCreateTopLevelElementNow` and the child writer, which write `type` for any category (`commit-pipeline.js:171-310`), the two submit handlers (`composition/events.js:1172-1225`, which read `create-type-input` by id and pass `type`), `nodeTypeHeldProblem` in `moveParentVerdict`, and, in `left-panel.js`, `sortedForNav(records, byDeclaredType)` with `declaredTypeRank` and the typed look of a row. Each of the gates named in ASM-1 says `technology`.
- The tree of the application layer: `renderTreeNodeHtml` (`left-panel.js:151-158`) takes the typed look only for `record.layer === 'technology'`; the callers at lines 174, 233, 259 pass `record.layer === 'technology'` or `category === 'technology'`, and line 261 (the application tree's keyboard order) passes nothing. The Maps' trees (`diagram-page.js:731, 733, 747, 951`) call `sortedForNav` with nothing and `kindAbbreviation` at 856.
- `READ_SCHEMA.kinds.ContainerElement` is `{ component, container }` (`core/read-schema.js:145`, run 0237 DEC-7), so the create forms and the Move dialog already offer a `container` under a `container`.
- Two tests pin the old state: `technology-editor-types-create.test.js:167` (`doesNotMatch(form(null, 'child', 'application'), /create-type-input/)`) and `technology-editor-types-tree.test.js:65` ("the application rows of a typed workspace say their kind").
- The application fixture of run 0237, `src/test/resources/application-typed/typed` (`typed.archicode.yaml`, `manifests/`, and `manifests-deep/` read through `typed-deep.archicode.yaml`): declared types `domain` (holds `service`), `service` (holds `module`, `actor`), `module`, `partition`, `actor` (shape `person`); the solution `shop` (type `partition`) holds the systems `catalog` and `billing` (type `domain`), which hold containers of type `service` (`search`, `pricing`; `invoicing`) holding components of type `module` or `actor` (`index`, `robot`, `rules`, `ledger`), a person `customer` of type `actor`; `prod.yaml` hosts `shop.catalog.search` and `shop.billing.invoicing` through `applications`. Its twin with no type is `src/test/resources/application-typed/twin`. The tests read it through `startPage({ only: files })` (`library-page.js`); the files of a folder are read by a short function that several test files carry under the name `filesOf`, in different shapes.

# Proposed Design

The three gates of "technology only" are lifted, and the callers that already exist do the rest. A child is accepted when the kind rule (`READ_SCHEMA`) and the type rule (`holds`) both agree, in the application layer as in the technology layer.

```plantuml
@startuml
component "model/node-types.js\nnodeTypeHeldProblem, typesHeldBy,\ndeclaredTypeRank, typeAbbreviation\n(unchanged)" as Rule
component "application/commit-pipeline.js\ncreatedTypeProblem (layer gate removed)" as Create
component "application/move.js\nmoveParentVerdict (unchanged)" as Move
component "presentation/element-form.js\ntypeFieldShownFor (application added)" as Form
component "presentation/left-panel.js\nrow look and sortedForNav\n(application added)" as Tree
component "presentation/diagram-page.js\nMaps' trees (unchanged)" as Maps

Create --> Rule
Move --> Rule
Form --> Rule
Tree --> Rule
@enduml
```

The reviewer should check that the only edited parts are the three boxes marked so, that no arrow is new (all point down in `layers.json`), and that the Maps' trees do not call the new branch.

- DEC-1 — The Type row on the create forms of the application layer
  - Decision: `typeFieldShownFor(category)` answers true for `technology` and `application` (a `category` that is one of the two layers the page edits). `renderCreateTypeRowHtml` is not changed: the datalist is the types the holder's type holds (`typesHeldBy`) when it declares `holds`, else every declared type; blank writes no `type` key; the row is drawn on every application create form, a workspace that declares no type included, as an empty input with no list and no hint (as on the technology form, CON-3; the created block is unchanged when it is left blank); an undeclared word is accepted with the existing hint "not declared in `settings.node-types`" when the workspace declares at least one type. In top-level mode the row is shown too (the "Attach under" of a `system` under a `solution`), and its check applies when "Attach under" names a parent.
  - Rationale: R-12 and run 0236 DEC-2 and RISK-6 wrote the functions for both layers so that this is one line. A free word is valid on the command line, so the field stays a free text.
  - Alternatives considered: a select of the declared types (closes the free word, run 0236 DEC-2); filtering the datalist by the chosen Kind (the form has no live rebuild on a change of Kind, and the kind rule already refuses the wrong kind); no field (the focus of the wave is the form).
  - Tradeoffs: the list is by holder, not by kind: under `shop.catalog` (domain, holds `service`) the list says `service`, and a `component` of type `service` is refused by the kind rule, not by the list. Acceptable: the author sees the sentence.
  - Linked PRD IDs: R-1, R-10, R-12.

- DEC-2 — The create commits judge the type in both layers
  - Decision: `createdTypeProblem(category, holderReference, id, type, kind)` loses its `category !== 'technology'` condition (it keeps "no holder returns null"); its name and its doc comment say "node" instead of "node of the technology layer". `commitCreateChildElement` and `commitCreateTopLevelElement` already call it for every category and already write `type` after `kind` and `id` (child) or in `content` (header-routed manifest). Their refusal shapes are unchanged: `{ ok: false, field: 'type', error }` for a child, a thrown `Error` for a top-level creation with a parent.
  - Rationale: R-9: one builder, the same sentence as on load; the effective type of a blank Type is the kind (`type || kind`), so a `container` with no type under a `domain` that holds `service` is refused as `container`, exactly as the command line reads it on load.
  - Alternatives considered: checking in the form only (the commit would stay open to a caller that skips the form, run 0010's discipline forbids it).
  - Tradeoffs: an author who wants a plain `container` under a typed holder that lists `holds` must write a type the holder holds: the same rule as the command line.
  - Linked PRD IDs: R-1, R-9, R-10.

- DEC-3 — Move, rename and delete need no code; tests pin them
  - Decision: `moveParentVerdict`, `readElementDraft`, `commitDeleteElement`, `computeDeletedReferenceSet` and the dangling scans are not changed (ASM-2, ASM-3). The node tests pin, on the typed fixture and its twin: a move offered and done by each route that the fixture reaches (inline in the same file, paste between files, `header` for a manifest of its own, such as the container `engine` of `manifests-deep`), the block keeping `type` and the `applications` naming it rewritten; a refusal with the command line sentence and no button; the top level refused by kind as today; a rename that keeps `type` and rewrites the descendants, the relationships and the `applications`; a delete that lists the subtree and the dangling relationships and leaves nothing dangling.
  - Rationale: R-2 to R-4 are criterion 4's node tests; the code is layer-independent, read in the sources for this document. A change is made only if a test shows a gap (the plan says so).
  - Alternatives considered: adding application-specific branches "for safety" (dead code under the coverage floor).
  - Tradeoffs: if ASM-2 or ASM-3 fails, the run grows by a fix in `application/`; the plan's first test task finds it before any edit of the forms.
  - Linked PRD IDs: R-2, R-3, R-4.

- DEC-4 — The left tree of the application layer says the type and orders by it; the Maps keep their order
  - Decision: in `left-panel.js`, `renderTreeNodeHtml` builds the typed look for any row that has a `type` string (the `record.layer === 'technology'` condition goes), writing `typeAbbreviation(look)` and the tooltip "`<label>` (`<kind>`)"; every call of `sortedForNav` of the left panel passes true (lines 174, 233, 259, 262 and the application tree at 261), so that the siblings of a kind are ranked by `declaredTypeRank` (the position among the keys of `settings.nodeTypes`, the count for a type not declared, equal for every row of a workspace that declares nothing), then by name as today. A row with no `type` keeps `kindAbbreviation(record.kind)` and its tooltip. The Maps' trees (`renderMapScopeNodeHtml`, `diagram-page.js`) keep `kindAbbreviation` and the order by kind.
  - Rationale: R-5, R-12: the same rule as run 0236 for the other layer, so the application tree says `BUS`, `SER`, `MOD` for `domain`, `service`, `module` on the fixture, and the declared order (`domain`, `service`, `module`, `partition`, `actor`) orders the siblings of a kind. Kinds still come first (`NAV_KIND_ORDER`), so a type never moves a `container` before a `system`.
  - Alternatives considered: sorting by type before kind (breaks the order of the widest first that every tree has); changing the Maps' trees too (their abbreviations are pinned by Map tests, the wave names the navigation: DEF-2); a `rank` key in the declaration (a new key, out).
  - Tradeoffs: the kind is no longer a row's letters for a typed row; it stays in the tooltip, as in the technology tree. An untyped built-in beside typed siblings sorts last in its kind (rank = count). A workspace in which an author wrote `type` on application elements for a reason of their own (`type: service` with nothing declared) sees the type's first three letters in the tree: the same as the technology layer, and the warning on load already says the word is not declared.
  - Linked PRD IDs: R-5, R-10, R-11, R-12.

# Repository Impact

- IMP-1 — The create form and the held check
  - Path(s): `src/main/editor/presentation/element-form.js` (`typeFieldShownFor` and its doc comment), `src/main/editor/application/commit-pipeline.js` (`createdTypeProblem`, its comment)
  - Change type: modify
  - Why impacted: DEC-1, DEC-2.
  - Linked PRD IDs: R-1, R-9, R-10, R-12
  - Risks / notes: `composition/events.js` and `renderCreateTypeRowHtml` are not edited; the plateau route (`inheritedParent`, `header.parent`) already carries `type`.

- IMP-2 — The left tree
  - Path(s): `src/main/editor/presentation/left-panel.js` (`renderTreeNodeHtml` typed look condition; the typed-look condition at line 151 and the `sortedForNav` calls at lines 174, 233, 259 and 261; the call at 262 already passes true)
  - Change type: modify
  - Why impacted: DEC-4.
  - Linked PRD IDs: R-5, R-10, R-11, R-12
  - Risks / notes: the tests that read `tree-node-kind` for application rows of a workspace with no type must pass unchanged (ASM-5); the keyboard order at line 261 must follow the drawn order, which is why it passes the flag too.

- IMP-3 — The tests, new
  - Path(s): `src/test/javascript/viewpoint-kernel/application-editor-types.test.js` (create, move, rename, delete on the fixture, the refusals, the unchanged output for the twin), `src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js` (the rows and the order), `src/test/javascript/viewpoint-kernel/typed-fixture-files.js` (a helper that reads the files of a folder of a fixture, for the two new files; the existing tests keep their own copies)
  - Change type: additive
  - Why impacted: R-1 to R-5 are proved by node tests (criterion 4).
  - Linked PRD IDs: R-1 to R-5, R-10
  - Risks / notes: the helper is not a `*.test.js` file, so the runner does not take it as a test; `eslint` and `format:check` cover it.

- IMP-4 — The two tests that pin the old state
  - Path(s): `src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js` (line 167: the application form now has the Type row), `src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js` (line 65: a typed application row says the letters of its type and the label and the kind in its tooltip; an untyped one says its kind)
  - Change type: modify
  - Why impacted: DEC-1, DEC-4 are the reverse of what these two assert; each moves with its reason, none is deleted.
  - Linked PRD IDs: R-1, R-5
  - Risks / notes: other existing tests may read an application row of a typed workspace; the plan reads the red tests before it edits any.

- IMP-5 — The notes of the folders
  - Path(s): `src/main/editor/CLAUDE.md` (the line on `model/node-types.js`, which says "In the left tree of the technology layer"), `src/main/editor/presentation/CLAUDE.md` (the section "The type of a technology node": its title, the lines that say "The application layer has no Type row" and "the left tree of the technology layer"), `src/main/editor/application/CLAUDE.md` (its line "A new technology node with a type is refused" becomes "A new node")
  - Change type: modify
  - Why impacted: the notes state what is true now, with no wave, run or date.
  - Linked PRD IDs: R-12
  - Risks / notes: a `grep` of the three files for "technology" near "type" finds the sentences; the section title becomes "The type of a node".

# Canonical Impact

None. `docs/CLAUDE.md` does not exist in this repository and declares no canonical register (`arc` or `dom`). The model of ArchiCode under `docs/architecture` names the editor by its layers and parts; this run changes inside existing parts (`element-form.js`, `commit-pipeline.js`, `left-panel.js`) and adds no part, no element, no relationship and no `tags.path`, so nothing in it goes stale (`ArchitectureDriftTest` and `ArchitectureImpactTest` run in the plan's verification).

# Data Model and Contracts

- CTR-1 — The block of a created application node
  - Current contract: a child written by the page in the application layer is `{ kind, id, name?, description? }`; a manifest of a top-level creation has `header.kind`, `header.parent?` and content `{ id, name?, description? }`.
  - Proposed contract: the same with `type` (a non-empty trimmed string) when the Type field is not blank, written after `kind` and `id` in a child and after `id` in content; blank writes no key. The contract of run 0236 CTR-1, for the second layer.
  - Affected files: none beyond those of the writers already written (`commit-pipeline.js`); the manifests the editor writes.
  - Migration or compatibility notes: additive; the key is read by `Element.type` (run 0234), so a saved block loads in the command line unchanged. A test saves and loads the result in the page again.
  - Linked PRD IDs: R-1

- CTR-2 — The type sentence for the forms
  - Current contract: `nodeTypeHeldProblem` (run 0236) returns the sentence of `NodeTypes.java` for a form, with no place `(in ...)`.
  - Proposed contract: unchanged; this run calls it for the application layer. No case is added to `node-type-cases.json`, and Java is unchanged.
  - Affected files: none.
  - Migration or compatibility notes: a test compares the refusal of the page for an application node with the sentence of the cases file for the same input.
  - Linked PRD IDs: R-9

- CTR-3 — The read schema and the names lists
  - Current contract: `READ_SCHEMA` says `Element.type: 'text'`, `Settings.node-types: '{NodeType}'`, `ContainerElement` holds `component` and `container`; `names.json` lists the top-level names.
  - Proposed contract: no change. No new top-level function is planned (`npm run editor:check` confirms).
  - Affected files: `src/main/editor/core/read-schema.js` (none), `src/main/editor/names.json` (none expected).
  - Migration or compatibility notes: `EditorReadSchemaTest` passes untouched (R-7).
  - Linked PRD IDs: R-7

# Interfaces and Behavior

- IF-1 — Create form, application layer: a row Type after Kind, a text input with the declared types as suggestions (the holder's `holds` when it has some), blank allowed. A type the holder does not hold: the submit is refused with the command line's sentence in the form's error line, nothing is written, the typed fields stay. A type not declared, in a workspace that declares some: a hint beside the field, the node is created. A workspace that declares nothing: the row has no list and no hint.
- IF-2 — Move dialog: unchanged in code; on an application tree, a parent whose type does not hold the moved node's type is listed among the refusals with the sentence of the command line and offers no button.
- IF-3 — Left tree: an application row with a `type` shows the first three letters of its type's label and says the label and the kind in its tooltip; the siblings of a kind follow the declared order, then the name. The rows with no type, a workspace that declares nothing and the twin fixture keep today's rows and order. The pages of the Maps keep theirs.
- IF-4 — Rename and delete: unchanged forms; the confirm dialog of a delete lists the descendants of a typed application node and the `applications` and relationships that name them, as for a built-in node.

# Flows and Processing Logic

- FLOW-1 — Create a node of a free type in the application layer
  - Trigger: the author opens "Add child" on `shop.catalog.search` (type `service`, holds `module` and `actor`), fills Kind `component`, Id `ranker`, Type `module`, and submits.
  - Steps: `submit-create-child` reads the fields (`events.js`) → `commitCreateChildElement` checks the kind against `childKindOptionsFor` → the id → `createdTypeProblem('application', 'shop.catalog.search', 'ranker', 'module', 'component')` → `nodeTypeHeldProblem` → null → `commitElementEdit` pushes `{ kind: 'component', id: 'ranker', type: 'module' }` into the block of the parent's manifest (or the top-level route with `header.parent` for a parent another plateau declares) → `rebuildIndexAndRender` → the new row is selected in edit mode.
  - Branches / failure paths: Type `partition` under `service`: `{ ok: false, field: 'type', error }` with the sentence, nothing written (`dirtyReferences`, `manifestFiles` unchanged); blank Type under `service`: the effective type is `component`, not held, the same refusal; a `container` of type `service` under `shop.catalog.search` (a container under a container): the kind rule accepts it (run 0237), the type rule refuses `service` (not in `module`, `actor`); Type `anything` under `shop` (type `partition`, no `holds`): created, hint shown; a workspace that declares no type: no check, no hint, the block is as today.
  - Final output / rendered result: the manifest of the parent carries the new block; the tree shows the row with its type's letters; saving writes the YAML and `archicode query graph` lists the node with its type.
  - Linked PRD IDs: R-1, R-9, R-10

- FLOW-2 — Move a typed application node
  - Trigger: the author opens Move on `shop.catalog.pricing` (type `service`) and chooses a parent.
  - Steps: `moveParentVerdict` → `moveKindFits` → `nodeTypeHeldProblem` for `service` under the candidate → the existing plan and route (the block moves whole with its `type`; its references, and the `applications` and relationships that name it, are rewritten as today) → the tree shows it under its new parent.
  - Branches / failure paths: `shop.billing` (type `domain`, holds `service`) is offered; `shop.catalog.search` (type `service`) is listed with the sentence and no button; the top level is refused by kind as today; inside itself, same parent, a taken id keep their sentences.
  - Final output / rendered result: the moved block still has `type: service`, in whichever manifest it lands.
  - Linked PRD IDs: R-3, R-9

- FLOW-3 — Rename and delete a typed application node
  - Trigger: the author renames `shop.catalog.search` to `shop.catalog.lookup` (Details form, Save all changes), or deletes it and confirms.
  - Steps: the existing rename rewrites the id, the references of its descendants, the relationships that name it and the `applications` of the technology layer; the existing delete computes the deleted set by reference and lists the dangling relationships and `applications`.
  - Branches / failure paths: unchanged.
  - Final output / rendered result: after a rename, `type: service` is still on the block and its descendants read `shop.catalog.lookup.index`; after a delete, the subtree is gone, and what named it is listed as the dialog lists it today.
  - Linked PRD IDs: R-2, R-4

# Reliability, Performance, and Scalability

- The new check is one `Map` lookup per create; `sortedForNav` ranks per comparison through `declaredTypeRank`, which builds the list of declared names per call: the application tree is the larger tree of a workspace (about 270 shipped application files), so the plan measures a draw of the Brightcart application tree before and after with a throwaway script outside the repository (`npm run test:timing` times the kernel's `quiet` and `apply_patches`, not a tree draw) and, if the draw is more than 10 percent slower, builds the rank map once per `sortedForNav` call. No design change is needed unless the number says so.
- A refusal writes nothing: tested on `AppState.manifestFiles` and `dirtyReferences` before and after.

# Security and Privacy

None materially: the Type is text read as text, escaped with `escapeHtml` where it is drawn and written through the YAML serializer. A test writes a type with a quote and a colon in the application layer and reads it back.

# Observability and Verification

- Node tests (`npm run test:unit`): `application-editor-types.test.js` creates (child, top-level attached under a parent, the plateau route if the fixture reaches it), renames, moves by each reachable route and deletes on the typed fixture, and once on the twin; asserts every refused sentence equals the one of `node-type-cases.json` for the same input; asserts the twin and a blank Type give the written block of today; asserts the saved YAML parses to the same tree in the page again. `application-editor-types-tree.test.js` asserts the letters, the tooltips and the order of the rows on both folders, and the unchanged order of the Maps' trees. The two tests of IMP-4 move.
- Commands: `npm run editor:build` before any command that does not go through a `pre` script; `npm run test:unit`, `npm run test:coverage` (`git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json` shows no lower number), `npm run editor:check`, `npm run format:check`, `npm run lint`, `./mvnw test-compile pmd:check` and `./mvnw verify -DskipITs=false` (`EditorReadSchemaTest`, `NodeTypeCasesTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`), and `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing. The JDK is 25 (`JAVA_HOME` of sdkman, the shell's Java is 21).
- The e2e suite (`npm run test:e2e`) is not run; it drives the jar, and the plan confirms by `grep` that no spec reads a tree row of a typed application node and that `src/test/e2e/edit-and-save.spec.js` creates a child by `#create-id-input` and `#create-name-input` only, which an added Type row does not affect.
- The files the repository ships are loaded by both tools in a test: this run ships none (the fixtures are run 0237's, read by `ApplicationTypedNodesTest` and `application-typed-nodes.test.js`).

# Deployment and Rollout

Code-only change to the editor sources, built into the page. Nothing to stage. A workspace that declares no type behaves as before (CON-3), so a released page's saves and a new page's saves of the same actions are the same. Rollback is a revert of the commit. No tag and no release (wave non-goal).

# Risks and Tradeoffs

- RISK-1: an existing test reads `SYS`, `CON` or a kind tooltip on an application row of a workspace that has a `type` (fixtures of runs 0234, 0235, 0237, the likec4 corpus). Mitigation: every branch begins with "the record has a `type`" (DEC-4); the plan runs the suite before editing tests and moves each red test with its reason (IMP-4), never deleting one.
- RISK-2: the keyboard order of the left tree (line 261) and the drawn order differ, so arrow keys skip rows. Mitigation: both calls pass the same flag; a test walks the order of a typed application tree.
- RISK-3: `declaredTypeRank` on a large application tree slows a draw. Mitigation: see Reliability; the cost is one `indexOf` over the declared names per comparison.
- RISK-4: rename or delete of a typed application node shows a gap (ASM-2). Mitigation: tests first; a fix goes in `application/` and the plan names it.
- RISK-5: an author who typed `type` on application nodes with no declaration sees a three-letter abbreviation that is a guess at a label. Mitigation: it is the technology layer's behaviour, the warning of the load says the word is not declared, and the tooltip carries the kind.
- RISK-6: a late change of the Type row for W-6 (one class of node, the rules read once). Not a risk of this run, a note: W-6 replaces the two-layer test of `typeFieldShownFor` by the table of types.

# Open Questions

None open. Resolved while reading the sources:

- Q-1 (resolved): should the Map pages' trees order by declared type too? No: the wave names the navigation, the Maps' abbreviations are pinned by Map tests, and run 0236 DEC-5 left them for the same reason; DEF-2.
- Q-2 (resolved): should the Type row filter its list by the chosen Kind? No (DEC-1): the kind rule already refuses a kind the holder does not hold, and the form has no live rebuild on a Kind change.
- Q-3 (resolved): is a top-level application creation offered a Type? Yes, with the check when "Attach under" names a parent (DEC-1): a `system` attached under a `solution` is a typed node whose holder may declare `holds`.

# Deferred Work

- DEF-1: a Type field on the Details form (retype), with the check of the node's own `holds` over its children (carried from run 0236 DEF-1).
- DEF-2: the trees and the rows of the Map pages by type (`diagram-page.js`).
- DEF-3: the "not declared" warning in the Changes panel after an edit (carried from run 0236 DEF-2), if ASM-4 shows it is not told.
- DEF-4: a form to declare, rename or remove a type of `settings.node-types` (carried from run 0236 DEF-4).
- DEF-5: the kind rule read from the table of types, and the end of `READ_SCHEMA.kinds` (W-6).

# File Placement and Frontmatter

This file is `docs/wav/wav-036-free-node-types/run/run-0238-application-editor-types/tdd-0238-application-editor-types.md`, with `type: tdd`, `run: 0238`, `wave: 036`, `status: draft`.
