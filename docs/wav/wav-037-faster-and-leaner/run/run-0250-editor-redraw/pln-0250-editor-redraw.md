---
type: pln
run: 0250
status: done
wave: 037
date: 2026-12-22
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/tdd-0250-editor-redraw.md
---

# Execution plan: editor redraw

## Execution Graph

One chain: the tasks edit the same files of the editor and build into the same `target/`, and the last two read the figures of the first.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Write the timing spec and record the figures before any edit'
      depends_on: []
      produces:
        - 'src/test/e2e/redraw-timing.spec.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Keep several diagram scenes in an LRU per host'
      depends_on: [task-001]
      produces:
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/main/editor/model/ui-state.js'
        - 'src/main/editor/composition/events.js'
        - 'src/main/editor/application/folder-session.js'
        - 'src/main/editor/application/plateau-choice.js'
        - 'src/main/editor/presentation/diagram-state.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/diagram-scene-cache.test.js'
        - 'src/test/javascript/viewpoint-kernel/library-view-diagram.test.js'
        - 'src/test/javascript/viewpoint-kernel/story-player-scene.test.js'
        - 'src/test/javascript/viewpoint-kernel/ui-fixes.test.js'
        - 'src/test/javascript/viewpoint-kernel/story-player-modal.test.js'
        - 'src/test/javascript/viewpoint-kernel/story-player-page.js'
        - 'src/test/javascript/viewpoint-kernel/editor-odds-and-ends.test.js'
        - 'src/test/javascript/viewpoint-kernel/styles.test.js'
        - 'src/test/javascript/viewpoint-kernel/reading-changes.test.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-003
      status: 'done'
      title: 'Memoise the left tree HTML of the elements and of the Map scope'
      depends_on: [task-002]
      produces:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/tree-html-memo.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 65
    - id: task-004
      status: 'done'
      title: 'Remove the CSS classes no source names, with a test that keeps them out'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/style.css'
        - 'src/test/javascript/viewpoint-kernel/unused-css-classes.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 75
    - id: task-005
      status: 'done'
      title: 'Apply the CodeMirror rule of DEC-6 to the figures and, if it says so, load it on demand'
      depends_on: [task-004]
      produces:
        - 'src/main/editor/codemirror-loader.mjs'
        - 'src/main/editor/composition/bootstrap.js'
        - 'src/main/editor/presentation/help-and-settings.js'
        - 'src/main/editor/presentation/element-view.js'
        - 'src/main/editor/names.json'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      agent_role: 'Frontend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 60
    - id: task-006
      status: 'done'
      title: 'Measure after, update the notes and prove the gate'
      depends_on: [task-005]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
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
      title: 'Write the timing spec and record the figures before any edit'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'DEC-5'
          - 'DEC-6'
          - 'ASM-2'
          - 'CON-6'
          - 'RISK-6'
      outputs:
        - 'the spec src/test/e2e/redraw-timing.spec.js (Chromium only; the seven moves a to g of DEC-1, each from a fresh load of the page and labelled first or revisit, and the load of the page with and without codemirror.js of DEC-6; it asserts structure and no time) and, in the run document, a section ''Before'' with the median of five of each figure, the load figures of DEC-6 and the machine load'
      verification:
        - 'the run document holds the section ''Before'' with the figures of the seven moves and of the two loads'
      verification_command: 'test -f src/test/e2e/redraw-timing.spec.js && grep -q ''^## Before'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md && grep -q ''fold'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md && grep -q ''switch'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md && grep -q ''revisit'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the packaged jar is missing and ./mvnw package fails'
        - 'the spec cannot open the harbour fixture at the Applications Map'
        - 'a figure varies by more than a factor of two between the five repeats (note the load and repeat once)'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Keep several diagram scenes in an LRU per host'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'DEC-2'
          - 'ASM-1'
          - 'ASM-3'
          - 'CON-3'
          - 'CON-4'
          - 'CON-5'
          - 'TS-1'
          - 'TS-4'
          - 'RISK-2'
          - 'RISK-3'
      outputs:
        - 'diagramCache is an array of at most DIAGRAM_SCENES_MAX (6) entries, found and stored through diagramCacheFind and diagramCacheStore, reset to an empty array at every reset site and parked per host; diagram-scene-cache.test.js; reset to [] also in the declaration of ui-state.js and in the initial parked host of diagram-state.js, an entry of the same key replaced and never doubled; the lines of the existing tests that name diagramCache (the list of the Scope of the TDD, among them the source-text match of styles.test.js section 13) changed to the array form and nothing else; the size in bytes of the largest scene html recorded in the run document'
      verification:
        - 'diagram-scene-cache.test.js and the tests that name diagramCache pass, and a state seen before is drawn with no kernel call and no layout'
      verification_command: 'JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:build >/dev/null && node --test src/test/javascript/viewpoint-kernel/diagram-scene-cache.test.js src/test/javascript/viewpoint-kernel/library-view-diagram.test.js src/test/javascript/viewpoint-kernel/story-player-scene.test.js src/test/javascript/viewpoint-kernel/ui-fixes.test.js src/test/javascript/viewpoint-kernel/story-player-modal.test.js src/test/javascript/viewpoint-kernel/editor-odds-and-ends.test.js src/test/javascript/viewpoint-kernel/styles.test.js src/test/javascript/viewpoint-kernel/reading-changes.test.js'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'an existing assertion other than the lines that assign diagramCache must change'
        - 'editor:check reports a new upward pair'
        - 'the largest scene measures more than 5 MB of string (lower the cap to 4)'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Memoise the left tree HTML of the elements and of the Map scope'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-3'
          - 'DEC-3'
          - 'ASM-4'
          - 'ASM-5'
          - 'CON-4'
          - 'TS-2'
          - 'RISK-1'
      outputs:
        - 'treeHtmlMemo(name, key, build) in left-panel.js, used by renderElementsNavHtml and renderMapScopeHtml with the key of each written in a comment above the call, and a test seam treeMemoOff; tree-html-memo.test.js replays the sequence of DEC-3 with the memo on and off and requires byte-equal HTML, and counts the row builds of a repeated render (zero) and after each changed input (not zero)'
      verification:
        - 'tree-html-memo.test.js passes and the whole node suite still passes'
      verification_command: 'JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit'
      risk: medium
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'the replay shows a byte diff that no key input explains (leave that builder unmemoised and say so)'
        - 'an existing node test must change an assertion'
      delegation_tier: standard
      results: 'tier standard; the memo passed its own test; the two other reds of the node suite came from task-002 and were fixed by the launching session (diagram-scene-cache.test.js: helper renamed openFleet; performance-budget.test.js: the application Map drawn by the comparison is served by the scene cache, 1 compute at the first drawing and 0 when seen again); npm run test:unit exit 0, 3736 pass, 0 fail, 2 skipped by design'
    - id: task-004
      title: 'Remove the CSS classes no source names, with a test that keeps them out'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-4'
          - 'DEC-4'
          - 'ASM-6'
          - 'CON-5'
          - 'TS-3'
          - 'RISK-5'
      outputs:
        - 'unused-css-classes.test.js, which lists the classes of style.css that no other file of src/main/editor names (whole word or the stem of a prefix a source builds, the prefixes in a short list with their reasons) and requires the list to be empty; the rules of the classes it found removed from style.css; the count found, next to the wave figure of 12, noted for the run document'
      verification:
        - 'unused-css-classes.test.js and the stylesheet tests pass'
      verification_command: 'JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:build >/dev/null && node --test src/test/javascript/viewpoint-kernel/unused-css-classes.test.js src/test/javascript/viewpoint-kernel/styles.test.js'
      risk: low
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'a class is named only by an e2e spec or by a concatenation the test cannot see (keep it and list it)'
        - 'a node test that compares the page with a released one fails on more than the removed rules'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Apply the CodeMirror rule of DEC-6 to the figures and, if it says so, load it on demand'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-5'
          - 'DEC-6'
          - 'CON-1'
          - 'RISK-7'
      outputs:
        - 'in the run document a section ''CodeMirror'' that applies the rule of DEC-6 to the load figures of the Before section and says on demand or measured, not worth it; when on demand, loadCodeMirror() in the loader with a shared promise, the raw editors calling it as they mount and keeping the textarea until codemirror-ready, no import and no fetch'
      verification:
        - 'the run document holds the section ''CodeMirror'' with the decision and the figures, and the node tests that read window.CM pass'
      verification_command: 'grep -q ''^## CodeMirror'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md && JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:build >/dev/null && node --test src/test/javascript/viewpoint-kernel/editor-odds-and-ends.test.js'
      risk: medium
      confidence: 60
      human_review: none
      escalation_triggers:
        - 'a raw editor needs window.CM before it can be told to wait (keep the loader as it is and record the rule as not met by design)'
        - 'the page no longer opens from a disk'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'Measure after, update the notes and prove the gate'
      source_requirements:
        prd:
          - 'wave P4 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-6'
          - 'DEC-1'
          - 'DEC-5'
          - 'DEC-7'
          - 'TS-5'
          - 'TS-6'
          - 'RISK-4'
          - 'RISK-6'
      outputs:
        - 'in the run document a section ''After'' with the same seven figures run the same way, each labelled first or revisit, the table before and after, the sentence that says which moves were expected to move (the revisits) and which did, the remaining cost of render() named (DEC-5), the count of unused classes removed, and the decision on CodeMirror repeated; the notes of the editor say what is true now (up to six scenes per host, the helpers, the tree memo and its key, the stylesheet test, the loader if it changed) with no wave, run or date; the existing e2e specs of DEC-1''s TS-5 run'
      verification:
        - 'the run document holds the section ''After'' with the table before and after, the diagram cache holds more than one scene, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification_command: 'grep -q ''^## After'' docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'an existing e2e spec fails after the change'
        - 'byte-identity shows a diff'
        - 'a CLAUDE.md names a wave, a run or a date'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'QA Agent'
      objective: 'Write the timing spec and record the figures before any edit'
      context:
        tdd_excerpts:
          - 'TG-1, DEC-1, DEC-5, DEC-6, ASM-2, CON-6, RISK-6'
      likely_files:
        - 'src/test/e2e/redraw-timing.spec.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      acceptance_criteria:
        - 'the run document holds the section ''Before'' with the figures of the seven moves and of the two loads'
      verification:
        - 'the run document holds the section ''Before'' with the figures of the seven moves and of the two loads'
      escalation_triggers:
        - 'the packaged jar is missing and ./mvnw package fails'
        - 'the spec cannot open the harbour fixture at the Applications Map'
        - 'a figure varies by more than a factor of two between the five repeats (note the load and repeat once)'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-002
      agent_role: 'Frontend Implementation Agent'
      objective: 'Keep several diagram scenes in an LRU per host'
      context:
        tdd_excerpts:
          - 'TG-2, DEC-2, ASM-1, ASM-3, CON-3, CON-4, CON-5, TS-1, TS-4, RISK-2, RISK-3'
      likely_files:
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/main/editor/model/ui-state.js'
        - 'src/main/editor/presentation/diagram-state.js'
        - 'src/test/javascript/viewpoint-kernel/diagram-scene-cache.test.js'
        - 'src/test/javascript/viewpoint-kernel/editor-odds-and-ends.test.js'
        - 'src/test/javascript/viewpoint-kernel/styles.test.js'
      acceptance_criteria:
        - 'diagram-scene-cache.test.js and the tests that name diagramCache pass, and a state seen before is drawn with no kernel call and no layout'
      verification:
        - 'diagram-scene-cache.test.js and the tests that name diagramCache pass, and a state seen before is drawn with no kernel call and no layout'
      escalation_triggers:
        - 'an existing assertion other than the lines that assign diagramCache must change'
        - 'editor:check reports a new upward pair'
        - 'the largest scene measures more than 5 MB of string (lower the cap to 4)'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Memoise the left tree HTML of the elements and of the Map scope'
      context:
        tdd_excerpts:
          - 'TG-3, DEC-3, ASM-4, ASM-5, CON-4, TS-2, RISK-1'
      likely_files:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/test/javascript/viewpoint-kernel/tree-html-memo.test.js'
      acceptance_criteria:
        - 'tree-html-memo.test.js passes and the whole node suite still passes'
      verification:
        - 'tree-html-memo.test.js passes and the whole node suite still passes'
      escalation_triggers:
        - 'the replay shows a byte diff that no key input explains (leave that builder unmemoised and say so)'
        - 'an existing node test must change an assertion'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'Remove the CSS classes no source names, with a test that keeps them out'
      context:
        tdd_excerpts:
          - 'TG-4, DEC-4, ASM-6, CON-5, TS-3, RISK-5'
      likely_files:
        - 'src/main/editor/style.css'
        - 'src/test/javascript/viewpoint-kernel/unused-css-classes.test.js'
      acceptance_criteria:
        - 'unused-css-classes.test.js and the stylesheet tests pass'
      verification:
        - 'unused-css-classes.test.js and the stylesheet tests pass'
      escalation_triggers:
        - 'a class is named only by an e2e spec or by a concatenation the test cannot see (keep it and list it)'
        - 'a node test that compares the page with a released one fails on more than the removed rules'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-005
      agent_role: 'Frontend Implementation Agent'
      objective: 'Apply the CodeMirror rule of DEC-6 to the figures and, if it says so, load it on demand'
      context:
        tdd_excerpts:
          - 'TG-5, DEC-6, CON-1, RISK-7'
      likely_files:
        - 'src/main/editor/codemirror-loader.mjs'
        - 'src/main/editor/composition/bootstrap.js'
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
      acceptance_criteria:
        - 'the run document holds the section ''CodeMirror'' with the decision and the figures, and the node tests that read window.CM pass'
      verification:
        - 'the run document holds the section ''CodeMirror'' with the decision and the figures, and the node tests that read window.CM pass'
      escalation_triggers:
        - 'a raw editor needs window.CM before it can be told to wait (keep the loader as it is and record the rule as not met by design)'
        - 'the page no longer opens from a disk'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-006
      agent_role: 'QA Agent'
      objective: 'Measure after, update the notes and prove the gate'
      context:
        tdd_excerpts:
          - 'TG-1, TG-6, DEC-1, DEC-5, DEC-7, TS-5, TS-6, RISK-4, RISK-6'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0250-editor-redraw/run-0250-editor-redraw.md'
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
      acceptance_criteria:
        - 'the run document holds the section ''After'' with the table before and after, the diagram cache holds more than one scene, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification:
        - 'the run document holds the section ''After'' with the table before and after, the diagram cache holds more than one scene, byte-identity exits 0 and the two exception files have no diff against a1d196b'
      escalation_triggers:
        - 'an existing e2e spec fails after the change'
        - 'byte-identity shows a diff'
        - 'a CLAUDE.md names a wave, a run or a date'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify one after the other, each Maven or npm command through `flock /tmp/archicode-gate.lock`; the timing spec needs the packaged jar (`./mvnw package -DskipTests -DskipITs`). Criterion 3 is this run: task-001 records the timings before, task-006 after, task-002 makes the diagram cache hold several scenes. Criteria 1, 2, 4 and 5 are copied as written and are not weakened: the suite above runs the commands of criterion 5, task-006 runs byte-identity and reads the two exception files, and the bench is run once for the record. Criterion 2 belongs to W-10.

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
    - 'the run document of W-11 records a Playwright timing of a fold, an unfold and a switch between two views on `replaces-large-pair`, before and after its change; the diagram cache in `src/main/editor/presentation/diagram-page.js` holds more than one scene'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
