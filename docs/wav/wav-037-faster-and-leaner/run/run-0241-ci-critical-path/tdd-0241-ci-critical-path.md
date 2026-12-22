---
type: tdd
run: 0241
status: proposed
wave: 037
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: CI critical path

## Summary

The Firefox end-to-end job runs as four Playwright shards, and the toolchain set-up repeated in the CI jobs moves into one composite action, `.github/actions/setup-toolchain`. No test, output or publishing step changes.

## Scope

In: `.github/workflows/ci-build.yaml` (jobs `Java`, `Page`, `E2E`, `Native`), `.github/actions/setup-toolchain/action.yml`, a node test of the two shapes, `.github/CLAUDE.md`, `src/test/CLAUDE.md`.
Out: the jobs `Build`, `Release`, `Publish`, the specs and `playwright.config.js`, `scripts/changes.mjs`, kernel and Java work (other runs).

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-2 and criteria 3, 4 and 5 of the P1 gate of the wave plan (P1-3, P1-4, P1-5). P1-1 and P1-2 belong to W-1.

## Technical Goals

- TG-1: the slowest Firefox job is faster than the Java job.
- TG-2: the JDK, Node and Rust set-up of `Java`, `Page`, `E2E` and `Native` is written once.

## Non-Goals

No reordering or renaming of spec files, no change of workers or retries, no new third-party action, no change of the publishing jobs.

## Assumptions

- ASM-1: the figures of the pull request run 46164530591 are representative: `E2E (firefox)` 443 s (363 s of tests, 80 s of set-up), `Java` 344 s, `E2E (chromium)` 320 s, `E2E (webkit)` 274 s. Checked on the wave's pull request (wave Completion Criteria).
- ASM-2: a composite action runs the post steps of the actions it uses (the caches are saved). Proven only by the pull request run.

## Constraints

- CON-1: Playwright shards whole files in file order while `fullyParallel` is false.
- CON-2: a `workflow_dispatch` builds the sources of a tag in `Native`; an older tag does not hold the composite action.
- CON-3: the wave does not run CI: only the shape is proved during the run (wave Risks).
- CON-4: the gate commands `scripts/bench.sh` and `scripts/byte-identity.sh` and the Maven ones need `JAVA_HOME` of a JDK 25 in the environment that replays them.

## Current State

`ci-build.yaml` has 775 lines. `E2E` is a matrix over `[chromium, firefox, webkit]`. The "Cache the Rust toolchain" step is written in `Java`, `Page`, `E2E`, `Build` and `Native`; the Node set-up in the same five; the JDK set-up in `Java`, `E2E` and `Build`. `changes.mjs` rule R-06 runs all four parts on a change under `.github/**`. `changes-map.test.js` and `site.test.js` read the workflow text; neither reads the set-up steps.

## Proposed Design

- DEC-1: shard Firefox, do not skip the walks
  - Decision: the `E2E` matrix is an `include` list of `chromium`, `webkit` and `firefox` with `shard: 1` to `4`; the run step adds `--shard=<n>/4` for Firefox.
  - Rationale: measured per file on run 46164530591, two or three shards put 280 s of the 363 s in shard 1 (it holds `changes-walk` 97 s, `diagram-address` 51 s and `diagram-toolbar` 80 s), a job of about 360 s, still the slowest. Four shards give 200, 80, 49 and 34 s of tests, a job of about 280 s, under `Java` (344 s).
  - Alternatives considered: 2 shards (the wave default, too unbalanced); skip the walks on Firefox (gains 97 s only, loses coverage); two jobs split with `--grep` and `--grep-invert` (a hand-kept pattern); `PWTEST_SHARD_WEIGHTS` (undocumented).
  - Tradeoffs: four runners instead of one, 80 s of set-up each; a new spec file can shift the balance.
  - Linked PRD IDs: P1-3.
- DEC-2: one composite action, `.github/actions/setup-toolchain/action.yml`
  - Decision: inputs `java` (default `'false'`), `maven-cache` (default `''`), `npm-ci` (default `'false'`); steps: JDK 25 temurin when `java == 'true'`, Node 22 with the npm cache, the Rust toolchain cache with its current key, `npm ci` when asked.
  - Rationale: one place for the versions and the cache key.
  - Alternatives considered: a reusable workflow (cannot share steps inside a job); the Maven cache inside the action (the two keys differ on purpose, they stay in the jobs).
  - Tradeoffs: each caller needs a checkout before it.
  - Linked PRD IDs: P1-3.
