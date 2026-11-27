---
type: run
run: 0238
status: completed
profile: TDD+pln
wave: 036
---

# Run 0238: application-editor-types

Wave 036, manifest id W-5 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P2).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped on the uncommitted page (`--statements HEAD`). The lint found one more thing, fixed in the tree: the run had copied the body of `declaredTypeRank` into `left-panel.js`, which left that function unused in the page; the call is back.

- `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check`, `lint`, `editor:check`: green.
- `scripts/byte-identity.sh`: 24 workspaces, 380 commands, 0 unexpected, the exceptions files unchanged.
- `npm run test:unit` after the commit of the run: 3693 tests, 3692 pass, 1 skipped, 0 fail; `npm run test:coverage`: the figure holds the floor.
