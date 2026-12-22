---
type: prg
status: active
run: 0241
wave: 037
---

# Progress Log: Run 0241

## Start points

- repo: .; ref: refs/heads/wav-037-faster-and-leaner; sha: 294a8a36a742ac3f65f81c1b96d24a4265595a9a

## Log
- 2026-12-20: Stage 4: TDD and reduced pln drafted (2 tasks: composite action with four Firefox shards, then docs), open questions resolved, pln parses and was checked against the TDD and the repository; drafted and self-checked by one design agent; P1 gate confirmed as data with 11 commands and 4 readings; no blocker, no gate conflict
- 2026-12-20: design check of run 0241 ok
- 2026-12-20: Stage 5: KDML review of the TDD and pln by an agent apart from the drafter: fixes applied (composite run steps declare shell, E2E keeps GitHub's default check names, doc sentences to change named, two inaccurate statements corrected); gate checks of P1 unchanged; design check green, no gate conflict, no blocker
- 2026-12-20: implement workflow generated with cost profile low-cost. Overrides of declared tiers (1): settings from .claude/run-management.yaml: repos=main:per-run. Human gate required for: no task. Autonomy override: none.
- 2026-12-20: Stage 11: Stage 11 verification: suite green, newly launched (export JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) && ./mvnw test-compile pmd:check && ./mvnw verify -DskipITs=false && npm run test:unit && npm run format:check && npm run lint; tree 12dc2b9df2fe3f339e78d8683fa2163e53d2103c; exit 0; 1415s); scripts/byte-identity.sh exit 0 (380 compared, 0 unexpected), its exception files unchanged since a1d196b; workflow 719 lines, four Firefox shards, composite action present (untracked until the commit: git ls-files counts it 1 with a scratch index); Build, Release, Publish unchanged; both task verification commands pass; no canonical impact, no backlog directory; CI behaviour is read on the pull request only; all criteria hold

## Findings

- Q-1 and Q-2 resolved (TDD DEC-1): four Firefox shards. From the log of job 141039073397 (run 46164530591) and `playwright test --shard=n/N --list`: with 2 or 3 shards the first holds 280 s of 363 s of tests; with 4 the largest holds 200 s.
- Q-3 resolved (TDD DEC-3): the Build job keeps its inline set-up (publishing job, wave non-goal).
- The gate replay needs JAVA_HOME of a JDK 25 in its environment (bench.sh, byte-identity.sh and the Maven commands).
- Stage 5 review, kept as they are (S0/S1): the pln repeats each verification in its task catalog and its assignment plan (template shape); the P1 gate checks need no new confirmation (the shape readings of criterion 3 cannot be commands, no backtick span of it proves them).
