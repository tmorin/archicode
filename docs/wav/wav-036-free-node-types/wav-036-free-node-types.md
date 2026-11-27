---
type: wave
wave: 036
status: completed
date: 2026-11-24
related:
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
  - docs/wav/wav-035-maven-builds-kernel-and-page-likec4-import/wav-035-maven-builds-kernel-and-page-likec4-import.md
---

# Wave 036 — Free node types

## Purpose

An author declares the types of their architecture in `.archicode.yaml` (a label, a shape, optionally what each type holds) and nests nodes of those types as deep as they like in the application layer and in the technology layer, with one model of node under both. A type that is not declared is accepted as a free word. Today's seven kinds are the built-in types, so every file the repository ships reads, renders and saves as before, and the command line and the editor say the same sentences about types. The views `overview`, `detailed`, `deep` and `map` follow the depth of the tree of ids and draw each node with the label and the shape of its type.

## Non-Goals

- No change of a command's output on a shipped workspace: `scripts/byte-identity.sh` stays green with `scripts/byte-identity-exceptions.txt` and `-stdout-changes.txt` unchanged by the wave (`-new-files.txt` may only gain the file of a new command or a new field, and each run names it).
- No required declaration, and no migration of the shipped manifests to the new words: the built-in kinds stay valid for good.
- No change of the Rust kernel beyond what a run proves it needs (the studies found it reads references, `layer`, `applications` and `uses`, not the value of the kind). A change of its ABI is additive and goes through `CONTRACT_VERSION`.
- No new viewpoint, no change of what `detailed`, `deep` or `map` select: only the label and the shape come from the type; the structure comes from the tree, as today.
- No rule on the depth of nesting and no cycle of types: `holds` is optional and checks one level.
- No tag and no release.
- No change of the importers' mapping (Structurizr, LikeC4): they still write the built-in kinds.

## Decision Prerequisites

None open. The author has decided: the declarations live in `.archicode.yaml`, are optional, and the views follow the depth of the tree. The assumptions below are taken as defaults and listed in the open questions.

## Open questions

Each has a proposed default; none blocks the start.

- The name of the settings block. Default: `settings.node-types`, a map from a type name to `{label, shape, holds, layer}`; the run W-1 reads the rules of `.archicode.yaml` and may change the name with one line in its document.
- The name of the field that carries the type in a manifest, since `kind` is the manifest kind and the Jackson discriminant. Default: `type`, beside `kind: archicode.morin.io/node`; the built-in kinds still read as they are written.
- Whether `person` keeps its drawing through a declared `shape: person`. Default: yes, the built-in type `person` declares it.
- Whether a node of the application layer may later be deployed on a technology node by holding its place (instead of the `applications` references). Default: no, the references stay; the wave does not decide it.
- Whether `uses` is allowed on any technology node or on a node of a declared type. Default: on any node of the technology layer, as the rule of the layer; W-2 proves it with the Map and the derived dependencies.
- Whether the plateaus may redeclare a type (a plateau that renames the label of a type). Default: no, the declarations are the workspace's; a plateau cannot patch `settings`.

## Wave Manifest