- DEC-3: `Build` keeps its inline set-up
  - Decision: the `Build` job is byte for byte unchanged.
  - Rationale: the wave's non-goal on the publishing jobs; its set-up steps are conditional on `PUBLISHES`, run without a checkout on a pull request (a local action could not load) and are proven only on main or a tag.
  - Alternatives considered: move them too, with a conditional checkout.
  - Tradeoffs: its Rust cache key stays a second copy; the node test compares the two.
  - Linked PRD IDs: P1-3.
- DEC-4: `Native` uses the action from the scripts checkout
  - Decision: its sparse checkout in `.release-scripts` adds `.github/actions`, and it calls `./.release-scripts/.github/actions/setup-toolchain` (no `java`: Mandrel stays).
  - Rationale: CON-2.
  - Alternatives considered: leave `Native` inline.
  - Tradeoffs: a path unlike the other three jobs.
  - Linked PRD IDs: P1-3.

## Repository Impact

- IMP-1: `.github/actions/setup-toolchain/action.yml`, additive (P1-3).
- IMP-2: `.github/workflows/ci-build.yaml`, modify: `Java`, `Page`, `E2E`, `Native` (P1-3). The result has under 775 lines.
- IMP-3: `src/test/javascript/ci-workflow.test.js`, additive: the shape of DEC-1 to DEC-4 (P1-3, P1-5). Text-based as `changes-map.test.js` is; no YAML library is added.
- IMP-4: `.github/CLAUDE.md` and `src/test/CLAUDE.md`, modify: the E2E matrix, the action and the scripts checkout of `Native`, as the state of the code.

## Canonical Impact

None. `docs/CLAUDE.md` declares no `arc` or `dom` register (the file does not exist), and the model in `docs/architecture` holds no CI element.

## Data Model and Contracts

- CTR-1: inputs of the composite action (DEC-2); strings, compared with `'true'`. Each `run` step of the action declares `shell: bash`: GitHub refuses a composite step without it, and a YAML parse does not see that.
- CTR-2: check and artifact names. Current: `E2E (firefox)`, `e2e-results-firefox`. Proposed: the job keeps no `name:`, so GitHub names each entry from its matrix values: `E2E (chromium)` and `E2E (webkit)` as today, `E2E (firefox, <n>)` for the shards; artifacts `e2e-results-<project>` and `e2e-results-firefox-<n>` (two jobs cannot upload one name). `Build` reads `needs.E2E.result`, which aggregates the six jobs, unchanged.

## Interfaces and Behavior

- IF-1: `npm run test:e2e -- --project=firefox --shard=<n>/4` runs one shard locally. `npm run test:e2e` is unchanged.
- IF-2: `Java` calls the action with `java: 'true'` and `maven-cache: maven`; `E2E` with `java: 'true'` and `npm-ci: 'true'`; `Page` with `npm-ci: 'true'`; `Native` with no input.

## Flows and Processing Logic

- FLOW-1: pull request. `Changes` asks for `E2E`; six matrix jobs run with `fail-fast: false`; a failed shard uploads its own artifact and makes `E2E` `failure`; `Build` goes red as today (P1-3).

## Reliability, Performance, and Scalability

Expected pipeline: `Java` becomes the slowest part (about 344 s), against 443 s of Firefox today. The browser cache key stays per project, so the four shards share it (a concurrent save is only a warning).

## Security and Privacy

No new permission, secret or third-party action.

## Observability and Verification

`node --test src/test/javascript/ci-workflow.test.js src/test/javascript/changes-map.test.js src/test/javascript/site.test.js`, a YAML parse of both files, `wc -l` under 775, then the suite of the pln. The wall times are read on the wave's pull request.

## Deployment and Rollout

CI configuration only. Rollback: revert the commit. The publishing paths are untouched.

## Risks and Tradeoffs

- RISK-1: the composite action or a matrix expression fails only on GitHub (CON-3). Mitigation: on this pull request R-06 runs all four parts, and `Native` runs as on every pull request.
- RISK-2: a spec added early in file order unbalances the shards. Mitigation: the job durations are visible; change the shard count.
- RISK-3: a branch protection that requires `E2E (firefox)` by name would wait for ever. `Build` is the name documented as the required check.

## Open Questions

None. Q-1 (shard or skip) is DEC-1, Q-2 (how many shards) is DEC-1, resolved from `--shard --list` and the job log; Q-3 (the publishing jobs) is DEC-3.

## Deferred Work

- DEF-1: rebalancing by test duration.

## File Placement and Frontmatter

This file, in the run directory, with `run: 0241` and `wave: 037`.
