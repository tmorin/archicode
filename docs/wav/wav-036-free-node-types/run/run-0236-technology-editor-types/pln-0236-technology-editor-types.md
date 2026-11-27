---
title: Execution Plan — Free node types on the page Environments
status: completed
date: 2026-11-26
related:
  - docs/wav/wav-036-free-node-types/run/run-0236-technology-editor-types/tdd-0236-technology-editor-types.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - docs/wav/wav-036-free-node-types/wbc-036-free-node-types.md
type: pln
run: 0236
wave: 036
---

# Execution Plan: Free node types on the page Environments

Profile TDD+pln: there is no PRD, so R-1 to R-11 are the IDs the TDD labels (section "PRD Traceability"), taken from the clauses of the wave manifest. The TDD is the design (DEC-1 to DEC-5, IMP-1 to IMP-6, CTR-1 to CTR-3, IF-1 to IF-4, FLOW-1 to FLOW-3; its three questions are resolved). The plan commits nothing: the commit is a human step outside it. This is a change of the editor sources and of node tests only: no Java, no kernel, no `READ_SCHEMA`, so no task runs Maven.

Autonomy: no task is `human_required`, none has `risk: critical` or `human_review: required`, so none stops for a human whether or not the launch carries the autonomy override of this run (an autonomous run of `complete-run` executes the `review_before` and `human_required` tasks without a stop; here there are none, and an override, if the launch carries one, is logged in the run's progress log). The tasks that change a shared component of the page (the rule, the create form and its commits, the Move dialog) are `review_after`.

Tests by zone: a task lists only fast checks (the node test file it writes, the existing node tests of the area it touches, a Prettier check of the files it changes, `node scripts/check-editor.mjs --layers`). Each node check starts with `npm run editor:build` (it needs rustup), because the node suite reads `target/editor-webapp` and a `node --test` run does not go through a `pre` script. Because every task rewrites `target/editor-webapp` by that build, the six tasks are a chain, not parallel (the edges say so). The whole suites (`npm run test:unit`, `npm run test:coverage`, `npm run editor:check`, `npm run format:check`, `npm run lint`, `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`) and `scripts/byte-identity.sh` belong to the Verification Plan and run once at Stage 11 or in the wave's phase gate; no task lists them.

The TDD names one new test file, `technology-editor-types.test.js`. This plan splits it by task, so that no two tasks edit the same test file: task-001 writes `technology-editor-types.test.js` (baseline, rename, delete), tasks 003, 004 and 005 write `technology-editor-types-create.test.js`, `technology-editor-types-move.test.js` and `technology-editor-types-tree.test.js`. The set of four files is the TDD's IMP-5.

## 1. Executive Summary

```yaml
summary:
  status: 'done'
  product_goal: 'on the page Environments the author creates a node of a free type under any node or environment, renames it, moves it and deletes it; the page refuses a type the new holder does not hold with the sentence the command line says on load; the trees say the type of a row and order rows by the declared types; a workspace that declares no type keeps today rows, order and saved blocks'
  technical_approach: 'Pin the baseline first (the fixture of run 0235 read by the page, rename and delete by tests, the existing dialog and form tests run unchanged), then add one rule to model/node-types.js (nodeTypeHeldProblem, typesHeldBy, declaredTypeRank, typeAbbreviation) that nodeTypeProblemsOf also calls, then the Type field and its refusal in the create forms and commits, then the type check in the Move dialog, then the tree rows and their order, then the folder notes and the names lists'
  total_tasks: 6
  parallel_groups: 0
  high_risk_tasks: 0
  human_review_gates: 0
  autonomy_level: 'high'
  recommendation: 'proceed'
  criteria:
    - 'The page creates a technology node with a type (FLOW-1), writes type right after id, and refuses a type the holder does not hold with the sentence of nodeTypeProblemsOf without the place, writing nothing (R-2, R-7, R-8)'
    - 'A node test renames a node of a free type and deletes it on the fixture of run 0235, the type surviving the rename and nothing dangling after the delete (R-3, R-5)'
    - 'The Move dialog lists a parent that does not hold the type of the moved node with the same sentence, and the moved block keeps its type by every route the fixture reaches (R-4)'
    - 'A tree row of a typed node shows the first three letters of its type label with a tooltip, and rows are ordered by kind, then declared type, then name; a workspace that declares no type has the rows and the order it has today (R-1, R-11)'
    - 'nodeTypeProblemsOf gives the same output as before (node-type-cases.json and layer-checks-cases.json pass unchanged), and EditorReadSchemaTest has nothing new to compare (R-6, R-10)'
    - 'The folder notes say what is true now, with no wave, run or date'
    - 'The commands of the Verification Plan pass at Stage 11, scripts/byte-identity.sh is green and the exceptions files and the coverage floor are unchanged (R-9)'
```

## 2. PRD/TDD Consistency Assessment

```yaml
consistency_assessment:
  aligned_items:
    - 'R-1 to R-11 are the clauses of the wave manifest that the TDD labels; each maps to a DEC of the TDD and to a task below: R-1 task-001 and task-005, R-2 task-003, R-3 and R-5 task-001, R-4 task-004, R-6 and R-9 the Verification Plan, R-7 and R-8 tasks 002 to 004, R-10 task-002, R-11 tasks 002, 003 and 005'
    - 'IMP-1 is task-002; IMP-2 is task-003; IMP-3 is task-004; IMP-4 is task-005; IMP-5 is spread by test file over tasks 001 to 005 (the node-types.test.js lines in task-002); IMP-6 is task-006 for the notes and the task that adds a top-level name for names.json'
    - 'The Verification Plan carries the commands and the two git diffs of the TDD section Observability and Verification'
  gaps:
    - id: gap-001
      type: 'missing_requirement'
      description: 'No PRD exists (profile TDD+pln), so the IDs R-1 to R-11 are the TDD labels of wave clauses, not requirements reviewed by a product owner'
      impact: 'low'
      recommendation: 'The plan cites the TDD IDs and the wave clauses; the acceptance criteria are the criteria of the wave, phase P1, criterion 7'
    - id: gap-002
      type: 'ambiguity'
      description: 'CTR-2 says the first task confirms the cases file has a case for the sentence without a place; every case of node-type-cases.json carries the place (in `file`)'
      impact: 'low'
      recommendation: 'Checked at Stage 9: NodeTypes.java where(file) returns the empty string for a null file, so Java can say the sentence without a place. Task-002 builds the expected sentence of the form from a case of the file by removing the place (the text "(in `F`) " and nothing else), and adds no case, since Java is not changed in this run'
    - id: gap-003
      type: 'ambiguity'
      description: 'ASM-4 (the "not declared" warning is not told after an edit in a workspace with no plateau layers) is read in the code but still to be proved'
      impact: 'low'
      recommendation: 'Task-003 pins it by a test; the inline hint of the form stays either way (Q-2), and DEF-2 holds the panel warning'
    - id: gap-004
      type: 'ambiguity'
      description: 'The look of the Type row and its hint is not decided by the TDD beyond its content'
      impact: 'low'
      recommendation: 'Task-003 reuses the existing form row classes and adds no CSS unless a class is missing; the hand-off says the form was not looked at in a browser'
    - id: gap-005
      type: 'risk'
      description: 'The wave gate lists the e2e suite and the coverage floor; this run does not run the e2e suite (no spec reads a tree row of a typed node) and the floor is checked by a git diff only'
      impact: 'low'
      recommendation: 'Task-006 confirms by grep that no spec under src/test/e2e reads a tree row of a typed node; the Verification Plan runs the diff of the floor'
    - id: gap-006
      type: 'inconsistency'
      description: 'Stage 9: the TDD (DEC-2, RISK-4) says the fixture and the manual write type right after id; the fixture src/test/resources/technology-typed/typed/manifests/prod.yaml writes kind, id, name, type, and the manual has no example'
      impact: 'low'
      recommendation: 'Settled in the TDD and here: the page writes type right after kind and id ({ kind, id, type, name, description } for a child; { id, type, name, description } for the content of a header-routed manifest, where kind is in the header), the test pins that order, and the fixture order is not a contract (a saved block is read by key, never by position)'
    - id: gap-007
      type: 'inconsistency'
      description: 'Stage 9: the TDD says the order and the abbreviations of the application tree and the Map trees do not change (Non-Goals, DEC-5), but sortedForNav is called by the application tree and by the Map tree (presentation/diagram-page.js), and renderTreeNodeHtml draws rows of both layers; a rank and a letter rule written inside them would change both'
      impact: 'medium'
      recommendation: 'Task-005 gates the new rank and letters on the technology layer of the left tree: sortedForNav takes a second parameter byDeclaredType (default false), the calls of renderTreeNodeHtml and of the technology root list pass true only for records of the technology layer, and the calls of diagram-page.js are not edited; renderTreeNodeHtml writes the type letters only when record.layer is technology and the record has a type. A test pins the application tree rows and the Map tree order as unchanged'
  blocking_gaps: []
```

## 3. Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'The baseline: the fixture of run 0235 read by the page, rename and delete of a node of a free type, the existing dialog and form tests run unchanged'
      depends_on: []
      produces:
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
      agent_role: 'Test Generation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'The type rule in model/node-types.js: nodeTypeHeldProblem extracted from nodeTypeProblemsOf, typesHeldBy, declaredTypeRank, typeAbbreviation'
      depends_on: [task-001]
      produces:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 80
    - id: task-003
      status: 'done'
      title: 'The Type field of the create forms (technology), its hint and datalist, and the refusal in the two commit functions'
      depends_on: [task-002]
      produces:
        - 'src/main/editor/presentation/element-form.js'
        - 'src/main/editor/composition/events.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-004
      status: 'done'
      title: 'The Move dialog judges the type of the moved node as well as its kind'
      depends_on: [task-003]
      produces:
        - 'src/main/editor/application/move.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'review_after'
      risk: 'medium'
      confidence: 75
    - id: task-005
      status: 'done'
      title: 'The trees: the row letters and tooltip by type, the order by the declared types'
      depends_on: [task-004]
      produces:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      agent_role: 'Frontend Implementation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 80
    - id: task-006
      status: 'done'
      title: 'The folder notes and the names lists'
      depends_on: [task-005]
      produces:
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
        - 'src/main/editor/names.json'
      agent_role: 'Documentation Agent'
      autonomy: 'autonomous'
      risk: 'low'
      confidence: 85
  edges:
    - from: task-001
      to: task-002
      reason: 'the baseline is written and green before any change of the page code (RISK-1, RISK-2, ASM-5)'
    - from: task-002
      to: task-003
      reason: 'the form and the commits call nodeTypeHeldProblem and typesHeldBy'
    - from: task-003
      to: task-004
      reason: 'the node suite reads target/editor-webapp that each task rebuilds, so two tasks never run at once; task-004 reuses the commit and test helpers of task-003'
    - from: task-004
      to: task-005
      reason: 'the same build resource; task-005 calls declaredTypeRank and typeAbbreviation of task-002'
    - from: task-005
      to: task-006
      reason: 'the notes describe the final code of tasks 002 to 005'
```

## 4. Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'The baseline: the fixture of run 0235 read by the page, rename and delete of a node of a free type, the existing dialog and form tests run unchanged'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-3'
          - 'R-5'
        tdd:
          - 'ASM-1'
          - 'ASM-2'
          - 'ASM-3'
          - 'ASM-5'
          - 'DEC-3'
          - 'FLOW-3'
          - 'IMP-5'
      outputs:
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types.test.js (new): opens src/test/resources/technology-typed/typed through startPage({ only: files }) and reads record.type of prod.dc.k8s (cluster) and of prod.dc.web-vm; a rename of prod.dc.k8s to prod.dc.cluster-a through the Details form and Save all changes, then the content node still has type: cluster, the descendants read prod.dc.cluster-a.web-vm and prod.dc.cluster-a.app-vm and the applications that name them follow; a delete of prod.dc.k8s with its confirm dialog listing its descendants, then the subtree and the applications that sat on it are gone and no reference dangles; the same two actions on the twin fixture (src/test/resources/technology-typed/twin) giving the same shape of result'
        - 'A refusal of the test, not a change of the code: if the rename drops type or the delete leaves a dangling reference, the task fixes application/ minimally, says so in its result, and keeps the test (ASM-2, ASM-3)'
        - 'No shipped fixture is edited: the typed and twin folders are read only'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/delete-confirmation-form.test.js src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'The rename drops the type key or a reference of the renamed subtree, or the delete leaves a dangling reference (ASM-2, ASM-3 are wrong): fix in application/ minimally and say so'
        - 'One of the four existing node tests fails before any change of the page code'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'The type rule in model/node-types.js: nodeTypeHeldProblem extracted from nodeTypeProblemsOf, typesHeldBy, declaredTypeRank, typeAbbreviation'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-4'
          - 'R-7'
          - 'R-8'
          - 'R-10'
          - 'R-11'
        tdd:
          - 'DEC-1'
          - 'DEC-5'
          - 'CTR-2'
          - 'CTR-3'
          - 'CON-1'
          - 'CON-2'
          - 'CON-3'
          - 'IMP-1'
          - 'RISK-1'
      outputs:
        - 'src/main/editor/model/node-types.js: nodeTypeHeldProblem(settings, holderReference, holderRecord, reference, type, where) returns the sentence of NodeTypes.java word for word ("the type T of R (in F) cannot be held by H of type X, which holds a, b", the place left out when where is empty) or null; null when the workspace declares no type, when the holder declares no holds, or when the holds lists the type; nodeTypeProblemsOf calls it for every element and its output does not change by a character; typesHeldBy(settings, holderRecord) returns the sorted names of holds, or null when the holder type declares none; declaredTypeRank(settings, record) is the index of the effective type among the keys of settings.nodeTypes, the count for a type that is not listed, 0 when nothing is declared; typeAbbreviation(look) is the first three letters of the label, upper case'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js: cases of the four new functions: the sentence without a place equals the sentence of a case of node-type-cases.json with its place removed, null for a workspace that declares nothing, typesHeldBy and declaredTypeRank on the fixture settings (datacentre, cluster, vm, service)'
        - 'src/main/editor/names.json: the new top-level names, written by node scripts/check-editor.mjs --write-names'
        - 'No change of Java, of node-type-cases.json, of layer-checks-cases.json or of READ_SCHEMA'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/model/node-types.js src/test/javascript/viewpoint-kernel/node-types.test.js'
      risk: 'medium'
      confidence: 80
      human_review: 'after'
      escalation_triggers:
        - 'A case of node-type-cases.json or layer-checks-cases.json changes its output after the extraction: restore it, the extraction is wrong (RISK-1)'
        - 'NodeTypes.java cannot say the sentence without a place, so the sentence of the form would not equal the command line: stop and log it as a finding'
        - 'A new function names a function of a higher layer (the check --layers fails)'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'The Type field of the create forms (technology), its hint and datalist, and the refusal in the two commit functions'
      source_requirements:
        prd:
          - 'R-2'
          - 'R-7'
          - 'R-8'
          - 'R-11'
        tdd:
          - 'DEC-2'
          - 'CTR-1'
          - 'IF-1'
          - 'FLOW-1'
          - 'ASM-4'
          - 'CON-3'
          - 'IMP-2'
          - 'RISK-4'
      outputs:
        - 'src/main/editor/presentation/element-form.js: renderCreateElementFormHtml adds the row Type after Kind when typeFieldShownFor(category) is true (technology only), a text input create-type-input with a datalist of typesHeldBy when the holder declares holds, else of every declared type, no datalist when the workspace declares no type, and an inline hint "not declared in settings.node-types" (escaped) for a word that is not declared in a workspace that declares some; the field starts blank'
        - 'src/main/editor/composition/events.js: submit-create-child and submit-create-top-level read create-type-input (trimmed) and pass type to the commit functions; the field and its error line show the refusal'
        - 'src/main/editor/application/commit-pipeline.js: commitCreateChildElement, commitCreateTopLevelElement and commitCreateTopLevelElementNow take type; they refuse with nodeTypeHeldProblem (the effective type is the type, else the kind) as { ok: false, field: type, error } before anything is written, and write type right after kind and id ({ kind, id, type, name, description } with the absent keys left out), and on the routes with header.parent (commitCreateTopLevelElementNow, where kind is in the header) as content.type right after id ({ id, type, name, description }); a top-level creation checks only when Attach under names a parent'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js (new): create db-vm2 of type vm under prod.dc.k8s, the written block and its key order, the new row selected; type service under cluster refused with the sentence of the cases file without place, manifestFiles and dirtyReferences unchanged, typed fields kept; blank type under cluster refused (effective type node); an undeclared word under a parent with no holds is created and the hint is shown; the twin and a workspace with no declared type: no hint, no datalist, the block is { kind, id, name, description } as before; a type with a quote and a colon is escaped in the form, saved and read back; the saved YAML loaded in the page gives the same tree; the top-level mode with Attach under a node'
        - 'ASM-4 pinned: the test reads what the page says after an edit that creates an undeclared type and records whether the Changes panel tells it (the hint stays either way)'
        - 'names.json updated for any new top-level name (node scripts/check-editor.mjs --write-names)'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js src/test/javascript/viewpoint-kernel/node-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/element-form.js src/main/editor/composition/events.js src/main/editor/application/commit-pipeline.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'An existing node test of the create form fails in a workspace that declares no type (ASM-5 is wrong): the new branch must be silent there'
        - 'The plateau route (header.parent) cannot carry type without a change of persistence/: stop and log it'
        - 'A file passes 1,600 lines (CON-5)'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'The Move dialog judges the type of the moved node as well as its kind'
      source_requirements:
        prd:
          - 'R-4'
          - 'R-7'
          - 'R-8'
        tdd:
          - 'DEC-4'
          - 'IF-2'
          - 'FLOW-2'
          - 'IMP-3'
      outputs:
        - 'src/main/editor/application/move.js: moveParentVerdict calls nodeTypeHeldProblem after moveKindFits for the effective type of the moved record and the candidate parent, and a problem is the reason of the verdict; the kind sentence is unchanged when the kind does not fit; the top-level target stays judged by kind; the plan of a move gets no new field'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js (new): prod.dc.db-vm (vm) moved under prod.dc.k8s (cluster holds vm) is offered and, once done, still has type: vm and the reference prod.dc.k8s.db-vm with the applications that name it rewritten, for each route of a move that the fixture reaches (header, inline, paste, extract); a service node added to the fixture files in memory is listed under prod.dc.k8s with the sentence of the cases file and offers no button for it; the top level is refused by kind as today; inside itself, same parent and taken id keep their sentences; a workspace with no declared type has the dialog it has today'
        - 'No shipped file changes: the service node is built in the test from the fixture files in memory'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/application/move.js src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
      risk: 'medium'
      confidence: 75
      human_review: 'after'
      escalation_triggers:
        - 'A route of a move drops type (the block is not moved whole): stop and log it, the fix is in the route and outside the TDD'
        - 'move-editor.test.js fails in a workspace that declares no type'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'The trees: the row letters and tooltip by type, the order by the declared types'
      source_requirements:
        prd:
          - 'R-1'
          - 'R-11'
        tdd:
          - 'DEC-5'
          - 'IF-3'
          - 'ASM-5'
          - 'RISK-2'
          - 'IMP-4'
      outputs:
        - 'src/main/editor/presentation/left-panel.js: renderTreeNodeHtml writes typeAbbreviation of nodeTypeLookOf and a tooltip "label (kind)" for a row whose record has a type, and the abbreviation and tooltip of today for a row with no type; sortedForNav(records, byDeclaredType) ranks by NAV_KIND_ORDER, then, only when byDeclaredType is true, by declaredTypeRank (computed once per call, as a Map), then by name; the type letters and the declared rank apply to records of the technology layer only (record.layer), and the calls of sortedForNav that draw the technology tree of the left panel pass true, the others (application tree, diagram-page.js, the keyboard collect lines for the application tree) pass nothing; the Map tree (renderMapScopeNodeHtml) and the application tree keep what they have, and diagram-page.js is not edited'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js (new): on the fixture the rows read DAT, KUB or the first three letters of each label as declared, with the tooltip, and the nodes of a level are ordered datacentre, cluster, vm as declared; a type that is not declared ranks last; the twin and a workspace with no declared type give NOD and the order of today; the Map tree rows and the order of its scope, and the rows and order of the application tree of a workspace that declares types, are unchanged (a record of the application layer that carries a type still reads its kind letters)'
        - 'names.json updated for any new top-level name (node scripts/check-editor.mjs --write-names)'
        - 'No test of the existing suite is edited'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/technology-map.test.js src/test/javascript/viewpoint-kernel/technology-map-shared.test.js src/test/javascript/viewpoint-kernel/technology-map-parts.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/left-panel.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      risk: 'low'
      confidence: 80
      human_review: 'none'
      escalation_triggers:
        - 'A test of the existing suite reads NOD or the kind of a row of a workspace with no type and fails (RISK-2): the new branch must begin with "this record is of the technology layer and has a type"'
        - 'The order or the rows of the application tree or of the Map tree change (gap-007): the parameter byDeclaredType is wrong'
        - 'The label of a type is shorter than three letters or empty: say what the row shows and keep it in the test'
      delegation_tier: 'standard'
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-006
      title: 'The folder notes and the names lists'
      source_requirements:
        prd:
          - 'R-9'
        tdd:
          - 'IMP-6'
          - 'CON-2'
          - 'CON-5'
          - 'Observability and Verification'
      outputs:
        - 'src/main/editor/CLAUDE.md: the paragraph on model/node-types.js says what the rule does now (the sentence shared by the load report, the create forms, the Move dialog; typesHeldBy, declaredTypeRank, typeAbbreviation) and that the Type field and the tree rows are technology only until the application layer takes them'
        - 'src/main/editor/application/CLAUDE.md and src/main/editor/presentation/CLAUDE.md: a line each where they list the create or move rules and the tree rows, only if they list them; no wave, run, issue or date in any of the three'
        - 'src/main/editor/names.json is consistent with the code: node scripts/check-editor.mjs --write-names leaves it unchanged'
        - 'Confirmation by grep that no spec under src/test/e2e reads a tree row of a typed node (the TDD says the e2e suite is not run by this run)'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/editor/CLAUDE.md src/main/editor/application/CLAUDE.md src/main/editor/presentation/CLAUDE.md'
        - '! grep -rnE "tree-node-kind" src/test/e2e'
        - 'npx prettier --check src/main/editor/names.json'
      risk: 'low'
      confidence: 85
      human_review: 'none'
      escalation_triggers:
        - 'A folder note carries history (a wave, run or date) before this task: leave it and report it, do not rewrite notes this run does not own'
        - 'An e2e spec reads a tree row of a typed node: report it, the TDD assumption is wrong'
      delegation_tier: 'cheap'
      results: 'tier cheap, model haiku, effort high, profile low-cost, passed first time, inline (leaf), independently verified'
```

## 5. Parallelization Plan

```yaml
parallelization_plan:
  groups: []
```

No two tasks run at once. Every task runs `npm run editor:build`, which rewrites `target/editor-webapp` that the node suite reads, so two parallel tasks would race on it; tasks 002, 003 and 005 also share `names.json`, tasks 003 and 004 share the test helpers, and task-006 describes the final code. The edges of the graph name that resource, not a data dependency.

## 6. Human Review Gates

```yaml
human_review_gates:
  gates: []
```

No gate: the design does not differ from the wave manifest (the TDD resolves its three questions inside the wave), no task is `critical` or `human_required`, and nothing touches authentication, data deletion by the program, a migration or a release. The `review_after` tasks (002, 003, 004) are read by the reviewer of the run at Stage 9 to 11, who checks that the output of `nodeTypeProblemsOf` did not change, that the form and the dialog say the sentence of the command line, and that every new branch is silent in a workspace that declares no type. This run operates under the autonomy override of the run when the launch carries one; no task here would stop without it.

## 7. Risk Assessment

```yaml
risk_assessment:
  by_task:
    - id: task-001
      risk: 'low'
      rationale: 'Tests only; a failure of rename or delete (ASM-2, ASM-3) is the signal the plan wants and is fixed in application/ if it appears'
    - id: task-002
      risk: 'medium'
      rationale: 'The extraction touches the function the load report and the layer checks use; one character of drift between the page and Java is a defect only the shared cases files show (RISK-1)'
    - id: task-003
      risk: 'medium'
      rationale: 'The create form and its commits are shared by every layer and the plateau routes; the key order of a written block is a visible diff'
    - id: task-004
      risk: 'medium'
      rationale: 'The Move dialog is shared and its routes rewrite references; a refusal wrongly raised hides a legal parent'
    - id: task-005
      risk: 'low'
      rationale: 'A presentation change guarded by the condition "this record has a type" and by the existing tests of a workspace with none'
    - id: task-006
      risk: 'low'
      rationale: 'Notes and a generated list'
  by_area:
    - area: 'ui'
      risk: 'medium'
      rationale: 'A new form field, a dialog verdict and tree rows; the look of the field and hint is not proved by a command'
    - area: 'api'
      risk: 'low'
      rationale: 'No Java, kernel, READ_SCHEMA or manifest key changes; the written block adds the existing key type'
    - area: 'docs'
      risk: 'low'
      rationale: 'Three folder notes with no history'
```

## 8. Confidence Assessment

```yaml
confidence_assessment:
  by_task:
    - id: task-001
      score: 80
      rationale: 'The fixture and the test helpers exist (run 0235); the rename and delete behaviour is read in the code and not yet proved'
    - id: task-002
      score: 80
      rationale: 'A bounded extraction with two shared cases files to guard it; the unknown is the sentence without a place'
    - id: task-003
      score: 75
      rationale: 'Three files and the plateau routes; the form tests use a page harness whose helpers the agent must find'
    - id: task-004
      score: 75
      rationale: 'The four routes of a move must each be reached by the fixture; some may need a built-in-memory variant'
    - id: task-005
      score: 80
      rationale: 'One file; the Map tree tests guard the unchanged part'
    - id: task-006
      score: 85
      rationale: 'Notes, with a grep as the check'
```

## 9. Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Test Generation Agent'
      objective: 'Write the baseline node test on the fixture of run 0235: record.type, rename and delete of a node of a free type, with the four existing dialog and form tests run first and unchanged'
      context:
        prd_excerpts:
          - 'R-3 and R-5: the editor renames and deletes a node of a free type, in a node test'
        tdd_excerpts:
          - 'ASM-1, ASM-2, ASM-3, ASM-5, DEC-3, FLOW-3, IMP-5'
      likely_files:
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
      acceptance_criteria:
        - 'The test passes on the unchanged page code, or the minimal fix in application/ is made and said'
        - 'The typed and twin folders are read only'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/delete-confirmation-form.test.js src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js'
        - 'npx prettier --check src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
      escalation_triggers:
        - 'The rename drops type or a reference, or the delete leaves a dangling reference'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-002
      agent_role: 'Frontend Implementation Agent'
      objective: 'Add the type rule to model/node-types.js and make nodeTypeProblemsOf call the extracted sentence builder with no change of its output'
      context:
        prd_excerpts:
          - 'R-8: the two tools say the same sentences about types; R-10: a rule that moves in Java and not in the mirror fails only in the test'
        tdd_excerpts:
          - 'DEC-1, DEC-5, CTR-2, CTR-3, CON-1, CON-2, CON-3, IMP-1, RISK-1'
      likely_files:
        - 'src/main/editor/model/node-types.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/node-types.test.js'
      acceptance_criteria:
        - 'nodeTypeProblemsOf gives the same output on every case of node-type-cases.json and layer-checks-cases.json'
        - 'The sentence without a place equals a case sentence with its place removed'
        - 'node scripts/check-editor.mjs --layers passes'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/node-types.test.js src/test/javascript/viewpoint-kernel/node-type-looks.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/model/node-types.js src/test/javascript/viewpoint-kernel/node-types.test.js'
      escalation_triggers:
        - 'A case output changes after the extraction'
        - 'The sentence cannot be said without a place in Java'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-003
      agent_role: 'Frontend Implementation Agent'
      objective: 'Add the Type field to the technology create forms and the refusal to the two commit functions, writing type right after kind and id'
      context:
        prd_excerpts:
          - 'R-2: the editor creates a node of a free type; R-7: the nesting rule is read from the declared types; R-11: a workspace that declares no type is checked for nothing'
        tdd_excerpts:
          - 'DEC-2, CTR-1, IF-1, FLOW-1, ASM-4, CON-3, IMP-2, RISK-4'
      likely_files:
        - 'src/main/editor/presentation/element-form.js'
        - 'src/main/editor/composition/events.js'
        - 'src/main/editor/application/commit-pipeline.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      acceptance_criteria:
        - 'A type the holder does not hold is refused with the command line sentence, nothing written, typed fields kept'
        - 'A blank Type in a workspace that declares no type writes the block of today'
        - 'The datalist and the hint are escaped'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/cancel-keeps-the-typed-form.test.js src/test/javascript/viewpoint-kernel/node-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/element-form.js src/main/editor/composition/events.js src/main/editor/application/commit-pipeline.js src/test/javascript/viewpoint-kernel/technology-editor-types-create.test.js'
      escalation_triggers:
        - 'An existing form test fails in a workspace with no declared type'
        - 'The plateau route cannot carry type without a change of persistence/'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-004
      agent_role: 'Frontend Implementation Agent'
      objective: 'Make moveParentVerdict refuse a parent that does not hold the type of the moved node, with the shared sentence, and pin that type survives every route of a move'
      context:
        prd_excerpts:
          - 'R-4: the editor moves a node of a free type, in a node test'
        tdd_excerpts:
          - 'DEC-4, IF-2, FLOW-2, IMP-3'
      likely_files:
        - 'src/main/editor/application/move.js'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
      acceptance_criteria:
        - 'A parent that does not hold the type is listed with the sentence and offers no button'
        - 'The moved block still has its type by each route the fixture reaches'
        - 'move-editor.test.js passes unchanged'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/move-editor.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/application/move.js src/test/javascript/viewpoint-kernel/technology-editor-types-move.test.js'
      escalation_triggers:
        - 'A route drops type'
        - 'move-editor.test.js fails in a workspace with no declared type'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'high'
    - task_id: task-005
      agent_role: 'Frontend Implementation Agent'
      objective: 'Write the type letters and tooltip on a typed technology tree row of the left panel and order its rows by kind, declared type and name, leaving the application tree and the Map tree as they are (sortedForNav takes byDeclaredType, default false)'
      context:
        prd_excerpts:
          - 'R-1: the editor shows the environments, nodes and free types on the page Environments; R-11: a workspace that declares no type keeps its rows'
        tdd_excerpts:
          - 'DEC-5, IF-3, ASM-5, RISK-2, IMP-4'
      likely_files:
        - 'src/main/editor/presentation/left-panel.js'
        - 'src/main/editor/names.json'
        - 'src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      acceptance_criteria:
        - 'A typed technology row shows the three letters of its type label with a tooltip; an untyped row, an application row and the Map tree (rows and order) are unchanged'
        - 'Nodes of one level follow the declared order'
      verification:
        - 'npm run editor:build && node --test src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js src/test/javascript/viewpoint-kernel/technology-editor-types.test.js'
        - 'node --test src/test/javascript/viewpoint-kernel/technology-map.test.js src/test/javascript/viewpoint-kernel/technology-map-shared.test.js src/test/javascript/viewpoint-kernel/technology-map-parts.test.js'
        - 'node scripts/check-editor.mjs --layers'
        - 'npx prettier --check src/main/editor/presentation/left-panel.js src/test/javascript/viewpoint-kernel/technology-editor-types-tree.test.js'
      escalation_triggers:
        - 'A test of the existing suite fails in a workspace with no type'
      suggested_subagent_type: 'general-purpose'
      suggested_model: '(default)'
      suggested_effort: 'medium'
    - task_id: task-006
      agent_role: 'Documentation Agent'
      objective: 'Write what is true now in the folder notes of the editor and confirm the names list and the e2e assumption'
      context:
        prd_excerpts:
          - 'R-9: the checks of the wave pass'
        tdd_excerpts:
          - 'IMP-6, CON-2, CON-5, Observability and Verification'
      likely_files:
        - 'src/main/editor/CLAUDE.md'
        - 'src/main/editor/application/CLAUDE.md'
        - 'src/main/editor/presentation/CLAUDE.md'
        - 'src/main/editor/names.json'
      acceptance_criteria:
        - 'The notes state the rule and its callers, with no wave, run, issue or date'
        - 'No e2e spec reads a tree row of a typed node'
      verification:
        - 'npm run editor:build && node scripts/check-editor.mjs --layers'
        - '! grep -nE "wave|run [0-9]{4}|wav-|run-0|20[0-9]{2}-[0-9]{2}-[0-9]{2}" src/main/editor/CLAUDE.md src/main/editor/application/CLAUDE.md src/main/editor/presentation/CLAUDE.md'
        - '! grep -rnE "tree-node-kind" src/test/e2e'
        - 'npx prettier --check src/main/editor/names.json'
      escalation_triggers:
        - 'A note carries history before this task: report it'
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
        - 'node test of the fixture, the rename and the delete'
        - 'the four existing dialog and form node tests, unchanged'
      success_criteria:
        - 'The page reads type, a rename keeps it and a delete leaves nothing dangling, on the typed fixture and its twin'
    - task_id: task-002
      methods:
        - 'node tests on node-types and node-type-looks'
        - 'check-editor --layers'
      success_criteria:
        - 'nodeTypeProblemsOf gives its output of before; the sentence of the form equals the case sentence without place'
    - task_id: task-003
      methods:
        - 'node test of the create forms and commits'
        - 'the form tests of the existing suite'
      success_criteria:
        - 'A held type is created with type after id; a refused type writes nothing; a workspace with no type writes the block of today'
    - task_id: task-004
      methods:
        - 'node test of the Move dialog and its routes'
        - 'move-editor.test.js'
      success_criteria:
        - 'The dialog lists the refusal with the shared sentence and every route keeps type'
    - task_id: task-005
      methods:
        - 'node test of the tree rows and their order'
        - 'the technology Map node tests'
      success_criteria:
        - 'Typed rows say their type and follow the declared order; untyped rows and the Map tree are unchanged'
    - task_id: task-006
      methods:
        - 'grep of the notes and of the e2e specs'
      success_criteria:
        - 'The notes contain no history and no spec reads a typed tree row'
    - task_id: run
      methods:
        - 'the commands that run once at Stage 11, from the repository root, with JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem for Maven: npm run test:unit; npm run test:coverage; npm run editor:check; npm run format:check; npm run lint; ./mvnw test-compile pmd:check; ./mvnw verify -DskipITs=false (EditorReadSchemaTest, NodeTypeCasesTest, ArchitectureDriftTest, ArchitectureImpactTest)'
        - 'scripts/byte-identity.sh, then git diff d1894e9 HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt scripts/byte-identity-new-files.txt printing nothing'
        - 'git diff d1894e9 HEAD -- scripts/editor-coverage-floor.json shows no number lower than before'
      success_criteria:
        - 'Every command exits 0 and the two diffs print nothing worse than before; the e2e suite is not run by this run (no spec reads a typed tree row, task-006); the look of the Type row and its hint is not proved by any command and the hand-off says so; the npm run test:unit test that compares the page with HEAD fails while the working tree is uncommitted, which is the commit step outside the plan'
```

## 11. Escalation Rules

```yaml
escalation_rules:
  rules:
    - condition: 'The output of nodeTypeProblemsOf, of a shipped workspace or of a case of node-type-cases.json or layer-checks-cases.json changes by a character'
      action: 'Stop the task, restore the output, and report it; no exception is added to the byte-identity exceptions files (the wave first non-goal)'
    - condition: 'A task needs a change of Java, of the Rust kernel, of READ_SCHEMA or of a manifest key'
      action: 'Stop and report: all four are out of scope of this run (the TDD Non-Goals)'
    - condition: 'A rule must change in one tool without the other'
      action: 'Change the cases file and both sides in the same task, never one side alone; this run changes the page only, so a needed change of Java is a stop'
    - condition: 'ASM-2 or ASM-3 fails (a rename drops type, a delete leaves a dangling reference)'
      action: 'Fix minimally in application/ in task-001, say so in its result, and keep the test (DEC-3 is then amended in the prg)'
    - condition: 'A new branch changes the rows, the form or the dialog of a workspace that declares no type'
      action: 'Make the branch begin with the condition "this record has a type" or "the workspace declares a type" (CON-3); never edit an existing test to make it pass'
    - condition: 'The author wants a Type field on the Details form (retype), the application layer, or a form for settings.node-types'
      action: 'Out of scope (DEF-1, DEF-3, DEF-4): hand off to a run of its own'
    - condition: 'Confidence of a task falls below 60 or a verification cannot be run (rustup missing)'
      action: 'Log it as a finding in the prg, report the check as not run and continue with the tasks that do not depend on it'
```

## 12. Final Execution Manifest

```yaml
execution_manifest:
  status: 'done'
  recommendation: 'proceed'
  autonomy_level: 'high'
  total_tasks: 6
  autonomous_tasks: 3
  review_before_tasks: 0
  review_after_tasks: 3
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
    - task-003
    - task-004
    - task-005
    - task-006
  parallel_groups: []
  required_human_gates: []
  highest_risk_tasks:
    - task-002
    - task-003
    - task-004
  lowest_confidence_tasks:
    - task-003
    - task-004
    - task-001
  next_action: 'Run task-001: write the baseline node test on the fixture of run 0235 and run the four existing dialog and form tests unchanged'
  criteria:
    - 'The page creates a technology node with a type and refuses a type the holder does not hold with the sentence of the command line, writing nothing'
    - 'A node test renames and deletes a node of a free type on the fixture, and the type survives the rename'
    - 'The Move dialog refuses a parent that does not hold the type and every route keeps the type'
    - 'Tree rows say the type and follow the declared order; a workspace that declares no type has the rows, order and blocks of today'
    - 'The output of nodeTypeProblemsOf is unchanged, READ_SCHEMA is unchanged'
    - 'The folder notes state what is true now with no history'
    - 'The Verification Plan commands pass at Stage 11 with the exceptions files and the coverage floor unchanged'
  untouchable:
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'scripts/editor-coverage-floor.json'
    - 'src/test/javascript/viewpoint-kernel/node-type-cases.json'
    - 'src/test/javascript/viewpoint-kernel/layer-checks-cases.json'
    - 'src/test/resources/technology-typed/**'
```
