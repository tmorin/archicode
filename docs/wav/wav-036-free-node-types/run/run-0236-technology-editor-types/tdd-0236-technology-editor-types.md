---
title: Free node types on the page Environments
type: tdd
status: draft
run: 0236
wave: 036
owner: tmorin
date: 2026-11-26
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md
  - docs/wav/wav-036-free-node-types/run/run-0235-technology-typed-nodes/tdd-0235-technology-typed-nodes.md
---

# Free node types on the page Environments

# Summary

Run 0236 (wave 036, W-3) lets the author edit a technology tree of free types in the editor. Runs 0234 and 0235 made the command line and the page read, check, draw and list a node written `kind: node` with `type: cluster`. What the page cannot do yet is write one: its forms offer a kind and no type, its Move dialog and its create forms judge a parent by kind only, and its trees show `NOD` and order rows by kind for every free type. After this run, on the page Environments, the author creates a node with a type under any node or environment, renames it, moves it and deletes it, the page refuses a type that the new holder does not hold with the sentence the command line says on load, and the trees say the type of a row and order the rows by the declared types.

The Jackson discriminant `kind`, the table `READ_SCHEMA`, the Rust kernel and the Java sources are not changed. `type` is a key of every element in `READ_SCHEMA` already (`Element.fields.type`) and `settings.node-types` is read by `model/settings.js`, so `EditorReadSchemaTest` has nothing new to compare. The work is in `src/main/editor/` and in new node tests.

# Scope

In scope, technology layer only: the Type field of the create forms (child and top-level mode) and the `holds` check behind it; the same check in the Move dialog; the abbreviation and the title of a tree row by type; the order of the navigation by the declared types; node tests for create, rename, move and delete on the technology fixture of run 0235; the lines of `src/main/editor/CLAUDE.md`.

Out of scope: the application layer (W-4, W-5: the same functions are written so that W-5 turns the Type field on for it by one line, DEC-2); retyping a node on its Details form (DEC-3, DEF-1); a type at the top of the technology layer and `uses` on a node (run 0235 DEC-1, DEC-2); the plateau matrix and the gap reports by type (DEF-3 of run 0235); declaring or editing `settings.node-types` in a form (the block is read and kept as it is, the author edits it in the YAML view); any change of Java, of the kernel or of `READ_SCHEMA`; removing the kind table from the page (W-6).

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the clauses of the wave manifest, taken as sourced from `docs/wav/wav-036-free-node-types/wav-036-free-node-types.md` and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | Phase P1 gate, criterion 7: the editor opens the technology fixture of the wave and shows its environments, nodes and free types on the page Environments | addressed: opening and showing the brackets was done in run 0235 (DEC-8 there); this run adds the trees (DEC-5) and pins the whole by a test |
| R-2 | Criterion 7: the editor creates a node of a free type, in a node test | addressed (DEC-1, DEC-2, FLOW-1) |
| R-3 | Criterion 7: renames a node of a free type, in a node test | addressed by a test only (FLOW-3, ASM-2) |
| R-4 | Criterion 7: moves a node of a free type, in a node test | addressed (DEC-4, FLOW-2) |
| R-5 | Criterion 7: deletes a node of a free type, in a node test | addressed by a test only (FLOW-3, ASM-3) |
| R-6 | Criterion 7: `EditorReadSchemaTest` passes | addressed: nothing in `READ_SCHEMA` changes (CTR-3) |
| R-7 | W-3 focus: the nesting rules read from the declared types | addressed for the `holds` rule (DEC-1); the rule of kinds stays read from `READ_SCHEMA` until W-6 (DEC-1, Q-3) |
| R-8 | Criterion 1 and the root rule: the two tools say the same sentences about types | addressed (DEC-1: one sentence builder shared by the load report and the forms) |
| R-9 | Criterion 6 and the first non-goal: `scripts/byte-identity.sh` green with the exceptions files unchanged; `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint` exit 0 | addressed (Observability and Verification) |
| R-10 | Wave risk "The editor mirror": a rule that moves in Java and not in the mirror fails only in the test | addressed: no rule moves in Java; the one rule the page gains is the single-element form of an existing sentence, tested against the existing cases file (DEC-1) |
| R-11 | Wave decision: a workspace that declares no type is checked for nothing | addressed (CON-3, DEC-1, DEC-5) |

