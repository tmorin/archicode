---
type: prg
status: active
date: 2026-11-24
related:
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
wave: 036
---

# Progress Log: free-node-types

## Log

- 2026-11-24: wave drafted from two read-only studies of the application and technology layers; waiting for the author's review of the decomposition.
- 2026-11-25: step 1 (phase P1) = W-1; cost profile low-cost; overrides of declared tiers: gate P1: a member run is sensitive, the gate agent takes the elevated pair sonnet/high | gate P2: a member run is sensitive, the gate agent takes the elevated pair sonnet/high | run W-2 declared hard_judgment with a delegation_reason: verification agent raised to sonnet/high; executor kept at sonnet/high | run W-4 declared hard_judgment with a delegation_reason: verification agent raised to sonnet/high; executor kept at sonnet/high | settings from .claude/run-management.yaml: profile=low-cost, repos=main:when-needed; autonomy override: none; tiers: W-1 standard (sonnet, effort high); runs execute one after another in this worktree; one leaf agent per run (run-management:run-executor); written before dispatch by the generated workflow.
- 2026-11-26: step 1: W-1 NOT verified (W-1: implement workflow returned blocked: final check not clean {"run_status":"in-progress","pln_status":"blocked","check_run_exit":1,"named":"missing Verification: no Verification section; missing pln: execution_manifest.status is 'blocked', run is recorded completed","unmet":["Full suite failed: ./mvnw verify -DskipITs=false (6 of 1930 tests fail); later steps of the chain (npm run test:unit, test:coverage, format:check, lint, editor:check) did not run","Run status is in-progress, not completed","Plan execution_manifest.status is blocked; summary status pending","No Verification section in the run document"],"failure":{"command":"./mvnw verify -DskipITs=false","item":"NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection (also BrightcartNegativeCasesTest.shouldGiveTheSentenceOfTheCase [13],[14],[28], LayeredPlateauTest.shouldTreatAPlateauKeyOfTheContentAsAnyUnknownKey, GuideTest.twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile; 6 failures of 1930 tests)","suggestion":"Register NodeTypes, NodeTypes$Found and NodeTypes$Problems in reflect-config.json, update the expected known-key sentences that now include `type`, and regenerate the golden guide file."}}): [{"id":"W-1","verified":{"run":"0234","status":"in-progress","check_run_exit":1,"check_run_named":"missing Verification: no Verification section; missing pln: execution_manifest.status is 'blocked', run is recorded completed","manifest_run_ok":true,"note":"pln-0234 execution_manifest status: 'blocked'. Run directory exists. Manifest line for W-1 (node-type-registry) holds `run: 0234`."}}]
- 2026-11-26: workflow stopped, state blocked: run not verified completed ["W-1: implement workflow returned blocked: final check not clean {\"run_status\":\"in-progress\",\"pln_status\":\"blocked\",\"check_run_exit\":1,\"named\":\"missing Verification: no Verification section; missing pln: execution_manifest.status is 'blocked', run is recorded completed\",\"unmet\":[\"Full suite failed: ./mvnw verify -DskipITs=false (6 of 1930 tests fail); later steps of the chain (npm run test:unit, test:coverage, format:check, lint, editor:check) did not run\",\"Run status is in-progress, not completed\",\"Plan execution_manifest.status is blocked; summary status pending\",\"No Verification section in the run document\"],\"failure\":{\"command\":\"./mvnw verify -DskipITs=false\",\"item\":\"NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection (also BrightcartNegativeCasesTest.shouldGiveTheSentenceOfTheCase [13],[14],[28], LayeredPlateauTest.shouldTreatAPlateauKeyOfTheContentAsAnyUnknownKey, GuideTest.twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile; 6 failures of 1930 tests)\",\"suggestion\":\"Register NodeTypes, NodeTypes$Found and NodeTypes$Problems in reflect-config.json, update the expected known-key sentences that now include `type`, and regenerate the golden guide file.\"}}"]

## Findings

- The Rust kernel reads references, `layer`, `applications` and `uses`, not the value of the kind.
- Hard-coded kinds sit in `ManifestKind`, `ManifestSchema`, `Nesting`, `Item.Kind`, `KernelGraph`, `RenderingShape`, `DanglingReferences`, `Removal`, `GetGraphQuery`, `LayerLoader` and the editor mirror `read-schema.js`.

- W-1 changes on purpose the sentences that list the known keys: `type` joins the element keys and `node-types` the settings keys (negative cases, `LayeredPlateauTest`, the editor tests, the manual and the guide golden file follow).
- The order in which `query graph` lists some elements follows the Lombok hash of `AbstractElement`; the new `type` field changed it in 15 cases of `byte-identity.sh`. The field is excluded from `equals` and `hashCode` (`@EqualsAndHashCode.Exclude`), which restores the base order (22 workspaces, 356 commands, 0 unexpected). The order stays accidental; a deterministic order would differ from the base and needs declared exceptions.
- The plan of W-1 lacked `reflect-config.json`, the guide golden file and the editor paths in `likely_paths`; the plans of W-2 and W-4 lack the editor paths too.

## Lessons Learnt

- A field added to a base class of the model can reorder outputs through the generated hash: run `byte-identity.sh` before the final check.
