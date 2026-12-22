---
type: pln
run: 0241
status: done
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/run/run-0241-ci-critical-path/tdd-0241-ci-critical-path.md
---

# Execution plan: CI critical path

## Execution Graph

```yaml
execution_graph:
  nodes:
    - id: task-001
      status: 'done'
      title: 'Composite action, Firefox shards and their test'
      depends_on: []
      produces:
        - '.github/actions/setup-toolchain/action.yml'
        - '.github/workflows/ci-build.yaml'
        - 'src/test/javascript/ci-workflow.test.js'
      agent_role: 'Infrastructure Implementation Agent'
      autonomy: autonomous
      risk: medium
      confidence: 80
    - id: task-002
      status: 'done'
      title: 'Describe the matrix and the action'
      depends_on: [task-001]
      produces:
        - '.github/CLAUDE.md'
        - 'src/test/CLAUDE.md'
      agent_role: 'Documentation Agent'
      autonomy: autonomous
      risk: low
      confidence: 90
```

## Task Catalog

```yaml
task_catalog:
  tasks:
    - id: task-001
      title: 'Composite action, Firefox shards and their test'
      source_requirements:
        prd:
          - 'wave P1 gate 3 (no PRD)'
        tdd:
          - 'TG-1'
          - 'TG-2'
          - 'DEC-1'
          - 'DEC-2'
          - 'DEC-3'
          - 'DEC-4'
          - 'CTR-1'
          - 'CTR-2'
      outputs:
        - '.github/actions/setup-toolchain/action.yml'
        - 'ci-build.yaml with the action in Java, Page, E2E and Native and four Firefox shards, under 775 lines'
        - 'src/test/javascript/ci-workflow.test.js'
      verification:
        - 'the new test and the two tests that read the workflow pass, both YAML files parse, the workflow is under 775 lines, the Build job is that of commit 294a8a3'
      verification_command: 'node --test src/test/javascript/ci-workflow.test.js src/test/javascript/changes-map.test.js src/test/javascript/site.test.js && python3 -c "import sys,yaml; [yaml.safe_load(open(p)) for p in sys.argv[1:]]" .github/workflows/ci-build.yaml .github/actions/setup-toolchain/action.yml && test "$(wc -l < .github/workflows/ci-build.yaml)" -lt 775 && diff <(git show 294a8a3:.github/workflows/ci-build.yaml | sed -n "/^  Build:/,/^  Targets:/p") <(sed -n "/^  Build:/,/^  Targets:/p" .github/workflows/ci-build.yaml) && npx eslint --max-warnings 0 src/test/javascript/ci-workflow.test.js && npx prettier --check src/test/javascript/ci-workflow.test.js'
      risk: medium
      confidence: 80
      human_review: none
      escalation_triggers:
        - 'a change of the Build, Release or Publish job would be needed'
        - 'changes-map.test.js or site.test.js fails'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
    - id: task-002
      title: 'Describe the matrix and the action'
      source_requirements:
        prd:
          - 'wave P1 gate 3 (no PRD)'
        tdd:
          - 'DEC-1'
          - 'DEC-2'
          - 'CTR-2'
      outputs:
        - 'the CI paragraphs of .github/CLAUDE.md and src/test/CLAUDE.md say the six E2E jobs and the composite action'
      verification:
        - 'both files name setup-toolchain or the Firefox shards, with no wave or run id'
      verification_command: 'grep -q "setup-toolchain" .github/CLAUDE.md && grep -q -- "--shard" .github/CLAUDE.md && grep -qi "shard" src/test/CLAUDE.md && ! git diff -U0 -- .github/CLAUDE.md src/test/CLAUDE.md | grep -E "^\+.*(wave [0-9]|run [0-9])"'
      risk: low
      confidence: 90
      human_review: none
      escalation_triggers:
        - 'a sentence of either file contradicts the workflow'
      delegation_tier: standard
      results: 'tier standard, model sonnet, effort medium, profile low-cost, passed first time, inline (leaf), independently verified'
```

## Agent Assignment Plan

