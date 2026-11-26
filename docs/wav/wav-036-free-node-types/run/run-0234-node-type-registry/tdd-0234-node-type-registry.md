---
title: Declared node types in the workspace file
type: tdd
status: draft
run: 0234
wave: 036
owner: tmorin
date: 2026-11-25
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-035-maven-builds-kernel-and-page-likec4-import/run/run-0233-likec4-json-import/tdd-0233-likec4-json-import.md
---

# Declared node types in the workspace file

# Summary

Run 0234 (wave 036, W-1) adds the registry of node types. `.archicode.yaml` may declare `settings.node-types`, a map from a type name to `{label, shape, holds, layer}`; an element manifest may carry `type: <name>` in its content, beside `header.kind`. The seven kinds that exist today are the built-in types, always declared, so a file that writes none of the new words reads, renders and saves as before.

Three sentences about types are told, the same in the command line and in the editor, from one JSON cases file: a warning for a type that is not declared (only when the workspace declares at least one), an error for a node held by a type that does not hold it, and an error for a declared type with no label. The run changes the reading and the checking only. The Java classes of the elements, the Jackson discriminant `kind`, the rendering and the Rust kernel keep their present shape: the free nesting, the drawing by type and the editor forms belong to W-2 to W-6.

# Scope

In scope: the settings block and its reader (Java and editor), the `type` key of an element, the built-in table, the three sentences, the shared cases file read by a Java test and a node test, a fixture of `src/test/resources` that declares types, and the folder `CLAUDE.md` lines that state the rules.

Out of scope: nesting a node under a kind that Jackson refuses today (W-2 for the technology layer, W-4 for the application layer), drawing a node with the label or the shape of its type (W-2, W-4), creating a node of a free type in the editor (W-3, W-5), removing the duplicated tables (W-6), the manual and `archicode guide` (W-6), any change of the Rust kernel.

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the ones the wave states, taken as sourced from `docs/wav/wav-036-free-node-types/wav-036-free-node-types.md` and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | Phase P1 gate, criterion 1: `settings.node-types` accepted; a workspace that declares a type with a label, a shape and `holds` loads with `views generate`, `query graph` and `query views` exiting 0 on a fixture W-1 adds | addressed; the clause "`query schemas workspace` prints it" is in conflict with R-5, see Q-1 |
| R-2 | Criterion 2: the same sentences in both tools, one JSON cases file read by a Java test and a node test, with a case for each of the three sentences | addressed |
| R-3 | Open question 1: the name of the block (`settings.node-types`), W-1 may change it with one line | decided: kept (DEC-1) |
| R-4 | Open question 2: the field that carries the type is `type`, beside `header.kind` | decided: kept, in `content` (DEC-2) |
| R-5 | Non-goal and criterion 6: `scripts/byte-identity.sh` green with the three exceptions files unchanged; `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint` exit 0 | addressed; conflict with R-1 on the schema, see Q-1 |
| R-6 | Open question 3: `person` keeps its drawing through a declared `shape: person` | partly: the built-in `person` declares the shape; drawing it is W-4 |
| R-7 | Open question 6: a plateau cannot patch `settings` | addressed: nothing reads node types from a plateau |
| R-8 | Risk "Native image": a less static Jackson model asks for reflection hints | addressed (IMP-8) |

Partly addressed or left to later runs: criteria 3 to 5 and 7 of P1 (W-2, W-3), and the `instanceof` count of criterion 5, which W-1 does not lower and must not raise.

# Technical Goals

- TG-1: read and write back `settings.node-types` and the `type` of an element in both tools (R-1, R-3, R-4).
- TG-2: one table of types per workspace, the built-in seven plus the declared ones, and one function that answers "is this type declared" and "does this type hold that one" (R-1, R-2).
- TG-3: the three sentences, identical in the command line and the editor, pinned by one cases file (R-2).
- TG-4: no output of a shipped workspace changes by a byte (R-5).

# Non-Goals

- No `required` declaration, no migration of shipped manifests (wave non-goal).
- No check of the depth or a cycle of types: `holds` is optional and checks one level.
- No use of `layer` of a type beyond reading it (DEF-1).
- No new viewpoint and no change of what a view selects.

# Assumptions

