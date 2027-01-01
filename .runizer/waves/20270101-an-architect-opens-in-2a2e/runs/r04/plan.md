# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r04`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Preparatory refactoring of `importer/CalmImportMapper`, changing no behaviour and no test: separate the placement of the nodes (ends of the relationships, hosts, nesting, holder, layer, id, reference and kind) from the writing of the content (tags, links, shells, whole-document values, `calm.imported`, manifests, warning lines), so that a timeline can later call both for each moment. Placement must be open to what D73 and D74 will give it (relationships walked in another order, holders imposed beforehand, hosts withdrawn, ids and kinds given from outside), without doing any of that yet. `map(architecture)` gives the same bytes and the same warnings as today. It may move placement to a new `importer/CalmPlacement`; every new class or record is registered in `reflect-config.json`. Proof: all of `CalmImportTest`, `CalmImportRoundTripTest` and `NativeReflectionConfigTest` pass unchanged.
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
  - work: other
  - files: `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`
- **T2, done.** `import calm <file> --output <folder> [--url-to-local-file-mapping <json>]` writes a workspace with one plateau for each moment of a valid CALM timeline. The parameter is `<file>` (D79) and the help says how a timeline is imported (option, relative paths, URLs) and no longer says it is not imported. `CalmReader` takes an object with `moments` and no `nodes` list for a timeline; a moment's architecture may have no node. A new `CalmTimelineReader` builds the tree of moments (predecessors, listed in any order; with none, the chain of the array), reads the mapping only for a timeline (D69), and reads each architecture from the folder of the timeline or, for a name with `://`, from the mapped file, a relative one from the folder of the mapping (D68, FR18), with no network. A new `CalmTimelineMapper` does D62 (plateau ids, names, horizons), D73 (placement of each moment, relationships walked by `unique-id`, holder of an earlier moment of the chain first), D63 (a host held by nothing is not a host), D74 (one id, reference and kind for the whole timeline), D71 (the `calm.moment.<plateau>` records on the first node of the `baseline` architecture), D72 (`calm.imported` for each plateau, the same text on every element), D75 (plateau manifests and patches; keys of the objects in tag values sorted, in a timeline only; no patch changes the records) and D70 (the count line). In a timeline, a relationship that names no node of its architecture (such as an `options` whose decision has `nodes: []`) is not put on the first node of the document, as `firstNamed` does today: it goes on the first node of that moment in the order of first appearance of D74, so that a reordered `nodes` list moves nothing. A plateau manifest is written for `baseline` too; one node added at one place by two sibling moments is declared in each; the 3 MiB refusal covers plateau manifests. The import of an architecture alone writes the same bytes and lines as today. Warning lines of a timeline and the refusals of a faulty timeline or mapping are not of this task, except that `{"moments": []}` is one `error:` line saying `has no moment`. Tests: `CalmImportTest › shouldMakeAPlateauOfEachMomentOfATimeline` (K26, including a timeline of one moment, a later moment with no node and a URL read through a mapping) and `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange` (K29, including, in both moments, a relationship that names no node, the second listing its nodes in another order). Two changes of existing tests are intended and nothing else in them changes: in `shouldRefuseWhatItCannotReadAsAnArchitecture` the sentence of the `{"moments": []}` case, and in `shouldListImportCalmInTheGuideAndTheManual` the guide line, now with `<file>`. The guide has 73 bytes left of its budget: shorten other words of `guide.md`, keep `golden.md` equal to the guide, and regenerate the command reference of the manual by its test (leave the prose of the manual as it is). Register new classes in `reflect-config.json`.
  - makes true K26, K29
  - after T1
  - work: hard
  - files: `src/main/java/io/morin/archicode/cli/ImportCalmCommand.java`, `src/main/java/io/morin/archicode/importer/CalmImportService.java`, `src/main/java/io/morin/archicode/importer/CalmReader.java`, `src/main/java/io/morin/archicode/importer/CalmModel.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineReader.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/java/io/morin/archicode/importer/ImportIds.java`, `src/main/java/io/morin/archicode/export/CalmTags.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/main/resources/guide/guide.md`, `src/test/resources/guide/golden.md`, `src/doc/README.adoc`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T3, done.** The import of a timeline refuses what it cannot take, each as `error:` lines that name the file, moment, URL or node at fault, with exit 1, no stack trace and nothing written. FR14: no moment; two moments with one `unique-id`; a predecessor that names no moment (one that is no text names none); a cycle; several moments without a predecessor while others have one; a moment with no `detailed-architecture` (one that is no text counts as none); an architecture that is not there, is not a valid path or cannot be read as one; a URL with no mapping entry (also when no mapping is given); a mapping that cannot be read as an object of texts; a `baseline` architecture with no node, always (D77). Also refused, as the same faults of a node are today in `CalmReader`, each line naming the file and, for an entry, its place in the list: a `moments` that is no list; a moment that is not an object; a moment with no `unique-id` text. FR13 and D64, one line naming the node: two moments, whether or not one stands on the other, give one `unique-id` another layer or another holder (so also a hosting added or removed that changes the layer of a tree); or a moment removes a node and a moment standing on that one has it again. Two alternative moments that add the same node at the same place are imported. Any other odd or missing value of a moment or of the timeline is not refused but kept in tags (D65). No moment `unique-id` and no file reference such as `../../x` makes anything be written outside the output folder; a reference is only read. Tests: `CalmImportTest › shouldRefuseATimelineWhereANodeMovesOrComesBack` (K34, the alternative futures included), and timeline cases added to `shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder` for each mistake of FR14, for a `moments` that is no list, for a moment that is not an object, for a moment with no `unique-id` text, and for the `../../x` moment id and reference, checking that nothing is written. Existing cases of that test stay as they are.
  - makes true K34
  - after T2
  - work: sensitive
  - files: `src/main/java/io/morin/archicode/importer/CalmTimelineReader.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmReader.java`, `src/main/java/io/morin/archicode/importer/CalmImportService.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T4, done.** The import of a timeline prints the `warning:` lines of D78, with their exact wording, each only for a count above zero, and queued only once the folder is written. These are the lines of an architecture, each node and relationship counted once by `unique-id` over all moments, the holders of a key being also the timeline, each moment and each architecture file once (D66); the lines for moment descriptions, `current-moment`, `decision-status` and `decision-reason`; the line for `deployed-in` relationships whose host is held by nothing (not counted again among those written only in tags); the `diff` shows no change line, only when two architectures differ in what they hold for the whole document (D67); one line for each architecture path that an export will write as `<plateau>.architecture.json` under another name (a URL gets none); and one for each moment id written as another plateau id, beyond case. Two points of the counting: the `$schema` line covers the timeline too, which D71 does not keep, so it counts it when its `$schema` is there and is not the 1.4 timeline one (`TIMELINE_SCHEMA` of `CalmMapper`), beside each architecture file counted by today's rule; and a moment counts under `details` only when its `details` holds something that a tag keeps (a `detailed-architecture` that is a URL, or any other key), so a `details` with only a path gives no line. The lines of an architecture imported alone do not change. Test: a timeline case added to `CalmImportTest › shouldSayEverySortOfThingItWeakensOrLoses` that compares the whole list of lines for a timeline with every sort of kept value, its `$schema` naming another release and its architectures 1.4, and one with equal whole-document values and moments named by paths only, which has no `diff`, `details` line. The existing assertions of that test stay. That test passes today with no timeline in it: K30 is met only with these timeline cases.
  - makes true K30
  - after T2, T3
  - work: other
  - files: `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/java/io/morin/archicode/importer/CalmImportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`
- **T5, done.** `export calm` of a workspace imported from a timeline (an element of the baseline has `calm.moment.baseline` with `moment`, D71) gives back the timeline and one architecture for each moment, saying the same as at the start (D2). The tags `calm.moment.<plateau>` of the plateaus of the tree are then read (no longer metadata). All records and `calm.imported` are taken from the baseline load, so a moment or document value survives in a moment where the element that holds it is not (FR19), and everything is decoded before anything is written. Every plateau is overlaid, one with no element too, with its record (`document`, `absent`, `members`, `unheld`) and its own part of `calm.imported` (D72), as `CalmOverlay.apply(architecture, kept, moment, notPutBack)`. The timeline, when every plateau has a record (a new `export/CalmMoments`): moments in `position` order, each from its `values`, then the model: `unique-id` = kept or plateau id; `node-type` `moment`; `name` = the plateau's, else kept, else the id (none when listed as absent); `description` = kept, else the name unless absent; `details.detailed-architecture` = the kept URL, else `<plateau>.architecture.json`; a date horizon is `valid-from`, another one `metadata.horizon` unless it equals the kept `valid-from`; `predecessor` only if one was kept, as the moment `unique-id` of the overridden plateau; then the timeline keys and the 1.4 timeline `$schema`. Such plateaus are not told as lacking a description, nor as undated when the horizon is the kept one, and the horizon warning of the load is withdrawn for a plateau whose horizon and parent's horizon are the imported `valid-from` (D76: `PlateauTree` gives that sentence by plateau id, `Warnings.withdraw` takes it back; other commands still print it). A plateau with no record keeps today's rules. A workspace not imported from a timeline is exported as today, and the record `.archicode-calm.json` covers every file. Tests: `CalmImportRoundTripTest › shouldGiveBackATimelineThatSaysTheSame` (K27: imported files deleted, official tool on every document, second export with the same bytes; timeline with no predecessor, of one moment, and with a later moment with no node); `shouldGiveBackTheUrlsOfATimeline` (K28, the mapping in another folder; `CalmExportTest.CalmTool` may be given a way to pass a mapping to the official tool, with no existing test changed); a timeline case with fork, dated moments (one dated before the moment it follows) and metadata that exports with no `warning:` line, added to `shouldWarnOfWhatItCannotPutBackAndOfNothingElse` (K31); `CalmImportTest › shouldImportATimelineWhoseHostNothingHolds` (K35: import warning, every plateau loads, each exported architecture holds the `deployed-in` with no warning); a kept value of a later moment broken by hand, on an element and in a record, refused with nothing written, added to `CalmImportTest › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder` (K32); an imported `timeline.json` and its architectures, named as the export names its files, left byte for byte by `export calm -o` into their folder, added to `CalmImportRoundTripTest › shouldNeverWriteOverTheDocumentsThatWereImported` (K33). Existing assertions stay. The tests of K31, K32 and K33 already pass without these cases: each of these checks is met only with its timeline case. A value that the round trip shows the import drops is fixed in the importer. Register new classes in `reflect-config.json`.
  - makes true K27, K28, K31, K32, K33, K35
  - after T3, T4
  - work: hard
  - files: `src/main/java/io/morin/archicode/export/CalmMoments.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmTags.java`, `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java`, `src/main/java/io/morin/archicode/Warnings.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T6, done.** The manual and the architecture document say what the program now does with a CALM timeline; no code or test changes. Take every sentence and warning line from the code, not from memory. In `src/doc/README.adoc`: `[[import-calm]]` gives the timeline command with `--url-to-local-file-mapping` (what the mapping holds, where relative paths are read from, no network), the plateaus and tags written, the new warning lines, and the refusals, including a `baseline` architecture with no node and, for now, a node that moves or comes back (a hosting that changes the layer of a node included); it no longer says that a timeline is not imported. It also says which plateau a command without `--plateau` reads after such an import, which writes no `settings.current` (`WorkspaceFactory.chosen`): the last moment of a timeline in one line, even when `current-moment` names an earlier one, such as before a proposed or rejected future; none on a forked timeline, where the command stops. It says how to read the moment of `current-moment`: `--plateau <id>`, or `settings.current: <id>` in `.archicode.yaml`, `<id>` being the plateau of that moment, and what `export calm` then says of that setting. `[[export-calm]]` says what a workspace imported from a timeline gives back (order, predecessors, URLs, file names written, no warning about its imported plateaus, the horizon warning) and `[[errors-and-warnings]]` stays complete. The generated command reference is not edited by hand. In `docs/architecture/manifests/archicode.yaml`, the description of the importer says that `import calm` takes an architecture or a timeline; no element is added. Kinds of manifest and of element stay as they were (K37). Proof besides the reading: the manual tests `manual-skeleton`, `manual-voice` and `manual-howto`, and the Java `CommandReferenceTest` and `Architecture*Test`, pass.
  - makes true K36, K37
  - after T5
  - work: other
  - files: `src/doc/README.adoc`, `docs/architecture/manifests/archicode.yaml`
