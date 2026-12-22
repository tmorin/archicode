---
type: pln
run: 0242
status: done
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/tdd-0242-kernel-hot-paths.md
---

# Execution plan: kernel hot paths

## Execution Graph

One chain, no parallel task: every verification builds into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Before figures and rebuild counts'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 85
    - id: task-002
      status: 'done'
      title: 'mark_expandable without a rebuild per closed box'
      depends_on: [task-001]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib_tests.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: high
      confidence: 65
    - id: task-003
      status: 'done'
      title: 'Map relationships, link references once, parts() and candidates'
      depends_on: [task-002]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/compare.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib_tests.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 75
    - id: task-004
      status: 'done'
      title: 'Compiler setting chosen by the bench'
      depends_on: [task-003]
      produces:
        - 'scripts/bench.mjs'
        - 'src/main/rust/viewpoint-kernel/Cargo.toml'
        - 'src/main/rust/viewpoint-kernel/embed.sh'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-005
      status: 'done'
      title: 'After figures and proof of identity'
      depends_on: [task-004]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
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
      title: 'Before figures and rebuild counts'
      source_requirements:
        prd:
          - 'wave P2 gate 1 (no PRD)'
        tdd:
          - 'DEC-1'
          - 'DEC-7'
          - 'ASM-1'
          - 'RISK-2'
      outputs:
        - 'a section "Bench figures" of the run document with the table of scripts/bench.sh before any change, and the number of build_in calls of mark_expandable per view on the synthetic 441 workspace'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and a line that gives the number of build_in calls of mark_expandable on the 441 workspace'
      verification_command: 'test "$(grep -cE "^(views generate|kernel|editor kernel).* [|] [0-9.]+ [|] [0-9.]+$" docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md)" -ge 10 && grep -c "build_in calls" docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      risk: low
      confidence: 85
      human_review: none
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'mark_expandable without a rebuild per closed box'
      source_requirements:
        prd:
          - 'wave W-3 row, P2 gate 1 and 4 (no PRD)'
        tdd:
          - 'DEC-2'
          - 'CON-1'
          - 'CON-3'
          - 'RISK-1'
      outputs:
        - 'a structural test that answers no or undecided, the rebuild kept for the undecided'
        - 'the old rebuild kept as a cfg(test) oracle that compute_json asserts equal to the new marks on every call under cfg(test)'
        - 'one test case per condition the structural test decides'
      verification:
        - 'cargo test (which asserts the oracle comparison on every compute_json call), clippy and rustfmt pass; the byte identity is proven by task-005'
      verification_command: 'cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings && cargo fmt --check'
      risk: high
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'the oracle comparison finds one box marked differently'
        - 'a shared case file must change'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Map relationships, link references once, parts() and candidates'
      source_requirements:
        prd:
          - 'wave W-3 row, P2 gate 4 (no PRD)'
        tdd:
          - 'DEC-3'
          - 'DEC-4'
          - 'DEC-5'
          - 'CON-1'
          - 'CON-2'
      outputs:
        - 'map uses shared.rels()'
        - 'links and highlight parsed once per computation'
        - 'parts() not allocated in is_ancestor_of and the map closures'
        - 'candidates computes the normalised kind, lowercased name and parent once per element'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold'
      verification_command: 'cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings && cargo fmt --check && cargo llvm-cov --ignore-filename-regex ''_tests\.rs$'' --fail-under-lines 90'
      risk: medium
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'an error sentence of the map changes'
        - 'the order of candidates changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Compiler setting chosen by the bench'
      source_requirements:
        prd:
          - 'wave P2 gate 3 (no PRD)'
        tdd:
          - 'DEC-6'
          - 'ASM-2'
          - 'ASM-3'
          - 'RISK-3'
          - 'RISK-4'
      outputs:
        - 'scripts/bench.mjs with the optional --new-wasm FILE'
        - 'a table "Settings tried" in the run document, one row per setting as `| opt-level | wasm-opt | kernel bench ms | .wasm bytes |` (opt-level z, s, 3, each with and without wasm-opt when obtainable, "none" when not)'
        - 'the setting kept, written in Cargo.toml (and embed.sh for a wasm-opt, only under the rule of DEC-6) with its reason'
      verification:
        - 'the run document names the setting kept and holds at least three rows of the table (z, s, 3) with a time and a size; the kernel builds and the bench still runs'
      verification_command: 'src/main/rust/viewpoint-kernel/embed.sh --out target/kernel/viewpoint_kernel.wasm && test "$(grep -cE "^[|] *(z|s|3) *[|]" docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md)" -ge 3 && npx eslint --max-warnings 0 scripts/bench.mjs && npx prettier --check scripts/bench.mjs'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'wasm-opt output differs between two builds'
        - 'the editor refuses the rebuilt kernel'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'After figures and proof of identity'
      source_requirements:
        prd:
          - 'wave P2 gate 1 and 4 (no PRD)'
        tdd:
          - 'DEC-7'
          - 'TG-1'
          - 'TG-3'
      outputs:
        - 'the table of after figures next to the before ones in the run document'
      verification:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged since a1d196b'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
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
      objective: 'Run the bench on the unchanged tree, record the ten rows in a section "Bench figures" of the run document, and count the build_in calls of mark_expandable per view on the 441 workspace (a temporary counter, removed).'
      context:
        tdd_excerpts:
          - 'ASM-1, DEC-1, DEC-7, RISK-2'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      acceptance_criteria:
        - 'ten before rows and the rebuild count are in the run document'
        - 'no source file differs from HEAD after the counter is removed'
      verification:
        - 'the run document holds the ten rows of the table of scripts/bench.sh (pasted as printed, case | base ms | new ms) and a line that gives the number of build_in calls of mark_expandable on the 441 workspace'
      escalation_triggers:
        - 'scripts/bench.sh exits non-zero'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Implement DEC-2: decide cheaply which closed boxes cannot open anything, rebuild only for the others, keep the old rebuild as a test oracle and compare on every fixture.'
      context:
        tdd_excerpts:
          - 'Current State, DEC-2, RISK-1, Test Strategy'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib_tests.rs'
      acceptance_criteria:
        - 'the answer of the structural test is never "opens"'
        - 'the oracle comparison passes on every input that the Rust tests feed to compute_json'
        - 'no shared cases file is changed'
      verification:
        - 'cargo test (which asserts the oracle comparison on every compute_json call), clippy and rustfmt pass; the byte identity is proven by task-005'
      escalation_triggers:
        - 'the oracle comparison finds one box marked differently'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: high
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Implement DEC-3, DEC-4 and DEC-5 without changing a sentence, an order or a byte.'
      context:
        tdd_excerpts:
          - 'Current State, DEC-3, DEC-4, DEC-5, CON-2'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/compare.rs'
        - 'src/main/rust/viewpoint-kernel/src/lib_tests.rs'
      acceptance_criteria:
        - 'map takes its relationships from shared.rels()'
        - 'links and highlight are parsed once per computation'
        - 'cargo test, clippy, rustfmt and the 90 percent floor hold'
      verification:
        - 'cargo test, clippy, rustfmt and the llvm-cov floor of 90 percent hold'
      escalation_triggers:
        - 'an error sentence of the map changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Build the kernel with opt-level z, s and 3 (CARGO_PROFILE_RELEASE_OPT_LEVEL and embed.sh --out), each with a pinned wasm-opt when it can be obtained, measure each with bench.mjs --new-wasm, record time and size, keep z unless another is faster by at least 10 percent, and write the kept setting.'
      context:
        tdd_excerpts:
          - 'DEC-6, ASM-2, ASM-3, Security, RISK-3, RISK-4'
      likely_files:
        - 'scripts/bench.mjs'
        - 'src/main/rust/viewpoint-kernel/Cargo.toml'
        - 'src/main/rust/viewpoint-kernel/embed.sh'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      acceptance_criteria:
        - 'the run document has one row per tried setting with a bench time and a .wasm size, and names the kept setting with the rule that chose it'
        - 'a download of wasm-opt, if any, is in its own empty folder outside the repository, and a wasm-opt that needs a change under .github/ is recorded, not kept'
      verification:
        - 'the run document names the setting kept and holds at least three rows of the table (z, s, 3) with a time and a size; the kernel builds and the bench still runs'
      escalation_triggers:
        - 'wasm-opt output differs between two builds'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'QA Agent'
      objective: 'Run scripts/bench.sh and scripts/byte-identity.sh, record the after figures beside the before ones, and state whether views generate at 441 elements is lower than the base.'
      context:
        tdd_excerpts:
          - 'DEC-7, TG-1, TG-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0242-kernel-hot-paths/run-0242-kernel-hot-paths.md'
      acceptance_criteria:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged'
        - 'the after table is in the run document'
      verification:
        - 'byte-identity.sh exits 0 and the two exception files are unchanged since a1d196b'
      escalation_triggers:
        - 'byte-identity.sh reports an unexpected difference'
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
  total_tasks: 5
  autonomous_tasks: 5
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
    - task-005
  next_action: 'implement task-001'
  criteria:
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time for `views generate` at 441 elements (`apply_patches` is the change of W-5, judged at its run and at the gate); the run document records the bench figures before and after its change'
    - 'W-3 records in its run document the setting it kept (opt-level and `wasm-opt`), with the bench time and the `.wasm` size of each tried setting'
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
