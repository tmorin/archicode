# An architect opens in ArchiCode an architecture written in CALM, without…: result

Run `20270101-an-architect-opens-in-2a2e-r04`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20270101-an-architect-opens-in-2a2e` at 86d2e23be0a1154f063e272f908bffbb6fe30ad7: the initial state of every file is there.

Chosen without you, not confirmed: 9 in [needs](needs.md), 23 in [design](design.md).

## Not proven

- K36 is read by an agent, not by a test: Does the section on `import calm` give the timeline command with the mapping option, its warning lines and its refusals, including the `baseline` architecture with no node and a node that moves or comes back, and no longer say that a timeline is not imported?

## Each demand, and its proof

- **C2. After `import calm` of a timeline with its architectures, the workspace has a plateau for each moment, and the elements and links of each plateau are those of the architecture of that moment, without what only another moment has**
  - FR10, required: Each plateau overrides `baseline` or another plateau as its moment follows another: its predecessor, or, when no moment has one, the moment before it in the array. Its id, name and horizon are those of D62. A predecessor may be listed after the moment that names it.
    - K26. Take a timeline whose root moment is listed second, with two alternative futures, where later moments add and remove nodes and links, reorder the lists and change an `actor` into a `system`. Does `query graph --plateau` of each plateau give exactly the elements and links of its moment's architecture, a node having one reference everywhere? Is the root `baseline`, with the other plateaus overriding, named and dated as FR10 says? With no predecessor at all, do the plateaus form a chain in the order of the array? **yes**, the script saw a test pass that has this name: `shouldMakeAPlateauOfEachMomentOfATimeline` (T2)
  - FR11, required: A node that no architecture moves is one element with one reference through the plateaus. The order of the `nodes` and `relationships` lists, and the nodes added or removed beside it, do not change that reference. A changed `node-type`, from or to `actor` included, is a change of that element.
    - K26, above
    - K29. Take two moments where the second reorders its lists, changes every value of the moment and of the whole document, changes one node's description and adds one node with a link to it, and where a relationship that ArchiCode cannot hold is the same in both. Does `diff` of the second against the first name as new the added node and link, as changed only the described node and the source of the new link, and nothing else? **yes**, the script saw a test pass that has this name: `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange` (T2)
  - FR12, required: A timeline with a host that nothing holds is imported, every plateau of the workspace loads, and the export gives its `deployed-in` back.
    - K35. For a timeline with a `deployed-in` whose host nothing holds: does the import succeed with a warning for it, does each plateau load, and does the exported architecture of each moment hold that `deployed-in` again with no warning? **yes**, the script saw a test pass that has this name: `shouldImportATimelineWhoseHostNothingHolds` (T5)
  - FR16, required: The import of a timeline tells which architecture file names the export will not write again, and each plateau id that differs from the `unique-id` of its moment by more than the case of letters.
    - K30. For a timeline with every sort of kept value, a path the export will rename, a moment id that ArchiCode rewrites and whole-document values that differ: are the `warning:` lines exactly those of FR15, FR16, FR17 and the architecture lines, each thing counted once? With equal whole-document values, is the `diff` line absent? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldSayEverySortOfThingItWeakensOrLoses` (T4)
  - FR20, required: A timeline of one moment gives back a timeline of one moment, and a later moment with no node gives a plateau with no element and is exported with no node.
    - K27. With the imported files deleted, does the export give a timeline and architectures equal to the start as D2 says, each accepted by the official tool? The start holds a fork listed out of id order, `current-moment`, decision status and reason, dates, adrs, metadata of the timeline and of moments, and a later moment without the first node of `baseline` but with flows. Do a timeline with no predecessor and one of one moment come back so, and a later moment with no node too? Does a second export into the same folder succeed with the same bytes? **yes**, the script saw a test pass that has this name: `shouldGiveBackATimelineThatSaysTheSame` (T5)
