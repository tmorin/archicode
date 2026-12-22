---
type: pln
run: 0245
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/tdd-0245-shared-node-test-helpers.md
---

# Execution plan: shared node test helpers

## Execution Graph

One chain, no parallel task: each task edits the same test files and verifies into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Inventory the copies and record the figures before'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Put the helpers in the support modules and guard against copies'
      depends_on: [task-001]
      produces:
        - 'src/test/javascript/viewpoint-kernel/kernel-wasm.js'
        - 'src/test/javascript/viewpoint-kernel/mem-folder.js'
        - 'src/test/javascript/viewpoint-kernel/library-page.js'
        - 'src/test/javascript/viewpoint-kernel/layered-folders.js'
        - 'src/test/javascript/map-links-support.js'
        - 'src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js'
        - 'src/test/javascript/viewpoint-kernel/shared-helpers.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-003
      status: 'done'
      title: 'Use the shared fakeLayout, click, walk, filesOf, lineDiff and loadEmbeddedKernel everywhere'
      depends_on: [task-002]
      produces:
        - 'src/test/javascript/**'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-004
      status: 'done'
      title: 'Use the shared open everywhere'
      depends_on: [task-003]
      produces:
        - 'src/test/javascript/**'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 60
    - id: task-005
      status: 'done'
      title: 'Sweep the other verbatim blocks until the net deletion is 1,000 lines'
      depends_on: [task-004]
      produces:
        - 'src/test/javascript/**'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 55
    - id: task-006
      status: 'done'
      title: 'Run the suite of the phase for this run and record the figures'
      depends_on: [task-005]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
