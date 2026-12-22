---
type: wave
wave: 037
status: completed
date: 2026-12-20
related:
  - docs/wav/wav-037-faster-and-leaner/wbc-037-faster-and-leaner.md
  - docs/wav/wav-036-free-node-types/wav-036-free-node-types.md
  - https://claude.ai/artifact/VeTiNp8VVirZBHkir2VTj2
---

# Wave 037 — Faster and leaner

## Purpose

On the same machine, `views generate` and the editor's rebuild after an edit on large workspaces are faster than with the released 0.28.0 jar, and a committed benchmark prints both figures. The editor boots without its 0.1 s decode of the kernel, and the Firefox end-to-end job no longer sets the pace of CI. The tests share their helpers and the viewpoint layer is one table. A recorded decision, backed by a pilot, says whether the rules written in both Java and JavaScript move into the kernel. Every output and every sentence of 0.28.0 is unchanged.

## Non-Goals

- No change of any output on a shipped workspace. `scripts/byte-identity.sh` stays green, and the wave leaves `scripts/byte-identity-exceptions.txt` and `scripts/byte-identity-stdout-changes.txt` unchanged.
- No change of any warning or error sentence. The shared cases files may gain cases but lose or change no line.
- No stateful kernel: the kernel keeps "no memory between calls". A new entry is additive, and the existing `compute` stays.
- No move of the YAML reader or the text patching into the kernel. No move of rule families beyond the one pilot.
- No change of the publishing steps (`Build`, `Release`, `Publish`) of `ci-build.yaml`. They are proven only on main or a tag.
- No DOM-patching rewrite of the editor redraw.
- No fix of issue #216, no tag and no release.

## Decision Prerequisites

None open. The author asked for this wave from the review. The choices the review recommended are taken as the wave's shape: measure first, a batch entry rather than a session, Firefox first in CI, and a pilot rather than a bulk move of rules.

## Open questions

Each has a proposed default. None blocks the start.

- **How the benchmark gets the 0.28.0 jar.** Default: the way `scripts/byte-identity.sh` gets its base jar (`git archive` of a tag, built once and cached outside the repository), with `--base-tag archicode-0.28.0`.
- **Where the synthetic workspaces of 111, 221 and 441 elements come from.** Default: a generator committed under `scripts/`, run by the benchmark, with nothing generated committed.
- **How to take Firefox off the critical path.** Default: shard the Firefox project in two in the E2E matrix. W-2 may instead run the two thirty-press walks of `changes-walk.spec.js` on Chromium only, and must say why in its run document.
- **Which compiler setting the kernel keeps.** It is chosen by the benchmark among `"z"`, `"s"` and `3`, with and without a pinned `wasm-opt`, in W-3. Default when no setting is faster by at least 10%: keep `"z"`.
- **Whether the editor also needs a per-plateau layer cache.** Default: W-5 adds it only if more than 100 ms remains at 591 elements in the harness after the kernel fix.

## Wave Manifest

