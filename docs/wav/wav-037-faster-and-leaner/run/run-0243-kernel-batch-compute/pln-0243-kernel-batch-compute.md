---
type: pln
run: 0243
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/tdd-0243-kernel-batch-compute.md
---

# Execution plan: kernel batch compute

## Execution Graph

One chain, no parallel task: every verification builds into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Before figures and call counts'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 85
    - id: task-002
      status: 'done'
      title: 'The compute_many entry in the kernel'
      depends_on: [task-001]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/many_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/abi_tests.rs'
        - 'src/main/rust/viewpoint-kernel/README.md'
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: high
      confidence: 70
    - id: task-003
      status: 'done'
      title: 'views generate sends the model once per chunk'
      depends_on: [task-002]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/test/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactoryTest.java'
        - 'src/test/java/io/morin/archicode/viewpoint/kernel/ViewpointKernelTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: high
      confidence: 65
    - id: task-004
      status: 'done'
      title: 'The editor marks its element tabs with one call'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/test/javascript/viewpoint-kernel/element-tabs-many.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-005
      status: 'done'
      title: 'The model of ArchiCode and the folder documents'
      depends_on: [task-004]
      produces:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-006
      status: 'done'
      title: 'After figures and proof of identity'
      depends_on: [task-005]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: low
      confidence: 85
