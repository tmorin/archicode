---
type: pln
run: 0249
status: done
wave: 037
date: 2026-12-22
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/tdd-0249-node-type-rules-pilot.md
---

# Execution plan: node-type rules pilot

## Execution Graph

One chain: the tasks edit the kernel, then the hosts that read it, and build into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Record the figures before the pilot: bench and production line counts'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Add the entry node_types to the kernel, with Rust tests'
      depends_on: [task-001]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/node_types.rs'
        - 'src/main/rust/viewpoint-kernel/src/node_types_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/abi_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-003
      status: 'done'
      title: 'Call node_types from Java and remove the Java rules'
      depends_on: [task-002]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java'
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/main/java/io/morin/archicode/cli/GetViewsQuery.java'
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointService.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-004
      status: 'done'
      title: 'Call node_types from the editor and remove the JavaScript rules'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/layer-loader.js'
        - 'src/main/editor/application/move.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/main/editor/presentation/diagram-states.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-type-looks.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-types-example.test.js'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 60
    - id: task-005
      status: 'done'
      title: 'Update the notes and the model of ArchiCode'
      depends_on: [task-004]
      produces:
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
        - 'src/main/rust/viewpoint-kernel/README.md'
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/test/javascript/architecture/impact-questions.json'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-006
      status: 'done'
      title: 'Measure the pilot, decide on the other families and prove the gate'
      depends_on: [task-005]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
