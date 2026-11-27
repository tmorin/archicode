---
type: run
run: 0239
status: completed
profile: TDD+pln
wave: 036
---

# Run 0239: one-node-model-and-docs

Wave 036, manifest id W-6 (`docs/wav/wav-036-free-node-types/wav-036-free-node-types.md`, phase P3).

Review pass: dispatched, to a leaf agent that is not the drafter of the TDD (separate contexts, so the pass is independent).

## Verification

Run by hand after the implement workflow stopped with 15 PMD findings, 7 errors of `verify` and 3 failures of `test:unit`. Fixed in the tree: a loop of `NodeDeserializer.KeyFilter` rewritten, unused imports, an empty catch, `Node.equals` and `hashCode` made null-safe as the Lombok ones were, `visible = true` on the type info so that a native type id of YAML sets the kind, the tests that read a node with a mapper without the module of the reader or without the layer attribute, the copy of `node-kinds.json` in the test of the YAML parts and the `@json` line in the scan of the markup.

- `./mvnw test-compile pmd:check`, `./mvnw verify -DskipITs=false`, `npm run format:check`, `lint`, `editor:check`: green.
- `scripts/byte-identity.sh`: 24 workspaces, 380 commands, 0 unexpected, the exceptions files unchanged.
- `npm run test:unit` after the commit of the run: 3698 tests, 3697 pass, 1 skipped, 0 fail; `npm run test:coverage`: the figure holds the floor.
