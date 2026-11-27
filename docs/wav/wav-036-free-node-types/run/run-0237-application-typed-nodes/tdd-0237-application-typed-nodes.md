---
title: Typed nodes in the application layer
type: tdd
status: draft
run: 0237
wave: 036
owner: tmorin
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md
  - docs/wav/wav-036-free-node-types/run/run-0235-technology-typed-nodes/tdd-0235-technology-typed-nodes.md
  - docs/wav/wav-036-free-node-types/run/run-0236-technology-editor-types/tdd-0236-technology-editor-types.md
---

# Typed nodes in the application layer

# Summary

Run 0237 (wave 036, W-4) lets an author nest application nodes of free types as deep as they like, and take the application layer's last class tests out of the code. Runs 0234 and 0235 made the command line and the page read, check, name and draw an element by its `type`, for both layers (the renderers do not tell the layers apart). What the application layer still lacks is depth: a component holds nothing, so a tree stops at four levels (`solution`, `system`, `container`, `component`), and `Item.Kind.from` still tests five classes. After this run, a `container` holds containers as well as components, so a chain of any length is written `system` > `container` > `container` > ... with a `type` on each, `Item.Kind.from` reads no class, and every file written with the built-in kinds reads, saves and draws as before.

The form stays `kind` plus `type` (as in the technology layer, run 0235 DEC-1): the top of the layer stays `solution`, `system` and `person`, no kind is added, the Jackson discriminant, the Rust kernel and `CONTRACT_VERSION` are not changed, and the importers still write the built-in kinds. The one change of a rule is one more kind in what a container holds; it is written once in the model (`ContainerElement`), read by `Nesting`, mirrored in the page's `READ_SCHEMA` and told in the shared cases file. The forms of the editor and the navigation by declared type for the application layer are W-5; one class of node under both layers is W-6.

# Scope

In scope: the nesting rule of the container (DEC-2) with its mirror, its cases and the sentences that name what a container holds; `Item.Kind.from` without class tests (DEC-3); the decision about the drawing of a person (DEC-4); the effect on the importers (DEC-5); the application fixture of the wave and its twin written with built-in kinds; tests of the four viewpoints, of the layered load, of the fold and of the page on the fixture; the folder `CLAUDE.md` lines and the one sentence of the manual that states the rule.

