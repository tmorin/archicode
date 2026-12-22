---
type: pln
run: 0240
status: done
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0240-bench-harness/tdd-0240-bench-harness.md
---

# Execution plan: bench harness

## Execution Graph

One chain, no parallel task: the verifications build into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Decode the kernel with a plain loop'
      depends_on: []
      produces:
        - 'src/main/editor/model/kernel-bridge.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 95
    - id: task-002
      status: 'done'
      title: 'Generator of the synthetic workspaces, with its test'
      depends_on: [task-001]
      produces:
        - 'scripts/bench-workspace.mjs'
        - 'src/test/javascript/bench-workspace.test.js'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 90
    - id: task-003
      status: 'done'
      title: 'The bench command, the harness option and its documentation'
      depends_on: [task-002]
      produces:
        - 'scripts/bench.sh'
        - 'scripts/bench.mjs'
        - 'src/test/javascript/viewpoint-kernel/harness.js'
        - 'src/test/CLAUDE.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 80
```

## Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Decode the kernel with a plain loop'
      source_requirements:
        prd:
          - 'wave P1 gate 2 (no PRD)'
        tdd:
          - 'TG-2'
          - 'DEC-6'
      outputs:
        - 'kernel-bridge.js decodes with an index loop'
      verification:
        - 'the editor builds, load-kernel.test.js passes, the old expression is gone'
      verification_command: 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/load-kernel.test.js && test "$(grep -c "Uint8Array.from(atob" src/main/editor/model/kernel-bridge.js)" = 0'
      risk: low
      confidence: 95
      human_review: none
      escalation_triggers:
        - 'load-kernel.test.js fails'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Generator of the synthetic workspaces, with its test'
      source_requirements:
        prd:
          - 'wave P1 gate 1 (no PRD)'
        tdd:
          - 'DEC-3'
      outputs:
        - 'scripts/bench-workspace.mjs'
        - 'src/test/javascript/bench-workspace.test.js'
      verification:
        - 'for 111, 221 and 441 the editor loads the generated folder with no error and exactly that many elements; the same N gives the same bytes'
      verification_command: 'npm run editor:build && node --test src/test/javascript/bench-workspace.test.js && npx eslint --max-warnings 0 scripts/bench-workspace.mjs src/test/javascript/bench-workspace.test.js && npx prettier --check scripts/bench-workspace.mjs src/test/javascript/bench-workspace.test.js'
      risk: low
      confidence: 90
      human_review: none
      escalation_triggers:
        - 'the editor refuses the generated workspace'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The bench command, the harness option and its documentation'
      source_requirements:
        prd:
          - 'wave P1 gate 1 and 2 (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-4'
          - 'DEC-5'
      outputs:
        - 'scripts/bench.sh'
        - 'scripts/bench.mjs'
        - 'options.kernelScriptPath in harness.js'
        - 'the command in src/test/CLAUDE.md'
      verification:
        - 'one run with a single sample exits 0 and prints the ten rows of the TDD; the new decode reads under 15 ms'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && out=$(scripts/bench.sh --base-tag archicode-0.28.0 --runs 1) && printf "%s\n" "$out" && printf "%s\n" "$out" | awk -F"|" ''$2 + 0 > 0 && $3 + 0 > 0 { n++ } /^editor kernel decode/ { d = $3 + 0 } END { exit !(n == 10 && d > 0 && d < 15) }'' && npx eslint --max-warnings 0 scripts/bench.mjs src/test/javascript/viewpoint-kernel/harness.js && npx prettier --check scripts/bench.mjs src/test/javascript/viewpoint-kernel/harness.js'
      risk: medium
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the tag does not build offline'
        - 'a kernel of the base answers a recorded input with an error'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Frontend Implementation Agent'
      objective: 'Replace the decode of the kernel string by a plain loop (TDD DEC-6).'
      context:
        tdd_excerpts:
          - 'DEC-6; keep the delete of globalThis.ArchiCodeKernelWasm and the read of the string before it'
      likely_files:
        - 'src/main/editor/model/kernel-bridge.js'
      acceptance_criteria:
        - 'grep -c "Uint8Array.from(atob" src/main/editor/model/kernel-bridge.js prints 0'
      verification:
        - 'the editor builds, load-kernel.test.js passes, the old expression is gone'
      escalation_triggers:
        - 'load-kernel.test.js fails'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Write the deterministic generator of TDD DEC-3 (an exported function that writes a workspace of N elements into a folder) and its node test.'
      context:
        tdd_excerpts:
          - 'DEC-3, CON-2, CON-3'
      likely_files:
        - 'scripts/bench-workspace.mjs'
        - 'src/test/javascript/bench-workspace.test.js'
      acceptance_criteria:
        - 'exactly N elements for N = 111, 221, 441, loaded by the editor with no error'
      verification:
        - 'for 111, 221 and 441 the editor loads the generated folder with no error and exactly that many elements; the same N gives the same bytes'
      escalation_triggers:
        - 'the editor refuses the generated workspace'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Write scripts/bench.sh and scripts/bench.mjs as TDD DEC-1, DEC-2, DEC-4, DEC-5 and Interfaces and Behavior say, add options.kernelScriptPath to createApp, and document the command in src/test/CLAUDE.md.'
      context:
        tdd_excerpts:
          - 'Current State, Proposed Design, Interfaces and Behavior, Flows, RISK-1 to RISK-3'
      likely_files:
        - 'scripts/bench.sh'
        - 'scripts/bench.mjs'
        - 'src/test/javascript/viewpoint-kernel/harness.js'
        - 'src/test/CLAUDE.md'
      acceptance_criteria:
        - 'exit 0 and the ten rows of the TDD, each with a base and a new time'
        - 'the new time of editor kernel decode is under 15 ms'
        - 'scripts/byte-identity.sh and its lists are not edited'
      verification:
        - 'one run with a single sample exits 0 and prints the ten rows of the TDD; the new decode reads under 15 ms'
      escalation_triggers:
        - 'the tag does not build offline'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run format:check && npm run lint
```

The criteria of the manifest also name `scripts/bench.sh --base-tag archicode-0.28.0` and `scripts/byte-identity.sh`; Stage 11 and the phase gate run them.

## Final Execution Manifest

```yaml
execution_manifest:
  status: done
  recommendation: proceed
  autonomy_level: high
  total_tasks: 3
  autonomous_tasks: 3
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
  next_action: 'implement task-001'
  criteria:
    - '`scripts/bench.sh --base-tag archicode-0.28.0` exits 0 and prints, for each case, the base time and the new time: `views generate` on the synthetic workspaces of 111, 221 and 441 elements and on `docs/architecture`; the kernel entries `compute` (Brightcart map), `quiet`, `compare` and `apply_patches` (on `src/test/resources/replaces-large-pair`); and the editor kernel load (decode and instantiate)'
    - '`grep -c "Uint8Array.from(atob" src/main/editor/model/kernel-bridge.js` prints 0 (1 at a1d196b), and the bench line of the editor kernel decode reads under 15 ms (8 ms measured with a plain loop during the review)'
    - '`scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run format:check` and `npm run lint` exit 0'
  untouchable:
    - 'scripts/byte-identity.sh'
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run format:check && npm run lint'
    cwd: '.'
```