```yaml
wave_manifest:
  wave: 036
  slug: free-node-types
  status: completed
  sources: []
  phases:
    - id: P1
      name: Declared types and the technology layer
      gate:
        criteria:
          - '`.archicode.yaml` accepts a `settings.node-types` block, `query schemas workspace` stays byte for byte as released (the block is read and checked but kept out of that schema), and a workspace that declares a type with a label, a shape and `holds` loads with `views generate`, `query graph` and `query views` exiting 0 on a fixture of `src/test/resources` that W-1 adds'
          - 'the sentences about types are the same in the two tools: one JSON cases file under `src/test/javascript/viewpoint-kernel/` (the file W-1 names) is read by a Java test and by a node test, and holds a case for each of: a type not declared (a `warning:` line, only when the workspace declares at least one type), a node held by a type that does not hold it (one `error:` line naming the type and the holder), and a declared type with no label'
          - 'a technology node of a free type (`cluster` or `vm`, declared in the fixture) nested in a node of another free type, in an environment, loads, appears in `query graph` with its type, is drawn by the Map of the technology layer with the label and the shape of its type, and the applications it hosts and the `uses` scope of its environment give the same derived dependencies as the same tree written with `kind: node` (a test compares the two outputs)'
          - 'a `detailed` and a `deep` view on a tree of free types name each node by the label of its type and select the same elements as the same tree with the built-in kinds; the depth is the number of ids of the path (a test on the fixture)'
          - '`grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l` prints at most 3 (13 on the starting repository, commit d1894e9)'
          - '`scripts/byte-identity.sh` exits 0 with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, and `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check` and `npm run lint` exit 0'
          - 'the editor opens the technology fixture of the wave, shows its environments, nodes and their free types on the page Environments, and creates, renames, moves and deletes a node of a free type, each in a node test (`npm run test:unit`); `EditorReadSchemaTest` passes'
    - id: P2
      name: The application layer
      gate:
        criteria:
          - 'an application fixture that declares `domain`, `service` and `module` (with `holds` on `domain` and `service`) and nests them three deep loads with `views generate`, `query graph` and `query views` exiting 0, and the four viewpoints draw it with the labels and the shapes of the types; a node of `person`-shaped type is drawn as a person'
          - '`grep -rnE "instanceof (Solution|Container|Component|Person|System)\b" src/main/java | wc -l` prints 0 (5 on the starting repository, commit d1894e9)'
          - 'a manifest of the built-in kinds (`kind: archicode.morin.io/solution`, `system`, `container`, `component`, `person`) loads and saves with the same bytes as before: `scripts/byte-identity.sh` exits 0 with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, and `docs/architecture` loads with `ArchitectureDriftTest` and `ArchitectureImpactTest` passing with `impact-questions.json` changed only where a removed class is named'
          - 'the editor creates, renames, moves and deletes a node of a free type in the application layer and keeps the order of the navigation of the declared types: node tests, `npm run test:unit` and `npm run test:coverage` exit 0, `git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json` shows no number lower than before, and `EditorReadSchemaTest` passes'
          - '`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check` and `npm run lint` exit 0'
    - id: P3
      name: One model of node
      gate:
        criteria:
          - 'one class of node carries the two layers: the files `Solution.java`, `SystemElement.java`, `ContainerElement.java`, `SolutionElement.java`, `EnvironmentElement.java`, `NodeElement.java` and `TechnologyElement.java` of `src/main/java/io/morin/archicode/resource/element/` no longer exist (`git ls-files | grep -cE` of those names prints 0; 7 on the starting repository, commit d1894e9)'
          - 'the nesting rules are read from the table of types, once: `Nesting.java` has no `@JsonSubTypes` lookup (`grep -c JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java` prints 0), and the editor reads the rules from the declared types: `grep -c "READ_SCHEMA" src/main/editor/core/read-schema.js` prints 0 or the file is gone'
          - 'every shipped workspace and sample (`scripts/byte-identity.sh` list, `src/doc/examples/*`, `docs/architecture`, Brightcart) loads in the command line and in the editor in a test, and the new forms (`settings.node-types`, `type`, `holds`, `shape`) each have an example that does: a test loads it in the command line and in the editor, and a test pins the `error:` line of a refused form (one line, no stack trace)'
          - 'the manual (`src/doc/README.adoc`) says how to declare a type, what is built in, and what the warning means; `archicode guide` lists the same; `manual-anchors.json` and the manual tests pass; the model of ArchiCode under `docs/architecture` names the classes the wave added and removed, and the page `Open the ArchiCode model` still builds from it'
          - '`scripts/byte-identity.sh` exits 0 with `git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` printing nothing, `CommandReferenceTest` passes, and `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check` and `npm run lint` exit 0'
  runs:
    - id: W-1
      slug: node-type-registry
      phase: P1
      depends_on: []
      run: 0234
      delegation: standard
      likely_paths:
        - 'src/main/java/io/morin/archicode/manifest/**'
        - 'src/main/java/io/morin/archicode/workspace/**'
        - 'src/main/java/io/morin/archicode/resource/element/**'
        - 'src/main/java/io/morin/archicode/cli/**'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/resources/META-INF/native-image/**'
        - 'src/main/editor/**'
        - 'src/doc/README.adoc'
        - 'src/test/javascript/viewpoint-kernel/**'
        - 'src/test/**'
      focus: 'declare node types in .archicode.yaml, with today''s kinds as the built-in ones, and get the same sentences about them from the command line and the editor'
    - id: W-2
      slug: technology-typed-nodes
      phase: P1
      depends_on: [W-1]
      run: 0235
      delegation: hard_judgment
      delegation_reason: 'reshapes the model of the technology layer, read by 105 shipped files that must stay valid, and the plateau fold and layered load, with the byte-identity of every output as the only proof'
      likely_paths:
        - 'src/main/java/io/morin/archicode/resource/element/technology/**'
        - 'src/main/java/io/morin/archicode/workspace/**'
        - 'src/main/java/io/morin/archicode/viewpoint/**'
        - 'src/main/java/io/morin/archicode/rendering/**'
        - 'src/main/java/io/morin/archicode/cli/GetGraphQuery.java'
        - 'src/main/java/io/morin/archicode/manifest/**'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/resources/META-INF/native-image/**'
        - 'src/main/editor/**'
        - 'src/test/resources/technology-map/**'
        - 'src/test/**'
      focus: 'nest technology nodes of free types as deep as the author likes, with uses and applications carried by the layer and the views drawn from the declared type'
    - id: W-3
      slug: technology-editor-types
      phase: P1
      depends_on: [W-2]
      run: 0236
      delegation: standard
      likely_paths:
        - 'src/main/editor/**'
        - 'src/test/javascript/**'
        - 'src/main/java/io/morin/archicode/**/EditorReadSchema*'
        - 'src/main/editor/CLAUDE.md'
      focus: 'create, rename, move and delete a node of a free type on the page Environments, with the nesting rules read from the declared types'
    - id: W-4
      slug: application-typed-nodes
      phase: P2
      depends_on: [W-2]
      run: 0237
      delegation: hard_judgment
      delegation_reason: 'reshapes the application model, read by about 270 shipped files that must stay valid, the importers and the model of ArchiCode itself, with byte-identity as the only proof'
      likely_paths:
        - 'src/main/java/io/morin/archicode/resource/element/application/**'
        - 'src/main/java/io/morin/archicode/importer/**'
        - 'src/main/java/io/morin/archicode/workspace/**'
        - 'src/main/java/io/morin/archicode/viewpoint/**'
        - 'src/main/java/io/morin/archicode/rendering/**'
        - 'src/main/java/io/morin/archicode/cli/**'
        - 'docs/architecture/**'
        - 'src/main/resources/META-INF/native-image/**'
        - 'src/main/editor/**'
        - 'src/test/**'
      focus: 'nest application nodes of free types as deep as the author likes, drawn with the label and the shape of their type, the built-in kinds unchanged'
    - id: W-5
      slug: application-editor-types
      phase: P2
      depends_on: [W-3, W-4]
      run: 0238
      delegation: standard
      likely_paths:
        - 'src/main/editor/**'
        - 'src/test/javascript/**'
        - 'src/main/editor/CLAUDE.md'
      focus: 'create, rename, move and delete an application node of a free type in the editor, with the navigation ordered by the declared types'
    - id: W-6
      slug: one-node-model-and-docs
      phase: P3
      depends_on: [W-5]
      run: 0239
      delegation: standard
      likely_paths:
        - 'src/main/java/io/morin/archicode/resource/element/**'
        - 'src/main/java/io/morin/archicode/manifest/**'
        - 'src/main/editor/core/**'
        - 'src/doc/README.adoc'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'docs/architecture/**'
        - 'src/test/**'
      focus: 'one class of node under both layers, the nesting rules read once from the table of types, and the manual and the guide saying how to declare a type'
