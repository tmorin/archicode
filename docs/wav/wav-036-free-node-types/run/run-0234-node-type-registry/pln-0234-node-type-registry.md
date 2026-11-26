---
title: Execution Plan — Declared node types in the workspace file
status: blocked
date: 2026-11-25
related:
  - docs/wav/wav-036-free-node-types/run/run-0234-node-type-registry/tdd-0234-node-type-registry.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0234
wave: 036
---

# Execution Plan: Declared node types in the workspace file

Profile TDD+pln: there is no PRD, so R-1 to R-8 are the IDs the TDD labels (section "PRD Traceability"), taken from the wave manifest. The TDD is the design (DEC-1 to DEC-9, IMP-1 to IMP-9, CTR-1 to CTR-3, IF-1 to IF-3). The plan commits nothing: the commit is a human step outside it. Every Maven command runs with `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` (the shell Java is 21); a command that runs the node suite first runs `npm run editor:build` (it needs rustup).

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so no task stops for a human whether or not the launch carries the autonomy override (the wave's override, if any, is logged in the wave's progress log). The tasks that touch a shared component (the settings class, the element base class, the load path) are `review_after`; their independent verification runs at the elevated pair of the active profile.

Tests by zone: a task lists only fast checks (a few test classes, one node test file, a format check of the files it changes). The whole suites (`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run test:coverage`, `npm run format:check`, `npm run lint`, `npm run editor:check`), `scripts/byte-identity.sh` with the diff of the three exceptions files, and the count of `instanceof` lines belong to the Verification Plan and run once at Stage 11 or in the wave's phase gate; no task lists them. One test is written red by one task and turned green by a later one: `EditorReadSchemaTest` is red after task-001 (the class carries `type`, the editor mirror does not yet) and green after task-003; task-001 does not ask for it and task-003 does.

The open question Q-1 of the TDD (the clause of gate criterion 1 of P1, "`query schemas workspace` prints it", conflicts with the byte-identity of that command) is not a blocking gap of this plan: the plan takes DEC-7 (the workspace schema stays as released), task-001 proves it, and the amendment of the wave manifest is a human step outside the plan, carried in the hand-off.

## 1. Executive Summary

