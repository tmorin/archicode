---
title: Execution Plan — Typed nodes in the application layer
status: completed
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/run/run-0237-application-typed-nodes/tdd-0237-application-typed-nodes.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0237
wave: 036
---

# Execution Plan: Typed nodes in the application layer

Profile TDD+pln: there is no PRD, so R-1 to R-14 are the IDs the TDD labels (section "PRD Traceability"), taken from the clauses of the wave manifest. The TDD is the design (DEC-1 to DEC-8, IMP-1 to IMP-10, CTR-1 to CTR-3, IF-1 to IF-3, FLOW-1 and FLOW-2, ASM-1 to ASM-6; its five questions are resolved inline, none open). The plan commits nothing: the commit is a human step outside it. Every Maven command runs with `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` (the shell Java is 21); a command that runs a node test first runs `npm run editor:build` (it needs rustup), and a Maven command runs the same build in its phase `generate-resources`, so two tasks that build never run at the same time: the chain below is sequential for that reason, not for a data dependency, and the edges say so.

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so no task stops for a human whether or not the launch carries the autonomy override of this run (an autonomous run of `complete-run` executes the `review_before` and `human_required` tasks without a stop; here there are none, and an override, if the launch carries one, is logged in the run's progress log). The tasks that change a shared component (the class test of the item, the nesting rule, the printed forms of the rule, the page's mirror) are `review_after`; task-003, the one widening whose proof is one byte of output, has `risk: high` and is verified at the elevated pair of the active profile. The wave gives this run `delegation: hard_judgment`; the TDD resolves its judgment calls (Q-1 to Q-5, DEC-2 reversible), so the tasks that remain are `standard`, and task-003 carries the one decision left to the evidence (the byte-identity checkpoint, gate-001).

Tests by zone: a task lists only fast checks (a few named test classes, one node test file, a format check of the files it changes; a Maven run of a few classes still costs minutes because the build starts first, so a task never runs a package glob). The whole suites (`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint`, `npm run editor:check`), `scripts/byte-identity.sh` with the diff of its three exceptions files, and the two `instanceof` counts belong to the Verification Plan and run once at Stage 11 or in the wave's phase gate; no task lists them. The one exception in time, not in listing, is the checkpoint of gate-001: the TDD asks that `scripts/byte-identity.sh` run right after the widening of task-003 and before any pinned sentence is edited, so the orchestrator runs it between task-003 and task-004 (it is a command, not a task).

Tests red by design: the widening of task-003 changes what a container holds before the sentences that say it move. After task-003 these existing tests are red on purpose and are turned green by the tasks named: `LayerLoaderTest`, `GuideTest`, `ManifestSchemaTest` and `ManualExamplesTest` (task-004), `EditorReadSchemaTest`, `layer-checks.test.js` and the node tests that pin the container-under-container refusal (`move-elsewhere.test.js`, `move-editor.test.js`), and `application-typed-nodes.test.js` as it reads the deep manifests (task-005). `layer-checks.test.js` is also red after task-004, which edits the shared cases file for the Java side, and green after task-005, which edits the page's mirror. No task before task-004 asks for any of these to pass.

Four readings of the TDD that this plan keeps, stated so the reviewer sees them (the fourth is gap-009: the deep chain is read through workspace files that `scripts/byte-identity.sh` does not walk). First, the five findings of the Stage 5 review of the TDD (the IMP-8 references that should be IMP-6, the wording of DEC-3, the line range of `Kind.from`, the unused imports, the single telling of the DEC-2 withdrawal) are not yet applied to the TDD text; the tasks below follow the corrected reading and gap-002 records it. Second, the grep count of the technology `instanceof` is 2 today and both sit in `Kind.from`, so the plan targets 0 for both counts. Third, `ArchitectureImpactTest` and `ArchitectureDriftTest` are read, not edited (IMP-7), because no class is added or removed.

## 1. Executive Summary

