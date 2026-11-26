---
type: prg
status: active
run: 0234
wave: 036
---

# Progress Log: Run 0234

## Log

- 2026-11-25: Stage 4: TDD tdd-0234-node-type-registry.md drafted (no PRD, traceability from the wave manifest as R-1 to R-8; 7 decisions, 4 open questions); blocker Q-1: gate criterion 1 of P1 (`query schemas workspace` prints the block) cannot hold with the byte-identity of that command and the unchanged stdout rules file, default taken is to leave the workspace schema as released (DEC-7).
- 2026-11-25: Stage 5: KDML review of the TDD done inline by a leaf agent other than the drafter (11 findings: 0 at S3, 5 at S2, 6 at S0/S1; scores KISS 4, DRY 3, MECE 3, LEAN 4, LUCID 3, overall Acceptable; C left to Stage 7); the findings are returned to the main agent for application, none applied yet, no new open question, Q-1 stays the open blocker.
- 2026-11-25: Stage 6: TDD open questions resolved inline (Q-2 plateau comparison does not read `type`, DEC-8; Q-3 fixture named `node-types.archicode.yaml` so the byte-identity walk and ShippedFilesTest do not list it, DEC-9; Q-4 sentences final); Q-1 stays open as a blocker for the main agent: gate criterion 1 of P1 (`query schemas workspace` prints the block) conflicts with byte-identity, DEC-7 kept and the wave manifest's clause needs amending.
- 2026-11-25: Stage 8: pln-0234-node-type-registry.md drafted inline (5 tasks, 1 parallel group, 1 human hand-off gate; block-style YAML, generator check exits 0, run status set to planned); Q-1 stays the open blocker for the main agent (the wave manifest's criterion 1 of P1 needs amending, the plan follows DEC-7); EditorReadSchemaTest is red after task-001 and turned green by task-003.
- 2026-11-25: Stage 9: pln checked inline against the TDD and the repository (C scan: every source_requirements id traces; likely_files exist or are new; test class names exist); 3 fixes: the wiring of NodeTypes was wrong in TDD and pln (`DanglingReferences.find` runs at the load only in `LayerLoader`; `WorkspaceFactory.create` is shared by a plain and a layered load, so plain is checked in `create` after `indexLayers` and layered in `LayerLoader.load`, once; gap-006), the `person` shape of R-6 was missing from the built-in table and from the tasks, DEC-8 was not cited by task-001; the generator check exits 0 after the edits; blocking_gaps is empty and Q-1 (wave manifest criterion 1 of P1 vs byte-identity, DEC-7 kept) stays the open blocker for the main agent, carried as gate-001, not as a Stage 10 blocker.
- 2026-11-25: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:when-needed. Human gate required for: no task. Autonomy override: none.
- 2026-11-26: Full suite: command ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run test:coverage && npm run format:check && npm run lint && npm run editor:check; tree e8f8555421832362976196fcd6b2dce0c7593ef0; outcome fail; duration 1598s
- 2026-11-26: Stage 11: blocked; `./mvnw verify -DskipITs=false` failed with 6 tests of 1930 (NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection: NodeTypes, NodeTypes$Found, NodeTypes$Problems missing from reflect-config.json; BrightcartNegativeCasesTest N24, N25, N39 and LayeredPlateauTest.shouldTreatAPlateauKeyOfTheContentAsAnyUnknownKey: the known-key lists of the error sentences now include `type` and the expected sentences were not updated; GuideTest.twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile: golden guide file differs); the later steps of the chain did not run; instanceof count 13 holds; pln status blocked, run stays in-progress.
- 2026-11-26: implement workflow stopped, state blocked: final check not clean {"run_status":"in-progress","pln_status":"blocked","check_run_exit":1,"named":"missing Verification: no Verification section; missing pln: execution_manifest.status is 'blocked', run is recorded completed","unmet":["Full suite failed: ./mvnw verify -DskipITs=false (6 of 1930 tests fail); later steps of the chain (npm run test:unit, test:coverage, format:check, lint, editor:check) did not run","Run status is in-progress, not completed","Plan execution_manifest.status is blocked; summary status pending","No Verification section in the run document"],"failure":{"command":"./mvnw verify -DskipITs=false","item":"NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection (also BrightcartNegativeCasesTest.shouldGiveTheSentenceOfTheCase [13],[14],[28], LayeredPlateauTest.shouldTreatAPlateauKeyOfTheContentAsAnyUnknownKey, GuideTest.twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile; 6 failures of 1930 tests)","suggestion":"Register NodeTypes, NodeTypes$Found and NodeTypes$Problems in reflect-config.json, update the expected known-key sentences that now include `type`, and regenerate the golden guide file."}}

## Findings

- Q-2: `PlateauComparer` and `compare.rs` compare kind, name, description, qualifiers, tags and relationships only; `type` is carried, not compared (DEC-8, DEF-5).
- Q-3: `scripts/byte-identity.sh` walks `find src -name .archicode.yaml` with no skip rule and requires the same exit code; a fixture named so would be refused by the base jar (DEC-9).
- Q-1: unresolvable inside the run; the wave manifest is not written by this stage.

## Lessons Learnt

- Nothing yet.