# Technical Goals

- TG-1: the page writes a `type` on a technology node it creates, and refuses a type the holder does not hold, with the sentence of `NodeTypes.java` (R-2, R-7, R-8).
- TG-2: a move keeps the `type` of the block it moves, by every route, and is refused when the new parent does not hold the type (R-4).
- TG-3: the trees show the type of a row and sort by declared type, and a workspace that declares no type keeps the rows and the order it has today (R-1, R-11).
- TG-4: rename and delete of a node of a free type are proved by tests on the fixture of run 0235 (R-3, R-5).

# Non-Goals

- No new key in a manifest, in `settings`, or in `READ_SCHEMA`.
- No change in what is saved for a workspace that declares no type: a node created without a Type is written as it is today (`kind`, `id`, `name`, `description`).
- No form to declare, rename or remove a type of the settings.
- No change of the order or the abbreviations of the application tree, or of the Map's trees (the Map of the technology layer uses `kindAbbreviation` too, DEC-5 says what is shared).

# Assumptions

- ASM-1: the page already carries `type` on the record of every element (`indexElementRecursive`, `record.type`, run 0235) and reads `settings.nodeTypes` (`declaredNodeTypesOf`). Validate: the first test of the plan opens the fixture `src/test/resources/technology-typed/typed` and reads `record.type` of `prod.dc.k8s`.
- ASM-2: a rename keeps `type`: `readElementDraft.apply` changes `id`, `name` and `description` on the content node and leaves other keys (its comment says "untouched (type included)"), and the rename rewrites references by text, not by kind. Validate: a node test renames `prod.dc.k8s`, then reads the content node and the references of its descendants and the `applications` that name them (FLOW-3). If it fails, the plan adds the fix in `application/` and says so.
- ASM-3: a delete of a node of a free type behaves as a delete of a node: `computeDeletedReferenceSet` and the dangling scans work on references and never read the kind (`removed-node-applications.test.js` pins the same for `kind: node`). Validate: a node test on the fixture.
- ASM-4: in a workspace with no plateau layers, `syncLayers()` does nothing, so the warnings of `state.warnings` (a type that is not declared) are told at load and not after an edit. Validate: a test creates a node of a type that is not declared and reads what the page says (Q-2). If the warning is not told, the form says it itself (DEC-2) and the sentence in the Changes panel is DEF-2.
- ASM-5: the dialog and the form tests of the existing suite (`move-editor.test.js`, `move-elsewhere.test.js`, `delete-confirmation-form.test.js`, `cancel-keeps-the-typed-form.test.js`) pass with no change when no type is declared, because every new branch begins with "the workspace declares at least one type". Validate: the plan runs them first, unchanged.

# Constraints

- CON-1: the root rule: the two tools say the same things from one cases file. The sentence of a type that a holder does not hold is in `src/test/javascript/viewpoint-kernel/node-type-cases.json`, read by `NodeTypeCasesTest` and `node-types.test.js`; the page must not write a second copy of it (DEC-1).
- CON-2: the page is opened from `file://`; a name that crosses to Java is in `src/main/editor/java-names.json`; a new top-level name goes in `src/main/editor/names.json` (`node scripts/check-editor.mjs --write-names`); `layers.json` and the ratchet (99) are unchanged, so no new function may name a function of a higher layer (a layer uses the layers before it, downward only).
- CON-3: a workspace that declares no type is checked for nothing (run 0234): every new branch, including the Type field of the create form, is silent there. The form still lets the author write a type in such a workspace (it is a free word, valid), but shows no list of types and no hint.
- CON-4: `scripts/editor-coverage-floor.json` must not fall (wave gate P2 criterion; kept here as a rule); new functions come with tests.
- CON-5: the parts of the page are classic scripts with no `import` or `export`, and none over 1,600 lines (`element-form.js` has 877, `move.js` 787, `left-panel.js` 634).
- CON-6: prettier and eslint rules of the repository (`npm run format:check`, `npm run lint`); the page is built, so the sources are edited and `npm run editor:build` is run before any command that does not go through the `pre` scripts.

# Current State