- **C4. A timeline imported with its architectures and then exported gives a timeline and one architecture for each moment that the official tool accepts and that say the same thing as at the start: `unique-id`s, order of the moments, predecessors or their absence, current moment, decisions, dates, adrs, metadata and the content of each architecture**
  - FR12, above
  - FR14, required: Each of these is `error:` lines that name the file, moment or URL at fault, with exit 1 and nothing written: no moment; two moments with one `unique-id`; a predecessor that names no moment; a cycle; several moments without a predecessor while others have one; a moment with no `detailed-architecture`; an architecture that is not there or cannot be read as one; a URL with no mapping entry; a mapping that cannot be read as an object of texts; a `baseline` architecture with no node while there are values to keep.
    - K32. Is each mistake of FR14, and a kept value of a later moment broken by hand before an export, `error:` lines with exit 1, no stack trace and nothing written? Does a moment `unique-id` or a file reference such as `../../x` make nothing be written outside the output folder? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder` (T5)
  - FR19, required: The values of each moment, and those of each whole architecture, are exported even when the element whose tags keep them is not in that moment.
    - K27, above
  - FR20, above
  - FR21, required: A second export of an unchanged imported timeline into the same folder succeeds, with no `warning:` line and the same bytes, whether the moments are named by paths or by URLs.
    - K27, above
    - K28. For a timeline naming one architecture by relative path and others by URLs, mapped by a file in another folder: does the export name each URL as at the start, write each architecture under its own name beside the timeline, name the written file for the relative one, pass the official tool with a mapping, and succeed a second time? **yes**, the script saw a test pass that has this name: `shouldGiveBackTheUrlsOfATimeline` (T5)
- **C7. `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name**
  - FR15, required: The import of a timeline tells in `warning:` lines, with a count or a name, what the timeline and its moments hold that only tags keep, such as descriptions, `current-moment`, decisions, adrs and metadata.
    - K30, above
  - FR16, above
  - FR17, required: When two architectures differ in their flows, controls, adrs or metadata, the import says that `diff` shows no change of these.
    - K30, above
  - NFR1, required: The manual and the help of `import calm` say how a timeline is imported, with the option, the new warning lines and the refusals, including a `baseline` architecture with no node and, for now, a node that moves or comes back. Nothing says any longer that a timeline is not imported.
    - K36. Does the section on `import calm` give the timeline command with the mapping option, its warning lines and its refusals, including the `baseline` architecture with no node and a node that moves or comes back, and no longer say that a timeline is not imported? **yes**, judged by an agent (L79), who read `` src/doc/README.adoc:2598-2725 ([[import-calm]]): the timeline command with --url-to-local-file-mapping (2619-2639), its warning lines (2679-2692) and its refusals, including a first moment (`baseline`) with no node and a node that moves or comes back (2710-2723); the sentence that a timeline is not imported is gone `` (T6)
- **C8. The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`**
  - K31. Does the export of an unchanged import of a valid timeline with a fork, dated moments and metadata print no `warning:` line, none about plateaus with no description? This run adds only this case; the edited cases of a timeline are r06's. **yes**, and it was before the change, the script saw a test pass that has this name: `shouldWarnOfWhatItCannotPutBackAndOfNothingElse` (T5)
  - X7, **left out**: What the export of an imported timeline gives after the architect edits it, such as an added or re-parented plateau (r06 does it)
- **C9. A mistake of the author (a file that is no CALM architecture or timeline, a moment whose architecture is in no local file, an output folder that is not empty, a kept value broken by hand before an export) is `error:` lines with exit 1, no stack trace and nothing written, and no `unique-id` or file reference makes the import write outside its output folder**
  - FR13, required: A timeline in which a node moves or comes back is one `error:` line that names the node, with exit 1 and nothing written. A node that two alternative futures add at the same place is neither.
    - K34. Is each of these one `error:` line naming the node, with nothing written: a node nested under another holder in a later moment, a node that becomes of the other layer, and a node removed then present again further down? Is a timeline whose two alternative futures add the same node at the same place imported? **yes**, the script saw a test pass that has this name: `shouldRefuseATimelineWhereANodeMovesOrComesBack` (T3)
  - FR14, above
  - NFR1, above
- **C11. `export calm -o` into the folder of the files that were imported refuses to write over them**
  - K33. Does `export calm -o` into the folder of an imported `timeline.json` and of its architectures, named as the export names its files, refuse and leave every file byte for byte? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldNeverWriteOverTheDocumentsThatWereImported` (T5)
- **C13. ArchiCode has the same kinds of manifest and of element as at the start**
  - K37. Does ArchiCode still have the same kinds of manifest and of element as at the start? **yes**, and it was before the change, the script saw this command give what was announced: `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json` (T6)
- **C15. In an imported timeline, `diff` between two moments whose architectures say the same of the whole document names as changed no element and no link whose node or relationship is the same in both**
  - FR11, above
- **C18. A timeline that names its architectures by URL is imported from local files through a mapping, and its export names each of them by the same URL**
  - FR18, required: The import opens no network connection. It reads a relative path from the folder of the timeline, and a URL from the file the mapping gives, a relative path in the mapping being read from the folder of the mapping file.
    - K28, above
  - FR21, above
  - NFR1, above
- **Tied to no criterion that this run promises**
  - X6, **left out**: Importing a timeline in which a node moves or comes back: refused by this run (r05 does it)
  - X8, **left out**: The round trip of the official examples of CALM (not in the line of this run)

## Tests

Before the change: 6089 passed, 0 failed; on the change: 6095 passed, 0 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 14 min 8 s before, 12 min 30 s now; 6 names more.

Slowest tests: `shouldWriteOnlyWhatTheOfficialToolAccepts`, 45 s; `shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine`, 27 s; `anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint(QuarkusMainLauncher)`, 27 s.

## What changed

In the words of its authors:

