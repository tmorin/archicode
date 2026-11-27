---
type: run
run: 0237
status: completed
profile: TDD+pln
wave: 036
---

# Run 0237: application-typed-nodes

Wave 036, manifest id W-4 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P2).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped on three tests still written for the old rule (a container holds components only), fixed in the tree, and on the uncommitted page (`--statements HEAD`):

- `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false` (64 integration tests), `npm run format:check`, `lint`, `editor:check`: green.
- `scripts/byte-identity.sh`: 24 workspaces, 380 commands, 0 unexpected, the exceptions files unchanged.
- `npm run test:unit` after the commit of the run: 3671 tests, 3670 pass, 1 skipped, 0 fail; `npm run test:coverage`: the figure holds the floor.
