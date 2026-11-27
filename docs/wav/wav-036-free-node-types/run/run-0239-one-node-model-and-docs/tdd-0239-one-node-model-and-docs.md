---
title: One model of node under both layers, the rules read once, and the manual
type: tdd
status: draft
run: 0239
wave: 036
owner: tmorin
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md
  - docs/wav/wav-036-free-node-types/run/run-0235-technology-typed-nodes/tdd-0235-technology-typed-nodes.md
  - docs/wav/wav-036-free-node-types/run/run-0237-application-typed-nodes/tdd-0237-application-typed-nodes.md
  - docs/wav/wav-036-free-node-types/run/run-0238-application-editor-types/tdd-0238-application-editor-types.md
---

# One model of node under both layers, the rules read once, and the manual

# Summary

Run 0239 (wave 036, W-6, the one run of phase P3) closes the wave. Runs 0234 to 0238 made the types declarable, drawn and editable in both layers, but left the model as it was: twelve element classes (`Solution`, `System`, `Container`, `Component`, `Person`, `Environment`, `Node`, the layers `Application` and `Technology`, and six interfaces `SolutionElement`, `SystemElement`, `ContainerElement`, `EnvironmentElement`, `NodeElement`, `TechnologyElement`, plus `ApplicationElement`, `Hosting` and `Using`) in which Jackson annotations say which kind holds which, and a hand-written mirror of those rules in the page (`READ_SCHEMA` in `src/main/editor/core/read-schema.js`), checked by `EditorReadSchemaTest`. This run replaces them with one class of node, `Node`, whose `kind` is a field, and one table of kinds (`node-kinds.json`) that says, for each of the seven built-in kinds, its layer, the kinds it holds, whether the layer holds it at the top and the keys it takes. `Nesting`, the manifest schema, the checks of the layer loader and the page all read that table; nothing mirrors it by hand. The run then writes what the wave added into the manual and `archicode guide`, ships one example of each new form that both tools load, and updates the model of ArchiCode.

No output of the command line changes. The hard part is that the classes are visible in four outputs that must stay as they are: the sentences about a key or a kind that a file gets wrong, the `id` strings of the schemas that `query schemas` prints, the order in which some sets are listed (it follows a hash), and the keys of a written manifest. DEC-3 to DEC-5 say how each is kept, and the order of the work (DEC-1) puts the behaviour-neutral half first, so that the byte-identity script is run at each step.

# Scope

In scope: the table of kinds and its two readers (Java `NodeKinds`, the page); `Nesting`, `ElementIndexFactory`, `ManifestSchema`, `ManifestKind`, `MapperFactory`, `ArchiCodeException` (its two translations) and `NodeTypes` reading it; the one class `Node` and the removal of the classes and interfaces it replaces, with the `instanceof` of `Hosting`, `Using` and `Parent` read from the node; the reflection hints of the native image; the editor's `READ_SCHEMA` split (the kinds and the node types leave it); the tests that build elements by class; the manual, `archicode guide`, a shipped example of each new form and the pins of their refusals; the model of ArchiCode and its questions; the folder `CLAUDE.md` files.

Out of scope: a form of a node with no plumbing kind (an application node written `kind: node`, DEF-1); a type at the top of the application layer (run 0237 DEC-1); the declared `layer` of a type used as a check (run 0234 DEF-1); the type in the plateau comparison (run 0234 DEF-5, needs the kernel); the shape of an opened box (run 0235 DEF-2); a form that declares a type in the editor (run 0238 DEF-4); retyping on the Details form (run 0236 DEF-1); any change of the Rust kernel or of `CONTRACT_VERSION`; the importers' mapping; a tag or a release.

# PRD Traceability

No PRD exists for this run (profile TDD+pln). Traceability is incomplete: the requirements are the clauses of the wave manifest (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, gate of phase P3 and the root rules), taken as sourced and named here so that the plan can cite them.

| ID | Source (wave manifest) | Status here |
|----|------------------------|-------------|
| R-1 | P3 criterion 1: the files `Solution.java`, `SystemElement.java`, `ContainerElement.java`, `SolutionElement.java`, `EnvironmentElement.java`, `NodeElement.java`, `TechnologyElement.java` under `resource/element/` (in its `application/` and `technology/` subfolders) no longer exist (7 on the starting commit) | addressed, and more: all the kind classes go (DEC-1, Q-3) |
| R-2 | P3 criterion 2, first half: `Nesting.java` has no `@JsonSubTypes` lookup (`grep -c JsonSubTypes` prints 0; 5 today) | addressed (DEC-2) |
| R-3 | P3 criterion 2, second half: the editor reads the rules from the declared types; `grep -c "READ_SCHEMA" src/main/editor/core/read-schema.js` prints 0 or the file is gone (9 today) | addressed (DEC-2, DEC-6, Q-1) |
| R-4 | P3 criterion 3, first half: every shipped workspace and sample loads in the command line and in the editor, in a test | addressed: the two existing tests, kept green (DEC-8, Observability and Verification) |
| R-5 | P3 criterion 3, second half: each new form (`settings.node-types`, `type`, `holds`, `shape`) has a shipped example that loads in both tools, and a test pins the `error:` line of a refused form (one line, no stack trace) | addressed (DEC-8, CTR-5) |
| R-6 | P3 criterion 4, first part: the manual says how to declare a type, what is built in, and what the warning means | addressed (DEC-7) |
| R-7 | P3 criterion 4, second part: `archicode guide` lists the same; `manual-anchors.json` and the manual tests pass | addressed (DEC-7) |
| R-8 | P3 criterion 4, third part: the model of ArchiCode names the classes the wave added and removed, and the page `Open the ArchiCode model` still builds from it | addressed (DEC-9) |
| R-9 | P3 criterion 5: `scripts/byte-identity.sh` exits 0 with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing; `CommandReferenceTest`; `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check`, `npm run lint` exit 0 | addressed (DEC-3 to DEC-5, Observability and Verification) |
| R-10 | Wave root rule: the command line and the editor say the same sentences; each rule that changes goes through its cases file | addressed (CON-1, DEC-2, DEC-3) |
| R-11 | First non-goal and the risk "Native image": a Jackson model that is less static asks for reflection hints; `NativeReflectionConfigTest` | addressed (IMP-8) |
| R-12 | Completion criteria of the wave: the root `CLAUDE.md` and the folder `CLAUDE.md` files say what is true now (the types, the table of built-in types, the rule of depth), with no wave, run or date | addressed (IMP-11) |
| R-13 | Phase P1 and P2 criteria still hold: `instanceof` of the kinds at 0 in `src/main/java`; `query schemas workspace` byte for byte as released | addressed (DEC-5, CON-3) |

# Technical Goals

