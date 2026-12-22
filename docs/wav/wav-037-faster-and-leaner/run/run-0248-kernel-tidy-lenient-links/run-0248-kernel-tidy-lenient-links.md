---
type: run
run: 0248
status: completed
profile: feature
wave: 037
---

# Run 0248: kernel-tidy-lenient-links

Wave 037, manifest id W-9 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P3).

## Proof of unchanged outputs (task-006, 2026-12-21)

- Line counts: `MapLinks.java` 97 lines (against 142), `map-links.js` 104 lines (against 110).
- `src/test/javascript/viewpoint-kernel/map-links-cases.json`: 0 removed lines against a1d196b.
- Shortstat under `src/test/javascript` against a1d196b: 157 files changed, 2134 insertions(+), 3149 deletions(-); net deletion 1015 (against the merge base: 1015, at least 1,000).
- `scripts/byte-identity.sh` exit 0: 24 workspaces, 380 commands compared, 305 identical, 74 accepted by the exceptions, 0 unexpected, self-check ok.
- Diff of `scripts/byte-identity-exceptions.txt` and `scripts/byte-identity-stdout-changes.txt` against a1d196b: none.
- The native image was not built.

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The kernel now reports the links and highlights it drops and the hosts no longer filter them; the entries of the kernel and the contracts that the model of `docs/architecture` holds are not added or changed, so the model and `impact-questions.json` stay as they are.