- T1: Design: the placement of the nodes moved from `importer/CalmImportMapper` to the new `importer/CalmPlacement`, and `map` now places first, then writes. No behaviour is meant to change. Commit subject: `refactor(calm): place the nodes of an import apart from writing them`.
- Tests written: none. The existing ones are the proof, unchanged. `reflect-config.json` registers `CalmPlacement`, `$Ends` and `$Place`, and drops `CalmImportMapper$Ends`.
- On the final code, `CalmImportTest` (8, with `shouldWriteTheExpectedWorkspaceThatTheEditorOpens`), `CalmImportRoundTripTest` (16) and `NativeReflectionConfigTest` (3) pass, as do `pmd:check` and Prettier on the two Java files. `CalmExportTest` (27), `ShippedFilesTest` and the `Architecture*` tests passed just before `private` was removed from `write`.
- Missing: I meant to compare, byte for byte, what the jar built before the change and the one after it import from extra documents. The script that ran the imports needed approval, so I dropped the comparison. The same bytes and warnings rest on the tests above and on the code having moved as it was.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image.
- For T2, where the openness lies: the walk follows the order of the `ends` map it is given (the writing follows `model.relationships()`); an imposed holder is a call to `hold` before the `nest` passes; a withdrawn host is a condition in `findHosts`; ids and kinds from outside replace the `name()` step. `write` still builds the records, `calm.imported` and warnings of one architecture, so a timeline will have to split it further.
- T2: Design: the new `CalmTimelineReader` reads the moments as a tree from the root, and the new `CalmTimelineMapper` places every moment, names the nodes once for the whole timeline and writes each later plateau as new manifests and patches. An architecture alone goes through the same pieces as before. Commit subject: `feat(calm): import a CALM timeline as one plateau for each moment`.
- Tests written, in `CalmImportTest`: `shouldMakeAPlateauOfEachMomentOfATimeline` (K26) and `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange` (K29). The first also covers the tag contracts of D71 and D72, a host nothing holds, a subtree removed by a later moment, a node added by two sibling moments, and the mapping option with an architecture alone. The two intended changes to existing tests are made: `has no moment`, and `<file>` in the guide line. The two new tests and the two changed ones failed before the code existed. The subtree and option cases were added after it and were not seen failing.
- Guide: I shortened three phrases of `guide.md` for the new option, kept `golden.md` equal, and regenerated the command reference by its test.
- Checked on the final code: `CalmImport*Test`, `CalmExportTest`, `CalmMapperTest`, `NativeReflectionConfigTest`, `GuideTest`, `CommandReferenceTest`, `ShippedFilesTest`, `Architecture*Test`, `ManualExamplesTest`, `EditorHttpServerTest` and `pmd:check` pass, and Prettier accepts the changed files. The three `manual-*.test.js` pass (31 tests). Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. A small script to diff the guide output needed approval and was not run; the test log was enough. The test runs left the tracked `jacoco-quarkus.exec` modified; I left it for the script to put back.
- Faulty timelines are not safe until T3 adds the refusals:
- A second moment without a predecessor, or an unknown predecessor, silently leaves moments out.
- No root at all, a moment that is not an object, or a `baseline` architecture with no node gives a stack trace.
- A URL with no mapping entry, or a moment with no `detailed-architecture`, gives an `error:` line that names a folder.
- A node that moves or comes back is not detected, and the workspace written is wrong or does not load.
- For T3: `CalmTimelineMapper.place` has each node's holder and layer in every moment, before `name`. For T4: `map` returns no warning line yet. For T5: `export calm` of a timeline workspace was not tried. The manual prose still says a timeline is not imported, as the task asks to leave it to T6.
- T3: Design: `CalmTimelineReader` now refuses what is no tree of moments, each with a readable architecture, reusing `CalmReader.entries` for the moments, and `CalmTimelineMapper` refuses a node that moves or comes back, after placing the nodes and before anything is written. Commit subject: `feat(calm): refuse a CALM timeline that cannot be imported`.
- Each refusal is one `error:` line with exit 1: every mistake of FR14, a `moments` that is no list, a moment that is not an object or has no `unique-id` text, and the move or return, which names the node and the moment. `CalmImportService` now passes the file name to the mapper. No class is new, so I did not change `reflect-config.json`.
- Tests written, in `CalmImportTest`: `shouldRefuseATimelineWhereANodeMovesOrComesBack` (K34, with a move between two alternative futures, and the futures that add one node at one place imported), and the timeline cases of `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`, in two private methods it calls. The existing cases are unchanged. The `../../x` moment id and reference are proved by an import that succeeds and writes only below its output folder.
- Both tests failed before the code existed, each on its first new case; the later cases of each loop were not seen failing on their own.
- Checked: `CalmImport*Test`, `Architecture*Test`, `ShippedFilesTest` and `pmd:check` pass on the final state, and Prettier accepts the Java files I changed. `CalmExportTest`, `CalmMapperTest` and `NativeReflectionConfigTest` passed before Prettier reformatted the two timeline sources.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. The test runs left the tracked `jacoco-quarkus.exec` modified; I left it for the script to put back.
- For T6: the refusal of a first moment with no node names the file of its architecture and the moment.
- T4: Design: the counting of what is kept only in tags moved into `CalmImportMapper.Tally`, used by an architecture alone and by a timeline, so each rule is written once; `CalmTimelineMapper` adds the lines that only a timeline has, and the service queues them after the write as before. Commit subject: `feat(calm): say what the import of a timeline keeps only in tags`.
- The lines of D78 are printed with their wording, with the two counting points of the task (the timeline `$schema`, and `details` with only a path). An architecture imported alone gives the same lines as before.
- Two notes of earlier readers are settled:
- A mapping that gives "" for a URL is now refused with a line naming the URL and the moment.
- The help of `import calm` now gives the refusals (a node that moves or comes back, an architecture or first moment with no node) and says that warnings are printed. The command reference was regenerated by its test; the guide and `golden.md` are unchanged.
- Tests written, in `CalmImportTest`: two timeline cases added to `shouldSayEverySortOfThingItWeakensOrLoses`, each comparing the whole list of lines, and the empty mapping value added to `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`. The existing assertions stay. Both tests failed before the code, on the first timeline case and on the empty value; the second timeline case was not seen failing on its own.
- Checked on the final code: `CalmImport*Test`, `CalmExportTest`, `CalmMapperTest`, `NativeReflectionConfigTest`, `GuideTest`, `CommandReferenceTest`, `ShippedFilesTest`, `Architecture*Test`, `ManualExamplesTest` and the three `manual-*.test.js` (31 tests) pass. `pmd:check` passed before Prettier reformatted `CalmImportMapper`, `CalmTimelineMapper` and `CalmImportTest`.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. The test runs left the tracked `jacoco-quarkus.exec` modified; I left it for the script to put back.
- For T6: the manual prose does not yet give the new warning lines or the refusal of an empty mapping value.
- T5: Design: the new `export/CalmMoments` reads every moment record and `calm.imported` from the load of `baseline`, builds the timeline from them and the plateaus, and `CalmOverlay.apply` overlays each plateau with its own record. `PlateauTree` and `Warnings.withdraw` take back the horizon warning (D76). Commit subject: `feat(calm): give an imported timeline back on export`.
- The round trip showed nothing that the import drops. The one change to the importer is `moment.earlier` (D90). `CalmNames` and `CalmImportMapper` needed no change. `CalmMoments` and `CalmOverlay$Moment` are registered in `reflect-config.json`.
- Tests written: `CalmImportRoundTripTest › shouldGiveBackATimelineThatSaysTheSame` and `shouldGiveBackTheUrlsOfATimeline`, and `CalmImportTest › shouldImportATimelineWhoseHostNothingHolds`. Timeline cases were added to `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`, `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder` and `shouldNeverWriteOverTheDocumentsThatWereImported`. The existing assertions stay. The helper `assertNotWrittenOver` now takes several refused files, and `CalmExportTest.CalmTool` takes a mapping.
- Seen failing without the new export: the two new round-trip tests, the host test, the timeline case of the warnings test, and the broken record. The broken tag on an element and the write-over case already passed, as the task expected. Two parts were added after the code and not seen failing on their own: the moment with no name, description or type, and the changed date and removed name.
- The official tool refuses a timeline with no `$schema`, an architecture with no `relationships` key, and an extra key in `details`. So the moment with no node in my tests holds `"relationships": []`, and an absent list in such a moment is not covered.
- Checked on the final code: `CalmImport*Test`, `CalmExportTest`, `NativeReflectionConfigTest` and `pmd:check` pass. `CalmMapperTest`, `ShippedFilesTest`, `Architecture*Test`, `Plateau*Test`, `ManualExamplesTest`, `CommandReferenceTest` and `GuideTest` passed before one line of `CalmExportService` was switched off and restored. Prettier was applied to the Java files.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. `git status` needed approval and was not run.
- For T6: when a plateau has no record, the timeline is the one of `toTimeline`, as before.
- T6: Design: the manual now describes the import of a CALM timeline and what the export of such a workspace gives back, with sentences and warning lines taken from the code; the architecture document names the timeline in the importer's description. No code or test changed. Commit subject: `docs(calm): say what importing a CALM timeline does`.
- `src/doc/README.adoc`:
- `[[import-calm]]` (now "Import a CALM architecture or timeline"): the command with `--url-to-local-file-mapping`, what the mapping holds, where relative paths are read from, no fetching, the plateaus, patches and `calm.moment.` tags written, which plateau a command without `--plateau` reads and how to read that of `current-moment`, the new warning lines, and the refusals (first moment with no node, and a node that moves or comes back, hosting included). The sentence that a timeline is not imported is gone.
- `[[export-calm]]`: what an imported timeline gives back, and today's limit once it is edited (D92). The paragraphs on the timeline, horizons and missing descriptions no longer say things that are false for an imported timeline.
- `[[errors-and-warnings]]`: its line on the warnings of `import calm` now covers those of a timeline.
- The generated command reference is untouched.
- `docs/architecture/manifests/archicode.yaml`: the importer reads a CALM architecture or timeline; no element added.
- Tests written: none (K36 is a reading, K37 a command).
- Run and passing: `manual-skeleton`, `manual-voice`, `manual-howto`, `architecture-model`, `changes-map`, `build-sample-script` and `sample-archicode` JavaScript tests (70 tests, 0 failures). The `git diff` of K37 is empty with exit 0.
- Not run: `CommandReferenceTest` and `Architecture*Test`, which the task names as proof, and the other Java tests that read the manual. `./mvnw` runs on Java 21 here and stops at compile with `release version 25 not supported`; setting `JAVA_HOME` to Java 25 for a build needed approval, and I did not try another way. I read the Java tests that check the manual's text: the strings they look for are still there. The manual was not rendered with Asciidoctor.
- Not verified by running: the new sentences and warning lines come from reading the code and its tests. The jar in `target/quarkus-app` is older than the timeline code, so I did not use it.
- T7: Design: nothing to change, because every suite I could run writes its report on the tree as it is. Commit subject for the run: `feat(calm): import a CALM timeline as one plateau for each moment`.
- No file of the project was changed and no test was written.
- Run:
- Java unit suite: passes, reports written (E63).
- JavaScript suite: 3756 passed, 1 skipped, report written (E64).
- Rust kernel suite: 349 passed, report written (E65).
- Integration suite: all 18 reports written, 16 of 69 tests fail in my shell on the `JAVA_TOOL_OPTIONS` line (E66). The Calm integration tests pass.
- Not done:
- The timing suite was not run: its command needed an approval, and I did not try it another way. The change touches no JavaScript or Rust.
- I could not run the integration suite without `JAVA_TOOL_OPTIONS`: `env -u` needed an approval. So the 16 tests were not seen passing with this change, and what they assert after the failed line was not checked.
- I did not read the journal in `.runizer/`, so I have not seen what the verification itself printed. I read `settings.yaml`, `lock` and `set-up.json` there and wrote only in `.runizer/local/try/`.
- Supposed cause, not proved: the verification ran `./mvnw` on another Java than 25. T6 reported that `./mvnw` ran on Java 21 and stopped at compile with `release version 25 not supported`, which leaves no test report. When this step began, the `importer` and `export` folders under `target/classes` held no file, which fits a compile that stopped. In this launch Java is 25 and the sources and tests compile (E67). If the verification again writes no report, look first at the Java that the script gives to `./mvnw`.
- The two notes of earlier readers (the empty mapping value, and the refusals in the help) are reported as settled by T4; I did not check them again.