- TG-1: one class of node, `Node`, under both layers; the files of R-1 are gone (R-1, R-13).
- TG-2: the nesting rule, the keys a kind takes and the layer a kind belongs to are written once, in `node-kinds.json`, and read by Java and by the page (R-2, R-3, R-10).
- TG-3: every sentence a refused file gets today, every key order of a written manifest, every `id` of a printed schema and every hash-dependent order stay byte for byte (R-9, R-13).
- TG-4: the manual, `archicode guide`, one shipped example and the pins of the refusals say and prove how a type is declared (R-5, R-6, R-7).
- TG-5: the model of ArchiCode and the folder `CLAUDE.md` files say what is true after the run (R-8, R-12).
- TG-6: the native image still reads the model (R-11).

# Non-Goals

- No change in what is accepted or refused: the same files load, the same files fail, with the same sentences (CON-3). The unknown-key sentence of an element still names the keys of its kind.
- No new key in a manifest, in `settings` or in a workspace schema; `query schemas workspace` and `query schemas manifest` print what they printed (DEC-5).
- No migration of the shipped manifests to other words; the seven kinds stay valid for good.
- No change of the kernel, of `CONTRACT_VERSION`, of the views, of what the Map selects.
- No retyping on the Details form, no editor form for `settings.node-types`.

# Assumptions

