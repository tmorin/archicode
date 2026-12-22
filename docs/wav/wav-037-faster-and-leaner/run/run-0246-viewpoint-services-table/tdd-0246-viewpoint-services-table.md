---
type: tdd
run: 0246
status: proposed
wave: 037
date: 2026-12-21
related:
  - docs/wav/wav-037-faster-and-leaner/wav-037-faster-and-leaner.md
---

# TDD: viewpoint services table

## Summary

The viewpoints `overview`, `detailed`, `deep` and `map` are four classes found through the `ServiceLoader`. Three of them are one class copied: `OverviewViewpointService` and `DeepViewpointService` differ by one string (the name and the default title: `Overview`, `Deep View`), `DetailedViewpointService` adds one filter (only an element that holds something and has children gets a view) and the default title `Detailed View`; `MapViewpointService` is the same two factory methods with no view builder. Three `*ViewProperties` classes (17 lines each) are used by nothing, but have reflect entries. This run replaces the four services by one class, `TableViewpointService`, built from a table of rows (name, default title, filter), makes `ViewpointServiceRepository` read the table, and deletes the six files of the gate, `MapViewpointService`, the services file and the ten reflect entries of the deleted classes (the new class and its row record get two). No output changes.

## Scope

In: `src/main/java/io/morin/archicode/viewpoint/**`, `src/main/resources/META-INF/services/io.morin.archicode.viewpoint.ViewpointService`, the entries of `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json` (the entries of the deleted classes go, the two of the new class come), the comment of `src/main/resources/application.properties`, `src/test/java/io/morin/archicode/viewpoint/**`, `docs/architecture` (the description of the element `viewpoint`), `src/main/java/io/morin/archicode/viewpoint/CLAUDE.md`.
Out: the kernel (Rust and its WebAssembly), the editor sources (the comment of `src/main/editor/presentation/help-and-settings.js` that names `Overview/Detailed/DeepViewpointService` is a comment of a built page; it is left, so the page is not rebuilt for a name), the renderers and their `ServiceLoader` file, every output of the command line.

## PRD Traceability

No PRD: traceability is incomplete. The requirements are the row W-7 and the phase P3 gate of the wave plan, whose criteria are numbered 1 to 6: criterion 2 (the viewpoint layer is one table, `query views` and `views generate` unchanged) is this run's; criterion 5 (byte-identity exits 0, no exception file changed) holds for it and is proved by running it; criterion 6 (the suites) holds for it; criteria 1, 3 and 4 belong to W-6, W-8 and W-9.

No criterion of the phase conflicts with this design. Measured at the start: `git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java"` prints 6; the deletion of exactly those six files makes it print 0, and no kept file matches the pattern (the new class is `TableViewpointService`).

## Technical Goals

- TG-1: the six files `viewpoint/{overview,detailed,deep}/*ViewpointService.java` and `*ViewProperties.java` are gone, with `MapViewpointService.java`; the four viewpoints come from one table of four rows in one class.
- TG-2: `query views` and `views generate` print and write the same bytes on every shipped workspace (`scripts/byte-identity.sh`), and `scripts/byte-identity-exceptions.txt` and `scripts/byte-identity-stdout-changes.txt` are not touched.
- TG-3: the sentence `unknown viewpoint `x` (known: deep, detailed, map, overview)` stays (the known names are sorted).
- TG-4: the native image still finds the four viewpoints: no `ServiceLoader` entry is needed for them; the new classes are registered in `reflect-config.json`, as `NativeReflectionConfigTest` requires of every class of the program.

## Non-Goals

No change of the `ViewpointService` interface (its defaults are tested by `ViewpointServiceDefaultsTest`); no change of `KernelViewpointFactory`; no new viewpoint; no change of the renderers' `ServiceLoader`.

## Assumptions