```yaml
summary:
  status: 'done'
  product_goal: 'an author nests application nodes of free types as deep as they like (a container holds containers), each drawn with the label and shape of its type by the four viewpoints, a node of a person-shaped type drawn as a person, and the application layer no longer tested by class outside the model; every file written with the built-in kinds reads, saves and draws as before'
  technical_approach: 'Pin the baseline first (a typed application fixture three deep and its twin written with built-in kinds, read by the command line and by the page on the unchanged code), then read the kind of an item from the name of the model class once (NodeTypes.kindName, Item.Kind.from with no instanceof), then widen ContainerElement by one kind (a container holds containers) alone and let scripts/byte-identity.sh judge it, then move the sentences, goldens, manual and shared cases that name what a container holds, then the page mirror line and the pinned moves, then the fold, importer and layered cases, then the folder notes'
  total_tasks: 7
  parallel_groups: 0
  high_risk_tasks: 1
  human_review_gates: 1
  autonomy_level: 'high'
  recommendation: 'proceed'
  criteria:
    - 'The typed application fixture (domain, service, module three deep, and a five-deep chain written with container under container) loads in the command line and in the page; views generate, query graph and query views exit 0; the four viewpoints draw the boxes, links and selected elements of the twin, with the label, bracket, stereotype and shape of each type, a person-shaped leaf drawn as a person (R-1, R-2, R-3, R-4)'
    - 'ContainerElement names component and container, a container under a container loads with and without plateaus, a system or a person under a container and anything under a component are refused with the sentence of today with the container list changed to component, container (R-4, R-10)'
    - 'grep of instanceof for the five application classes prints 0, and the same grep for Node, Environment and Technology prints 0 (R-5)'
    - 'scripts/byte-identity.sh exits 0 with the three exceptions files unchanged since d1894e9, the golden of query schemas workspace unchanged, and ArchitectureDriftTest and ArchitectureImpactTest passing with impact-questions.json unchanged (R-6)'
    - 'The shared cases file, the page mirror, the guide, the manifest schema golden and the manual say the same container rule, EditorReadSchemaTest passes, and the page offers a container as a child of a container (R-7)'
    - 'A LikeC4 container under a container is written and the importers are not edited; the folder notes say what is true now with no wave, run or date (R-9)'
    - 'The commands of the Verification Plan pass at Stage 11 and the coverage floor is unchanged (R-8)'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-14 are the clauses of the wave manifest that the TDD labels; each maps to a DEC of the TDD and to a task below: R-1 and R-2 task-001 and task-003, R-3 task-001, R-4 and R-10 task-003 to task-005, R-5 task-002, R-6 gate-001 and the Verification Plan, R-7 task-005, R-8 the Verification Plan, R-9 task-006, R-14 task-007'
    - 'IMP-1 is task-003; IMP-2 is task-002; IMP-3 and IMP-4 are task-004; IMP-5 is task-005; IMP-6 is spread by test over tasks 001 to 006 (each test file belongs to one task); IMP-7, IMP-9 are read-only checks of task-007; IMP-8 is the DEC-5 case of task-006; IMP-10 is task-007'
    - 'DEC-3 is task-002, DEC-2 is task-003, DEC-4 is pinned by task-001 (no code), DEC-5 is task-006, DEC-6 changes nothing and is pinned by the byte-identity checkpoint, DEC-7 is task-005, DEC-8 is task-001 and task-003'
    - 'The order of work of the TDD (first test on the unchanged code, DEC-2 alone, byte-identity before any pinned sentence is edited, then the sentences, goldens and tests) is the order of the graph below, with the checkpoint as gate-001'
  gaps:
    - id: gap-001
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln), so R-1 to R-14 are TDD labels of wave clauses, not requirements reviewed by a product owner'
      impact: 'low'
      recommendation: 'The plan cites the TDD IDs and the wave clauses; the acceptance criteria are the criteria of the wave, phase P2, criteria 1 to 5'
    - id: gap-002
      type: 'inconsistency'
      description: 'The five findings of the Stage 5 review are not yet in the TDD text: ASM-5 and the DEC-8 tradeoffs name IMP-8 where IMP-6 (the tests) is meant; DEC-3 does not say that the lookup returns the ArchiCodeException for no match (not a raw IllegalArgumentException), upper-cases with Locale.ROOT, and that no subclass or proxy of the seven classes exists; Current State and IMP-2 give Kind.from as lines 137 to 149 where it spans 137 to 154; IMP-2 does not say the imports of Item.java that become unused are removed; the withdrawal of DEC-2 is told four times'
      impact: 'low'
      recommendation: 'None of them changes a task. Task-002 follows the corrected reading of DEC-3 (an exact lookup of the lower-cased simple name with Locale.ROOT; the ArchiCodeException of today for no match; the unused imports of Item.java removed, which PMD checks), and the TDD text is for the main agent to correct (Stage 5 findings still open at Stage 9; only the DEC-8 fixture sentence of gap-009 was corrected by Stage 9); if it is not corrected before Stage 10, the reader of the TDD reads IMP-6 for the IMP-8 of ASM-5 and DEC-8'
    - id: gap-003
      type: 'ambiguity'
      description: 'The TDD says the typed fixture holds a five-deep chain and the first test of the plan is on the unchanged code, but a container under a container does not load before the widening (ASM-3), so the whole fixture cannot be the baseline'
      impact: 'medium'
      recommendation: 'Task-001 writes the fixture three deep (the chain of the gate: system, container of type service, component of type module, the person and the person-shaped component, the environment, the saved views); task-003 adds the container-under-container branch in one more manifest file per folder (manifests-deep/deep.yaml, a container written with header.parent under a container of the first branch, then a deeper one), read through a second workspace file per folder (see gap-009), so no manifest of task-001 is edited by task-003 and the twin keeps its mirror image'
    - id: gap-004
      type: 'risk'
      description: 'The widening makes existing tests red until the sentences move (the tests named in the preamble), and the shared cases file is a contract of two tools that cannot be edited in one task without either side red'
      impact: 'low'
      recommendation: 'The red tests are listed with the task that turns each green; task-004 edits the cases file with the Java side, task-005 the node side by the mirror, and no task before task-004 asks for a red test to pass; a red test is read as a sentence to move with its reason, never as a test to delete (RISK-5)'
    - id: gap-005
      type: 'risk'
      description: 'RISK-1: a shipped workspace or a fixture that the script walks has an element under a container that the container refuses, so a sentence moves and the script needs an exception, which the wave forbids (CON-2)'
      impact: 'high'
      recommendation: 'gate-001 runs scripts/byte-identity.sh between task-003 and task-004; on a failure the run stops, the annotation of task-003 is withdrawn (one line of ContainerElement, one of Container), the depth is left to W-6 (Q-1), and tasks 004 and 005 are replaced by the removal of the deep manifests and of their cases while task-002, task-001, task-006 and task-007 stand'
    - id: gap-006
      type: 'ambiguity'
      description: 'The shared cases file has no case for a container under a container by header.parent, plain and layered, nor for a container under a component'
      impact: 'low'
      recommendation: 'Task-004 adds the cases (ids continue the file) and reads the sentence of each from the text the model says; a component under a component is asserted as refused with the sentence of today, in task-004 for the cases file and in task-006 for the Java assertion on a built workspace'
    - id: gap-007
      type: 'ambiguity'
      description: 'The TDD gives the page test (application-typed-nodes.test.js) one description, but its deep part cannot pass before the page mirror (task-005) and its baseline part must pass before any change (task-001)'
      impact: 'low'
      recommendation: 'Task-001 writes the file with the baseline cases; task-005 adds the deep-chain cases to it. The file is red after task-003 only for the deep manifests that task-003 adds to the folders, and green after task-005; the plan names it in the preamble'
    - id: gap-008
      type: 'risk'
      description: 'The wave gate lists the e2e suite and the coverage floor; this run does not run the e2e suite (no spec reads an application row of a container under a container) and the floor is checked by a git diff only'
      impact: 'low'
      recommendation: 'Task-007 confirms by grep that no spec under src/test/e2e writes a container under a container; the Verification Plan runs the diff of the floor'
    - id: gap-009
      type: 'inconsistency'
      description: 'The TDD (DEC-8, ASM-6) puts the five-deep chain in a twin whose workspace file is .archicode.yaml. scripts/byte-identity.sh walks every .archicode.yaml under src and runs the base jar (archicode-0.19.0) and the new jar on it; the base jar refuses a container under a container, the new one loads it, so the exit code and the outputs differ and gate-001 fails by construction, which would withdraw DEC-2 for a reason that is the fixture and not a shipped workspace (and an exception is forbidden, CON-2). The typed folder escapes the walk only because it is named typed.archicode.yaml (CON-8)'
      impact: 'high'
      recommendation: 'Done in this plan: the twin .archicode.yaml and the typed workspace file of task-001 stay three deep (the base jar loads them, so the walk compares equal outputs); the container-under-container manifests live in manifests-deep/ and are read only through typed-deep.archicode.yaml and twin-deep.archicode.yaml, which the script does not walk and the tests copy as .archicode.yaml into a temp folder. The TDD text of DEC-8 is corrected to say so in the same stage; ShippedFilesTest and shipped-files.test.js walk .archicode.yaml only, so they stay green after task-003 and the deep fixtures are loaded by ApplicationTypedNodesTest and application-typed-nodes.test.js (the shipped-files rule of the repository)'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'The baseline on the unchanged code: the typed application fixture three deep and its twin, read by the command line and by the page'
      depends_on: []
      produces:
        - 'src/test/resources/application-typed/typed/typed.archicode.yaml'
        - 'src/test/resources/application-typed/typed/manifests/**'
        - 'src/test/resources/application-typed/twin/.archicode.yaml'
        - 'src/test/resources/application-typed/twin/manifests/**'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 75
    - id: task-002
      status: 'done'
      title: 'The kind of an item is read from the name of the model class: NodeTypes.kindName and Item.Kind.from with no instanceof'
      depends_on: [task-001]
      produces:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/test/java/io/morin/archicode/viewpoint/ItemKindTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 85
    - id: task-003
      status: 'done'
      title: 'The widening alone: a container holds containers, with the deep manifests and the load and round-trip cases'
      depends_on: [task-002]
      produces:
        - 'src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java'
        - 'src/main/java/io/morin/archicode/resource/element/application/Container.java'
        - 'src/test/resources/application-typed/typed/manifests-deep/deep.yaml'
        - 'src/test/resources/application-typed/twin/manifests-deep/deep.yaml'
        - 'src/test/resources/application-typed/typed/typed-deep.archicode.yaml'
        - 'src/test/resources/application-typed/twin/twin-deep.archicode.yaml'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'high'
      confidence: 70
    - id: task-004
      status: 'done'
      title: 'The sentences, goldens, manual and shared cases that name what a container holds, Java side'
      depends_on: [task-003]
      produces:
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
        - 'src/test/resources/guide/golden.md'
        - 'src/test/resources/schemas/manifest.schema.json'
        - 'src/doc/README.adoc'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-005
      status: 'done'
      title: 'The page: the mirror of ContainerElement, the two pinned moves, and the deep chain read by the page'
      depends_on: [task-004]
      produces:
        - 'src/main/editor/core/read-schema.js'
        - 'src/test/javascript/viewpoint-kernel/move-elsewhere.test.js'
        - 'src/test/javascript/viewpoint-kernel/move-editor.test.js'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-006
      status: 'done'
      title: 'The fold, the layered type, the importer and the refusal cases of the widened rule'
      depends_on: [task-005]
      produces:
        - 'src/test/javascript/viewpoint-kernel/fold-cases.json'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-007
      status: 'done'
      title: 'The folder notes, and the read-only checks of the model of ArchiCode, the native hints and the e2e specs'
      depends_on: [task-006]
      produces:
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 85
  edges:
    - from: task-001
      to: task-002
      reason: 'the baseline is written and green on the unchanged code before any change (ASM-2, ASM-6); task-002 then runs it again to show that reading the kind by name moves no output'
    - from: task-002
      to: task-003
      reason: 'each task runs a build that writes target/, so two tasks never run at once; task-003 reuses the fixture and the test class of task-001 and the item of task-002'
    - from: task-003
      to: task-004
      reason: 'the sentences move only after the widening exists and after gate-001 has shown that no shipped output moves (RISK-1)'
    - from: task-004
      to: task-005
      reason: 'the node side of the shared cases file and the page mirror follow the Java side; the same build resource'
    - from: task-005
      to: task-006
      reason: 'the fold and layered cases are read by both tools and need the mirror and the cases file of tasks 004 and 005 to hold; the same build resource'
    - from: task-006
      to: task-007
      reason: 'the notes describe the final code of tasks 002 to 006'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'The baseline on the unchanged code: the typed application fixture three deep and its twin, read by the command line and by the page'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-3'
        tdd:
          - 'ASM-2'
          - 'ASM-3'
          - 'ASM-6'
          - 'DEC-4'
          - 'DEC-8'
          - 'IMP-6'
          - 'FLOW-1'
      outputs:
        - 'src/test/resources/application-typed/typed/typed.archicode.yaml with manifests/: settings.node-types declaring domain (label with a space, holds service), service (holds module), module, partition and actor (shape person); a solution of a declared type holding a system of type domain, a container of type service under it holding a component of type module (the three-deep case of the gate), a second branch of the same shape, a person of type actor, a component of type actor (a leaf of another kind drawn as a person), relationships between leaves of both branches, a technology environment hosting two of the applications, and the saved views detailed, deep, overview and an application map (folded and opened); the file is not named .archicode.yaml (CON-8); ids and labels are invented (CON-7)'
        - 'src/test/resources/application-typed/twin/.archicode.yaml with manifests/: the same tree with no type and no node-types declaration, so the built-in kinds draw'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java (new): query graph lists each type and the ids; views generate, query views exit 0; for every generated file the boxes and links of the typed folder equal the twin; the titles, stereotypes, brackets and the declared shape are in the .puml of the typed folder; detailed and deep select the references the depth of the path says; the map, folded and opened, draws the boxes and links of the twin; the person-shaped leaf of a component is drawn as a person; the twin and the typed folder differ only by the key type and the declaration node-types'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js (new): the page opens both folders over the embedded kernel and gives the same boxes and links, the brackets, data-type and data-shape (technology-typed-nodes.test.js is the precedent for the harness)'
        - 'The tests are green on the unchanged code: if the fixture does not load or does not draw as the twin, say so in the result, it is ASM-2 failing, and add the code that the failure shows inside this task'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ApplicationTypedNodesTest,ShippedFilesTest,TechnologyTypedNodesTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/shipped-files.test.js'
        - 'npx prettier --check src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      risk: 'low'
      confidence: 75
      human_review: 'none'
      escalation_triggers:
        - 'The typed fixture does not load or does not draw as its twin with the unchanged code (ASM-2 is wrong): stop and report what the packaged jar says'
        - 'A command of the fixture needs a manifest key that the unchanged code does not have'
        - 'The twin differs from the typed folder by more than type and node-types'
        - 'A file named .archicode.yaml under src/test/resources would need a container under a container: it must not exist (the byte-identity script would hand it to the base jar, gap-009)'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The kind of an item is read from the name of the model class: NodeTypes.kindName and Item.Kind.from with no instanceof'
      source_requirements:
        prd:
          - 'R-5'
        tdd:
          - 'DEC-3'
          - 'IMP-2'
          - 'CTR-2'
          - 'ASM-1'
      outputs:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java: kindName(Element) returns the lower-cased (Locale.ROOT) simple name of the element class; effectiveType calls it for its fallback, with the same result as before'
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java: Kind.from looks the name up among the seven values with an exact comparison and keeps the ArchiCodeException("unable to find a matching for", element) for no match (never a raw IllegalArgumentException); the seven instanceof tests go and the imports that become unused are removed (PMD checks them); the enum, its labels and its order do not change'
        - 'src/test/java/io/morin/archicode/viewpoint/ItemKindTest.java: its seven assertions and its stranger stay, a case through kindName for the seven kinds and for a type written on an element (the kind is the class, not the type)'
        - 'No other output moves: the matrix kind column, the comparison and the shape default read the same enum'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ItemKindTest,NodeTypesFixtureTest,NodeTypeCasesTest,NodeTypeLookCasesTest,ApplicationTypedNodesTest,TechnologyTypedNodesTest,StableOrderTest,KernelViewpointFactoryTest,GetGraphQueryTest,PlateauMatrixCommandTest'
        - 'test "$(grep -nE "instanceof (Solution|Container|Component|Person|System|Node|Environment|Technology)\b" src/main/java/io/morin/archicode/viewpoint/Item.java src/main/java/io/morin/archicode/workspace/NodeTypes.java | wc -l)" = 0'
        - 'npx prettier --check src/main/java/io/morin/archicode/viewpoint/Item.java src/main/java/io/morin/archicode/workspace/NodeTypes.java src/test/java/io/morin/archicode/viewpoint/ItemKindTest.java'
      risk: 'medium'
      confidence: 85
      human_review: 'after'
      escalation_triggers:
        - 'A test of the stable order or of the matrix changes its output: the kind name of a class differs from the enum name, stop and report which'
        - 'A subclass or a proxy of one of the seven classes exists in main or in the tests: report it, the exact lookup would not find it'
        - 'ItemKindTest needs a test double that is not an anonymous class: say what it is'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The widening alone: a container holds containers, with the deep manifests and the load and round-trip cases'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-4'
          - 'R-10'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-6'
          - 'DEC-8'
          - 'ASM-1'
          - 'ASM-3'
          - 'ASM-4'
          - 'ASM-5'
          - 'IMP-1'
          - 'CTR-1'
          - 'FLOW-1'
          - 'FLOW-2'
          - 'RISK-1'
          - 'RISK-4'
      outputs:
        - 'src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java: @JsonSubTypes names Component (component) and Container (container); no other annotation, no field'
        - 'src/main/java/io/morin/archicode/resource/element/application/Container.java: implements Parent<ContainerElement>, SystemElement and ContainerElement; no new field, nothing in equals or hashCode (CON-3), no new class (CON-6)'
        - 'src/test/resources/application-typed/{typed,twin}/manifests-deep/deep.yaml (new, one in each folder): a container written with header.parent under a container of the first branch, then a deeper one, then a component, so the chain shop.catalog.search.index.shard is five ids deep (the typed one carries the types partition and module, the twin none); the folder manifests-deep is outside the glob manifests/** of the workspace files of task-001, so neither of them reads it'
        - 'src/test/resources/application-typed/typed/typed-deep.archicode.yaml and src/test/resources/application-typed/twin/twin-deep.archicode.yaml (new): the workspace file of task-001 of the folder (same settings, same node-types for the typed one) with manifests.paths ["manifests/**", "manifests-deep/**"]. Neither is named .archicode.yaml, on purpose (gap-009): scripts/byte-identity.sh walks every .archicode.yaml under src and runs the base jar (archicode-0.19.0), which refuses a container under a container, so a walked twin with the deep chain would differ between the two jars and gate-001 would fail by construction; the twin .archicode.yaml of task-001 stays three deep, which the base jar loads'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java: the helper that copies a folder copies manifests-deep too, and the deep cases run on typed-deep and twin-deep (copied as .archicode.yaml into a temp folder, as TechnologyTypedNodesTest does): the deep chain loads, query graph lists it with each type, detailed and deep select the references the depth of the path says, the typed and twin boxes and links stay equal, and the manifest of the deep container round-trips'
        - 'The existing tests that name a container list or a container under a container are not edited by this task (gap-004): they are red on purpose until task-004 and task-005'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ApplicationTypedNodesTest,ManifestRoundTripCorpusTest,ItemKindTest,StableOrderTest,KernelViewpointFactoryTest,GetGraphQueryTest,TechnologyTypedNodesTest,NativeReflectionConfigTest'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java src/main/java/io/morin/archicode/resource/element/application/Container.java src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      risk: 'high'
      confidence: 70
      human_review: 'after'
      escalation_triggers:
        - 'Jackson reads container from the two interfaces differently from one (ASM-4): stop and report the error line; the precedent is System, which implements two interfaces of the same package'
        - 'A shipped output moves (a test of the list above goes red for a reason other than the sentences of task-004): stop, restore, and report; gate-001 decides the withdrawal'
        - 'The deep chain does not draw as the twin draws it'
        - 'A deep fixture is placed where scripts/byte-identity.sh walks it (a file named .archicode.yaml): move it behind typed-deep.archicode.yaml or twin-deep.archicode.yaml'
        - 'A class is added to the model or a field to equals or hashCode'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The sentences, goldens, manual and shared cases that name what a container holds, Java side'
      source_requirements:
        prd:
          - 'R-4'
          - 'R-6'
          - 'R-10'
        tdd:
          - 'CON-1'
          - 'CON-9'
          - 'CTR-1'
          - 'IMP-3'
          - 'IMP-4'
          - 'IF-1'
          - 'FLOW-2'
          - 'ASM-5'
          - 'Q-5'
      outputs:
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json: the 20 sentences that name (known: component) for a container holder become (known: component, container) (the order is the sorted order of Nesting.kindsHeldBy); new cases: a container under a container by header.parent loads, plain and layered; a system under a container is still refused; a container under a component is refused with the sentence of today'
        - 'src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java: its 2 sentences'
        - 'src/test/resources/guide/golden.md: the container holds component, container and the key kind lists component and container (the guide keeps its 30 KB budget)'
        - 'src/test/resources/schemas/manifest.schema.json: the holds of the container and the union of its elements; src/test/resources/schemas/workspace.schema.json is NOT edited and does not move (CON-9)'
        - 'src/doc/README.adoc: the sentence "a container holds components" and the sample error line under it say what a container holds now; the manual is run by its tests'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=LayerLoaderTest,GuideTest,GuideCorpusTest,ManifestSchemaTest,ManifestSchemaCorpusTest,GetSchemasQueryTest,ManualExamplesTest,CommandReferenceTest,ApplicationTypedNodesTest'
        - 'git diff --stat -- src/test/resources/schemas/workspace.schema.json'
        - 'npx prettier --check src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'Another sentence than the container list moves in the cases file: stop, it is a drift of the rule, not a mechanical edit'
        - 'The golden of the guide passes its 30 KB budget'
        - 'The golden of query schemas workspace changes (CON-9)'
        - 'layer-checks.test.js is red after this task: expected by design (gap-004), task-005 turns it green; any other node test red here is reported'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'The page: the mirror of ContainerElement, the two pinned moves, and the deep chain read by the page'
      source_requirements:
        prd:
          - 'R-7'
          - 'R-4'
        tdd:
          - 'DEC-7'
          - 'IMP-5'
          - 'IF-2'
          - 'CON-4'
          - 'RISK-2'
          - 'RISK-5'
      outputs:
        - 'src/main/editor/core/read-schema.js: READ_SCHEMA.kinds.ContainerElement is { component: ..., container: ... } as the class says, and nothing else of the page changes; names.json, java-names.json and layers.json do not change (CON-4)'
        - 'src/test/javascript/viewpoint-kernel/move-elsewhere.test.js (line near 756) and move-editor.test.js (line near 821): the two sentences that pinned a container refused under a container now use a component as the holder (a component that holds nothing), and each file gains a case that a container is offered a container and moves under it'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js: the deep fixtures of task-003 (typed-deep.archicode.yaml and twin-deep.archicode.yaml, opened as the workspace file of the folder) are read by the page, the same boxes and links as the twin, data-type on the chain, and a container is offered as a child of a container in the create forms and the Move dialog'
        - 'Any other node test that pinned a container as a leaf of its kind is read, and a red test is a sentence moved with its reason, never a test deleted (RISK-5)'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/move-elsewhere.test.js src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/core/read-schema.js src/test/javascript/viewpoint-kernel/move-elsewhere.test.js src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'EditorReadSchemaTest is red for another table than ContainerElement: stop and report, the mirror drifted from the classes'
        - 'A node test of a workspace that writes no container under a container changes (a page output moves)'
        - 'The page needs a form, a function or a name beyond the one line of the mirror: that is W-5, stop'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'The fold, the layered type, the importer and the refusal cases of the widened rule'
      source_requirements:
        prd:
          - 'R-4'
          - 'R-9'
          - 'R-10'
        tdd:
          - 'DEC-5'
          - 'DEC-2'
          - 'IMP-6'
          - 'IMP-8'
          - 'ASM-5'
          - 'RISK-3'
      outputs:
        - 'src/test/javascript/viewpoint-kernel/fold-cases.json: a fold case with a container under a container (read by PlateauFoldServiceTest and fold-workspace.test.js)'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json: a layered case that SETs type on an application element and keeps it after the load'
        - 'src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java: a LikeC4 container under a container is written and is no longer one of the dropped elements; every other drop and the mapping of the kinds are as before; likec4-expected-report.txt and likec4-expected/ are not edited and the test says so'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java: a component under a component, and a system under a container, are still refused with the sentence of today (one error: line, no stack trace)'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=PlateauFoldServiceTest,PlateauFoldCommandTest,PlateauFoldBeforeAfterTest,LayerLoaderTest,LikeC4MapperTest,ApplicationTypedNodesTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/fold-workspace.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'git diff --stat -- src/test/resources/likec4-expected-report.txt src/test/resources/likec4-expected'
        - 'npx prettier --check src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'The golden report of the LikeC4 import moves: the shipped model nests a container in a container, which the TDD says no shipped model does (DEC-5): stop and report'
        - 'The fold of a container under a container differs between the two tools'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-007
      title: 'The folder notes, and the read-only checks of the model of ArchiCode, the native hints and the e2e specs'
      source_requirements:
        prd:
          - 'R-14'
          - 'R-4'
          - 'R-6'
        tdd:
          - 'IMP-7'
          - 'IMP-9'
          - 'IMP-10'
          - 'CON-5'
          - 'CON-6'
          - 'Q-2'
      outputs:
        - 'src/main/java/io/morin/archicode/CLAUDE.md, workspace/CLAUDE.md, viewpoint/CLAUDE.md and src/main/editor/CLAUDE.md say what is true now: a container holds components and containers (the schema, the guide, the importer lines), the nesting rule and NodeTypes.kindName, Item.Kind read from the name of the model class, the mirror of ContainerElement; no wave, run, issue or date in any of the four'
        - 'docs/architecture/** and src/main/resources/META-INF/native-image/** are not edited; src/test/javascript/architecture/impact-questions.json does not change'
        - 'Confirmation by grep that no spec under src/test/e2e writes a container under a container'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/java/io/morin/archicode/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/java/io/morin/archicode/viewpoint/CLAUDE.md src/main/editor/CLAUDE.md'
        - 'git diff --stat -- docs/architecture src/main/resources/META-INF/native-image src/test/javascript/architecture/impact-questions.json'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest,NativeReflectionConfigTest'
      risk: 'low'
      confidence: 85
      human_review: 'none'
      escalation_triggers:
        - 'ArchitectureDriftTest or ArchitectureImpactTest fails: a class or a tags.path moved, stop and report, impact-questions.json is not edited by this run (Q-2)'
        - 'A folder note carries history before this task: leave it and report it, do not rewrite notes this run does not own'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups: []
```

