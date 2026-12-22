---
type: pln
run: 0247
status: done
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/tdd-0247-java-tests-faster.md
---

# Execution plan: java tests faster

## Execution Graph

One chain: every task builds into the same `target/`, and the tasks 002 to 004 edit the same test sources.

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Record the figures before any change'
      depends_on: []
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/run-0247-java-tests-faster.md'
      agent_role: 'QA Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Move the 14 CLI tests onto CliHarness'
      depends_on: [task-001]
      produces:
        - 'src/test/java/io/morin/archicode/cli/CliHarness.java'
        - 'src/test/java/io/morin/archicode/cli/ImpactQueryTest.java'
        - 'src/test/java/io/morin/archicode/manifest/PlateauModelTest.java'
        - 'src/test/java/io/morin/archicode/doc/CommandReferenceTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 75
    - id: task-003
      status: 'done'
      title: 'Share one tree-copy helper'
      depends_on: [task-002]
      produces:
        - 'src/test/java/io/morin/archicode/TestFolders.java'
        - 'src/test/java/io/morin/archicode/cli/HyphenIdViewsTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-004
      status: 'done'
      title: 'Split MistakeSweepTest by group of workspaces'
      depends_on: [task-003]
      produces:
        - 'src/test/java/io/morin/archicode/doc/MistakeSweep.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepExamplesTest.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepBrightcartTest.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepModelTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-005
      status: 'done'
      title: 'Run Surefire in two forks and keep the kernel classes out of the instrumentation'
      depends_on: [task-004]
      produces:
        - 'pom.xml'
        - 'src/test/resources/application.properties'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: high
      confidence: 65
    - id: task-006
      status: 'done'
      title: 'Give the Java CI job a PlantUML jar'
      depends_on: [task-005]
      produces:
        - '.github/workflows/ci-build.yaml'
        - 'src/test/java/io/morin/archicode/cli/HyphenIdViewsTest.java'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 70
    - id: task-007
      status: 'done'
      title: 'State the new test setup in the notes'
      depends_on: [task-006]
      produces:
        - 'src/test/CLAUDE.md'
        - '.github/CLAUDE.md'
      agent_role: 'Backend Implementation Agent'
      autonomy: autonomous
      risk: low
      confidence: 80
    - id: task-008
      status: 'done'
      title: 'Prove the outputs are unchanged and the suites are green'
      depends_on: [task-007]
      produces:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/run-0247-java-tests-faster.md'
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
      title: 'Record the figures before any change'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-7'
          - 'TS-3'
          - 'RISK-1'
          - 'RISK-4'
          - 'ASM-3'
      outputs:
        - 'the run document says, from one build of the unchanged tree: the wall time of the unit tests, the summed LINE, INSTRUCTION and BRANCH covered and missed counts of target/jacoco-report/jacoco.csv, the figure the old MistakeSweepTest prints for what it swept, and the time of each of its workspaces (one `-Darchicode.sweep.only=<workspace path>` run of MistakeSweepTest per shipped workspace, nothing changed in the sources)'
      verification:
        - 'the jacoco.csv of the unchanged tree exists and the figures are in the run document'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock ./mvnw verify && test -s target/jacoco-report/jacoco.csv'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the unchanged tree does not pass verify'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Move the 14 CLI tests onto CliHarness'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'DEC-1'
          - 'ASM-1'
          - 'ASM-2'
          - 'CON-1'
          - 'CON-5'
          - 'RISK-3'
          - 'RISK-6'
          - 'TS-1'
      outputs:
        - 'CliHarness public with a public Result and the entries run, commandLine(factory) and commandLine(factory, errorOutput); the 14 files of ASM-1 call it and no longer contain new CommandLine(; each keeps its assertions'
      verification:
        - 'the grep of the gate prints 0 and the migrated classes pass'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && test $(grep -rl "new CommandLine(" src/test/java | grep -vc CliHarness) -eq 0 && flock /tmp/archicode-gate.lock ./mvnw test -Dtest=PlateauModelTest,ManifestDiscoveryTest,ServeEditorCommandTest,StoriesNotEmptyTest,CleanFailuresTest,PlateauCliTest,StateTagRuleTest,ImpactQueryTest,PlateauComparisonTest,ReplacedElementsViewsTest,CommandReferenceTest,MistakeSweepTest,BrightcartLayeredViewsTest,BrightcartSampleTest,BrightcartNegativeCasesTest,ArchitectureModelTest,ArchitectureImpactTest,ArchitectureDriftTest -Dsurefire.failIfNoSpecifiedTests=false'
      risk: medium
      confidence: 75
      human_review: none
      escalation_triggers:
        - 'a test needs the stream of a command that CliHarness does not capture'
        - 'an error sentence differs after the move'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-003
      title: 'Share one tree-copy helper'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-6'
          - 'DEC-2'
          - 'CON-1'
      outputs:
        - 'TestFolders.copyTree(Path, Path); the private copies of MistakeSweepTest, StoriesNotEmptyTest, ArchitectureDriftTest, ViewpointKernelFixtureTest, HyphenIdViewsTest, TomlManifestTest and ShippedFilesTest that do exactly that call it; a copy that filters or renames stays'
      verification:
        - 'the classes that changed pass and pmd passes'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c ''./mvnw test -Dtest=StoriesNotEmptyTest,ArchitectureDriftTest,ViewpointKernelFixtureTest,HyphenIdViewsTest,TomlManifestTest,ShippedFilesTest -Dsurefire.failIfNoSpecifiedTests=false && ./mvnw test-compile pmd:check'''
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'a copy differs from the helper by more than a filter'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-004
      title: 'Split MistakeSweepTest by group of workspaces'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-4'
          - 'DEC-5'
          - 'TS-2'
          - 'Q-3'
          - 'CON-1'
      outputs:
        - 'the sweep code in an abstract base MistakeSweep and three thin QuarkusTest subclasses chosen from the times of task-001, with a guard that the partitions together equal the full list of shipped workspaces and with the cases of known-traces.json restricted to the workspaces of each class; the three together sweep as many workspaces as the old class; MistakeSweepTest is gone'
      verification:
        - 'the three classes and their guard pass and none takes more than about a third of the old 75 s'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c ''./mvnw test -Dtest=MistakeSweepExamplesTest,MistakeSweepBrightcartTest,MistakeSweepModelTest -Dsurefire.failIfNoSpecifiedTests=false && ./mvnw test-compile pmd:check'''
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'one workspace alone takes more than a third of the old time'
        - 'a case of known-traces.json is reported as no longer failing by a class that does not sweep its workspace'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-005
      title: 'Run Surefire in two forks and keep the kernel classes out of the instrumentation'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-2'
          - 'TG-3'
          - 'TG-7'
          - 'DEC-3'
          - 'DEC-4'
          - 'ASM-3'
          - 'ASM-4'
          - 'ASM-6'
          - 'RISK-1'
          - 'RISK-2'
          - 'RISK-4'
          - 'TS-3'
      outputs:
        - 'AMENDED: two forks are unsafe with @QuarkusTest (both write target/test-classes/*.idx) and gave no gain, so the pom keeps one fork and the run document records the trial; if instrumented, quarkus.jacoco.excludes and the agent excludes for ViewpointKernelModule*; the summed figures of jacoco.csv equal those of task-001 (else the per-fork files and jacoco:merge of DEC-3); the wall time before and after in the run document'
      verification:
        - 'two forks were tried and refused with the evidence in the run document; the pom is unchanged; the jacoco figures equal task-001'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock sh -c ''test -s target/jacoco-report/jacoco.csv'''
      risk: high
      confidence: 65
      human_review: none
      escalation_triggers:
        - 'the jacoco figures differ from task-001 and the merge fallback does not restore them'
        - 'two forks write the same file or port'
      delegation_tier: standard
      results: 'two forks tried three times: Quarkus TestClassIndexer shares target/test-classes, no gain; pom unchanged; evidence in the run document; plan amended'
    - id: task-006
      title: 'Give the Java CI job a PlantUML jar'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-5'
          - 'DEC-6'
          - 'ASM-5'
          - 'RISK-5'
          - 'TS-4'
          - 'Q-2'
      outputs:
        - 'a step before Build artifacts in the Java job that downloads plantuml-1.2024.7.jar from Maven Central, checks its SHA-1 cb57b315d96413d55622edaa8c4b234e2ebf4b1f and exports PLANTUML_JAR; the render test fails instead of skipping when GITHUB_ACTIONS is set and the jar is missing; the test run locally with the same jar renders every view'
      verification:
        - 'the render test passes with the pinned jar and the workflow names PLANTUML_JAR'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && grep -q PLANTUML_JAR .github/workflows/ci-build.yaml && J=$(mktemp -d)/plantuml.jar && curl -sfL https://repo1.maven.org/maven2/net/sourceforge/plantuml/plantuml/1.2024.7/plantuml-1.2024.7.jar -o $J && echo "cb57b315d96413d55622edaa8c4b234e2ebf4b1f  $J" | sha1sum -c - && PLANTUML_JAR=$J flock /tmp/archicode-gate.lock ./mvnw test -Dtest=HyphenIdViewsTest'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'PlantUML refuses a view of the fixtures'
        - 'the jar cannot be downloaded'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-007
      title: 'State the new test setup in the notes'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'DEC-7'
      outputs:
        - 'src/test/CLAUDE.md describes CliHarness and its entries, TestFolders, the two forks and how the JaCoCo data reach the one report, the kernel classes out of the instrumentation, the sweep in three classes with its guard, and the PlantUML jar of the Java job, as the present state with no history; .github/CLAUDE.md changes only where it describes the steps of the Java job'
      verification:
        - 'no wave, run or date identifier in the two notes and the format check passes'
      verification_command: '! git diff -U0 -- src/test/CLAUDE.md .github/CLAUDE.md | grep -E ''^\+.*(wave|run) [0-9]{3,4}'' && npm run format:check'
      risk: low
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'the Java job is described elsewhere than .github/CLAUDE.md'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-008
      title: 'Prove the outputs are unchanged and the suites are green'
      source_requirements:
        prd:
          - 'wave P3 gate (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-2'
          - 'TG-7'
          - 'TS-5'
      outputs:
        - 'the run document says: the grep figures before (14, 0) and after (0, 1 or more), the wall times and coverage figures before and after, the result of byte-identity, the diff of the two exception files (none), the result of verify with the integration tests, and that the CI job and the native image were not run'
      verification:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification_command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && flock /tmp/archicode-gate.lock scripts/byte-identity.sh && test -z "$(git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)" && test -z "$(git diff --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt)"'
      risk: medium
      confidence: 70
      human_review: none
      escalation_triggers:
        - 'byte-identity shows a diff'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'QA Agent'
      objective: 'Record the figures before any change'
      context:
        tdd_excerpts:
          - 'TG-2, TG-7, TS-3, RISK-1, RISK-4, ASM-3'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/run-0247-java-tests-faster.md'
      acceptance_criteria:
        - 'the jacoco.csv of the unchanged tree exists and the figures are in the run document'
      verification:
        - 'the jacoco.csv of the unchanged tree exists and the figures are in the run document'
      escalation_triggers:
        - 'the unchanged tree does not pass verify'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-002
      agent_role: 'Backend Implementation Agent'
      objective: 'Move the 14 CLI tests onto CliHarness'
      context:
        tdd_excerpts:
          - 'TG-1, DEC-1, ASM-1, ASM-2, CON-1, CON-5, RISK-3, RISK-6, TS-1'
      likely_files:
        - 'src/test/java/io/morin/archicode/cli/CliHarness.java'
        - 'src/test/java/io/morin/archicode/cli/ImpactQueryTest.java'
        - 'src/test/java/io/morin/archicode/manifest/PlateauModelTest.java'
        - 'src/test/java/io/morin/archicode/doc/CommandReferenceTest.java'
      acceptance_criteria:
        - 'the grep of the gate prints 0 and the migrated classes pass'
      verification:
        - 'the grep of the gate prints 0 and the migrated classes pass'
      escalation_triggers:
        - 'a test needs the stream of a command that CliHarness does not capture'
        - 'an error sentence differs after the move'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-003
      agent_role: 'Backend Implementation Agent'
      objective: 'Share one tree-copy helper'
      context:
        tdd_excerpts:
          - 'TG-6, DEC-2, CON-1'
      likely_files:
        - 'src/test/java/io/morin/archicode/TestFolders.java'
        - 'src/test/java/io/morin/archicode/cli/HyphenIdViewsTest.java'
      acceptance_criteria:
        - 'the classes that changed pass and pmd passes'
      verification:
        - 'the classes that changed pass and pmd passes'
      escalation_triggers:
        - 'a copy differs from the helper by more than a filter'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-004
      agent_role: 'Backend Implementation Agent'
      objective: 'Split MistakeSweepTest by group of workspaces'
      context:
        tdd_excerpts:
          - 'TG-4, DEC-5, TS-2, Q-3, CON-1'
      likely_files:
        - 'src/test/java/io/morin/archicode/doc/MistakeSweep.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepExamplesTest.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepBrightcartTest.java'
        - 'src/test/java/io/morin/archicode/doc/MistakeSweepModelTest.java'
      acceptance_criteria:
        - 'the three classes and their guard pass and none takes more than about a third of the old 75 s'
      verification:
        - 'the three classes and their guard pass and none takes more than about a third of the old 75 s'
      escalation_triggers:
        - 'one workspace alone takes more than a third of the old time'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-005
      agent_role: 'Backend Implementation Agent'
      objective: 'Run Surefire in two forks and keep the kernel classes out of the instrumentation'
      context:
        tdd_excerpts:
          - 'TG-2, TG-3, TG-7, DEC-3, DEC-4, ASM-3, ASM-4, ASM-6, RISK-1, RISK-2, RISK-4, TS-3'
      likely_files:
        - 'pom.xml'
        - 'src/test/resources/application.properties'
      acceptance_criteria:
        - 'two forks were tried and refused with the evidence in the run document; the pom is unchanged; the jacoco figures equal task-001'
      verification:
        - 'two forks were tried and refused with the evidence in the run document; the pom is unchanged; the jacoco figures equal task-001'
      escalation_triggers:
        - 'the jacoco figures differ from task-001 and the merge fallback does not restore them'
        - 'two forks write the same file or port'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: high
    - task_id: task-006
      agent_role: 'Backend Implementation Agent'
      objective: 'Give the Java CI job a PlantUML jar'
      context:
        tdd_excerpts:
          - 'TG-5, DEC-6, ASM-5, RISK-5, TS-4, Q-2'
      likely_files:
        - '.github/workflows/ci-build.yaml'
        - 'src/test/java/io/morin/archicode/cli/HyphenIdViewsTest.java'
      acceptance_criteria:
        - 'the render test passes with the pinned jar and the workflow names PLANTUML_JAR'
      verification:
        - 'the render test passes with the pinned jar and the workflow names PLANTUML_JAR'
      escalation_triggers:
        - 'PlantUML refuses a view of the fixtures'
        - 'the jar cannot be downloaded'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-007
      agent_role: 'Backend Implementation Agent'
      objective: 'State the new test setup in the notes'
      context:
        tdd_excerpts:
          - 'DEC-7'
      likely_files:
        - 'src/test/CLAUDE.md'
        - '.github/CLAUDE.md'
      acceptance_criteria:
        - 'no wave, run or date identifier in the two notes and the format check passes'
      verification:
        - 'no wave, run or date identifier in the two notes and the format check passes'
      escalation_triggers:
        - 'the Java job is described elsewhere than .github/CLAUDE.md'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
    - task_id: task-008
      agent_role: 'QA Agent'
      objective: 'Prove the outputs are unchanged and the suites are green'
      context:
        tdd_excerpts:
          - 'TG-1, TG-2, TG-7, TS-5'
      likely_files:
        - 'docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/run-0247-java-tests-faster.md'
      acceptance_criteria:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      verification:
        - 'byte-identity exits 0 and the two exception files have no diff against a1d196b'
      escalation_triggers:
        - 'byte-identity shows a diff'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint
```

The tasks verify one after the other, each Maven or npm command through `flock /tmp/archicode-gate.lock`. Criterion 3 is read by the grep of task-002, the `forkCount` count and the jacoco figures of task-005, and the render test of task-006 (which runs in CI only on the pull request: only the shape of the workflow and the local run with the pinned jar are checked here). Criteria 5 and 6 are task-008 and the suite. The criteria 1, 2 and 4 of the phase belong to W-6, W-7 and W-9.

## Final Execution Manifest

```yaml
execution_manifest:
  status: done
  recommendation: proceed
  autonomy_level: high
  total_tasks: 8
  autonomous_tasks: 8
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks: [task-001, task-002, task-003, task-004, task-005, task-006, task-007, task-008]
  next_action: 'implement task-001'
  criteria:
    - 'every CLI test goes through `CliHarness`: `grep -rl "new CommandLine(" src/test/java | grep -vc CliHarness` prints 0 (14 at a1d196b); the longest Java test class is split (two forks were tried and cannot work with Quarkus: both write `target/test-classes/*.idx`) and the JaCoCo figures are unchanged; `HyphenIdViewsTest.plantumlRendersEveryViewOfTheFixtures` runs in the Java CI job (a `PLANTUML_JAR` is given there) or has moved to the integration tests'
    - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && (cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run editor:check && npm run format:check && npm run lint'
    cwd: '.'
```
