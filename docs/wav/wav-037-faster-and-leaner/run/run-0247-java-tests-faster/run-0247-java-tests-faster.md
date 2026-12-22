---
type: run
run: 0247
status: completed
profile: feature
wave: 037
---

# Run 0247: java-tests-faster

Wave 037, manifest id W-8 (`docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md`, phase P3).

## Figures before any change (task-001)

Unchanged tree, `./mvnw verify` on JDK 25, caches warm, BUILD SUCCESS, 2005 tests, 0 failures, 2 skipped.

- Wall time of `./mvnw verify`: 4:29 (Maven total 04:28 min).
- Surefire time of the unit tests (sum of the `time` of `target/surefire-reports/TEST-*.xml`): 214 s.
- Coverage, `target/jacoco-report/jacoco.csv` summed over the bundle (missed / covered): instructions 847 / 40267, branches 347 / 3609, lines 164 / 7628.
- The file is kept as `docs/wav/wav-037-faster-and-leaner/run/run-0247-java-tests-faster/jacoco-before.csv`.

## Canonical impact

None: the TDD names no `CI-arc-n` or `CI-dom-n` item, the repository has no `docs/arc`, `docs/dom` or `docs/bkg` register, and no analysis is fulfilled by this run. The change is in the Java tests (`CliHarness`, the split of the mistake sweep, `TestFolders`) and in the Java job of CI (the PlantUML jar); no element, coupling or contract of `docs/architecture` is added or changed. Two Surefire forks were tried and refused: Quarkus writes and removes `target/test-classes/*.idx`, which the other fork scans, and the time did not fall; the `pom.xml` is unchanged.

## Figures after the change (task-008)

- `grep -rl "new CommandLine(" src/test/java | grep -vc CliHarness` prints 0 (14 before). `CliHarness` offers `run` and `commandLine` and is public, so the tests of the other packages use it; one private `copy` remains in `StoriesNotEmptyTest` on purpose, because it skips the `views` folder, which `TestFolders.copyTree` does not.
- `MistakeSweepTest` is gone: one base class `MistakeSweep` and three classes (`MistakeSweepExamplesTest`, `MistakeSweepBrightcartTest`, `MistakeSweepModelTest`) with a partition guard (`MistakeSweepPartitionTest`); 1572 mutated workspaces in total, as before. The three classes take 22 s, 25 s and 36 s in the run below (the single class took 68 s in a stale report of the same folder).
- Two Surefire forks were tried three times and refused: Quarkus writes and removes `target/test-classes/*.idx` and a second fork scanning the same folder fails (`NoSuchFileException`); the wall time did not fall (11 to 12 minutes with the forks on a loaded host). The `pom.xml` is unchanged, so there is no `forkCount`; the criterion of the wave was amended to say so.
- The Java job of CI downloads the pinned PlantUML jar (SHA-1 checked) and exports `PLANTUML_JAR`; the render test of `HyphenIdViewsTest` fails instead of skipping in CI when the jar is missing. The CI job and the native image were not run here: only a pull request proves them.
- `./mvnw verify -DskipITs=false` on JDK 25: BUILD SUCCESS, 8:54 minutes with the integration tests (64, 0 failures); the 4:29 of the figures before were taken without them, so the two times are not comparable. The unit tests alone sum to about 340 s of Surefire time on a host at load average 3 to 4, against 214 s on a quiet host before: no gain is shown, since the forks were refused and the split only evens the longest class.
- JaCoCo, summed (missed / covered): instructions 859 / 39790, branches 342 / 3558, lines 168 / 7544, against 847 / 40267, 347 / 3609, 164 / 7628 before. The covered counts are lower because other runs of the wave removed 339 lines of `src/main/java` in between (the viewpoint services table); the missed counts stay within 12 instructions and the floors of `jacoco:check` hold. After the tests of the batch request and the removal of two unused overloads, which the gate of the phase led to: 830 / 39804, 335 / 3565, 160 / 7550, better than before the wave on the three missed counts and on the line, branch and instruction shares.
- `scripts/byte-identity.sh`: exit 0 (24 workspaces, 380 commands, 0 unexpected); the exception files have no diff against a1d196b.
