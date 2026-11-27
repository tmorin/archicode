---
type: run
run: 0236
status: completed
profile: TDD+pln
wave: 036
---

# Run 0236: technology-editor-types

Wave 036, manifest id W-3 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P1).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped on the uncommitted page (`--statements HEAD`):

- `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check`, `lint`, `editor:check`: green.
- `scripts/byte-identity.sh`: 23 workspaces, 368 commands, 0 unexpected, the exceptions files unchanged.
- `npm run test:unit` after the commit of the run: 3656 tests, 3655 pass, 1 skipped, 0 fail.
