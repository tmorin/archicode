---
type: run
run: 0234
status: completed
profile: TDD+pln
wave: 036
---

# Run 0234: node-type-registry

Wave 036, manifest id W-1 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P1).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (the Stage 5 KDML review of tdd-0234; the drafter and the reviewer had separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped on six failures, fixed in the tree (reflection entries, four expected sentences, guide golden file, `type` left out of the hash of `AbstractElement`):

- `./mvnw test-compile pmd:check` and `./mvnw verify -DskipITs=false`: green.
- `npm run format:check`, `lint` and `editor:check`: green.
- `scripts/byte-identity.sh --no-build`: 22 workspaces, 356 commands, 0 unexpected.
- `npm run test:unit` (3608 pass, 1 skipped, 0 fail) and `npm run test:coverage` (the figure holds the floor), run after the commit of the run.