- ASM-1: the order in which some outputs list elements follows the hash of the elements (the comment of `AbstractElement.type` says so), and the hash is today the Lombok one of each class: `callSuper = CALL` (`lombok.config`), the fields of the class in declaration order, `type` excluded. The old values are the contract. Validate: before the first edit of the model, a throwaway test prints `hashCode()` of one element of each kind with every field set; they are pinned as literals (DEC-4). If the printed values do not depend on any field (a constant), DEC-4 drops to the default hash and RISK-1 is closed.
- ASM-2: nothing outside `src/main/java` and `src/test` reads the classes by name, except the reflection hints (`src/main/resources/META-INF/native-image/io.morin.archicode/*/reflect-config.json`), `MapperFactory` and the `NativeReflectionConfigTest`. Validate: `grep -rnwE "Solution|SystemElement|ContainerElement|SolutionElement|EnvironmentElement|NodeElement|TechnologyElement|ApplicationElement|Hosting|Using" src/main src/test scripts docs/architecture`, read before the first edit. The counts read for this document: the seven names are in 4 to 6 files of `src/main/java` each; `System`, `Container`, `Component`, `Person`, `Environment` and `Node` are in 5 to 28 files of `src/main/java` and 6 to 47 of `src/test/java`.
- ASM-3: the message of `InvalidTypeIdException` and `UnrecognizedPropertyException` can be built by hand from a `JsonParser`, with the same original message and the same known ids, so that the two translations of `ArchiCodeException` (`reason`, lines 82 to 121) need no new branch. Validate: the first task of stage S2 builds the two exceptions in a test and passes them through `ArchiCodeException.unreadable`, comparing with the sentences of today (the sentences are in `ArchiCodeExceptionTest` and `MistakeSweepTest`).
- ASM-4: `scripts/build-editor.mjs` can put a JSON file of `src/main/resources` into the page (DEC-2). It reads the skeleton `page.html` line by line and takes the directives `<!--@include FILE-->` and `<!--@assets-->` (its first lines say so) and `page.html` also holds `<!--@parts-->` (line 37), beside which the new embed sits; a further directive for one JSON constant is a small addition. Validate: read the script and its test `src/test/javascript/editor-build/` first; if it cannot take the addition without breaking `--check-identical`, fall back to DEC-2's alternative (a committed generated part, with a check).
- ASM-5: the Rust kernel is told the kind only by `layer`, references, `applications` and `uses` (the wave's studies, run 0235). Validate: `grep -n "kind" src/main/rust/viewpoint-kernel/src/*.rs` finds no rule on the value of a kind; `KernelGraph` still gives the same `parent` flag (DEC-3).
- ASM-6: the page reads `READ_SCHEMA.kinds` in three places only (`model/element-index.js:130-138`, `application/move.js:39-40`, the `[*Interface]` specs of `readType` in `core/read-schema.js`, lines 170 and 377) and `READ_SCHEMA.types` for the keys of the node types in the same file; `element-index.js:135` and `move.js:39` also read `READ_SCHEMA.types` for the `elements` field of the two layers (the `[*ElementInterface]` spec), so DEC-6 says what that field becomes. The tests that derive a rule from it are `layer-checks.test.js` and `editor-reads-like-cli.test.js` (line 273). Validate: `grep -rnw READ_SCHEMA src/main/editor src/test` (31 occurrences in 12 files at the start, the folder notes included).

# Constraints

- CON-1: the command line and the editor say the same sentences; the shared cases are JSON files under `src/test/javascript/viewpoint-kernel/` and `src/test/resources/`, each read by a Java and a node test. The block `nesting` of `layer-checks-cases.json` is the rule today (`LayerLoaderTest` reads it at lines 780, 871, 897; `layer-checks.test.js` reads it as `DOCUMENT.nesting.holds`, line 69, from the same cases file: one line to change, not a second copy); after this run both read the table instead, and a change of the rule is a change of `node-kinds.json` (DEC-2).
- CON-2: the editor page is a built file and its parts are in `src/main/editor`; a new part must be listed in `layers.json` in the order the model of ArchiCode gives (`ArchitectureDriftTest`); the page is used from `file://`, assets are classic scripts, no `import()` or `fetch`.
- CON-3: the wave forbids an exception: `scripts/byte-identity.sh` green with `scripts/byte-identity-exceptions.txt` and `-stdout-changes.txt` unchanged since `d1894e9` (`-new-files.txt` may only gain the file of a new command or field; this run adds none). The pinned goldens `src/test/resources/schemas/manifest.schema.json` and `workspace.schema.json` stay as they are, byte for byte.
- CON-4: no real workspace content in the repository; the example of DEC-8 is invented.
- CON-5: `lombok.config` sets `callSuper = CALL`, a Java 25 build (`JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem`; the shell is Java 21), PMD rules in `src/main/pmd/ruleset.xml` (a rule is turned off there, never by annotation), Prettier on Java and on the editor sources.
- CON-6: the native image has no reflection beyond its hints (`NativeReflectionConfigTest`); a resource read at run time is listed in `quarkus.native.resources.includes` (`application.properties`, line 8).

# Current State

- The model (`src/main/java/io/morin/archicode/resource/element/`): `Element` (interface), `AbstractElement` (id, `type`, name, description, qualifiers, tags, relationships, replaces), and per layer a class per kind, `Parent<C>` (children, `withElements`, `elementType()`), and one interface per parent kind carrying `@JsonTypeInfo(property = "kind")` and `@JsonSubTypes` (`ApplicationElement` takes `system`, `solution`, `person`; `SolutionElement` takes `system`; `SystemElement` takes `container`; `ContainerElement` takes `component` and `container`; `TechnologyElement` takes `environment`; `EnvironmentElement` and `NodeElement` take `node`). `Hosting` (`applications`) and `Using` (`uses`) say which kind carries which key. `Nesting` reads the annotations by reflection. `Application` and `Technology` are the layers (`Parent`).
- Readers of the classes: `ManifestKind` (a class and a category per kind) and `ManifestConverter` (reads the content with the class of the manifest kind, `kind` added by hand); `MapperFactory` (an array-refusing deserializer per interface); `ManifestSchema` (the schema of each kind from its class, `holds` from `Nesting`); `ElementIndexFactory` (`kindOf`, the refusals `unknown kind ... under ...` and `... with no header.parent`); `NodeTypes.kindName` (the simple name of the class, lower-cased); `Item.Kind.from`; `KernelGraph`, `KernelViewpointFactory`, `GetGraphQuery`, `DanglingReferences`, `Removal` (the `instanceof` of `Hosting` and `Using`); `Workspace`, `WorkspaceFactory`, `PlateauFoldService`, `DetailedViewpointService`, `GetViewsQuery` (`instanceof Parent`); `LikeC4Mapper` (builds one class per kind and reads `Nesting`); `Workspace.Utilities`.
- The page: `READ_SCHEMA` (`types`, `kinds`, `manifestKinds`), checked by `EditorReadSchemaTest`; `node-types.js` has the built-in list `BUILT_IN_NODE_TYPES` (twin of `NodeTypes.BUILT_IN`, checked by the cases of run 0234); run 0238's `typesHeldBy` and `moveKindFits` read `READ_SCHEMA.kinds`.
- Printed schemas carry class names: `query schemas manifest` (pinned by `src/test/resources/schemas/manifest.schema.json`, 36 `urn:jsonschema:` ids such as `...:element:application:Component`), and `query schemas workspace` (byte-identity compares it; `application.elements.items` has the id `...:application:ApplicationElement`, `technology.elements.items` has `...:technology:TechnologyElement`, and the keys are those of the `Element` accessors only: no `type`, no `elements`, no `uses`). The workspace schema hides `node-types` with a mixin (run 0234 DEC-7).
- Docs: the manual (`src/doc/README.adoc`, 2400 lines) and `src/main/resources/guide/guide.md` do not mention `node-types`, `type` or `holds` at all; `manual-anchors.json` and `src/test/javascript/manual-*.test.js` guard the manual; the examples of the manual are walked by `ManualExamplesTest` and by the editor's shipped-files test; the fixtures of the wave are `src/test/resources/node-types`, `technology-typed`, `application-typed`.
- The model of ArchiCode: `docs/architecture/manifests/archicode.yaml` has the component `archicode.contracts.couplings.read_schema` ("READ_SCHEMA of the editor, mirror of the Java classes", path `src/main/editor/core/read-schema.js`) and `manifest_schema`; question Q05 of `src/test/javascript/architecture/impact-questions.json` asks "I change READ_SCHEMA: whose twin must follow?"

# Proposed Design

Three stages, in this order, each green on its own checks before the next starts (DEC-1). The first changes no class.

```plantuml
@startuml
skinparam componentStyle rectangle
package "Before" {
  [Application / Technology] --> [Solution, System, Container,\nComponent, Person,\nEnvironment, Node] : Parent<XElement>
  [Solution, System, Container,\nComponent, Person,\nEnvironment, Node] ..> [6 XElement interfaces\n@JsonSubTypes] : implements
  [Nesting] ..> [6 XElement interfaces\n@JsonSubTypes] : reflection
  [READ_SCHEMA.kinds] ..> [6 XElement interfaces\n@JsonSubTypes] : mirror, checked by a test
}
package "After" {
  [Application / Technology ] --> [Node] : Set<Node>
  [Node] ..> [node-kinds.json] : kind
  [NodeKinds (Java)] --> [node-kinds.json] : reads
  [Nesting ] --> [NodeKinds (Java)]
  [page: NODE_KINDS] --> [node-kinds.json] : embedded by the build
  [NodeDeserializer] --> [NodeKinds (Java)]
}
@enduml
```

The reviewer validates that after the change no box says "mirror" and that the rules appear in exactly one file; that the layers hold `Node` and nothing else; and that nothing reads a class by reflection to learn a rule.

- DEC-1 — Order of the work
  - Decision: three stages. S1 (no class changes): the table `node-kinds.json`, `NodeKinds`, `Nesting`, `ManifestSchema`, `ElementIndexFactory`, `NodeTypes.BUILT_IN` and the page's kinds read it; the annotations stay until S2 and a test compares the table with them while they exist. S2: the one class `Node` and the deletions (DEC-3 to DEC-5). S3: the manual, the guide, the example, the pins, the model, the `CLAUDE.md` files. `scripts/byte-identity.sh` and the goldens of the schemas run after S1 and after S2.
  - Rationale: S1 is behaviour-neutral and is proved by the existing tests; S2 is the risky half and starts from a green table; S3 needs the final names.
  - Alternatives considered: one step (a failure cannot be placed); the class first (the table would then be written against a half-moved model).
  - Tradeoffs: a temporary test that compares the table with the annotations (deleted with them in S2).
  - Linked PRD IDs: R-1, R-2, R-3, R-9.

- DEC-2 — One table of kinds, a JSON file both tools read
  - Decision: `src/main/resources/io/morin/archicode/resource/element/node-kinds.json`, a map by kind name in the order `solution, system, container, component, person, environment, node` (the order of `NodeTypes.BUILT_IN`): `{ "layer": "application" | "technology", "holds": [kind...], "top": true | false, "keys": [key...] }`; `keys` are the keys a kind takes beyond those every element takes (`elements` is implied by a non-empty `holds`; `uses` for `environment`; `applications` for `node`). It carries the structural rule by kind (what Jackson refuses today); the type rule (`holds` of `settings.node-types`) stays in `NodeTypes` and is not in this file, because a built-in type declares no `holds` (a `container` holds typed nodes: run 0237). Java reads it once into `NodeKinds` (static, immutable); `NodeTypes.BUILT_IN`, `Nesting.holds`, `kindsHeldBy`, `holdsAtTheTop`, `kindsHeldAtTheTop`, `ManifestKind` (which kinds are node kinds and their layer) and `ElementIndexFactory` read `NodeKinds`. The page gets the same JSON as a constant `NODE_KINDS`, embedded by the build (ASM-4); `typesHeldBy`, `moveKindFits`, `BUILT_IN_NODE_TYPES` and the read checks of `elements` read it. The block `nesting` of `layer-checks-cases.json` is removed and `LayerLoaderTest` and `layer-checks.test.js` read the table.
  - Rationale: R-2 and R-3 ask for the rule read once; a JSON file in `src/main/resources` is the one place both a Java class and the page build can read without a mirror; the file is a contract (CTR-1) and a test (`NodeKindsTest`) checks the model against it.
  - Alternatives considered: the table as a Java enum, with a JSON generated for the page (one source, but a generated file to keep fresh and a Java build step before the page build, which today needs only Node and rustup); a committed copy in `src/main/editor` compared by a test (a mirror again: what the wave wanted to end); declaring the rules in `settings.node-types` with the built-ins as rows (the structural and the type rule are different checks: a built-in `holds` would make a typed child of a `container` an error).
  - Tradeoffs: the file is added to `quarkus.native.resources.includes` (CON-6); the build of the page reads a path outside `src/main/editor` (the script already reads `target/` and the repository root).
  - Linked PRD IDs: R-2, R-3, R-10.

- DEC-3 — One class `Node`, the kind a field, the keys checked by the table
  - Decision: `io.morin.archicode.resource.element.Node` extends `AbstractElement`, implements `Element` and `Parent`, with `kind` (String, final, not null), `elements` (`Set<Node>`, a `LinkedHashSet`), `uses` and `applications` (`Set<String>`, as today with their `@Reference`). A `NodeDeserializer` (registered in `MapperFactory` where the `ElementIsNoArray` ones are) reads an element as: the object (an array is refused as today); `kind` read, or taken from the manifest header by `ManifestConverter`; a kind that is not in the table, or not held by the parent being read, throws `InvalidTypeIdException` with the message form of today (`unknown kind ... (known: ...)`, ASM-3), the known kinds being those of the parent's row (those of the layer's `top` kinds at the top); a key that is not an element key and not in `keys` of the kind throws `UnrecognizedPropertyException` with the keys of that kind as known ids, so `ArchiCodeException.reason` writes the same `unknown key ... (known: ...)`; then the rest is read as a bean. The mechanism (the first task of S2 proves it before anything is deleted): a `BeanDeserializerModifier` hands `NodeDeserializer` the default bean deserializer of `Node` as its delegate for the plain fields, so that reading `Node` as a bean does not recurse into itself; the kind of the parent (the `top` row at the layer) reaches the children as an attribute of the `DeserializationContext` set while the `elements` of a node are read; and the exceptions are built from the `JsonParser` of the element, so that they carry the path (`wrapWithPath`) and the location (line and column) from which `ArchiCodeException.unreadable` builds its `where`. The message of the unknown-kind exception has the form `known type ids = [a, b]` that `KNOWN_KINDS` reads (the fallback `ArchiCodeException.subTypeNames` reads a `@JsonSubTypes` that no class has any more, and is removed with them). The two branches of `reason` that the new reader must still reach are the missing kind (a null type id: ``missing `kind` ``) and the hint for `group`. If no such mechanism carries the parent together with the path and the location, the run stops and says so (ASM-3). `elements` of a kind that holds nothing (`person`, `component`) is an unknown key as today. `Hosting`, `Using`, `ApplicationElement`, the six interfaces, `Solution`, `System`, `Container`, `Component`, `Person`, `Environment` and the old `Node` are deleted; `Parent` loses its type parameter and `elementType()`; `Application` and `Technology` stay, with `Set<Node>` (they are layers, not nodes: the reason the two files are kept). `ManifestKind` keeps its constants (`COMPONENT`, ...), their category, and the class `Node.class` for the seven node kinds. `Item.Kind.from`, `NodeTypes.kindName` and `ElementIndexFactory.kindOf` read `getKind()`; `instanceof Hosting node` becomes `!node.getApplications().isEmpty()` or a read of the set; `instanceof Using` likewise; `instanceof Parent` becomes `NodeKinds.holdsAnything(kind)` where the flag means "can hold" (`KernelGraph` `parent`, `GetViewsQuery`, `DetailedViewpointService`, `Workspace.Utilities`, `WorkspaceFactory`, `PlateauFoldService`), which is what the class test said.
  - Rationale: R-1 and the wave's purpose; the strict reading (unknown key, unknown kind) is what an author sees, so it is reproduced from the table rather than dropped; a deserializer is the one place where a kind meets its keys.
  - Alternatives considered: one class and no per-kind key check (a `uses` on a container becomes silently accepted, a changed refusal: CON-3 forbids); Jackson subclasses of `Node` per kind (the classes stay, R-1 fails); a `kind()` strategy object on `Element` (the test doubles of `ItemKindTest` and `LikeC4Mapper` then need a second parallel model); keeping `System` and friends as thin subclasses with the reason "built-in type" (the wave allows "each kept with its reason", but a subclass with no field is the one-class-per-kind we remove, and `NodeTypes.kindName` would still read the class).
  - Tradeoffs: a custom deserializer to keep correct under native image (IMP-8); about eighty test files that build elements by class change mechanically (IMP-9); the empty `uses`/`applications` sets exist on every node, which `NON_EMPTY` hides on write (CTR-3).
  - Linked PRD IDs: R-1, R-9, R-10, R-11, R-13.

