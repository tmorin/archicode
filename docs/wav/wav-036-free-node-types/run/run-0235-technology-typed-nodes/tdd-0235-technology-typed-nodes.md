---
title: Typed nodes in the technology layer
type: tdd
status: draft
run: 0235
wave: 036
owner: tmorin
date: 2026-11-26
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md
---

# Typed nodes in the technology layer

# Summary

Run 0235 (wave 036, W-2) makes the technology layer draw and carry the types that run 0234 reads. A node written `kind: node` with `type: cluster` (a type declared in `settings.node-types`, or a free word) is listed by `query graph` with its type, is named and drawn by the label and the shape of its type in the views of the command line (`overview`, `detailed`, `deep`, `map`) and in the editor, and gives the same links, the same boxes and the same derived dependencies as the same tree written with the built-in kind. The run also takes the technology layer's reading of `applications` and `uses` out of the class tests (`instanceof Node`, `instanceof Environment`, `instanceof Technology`), so that the count of the wave's gate drops from 13.

The element classes (`Environment`, `Node`, `Technology`), the Jackson discriminant `kind`, the Rust kernel and its contract number are not changed: the wave's reading of the code (research below, Current State) is that the layer already nests nodes as deep as one likes and that the kernel reads references, `applications` and `uses` and nothing of the kind. What was missing is the drawing, the naming, the shape and the capability tests. One class of node under both layers is W-6.

# Scope

In scope: the label, the stereotype and the shape that an element's type gives in the PlantUML of the command line (all four viewpoints, both layers, since the renderers do not tell the layers apart) and in the boxes of the page; the fourth sentence about types (an unknown `shape`), the rule that resolves a type to what is drawn (one function, one cases file, a mirror in the page); the capability interfaces that replace the class tests; the technology fixture of the wave and its twin written with built-in kinds; the folder `CLAUDE.md` lines.

Out of scope: a free type at the top of the technology layer, `uses` on a node, `applications` on an environment (DEC-1, DEC-2, DEF-1); the editor forms and the navigation by type (W-3); the application layer's tests and nesting (W-4, W-5); the shape of an opened (composite) box (DEC-5, DEF-2); a `type` column in the plateau matrix and the gap reports; any change of the Rust kernel; the manual and `archicode guide` (W-6).

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the clauses of the wave manifest, taken as sourced from `docs/wav/wav-036-free-node-types/wav-036-free-node-types.md` and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | Phase P1 gate, criterion 3, first part: a technology node of a free type nested in a node of another free type, in an environment, loads and appears in `query graph` with its type | addressed (FLOW-1); loads and lists already, pinned by a test |
| R-2 | Criterion 3, second part: the Map of the technology layer draws it with the label and the shape of its type | addressed (DEC-3, DEC-4, DEC-5, DEC-8) |
| R-3 | Criterion 3, third part: the applications it hosts and the `uses` scope of its environment give the same derived dependencies as the same tree with `kind: node` (a test compares the two outputs) | addressed (DEC-7) |
| R-4 | Criterion 4: `detailed` and `deep` name each node by the label of its type and select the same elements as the built-in tree | addressed (DEC-4, IMP-6) |
| R-5 | Criterion 5: `grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java \| wc -l` prints at most 3 (13 at commit d1894e9) | addressed (DEC-2, IMP-2); target 2 |
| R-6 | Criterion 6 and the first non-goal: `scripts/byte-identity.sh` exits 0 with the stdout-changes and exceptions files unchanged; `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint` exit 0 | addressed (Observability and Verification) |
| R-7 | Criterion 7: the editor opens the technology fixture and shows its environments, nodes and free types on the page Environments; creates, renames, moves and deletes a node of a free type | partly: W-2 draws and shows (DEC-8); the four edits are W-3 |
| R-8 | Open question 5: `uses` on any technology node or on a node of a declared type, default "on any node of the technology layer" | decided otherwise, with the evidence: DEC-2, Q-1 (resolved) |
| R-9 | Open question 4: an application deployed by holding its place instead of `applications` | decided by the wave: no, the references stay (nothing here) |
| R-10 | Risk "Plateaus": W-2 rewrites the `top-level kind` sentence once | not needed under DEC-1; Q-2 |
| R-11 | Risk "Byte identity" and "Native image" of the wave | addressed (DEC-6, IMP-9, RISK-1, RISK-4) |

# Technical Goals

- TG-1: an element's type decides its label, its stereotype and its shape in every drawing of both tools, through one rule pinned by one cases file (R-2, R-4).
- TG-2: a typed tree and the same tree of built-in kinds give the same boxes, links, deployments and derived dependencies (R-1, R-3).
- TG-3: the technology layer's `applications` and `uses` are read through capabilities of the element, not through its class (R-5).
- TG-4: nothing a shipped workspace prints or saves changes by a byte (R-6).

# Non-Goals

- No new key on an element and no new key on the settings (R-6: `unknown key` sentences and the manifest schema stay as W-1 left them).
- No change of the Rust kernel, of `CONTRACT_VERSION` or of what any viewpoint selects.
- No rule on the depth of nesting; `holds` stays W-1's one level.
- No drawing of a type in a plateau comparison beyond what the drawing already does for any box (the comparison does not read `type`, W-1 DEF-5).

# Assumptions