- **T7, done.** Settle what the verification of the whole change refused, and nothing else:

  - after the change, the test command wrote no report
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/main/java/io/morin/archicode/cli/ImportCalmCommand.java`, `src/main/java/io/morin/archicode/importer/CalmImportService.java`, `src/main/java/io/morin/archicode/importer/CalmReader.java`, `src/main/java/io/morin/archicode/importer/CalmModel.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineReader.java`, `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, `src/main/java/io/morin/archicode/importer/ImportIds.java`, `src/main/java/io/morin/archicode/export/CalmTags.java`, `src/main/resources/guide/guide.md`, `src/test/resources/guide/golden.md`, `src/doc/README.adoc`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmMoments.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java`, `src/main/java/io/morin/archicode/Warnings.java`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `docs/architecture/manifests/archicode.yaml`, `src/main/java/io/morin/archicode/CLAUDE.md`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEveryHostingOfAnApplication`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutWhatNamesARemovedThingAndNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameTheRelationshipThatOnlyARemovedElementKept`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldRefuseToExportAgainWithoutOneWorkspaceId`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldListTheDatedPlateausInTheOrderOfTheirDates`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepAHorizonThatIsNoDateAsTextAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOverNoFileButThoseOfAnExport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/resources/calm/expected/ (the workspace the import of an architecture writes)`