- DEC-4 — The hash and the order of the keys keep the values of today
  - Decision: `Node` has a hand-written `equals`/`hashCode` (the Lombok ones are excluded) where `equals` includes `kind` and `hashCode` does not (the old classes had no `kind` field, so a hash that mixed it in would change every value; leaving it out is still a valid hash): the formula starts from the hash of `AbstractElement` as Lombok wrote it (`callSuper = CALL`, multiplier 59, `type` excluded, as the comment of `AbstractElement.type` says) and then adds the fields the old class of that kind had, in the order of its declaration (`elements` for `solution`, `system`, `container`; `elements` then `uses` for `environment`; `applications` then `elements` for `node`; none for `person` and `component`) with the Lombok formula, so that the value for each kind is the one of the old class (the literals of ASM-1, in `NodeModelGoldenTest`). `@JsonPropertyOrder` puts `kind` first, then `id`, `type`, `name`, `description`, `qualifiers`, `tags`, `relationships`, `replaces`, then `elements`, `uses`/`applications` as the old classes wrote them; `NON_EMPTY` stays the inclusion. A golden test writes one element of each kind and compares the text with the text the old class wrote (recorded before the deletion).
  - Rationale: ASM-1; a changed hash would reorder an output of a workspace that never uses a type, and the wave allows no exception; a changed key order changes what `plateau fold`, the importers and `views` write.
  - Alternatives considered: the generated hash and an accepted reorder (an exception of the byte-identity script: forbidden); sorting the outputs (changes the outputs).
  - Tradeoffs: a formula copied by hand that nobody else reads; it is deleted by a later release that allows the order to change (DEF-3), and `NodeModelGoldenTest` says why it exists.
  - Linked PRD IDs: R-9, R-13.

- DEC-5 — The printed schemas keep their words
  - Decision: `ManifestSchema` generates the content of each kind from `Node.class`, removes the keys that are not those of the kind (`keys`, and `elements` when the kind holds nothing), fixes the `enum` of `kind` to the kind's name, builds `holds` and the `nested` union from the table, and sets the `id` of the content and of the nested form to the string of today (`urn:jsonschema:io:morin:archicode:resource:element:<layer>:<Kind>`, with `<Kind>` the capitalised kind), so `manifest.schema.json` is unchanged. For `query schemas workspace`, a mixin (as run 0234's `SettingsWithoutNodeTypes`) makes the generator describe the items of `Application.elements` and `Technology.elements` as the `Element` accessors and sets their `id` to `...:application:ApplicationElement` and `...:technology:TechnologyElement`, so the golden `workspace.schema.json` is unchanged. Both are named in the code as compatibility strings, with the pointer to DEF-3.
  - Rationale: CON-3 and the P1 criterion say the workspace schema stays as released; the manifest schema is pinned by a golden and by `SchemasIT`; the ids are the only place where deleted classes are visible.
  - Alternatives considered: let the ids change (the byte-identity of `query schemas workspace` fails, and a pinned golden changes: an exception the wave forbids); keep the two interfaces `ApplicationElement` and `TechnologyElement` only for their names (R-1 lists `TechnologyElement.java`; a class kept for a string).
  - Tradeoffs: seven strings that name classes that no longer exist; DEF-3 drops them in a release that accepts the change; Q-2.
  - Linked PRD IDs: R-1, R-9, R-13.

