---
title: Execution Plan — Typed nodes in the technology layer
status: blocked
date: 2026-11-26
related:
  - docs/wav/wav-036-free-node-types/run/run-0235-technology-typed-nodes/tdd-0235-technology-typed-nodes.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0235
wave: 036
---

# Execution Plan: Typed nodes in the technology layer

Profile TDD+pln: there is no PRD, so R-1 to R-11 are the IDs the TDD labels (section "PRD Traceability"), taken from the clauses of the wave manifest. The TDD is the design (DEC-1 to DEC-9, IMP-1 to IMP-10, CTR-1 to CTR-5, IF-1 to IF-3, FLOW-1 and FLOW-2). The plan commits nothing: the commit is a human step outside it. Every Maven command runs with `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` (the shell Java is 21); a command that runs a node test first runs `npm run editor:build` (it needs rustup), and a Maven command runs the same build in its phase `generate-resources`, so two tasks that run a build never run at the same time: the chain below is sequential for that reason, not for a data dependency, and says so on its edges.

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so no task stops for a human whether or not the launch carries the autonomy override of this run (an autonomous run of `complete-run` executes the `review_before` and `human_required` tasks without a stop; here there are none, and the override, if the launch carries one, is logged in the run's progress log). The tasks that touch a shared component (the class tests of the model, the item and the renderers, the page) are `review_after`; the one with `risk: high` (task-004, the drawing: one byte of an output is its proof) is verified at the elevated pair of the active profile.

Tests by zone: a task lists only fast checks (a few named test classes, one node test file, a format check of the files it changes; a Maven run of a few classes still costs minutes because the build starts first, so a task never runs a package glob). The whole suites (`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint`, `npm run editor:check`), `scripts/byte-identity.sh` with the diff of the exceptions files, and the count of `instanceof` lines belong to the Verification Plan and run once at Stage 11 or in the wave's phase gate; no task lists them. Two tests are written red by one task and turned green by a later one: the two new cases of `node-type-cases.json` (T09, T10) are red in the node suite after task-003 and green after task-005 (task-003 asks for the Java side only, task-005 for the node side); `node-type-look-cases.json` is the same (Java at task-003, node at task-005).

Two readings of the wave that this plan does not take, stated so the reviewer sees them: the wave's default for `uses` (on any technology node) is not taken, the TDD keeps `uses` on the environment (DEC-2, Q-1, reversible through DEF-1), and the wave's `delegation_reason` ("reshapes the model of the technology layer") does not hold, the classes and the Jackson reader stay (Q-3). Neither blocks a task; both are carried in the hand-off (gate-001).

## 1. Executive Summary

```yaml
summary:
  status: 'pending'
  product_goal: 'a technology node written kind: node with a type (declared in settings.node-types or a free word) is listed by query graph with its type, drawn by the label and the shape of its type in the four viewpoints of the command line and in the editor, and gives the same links, boxes and derived dependencies as the same tree written with the built-in kind; the technology layer reads applications and uses through capabilities, not classes'
  technical_approach: 'Pin the baseline first (a typed fixture, its twin, a test that compares them as the code is today), then replace the eleven class tests of the technology layer by two capability interfaces, then add one rule lookOf with its shape sentence and two cases files read by Java and by node, then carry the look on Item through the renderers and the titles, then mirror the rule in the page with the marks of a shape, then pin the layered and fold behaviour of type, and write the folder notes'
  total_tasks: 7
  parallel_groups: 1
  high_risk_tasks: 1
  human_review_gates: 1
  autonomy_level: 'medium'
  recommendation: 'proceed_with_review'
  criteria:
    - 'A typed technology tree (a node of a free type nested in a node of another free type, in an environment) loads with views generate, query graph and query views exiting 0, appears in query graph with its type, and gives the same boxes, links, deployments and derived dependencies as the twin written with the built-in kind (R-1, R-3)'
    - 'The label, the stereotype, the bracket and the shape of a type come from one rule pinned by node-type-look-cases.json and read by a Java test and a node test; the Map and the views detailed and deep name each node by the label of its type and select the same references as the twin (R-2, R-4)'
    - 'An unknown shape in settings.node-types is one error line, exit 1, in both tools, from T09 and T10 of node-type-cases.json'
    - 'The grep of instanceof (Node|Environment|Technology) in src/main/java prints 2 (at most 3 for the gate)'
    - 'The page draws the bracket of a type and marks a declared shape (data-type, data-shape, dg-shape-NAME) and draws a box of a workspace that declares no type exactly as before'
    - 'A layered SET of type and a plateau fold carry the key'
    - 'The folder notes say what is true now with no wave, run or date'
    - 'The commands of the Verification Plan pass at Stage 11, scripts/byte-identity.sh is green and the exceptions files are unchanged'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-4 and R-11 each map to a DEC of the TDD and to a task below; R-5 is task-002; R-6 is the Verification Plan; R-7 is task-005 for the drawing and W-3 for the four edits; R-8 and R-10 are decisions with no task (DEC-2, Q-2); R-9 is the wave'
    - 'IMP-1 and IMP-2 are task-002; IMP-3 and the cases files of IMP-8 are task-003; IMP-4, IMP-5, IMP-6 and the Java checks of IMP-8 are task-004; IMP-7 and the node tests of IMP-8 are task-005; the layered and fold cases of IMP-8 are task-006; IMP-10 is task-007; the fixture folders of DEC-9 and the first test of ASM-2 are task-001; IMP-9 (reflection) is spread where a class is added (task-003 for NodeTypes$Look, task-002 for the two interfaces if the test asks)'
    - 'The Verification Plan carries the commands of the TDD section Observability and Verification and the measure of the instanceof count'
  gaps:
    - id: gap-001
      type: 'contradiction'
      description: 'The wave manifest (open question 5 and its delegation_reason for W-2) says uses on any technology node and a reshaping of the model; the TDD keeps uses on the environment and the classes as they are (DEC-2, Q-1, Q-3)'
      impact: 'medium'
      recommendation: 'The plan follows the TDD, which is the resolved design; gate-001 hands the choice to the author after task-002, and DEF-1 holds the way back'
    - id: gap-002
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln); R-1 to R-11 are taken from the wave manifest by the TDD'
      impact: 'low'
      recommendation: 'Accepted; the task source_requirements cite the TDD labels'
    - id: gap-003
      type: 'ambiguity'
      description: 'The TDD names the files of the layered case and the helper of the node tests by role, not by name (a layered case that SETs type, the page test over the embedded kernel)'
      impact: 'low'
      recommendation: 'Task-005 and task-006 read node-types.test.js, node-types-fixture.test.js, layer-checks.test.js, fold-workspace.test.js and technology-map-shared.test.js first and copy their pattern (the layered case goes in layer-checks-cases.json, read by LayerLoaderTest and layer-checks.test.js, checked against the repository at Stage 9; layered-cascade-cases.json is the Brightcart REMOVE cascade and is not touched); task-001 reads NodeTypesFixtureTest.java for the way a fixture that declares node-types is copied under the name .archicode.yaml'
    - id: gap-004
      type: 'risk'
      description: 'ASM-2 (query graph already writes the type) and ASM-4 (a layered SET of type loads and the fold keeps the key) are readings of the code, not measures'
      impact: 'medium'
      recommendation: 'Task-001 is written first and tests ASM-2 before any change (a failure changes GetGraphQuery.ElementEntry and the plan says so); task-006 tests ASM-4 and stops on a failure, since a fix would reach the fold or the kernel'
    - id: gap-005
      type: 'risk'
      description: 'The Native job runs on CI only, so the reflection entries (NodeTypes$Look, Hosting, Using) are proved here by NativeReflectionConfigTest alone'
      impact: 'low'
      recommendation: 'The hand-off says the native image was not proved on the branch'
    - id: gap-006
      type: 'ambiguity'
      description: 'The CSS of the five shape marks is judged by eye (DEC-8, RISK-3); no test proves a look'
      impact: 'low'
      recommendation: 'Task-005 pins the marks (attributes and class names) and the unchanged markup of a box with no declared shape; the look is the implementer''s, in the two themes, and the hand-off says it was not looked at'
    - id: gap-007
      type: 'partial_coverage'
      description: 'The TDD marks R-2 (the Map draws a node with the label and the shape of its type) addressed, while an opened (composite) box keeps the rectangle and the page marks leaf boxes only (DEC-5, DEC-8, DEF-2); the label and the bracket are drawn on every box, the shape on atomic and leaf boxes'
      impact: 'low'
      recommendation: 'The tasks follow the TDD and test the shape on leaf boxes only; the hand-off says an opened box is drawn without the shape of its type'
    - id: gap-008
      type: 'missing_requirement'
      description: 'The first version of the plan put the layered case in layered-cascade-cases.json; the repository check at Stage 9 shows that file is the cascade of the REMOVE patches of the layered Brightcart (BrightcartLayeredDiffTest, editor-reads-layers.test.js), and fold-cases.json is also read by PlateauFoldCommandTest and PlateauFoldBeforeAfterTest'
      impact: 'low'
      recommendation: 'Resolved in this plan: task-006 writes the layered case in layer-checks-cases.json, extends TechnologyTypedNodesTest and technology-typed-nodes.test.js for the applied type, and runs the three fold tests'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'The typed fixture, its twin, and the baseline test: the typed tree as the code reads it today'
      depends_on: []
      produces:
        - 'src/test/resources/technology-typed/'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'The capabilities Hosting and Using in place of the class tests of the technology layer'
      depends_on: [task-001]
      produces:
        - 'src/main/java/io/morin/archicode/resource/element/technology/Hosting.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Using.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Node.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Environment.java'
        - 'src/main/java/io/morin/archicode/cli/GetGraphQuery.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelGraph.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/DanglingReferences.java'
        - 'src/main/java/io/morin/archicode/workspace/Removal.java'
        - 'src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java'
      agent_role: 'Refactoring Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'The rule lookOf, the shape sentence, the two cases files and their Java tests'
      depends_on: [task-002]
      produces:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/main/resources/META-INF/native-image/'
        - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeLookCasesTest.java'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeCasesTest.java'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesFixtureTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-004
      status: 'done'
      title: 'The look on Item, the renderers, the shape of an atomic box and the titles of the generated views'
      depends_on: [task-001, task-003]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/overview/OverviewViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/detailed/DetailedViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/deep/DeepViewpointService.java'
        - 'src/main/java/io/morin/archicode/rendering/RenderingShape.java'
        - 'src/main/java/io/morin/archicode/rendering/plantuml/ItemRenderer.java'
        - 'src/main/java/io/morin/archicode/rendering/plantuml/PlantumlUtilities.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/main/java/io/morin/archicode/cli/GetViewsQuery.java'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'high'
      confidence: 65
    - id: task-005
      status: 'done'
      title: 'The page: the look of a type, the type on the record, the bracket of a box and the marks of a shape'
      depends_on: [task-001, task-003, task-004]
      produces:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/element-index.js'
        - 'src/main/editor/presentation/diagram-states.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/main/editor/style.css'
        - 'src/main/editor/names.json'
        - 'src/main/editor/java-names.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-looks.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 70
    - id: task-006
      status: 'done'
      title: 'A layered SET of type and a plateau fold that keeps it, in both tools'
      depends_on: [task-005]
      produces:
        - 'src/test/javascript/viewpoint-kernel/fold-cases.json'
        - 'src/test/java/io/morin/archicode/workspace/PlateauFoldServiceTest.java'
        - 'src/test/javascript/viewpoint-kernel/fold-workspace.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
        - 'src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'medium'
      confidence: 65
    - id: task-007
      status: 'done'
      title: 'The folder notes: the look, the fourth sentence, the marks and the capabilities, as true now'
      depends_on: [task-004, task-005]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 90
  edges:
    - from: task-001
      to: task-002
      reason: 'the twin comparison of task-001 is the proof that the capability change leaves the outputs as they were; also both run a Maven build, which writes target/ and runs the editor build, so they do not run at the same time'
    - from: task-002
      to: task-003
      reason: 'task-003 adds a class to the reflection list that task-002 may also touch, and both run a Maven build'
    - from: task-001
      to: task-004
      reason: 'task-004 extends TechnologyTypedNodesTest and reads the fixture of task-001'
    - from: task-003
      to: task-004
      reason: 'task-004 reads lookOf and Look, and the shape sentence'
    - from: task-004
      to: task-005
      reason: 'resource dependency only: both run a build that writes target/editor-webapp and target/classes, so the page task waits; task-005 reads the cases files of task-003 and the fixture of task-001'
    - from: task-005
      to: task-006
      reason: 'resource dependency: task-006 runs the node suite and a Maven build, and the page is final after task-005'
    - from: task-004
      to: task-007
      reason: 'the notes state what the renderers and the titles do'
    - from: task-005
      to: task-007
      reason: 'the notes state what the page does'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'The typed fixture, its twin, and the baseline test: the typed tree as the code reads it today'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-3'
          - 'R-6'
        tdd:
          - 'ASM-1'
          - 'ASM-2'
          - 'DEC-9'
          - 'CON-7'
          - 'CON-8'
          - 'FLOW-1'
          - 'IMP-8'
      outputs:
        - 'src/test/resources/technology-typed/typed/typed.archicode.yaml with its manifests/ folder: two environments (the first uses the second), nodes three deep of free types, applications hosted on inner nodes (the applications key), relationships between applications across the environments, one application element with a type; it declares the types datacentre, cluster and vm with labels, holds on the cluster, a shape on at least two of them (from database, node, person, queue, rectangle) and one label with a space; ids and labels are invented'
        - 'src/test/resources/technology-typed/twin/.archicode.yaml with its manifests/ folder: the same tree with no type key and no declaration (kind: node, kind: environment), so ShippedFilesTest and scripts/byte-identity.sh walk it'
        - 'TechnologyTypedNodesTest.java: the typed folder is copied under the name .archicode.yaml into a temporary folder (the pattern of NodeTypesFixtureTest), loads with views generate, query graph and query views exiting 0 and no stack trace; query graph lists the type of each typed node and its deployments (R-1, ASM-2); the boxes and links of the Map of the technology layer, the deployments and the derived dependencies of the typed tree equal the twin''s (R-3); a test that the two folders differ only by the type and node-types keys'
        - 'If the first assertion of the query graph fails, GetGraphQuery.ElementEntry is changed to write the type and the task says so in its result'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,ShippedFilesTest,NodeTypesFixtureTest'
        - 'npm run format:check'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'The typed tree does not load or the twin differs in a box from the typed tree on the code as it is (ASM-1 is wrong)'
        - 'A fixture name or id looks like a real workspace of the author'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The capabilities Hosting and Using in place of the class tests of the technology layer'
      source_requirements:
        prd:
          - 'R-5'
          - 'R-3'
          - 'R-6'
        tdd:
          - 'DEC-2'
          - 'DEC-7'
          - 'IMP-1'
          - 'IMP-2'
          - 'IMP-9'
          - 'CON-6'
          - 'RISK-7'
      outputs:
        - 'Hosting (Set<String> getApplications(), implemented by Node) and Using (Set<String> getUses(), implemented by Environment) in resource/element/technology; no new Jackson property'
        - 'The call sites of GetGraphQuery (deployments), KernelGraph (applications and uses), KernelViewpointFactory (unionOf), DanglingReferences.find, Removal.heldIn and ElementIndexFactory.create test the interface, or read the layer generically for the two Technology tests of ElementIndexFactory; the Item.Kind.from tests are left to W-4 and W-6'
        - 'The key applications is written by KernelGraph for every Hosting element, an empty list included, and uses for every Using element, as it was for Node and Environment'
        - 'grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l prints 2'
        - 'Hosting and Using in reflect-config.json if NativeReflectionConfigTest asks'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,GetGraphQueryTest,ElementIndexTest,RemovalTest,DanglingReferenceCasesTest,FieldRemovalCasesTest,KernelViewpointFactoryTest,ItemKindTest,TechnologyMapTest,NativeReflectionConfigTest'
        - 'grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l prints 2'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'An output of a shipped workspace or of the twin comparison changes'
        - 'The count of the grep cannot go below 3 without a change of the kernel or of a Jackson reader'
        - 'A call site needs the class of the element for a reason other than applications or uses'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The rule lookOf, the shape sentence, the two cases files and their Java tests'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-4'
          - 'R-6'
          - 'R-11'
        tdd:
          - 'DEC-3'
          - 'DEC-5'
          - 'DEC-6'
          - 'CTR-1'
          - 'CTR-2'
          - 'IF-3'
          - 'IMP-3'
          - 'IMP-8'
          - 'IMP-9'
          - 'ASM-3'
          - 'CON-1'
          - 'CON-3'
          - 'CON-6'
      outputs:
        - 'NodeTypes.Look (name, label, bracket, shape), NodeTypes.lookOf(Settings, Element), the constant SHAPES (database, node, person, queue, rectangle) and NodeTypes.shapeProblems(Settings) returning the sentences of DEC-5 sorted by type; a test compares SHAPES with the enum RenderingShape (workspace does not depend on rendering)'
        - 'The shape sentences are told with the label sentences, before any element, by WorkspaceFactory.create and LayerLoader.load, only when types are declared; an error, exit 1, in a plain and a layered workspace'
        - 'node-type-look-cases.json ({comment, cases: [{id, what, settings, element: {kind, type}, look: {name, label, bracket, shape}}]}) with at least: a built-in kind with no declaration, a built-in kind declared, a declared free type with a shape, one without, an undeclared free word, a type declared while the element writes the kind of another'
        - 'T09 (plain) and T10 (layered) added to node-type-cases.json for the unknown shape; the Java side NodeTypeCasesTest passes, the node side is red until task-005'
        - 'NodeTypeLookCasesTest.java reads node-type-look-cases.json; a test that a workspace of an unknown shape ends with one error: line and no stack trace (in NodeTypesFixtureTest or a test of its own, the folder written in a temporary directory)'
        - 'NodeTypes$Look in reflect-config.json'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypeLookCasesTest,NodeTypeCasesTest,NodeTypesFixtureTest,NativeReflectionConfigTest,GetSchemasQueryTest,LayerLoaderTest'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'A field added to Item or to AbstractElement would enter equals or hashCode (CON-3)'
        - 'The shape check changes the output of a workspace that declares no type'
        - 'node-type-cases.json cannot take T09 and T10 without changing the case ids of W-1'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The look on Item, the renderers, the shape of an atomic box and the titles of the generated views'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-4'
          - 'R-6'
        tdd:
          - 'DEC-4'
          - 'DEC-5'
          - 'DEC-6'
          - 'DEC-7'
          - 'IMP-4'
          - 'IMP-5'
          - 'IMP-6'
          - 'IMP-8'
          - 'CTR-3'
          - 'CTR-4'
          - 'ASM-5'
          - 'CON-3'
      outputs:
        - 'Item has an optional look (NodeTypes.Look), @EqualsAndHashCode.Exclude, set by KernelViewpointFactory.createItems from the element and the settings; an item built by hand takes lookOf of its kind'
        - 'ItemRenderer writes <<name>> where it wrote the lower-cased kind, the word with each run of characters outside [A-Za-z0-9_-] replaced by a dash; PlantumlUtilities.generateQualifiers writes the bracket; RenderingShape.of(Item) gives, for an atomic box, the tag rendering-shape, then the declared shape, then the default of the kind; an opened box keeps rectangle'
        - 'ViewpointService.createViewBuilder takes the Look; the three services write the label in the title of a generated view; GenerateViewsCommand and GetViewsQuery pass the look of the element'
        - 'For a built-in kind that the workspace does not declare, the strings of every output are those of the code before this task'
        - 'TechnologyTypedNodesTest extended: the stereotype, the bracket and the shape in the .puml of the typed tree, the titles, detailed and deep selecting the same references as the twin, the one typed application element drawn the same way, the rendering-shape tag still winning on an atomic box, a free type spelled with a space or a symbol giving a clean stereotype'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,NodeTypeLookCasesTest,NodeTypeCasesTest,ItemKindTest,StableOrderTest,OrderTest,TechnologyMapTest,PlantumlViewRendererTest,KernelViewpointFactoryTest,ViewpointServiceDefaultsTest,OverviewViewpointServiceRepositoryTest,DetailedViewpointServiceRepositoryTest,DeepViewpointFactoryTest,GenerateViewsPropertiesTest,GetGraphQueryTest'
        - 'npm run format:check'
      risk: 'high'
      confidence: 65
      human_review: 'after'
      escalation_triggers:
        - 'ViewpointFixtures, StableOrderTest or OrderTest need a change to pass'
        - 'Any output of a shipped workspace changes, a hash order included'
        - 'A change of Item.Kind, of the matrix or of a gap report seems needed'
        - 'The technology Map expected-boxes.json must change'
      delegation_tier: 'hard_judgment'
      results: 'tier hard_judgment, model sonnet, effort high, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'The page: the look of a type, the type on the record, the bracket of a box and the marks of a shape'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-7'
          - 'R-4'
        tdd:
          - 'DEC-3'
          - 'DEC-5'
          - 'DEC-8'
          - 'IMP-7'
          - 'IMP-8'
          - 'CTR-1'
          - 'CTR-2'
          - 'CTR-3'
          - 'CTR-5'
          - 'IF-2'
          - 'FLOW-2'
          - 'CON-1'
          - 'CON-4'
          - 'RISK-3'
      outputs:
        - 'model/node-types.js: nodeTypeLookOf(settings, record) with the rule of DEC-3, and the unknown-shape sentence told with the label sentences (T09 and T10 green in node-types.test.js)'
        - 'model/element-index.js: indexElementRecursive puts type (a string or null) on the record'
        - 'presentation/diagram-states.js: sub is [ + the bracket + qualifiers + ]; presentation/diagram-layout.js: the dg-node group of a leaf box gets data-type and, only for a declared shape, data-shape and the class dg-shape-NAME; style.css: one rule per shape, in the two themes'
        - 'A box of an element with no type and no declared shape has the markup it had; the trees abbreviations and the order of the navigation stay as they are'
        - 'names.json and java-names.json carry the new names, and node scripts/check-editor.mjs --layers passes'
        - 'node-type-looks.test.js reads node-type-look-cases.json; technology-typed-nodes.test.js opens the typed folder over the embedded kernel and compares its boxes and links with the twin''s, and pins the bracket, data-type, data-shape and the class'
      verification:
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js src/test/javascript/viewpoint-kernel/technology-map-shared.test.js src/test/javascript/viewpoint-kernel/technology-map.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 70
      human_review: 'after'
      escalation_triggers:
        - 'The boxes of a workspace that declares no type differ from the released page in the node suite comparison'
        - 'A shape cannot be marked without a change of the layout sizes'
        - 'The coverage floor of scripts/editor-coverage-floor.json would fall'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'A layered SET of type and a plateau fold that keeps it, in both tools'
      source_requirements:
        prd:
          - 'R-3'
          - 'R-11'
        tdd:
          - 'ASM-4'
          - 'IMP-8'
      outputs:
        - 'A layered case in layer-checks-cases.json (read by LayerLoaderTest and layer-checks.test.js; not layered-cascade-cases.json, which is the cascade of the REMOVE patches of the layered Brightcart, read by BrightcartLayeredDiffTest and editor-reads-layers.test.js) in which a plateau SETs the type of a technology node: both tools load it and draw the references the case lists'
        - 'The check that the SET type is applied: one added test in TechnologyTypedNodesTest (query graph of the layered typed workspace written in a temporary folder says the new type) and one in technology-typed-nodes.test.js (the record of the element carries it)'
        - 'A case of fold-cases.json (read by PlateauFoldServiceTest and fold-workspace.test.js) in which the fold of that plateau writes the type key into the folded manifest'
        - 'No new shipped file: a workspace needed by a case is written in the test, so no walk of the shipped files is added'
        - 'If a case fails (the load refuses the key, or the fold drops it), the task stops and says so: the fix reaches the fold or the kernel and is not in this run'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=PlateauFoldServiceTest,PlateauFoldCommandTest,PlateauFoldBeforeAfterTest,LayerLoaderTest,FoldTest,FoldRewriteTest,TechnologyTypedNodesTest'
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/fold-workspace.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 65
      human_review: 'none'
      escalation_triggers:
        - 'The load refuses a SET on type, or the fold drops the key'
        - 'The fix needs a change of the Rust kernel or of FoldRewrite beyond one line'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-007
      title: 'The folder notes: the look, the fourth sentence, the marks and the capabilities, as true now'
      source_requirements:
        prd:
          - 'R-2'
        tdd:
          - 'IMP-10'
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-5'
          - 'DEC-8'
      outputs:
        - 'viewpoint/CLAUDE.md says that the Map draws a node by the label and the shape of its type and where the look is carried; workspace/CLAUDE.md says the fourth sentence (an unknown shape) and lookOf; the CLAUDE.md of the command line lists the sentence where it lists the others; editor/CLAUDE.md says the look and the marks; each says what is true now, with no wave, run, issue or date'
      verification:
        - 'git diff -U0 -- src/main/java/io/morin/archicode/viewpoint/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/java/io/morin/archicode/CLAUDE.md src/main/editor/CLAUDE.md | grep -E "^\+" | grep -ciE "wave|run [0-9]|w-[0-9]|2026-" prints 0'
        - 'grep -c "lookOf" src/main/java/io/morin/archicode/workspace/CLAUDE.md prints 1 or more'
        - 'grep -c "shape" src/main/editor/CLAUDE.md prints 1 or more'
      risk: 'low'
      confidence: 90
      human_review: 'none'
      escalation_triggers:
        - 'A note would have to name a decision of the wave to make sense'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups:
    - id: parallel-group-001
      tasks:
        - task-006
        - task-007
      reason: 'Both depend on task-005 and write disjoint paths: tests and cases files under src/test for task-006, four CLAUDE.md files for task-007; only task-006 runs a build'
      conflict_risks:
        - 'None on files; task-007 reads the final code of task-004 and task-005'
```

The first five tasks are sequential on purpose. Task-001 to task-004 share the technology fixture, the test class `TechnologyTypedNodesTest` (tasks 001 and 004), `KernelViewpointFactory` (tasks 002 and 004), the reflection list (tasks 002 and 003) and the Maven build (the output directory `target/` and the editor build of `generate-resources`); task-005 and task-006 run the node suite, which reads `target/editor-webapp` that a Maven build rewrites. A parallel run of two of them would race on `target/`, which is why the edges of the graph name the resource and not a data dependency.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates:
    - id: gate-001
      trigger: 'The design differs from the wave manifest on three points: uses stays on the environment (open question 5, TDD DEC-2, Q-1), the model is not reshaped (delegation_reason, Q-3) and the top of the layer stays the environment (Q-2)'
      required_before: []
      required_after: ['task-002']
      reviewer_focus:
        - 'Confirm that uses on an inner technology node is out of this run (the kernel looks a scope up on the environment, so it would be read and ignored), or order DEF-1 (a kernel rule for the nearest scope); the wave criterion 3 is met either way'
        - 'Amend the wave manifest where it says the run reshapes the model of the technology layer, a human act outside the plan'
        - 'Look at the count of the grep (2) and at the capabilities Hosting and Using, which W-6 removes with the classes'
```

This run operates under the autonomy override of the run when the launch carries one: no task is `human_required` and none has `human_review: required`, so none is executed without a stop because of it. Gate-001 is a hand-off after task-002, not a stop of the tasks: the chain goes on, and the author may reverse DEC-2 later through DEF-1 without redoing any task.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'low'
      rationale: 'Test files and a fixture only; the one risk is that a fixture word is taken from the real workspace of the author, which a reviewer reads'
    - id: task-002
      risk: 'medium'
      rationale: 'Eleven class tests of the model, the kernel graph and the deletion and dangling checks change; the proof is the twin comparison of task-001 and the byte-identity script at the end'
    - id: task-003
      risk: 'medium'
      rationale: 'A new refusal at the load (an unknown shape), in a block that no shipped file has; two cases files shared by two tools; a class that must be in the reflection list'
    - id: task-004
      risk: 'high'
      rationale: 'The stereotype, the bracket, the default shape and the title of every generated view of every workspace pass through code that changes; one byte of any output is a failure, and the hash order depends on the equals of Item (CON-3)'
    - id: task-005
      risk: 'medium'
      rationale: 'The page is a mirror of the rule, opened from a disk, with a coverage floor and a name list that a Java test reads; the CSS of the shapes is not proved by a test'
    - id: task-006
      risk: 'medium'
      rationale: 'ASM-4 is a reading of the fold and the layered load; a failure sends the fix to the fold or the kernel, out of scope'
    - id: task-007
      risk: 'low'
      rationale: 'Notes only'
  by_area:
    - area: 'api'
      risk: 'medium'
      rationale: 'ViewpointService.createViewBuilder changes (an internal interface), and the page ElementRecord gains a key; no file format changes except the unknown-shape sentence'
    - area: 'data'
      risk: 'low'
      rationale: 'No manifest, no schema and no saved file changes; the workspace and manifest schema goldens are not touched'
    - area: 'ui'
      risk: 'medium'
      rationale: 'The page draws a bracket and marks a shape; a box with no declared type has the markup of the released page'
    - area: 'infra'
      risk: 'low'
      rationale: 'Nothing is released, and the native image is proved by CI only'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 80
      rationale: 'The pattern of NodeTypesFixtureTest and the fixture of the earlier run are at hand; the unknown is the shape of the twin comparison of the Map in Java'
    - id: task-002
      score: 75
      rationale: 'A mechanical change, but ElementIndexFactory is a generic walk that also covers the application branches (RISK-7)'
    - id: task-003
      score: 75
      rationale: 'The rule is two lines of text with a cases file; wiring in two load paths and the reflection entry are known from the earlier run'
    - id: task-004
      score: 65
      rationale: 'Many call sites, an equality that must stay as it is, and a result judged by the script, not by a test, until Stage 11'
    - id: task-005
      score: 70
      rationale: 'The mirror is a known pattern; the marks and the unchanged markup are testable, the CSS is not'
    - id: task-006
      score: 65
      rationale: 'ASM-4 is unmeasured and the helper files are named by role only'
    - id: task-007
      score: 90
      rationale: 'The rules are in the TDD and the notes have a format'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Test Generation Agent'
      objective: 'Write the typed fixture and its twin and a Java test that loads both and compares what they draw, before any change of the code'
      context:
        prd_excerpts:
          - 'R-1: a typed node of a free type nested in another loads and appears in query graph with its type; R-3: the same derived dependencies as the twin'
        tdd_excerpts:
          - 'DEC-9, ASM-1, ASM-2, CON-7, CON-8, FLOW-1, IMP-8'
      likely_files:
        - 'src/test/resources/technology-typed/**'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
      acceptance_criteria:
        - 'The typed folder loads under the name .archicode.yaml with the three commands exiting 0'
        - 'The typed boxes, links, deployments and derived dependencies equal the twin''s; the folders differ only by type and node-types'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,ShippedFilesTest,NodeTypesFixtureTest'
        - 'npm run format:check'
      escalation_triggers:
        - 'The typed tree and the twin differ in a box on the unchanged code'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Refactoring Agent'
      objective: 'Add Hosting and Using and replace the class tests of the technology layer by them, with no change of any output'
      context:
        prd_excerpts:
          - 'R-5: the grep of instanceof (Node|Environment|Technology) prints at most 3 (13 at the start)'
        tdd_excerpts:
          - 'DEC-2, DEC-7, IMP-1, IMP-2, IMP-9, RISK-7'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/element/technology/Hosting.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Using.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Node.java'
        - 'src/main/java/io/morin/archicode/resource/element/technology/Environment.java'
        - 'src/main/java/io/morin/archicode/cli/GetGraphQuery.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelGraph.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/DanglingReferences.java'
        - 'src/main/java/io/morin/archicode/workspace/Removal.java'
        - 'src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java'
        - 'src/main/resources/META-INF/native-image/**'
      acceptance_criteria:
        - 'The grep prints 2 and the tests of the verification pass unchanged'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,GetGraphQueryTest,ElementIndexTest,RemovalTest,DanglingReferenceCasesTest,FieldRemovalCasesTest,KernelViewpointFactoryTest,ItemKindTest,TechnologyMapTest,NativeReflectionConfigTest'
        - 'grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l prints 2'
        - 'npm run format:check'
      escalation_triggers:
        - 'An output changes'
        - 'A kernel change seems needed'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Write lookOf and the shape sentence in NodeTypes, wire the sentence in both load paths, and pin both with the cases files and their Java tests'
      context:
        prd_excerpts:
          - 'R-2: the label and the shape of a type; R-4: the same sentences in both tools'
        tdd_excerpts:
          - 'DEC-3, DEC-5, DEC-6, CTR-1, CTR-2, IF-3, IMP-3, IMP-8, IMP-9, CON-1, CON-3, CON-6'
      likely_files:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/main/resources/META-INF/native-image/**'
        - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeLookCasesTest.java'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeCasesTest.java'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesFixtureTest.java'
      acceptance_criteria:
        - 'A built-in kind that is not declared gives the strings of today; a declared type gives its label, bracket and shape'
        - 'An unknown shape is one error line in a plain and a layered workspace'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypeLookCasesTest,NodeTypeCasesTest,NodeTypesFixtureTest,NativeReflectionConfigTest,GetSchemasQueryTest,LayerLoaderTest'
        - 'npm run format:check'
      escalation_triggers:
        - 'A new field enters equals or hashCode'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Carry the look on Item and make the renderers and the three titles say it, with the strings of today for a built-in kind that is not declared'
      context:
        prd_excerpts:
          - 'R-2: the Map draws the type; R-4: detailed and deep name a node by the label of its type; R-6: no output of a shipped workspace changes'
        tdd_excerpts:
          - 'DEC-4, DEC-5, DEC-6, DEC-7, IMP-4, IMP-5, IMP-6, CTR-3, CTR-4, ASM-5, CON-3'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/overview/OverviewViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/detailed/DetailedViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/deep/DeepViewpointService.java'
        - 'src/main/java/io/morin/archicode/rendering/RenderingShape.java'
        - 'src/main/java/io/morin/archicode/rendering/plantuml/ItemRenderer.java'
        - 'src/main/java/io/morin/archicode/rendering/plantuml/PlantumlUtilities.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/main/java/io/morin/archicode/cli/GetViewsQuery.java'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
      acceptance_criteria:
        - 'The typed tree draws with the stereotype, bracket, shape and title of its types and selects the same references as the twin'
        - 'ViewpointFixtures, StableOrderTest and OrderTest pass unchanged'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=TechnologyTypedNodesTest,NodeTypeLookCasesTest,NodeTypeCasesTest,ItemKindTest,StableOrderTest,OrderTest,TechnologyMapTest,PlantumlViewRendererTest,KernelViewpointFactoryTest,ViewpointServiceDefaultsTest,OverviewViewpointServiceRepositoryTest,DetailedViewpointServiceRepositoryTest,DeepViewpointFactoryTest,GenerateViewsPropertiesTest,GetGraphQueryTest'
        - 'npm run format:check'
      escalation_triggers:
        - 'Any output of a shipped workspace changes'
        - 'A test built by hand needs a change'
      suggested_subagent_type: '(inline)'
      suggested_model: '(default)'
      suggested_effort: '(inline)'
    - task_id: task-005
      agent_role: 'Frontend Implementation Agent'
      objective: 'Mirror lookOf in the page, put the type on the record, say the bracket in a box and mark a declared shape, with the markup of today for a box that declares nothing'
      context:
        prd_excerpts:
          - 'R-2 and R-7: the page draws a typed box with the label and the shape of its type'
        tdd_excerpts:
          - 'DEC-3, DEC-5, DEC-8, IMP-7, IMP-8, CTR-5, IF-2, FLOW-2, CON-1, CON-4, RISK-3'
      likely_files:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/element-index.js'
        - 'src/main/editor/presentation/diagram-states.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/main/editor/style.css'
        - 'src/main/editor/names.json'
        - 'src/main/editor/java-names.json'
        - 'src/test/javascript/viewpoint-kernel/node-type-looks.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
      acceptance_criteria:
        - 'The node tests of the verification pass, T09 and T10 included'
        - 'A box with no type and no shape has the markup it had'
      verification:
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js src/test/javascript/viewpoint-kernel/technology-map-shared.test.js src/test/javascript/viewpoint-kernel/technology-map.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest'
        - 'npm run format:check'
      escalation_triggers:
        - 'The comparison with the released page fails for a box that declares no type'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-006
      agent_role: 'Test Generation Agent'
      objective: 'Pin that a layered SET of type loads and that the plateau fold keeps the key, in the command line and in the page'
      context:
        prd_excerpts:
          - 'R-3 and R-11: the typed tree behaves as the twin through the layered load and the fold'
        tdd_excerpts:
          - 'ASM-4, IMP-8'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/fold-cases.json'
        - 'src/test/java/io/morin/archicode/workspace/PlateauFoldServiceTest.java'
        - 'src/test/javascript/viewpoint-kernel/fold-workspace.test.js'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/cli/TechnologyTypedNodesTest.java'
        - 'src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
      acceptance_criteria:
        - 'A layered case (layer-checks-cases.json) and a fold case on type pass in the Java tests and the node tests, and the SET type is the one query graph and the page record say'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=PlateauFoldServiceTest,PlateauFoldCommandTest,PlateauFoldBeforeAfterTest,LayerLoaderTest,FoldTest,FoldRewriteTest,TechnologyTypedNodesTest'
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/fold-workspace.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
        - 'npm run format:check'
      escalation_triggers:
        - 'The load refuses the key or the fold drops it'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-007
      agent_role: 'Documentation Agent'
      objective: 'Say in the four folder notes what is true now of the look, the fourth sentence, the marks and the capabilities, with no history'
      context:
        prd_excerpts:
          - 'R-2'
        tdd_excerpts:
          - 'IMP-10, DEC-2, DEC-3, DEC-5, DEC-8'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      acceptance_criteria:
        - 'The notes name lookOf, the fourth sentence and the marks, and contain no wave, run, issue or date'
      verification:
        - 'git diff -U0 -- src/main/java/io/morin/archicode/viewpoint/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/java/io/morin/archicode/CLAUDE.md src/main/editor/CLAUDE.md | grep -E "^\+" | grep -ciE "wave|run [0-9]|w-[0-9]|2026-" prints 0'
        - 'grep -c "lookOf" src/main/java/io/morin/archicode/workspace/CLAUDE.md prints 1 or more'
        - 'grep -c "shape" src/main/editor/CLAUDE.md prints 1 or more'
      escalation_triggers:
        - 'A note needs a decision id to be understood'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'low'
```

## 10. Verification Plan

```yaml
verification_plan:
  checks:
    - task_id: task-001
      methods:
        - 'unit test of the three commands on the typed fixture and of the twin comparison'
        - 'ShippedFilesTest, which walks the twin'
      success_criteria:
        - 'The typed folder loads, query graph lists the types, and the typed boxes, links, deployments and derived dependencies equal the twin''s'
    - task_id: task-002
      methods:
        - 'unit tests of the graph query, the index, the removal, the dangling references, the kernel factory and the Map'
        - 'grep count of the class tests'
      success_criteria:
        - 'The grep prints 2 and no test changes'
    - task_id: task-003
      methods:
        - 'unit tests on the two cases files and on the refused shape'
        - 'NativeReflectionConfigTest'
      success_criteria:
        - 'The look strings of today for an undeclared built-in kind, the declared look otherwise, one error line for an unknown shape'
    - task_id: task-004
      methods:
        - 'unit tests of the typed tree drawn (stereotype, bracket, shape, titles) and of the tests built by hand'
      success_criteria:
        - 'The typed tree draws with its types and selects what the twin selects; ViewpointFixtures, StableOrderTest and OrderTest pass unchanged'
    - task_id: task-005
      methods:
        - 'node tests on the two cases files, the typed folder and the shipped Maps'
        - 'check-editor --layers, EditorReadSchemaTest and ArchitectureDriftTest'
      success_criteria:
        - 'The page says the same look as Java, marks a declared shape, and draws a box with no declaration as before'
    - task_id: task-006
      methods:
        - 'unit and node tests of the layered case and the fold case'
      success_criteria:
        - 'A layered SET of type loads and the fold writes the key'
    - task_id: task-007
      methods:
        - 'grep of the notes'
      success_criteria:
        - 'The notes state the rules and contain no history'
    - task_id: run
      methods:
        - 'the commands that run once at Stage 11, from the repository root with JAVA_HOME as above: ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false; npm run test:unit; npm run test:coverage; npm run format:check; npm run lint; npm run editor:check'
        - 'scripts/byte-identity.sh, then git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt printing nothing; the script runs before the final check'
        - 'grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l prints at most 3 (2 expected)'
        - 'git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json shows no number lower than before'
      success_criteria:
        - 'Every command exits 0 and the printed counts hold; the Native job of CI alone proves the native image; the look of the CSS shapes is not proved by any command and the hand-off says so'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'An output of a shipped workspace changes by a byte, or scripts/byte-identity.sh asks for an exception'
      action: 'Stop the task, restore the output, and report it; no exception is added to the three exceptions files (the wave first non-goal)'
    - condition: 'A task needs a change of the Rust kernel, of CONTRACT_VERSION or of the Jackson discriminant kind'
      action: 'Stop and report: all three are out of scope of this run (DEC-1, DEC-7); DEF-1 holds the kernel rule for uses'
    - condition: 'A field added to Item, AbstractElement or an element changes equals, hashCode or the order of an output'
      action: 'Exclude the field from equals and hashCode (CON-3) or stop and report'
    - condition: 'A rule must change in one tool without the other'
      action: 'Change the cases file and both sides in the same task, never one side alone; the node side of a case written in task-003 is turned green in task-005 and is not a defect before'
    - condition: 'ASM-2 or ASM-4 fails (query graph does not write the type, or the layered load or the fold drops it)'
      action: 'For ASM-2 change GetGraphQuery.ElementEntry in task-001 and say so; for ASM-4 stop task-006, log it as a finding and report, since the fix is in the fold or the kernel'
    - condition: 'The author wants uses on any technology node (the wave default)'
      action: 'Hand off gate-001: DEF-1 is a run of its own, the criteria of the wave are not changed by this plan'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run (rustup or the JDK missing)'
      action: 'Log it as a finding in the prg, report the check as not run and continue with the tasks that do not depend on it'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'blocked'
  recommendation: 'proceed_with_review'
  autonomy_level: 'medium'
  total_tasks: 7
  autonomous_tasks: 3
  review_before_tasks: 0
  review_after_tasks: 4
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
    - task-005
    - task-006
  parallel_groups:
    - parallel-group-001
  required_human_gates:
    - gate-001
  highest_risk_tasks:
    - task-004
    - task-002
    - task-003
  lowest_confidence_tasks:
    - task-004
    - task-006
    - task-005
  next_action: 'Unmet: the criterion The Verification Plan commands pass at Stage 11 (npm run test:unit fails on the test the real page: --statements HEAD passes in src/test/javascript/editor-build/check-editor-statements.test.js, because the working tree changes the page and is not committed; npm run test:coverage not run after it)'
  criteria:
    - 'A typed technology tree gives the same boxes, links, deployments and derived dependencies as its twin and appears in query graph with its type'
    - 'The label, bracket, stereotype and shape of a type come from lookOf, pinned by node-type-look-cases.json in both tools, and the Map, detailed and deep draw them'
    - 'An unknown shape is one error line in both tools (T09, T10)'
    - 'The class tests of the technology layer are capability tests: the grep prints 2'
    - 'The page marks a declared shape and draws a box with no declaration as before'
    - 'A layered SET of type and the plateau fold carry the key'
    - 'The Verification Plan commands pass at Stage 11 with the exceptions files unchanged'
  untouchable:
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
    - 'src/test/resources/schemas/workspace.schema.json'
    - 'src/test/resources/technology-map/expected-boxes.json'
```
