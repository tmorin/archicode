---
title: Execution Plan — One model of node under both layers, the rules read once, and the manual
status: blocked
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/run/run-0239-one-node-model-and-docs/tdd-0239-one-node-model-and-docs.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0239
wave: 036
---

# Execution Plan: One model of node under both layers, the rules read once, and the manual

Profile TDD+pln: there is no PRD, so R-1 to R-13 are the IDs the TDD labels (section "PRD Traceability"), taken from the clauses of the wave manifest (gate of phase P3 and the root rules). The TDD is the design (DEC-1 to DEC-9, IMP-1 to IMP-11, CTR-1 to CTR-5, IF-1 to IF-5, FLOW-1 to FLOW-3, ASM-1 to ASM-6, RISK-1 to RISK-8; its five questions are resolved inline, none open). The plan commits nothing: the commit, the GitHub issues of the deferred items (DEF-1 to DEF-5) and the pull request are human steps outside it.

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so none stops for a human whether or not the launch carries the autonomy override of this run (an autonomous run of `complete-run` executes the `review_before` and `human_required` tasks without a stop; here there are none, and an override, if the launch carries one, is logged in the run's progress log). The tasks that swap the model (task-006, task-007, task-008) and the one that splits the page's mirror (task-004) change shared components and are `review_after`.

Order (DEC-1): S1 is task-001 to task-004 (the table and its readers, no class changes); the guards of S2 are written on the old classes first (task-005) and the new class and its reader are proved beside the old ones (task-006) before the swap (task-007 for `src/main`, task-008 for `src/test`); S3 is task-009 to task-011. The tasks are a chain: every Java task writes `target/classes` and every page task writes `target/editor-webapp`, so no two run at once.

Tests by zone: a task lists only fast checks (the single test classes or files it writes or changes, a Prettier check of the files it changes, `node scripts/check-editor.mjs --layers`, `./mvnw -q compile` or `test-compile`). Each node check starts with `npm run editor:build` (it needs rustup), because the node suite reads `target/editor-webapp`. Every Maven command runs with `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` (the shell Java is 21). The whole suites (`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check`, `npm run lint`) and `scripts/byte-identity.sh` belong to the Verification Plan and run once at Stage 11 or in the wave phase gate; no task lists them. DEC-1 asks for the byte-identity script after S1 and after S2: it is a heavy suite, so inside the plan the fast guards stand for it (the goldens of the schemas, the hash and write goldens of task-005, the sentence tests), and the script is run by Stage 11 over the whole result; if it finds an output that moved, the escalation rules apply.

Review findings of the TDD (Stage 5, F1 to F9) were not edited into the TDD at drafting; the plan keeps the decision where it binds a task. F1 (the mechanism of the reader: a deserializer for `Node` knows neither its parent nor the layer top, and one that reads `Node` as a bean recurses) binds task-006, which proves a mechanism before anything is deleted; F2 (`ArchiCodeException.unreadable` builds `where` from the path and the location, and `reason` has the branches `missing kind` and the `group` hint) binds task-006; F3 (the old classes had no `kind`, so a `hashCode` that mixes `kind` changes every value: `equals` includes `kind`, `hashCode` does not, and the per-kind formula starts from the hash of `AbstractElement` with the multiplier of Lombok) binds task-005 and task-006; F4 (`move.js` lines 39-40 and `element-index.js` line 135 read `READ_SCHEMA.types` for the `elements` field of the two layers, and `read-schema.js` resolves the `[*ElementInterface]` specs at lines 170 and 377) binds task-004; F5 (`layer-checks.test.js` reads `DOCUMENT.nesting.holds`, line 69, from the cases file: one line, not a second copy) and F6 (the grep prints 31 occurrences in 12 files; the build has a third directive `<!--@parts-->`) are wording and bind the first reading of tasks 003 and 004; F7 (Q-4, how the earlier fixtures pass byte-identity) is settled by the TDD as a decision and binds task-009; F8 (the rename is partly cosmetic: the gate, which reads "0 or the file is gone", is met by substance, because the kinds and the node keys leave the mirror, plus the rename) is stated in the Verification Plan and in task-004; F9 (the deferred items are GitHub issues on tmorin/archicode) is a human step of the hand-off. Stage 9 edited F1 to F7 and F9 into the TDD (and the two dangling or contradicting names it found there, IMP-12 and NodeHashTest) and checked this plan against the repository; the three corrections it made here are gap-009 to gap-011.

## 1. Executive Summary

```yaml
summary:
  status: 'pending'
  product_goal: 'the model of ArchiCode has one class of node under both layers, with the rules of nesting and of keys written once in a table that Java and the page both read; no output of the command line changes; the manual and archicode guide say how a node type is declared, one shipped example of each new form loads in both tools, the refusals are pinned, and the model of ArchiCode and the folder notes say what is true'
  technical_approach: 'S1 without any class change: the table node-kinds.json and NodeKinds, the Java rules and the page read it, READ_SCHEMA loses the nodes. Then the guards recorded on the old classes (hash, written text, sentences), the one class Node and its reader proved beside the old classes, the swap in src/main with the native hints, the mechanical rewrite of the tests. Then the example and the pins, the manual and the guide, the model and the folder notes'
  total_tasks: 11
  parallel_groups: 0
  high_risk_tasks: 2
  human_review_gates: 0
  autonomy_level: 'medium'
  recommendation: 'proceed'
  criteria:
    - 'The files of the seven kind classes of the TDD R-1 no longer exist under src/main/java, and so do the other kind classes and interfaces; the layers hold Node and nothing else (R-1)'
    - 'Nesting.java has no JsonSubTypes (grep -c prints 0), and the nesting rule, the keys of a kind and its layer are written once in node-kinds.json and read by Java and by the page (R-2, R-10)'
    - 'grep -c READ_SCHEMA src/main/editor/core/read-schema.js prints 0 and the page reads the node rules from the table (R-3)'
    - 'The sentences a refused file gets, the id strings of the printed schemas, the order of the outputs that follow the hash and the key order of a written manifest are those of today, with the goldens and the exceptions files of byte-identity unchanged (R-9, R-13)'
    - 'Every shipped workspace, the new example included, loads in the command line and in the editor, and each refusal of a type is pinned by a test of the error line (R-4, R-5)'
    - 'The manual and archicode guide say how a type is declared, what is built in and what the warning means, and the manual tests and the guide corpus pass (R-6, R-7)'
    - 'The model of ArchiCode names the classes the wave added and removed, its sample still builds and the architecture tests pass (R-8)'
    - 'The native image hints list the classes that exist and NativeReflectionConfigTest passes (R-11)'
    - 'The folder notes and the root CLAUDE.md state what is true now, with no wave, run or date (R-12)'
    - 'The commands of the Verification Plan pass at Stage 11 (R-9)'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-13 are the clauses of the wave manifest that the TDD labels; each maps to a DEC and to a task below: R-1 tasks 007 and 008, R-2 tasks 002 and 007, R-3 tasks 003 and 004, R-4 and R-5 task-009, R-6 and R-7 task-010, R-8 task-011, R-9 and R-13 tasks 005 to 008 and the Verification Plan, R-10 tasks 002 to 004, R-11 task-007 (hints) and task-008 (test), R-12 task-011'
    - 'IMP-1 is task-001; IMP-3 is task-002 for the Java readers of the table in S1 and task-007 for the readers of the class; IMP-6 is tasks 003 and 004; IMP-7 is spread over tasks 002, 003, 005, 008 and 009 by file; IMP-2, IMP-4, IMP-5 and IMP-8 are task-006 and task-007; IMP-9 is task-008; IMP-10 is tasks 009 and 010; IMP-11 is task-011'
    - 'The TDD stages S1, S2, S3 map to tasks 001 to 004, 005 to 008, 009 to 011; the guards ASM-1 and ASM-3 are proved before the first deletion, as DEC-1 and DEC-4 say'
  gaps:
    - id: gap-001
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln), so R-1 to R-13 are the TDD labels of wave clauses, not requirements reviewed by a product owner'
      impact: 'low'
      recommendation: 'The plan cites the TDD IDs and the wave clauses; the acceptance criteria are the criteria of phase P3 of the wave'
    - id: gap-002
      type: 'missing_technical_design'
      description: 'Review finding F1: DEC-3 says the deserializer checks the kind against the parent being read and reads the rest as a bean, but gives neither how the parent reaches a deserializer of Node nor how it avoids recursing into itself'
      impact: 'high'
      recommendation: 'task-006 proves a mechanism before the swap: a BeanDeserializerModifier gives the default bean deserializer as the delegate for the plain fields; the parent kind (or the layer top) is carried to the children by an attribute of the DeserializationContext, or by a contextual deserializer; the first test of the task reads a nested file and a refused one and passes the exceptions through ArchiCodeException.unreadable. If neither carries the path and the location, report it: the same-sentences promise then rests on a different design, which is a Stage 10 blocker, not something to guess'
    - id: gap-003
      type: 'missing_technical_design'
      description: 'Review finding F2: ArchiCodeException.unreadable builds where from the path and the location, and reason has two branches the TDD does not name (missing kind, with a null type id, and the group hint)'
      impact: 'medium'
      recommendation: 'task-006 builds the exceptions with the path (wrapWithPath) and the location, and its tests cover unknown kind, kind not held, unknown key, missing kind and the group hint, each compared with the sentence of ArchiCodeExceptionTest, MistakeSweepTest or LayerLoaderTest for the same input, never copied'
    - id: gap-004
      type: 'contradiction'
      description: 'Review finding F3: DEC-4 says the hash includes kind and also that it equals the hash of the old class; the old classes had no kind field'
      impact: 'medium'
      recommendation: 'equals includes kind, hashCode does not; the per-kind formula starts from the hash of AbstractElement as Lombok does (multiplier 59, type excluded) and adds the fields of the old class in the order of its declaration; task-005 records the values on the old classes before any edit and task-006 proves them on Node. If the printed values depend on no field (ASM-1), the hand-written formula is dropped and RISK-1 closes'
    - id: gap-005
      type: 'missing_technical_design'
      description: 'Review finding F4: DEC-6 removes the node types and the kinds from READ_SCHEMA, but move.js and element-index.js read READ_SCHEMA.types for the elements field of the two layers, and read-schema.js resolves the interface specs of that field'
      impact: 'medium'
      recommendation: 'task-004 makes the elements field of the two layers a spec that names the table (or a direct lookup of the top kinds of NODE_KINDS), so the three readers of ASM-6 and the two resolutions in read-schema.js are all covered; the grep of the page prints no READ_SCHEMA'
    - id: gap-006
      type: 'ambiguity'
      description: 'Review finding F8: the rename of READ_SCHEMA to FILE_KEYS, of EditorReadSchemaTest to EditorFileKeysTest and of the model component text is partly cosmetic, and the criterion is a literal grep'
      impact: 'low'
      recommendation: 'Keep it, as DEC-6 and Q-1 decide; the Verification Plan says the criterion is met by substance (the kinds, the node types and the node keys leave the mirror) plus the rename, and the id and the path of the model component stay so no reference breaks'
    - id: gap-007
      type: 'risk'
      description: 'The example of DEC-8 keeps its workspace file under a name other than .archicode.yaml (Q-4), but ShippedFilesTest and shipped-files.test.js load every other YAML file of src/doc/examples outside manifests and plateaus folders as the .archicode.yaml of an empty folder, so such a file would be opened without its manifests'
      impact: 'medium'
      recommendation: 'Settled by gap-011 for the load of the whole example. task-009 reads workspaceFilesUnderAnotherName in both tests before choosing the layout: the manual walks the example with -w, and the example must load in both tools without an entry in shipped-files/exceptions.json (it stays empty) and without a line in a byte-identity list; if the layout the TDD names cannot satisfy both, the example uses the layout the earlier fixtures of the wave have (src/test/resources/node-types) and the manual includes its files by path, and the task says so'
    - id: gap-009
      type: 'contradiction'
      description: 'Stage 9 scan of the repository: the verification of task-004 greps READ_SCHEMA in src/main/editor and src/test, but the folder notes src/main/editor/CLAUDE.md and src/main/editor/application/CLAUDE.md (task-011) still name it, so the grep could not print nothing before task-011; and READ_SCHEMA is also read by layer-checks.test.js (lines 71, 85, 87, 166), editor-reads-like-cli.test.js (line 273), the comment of layer-checks-cases.json and the Javadoc of Nesting.java, none of which a task owned'
      impact: 'medium'
      recommendation: 'task-004 owns those four files and limits its grep to the code and the tests (--include of .js, .mjs, .json and .java, no .md); task-011 closes the notes and its own grep over CLAUDE.md, src and docs/architecture'
    - id: gap-010
      type: 'missing_technical_design'
      description: 'Stage 9 scan of the repository: ArchiCodeException.subTypeNames reads the JsonSubTypes annotation of the base type when the message of an InvalidTypeIdException has no known type ids (line 212); once the annotations are gone that fallback silently prints no list, so a hand-built exception whose message lacks the form known type ids = [...] changes a sentence without any test of the old classes noticing'
      impact: 'medium'
      recommendation: 'task-006 builds the message of the unknown-kind exception in the form that KNOWN_KINDS reads (known type ids = [a, b]) and tests the sentence; task-007 removes subTypeNames and the import of JsonSubTypes from ArchiCodeException once that test is green (a branch that reads an annotation no class has any more)'
    - id: gap-011
      type: 'contradiction'
      description: 'Stage 9 scan of the repository: the TDD (DEC-8) said that ManualExamplesTest and ShippedFilesTest walk the example, but they walk only a file named exactly .archicode.yaml; a workspace file under another name in src/doc/examples is opened by ShippedFilesTest and shipped-files.test.js alone, as the .archicode.yaml of an empty folder, without its manifests, so the example would be proved loaded without the nodes that use a type'
      impact: 'medium'
      recommendation: 'task-009 loads the whole example (workspace file and manifests) in both tools by a test of its own, copying it into a temporary folder as .archicode.yaml exactly as NodeTypesFixtureTest and node-types-fixture.test.js do for src/test/resources/node-types; the loaders of the other-name files open the workspace file alone and it must open (settings only), and if it does not, the task reports it instead of adding an exception'
    - id: gap-008
      type: 'risk'
      description: 'The native image is proved only by the CI job; locally, NativeReflectionConfigTest and the include in application.properties are the only checks, and a custom deserializer is the new risk'
      impact: 'medium'
      recommendation: 'task-007 edits the hints and application.properties, task-008 runs NativeReflectionConfigTest; the hand-off says the Native job of CI is what proves the image'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'The table of kinds, its Java reader and the test that compares it with the annotations'
      depends_on: []
      produces:
        - 'src/main/resources/io/morin/archicode/resource/element/node-kinds.json'
        - 'src/main/java/io/morin/archicode/resource/element/NodeKinds.java'
        - 'src/test/java/io/morin/archicode/resource/element/NodeKindsTest.java'
        - 'src/main/resources/application.properties'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'The Java rules read the table: Nesting, ElementIndexFactory, NodeTypes, ManifestKind, ManifestSchema, LayerLoaderTest'
      depends_on: [task-001]
      produces:
        - 'src/main/java/io/morin/archicode/resource/element/application/Nesting.java'
        - 'src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/manifest/ManifestKind.java'
        - 'src/main/java/io/morin/archicode/manifest/ManifestSchema.java'
        - 'src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'The build embeds the table in the page, and the layer-check cases lose the block nesting'
      depends_on: [task-002]
      produces:
        - 'scripts/build-editor.mjs'
        - 'src/main/editor/page.html'
        - 'src/test/javascript/editor-build/build-editor.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/javascript/viewpoint-kernel/layer-checks.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 70
    - id: task-004
      status: 'done'
      title: 'The page reads the node rules from NODE_KINDS and READ_SCHEMA becomes FILE_KEYS, with no node in it'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/core/read-schema.js'
        - 'src/main/editor/model/element-index.js'
        - 'src/main/editor/application/move.js'
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/names.json'
        - 'src/main/editor/java-names.json'
        - 'src/test/java/io/morin/archicode/manifest/EditorFileKeysTest.java'
        - 'src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/javascript/viewpoint-kernel/editor-reads-like-cli.test.js'
        - 'src/main/java/io/morin/archicode/resource/element/application/Nesting.java'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 65
    - id: task-005
      status: 'done'
      title: 'The guards recorded on the old classes: the hash of each kind, the text each kind writes, the sentences of the readers'
      depends_on: [task-004]
      produces:
        - 'src/test/java/io/morin/archicode/resource/element/NodeModelGoldenTest.java'
        - 'src/test/resources/node-model/hashes.json'
        - 'src/test/resources/node-model/written.yaml'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'medium'
      confidence: 70
    - id: task-006
      status: 'done'
      title: 'The class Node and its reader, proved beside the old classes: sentences, hash and written text'
      depends_on: [task-005]
      produces:
        - 'src/main/java/io/morin/archicode/resource/element/Node.java'
        - 'src/main/java/io/morin/archicode/resource/element/NodeDeserializer.java'
        - 'src/test/java/io/morin/archicode/resource/element/NodeDeserializerTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'high'
      confidence: 60
    - id: task-007
      status: 'done'
      title: 'The swap in src/main: one class under both layers, the old classes and interfaces deleted, the instanceof replaced, the schema ids kept, the native hints'
      depends_on: [task-006]
      produces:
        - 'src/main/java/io/morin/archicode/resource/element'
        - 'src/main/java/io/morin/archicode/manifest'
        - 'src/main/java/io/morin/archicode/MapperFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GetSchemasQuery.java'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'high'
      confidence: 60
    - id: task-008
      status: 'done'
      title: 'The tests that build elements by class, the guards pointed at Node, and the tests of the table against the behaviour'
      depends_on: [task-007]
      produces:
        - 'src/test/java/io/morin/archicode/NodeBuilders.java'
        - 'src/test/java/io/morin/archicode'
      agent_role: 'Test Generation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 65
    - id: task-009
      status: 'done'
      title: 'The shipped example of the new forms, loaded by both tools, and the pins of the refusals'
      depends_on: [task-008]
      produces:
        - 'src/doc/examples/domain_node_types'
        - 'src/test/resources/node-types'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesExampleTest.java'
        - 'src/test/javascript/viewpoint-kernel/node-types-example.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'medium'
      confidence: 70
    - id: task-010
      status: 'done'
      title: 'The manual and archicode guide say how a type is declared'
      depends_on: [task-009]
      produces:
        - 'src/doc/README.adoc'
        - 'src/test/javascript/manual-anchors.json'
        - 'src/main/resources/guide/guide.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 75
    - id: task-011
      status: 'done'
      title: 'The model of ArchiCode, its questions and the folder notes'
      depends_on: [task-010]
      produces:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/test/javascript/architecture/impact-questions.json'
        - 'CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
  edges:
    - from: task-001
      to: task-002
      reason: 'the Java rules read NodeKinds, which task-001 writes'
    - from: task-002
      to: task-003
      reason: 'the block nesting leaves the cases file only after LayerLoaderTest reads the table (task-002); each task also writes the shared target directories, so none runs at once'
    - from: task-003
      to: task-004
      reason: 'the page reads NODE_KINDS, which the build embeds in task-003'
    - from: task-004
      to: task-005
      reason: 'S1 is green before the guards are recorded on the old classes; EditorFileKeysTest is the file task-008 edits again'
    - from: task-005
      to: task-006
      reason: 'the hash literals and the written text recorded on the old classes are what Node is proved against'
    - from: task-006
      to: task-007
      reason: 'the swap starts from a reader that is proved on the sentences, the hash and the written text'
    - from: task-007
      to: task-008
      reason: 'the tests are rewritten against the final names; the test sources do not compile between the two tasks, and task-007 is checked by compile of src/main only'
    - from: task-008
      to: task-009
      reason: 'the example and the pins are proved on the model that is final and green'
    - from: task-009
      to: task-010
      reason: 'the manual includes the example'
    - from: task-010
      to: task-011
      reason: 'the model and the notes describe the final code and docs'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'The table of kinds, its Java reader and the test that compares it with the annotations'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-3'
          - 'R-11'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'IMP-1'
          - 'CTR-1'
          - 'IF-5'
          - 'CON-6'
      outputs:
        - 'src/main/resources/io/morin/archicode/resource/element/node-kinds.json (new): a map by kind name in the order solution, system, container, component, person, environment, node; each value layer (application or technology), holds (kinds), top (boolean) and keys (the keys a kind takes beyond those every element takes); written from the annotations and the interfaces as they are, not from memory'
        - 'src/main/java/io/morin/archicode/resource/element/NodeKinds.java (new): read once, static and immutable, with kinds(), layerOf(kind), holds(kind), heldAtTheTop(layer), keysOf(kind), holdsAnything(kind); a kind that is not in the table is a question the callers handle, not a stack trace'
        - 'src/test/java/io/morin/archicode/resource/element/NodeKindsTest.java (new): compares every row with the JsonSubTypes of the six interfaces and the keys known to Jackson for each class (the annotations still exist); this comparison is temporary and is replaced in task-008'
        - 'src/main/resources/application.properties: quarkus.native.resources.includes lists the file (line 8 today)'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeKindsTest'
        - 'grep -n "node-kinds.json" src/main/resources/application.properties'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/NodeKinds.java src/test/java/io/morin/archicode/resource/element/NodeKindsTest.java'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'A row of the table cannot be written because the annotations and the classes disagree: report it, do not pick one'
        - 'The comparison test needs a change to a class'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The Java rules read the table: Nesting, ElementIndexFactory, NodeTypes, ManifestKind, ManifestSchema, LayerLoaderTest'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-9'
          - 'R-10'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'IMP-3'
          - 'IMP-7'
          - 'CON-1'
          - 'CTR-1'
          - 'RISK-2'
      outputs:
        - 'Nesting.holds, kindsHeldBy, holdsAtTheTop and kindsHeldAtTheTop answer from NodeKinds and read no annotation (grep -c JsonSubTypes on Nesting.java prints 0); the file stays where it is until task-007'
        - 'ElementIndexFactory (kindOf and the refusals unknown kind ... under ... and ... with no header.parent), NodeTypes.BUILT_IN and ManifestKind (which kinds are node kinds, and their layer) read NodeKinds; ManifestSchema builds holds from the table; the classes are untouched, so every sentence and every schema string is as it was'
        - 'LayerLoaderTest reads the table where it read the block nesting of layer-checks-cases.json (lines 780, 871, 897 today); the block itself stays in the cases file until task-003'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeKindsTest,LayerLoaderTest,LayerLoaderKernelTest,ManifestSchemaTest,GetSchemasQueryTest,SolutionAndNestingTest,NodeTypeReadTest,NodeTypesFixtureTest,NodeTypeLookCasesTest,ArchiCodeExceptionTest'
        - 'test "$(grep -c JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java)" = 0'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/application/Nesting.java src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java src/main/java/io/morin/archicode/workspace/NodeTypes.java src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/java/io/morin/archicode/manifest/ManifestSchema.java src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'A sentence of an existing test changes, or the golden manifest.schema.json differs: the table does not equal the rule of today'
        - 'A reader of the rule that the TDD does not name is found'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The build embeds the table in the page, and the layer-check cases lose the block nesting'
      source_requirements:
        prd:
          - 'R-3'
          - 'R-10'
        tdd:
          - 'DEC-2'
          - 'ASM-4'
          - 'IMP-6'
          - 'IMP-7'
          - 'CON-1'
          - 'CON-2'
          - 'FLOW-3'
          - 'RISK-4'
      outputs:
        - 'scripts/build-editor.mjs and src/main/editor/page.html: a directive beside <!--@parts--> puts the table into the page as the constant NODE_KINDS, with nothing fetched (the page is used from file://); the text of the constant is the file read as is'
        - 'src/test/javascript/editor-build/build-editor.test.js: a test that the built page carries NODE_KINDS equal to the file, and that --check-identical still passes'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json loses the block nesting; layer-checks.test.js reads the rule from the table (its DOCUMENT.nesting.holds, line 69) instead of the cases file'
        - 'If the script cannot take the directive without breaking --check-identical (ASM-4), fall back to DEC-2 alternative: a committed generated part with a check; say so in the result'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/editor-build/build-editor.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check scripts/build-editor.mjs src/test/javascript/editor-build/build-editor.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
      risk: 'medium'
      confidence: 70
      human_review: 'after'
      escalation_triggers:
        - 'The directive changes the page for a workspace (the output differs from the released page)'
        - 'A new part is needed in layers.json'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The page reads the node rules from NODE_KINDS and READ_SCHEMA becomes FILE_KEYS, with no node in it'
      source_requirements:
        prd:
          - 'R-3'
          - 'R-10'
        tdd:
          - 'DEC-6'
          - 'IMP-6'
          - 'IMP-7'
          - 'ASM-6'
          - 'CON-1'
          - 'CON-2'
          - 'RISK-7'
      outputs:
        - 'src/main/editor/core/read-schema.js: the node types, kinds and the node entries of manifestKinds leave; the read check of an element takes its keys from the table (the element keys plus the keys of its kind) and its children from holds; the elements field of the two layers names the table (F4); what stays are the keys of everything that is not a node; the constant is renamed FILE_KEYS with the markers // FILE_KEYS begin and end, so grep -c READ_SCHEMA on the file prints 0'
        - 'src/main/editor/model/element-index.js (lines 130-138), src/main/editor/application/move.js (lines 39-40) and src/main/editor/model/node-types.js (BUILT_IN_NODE_TYPES, typesHeldBy, moveKindFits) read NODE_KINDS; names.json, java-names.json and the comments follow the rename; no new top-level function that layers.json or names.json does not list'
        - 'src/test/java/io/morin/archicode/manifest/EditorReadSchemaTest.java renamed EditorFileKeysTest, its marker and constant renamed; for now its node cases compare the table with the old classes through NodeKinds (task-008 points them at Node)'
        - 'Gap-009: layer-checks.test.js (the tests that derive the kinds from READ_SCHEMA, lines 71, 85, 87, 166, now derive them from NODE_KINDS or FILE_KEYS), editor-reads-like-cli.test.js (line 273), the comment of layer-checks-cases.json and the Javadoc of Nesting.java stop naming READ_SCHEMA; the folder notes are task-011'
        - 'No sentence changes: the page output for a workspace equals the released page output, as the node suite (--check-identical) checks'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/editor-reads-like-cli.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'test "$(grep -c READ_SCHEMA src/main/editor/core/read-schema.js)" = 0'
        - 'test -z "$(grep -rnw --include=*.js --include=*.mjs --include=*.json --include=*.java READ_SCHEMA src/main src/test scripts)"'
        - 'node scripts/check-editor.mjs --layers'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorFileKeysTest'
        - 'npx prettier --check src/main/editor/core/read-schema.js src/main/editor/model/element-index.js src/main/editor/application/move.js src/main/editor/model/node-types.js src/test/java/io/morin/archicode/manifest/EditorFileKeysTest.java'
      risk: 'medium'
      confidence: 65
      human_review: 'after'
      escalation_triggers:
        - 'A test of a workspace that declares no type, or a pinned sentence of the page, changes'
        - 'The names lists or layers.json need a change beyond the rename'
        - 'A reader of READ_SCHEMA.kinds or READ_SCHEMA.types other than the three of ASM-6 and the tests of gap-009 is found'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'The guards recorded on the old classes: the hash of each kind, the text each kind writes, the sentences of the readers'
      source_requirements:
        prd:
          - 'R-9'
          - 'R-13'
        tdd:
          - 'ASM-1'
          - 'DEC-4'
          - 'CTR-3'
          - 'RISK-1'
      outputs:
        - 'Before any edit of the model, a throwaway test (not kept) prints hashCode() of one element of each kind with every field set, and the text the manifest writer writes for it; if the printed hashes depend on no field, say so, DEC-4 drops to the default hash and the task records only the written text'
        - 'src/test/resources/node-model/hashes.json (the printed hashes, pinned as literals, one per kind) and src/test/resources/node-model/written.yaml (the text of one element of each kind, written by the old classes), both produced from the unchanged classes'
        - 'src/test/java/io/morin/archicode/resource/element/NodeModelGoldenTest.java: builds one element of each kind with every field set through one builder method per kind, and compares the hash with hashes.json and the written text with written.yaml; green on the old classes; its builder is the only place task-008 re-points'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeModelGoldenTest'
        - 'npx prettier --check src/test/java/io/morin/archicode/resource/element/NodeModelGoldenTest.java'
      risk: 'medium'
      confidence: 70
      human_review: 'none'
      escalation_triggers:
        - 'The writer output of an old class depends on something other than its fields (a mixin, a module): record it, do not simplify it'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'The class Node and its reader, proved beside the old classes: sentences, hash and written text'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-9'
          - 'R-10'
          - 'R-11'
          - 'R-13'
        tdd:
          - 'DEC-3'
          - 'DEC-4'
          - 'ASM-3'
          - 'FLOW-1'
          - 'CTR-2'
          - 'CTR-3'
          - 'RISK-1'
          - 'RISK-2'
      outputs:
        - 'src/main/java/io/morin/archicode/resource/element/Node.java (new, extends AbstractElement, implements Element): kind (final, not null), elements (a LinkedHashSet of Node), uses and applications (sets of references as today); a hand-written equals that includes kind and hashCode that does not, with the per-kind formula of task-005, and a @JsonPropertyOrder that puts kind first then the keys as the old classes wrote them, NON_EMPTY as today'
        - 'src/main/java/io/morin/archicode/resource/element/NodeDeserializer.java (new): the mechanism proved first (gap-002): reads an element as an object (an array refused as today), gets kind from the object or from the header, looks it up in the table, refuses a kind that is unknown or not held by the parent (or by the top of the layer) with InvalidTypeIdException of the message form of today, refuses a key not in the element keys or the keys of the kind with UnrecognizedPropertyException carrying the keys of that kind as known ids, and reads the plain fields through the default bean deserializer; the exceptions carry the path and the location'
        - 'The message of the unknown-kind exception has the form known type ids = [a, b] that ArchiCodeException.KNOWN_KINDS reads, because its fallback subTypeNames reads an annotation that the swap deletes (gap-010); a test pins the sentence with its list of kinds, at the top and under a parent'
        - 'src/test/java/io/morin/archicode/resource/element/NodeDeserializerTest.java (new): each refusal (unknown kind, kind not held at the top and under a parent, unknown key, key of another kind such as uses on a container, elements on a person, an array, missing kind, the group hint) passed through ArchiCodeException.unreadable and compared with the sentence the old classes give for the same input (taken from ArchiCodeExceptionTest and MistakeSweepTest cases, not copied by hand); a nested read of the same tree as the old classes; NodeModelGoldenTest cases for Node (hash and written text equal the literals of task-005)'
        - 'Node is not yet wired into MapperFactory, Application or Technology: the old classes keep working, and the test builds its own mapper with the deserializer registered'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeDeserializerTest,NodeModelGoldenTest,NodeKindsTest,ArchiCodeExceptionTest'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/Node.java src/main/java/io/morin/archicode/resource/element/NodeDeserializer.java src/test/java/io/morin/archicode/resource/element/NodeDeserializerTest.java'
      risk: 'high'
      confidence: 60
      human_review: 'after'
      escalation_triggers:
        - 'No mechanism carries the parent kind together with the path and the location to the exception (gap-002): stop and report, do not start the swap'
        - 'A sentence for the same input differs from the old one'
        - 'The hash or the written text of a kind differs from the literals of task-005'
        - 'A change to ArchiCodeException.reason beyond a new branch is needed'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-007
      title: 'The swap in src/main: one class under both layers, the old classes and interfaces deleted, the instanceof replaced, the schema ids kept, the native hints'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-9'
          - 'R-11'
          - 'R-13'
        tdd:
          - 'DEC-3'
          - 'DEC-5'
          - 'IMP-2'
          - 'IMP-3'
          - 'IMP-4'
          - 'IMP-5'
          - 'IMP-8'
          - 'CTR-2'
          - 'CTR-4'
          - 'ASM-2'
          - 'CON-3'
          - 'CON-6'
          - 'RISK-3'
          - 'RISK-5'
      outputs:
        - 'ArchiCodeException drops subTypeNames and the import of JsonSubTypes (gap-010), after the sentence test of task-006 is green'
        - 'Application and Technology hold a Set of Node; Parent loses its type parameter and elementType() and moves to resource/element; deleted under resource/element/application and resource/element/technology: ApplicationElement, Component, Container, ContainerElement, Person, Solution, SolutionElement, System, SystemElement, Environment, EnvironmentElement, Hosting, Node (the old one), NodeElement, TechnologyElement, Using; Nesting stays, reading the table'
        - 'MapperFactory registers NodeDeserializer (where the ElementIsNoArray ones were), ManifestKind keeps its constants and uses Node.class for the seven node kinds, ManifestConverter reads the content with the class of the manifest kind and adds kind as before, ManifestSchema generates the content of each kind from Node, removes the keys that are not those of the kind, fixes the enum of kind and sets the id strings of today (urn:jsonschema:io:morin:archicode:resource:element:<layer>:<Kind>) so manifest.schema.json is unchanged'
        - 'cli/GetSchemasQuery.java and a mixin next to SettingsWithoutNodeTypes describe the items of the two layers as the Element accessors with the ids ...:application:ApplicationElement and ...:technology:TechnologyElement, named in the code as compatibility strings, so workspace.schema.json is unchanged'
        - 'The instanceof of the removed types in KernelGraph, KernelViewpointFactory, GetGraphQuery, GetViewsQuery, DanglingReferences, Removal, WorkspaceFactory, PlateauFoldService, DetailedViewpointService, workspace/Workspace, resource/workspace/Workspace, Item (Item.Kind.from), NodeTypes.kindName, ElementIndexFactory.kindOf and LikeC4Mapper read the node: instanceof Hosting and Using read the sets, instanceof Parent reads NodeKinds.holdsAnything(kind); ASM-2 is checked first with the grep of the TDD'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json lists the classes that exist (Node, NodeDeserializer and what the mapper needs) and none that was deleted'
        - 'The src/test sources do not compile after this task; the task is checked by compile of src/main and by greps, and the tests are task-008'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q compile'
        - 'test "$(grep -rnE "instanceof (Solution|Container|Component|Person|System|Node|Environment|Technology|Hosting|Using|Parent)\b" src/main/java | wc -l)" = 0'
        - 'test "$(find src/main/java -name "Solution.java" -o -name "SystemElement.java" -o -name "ContainerElement.java" -o -name "SolutionElement.java" -o -name "EnvironmentElement.java" -o -name "NodeElement.java" -o -name "TechnologyElement.java" | wc -l)" = 0'
        - 'test "$(grep -rc JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java)" = 0'
        - 'npx prettier --check "src/main/java/**/*.java"'
      risk: 'high'
      confidence: 60
      human_review: 'after'
      escalation_triggers:
        - 'A caller needs a behaviour that the table and Node do not give (a class test that was not a flag of can-hold or of the two sets): report it'
        - 'The schema id strings cannot be produced without a class: stop and report (DEC-5 alternative is forbidden by the wave)'
        - 'The native hints need more than Node and the deserializer'
        - 'A file outside src/main must change to make the compile pass'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-008
      title: 'The tests that build elements by class, the guards pointed at Node, and the tests of the table against the behaviour'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-3'
          - 'R-9'
          - 'R-11'
          - 'R-13'
        tdd:
          - 'IMP-7'
          - 'IMP-9'
          - 'DEC-1'
          - 'DEC-4'
          - 'CTR-1'
          - 'RISK-6'
      outputs:
        - 'src/test/java/io/morin/archicode/NodeBuilders.java (new test helper, for example Nodes.system(id)) that keeps the diffs of the roughly eighty test files short; the tests that built System, Container, Solution, Node, Environment, Person and Component by class build Node through it'
        - 'NodeModelGoldenTest re-points its one builder at Node and stays green on the literals of task-005; NodeKindsTest replaces the comparison with the annotations by one with the behaviour of Node: every kind in a row, every key accepted and every other refused; NodeDeserializerTest builds its mapper from MapperFactory; EditorFileKeysTest compares node-kinds.json with the keys of Node; SolutionAndNestingTest and the architecture tests that name a removed class follow'
        - 'No test is deleted: a test that pinned a removed class is moved to the node with its reason in the test name'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test-compile'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeModelGoldenTest,NodeKindsTest,NodeDeserializerTest,EditorFileKeysTest,ArchiCodeExceptionTest,MistakeSweepTest,LayerLoaderTest,ManifestSchemaTest,GetSchemasQueryTest,MapperFactoryTest,NativeReflectionConfigTest,LikeC4MapperTest,SolutionAndNestingTest,ArchitectureDriftTest,ArchitectureImpactTest'
        - 'npx prettier --check "src/test/java/**/*.java"'
      risk: 'medium'
      confidence: 65
      human_review: 'after'
      escalation_triggers:
        - 'A pinned sentence, a golden of the schemas or a literal of the hash changes to make a test pass: stop, the swap is wrong, not the test'
        - 'NativeReflectionConfigTest names a class that is not listed or listed and gone: fix the hints (task-007 files), do not touch the test'
        - 'More than the mechanical rewrite is needed in a test'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-009
      title: 'The shipped example of the new forms, loaded by both tools, and the pins of the refusals'
      source_requirements:
        prd:
          - 'R-4'
          - 'R-5'
        tdd:
          - 'DEC-8'
          - 'CTR-5'
          - 'IMP-7'
          - 'IMP-10'
          - 'CON-4'
          - 'Q-4'
      outputs:
        - 'Before choosing the layout, read ShippedFilesTest, shipped-files.test.js and scripts/byte-identity.sh (gap-007, F7); the example workspace is invented (a shop whose domain, service and module nest three deep in the application layer, an actor with shape: person, a technology tree of cluster and vm), with settings.node-types using label, shape and holds, and manifests using type'
        - 'src/doc/examples/domain_node_types/** (new) with the workspace file under a name other than .archicode.yaml (Q-4), no entry in src/test/resources/shipped-files/exceptions.json and no line in a byte-identity list. Gap-011: ManualExamplesTest and ShippedFilesTest walk only a file named .archicode.yaml, and the other-name loaders open the workspace file alone as an empty folder, so the whole example (workspace file and manifests) is loaded by a test of its own in each tool, a copy into a temporary folder as .archicode.yaml in the way of NodeTypesFixtureTest (cli) and node-types-fixture.test.js (editor), checking no error and no warning; the loaders of the other-name files must also open the workspace file alone, and if that fails the task reports it'
        - 'Each refusal has a case read by a Java and a node test and a pinned error: line (one line, no stack trace): the three sentences of run 0234 (warning, held, no label) and the shape sentence, in node-type-cases.json and node-type-look-cases.json; where a case or a fixture is missing for type, holds, shape or label, a fixture is added in src/test/resources/node-types and a line in the sweep of the error form (MistakeSweepTest style)'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ShippedFilesTest,ManualExamplesTest,MistakeSweepTest,NodeTypeReadTest,NodeTypesFixtureTest,NodeTypeLookCasesTest,NodeTypesExampleTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/shipped-files.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js src/test/javascript/viewpoint-kernel/node-types-example.test.js'
        - 'git diff --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt src/test/resources/shipped-files/exceptions.json'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
      risk: 'medium'
      confidence: 70
      human_review: 'none'
      escalation_triggers:
        - 'The example needs an entry in an exceptions file or a byte-identity list'
        - 'A case of the two files has to change a sentence the command line prints'
        - 'Content of a real workspace is about to be copied (CON-4)'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-010
      title: 'The manual and archicode guide say how a type is declared'
      source_requirements:
        prd:
          - 'R-6'
          - 'R-7'
        tdd:
          - 'DEC-7'
          - 'IF-3'
          - 'IMP-10'
          - 'RISK-8'
      outputs:
        - 'src/doc/README.adoc: a section Node types in the Reference, under Workspace after Manifest formats and kinds (line 1149 today), says how to declare a type (settings.node-types with label, shape, holds, layer, the five shapes), the table of the seven built-in types with their labels and shapes (a built-in declared again overrides the label and the shape and nothing else), how a manifest says its type (kind is the structural word, type is the type), the rule of depth (the tree of ids, holds checks one level), the one warning (a type not declared, told only when the workspace declares at least one) and the two errors (held by a type that does not hold it, a declared type with no label or an unknown shape), and the behaviour of the editor (the Type row, the order of the tree); the sentences are those of the cases files; the Application Layer and Technology Layer sections get one sentence each that points at it; the section includes the example of task-009'
        - 'src/test/javascript/manual-anchors.json gets the anchor of the section'
        - 'src/main/resources/guide/guide.md: a short block under Manifests in the voice of the guide that lists the same names, with a # file: block of a typed manifest that GuideCorpusTest loads'
        - 'The command reference between its markers is not edited by hand: CommandReferenceTest passes'
      verification:
        - 'node --test src/test/javascript/manual-skeleton.test.js src/test/javascript/manual-voice.test.js src/test/javascript/manual-howto.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=CommandReferenceTest,GuideTest,GuideCorpusTest,ManualExamplesTest'
        - 'grep -c "node-types" src/doc/README.adoc src/main/resources/guide/guide.md'
      risk: 'low'
      confidence: 75
      human_review: 'none'
      escalation_triggers:
        - 'A voice or skeleton test fails and the sentence it wants is not a sentence of the cases files'
        - 'The guide corpus cannot load the typed block'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-011
      title: 'The model of ArchiCode, its questions and the folder notes'
      source_requirements:
        prd:
          - 'R-8'
          - 'R-12'
        tdd:
          - 'DEC-9'
          - 'IMP-11'
          - 'Canonical Impact'
          - 'CON-2'
      outputs:
        - 'docs/architecture/manifests/archicode.yaml: the component read_schema keeps its id and path and its description says what it still mirrors (FILE_KEYS); a component node_kinds (path src/main/resources/io/morin/archicode/resource/element/node-kinds.json) is added under archicode.contracts.couplings with relationships to archicode.commandline.resource (reads) and archicode.editor.core (reads, embedded by the build); the description of archicode.commandline.resource names Node as the one class of element and the classes the wave removed'
        - 'src/test/javascript/architecture/impact-questions.json: Q05 asks I change the table of kinds: who reads it?, and one question is added for node_kinds'
        - 'CLAUDE.md (root: the rule on the editor mirror), src/main/java/io/morin/archicode/CLAUDE.md, src/main/java/io/morin/archicode/workspace/CLAUDE.md, src/main/editor/CLAUDE.md, src/main/editor/application/CLAUDE.md and src/test/CLAUDE.md where they name READ_SCHEMA, EditorReadSchemaTest or a removed class: they say what is true now (the one class, the table, the types, the built-in table, the rule of depth) with no wave, run or date'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest'
        - 'node --test src/test/javascript/architecture-model.test.js'
        - '! grep -nE "wave 0|run 0[0-9]{3}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" CLAUDE.md src/main/java/io/morin/archicode/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/editor/CLAUDE.md src/main/editor/application/CLAUDE.md src/test/CLAUDE.md'
        - 'test -z "$(grep -rnw READ_SCHEMA CLAUDE.md src docs/architecture)"'
        - 'npx prettier --check src/test/javascript/architecture/impact-questions.json'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'ArchitectureDriftTest fails: a tags.path does not exist or a layer is out of order'
        - 'The sample of the model (samples/archicode.yaml) does not build'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups: []
```

No two tasks run at once. Every Java task writes `target/classes` and the Maven test reports, every page task rewrites `target/editor-webapp` by `npm run editor:build`, and each task edits files that the next reads (the table, then its readers, then the class, then the tests, then the example, then the manual that includes it). The eleven tasks are a chain, as the edges of section 3 say.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates: []
```

No human gate is required: no task is critical, none touches authentication, a data migration, a deletion of data or a release. The review-after tasks change shared components (the rules, the page, the model of the elements, the callers) and are read by the independent verifier and by the Stage 11 commands. This run operates under the autonomy override of complete-run (the stages run without a stop between documents); no task is `human_required` or `review_before`, so the override changes nothing here, and a future reader finds no unexplained skipped stop. Outside the plan, a human commits, opens the pull request of the wave and files the issues of DEF-1 to DEF-5 on tmorin/archicode.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'low'
      rationale: 'Additive: a JSON file, a reader and a test that compares them with the annotations that still exist'
    - id: task-002
      risk: 'medium'
      rationale: 'The rule of nesting is read from a new source; a wrong row changes what a file accepts, which the existing sentence tests and the golden schema catch'
    - id: task-003
      risk: 'medium'
      rationale: 'The build of the page gets a directive; a failure would change the page for every workspace, and --check-identical guards it'
    - id: task-004
      risk: 'medium'
      rationale: 'The mirror loses its nodes and the three readers move; the page is the product of the editor, but the node suite and the cases compare its output'
    - id: task-005
      risk: 'medium'
      rationale: 'The guards are only as good as what they record; a hash that depends on a field set that the test leaves empty would pass wrongly'
    - id: task-006
      risk: 'high'
      rationale: 'A custom deserializer must give the sentences of Jackson for the same input and carry the parent; RISK-2 and the F1 and F2 findings are all here, and a stack trace instead of a sentence is the failure'
    - id: task-007
      risk: 'high'
      rationale: 'The swap touches about twenty files of src/main, the schemas and the native hints at once; nothing compiles in the tests until task-008'
    - id: task-008
      risk: 'medium'
      rationale: 'About eighty test files change mechanically; the danger is a test changed to pass, which the escalation rules forbid'
    - id: task-009
      risk: 'medium'
      rationale: 'The example must load in both tools without an exception entry and without a byte-identity line (gap-007)'
    - id: task-010
      risk: 'low'
      rationale: 'Documentation with voice and skeleton tests'
    - id: task-011
      risk: 'low'
      rationale: 'The model keeps its ids and paths; the drift test is the check'
  by_area:
    - area: 'api'
      risk: 'high'
      rationale: 'No output of the command line may change: the sentences, the schema ids, the order that follows the hash and the key order of a written manifest are the contract (R-9, R-13)'
    - area: 'infra'
      risk: 'medium'
      rationale: 'The native image has no local proof beyond the hints test; the Native job of CI is the check'
    - area: 'ui'
      risk: 'medium'
      rationale: 'The page reads the table instead of a mirror; its output is compared with the released page by the node suite'
    - area: 'docs'
      risk: 'low'
      rationale: 'The manual and the guide say nothing of the feature today; their tests constrain the wording'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 80
      rationale: 'The annotations are the oracle and the comparison test names every row'
    - id: task-002
      score: 75
      rationale: 'The readers are named by the TDD and checked by existing sentence tests and goldens'
    - id: task-003
      score: 70
      rationale: 'The build directive is a small addition (ASM-4) but a fallback exists if it breaks --check-identical'
    - id: task-004
      score: 65
      rationale: 'F4 shows the TDD under-counted the readers of the mirror; the grep and the node suite decide'
    - id: task-005
      score: 70
      rationale: 'The guards depend on a builder that sets every field; ASM-1 may close the question'
    - id: task-006
      score: 60
      rationale: 'The mechanism of the reader is the one open design point (F1, F2) and is proved here first'
    - id: task-007
      score: 60
      rationale: 'The widest edit of the run, checked by compile and greps only until the tests are rewritten'
    - id: task-008
      score: 65
      rationale: 'Mechanical, large, and the first run of the pinned sentences against the final model'
    - id: task-009
      score: 70
      rationale: 'The layout of the example depends on how two loaders and the byte-identity script treat files under another name'
    - id: task-010
      score: 75
      rationale: 'The wording comes from the cases files; the voice tests may need a pass or two'
    - id: task-011
      score: 80
      rationale: 'The model keeps its ids and paths; the drift and impact tests are the check'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'Write node-kinds.json from the annotations, NodeKinds that reads it, the test that compares them, and the native include'
      context:
        prd_excerpts:
          - 'R-2: Nesting has no JsonSubTypes lookup'
          - 'R-11: a resource read at run time is listed in the native resources'
        tdd_excerpts:
          - 'DEC-2: a map by kind name in the order of NodeTypes.BUILT_IN with layer, holds, top and keys; the type rule of holds stays in NodeTypes'
          - 'IF-5: kinds(), layerOf, holds, heldAtTheTop, keysOf, holdsAnything'
      likely_files:
        - 'src/main/resources/io/morin/archicode/resource/element/node-kinds.json'
        - 'src/main/java/io/morin/archicode/resource/element/NodeKinds.java'
        - 'src/test/java/io/morin/archicode/resource/element/NodeKindsTest.java'
        - 'src/main/resources/application.properties'
      acceptance_criteria:
        - 'The seven kinds are in the table in the order of the built-ins, each row equal to the annotations and the known keys of its class'
        - 'application.properties lists the file'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeKindsTest'
        - 'grep -n "node-kinds.json" src/main/resources/application.properties'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/NodeKinds.java src/test/java/io/morin/archicode/resource/element/NodeKindsTest.java'
      escalation_triggers:
        - 'The annotations and the classes disagree on a row'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Make the Java readers of the nesting rule and of the node kinds read NodeKinds, with no class change'
      context:
        prd_excerpts:
          - 'R-2: grep -c JsonSubTypes on Nesting.java prints 0'
          - 'R-10: the command line and the editor say the same sentences'
        tdd_excerpts:
          - 'DEC-2: Nesting.holds, kindsHeldBy, holdsAtTheTop, kindsHeldAtTheTop, ManifestKind, ElementIndexFactory and NodeTypes.BUILT_IN read NodeKinds'
          - 'CON-1: LayerLoaderTest reads the rule at lines 780, 871, 897; after the run it reads the table'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/element/application/Nesting.java'
        - 'src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/manifest/ManifestKind.java'
        - 'src/main/java/io/morin/archicode/manifest/ManifestSchema.java'
        - 'src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      acceptance_criteria:
        - 'No sentence, no schema and no hash-dependent order changes'
        - 'Nesting.java has no JsonSubTypes'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeKindsTest,LayerLoaderTest,LayerLoaderKernelTest,ManifestSchemaTest,GetSchemasQueryTest,SolutionAndNestingTest,NodeTypeReadTest,NodeTypesFixtureTest,NodeTypeLookCasesTest,ArchiCodeExceptionTest'
        - 'test "$(grep -c JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java)" = 0'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/application/Nesting.java src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java src/main/java/io/morin/archicode/workspace/NodeTypes.java src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/java/io/morin/archicode/manifest/ManifestSchema.java src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      escalation_triggers:
        - 'A golden or a sentence test changes'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Embed node-kinds.json in the page as NODE_KINDS through the build, and take the block nesting out of the layer-check cases'
      context:
        prd_excerpts:
          - 'R-3: the editor reads the rules from the declared types'
        tdd_excerpts:
          - 'ASM-4: the build reads page.html line by line with the directives <!--@include FILE-->, <!--@assets--> and <!--@parts-->; a directive for one JSON constant is a small addition'
          - 'CON-2: the page is used from file://, no fetch'
      likely_files:
        - 'scripts/build-editor.mjs'
        - 'src/main/editor/page.html'
        - 'src/test/javascript/editor-build/build-editor.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/javascript/viewpoint-kernel/layer-checks.test.js'
      acceptance_criteria:
        - 'The built page carries NODE_KINDS equal to the file and --check-identical passes'
        - 'layer-checks.test.js reads the rule from the table'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/editor-build/build-editor.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check scripts/build-editor.mjs src/test/javascript/editor-build/build-editor.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
      escalation_triggers:
        - 'The page output for a workspace differs from the released page'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'Make the page read the node rules from NODE_KINDS, take the nodes out of the mirror and rename it FILE_KEYS'
      context:
        prd_excerpts:
          - 'R-3: grep -c READ_SCHEMA on read-schema.js prints 0 or the file is gone'
        tdd_excerpts:
          - 'DEC-6: the node types, the kinds and the node entries of manifestKinds leave; the keys of non-node classes stay as FILE_KEYS'
          - 'ASM-6: the three readers of READ_SCHEMA.kinds are element-index.js:130-138, move.js:39-40 and the interface specs of readType'
      likely_files:
        - 'src/main/editor/core/read-schema.js'
        - 'src/main/editor/model/element-index.js'
        - 'src/main/editor/application/move.js'
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/names.json'
        - 'src/main/editor/java-names.json'
        - 'src/test/java/io/morin/archicode/manifest/EditorFileKeysTest.java'
        - 'src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/javascript/viewpoint-kernel/editor-reads-like-cli.test.js'
        - 'src/main/java/io/morin/archicode/resource/element/application/Nesting.java'
      acceptance_criteria:
        - 'No READ_SCHEMA in the code and the tests of src/main, src/test and scripts (the .md notes are task-011)'
        - 'The elements field of the two layers names the table (F4)'
        - 'No sentence of the page changes'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/editor-reads-like-cli.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'test "$(grep -c READ_SCHEMA src/main/editor/core/read-schema.js)" = 0'
        - 'test -z "$(grep -rnw --include=*.js --include=*.mjs --include=*.json --include=*.java READ_SCHEMA src/main src/test scripts)"'
        - 'node scripts/check-editor.mjs --layers'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorFileKeysTest'
        - 'npx prettier --check src/main/editor/core/read-schema.js src/main/editor/model/element-index.js src/main/editor/application/move.js src/main/editor/model/node-types.js src/test/java/io/morin/archicode/manifest/EditorFileKeysTest.java'
      escalation_triggers:
        - 'A reader other than the three of ASM-6 is found'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-005
      agent_role: 'Test Generation Agent'
      objective: 'Record, on the unchanged classes, the hash and the written text of one element of each kind as literals and a test that checks them'
      context:
        prd_excerpts:
          - 'R-9: the order of the outputs and the keys of a written manifest are those of today'
        tdd_excerpts:
          - 'ASM-1: the hash is the Lombok one of each class with callSuper = CALL and type excluded; the old values are the contract'
          - 'DEC-4: a golden test writes one element of each kind and compares the text with what the old class wrote'
      likely_files:
        - 'src/test/java/io/morin/archicode/resource/element/NodeModelGoldenTest.java'
        - 'src/test/resources/node-model/hashes.json'
        - 'src/test/resources/node-model/written.yaml'
      acceptance_criteria:
        - 'Seven hash literals and seven written elements, produced before any edit of the model, and a test that is green on the old classes'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeModelGoldenTest'
        - 'npx prettier --check src/test/java/io/morin/archicode/resource/element/NodeModelGoldenTest.java'
      escalation_triggers:
        - 'The hashes depend on no field: record it, drop the formula, keep the written text'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-006
      agent_role: 'Backend Implementation Agent'
      objective: 'Write Node and its deserializer, prove them beside the old classes on the sentences, the hash and the written text'
      context:
        prd_excerpts:
          - 'R-1 and R-13: one class, and the output as released'
        tdd_excerpts:
          - 'DEC-3: NodeDeserializer checks the kind against the parent or the layer top and the keys against the table, and reads the rest as a bean'
          - 'F1 and F2 of the review: name the mechanism; the exceptions carry the path and the location; missing kind and the group hint are branches of reason'
          - 'F3: equals includes kind, hashCode does not; the formula starts from AbstractElement with multiplier 59'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/element/Node.java'
        - 'src/main/java/io/morin/archicode/resource/element/NodeDeserializer.java'
        - 'src/test/java/io/morin/archicode/resource/element/NodeDeserializerTest.java'
      acceptance_criteria:
        - 'Every refusal gives the sentence the old classes give for the same input'
        - 'The hash and the written text equal the literals of task-005'
        - 'Nothing of the old model is changed yet'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeDeserializerTest,NodeModelGoldenTest,NodeKindsTest,ArchiCodeExceptionTest'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/Node.java src/main/java/io/morin/archicode/resource/element/NodeDeserializer.java src/test/java/io/morin/archicode/resource/element/NodeDeserializerTest.java'
      escalation_triggers:
        - 'No mechanism carries the parent with the path and the location'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-007
      agent_role: 'Backend Implementation Agent'
      objective: 'Swap the model in src/main to the one class, delete the old classes, rewire the callers, keep the schema ids, update the native hints'
      context:
        prd_excerpts:
          - 'R-1: the seven kind files are gone'
          - 'R-11: the native image still reads the model'
        tdd_excerpts:
          - 'DEC-3: instanceof Hosting and Using read the sets, instanceof Parent reads NodeKinds.holdsAnything'
          - 'DEC-5: manifest.schema.json and workspace.schema.json stay byte for byte, with the id strings of today as compatibility strings'
          - 'IMP-8: the reflect-config lists the classes that exist'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/element'
        - 'src/main/java/io/morin/archicode/manifest'
        - 'src/main/java/io/morin/archicode/MapperFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GetSchemasQuery.java'
        - 'src/main/java/io/morin/archicode/importer/LikeC4Mapper.java'
        - 'src/main/java/io/morin/archicode/workspace'
        - 'src/main/java/io/morin/archicode/viewpoint'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json'
      acceptance_criteria:
        - 'src/main compiles; the greps of the instanceof, of the deleted files and of JsonSubTypes print 0'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q compile'
        - 'test "$(grep -rnE "instanceof (Solution|Container|Component|Person|System|Node|Environment|Technology|Hosting|Using|Parent)\b" src/main/java | wc -l)" = 0'
        - 'test "$(find src/main/java -name "Solution.java" -o -name "SystemElement.java" -o -name "ContainerElement.java" -o -name "SolutionElement.java" -o -name "EnvironmentElement.java" -o -name "NodeElement.java" -o -name "TechnologyElement.java" | wc -l)" = 0'
        - 'test "$(grep -rc JsonSubTypes src/main/java/io/morin/archicode/resource/element/application/Nesting.java)" = 0'
        - 'npx prettier --check "src/main/java/**/*.java"'
      escalation_triggers:
        - 'The schema id strings cannot be produced without a class'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-008
      agent_role: 'Test Generation Agent'
      objective: 'Rewrite the tests that build elements by class through one helper, point the guards at Node and prove the table against the behaviour'
      context:
        prd_excerpts:
          - 'R-9 and R-13: sentences, schemas, hash and order as released'
        tdd_excerpts:
          - 'IMP-9: about eighty files (System 47, Container 19, Solution 15, Node 15, Environment 9, Person 7, Component 6); a helper keeps the diffs short'
          - 'CTR-1: NodeKindsTest compares the table with the behaviour of Node'
      likely_files:
        - 'src/test/java/io/morin/archicode'
      acceptance_criteria:
        - 'test-compile passes and the named test classes pass; no test deleted; no literal of a golden or of the hash changed'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test-compile'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeModelGoldenTest,NodeKindsTest,NodeDeserializerTest,EditorFileKeysTest,ArchiCodeExceptionTest,MistakeSweepTest,LayerLoaderTest,ManifestSchemaTest,GetSchemasQueryTest,MapperFactoryTest,NativeReflectionConfigTest,LikeC4MapperTest,SolutionAndNestingTest,ArchitectureDriftTest,ArchitectureImpactTest'
        - 'npx prettier --check "src/test/java/**/*.java"'
      escalation_triggers:
        - 'A sentence, a golden or a literal must change to pass'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-009
      agent_role: 'Test Generation Agent'
      objective: 'Ship one invented example of every new form that loads in both tools, and pin each refusal of a type by a case and an error line'
      context:
        prd_excerpts:
          - 'R-4 and R-5: every shipped workspace loads, and a refusal is pinned by a test of the author message'
        tdd_excerpts:
          - 'DEC-8 and Q-4: the workspace file of the example has a name other than .archicode.yaml, no exception line'
          - 'gap-007 and gap-011: the other-name loaders open such a file alone as the .archicode.yaml of an empty folder, so the whole example is loaded by a test of its own in each tool'
      likely_files:
        - 'src/doc/examples/domain_node_types'
        - 'src/test/resources/node-types'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepTest.java'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesExampleTest.java'
        - 'src/test/javascript/viewpoint-kernel/node-types-example.test.js'
      acceptance_criteria:
        - 'The whole example (workspace file and manifests) loads in the command line and in the editor, by a test of its own in each, with shipped-files/exceptions.json still empty and the byte-identity lists unchanged'
        - 'Each of the three sentences of run 0234 and the shape sentence has a case read by Java and node and a pinned error line'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ShippedFilesTest,ManualExamplesTest,MistakeSweepTest,NodeTypeReadTest,NodeTypesFixtureTest,NodeTypeLookCasesTest,NodeTypesExampleTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/shipped-files.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js src/test/javascript/viewpoint-kernel/node-types-example.test.js'
        - 'git diff --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt src/test/resources/shipped-files/exceptions.json'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
      escalation_triggers:
        - 'An exception entry or a byte-identity line would be needed'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-010
      agent_role: 'Documentation Agent'
      objective: 'Write the section Node types of the manual and the block of archicode guide, with their anchor and corpus block'
      context:
        prd_excerpts:
          - 'R-6 and R-7: the manual says how to declare a type, what is built in and what the warning means; the guide lists the same'
        tdd_excerpts:
          - 'DEC-7: one section under Workspace after Manifest formats and kinds; the sentences are copied from the cases files'
      likely_files:
        - 'src/doc/README.adoc'
        - 'src/test/javascript/manual-anchors.json'
        - 'src/main/resources/guide/guide.md'
      acceptance_criteria:
        - 'The manual tests, CommandReferenceTest, GuideTest, GuideCorpusTest and ManualExamplesTest pass'
      verification:
        - 'node --test src/test/javascript/manual-skeleton.test.js src/test/javascript/manual-voice.test.js src/test/javascript/manual-howto.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=CommandReferenceTest,GuideTest,GuideCorpusTest,ManualExamplesTest'
        - 'grep -c "node-types" src/doc/README.adoc src/main/resources/guide/guide.md'
      escalation_triggers:
        - 'A voice or skeleton rule cannot be met with a sentence of the cases files'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-011
      agent_role: 'Documentation Agent'
      objective: 'Update the model of ArchiCode, its impact questions and the folder notes to say what is true after the run'
      context:
        prd_excerpts:
          - 'R-8 and R-12: the model names the classes the wave added and removed; the notes carry no history'
        tdd_excerpts:
          - 'DEC-9: read_schema keeps its id and path, node_kinds is added under couplings, Q05 asks about the table of kinds'
      likely_files:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/test/javascript/architecture/impact-questions.json'
        - 'CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
        - 'src/test/CLAUDE.md'
      acceptance_criteria:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass; no READ_SCHEMA in the notes, the model or the sources; no history in the notes'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest'
        - 'node --test src/test/javascript/architecture-model.test.js'
        - '! grep -nE "wave 0|run 0[0-9]{3}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" CLAUDE.md src/main/java/io/morin/archicode/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/editor/CLAUDE.md src/main/editor/application/CLAUDE.md src/test/CLAUDE.md'
        - 'test -z "$(grep -rnw READ_SCHEMA CLAUDE.md src docs/architecture)"'
        - 'npx prettier --check src/test/javascript/architecture/impact-questions.json'
      escalation_triggers:
        - 'The drift test fails'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
```

## 10. Verification Plan

```yaml
verification_plan:
  checks:
    - task_id: task-001
      methods:
        - 'NodeKindsTest against the annotations'
      success_criteria:
        - 'The table equals the rule of today, row by row'
    - task_id: task-002
      methods:
        - 'the sentence tests, the goldens of the schemas and the layer loader tests, with the rule read from the table'
      success_criteria:
        - 'Nothing a test says changes; Nesting has no JsonSubTypes'
    - task_id: task-003
      methods:
        - 'build test and layer-checks node test, the layers check'
      success_criteria:
        - 'The page carries the table and the cases file has no block nesting'
    - task_id: task-004
      methods:
        - 'node tests of the types and the layer checks, EditorFileKeysTest, greps of READ_SCHEMA'
      success_criteria:
        - 'The grep of READ_SCHEMA prints 0 on read-schema.js and finds none in the sources; no page sentence changes'
    - task_id: task-005
      methods:
        - 'NodeModelGoldenTest on the old classes'
      success_criteria:
        - 'The literals are recorded before any edit of the model and the test is green'
    - task_id: task-006
      methods:
        - 'NodeDeserializerTest, NodeModelGoldenTest, ArchiCodeExceptionTest'
      success_criteria:
        - 'Same sentences, same hash, same written text, on Node beside the old classes'
    - task_id: task-007
      methods:
        - 'compile of src/main and greps'
      success_criteria:
        - 'The instanceof of the removed types, the seven files and JsonSubTypes are at 0'
    - task_id: task-008
      methods:
        - 'test-compile and fifteen test classes'
      success_criteria:
        - 'All pass with no golden, literal or sentence changed'
    - task_id: task-009
      methods:
        - 'ShippedFilesTest, ManualExamplesTest, MistakeSweepTest, shipped-files.test.js, the node type tests and the two tests of the whole example'
      success_criteria:
        - 'The example loads in both tools with no exception entry; the refusals are pinned'
    - task_id: task-010
      methods:
        - 'manual node tests, CommandReferenceTest, GuideTest, GuideCorpusTest, ManualExamplesTest'
      success_criteria:
        - 'The section and the guide block exist and the tests pass'
    - task_id: task-011
      methods:
        - 'ArchitectureDriftTest, ArchitectureImpactTest, the model node test, greps of the notes'
      success_criteria:
        - 'The model and the notes are true and carry no history'
    - task_id: run
      methods:
        - 'once at Stage 11, from the repository root, with JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem for Maven: ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false; npm run test:unit; npm run test:coverage; npm run editor:check; npm run format:check; npm run lint'
        - 'scripts/byte-identity.sh (needs the jar of the base tag), then git diff d1894e9 --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt printing nothing'
        - 'git diff d1894e9 --stat -- src/test/resources/schemas/manifest.schema.json src/test/resources/schemas/workspace.schema.json scripts/editor-coverage-floor.json printing nothing for the goldens'
        - 'grep -c READ_SCHEMA src/main/editor/core/read-schema.js printing 0, and the instanceof, deleted-file and JsonSubTypes counts of task-007 at 0'
      success_criteria:
        - 'Every command exits 0, the two exceptions files, the two schema goldens and the coverage floor are unchanged; the criterion on READ_SCHEMA is met by substance (the kinds, the node types and the node keys leave the mirror) plus the rename (F8); the end-to-end suite and the Native job of CI are not run by this run (they drive the jar and the image), and neither is proved here: the hand-off says so; the test of npm run test:unit that compares the page with HEAD fails while the working tree is uncommitted, which is the commit step outside the plan'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'A sentence of a refused file, a golden of the schemas, a literal of the hash or a text of the written manifest differs from the one of today'
      action: 'Stop. The swap is wrong, not the test: never edit a golden, a literal or a pinned sentence to make a check pass (CON-3); fix the code, or report'
    - condition: 'task-006 finds no mechanism that carries the parent kind, the path and the location to a deserializer of Node (gap-002)'
      action: 'Stop before the swap and report: DEC-3 needs a different design, which is a decision for the main agent, not a guess in a task'
    - condition: 'A change to the Rust kernel, to CONTRACT_VERSION, to a manifest key, to a key of settings or to what is accepted or refused appears necessary'
      action: 'Stop and report: all are out of scope (TDD Non-Goals, CON-3)'
    - condition: 'scripts/byte-identity.sh at Stage 11 finds an output that moves'
      action: 'Do not add a line to an exceptions file; find the output (the hash order and the key order are the usual cause) and fix the model; report it'
    - condition: 'The example of task-009 needs an entry in shipped-files/exceptions.json or a byte-identity list'
      action: 'Change the layout of the example (gap-007); never add the entry'
    - condition: 'The coverage floor would fall, or PMD asks for a rule to be turned off'
      action: 'Cover the touched code with a test; a rule is never turned off by annotation, and a change of src/main/pmd/ruleset.xml is reported, not made'
    - condition: 'A test of a workspace that declares no type, or a test pinned by an earlier run, goes red'
      action: 'Read it as a behaviour to keep: fix the code; a test is moved, with its reason in its name, only when it names a class that no longer exists, and never deleted'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run (rustup missing, JDK 25 missing, no jar of the base tag)'
      action: 'Log it as a finding in the prg, report the check as not run, and continue with the tasks that do not depend on it'
    - condition: 'Content of a real workspace would enter a file of the repository'
      action: 'Stop: the examples are invented (CON-4)'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'blocked'
  recommendation: 'proceed'
  autonomy_level: 'medium'
  total_tasks: 11
  autonomous_tasks: 4
  review_before_tasks: 0
  review_after_tasks: 7
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
    - task-005
    - task-006
    - task-007
    - task-008
    - task-009
    - task-010
    - task-011
  parallel_groups: []
  required_human_gates: []
  highest_risk_tasks:
    - task-006
    - task-007
  lowest_confidence_tasks:
    - task-006
    - task-007
    - task-004
  next_action: 'Run task-001: write node-kinds.json from the annotations of the six interfaces, the class NodeKinds that reads it once, the test that compares the two, and the include in application.properties'
  criteria:
    - 'One class Node under both layers, the seven kind files and the other kind classes and interfaces deleted'
    - 'The rule of nesting, the keys of a kind and its layer written once in node-kinds.json, read by Java and by the page; no JsonSubTypes in Nesting.java; no READ_SCHEMA in read-schema.js'
    - 'Sentences, schema ids, hash-dependent order and written key order as released, with the goldens and the exceptions files unchanged'
    - 'The example of each new form loads in both tools and each refusal of a type is pinned by an error line'
    - 'The manual and archicode guide say how a type is declared and their tests pass'
    - 'The model of ArchiCode, its questions and the folder notes state what is true now with no history'
    - 'The native hints list the classes that exist and NativeReflectionConfigTest passes'
    - 'The Verification Plan commands pass at Stage 11'
  untouchable:
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
    - 'src/test/resources/schemas/manifest.schema.json'
    - 'src/test/resources/schemas/workspace.schema.json'
    - 'src/test/resources/shipped-files/exceptions.json'
    - 'src/test/resources/node-model/hashes.json'
    - 'src/test/resources/node-model/written.yaml'
    - 'src/test/resources/application-typed/**'
    - 'src/test/resources/technology-typed/**'
```