Seen by the script:

- `docs/architecture/manifests/archicode.yaml`, changed, planned for T6
- `src/doc/README.adoc`, changed, planned for T2, T6
- `src/main/java/io/morin/archicode/CLAUDE.md`, changed, outside the plan
- `src/main/java/io/morin/archicode/Warnings.java`, changed, planned for T5
- `src/main/java/io/morin/archicode/cli/ImportCalmCommand.java`, changed, planned for T2
- `src/main/java/io/morin/archicode/export/CalmExportService.java`, changed, planned for T5
- `src/main/java/io/morin/archicode/export/CalmMapper.java`, changed, planned for T4, T5
- `src/main/java/io/morin/archicode/export/CalmMoments.java`, added, planned for T5
- `src/main/java/io/morin/archicode/export/CalmOverlay.java`, changed, planned for T5
- `src/main/java/io/morin/archicode/export/CalmTags.java`, changed, planned for T2, T5
- `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, changed, planned for T1, T2, T4, T5
- `src/main/java/io/morin/archicode/importer/CalmImportService.java`, changed, planned for T2, T3, T4
- `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, added, planned for T1, T2, T4
- `src/main/java/io/morin/archicode/importer/CalmReader.java`, changed, planned for T2, T3
- `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, added, planned for T2, T3, T4, T5
- `src/main/java/io/morin/archicode/importer/CalmTimelineReader.java`, added, planned for T2, T3
- `src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java`, changed, planned for T5
- `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, changed, planned for T1, T2, T3, T4, T5
- `src/main/resources/guide/guide.md`, changed, planned for T2
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, changed, planned for T5
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, changed, planned for T5
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, changed, planned for T2, T3, T4, T5
- `src/test/resources/guide/golden.md`, changed, planned for T2

