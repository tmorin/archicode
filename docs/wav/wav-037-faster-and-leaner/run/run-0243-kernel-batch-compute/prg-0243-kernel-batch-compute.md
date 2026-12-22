---
type: prg
status: active
run: 0243
wave: 037
---

# Progress Log: Run 0243

## Start points

- repo: .; ref: refs/heads/wav-037-faster-and-leaner; sha: 9210957ddc7ddb2bfbdd0657896848cbc6e34249

## Log
- 2026-12-21: Stage 4: TDD drafted (compute_many: one model, N requests, N answers equal to compute; Java prefetch per chunk of 32; editor tab marking in one call; tree keeps quiet), 3 questions resolved, 6-task pln parses, checked against TDD and repository by this agent (a drafter, so no independent review), no gate conflict
- 2026-12-21: design check of run 0243 ok
- 2026-12-21: Stage 5: KDML review of the TDD and pln by a reviewer other than the drafter (independent agent): 9 findings applied (batch is per chunk, layer and viewpoint with one factory per service per chunk since create gets a fresh factory per view; inputOf shared by create and prefetch; top-level error falls back to compute; stories keep create; input keeps focal; call counter DEC-9; model calls from adapter, bridge and presentation; seven entry points in docs; pln task-005 files aligned), pln parses, no gate conflict
- 2026-12-21: implement workflow generated with cost profile low-cost. Overrides of declared tiers (4): settings from .claude/run-management.yaml: repos=main:per-run | stage-11 and final-check: the run holds a sensitive task, both take the elevated pair sonnet/high | task-002 declared standard: verifier raised to sonnet/high (risk high); executor kept at sonnet/medium; no human gate | task-003 declared standard: verifier raised to sonnet/high (risk high); executor kept at sonnet/medium; no human gate. Human gate required for: no task. Autonomy override: none.

2026-12-21 task-001: bench figures and 441-element kernel call count (1002 compute) recorded in run-0243-kernel-batch-compute.md
2026-12-21 task-003: compute_many wired: ViewpointKernel.computeMany/calls, ViewpointFactory.prefetch, KernelViewpointFactory.prefetch with inputOf shared by create (fallback to compute), renderBuiltinViews in chunks of 32 (one factory per viewpoint per chunk); PMD ruleset: JsonNode compared by identity; PMD and 2005 Java unit tests pass
2026-12-21 task-004: markElementTabs asks computeMany once (kernel-bridge.js, diagram-layout.js); test element-tabs-many.test.js passes; lint and editor:check green; format:check flags only two Java files of other tasks.
2026-12-21 task-006: after figures and byte-identity proof recorded in run-0243-kernel-batch-compute.md; 441 elements 23724 ms vs base 27573 ms; byte-identity exit 0, unexpected 0
- 2026-12-21: Stage 11: Stage 11: suite red (not reused, launched once), exit 1 after 1119s, tree 515d6b612d4ae30711ebce947a920d41dc3aedf9, command = the suite of the pln manifest: cargo test, clippy, pmd, mvnw verify -DskipITs=false, test:unit, test:coverage and editor:check green; format:check red on src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java and src/test/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactoryTest.java (Prettier would change them); lint run alone green (exit 0); check_run.py --before-step-end exit 0 after the Canonical impact section was added to the run document; grep compute_many finds files under src/main/java and src/main/editor; exception files unchanged since a1d196b; 441 elements 23724 ms against base 27573 ms; judged unmet
- 2026-12-21: Repair 1: python3 complete_wave.py suite docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute (the suite command of the pln manifest; its step npm run format:check); started
- 2026-12-21: Stage 11: Stage 11 (after one bounded repair): suite green, reused (no new launch), command = the suite of the pln manifest, tree 769a42de55f8e3288ff59beb2bd5466ed9eeed96, exit 0, 1169s; byte-identity.sh rerun exit 0 (workspaces 24, compared 380, identical 305, accepted 74, unexpected 0); exception files unchanged since a1d196b; compute_many found under src/main/java and src/main/editor; CONTRACT_VERSION still 5; check_run.py --before-step-end exit 0; no docs/bkg register; Canonical impact none; bench.sh not rerun (figures of the run document, 441 elements 23724 ms against base 27573 ms, recorded before the format-only repair); judged met
- 2026-12-21: Repair 1: python3 complete_wave.py suite docs/wav/wav-037-faster-and-leaner/run/run-0243-kernel-batch-compute (the suite command of the pln manifest; its step npm run format:check); repaired; Ran prettier --write on KernelViewpointFactory.java and KernelViewpointFactoryTest.java; npm run format:check now exits 0. I did not replay the full suite command.