```yaml
wave_manifest:
  wave: 037
  slug: faster-and-leaner
  status: completed
  sources: []
  phases:
    - id: P1
      name: Measure and quick wins
      gate:
        criteria:
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` exits 0 and prints, for each case, the base time and the new time: `views generate` on the synthetic workspaces of 111, 221 and 441 elements and on `docs/architecture`; the kernel entries `compute` (Brightcart map), `quiet`, `compare` and `apply_patches` (on `src/test/resources/replaces-large-pair`); and the editor kernel load (decode and instantiate)'
          - '`grep -c "Uint8Array.from(atob" src/main/editor/model/kernel-bridge.js` prints 0 (1 at a1d196b), and the bench line of the editor kernel decode reads under 15 ms (8 ms measured with a plain loop during the review)'
          - 'in `.github/workflows/ci-build.yaml`, the Firefox E2E tests run as two or more shards, or the walks of `src/test/e2e/changes-walk.spec.js` are skipped on Firefox with a comment that says why; the toolchain set-up repeated across jobs lives in a composite action under `.github/actions/` (`git ls-files .github/actions | wc -l` prints at least 1; 0 at a1d196b), and `wc -l < .github/workflows/ci-build.yaml` prints less than 775 (775 at a1d196b)'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
    - id: P2
      name: Kernel speed
      gate:
        criteria:
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`; the run documents of W-3, W-4 and W-5 each record the bench figures before and after their change'
          - 'the kernel exports a batch entry `compute_many`, which the command line uses to generate views and the editor uses to mark its element tabs: `grep -rl compute_many src/main/java src/main/editor` lists at least one file under each folder; the existing `compute` still exists and its contract version is unchanged or raised additively, as the kernel README says'
          - 'W-3 records in its run document the setting it kept (opt-level and `wasm-opt`), with the bench time and the `.wasm` size of each tried setting'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
          - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
    - id: P3
      name: Leaner code
      gate:
        criteria:
          - '`git diff --shortstat origin/main...HEAD -- src/test/javascript` shows at least 1,000 more lines deleted than inserted (measured at 1,017 once every block repeated in five files or more is moved; the review had estimated 3,150 duplicate lines, many differing in small ways)'
          - 'the viewpoint layer is one table: `git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java"` prints 0 (6 at a1d196b), and `query views` and `views generate` on every shipped workspace are unchanged (byte-identity below)'
          - 'every CLI test goes through `CliHarness`: `grep -rl "new CommandLine(" src/test/java | grep -vc CliHarness` prints 0 (14 at a1d196b); the slowest Java test class (`MistakeSweepTest`, 68 to 75 s) is split into classes that run one after another (two forks were tried and cannot work with Quarkus: both write `target/test-classes/*.idx`; the run document of W-8 records it) and the Java coverage is no lower than at a1d196b (JaCoCo, summed over `target/jacoco-report/jacoco.csv`: at most 847 instructions, 347 branches and 164 lines missed; the covered counts follow the size of `src/main/java`); `HyphenIdViewsTest.plantumlRendersEveryViewOfTheFixtures` runs in the Java CI job (a `PLANTUML_JAR` is given there) or has moved to the integration tests'
          - 'the kernel reports the links and highlights it drops, and the hosts no longer filter them: `MapLinks.java` and `map-links.js` are shorter than at a1d196b (142 and 110 lines), and `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/map-links-cases.json | grep -c "^-[^-]"` prints 0'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
          - '`cd src/main/rust/viewpoint-kernel && cargo test && cargo clippy --all-targets -- -D warnings`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
    - id: P4
      name: Decide
      gate:
        criteria:
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/bench.sh --base-tag archicode-0.28.0` prints a new time lower than the base time, both for `views generate` at 441 elements and for `apply_patches` on `replaces-large-pair`'
          - 'the run document of W-10 records a decision on the other rule families (move them, move some, or keep them twinned), with the lines removed and added and the bench time of the pilot; `git diff a1d196b HEAD -- src/test/javascript/viewpoint-kernel/node-type-cases.json src/test/javascript/viewpoint-kernel/node-type-look-cases.json | grep -c "^-[^-]"` prints 0'
          - 'the run document of W-11 records a Playwright timing of a fold, an unfold and a switch between two views on `replaces-large-pair`, before and after its change; the diagram cache in `src/main/editor/presentation/diagram-page.js` holds more than one scene'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock scripts/byte-identity.sh` exits 0, and `git diff a1d196b HEAD --stat -- scripts/byte-identity-exceptions.txt scripts/byte-identity-stdout-changes.txt` prints nothing'
          - '`JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw test-compile pmd:check`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock ./mvnw verify -DskipITs=false`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:unit`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run test:coverage`, `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run editor:check`, `npm run format:check` and `JAVA_HOME=$(ls -d ~/.sdkman/candidates/java/25* | head -1) flock /tmp/archicode-gate.lock npm run lint` exit 0'
  runs:
    - id: W-1
      slug: bench-harness
      phase: P1
      depends_on: []
      run: 0240
      delegation: standard
      likely_paths:
        - 'scripts/**'
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/test/javascript/**'
        - 'src/test/CLAUDE.md'
        - 'package.json'
      focus: 'see, on my own machine, how long the current build takes against 0.28.0 on each slow path, and boot the editor without the 0.1 s decode'
    - id: W-2
      slug: ci-critical-path
      phase: P1
      depends_on: []
      run: 0241
      delegation: standard
      likely_paths:
        - '.github/workflows/ci-build.yaml'
        - '.github/actions/**'
        - '.github/CLAUDE.md'
        - 'playwright.config.js'
        - 'src/test/e2e/**'
      focus: 'stop waiting on the Firefox job for every pull request, and write the toolchain set-up of CI once'
    - id: W-3
      slug: kernel-hot-paths
      phase: P2
      depends_on: [W-1]
      run: 0242
      delegation: standard
      likely_paths:
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/rust/viewpoint-kernel/embed.sh'
        - 'scripts/**'
      focus: 'make one view cheaper inside the kernel: the right compiler setting, no rebuild per closed box, shared relationship sets, fewer allocations'
    - id: W-4
      slug: kernel-batch-compute
      phase: P2
      depends_on: [W-1]
      run: 0243
      delegation: standard
      touches:
        - contract
      likely_paths:
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/java/io/morin/archicode/viewpoint/**'
        - 'src/main/java/io/morin/archicode/cli/GenerateViewsCommand.java'
        - 'src/main/editor/model/kernel-bridge.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/main/editor/presentation/diagram-page.js'
        - 'src/test/**'
      focus: 'generate all the views of a workspace with the model sent to the kernel once, and mark the editor tabs with one call'
    - id: W-5
      slug: large-layer-edits
      phase: P2
      depends_on: [W-1]
      run: 0244
      delegation: standard
      likely_paths:
        - 'src/main/rust/viewpoint-kernel/src/patch.rs'
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/editor/model/layer-loader.js'
        - 'src/test/javascript/viewpoint-kernel/performance-budget.test.js'
        - 'src/test/**'
      focus: 'edit a 591-element layered workspace without the editor stalling after each change'
    - id: W-6
      slug: shared-node-test-helpers
      phase: P3
      depends_on: []
      run: 0245
      delegation: standard
      likely_paths:
        - 'src/test/javascript/**'
      focus: 'write a node test without copying open, fakeLayout, walk, filesOf, click, lineDiff or loadEmbeddedKernel into it'
    - id: W-7
      slug: viewpoint-services-table
      phase: P3
      depends_on: []
      run: 0246
      delegation: standard
      likely_paths:
        - 'src/main/java/io/morin/archicode/viewpoint/**'
        - 'src/main/resources/META-INF/**'
        - 'src/test/java/io/morin/archicode/viewpoint/**'
        - 'docs/architecture/**'
        - 'src/main/java/io/morin/archicode/viewpoint/CLAUDE.md'
      focus: 'find the four viewpoints in one table instead of three copies of one class and three unused property classes'
    - id: W-8
      slug: java-tests-faster
      phase: P3
      depends_on: []
      run: 0247
      delegation: standard
      likely_paths:
        - 'pom.xml'
        - 'src/test/java/**'
        - 'src/test/resources/application.properties'
        - '.github/workflows/ci-build.yaml'
        - 'src/test/CLAUDE.md'
      focus: 'run the Java tests in parallel forks through one CLI harness, with the kernel classes out of coverage instrumentation and the PlantUML render test run in CI'
    - id: W-9
      slug: kernel-tidy-lenient-links
      phase: P3
      depends_on: []
      run: 0248
      delegation: standard
      touches:
        - contract
      likely_paths:
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/java/io/morin/archicode/viewpoint/kernel/**'
        - 'src/main/editor/model/map-links.js'
        - 'src/main/editor/presentation/diagram-layout.js'
        - 'src/test/**'
      focus: 'let the kernel say which links and highlights it dropped, so neither host filters them, and remove the repeated blocks of the kernel'
    - id: W-10
      slug: node-type-rules-pilot
      phase: P4
      depends_on: []
      run: 0249
      delegation: standard
      touches:
        - contract
      likely_paths:
        - 'src/main/rust/viewpoint-kernel/**'
        - 'src/main/java/io/morin/archicode/**/NodeTypes.java'
        - 'src/main/editor/model/node-types.js'
        - 'src/test/**'
      focus: 'learn, from one small family moved into the kernel, whether the rules written in both Java and JavaScript should live once'
    - id: W-11
      slug: editor-redraw
      phase: P4
      depends_on: []
      run: 0250
      delegation: standard
      likely_paths:
        - 'src/main/editor/presentation/**'
        - 'src/main/editor/composition/**'
        - 'src/main/editor/model/ui-state.js'
        - 'src/main/editor/style.css'
        - 'src/main/editor/assets/**'
        - 'src/test/javascript/**'
      focus: 'fold, unfold and switch views on a large workspace without the page being rebuilt or laid out again for nothing'
