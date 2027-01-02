# An architect opens in ArchiCode an architecture written in CALM, without…: plan

Run `20270101-an-architect-opens-in-2a2e-r03`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Characterization test, with no change to the program: add `shouldShowAnEditOfTheWorkspaceInTheNextExport` to `CalmImportRoundTripTest`. Import a valid architecture, export it, change the description of one node in its manifest, add a relationship between two elements of one layer, and export into the same folder. The export succeeds. The whole new document equals the earlier one but for that description and one more `connects`. The official tool accepts it. The test is expected to pass on today's code (E52), so make sure it can fail, for example by expecting the old description for a moment.
  - makes true K18
  - work: other
  - files: `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T2, done.** After an element is removed, even the first node, the export into the same folder still succeeds and tells what only that element's tags held.

  Import (`CalmImportMapper`): write `calm.workspace` on every element (D49). Also write `calm.imported` on every element, the same value, coded as any `calm.` value, left out when empty (D50). In this task it has the parts `document` and `tagged` only; `dangling` belongs to T3. `document` lists the names of the keys kept for the whole document, `members` when an order of members is recorded, and `$schema` whenever `keepsItsSchema` is true, whether the schema is kept or absent (D55). `tagged` lists the identifiers of the relationships in `unheld` and of the shells whose `nodes` is not empty. An empty part is left out.

  `CalmTags`: add `IMPORTED`, with `imported` reserved (so a CALM key of that name is encoded) and read on an element only. `CalmOverlay` reads it as no key of CALM, never writes it to the document, takes the union of what the elements hold, and checks its shape, so a cut tag is today's `error:` line.

  Export: add to `Findings` a sorted set of sentences, printed after today's ones, each once even with several architectures. When no element has `calm.moment.baseline` and `document` is not empty, one line: `the values of the whole document are gone with the element that held them: ` followed by the names, each in back-quotes, `members` being worded `the order and grouping of the members`. In that case also apply D55: write no `$schema` when `document` lists it. Each identifier of `tagged` that is not written gets the line: the relationship `R` is gone with the element that held it in its tags. No line for what belongs to the removed element itself (D45).

  New tests in `CalmImportRoundTripTest`: `shouldExportAgainAfterTheFirstNodeIsRemoved` (K21: a document with `flows`, `adrs` and other nodes, where nothing else names the removed node, since dropping such names is T3's; cover also an `options` document with no `$schema`; the case of a node with two `composed-of` is added by T3) and `shouldNameTheRelationshipThatOnlyARemovedElementKept` (K22). In `shouldReadCalmTagsWrittenByHand`, add a broken `calm.imported`.

  Existing tests that change on purpose, as the design asks; each still proves the same thing and nothing else in them is weakened:

  - `shouldHoldAnArchitectureAsElementsLinksAndTags` also expects `calm.workspace` and `calm.imported` on `shop.api`.

  - `shouldKeepInTagsWhatTheModelWouldNotGiveBack` also sets `calm.imported` aside.

  - `shouldRefuseToExportAgainWithoutOneWorkspaceId` removes the id from both elements, and for two ids replaces the one of `bank`.

  - `shouldWriteTheExpectedWorkspaceThatTheEditorOpens` replaces the drawn id by the expected one in every manifest that holds it, not in `web.yaml` only; the expected id may at first be in `web.yaml` only.

  Then regenerate `src/test/resources/calm/expected/` with `-Darchicode.golden.regenerate=true` and read the diff: only tags are added, and the id stays. Register any new class, nested ones included, in `reflect-config.json`.
  - makes true K22
  - work: sensitive
  - files: `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/java/io/morin/archicode/export/CalmTags.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, `src/test/resources/calm/expected/.archicode.yaml`, `src/test/resources/calm/expected/manifests/application/web.yaml`, `src/test/resources/calm/expected/manifests/application/api.yaml`
