---
type: pln
run: 0248
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0248-kernel-tidy-lenient-links/tdd-0248-kernel-tidy-lenient-links.md
---

# Execution plan: kernel tidy and lenient links

## Execution Graph

One chain: the tasks edit the kernel, then the hosts that read it, and build into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Add lenient_links and dropped to the kernel, with Rust tests'
      depends_on: []
      produces:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/lenient_tests.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-002
      status: 'done'
      title: 'Remove the three repeated blocks of the kernel'
      depends_on: [task-001]
      produces:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'Send lenient_links from Java and drop the Java filters'
      depends_on: [task-002]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/MapLinks.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/ViewInPlateau.java'
        - 'src/test/java/io/morin/archicode/cli/MapLinksTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-004
      status: 'done'
      title: 'Send lenient_links from the editor and delete drawnLinkEntries'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/model/map-links.js'
        - 'src/main/editor/model/comparison.js'
        - 'src/main/editor/names.json'
        - 'src/main/editor/presentation/map-state.js'
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/main/editor/presentation/story-scene.js'
        - 'src/test/javascript/map-links-model.test.js'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-005
      status: 'done'
      title: 'Update the notes of the kernel, the viewpoint package and the editor'
      depends_on: [task-004]
      produces:
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-006
      status: 'done'
      title: 'Prove the outputs are unchanged and the gate figures hold'
      depends_on: [task-005]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0248-kernel-tidy-lenient-links/run-0248-kernel-tidy-lenient-links.md'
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
      title: 'Add lenient_links and dropped to the kernel, with Rust tests'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-8'
          - 'ASM-1'
          - 'ASM-2'
          - 'ASM-3'
          - 'ASM-7'
          - 'CON-1'
          - 'CON-4'
          - 'TS-1'
          - 'RISK-1'
      outputs:
        - 'lenient_links on Input, split_entries, dropped on Output (LinkRef serialises), selecting on the kept links (ASM-3), read_link_refs splitting before the technology refusal (ASM-7), dangling_in_lists reading the kept entries, the header comment; lenient_tests.rs with the cases of DEC-8 (off keeps the refusal, no relationship, unknown end, removed relationship in a union, all dropped draws the whole map and lists them, highlight dropped, technology layer, dangling_in_lists, compute_many per view)'
      verification:
        - 'cargo test and cargo clippy pass in the kernel, and the existing tests are unchanged'
      verification_command: '(cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings)'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'a case of ASM-2 needs a field the input does not carry'
        - 'an existing Rust test changes'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Remove the three repeated blocks of the kernel'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-4'
          - 'DEC-5'
          - 'ASM-5'
          - 'RISK-4'
          - 'RISK-5'
          - 'CON-2'
      outputs:
        - 'one Groomed insert helper used at the three sites, find_egress and find_ingress merged into find_links with the Direction, one macro for the six export wrappers that keeps each doc comment and Safety section; no test edited'
      verification:
        - 'cargo test and cargo clippy pass with no Rust test edited, and lib.rs is shorter'
      verification_command: '(cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings)'
      risk: medium
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'a Rust test needs an edit to pass'
        - 'clippy asks for an allow'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed after escalation to effort high, inline (leaf), independently verified'
    - id: task-003
      title: 'Send lenient_links from Java and drop the Java filters'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-3'
          - 'DEC-3'
          - 'DEC-7'
          - 'DEC-8'
          - 'ASM-1'
          - 'ASM-2'
          - 'ASM-4'
          - 'ASM-6'
          - 'ASM-7'
          - 'CON-6'
          - 'RISK-1'
          - 'RISK-6'
      outputs:
        - 'KernelViewpointFactory sends every entry with lenient_links where it filtered before and no longer calls exists; MapLinks loses exists, existsInUnion, names and the unused wellFormed overload (under 142 lines); ViewInPlateau asks KernelViewpointFactory droppedEntries (one dry compute) and keeps its sentences and order; the tests of the deleted methods are replaced by a test of droppedEntries'
      verification:
        - 'MapLinksTest, MapLinksSharedTest, GenerateStoriesTest and the tests of the plateau comparison pass, pmd passes, MapLinks.java is under 142 lines'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && test $(wc -l < src/main/java/io/morin/archicode/viewpoint/kernel/MapLinks.java) -lt 142 && flock /tmp/archicode-gate.lock sh -c "./mvnw test -Dtest=MapLinksTest,MapLinksSharedTest,GenerateStoriesTest,PlateauComparisonTest -Dsurefire.failIfNoSpecifiedTests=false && ./mvnw test-compile pmd:check"'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'a warning of a plateau changes its order or its words'
        - 'an existing Java test needs an edit other than for a deleted method'
        - 'the dry call of ViewInPlateau needs more code than the filters it removes, or a faceted workspace with no plateau draws another map when every link is dropped'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Send lenient_links from the editor and delete drawnLinkEntries'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-3'
          - 'DEC-4'
          - 'DEC-8'
          - 'ASM-2'
          - 'CON-3'
          - 'CON-5'
          - 'RISK-2'
          - 'RISK-3'
      outputs:
        - 'map-state.js and the recipe of diagram-page.js keep the entries asked and buildKernelInput (model/comparison.js) sends lenient_links true beside a non-empty links or highlight; the nothing-drawn scene of diagram-page.js and stepHighlightSentence of story-scene.js ask linkEntryExists over the indexes (DEC-4) and say what they said; drawnLinkEntries deleted (no test names it) and names.json rewritten by node scripts/check-editor.mjs --write-names; map-links.js under 110 lines; the lines inserted under src/test/javascript are not more than the lines deleted by this task'
      verification:
        - 'the node tests that draw a Map pass after editor:build, editor:check passes, map-links.js is under 110 lines and the cases file has no removed line'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && test $(wc -l < src/main/editor/model/map-links.js) -lt 110 && test $(git diff a1d196b -- src/test/javascript/viewpoint-kernel/map-links-cases.json | grep -c "^-[^-]") -eq 0 && ! grep -rn drawnLinkEntries src/main src/test/javascript && flock /tmp/archicode-gate.lock sh -c "npm run editor:build && node --test src/test/javascript/map-links-*.test.js src/test/javascript/map-highlight-*.test.js src/test/javascript/viewpoint-kernel/map-facet-lists.test.js src/test/javascript/viewpoint-kernel/inspection-links.test.js && npm run editor:check"'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'a node test of a page sentence needs an edit'
        - 'the net deletion under src/test/javascript would fall under 1,000'
        - 'a node test that compares a whole kernel input needs more than the one new key'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Update the notes of the kernel, the viewpoint package and the editor'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-4'
      outputs:
        - 'each CLAUDE.md says, as the present state with no history, that lenient_links makes the kernel drop the entries no relationship backs and report them in dropped, and that the hosts pass every entry and read dropped; the manual line that lists the input keys, if there is one, names the two keys; docs/architecture is left unchanged unless an impact question changes'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'an impact question changes its answer'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'Prove the outputs are unchanged and the gate figures hold'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-3'
          - 'TG-5'
          - 'TS-5'
          - 'TS-6'
          - 'RISK-1'
          - 'RISK-3'
      outputs:
        - 'the run document gives the line counts of MapLinks.java and map-links.js against 142 and 110, the removed lines of map-links-cases.json (0), the shortstat under src/test/javascript, the byte-identity result and the diff of the two exception files (none), and that the native image was not built'
      verification:
        - 'byte-identity exits 0, the two exception files have no diff against a1d196b and the shortstat under src/test/javascript is at least 1,000 deletions more than insertions'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)" && git diff --numstat $(git merge-base origin/main HEAD) -- src/test/javascript | awk "{i+=\$1;d+=\$2} END{print d-i; exit !(d-i>=1000)}"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'the net deletion is under 1,000'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'Add lenient_links and dropped to the kernel, with Rust tests'
      context:
        tdd_excerpts:
          - 'TG-1, DEC-1, DEC-2, DEC-8, ASM-1, ASM-2, ASM-3, ASM-7, CON-1, CON-4, TS-1, RISK-1'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
        - 'src/main/rust/viewpoint-kernel/src/lenient_tests.rs'
      acceptance_criteria:
        - 'cargo test and cargo clippy pass in the kernel, and the existing tests are unchanged'
      verification:
        - 'cargo test and cargo clippy pass in the kernel, and the existing tests are unchanged'
      escalation_triggers:
        - 'a case of ASM-2 needs a field the input does not carry'
        - 'an existing Rust test changes'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Remove the three repeated blocks of the kernel'
      context:
        tdd_excerpts:
          - 'TG-4, DEC-5, ASM-5, RISK-4, RISK-5, CON-2'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/src/lib.rs'
      acceptance_criteria:
        - 'cargo test and cargo clippy pass with no Rust test edited, and lib.rs is shorter'
      verification:
        - 'cargo test and cargo clippy pass with no Rust test edited, and lib.rs is shorter'
      escalation_triggers:
        - 'a Rust test needs an edit to pass'
        - 'clippy asks for an allow'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Send lenient_links from Java and drop the Java filters'
      context:
        tdd_excerpts:
          - 'TG-2, TG-3, DEC-3, DEC-7, DEC-8, ASM-1, ASM-2, ASM-4, ASM-6, ASM-7, CON-6, RISK-1, RISK-6'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/MapLinks.java'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java'
        - 'src/main/java/io/morin/archicode/cli/ViewInPlateau.java'
        - 'src/test/java/io/morin/archicode/cli/MapLinksTest.java'
      acceptance_criteria:
        - 'MapLinksTest, MapLinksSharedTest, GenerateStoriesTest and the tests of the plateau comparison pass, pmd passes, MapLinks.java is under 142 lines'
      verification:
        - 'MapLinksTest, MapLinksSharedTest, GenerateStoriesTest and the tests of the plateau comparison pass, pmd passes, MapLinks.java is under 142 lines'
      escalation_triggers:
        - 'a warning of a plateau changes its order or its words'
        - 'an existing Java test needs an edit other than for a deleted method'
        - 'the dry call of ViewInPlateau needs more code than the filters it removes, or a faceted workspace with no plateau draws another map when every link is dropped'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Send lenient_links from the editor and delete drawnLinkEntries'
      context:
        tdd_excerpts:
          - 'TG-2, TG-3, DEC-4, DEC-8, ASM-2, CON-3, CON-5, RISK-2, RISK-3'
      likely_files:
        - 'src/main/editor/model/map-links.js'
        - 'src/main/editor/model/comparison.js'
        - 'src/main/editor/names.json'
        - 'src/main/editor/presentation/map-state.js'
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/main/editor/presentation/story-scene.js'
        - 'src/test/javascript/map-links-model.test.js'
      acceptance_criteria:
        - 'the node tests that draw a Map pass after editor:build, editor:check passes, map-links.js is under 110 lines and the cases file has no removed line'
      verification:
        - 'the node tests that draw a Map pass after editor:build, editor:check passes, map-links.js is under 110 lines and the cases file has no removed line'
      escalation_triggers:
        - 'a node test of a page sentence needs an edit'
        - 'the net deletion under src/test/javascript would fall under 1,000'
        - 'a node test that compares a whole kernel input needs more than the one new key'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'Backend Implementation Agent'
      objective: 'Update the notes of the kernel, the viewpoint package and the editor'
      context:
        tdd_excerpts:
          - 'TG-1, DEC-1, DEC-2, DEC-3, DEC-4'
      likely_files:
        - 'src/main/rust/viewpoint-kernel/CLAUDE.md'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
      acceptance_criteria:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass and no CLAUDE.md names a wave, a run or a date for the change'
      escalation_triggers:
        - 'an impact question changes its answer'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-006
      agent_role: 'QA Agent'
      objective: 'Prove the outputs are unchanged and the gate figures hold'
      context:
        tdd_excerpts:
          - 'TG-3, TG-5, TS-5, TS-6, RISK-1, RISK-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0248-kernel-tidy-lenient-links/run-0248-kernel-tidy-lenient-links.md'
      acceptance_criteria:
        - 'byte-identity exits 0, the two exception files have no diff against a1d196b and the shortstat under src/test/javascript is at least 1,000 deletions more than insertions'
      verification:
        - 'byte-identity exits 0, the two exception files have no diff against a1d196b and the shortstat under src/test/javascript is at least 1,000 deletions more than insertions'
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'the net deletion is under 1,000'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify one after the other, each Maven or npm command through `flock /tmp/archicode-gate.lock`. Criterion 4 is read by the line counts and the diff of task-003, task-004 and task-006; criterion 5 by `scripts/byte-identity.sh` of task-006, which needs a built jar; criterion 1 is not weakened: task-004 and task-006 measure it (margin 17 lines, CON-5). Criteria 2 and 3 belong to W-7 and W-8.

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
    - '`git diff --shortstat origin/main...HEAD -- src/test/javascript` shows at least 1,000 more lines deleted than inserted (measured at 1,017 once every block repeated in five files or more is moved; the review had estimated 3,150 duplicate lines, many differing in small ways)'
    - 'the kernel reports the links and highlights it drops, and the hosts no longer filter them: `MapLinks.java` and `map-links.js` are shorter than at a1d196b (142 and 110 lines), and `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/map-links-cases.json | grep -c "^-[^-]"` prints 0'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