- The create form is `renderCreateElementFormHtml` (`presentation/element-form.js`): a Kind select (from `childKindOptionsFor(parentRecord)` or `TOP_LEVEL_KIND_OPTIONS`), Id, Name, Description and, at top level, Attach under. `submit-create-child` and `submit-create-top-level` (`composition/events.js`) read the fields and call `commitCreateChildElement` and `commitCreateTopLevelElement` (`application/commit-pipeline.js`), which write `{ kind, id, name?, description? }` into the parent's block or a new manifest with `header.kind`, `header.parent`. No path writes `type`.
- What a parent holds is the one function `childKindOptionsForLevel(level)` (`model/element-index.js`), read from `READ_SCHEMA.kinds`; for a node it answers `['node']`. `moveKindFits` and `moveParentVerdict` (`application/move.js`) use it; its refusal sentence names kinds ("A node cannot be put under X, which holds ...").
- `model/node-types.js` has `declaredNodeTypesOf`, `effectiveNodeType`, `nodeTypeProblemsOf` (the two sentences of the graph: not declared, cannot be held; the second is built inline in the loop), `nodeTypeLookOf` and the label and shape sentences. `layerProblemsOf` and the layer loader call them; no form does.
- The trees: `renderTreeNodeHtml` (`presentation/left-panel.js`) writes `kindAbbreviation(record.kind)` and a tooltip with the kind; `sortedForNav` ranks rows by `NAV_KIND_ORDER` then by name. The Map's tree (`renderMapScopeNodeHtml`, `presentation/diagram-page.js`) also uses `kindAbbreviation`.
- The fixture of run 0235, `src/test/resources/technology-typed/typed`: environment `prod` holding `dc` (type `datacentre`, no `holds`), which holds `k8s` (type `cluster`, `holds: [vm]`) holding `web-vm` and `app-vm` (type `vm`), and `db-vm` (type `vm`) under `dc`; the declared types are `datacentre`, `cluster`, `vm` and `service`. Its twin without types is in `src/test/resources/technology-typed/twin`.
- Tests of the editor read the page through `startPage({ only: files })` (`src/test/javascript/viewpoint-kernel/library-page.js`) and the harness `harness.js`.

# Proposed Design

One rule is added to the page, the single-element form of an existing sentence, and four callers use it: the create forms, the Move dialog, the trees and the load report. The kind rule (`READ_SCHEMA`) stays what gates the kind; the type rule (`holds`) gates the type. A child is accepted when both agree.

```plantuml
@startuml
component "model/node-types.js\nnodeTypeHeldProblem (new)\ntypesHeldBy (new)\ndeclaredTypeRank (new)" as Rule
component "model/node-types.js\nnodeTypeProblemsOf" as Load
component "application/commit-pipeline.js\ncommitCreateChildElement\ncommitCreateTopLevelElement" as Create
component "application/move.js\nmoveParentVerdict" as Move
component "presentation/element-form.js\ncreate form: Type field" as Form
component "presentation/left-panel.js\nsortedForNav, row letters" as Tree
component "model/element-index.js\nchildKindOptionsFor (kinds, unchanged)" as Kinds

Load --> Rule
Create --> Rule
Move --> Rule
Form --> Rule
Tree --> Rule
Create --> Kinds
Move --> Kinds
Form --> Kinds
@enduml
```

The reviewer should check that every arrow points downward in `layers.json` (`model` is below `application` and `presentation`), that `nodeTypeProblemsOf` keeps its output byte for byte after it calls the new function, and that `childKindOptionsFor` is untouched.

- DEC-1 — One sentence builder for "cannot be held"
  - Decision: extract from `nodeTypeProblemsOf` the sentence of a type that its holder does not hold into `nodeTypeHeldProblem(settings, holderReference, holderRecord, reference, type, where)` in `model/node-types.js`; it returns the sentence of `NodeTypes.java` word for word, or null. `nodeTypeProblemsOf` calls it for every element; the create forms, the Move dialog and the commit functions call it with the effective type the new child would have (its `type`, else its kind). A companion `typesHeldBy(settings, holderRecord)` returns the declared types the holder's `holds` allows (the names of `holds` it lists), or null when the holder's type declares no `holds`, and is what the form lists.
  - Rationale: CON-1 and R-8: the author gets, in the form, the sentence the command line prints on load, so a refusal in the page and an error on load cannot differ; one builder, one cases file. A workspace that declares nothing gets null (CON-3).
  - Alternatives considered: a second sentence written for the forms (drift, the thing the root rule forbids); running the whole `nodeTypeProblemsOf` over the graph after a trial write and refusing on a new error (it works for create but rewrites the model to test it, and the Move dialog must say why before the user clicks, so it needs the single-element form anyway).
  - Tradeoffs: the new function takes the holder's reference for the sentence ("cannot be held by `prod.dc.k8s` of type `cluster`"); the callers build it from records they already have.
  - Linked PRD IDs: R-2, R-4, R-7, R-8, R-10, R-11.

