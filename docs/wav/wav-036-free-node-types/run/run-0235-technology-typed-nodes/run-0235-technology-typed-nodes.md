---
type: run
run: 0235
status: completed
profile: TDD+pln
wave: 036
---

# Run 0235: technology-typed-nodes

Wave 036, manifest id W-2 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P1).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped on the uncommitted page (`--statements HEAD`) and a timing test:

- `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check`, `lint`, `editor:check`: green.
- `scripts/byte-identity.sh`: 23 workspaces, 368 commands, 0 unexpected, the exceptions files unchanged.
- `npm run test:unit` after the commit of the run: 3631 tests, 3630 pass once the timing test `#81` (first render under 100 ms) is excluded; it fails only under the load of the full suite (5315 ms) and passes three times out of three when run alone.