## Tests that the change can break

Its effect: wide.

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEveryHostingOfAnApplication`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutWhatNamesARemovedThingAndNothingElse`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameTheRelationshipThatOnlyARemovedElementKept`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldRefuseToExportAgainWithoutOneWorkspaceId`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteNoEmptyTextInTheMetadata`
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
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveNoWarningForAPlainWorkspace`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteNothingWhenALinkLeadsNowhere`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldRefuseAnElementWithAnEmptyId`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldLeaveTheWorkspaceAsItWas`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteTheFilesInTheFolderOfTheOutputOption`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOverNoFileButThoseOfAnExport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeListedInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/java/io/morin/archicode/export/CalmMapperTest.java › shouldTellADeclaredReferenceThatHasNoNodeAndWasNotRemoved`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › exportsCalmWithTheFilesAndWarningsOfTheCommand`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › answersEachCalmExportWithItsOwnSentencesOnly`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › refusesACalmExportWithTheErrorOfTheCommand`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › writesNoCalmFileOutsideTheServedFolder`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › writesACalmExportOverNoFileOfTheWorkspace`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › answersACalmExportAsTheSharedCaseSays`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › itIsUnderItsBudget`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › everyCommandAndEveryOptionIsInTheGuide`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › theHandWrittenPartNamesQueryImpactItsOptionsAndTheContainmentRule`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › everyKindAndWhatItHoldsIsInTheGuide`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › theWorkspaceOfTheGuideIsDrawnAndItsCommandsExitAsTheGuideSays`
- `src/test/java/io/morin/archicode/cli/GuideViewPropertiesTest.java › theKeysTheGuideSaysTheCommandLineIgnoresChangeNothing`
- `src/test/java/io/morin/archicode/cli/GuideViewPropertiesTest.java › everyKeyTheEditorWritesIsInTheGuide`
- `src/test/java/io/morin/archicode/doc/GuideCorpusTest.java › theManifestsOfTheGuideConformToTheSchema`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theListOfTheCommandsNamesTheCommandsOfTheFirstLevelWithTheirDescriptions`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyCommandLineOfTheListingsNamesACommandAndOptionsTheProgramHas`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand`
- `src/test/java/io/morin/archicode/doc/ArchitectureModelTest.java › shouldLoadBetween35And50ElementsWhoseRelationshipsLeadToAnElement`
- `src/test/java/io/morin/archicode/doc/ArchitectureModelTest.java › shouldAnswerQueryGraphWithNothingOnTheErrorOutput`
- `src/test/java/io/morin/archicode/doc/ArchitectureDriftTest.java › shouldFindNoProblemOnTheRepository`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`
- `src/test/java/io/morin/archicode/it/EditorServeIT.java › exportsCalmFromThePackagedApplication`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/javascript/manual-skeleton.test.js › every id of the fixture is defined, at the start of a line or inline`
- `src/test/javascript/manual-voice.test.js › the other filler words are absent outside listings and code spans`
- `src/test/javascript/architecture-model.test.js › the model of ArchiCode opens in the editor with no problem and no console error`