```

## Phase P1 — Measure and quick wins

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-1 | `bench-harness` | — | Compare the current build with 0.28.0 on each slow path; boot without the decode | `scripts/bench.sh` builds or reuses the 0.28.0 jar (as `byte-identity.sh` does), generates synthetic workspaces of 111/221/441 elements, and times `views generate`, the kernel entries and the editor kernel load. Replace the base64 decode of `kernel-bridge.js:28` with a plain loop. Document the command in `src/test/CLAUDE.md` | `scripts/bench.sh --base-tag archicode-0.28.0` prints every case; decode under 15 ms |
| W-2 | `ci-critical-path` | — | Stop waiting on Firefox; write the CI set-up once | Shard the Firefox E2E project (or keep the 30-press walks on Chromium only). Move the JDK/Node/Maven/Rust set-up repeated in 4 to 5 jobs into a composite action. Publishing steps untouched | Shards or skip visible in the workflow; `.github/actions/` exists; `ci-build.yaml` shorter than 775 lines |

**Gate:** the benchmark prints every case against 0.28.0. The decode is gone and reads under 15 ms. Firefox is sharded or trimmed, and the set-up is a composite action. Byte-identity and every suite are green.

## Phase P2 — Kernel speed

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-3 | `kernel-hot-paths` | W-1 | One view cheaper inside the kernel | Try `opt-level` `"z"`/`"s"`/`3`, with and without a pinned `wasm-opt`, and keep the winner by the bench. `mark_expandable` stops rebuilding the view per closed box, through a structural test proven equal on the fixtures. `map` reuses `Shared::rels()`, and link refs are parsed once. Hoist the invariants in `compare::candidates`; `parts()` without allocation | Bench before and after; the kept setting with each tried setting's time and size; byte-identity green |
| W-4 | `kernel-batch-compute` | W-1 | Send the model once for many views | A new kernel entry `compute_many` (one model, N requests, N answers), additive to the contract. `GenerateViewsCommand` / `KernelViewpointFactory` use it. The editor's tab marking and empty-diagram checks use it (or `quiet`, where the semantics match) | `grep` finds `compute_many` in both hosts; bench before and after on `views generate` |
| W-5 | `large-layer-edits` | W-1 | Edit a 591-element workspace without stalling | Profile `apply_patches` on `replaces-large-pair` and remove its super-linear work. Tighten the ratio in `performance-budget.test.js` to what the fix reaches. Add a per-plateau layer cache in `layer-loader.js` only if more than 100 ms remains | Bench before and after on `apply_patches`; the budget test passes with its tightened ratio |

**Gate:** the benchmark shows `views generate` at 441 elements and `apply_patches` faster than 0.28.0. `compute_many` is used by both hosts. W-3's choice of setting is recorded with its figures. Byte-identity and every suite, kernel included, are green.

## Phase P3 — Leaner code

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-6 | `shared-node-test-helpers` | — | No more copied test helpers | Move `open` (×51), `fakeLayout` (×14), `walk`, `filesOf`, `click`, `lineDiff` and `loadEmbeddedKernel` into the existing support modules (`harness.js`, `library-page.js`, `layered-folders.js`, `mem-folder.js`) and use them everywhere | Net −1,000 lines or more under `src/test/javascript` against `origin/main` |
| W-7 | `viewpoint-services-table` | — | One table for the viewpoints | Replace `Overview`/`Detailed`/`DeepViewpointService` with one table-driven service. Delete the three `*ViewProperties` classes and their reflect entries. Update the services file, the native resources and `docs/architecture` | The six files are gone; `query views` is byte-identical |
| W-8 | `java-tests-faster` | — | Parallel Java tests through one harness | Two Surefire forks were tried and are unsafe with `@QuarkusTest` (see the run document); the longest class is split instead. Exclude the generated kernel classes from `quarkus-jacoco` if they are instrumented. Split `MistakeSweepTest` per workspace if it stays the longest test. Move the 14 tests that build their own `CommandLine` onto `CliHarness`, with one shared copy helper. Give the Java CI job a `PLANTUML_JAR`, or move `plantumlRendersEveryViewOfTheFixtures` to the integration tests | 0 private `new CommandLine(`; the sweep split; the render test runs in CI |
| W-9 | `kernel-tidy-lenient-links` | — | The kernel reports what it drops | The kernel returns the links and highlights it dropped (`dropped`), so Java `MapLinks` and the editor's `computeMapThroughFacet` loop and list filters can go. One `Groomed` insert helper for the block repeated 3 times, `find_egress`/`find_ingress` merged, a macro for the 5 export wrappers | `MapLinks.java` and `map-links.js` shorter; `map-links-cases.json` loses no line |

**Gate:** at least 1,000 net lines are deleted under `src/test/javascript`. The viewpoint layer is one table. Every CLI test goes through `CliHarness`, the longest Java test is split, and the PlantUML render test runs in CI. The kernel reports dropped links. No sentence is changed, and byte-identity and every suite are green.

## Phase P4 — Decide

| # | Slug | Depends on | Focus | Scope | Exit evidence |
|---|------|------------|-------|-------|---------------|
| W-10 | `node-type-rules-pilot` | — | Decide, from one family, whether the twinned rules move | Move the node-type checks (`node-types.js` 183 lines, `NodeTypes.java` 271 lines) behind a kernel entry. Both hosts call it, and the sentences of `node-type-cases.json` and `node-type-look-cases.json` stay. Record the lines removed and added and the bench time, then decide on the other families | The decision in the run document; both cases files lose no line |
| W-11 | `editor-redraw` | — | No rebuild or relayout for nothing | Time a fold, an unfold and a view switch on `replaces-large-pair` with Playwright. Memoise the left tree HTML on (model version, fold state, selection). Keep 4 to 8 diagram scenes in an LRU. Remove the 12 unused CSS classes. Load CodeMirror on demand if the timing shows it matters | Playwright figures before and after; the scene cache holds more than one entry |

**Gate:** the objective of the business case still holds: the benchmark shows both timings lower than 0.28.0. W-10's decision is recorded with its figures, and no node-type sentence changed. W-11's timings are recorded and the scene cache holds several scenes. Byte-identity and every suite are green.

## Dependency View

```
P1:  W-1 ──┬──> W-3     W-2
           ├──> W-4
           └──> W-5
P3:  W-6   W-7   W-8   W-9          (no edges; they follow P2 by phase order)
P4:  W-10  W-11
```

## Risks

- **Byte-identity of kernel outputs.** W-3, W-4, W-5 and W-9 change the kernel. A structural test in `mark_expandable` that differs from today's rebuild changes which boxes are marked. `scripts/byte-identity.sh`, the saved views and the shared cases are the guard, and each kernel run reruns them.
- **Machine noise in the bench.** The review measured ±30% while other builds ran. The bench runs the base and the new build in the same invocation and reports medians. The gates compare base with new, never a time with a fixed ceiling.
- **CI is proven only on the pull request.** W-2's sharding and composite action cannot be checked during the wave: the P1 gate checks the shape of the workflow. The pipeline wall time is read on the wave's pull request (see Completion Criteria).
- **Coverage plumbing.** W-8's forks write separate JaCoCo files. The merge must keep the reported coverage equal, which the gate checks.
- **The `.wasm` grows if W-3 picks speed.** The editor embeds it as base64. The size is recorded, and the editor opens from disk, so no network is involved.
- **W-10 may conclude "keep them twinned".** That is a valid outcome. The pilot's code then stays only if it removes lines, and the run says so.

## Completion Criteria

- The gates of P1 to P4 hold.
- On the wave's pull request, every CI job is green. The wall time of its pipeline and of the Firefox job is recorded in the wave prg and compared with the PR run measured during the review (7.8 min pipeline, 443 s Firefox).
- The manual and the folder `CLAUDE.md` files describe what changed (the bench command, the `compute_many` entry, the `dropped` output, the test forks) as the state of the code, with no wave history.
- `docs/architecture` reflects the viewpoint table and the new kernel entries, and `ArchitectureDriftTest` and `ArchitectureImpactTest` pass.
