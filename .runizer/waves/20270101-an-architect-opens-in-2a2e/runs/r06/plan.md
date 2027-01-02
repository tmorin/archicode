# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r06`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T8, done.** Take back the finished code of this run, kept in the commit `refs/keep/r06`, which sits directly on `HEAD`. Do not write it again and do not redesign it: its tasks had passed and only its verification was left.

  What it brings: an imported CALM timeline keeps what its moments said when plateaus are added, re-parented, removed or given another id; an added plateau's architecture takes the values of the plateau it overrides; predecessors and date order are written as the official tool wants them; each loss is told by a `warning:` line; the import of a timeline always writes `calm.imported` with an entry for every plateau, and `unsorted` when dates are out of order; the manual and the project's instruction file say so.

  Nine files differ: `src/doc/README.adoc`; `src/main/java/io/morin/archicode/CLAUDE.md`; in `src/main/java/io/morin/archicode/`: `export/CalmExportService.java`, `export/CalmMapper.java`, `export/CalmMoments.java`, `export/CalmOverlay.java`, `importer/CalmTimelineMapper.java`; in `src/test/java/io/morin/archicode/cli/`: `CalmImportRoundTripTest.java`, `CalmImportTest.java`.

  How: for each file, read all of `git diff HEAD refs/keep/r06 -- <file>` (a long output is saved to a file: read that file) and make the same changes with the edit and write tools; `git show refs/keep/r06:<path>` gives a whole file. Do not use `git checkout` or `git restore`. Before any other change, `git diff refs/keep/r06 -- <the nine files>` must print nothing.

  In the kept version, some existing test code is only reformatted, two existing tests gain cases (`shouldShowAnEditOfTheWorkspaceInTheNextExport`, `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`), and one expected value of `CalmImportTest › shouldMakeAPlateauOfEachMomentOfATimeline` gains `"baseline": {}` on purpose (D118). Keep all three as they are there. Take `CLAUDE.md` as it is there, with its corrected paragraph on what `import calm` refuses. If the edit of that file is refused to you, say so and give the text to put there.

  Then prove it: the whole Java unit suite, `./mvnw -o test-compile pmd:check`, Prettier on the changed Java files, the JavaScript suite, and the integration tests `CalmImportIT` and `CalmExportIT`. Change only what does not pass, with the smallest fix that holds to the design, never by weakening a test. Read the part of `src/doc/README.adoc` that you brought back against K55. Keep `jacoco-quarkus.exec` out of the work.
  - makes true K46, K47, K48, K49, K50, K51, K52, K53, K54, K55
  - work: hard
  - files: `src/doc/README.adoc`, `src/main/java/io/morin/archicode/CLAUDE.md`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmMoments.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T9, done.** Settle what the verification of the whole change refused, and nothing else:

  - the reader of the change refuses it: F1: In an imported timeline, the line saying that what the moments said is gone is not printed when `baseline` has no imported element left, although later plateaus still hold some. The kept data is read only if the load of `baseline` has `calm.` tags (`if (isFirst && !kept.isEmpty())`), so `moments` stays null and `calm.imported` of the other plateaus is never asked. Tried with the packaged jar: moment `one` holds `shop`, moment `two` adds `web`, both with `adrs` and `metadata`; `shop.yaml` replaced by an element with no tag. The export prints only the three lines on plateaus with no description. The timeline is written from the plateaus alone: the moments' `unique-id` `one`, descriptions and `adrs`, `current-moment`, the timeline's `metadata` and both architectures' `adrs` and `metadata` are all lost. A relationship kept in the removed element's tags would by the same reading not be named either. This breaks FR31, D119 and the need that a loss is always told, and makes false the manual's 'one line says that all this is gone'. Right when this case prints `what the moments, the timeline and the whole documents said is gone with the element that held it`, with a case in the test where `baseline` is left with no imported element (src/main/java/io/morin/archicode/export/CalmExportService.java:108)
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `src/doc/README.adoc`, `src/main/java/io/morin/archicode/CLAUDE.md`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmMoments.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`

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
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldRefuseToExportAgainWithoutOneWorkspaceId`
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
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldListTheDatedPlateausInTheOrderOfTheirDates`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`

## Tests that the change can break

Its effect: wide.

- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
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
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEachEmptyValueItDoesNotWrite`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOneArchitectureForEveryPlateau`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldMakeTheSameIdentifiersWhateverElseIsThere`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteATimelineOnlyForAWorkspaceWithPlateaus`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldListTheDatedPlateausInTheOrderOfTheirDates`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveTheKindToAnActorThatHoldsAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldCountWhatItLeavesOutOrWeakensOnce`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteTheFilesInTheFolderOfTheOutputOption`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOverNoFileButThoseOfAnExport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeListedInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/export/CalmMapperTest.java › shouldTellADeclaredReferenceThatHasNoNodeAndWasNotRemoved`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › exportsCalmWithTheFilesAndWarningsOfTheCommand`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › answersEachCalmExportWithItsOwnSentencesOnly`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › refusesACalmExportWithTheErrorOfTheCommand`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › writesACalmExportOverNoFileOfTheWorkspace`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theListOfTheCommandsNamesTheCommandsOfTheFirstLevelWithTheirDescriptions`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyCommandLineOfTheListingsNamesACommandAndOptionsTheProgramHas`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand`
- `src/test/java/io/morin/archicode/doc/ManualExamplesTest.java › shouldLoadEveryWorkspaceOfTheManual`
- `src/test/java/io/morin/archicode/cli/PlateauComparisonTest.java › theManualShowsWhatTheCommandPrintsOnTheWarehouse`
- `src/test/java/io/morin/archicode/cli/PlateauComparisonTest.java › theManualShowsWhatTheCommandPrintsOnTheExampleOfTheManual`
- `src/test/javascript/manual-skeleton.test.js › every id of the fixture is defined, at the start of a line or inline`
- `src/test/javascript/manual-skeleton.test.js › the level-0 headings after the title are the six parts, in order`
- `src/test/javascript/manual-voice.test.js › the gate words journey, prowess, delve and unlock are absent outside listings and code spans`
- `src/test/javascript/manual-voice.test.js › the other filler words are absent outside listings and code spans`
- `src/test/javascript/manual-voice.test.js › the old title States of an architecture is gone and no text calls a plateau a state`
- `src/test/javascript/viewpoint-kernel/help.test.js › every anchor of the manual that the editor links to is written in the manual`
- `src/test/javascript/viewpoint-kernel/settings-help-anchors.test.js › every anchor the help of Settings names is an anchor of the manual`