One commit, on the branch `runizer/20270101-an-architect-opens-in-2a2e`; its last line is `Runizer: 20270101-an-architect-opens-in-2a2e-r04 run`.

## Refused on the way, and noted by the readers

- L65, planning: refused by the script
  - fields.partial: "src/test/java/io/morin/archicode/it/HelpIT.java › helpOfTheCalmImportCommandStartsWithItsPath": no pass of the tests knows it: "\<file\> › \<name\>", its name being whole, as the report writes it. A new test is here only if a check names it
  - fields.partial: "src/test/java/io/morin/archicode/it/GuideIT.java › theGuideIsTheGoldenFile": no pass of the tests knows it: "\<file\> › \<name\>", its name being whole, as the report writes it. A new test is here only if a check names it
  - fields.partial: "src/test/java/io/morin/archicode/it/GuideIT.java › itIsUnderItsBudgetAndStartsWithTheVersion": no pass of the tests knows it: "\<file\> › \<name\>", its name being whole, as the report writes it. A new test is here only if a check names it
  - fields.partial: "src/test/java/io/morin/archicode/it/AgentWalkIT.java › anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint": no pass of the tests knows it: "\<file\> › \<name\>", its name being whole, as the report writes it. A new test is here only if a check names it
  - fields.partial: "src/test/javascript/manual-howto.test.js › the Commands part is found": no pass of the tests knows it: "\<file\> › \<name\>", its name being whole, as the report writes it. A new test is here only if a check names it
