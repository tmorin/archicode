---
type: pln
run: 0246
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0246-viewpoint-services-table/tdd-0246-viewpoint-services-table.md
---

# Execution plan: viewpoint services table

## Execution Graph

One chain: every task edits the viewpoint package and builds into the same `target/`.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Pin the three services with a test through the repository'
      depends_on: []
      produces:
        - 'src/test/java/io/morin/archicode/viewpoint/TableViewpointServiceTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Add the table-driven service and switch the repository to it'
      depends_on: [task-001]
      produces:
        - 'src/main/java/io/morin/archicode/viewpoint/TableViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointServiceRepository.java'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'Delete the six files, the map service, the services file and the reflect entries'
      depends_on: [task-002]
      produces:
        - 'src/main/resources/application.properties'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 75
    - id: task-004
      status: 'done'
      title: 'Update the model and the notes of the viewpoint package'
      depends_on: [task-003]
      produces:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-005
      status: 'done'
      title: 'Prove that the outputs are unchanged and the suites are green'
      depends_on: [task-004]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0246-viewpoint-services-table/run-0246-viewpoint-services-table.md'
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
      title: 'Pin the three services with a test through the repository'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'ASM-1'
          - 'ASM-2'
          - 'DEC-5'
          - 'TS-1'
          - 'RISK-3'
      outputs:
        - 'TableViewpointServiceTest, a Quarkus-free JUnit test (the repository is new ViewpointServiceRepository(new MapperFactory())) that gets each of the four viewpoints from ViewpointServiceRepository.get and pins the builder: id, description (default title and a title from views.labels), properties element, the detailed filter, no view for map, a view for overview and deep on a leaf; green on the old classes'
      verification:
        - 'the test passes on the old classes, before any main code is changed'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=TableViewpointServiceTest,ViewpointServiceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the test cannot get a service without Quarkus and needs a different setup'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Add the table-driven service and switch the repository to it'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-3'
          - 'TG-4'
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-3'
          - 'ASM-3'
          - 'ASM-5'
          - 'CON-1'
          - 'RISK-1'
          - 'RISK-4'
      outputs:
        - 'TableViewpointService with the four rows (overview, detailed, deep, map), all(MapperFactory) and named(String, MapperFactory); ViewpointServiceRepository get, has and getAll read the table and no longer use the ServiceLoader; the unknown-viewpoint sentence is unchanged; reflect-config.json lists TableViewpointService and TableViewpointService$Row (NativeReflectionConfigTest requires every class of the program to be listed)'
      verification:
        - 'TableViewpointServiceTest, ViewpointServiceRepositoryTest and NativeReflectionConfigTest pass on the table, and pmd passes'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c "./mvnw test -Dtest=TableViewpointServiceTest,ViewpointServiceRepositoryTest,ViewpointServiceDefaultsTest,NativeReflectionConfigTest -Dsurefire.failIfNoSpecifiedTests=false && ./mvnw test-compile pmd:check"'
      risk: medium
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'a row cannot reproduce a deleted class for a detail the test of task-001 did not pin'
        - 'pmd asks for an annotation to pass'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Delete the six files, the map service, the services file and the reflect entries'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-4'
          - 'DEC-3'
          - 'ASM-5'
          - 'CON-3'
          - 'ASM-4'
      outputs:
        - 'the six files of the gate and MapViewpointService.java deleted with their folders; the file META-INF/services/io.morin.archicode.viewpoint.ViewpointService deleted; the ten reflect-config.json entries of the deleted classes removed (the two entries of the new class stay; the file stays valid JSON); the comment of application.properties names the renderers only'
      verification:
        - 'the gate grep prints 0, reflect-config.json is valid JSON and names none of the deleted classes, NativeReflectionConfigTest and ViewpointServiceRepositoryTest pass'
      verification_command: 'test $(git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java") -eq 0 && python3 -c "import json;json.load(open(''src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json''))" && ! grep -rE "OverviewView|DetailedView|DeepView|MapViewpointService" src/main/resources src/main/java && export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=NativeReflectionConfigTest,ViewpointServiceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: medium
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'a file outside the package still names a deleted class'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Update the model and the notes of the viewpoint package'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-4'
          - 'TS-4'
      outputs:
        - 'the description of the element viewpoint in docs/architecture/manifests/archicode.yaml says the package holds the table of the four viewpoints; viewpoint/CLAUDE.md says where the table is and how a viewpoint is added, as the present state with no history'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=ArchitectureDriftTest,ArchitectureImpactTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'an impact question changes its answer'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Prove that the outputs are unchanged and the suites are green'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TS-2'
          - 'TS-3'
          - 'TS-4'
          - 'RISK-1'
          - 'RISK-2'
      outputs:
        - 'the run document says: the grep figure before (6) and after (0), the result of byte-identity, the diff of the two exception files (none), the result of verify with the integration tests, and that the native image was not built'
      verification:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)" && test -z "$(git diff --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'the integration tests do not find a viewpoint'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Backend Implementation Agent'
      objective: 'a test that pins the builder of the four viewpoints through the repository, green on the old classes'
      context:
        tdd_excerpts:
          - 'ASM-1, ASM-2, DEC-5, TS-1, RISK-3'
      likely_files:
        - 'src/test/java/io/morin/archicode/viewpoint/TableViewpointServiceTest.java'
        - 'src/main/java/io/morin/archicode/viewpoint/overview/OverviewViewpointService.java'
      acceptance_criteria:
        - 'the test passes on the old classes, before any main code is changed'
      verification:
        - 'the test passes on the old classes, before any main code is changed'
      escalation_triggers:
        - 'the test cannot get a service without Quarkus and needs a different setup'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'one table-driven service with four rows, and a repository that reads it'
      context:
        tdd_excerpts:
          - 'TG-1, TG-3, TG-4, DEC-1, DEC-2, DEC-3, ASM-3, ASM-5, CON-1, RISK-1, RISK-4'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/TableViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/ViewpointServiceRepository.java'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json'
      acceptance_criteria:
        - 'TableViewpointServiceTest, ViewpointServiceRepositoryTest and NativeReflectionConfigTest pass on the table, and pmd passes'
      verification:
        - 'TableViewpointServiceTest, ViewpointServiceRepositoryTest and NativeReflectionConfigTest pass on the table, and pmd passes'
      escalation_triggers:
        - 'a row cannot reproduce a deleted class for a detail the test of task-001 did not pin'
        - 'pmd asks for an annotation to pass'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'the old classes, the services file and the reflect entries deleted'
      context:
        tdd_excerpts:
          - 'TG-1, TG-4, DEC-3, CON-3, ASM-4, ASM-5'
      likely_files:
        - 'src/main/java/io/morin/archicode/viewpoint/overview/OverviewViewpointService.java'
        - 'src/main/java/io/morin/archicode/viewpoint/map/MapViewpointService.java'
        - 'src/main/resources/META-INF/services/io.morin.archicode.viewpoint.ViewpointService'
        - 'src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json'
        - 'src/main/resources/application.properties'
      acceptance_criteria:
        - 'the gate grep prints 0, reflect-config.json is valid JSON and names none of the deleted classes, NativeReflectionConfigTest and ViewpointServiceRepositoryTest pass'
      verification:
        - 'the gate grep prints 0, reflect-config.json is valid JSON and names none of the deleted classes, NativeReflectionConfigTest and ViewpointServiceRepositoryTest pass'
      escalation_triggers:
        - 'a file outside the package still names a deleted class'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'the model and the notes say where the table is'
      context:
        tdd_excerpts:
          - 'DEC-4, TS-4'
      likely_files:
        - 'docs/architecture/manifests/archicode.yaml'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
      acceptance_criteria:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass'
      verification:
        - 'ArchitectureDriftTest and ArchitectureImpactTest pass'
      escalation_triggers:
        - 'an impact question changes its answer'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-005
      agent_role: 'QA Agent'
      objective: 'byte-identity and the suites prove nothing changed'
      context:
        tdd_excerpts:
          - 'TG-2, TS-2, TS-3, TS-4, RISK-1, RISK-2'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0246-viewpoint-services-table/run-0246-viewpoint-services-table.md'
      acceptance_criteria:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      escalation_triggers:
        - 'byte-identity shows a diff'
        - 'the integration tests do not find a viewpoint'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify one after the other, each Maven or npm command through `flock /tmp/archicode-gate.lock`. Criterion 2 is read by the grep of task-003 (6 before, 0 after) and by `scripts/byte-identity.sh` of task-005, which compares against the jar of an earlier tag and needs a built jar. The criteria 1, 3 and 4 of the phase belong to W-6, W-8 and W-9.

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
    - 'the viewpoint layer is one table: `git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java"` prints 0 (6 at a1d196b), and `query views` and `views generate` on every shipped workspace are unchanged (byte-identity below)'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