- ASM-1: `Warnings` is the channel of the warnings (one `warning:` line each, on the error output, de-duplicated by sentence; no node-type sentence names a plateau, so the same sentence met in several plateaus of a chain is told once). Validate: an assertion on the `warning:` lines in the new cases test.
- ASM-2: a workspace with no `node-types` block says nothing new on any shipped file, so the stdout, stderr and files of `scripts/byte-identity.sh` are unchanged. Validate: run the script.
- ASM-3: an element class refuses an unknown key (no `@JsonIgnoreProperties(ignoreUnknown = true)` on `AbstractElement`), so `type` must be declared in the class and in the editor mirror. Validate: `EditorReadSchemaTest` and a refusal case before the change.
- ASM-4: `MapperFactory` writes with `NON_EMPTY`, so a null `type` and an empty `nodeTypes` are never written. Validate: `MapperFormatTest` and byte-identity.
- ASM-5: the editor edits the files as text patches and never re-serializes an element it did not touch, so a manifest that carries `type` is saved with its key in place. Validate: a save case in the node test.

# Constraints

- CON-1: the root `CLAUDE.md` rule: the two tools say the same sentences from one cases file under `src/test/javascript/viewpoint-kernel/`; a change of a rule is a change of the cases file.
- CON-2: `query schemas workspace` is the schema of the last release, byte for byte (`src/test/resources/schemas/workspace.schema.json`, `GetSchemasQueryTest`, and the line "query schemas workspace" of `scripts/byte-identity.sh`).
- CON-3: the three files `scripts/byte-identity-exceptions.txt`, `-stdout-changes.txt` and `-new-files.txt` stay unchanged by the wave.
- CON-4: the editor page is opened from `file://`; a new module is a classic part listed in `src/main/editor/layers.json` in the layer it belongs to, and the names that cross to Java are in `src/main/editor/java-names.json` (checked by `ArchitectureDriftTest`).
- CON-5: PMD is the analysis; no `// NOPMD`, no `@SuppressWarnings("PMD...")`. Lombok and Jackson conventions of the folder `CLAUDE.md`.
- CON-6: no tag, no release, no commit by the run's agents beyond what the wave's git workflow says.
- CON-7: nothing of the author's real workspace (names, ids, paths) in a fixture or a doc.

# Current State