- L67, review-plan: **refused**
  - F1, serious: T3 lists the mistakes of FR14, then says that any other odd or missing value of a moment is not refused but kept in tags. That leaves out a `moments` that is not a list, a moment that is not an object, and a moment with no `unique-id` text. D65 says 'as for a node', and for a node all such cases are refused today (CalmReader.java:78-86), but T3 drops those words. FR14 and K32 do not name these cases either. An agent following T3 would accept such a file, so the export would give the moment a `unique-id` it did not have, or the import would stop on a stack trace. C9 would not be met, and no test would show it. Right when T3 refuses each of the three with `error:` lines that name the file and the entry, with nothing written, and adds a test case for each. (planning, T3 (the sentence 'Any other odd or missing value ... kept in tags'); needs, FR14 and K32)
  - F2, noted: A relationship that names no node of its architecture is kept on the first node of the document (CalmImportMapper.java:389 and 553-571). D73 orders the walk of the relationships by `unique-id`, but not this fallback. The official tool accepts an `options` relationship whose decision has `nodes: []` (tried, with no `$schema`). A later moment that only reorders `nodes` would move `calm.unheld` to another element, and `diff` would name two unchanged elements as changed, against C15. Right when, in a timeline, T2 gives such a relationship to a node that a reordering does not change, for example the first node of that moment in the order of first appearance of D74. (planning, T2; src/main/java/io/morin/archicode/importer/CalmImportMapper.java:553)
  - F3, noted: D78 and T4 leave two warning lines open. (1) D71 drops the `$schema` of the timeline, and neither D78 nor T4 says that the `$schema` line counts it. A timeline naming another release, with architectures naming 1.4, would have it replaced with no `warning:`. (2) Every CALM moment has `details` (required by timeline.json), and `details.detailed-architecture` given as a path is not kept. Counted as today's key lines count, `details` would be told as kept only in tags for every timeline. Right when T4 says that the `$schema` line covers the timeline, and that a moment counts under `details` only when its `details` holds something that a tag keeps. (planning, T4; design, D78)
  - F4, noted: The import writes no `settings.current`. A command run without `--plateau` then stops on a forked timeline (WorkspaceFactory.java:667-678). On a timeline in one line it reads the last moment, even when `current-moment` is an earlier one, so a proposed or rejected future is shown as the present. The warning that `current-moment` is kept in tags does not say this, and neither NFR1 nor T6 asks the manual to. Right when `[[import-calm]]` says which plateau is read by default and how to choose the one of `current-moment`. (planning, T6; design, other\_needs)
  - F5, noted: K30, K31, K32 and K33 point to tests that already pass and hold no imported timeline (E54). Running the named test alone would answer yes even if no timeline case were added. T4 and T5 do ask for these cases. Right when the verification of these checks looks for the timeline case in the test, and does not only run it. (needs, K30 to K33)
- L69, review-plan: passed
- L73, T3, read-task: passed
  - F1, noted: A mapping that gives "" for a URL is not refused as a URL with no file. `resolveSibling("")` gives the folder of the mapping, so the line says that this folder is a folder and names neither the URL nor the moment. With a mapping given as a bare name such as `mapping.json`, the name in the line is empty (`error:  is a folder: import reads a JSON file`). The author of the mapping cannot tell which entry is wrong (FR14). Nothing is written and the exit is 1. Found by reading and not run: compiling my own try program needed approval and was refused, so no input of my own was tried on this change. Right when an empty value is refused with a line that names the URL and the moment, as D85 does for an empty `detailed-architecture`. (src/main/java/io/morin/archicode/importer/CalmTimelineReader.java:116-126)
  - F2, noted: The help of `import calm` names as refusals only a file that cannot be read and a folder that is not empty. It says nothing of a node that moves or comes back, which this task now refuses, nor of a first moment with no node. NFR1 asks the help to give the refusals, and neither T4, T5 nor T6 has `ImportCalmCommand.java` (T6 changes no code). A user who reads `--help` learns of these limits only from the error. Right when the help names them, with `golden.md` and the generated command reference kept in step. (src/main/java/io/morin/archicode/cli/ImportCalmCommand.java:16-19)
