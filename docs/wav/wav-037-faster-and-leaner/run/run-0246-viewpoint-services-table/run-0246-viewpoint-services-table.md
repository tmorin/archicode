---
type: run
run: 0246
status: completed
profile: feature
wave: 037
---

# Run 0246: viewpoint-services-table

Wave 037, manifest id W-7 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P3).

## Proof (task-005)

- Grep of the gate (`git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java"`): 6 at a1d196b; 0 in the index now (the six files are deleted and staged).
- `scripts/byte-identity.sh` (base archicode-0.19.0, new working tree 0.29.0-SNAPSHOT) exited 0: workspaces 24; commands compared 380; identical 305; accepted by the exceptions 74; unexpected 0; self-check ok.
- `scripts/byte-identity-exceptions.txt` and `scripts/byte-identity-stdout-changes.txt`: no diff against a1d196b (HEAD) and none in the working tree.
- Not run by this task: `./mvnw verify -DskipITs=false` (the integration tests) and the native image; the native image is proved only by the Native job of CI.

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The ArchiCode model of ArchiCode (`docs/architecture/manifests/archicode.yaml`) gets only a longer description of the element `viewpoint` (it names `TableViewpointService`); no element, coupling or contract is added or changed, so `impact-questions.json` stays as it is. The `CLAUDE.md` of the viewpoint package states the table as it is today.