```yaml
summary:
  status: 'pending'
  product_goal: 'an author declares settings.node-types in .archicode.yaml and writes type on an element; the command line and the editor read, keep and save them, and say the same three sentences about them; every shipped workspace is unchanged'
  technical_approach: 'Add the Jackson classes (NodeType in Settings, type on AbstractElement) and hide the block from the workspace schema, then one Java utility NodeTypes with its three checks wired in LayerLoader (layered) and in WorkspaceFactory.create (plain) and pinned by one JSON cases file, then the editor mirror (reader, saver, node-types.js, layerProblemsOf), then a fixture proved loadable by both tools, and the folder notes'
  total_tasks: 5
  parallel_groups: 1
  high_risk_tasks: 0
  human_review_gates: 1
  autonomy_level: 'medium'
  recommendation: 'proceed_with_review'
  criteria:
    - 'A workspace that declares types with a label, a shape and holds loads with views generate, query graph and query views exiting 0, in the command line and in the editor'
    - 'The three sentences (type not declared, node not held, declared type with no label) are the text of one cases file read by a Java test and a node test'
    - 'query schemas workspace and every output on a workspace with no block are unchanged; the manifest schema gains the type key only'
    - 'The editor opens, shows and saves a workspace that declares types and a manifest that carries type, with no unknown key failure and without dropping either key'
    - 'The new Jackson classes are registered for the native image and EditorReadSchemaTest passes'
    - 'The folder notes state the settings block, the type key and the three sentences as true now'
    - 'PMD, verify with the integration tests, the node tests, coverage, format, lint, editor:check and scripts/byte-identity.sh pass at Stage 11 with the three exceptions files unchanged and the instanceof count at most 13'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-8 each map to at least one DEC of the TDD and to a task below (R-6 is DEC-3 and task-002, the drawing of a person being left to a later wave)'
    - 'IMP-1, IMP-2, IMP-4 and IMP-8 are task-001; IMP-3 and the cases file of IMP-7 are task-002; IMP-5 and IMP-6 are task-003; the fixture and load tests of IMP-7 are task-004; IMP-9 is task-005'
    - 'The Verification Plan carries the commands of the TDD section Observability and Verification and the measure of the instanceof count'
  gaps:
    - id: gap-001
      type: 'contradiction'
      description: 'Gate criterion 1 of P1 says query schemas workspace prints the block; criterion 6 and the unchanged exceptions files forbid any change of that output (TDD Q-1, DEC-7)'
      impact: 'medium'
      recommendation: 'The plan follows DEC-7 and task-001 proves the golden unchanged; the author or the main agent amends the criterion of the wave manifest (drop the clause or authorise one stdout rule); the gate agent of P1 reads criterion 1 with DEC-7'
    - id: gap-002
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln); R-1 to R-8 are taken from the wave manifest by the TDD'
      impact: 'low'
      recommendation: 'Accepted; the task source_requirements cite the TDD labels'
    - id: gap-003
      type: 'ambiguity'
      description: 'The node test harness (harness, mem-folder) and the way DanglingReferenceCasesTest drives the command line are the pattern for the cases test, but the exact helper signatures are read from those files, not from the TDD'
      impact: 'low'
      recommendation: 'Task-002 and task-003 read dangling-reference-cases.json, DanglingReferenceCasesTest.java and dangling-references.test.js first and copy their pattern'
    - id: gap-004
      type: 'risk'
      description: 'AbstractElement equality takes type (IMP-2), which may move Fold and the removed-element copy tests'
      impact: 'medium'
      recommendation: 'Task-001 runs FoldTest, RemovedElementCopyTest and the plateau comparison tests'
    - id: gap-006
      type: 'contradiction'
      description: 'The TDD and the first draft of the plan said DanglingReferences.find runs in WorkspaceFactory.create for a plain workspace; the repository shows it runs at the load only in LayerLoader, and that a layered load also passes through create with no files'
      impact: 'medium'
      recommendation: 'Resolved at Stage 9: the TDD (Current State, IMP-3, ASM-1) and this plan now wire NodeTypes in LayerLoader.load for a layered workspace and in create after indexLayers for a plain one, checked once, and a layered case proves it'
    - id: gap-005
      type: 'risk'
      description: 'The Native job runs on CI only, so the reflection entries are proved here by NativeReflectionConfigTest alone'
      impact: 'low'
      recommendation: 'The hand-off says the native image was not proved on the branch'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Settings.NodeType, the type key of an element, the hidden workspace schema and the reflection entries'
      depends_on: []
      produces:
        - 'src/main/java/io/morin/archicode/resource/workspace/Settings.java'
        - 'src/main/java/io/morin/archicode/resource/element/AbstractElement.java'
        - 'src/main/java/io/morin/archicode/cli/GetSchemasQuery.java'
        - 'src/main/resources/META-INF/native-image/'
        - 'src/test/resources/schemas/manifest.schema.json'
        - 'src/test/java/io/morin/archicode/resource/workspace/NodeTypeReadTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'NodeTypes utility with its three checks, wired into WorkspaceFactory and LayerLoader, and the shared cases file with its Java test'
      depends_on: [task-001]
      produces:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeCasesTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'Editor mirror: the readers, the saver, model/node-types.js and layerProblemsOf, with the node test on the cases file'
      depends_on: [task-001, task-002]
      produces:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/layer-loader.js'
        - 'src/main/editor/model/settings.js'
        - 'src/main/editor/core/read-schema.js'
        - 'src/main/editor/persistence/save.js'
        - 'src/main/editor/layers.json'
        - 'src/main/editor/java-names.json'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-004
      status: 'done'
      title: 'Fixture that declares types, its load by the command line and by the editor, and the pinned refused form'
      depends_on: [task-002, task-003]
      produces:
        - 'src/test/resources/node-types/node-types.archicode.yaml'
        - 'src/test/resources/node-types/manifests/'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesFixtureTest.java'
        - 'src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-005
      status: 'done'
      title: 'Folder notes state the settings block, the type key and the three sentences'
      depends_on: [task-003]
      produces:
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 85
  edges:
    - from: task-001
      to: task-002
      reason: 'NodeTypes reads Settings.nodeTypes and the type of an element'
    - from: task-001
      to: task-003
      reason: 'EditorReadSchemaTest compares the mirror with the classes of task-001'
    - from: task-002
      to: task-003
      reason: 'The node test reads the cases file that task-002 writes, and the editor mirror reproduces the sentences of NodeTypes'
    - from: task-002
      to: task-004
      reason: 'The command-line load of the fixture goes through the wired checks'
    - from: task-003
      to: task-004
      reason: 'The editor load of the fixture needs the mirror'
    - from: task-003
      to: task-005
      reason: 'The notes describe the final shape of both tools'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Settings.NodeType, the type key of an element, the hidden workspace schema and the reflection entries'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-3'
          - 'R-4'
          - 'R-5'
          - 'R-8'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-7'
          - 'DEC-8'
          - 'IMP-1'
          - 'IMP-2'
          - 'IMP-4'
          - 'IMP-8'
          - 'CTR-1'
          - 'CTR-2'
      outputs:
        - 'Settings carries nodeTypes, read from the key node-types, a map from a type name to a NodeType value class with label, shape, holds (a LinkedHashSet) and layer (application or technology); an absent label is not a Jackson error'
        - 'AbstractElement carries an optional String type, null by default and never written when null'
        - 'GetSchemasQuery hides nodeTypes from the workspace schema with a mixin (the field carries a JsonProperty, so the mixin must hide the property whole, field and getter, and the golden proves it), so src/test/resources/schemas/workspace.schema.json is unchanged'
        - 'src/test/resources/schemas/manifest.schema.json is regenerated and differs by the type key of the element kinds only'
        - 'NodeType and its builder classes are registered in the reflection configuration where Settings.Facets.Facet is'
        - 'a test reads a settings block and an element that carry the new keys, and a file with no new key reads as before'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=GetSchemasQueryTest,NativeReflectionConfigTest,NodeTypeReadTest,FoldTest,RemovedElementCopyTest,PlateauComparisonTest,MapperFormatTest'
        - 'git diff --stat -- src/test/resources/schemas/workspace.schema.json prints nothing'
        - 'git diff -- src/test/resources/schemas/manifest.schema.json adds the type property and changes no other line'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'The workspace schema golden cannot stay unchanged with the block hidden'
        - 'FoldTest or the plateau comparison tests fail on the added field in a way that needs a change of the kernel'
        - 'A shipped workspace output changes'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'NodeTypes utility with its three checks, wired into WorkspaceFactory and LayerLoader, and the shared cases file with its Java test'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-6'
          - 'R-7'
        tdd:
          - 'DEC-3'
          - 'DEC-4'
          - 'DEC-5'
          - 'DEC-6'
          - 'IMP-3'
          - 'IMP-7'
          - 'CTR-3'
          - 'IF-1'
          - 'IF-3'
          - 'FLOW-1'
      outputs:
        - 'NodeTypes holds the built-in seven (solution, system, container, component, person, environment, node, each with its kind name as label and no holds, person also with shape person) overlaid by the declared ones, effectiveType(element), and problems(...) sorted by reference then sentence'
        - 'The label error comes before any element check; the not-declared warning exists only when the block is not empty; the holds check reads the effective type of the direct child, one level, and only when the holder declares holds'
        - 'LayerLoader.load calls it beside problems(...) for a layered workspace (with its own map of files, and a Warnings it is given), and WorkspaceFactory.create(Workspace, Map) calls it after ElementIndexFactory.indexLayers for a plain one (with sourceByReference); a layered load, which also passes through create, is checked once; errors become one ArchiCodeException line, warnings go to Warnings; a plateau never contributes settings'
        - 'node-type-cases.json holds a plain and a layered case for each of the three sentences, a case with no declared type (no warning), a case with a plateau, the files of the workspace, the cli lines with the exit code and the editor problems and warnings, the sentences being the text of the TDD with the placeholders filled'
        - 'NodeTypeCasesTest reads the cases file and compares the command-line side byte for byte'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypeCasesTest,DanglingReferenceCasesTest,LayerLoaderTest,WorkspaceWithoutPlateausTest'
        - 'a case with no types declared produces no warning line in NodeTypeCasesTest'
        - 'a layered case shows each warning once'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'The sentences of the TDD cannot be told the same by the two load paths'
        - 'A check needs a change of Nesting or of a class of the elements beyond the optional key'
        - 'An output of a workspace with no block changes'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Editor mirror: the readers, the saver, model/node-types.js and layerProblemsOf, with the node test on the cases file'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-4'
        tdd:
          - 'ASM-3'
          - 'ASM-5'
          - 'CON-4'
          - 'IMP-5'
          - 'IMP-6'
          - 'IF-2'
          - 'CTR-1'
          - 'CTR-2'
      outputs:
        - 'read-schema.js lists the type key of every element kind and the node-types key of the settings; settings.js reads and keeps node-types and refuses an unknown key inside a type with the sentence of the command line; save.js keeps node-types and a manifest type when another setting or element is saved'
        - 'model/node-types.js mirrors NodeTypes, is listed in layers.json in the layer model, and its names are in java-names.json (pointing at NodeTypes.java) and names.json; layerProblemsOf calls it'
        - 'node-types.test.js reads node-type-cases.json and checks the editor side of every case, plus a save case that keeps the block and a manifest type'
        - 'EditorReadSchemaTest and ArchitectureDriftTest pass'
      verification:
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/dangling-references.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest,NodeTypeCasesTest'
        - 'npm run editor:check'
        - 'npm run format:check'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'The editor cannot say a sentence the same as the command line without a change of the cases file'
        - 'A new part would change the layer order that ArchitectureDriftTest compares with the model of ArchiCode'
        - 'The save path rewrites an element the author did not touch'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Fixture that declares types, its load by the command line and by the editor, and the pinned refused form'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-2'
          - 'R-5'
        tdd:
          - 'DEC-9'
          - 'IMP-7'
          - 'RISK-5'
          - 'FLOW-1'
      outputs:
        - 'src/test/resources/node-types/node-types.archicode.yaml declares cluster (holds vm), vm and datacentre, with manifests of kind node that carry them, and no content of the real workspace of the author'
        - 'NodeTypesFixtureTest copies the folder, renames the file to .archicode.yaml and runs views generate, query graph and query views, each exiting 0, then a refused form (a node held by a type that does not hold it) that prints one error line with no stack trace'
        - 'node-types-fixture.test.js opens the same folder in the editor harness and shows no problem'
        - 'no entry in src/test/resources/shipped-files; scripts/byte-identity.sh and the three exceptions files are unchanged'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypesFixtureTest'
        - 'node --test src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'git status --short -- scripts/ prints nothing'
        - 'npm run format:check'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'The fixture needs a name other than node-types.archicode.yaml to be left out of the byte-identity walk'
        - 'The base jar comparison would list the fixture'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Folder notes state the settings block, the type key and the three sentences'
      source_requirements:
        prd:
          - 'R-2'
        tdd:
          - 'IMP-9'
          - 'CON-1'
      outputs:
        - 'src/main/java/io/morin/archicode/CLAUDE.md states settings.node-types, the type key, the built-in seven, the hidden workspace schema and the three sentences, as true now'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md says where NodeTypes runs'
        - 'src/main/editor/CLAUDE.md names the new model part if its layer lines list the parts'
        - 'none of the three notes names a wave, a run, an issue, a decision id or a date'
      verification:
        - 'grep -nEi "wave|run 0|wav-|DEC-|issue" on the added lines of the three notes prints nothing'
        - 'grep -c "node-types" src/main/java/io/morin/archicode/CLAUDE.md prints at least 1'
        - 'npm run format:check'
      risk: 'low'
      confidence: 85
      human_review: 'none'
      escalation_triggers:
        - 'A note would have to state something that the code does not do yet'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups:
    - id: parallel-group-001
      tasks:
        - task-004
        - task-005
      reason: 'Both depend on task-003 and write disjoint paths: tests and a fixture under src/test, and three CLAUDE.md files'
      conflict_risks:
        - 'None on files; both read the same final code'
```