```

## Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Record the figures before the pilot: bench and production line counts'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-4'
          - 'DEC-7'
          - 'ASM-6'
          - 'RISK-2'
      outputs:
        - 'the run document has a section ''Before the pilot'' with the output of scripts/bench.sh (every case, base and new), the production line counts of NodeTypes.java and node-types.js (271 and 183 at the start) and of the callers named in the Scope of the TDD, and the load time of the kernel in the editor read from the same bench'
      verification:
        - 'the run document holds the section ''Before the pilot'' with the bench table and the line counts'
      verification_command: 'grep -q ''^## Before the pilot'' docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md && grep -q ''views generate'' docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md && grep -q ''apply_patches'' docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the bench base column is missing or the bench exits non-zero'
        - 'a new time is not lower than the base time before any edit (a gate figure already out of reach: stop and report)'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Add the entry node_types to the kernel, with Rust tests'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'ASM-1'
          - 'ASM-2'
          - 'ASM-3'
          - 'CON-1'
          - 'CON-2'
          - 'CON-4'
          - 'TS-1'
          - 'CON-7'
          - 'RISK-1'
          - 'RISK-4'
      outputs:
        - 'node_types.rs (declaration, errors, warnings, held, looks, sorted by UTF-16 unit), node_types_json exported from lib.rs with one export! line, node_types_tests.rs covering every case of TS-1, one new row for the entry in the table of abi_tests.rs, the header comment of lib.rs naming the entry; every assertion of the existing Rust tests unchanged'
      verification:
        - 'cargo test, cargo clippy and cargo fmt pass in the kernel, no existing assertion changes (the new row of abi_tests.rs is not one) and the line coverage floor of 90 percent holds'
      verification_command: '(cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings && cargo fmt --check)'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'an assertion of an existing Rust test changes (the new row of abi_tests.rs is not one)'
        - 'a sentence cannot be produced in the order the hosts produce it without a field the input does not carry'
        - 'clippy asks for an allow'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Call node_types from Java and remove the Java rules'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-3'
          - 'TG-5'
          - 'DEC-2'
          - 'ASM-5'
          - 'CON-3'
          - 'CON-6'
          - 'TS-2'
          - 'RISK-2'
      outputs:
        - 'ViewpointKernel.nodeTypes; NodeTypes keeps BUILT_IN, SHAPES, Look, Problems, effectiveType and kindName and asks the kernel for the declaration problems, the problems of the graph and the looks (one call for the types of a workspace, a cache per settings object); table, the sentence builders and their helpers are gone; every caller adapted, no sentence changed'
      verification:
        - 'NodeTypeCasesTest, NodeTypeLookCasesTest, NodeTypesFixtureTest, NodeTypesExampleTest, the typed-node tests, the kernel tests of the package of ViewpointKernel and PMD pass with their assertions unchanged'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=''NodeType*Test,NodeTypes*Test,*TypedNodesTest,ViewpointKernelTest,KernelContractViolationsTest,KernelViewpointFactoryTest,ItemKindTest,TableViewpointServiceTest,NodeKindsTest'' -Dsurefire.failIfNoSpecifiedTests=false'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'a Java test needs an assertion edited'
        - 'a kernel call per element appears on the path of views generate'
        - 'a sentence or its order differs from the cases files'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Call node_types from the editor and remove the JavaScript rules'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-3'
          - 'DEC-3'
          - 'DEC-4'
          - 'DEC-5'
          - 'ASM-4'
          - 'CON-5'
          - 'CON-6'
          - 'TS-3'
          - 'RISK-3'
          - 'RISK-6'
          - 'RISK-7'
      outputs:
        - 'kernel.nodeTypes on the bridge; layer-loader.js (and layerProblemsOf, through the answer of the step) reads declaration, errors and warnings from it; the code that installs a workspace starts loadViewpointKernel (DEC-4); move.js and commit-pipeline.js read the held sentence from it; the look is read from a memoised looks call with a redraw when the kernel is loaded, or stays in JavaScript (DEC-5, the decision recorded); node-types.js holds only the UI queries; names.json and the two readers of the cases files updated to load the kernel; the new node test of the interval before the kernel is loaded'
      verification:
        - 'the four node tests that read the cases files, the typed-node tests and the two others that create or read a typed row pass after editor:build, editor:check passes and the cases files have no removed line'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock npm run editor:build && flock /tmp/archicode-gate.lock npm run editor:check && node --test src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/node-types-fixture.test.js src/test/javascript/viewpoint-kernel/node-types-example.test.js src/test/javascript/viewpoint-kernel/technology-typed-nodes.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js src/test/javascript/viewpoint-kernel/editor-reads-like-cli.test.js && test $(git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json | grep -c ''^-[^-]'') -eq 0'
      risk: medium
      confidence: 60
      human_review: none
      escalation_triggers:
        - 'a drawn page needs a fallback look before the kernel is loaded (take the move-some outcome of DEC-5)'
        - 'a node test needs an assertion edited'
        - 'a sentence of a case changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Update the notes and the model of ArchiCode'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'DEC-8'
          - 'TS-2'
      outputs:
        - 'each note says, as the present state with no history, that the node-type rules live in the kernel entry node_types, what it takes and gives, and who calls it (or, if the pilot is reverted, that they are twinned and where the cases are); the model gains the element node_types in archicode.kernel.engine with its callers'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change and none still names a removed function (shapeProblems, labelProblems, nodeTypeProblemsOf, nodeTypeLabelProblems, nodeTypeShapeProblems)'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'an impact question changes its answer'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'Measure the pilot, decide on the other families and prove the gate'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-3'
          - 'TG-4'
          - 'TG-5'
          - 'DEC-6'
          - 'DEC-7'
          - 'TS-4'
          - 'TS-5'
          - 'RISK-2'
          - 'RISK-5'
      outputs:
        - 'the run document has a section ''Decision on the other rule families'' that applies the rule of DEC-6 and states move, move some or keep twinned, with the production lines removed and added per file, the bench table after the pilot against the table before it, the typed-workspace timing of DEC-7, the removed lines of the two cases files (0), the byte-identity result and the diff of the two exception files (none); when the decision is keep twinned, the production files of tasks 002 to 004 are reverted and the run document says so'
      verification:
        - 'the run document records the decision and its figures, the bench prints a new time lower than the base for views generate at 441 elements and for apply_patches, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && grep -q ''^## Decision on the other rule families'' docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md && test $(git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json | grep -c ''^-[^-]'') -eq 0 && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'a bench new time is not lower than the base time'
        - 'the figures give keep twinned and the revert breaks a test'
      delegation_tier: standard
      results: 'tier standard; decision keep twinned recorded with its figures; the revert was refused to the agent by the permission mode, approved by the operator on 2026-12-22 and applied by the launching session; byte-identity exit 0 after it, exception files without diff, cases files without removed line'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'QA Agent'
      objective: 'Record the figures before the pilot: bench and production line counts'
      context:
        tdd_excerpts:
          - 'TG-4, DEC-7, ASM-6, RISK-2'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md'
      acceptance_criteria:
        - 'the run document holds the section ''Before the pilot'' with the bench table and the line counts'
      verification:
        - 'the run document holds the section ''Before the pilot'' with the bench table and the line counts'
      escalation_triggers:
        - 'the bench base column is missing or the bench exits non-zero'
        - 'a new time is not lower than the base time before any edit (a gate figure already out of reach: stop and report)'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Add the entry node_types to the kernel, with Rust tests'
      context:
        tdd_excerpts:
          - 'TG-1, DEC-1, ASM-1, ASM-2, ASM-3, CON-1, CON-2, CON-4, CON-7, TS-1, RISK-1, RISK-4'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/node_types.rs'
        - 'src/main/rust/viewpoint-kernel/src/node_types_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/abi_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
      acceptance_criteria:
        - 'cargo test, cargo clippy and cargo fmt pass in the kernel, no existing assertion changes (the new row of abi_tests.rs is not one) and the line coverage floor of 90 percent holds'
      verification:
        - 'cargo test, cargo clippy and cargo fmt pass in the kernel, no existing assertion changes (the new row of abi_tests.rs is not one) and the line coverage floor of 90 percent holds'
      escalation_triggers:
        - 'an assertion of an existing Rust test changes (the new row of abi_tests.rs is not one)'
        - 'a sentence cannot be produced in the order the hosts produce it without a field the input does not carry'
        - 'clippy asks for an allow'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Call node_types from Java and remove the Java rules'
      context:
        tdd_excerpts:
          - 'TG-2, TG-3, TG-5, DEC-2, ASM-5, CON-3, CON-6, TS-2, RISK-2'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java'
        - 'src/main/java/io/morin/archicode/workspace/NodeTypes.java'
        - 'src/main/java/io/morin/archicode/workspace/LayerLoader.java'
        - 'src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/main/java/io/morin/archicode/cli/GetViewsQuery.java'
        - 'src/main/java/io/morin/archicode/viewpoint/Item.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointService.java'
      acceptance_criteria:
        - 'NodeTypeCasesTest, NodeTypeLookCasesTest, NodeTypesFixtureTest, NodeTypesExampleTest, the typed-node tests, the kernel tests of the package of ViewpointKernel and PMD pass with their assertions unchanged'
      verification:
        - 'NodeTypeCasesTest, NodeTypeLookCasesTest, NodeTypesFixtureTest, NodeTypesExampleTest, the typed-node tests, the kernel tests of the package of ViewpointKernel and PMD pass with their assertions unchanged'
      escalation_triggers:
        - 'a Java test needs an assertion edited'
        - 'a kernel call per element appears on the path of views generate'
        - 'a sentence or its order differs from the cases files'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Call node_types from the editor and remove the JavaScript rules'
      context:
        tdd_excerpts:
          - 'TG-2, TG-3, DEC-3, DEC-4, DEC-5, ASM-4, CON-5, CON-6, TS-3, RISK-3, RISK-6, RISK-7'
      likely_files:
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/model/layer-loader.js'
        - 'src/main/editor/application/move.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/main/editor/presentation/diagram-states.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-type-looks.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-types-fixture.test.js'
        - 'src/test/javascript/viewpoint-kernel/node-types-example.test.js'
      acceptance_criteria:
        - 'the four node tests that read the cases files, the typed-node tests and the two others that create or read a typed row pass after editor:build, editor:check passes and the cases files have no removed line'
      verification:
        - 'the four node tests that read the cases files, the typed-node tests and the two others that create or read a typed row pass after editor:build, editor:check passes and the cases files have no removed line'
      escalation_triggers:
        - 'a drawn page needs a fallback look before the kernel is loaded (take the move-some outcome of DEC-5)'
        - 'a node test needs an assertion edited'
        - 'a sentence of a case changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'Backend Implementation Agent'
      objective: 'Update the notes and the model of ArchiCode'
      context:
        tdd_excerpts:
          - 'TG-2, DEC-8, TS-2'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
        - 'src/main/rust/viewpoint-kernel/README.md'
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/test/javascript/architecture/impact-questions.json'
      acceptance_criteria:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change and none still names a removed function (shapeProblems, labelProblems, nodeTypeProblemsOf, nodeTypeLabelProblems, nodeTypeShapeProblems)'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change and none still names a removed function (shapeProblems, labelProblems, nodeTypeProblemsOf, nodeTypeLabelProblems, nodeTypeShapeProblems)'
      escalation_triggers:
        - 'an impact question changes its answer'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-006
      agent_role: 'QA Agent'
      objective: 'Measure the pilot, decide on the other families and prove the gate'
      context:
        tdd_excerpts:
          - 'TG-3, TG-4, TG-5, DEC-6, DEC-7, TS-4, TS-5, RISK-2, RISK-5'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0249-node-type-rules-pilot/run-0249-node-type-rules-pilot.md'
      acceptance_criteria:
        - 'the run document records the decision and its figures, the bench prints a new time lower than the base for views generate at 441 elements and for apply_patches, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification:
        - 'the run document records the decision and its figures, the bench prints a new time lower than the base for views generate at 441 elements and for apply_patches, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'a bench new time is not lower than the base time'
        - 'the figures give keep twinned and the revert breaks a test'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify one after the other, each Maven or npm command through `flock /tmp/archicode-gate.lock`. Criterion 2 is this run's: task-004 and task-006 read the removed lines of the two cases files and task-006 writes the decision with its figures. Criteria 1, 4 and 5 are copied as written and are not weakened: task-001 and task-006 run the bench, task-006 runs byte-identity, the suite above runs the commands of criterion 5. Criterion 3 belongs to W-11.

## Final Execution Manifest

```yaml
execution_manifest:
  status: done
  recommendation: proceed
  autonomy_level: high
  total_tasks: 6
  autonomous_tasks: 6
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  blocking_gaps: []
  critical_path_tasks: [task-001, task-002, task-003, task-004, task-005, task-006]
  next_action: 'implement task-001'
  criteria:
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time, both for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`'
    - 'the run document of W-10 records a decision on the other rule families (move them, move some, or keep them twinned), with the lines removed and added and the bench time of the pilot; `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json | grep -c "^-[^-]"` prints 0'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
