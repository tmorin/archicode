---
title: Execution Plan — Free node types in the application layer of the editor
status: completed
date: 2026-11-27
related:
  - docs/wav/wav-036-free-node-types/run/run-0238-application-editor-types/tdd-0238-application-editor-types.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0238
wave: 036
---

# Execution Plan: Free node types in the application layer of the editor

Profile TDD+pln: there is no PRD, so R-1 to R-12 are the IDs the TDD labels (section "PRD Traceability"), taken from the clauses of the wave manifest. The TDD is the design (DEC-1 to DEC-4, IMP-1 to IMP-5, CTR-1 to CTR-3, IF-1 to IF-4, FLOW-1 to FLOW-3; its three questions are resolved inline, none open). The plan commits nothing: the commit is a human step outside it. This is a change of the editor sources and of node tests only: no Java, no kernel, no `READ_SCHEMA`, so no task runs Maven except the read-only architecture tests of the last task.

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so none stops for a human whether or not the launch carries the autonomy override of this run (an autonomous run of `complete-run` executes the `review_before` and `human_required` tasks without a stop; here there are none, and an override, if the launch carries one, is logged in the run's progress log). The tasks that change a shared component of the page (the create form and its commits, the left tree) are `review_after`.

Tests by zone: a task lists only fast checks (the node test file it writes, the existing node tests of the area it touches, a Prettier check of the files it changes, `node scripts/check-editor.mjs --layers`). Each node check starts with `npm run editor:build` (it needs rustup), because the node suite reads `target/editor-webapp` and a `node --test` run does not go through a `pre` script. Because every task rewrites `target/editor-webapp` by that build, the four tasks are a chain, not parallel (the edges say so). The whole suites (`npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check`, `npm run lint`, `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`) and `scripts/byte-identity.sh` belong to the Verification Plan and run once at Stage 11 or in the wave phase gate; no task lists them. Every Maven command runs with `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` (the shell Java is 21).

The TDD names two new test files, `application-editor-types.test.js` and `application-editor-types-tree.test.js`, and a helper. This plan splits the first by task so that no two tasks edit the same test file: task-001 writes the helper `typed-fixture-files.js` and `application-editor-types.test.js` (baseline of move, rename and delete on the unchanged code), task-002 writes `application-editor-types-create.test.js`, task-003 writes `application-editor-types-tree.test.js`. The set of three test files and the helper is the TDD IMP-3.

Findings of the review of the TDD (Stage 5, F1 to F5) were not edited into the TDD at drafting; Stage 9 edited all five into it (the plan keeps the decision where it binds a task): F2 (the Type row shows on every application create form, including a workspace that declares no type, with no list and no hint, as run 0236 did for technology) is decided here as DEC-1 reads it and pinned by a test in task-002, and the e2e spec `src/test/e2e/edit-and-save.spec.js` is read, not run, in task-004; F3 (six call sites in `left-panel.js`: lines 151, 174, 233, 259, 261, 262, of which 262 already passes true, so five are edited) binds task-003; F1, F4 and F5 are wording of the TDD and bind no task.

## 1. Executive Summary

```yaml
summary:
  status: 'done'
  product_goal: 'on the pages of the application layer the author creates a node with a type under any holder, the page refuses a type the holder does not hold with the sentence of the command line, a move is judged by type as well as by kind, rename and delete of a typed node are proved, and the left tree says the type of a row and orders the siblings of a kind by the declared types; a workspace that declares no type, and a node with no type, keep today rows, order and saved blocks'
  technical_approach: 'Pin the baseline first on the unchanged code (move, rename and delete of a typed application node on the fixture of run 0237, ASM-2 and ASM-3), then lift the two gates of the create path (typeFieldShownFor and createdTypeProblem) with the create tests and the first test that pins the old state, then lift the gates of the left tree (the typed look and the sortedForNav calls) with the tree tests and the second test that pins the old state, then the folder notes and the read-only checks'
  total_tasks: 4
  parallel_groups: 0
  high_risk_tasks: 0
  human_review_gates: 0
  autonomy_level: 'high'
  recommendation: 'proceed'
  criteria:
    - 'The create form of the application layer has a Type row in child and top-level mode, and a create commit writes type after kind and id, refuses a type the holder does not hold with the sentence of the cases file and writes nothing, and writes the block of today for a blank Type or a workspace that declares no type (R-1, R-9, R-10, R-12)'
    - 'Node tests move a typed application node by each route the fixture reaches (type kept, applications rewritten, a refusal with the command line sentence and no button), rename it (type kept, descendants, relationships and applications rewritten) and delete it (subtree and dangling references listed) (R-2, R-3, R-4)'
    - 'A typed application row shows the first three letters of its type label with the label and the kind in its tooltip, the siblings of a kind follow the declared order, then the name, an untyped row and a workspace that declares nothing keep today rows and order, and the trees of the Maps keep theirs (R-5, R-10, R-11)'
    - 'The two existing tests that pinned the old state moved with their reason and none was deleted (R-1, R-5)'
    - 'The folder notes say what is true now, with no wave, run or date (R-12)'
    - 'The commands of the Verification Plan pass at Stage 11, scripts/byte-identity.sh is green, the exceptions files and the coverage floor are unchanged, and EditorReadSchemaTest passes with nothing changed in READ_SCHEMA (R-6, R-7, R-8, R-11)'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-12 are the clauses of the wave manifest that the TDD labels; each maps to a DEC of the TDD and to a task below: R-1 task-002 (and task-003 for the row), R-2 and R-4 task-001, R-3 task-001, R-5 task-003, R-6 to R-8 and R-11 the Verification Plan, R-9 task-002, R-10 tasks 002 and 003, R-12 tasks 002, 003 and 004'
    - 'IMP-1 is task-002; IMP-2 is task-003; IMP-3 is spread by test file over tasks 001, 002 and 003; IMP-4 is split: the create-form test (technology-editor-types-create.test.js line 167) in task-002 and the tree test (technology-editor-types-tree.test.js line 65) in task-003; IMP-5 is task-004'
    - 'ASM-2 and ASM-3 (rename, delete and move need no code) are proved first by task-001 on the unchanged code, as DEC-3 says; the Verification Plan carries the commands and the git diffs of the TDD section Observability and Verification'
  gaps:
    - id: gap-001
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln), so R-1 to R-12 are the TDD labels of wave clauses, not requirements reviewed by a product owner'
      impact: 'low'
      recommendation: 'The plan cites the TDD IDs and the wave clauses; the acceptance criteria are the criteria 4 and 5 of phase P2 of the wave'
    - id: gap-002
      type: 'ambiguity'
      description: 'Review finding F2 of the TDD: DEC-1 does not say whether the Type row shows on the create form of a workspace that declares no type; renderCreateTypeRowHtml draws the row whatever is declared, so the application create forms gain an empty input everywhere, against R-11 read as show as before'
      impact: 'low'
      recommendation: 'Decide as run 0236 did for technology: the row shows, with no list and no hint (CON-3), and a blank value writes no key; task-002 pins it by a test on the twin, and task-004 reads the e2e spec edit-and-save.spec.js, which creates a child by the ids create-id-input and create-name-input and is not affected by an added row. The TDD itself was corrected by Stage 9 (DEC-1 states the row on every application create form)'
    - id: gap-003
      type: 'ambiguity'
      description: 'Review finding F3 of the TDD: ASM-1 lists left-panel.js lines 151, 174, 233, 259, 262 and leaves out 261, which DEC-4 and IMP-2 change; line 262 already passes true for the technology tree'
      impact: 'low'
      recommendation: 'task-003 edits the typed look at 151 and the calls at 174, 233, 259 and 261 (five edits), leaves 262 and the Maps trees as they are, and reads the grep of sortedForNav before and after'
    - id: gap-004
      type: 'risk'
      description: 'ASM-2 and ASM-3 are assumptions read in the sources, not yet proved; a failing rename, delete or move test would add a fix in application/ that the TDD does not size'
      impact: 'medium'
      recommendation: 'task-001 runs first, on the unchanged code; a red test there is reported with its cause and the fix is added inside application/ in the same task, with the escalation rule naming it'
    - id: gap-005
      type: 'ambiguity'
      description: 'The TDD Reliability section asks to measure a draw of the application tree of the Brightcart sample before and after; the only timing command of the repository, npm run test:timing, times the kernel quiet and apply_patches calls and not a tree draw, so no existing command measures it'
      impact: 'low'
      recommendation: 'task-003 times the draw with a throwaway script written in the scratchpad, never in the repository (load the Brightcart sample the way a node test does, call the tree draw of the left panel a fixed number of times before the edit and again after it), compares two numbers, and builds the rank map once per call only if the draw is slower by more than 10 percent; the two numbers go in the progress log'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'The baseline on the unchanged code: move, rename and delete of a typed application node on the fixture of run 0237, and the helper that reads its files'
      depends_on: []
      produces:
        - 'src/test/javascript/viewpoint-kernel/typed-fixture-files.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 75
    - id: task-002
      status: 'done'
      title: 'The create path: the Type row for the application layer, the held check in the create commits, and the create tests'
      depends_on: [task-001]
      produces:
        - 'src/main/editor/presentation/element-form.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-003
      status: 'done'
      title: 'The left tree: the typed look and the declared order for application rows, the Maps trees unchanged, and the tree tests'
      depends_on: [task-002]
      produces:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-004
      status: 'done'
      title: 'The folder notes, and the read-only checks of the names lists, the layers, the model of ArchiCode and the e2e spec'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 85
  edges:
    - from: task-001
      to: task-002
      reason: 'the baseline is written and green on the unchanged code before any edit (ASM-2, ASM-3), and the helper it writes is read by the create tests; each task runs a build that writes target/editor-webapp, so two tasks never run at once'
    - from: task-002
      to: task-003
      reason: 'the tree tests create typed application nodes through the create path of task-002 in at least one case, and the same build resource; task-003 also reads the red tests that the plan names after the three gates are lifted (ASM-5)'
    - from: task-003
      to: task-004
      reason: 'the notes describe the final code of tasks 002 and 003'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'The baseline on the unchanged code: move, rename and delete of a typed application node on the fixture of run 0237, and the helper that reads its files'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-3'
          - 'R-4'
          - 'R-9'
        tdd:
          - 'ASM-2'
          - 'ASM-3'
          - 'DEC-3'
          - 'FLOW-2'
          - 'FLOW-3'
          - 'IF-2'
          - 'IF-4'
          - 'CON-7'
          - 'IMP-3'
      outputs:
        - 'src/test/javascript/viewpoint-kernel/typed-fixture-files.js (new, not a *.test.js file): a function that reads the files of a folder of src/test/resources/application-typed (typed, twin, and the deep manifests through typed-deep.archicode.yaml) for startPage with only: files; the existing tests keep their own filesOf copies'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types.test.js (new): on the typed fixture, a move of shop.catalog.pricing (type service) under shop.billing (type domain, holds service) offered and done by the inline route and by the paste route between files, and by the header route for a manifest of its own (the container engine of manifests-deep), the moved block keeping type: service and the applications of prod.cluster.search-vm and the relationships that name it rewritten; a move of shop.catalog.pricing under shop.catalog.search (type service, holds module and actor) listed with the sentence of node-type-cases.json and offering no button; the top level refused by kind, the inside-itself, same-parent and taken-id sentences unchanged; a rename of shop.catalog.search to shop.catalog.lookup that keeps type: service and rewrites the descendants index and robot, the relationship that names shop.catalog.search.index, the applications of prod.cluster.search-vm and the relationship of customer; a delete of shop.catalog.search whose confirm dialog lists the subtree and the dangling relationships and applications and leaves nothing dangling after the confirm; once on the twin, with the same assertions minus the type and the sentence; every refused sentence compared with the one of node-type-cases.json for the same input, never copied'
        - 'The tests are green on the unchanged code. If one fails, it is ASM-2 or ASM-3 failing: say so in the result with the cause and add the fix inside src/main/editor/application/ in this task (TDD DEC-3 and RISK-4)'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/removed-node-applications.test.js'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/typed-fixture-files.js src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
      risk: 'low'
      confidence: 75
      human_review: 'none'
      escalation_triggers:
        - 'A move, rename or delete test is red on the unchanged code (ASM-2 or ASM-3 is false): the run then grows by a fix in application/'
        - 'A fixture of src/test/resources/application-typed would have to change (CON-7)'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The create path: the Type row for the application layer, the held check in the create commits, and the create tests'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-9'
          - 'R-10'
          - 'R-12'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'IMP-1'
          - 'IMP-4'
          - 'CTR-1'
          - 'CTR-2'
          - 'IF-1'
          - 'FLOW-1'
          - 'ASM-1'
          - 'ASM-4'
          - 'ASM-5'
          - 'CON-1'
          - 'CON-3'
      outputs:
        - 'src/main/editor/presentation/element-form.js: typeFieldShownFor(category) answers true for technology and application, its doc comment says so; renderCreateTypeRowHtml is not edited'
        - 'src/main/editor/application/commit-pipeline.js: createdTypeProblem loses its category !== technology condition (it keeps no holder returns null), its name stays, its doc comment says node instead of node of the technology layer; the callers and the refusal shapes are not edited'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js (new): child create under shop.catalog.search of kind component, id ranker, Type module, the block {kind, id, type} written after kind and id; the same by the top-level route with a parent (a system attached under a solution) and by the route that carries header.parent when the fixture reaches it; Type partition under service refused with { ok: false, field: type } and the sentence of node-type-cases.json, nothing written (dirtyReferences and manifestFiles equal before and after); blank Type under service refused as component; a container of type service under shop.catalog.search refused by the type rule; Type anything under shop created with the hint not declared in settings.node-types (ASM-4: the hint of the form is the only telling in a workspace with no plateau layers); the twin and a workspace that declares nothing: the row is drawn with no list and no hint, a blank value writes the block of today (F2 of the review); a type with a quote and a colon written and read back; the saved YAML loaded in the page again gives the same tree (CTR-1)'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js: the assertion of line 167 (doesNotMatch of create-type-input for the application form) becomes a match with its reason in the test title; no test is deleted'
        - 'Before editing the two sources, run the existing node tests of the create and form area unchanged and read the red ones after the two edits (ASM-5): the only test that goes red for the create path is the one of line 167; any other red test is moved with its reason in this task, never deleted'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/application-editor-types.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/element-form.js src/main/editor/application/commit-pipeline.js src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'A test other than the one of line 167 goes red for a workspace that declares no type: a branch is not silent there (CON-3)'
        - 'The refusal sentence of the page differs from the one of node-type-cases.json'
        - 'The change needs a new top-level function, a new name in names.json or a change of layers.json'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The left tree: the typed look and the declared order for application rows, the Maps trees unchanged, and the tree tests'
      source_requirements:
        prd:
          - 'R-5'
          - 'R-10'
          - 'R-11'
          - 'R-12'
        tdd:
          - 'DEC-4'
          - 'IMP-2'
          - 'IMP-4'
          - 'IF-3'
          - 'ASM-5'
          - 'ASM-6'
          - 'RISK-1'
          - 'RISK-2'
          - 'RISK-3'
      outputs:
        - 'src/main/editor/presentation/left-panel.js: renderTreeNodeHtml takes the typed look for any row that has a type string (the record.layer === technology condition goes, line 151); the calls of sortedForNav at lines 174, 233, 259 and 261 pass true (262 already does); a row with no type keeps kindAbbreviation and its tooltip; the trees of the Maps (diagram-page.js) are not edited'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js (new): on the typed fixture the rows say the first three letters of the label of their type (BUS, SER, MOD for domain, service, module) with the label and the kind in the tooltip, the siblings of a kind follow the declared order then the name, a built-in kind still comes before by NAV_KIND_ORDER, an untyped row and an untyped sibling beside typed ones keep their kind letters and sort last in their kind, a type that is a built-in word that no declaration names draws the built-in label (ASM-6), the twin has the rows and order of today, the keyboard order of the application tree equals the drawn order (RISK-2), and the trees of the Maps keep kindAbbreviation and the order by kind'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js: the test of line 65 (the application rows of a typed workspace say their kind) becomes: a typed application row says the letters of its type and the label and the kind in its tooltip, an untyped one says its kind, with its reason in the test title; no test is deleted'
        - 'Read the red tests after the five edits before moving any (RISK-1): every test that reads SYS, CON or a kind tooltip on an application row of a workspace that has a type is moved with its reason in this task; a test of a workspace that declares no type must pass unchanged'
        - 'The timing check of the TDD Reliability section: time the draw of the application tree of the Brightcart sample before and after the edit with a throwaway script in the scratchpad (npm run test:timing measures the kernel, not a tree draw), write the two numbers in the result, and build the rank map once per sortedForNav call in declaredTypeRank only if the draw is more than 10 percent slower'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'grep -n "sortedForNav" src/main/editor/presentation/left-panel.js src/main/editor/presentation/diagram-page.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/left-panel.js src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'A test of a workspace that declares no type goes red: a branch is not silent there (CON-3, DEC-4)'
        - 'A Map test of kindAbbreviation goes red: the Maps trees must not change (DEF-2)'
        - 'The keyboard order and the drawn order differ'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The folder notes, and the read-only checks of the names lists, the layers, the model of ArchiCode and the e2e spec'
      source_requirements:
        prd:
          - 'R-6'
          - 'R-7'
          - 'R-12'
        tdd:
          - 'IMP-5'
          - 'CON-2'
          - 'CON-5'
          - 'CTR-3'
          - 'Canonical Impact'
      outputs:
        - 'src/main/editor/CLAUDE.md: the line on model/node-types.js says In the left tree of both layers where it said of the technology layer, and the Type row and the held check for both layers'
        - 'src/main/editor/presentation/CLAUDE.md: the section on the type of a technology node becomes The type of a node: its title, the line that says the application layer has no Type row, and the lines that say the left tree of the technology layer, state what is true now'
        - 'src/main/editor/application/CLAUDE.md: the line A new technology node with a type is refused becomes A new node with a type is refused'
        - 'Read-only confirmations with their result in the task output: names.json and layers.json unchanged (npm run editor:check is the Stage 11 command; the layers check runs here), docs/architecture and src/test/javascript/architecture/impact-questions.json unchanged and ArchitectureDriftTest and ArchitectureImpactTest green, a grep that no spec of src/test/e2e reads a tree row of a typed application node and that edit-and-save.spec.js reads the create form by the ids create-id-input and create-name-input only, a wc -l that no editor part passes 1600 lines (CON-5)'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/editor/CLAUDE.md src/main/editor/presentation/CLAUDE.md src/main/editor/application/CLAUDE.md'
        - 'git diff --stat -- docs/architecture src/test/javascript/architecture/impact-questions.json src/main/editor/names.json src/main/editor/layers.json src/main/editor/core/read-schema.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest,EditorReadSchemaTest'
        - 'npx prettier --check src/main/editor/CLAUDE.md src/main/editor/presentation/CLAUDE.md src/main/editor/application/CLAUDE.md'
      risk: 'low'
      confidence: 85
      human_review: 'none'
      escalation_triggers:
        - 'ArchitectureDriftTest, ArchitectureImpactTest or EditorReadSchemaTest fails'
        - 'names.json or layers.json shows a change: a new top-level function crept in (CON-2)'
      delegation_tier: 'cheap'
      results: 'tier cheap, model haiku, effort high, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups: []
```

No two tasks run at once. Every task runs `npm run editor:build`, which rewrites `target/editor-webapp`, and tasks 002 and 003 edit parts of the same page that the next task reads; the four tasks are a chain, as the edges of section 3 say.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates: []
```

No human gate is required: no task is critical, none touches authentication, data deletion in production, a migration or a release. The two `review_after` tasks (task-002, task-003) change shared components of the page and are read by the independent verifier and by the Stage 11 commands. This run operates under the autonomy override of complete-run (the stages run without a stop between documents); here no task is `human_required` or `review_before`, so the override changes nothing in this plan, and a future reader finds no unexplained skipped stop.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'low'
      rationale: 'Tests only on the unchanged code; the one real risk, ASM-2 or ASM-3 being false, shows as a red test before any edit and is escalated'
    - id: task-002
      risk: 'medium'
      rationale: 'Two gates of a shared create path change; every new branch begins with the workspace declares a type or the record has a type, so a workspace with no type stays silent, but the Type row is drawn on every application create form (gap-002)'
    - id: task-003
      risk: 'medium'
      rationale: 'The left tree is read by many tests; a test that reads SYS, CON or a kind tooltip on an application row of a typed workspace goes red (RISK-1), and the keyboard order must follow the drawn order (RISK-2)'
    - id: task-004
      risk: 'low'
      rationale: 'Notes and read-only checks'
  by_area:
    - area: 'ui'
      risk: 'medium'
      rationale: 'The page changes in three places, the Type row, the held refusal and the row look and order; all are driven by a declaration in settings.node-types, which a workspace of built-in kinds does not have'
    - area: 'data'
      risk: 'low'
      rationale: 'A block written by the page gains an optional key type; blank writes none, and the key is read by Element.type since run 0234'
    - area: 'api'
      risk: 'low'
      rationale: 'READ_SCHEMA, the shared cases files, Java and the kernel are not changed (CTR-3)'
    - area: 'docs'
      risk: 'low'
      rationale: 'Three folder notes, no history in them'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 75
      rationale: 'The fixture and the functions are read in the TDD, but the routes of the move test (paste between files, header for a manifest of its own) and the exact fixture ids are met only while writing the test'
    - id: task-002
      score: 80
      rationale: 'The edit is two lines; the confidence is in the length of the test list and in ASM-4, the hint being the only telling of an undeclared word'
    - id: task-003
      score: 80
      rationale: 'The edit is five lines; the risk is the red tests of RISK-1, which the plan reads before moving them'
    - id: task-004
      score: 85
      rationale: 'Sentences to correct in three notes, and read-only commands'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Test Generation Agent'
      objective: 'Write the helper that reads the files of a folder of the typed application fixture and the node test that moves, renames and deletes a typed application node, green on the unchanged code'
      context:
        prd_excerpts:
          - 'R-2: rename keeps type and rewrites descendants, relationships and applications; R-3: move keeps type and is refused by type with the sentence of the command line; R-4: delete lists the subtree and the dangling references'
        tdd_excerpts:
          - 'ASM-2, ASM-3, DEC-3, FLOW-2, FLOW-3, IF-2, IF-4, CON-7, IMP-3; the fixture of run 0237 under src/test/resources/application-typed (typed, twin, manifests-deep read through typed-deep.archicode.yaml)'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/typed-fixture-files.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
      acceptance_criteria:
        - 'The moves by the routes the fixture reaches keep type and rewrite the applications and relationships; the refusal under shop.catalog.search carries the sentence of node-type-cases.json and offers no button'
        - 'The rename keeps type: service and rewrites the descendants, the relationship, the applications and the relationship of customer'
        - 'The delete lists the subtree and the dangling references and leaves nothing dangling'
        - 'The tests are green on the unchanged code, or the failure is reported with its cause and the fix is added in application/'
        - 'No file of src/test/resources/application-typed is edited and no existing test keeps a copy of the new helper'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js src/test/javascript/viewpoint-kernel/application-typed-nodes.test.js src/test/javascript/viewpoint-kernel/removed-node-applications.test.js'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/typed-fixture-files.js src/test/javascript/viewpoint-kernel/application-editor-types.test.js'
      escalation_triggers:
        - 'A move, rename or delete test is red on the unchanged code'
        - 'A fixture of run 0237 would have to change'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Frontend Implementation Agent'
      objective: 'Show the Type row on the application create forms and judge the held type in the create commits of that layer, with the create tests and the move of the first test that pinned the old state'
      context:
        prd_excerpts:
          - 'R-1: the editor creates a node of a free type in the application layer; R-9: the sentence is the one of NodeTypes.java; R-10: a workspace that declares no type is checked for nothing'
        tdd_excerpts:
          - 'DEC-1, DEC-2, IMP-1, IMP-4, CTR-1, CTR-2, IF-1, FLOW-1, ASM-1, ASM-4, ASM-5, CON-1, CON-3; the review finding F2 (the row shows on every application create form, with no list and no hint when nothing is declared)'
      likely_files:
        - 'src/main/editor/presentation/element-form.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      acceptance_criteria:
        - 'typeFieldShownFor answers true for technology and application; createdTypeProblem has no layer condition; renderCreateTypeRowHtml, events.js and the writers are not edited'
        - 'A child and a top-level node are written with type after kind and id; a type the holder does not hold is refused with the sentence of the cases file and nothing is written; a blank Type and a workspace that declares nothing write the block of today and draw no list and no hint'
        - 'The assertion of line 167 of technology-editor-types-create.test.js moved with its reason, and no other test of the area was edited unless it was red for the reason named in the task'
        - 'No new top-level function, no change of names.json or layers.json'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/application-editor-types.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/element-form.js src/main/editor/application/commit-pipeline.js src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      escalation_triggers:
        - 'A test of a workspace that declares no type goes red'
        - 'The page sentence differs from the cases file'
        - 'A new top-level name is needed'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Give application rows the typed look and the declared order in the left tree, leave the Maps trees alone, and move the second test that pinned the old state'
      context:
        prd_excerpts:
          - 'R-5: the order of the navigation follows the declared types; R-10 and R-11: a workspace that declares no type, and a row with no type, show as before'
        tdd_excerpts:
          - 'DEC-4, IMP-2, IMP-4, IF-3, ASM-5, ASM-6, RISK-1, RISK-2, RISK-3; the review finding F3 (six call sites, line 262 already passes true)'
      likely_files:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      acceptance_criteria:
        - 'A typed application row says the first three letters of its type label, with the label and the kind in its tooltip; an untyped row keeps kindAbbreviation and its tooltip'
        - 'The siblings of a kind follow the declared order then the name, a type not declared last, kinds still first; the keyboard order equals the drawn order'
        - 'diagram-page.js is not edited and the trees of the Maps keep their abbreviations and their order'
        - 'The test of line 65 of technology-editor-types-tree.test.js moved with its reason, and each other red test was read first and moved with its reason, none deleted'
        - 'The timing numbers are in the result and the rank map is built once per call only if the draw is more than 10 percent slower'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/application-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'grep -n "sortedForNav" src/main/editor/presentation/left-panel.js src/main/editor/presentation/diagram-page.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/left-panel.js src/test/javascript/viewpoint-kernel/application-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      escalation_triggers:
        - 'A test of a workspace that declares no type goes red'
        - 'A Map test of kindAbbreviation goes red'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-004
      agent_role: 'Documentation Agent'
      objective: 'Write what is true now in the three folder notes and confirm by reading and by the read-only tests that the names lists, the layers, the model of ArchiCode and the e2e specs need no change'
      context:
        prd_excerpts:
          - 'R-12: the notes say the page writes and shows the type for both layers; R-7: EditorReadSchemaTest passes with nothing changed'
        tdd_excerpts:
          - 'IMP-5, CON-2, CON-5, CTR-3, Canonical Impact (None); the note on the e2e suite in Observability and Verification and the review finding F2 about edit-and-save.spec.js'
      likely_files:
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
      acceptance_criteria:
        - 'The three notes state the Type row, the held check and the typed left tree for both layers, with no wave, run, issue or date'
        - 'docs/architecture, impact-questions.json, names.json, layers.json and read-schema.js are unchanged and the three Java tests pass'
        - 'No e2e spec reads a tree row of a typed application node, and no editor part passes 1600 lines'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/editor/CLAUDE.md src/main/editor/presentation/CLAUDE.md src/main/editor/application/CLAUDE.md'
        - 'git diff --stat -- docs/architecture src/test/javascript/architecture/impact-questions.json src/main/editor/names.json src/main/editor/layers.json src/main/editor/core/read-schema.js'
        - 'export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem; ./mvnw -q test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest,EditorReadSchemaTest'
        - 'npx prettier --check src/main/editor/CLAUDE.md src/main/editor/presentation/CLAUDE.md src/main/editor/application/CLAUDE.md'
      escalation_triggers:
        - 'One of the three Java tests fails'
        - 'names.json or layers.json shows a change'
      suggested_subagent_type: 'Explore'
      suggested_model: 'haiku'
      suggested_effort: 'low'
```

## 10. Verification Plan

```yaml
verification_plan:
  checks:
    - task_id: task-001
      methods:
        - 'node test of move, rename and delete on the typed fixture and its twin, on the unchanged code'
        - 'the existing move and removed-applications tests'
      success_criteria:
        - 'A typed application node moves by each route with its type, is refused by type with the sentence of the cases file, is renamed and deleted with every reference rewritten or listed, and ASM-2 and ASM-3 are proved or the fix is in application/'
    - task_id: task-002
      methods:
        - 'node tests of the create form and commits for the application layer, the technology create tests, node-types.test.js'
        - 'check-editor layers'
      success_criteria:
        - 'The Type row shows for both layers, a held refusal writes nothing and carries the sentence of the cases file, a blank Type and a workspace with no type write the block of today'
    - task_id: task-003
      methods:
        - 'node tests of the left tree for both layers'
        - 'grep of sortedForNav in the left panel and the Map page'
      success_criteria:
        - 'A typed application row shows the letters and the tooltip of its type, siblings follow the declared order, the Maps trees are unchanged, an untyped row and a workspace with no type show as before, and the draw is not slower by more than 10 percent'
    - task_id: task-004
      methods:
        - 'grep of the notes for history, git diff of the files that must not change'
        - 'ArchitectureDriftTest, ArchitectureImpactTest, EditorReadSchemaTest'
      success_criteria:
        - 'The notes carry no history; the model, the names lists, the layers and READ_SCHEMA are unchanged and their tests pass'
    - task_id: run
      methods:
        - 'once at Stage 11, from the repository root, with JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem for Maven: npm run test:unit; npm run test:coverage; npm run editor:check; npm run format:check; npm run lint; ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false'
        - 'scripts/byte-identity.sh, then git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt printing nothing'
        - 'git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json shows no number lower than before'
        - 'grep -n "type" src/test/e2e/edit-and-save.spec.js read to confirm that the e2e suite, not run by this run, needs no change'
      success_criteria:
        - 'Every command exits 0, the two exceptions files and the coverage floor are unchanged, EditorReadSchemaTest and NodeTypeCasesTest pass untouched; the e2e suite is not run by this run (it drives the jar); the test of npm run test:unit that compares the page with HEAD fails while the working tree is uncommitted, which is the commit step outside the plan; a Map page and the Type row in a real browser are not proved by any command and the hand-off says so'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'A move, rename or delete test of task-001 is red on the unchanged code'
      action: 'Do not weaken the test. Report the cause, add the smallest fix inside src/main/editor/application/ in task-001 and say so in the progress log (TDD DEC-3, RISK-4); if the fix needs a change of Java, of the kernel or of READ_SCHEMA, stop and report: out of scope'
    - condition: 'A test of a workspace that declares no type goes red after task-002 or task-003'
      action: 'A branch is not silent there (CON-3): fix the branch so that it begins with the record has a type or the workspace declares a type; never move a test of a workspace with no type'
    - condition: 'A task needs a change of Java, of the Rust kernel, of CONTRACT_VERSION, of READ_SCHEMA, of a shared cases file, of a manifest key or of the trees of the Maps'
      action: 'Stop and report: all are out of scope of this run (TDD Non-Goals, DEF-2, CON-2)'
    - condition: 'The page needs a new top-level function, a new name in names.json or a change of layers.json'
      action: 'Stop and report: the design is lifting two gates and three call sites, no new function is planned (CON-2, CTR-3)'
    - condition: 'scripts/byte-identity.sh finds an output that moves, or the coverage floor would fall'
      action: 'Stop. Do not add an exception to the exceptions files and do not lower the floor; cover the touched function with a test or withdraw the edit, and report it (wave first non-goal, CON-4, CON-6)'
    - condition: 'A test other than the two named in IMP-4 and the ones read in task-002 and task-003 goes red for a workspace that declares types'
      action: 'Read it as a pinned behaviour of the old state; move it with its reason in the task that owns it, never delete it (RISK-1)'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run (rustup missing, JDK 25 missing)'
      action: 'Log it as a finding in the prg, report the check as not run, and continue with the tasks that do not depend on it'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'done'
  recommendation: 'proceed'
  autonomy_level: 'high'
  total_tasks: 4
  autonomous_tasks: 2
  review_before_tasks: 0
  review_after_tasks: 2
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
  parallel_groups: []
  required_human_gates: []
  highest_risk_tasks:
    - task-002
    - task-003
  lowest_confidence_tasks:
    - task-001
    - task-002
    - task-003
  next_action: 'Run task-001: write the helper that reads the files of a folder of the typed application fixture and the node test that moves, renames and deletes a typed application node, and run it on the unchanged code'
  criteria:
    - 'The create form of the application layer has a Type row and the create commits judge the held type with the sentence of the cases file, writing the block of today for a blank Type or a workspace that declares no type'
    - 'Node tests move, rename and delete a typed application node with its type kept and every reference rewritten or listed'
    - 'The left tree of the application layer says the type of a typed row and orders the siblings of a kind by the declared types; the Maps trees, untyped rows and workspaces with no type show as before'
    - 'The two tests that pinned the old state moved with their reason and none was deleted'
    - 'The folder notes state what is true now with no history'
    - 'The Verification Plan commands pass at Stage 11 with the coverage floor and the exceptions files unchanged'
  untouchable:
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
    - 'src/test/resources/application-typed/**'
    - 'src/test/resources/technology-typed/**'
    - 'src/test/resources/node-types/**'
    - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
    - 'src/test/javascript/viewpoint-kernel/node-type-look-cases.json'
    - 'src/test/javascript/architecture/impact-questions.json'
```
