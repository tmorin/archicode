# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r02`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Copy the official CALM architecture examples into `src/test/resources/calm/official/`, and add the test `shouldHoldTheOfficialExamplesAsTheProvenanceListsThem` to `CalmImportRoundTripTest` (K57).

  Fetch with exactly `git clone --depth 1 --no-tags https://github.com/finos/architecture-as-code.git .runizer/local/try/aac` (the one fetch command the permission settings allow) and run nothing of the clone. If the fetch fails, hand back: no document is written by hand.

  With a `node` script kept in `.runizer/local/try/` (`fs.copyFileSync`, no document retyped), copy byte for byte, each at the path it has in the repository, the documents of D119, and `LICENSE` and `NOTICE`.

  Write `PROVENANCE.md` at the top of that folder: the repository URL, the commit (read in the clone's `.git/shallow`), Apache-2.0, the rule of D119 in words, and what is left out with its true reason (K58): the two `bad-rest-api.json`, by path (nodes with no `unique-id`); `conference-secure-signup-amended.arch.json` (the 1.4 schema refuses its flows); `calm/architecture/calm.timeline.json` (a timeline, not an architecture; the architectures it names are copied); the test and fixture folders; patterns, control requirements and flow files. One fenced block holds a line `<git blob id> <path in the repository>` for each copied file, `LICENSE` and `NOTICE` included, and nothing else (D123).

  The test walks the folder, `PROVENANCE.md` aside, computes each git blob id, compares the lines with that block, and pins the 36 documents, the SHA-256 of their lines and the ids of `LICENSE` and `NOTICE`, as K57 gives them. At planning the head was still 29d6e17 and these figures were recomputed and match. If the head has moved, apply D119 to the new head (the judgement of `json-schema` errors under the 1.4 `$schema` included), name that commit in `PROVENANCE.md` and pin its figures.

  Before ending, run `./mvnw -o test-compile pmd:check` and Prettier on the Java file.
  - makes true K57, K58
  - work: other
  - files: `src/test/resources/calm/official/`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T2, done.** Add `shouldGiveBackEveryOfficialExample` to `CalmImportRoundTripTest` (K56). It takes every `.json` file under `src/test/resources/calm/official/` and requires 36 (the number the copy holds). For each: import a copy, delete the copy, export, apply the existing `assertSaysTheSame`, then judge as D120 says. When the start as it stands gives a report with no error, the export has no error. Otherwise the start with its `$schema` set to `CalmMapper.SCHEMA` must give a report, and the export has no error beyond its errors.

  The report is read through one new method of `CalmExportTest.CalmTool` that runs `validate -f json -o <file>` (D124). An error is an entry of severity `error`, compared as (code, path, message); all documents are judged from the same working folder. No report fails the test for the judged start and for the export; for the start as it stands it means "not accepted". Do not use the `errors()` helper, which finds no error where there is no report. Change no existing test or method. The failure names every document that fails, not the first only.

  No change to the program is expected: the 36 were measured to import and export the same (E87, E88). That measure read numbers as JavaScript does, and this test reads decimals as written. If a document fails, fix `importer/` or `export/`, never the copied document nor the judgement; register a new class in `reflect-config.json`, and correct `src/doc/README.adoc` if the fix makes it false.

  Before ending, run `./mvnw -o test-compile pmd:check` and Prettier on the Java files changed.
  - makes true K56
  - after T1
  - work: other
  - files: `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/main/java/io/morin/archicode/importer/`, `src/main/java/io/morin/archicode/export/`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/doc/README.adoc`
- **T3, done.** Store the workspaces of the official examples and open each one in the editor.

  1. Add `shouldWriteTheWorkspacesOfTheOfficialExamplesThatTheEditorOpens` to `CalmImportTest` (K60). It imports every `.json` file of `src/test/resources/calm/official/` (36) into a temporary folder, loads each folder with `workspaceFactory.create`, replaces the id of the `calm.workspace` tag with `00000000-0000-0000-0000-000000000000`, and compares the whole map `{"<path of the document>": {"<path of a workspace file>": "<text>"}}` with `src/test/resources/calm/official-workspaces.json` (D122), naming every document that differs. With `-Darchicode.golden.regenerate=true` the test writes that file. Generate it that way, never by hand, running this one test only so that the golden `calm/expected/` is not regenerated too. No `.archicode.yaml` file is added to the project.

  2. Add the test `the editor opens the workspace of every official CALM example` to `calm-import-workspace.test.js` (K59). It requires 36 entries, opens each with `memFolder` and `openLayered`, and requires `problemsOf(state)` to be empty, naming every document that fails. Move `problemsOf` unchanged from `shipped-files.test.js` to a new `src/test/javascript/viewpoint-kernel/problems-of.js` that both tests require; no test of `shipped-files.test.js` changes otherwise.

  If a workspace does not open, fix the importer, never the copied document nor the stored file by hand, keep the round trip test `shouldGiveBackEveryOfficialExample` passing, and regenerate.

  Before ending, run `./mvnw -o test-compile pmd:check`, and Prettier and ESLint on the files changed.
  - makes true K60, K59
  - after T1, T2
  - work: other
  - files: `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/test/resources/calm/official-workspaces.json`, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js`, `src/test/javascript/viewpoint-kernel/shipped-files.test.js`, `src/test/javascript/viewpoint-kernel/problems-of.js`, `src/main/java/io/morin/archicode/importer/`, `src/main/java/io/morin/archicode/export/`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutWhatNamesARemovedThingAndNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameTheRelationshipThatOnlyARemovedElementKept`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereANodeComesBackOrMoves`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldStillWriteAReplacesThatTheArchitectWrote`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheImportedMomentsWhenAPlateauIsAdded`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveTheAddedMomentAUniqueIdOfItsOwn`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameThePredecessorsOnceAPlateauIsReparented`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldPutTheDatedMomentsBackInDateOrder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutTheMomentOfAPlateauThatIsGone`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/javascript/viewpoint-kernel/shipped-files.test.js › every plateau of a workspace that has plateaus is opened, each compared with its baseline`
- `src/test/javascript/viewpoint-kernel/shipped-files.test.js › a shipped fixture whose manifest has a kind nobody knows does not open`
- `src/test/resources/calm/expected/`
- `src/test/resources/shipped-files/exceptions.json`

## Tests that the change can break

Its effect: wide.

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEveryHostingOfAnApplication`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutWhatNamesARemovedThingAndNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameTheRelationshipThatOnlyARemovedElementKept`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldRefuseToExportAgainWithoutOneWorkspaceId`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereANodeComesBackOrMoves`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldStillWriteAReplacesThatTheArchitectWrote`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheImportedMomentsWhenAPlateauIsAdded`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveTheAddedMomentAUniqueIdOfItsOwn`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameThePredecessorsOnceAPlateauIsReparented`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldPutTheDatedMomentsBackInDateOrder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutTheMomentOfAPlateauThatIsGone`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/javascript/viewpoint-kernel/shipped-files.test.js › src/test/resources/calm/expected/.archicode.yaml opens in the editor, on every plateau`
- `src/test/javascript/viewpoint-kernel/shipped-files.test.js › every plateau of a workspace that has plateaus is opened, each compared with its baseline`
- `src/test/javascript/viewpoint-kernel/shipped-files.test.js › a shipped fixture whose manifest has a kind nobody knows does not open`