```yaml
agent_assignment_plan:
  assignments:
    - task_id: task-001
      agent_role: 'Infrastructure Implementation Agent'
      objective: 'Write the composite action of TDD DEC-2, use it in Java, Page, E2E and Native (DEC-4), turn the E2E matrix into the include list of DEC-1 with the check and artifact names of CTR-2, and write the node test of IMP-3.'
      context:
        tdd_excerpts:
          - 'DEC-1 to DEC-4, CTR-1, CTR-2, IF-2, CON-2'
          - 'the test asserts: Java, Page, E2E and Native call the action and hold no setup-java, setup-node or Rust cache step of their own; the firefox entries are shards 1 to 4 and the run step passes --shard=n/4; artifact names are distinct; each run step of the action declares its shell; the Rust cache key of Build equals that of the action'
          - 'shorten the E2E job comment so that it states the current times and shards; the file must end under 775 lines'
      likely_files:
        - '.github/actions/setup-toolchain/action.yml'
        - '.github/workflows/ci-build.yaml'
        - 'src/test/javascript/ci-workflow.test.js'
      acceptance_criteria:
        - 'the Firefox E2E tests run as four shards'
        - 'the Build, Release and Publish jobs are unchanged'
        - 'wc -l < .github/workflows/ci-build.yaml prints less than 775'
      verification:
        - 'the new test and the two tests that read the workflow pass, both YAML files parse, the workflow is under 775 lines, the Build job is that of commit 294a8a3'
      escalation_triggers:
        - 'a change of the Build job would be needed'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: medium
    - task_id: task-002
      agent_role: 'Documentation Agent'
      objective: 'Update the CI paragraph of .github/CLAUDE.md and the E2E bullet of src/test/CLAUDE.md to the workflow as it is.'
      context:
        tdd_excerpts:
          - 'DEC-1, DEC-2, DEC-3, DEC-4, CTR-2, IF-1'
          - 'sentences of .github/CLAUDE.md that become false: the jobs that have the step "Cache the Rust toolchain"; the E2E matrix of three jobs; success only if the three passed; Native is as it was'
      likely_files:
        - '.github/CLAUDE.md'
        - 'src/test/CLAUDE.md'
      acceptance_criteria:
        - 'the six E2E jobs, --shard and the composite action are described, with no history'
      verification:
        - 'both files name setup-toolchain or the Firefox shards, with no wave or run id'
      escalation_triggers:
        - 'a sentence of either file contradicts the workflow'
      suggested_subagent_type: general-purpose
      suggested_model: '(default)'
      suggested_effort: low
```

## Verification Plan

Set `JAVA_HOME` to a JDK 25 first. The suite runs once, at Stage 11:

```
export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run format:check && npm run lint
```

`scripts/byte-identity.sh` and the other gate commands are replayed by the phase gate. The CI run itself is read on the wave's pull request, by the operator.

## Final Execution Manifest

```yaml
execution_manifest:
  status: done
  recommendation: proceed
  autonomy_level: high
  total_tasks: 2
  autonomous_tasks: 2
  review_before_tasks: 0
  review_after_tasks: 0
  human_required_tasks: 0
  blocked_tasks: 0
  critical_path_tasks:
    - task-001
    - task-002
  next_action: 'implement task-001'
  criteria:
    - 'in `.github/workflows/ci-build.yaml`, the Firefox E2E tests run as two or more shards, or the walks of `src/test/e2e/changes-walk.spec.js` are skipped on Firefox with a comment that says why; the toolchain set-up repeated across jobs lives in a composite action under `.github/actions/` (`git ls-files .github/actions | wc -l` prints at least 1; 0 at a1d196b), and `wc -l < .github/workflows/ci-build.yaml` prints less than 775 (775 at a1d196b)'
    - '`scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
    - '`./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run test:unit`, `npm run format:check` and `npm run lint` exit 0'
  untouchable:
    - 'scripts/byte-identity.sh'
    - 'scripts/byte-identity-exceptions.txt'
    - 'scripts/byte-identity-stdout-changes.txt'
    - 'scripts/byte-identity-new-files.txt'
    - 'src/test/javascript/changes-map.test.js'
    - 'src/test/javascript/site.test.js'
  suite:
    command: 'export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run format:check && npm run lint'
    cwd: '.'
```