- DEC-6 — What stays of `READ_SCHEMA` and what it is called
  - Decision: the node types (`Person`, `Component`, `Container`, `System`, `Solution`, `Environment`, `Node`), `kinds` and the node entries of `manifestKinds` leave `READ_SCHEMA`: the read check of an element takes its keys from the table (`Element` fields plus `keys` of its kind) and its children from `holds`. The `elements` field of the two layers (`Application`, `Technology`), which `element-index.js:135` and `move.js:39` read to find the kinds a layer holds and which `read-schema.js` resolves at lines 170 and 377, no longer names an interface: it is a spec that names the table (the layer's `top` kinds of `NODE_KINDS`), or the two readers look the top kinds up in `NODE_KINDS` directly; either way the three readers of ASM-6 and the two resolutions are covered by the one table. What stays is the keys of everything that is not a node (`View`, `Story`, `Plateau`, `Patch`, `Workspace`, `Settings`, `NodeType`, the formatters, the styles, the facets, `Relationship`, `Element`'s own fields): a hand-written mirror of classes that are not nodes, still checked by `EditorReadSchemaTest`, whose node cases now compare `node-kinds.json` with the keys of `Node` instead. That constant is renamed `FILE_KEYS` (the file `core/read-schema.js` keeps its path, which `tags.path` of the model and `layers.json` name), the markers `// FILE_KEYS begin`/`end`, and `names.json`, `java-names.json`, the comments and the folder `CLAUDE.md` files follow. `grep -c READ_SCHEMA src/main/editor/core/read-schema.js` prints 0.
  - Rationale: R-3 asks that the page read the node rules from the declared types and not from a mirror; the rest of the table does not mirror a rule of nesting and is not a node rule; the criterion offers "0 or the file is gone" and the file still has a job.
  - Alternatives considered: delete the file and read the keys of `Plateau`, `Settings` and the rest from a generated schema (the same generator problem as DEC-2, for keys of classes that this wave does not touch); leave the constant and the grep at 9 (R-3 fails).
  - Tradeoffs: the rename is partly cosmetic (the constant still mirrors classes): Q-1 records it so that the gate agent reads the same reasoning, and `EditorReadSchemaTest` becomes `EditorFileKeysTest` (a rename of the class with its pinned name in the model's `impact-questions.json`, DEC-9).
  - Linked PRD IDs: R-3.

- DEC-7 — The manual and the guide
  - Decision: the manual gets one section `Node types` in the Reference, under `Workspace` after `Manifest formats and kinds` (`src/doc/README.adoc`, near line 1215), with an anchor in `manual-anchors.json`: how to declare a type (`settings.node-types` with `label`, `shape`, `holds`, `layer`, the five shapes), the table of the seven built-in types (their labels and shapes; a built-in declared again overrides the label and shape and nothing else), how a manifest says its type (`kind` stays the structural word, `type` is the type), the rule of depth (the tree of ids, `holds` checks one level), the one warning (the type that is not declared, told only when the workspace declares at least one) and the two errors (held by a type that does not hold it; a declared type with no label or an unknown shape), and the editor's behaviour (the Type row, the order of the tree). The sentences are copied from the cases files, not written again. `archicode guide` gets a short block in `guide.md` under `Manifests` that says the same in the guide's voice and lists the same names, with a `# file:` block of a typed manifest that the guide's corpus test loads. The existing sections of `Application Layer` and `Technology Layer` get one sentence each that points at the new section.
  - Rationale: R-6 and R-7; the manual and the guide today say nothing of the feature.
  - Alternatives considered: a new top-level chapter (the types are a property of the workspace, the Reference has the place); a guide generated from the manual (no such tool).
  - Tradeoffs: the manual voice tests (`manual-voice.test.js`, `manual-skeleton.test.js`) and `CommandReferenceTest` constrain the wording; the section is written to pass them and they are run.
  - Linked PRD IDs: R-6, R-7.

- DEC-8 — One shipped example, and the pins of the refusals
  - Decision: a new workspace `src/doc/examples/domain_node_types` (invented: a shop whose `domain`, `service` and `module` nest three deep in the application layer, an `actor` with `shape: person`, and a technology tree of `cluster` and `vm`), with `settings.node-types` using `label`, `shape` and `holds`, and manifests using `type`. Because `ManualExamplesTest` and `ShippedFilesTest` walk only a file named exactly `.archicode.yaml`, and the other-name loaders of both tools open a workspace file alone as the `.archicode.yaml` of an empty folder, the whole example (workspace file and manifests) is loaded by a test of its own in each tool, a copy into a temporary folder named `.archicode.yaml` in the way of `NodeTypesFixtureTest` and `node-types-fixture.test.js`, with no error and no warning, and the workspace file alone must still open in the other-name loaders (no exception entry); the manual includes it. The refusals are pinned, one `error:` line and no stack trace, in the existing cases files (`node-type-cases.json`, `node-type-look-cases.json`): each of the three sentences of run 0234 and the shape sentence has a case read by a Java and a node test; where a case is missing for one of `type`, `holds`, `shape` or `label`, the run adds it with a fixture in `src/test/resources/node-types` and a line in the end-to-end check of the `error:` form (`MistakeSweepTest` style).
  - Rationale: R-4 and R-5, and the root rule "every file the repository ships is loaded by the command line and by the editor in a test; what fails today is pinned by a test that checks the author's message".
  - Alternatives considered: reuse the fixtures of runs 0234 to 0238 as the example (they are test fixtures, not something the manual can show); one example per form (four near-copies).
  - Tradeoffs: one more workspace for the byte-identity script's walk (it walks only a file named exactly `.archicode.yaml` (Q-4), so the example, named otherwise, is not compared and no line is added).
  - Linked PRD IDs: R-4, R-5.

- DEC-9 — The model of ArchiCode
  - Decision: `docs/architecture/manifests/archicode.yaml` is updated: the component `read_schema` is renamed `file_keys` in description only (its id and path stay, so the references and `tags.path` hold) and says what it still mirrors; a component `node_kinds` (path `src/main/resources/io/morin/archicode/resource/element/node-kinds.json`) is added under `archicode.contracts.couplings`, with relationships to `archicode.commandline.resource` (`reads`) and to `archicode.editor.core` (`reads`, embedded by the build); the description of `archicode.commandline.resource` names `Node` as the one class of element and lists the classes the wave removed. `impact-questions.json` changes where the old name is asked (Q05 asks "I change the table of kinds: who reads it?") and gets one question for `node_kinds`. `ArchitectureDriftTest` and `ArchitectureImpactTest` are run; the sample `samples/archicode.yaml` is built from `docs/architecture` by the build and needs nothing else.
  - Rationale: R-8; the model keeps its paths and ids so nothing that points at it breaks.
  - Alternatives considered: a component per removed class (the model is by package and by part, not by class); leaving the model as it is (R-8 fails).
  - Tradeoffs: Q05's text changes, which the P2 gate allowed only "where a removed class is named"; the P3 gate has no such limit.
  - Linked PRD IDs: R-8.

# Repository Impact

- IMP-1 — The table and `NodeKinds`
  - Path(s): `src/main/resources/io/morin/archicode/resource/element/node-kinds.json` (new), `src/main/java/io/morin/archicode/resource/element/NodeKinds.java` (new), `src/main/resources/application.properties` (line 8, include the file).
  - Change type: additive
  - Why impacted: DEC-2.
  - Linked PRD IDs: R-2, R-3, R-11
  - Risks / notes: a native-image run loses the file if the include is missing (RISK-5).
- IMP-2 — The one class and its reader
  - Path(s): `.../resource/element/Node.java`, `NodeDeserializer.java` (new); `AbstractElement.java`, `Element.java` (modify); `Parent.java` (modify, moves to `resource/element`); deleted: `application/{ApplicationElement,Component,Container,ContainerElement,Person,Solution,SolutionElement,System,SystemElement}.java` (`Nesting.java` stays, rewritten), `technology/{Environment,EnvironmentElement,Hosting,Node,NodeElement,TechnologyElement,Using}.java`; `Application.java`, `Technology.java` (modify).
  - Change type: modify and remove
  - Why impacted: DEC-3, DEC-4.
  - Linked PRD IDs: R-1, R-13
  - Risks / notes: RISK-1, RISK-2.
- IMP-3 — The rules read the table
  - Path(s): `application/Nesting.java` (rewritten, no `JsonSubTypes`), `workspace/ElementIndexFactory.java`, `workspace/NodeTypes.java`, `manifest/ManifestKind.java`, `manifest/ManifestConverter.java`, `manifest/ManifestSchema.java`, `MapperFactory.java`, `ArchiCodeException.java` (`subTypeNames` and the import of `JsonSubTypes` removed; the two translations changed only if ASM-3 fails).
  - Change type: modify
  - Why impacted: DEC-2, DEC-3, DEC-5.
  - Linked PRD IDs: R-2, R-9
  - Risks / notes: the sentences are checked by `ArchiCodeExceptionTest`, `MistakeSweepTest`, `LayerLoaderTest` and the cases files.
- IMP-4 — The `instanceof` of the removed interfaces
  - Path(s): `viewpoint/kernel/{KernelGraph,KernelViewpointFactory}.java`, `cli/{GetGraphQuery,GetViewsQuery}.java`, `workspace/{DanglingReferences,Removal,WorkspaceFactory,PlateauFoldService}.java`, `viewpoint/detailed/DetailedViewpointService.java`, `resource/workspace/Workspace.java`, `viewpoint/Item.java`, `importer/LikeC4Mapper.java`.
  - Change type: modify
  - Why impacted: DEC-3.
  - Linked PRD IDs: R-1, R-13
  - Risks / notes: `LikeC4Mapper` builds one class per kind (lines 341-344) and reads `Nesting`; it builds `Node`s now.
- IMP-5 — The workspace schema mixin
  - Path(s): `cli/GetSchemasQuery.java`, a mixin class next to `SettingsWithoutNodeTypes`.
  - Change type: modify
  - Why impacted: DEC-5.
  - Linked PRD IDs: R-9, R-13
  - Risks / notes: the golden `workspace.schema.json` and `SchemasIT` are the check.
- IMP-6 — The page reads the table
  - Path(s): `src/main/editor/core/read-schema.js` (the node types, `kinds` and the node entries of `manifestKinds` leave; the constant is renamed), `src/main/editor/model/element-index.js`, `src/main/editor/application/move.js`, `src/main/editor/model/node-types.js`, `src/main/editor/page.html` and `scripts/build-editor.mjs` (the embed), `src/main/editor/layers.json` if a part is added, `src/main/editor/names.json`, `java-names.json`.
  - Change type: modify
  - Why impacted: DEC-2, DEC-6.
  - Linked PRD IDs: R-3, R-10
  - Risks / notes: the page's output for a workspace is compared with the released page by the node suite (`--check-identical`); no sentence changes.
- IMP-7 — The cases
  - Path(s): `src/test/javascript/viewpoint-kernel/layer-checks-cases.json` (the block `nesting` leaves), `layer-checks.test.js`, `src/test/java/.../workspace/LayerLoaderTest.java`, `node-type-cases.json` and `node-type-look-cases.json` (cases for the refusals, DEC-8), `src/test/java/.../manifest/EditorReadSchemaTest.java` (renamed `EditorFileKeysTest`, node cases compare the table with `Node`), a new `NodeKindsTest` and `NodeModelGoldenTest`.
  - Change type: modify
  - Why impacted: CON-1, DEC-2, DEC-4.
  - Linked PRD IDs: R-3, R-5, R-10
  - Risks / notes: none beyond DEC-2.
- IMP-8 — Native image
  - Path(s): `src/main/resources/META-INF/native-image/io.morin.archicode/*/reflect-config.json`.
  - Change type: modify
  - Why impacted: R-11, CON-6.
  - Linked PRD IDs: R-11
  - Risks / notes: `NativeReflectionConfigTest` fails on a class named in the file that no longer exists and on a model class that is not listed; the native job runs only on CI (RISK-5).
- IMP-9 — The tests that build elements by class
  - Path(s): about 80 files of `src/test/java` (`System` 47, `Container` 19, `Solution` 15, `Node` 15, `Environment` 9, `Person` 7, `Component` 6).
  - Change type: modify
  - Why impacted: DEC-3.
  - Linked PRD IDs: R-1
  - Risks / notes: mechanical; a test helper (`Nodes.system("id")`...) in `src/test/java` keeps the diffs short; the architecture tests that name a removed class are covered by IMP-11.
- IMP-10 — The manual, the guide, the example
  - Path(s): `src/doc/README.adoc`, `src/test/javascript/manual-anchors.json`, `src/main/resources/guide/guide.md`, `src/doc/examples/domain_node_types/**` (new), `src/test/resources/node-types/**` (the missing refusal fixtures).
  - Change type: additive
  - Why impacted: DEC-7, DEC-8.
  - Linked PRD IDs: R-5, R-6, R-7
  - Risks / notes: `CommandReferenceTest` regenerates the command reference between its markers and must stay green; the guide's corpus test loads its blocks.
- IMP-11 — The model and the folder files
  - Path(s): `docs/architecture/manifests/archicode.yaml`, `src/test/javascript/architecture/impact-questions.json`, `CLAUDE.md` (root: the rule on the editor's `READ_SCHEMA`), `src/main/java/io/morin/archicode/CLAUDE.md`, `src/main/java/io/morin/archicode/workspace/CLAUDE.md`, `src/main/editor/CLAUDE.md`, `src/main/editor/application/CLAUDE.md`, `src/test/CLAUDE.md` if it names the test.
  - Change type: modify
  - Why impacted: DEC-9, R-12.
  - Linked PRD IDs: R-8, R-12
  - Risks / notes: no wave, run or date in them (a grep closes the run).

# Canonical Impact

Not applicable — no canonical registers declared: `docs/` has no `CLAUDE.md` and no `adr`, `arc` or `dom` register (`ls docs` shows `architecture`, `fixtures`, `run`, `wav`). The model of ArchiCode in `docs/architecture` is not a canonical register in that sense; it is DEC-9's work, and `ArchitectureDriftTest` and `ArchitectureImpactTest` read it.

# Data Model and Contracts

- CTR-1 — The table of kinds
  - Current contract: the nesting rule is the `@JsonSubTypes` of six interfaces, read by `Nesting` through reflection and mirrored by hand in `READ_SCHEMA.kinds` and in the block `nesting` of `layer-checks-cases.json`.
  - Proposed contract: `node-kinds.json`, a map `kind -> { layer, holds, top, keys }` in the order of the built-ins; the only statement of the structural rule; read by `NodeKinds` and by the page.
  - Affected files: IMP-1, IMP-3, IMP-6, IMP-7.
  - Migration or compatibility notes: the contents equal the rule of today; `NodeKindsTest` compares them with the annotations in S1 and, in S2, with the behaviour of `Node` (every kind in a row, every key accepted and every other refused).
  - Linked PRD IDs: R-2, R-3
- CTR-2 — The Java model of a node
  - Current contract: twelve classes and seven interfaces; the discriminant `kind` is the Jackson type id.
  - Proposed contract: one `Node` with `getKind()`, `getElements()`, `getUses()`, `getApplications()`; `kind` is a property written first; the reader is `NodeDeserializer`.
  - Affected files: IMP-2, IMP-4, IMP-9.
  - Migration or compatibility notes: internal; no file format changes.
  - Linked PRD IDs: R-1
- CTR-3 — The written manifest
  - Current contract: an element is written `kind`, then the keys of its class, with `NON_EMPTY`.
  - Proposed contract: the same text, byte for byte (DEC-4).
  - Affected files: IMP-2; the golden test of DEC-4.
  - Migration or compatibility notes: a file read and written again is unchanged; `plateau fold` and the importers write the same text.
  - Linked PRD IDs: R-9
- CTR-4 — The printed schemas
  - Current contract: `query schemas manifest` and `query schemas workspace` print `id` strings that are class names.
  - Proposed contract: the same strings, built from the table (DEC-5).
  - Affected files: IMP-3, IMP-5, the two goldens (unchanged).
  - Migration or compatibility notes: none; DEF-3 is the day they may change.
  - Linked PRD IDs: R-9, R-13
- CTR-5 — The refusals of a type
  - Current contract: three sentences about types (warning, held, no label) and the shape sentence, told by Java and by the page from `node-type-cases.json` and `node-type-look-cases.json`.
  - Proposed contract: unchanged text; each has a case, a fixture and a pinned `error:` line (DEC-8).
  - Affected files: IMP-7, IMP-10.
  - Migration or compatibility notes: none.
  - Linked PRD IDs: R-5

# Interfaces and Behavior

- IF-1 — A file of the author: unchanged. A key or a kind that is wrong gets the sentence of today (`unknown key ... (known: ...)`, `unknown kind ... under ... (known: ...)`, `unknown kind ... with no header.parent (known: ...)`). A type that is not declared is a warning only in a workspace that declares at least one.
- IF-2 — `archicode query schemas manifest|workspace`: unchanged bytes (DEC-5).
- IF-3 — `archicode guide`: a new block says how a type is declared (DEC-7); the command's output otherwise unchanged, and no command reference line changes.
- IF-4 — The page: unchanged behaviour; its rules come from the embedded table; a workspace opened from `file://` works as before (the table is a constant of the page, no `fetch`).
- IF-5 — `NodeKinds` (Java): `kinds()`, `layerOf(kind)`, `holds(kind)`, `heldAtTheTop(layer)`, `keysOf(kind)`, `holdsAnything(kind)`; the same questions the page's `NODE_KINDS` answers.

# Flows and Processing Logic

- FLOW-1 — Reading an element
  - Trigger: a manifest is read (command line) or the layer loader reads a candidate (page).
  - Steps: the content gets its `kind` (the header's, or its own when nested); `NodeDeserializer` looks the kind up in the table; checks the keys of the content against `keys` of the kind; reads the children and checks each child's kind against `holds` of the parent's row (at the top, against `top` of the layer); builds the `Node`; `ElementIndexFactory` indexes it and, for a candidate declared under a parent by `header.parent`, applies the same `holds` rule and tells `unknown kind ... under ...`; `NodeTypes.problems` then checks the type rules (the warning and the held error) and the labels.
  - Branches / failure paths: an unknown kind, an unheld kind or an unknown key gives one `ArchiCodeException`, which `ArchiCodeException.unreadable` writes as the sentence of today; a file with several faults still gets the faults of a layer together, sorted by reference, as `ElementIndexFactory` does.
  - Final output / rendered result: an index of `Node`s per layer, the same tree and the same ids as before.
  - Linked PRD IDs: R-1, R-2, R-10

```plantuml
@startuml
start
:manifest content + header.kind;
:look the kind up in node-kinds.json;
if (kind in the table, and held by the parent / the layer top?) then (no)
  :InvalidTypeIdException\n(message form of today);
  stop
endif
if (every key in element keys + keys of the kind?) then (no)
  :UnrecognizedPropertyException\n(known = keys of the kind);
  stop
endif
:read children, each checked against holds;
:build Node;
:ElementIndexFactory: index, header.parent rule;
:NodeTypes.problems: warning / held / label;
stop
@enduml
```

The reviewer validates that every refusal exits through the exception the translation already knows, and that the type checks stay after the structural ones, as in the page.

- FLOW-2 — The page opens a workspace: the layer loader and the read checks take the kinds from `NODE_KINDS`; the Type row, the move check and the tree read it too; nothing is fetched.
- FLOW-3 — The build: `npm run editor:build` reads `node-kinds.json` and embeds it in `standalone.html`; `./mvnw` packages the same file in the jar; the native image lists it.

# Reliability, Performance, and Scalability

- The table is read once at class load (a few hundred bytes); the deserializer does one lookup per element, which is cheaper than the reflection `Nesting` does today.
- A custom deserializer is the one new place where a malformed file could give a stack trace instead of a sentence: the cases of FLOW-1 each have a test that the exception is the known one (ASM-3), and the sweep of mistakes (`MistakeSweepTest`) runs over it.

# Security and Privacy

Nothing material: no new input, no network, no secret. A manifest is still data read by a strict reader that refuses what it does not know. The example is invented (CON-4).

# Observability and Verification

Per stage, then once at the end (the whole suites run in the verification, not in the tasks):

- S1: `NodeKindsTest` (table against the annotations), `LayerLoaderTest`, `layer-checks.test.js`, `ManifestSchemaTest` and `GetSchemasQueryTest` (goldens), `node scripts/check-editor.mjs --layers`, then `scripts/byte-identity.sh`.
- S2: `NodeModelGoldenTest` (literals of ASM-1) and the golden write test (DEC-4) written before the deletion; `ArchiCodeExceptionTest` and `MistakeSweepTest` through the new reader; `SchemasIT`, `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureImpactTest`; `grep -rnE "instanceof (Solution|Container|Component|Person|System|Node|Environment|Technology|Hosting|Using|Parent)\b" src/main/java | wc -l` prints 0; `git ls-files | grep -cE "(Solution|SystemElement|ContainerElement|SolutionElement|EnvironmentElement|NodeElement|TechnologyElement)\.java"` prints 0; `grep -c JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java` prints 0 (the file may have moved: the grep runs on `Nesting.java` wherever it is, and the plan states its path); `scripts/byte-identity.sh`.
- S3: `CommandReferenceTest`, the manual tests (`src/test/javascript/manual-*.test.js`), `GuideTest`, `GuideCorpusTest`, `ManualExamplesTest`, `ShippedFilesTest`, the editor's shipped-files test, the new example in both tools, the pinned `error:` lines.
- Whole: `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage` (no number lower in `scripts/editor-coverage-floor.json`), `npm run editor:check`, `npm run format:check`, `npm run lint`, `scripts/byte-identity.sh` with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, `grep -c READ_SCHEMA src/main/editor/core/read-schema.js` printing 0. The native job is CI's; locally, `NativeReflectionConfigTest` and the include in `application.properties` are what can be checked.

# Deployment and Rollout

Code-only, no data migration, no change of a file the author writes. Compatibility is the point of the run: the same files load, fail and write as before. No tag, no release. Rollback is a revert of the run's commit; S1 and S2 are separable commits of the working tree only if the plan keeps them in order (the wave commits one commit per run).

# Risks and Tradeoffs

- RISK-1: the hash of an element changes and an output reorders (ASM-1). Mitigation: `NodeModelGoldenTest` literals and DEC-4; `scripts/byte-identity.sh` right after S2.
- RISK-2: an error sentence changes (a key or a kind). Mitigation: ASM-3's test first, then `ArchiCodeExceptionTest`, `MistakeSweepTest`, `LayerLoaderTest`; the table's `keys` come from the old classes' known keys, listed in `NodeKindsTest`.
- RISK-3: a schema `id` or a key order of the generated schema changes. Mitigation: DEC-5's strings and the goldens; `SchemasIT`.
- RISK-4: the build of the page cannot embed the file (ASM-4). Mitigation: the fallback of ASM-4, and the check `--check-identical` on the page.
- RISK-5: the native image fails on the deserializer or on the missing resource and nothing local sees it. Mitigation: IMP-8, CON-6, `NativeReflectionConfigTest`; the run's verification says the native job is not run locally; the wave's risk list already names it.
- RISK-6: the run is large for one execution: about 80 test files and the model change together. Mitigation: DEC-1 stages, a test helper (IMP-9) to keep the mechanical diff reviewable, and the plan makes S2 the only task chain that is `review_after`.
- RISK-7: the rename of `READ_SCHEMA` reads as a way around the criterion (Q-1). Mitigation: the substance moves (the kinds and the node keys leave the mirror), and the verification text names what remains and why.
- RISK-8: the manual's wording fails a voice or skeleton test. Mitigation: those tests run in S3, before the end.

# Open Questions

None open. Each question the design raised is resolved below, and each is reversible.

- Q-1 (resolved, a tradeoff judged by the run): R-3 asks `grep -c READ_SCHEMA` to print 0 "or the file is gone", and the file still mirrors the keys of non-node classes. Decision: DEC-6, the constant is renamed `FILE_KEYS` after the node rules leave it. Evidence: ASM-6 lists the three readers of `READ_SCHEMA.kinds`; the types that stay are `Plateau`, `Workspace`, `Settings` and the like, which this wave does not touch and whose generator-based replacement would be a second run's worth. Reversible: a later wave may generate them and delete the file.
- Q-2 (resolved, a tradeoff): the `id` strings of the printed schemas name deleted classes. Decision: keep them as compatibility strings (DEC-5), because CON-3 and the P1 criterion forbid a change of `query schemas workspace` and the manifest golden is pinned. Reversible: DEF-3.
- Q-3 (resolved): R-1 lists seven files, not the five concrete classes `System`, `Container`, `Component`, `Person`, `Environment` and the old `Node`. Decision: all go. Evidence: with `Solution` gone, `solution` needs a class that is not `System`; the only consistent set is one class. The wave table says "the seven classes gone or each kept with its reason", and no reason to keep another survived DEC-3.
- Q-4 (resolved, checked in the script): `scripts/byte-identity.sh` walks `find src -name .archicode.yaml`, so only a file named exactly `.archicode.yaml` is compared with the jar of archicode-0.19.0; the earlier node-type fixtures (`src/test/resources/node-types`, `technology-typed`, `application-typed`) are named `<name>.archicode.yaml` and are not walked, which is why the lists never changed for them. A manual example whose workspace file is `.archicode.yaml` and declares `settings.node-types` would be walked, the base refuses it, and it would be DIFFERENT. Decision: the example of the manual keeps its workspace file under a name other than `.archicode.yaml` (as those fixtures do) and the manual shows it with `-w`; no line is added to the exceptions or the new-files list. Reversible.
- Q-5 (resolved): whether a form of a node with no plumbing kind belongs here. Decision: no (DEF-1): it is a new accepted form, and CON-3 asks no change of what is accepted.

# Deferred Work

- DEF-1 to DEF-5 are opened as GitHub issues on tmorin/archicode at the hand-off (a human step outside the plan), not written under `docs/bkg`.
- DEF-1: an application node written with no structural kind (`kind: node` in the application layer, a type at the top), which the one class would allow (run 0237 DEC-1, RISK-7 there).
- DEF-2: generate the keys of the non-node classes of `FILE_KEYS` instead of mirroring them, and delete the file (Q-1).
- DEF-3: drop the compatibility `id` strings and the hash formula of DEC-4 in a release that allows the schemas and the order to change (Q-2, DEC-4).
- DEF-4: fold `AbstractElement` into `Node` (nothing else extends it once the kinds are one class).
- DEF-5: the `layer` of a type as a check (run 0234 DEF-1), the type in the comparison of plateaus (run 0234 DEF-5, kernel), the declared shape of an opened box (run 0235 DEF-2), an editor form to declare a type (run 0238 DEF-4) and a Type field on the Details form (run 0236 DEF-1): carried, as open GitHub issues.

# File Placement and Frontmatter

Saved as `docs/wav/wav-036-free-node-types/run/run-0239-one-node-model-and-docs/tdd-0239-one-node-model-and-docs.md`, with `type: tdd`, `run: 0239`, `wave: 036`, `status: draft`, `owner`, `date` and `related` in the frontmatter, as the TDDs of runs 0234 to 0238. The run's status is `designing` in `run-0239-one-node-model-and-docs.md`.