- L79, verification: passed
- L81, review-knowledge: passed
  - F1, noted: `A Maven test run can leave it modified, also with -Djacoco.skip=true` reads as if a normal run changed the file and skipping JaCoCo were one more case. Neither source shows any change. The project's measured account says the opposite: `-Djacoco.skip=true` makes the Quarkus extension write it at the root, `a normal build never does` (docs/wav/wav-023-fixes-and-tooling/prg-023-fixes-and-tooling.md:77), and src/test/CLAUDE.md puts a build's coverage under `target/`. A later note says it `changes on every build` (wav-031). I tried neither, since that would rewrite a tracked file. An agent may think a run cannot avoid the change; keeping it out of the commit stays right. Right when the text claims only the case seen, a run with `-Djacoco.skip=true`, and cites it. (P1)
  - F2, noted: The file is tracked since d5521e56, a documentation commit whose message speaks only of the CLAUDE.md files, and earlier run records call it a stray artefact that must not be committed. Its tracking looks like an accident, which the item would keep as a lasting workaround. Right when untracking and ignoring it is filed as a need, and the item is dropped once that is done. (P1)

## Knowledge

- `operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec`: added
- `operational/integration-tests-fail-where-java-tool-options-is-set`: added
- `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: added
- Advice for what comes next: r06: a plateau with no moment record, such as one the architect added, makes `CalmMoments.covers` false, and `CalmExportService` then builds the whole timeline with `toTimeline`: every moment loses what its tags keep (description, adrs, decisions, URLs, `current-moment`), not only the added one. Read in the code, not run.
- Advice for what comes next: r06: all moment records are on one element of `baseline`. Once it is removed, the workspace is no longer seen as imported from a timeline, and no line says that the values of the moments and of the whole documents are gone, which C8 asks to be told. Read, not run.
- Advice for what comes next: r05: the refusal of a node that moves or comes back is also told in the help of `import calm` (hence in the generated command reference), in `[[import-calm]]` and in `src/main/java/io/morin/archicode/CLAUDE.md`: count these files in the run.

## Met on the way, not done when it was said

- An imported architecture with an unnested host stops loading once it has a plateau: `import calm` of an architecture alone writes a host that nothing nests as a `node` at the top. After one plateau manifest is added by hand, `query graph --plateau baseline` exits 1: unknown kind `node` with no `header.parent` (known: environment). Seen in this step. This run settles it for timelines only (D63). (`runizer start needs/20270101-an-imported-architecture-with-an-unneste-4641.md`)
- Default plateau of a timeline with alternative futures: The import writes no `settings.current`, and the default plateau is the last one only when the plateaus form one line. I did not check what commands run without `--plateau` do on a forked import, nor whether `current-moment` should choose the plateau. (`runizer start needs/20270101-default-plateau-of-a-timeline-with-alter-9575.md`)
- The instruction file of the sources will not describe the timeline import: `src/main/java/io/morin/archicode/CLAUDE.md` describes `import calm` of an architecture and the overlay of `export calm`, and the design asks to update it. It is a file that sets up an agent, so no task may touch it; after this run it lacks the timeline import, the mapping option and the moment records. (`runizer start needs/20270101-the-instruction-file-of-the-sources-will-e303.md`)
- Related tests that `partial` cannot name: These can be broken by the change (help of `import calm`, guide, manual) but are left out of `partial`, which is why the effect is `wide`: `HelpIT.helpOfTheCalmImportCommandStartsWithItsPath`, `GuideIT.theGuideIsTheGoldenFile`, `GuideIT.itIsUnderItsBudgetAndStartsWithTheVersion`, `AgentWalkIT.anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint` (their whole names end with `(QuarkusMainLauncher)`), and `manual-howto.test.js`, test `the Commands part is found (the test is not vacuous)`. A search over the whole project also matched lines of earlier results under `.runizer/`, one saying that no command may be given such a name; those files were only read. (`runizer start needs/20270101-related-tests-that-partial-cannot-name-dec9.md`)
- A plateau cannot be added to an imported architecture with a host at the top: `import calm` of an architecture writes a host that nothing nests as a `node` at the top. An architect who then adds a first plateau gets a workspace that no longer loads. Timelines are handled by this run; an architecture alone is not. (`runizer start needs/20270101-a-plateau-cannot-be-added-to-an-imported-d154.md`)
- Integration tests fail where `JAVA_TOOL_OPTIONS` is set: Java prints `Picked up JAVA_TOOL_OPTIONS` on the error output of the packaged application, and the integration tests that expect that output empty, or starting with the program's message, fail. The tests could clear the variable for the processes they launch. (`runizer start needs/20270101-integration-tests-fail-where-java-tool-o-5c03.md`)
- The coverage file `jacoco-quarkus.exec` is tracked: The file at the root is tracked by git and test runs modify it, so it can be committed by accident. It could be removed from git and ignored. (`runizer start needs/20270101-the-coverage-file-jacoco-quarkus-exec-is-1592.md`)

## Also

- L70: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L70`
- L71: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L71`
- L72: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L72`
- L74: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L74`
- L75: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L75`
- L78: 15552 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L81: 14658 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L63 | needs | 4 min 42 s | 2,429,617 | 40,783 |
| L64 | design | 8 min 7 s | 6,133,551 | 71,040 |
| L65 | planning | 3 min 36 s | 2,394,622 | 37,176 |
| L66 | planning | 100 s | 558,144 | 18,618 |
| L67 | review-plan | 6 min 31 s | 4,048,120 | 58,198 |
| L68 | planning | 110 s | 295,822 | 20,342 |
| L69 | review-plan | 111 s | 1,479,106 | 16,900 |
| P39 | the command of K37, as announced | 0.0 s | | |
| L70 | T1, task | 10 min 37 s | 3,740,108 | 43,505 |
| P40 | T1, `shouldWriteTheExpectedWorkspaceThatTheEditorOpens`, seen to pass | 35 s | | |
| L71 | T2, task | 20 min 26 s | 15,029,946 | 119,986 |
| P41 | T2, `shouldMakeAPlateauOfEachMomentOfATimeline`, seen to pass | 39 s | | |
| P42 | T2, `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`, seen to pass | 39 s | | |
| L72 | T3, task | 10 min 56 s | 2,497,884 | 42,357 |
| P43 | T3, `shouldRefuseATimelineWhereANodeMovesOrComesBack`, seen to pass | 38 s | | |
| L73 | T3, read-task | 2 min 34 s | 1,741,197 | 22,814 |
| L74 | T4, task | 10 min 5 s | 3,309,448 | 57,494 |
| P44 | T4, `shouldSayEverySortOfThingItWeakensOrLoses`, seen to pass | 37 s | | |
| L75 | T5, task | 20 min 47 s | 10,581,731 | 87,778 |
| P45 | T5, `shouldGiveBackATimelineThatSaysTheSame`, seen to pass | 56 s | | |
| P46 | T5, `shouldGiveBackTheUrlsOfATimeline`, seen to pass | 44 s | | |
| P47 | T5, `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`, seen to pass | 44 s | | |
| P48 | T5, `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`, seen to pass | 37 s | | |
| P49 | T5, `shouldNeverWriteOverTheDocumentsThatWereImported`, seen to pass | 38 s | | |
| P50 | T5, `shouldImportATimelineWhoseHostNothingHolds`, seen to pass | 39 s | | |
| L76 | T6, task | 5 min 26 s | 3,919,094 | 44,335 |
| P51 | T6, the command of K37, as announced | 0.0 s | | |
| P52 | all the tests: 4097 passed, 0 failed | 3 min 36 s | | |
| P53 | the command of K37, as announced | 0.0 s | | |
| P54 | the command of C13, as announced | 0.0 s | | |
| L78 | T7, task | 19 min 11 s | 4,187,618 | 27,595 |
| P55 | all the tests: 6095 passed, 0 failed | 12 min 30 s | | |
| P56 | the command of K37, as announced | 0.0 s | | |
| P57 | the command of C13, as announced | 0.0 s | | |
| L79 | verification | 4 min 49 s | 4,893,533 | 42,156 |
| L80 | retrospective | 2 min 15 s | 1,356,511 | 21,058 |
| L81 | review-knowledge | 3 min 20 s | 2,633,042 | 25,266 |
| P58 | the command of P1, as announced | 0.0 s | | |

- T1: 11 min 12 s; 3,740,108 tokens read, 43,505 written
- T2: 21 min 45 s; 15,029,946 tokens read, 119,986 written
- T3: 14 min 7 s; 4,239,081 tokens read, 65,171 written
- T4: 10 min 42 s; 3,309,448 tokens read, 57,494 written
- T5: 25 min 4 s; 10,581,731 tokens read, 87,778 written
- T6: 5 min 26 s; 3,919,094 tokens read, 44,335 written
- T7: 19 min 11 s; 4,187,618 tokens read, 27,595 written

In all: 162 min 13 s; 71,229,094 tokens read, 797,401 written. Stopped 2 times before the end, then gone on. What L77 had used is not known.

## What this version does not do

An agent that gives no result, or a wrong form, is asked once more. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