- ASM-1: the kernel is blind to the kind. Researched: `lib.rs` reads `reference`, `parent`, `applications`, `uses` and `relationships` of an element (`hosts_of_applications` reads every element; the environment of a node is the first segment of its reference, `environment_of`); `kind` is read by `compare` only. Validate: a Java and a node test draw the typed fixture and its twin and compare boxes and links (DEC-7).
- ASM-2: `query graph` already writes the `type` of an element (a getter of `AbstractElement`, `NON_EMPTY` mapper), so R-1 needs a test, not code. Validate: the first test of the plan, before any change; if it fails, `GetGraphQuery.ElementEntry` is changed and the plan says so.
- ASM-3: the shape keywords of the atomic box are the five of `RenderingShape` (`database`, `node`, `person`, `queue`, `rectangle`), which the tag `rendering-shape` already writes into PlantUML for an atomic box, so none is new to the PlantUML the project renders. Validate: no PlantUML is rendered in the tests (they compare text); the shapes are the ones of the existing tag cases.
- ASM-4: a plateau that patches `type` (`SET` on the field) loads, and `plateau fold` carries the key (the fold rewrites manifests as JSON, `FoldRewrite`; the kernel's `REMOVE` and `SET` refuse only `id`, `parent`, `elements` and `kind`). Validate: a layered case and a fold case (IMP-8).
- ASM-5: the renderers do not tell the layers apart, so a `type` on an application element is drawn the same way from this run on. W-4 tests it; this run tests the technology layer and one application element once, to pin the sharing (IMP-8).

# Constraints

- CON-1: the root rule: the two tools say the same things from one cases file under `src/test/javascript/viewpoint-kernel/`; a change of a rule is a change of the cases file (the label and the shape resolution, the fourth sentence).
- CON-2: `scripts/byte-identity.sh` and the three files `scripts/byte-identity-exceptions.txt`, `-stdout-changes.txt` and `-new-files.txt` stay unchanged by the wave (the wave's first non-goal); a run that needs an exception stops and asks.
- CON-3: a field added to `AbstractElement` or to `Item` must stay out of `equals` and `hashCode`, since the order of some outputs follows the hash (the lesson of run 0234, wave progress log: `type` reordered 15 cases of the script until it was excluded).
- CON-4: the editor page is opened from `file://`; a name that crosses to Java is in `src/main/editor/java-names.json`, a new top-level name in `names.json`; the layer order of `layers.json` is compared with the model of ArchiCode by `ArchitectureDriftTest`.
- CON-5: PMD is the analysis, no `// NOPMD`; Lombok and Jackson conventions of the folder `CLAUDE.md`.
- CON-6: every new class of the model is registered for reflection: `NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection` flagged `NodeTypes`, `NodeTypes$Found` and `NodeTypes$Problems` in run 0234.
- CON-7: no tag, no release; nothing of the author's real workspace in a fixture or a document.
- CON-8: a fixture that declares `node-types` is not named `.archicode.yaml` (the base jar of the byte-identity script refuses the key; W-1 DEC-9 and the `ShippedFilesTest` walk).

# Current State

- The model: `Technology` holds `TechnologyElement` (the kind `environment`); `Environment` holds `EnvironmentElement` and has `uses`; `Node` is an `EnvironmentElement` and a `NodeElement`, holds `NodeElement` (itself, so nesting has no depth limit) and has `applications`. Jackson picks the class from `kind`. `AbstractElement.type` (W-1) is optional, excluded from the hash, and read by `NodeTypes.effectiveType` (the type, else the lower-cased simple name of the class).
- The load: a node with a `type` loads today; `NodeTypes.problems` warns for an undeclared type (only when the workspace declares one) and refuses a holder that does not hold it.
- The drawing of the command line: `Item.Kind` (an enum of seven, set by `Kind.from(element)`, which tests the classes) gives the stereotype word (`ItemRenderer`: `<<node>> <<atomic>>`), the bracket of the box (`PlantumlUtilities.generateQualifiers`: `[node: qualifiers]`), the default shape (`RenderingShape.getDefault(item)`: person for the kind person, else rectangle; the atomic renderer lets the tag `rendering-shape` override it; the composite renderer always draws `rectangle`) and, through `Kind.getLabel()` (`Node`, `Environment`), the title of every generated view (`Node - n1 - Detailed View`, in `OverviewViewpointService`, `DetailedViewpointService`, `DeepViewpointService`). The map uses the same renderers.
- The kernel's graph: `KernelGraph.of` writes `applications` for a `Node` and `uses` for an `Environment` by class test; the faceted union (`KernelViewpointFactory.unionOf`), `GetGraphQuery.buildGraph` (deployments), `DanglingReferences.find`, `Removal.heldIn` and `ElementIndexFactory` (`root instanceof Technology`, twice) test classes too. The 13 matches of the wave's grep are: `GetGraphQuery` 1, `Item.Kind.from` 2, `KernelGraph` 2, `KernelViewpointFactory` 2, `ElementIndexFactory` 2, `DanglingReferences` 2, `Removal` 2.
- The page: `indexElementRecursive` makes a record per element (`kind`, `level`, `applications`, `uses`, no `type`); a box is drawn by `diagramItemText` (`sub` is `[` + `record.kind` + qualifiers + `]`) and `diagram-layout.js` (SVG `rect`, `dg-node` group; no shape is drawn for any element, a person included); the trees abbreviate the kind in three letters (`kindAbbreviation`), the left panel orders by `NAV_KIND_ORDER`.
- The fixture of run 0234: `src/test/resources/node-types/` (`node-types.archicode.yaml`, an environment `prod` with `dc1` of type `datacentre` holding `c1` of type `cluster` holding `m1` of type `vm`, no hosted application, no `uses`, no shape).

# Proposed Design

One function resolves an element's type to what is drawn, once, in `NodeTypes` (Java) and in `model/node-types.js` (page), with a cases file between them. The renderers and the page read that result, never the kind. The class tests of the technology layer become capability tests. Nothing else of the model moves.

```plantuml
@startuml
component "workspace/NodeTypes\n(lookOf, shape check)" as NodeTypes
component "resource/element/technology\nHosting, Using" as Cap
component "viewpoint/Item\n(look)" as Item
component "viewpoint/kernel/KernelViewpointFactory\nKernelGraph" as Factory
component "rendering/plantuml\nItemRenderer, PlantumlUtilities,\nRenderingShape" as Render
component "viewpoint/*/ViewpointService\n(title label)" as Services
component "editor model/node-types.js\n(nodeTypeLookOf)" as Mirror
component "editor presentation\ndiagram-states, diagram-layout" as Page
file "node-type-look-cases.json" as Cases
file "node-type-cases.json (T09, T10)" as Sentences
NodeTypes --> Item
Factory --> NodeTypes
Factory --> Cap
Factory --> Item
Item --> Render
NodeTypes --> Services
Mirror --> Page
Cases ..> NodeTypes : NodeTypeLookCasesTest
Cases ..> Mirror : node-type-looks.test.js
Sentences ..> NodeTypes : NodeTypeCasesTest
Sentences ..> Mirror : node-types.test.js
@enduml
```

The reviewer should check that the kernel is not in the picture (nothing is sent to it that it did not read before), that the two tools meet only in the two cases files, and that the drawing code names no class of the model.

- DEC-1 — The form stays `kind` plus `type`; the layer's top stays the environment
  - Decision: a free-typed technology node is `kind: node` with `type: <name>`; an element of the top of the layer is `kind: environment`, and may carry `type` too (`type: region`). No kind is added, `kind` is not made optional, no node sits at the top of the layer.
  - Rationale: the wave states `type` beside `kind`; the shipped files and the kernel's scope rule (an environment is the first segment of a reference, `uses` is read on it) stay as they are; the criterion says "in an environment". Types refine, the kind says where an element can sit.
  - Alternatives considered: `kind` accepting any declared type (an open discriminant: a different Jackson reader, the native hints and the editor mirror all change, and every `unknown kind` sentence with them); a free root of the layer (the kernel's environment rule and `Nesting.holdsAtTheTop` change for no criterion).
  - Tradeoffs: an author who wants a `datacentre` at the top writes `kind: environment`, `type: datacentre`; a node can never be a root. W-6 is where one class of node would lift that.
  - Linked PRD IDs: R-1, R-10.
- DEC-2 — Capabilities, not classes; `uses` stays on the environment, `applications` on the node
  - Decision: two interfaces in `resource/element/technology`: `Hosting` (`Set<String> getApplications()`, implemented by `Node`) and `Using` (`Set<String> getUses()`, implemented by `Environment`). The call sites that test `Node` or `Environment` test the interface (or read a `Parent` generically for the two `Technology` tests of `ElementIndexFactory`). No new key; the getters already exist.
  - Rationale: this is what "carried by the layer" can mean without a kernel change: the kernel reads `uses` from any element but looks the scope up on the environment alone (`derived_dependencies`: `scopes.get(environment_of(from_node))`, the first segment), so a `uses` on a node would be read, validated and ignored. Reading `applications` is generic in the kernel (`hosts_of_applications`).
  - Alternatives considered: the wave's default, `uses` allowed on any technology node (needs a kernel rule, "the nearest ancestor's scope", additive to contract 5, and a new key in the Java class, the schema, the editor mirror and the negative cases: DEF-1); default methods on `Element` (Jackson would not see them as properties if named without `get`, but every application element would carry two technology words); a boolean per capability (the call sites need the sets, not a flag).
  - Tradeoffs: `Hosting` and `Using` are two names W-6 removes with the classes; `uses` on an inner node is still refused as an unknown key, with the sentence of today.
  - Linked PRD IDs: R-5, R-8.
- DEC-3 — One rule: `lookOf(settings, element)` gives `Look(name, label, bracket, shape)`
  - Decision: `NodeTypes.lookOf(Settings, Element)` and `nodeTypeLookOf(settings, record)` in the page return, for the effective type `t` of the element:
    - `name`: `t` (the stereotype word);
    - `label`: the declared `label` of `t` if `t` is declared in `settings.node-types`; else, for a built-in type, its name with the first letter upper-cased (`Node`, the word `Item.Kind.getLabel()` says today); else `t` as written;
    - `bracket`: the declared `label` if `t` is declared, else `t` (so `node` for a built-in kind: the bracket of today);
    - `shape`: the declared `shape` of `t`, lower-cased, or none.
    A built-in name that the workspace declares (`node: {label: Server}`) is a declared type: its label and shape apply (W-1 DEC-3 deferred this to this run).
  - Rationale: the stereotype is a machine word, the label the human one; every output of a workspace that declares nothing is built from `name` and the built-in labels, so it is the same bytes as before; the rule is two lines of text that both tools apply, so it gets a cases file (CON-1).
  - Alternatives considered: the bracket always carries the name (the label then appears only in the titles of generated views, and R-2 asks for the label on the drawn box); the label always carries the capitalised name (a free word shown as `Cluster` when the author wrote `cluster` is invention); building the table `NodeTypes.table` for each element (a map copy per item).
  - Tradeoffs: a declared label with spaces appears in a bracket (`[Virtual machine: x86]`); a built-in is written in lower case in its bracket and capitalised in a title, as today.
  - Linked PRD IDs: R-2, R-4.
- DEC-4 — What carries what, in the command line
  - Decision: `Item` gets an optional field `look` (`NodeTypes.Look`), set in `KernelViewpointFactory.createItems` from the element and the settings, excluded from `equals` and `hashCode` (CON-3); an item built without it (the tests build items by hand) takes `lookOf` of its kind. `ItemRenderer` writes `<<name>>` where it wrote the lower-cased kind (the word as written, with each run of characters outside `[A-Za-z0-9_-]` replaced by `-`: W-1 does not restrict the spelling of a `type` on an element, and a stereotype is PlantUML syntax), `PlantumlUtilities.generateQualifiers` writes `[bracket…]` where it wrote the kind, and the title of a generated view (`OverviewViewpointService`, `DetailedViewpointService`, `DeepViewpointService`) says the `label`. The two callers (`GenerateViewsCommand`, `GetViewsQuery`) pass the element's look; `ViewpointService.createViewBuilder` gains a parameter for it.
  - Rationale: the kind stays what it is (`Item.Kind` is the class kind, read by the matrix and the gap reports, whose output does not change); only what is shown is the type's.
  - Alternatives considered: replacing `Item.Kind` by the type (W-4 and W-6 own the enum; the matrix would change its `kind` column); looking the type up at render time from the workspace (a settings read per box).
  - Tradeoffs: a second place besides `kind` on `Item`; the field's exclusion from the hash means two items that differ only by look are equal, which cannot happen for one workspace.
  - Linked PRD IDs: R-2, R-4, R-6.
- DEC-5 — Shapes: five words, checked at the load, applied to the atomic box
  - Decision: a declared `shape` is one of `database`, `node`, `person`, `queue`, `rectangle` (the words of `RenderingShape`, any letter case). The drawn shape of an atomic box is, in this order: the tag `rendering-shape` of the element (as today), the declared shape of its type, the default of its kind (`person` for the kind person, else `rectangle`). An opened box (composite) keeps drawing `rectangle` (it already ignores the tag). An unknown word is a fourth sentence, told with the label sentences, before any element: ``the shape `x` of the type `t` of `settings.node-types` is not one of `database`, `node`, `person`, `queue`, `rectangle` ``, sorted by type; an error, exit 1, in both tools (cases T09 plain, T10 layered).
  - Rationale: today a bad word in the tag ends in `IllegalArgumentException` at render; a declared shape that did so would be a stack trace for a workspace file mistake, which the repository's rule refuses; W-1 left the value free on purpose, this run is the one that gives it meaning.
  - Alternatives considered: a silent fallback to the default (a typo hidden); validating at render (a stack trace and a half-written folder); shapes on composites (PlantUML containers do not all take braces, `person` and `queue` do not, and nothing here can render PlantUML: DEF-2).
  - Tradeoffs: a cluster that is opened loses its declared shape in the command line until DEF-2.
  - Linked PRD IDs: R-2.
- DEC-6 — Byte identity by construction
  - Decision: for an element whose type is a built-in kind that the workspace does not declare, `lookOf` returns exactly the three strings the code produces today (`name` = lower-cased kind, `label` = `Kind.getLabel()`, `bracket` = `name`, no shape), and `RenderingShape.of(item)` returns what `getDefault(item)` returned. The set of `Item` and the hash of the elements are untouched (CON-3).
  - Rationale: the wave's first non-goal; the proof is the script.
  - Alternatives considered: none; an exception is not available (CON-2).
  - Tradeoffs: the built-in `person` shape in `NodeTypes.table` (W-1) is not read by `lookOf`, which reads declared shapes only; a person is drawn as a person by the default of its kind in the command line, and not at all in the page, as today. W-4 decides the person.
  - Linked PRD IDs: R-6, R-11.
- DEC-7 — The kernel is not changed and not told the type
  - Decision: `KernelGraph` keeps writing `kind` (the class kind) for a comparison and writes no `type`; `CONTRACT_VERSION` stays 5.
  - Rationale: ASM-1; a `type` sent to `compare` would make a retyping a change (W-1 DEC-8, DEF-5) and change every comparison output; `compute` ignores fields it does not read.
  - Alternatives considered: an additive `type` field for the comparison (a kernel change nothing in the gate needs).
  - Tradeoffs: a retyping between two plateaus shows no change in `diff`.
  - Linked PRD IDs: R-3.
- DEC-8 — The page: the record carries the type, the box says the bracket and marks the shape
  - Decision: `indexElementRecursive` puts `type` (a string or null) on the record; `diagramItemText` builds `sub` with `nodeTypeLookOf(...).bracket` instead of `record.kind`; the `dg-node` group of a box gets `data-type="<name>"` and, only when the look has a shape, `data-shape="<shape>"` and the class `dg-shape-<shape>` (leaf boxes only, as in DEC-5), drawn by rules of `style.css`. A box of an element that declares no type and no shape has the same markup as before. The trees' abbreviations and the order of the navigation stay `kind` (W-3).
  - Rationale: the page draws no shape for anything today; marking a declared shape only keeps the released page's boxes as they are (the comparison with it in the node suite), and a test can pin the marks without pixels.
  - Alternatives considered: drawing the built-in person as a person in the page too (changes boxes of every workspace); the shape as a polygon in the SVG by the layout code (a bigger change of the layout and its sizes for a decoration).
  - Tradeoffs: the CSS of each shape is a decoration judged by eye on the fixture; TBD — the exact look of the five rules is the implementer's, within `style.css` and the two themes.
  - Linked PRD IDs: R-2, R-7.
- DEC-9 — Fixtures: a typed workspace and its twin
  - Decision: `src/test/resources/technology-typed/` holds `typed/` (`typed.archicode.yaml` with its `manifests/`, CON-8: declares `datacentre`, `cluster` and `vm` with labels, `holds` on the cluster, a shape on at least two types, and a type with a label that has a space) and `twin/` (a `.archicode.yaml` with its `manifests/`: the same tree with no `type` and no declaration, so the byte-identity script and `ShippedFilesTest` walk it and both tools load it). Both have two environments (the first `uses` the second), nodes three deep, applications hosted on inner nodes, relationships between applications across the environments and one application element with a `type`; ids and labels are invented.
  - Rationale: criterion 3 asks for a comparison of the two trees; the shipped-files rule asks that every shipped file is loaded by both tools in a test.
  - Alternatives considered: extending `src/test/resources/node-types/` (it has no hosting and no `uses`, and its test pins W-1's sentences); generating the twin from the typed folder in the test (the twin would not be a shipped, walked file).
  - Tradeoffs: two folders to keep alike; one test (IMP-8) checks that they differ only by the `type` and `node-types` keys.
  - Linked PRD IDs: R-1, R-3, R-4.

The sentence added (the contract; the exact text is the cases file's):

- error: ``the shape `x` of the type `t` of `settings.node-types` is not one of `database`, `node`, `person`, `queue`, `rectangle` ``.

# Repository Impact

- IMP-1 — Capabilities
  - Path(s): `src/main/java/io/morin/archicode/resource/element/technology/Hosting.java`, `Using.java` (new), `Node.java`, `Environment.java` (`implements`).
  - Change type: additive.
  - Why impacted: DEC-2.
  - Linked PRD IDs: R-5.
  - Risks / notes: no new Jackson property (the getters exist); CON-6 for the reflection list.
- IMP-2 — The class tests
  - Path(s): `cli/GetGraphQuery.java` (deployments), `viewpoint/kernel/KernelGraph.java` (`applications` and `uses`), `viewpoint/kernel/KernelViewpointFactory.java` (`unionOf`), `workspace/DanglingReferences.java`, `workspace/Removal.java` (`heldIn`), `workspace/ElementIndexFactory.java` (`create`: the two `Technology` branches become the generic walk and `root.elementType().isInstance(...)`).
  - Change type: modify; outputs unchanged.
  - Why impacted: R-5; the count goes from 13 to 2 (the two of `Item.Kind.from`, left to W-4 and W-6 with the five application tests).
  - Linked PRD IDs: R-5.
  - Risks / notes: `KernelGraph` writes the key `applications` for every `Hosting` element, an empty list included, and `uses` for every `Using` element, as it did for `Node` and `Environment`; the facet union keeps its rule (`applications` re-written for a node, filtered). A test compares the kernel's input before and after on the shipped workspaces (the existing viewpoint tests and the script).
- IMP-3 — The rule and the shape sentence
  - Path(s): `workspace/NodeTypes.java` (`Look`, `lookOf`, `SHAPES`, the shape problems added to `labelProblems`' caller), `workspace/WorkspaceFactory.java` and `workspace/LayerLoader.java` (where `labelProblems` is told: the shape sentences follow the label ones).
  - Change type: additive.
  - Why impacted: DEC-3, DEC-5.
  - Linked PRD IDs: R-2.
  - Risks / notes: the shape check runs only when types are declared, like the label check; `RenderingShape` is the one list of the words (`NodeTypes` reads it, `rendering` is not a dependency of `workspace` today, so the list is a constant of `NodeTypes` and a test compares it with the enum).
- IMP-4 — The item
  - Path(s): `viewpoint/Item.java` (`look`, `@EqualsAndHashCode.Exclude`, optional), `viewpoint/kernel/KernelViewpointFactory.java` (`createItems`).
  - Change type: additive.
  - Why impacted: DEC-4.
  - Linked PRD IDs: R-2, R-6.
  - Risks / notes: `ViewpointFixtures`, `StableOrderTest` and `OrderTest` build items by hand and must still pass unchanged.
- IMP-5 — The renderers
  - Path(s): `rendering/plantuml/ItemRenderer.java`, `rendering/plantuml/PlantumlUtilities.java` (`generateQualifiers`), `rendering/RenderingShape.java` (`of(Item)`).
  - Change type: modify.
  - Why impacted: DEC-4, DEC-5.
  - Linked PRD IDs: R-2.
  - Risks / notes: composite boxes get the stereotype's bracket and no shape.
- IMP-6 — The titles
  - Path(s): `viewpoint/ViewpointService.java`, `viewpoint/overview/OverviewViewpointService.java`, `viewpoint/detailed/DetailedViewpointService.java`, `viewpoint/deep/DeepViewpointService.java`, `cli/GenerateViewsCommand.java`, `cli/GetViewsQuery.java`.
  - Change type: modify (a parameter).
  - Why impacted: R-4.
  - Linked PRD IDs: R-4.
  - Risks / notes: `query views` prints the descriptions; they change only for an element with a declared label.
- IMP-7 — The page
  - Path(s): `src/main/editor/model/node-types.js` (`nodeTypeLookOf`, the shape sentence in `nodeTypeLabelProblems`' neighbour), `model/element-index.js` (`type` on the record), `presentation/diagram-states.js` (`sub`), `presentation/diagram-layout.js` (the marks), `src/main/editor/style.css`, `names.json`, `java-names.json`.
  - Change type: additive, modify.
  - Why impacted: DEC-8, CON-1.
  - Linked PRD IDs: R-2, R-7.
  - Risks / notes: no new part, so `layers.json` is unchanged; the three letters of the trees and `NAV_KIND_ORDER` are W-3's.
- IMP-8 — Tests and fixtures
  - Path(s): `src/test/javascript/viewpoint-kernel/node-type-cases.json` (T09, T10) and a new `node-type-look-cases.json`; `NodeTypeLookCasesTest.java` and `node-type-looks.test.js`; `TechnologyTypedNodesTest.java` (the typed folder and its twin: `query graph` types and deployments, the Map's boxes and links, the derived dependencies, `detailed` and `deep` selecting the same references, the titles, the stereotype, the bracket and the shape in the `.puml`, the one typed application element) and `technology-typed-nodes.test.js` (the page: the same boxes and links over the embedded kernel, the bracket, `data-type`, `data-shape`); a layered case that `SET`s `type` and a fold case (`fold-cases.json`, read by `PlateauFoldServiceTest` and `fold-workspace.test.js`); the fixture folders of DEC-9; a test that the twin and the typed folder differ only by `type` and `node-types`; a refused-shape test, one `error:` line and no stack trace.
  - Change type: additive.
  - Why impacted: the shipped-files rule and the gate.
  - Linked PRD IDs: R-1 to R-4, R-6.
  - Risks / notes: the cases file `expected-boxes.json` is not extended (it names saved views of shipped workspaces); the typed boxes are compared with the twin's, not with a golden.
- IMP-9 — Native image
  - Path(s): `src/main/resources/META-INF/native-image/**` (`reflect-config.json`: `NodeTypes$Look`, and `Hosting` and `Using` if the test asks).
  - Change type: modify.
  - Why impacted: CON-6.
  - Linked PRD IDs: R-11.
  - Risks / notes: the Native job runs on CI only.
- IMP-10 — Folder notes
  - Path(s): `src/main/java/io/morin/archicode/viewpoint/CLAUDE.md` (the Map draws a node by the label and the shape of its type), `src/main/java/io/morin/archicode/workspace/CLAUDE.md` (the fourth sentence, `lookOf`), `src/main/java/io/morin/archicode/CLAUDE.md` if it lists the sentences, `src/main/editor/CLAUDE.md` (the look and the marks).
  - Change type: modify.
  - Why impacted: the repository rule that the notes say what is true now, with no wave, run or date.
  - Linked PRD IDs: R-2.
  - Risks / notes: none.

# Canonical Impact

Not applicable — no canonical registers declared (`docs/` has no `CLAUDE.md` and no `adr`, `arc` or `dom` register). The model of ArchiCode in `docs/architecture` is W-6's; this run adds two interfaces and a record, and `ArchitectureDriftTest` fails only on the layer order of `layers.json` and on a `tags.path` that does not exist, neither of which changes here.

# Data Model and Contracts

- CTR-1 — `settings.node-types.<type>.shape`
  - Current contract: a free word, read and kept (W-1 CTR-1).
  - Proposed contract: one of `database`, `node`, `person`, `queue`, `rectangle`, in any letter case; anything else is the sentence of DEC-5, an error told with the label sentences. Absent: no declared shape.
  - Affected files: `NodeTypes.java`, `node-types.js`, `node-type-cases.json`.
  - Migration or compatibility notes: no shipped file declares a type; an author of W-1's fixture who wrote another word now gets the sentence.
  - Linked PRD IDs: R-2.
- CTR-2 — The look of a type
  - Current contract: none; the kind decides the stereotype, the bracket, the title label and the default shape.
  - Proposed contract: DEC-3, as `{name, label, bracket, shape}`; the cases file `node-type-look-cases.json` is `{comment, cases: [{id, what, settings, element: {kind, type}, look: {name, label, bracket, shape}}]}`, with at least: a built-in kind with no declaration, a built-in kind declared, a declared free type with and without shape, an undeclared free word, a type declared while the element writes the kind of another.
  - Affected files: the file, `NodeTypeLookCasesTest.java`, `node-type-looks.test.js`.
  - Migration or compatibility notes: new files.
  - Linked PRD IDs: R-2, R-4.
- CTR-3 — What a drawn box says (`.puml` and the page)
  - Current contract: `<<kind>> <<atomic>>`, `[kind: qualifiers]`, shape by tag or kind; the page's `[kind: qualifiers]`, no shape mark.
  - Proposed contract: the same strings when the type is a built-in kind that is not declared; otherwise `<<name>> <<atomic>>`, `[bracket: qualifiers]`, the shape of DEC-5; in the page `[bracket: qualifiers]`, `data-type`, and `data-shape` with the class `dg-shape-<shape>` when a shape is declared.
  - Affected files: IMP-5, IMP-7.
  - Migration or compatibility notes: output of a workspace with no declaration is byte for byte the same (the script).
  - Linked PRD IDs: R-2, R-6.
- CTR-4 — `ViewpointService.createViewBuilder`
  - Current contract: `(reference, element, views, properties)`.
  - Proposed contract: the same with the element's `Look` as one more parameter; an internal interface, no file format.
  - Affected files: IMP-6 and the tests that call a service.
  - Migration or compatibility notes: none outside the repository.
  - Linked PRD IDs: R-4.
- CTR-5 — The page's `ElementRecord`
  - Current contract: `reference, layer, kind, level, id, name, …`.
  - Proposed contract: one more key, `type` (a string or null).
  - Affected files: `element-index.js` and the readers of a record.
  - Migration or compatibility notes: additive.
  - Linked PRD IDs: R-2.

# Interfaces and Behavior

- IF-1 — Command line: `query graph` lists a typed node with its `type` (as it does) and its deployments by the `applications` of the node; `views generate` draws the typed tree with the look of DEC-3; `query views` says the label in the descriptions of generated views. An unknown shape is one `error:` line, exit 1, nothing written. A workspace that declares no type prints what it printed.
- IF-2 — Editor: the page Environments, the Map of the technology layer and the pages of an element draw a typed box with the bracket of its type and, when its type declares a shape, the marks; the tooltip and the `aria-label` follow `sub`. No form changes (W-3). An unknown shape is told where the page tells the problems of a layer.
- IF-3 — `NodeTypes` API: `lookOf(Settings, Element)` returns a `Look`; `shapeProblems(Settings)` returns the sentences of DEC-5, sorted by type.

# Flows and Processing Logic

- FLOW-1 — Draw a typed technology tree with the command line
  - Trigger: `archicode views generate` (or `query graph`, `query views`) on the typed fixture.
  - Steps: read the workspace file (`node-types`) and the manifests (`type`) -> index the layers (generic walk) -> tell the label and shape sentences, then the type sentences (W-1) -> build the kernel's graph (`applications` of every `Hosting`, `uses` of every `Using`) -> the kernel selects items by references, as for the twin -> `createItems` sets each item's look -> the renderers write stereotype, bracket and shape -> the titles of generated views say the label.
  - Branches / failure paths: an unknown shape or a missing label ends the load with the `error:` lines (no stack trace); an undeclared type is a warning and the box is drawn with the word as written; a `rendering-shape` tag still wins on an atomic box.
  - Final output / rendered result: `.puml` files whose boxes, links and order are those of the twin, with the look of each type.
  - Linked PRD IDs: R-1 to R-4.
- FLOW-2 — Draw a typed box in the page
  - Trigger: opening the typed folder, the page Environments or a Map view.
  - Steps: read the settings and manifests -> records with `type` -> the kernel (the embedded WebAssembly) selects the items -> `diagramItemText` asks `nodeTypeLookOf` for the bracket -> the layout writes the group with `data-type` and, for a declared shape, `data-shape` and its class.
  - Branches / failure paths: no declared type: markup as before; an unknown shape: a problem of the layer, the box is drawn without a mark.
  - Final output / rendered result: the boxes and links of the twin with the brackets of the types.
  - Linked PRD IDs: R-2, R-7.

```plantuml
@startuml
start
:effective type t of the element;
if (t declared in settings.node-types?) then (yes)
  :label = declared label;
  :bracket = declared label;
  :shape = declared shape (or none);
else (no)
  if (t is a built-in kind?) then (yes)
    :label = t, first letter upper-cased;
  else (no)
    :label = t as written;
  endif
  :bracket = t;
  :shape = none;
endif
:name = t (the stereotype);
stop
@enduml
```

The reviewer should check that the no-declaration branch yields the strings of today for the seven kinds and that no branch reads the class of the element.

# Reliability, Performance, and Scalability

`lookOf` is one map lookup per item or per box; the table is not built. The sentences are sorted, so output does not depend on the order of a hash map. The capability tests replace class tests one for one, so the work done is the same.

# Security and Privacy

None material. Labels and type names are workspace text, escaped where the page writes them (the existing `escapeHtml` of the `sub` and `title` paths), and the stereotype word is cleaned of anything outside `[A-Za-z0-9_-]` (DEC-4), so a type spelled with a space or a symbol cannot break the PlantUML line; a label is only ever written as the text of a box and as an escaped title.

# Observability and Verification

- New: the cases files and their two tests (CTR-2, T09, T10), `TechnologyTypedNodesTest` and `technology-typed-nodes.test.js`, the fold and layered cases, the refused-shape test, the twin-differs-only-by-type test.
- Must stay green: `ItemKindTest`, `ViewpointFixtures`-based tests, `StableOrderTest`, `OrderTest`, `TechnologyMapTest` and `technology-map-shared.test.js` (the shipped maps are drawn as before), `GetSchemasQueryTest`, `EditorReadSchemaTest`, `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`, `FoldTest`, `GuideTest`, `ManifestRoundTripCorpusTest`.
- Commands: `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage` (the floor of `scripts/editor-coverage-floor.json` does not fall), `npm run format:check`, `npm run lint`, `npm run editor:check`, `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, and `grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l` printing at most 3 (target 2). The script is run before the final check (lesson of run 0234).
- Not proved here: the render of the five shapes by PlantUML and the look of the CSS shapes (text and attributes are compared); the Native job.

# Deployment and Rollout

Code-only and additive: nothing changes for a workspace that writes no `type` and declares no type, the only new refusal is an unknown `shape` in a block that no shipped file has. Backward compatible. Rollback is a revert of the run's commit. The Native job of CI proves the reflection entries; the script proves the outputs. This is guidance only and gives no permission to release.

# Risks and Tradeoffs

- RISK-1: an output of a shipped workspace changes (a hash, a string). Mitigation: DEC-6, CON-3, the script before the final check, the tests that build items by hand stay unchanged.
- RISK-2: the two tools drift on a label, a bracket or a shape. Mitigation: `node-type-look-cases.json` and T09, T10, `java-names.json`.
- RISK-3: the page's shape decoration is judged by eye; a regression in its CSS is not caught by the node suite. Mitigation: the marks are pinned, and a box of a workspace that declares no shape has the markup of the released page (the node suite's comparison with it).
- RISK-4: a new class of the model is missing from `reflect-config.json` (it happened in run 0234). Mitigation: IMP-9, the test runs in `./mvnw verify`.
- RISK-5: a `type` on an application element is drawn from this run on (ASM-5) with only one test here. Mitigation: that one test, and W-4's.
- RISK-6: the wave's text and this design differ on three points (DEC-1, DEC-2, Q-2); the author may want the wave's default for `uses`. Mitigation: Q-1 records the evidence and the cost, and DEF-1 has its design, so the author can reverse the choice without redoing the analysis.
- RISK-7: the generic walk in `ElementIndexFactory` also covers the application branches. Mitigation: they were identical code; `ElementIndexFactory` tests and the script cover them.

# Open Questions

None. The one question this design raised (Q-1) is resolved below; it stays reversible through DEF-1.

# Resolved Questions

- Q-1 (resolved, a tradeoff judged by the run, reversible): the wave's open question 5 proposed `uses` on any node of the technology layer as a default, not as a decision (the wave says each of its open questions has a proposed default and none blocks). Decision: `uses` stays on the environment (DEC-2). Evidence: in `lib.rs` `derived_dependencies` builds `scopes` from every element that has `uses`, but looks one up with `scopes.get(environment_of(from_node))`, the first segment of the reference, so a `uses` on an inner node would be validated and then never read; making it count needs a kernel rule (the nearest ancestor that has a scope) and a new key on `Node` (class, schema, mirror, negative cases). The wave's own non-goal allows a kernel change only when a run proves it needs one, and criterion 3 (the same derived dependencies as the twin tree) is met with the `uses` of the environment, so nothing proves it. Cost of the choice: an author cannot narrow the scope of one inner node; `uses` on a node is still refused as an unknown key. If the author wants the default, DEF-1 is the run and the wave's criterion text is unchanged. No blocker.
- Q-2 (resolved): the wave's risk says W-2 rewrites the `top-level kind` sentence once. Under DEC-1 the top of the technology layer still holds only an environment, and `Nesting.holdsAtTheTop`, `kindsHeldAtTheTop` and their sentences are true as they stand, so W-2 rewrites none; W-4 owns the rewrite if the application layer's top changes.
- Q-3 (resolved): the wave's `delegation_reason` says the run reshapes the model of the technology layer. It does not (DEC-1, DEC-2): the classes and the Jackson reader stay, and the evidence is the kernel's blindness to the kind (ASM-1) and the layer's existing unlimited nesting (`Node` holds `NodeElement`, which `Node` implements). The run is still hard to judge, since one byte of output is the proof; the reading of 105 shipped files is unchanged.
- Q-4 (resolved): whether a built-in name declared in the block applies. Yes (DEC-3): W-1 DEC-3 accepted and ignored it for one run, this run uses it.
- Q-5 (resolved): composite boxes and shapes. Not in this run (DEC-5, DEF-2).

# Deferred Work

- DEF-1: `uses` on any technology element, with a kernel rule for the nearest scope (Q-1).
- DEF-2: the declared shape of an opened box, in PlantUML and in the page (which shapes PlantUML nests).
- DEF-3: the type in the plateau matrix, the gap reports and the comparison (W-1 DEF-5, needs the kernel).
- DEF-4: the navigation, the abbreviations of the trees and the forms by type (W-3); the application layer (W-4, W-5); one class of node and removing `Hosting` and `Using` (W-6).
- DEF-5: the person drawn in the page by its shape (W-4).

# File Placement and Frontmatter

Saved as `docs/wav/wav-036-free-node-types/run/run-0235-technology-typed-nodes/tdd-0235-technology-typed-nodes.md`, the place and the keys of the TDDs of earlier runs of this repository (`title`, `type: tdd`, `status`, `run`, `wave`, `owner`, `date`, `related`).