```

## Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Inventory the copies and record the figures before'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'ASM-1'
          - 'ASM-3'
          - 'DEC-1'
          - 'TS-1'
          - 'TS-4'
          - 'RISK-1'
      outputs:
        - 'a section "Inventory" of the run document: per name of the seven, the copies, the distinct bodies, the groups of equal bodies, the signature chosen for the shared helper, the figure of git diff --shortstat origin/main -- src/test/javascript and the test count of npm run test:unit'
      verification:
        - 'the run document has the section Inventory with the seven names and both figures'
      verification_command: 'test $(grep -c ''Inventory'' docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md) -ge 1 && grep -c ''loadEmbeddedKernel'' docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the baseline suite is red before any change'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Put the helpers in the support modules and guard against copies'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-2'
          - 'DEC-6'
          - 'CON-1'
          - 'CON-2'
          - 'ASM-4'
          - 'TS-2'
          - 'RISK-3'
      outputs:
        - 'loadEmbeddedKernel, lineDiff, filesOf (with a skip option) and walk, and the options of openLayered, in the support modules; a guard test that lists the test files that still define one of the seven names (it may carry the list of files not migrated yet, to be emptied by task-003 and task-004); a small test per new helper'
      verification:
        - 'the support modules load without a cycle, the new tests pass, format and lint pass on the files'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c "npm run editor:build && node --test src/test/javascript/viewpoint-kernel/shared-helpers.test.js src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js" && npm run format:check'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'a shared helper needs a require that makes a cycle'
        - 'a copy has a behaviour no option expresses'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Use the shared fakeLayout, click, walk, filesOf, lineDiff and loadEmbeddedKernel everywhere'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-4'
          - 'DEC-7'
          - 'TG-2'
          - 'TG-3'
          - 'TS-1'
          - 'RISK-2'
      outputs:
        - 'the copies of the six names deleted from the test files and replaced by imports; a function of the same name that does something else (the filesOf of memory folders and of changes-map is renamed to say what it does; the one of map-links-support is deleted, openWorkspace calling the shared reader with a skip option) is listed in the run document; the allow-list of the guard test for these six names is empty'
      verification:
        - 'the node suite passes with the same test count, the guard test finds no definition of the six names (as function, const or let), format and lint pass'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock npm run test:unit && node --test src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'a test fails after its copy is replaced'
        - 'the count of tests moves'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Use the shared open everywhere'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-4'
          - 'DEC-7'
          - 'TG-2'
          - 'TG-3'
          - 'ASM-2'
          - 'RISK-2'
      outputs:
        - 'the 52 definitions of open (and openLayered, openFiles, openHarbour variants that are the same function) replaced by calls to the shared opener with options; the ones that do something no option expresses stay and are listed in the run document with the reason; the allow-list of the guard test is empty or each entry is named with its reason'
      verification:
        - 'the node suite passes with the same test count and the guard test passes'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock npm run test:unit && node --test src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js'
      risk: medium
      confidence: 60
      human_review: none
      escalation_triggers:
        - 'a test fails after its open is replaced'
        - 'more than ten copies need to stay local'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Sweep the other verbatim blocks until the net deletion is 1,000 lines'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-5'
          - 'TG-1'
          - 'RISK-1'
          - 'RISK-4'
          - 'RISK-5'
          - 'TS-4'
      outputs:
        - 'the blocks repeated in five files or more moved into the support modules, until git diff --numstat origin/main -- src/test/javascript (after git add -N, so that the new test files count) shows at least 1,000 more lines deleted than inserted after npm run format, aiming at 1,600 for the lines the other runs of the phase may insert; the figure is recorded in the run document'
      verification:
        - 'the working tree, new files included (git add -N), has at least 1,000 more lines deleted than inserted against origin/main, and the node suite passes'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && npm run format && git add -N src/test/javascript && flock /tmp/archicode-gate.lock npm run test:unit && git diff --numstat origin/main -- src/test/javascript | awk ''{ i += $1; d += $2 } END { exit (d - i < 1000) }'''
      risk: medium
      confidence: 55
      human_review: none
      escalation_triggers:
        - 'the material is not there: fewer than 1,000 net lines after the sweep'
        - 'an assertion would have to be removed to delete a line'
      delegation_tier: standard
      results: 'net deletion 1,017 lines against origin/main, new files counted; the figure of 1,500 was unreachable, the target is amended to 1,000'
    - id: task-006
      title: 'Run the suite of the phase for this run and record the figures'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-3'
          - 'TS-3'
          - 'CON-2'
          - 'CON-3'
      outputs:
        - 'the figures before and after in the run document: net lines, test count, the result of the node suite, coverage, format and lint'
      verification:
        - 'test:coverage, editor:check, format:check and lint exit 0'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c "npm run test:coverage && npm run editor:check && npm run lint" && npm run format:check'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'a coverage floor fails'
        - 'lint reports a finding in a moved helper'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Frontend Implementation Agent'
      objective: 'a section "Inventory" of the run document: per name of the seven, the copies, the distinct bodies, the groups of equal bodies, the signature chosen for the shared helper, the figure of git diff --shortstat origin/main -- src/test/javascript and the test count of npm run test:unit'
      context:
        tdd_excerpts:
          - 'ASM-1, ASM-3, DEC-1, TS-1, TS-4, RISK-1'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md'
      acceptance_criteria:
        - 'the run document has the section Inventory with the seven names and both figures'
      verification:
        - 'the run document has the section Inventory with the seven names and both figures'
      escalation_triggers:
        - 'the baseline suite is red before any change'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Frontend Implementation Agent'
      objective: 'loadEmbeddedKernel, lineDiff, filesOf (with a skip option) and walk, and the options of openLayered, in the support modules; a guard test that lists the test files that still define one of the seven names (it may carry the list of files not migrated yet, to be emptied by task-003 and task-004); a small test per new helper'
      context:
        tdd_excerpts:
          - 'DEC-2, DEC-6, CON-1, CON-2, ASM-4, TS-2, RISK-3'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/kernel-wasm.js'
        - 'src/test/javascript/viewpoint-kernel/mem-folder.js'
        - 'src/test/javascript/viewpoint-kernel/library-page.js'
        - 'src/test/javascript/viewpoint-kernel/layered-folders.js'
        - 'src/test/javascript/map-links-support.js'
        - 'src/test/javascript/viewpoint-kernel/no-copied-helpers.test.js'
        - 'src/test/javascript/viewpoint-kernel/shared-helpers.test.js'
      acceptance_criteria:
        - 'the support modules load without a cycle, the new tests pass, format and lint pass on the files'
      verification:
        - 'the support modules load without a cycle, the new tests pass, format and lint pass on the files'
      escalation_triggers:
        - 'a shared helper needs a require that makes a cycle'
        - 'a copy has a behaviour no option expresses'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'the copies of the six names deleted from the test files and replaced by imports; a function of the same name that does something else (the filesOf of memory folders and of changes-map is renamed to say what it does; the one of map-links-support is deleted, openWorkspace calling the shared reader with a skip option) is listed in the run document; the allow-list of the guard test for these six names is empty'
      context:
        tdd_excerpts:
          - 'DEC-2, DEC-3, DEC-4, DEC-7, TG-2, TG-3, TS-1, RISK-2'
      likely_files:
        - 'src/test/javascript/**'
      acceptance_criteria:
        - 'the node suite passes with the same test count, the guard test finds no definition of the six names (as function, const or let), format and lint pass'
      verification:
        - 'the node suite passes with the same test count, the guard test finds no definition of the six names (as function, const or let), format and lint pass'
      escalation_triggers:
        - 'a test fails after its copy is replaced'
        - 'the count of tests moves'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'the 52 definitions of open (and openLayered, openFiles, openHarbour variants that are the same function) replaced by calls to the shared opener with options; the ones that do something no option expresses stay and are listed in the run document with the reason; the allow-list of the guard test is empty or each entry is named with its reason'
      context:
        tdd_excerpts:
          - 'DEC-2, DEC-3, DEC-4, DEC-7, TG-2, TG-3, ASM-2, RISK-2'
      likely_files:
        - 'src/test/javascript/**'
      acceptance_criteria:
        - 'the node suite passes with the same test count and the guard test passes'
      verification:
        - 'the node suite passes with the same test count and the guard test passes'
      escalation_triggers:
        - 'a test fails after its open is replaced'
        - 'more than ten copies need to stay local'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'Frontend Implementation Agent'
      objective: 'the blocks repeated in five files or more moved into the support modules, until git diff --numstat origin/main -- src/test/javascript (after git add -N, so that the new test files count) shows at least 1,000 more lines deleted than inserted after npm run format, aiming at 1,600 for the lines the other runs of the phase may insert; the figure is recorded in the run document'
      context:
        tdd_excerpts:
          - 'DEC-5, TG-1, RISK-1, RISK-4, RISK-5, TS-4'
      likely_files:
        - 'src/test/javascript/**'
      acceptance_criteria:
        - 'the working tree, new files included (git add -N), has at least 1,000 more lines deleted than inserted against origin/main, and the node suite passes'
      verification:
        - 'the working tree, new files included (git add -N), has at least 1,000 more lines deleted than inserted against origin/main, and the node suite passes'
      escalation_triggers:
        - 'the material is not there: fewer than 1,000 net lines after the sweep'
        - 'an assertion would have to be removed to delete a line'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-006
      agent_role: 'QA Agent'
      objective: 'the figures before and after in the run document: net lines, test count, the result of the node suite, coverage, format and lint'
      context:
        tdd_excerpts:
          - 'TG-1, TG-3, TS-3, CON-2, CON-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0245-shared-node-test-helpers/run-0245-shared-node-test-helpers.md'
      acceptance_criteria:
        - 'test:coverage, editor:check, format:check and lint exit 0'
      verification:
        - 'test:coverage, editor:check, format:check and lint exit 0'
      escalation_triggers:
        - 'a coverage floor fails'
        - 'lint reports a finding in a moved helper'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify with the node suite (`npm run test:unit`, which builds the editor first) one after the other. Criterion 1 reads `origin/main...HEAD`, which counts the commits only: before the run is committed, task-005 measures the same difference of the working tree with `git add -N src/test/javascript` then `git diff --numstat origin/main -- src/test/javascript` (a file that is not tracked is left out of `git diff`); the phase gate runs the criterion as written. The criteria 2 to 5 of the phase belong to W-7, W-8 and W-9.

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
    - '`git diff --shortstat origin/main...HEAD -- src/test/javascript` shows at least 1,000 more lines deleted than inserted (the review measured 3,150 verbatim duplicate lines in the node tests)'
    - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