```

## Phase P1 — Declared types and the technology layer

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-1 | `node-type-registry` | — | declare node types in `.archicode.yaml`, built-in kinds as defaults, same sentences in both tools | `settings.node-types`, the built-in table, the warning and the errors, `query schemas`, the shared cases file | a fixture that declares types loads; the cases file is read by a Java and a node test; byte-identity green |
| W-2 | `technology-typed-nodes` | W-1 | free types nested in the technology layer, `uses` and `applications` by layer | `Technology`, `Environment`, `Node`, `KernelGraph`, `GetGraphQuery`, `DanglingReferences`, `Removal`, `LayerLoader`, the fold, the Map, `Item.Kind`, the shape and the label by declared type | the technology fixture draws and loads; the same tree in built-in kinds gives the same outputs; `instanceof` count down |
| W-3 | `technology-editor-types` | W-2 | the editor edits free technology types | `read-schema.js`, `manifest-kinds.js`, `element-index.js`, `left-panel.js`, the forms, the page Environments | node tests create, rename, move and delete; `EditorReadSchemaTest` green |

**Gate:** the Phase P1 criteria of the manifest.

## Phase P2 — The application layer

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-4 | `application-typed-nodes` | W-2 | free types nested in the application layer | `Solution`, `System`, `Container`, `Component`, `Person` as built-in types, the importers, `docs/architecture` | the three-deep `domain`/`service`/`module` fixture loads and draws; built-in files unchanged; `instanceof` count 0 |
| W-5 | `application-editor-types` | W-3, W-4 | the editor edits free application types | the same editor modules for the application kinds | node tests create, rename, move and delete; the coverage floor does not fall |

**Gate:** the Phase P2 criteria of the manifest.

## Phase P3 — One model of node

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-6 | `one-node-model-and-docs` | W-5 | one class of node, the rules read once, the manual | the duplicated element classes, `Nesting`, the editor mirror, the manual, the guide, the model of ArchiCode | the seven classes gone or each kept with its reason; the manual and the guide say how to declare a type; every new form has a shipped example that loads in both tools |

**Gate:** the Phase P3 criteria of the manifest.

## Dependency View

```
W-1 -> W-2 -> W-3 --\
         \            W-5 -> W-6
          `-> W-4 ---/
```