- ASM-1: the three view-building services are equal but for the three values said in the Summary. Checked by `diff` of the three files: the lines that differ are the package, the class name, `NAME`, the default title, the import of `NodeKinds` and the `filter` of `detailed`; the properties of the new view are `element` set first then the `views.properties` of the viewpoint then the properties given, in all three (the `put` of `element` is the same call written two ways).
- ASM-2: `overview` and `deep` give a view for every element, `detailed` only for `NodeKinds.holdsAnything(kind) && !getElements().isEmpty()`, `map` for none. The table carries this as a predicate per row: `overview` and `deep` an always-true one, `detailed` the filter, `map` an always-false one.
- ASM-3: the order in which `getAll()` yields the services is not observable: it is a `Collectors.toSet()` of fresh instances today (identity hash), and its callers (`GetViewsQuery`, `GenerateViewsCommand`) collect the views into a set or sort them. The byte-identity run is the proof.
- ASM-4: no code outside the package names the six classes (a `grep` finds them only in the services file, `reflect-config.json` and one comment of the editor source); the tests reach the services through `ViewpointServiceRepository.get(name)`.
- ASM-5: a class reached only by direct construction needs no reflection in the native image, and the `ServiceLoader` file is the reason the four classes were registered. But `NativeReflectionConfigTest.everyClassOfTheModelIsRegisteredForReflection` fails for any class of `target/classes/io/morin/archicode` that `reflect-config.json` does not list, nested classes included: the registration of the new classes is a requirement of the build, not of the image. The class code has no anonymous class (a lambda is no class file), so the new files are `TableViewpointService` and `TableViewpointService$Row`.

## Constraints

- CON-1: Lombok conventions of the repository (`@FieldDefaults`, `@RequiredArgsConstructor` where it applies); PMD (`./mvnw test-compile pmd:check`) passes, with no `// NOPMD`.
- CON-2: Prettier formats the Java (`npm run format:check`).
- CON-3: the line `quarkus.native.resources.includes=META-INF/services/io.morin.archicode.*` stays: the renderers still use it.
- CON-4: one verification builds into the shared `target/`: the tasks run in one chain, and each build command goes through `flock /tmp/archicode-gate.lock`.

## Current State

`ViewpointServiceRepository` (`@ApplicationScoped`, holds `MapperFactory`) lists the services with `ServiceLoader.load(ViewpointService.class)` on every `get`, `has` and `getAll`, and calls `setMapperFactory` on each. The services file lists four classes. `reflect-config.json` holds 10 entries for the deleted classes: the four services, the three `*ViewProperties` classes and their three `*ViewPropertiesBuilder` classes. Tests: `ViewpointServiceRepositoryTest` (the unknown-name sentence), `ViewpointServiceDefaultsTest` (the interface), and `deep/`, `detailed/`, `overview/` tests that go through the repository.

## Proposed Design

DEC-1: one class `io.morin.archicode.viewpoint.TableViewpointService implements ViewpointService`, holding the table as a private constant list of rows (a private record `Row(String name, String title, Predicate<Element> drawsView)`, which makes the class file `TableViewpointService$Row`), with the four rows: `overview` (`Overview`, every element), `detailed` (`Detailed View`, the filter of ASM-2), `deep` (`Deep View`, every element), `map` (no title, an always-false predicate). One instance serves one row. `createViewBuilder` is the body of the overview service with the row's name, title and predicate (the filter of `detailed` is the `Optional.filter` of its service; the always-false predicate of `map` gives `Optional.empty()`, as the interface's default does). `createViewpointFactory` and the comparison variant are the two `new KernelViewpointFactory(name, ...)` calls the four copies share; the name of the `map` row is `KernelViewpointFactory.MAP`, as today. The Javadoc of the old `MapViewpointService` (the map is a view the author names) moves to the `map` row as a comment.

DEC-2: `TableViewpointService` offers `static List<TableViewpointService> all(MapperFactory)` (a fresh instance per row, mapper set) and `static Optional<TableViewpointService> named(String, MapperFactory)`. `ViewpointServiceRepository.get` finds the row by name or throws `ArchiCodeException("unknown viewpoint `%s` (known: %s)", name, the sorted names)`; `has` tests the name; `getAll` returns the instances as a `Set`. The `ServiceLoader` import goes. Fresh instances per call keep the present behaviour (a service is never shared) and cost four small objects.

DEC-3: delete, in this order, the six files, `MapViewpointService.java`, the services file `META-INF/services/io.morin.archicode.viewpoint.ViewpointService`, the ten entries of `reflect-config.json` (and keep the entries of `ViewpointService` and `ViewpointServiceRepository`, which stay classes of the program), the empty package folders; add the entries of `io.morin.archicode.viewpoint.TableViewpointService` and `io.morin.archicode.viewpoint.TableViewpointService$Row` with the six flags the neighbours carry (ASM-5), the file stays valid JSON. The comment of `application.properties` says that the renderers are found through the `ServiceLoader` (no more the viewpoints).

