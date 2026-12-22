---
type: pln
run: 0244
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/tdd-0244-large-layer-edits.md
---

# Execution plan: large layer edits

## Execution Graph

One chain, no parallel task: every verification builds into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Before figures and profile of apply_patches'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Remove the per-patch walks of the document in apply_patches'
      depends_on: [task-001]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/patch.rs'
        - 'src/main/rust/viewpoint-kernel/src/facet.rs'
        - 'src/main/rust/viewpoint-kernel/src/patch_tests.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: high
      confidence: 60
    - id: task-003
      status: 'done'
      title: 'Tighten the ratio of the performance budget'
      depends_on: [task-002]
      produces:
        - 'src/test/javascript/viewpoint-kernel/performance-budget.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-004
      status: 'done'
      title: 'Measure the layers of an edit and carry plateau states across edits only if over 100 ms remain'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/model/layer-loader.js'
        - 'src/test/javascript/viewpoint-kernel/performance-budget.test.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-005
      status: 'done'
      title: 'After figures and proof of identity'
      depends_on: [task-004]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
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
      title: 'Before figures and profile of apply_patches'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'ASM-1'
          - 'ASM-2'
          - 'DEC-1'
          - 'TG-1'
          - 'RISK-2'
      outputs:
        - 'a section "Bench figures" of the run document with the table of scripts/bench.sh before any change, and a section "Profile of apply_patches" with the share of each step on replaces-large-pair (a temporary timer, removed)'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and the shares of the steps of apply_patches'
      verification_command: 'test "$(grep -cE "^(views generate|kernel|editor kernel).* [|] [0-9.]+ [|] [0-9.]+$" docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md)" -ge 10 && grep -c "Profile of apply_patches" docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Remove the per-patch walks of the document in apply_patches'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-2'
          - 'DEC-3'
          - 'TS-1'
          - 'CON-1'
          - 'CON-2'
          - 'RISK-1'
      outputs:
        - 'the work the profile of task-001 shows removed from apply_patches, with identical answers (touched, removed, dropped, error sentences)'
        - 'patch_tests.rs cases for the orders and the error tie-break that the change touches'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold; no case of a shared cases file changed'
      verification_command: 'cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings && cargo fmt --check && cargo llvm-cov --ignore-filename-regex ''_tests\.rs$'' --fail-under-lines 90'
      risk: high
      confidence: 60
      human_review: none
      escalation_triggers:
        - 'an answer of apply_patches differs from before'
        - 'a shared cases file must change'
        - 'the order of removed or dropped cannot be kept'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Tighten the ratio of the performance budget'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-4'
          - 'TG-2'
          - 'TS-2'
          - 'RISK-3'
      outputs:
        - 'the ratio of the apply_patches row of TIME_BUDGET set to the figure measured after the fix, with its comment stating the figures'
      verification:
        - 'npm run editor:build, then npm run test:timing and the file of the budget test pass with the new limit'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c "npm run editor:build && npm run test:timing && node --test src/test/javascript/viewpoint-kernel/performance-budget.test.js"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'the measured ratio is not lower than 16'
        - 'test:timing fails on a quiet machine'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Measure the layers of an edit and carry plateau states across edits only if over 100 ms remain'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'DEC-5'
          - 'Q-1'
          - 'RISK-4'
      outputs:
        - 'the time of the layer build at 591 elements after the kernel fix, recorded in the run document'
        - 'the carry-over of plateau states in layer-loader.js (the existing layerCache is dropped whole by any edit) and a node test that an edit of a lower layer is seen by the plateaus above it, if and only if more than 100 ms remain, else a sentence with the words "layer cache" that says it is not added, with the figure'
      verification:
        - 'the node suite passes and the run document says whether the carry-over was added, with the measured time'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock npm run test:unit && grep -c "layer cache" docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'an edit of a manifest is not seen through the carry-over'
        - 'a node test of the layer loader changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'After figures and proof of identity'
      source_requirements:
        prd:
          - 'wave P2 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-3'
          - 'TS-3'
          - 'TS-4'
          - 'CON-1'
          - 'CON-5'
          - 'RISK-2'
      outputs:
        - 'the table of after figures next to the before ones, and a line that says whether apply_patches on replaces-large-pair is lower than the base'
      verification:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged since a1d196b'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'byte-identity.sh reports an unexpected difference'
        - 'apply_patches is not lower than the base'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'Run the bench on the unchanged tree, paste the ten rows in a section "Bench figures" of the run document, and profile apply_patches by step on replaces-large-pair with a temporary timer that is removed afterwards; write the shares.'
      context:
        tdd_excerpts:
          - 'ASM-1, ASM-2, DEC-1, TG-1, RISK-2'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      acceptance_criteria:
        - 'ten before rows and the shares are in the run document'
        - 'no source file differs from HEAD after the timer is removed'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and the shares of the steps of apply_patches'
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Implement DEC-2 (or DEC-3 if the profile says so): remove the full-document work done per patch that the profile of task-001 shows, keeping every answer byte for byte; add the cases of TS-1.'
      context:
        tdd_excerpts:
          - 'DEC-2, DEC-3, TS-1, CON-1, CON-2, RISK-1'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/patch.rs'
        - 'src/main/rust/viewpoint-kernel/src/facet.rs'
        - 'src/main/rust/viewpoint-kernel/src/patch_tests.rs'
      acceptance_criteria:
        - 'touched, removed, dropped and every error sentence are what they were'
        - 'CONTRACT_VERSION is unchanged and no other entry changes'
        - 'no shared cases file is changed'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold; no case of a shared cases file changed'
      escalation_triggers:
        - 'an answer of apply_patches differs from before'
        - 'a shared cases file must change'
        - 'the order of removed or dropped cannot be kept'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: high
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Build the editor with the new kernel (npm run editor:build; test:timing has no pre script), measure the ratio of apply_patches at 591 to 82 elements several times on a quiet machine, set the limit between the new kernel and the old one, keep the arithmetic test of the budget true to its two claims, and rewrite the comment with the figures.'
      context:
        tdd_excerpts:
          - 'DEC-4, TG-2, TS-2, RISK-3'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/performance-budget.test.js'
      acceptance_criteria:
        - 'the limit is the measured figure with the margin of the file, not a guess'
        - 'the quiet row and the counts are unchanged'
      verification:
        - 'npm run editor:build, then npm run test:timing and the file of the budget test pass with the new limit'
      escalation_triggers:
        - 'the measured ratio is not lower than 16'
        - 'test:timing fails on a quiet machine'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'Measure at 591 elements the time that the layers which did not change still cost after an edit (the existing layerCache is dropped whole by any edit); keep their states across the edit, keyed on the texts of the plateau manifests and of its ancestors, only if it is over 100 ms, with a test that an edit of a lower layer is seen above it; else record in a sentence with the words "layer cache" that it is not added.'
      context:
        tdd_excerpts:
          - 'DEC-5, Q-1, RISK-4'
      likely_files:
        - 'src/main/editor/model/layer-loader.js'
        - 'src/test/javascript/viewpoint-kernel/performance-budget.test.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      acceptance_criteria:
        - 'the decision and the figure are in the run document'
        - 'if added, an edit of a manifest of a lower layer changes the answer of the plateaus above it and the existing tests are unchanged'
      verification:
        - 'the node suite passes and the run document says whether the carry-over was added, with the measured time'
      escalation_triggers:
        - 'an edit of a manifest is not seen through the carry-over'
        - 'a node test of the layer loader changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'QA Agent'
      objective: 'Run scripts/bench.sh and scripts/byte-identity.sh, record the after figures beside the before ones and state whether apply_patches on replaces-large-pair is lower than the base, with the noise of the machine said.'
      context:
        tdd_excerpts:
          - 'TG-1, TG-3, TS-3, TS-4, CON-1, CON-5, RISK-2'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0244-large-layer-edits/run-0244-large-layer-edits.md'
      acceptance_criteria:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged'
        - 'the after table is in the run document'
      verification:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged since a1d196b'
      escalation_triggers:
        - 'byte-identity.sh reports an unexpected difference'
        - 'apply_patches is not lower than the base'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The criteria of the manifest also name `scripts/bench.sh --base-tag archicode-0.28.0` and `scripts/byte-identity.sh`; Stage 11 and the phase gate run them. `npm run test:timing` (the time budget, judged on a quiet machine; it has no `pre` script, so task-003 runs `npm run editor:build` first) is run by task-003.

## Final Execution Manifest

```yaml
execution_manifest:
  status: done
  recommendation: proceed
  autonomy_level: high
  total_tasks: 5
  autonomous_tasks: 5
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks: [task-001, task-002, task-003, task-004, task-005]
  next_action: 'implement task-001'
  criteria:
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`; the run documents of W-3, W-4 and W-5 each record the bench figures before and after their change'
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