Out of scope: the editor's create, rename, move and delete of a free application type and its navigation order (W-5); one class of node, `Nesting` reading the table of types, the manual and `archicode guide` saying how to declare a type, the model of ArchiCode naming added and removed classes (W-6); a free type at the top of the layer (DEC-1); depth through `component` (DEC-2); the shape of an opened box (run 0235 DEC-5, DEF-2); the `layer` of a type (run 0234 DEF-1); any change of the Rust kernel; a change of the importers' mapping.

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the clauses of the wave manifest, taken as sourced from `docs/wav/wav-036-free-node-types/wav-036-free-node-types.md` and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | Phase P2 gate, criterion 1, first part: an application fixture that declares `domain`, `service` and `module` (with `holds` on `domain` and `service`) and nests them three deep loads, with `views generate`, `query graph` and `query views` exiting 0 | addressed (DEC-8, FLOW-1); loads today, pinned by a test |
| R-2 | Criterion 1, second part: the four viewpoints draw it with the labels and the shapes of the types | addressed (ASM-2, DEC-8, IMP-6); the drawing exists since run 0235, this run proves it on the application layer, the `map` included |
| R-3 | Criterion 1, third part: a node of a person-shaped type is drawn as a person | addressed for a leaf box (DEC-4); the opened box is DEF-2 of run 0235 |
| R-4 | W-4 focus: "as deep as the author likes", and the first lines of the wave's Purpose | addressed (DEC-2, CTR-1); the exit evidence of the manifest asks three deep, the Purpose asks no limit |
| R-5 | Criterion 2: `grep -rnE "instanceof (Solution\|Container\|Component\|Person\|System)\b" src/main/java \| wc -l` prints 0 (5 at commit d1894e9) | addressed (DEC-3, IMP-2) |
| R-6 | Criterion 3: a manifest of the built-in kinds loads and saves with the same bytes; `scripts/byte-identity.sh` exits 0 with the exceptions diff empty since d1894e9; `docs/architecture` loads with `ArchitectureDriftTest` and `ArchitectureImpactTest` passing, `impact-questions.json` changed only where a removed class is named | addressed (CON-2, DEC-6, RISK-1); no class is removed, so `impact-questions.json` does not change (Q-2) |
| R-7 | Criterion 4: the editor creates, renames, moves and deletes a free application type, keeps the order of the navigation of declared types; the coverage floor does not fall; `EditorReadSchemaTest` passes | partly: this run keeps `EditorReadSchemaTest` green by changing the mirror (DEC-7) and holds the floor; the four edits and the order are W-5 |
| R-8 | Criterion 5: `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check`, `npm run lint` exit 0 (and, from the wave's other criteria, `npm run test:unit` and `npm run test:coverage`) | addressed (Observability and Verification) |
| R-9 | Wave non-goal: no change of the importers' mapping, they still write the built-in kinds | addressed with one stated effect (DEC-5, RISK-3) |
| R-10 | Wave non-goal: no rule on the depth of nesting; `holds` is optional and checks one level | addressed (DEC-2: depth is never checked) |
| R-11 | Wave open question 3: `person` keeps its drawing through a declared `shape: person` | decided (DEC-4) |
| R-12 | Wave open question 4: an application deployed by holding its place on a node | decided by the wave: no, the references stay (nothing here) |
| R-13 | Wave risk "Plateaus": W-4 rewrites the `top-level kind` sentence once | not needed under DEC-1 (the top of the layer is unchanged), Q-3 |
| R-14 | Wave risk "Native image": a Jackson model that is less static asks for reflection hints | addressed (IMP-9): no class is added, the proof is `NativeReflectionConfigTest` |

# Technical Goals

- TG-1: a container holds containers, so an application tree has no depth limit, and the rule is stated once in the model and read by the command line, the page, the importers and the schema (R-4, R-10).
- TG-2: a typed application tree and the same tree written with the built-in kinds give the same boxes, links and selected elements in the four viewpoints (R-1, R-2).
- TG-3: no class of the application layer is tested by `instanceof` outside the model (R-5).
- TG-4: nothing a shipped workspace prints or saves changes by a byte (R-6).

# Non-Goals

- No new kind, no new key on an element, on the settings or on `READ_SCHEMA` beyond the one kind of DEC-7; `kind` stays the discriminant.
- No change of the Rust kernel, of `CONTRACT_VERSION` (5) or of what any viewpoint selects.
- No rule on depth; `holds` stays one level (run 0234).
- No change to what the plateau comparison reads (a retyping shows no change, run 0234 DEF-5).
- No migration of a shipped manifest to the new form.

# Assumptions

- ASM-1: the kernel is blind to the kind and to the depth. Researched: it reads `reference`, `parent`, `applications`, `uses` and `relationships` (`KernelGraph` writes `kind` for `compare` only, run 0235 ASM-1); a container in a container is, for the kernel, the shape `solution` > `system` > `container` already is (a parent inside a parent). Validate: the fixture's five-deep chain is selected by `detailed` and `deep` as the depth of the path says (FLOW-1).
- ASM-2: the application layer already shows a type. Observed with the packaged jar on a scratch workspace: `kind: system` with `type: domain` is listed by `query graph` with its `type`, a three-deep `system` > `container` > `component` tree of free types loads, and the overview is titled `Domain - shop - Overview` and draws `<<domain>> <<atomic>>` with the bracket `[Domain]`. So R-1 and R-2 need tests, not code. Validate: the first test of the plan, before any change (the plan says so if it fails).
- ASM-3: a component cannot hold today. Observed: ``unknown key `elements` (known: description, id, name, qualifiers, relationships, replaces, tags, type) at `elements[0].elements[0].elements` `` for an element under a component; a container under a container is refused for the same reason (`ContainerElement` names `component` only).
- ASM-4: `Container` can implement both `SystemElement` and `ContainerElement` the way `System` already implements `ApplicationElement` and `SolutionElement` (two interfaces with the same `@JsonTypeInfo(property = "kind")`), and Jackson reads the name `container` from either. Validate: `ManifestRoundTripCorpusTest`, `ManifestSchemaTest` and the first test of DEC-2 (a container under a container loads and round-trips).
- ASM-5: `ElementIndexFactory` (`holds(parentCandidate, appCandidate)`) and `Nesting.holds` read `Parent#elementType()`, so a `header.parent` that names a container accepts a `container` with no other change, with or without plateaus. Validate: a layered case (IMP-8).
- ASM-6: no shipped workspace, and no fixture the byte-identity script walks, has an element under a container that the container refuses, so no sentence of the script's comparison moves. Validate: `scripts/byte-identity.sh` is run first, before the pinned sentences are edited (RISK-1).

# Constraints

- CON-1: the root rule: the two tools say the same things from one cases file under `src/test/javascript/viewpoint-kernel/`; a rule that changes is a change of the cases file. Here it is `layer-checks-cases.json` (read by `LayerLoaderTest` and `layer-checks.test.js`).
- CON-2: `scripts/byte-identity.sh` and the three files `scripts/byte-identity-exceptions.txt`, `-stdout-changes.txt` and `-new-files.txt` stay unchanged by the wave; a run that needs an exception stops and asks (wave non-goal). The script compares `query schemas workspace`, not `query schemas manifest`, which is not an output of a workspace.
- CON-3: a field or a method added to a class of the model must not enter `equals` and `hashCode` (the order of some outputs follows the hash, run 0234); this run adds none.
- CON-4: the page is opened from `file://`; the names that cross to Java are in `src/main/editor/java-names.json`, new top-level names in `names.json`; `layers.json` and the ratchet are unchanged.
- CON-5: PMD is the analysis, no `// NOPMD`; Lombok and Jackson conventions of the folder `CLAUDE.md`.
- CON-6: every class of the model is registered for reflection (`NativeReflectionConfigTest`); this run adds none.
- CON-7: no tag, no release; nothing of the author's real workspace in a fixture or a document; ids and labels are invented.
- CON-8: a fixture that declares `node-types` is not named `.archicode.yaml` (the base jar of the byte-identity script refuses the key; run 0234 DEC-9); its twin is.
- CON-9: `query schemas workspace` stays byte for byte as released (golden `src/test/resources/schemas/workspace.schema.json`).
- CON-10: the shell is Java 21; the build and the tests run with the sdkman JDK 25 (`JAVA_HOME`).

# Current State

- The model: `Application` holds `ApplicationElement` (`person`, `solution`, `system`). `Solution` holds `SolutionElement` (`system`), `System` holds `SystemElement` (`container`), `Container` holds `ContainerElement` (`component`), `Person` and `Component` hold nothing. `Nesting` reads the interface a `Parent` names (`elementType()`) and its `@JsonSubTypes`, for `holds`, `kindsHeldBy`, `holdsAtTheTop` and `kindsHeldAtTheTop`. `AbstractElement.type` (run 0234) is optional and out of the hash.
- The class tests: `Item.Kind.from` (`viewpoint/Item.java`, lines 137 to 149) tests `Component`, `Container`, `System`, `Solution`, `Person` and, for the technology layer, `Environment` and `Node`; a stranger element ends in `ArchiCodeException("unable to find a matching for", ...)`. `Item.Kind` is read by `RenderingShape.getDefault(Item)` (`PERSON` draws a person), `KernelGraph` (writes `kind` for the comparison), `KernelViewpointFactory.createItems` and `PlateauMatrixCommand` (the `kind` column). `NodeTypes.effectiveType` already derives the kind name from the simple name of the class.
- What a Parent is, in the outputs: `KernelGraph` writes `parent: true` for every `Parent` (an empty system included) and the kernel draws it as a place; `GetViewsQuery.getBuiltinViews` generates the three built-in views of every `Parent`. A component is no `Parent`, so it has no built-in views and is drawn as a box.
- The drawing: the labels, brackets, stereotypes and declared shapes of a type are the same for both layers (run 0235 DEC-3 to DEC-5); a declared shape applies to an atomic box, the built-in person is drawn as a person by the default of its kind in the command line, and not at all in the page, as before (run 0235 DEC-6).
- The importers: `StructurizrMapper` writes `ManifestKind.PERSON`, `SYSTEM`, `CONTAINER`, `COMPONENT` and no nesting rule; `LikeC4Mapper` asks `Nesting` what a kind holds (a bare instance of each class) and drops what it cannot hold, with a warning line each. Today a `container` under a `container` is dropped; the pinned drops are a component under a component and a person under a system (`src/test/resources/likec4-expected-report.txt`, `LikeC4MapperTest`).
- The page: `READ_SCHEMA.kinds.ContainerElement` is `{ component: 'Component' }`; `nestingKindsOfType` derives the child kinds of a level from it, so the create forms and the Move dialog follow it. `LEAF_KINDS`, `NAV_KIND_ORDER` and `commit-pipeline.js`'s kinds of the layer are lists of kinds, not of nesting.
- The fixtures: `src/test/resources/node-types/` (run 0234), `src/test/resources/technology-typed/{typed,twin}` (run 0235, which has one application element with a `type`).

# Proposed Design

The nesting rule gains one kind, in one place; the kind of an item is read from the name of the model's class, once, in the place `effectiveType` already reads it; nothing else of the model, the kernel or the renderers moves. The proof is a typed fixture, its twin, and the script.

```plantuml
@startuml
interface SystemElement
interface ContainerElement
class System
class Container
class Component
SystemElement <|.. Container
ContainerElement <|.. Component
ContainerElement <|.. Container
System --> SystemElement : holds
Container --> ContainerElement : holds (adds container)
class "workspace/NodeTypes\n(kindOf, effectiveType)" as NodeTypes
class "viewpoint/Item.Kind\n(from)" as Kind
Kind --> NodeTypes : kind name of the element
@enduml
```

The reviewer should check that `Container` is the only class whose `Parent` interface gains a kind (a component stays a leaf, so no element changes its `parent` flag or its built-in views), and that `Item.Kind.from` names no class of the model.

- DEC-1 — The form stays `kind` plus `type`; the top of the layer stays
  - Decision: a free application type is a built-in kind with a `type` (`kind: system`, `type: domain`); the top of the layer holds `solution`, `system` and `person`; no kind is added and `kind` is not made optional.
  - Rationale: the wave and run 0235 DEC-1 chose it for the technology layer; the shipped files, the `top-level kind` sentences of the plateau rules (`Nesting.holdsAtTheTop`) and the kernel stay as they are; the types refine, the kind says where an element can sit. A tree written with a free word at each level needs no new kind: the kinds are `system`, `container`, `container`, ... and the meaning is the `type`.
  - Alternatives considered: an open discriminant (a different Jackson reader, native hints, every `unknown kind` sentence and the page's mirror change); a new application kind that holds itself, as `node` does for technology (a new manifest kind id, schema, guide entry and editor kind, for what a container can already do under DEC-2); a free root of the layer (rewrites the plateau sentences for no criterion).
  - Tradeoffs: an author who wants a `domain` at the top writes `kind: system`; the kinds of a deep tree are plumbing. W-6 is where one class of node would lift that.
  - Linked PRD IDs: R-1, R-4, R-13.
- DEC-2 — Depth: a container holds containers
  - Decision: `ContainerElement` names `container` as well as `component` (`@JsonSubTypes`), and `Container` implements `ContainerElement` (and still `SystemElement`). A chain `system` > `container` > `container` > ... ends, if the author wants, in a `component`. Nothing checks depth.
  - Rationale: it is the one widening that changes no existing element's `parent` flag or built-in views: a container is already a `Parent`, so an empty container, a container of containers and a container of components are drawn and listed the same way, and a component stays the atomic leaf (`KernelGraph` writes `parent: true` for every `Parent`, `GetViewsQuery.getBuiltinViews` lists every `Parent`; making a component a `Parent` would add `parent: true` and three views per component to every shipped output). The rule stays where the model says it once (`Parent#elementType`, `Nesting`), so the schema, the guide, the page's mirror and the importers follow from it.
  - Alternatives considered: `Component` holds `ContainerElement` (every component becomes a `Parent`: the script goes red, see the rationale); `System` holds `System` and every kind holds itself (more combinations to teach, test and mirror, and `solution` > `system` > `system` reads as a different thing from a container tree); leave the depth to W-6, where `Nesting` reads the table of types (no depth until the last run, though the wave's Purpose and W-4's focus ask for it, and the exit evidence of the manifest asks only three deep: see Q-1).
  - Tradeoffs: the sentences that name what a container holds change (``(known: component)`` becomes ``(known: component, container)``), a Move of a container under a container becomes valid, and one importer drop disappears (DEC-5): IMP-3 to IMP-5 list every place. The widening is reversible by one annotation, and it is withdrawn, with the depth left to W-6, if `scripts/byte-identity.sh` finds a workspace whose output moves (RISK-1).
  - Linked PRD IDs: R-4, R-6, R-10.
- DEC-3 — The kind of an item is read from the model's class name, not from `instanceof`
  - Decision: one function `NodeTypes.kindName(Element)` returns the lower-cased simple name of the element's class (the expression `effectiveType` uses today for its fallback, which then calls it); `Item.Kind.from` looks the name up among the seven values and keeps the error for a stranger (`ArchiCodeException("unable to find a matching for", element)`). The five application tests and the two technology tests go.
  - Rationale: the wave's grep asks 0 for the application classes and the technology count can only fall (2 today, at most 3 allowed); one place derives the name of a kind, so `Item.Kind` and the effective type cannot disagree; the enum keeps its seven values, its labels and its readers (the comparison, the matrix), so no output moves.
  - Alternatives considered: a `Map<Class, Kind>` (the classes are named again, W-6 deletes them); a `kind()` method on `Element` (a new member on every element, including the test doubles of `ItemKindTest`); replacing `Item.Kind` by the type (the matrix's `kind` column and the comparison read the kind: run 0235 DEC-4).
  - Tradeoffs: the kind is read from a class name, which is what `effectiveType` and the Jackson names already do; a class renamed without its manifest name breaks `ItemKindTest` at once, which is the test of this function.
  - Linked PRD IDs: R-5.
- DEC-4 — The person keeps the drawing it has
  - Decision: the built-in person is drawn as a person by the default of its kind in the command line (`RenderingShape.getDefault(Item)`, a comparison of the enum, not a class test) and is not drawn as one in the page, as before. A type of any kind that declares `shape: person` is drawn as a person in the command line when its box is atomic, and the page marks it with `data-shape="person"` (run 0235 DEC-5, DEC-8). The built-in table's `person` shape (`NodeTypes.table`) stays read by the table and by nothing that draws.
  - Rationale: the wave's open question 3 proposes that the built-in person declares its shape, which the table does; drawing it in the page would change the markup of every shipped workspace that has a person, which the comparison with the released page forbids (run 0235 RISK-3); the gate asks that a node of a person-shaped type is drawn as a person, which the declared shape does.
  - Alternatives considered: `lookOf` returning the table's shape for the built-in person (the page's markup of every person changes); drawing a person in the page by the kind (the same).
  - Tradeoffs: two ways to say a person (the kind, a declared shape), as the tag `rendering-shape` is a third; an opened box ignores the shape (run 0235 DEF-2). DEF-1 keeps the page's person for the day the released page is no longer the reference.
  - Linked PRD IDs: R-3, R-11.
- DEC-5 — The importers do not change; one drop becomes a keep
  - Decision: `StructurizrMapper` and `LikeC4Mapper` are not edited. `LikeC4Mapper` reads what a kind holds from `Nesting` (its own comment: "never copied"), so a LikeC4 `container` under a `container` is written from now on, and is no longer one of the `dropped elements`. Every other drop, and the mapping of the kinds, is as before. A mapper test pins it.
  - Rationale: the wave keeps the importers' mapping (they write the built-in kinds); copying the old rule into the importer to keep the drop would break the rule that the nesting is read once.
  - Alternatives considered: a test double of the old rule in the mapper (a second copy of the rule); dropping the case in the mapper's own list (the same).
  - Tradeoffs: the output of `archicode import likec4` changes for an export that nests a container in a container, which no shipped model does (the golden report names six drops, none a container); the import is not a command the script compares.
  - Linked PRD IDs: R-9.
- DEC-6 — The kernel is not changed and not told the type
  - Decision: as in run 0235 DEC-7: `KernelGraph` keeps writing `kind` and no `type`; `CONTRACT_VERSION` stays 5; `compute` ignores what it does not read.
  - Rationale: ASM-1.
  - Alternatives considered: none needed by the gate.
  - Tradeoffs: a retyping between two plateaus shows no change in `diff` (run 0234 DEC-8).
  - Linked PRD IDs: R-6.
- DEC-7 — The page's one change is the mirror
  - Decision: `READ_SCHEMA.kinds.ContainerElement` becomes `{ component: 'Component', container: 'Container' }` in `src/main/editor/core/read-schema.js`; `nestingKindsOfType` and so the create forms and the Move dialog follow. No form, no navigation, no function of the page changes; W-5 turns the Type field on for the application layer and orders the rows by the declared types.
  - Rationale: `EditorReadSchemaTest` compares the table with the classes and fails on a drift (`kinds` is read from the `@JsonSubTypes`); the page derives its child kinds from the table, so one line is the whole change (the wave's risk "The editor mirror").
  - Alternatives considered: leaving the table and the classes apart (the test fails); a rule written in the page (a second copy).
  - Tradeoffs: the Move dialog and the create forms accept a container under a container before W-5 adds the Type field, which is harmless: the author may write no type.
  - Linked PRD IDs: R-7.
- DEC-8 — Fixtures: a typed application workspace and its twin
  - Decision: `src/test/resources/application-typed/` holds `typed/` (`typed.archicode.yaml` with its `manifests/`, CON-8) and `twin/` (a `.archicode.yaml` with its `manifests/`, the same tree with no `type` and no declaration). The typed folder declares `domain` (holds `service`), `service` (holds `module`), `module`, `partition`, `actor` (shape `person`) with labels, one with a space; its tree is a `solution` of a declared type holding a `system` of type `domain` (`system` > `container` of type `service` > `container` of type `module` > `container` of type `partition` > `component`, five ids deep, `shop.catalog.search.index.shard`), a second `service` with a `component` of type `module` (the three-deep case of the gate), a `person` of type `actor` and a component of type `actor` (a leaf of another kind drawn as a person), relationships between leaves of both branches, a technology environment hosting two of the applications, and the saved views `detailed`, `deep`, `overview` and an application `map` (folded and opened). Ids and labels are invented. The base jar of `scripts/byte-identity.sh` refuses a container under a container and the script walks every `.archicode.yaml` under `src`, so the walked `twin/.archicode.yaml` and the typed `typed.archicode.yaml` read the tree three deep only (`manifests/`), and the containers under containers (the five-deep chain) are in `manifests-deep/` of each folder, read through `typed-deep.archicode.yaml` and `twin-deep.archicode.yaml`, which the script does not walk and the tests copy as `.archicode.yaml` (CON-8, ASM-6).
  - Rationale: criterion 1 asks for the four viewpoints on a three-deep tree; the five-deep chain proves DEC-2; the twin is the byte-for-byte reference of the drawing; the shipped-files rule asks that both tools load every file in a test.
  - Alternatives considered: extending the technology fixture (its test pins run 0235's outputs); generating the twin in the test (the twin would not be a shipped, walked file).
  - Tradeoffs: two folders to keep alike; one test (IMP-8) checks that they differ only by `type` and `node-types`.
  - Linked PRD IDs: R-1, R-2, R-3, R-4.

The sentences that change (the contract; the exact text is the cases file's): in every sentence that lists what a container holds, `component` becomes `component, container`, as `Nesting.kindsHeldBy` sorts them: ``unknown kind `system` under `shop.web` (known: component, container) at `header.kind` ``. The sentences of the Move dialog that said a container cannot go under a container no longer exist for that pair; a container under a component is still refused, with the sentence of today.

# Repository Impact

- IMP-1 — The nesting rule
  - Path(s): `src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java` (`@JsonSubTypes` gains `Container`), `Container.java` (`implements ... ContainerElement`).
  - Change type: schema-affecting (what a container may hold).
  - Why impacted: DEC-2.
  - Linked PRD IDs: R-4, R-10.
  - Risks / notes: no new Jackson property, no new class; `MapperFactory` already registers `ContainerElement` for the no-array reader; the Jackson merge of two `@JsonTypeInfo` is ASM-4.
- IMP-2 — The class tests
  - Path(s): `src/main/java/io/morin/archicode/viewpoint/Item.java` (`Kind.from`), `workspace/NodeTypes.java` (`kindName`, `effectiveType` calls it).
  - Change type: modify; outputs unchanged.
  - Why impacted: DEC-3, R-5; the two counts of the wave's greps fall to 0.
  - Linked PRD IDs: R-5.
  - Risks / notes: `ItemKindTest` keeps its seven assertions and its stranger (an anonymous class: its simple name is empty, so the lookup finds none and the exception is the same).
- IMP-3 — The shared cases
  - Path(s): `src/test/javascript/viewpoint-kernel/layer-checks-cases.json` (20 sentences name ``(known: component)`` for a container holder, all become ``(known: component, container)``; new cases: a `container` under a `container` by `header.parent`, plain and layered, loads in both tools; a `system` under a container is still refused), `src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java` (2 sentences), read by `layer-checks.test.js`.
  - Change type: modify, additive.
  - Why impacted: CON-1, DEC-2.
  - Linked PRD IDs: R-4, R-6.
  - Risks / notes: a mechanical edit of the text of a sentence, the same in both tools; no other sentence of the file moves.
- IMP-4 — The generated documents and goldens
  - Path(s): `src/test/resources/guide/golden.md` (the container's `holds component` and ``each with `kind` (one of component)``), `src/test/resources/schemas/manifest.schema.json` (container's `holds`, the union in the `type` of the items of `elements`), `src/doc/README.adoc` (the sentence "a container holds components" and the sample error line under it, which is run by the manual's tests).
  - Change type: modify.
  - Why impacted: they print what `Nesting` says.
  - Linked PRD IDs: R-4, R-6.
  - Risks / notes: `query schemas workspace` and its golden do not move (CON-9); the guide keeps its 30 KB budget (`GuideTest`); `GuideCorpusTest` and `ManifestSchemaCorpusTest` read the shipped files against the schema.
- IMP-5 — The page's mirror and its pinned moves
  - Path(s): `src/main/editor/core/read-schema.js` (DEC-7), `src/test/javascript/viewpoint-kernel/move-elsewhere.test.js` (line 756) and `move-editor.test.js` (line 821), which pin ``A container cannot be put under ... which holds component only`` for a container holder: they now use a component as the holder (``a component that holds nothing``) and gain a case that a container under a container moves.
  - Change type: modify.
  - Why impacted: DEC-7; `EditorReadSchemaTest` (6 tests) compares the table with `@JsonSubTypes`.
  - Linked PRD IDs: R-7.
  - Risks / notes: other editor tests may build a container under a container to prove a refusal; the plan runs `npm run test:unit` first after the change and treats a red test as a sentence to move with its reason, never as a test to delete. `layers.json`, `names.json` and `java-names.json` do not change.
- IMP-6 — Tests and fixtures
  - Path(s): `src/test/resources/application-typed/{typed,twin}/**` (DEC-8); `ApplicationTypedNodesTest.java` (`src/test/java/io/morin/archicode/cli/`: `query graph` lists the types and the five ids; `views generate`, `query views` exit 0; for every generated file the boxes and links of the typed folder equal the twin's; the titles, the stereotypes, the brackets and the shape in the `.puml` of the typed folder; `detailed` and `deep` select the references the depth of the path says, five-deep chain included; the `map`, folded and opened, draws the same boxes and links as the twin; the person-shaped leaf of a component is drawn as a person); `application-typed-nodes.test.js` (the page opens both folders over the embedded kernel: the same boxes and links, the brackets, `data-type`, `data-shape`); a layered case that `SET`s `type` on an application element and a fold case with a container under a container (`fold-cases.json`, read by `PlateauFoldServiceTest` and `fold-workspace.test.js`); a test that the twin and the typed folder differ only by `type` and `node-types`; an `ItemKindTest` case for the seven kinds read through `kindName`; a `LikeC4MapperTest` case for DEC-5; a test that a component under a component is still refused with the sentence of today.
  - Change type: additive.
  - Why impacted: the gate and the shipped-files rule.
  - Linked PRD IDs: R-1 to R-4, R-9.
  - Risks / notes: `expected-boxes.json` is not extended (it names saved views of shipped workspaces); the typed boxes are compared with the twin's, not with a golden.
- IMP-7 — The model of ArchiCode
  - Path(s): `docs/architecture/**` (read, not edited unless the tests say).
  - Change type: none expected.
  - Why impacted: criterion 3 asks that `docs/architecture` loads and `ArchitectureDriftTest` and `ArchitectureImpactTest` pass.
  - Linked PRD IDs: R-6.
  - Risks / notes: no class is added or removed and no `tags.path` moves, so `impact-questions.json` stays as it is (Q-2).
- IMP-8 — Importers
  - Path(s): `src/main/java/io/morin/archicode/importer/**` (not edited), `src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java` (the DEC-5 case).
  - Change type: none in the main code.
  - Why impacted: DEC-5.
  - Linked PRD IDs: R-9.
  - Risks / notes: `likec4-expected-report.txt` and `likec4-expected/` do not change; the test says so.
- IMP-9 — Native image
  - Path(s): `src/main/resources/META-INF/native-image/**` (not edited).
  - Change type: none expected.
  - Why impacted: R-14; CON-6.
  - Linked PRD IDs: R-14.
  - Risks / notes: no class is added; `NativeReflectionConfigTest` runs in `./mvnw verify`; the Native job runs on CI only.
- IMP-10 — Folder notes
  - Path(s): `src/main/java/io/morin/archicode/CLAUDE.md` (what a container holds, in the lines on the importer and the schema), `src/main/java/io/morin/archicode/workspace/CLAUDE.md` (the nesting rule and `kindName`), `src/main/java/io/morin/archicode/viewpoint/CLAUDE.md` (`Item.Kind` is read from the class name), `src/main/editor/CLAUDE.md` (the mirror's `ContainerElement`).
  - Change type: modify.
  - Why impacted: the repository rule that the notes say what is true now, with no wave, run or date.
  - Linked PRD IDs: R-4.
  - Risks / notes: none.

# Canonical Impact

Not applicable — no canonical registers declared (`docs/` has no `CLAUDE.md` and no `adr`, `arc` or `dom` register). The model of ArchiCode in `docs/architecture` is W-6's: this run adds no class, no part and no path, and removes none, so `ArchitectureDriftTest` (layer order of `layers.json`, `tags.path`) and `ArchitectureImpactTest` (`impact-questions.json`) have nothing new to read.

# Data Model and Contracts

- CTR-1 — What a container holds
  - Current contract: `ContainerElement` is `component`; a `container` under a container is ``unknown kind `container` under `x` (known: component)``; `query schemas manifest` says `holds: [component]` for the kind `container` and a union of `#/nested/component` for its `elements`; `READ_SCHEMA.kinds.ContainerElement` is `{ component }`.
  - Proposed contract: `component` and `container`, in that order (alphabetical); the sentences, the schema, the guide and the mirror say it; a `component` still holds nothing. No depth is checked.
  - Affected files: IMP-1, IMP-3, IMP-4, IMP-5.
  - Migration or compatibility notes: every existing file stays valid (the rule only widens); an author who wrote a refused container under a container gets a loaded workspace; a tool that reads `query schemas manifest` sees one more kind in `holds`.
  - Linked PRD IDs: R-4, R-10.
- CTR-2 — `Item.Kind.from` and `NodeTypes.kindName`
  - Current contract: `Kind.from(Element)` tests seven classes and throws `ArchiCodeException("unable to find a matching for", element)` for others.
  - Proposed contract: `NodeTypes.kindName(Element)` is the lower-cased simple name of the class; `Kind.from` is the value of that name, the same exception for none. Internal; no file format.
  - Affected files: IMP-2.
  - Migration or compatibility notes: the seven values, their labels and their order are unchanged.
  - Linked PRD IDs: R-5.
- CTR-3 — What a drawn box says
  - Current contract: run 0235 CTR-3.
  - Proposed contract: unchanged; it now holds for the application layer by a test.
  - Affected files: IMP-6.
  - Migration or compatibility notes: none.
  - Linked PRD IDs: R-2, R-3.

# Interfaces and Behavior

- IF-1 — Command line: a `container` is accepted under a `container` in a manifest (`elements`, `header.parent`), with and without plateaus; `query graph` lists the chain with each `type`; `views generate` draws it with the look of each type in the four viewpoints; `query schemas manifest` and `archicode guide` list `component, container` for what a container holds. A `system` or a `person` under a container, and anything under a component, are the refusals of today, with the container's list changed in the sentence.
- IF-2 — Editor: the page opens the application fixture, shows the chain on the pages of the application layer with the brackets of the types, and offers a `container` as a child of a container in the create forms and the Move dialog (the mirror); the Type field and the navigation by declared type are W-5.
- IF-3 — Importers: unchanged, but a LikeC4 `container` under a `container` is written (DEC-5).

# Flows and Processing Logic

- FLOW-1 — Draw a typed application tree with the command line
  - Trigger: `archicode views generate` (or `query graph`, `query views`) on the typed fixture.
  - Steps: read the workspace file (`node-types`) and the manifests (`kind`, `type`, `elements`) -> Jackson reads each element by `kind`, a container under a container by `ContainerElement` -> index the layers (generic walk) -> tell the label and shape sentences, then the type sentences (a `holds` is checked on the reference's parent, at any depth) -> build the kernel's graph (`parent` for every `Parent`, `kind` by `Kind.from`) -> the kernel selects items by references and path depth, as for the twin -> `createItems` sets each item's kind and look -> the renderers write stereotype, bracket and shape -> the titles of generated views say the label.
  - Branches / failure paths: an element under a component is the refusal of today; a type held by a holder that does not hold it is one `error:` line (run 0234); an undeclared type is a warning and the word as written is drawn; a stranger element ends in the `ArchiCodeException` of `Kind.from`.
  - Final output / rendered result: `.puml` files whose boxes, links and order are those of the twin, with the look of each type.
  - Linked PRD IDs: R-1 to R-4.
- FLOW-2 — Load a container under a container by `header.parent`
  - Trigger: a manifest `kind: archicode.morin.io/container` with `header.parent: shop.catalog` where `shop.catalog` is a container, in a workspace with or without plateaus.
  - Steps: `ManifestParser` reads the manifest -> `ElementIndexFactory.holds(parent, element)` reads `Nesting.holds` -> the element is added to the parent's `elements` and the ancestors are re-indexed.
  - Branches / failure paths: a kind the container cannot hold is ``unknown kind `x` under `shop.catalog` (known: component, container)``; a top-level container in a workspace with plateaus is the `top-level kind` sentence of today.
  - Final output / rendered result: the element at `shop.catalog.<id>` in the graph.
  - Linked PRD IDs: R-4, R-6.

# Reliability, Performance, and Scalability

No work is added at run time: the kind is a string and a lookup in a seven-value enum per item, instead of up to seven class tests. The sentences stay sorted. The depth is not limited, so a very deep tree costs what a wide one costs (the walks are recursive over the same set structures).

# Security and Privacy

None material. A type name and a label are workspace text, written as before (escaped by the existing paths, stereotype cleaned of characters outside `[A-Za-z0-9_-]`, run 0235 DEC-4); no new input, file or network use.

# Observability and Verification

- New: `ApplicationTypedNodesTest.java` and `application-typed-nodes.test.js`, the cases and fold cases of IMP-3 and IMP-6, the twin-differs-only-by-type test, the `ItemKindTest` and `LikeC4MapperTest` cases.
- Must stay green: `ItemKindTest` (seven assertions and the stranger), `ViewpointFixtures`-based tests, `StableOrderTest`, `OrderTest`, `TechnologyTypedNodesTest`, `TechnologyMapTest`, `NodeTypesFixtureTest`, `ManifestRoundTripCorpusTest`, `ManifestSchemaTest`, `ManifestSchemaCorpusTest`, `GuideTest`, `GuideCorpusTest`, `GetSchemasQueryTest`, `EditorReadSchemaTest`, `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`, `LayerLoaderTest`, `PlateauFoldServiceTest`, `CommandReferenceTest`.
- Order of work (RISK-1, ASM-6): the first test is on the unchanged code (ASM-2: the fixture loads and draws as the twin does); then DEC-2 alone, then `scripts/byte-identity.sh` before any pinned sentence is edited, to see whether a shipped workspace moves; then the sentences, goldens and tests of IMP-3 to IMP-5.
- Commands (JDK 25, CON-10): `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage` (the floor of `scripts/editor-coverage-floor.json` does not fall), `npm run format:check`, `npm run lint`, `npm run editor:check`, `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, `grep -rnE "instanceof (Solution|Container|Component|Person|System)\b" src/main/java | wc -l` printing 0 and `grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l` printing at most 3 (target 0).
- Not proved here: the render of the shapes by PlantUML and the look of the page's CSS shapes (text and attributes are compared); the Native job; a person drawn by the page.

# Deployment and Rollout

Code-only. For a workspace that writes no `type` and declares no type, nothing changes except what the widened rule says: more is accepted, nothing that loaded is refused, and the sentences that list what a container holds name one more kind. The outputs of the compared commands are byte for byte the same (the script), `query schemas manifest`, `archicode guide` and the manual's two lines change on purpose with their goldens. Rollback is a revert of the run's commit; the widening alone is one annotation and one line of the mirror. This is guidance only and gives no permission to release.

# Risks and Tradeoffs

- RISK-1: a shipped workspace or a fixture the script walks has an element under a container that the container refuses, so the sentence of its error moves and the script needs an exception, which the wave forbids (CON-2). Mitigation: ASM-6 says why it is unlikely (a refused element is an error for a file that ships); the script runs right after DEC-2; if it fails, the run stops, DEC-2 is withdrawn, and the depth is left to W-6 (Q-1) with the rest of the run unchanged (DEC-3, DEC-4, the fixture on three levels, the tests).
- RISK-2: the two tools drift on the new rule or on a sentence. Mitigation: one cases file for both (CON-1), `EditorReadSchemaTest`, and `java-names.json` unchanged.
- RISK-3: an importer output changes for an input that nests a container in a container (DEC-5). Mitigation: the report of the shipped LikeC4 model is pinned and unchanged; the case is a named test; the manual's importer line says what the nesting is read from.
- RISK-4: Jackson reads `container` from two interfaces differently from one (ASM-4). Mitigation: the first test of DEC-2 and the round-trip corpus; `System` is the precedent in the same package.
- RISK-5: the page's other tests pin a container as a leaf of its kind (the two found are IMP-5). Mitigation: `npm run test:unit` before the sentences are edited; a red test is read, not deleted.
- RISK-6: depth is unbounded, so a cycle of types is possible in a `holds` (`a` holds `b`, `b` holds `a`); the wave excludes a rule on it. Mitigation: none needed, a tree is finite and `holds` checks one level.
- RISK-7: the kinds of a deep tree (`container` at every level) read oddly in the files and in `query graph`. Mitigation: the `type` is shown first by the drawing; W-6 is the run that removes the plumbing words.

# Open Questions

None. The questions this design raised are resolved below; Q-1 stays reversible.

# Resolved Questions

- Q-1 (resolved, a tradeoff judged by the run, reversible): the wave's Purpose says "as deep as they like", W-4's focus says "as deep as the author likes", and its exit evidence and gate say a tree three deep. Decision: the depth is delivered here (DEC-2), by the one widening that moves no element's `parent` flag. Evidence: a tree three deep already loads and draws (ASM-2), so the gate alone would make W-4 a run of tests; `Nesting` reads the table of types only in W-6, so no other run is the place of the depth; the churn of the widening is listed and mechanical (IMP-3 to IMP-5); the script is the arbiter (RISK-1) and the fallback leaves the three-deep criterion met.
- Q-2 (resolved): the wave's gate says `impact-questions.json` changes "only where a removed class is named". No class is removed here (the seven classes of the P3 gate are W-6's), so the file does not change; IMP-7 says what is read.
- Q-3 (resolved): the wave's risk says W-4 rewrites the `top-level kind` sentence once. Under DEC-1 the top of the layer is unchanged and `Nesting.holdsAtTheTop` and its sentences are true as they stand, so it rewrites none (as run 0235 Q-2).
- Q-4 (resolved): the run's `delegation_reason` says it reshapes the application model read by about 270 shipped files. It does not reshape it: one interface names one more kind (DEC-2) and the classes, the reader and the files stay (the importers: DEC-5). The run is still hard to judge, since one byte of output is the proof and a sentence of two tools is the contract.
- Q-5 (resolved): `query schemas manifest` changes while the wave says no output of a shipped workspace changes. It is not an output of a workspace and the script does not compare it (CON-2); run 0234 changed the same command on purpose (`type` joined the element keys); its golden is IMP-4.

# Deferred Work

- DEF-1: the built-in person drawn in the page (a new mark on every shipped person, once the released page is no longer the reference).
- DEF-2: the declared shape of an opened box (run 0235 DEF-2).
- DEF-3: the `layer` of a type used as a check (a technology type written on an application element, run 0234 DEF-1).
- DEF-4: the Type field, the abbreviations of the trees and the navigation order for the application layer (W-5); one class of node, `Nesting` read from the table of types, the plumbing kinds of a deep tree, the manual's and the guide's account of the types and the model of ArchiCode (W-6).
- DEF-5: the type in the plateau comparison and the matrix (run 0234 DEF-5, needs the kernel).

# File Placement and Frontmatter

Saved as `docs/wav/wav-036-free-node-types/run/run-0237-application-typed-nodes/tdd-0237-application-typed-nodes.md`, the place and the keys of the TDDs of earlier runs of this repository (`title`, `type: tdd`, `status`, `run`, `wave`, `owner`, `date`, `related`).