## Risks

- **The editor mirror.** `read-schema.js` is written by hand and checked by `EditorReadSchemaTest`; W-3 and W-5 change it twice, and a rule that moves in Java and not in the mirror fails only in the test. Mitigation: W-1 puts the rules in the shared cases file first.
- **Shared contract cases.** Each rule that changes goes through its cases file (root `CLAUDE.md`); a run that changes a rule without the file is red in one of the two tools.
- **Byte identity.** The stereotype of a drawing is the name of the kind, so a renamed label changes a PlantUML output. The built-in types keep their names and labels exactly; a run that needs an exception stops and asks, the wave does not add one.
- **Native image.** A Jackson model that is less static asks for reflection hints: `NativeReflectionConfigTest` and the Native job of CI prove it, and the native job runs only on CI.
- **Plateaus.** The fold, `replaces` and `header.parent` rules read the kind (`Nesting.holdsAtTheTop`, the `top-level kind` errors of `workspace/CLAUDE.md`); W-2 and W-4 each rewrite the sentence once and keep the shipped plateaus byte-identical.
- **Size.** About 437 shipped files name the built-in kinds. Keeping those words valid is what keeps the wave small; a run that proposes to migrate them is out of scope.

## Completion Criteria

The three phase gates hold, the wave's runs are `completed`, `scripts/byte-identity.sh` is green with the three exceptions files unchanged, and the root `CLAUDE.md` and the folder `CLAUDE.md` files say what is true now (the types, the table of built-in types, the rule of depth) with no wave, run or date in them.