- `resource/workspace/Settings.java` holds `name`, `manifests`, `current`, `relationships`, `views`, `facets`; a key it does not know is refused with the `unknown key` sentence (`ArchiCodeException`). The editor mirrors the keys in `src/main/editor/core/read-schema.js` (`Relationships: { fields: { 'default-synthetic-label': 'text' } }` and the like) and reads them in `src/main/editor/model/settings.js`.
- `GetSchemasQuery` generates the workspace schema from `Workspace.class` with a mixin that hides the `highlight` of a story step, so that the schema stays the one of the last release; the golden file is `src/test/resources/schemas/workspace.schema.json`.
- The kind of an element is `header.kind` (`ManifestKind`, ten constants, seven elements); the nesting is read from Jackson subtype annotations by `resource/element/application/Nesting.java`, mirrored by `READ_SCHEMA` in `src/main/editor/core/read-schema.js` and compared by `EditorReadSchemaTest`. `AbstractElement` has `id`, `name`, `description`, `qualifiers`, `tags`, `relationships`, `replaces`, and no type.
- The checks that both tools say are done in `workspace/DanglingReferences` (Java; the page's `layerProblemsOf` in `src/main/editor/model/layer-loader.js`, tied by `java-names.json`). `DanglingReferences.find` runs at the load only for a layered workspace, in `LayerLoader.load` (`problems`, after each plateau, one `error:` per problem, the first wrong plateau ends the load); a plain workspace is told where the failure is raised (`GetGraphQuery`, `KernelViewpointFactory`), not at the load. `WorkspaceFactory.create(Workspace, Map)` is the point both a plain and a layered load pass through: it indexes the layers (`ElementIndexFactory.indexLayers`, which fills `ElementIndex.sourceByReference`, the file of each element, for a plain workspace only; a layered one passes no manifests and `LayerLoader` keeps its own map of files) and tells the story warnings through `Warnings`. `LayerLoader` holds no `Warnings`. The cases file pattern is `dangling-reference-cases.json` with `DanglingReferenceCasesTest.java` and `dangling-references.test.js`.
- `Warnings` collects `warning:` sentences and `ErrorOutput` prints them when the command ends.

# Proposed Design

A new utility `workspace/NodeTypes` (Java) and a mirror in the editor `model` layer own the rule. The table is built from the settings: the seven built-in types (`solution`, `system`, `container`, `component`, `person`, `environment`, `node`, each with its kind name as label and no `holds`; `person` also declares `shape: person`, R-6), overlaid by the declared ones. The effective type of an element is its `type` when written, else the name of its kind. The three checks read the table and the elements of an index with their parent and file, and return sentences; the command line turns the errors into one `ArchiCodeException` line and hands the warnings to `Warnings` (where it runs: IMP-3); the editor adds the errors to its layer problems and its warnings to the problems list the way `layerProblemsOf` does.

```plantuml
@startuml
component "resource/workspace/Settings\n(+ nodeTypes)" as Settings
component "resource/element/AbstractElement\n(+ type)" as Element
component "workspace/NodeTypes\n(table + three checks)" as NodeTypes
component "workspace/WorkspaceFactory\nLayerLoader" as Factory
component "Warnings / ArchiCodeException" as Out
component "editor model/node-types.js\n(mirror)" as Mirror
component "editor model/layer-loader.js\nlayerProblemsOf" as Layer
file "node-type-cases.json" as Cases
Settings --> NodeTypes
Element --> NodeTypes
Factory --> NodeTypes
NodeTypes --> Out
Mirror --> Layer
Cases ..> NodeTypes : NodeTypeCasesTest
Cases ..> Mirror : node-types.test.js
@enduml
```

The reviewer should check that the rule sits in one Java class and one editor module, that the cases file is the only place where they meet, and that nothing here touches the classes of the elements beyond one optional key.

- DEC-1 — The block is `settings.node-types`
  - Decision: `node-types`, kebab-case like the other keys of the settings, a map from the type name to an object with `label`, `shape`, `holds` (list of type names) and `layer` (`application` or `technology`). Java: `Settings.nodeTypes` with `@JsonProperty("node-types")`, a `NodeType` value class beside `Settings.Facets`.
  - Rationale: the wave's default; kebab-case is the rule of the settings (`global-enabled`, `default-synthetic-label`); a map keyed by name makes a type declared twice impossible in YAML.
  - Alternatives considered: `types`, `node_types`, a list of objects with `name`.
  - Tradeoffs: a map loses a duplicate key silently if the YAML reader accepts one; the existing duplicate-key behaviour of the YAML reader applies and is not changed here.
  - Linked PRD IDs: R-1, R-3.
- DEC-2 — The type is `content.type`, optional, any string that fits the id rule of a type name
  - Decision: add `String type` to `AbstractElement` (null by default, not written when null), and `type` in `READ_SCHEMA` for every element kind. A type name is `[a-z][a-z0-9-]*`. `header.kind` stays the discriminant and still decides the class.
  - Rationale: `kind` is the manifest kind and the Jackson discriminant (wave open question 2); `content` is where an element's own keys are, and `header` is where the envelope's are. A built-in type needs no `type`: the effective type is the kind.
  - Alternatives considered: `header.type` (an envelope key, and the header is read key by key with its own unknown-key rule); reusing `tags` (a map of strings, rendered, not a model key).
  - Tradeoffs: until W-2 and W-4, `type` refines a kind instead of replacing it: `kind: node` with `type: cluster` is the only way to a free type on a node. This is the form the shipped fixtures of W-2 start from.
  - Linked PRD IDs: R-1, R-4.
- DEC-3 — Built-in types are in code, not in the file
  - Decision: the table of seven is a constant of `NodeTypes` (and its mirror), never written to a manifest and never printed in the settings. A declaration of a built-in name in `settings.node-types` overrides nothing in W-1 and is accepted as the declaration of that type (its `label`, `shape`, `holds` are read, not used by the drawing yet).
  - Rationale: every shipped file keeps its meaning with no declaration; a declared `person` with `shape: person` is how the wave later draws a person (R-6).
  - Alternatives considered: refusing a declaration of a built-in name (blocks the `person` shape of the wave); writing the table into each workspace (violates the no-migration non-goal).
  - Tradeoffs: a declared built-in label is accepted and ignored for one wave; W-2 and W-4 start to use it. The manual of W-6 says so.
  - Linked PRD IDs: R-1, R-6.
- DEC-4 — The warning exists only when a type is declared
  - Decision: a type that is neither built-in nor declared is a `warning:` only if `settings.node-types` is not empty; with no block, a `type` that is a free word says nothing, in both tools.
  - Rationale: the wave's rule; it keeps a typo visible once an author has opted into declaring, and costs a shipped workspace nothing.
  - Alternatives considered: always warn (noise for a workspace that never declared); never warn (a typo goes unseen).
  - Tradeoffs: two workspaces that differ by one declaration give different warnings for the same manifest.
  - Linked PRD IDs: R-2.
- DEC-5 — `holds` checks the effective type of the direct child, one level, and only when the holder declares `holds`
  - Decision: a type with no `holds` holds any type; with `holds: [a, b]` its direct children must have an effective type in the list, else an error that names the child, the holder and the list. A child is a nested element or an element whose `header.parent` names the holder. A holder whose own type is a free word that is not declared holds anything.
  - Rationale: the wave states no cycle rule and one level; an unknown holder cannot refuse.
  - Alternatives considered: `holds` also refusing the top of a layer (a top-level node has no holder: no check, and the layer rule of `Nesting.holdsAtTheTop` stays Jackson's in W-1).
  - Tradeoffs: the class-level nesting of Jackson still applies first; a free type cannot yet sit where Jackson refuses its kind.
  - Linked PRD IDs: R-2.
- DEC-6 — Where the sentences live and how they are told
  - Decision: the sentences below are the contract; the cases file `src/test/javascript/viewpoint-kernel/node-type-cases.json` holds them, with a plain and a layered case for each, the files of the workspace, `cli` (the lines and the exit code of `views generate` and `query graph`, or null) and `editor` (`problems` and `warnings` the page tells). The command line fails on the first wrong layer as `LayerLoader` does for the dangling references; the editor draws all the same.
  - Rationale: the pattern of `dangling-reference-cases.json`.
  - Alternatives considered: unit cases on the table only (does not pin the sentences each tool prints).
  - Tradeoffs: the editor part needs the in-memory folder harness (`harness`, `mem-folder`), slower than a unit.
  - Linked PRD IDs: R-2.
- DEC-7 — Hide the setting from `query schemas workspace`
  - Decision: add a mixin, as for `highlight`, that hides `nodeTypes` of `Settings` from the workspace schema, so the schema and the byte-identity of that command stay as released. The declaration shape is described by the folder `CLAUDE.md` now and by the manual and the guide in W-6.
  - Rationale: CON-2 and CON-3 cannot both hold with a printed block (the line of `byte-identity.sh` compares that output and no rule of `-stdout-changes.txt` covers it).
  - Alternatives considered: print it and add a stdout rule (a change of a file the wave says stays unchanged); print it under `query schemas manifest` (the block is not in a manifest).
  - Tradeoffs: the clause of the gate criterion R-1 that `query schemas workspace` prints the block is not met; see Q-1.
  - Linked PRD IDs: R-1, R-5.

- DEC-8 — `type` is not read by the comparison of plateaus in W-1
  - Decision: the comparison keeps what it reads (kind, name, description, qualifiers, tags, relationships); `type` is carried, not compared.
  - Rationale: Q-2 research: `PlateauComparer` and the Rust `compare.rs` read a fixed list; changing the kernel is out of scope.
  - Alternatives considered: adding `type` to the compared properties (a kernel change and a change of every comparison output).
  - Tradeoffs: a plateau that only retypes an element shows no change; DEF-5.
  - Linked PRD IDs: R-2.
- DEC-9 — The fixture is named `node-types.archicode.yaml`
  - Decision: see Q-3; the tests copy the folder under the name `.archicode.yaml`.
  - Rationale: the byte-identity script and `ShippedFilesTest` list the exact name `.archicode.yaml`; the base jar refuses the new key.
  - Alternatives considered: a change to the script (outside the wave); a path outside `src` (the fixtures live in `src/test/resources`).
  - Tradeoffs: the fixture is not walked by the two lists, so its load is proved by its own test only.
  - Linked PRD IDs: R-1, R-5.

The sentences (the contract; the exact text is the cases file's, and a change is a change of that file):

- warning: ``the type `T` of `ref` (in `file`) is not declared in `settings.node-types` (declared: `a`, `b`)`` — built-in names are not listed in "declared" and the list is sorted.
- error: ``the type `V` of `ref` (in `file`) cannot be held by `holder` of type `H`, which holds `a`, `b` ``.
- error: ``the type `T` of `settings.node-types` has no `label` ``.

# Repository Impact

- IMP-1 — Settings and node type value
  - Path(s): `src/main/java/io/morin/archicode/resource/workspace/Settings.java` (+ `NodeType` as a nested `@Value @Jacksonized` class).
  - Change type: schema-affecting (additive).
  - Why impacted: the block is read here; `label` is required in code (an absent label is the third sentence, not a Jackson error, so the author's sentence is the one told).
  - Linked PRD IDs: R-1, R-3.
  - Risks / notes: `holds` is a `LinkedHashSet` like the other sets of the model; `layer` is an enum read in any case.
- IMP-2 — The `type` key
  - Path(s): `src/main/java/io/morin/archicode/resource/element/AbstractElement.java`.
  - Change type: schema-affecting (additive).
  - Why impacted: element content refuses unknown keys (ASM-3).
  - Linked PRD IDs: R-4.
  - Risks / notes: `@EqualsAndHashCode` takes the field; elements that differ only by `type` are different, which is right. `Fold` and the comparison read fields by name: the implementer runs `FoldTest`, `RemovedElementCopyTest` and the plateau comparison tests; the plateau comparison does not read `type` (DEC-8), so a retyping is not a change.
- IMP-3 — The rule
  - Path(s): `src/main/java/io/morin/archicode/workspace/NodeTypes.java` (new utility, like `DanglingReferences`), called from two places: `LayerLoader.load`, beside `problems(...)`, for a layered workspace (the files are `LayerLoader`'s own map; its warnings go to a `Warnings` that `LayerLoader` is given), and `WorkspaceFactory.create(Workspace, Map)` right after `ElementIndexFactory.indexLayers`, for a plain workspace (the files are `sourceByReference`). A layered load also passes through `create`, with no manifests and no files: `create` must not check it a second time, and the implementer picks how it knows (a parameter or the loaded plateau), proved by a layered case that shows each sentence once.
  - Change type: additive.
  - Why impacted: one place for the table and the three checks, with the file of each element for the sentence.
  - Linked PRD IDs: R-2.
  - Risks / notes: runs on the same indexes and file maps as `DanglingReferences`; for a layered workspace the settings are the workspace's, never a plateau's (R-7); a command that fails today on a type problem never does (no shipped file writes the keys), so no command that succeeds starts to fail.
- IMP-4 — The schema mixin
  - Path(s): `src/main/java/io/morin/archicode/cli/GetSchemasQuery.java`.
  - Change type: modify.
  - Why impacted: DEC-7; `src/test/resources/schemas/workspace.schema.json` must not change.
  - Linked PRD IDs: R-5.
  - Risks / notes: the manifest schema (`manifest/ManifestSchema.java`) gains `type` on every element kind from the class, and `src/test/resources/schemas/manifest.schema.json` is regenerated for that one key; `query schemas manifest` is not part of the byte-identity script.
- IMP-5 — The editor mirror of the rule
  - Path(s): `src/main/editor/model/node-types.js` (new, in the layer `model`, listed in `src/main/editor/layers.json`), `src/main/editor/model/layer-loader.js` (`layerProblemsOf` calls it), `src/main/editor/java-names.json` (the name of the new function points at `NodeTypes.java`), `src/main/editor/names.json`.
  - Change type: additive, modify.
  - Why impacted: the page tells the same sentences.
  - Linked PRD IDs: R-2.
  - Risks / notes: the layer order of `layers.json` is compared with the model of ArchiCode by `ArchitectureDriftTest`; a part added to an existing layer does not change that order.
- IMP-6 — The editor readers
  - Path(s): `src/main/editor/core/read-schema.js` (the `type` key of each element, the `node-types` key of the settings), `src/main/editor/model/settings.js` (read and keep `node-types`; refuse an unknown key inside a type with the sentence of the command line), the save path `src/main/editor/persistence/save.js` (keeps `node-types` when the settings are written).
  - Change type: schema-affecting (additive).
  - Why impacted: the page must open, show and save a workspace that declares types without an `unknown key` failure, and must not drop the block on a save of another setting.
  - Linked PRD IDs: R-1, R-2.
  - Risks / notes: `EditorReadSchemaTest` compares the mirror with the classes and fails if one side is forgotten.
- IMP-7 — Tests and fixtures
  - Path(s): `src/test/javascript/viewpoint-kernel/node-type-cases.json`, `src/test/java/io/morin/archicode/cli/NodeTypeCasesTest.java`, `src/test/javascript/viewpoint-kernel/node-types.test.js`, a fixture folder `src/test/resources/node-types/` (one `node-types.archicode.yaml`, DEC-9, that declares `cluster` with `holds: [vm]`, `vm` and `datacentre`, and manifests of kind `node` that carry them; no real workspace content), a load test of that fixture by the command line (`views generate`, `query graph`, `query views` exit 0) and by the editor, a case that pins one refused form (one `error:` line, no stack trace), and no entry in `src/test/resources/shipped-files` (the file opens).
  - Change type: additive.
  - Why impacted: the root rule that every shipped file is loaded by both tools in a test, and the wave's gate.
  - Linked PRD IDs: R-1, R-2.
  - Risks / notes: the fixture is not named `.archicode.yaml`, so `scripts/byte-identity.sh` and the walk of `ShippedFilesTest` do not list it (DEC-9); a named `.archicode.yaml` would be refused by the base jar.
- IMP-8 — Native image
  - Path(s): `src/main/resources/META-INF/native-image/**` (the reflection hints; `NodeType` added where `Settings.Facets.Facet` is), checked by `NativeReflectionConfigTest`.
  - Change type: modify.
  - Why impacted: a new Jackson class.
  - Linked PRD IDs: R-8.
  - Risks / notes: the Native job runs on CI only.
- IMP-9 — Folder notes
  - Path(s): `src/main/java/io/morin/archicode/CLAUDE.md` (the settings, the type, the three sentences), `src/main/java/io/morin/archicode/workspace/CLAUDE.md` (where `NodeTypes` runs), `src/main/editor/CLAUDE.md` if the editor layer lines name the new part. Each says what is true now, with no wave, run or date.
  - Change type: modify.
  - Why impacted: the repository rule.
  - Linked PRD IDs: R-2.
  - Risks / notes: none.

# Canonical Impact

Not applicable — no canonical registers declared (`docs/` has no `CLAUDE.md` and no `adr`, `arc` or `dom` register). The model of ArchiCode in `docs/architecture` is updated by W-6 per the wave; this run adds one Java utility and one editor part, and `ArchitectureDriftTest` fails only on the layer order and on a `tags.path` that does not exist, neither of which changes here.

# Data Model and Contracts

- CTR-1 — `settings.node-types`
  - Current contract: not a key; refused as `unknown key` with the known keys listed.
  - Proposed contract: an optional map `name -> { label: string (required), shape: string (optional), holds: [name] (optional), layer: application | technology (optional) }`. A name matches `[a-z][a-z0-9-]*`. `shape` is a free word in W-1 (its values are W-2's and W-4's); `layer` is read and kept. An unknown key inside a type is the `unknown key` sentence with its known keys. Absent or empty: no declaration.
  - Affected files: `Settings.java`, `read-schema.js`, `settings.js`, `save.js`, `.archicode.yaml` of a workspace.
  - Migration or compatibility notes: older tools refuse the key; no shipped file writes it. A workspace that never declares types is byte-identical.
  - Linked PRD IDs: R-1.
- CTR-2 — `content.type` of an element
  - Current contract: not a key of any element; refused as `unknown key`.
  - Proposed contract: optional string; absent means the kind; present means that effective type. It never changes `header.kind`, the class or the discriminant.
  - Affected files: `AbstractElement.java`, `ManifestSchema` output (`query schemas manifest`), `read-schema.js`, the element forms are untouched (W-3, W-5).
  - Migration or compatibility notes: additive; the manifest schema golden gains the key.
  - Linked PRD IDs: R-4.
- CTR-3 — the cases file `node-type-cases.json`
  - Current contract: none.
  - Proposed contract: `{comment, cases: [{id, what, plateau, files, cli: {<command>: [lines] | null}, editor: {problems, warnings}}]}`, the shape of `dangling-reference-cases.json`, plus `exit` for the command; one case at least for each of the three sentences, a case with no declared type (no warning), a case with a plateau.
  - Affected files: the file, `NodeTypeCasesTest.java`, `node-types.test.js`.
  - Migration or compatibility notes: new files only.
  - Linked PRD IDs: R-2.

# Interfaces and Behavior

- IF-1 — Command line: every command that loads a workspace reads the block. A warning is printed on the error output and the exit code is 0; an error is one `error:` line, exit 1, no stack trace, nothing written. `query schemas workspace` and every output on a workspace with no block are unchanged.
- IF-2 — Editor: opening a folder whose `.archicode.yaml` declares types works; the sentences appear where the page shows the problems of a layer (errors) and its warnings; a type that the page does not know is shown as written. No new form field in W-1.
- IF-3 — `NodeTypes` API: `table(settings)` returns the built-in seven overlaid by the declared; `effectiveType(element)`; `problems(table, indexes, files)` returns errors and warnings, each with the element reference and the sentence, sorted by reference then sentence, so that the two tools list them in the same order.

# Flows and Processing Logic

- FLOW-1 — Load a workspace with declared types
  - Trigger: any command that builds a `Workspace` (`views generate`, `query graph`, `query views`, `diff`), or the editor opening a folder.
  - Steps: read `.archicode.yaml` (settings, with `node-types`) -> parse manifests (`type` read) -> index the layers -> build the table -> check labels of the declarations, then every element's type, then every holder's `holds` -> tell the sentences -> continue to the views.
  - Branches / failure paths: a missing label or a type that the holder does not hold is an error: the command line stops at the first wrong layer and prints one line per problem; the editor lists them and draws what it can. A type not declared is a warning in a workspace that declares at least one type. No block: no check of types at all.
  - Final output / rendered result: the same files as before for a workspace with no block; for the fixture, the views of the built-in kinds (the drawing by type is W-2).
  - Linked PRD IDs: R-1, R-2.

```plantuml
@startuml
start
:read settings;
if (node-types declared?) then (no)
  :no check;
else (yes)
  :build table (built-in + declared);
  if (a declaration has no label?) then (yes)
    :error;
    stop
  endif
  :for each element: effective type;
  if (type not in table?) then (yes)
    :warning;
  endif
  if (holder declares holds and child not in it?) then (yes)
    :error;
  endif
endif
:load goes on;
stop
@enduml
```

The reviewer should check that the no-block branch does nothing, that the label error comes before any element check, and that a warning never stops the load.

# Reliability, Performance, and Scalability

One pass over the index, linear in the number of elements, and none when the block is empty. The sentences are sorted, so output does not depend on the order of a hash map (the lesson of `Settings.Facets.customs`).

# Security and Privacy

None material. Type names, labels and shapes are text of the workspace and are escaped where the page shows them as every other label is; no network, no new file written.

# Observability and Verification

- New: `NodeTypeCasesTest` and `node-types.test.js` on `node-type-cases.json`; a load test of the fixture in the command line and in the editor; a test that a refused form is one `error:` line; `EditorReadSchemaTest`; a save test that keeps `node-types` and a manifest's `type`.
- Existing, must stay green: `GetSchemasQueryTest` (workspace golden unchanged), `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`, `FoldTest`, the plateau comparison tests.
- Commands: `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage` (the floor `scripts/editor-coverage-floor.json` must not fall), `npm run format:check`, `npm run lint`, `npm run editor:check`, and `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing.
- The `instanceof` count of the wave (`grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l`) is measured and must not exceed its 13 of the start.

# Deployment and Rollout

Code-only, additive, no data migration, behind no flag: nothing changes until a workspace writes the new keys. Backward compatible for every shipped file. Rollback is a revert of the run's commit. Staging: the native job of CI proves the reflection hints; the byte-identity script proves the outputs. This is guidance only and gives no permission to release.

# Risks and Tradeoffs

- RISK-1: byte identity broken by `type` or `nodeTypes` leaking into an output (`query graph`, the PlantUML stereotype, a saved file). Mitigation: `NON_EMPTY`, run the script, no output code is touched.
- RISK-2: the two tools drift on a sentence. Mitigation: the one cases file, `java-names.json`, and the plain and layered cases.
- RISK-3: a retyping is invisible to the comparison of plateaus (DEC-8, DEF-5); `Fold` and the element equality see `type` (IMP-2).
- RISK-4: a built-in name declared in the block is accepted and ignored for a wave (DEC-3); an author may expect the label to apply. Mitigation: the folder notes say so; W-2 and W-4 use it.
- RISK-5: the fixture's load is proved by its own test only, not by the two lists (DEC-9).

# Open Questions

- Q-1 (open, blocker for the wave manifest, not for this run): the gate criterion 1 of P1 says `query schemas workspace` prints the block, and the wave and criterion 6 say byte identity with the three exceptions files unchanged. `scripts/byte-identity.sh` runs `query schemas workspace` on every workspace and compares its standard output with the last release; a printed block changes that output, and the only declared way to accept it is a rule in `byte-identity-stdout-changes.txt`, a file the wave says stays unchanged. Researched in the repository (the script, `GetSchemasQuery`, the wave manifest): the two clauses cannot both hold, and no reading of either removes the conflict. The design takes DEC-7 (the workspace schema stays as released). What stays open is the amendment of the wave manifest's criterion 1, which this run does not write: the main agent or the author either drops the clause "`query schemas workspace` prints it" (the guide and the manual of W-6 describe the block) or authorises one stdout rule. Impact: the gate agent of P1 must read criterion 1 with DEC-7.

# Resolved Questions

- Q-2 (resolved): a changed `type` is not a change of an element for the comparison of plateaus. `PlateauComparer` feeds the kernel with what a comparison reads, "kind, name, description, qualifiers and tags, the relationships" (its own class comment), and `compare.rs` compares those properties and carries the other fields without comparing them (test `the_other_fields_travel_and_are_not_compared`). Decision (DEC-8): W-1 does not feed `type` to the comparison; a plateau that only changes the `type` of an element reports it unchanged, and the Rust kernel is not touched (out of scope). `@EqualsAndHashCode` on `AbstractElement` takes `type`, which affects `Fold` and the tests that compare elements, not the plateau comparison. The plan's first task runs `FoldTest`, `RemovedElementCopyTest` and the plateau comparison tests after the field is added, and adds the entry to the deferred work (DEF-5).
- Q-3 (resolved): `scripts/byte-identity.sh` has no rule that skips a fixture: it walks `find src -name .archicode.yaml`, and an accepted pair needs the same exit code (`compare` accepts a difference only in the error lines or the declared files and standard output), so a fixture named `.archicode.yaml` that declares `node-types` would be refused by the base jar and reported as DIFFERENT. `ShippedFilesTest` also walks the exact name `.archicode.yaml` and its exceptions list is empty on purpose, and it already has the precedent of workspace files that are loaded under another name, copied as the `.archicode.yaml` of a folder. Decision (DEC-9): the fixture workspace file is `src/test/resources/node-types/node-types.archicode.yaml` with its `manifests/` beside it; neither the script nor the walk of `ShippedFilesTest` lists it. A new test copies the folder, renames the file to `.archicode.yaml`, and runs `views generate`, `query graph` and `query views` (exit 0) and loads it in the editor harness; the shipped-files rule (every shipped file is loaded) is met by that test and by the cases file, and the three exceptions files and the script are unchanged. A shipped-files entry in `exceptions.json` is not made (the file opens in both tools).
- Q-4 (resolved): the three sentences of "The sentences" above are the final text; the cases file copies them with the placeholders filled and `NodeTypeCasesTest` and `node-types.test.js` compare to them byte for byte. A later change of a word is a change of the cases file (CON-1), not a new question.

# Deferred Work

- DEF-1: use of `layer` of a type (an error when a type of the technology layer is written on an application element).
- DEF-2: the drawing by label and shape (W-2, W-4), the editor forms and the navigation by declared types (W-3, W-5), one class of node and the rules read once (W-6).
- DEF-3: the manual, `archicode guide` and the model of ArchiCode (W-6).
- DEF-5: `type` read by the comparison of plateaus (a kernel change).
- DEF-4: a `holds` that names a type that is not declared (a typo in the list) is not checked in W-1.

# File Placement and Frontmatter

Saved as `docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md`, the place and the keys of the TDDs of earlier runs of this repository (`title`, `type: tdd`, `status`, `run`, `wave`, `owner`, `date`, `related`).
