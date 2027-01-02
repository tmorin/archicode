# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r05`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Import a timeline in which a node moves (to another holder or layer) or comes back, where `import calm` refuses it today. Remove `refuseMovesAndReturns`, and the file name that `CalmTimelineMapper.map` takes only for it. Put what follows a node through the plateaus (ids of D98, former references and `replaces` of D99) in the new `importer/CalmLineage`, registered with its nested records in `reflect-config.json`, and choose holders as D100 says. Pair elements between a plateau and its parent by node AND same layer and reference. One that does not stay is a `REMOVE` of the old reference (none when its holder goes too) and a new manifest of that plateau under the new reference, with `replaces`; what a moved node holds follows the same rule. Patches on those that stay give links and hosts the new references and set `replaces` as D99 says. The records of the moments follow the first node when it is added again. A change of layer is the same operation, with no `replaces` across layers. Only `person` or `system` stays one kind for the whole timeline. Count relationships as D103 says. Leave the choice of each moment's layers and hosts as it is. Correct the javadoc of `CalmTimelineMapper`.

  Tests in `CalmImportTest`. New `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`: with a node `b-2`, `web` (linked and hosted) moves from `a` to `b`, then `b` with `web` leaves and comes back; each plateau loads and holds exactly the nodes of its moment under their holders, with their links and hosts; the returned `b` has an id that is neither `b` nor `b-2` and the `calm.unique-id` `b`. Also a node that leaves its holder in the moment the holder leaves, and the `imported <n> elements and <m> relationships` line.

  Add to `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`: `web` (with a child, a caller and a host) moves from `a` to `b` and back; `b` leaves and comes back twice; a node with a caller leaves, comes back, is inherited by a moment that changes nothing of it, THEN moves under another holder and is inherited again; the first node of the first architecture moves and back; a node is named by two `composed-of`, one of which a middle moment drops. `diff` of each moment against EACH moment it stands on shows only what the two architectures differ in, and for equal ones nothing but `moved` rows with no nature (D94 allows a `kind` nature when the holder gives another kind, and ignored-entry warnings of `replaces`).

  Keep the name of `shouldRefuseATimelineWhereANodeMovesOrComesBack` and change it as D97 asks, the one allowed change to its assertions: its four refused timelines become imports that exit 0, write only in their own output folder and hold each moment's graph in each plateau; for the `env` hosting case assert only exit 0 and that both plateaus load, not their layers; its case of alternative moments stays.

  Do not compare the whole error output of an import that moves a node: this task prints no `warning:` line for moves. Keep `./mvnw -o test-compile pmd:check` passing.
  - makes true K40
  - work: hard
  - files: `src/main/java/io/morin/archicode/importer/CalmLineage.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportService.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T5, done.** Give each node of a timeline one layer over all its moments, so that a hosting added or removed changes no layer, and make a host that some moment has held by nothing a host in no moment (D93, D105). Compute both as D106 says in the new `importer/CalmLayers`, registered with its nested records in `reflect-config.json`: `CalmPlacement.ofMoment` becomes one pass that receives the dropped hosts and the marks of its moment, and its loop on loose hosts moves to `CalmLayers`. `CalmPlacement.of`, the import of an architecture alone, keeps its behaviour. Place a node with two layers (hosted in one moment, a host in another) as D107 says. The existing line on `deployed-in` relationships whose host is held by nothing counts those of the dropped hosts. Correct the javadoc of `CalmPlacement` and `CalmTimelineMapper`.

  Tests in `CalmImportTest`. Add to `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`, comparing each moment with each moment it stands on: a hosting added on nodes already there gives no `new` or `removed` row; a host at the top that gains a holder gives no `deployment` nature for a hosting that both moments say alike. Add to `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`: a node that is hosted in one moment, neither in the next and a host in the third, with a node it holds, and the layer of each in each plateau (D107). Add to the `env` hosting case of `shouldRefuseATimelineWhereANodeMovesOrComesBack` that `env` and `env.box` are of the technology layer in both plateaus. Do not compare the whole error output of an import that moves a node. Keep `./mvnw -o test-compile pmd:check` passing.
  - makes true K41
  - after T1
  - work: hard
  - files: `src/main/java/io/morin/archicode/importer/CalmLayers.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmLineage.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T2, done.** Make the import of a timeline tell every change of reference or layer, with the wording of D102, computed in `importer/CalmLineage`. One `warning:` line for each node that a plateau holds under another reference or layer than the last plateau under it that held it (a move, a move back or a return), as in \`\`the node `web` changes place: in the plateau two it is `b.web` of the application layer\`\`. A plateau that only inherits it, and a hosting added on nodes already there, give no line. Then, once, when a node has more than one reference or layer anywhere in the timeline, alternative moments included: \`\`nodes change reference or layer: `diff` against a moment that is not stood on can show changes the architectures do not have\`\`. Then, once, when a node has two layers: \`\`nodes change layer: `diff` shows them as removed and new\`\`. These lines come after today's count lines (the `diff` one included) and before the rewritten ids, plateaus from the root down.

  Add to `CalmImportTest.shouldSayEverySortOfThingItWeakensOrLoses`, keeping its assertions and comparing the whole list of lines: a move and back, a return, a hosting added on nodes already there, a node hosted in one moment and a host in another, alternative moments that place one node differently, and alternative moments that add one node at the same place, which give none of these lines. Keep `./mvnw -o test-compile pmd:check` passing.
  - makes true K42
  - after T1, T5
  - work: other
  - files: `src/main/java/io/morin/archicode/importer/CalmLineage.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T3, done.** Make `export calm` leave out of `metadata.replaces`, with no warning, each entry that names an element with the same `calm.unique-id`, looked up by layer and reference in the workspace and its steps (D101), in `CalmMapper.add` (passed-over declarations included) and in the check of declarations, which counts an entry left out as held. Any other entry is still written with today's `replaces` warning, and a workspace with no `calm.` tag exports as today. Then prove the round trip of timelines with moves, and fix in the listed files whatever it shows lost, changed or warned of by the export.

  New tests in `CalmImportRoundTripTest`. `shouldGiveBackATimelineWhereANodeComesBackOrMoves`: `b` leaves and comes back twice, `web` moves from `a` to `b` with what it holds and back, and the first node of the first architecture moves under another and back; import and export exit 0, every plateau loads, the exported timeline and architectures say the same as at the start, the official tool accepts them, and the export prints no `warning:` line and writes no `metadata.replaces` (the import may print `warning:` lines for the moves). `shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes`: the same for a hosting added on nodes already there then removed, a host at the top that gains a holder, a node hosted in one moment and a host in another, two alternative moments that place one node under different holders, a hosted application that moves to another holder, and a node that leaves its holder in the moment the holder leaves. `shouldStillWriteAReplacesThatTheArchitectWrote`: in a later plateau of an imported timeline with a moved node, add by hand a `replaces` that names a removed element of another `unique-id`; the export writes that entry with the `replaces` warning and none of the entries that name the same node. Keep `./mvnw -o test-compile pmd:check` passing.
  - makes true K38, K39, K43
  - after T1, T5
  - work: hard
  - files: `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmMoments.java`, `src/main/java/io/morin/archicode/importer/CalmLineage.java`, `src/main/java/io/morin/archicode/importer/CalmLayers.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T4, done.** Make the help and the manual say what the program now does. In the help of `cli/ImportCalmCommand`, drop the refusal of a timeline in which a node moves or comes back, and regenerate the command reference of the manual with `CommandReferenceTest`. In `[[import-calm]]` of `src/doc/README.adoc`: remove the refusal bullet and its error sample. Say that a moved or returned node can be held under another reference with its `unique-id` kept; that `diff` then shows `moved` rows and may warn of ignored entries of `replaces`; that against a moment that is not stood on (the other direction, or alternative moments) it can show changes the architectures lack; that a node has one layer over a timeline; that a host held by nothing in one moment hosts nothing in any; and that a node hosted in one moment and a host in another shows as removed and new. Give the new `warning:` lines and their place, taken from the code, and correct every sentence on timelines that is now false, such as those on the holder a node keeps, the ids and kinds over the moments, what the patches set and the line on hosts held by nothing. In `[[export-calm]]`, say that an entry of `replaces` naming an element of the same `calm.unique-id` is not written in `metadata.replaces`, without a warning, even when written by hand. Do not edit `src/main/java/io/morin/archicode/CLAUDE.md`: a human corrects it after the run.
  - makes true K44
  - after T1, T5, T2, T3
  - work: other
  - files: `src/main/java/io/morin/archicode/cli/ImportCalmCommand.java`, `src/doc/README.adoc`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`

## Tests that the change can break

Its effect: wide.

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEveryHostingOfAnApplication`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteNoEmptyTextInTheMetadata`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveNoWarningForAPlainWorkspace`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/export/CalmMapperTest.java › shouldTellADeclaredReferenceThatHasNoNodeAndWasNotRemoved`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theListOfTheCommandsNamesTheCommandsOfTheFirstLevelWithTheirDescriptions`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyCommandLineOfTheListingsNamesACommandAndOptionsTheProgramHas`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand`
- `src/test/java/io/morin/archicode/doc/ManualExamplesTest.java › shouldLoadEveryWorkspaceOfTheManual`
- `src/test/javascript/manual-voice.test.js › the gate words journey, prowess, delve and unlock are absent outside listings and code spans`
- `src/test/javascript/manual-voice.test.js › the other filler words are absent outside listings and code spans`
- `src/test/javascript/manual-skeleton.test.js › every id of the fixture is defined, at the start of a line or inline`