```

## Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Before figures and call counts'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'ASM-1'
          - 'TG-1'
          - 'RISK-3'
      outputs:
        - 'a section "Bench figures" of the run document with the table of scripts/bench.sh before any change, and the number of kernel calls of views generate on the synthetic 441 workspace'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and a line that gives the number of kernel calls of views generate at 441 elements'
      verification_command: 'test "$(grep -cE "^(views generate|kernel|editor kernel).* [|] [0-9.]+ [|] [0-9.]+$" docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md)" -ge 10 && grep -c "kernel calls" docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md'
      risk: low
      confidence: 85
      human_review: none
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The compute_many entry in the kernel'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-4'
          - 'TS-1'
          - 'CON-1'
          - 'CON-2'
          - 'RISK-1'
      outputs:
        - 'view_of shared by compute_json and compute_many_json'
        - 'the exported compute_many'
        - 'many_tests.rs: every answer of compute_many equals compute on the merged input, errors included'
        - 'README, the header of lib.rs and CLAUDE.md say the entry, a seventh one, additive, version 5'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold; compute_many equals compute on every request of every fixture of many_tests.rs'
      verification_command: 'cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings && cargo fmt --check && cargo llvm-cov --ignore-filename-regex ''_tests\.rs$'' --fail-under-lines 90'
      risk: high
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'an answer of compute_many differs from compute'
        - 'a shared cases file must change'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'views generate sends the model once per chunk'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-5'
          - 'DEC-6'
          - 'DEC-9'
          - 'TS-2'
          - 'TG-1'
          - 'RISK-2'
      outputs:
        - 'ViewpointKernel.computeMany and its call count by entry'
        - 'ViewpointFactory.prefetch and its KernelViewpointFactory implementation (inputOf shared with create) with the fallback to compute'
        - 'renderBuiltinViews in chunks of 32 in the original order, one factory per viewpoint service per chunk'
        - 'tests: prefetched viewpoints equal those of create alone, a failing view says the same sentence, and the kernel is called fewer times than there are views'
      verification:
        - 'the kernel is built, PMD and the Java unit tests pass, and grep finds compute_many under src/main/java'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check && flock /tmp/archicode-gate.lock ./mvnw test && grep -rl compute_many src/main/java'
      risk: high
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'a view is drawn differently with the prefetch'
        - 'the order of a warning or of a thrown error changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The editor marks its element tabs with one call'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-7'
          - 'DEC-8'
          - 'TS-3'
          - 'CON-4'
          - 'RISK-4'
      outputs:
        - 'kernel.computeMany in kernel-bridge.js, showing the warnings as compute does'
        - 'markElementTabs with one computeMany call (none when no tab is to be asked)'
        - 'a node test: the tabs marked are the same as before, one computeMany and no compute; the fakes of the kernel in the other tests have the method'
      verification:
        - 'the editor is rebuilt, the node suite passes and grep finds compute_many under src/main/editor'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock npm run test:unit && grep -rl compute_many src/main/editor'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'a tab is marked differently'
        - 'a node test of a facet that removes the element changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'The model of ArchiCode and the folder documents'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'RISK-5'
          - 'DEC-4'
      outputs:
        - 'an element compute_many next to quiet in the kernel engine, with the calls of the viewpoint adapter, of the editor model layer and of the editor presentation layer'
        - 'the folder documents name the entry as the state of the code, with no wave history, and count seven entry points where they count six'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=''ArchitectureDriftTest,ArchitectureImpactTest'''
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'an impact question of impact-questions.json must change'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'After figures and proof of identity'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-2'
          - 'TG-3'
          - 'CON-1'
          - 'RISK-3'
      outputs:
        - 'the table of after figures next to the before ones, and a line that says whether views generate at 441 elements is lower than the base'
      verification:
        - 'byte-identity.sh exits 0, the two exception files are unchanged since a1d196b, and compute_many is found under both folders'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)" && grep -rl compute_many src/main/java src/main/editor'
      risk: low
      confidence: 85
      human_review: none
      escalation_triggers:
        - 'byte-identity.sh reports an unexpected difference'
        - 'views generate at 441 elements is not lower than the base'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'Run the bench on the unchanged tree, record the ten rows in a section "Bench figures" of the run document, and count the kernel calls of views generate at 441 elements (a temporary counter, removed).'
      context:
        tdd_excerpts:
          - 'ASM-1, TG-1, RISK-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md'
      acceptance_criteria:
        - 'ten before rows and the call count are in the run document'
        - 'no source file differs from HEAD after the counter is removed'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and a line that gives the number of kernel calls of views generate at 441 elements'
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Implement DEC-1 to DEC-4: one model, N requests of focal and viewpoint, N answers equal to compute; document it as additive.'
      context:
        tdd_excerpts:
          - 'DEC-1, DEC-2, DEC-3, DEC-4, TS-1, CON-1, CON-2, RISK-1'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/many_tests.rs'
        - 'src/main/rust/viewpoint-kernel/src/abi_tests.rs'
        - 'src/main/rust/viewpoint-kernel/README.md'
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
      acceptance_criteria:
        - 'a request with another key than focal and viewpoint is invalid input'
        - 'CONTRACT_VERSION is still 5 and compute, quiet and states are unchanged'
        - 'no shared cases file is changed'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold; compute_many equals compute on every request of every fixture of many_tests.rs'
      escalation_triggers:
        - 'an answer of compute_many differs from compute'
        - 'a shared cases file must change'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: high
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Implement DEC-5 and DEC-6: prefetch the kernel answers of a chunk of built-in views with one compute_many per group, keep create as the one place that turns an answer into a Viewpoint or throws.'
      context:
        tdd_excerpts:
          - 'DEC-5, DEC-6, DEC-9, TS-2, TG-1, RISK-2'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/ViewpointKernel.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/test/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactoryTest.java'
        - 'src/test/java/io/morin/archicode/viewpoint/kernel/ViewpointKernelTest.java'
      acceptance_criteria:
        - 'a view the prefetch did not see, and every view after a top-level error of compute_many, goes through compute'
        - 'the views of stories generate and the views named with -i are unchanged'
        - 'an error is thrown by create at the same point and with the same sentence as before'
        - 'the views named with -i and the maps keep their loop'
      verification:
        - 'the kernel is built, PMD and the Java unit tests pass, and grep finds compute_many under src/main/java'
      escalation_triggers:
        - 'a view is drawn differently with the prefetch'
        - 'the order of a warning or of a thrown error changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: high
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'Implement DEC-7: one input for the tabs, requests for the tabs to ask, one call; keep facetRemovesElement for an error through a facet; the tree marking keeps quiet.'
      context:
        tdd_excerpts:
          - 'DEC-7, DEC-8, TS-3, CON-4, RISK-4'
      likely_files:
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/test/javascript/viewpoint-kernel/element-tabs-many.test.js'
      acceptance_criteria:
        - 'the tabs disabled are the same as before on every fixture of the existing tests'
        - 'the sentence of the title of a disabled tab is unchanged'
      verification:
        - 'the editor is rebuilt, the node suite passes and grep finds compute_many under src/main/editor'
      escalation_triggers:
        - 'a tab is marked differently'
        - 'a node test of a facet that removes the element changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'Documentation Agent'
      objective: 'Model the entry and describe it where the other entry points are described.'
      context:
        tdd_excerpts:
          - 'RISK-5, DEC-4'
      likely_files:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/main/java/io/morin/archicode/workspace/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/CLAUDE.md'
      acceptance_criteria:
        - 'no wave, run or issue id is written in a CLAUDE.md'
        - 'the model keeps its order and its tags.path files exist'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass'
      escalation_triggers:
        - 'an impact question of impact-questions.json must change'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-006
      agent_role: 'QA Agent'
      objective: 'Run scripts/bench.sh and scripts/byte-identity.sh, record the after figures beside the before ones, and state whether views generate at 441 elements is lower than the base.'
      context:
        tdd_excerpts:
          - 'TG-1, TG-2, TG-3, CON-1, RISK-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute/run-0243-kernel-batch-compute.md'
      acceptance_criteria:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged'
        - 'the after table is in the run document'
      verification:
        - 'byte-identity.sh exits 0, the two exception files are unchanged since a1d196b, and compute_many is found under both folders'
      escalation_triggers:
        - 'byte-identity.sh reports an unexpected difference'
        - 'views generate at 441 elements is not lower than the base'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The criteria of the manifest also name `scripts/bench.sh --base-tag archicode-0.28.0` and `scripts/byte-identity.sh`; Stage 11 and the phase gate run them.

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
  critical_path_tasks: [task-001, task-002, task-003, task-004, task-005, task-006]
  next_action: 'implement task-001'
  criteria:
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time for `views generate` at 441 elements (`apply_patches` is the change of W-5, judged at its run and at the gate); the run document records the bench figures before and after its change'
    - 'the kernel exports a batch entry `compute_many`, which the command line uses to generate views and the editor uses to mark its element tabs: `grep -rl compute_many src/main/java src/main/editor` lists at least one file under each folder; the existing `compute` still exists and its contract version is unchanged or raised additively, as the kernel README says'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  untouchable:
    - 'scripts/byte-identity.sh'
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