No two tasks run at once. Every task runs a build (`npm run editor:build` or the Maven phase `generate-resources`) that rewrites `target/`, and the node suite reads `target/editor-webapp`, so two parallel tasks would race on it; tasks 001, 003 and 006 share `ApplicationTypedNodesTest.java`, tasks 004 and 006 share `layer-checks-cases.json`, tasks 001 and 005 share `application-typed-nodes.test.js`, and task-007 describes the final code. The edges name those resources, not a data dependency.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates:
    - id: gate-001
      trigger: 'RISK-1: the widening of task-003 is judged by one byte of output of a shipped workspace; the TDD says the script runs right after it and before any pinned sentence moves'
      required_before: ['task-004']
      required_after: ['task-003']
      reviewer_focus:
        - 'scripts/byte-identity.sh exits 0 on the tree after task-003, the three exceptions files unchanged since d1894e9 (git diff d1894e9 HEAD --stat prints nothing for them)'
        - 'If it does not: the run stops, the annotation of task-003 is withdrawn and the depth is left to W-6 (Q-1); no exception is added'
```

The gate is a checkpoint, not a human decision: the orchestrator runs the command between the two tasks, and the result is logged in the run's progress log. No task is `critical` or `human_required`, and nothing touches authentication, data deletion by the program, a migration or a release. The `review_after` tasks (002 to 005) are read by the reviewer of the run at Stage 9 to 11, who checks that no output of a workspace written with the built-in kinds moved, that the two tools say the same sentences from the one cases file, and that the page changed by one line of its mirror. This run operates under the autonomy override of the run when the launch carries one; no task here would stop without it.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'low'
      rationale: 'Tests and fixtures only; a failure on the unchanged code is the signal the plan wants (ASM-2)'
    - id: task-002
      risk: 'medium'
      rationale: 'The function is read by the renderers, the comparison and the matrix; an exact lookup replaces class tests, so a class named differently from its kind would move an output; ItemKindTest and the stable-order tests guard it'
    - id: task-003
      risk: 'high'
      rationale: 'It widens the rule read by about 270 shipped files; the only proof that no output moves is scripts/byte-identity.sh (RISK-1), and Jackson reads one name from two interfaces for the first time on this class (RISK-4)'
    - id: task-004
      risk: 'medium'
      rationale: 'Twenty sentences, three goldens and the manual move in one edit; a drift between two tools is a defect only the shared cases file shows (RISK-2)'
    - id: task-005
      risk: 'medium'
      rationale: 'One line of the hand-written mirror decides the create forms and the Move dialog of every container; other node tests may pin a container as a leaf (RISK-5)'
    - id: task-006
      risk: 'low'
      rationale: 'Tests only; the importer output of a shipped model is pinned and must not move (RISK-3)'
    - id: task-007
      risk: 'low'
      rationale: 'Notes and read-only checks'
  by_area:
    - area: 'api'
      risk: 'high'
      rationale: 'the manifest schema (what a container holds) and the sentences of two tools change on purpose; every file that loaded still loads'
    - area: 'data'
      risk: 'medium'
      rationale: 'no data migration: the rule only widens; a shipped manifest is not migrated'
    - area: 'ui'
      risk: 'low'
      rationale: 'the page changes by one line of its mirror; the Type field and the navigation by type are W-5'
    - area: 'docs'
      risk: 'low'
      rationale: 'the manual and the folder notes state what is true now'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 75
      rationale: 'ASM-2 was observed on a scratch workspace with the packaged jar, but the fixture is large (declarations, two branches, an environment, four saved views) and the page harness is new for the application layer'
    - id: task-002
      score: 85
      rationale: 'The expression of effectiveType already derives the name; the seven values are the seven class names; the test exists'
    - id: task-003
      score: 70
      rationale: 'Two lines of main code, but the Jackson merge of two type infos (ASM-4) is read, not run, and the byte-identity result is not known until gate-001'
    - id: task-004
      score: 80
      rationale: 'Mechanical, and every sentence has a red test that names it; the text of the manual line is a judgment'
    - id: task-005
      score: 80
      rationale: 'One line, but the number of node tests that pin a container as a leaf is not counted (IMP-5 found two)'
    - id: task-006
      score: 80
      rationale: 'Test cases over code that exists; the fold of a deep container is the one new thing'
    - id: task-007
      score: 85
      rationale: 'The notes are short and checked by grep and by three tests'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Test Generation Agent'
      objective: 'Write the typed application fixture three deep and its twin, and the Java and node tests that read them, green on the unchanged code'
      context:
        prd_excerpts:
          - 'R-1: a fixture that declares domain, service and module and nests them three deep loads, with views generate, query graph and query views exiting 0; R-2: the four viewpoints draw it with the labels and shapes of the types; R-3: a node of a person-shaped type is drawn as a person'
        tdd_excerpts:
          - 'ASM-2, ASM-3, ASM-6, DEC-4, DEC-8, CON-7, CON-8, IMP-6, FLOW-1'
      likely_files:
        - 'src/test/resources/application-typed/typed/typed.archicode.yaml'
        - 'src/test/resources/application-typed/typed/manifests/**'
        - 'src/test/resources/application-typed/twin/.archicode.yaml'
        - 'src/test/resources/application-typed/twin/manifests/**'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      acceptance_criteria:
        - 'Both folders load in the command line and in the page; the typed folder draws the boxes and links of the twin with the label, bracket, stereotype and shape of each type'
        - 'The person-shaped component is drawn as a person in the command line'
        - 'The twin and the typed folder differ only by type and node-types'
        - 'No file of src/test/resources/technology-typed or node-types is edited'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ApplicationTypedNodesTest,ShippedFilesTest,TechnologyTypedNodesTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/shipped-files.test.js'
        - 'npx prettier --check src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      escalation_triggers:
        - 'The fixture does not load or draw as its twin on the unchanged code'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Make Item.Kind.from read the kind from NodeTypes.kindName and remove the seven instanceof tests, with no output moving'
      context:
        prd_excerpts:
          - 'R-5: the grep of instanceof for the five application classes prints 0'
        tdd_excerpts:
          - 'DEC-3, IMP-2, CTR-2, ASM-1; the corrected reading of gap-002 (exact lookup, ArchiCodeException for no match, Locale.ROOT, unused imports removed)'
      likely_files:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/test/java/io/morin/archicode/viewpoint/ItemKindTest.java'
      acceptance_criteria:
        - 'ItemKindTest keeps its seven assertions and its stranger and gains the kindName cases'
        - 'No instanceof of a model class remains in Item.java and NodeTypes.java'
        - 'effectiveType gives the result it gave'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ItemKindTest,NodeTypesFixtureTest,NodeTypeCasesTest,NodeTypeLookCasesTest,ApplicationTypedNodesTest,TechnologyTypedNodesTest,StableOrderTest,KernelViewpointFactoryTest,GetGraphQueryTest,PlateauMatrixCommandTest'
        - 'test "$(grep -nE "instanceof (Solution|Container|Component|Person|System|Node|Environment|Technology)\b" src/main/java/io/morin/archicode/viewpoint/Item.java src/main/java/io/morin/archicode/workspace/NodeTypes.java | wc -l)" = 0'
        - 'npx prettier --check src/main/java/io/morin/archicode/viewpoint/Item.java src/main/java/io/morin/archicode/workspace/NodeTypes.java src/test/java/io/morin/archicode/viewpoint/ItemKindTest.java'
      escalation_triggers:
        - 'An output of the matrix or of the stable order moves'
        - 'A subclass or proxy of the seven classes exists'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Widen ContainerElement by container, nothing else, add the deep manifests to both fixture folders, and prove the load, the depth and the round trip'
      context:
        prd_excerpts:
          - 'R-4: nest application nodes as deep as the author likes; R-10: no rule on depth, holds checks one level; R-6: built-in files unchanged'
        tdd_excerpts:
          - 'DEC-2, DEC-6, ASM-3, ASM-4, ASM-5, CTR-1, FLOW-1, FLOW-2, RISK-1, RISK-4; System implements ApplicationElement and SolutionElement in the same package and is the precedent'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java'
        - 'src/main/java/io/morin/archicode/resource/element/application/Container.java'
        - 'src/test/resources/application-typed/typed/manifests-deep/deep.yaml'
        - 'src/test/resources/application-typed/twin/manifests-deep/deep.yaml'
        - 'src/test/resources/application-typed/typed/typed-deep.archicode.yaml'
        - 'src/test/resources/application-typed/twin/twin-deep.archicode.yaml'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      acceptance_criteria:
        - 'A container under a container loads (inline and by header.parent), round-trips, and is drawn as the twin draws it, five ids deep'
        - 'No file named .archicode.yaml under src holds a container under a container: the deep fixtures are read through typed-deep.archicode.yaml and twin-deep.archicode.yaml only'
        - 'The two annotations are the only change of main code; no class, no field, nothing in equals or hashCode'
        - 'The tests that name the old container list are not edited and are red on purpose until task-004 and task-005'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ApplicationTypedNodesTest,ManifestRoundTripCorpusTest,ItemKindTest,StableOrderTest,KernelViewpointFactoryTest,GetGraphQueryTest,TechnologyTypedNodesTest,NativeReflectionConfigTest'
        - 'npx prettier --check src/main/java/io/morin/archicode/resource/element/application/ContainerElement.java src/main/java/io/morin/archicode/resource/element/application/Container.java src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      escalation_triggers:
        - 'Jackson reads container from two interfaces differently from one'
        - 'A shipped output moves for a reason other than the sentences of task-004'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Move every sentence, golden and manual line that names what a container holds, and add the layered container-under-container cases to the shared cases file, Java side green'
      context:
        prd_excerpts:
          - 'R-4, R-6, R-10: the two tools say the same sentences from one cases file; query schemas workspace does not move'
        tdd_excerpts:
          - 'CON-1, CON-9, CTR-1, IMP-3, IMP-4, IF-1, FLOW-2, Q-5'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
        - 'src/test/resources/guide/golden.md'
        - 'src/test/resources/schemas/manifest.schema.json'
        - 'src/doc/README.adoc'
      acceptance_criteria:
        - 'Every sentence that listed (known: component) for a container holder lists (known: component, container); no other sentence moves'
        - 'The guide, the manifest schema golden and the manual say component and container; the workspace schema golden is byte for byte as before'
        - 'New cases: container under container by header.parent, plain and layered; system under container refused; container under component refused with the sentence of today'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=LayerLoaderTest,GuideTest,GuideCorpusTest,ManifestSchemaTest,ManifestSchemaCorpusTest,GetSchemasQueryTest,ManualExamplesTest,CommandReferenceTest,ApplicationTypedNodesTest'
        - 'git diff --stat -- src/test/resources/schemas/workspace.schema.json'
        - 'npx prettier --check src/test/java/io/morin/archicode/workspace/LayerLoaderTest.java'
      escalation_triggers:
        - 'A sentence other than the container list moves'
        - 'The golden of query schemas workspace changes'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-005
      agent_role: 'Frontend Implementation Agent'
      objective: 'Change the one line of the page mirror, move the two pinned container-under-container refusals, and read the deep chain with the page'
      context:
        prd_excerpts:
          - 'R-7: the editor offers a container under a container; EditorReadSchemaTest passes'
        tdd_excerpts:
          - 'DEC-7, IMP-5, IF-2, CON-4, RISK-2, RISK-5'
      likely_files:
        - 'src/main/editor/core/read-schema.js'
        - 'src/test/javascript/viewpoint-kernel/move-elsewhere.test.js'
        - 'src/test/javascript/viewpoint-kernel/move-editor.test.js'
        - 'src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      acceptance_criteria:
        - 'READ_SCHEMA.kinds.ContainerElement says component and container, as the class does'
        - 'The two moves that said a container cannot go under a container use a component as the holder, and a container is offered a container'
        - 'layer-checks.test.js, application-typed-nodes.test.js and the two move tests pass; no name list changes'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/layer-checks.test.js src/test/javascript/viewpoint-kernel/move-elsewhere.test.js src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/core/read-schema.js src/test/javascript/viewpoint-kernel/move-elsewhere.test.js src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js'
      escalation_triggers:
        - 'EditorReadSchemaTest is red for another table than ContainerElement'
        - 'The page needs more than the one line'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-006
      agent_role: 'Test Generation Agent'
      objective: 'Add the fold case, the layered type case, the LikeC4 keep case and the refusal assertions of the widened rule'
      context:
        prd_excerpts:
          - 'R-9: the importers still write the built-in kinds; R-4, R-10'
        tdd_excerpts:
          - 'DEC-5, DEC-2, IMP-6, IMP-8, ASM-5, RISK-3'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/fold-cases.json'
        - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
        - 'src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java'
        - 'src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      acceptance_criteria:
        - 'The fold of a container under a container is the same in both tools'
        - 'A layered SET of type on an application element is kept by the load in both tools'
        - 'A LikeC4 container under a container is written; the golden report is unchanged'
        - 'A component under a component is refused with the sentence of today'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=PlateauFoldServiceTest,PlateauFoldCommandTest,PlateauFoldBeforeAfterTest,LayerLoaderTest,LikeC4MapperTest,ApplicationTypedNodesTest'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/fold-workspace.test.js src/test/javascript/viewpoint-kernel/layer-checks.test.js'
        - 'git diff --stat -- src/test/resources/likec4-expected-report.txt src/test/resources/likec4-expected'
        - 'npx prettier --check src/test/java/io/morin/archicode/importer/LikeC4MapperTest.java src/test/java/io/morin/archicode/cli/ApplicationTypedNodesTest.java'
      escalation_triggers:
        - 'The golden report of the LikeC4 import moves'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-007
      agent_role: 'Documentation Agent'
      objective: 'Write what is true now in the four folder notes and confirm by reading that the model of ArchiCode, the native hints, impact-questions.json and the e2e specs need no change'
      context:
        prd_excerpts:
          - 'R-14: no class is added, so no reflection hint; R-6: docs/architecture loads and its two tests pass'
        tdd_excerpts:
          - 'IMP-7, IMP-9, IMP-10, CON-5, CON-6, Q-2'
      likely_files:
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      acceptance_criteria:
        - 'The notes state the widened rule, kindName and the mirror with no wave, run, issue or date'
        - 'docs/architecture, the native-image folder and impact-questions.json are unchanged'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/java/io/morin/archicode/CLAUDE.md src/main/java/io/morin/archicode/workspace/CLAUDE.md src/main/java/io/morin/archicode/viewpoint/CLAUDE.md src/main/editor/CLAUDE.md'
        - 'git diff --stat -- docs/architecture src/main/resources/META-INF/native-image src/test/javascript/architecture/impact-questions.json'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest,NativeReflectionConfigTest'
      escalation_triggers:
        - 'ArchitectureDriftTest or ArchitectureImpactTest fails'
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
        - 'Java test of the fixture and its twin on the unchanged code'
        - 'node test of the page on both folders'
      success_criteria:
        - 'The typed folder loads and draws as its twin with the look of each type; the twin and the typed folder differ only by type and node-types'
    - task_id: task-002
      methods:
        - 'ItemKindTest and the tests that read Item.Kind'
        - 'grep of instanceof in the two files'
      success_criteria:
        - 'The kind of each of the seven classes is read by name, a stranger is the same ArchiCodeException, and no output moves'
    - task_id: task-003
      methods:
        - 'Java test of the load, the depth and the round trip of a container under a container'
        - 'the stable-order, graph and native-hint tests'
      success_criteria:
        - 'A container under a container loads, round-trips and is drawn as the twin; the only main code changed is the two annotations'
    - task_id: task-004
      methods:
        - 'LayerLoaderTest, the guide, schema and manual tests'
        - 'git diff of the workspace schema golden'
      success_criteria:
        - 'Every sentence names component, container for what a container holds and nothing else moves; the workspace schema golden is unchanged'
    - task_id: task-005
      methods:
        - 'node tests of the shared cases, the two moves and the deep chain'
        - 'EditorReadSchemaTest'
      success_criteria:
        - 'The mirror says what the classes say and the page offers a container under a container'
    - task_id: task-006
      methods:
        - 'fold, layered, importer and refusal tests in both tools'
        - 'git diff of the LikeC4 golden report'
      success_criteria:
        - 'The two tools fold and load the same, the LikeC4 container under a container is written, the golden report is unchanged'
    - task_id: task-007
      methods:
        - 'grep of the notes for history, git diff of the files that must not change'
        - 'ArchitectureDriftTest, ArchitectureImpactTest, NativeReflectionConfigTest'
      success_criteria:
        - 'The notes carry no history and the model, the hints and impact-questions.json are unchanged and pass their tests'
    - task_id: run
      methods:
        - 'gate-001, between task-003 and task-004, from the repository root with JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem: scripts/byte-identity.sh'
        - 'the commands that run once at Stage 11, with the same JAVA_HOME for Maven: ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false; npm run test:unit; npm run test:coverage; npm run format:check; npm run lint; npm run editor:check'
        - 'scripts/byte-identity.sh again, then git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt printing nothing'
        - 'grep -rnE "instanceof (Solution|Container|Component|Person|System)\b" src/main/java | wc -l printing 0, and grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l printing 0'
        - 'git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json shows no number lower than before'
      success_criteria:
        - 'Every command exits 0, the three exceptions files and the coverage floor are unchanged, both counts print 0; the e2e suite is not run by this run (no spec writes a container under a container, task-007); the shapes as PlantUML and the page CSS render them, the Native job and a person drawn by the page are not proved by any command and the hand-off says so; the npm run test:unit test that compares the page with HEAD fails while the working tree is uncommitted, which is the commit step outside the plan'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'scripts/byte-identity.sh finds an output that moves at gate-001, or at Stage 11'
      action: 'Stop. Do not add an exception to the three exceptions files (the wave first non-goal). At gate-001 withdraw the annotation of task-003 (ContainerElement and Container), remove the deep manifests and their cases, leave the depth to W-6 (Q-1), and run the rest of the plan with tasks 004 and 005 reduced to what the three-deep criterion needs; report it'
    - condition: 'A task needs a change of the Rust kernel, of CONTRACT_VERSION, of the importers, of Container fields in equals or hashCode, of a new model class, or of a manifest key'
      action: 'Stop and report: all are out of scope of this run (the TDD Non-Goals, CON-3, CON-6)'
    - condition: 'A rule must change in one tool without the other'
      action: 'Change the cases file and both sides in the same run of tasks (004 and 005), never one side alone; the red node test after task-004 is the one expected case'
    - condition: 'The golden of query schemas workspace or of the LikeC4 import report changes'
      action: 'Stop the task, restore the golden, and report it (CON-9, DEC-5, RISK-3)'
    - condition: 'A test other than the ones named in the preamble goes red after task-003'
      action: 'Read it as a sentence or a pinned behaviour; move it with its reason in the task that owns it, or stop if it shows an output of a shipped workspace moving; never delete the test'
    - condition: 'The page needs a form, a Type field or a navigation order for the application layer'
      action: 'Out of scope (W-5): hand off to a run of its own'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run (rustup missing, JDK 25 missing)'
      action: 'Log it as a finding in the prg, report the check as not run, and continue with the tasks that do not depend on it'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'done'
  recommendation: 'proceed'
  autonomy_level: 'high'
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
    - task-007
  parallel_groups: []
  required_human_gates: []
  highest_risk_tasks:
    - task-003
    - task-004
    - task-005
  lowest_confidence_tasks:
    - task-003
    - task-001
    - task-004
  next_action: 'Run task-001: write the typed application fixture three deep and its twin, and the Java and node tests that read them, and run them on the unchanged code'
  criteria:
    - 'The typed application fixture loads in both tools and the four viewpoints draw it as its twin with the label, bracket, stereotype and shape of each type, a person-shaped leaf drawn as a person'
    - 'A container holds containers, with and without plateaus, and the refusals of the other pairs keep their sentences with the container list changed'
    - 'No instanceof of a model class remains for the application and technology classes'
    - 'The workspace outputs of the built-in kinds do not move: the byte-identity script is green and the three exceptions files, the workspace schema golden and impact-questions.json are unchanged'
    - 'The shared cases file, the page mirror, the guide, the manifest schema golden and the manual say the same container rule and EditorReadSchemaTest passes'
    - 'A LikeC4 container under a container is written and the importers are not edited'
    - 'The folder notes state what is true now with no history'
    - 'The Verification Plan commands pass at Stage 11 with the coverage floor unchanged'
  untouchable:
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
    - 'src/test/resources/schemas/workspace.schema.json'
    - 'src/test/resources/likec4-expected-report.txt'
    - 'src/test/resources/likec4-expected/**'
    - 'src/test/resources/technology-map/expected-boxes.json'
    - 'src/test/resources/technology-typed/**'
    - 'src/test/resources/node-types/**'
    - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
    - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
    - 'src/test/javascript/architecture/impact-questions.json'
```