- DEC-2 — A Type field on the create forms, technology only, free text with a list
  - Decision: `renderCreateElementFormHtml` adds a row Type, after Kind, when `typeFieldShownFor(category)` is true (`category === 'technology'` in this run; W-5 adds `application`): a text input `create-type-input` with a `<datalist>` of the types of `typesHeldBy` (the holder's `holds`) when the holder declares `holds`, else of every declared type (the keys of `settings.nodeTypes`), and, when the workspace declares no type, no datalist. Blank means no `type` key: the node reads as its kind. A word that is not declared is accepted (a free word, as on the command line) and the form shows an inline note "not declared in `settings.node-types`" when the workspace declares at least one type (the warning's words, `NodeTypes.java`). The submit handlers read the field and pass `type` to the commit functions, which refuse with `nodeTypeHeldProblem` (field `type`, shown in `create-form-error`) and write `type` after `kind` and `id` in the child (`{ kind, id, type?, name?, description? }`; the serializer keeps insertion order, so the test pins this order; the fixture of run 0235 writes `type` after `name`, which is not a contract, a block is read by key) or in `header`-routed manifest content. In top-level mode the check applies when "Attach under" names a parent; the Type field is shown there too, since a node attached under a node is a node.
  - Rationale: a free word is valid (wave: "a type that is not declared is accepted as a free word"), so the field must not be a closed select; the datalist gives the declared types without closing the list. The refusal happens before anything is written (the discipline of DEC-9 of run 0010 and `commitCreateChildElement`'s own checks).
  - Alternatives considered: a select of the declared types only (closes the free word and makes an undeclared workspace unusable); no field and the author types `type:` in the YAML view (the wave's focus is the form).
  - Tradeoffs: the hint for an undeclared word is shown in the form because ASM-4 says the warning may not be told after an edit; if the test proves it is, the hint stays (cheap, and says it before the click).
  - Linked PRD IDs: R-2, R-7, R-8, R-11.

- DEC-3 — Rename and delete need no change; retype is not offered
  - Decision: rename (`readElementDraft`) and delete (`commitDeleteElement`, `computeDeletedReferenceSet`) are not changed; node tests on the fixture pin them (FLOW-3). The Details form gets no Type field in this run: retyping an existing node is done in the YAML view and re-checked at load. Deferred as DEF-1.
  - Rationale: ASM-2 and ASM-3, both read in the code and to be proved by the tests before any change. A retype has a different rule (the holder's `holds` and the node's own `holds` over its children) that the wave does not ask for (criterion 7 lists create, rename, move, delete).
  - Alternatives considered: the Type field on Details now (adds a second path and a children check for no criterion).
  - Tradeoffs: an author who made a typo in a type word has the YAML view; the warning of the command line names the word.
  - Linked PRD IDs: R-3, R-5.

- DEC-4 — The Move dialog checks the type as well as the kind
  - Decision: `moveParentVerdict` (`application/move.js`) calls `nodeTypeHeldProblem` after `moveKindFits` for the moved record's effective type (`effectiveNodeType(record)`) and the candidate parent; a problem is the `reason` of the verdict (the dialog already lists the parents that cannot take the element, with why). The kind sentence is unchanged when the kind does not fit. The top-level target stays judged by kind (`topLevelKindsOf`: a free-typed `node` is never at the root of the technology layer; its refusal sentence is the one the dialog has for a node today). The `plan` of a move carries no new field: the block moves with its `type`, by every route (`header`, `inline`, `paste`, `extract`), which a test pins for each route that the fixture reaches (FLOW-2).
  - Rationale: the same dialog, the same list of reasons; a type the new parent does not hold is the same class of refusal as a kind it does not hold. Keeping the block whole keeps the `type` key with no code, as `kind` is kept today.
  - Alternatives considered: a check after the move on the whole graph (it would write, then undo); a different dialog for typed nodes (two ways to move).
  - Tradeoffs: the fixture allows `prod.dc.db-vm` (type `vm`) under `prod.dc.k8s` (cluster holds vm); a refusal case needs a node whose type `cluster` does not hold, so the test adds a `service` node to the fixture's files in memory and moves it under `prod.dc.k8s`; no shipped file changes.
  - Linked PRD IDs: R-4, R-7, R-8.

- DEC-5 — The trees say the type and order by it
  - Decision: `renderTreeNodeHtml` writes, for a row whose record is of the technology layer and has a `type`, `typeAbbreviation(look)` (the first three letters of the type's label, upper case, from `nodeTypeLookOf(settings, record).label`; the label is `nodeTypeLookOf`'s own) and a tooltip "`<label>` (`<kind>`)", and for a row with no `type` or of the application layer the abbreviation and the tooltip it has today. `sortedForNav(records, byDeclaredType)` ranks a row by `NAV_KIND_ORDER` as today, then, when `byDeclaredType` is true (the left panel passes it for records of the technology layer; the application tree and the Map's tree, which call it too, pass nothing), by `declaredTypeRank(settings, record)`: the position of the row's effective type among the keys of `settings.nodeTypes`, or the count of declared types for a type that is not in the list, so that a workspace that declares nothing ranks every row equal and keeps its order; then by name as today. The Map's tree (`renderMapScopeNodeHtml`) keeps `kindAbbreviation(record.kind)`: its rows are the scope of a saved view, its abbreviations are pinned by Map tests, and the wave names the page Environments.
  - Rationale: a row that says `NOD` for a data centre, a cluster and a machine tells nothing; the declared order is the author's own order of the layers of their architecture (largest first, as the kinds are ordered). The page already has the label rule (`nodeTypeLookOf`), so the row asks it.
  - Alternatives considered: sorting by the type's name (loses the author's order); a `rank` key in the declaration (a new key: out, no new key); changing the Map's tree too (more tests moved for no criterion).
  - Tradeoffs: two rows of two kinds are still ordered by kind first (a type does not move a node before a container); in the technology layer kinds are `environment` and `node`, so the type order applies among nodes.
  - Linked PRD IDs: R-1, R-11.

# Repository Impact

- IMP-1 — The type rule
  - Path(s): `src/main/editor/model/node-types.js`
  - Change type: modify (additive functions, one extraction)
  - Why impacted: `nodeTypeHeldProblem`, `typesHeldBy`, `declaredTypeRank`, `typeAbbreviation` (DEC-1, DEC-5); `nodeTypeProblemsOf` calls the extracted sentence builder.
  - Linked PRD IDs: R-2, R-4, R-7, R-8, R-10
  - Risks / notes: the output of `nodeTypeProblemsOf` must not change by a character (`node-type-cases.json` and `layer-checks-cases.json` guard it); new top-level names go in `names.json`.

- IMP-2 — The create forms and their commits
  - Path(s): `src/main/editor/presentation/element-form.js` (Type row, datalist, hint), `src/main/editor/composition/events.js` (`submit-create-child`, `submit-create-top-level` read `create-type-input`), `src/main/editor/application/commit-pipeline.js` (`commitCreateChildElement`, `commitCreateTopLevelElement`, `commitCreateTopLevelElementNow` take and write `type`, refuse with the held sentence)
  - Change type: modify
  - Why impacted: DEC-2.
  - Linked PRD IDs: R-2, R-7, R-8, R-11
  - Risks / notes: `composition/events.js` is the one part that calls `render()`; the plateau routes (`inheritedParent`, `commitCreateTopLevelElement` with `header.parent`) must carry `type` too; the order of the keys of a written block is pinned by the test.

- IMP-3 — The Move dialog
  - Path(s): `src/main/editor/application/move.js` (`moveParentVerdict`)
  - Change type: modify
  - Why impacted: DEC-4.
  - Linked PRD IDs: R-4, R-7
  - Risks / notes: the routes of a move (`header`, `inline`, `paste`, `extract`) are not touched; tests pin `type` surviving each.

- IMP-4 — The trees
  - Path(s): `src/main/editor/presentation/left-panel.js` (`sortedForNav`, `renderTreeNodeHtml`)
  - Change type: modify
  - Why impacted: DEC-5.
  - Linked PRD IDs: R-1, R-11
  - Risks / notes: tests that read `tree-node-kind` text (`NOD`) in a workspace with no types must pass unchanged (ASM-5).

- IMP-5 — The tests
  - Path(s): `src/test/javascript/viewpoint-kernel/technology-editor-types.test.js` (new: create, rename, move, delete on the fixture, the tree rows, the refusals, the unchanged output for a workspace with no types), `src/test/javascript/viewpoint-kernel/node-types.test.js` (the extracted builder reads the same cases)
  - Change type: additive
  - Why impacted: R-2 to R-5 are proved by node tests (wave criterion 7).
  - Linked PRD IDs: R-1 to R-5, R-8, R-11
  - Risks / notes: the fixture `src/test/resources/technology-typed/typed` is read, never changed; a case that needs another shape is built in the test from the fixture's files in memory.

- IMP-6 — The page's lists and notes
  - Path(s): `src/main/editor/names.json`, `src/main/editor/java-names.json` (only if a Java test names one of the new functions: none is planned), `src/main/editor/CLAUDE.md` (the paragraph on `model/node-types.js`: the form, the Move dialog, the trees), `src/main/editor/application/CLAUDE.md` if it lists the create or move rules, `src/main/editor/presentation/CLAUDE.md` if it lists the tree rows
  - Change type: modify
  - Why impacted: CON-2; the folder notes state what is true now, with no wave, run or date.
  - Linked PRD IDs: R-9
  - Risks / notes: a check (`npm run editor:check`) fails on a name that is not listed.

# Canonical Impact

None. `docs/CLAUDE.md` does not exist in this repository and declares no canonical register (`arc` or `dom`). The model of ArchiCode under `docs/architecture` names the editor by its layers and its parts; this run adds functions inside existing parts and no part, so no element, relationship or `tags.path` of that model goes stale (checked by `ArchitectureDriftTest` in the plan's verification).

# Data Model and Contracts

- CTR-1 — The block of a created node
  - Current contract: a child written by the page is `{ kind, id, name?, description? }`; a manifest of a top-level creation has `header.kind`, `header.parent?` and content `{ id, name?, description? }`.
  - Proposed contract: the same with `type` (a non-empty string, trimmed) when the Type field is not blank, written after `kind` and `id`; blank writes no key. No other key, no change to a workspace that declares nothing and leaves the field blank.
  - Affected files: `application/commit-pipeline.js`; the manifests the editor writes.
  - Migration or compatibility notes: additive; the key is read by run 0234's `Element.type`, so a saved block loads in the command line unchanged. A test saves and loads the result in the page again; the command line's reading is proved by the existing fixture tests (the same YAML form).
  - Linked PRD IDs: R-2

- CTR-2 — The type sentence for the forms
  - Current contract: the sentence "the type `T` of `R` (in `F`) cannot be held by `H` of type `X`, which holds `a`, `b`" exists in `NodeTypes.java` and in `nodeTypeProblemsOf`, for a graph.
  - Proposed contract: the same sentence, one builder (`nodeTypeHeldProblem`), called for a graph element and for a form; in a form the place `(in `F`)` is left out because the element has no file yet (the sentence of the cases file without place is the one for an element with no known file, and the first task of the plan confirms that the cases file has a case for it).
  - Affected files: `model/node-types.js`, `src/test/javascript/viewpoint-kernel/node-type-cases.json` (a case only if no case without place exists).
  - Migration or compatibility notes: Java is unchanged, so a case added to the file must pass `NodeTypeCasesTest` too: the plan adds a case only when the Java test already reads one without a place.
  - Linked PRD IDs: R-8, R-10

- CTR-3 — The read schema and the names lists
  - Current contract: `READ_SCHEMA` says `Element.type: 'text'`, `Settings.node-types: '{NodeType}'`, `NodeType: label, shape, holds, layer`.
  - Proposed contract: no change. `names.json` gains the new top-level function names.
  - Affected files: `src/main/editor/core/read-schema.js` (none), `src/main/editor/names.json`.
  - Migration or compatibility notes: `EditorReadSchemaTest` passes untouched (R-6).
  - Linked PRD IDs: R-6

# Interfaces and Behavior

- IF-1 — Create form: a row Type (technology), a text input with the declared types as suggestions (the holder's `holds` when it has some), blank allowed. A type the holder does not hold: the submit is refused with the command line's sentence in the form's error line, nothing is written, the typed fields stay (the form's existing behaviour, `cancel-keeps-the-typed-form.test.js`). A type not declared, in a workspace that declares some: a hint beside the field, the node is created.
- IF-2 — Move dialog: a parent whose type does not hold the moved node's type is listed among the refusals with the same sentence; a parent that can take it is offered as today; the dialog's description of what the move rewrites is unchanged.
- IF-3 — Trees: a row of a typed node shows the first three letters of its type's label (`DAT`, `KUB`, `VIR` on the fixture) and says the label and the kind in its tooltip; the rows of a typed level are ordered by the declared order. A workspace with no `settings.node-types` and the twin fixture have today's rows and order.
- IF-4 — Rename and delete: unchanged forms; the confirm dialog of a delete lists the descendants of a typed node as it lists those of a node.

# Flows and Processing Logic

- FLOW-1 — Create a node of a free type
  - Trigger: the author opens "Add child" on `prod.dc.k8s` (type `cluster`, holds `vm`), fills Id `db-vm2`, Type `vm`, and submits.
  - Steps: `submit-create-child` reads the fields (events.js) → `commitCreateChildElement` checks the kind against `childKindOptionsFor` (`node` is held by a node), the id, then `nodeTypeHeldProblem(settings, 'prod.dc.k8s', parentRecord, 'prod.dc.k8s.db-vm2', 'vm')` → null → `commitElementEdit` pushes `{ kind: 'node', id: 'db-vm2', type: 'vm' }` into the block of the parent's manifest (or the top-level route with `header.parent` for a parent another plateau declares) → `rebuildIndexAndRender` → the new row is selected in edit mode.
  - Branches / failure paths: Type `service` under `cluster`: the problem sentence is returned as `{ ok: false, field: 'type', error }`, the form shows it, nothing is written (`dirtyReferences` and `manifestFiles` unchanged); Type blank under `cluster`: the effective type is `node`, not in `holds`, so the same refusal; a type that is not declared under a parent that declares no `holds`: created, hint shown; a workspace that declares no type: no check, no hint, the block is as it is today.
  - Final output / rendered result: the manifest of the parent carries the new block; the tree shows the row with its type; saving writes the YAML, and `archicode query graph` lists the node with its type.
  - Linked PRD IDs: R-2, R-7, R-8, R-11

- FLOW-2 — Move a node of a free type
  - Trigger: the author opens Move on `prod.dc.db-vm` and chooses `prod.dc.k8s`.
  - Steps: `moveParentVerdict` → kind fits (`node` under a node) → `nodeTypeHeldProblem` for `vm` under `cluster` → null → the existing plan and route (the block moves whole, its references and the `applications` that name it are rewritten as today) → the tree shows it under `prod.dc.k8s`.
  - Branches / failure paths: a parent whose `holds` lacks the type: the dialog lists it with the sentence and offers no button for it; the top level: refused by kind as today; any other refusal (inside itself, same parent, taken id) is the existing sentence.
  - Final output / rendered result: the moved block still has `type: vm`, in whichever manifest it lands; the reference is `prod.dc.k8s.db-vm`.
  - Linked PRD IDs: R-4, R-7, R-8

- FLOW-3 — Rename and delete
  - Trigger: the author renames `prod.dc.k8s` to `prod.dc.cluster-a` on the Details form (Save all changes), or deletes it and confirms.
  - Steps: the existing rename rewrites the id, the references of its descendants and the `applications` and relationships that name it; the existing delete computes the deleted set by reference and lists the dangling relationships.
  - Branches / failure paths: unchanged.
  - Final output / rendered result: after a rename, `type: cluster` is still on the block and the descendants read as `prod.dc.cluster-a.web-vm`; after a delete, the subtree and its `applications` are gone and nothing dangles.
  - Linked PRD IDs: R-3, R-5

# Reliability, Performance, and Scalability

- The new checks are one `Map` lookup per create or per candidate parent in the Move dialog (the dialog already walks every parent); `sortedForNav` calls `declaredTypeRank` per comparison, so the rank is computed once per row (a `Map` of type to rank built once per draw of a tree, or per call of `sortedForNav`): the plan pins that no test of the existing performance tests (`quiet-references.test.js`) moves. The timing test is skipped in the suite and run by `npm run test:timing`.
- A refusal writes nothing: tested by the state of `AppState.manifestFiles` and `dirtyReferences` before and after.

# Security and Privacy

None materially: the Type field is text read as text, escaped with `escapeHtml` where it is drawn, and written through the YAML serializer, which quotes what needs it. The hint and the datalist options are escaped. A test writes a type with a quote and a colon and reads it back.

# Observability and Verification

- Node tests (`npm run test:unit`): the new `technology-editor-types.test.js` creates, renames, moves and deletes on the fixture, once with the declared types and once with the twin; asserts the refused sentences equal the ones of `node-type-cases.json` for the same input; asserts a workspace that declares nothing produces the same rows, order and written block as before; asserts the saved YAML parses to the same tree in the page again.
- Commands: `npm run editor:build` before the commands that do not go through a `pre` script; `npm run test:unit`, `npm run test:coverage` (the floor of `scripts/editor-coverage-floor.json` does not fall: `git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json` shows no lower number), `npm run editor:check`, `npm run format:check`, `npm run lint`, `./mvnw test-compile pmd:check` and `./mvnw verify -DskipITs=false` (`EditorReadSchemaTest`, `NodeTypeCasesTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`), and `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing.
- The e2e suite (`npm run test:e2e`) is not run by this run; it drives the jar and no spec reads a tree row of a typed node (the plan confirms by `grep`).

# Deployment and Rollout

Code-only change to the editor sources, built into the page. Nothing to stage; a workspace that declares no type behaves as before (CON-3), so a released page's saves and a new page's saves of the same actions are the same. Rollback is a revert of the commit. No tag and no release (wave non-goal).

# Risks and Tradeoffs

- RISK-1: the extraction changes the output of `nodeTypeProblemsOf` by one character and Java and the page differ. Mitigation: the shared cases file is read by both and the extraction is the first step of the plan, with the suite run before any other change.
- RISK-2: a test of the existing suite reads `NOD` or the kind in a tree row. Mitigation: every new branch begins with "this record has a `type`" (DEC-5) or "the workspace declares at least one type" (CON-3); ASM-5 runs them first.
- RISK-3: the Type datalist is large in a workspace that declares many types. Mitigation: it is the list of keys, with no more cost than the settings; `holds` narrows it where the author set one.
- RISK-4: the key order of a written block differs from the order an author writes by hand, so a diff of the manifest is noisier. Mitigation: `type` is written right after `id` (the fixture of run 0235 writes it after `name`; the order is not read by anything); the test pins the page's order.
- RISK-5: the coverage floor falls because new functions are not all run. Mitigation: each new function has a test; `npm run test:coverage` is in the plan.
- RISK-6: the application layer (W-5) needs the same field and the order of its navigation; the functions are written for both layers and only `typeFieldShownFor` and the call of `sortedForNav` differ. Not a risk of this run, a note for W-5.

# Open Questions

None open. Resolved at Stage 6 by reading the sources; each decision is a default of the draft, now stated as a decision.

- Q-1 (resolved): the Type field starts blank even when the holder's `holds` lists exactly one type. A `type` is written only on purpose; the datalist already offers the one type. Same check, no design change.
- Q-2 (resolved): the form keeps its inline hint for a type that is not declared in a workspace that declares some. Read in `model/layer-loader.js` (line 642): the warnings of `nodeTypeProblemsOf` are told by the layer loader at load, so the Changes panel does not tell them after an edit in a workspace with no plateau layers (ASM-4 read in the code; the plan's test still pins it). The panel warning stays DEF-2.
- Q-3 (resolved): the kind rule stays as it is, read from `READ_SCHEMA.kinds`; the declared types do not decide the kind in this run. The removal of `READ_SCHEMA.kinds` belongs to W-6.

# Deferred Work

- DEF-1: a Type field on the Details form (retype) with the check of the node's own `holds` over its children.
- DEF-2: the "not declared" warning in the Changes panel after an edit, if ASM-4 shows it is not told.
- DEF-3: the same field, tree rows and order for the application layer, and the Map's tree (W-5).
- DEF-4: a form to declare, rename or remove a type of `settings.node-types`.

# File Placement and Frontmatter

This file is `docs/wav/wav-036-free-node-types/run/run-0236-technology-editor-types/tdd-0236-technology-editor-types.md`, with `type: tdd`, `run: 0236`, `wave: 036`, `status: draft`.