DEC-4: the model `docs/architecture/manifests/archicode.yaml` keeps the element `viewpoint` and its `tags.path` (the package stays); its description says that the package holds the table of the four viewpoints. No coupling changes, so `impact-questions.json` is untouched, and `ArchitectureDriftTest` and `ArchitectureImpactTest` are run to say so. The notes of `viewpoint/CLAUDE.md` get one short paragraph: where the table is and how to add a viewpoint (a row, a kernel entry), stated as the present state, with no history.

DEC-5: the tests. `TableViewpointServiceTest` (plain JUnit, no Quarkus: the repository is built with `new ViewpointServiceRepository(new MapperFactory())`, both of which need no container): the four names and their sorted order are already pinned by the error sentence of `ViewpointServiceRepositoryTest` (kept unchanged); the new test pins, for each row, the view the service builds for a system with children (id `<reference>-<name>`, description `<label> - <name> - <title>`, properties `element`, a title from `views.labels` wins), that `detailed` gives no view for an element with no child and for a kind that holds nothing, that `map` gives none, and that `overview` and `deep` give one for a leaf. These values are the ones of the three deleted classes, read from them before they are deleted (task-001 writes the test first against the old classes through the repository, then the repository is switched: the test passes before and after).

### Tests (Test Strategy)

- TS-1: `TableViewpointServiceTest` as in DEC-5, written first through `ViewpointServiceRepository.get`, green on the old classes, green on the table.
- TS-2: `NativeReflectionConfigTest` (every class of the program is registered, the new two included), `ViewpointServiceRepositoryTest`, `ViewpointServiceDefaultsTest`, the `deep`, `detailed` and `overview` tests, the `cli` tests that generate and query views, unchanged and green.
- TS-3: `scripts/byte-identity.sh` exits 0 and the two exception files show no diff against `a1d196b`; before and after, `git ls-files src/main/java | grep -cE "(Overview|Detailed|Deep)(ViewProperties|ViewpointService)\.java"` prints 6 then 0.
- TS-4: `ArchitectureDriftTest` and `ArchitectureImpactTest` pass; `./mvnw verify -DskipITs=false` runs the integration tests against the packaged jar (the four viewpoints are found there).
- TS-5: the native build is not run here (it needs Mandrel); the risk is RISK-1.

## Security

None: no input source, no secret, no network; the table is code.

## Risks

- RISK-1: the native image loses a viewpoint (direct construction needs no reflection, ASM-5, but the table is a new code path there). Guard: the two classes are registered anyway, `NativeReflectionConfigTest` holds that (TS-2); the jar integration tests (TS-4) prove the JVM path; the Native job of CI proves the image on the pull request, and the run says it did not run it.
- RISK-2: the order of the services changes an output (ASM-3). Guard: byte-identity over every shipped workspace; if a diff shows, the table is sorted by name as the old set was not, and the cause is named in the run.
- RISK-3: a row differs from a deleted class by a detail the diff of ASM-1 hid (an id format, a default title). Guard: TS-1 is written against the old classes first.
- RISK-4: PMD flags the record or the static list. Guard: `pmd:check` is a task; a rule is not turned off by an annotation.

## Open Questions

None open. Resolved:

- Q-1 (resolved, DEC-1, DEC-2): one class with rows, or an enum, or four lambdas in the repository. Resolved from the repository: the `ViewpointService` interface is used by the tests and the repository as an instance, and `ViewpointServiceDefaultsTest` pins its defaults, so the table builds instances of the interface; a class with a private row record keeps the table in one file and leaves the interface alone. Decided by this agent (a design preference, not a tradeoff with a better answer).
- Q-2 (resolved, DEC-1): whether `map` joins the table. Resolved: yes, since the Summary's duplication includes it and the gate says "the four viewpoints in one table"; the gate's criterion 2 counts only the six named files, so the choice is not forced by it and costs nothing.
- Q-3 (resolved, DEC-3, ASM-5): whether the new class is registered in `reflect-config.json`. Resolved from the repository: the image needs none for direct construction, but `NativeReflectionConfigTest` fails on any unlisted class of the program, so `TableViewpointService` and `TableViewpointService$Row` are listed. The image itself is proved only by the Native job.