The first three tasks are sequential on purpose: task-001 and task-002 share the settings and the load path, and task-003 mirrors what task-002 fixes.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates:
    - id: gate-001
      trigger: 'The wave manifest criterion 1 of phase P1 and the byte-identity of query schemas workspace cannot both hold (TDD Q-1, DEC-7)'
      required_before: []
      required_after: ['task-001']
      reviewer_focus:
        - 'Accept DEC-7 and amend the criterion of the wave manifest (drop the clause that query schemas workspace prints the block, or authorise one stdout rule), a human act outside the plan'
        - 'Check that the manifest schema golden gained the type key and nothing else'
```

This run operates under the autonomy override of the wave if the launch carries one: no task is `human_required`, so none is executed without a stop because of it, and gate-001 is a hand-off, not a stop of the tasks.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'medium'
      rationale: 'A field on the base class of every element changes equality and reaches Fold and the plateau tests; the workspace schema must stay byte for byte'
    - id: task-002
      risk: 'medium'
      rationale: 'A new check on the load path of every command; a wrong no-block branch would change a shipped output'
    - id: task-003
      risk: 'medium'
      rationale: 'The save path must keep the new keys without rewriting untouched elements; the mirror must say the same sentences'
    - id: task-004
      risk: 'low'
      rationale: 'Additive test files and a fixture outside the two walked lists'
    - id: task-005
      risk: 'low'
      rationale: 'Notes only'
  by_area:
    - area: 'api'
      risk: 'medium'
      rationale: 'Two additive keys in the workspace and manifest contracts; older tools refuse them, no shipped file writes them'
    - area: 'ui'
      risk: 'medium'
      rationale: 'The editor reader and saver change; no form field is added'
    - area: 'docs'
      risk: 'low'
      rationale: 'Folder notes only; the manual and the guide belong to a later run'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 80
      rationale: 'The pattern is Settings.Facets and the highlight mixin; the golden files and the tests name the checks'
    - id: task-002
      score: 75
      rationale: 'The pattern is DanglingReferences and its cases file; the layered path and the plateau case need reading of LayerLoader'
    - id: task-003
      score: 75
      rationale: 'The mirror and the save case follow dangling-references.test.js; the settings reader of the page is read, not assumed'
    - id: task-004
      score: 80
      rationale: 'The precedent of a workspace file loaded under another name exists in ShippedFilesTest'
    - id: task-005
      score: 85
      rationale: 'Short notes written from the finished code'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'Add the NodeType value class and Settings.nodeTypes, the type field of AbstractElement, hide the block from the workspace schema, register the classes for the native image'
      context:
        prd_excerpts:
          - 'R-1: settings.node-types accepted; R-4: the type field is type, beside header.kind; R-5: the workspace schema stays as released'
        tdd_excerpts:
          - 'DEC-1, DEC-2, DEC-7, IMP-1, IMP-2, IMP-4, IMP-8, CTR-1, CTR-2'
      likely_files:
        - 'src/main/java/io/morin/archicode/resource/workspace/Settings.java'
        - 'src/main/java/io/morin/archicode/resource/element/AbstractElement.java'
        - 'src/main/java/io/morin/archicode/cli/GetSchemasQuery.java'
        - 'src/main/resources/META-INF/native-image/**'
        - 'src/test/resources/schemas/manifest.schema.json'
        - 'src/test/java/io/morin/archicode/resource/workspace/NodeTypeReadTest.java'
      acceptance_criteria:
        - 'A settings block and an element with type read; an absent label does not fail Jackson'
        - 'The workspace schema golden is unchanged and the manifest schema golden gains type only'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=GetSchemasQueryTest,NativeReflectionConfigTest,NodeTypeReadTest,FoldTest,RemovedElementCopyTest,PlateauComparisonTest,MapperFormatTest'
        - 'git diff --stat -- src/test/resources/schemas/workspace.schema.json prints nothing'
        - 'git diff -- src/test/resources/schemas/manifest.schema.json adds the type property and changes no other line'
        - 'npm run format:check'
      escalation_triggers:
        - 'The workspace schema cannot stay unchanged'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Write NodeTypes, wire it in LayerLoader.load (layered) and WorkspaceFactory.create (plain, not run twice on a layered load), and write the cases file and the Java test that pin the three sentences'
      context:
        prd_excerpts:
          - 'R-2: the same sentences in both tools from one JSON cases file with a case for each of the three sentences; R-7: a plateau cannot patch settings'
        tdd_excerpts:
          - 'DEC-3 to DEC-6, IMP-3, IMP-7, CTR-3, IF-1, IF-3, FLOW-1 and the three sentences of "The sentences"'
      likely_files:
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
        - 'src/test/java/io/morin/archicode/cli/NodeTypeCasesTest.java'
      acceptance_criteria:
        - 'NodeTypeCasesTest passes on a case for each sentence, a no-declaration case and a plateau case'
        - 'A workspace with no block prints and writes what it did before'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypeCasesTest,DanglingReferenceCasesTest,LayerLoaderTest,WorkspaceWithoutPlateausTest'
        - 'a case with no types declared produces no warning line in NodeTypeCasesTest'
        - 'a layered case shows each warning once'
        - 'npm run format:check'
      escalation_triggers:
        - 'A check needs a change of Nesting or of a class beyond the optional key'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Make the editor read, keep, save and check node types and say the sentences of the cases file'
      context:
        prd_excerpts:
          - 'R-1 and R-2: the editor opens a folder that declares types and tells the same sentences'
        tdd_excerpts:
          - 'ASM-3, ASM-5, CON-4, IMP-5, IMP-6, IF-2'
      likely_files:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/layer-loader.js'
        - 'src/main/editor/model/settings.js'
        - 'src/main/editor/core/read-schema.js'
        - 'src/main/editor/persistence/save.js'
        - 'src/main/editor/layers.json'
        - 'src/main/editor/java-names.json'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
      acceptance_criteria:
        - 'node-types.test.js passes on every case of node-type-cases.json'
        - 'EditorReadSchemaTest and ArchitectureDriftTest pass'
        - 'A save keeps node-types and a manifest type'
      verification:
        - 'npm run editor:build'
        - 'node --test src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/dangling-references.test.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=EditorReadSchemaTest,ArchitectureDriftTest,NodeTypeCasesTest'
        - 'npm run editor:check'
        - 'npm run format:check'
      escalation_triggers:
        - 'A sentence cannot be told the same without a change of the cases file'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-004
      agent_role: 'Test Generation Agent'
      objective: 'Add the fixture that declares types and prove that the command line and the editor load it, and that a refused form is one error line'
      context:
        prd_excerpts:
          - 'R-1: views generate, query graph and query views exit 0 on a fixture W-1 adds'
        tdd_excerpts:
          - 'DEC-9, IMP-7, RISK-5'
      likely_files:
        - 'src/test/resources/node-types/**'
        - 'src/test/java/io/morin/archicode/cli/NodeTypesFixtureTest.java'
        - 'src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
      acceptance_criteria:
        - 'The three commands exit 0 on the fixture and the editor shows no problem'
        - 'The refused form is one error line with no stack trace'
      verification:
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=NodeTypesFixtureTest'
        - 'node --test src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'git status --short -- scripts/ prints nothing'
        - 'npm run format:check'
      escalation_triggers:
        - 'The fixture would be listed by the byte-identity walk'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-005
      agent_role: 'Documentation Agent'
      objective: 'State the settings block, the type key and the three sentences in the folder notes as true now'
      context:
        prd_excerpts:
          - 'R-2: the two tools say the same sentences'
        tdd_excerpts:
          - 'IMP-9, CON-1'
      likely_files:
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      acceptance_criteria:
        - 'The notes carry no wave, run, issue, decision id or date'
      verification:
        - 'grep -nEi "wave|run 0|wav-|DEC-|issue" on the added lines of the three notes prints nothing'
        - 'grep -c "node-types" src/main/java/io/morin/archicode/CLAUDE.md prints at least 1'
        - 'npm run format:check'
      escalation_triggers:
        - 'A note would state something the code does not do'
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
        - 'unit tests on the schema goldens, the native reflection list, Fold, the removed-element copy and the plateau comparison'
        - 'diff of the two schema goldens'
      success_criteria:
        - 'workspace.schema.json unchanged; manifest.schema.json gains type only'
    - task_id: task-002
      methods:
        - 'unit tests on the cases file and on the dangling-reference cases'
      success_criteria:
        - 'The three sentences, the no-declaration case and the plateau case pass'
    - task_id: task-003
      methods:
        - 'node tests on the cases file'
        - 'EditorReadSchemaTest and ArchitectureDriftTest'
        - 'editor:check'
      success_criteria:
        - 'The editor tells the same sentences and saves the new keys'
    - task_id: task-004
      methods:
        - 'unit test of the three commands on the fixture'
        - 'node test of the editor load'
      success_criteria:
        - 'Exit 0 on the fixture and one error line on the refused form'
    - task_id: task-005
      methods:
        - 'grep of the notes'
      success_criteria:
        - 'The notes state the rules with no history'
    - task_id: run
      methods:
        - 'the commands that run once at Stage 11, from the repository root with JAVA_HOME as above: ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false; npm run test:unit; npm run test:coverage; npm run format:check; npm run lint; npm run editor:check'
        - 'scripts/byte-identity.sh, then git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt printing nothing'
        - 'grep -rnE "instanceof (Node|Environment|Technology)\b" src/main/java | wc -l prints at most 13'
        - 'git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json shows no number lower than before'
      success_criteria:
        - 'Every command exits 0 and the printed counts hold; the native image is proved by the Native job of CI only'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'The workspace schema golden or any output of a shipped workspace changes'
      action: 'Stop the task, restore the output, and report it; no exception is added to the three exceptions files'
    - condition: 'A task needs a change of the Rust kernel or of the discriminant kind of Jackson'
      action: 'Stop and report: both are out of scope of this run (W-2 to W-6)'
    - condition: 'A check cannot be told the same by the two tools without a change of a sentence'
      action: 'Change the cases file and both sides in the same task, never one side alone'
    - condition: 'The criterion 1 of P1 is read literally by a gate'
      action: 'Hand off gate-001; the plan keeps DEC-7'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run'
      action: 'Log it as a finding in the prg and continue with the tasks that do not depend on it'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'blocked'
  recommendation: 'proceed_with_review'
  autonomy_level: 'medium'
  total_tasks: 5
  autonomous_tasks: 2
  review_before_tasks: 0
  review_after_tasks: 3
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
  parallel_groups:
    - parallel-group-001
  required_human_gates:
    - gate-001
  highest_risk_tasks:
    - task-001
    - task-002
    - task-003
  lowest_confidence_tasks:
    - task-002
    - task-003
  next_action: 'Run task-001'
  criteria:
    - 'The command line and the editor read, keep and save settings.node-types and the type of an element'
    - 'The three sentences are told the same by both tools from node-type-cases.json'
    - 'query schemas workspace and the outputs of every shipped workspace are unchanged'
    - 'The fixture loads in both tools and a refused form is one error line'
    - 'The Verification Plan commands pass at Stage 11 with the three exceptions files unchanged'
  untouchable:
    - 'src/test/resources/schemas/workspace.schema.json'
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
```