- **T3, done.** A name of something the architect removed is left out of the export and told; a name that named nothing at the start stays, with no warning; what was already empty or incomplete at the start is written as it was.

  New public class `export/CalmNames`, the one place that knows where CALM names another thing (D51): ends and link-end interfaces of `connects`, actor and nodes of `interacts`, container and nodes of `composed-of` and `deployed-in`, nodes and relationships of the decisions of `options`, and transitions of the flows of the document. It has two uses.

  - Import: `CalmImportMapper` asks it what names nothing in the start, removing nothing, and records it in `calm.imported` as `dangling`: entries `["node",x]`, `["relationship",x]`, `["interface",node,x]`, checked against what the start declares, with no cascade.

  - Export: `CalmOverlay` takes out what names nothing and is not in `dangling`: first node and interface names, then relationship names in decisions and flows.

  Only what this export emptied or broke is left out whole (D46): (a) a `connects`, `interacts`, `composed-of`, `deployed-in` or flow from which a name was taken out here and that CALM refuses without it (a `connects` without an end, an `interacts` without actor or nodes, a nesting or hosting without container or members, a flow without transition); (b) a `composed-of` or `deployed-in` kept on its container (it had a member at the import) that neither the model nor its tags give a member. Anything else, empty or odd as it may be, such as an `interacts` with `nodes: []` or a flow with `transitions: []` already so at the start, is not touched and gets no line. An `interfaces` or `flows` key is removed only when this emptied it. A decision stays with an empty list.

  One line for each thing, through the sentences added by T2:

  - the flow `F` is left out of CALM: no transition of it names a relationship that is left

  - the relationship `R` is left out of a transition of the flow `F`: there is no such relationship

  - the node `N` is left out of the relationship `R`: there is no such node

  - the relationship `S` is left out of the relationship `R`: there is no such relationship

  - the interface `I` is left out of the relationship `R`: the node `N` has no such interface

  - the relationship `R` is left out of CALM: it names `N`, and there is no such node

  - the relationship `R` is left out of CALM: no member of it is left

  - the relationship `R` is left out of CALM: the record of the grouping is gone, and every member of the node `N` is written in another relationship

  The last one replaces `no member of it is left` in one case (D56): the record of members went with the values of the whole document (no element has `calm.moment.baseline`), so the first `composed-of` (or `deployed-in`) of a container received all its members and a later one is empty. A relationship told by one of these lines gets no `is gone with the element` line from T2.

  Tests in `CalmImportRoundTripTest`:

  - New `shouldWarnOfWhatItCannotPutBackAndOfNothingElse` (K19).

  - New `shouldLeaveOutWhatNamesARemovedThingAndNothingElse` (K20), on three starts. (1) A document that names the CALM `$schema` and already holds three names that name nothing: a node `nobody`, a relationship in a flow transition and an interface at the end of a link. The architect removes every nested member of a `composed-of`, the only application of a `deployed-in` and the destination of a link between the two layers, and points a link that names an interface to a node without it. No empty list of members, no removed name and no such interface is written; each is told; the three names of the start stay with no line; the official tool reports no error that the start did not get, errors compared by their message alone since removals shift the places. (2) An `options` architecture with no `$schema`: remove a node and a relationship that a decision names (the removed node is not the one whose tags hold the `options` relationship, which is the first node it names), and compare the decision in the exported document and its two lines. The official tool does not check these names, so the test must. (3) A document with an `interacts` and a `composed-of` of `nodes: []` and a flow of `transitions: []`: its unchanged import comes back as it was, with no `warning:`.

  - Extend `shouldExportAgainAfterTheFirstNodeIsRemoved` of T2 (K21): the start also holds a system with two `composed-of`; after the first node is removed, the second is left out with the line of D56, its members are in the first, and the official tool accepts the export.

  Names are looked up in sets. The existing round-trip tests must still give back every name of the start, with no warning. Register the new class and its nested ones in `reflect-config.json`.
  - makes true K19, K20, K21
  - after T2
  - work: hard
  - files: `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmTags.java`, `src/main/java/io/morin/archicode/importer/CalmImportMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T4, done.** The links of one `interacts` that differ are each written with their own label and values (D43, D52). In `CalmOverlay`, the links of one `interacts` from one actor are taken in the order of their members. Each joins the first set with the same label (or none, for all) in which no tag, `calm.` or not, has another value; else it starts a set. A set is written from all the tags of all its links, not from those of its first link alone as today; qualifiers are united as today. The set with the first member keeps the `unique-id`; each other set takes the identifier the export gave its first link. Each has the kept values of the `interacts`. When there is more than one set, one line, through the sentences added by T2: the links of the relationship `R` differ: it is written as \<n\> relationships. Links that agree stay one relationship, as today.

  New test `shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer` in `CalmImportRoundTripTest` (K23): one of two links relabelled, and equal labels with one tag that has two values; the official tool accepts the export. Register any new nested class in `reflect-config.json`.
  - makes true K23
  - after T2
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T5, done.** No two nodes, relationships or interfaces of an exported imported architecture share a `unique-id`, and which one keeps it is the same on every run.

  `CalmMapper.toTree` walks the elements sorted by reference, and `Kept.links` keeps insertion order (today a `HashMap`, E59). In `CalmOverlay` (D53): nodes get their final `unique-id` first, claimed in the order of the identifiers the export gives them, and the ends of the links follow. Relationships get theirs after the grouping of `interacts` and the pruning of names: first the links, by source identifier then place in that element, then those held in tags, by holder. One that does not keep the shared one gets the identifier the export gives a thing with no kept one (for one held in tags, made the same way, as sort and hash); an identifier already taken gets `-2`, `-3`. On a node that does not keep its `unique-id`, an interface whose `unique-id` the keeper also has is written `<interface>:<identifier of the node>`, and the links that end on that node follow (D54).

  A line saying that a relationship is left out (`the relationship R is left out of CALM: …`) is printed only when no relationship of the exported document has its `unique-id` (D51). So the copied manifest of a container, which has the kept `composed-of` and none of the members, drops its empty relationship with no line: the original is written.

  One line for each, through the sentences added by T2:

  - more than one node has the `unique-id` `X` in its tags: one keeps it

  - more than one relationship has the `unique-id` `X` in its tags: one keeps it

  - the interface `I` of the node `N` is written as `J`: another node has that `unique-id`

  New test `shouldGiveEachThingItsOwnIdentifier` in `CalmImportRoundTripTest` (K24): copy the link `web-to-api`, tags included, to another destination; copy a manifest that has an interface under a new element id; and copy the manifest of a container that has a `composed-of`, without its children, under a new element id. Each `unique-id` is written once, the shared ones are named, no line says that a relationship whose `unique-id` is written is left out, and the official tool accepts the export. A workspace with no `calm.` tag is written as today, and an unchanged import exports as before. Register any new nested class in `reflect-config.json`.
  - makes true K24
  - after T2, T3, T4
  - work: hard
  - files: `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/java/io/morin/archicode/export/CalmOverlay.java`, `src/main/java/io/morin/archicode/export/CalmNames.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`
- **T6, done.** Bring the manual `src/doc/README.adoc` up to date with the program, reading the exact warning lines in the code. In `[[export-calm]]`: give every new `warning:` line, that of a grouping whose record is gone included, and say what a new export of a changed imported workspace leaves out: names of removed things, flows and relationships from which this leaves nothing CALM accepts, what only the tags of a removed element held, and the values of the whole document when the element that held them (the first node) is removed, the order and grouping of the members included (several `composed-of` or `deployed-in` of one node are then written as one). What was already empty at the start stays. Say also what is written apart or under another identifier (links of one `interacts` that differ, shared `unique-id`s, copied interfaces). In `[[import-calm]]`: name the tag `calm.imported`, and say that `calm.workspace` and `calm.imported` are on every element, not on the first node only. Correct every other sentence of these two sections that the change makes false, such as one that says the links of an `interacts` always become one again. Leave the generated block of `[[command-reference]]` as it is, start no line with `//`, and use no filler word that `manual-voice.test.js` refuses.
  - makes true K25
  - after T2, T3, T4, T5
  - work: other
  - files: `src/doc/README.adoc`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldWriteTheExpectedWorkspaceThatTheEditorOpens`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldRefuseToExportAgainWithoutOneWorkspaceId`
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldReadCalmTagsWrittenByHand`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`

## Tests that the change can break

Its effect: wide.

- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEveryHostingOfAnApplication`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldKeepInTagsWhatTheModelWouldNotGiveBack`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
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
- `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/java/io/morin/archicode/doc/ShippedFilesTest.java › shouldLoadEveryWorkspaceTheRepositoryShipsOnEveryPlateau`
- `src/test/java/io/morin/archicode/doc/MistakeSweep.java › shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyCommandLineOfTheListingsNamesACommandAndOptionsTheProgramHas`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand`
- `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- `src/test/javascript/manual-voice.test.js › the gate words journey, prowess, delve and unlock are absent outside listings and code spans`
- `src/test/javascript/manual-voice.test.js › the other filler words are absent outside listings and code spans`
