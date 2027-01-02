# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r06`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

After the architect changes an imported timeline and exports again into the same folder, the export succeeds, shows the change, stays accepted by the official tool and warns of what it cannot put back. Once a plateau is added or re-parented, each moment but that of `baseline` names the predecessor of its plateau, with a warning (D11); a test adds a plateau to an imported timeline with no predecessor and validates the export. A date edited on an imported plateau does not give a refused timeline either: the dated moments are put back in date order, with a warning (D11 does not name this case, and the official tool refuses `moments-must-be-sorted-by-valid-from`). An imported architecture that gets its first plateau exports into the same folder as a timeline with one architecture for each plateau: a test shows that the added plateau's architecture keeps the values of the whole document and of `composed-of` and `deployed-in` (D11), that the official tool accepts the result, and that the warnings name what is lost and nothing else (D6).

- **C6.** After the architect changes a description and adds a relationship in a workspace imported from an architecture or a timeline and already exported, a new `export calm` into the same folder succeeds and shows both changes, with the rest as before
  - from N1, N2, E4, E21, E30
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- **C8.** The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`
  - from N4, N3, E5, D6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`

## Functional requirements

- **FR24.** In a workspace imported from a timeline, each moment whose plateau is still there is written with what the import kept of it (its `unique-id`, `description`, decisions, `adrs`, `metadata`, URL), and the timeline with its own keys such as `current-moment`, whatever plateaus were added, re-parented or removed
  - from C6, C8
- **FR25.** An added plateau gets a moment made from the plateau as the export makes one today, listed after the imported moments unless its date places it earlier, and the lines on plateaus with no description name added plateaus only
  - from C6, C8, D112
- **FR26.** When the id of an added plateau is the `unique-id` of an imported moment, the added moment is written under another `unique-id`, which its successors name as predecessor, and a line says so
  - from C8, D114
- **FR27.** Once a plateau is added or re-parented, each moment but that of `baseline` names as `predecessor` the `unique-id` written for the plateau it overrides, and that of `baseline` names none
  - from C6, C8
- **FR28.** When the imported timeline named no predecessor and the export names some, one line says that the moments now name their predecessors
  - from C8, D110
- **FR29.** When a date or the set of plateaus has changed and the order would put a `valid-from` before an earlier one, the dated moments are written in date order among the places of dated moments, each moment but that of `baseline` names its predecessor, and one line says so if two imported moments change places. With no such change, the imported order is kept, sorted or not
  - from C8, D111
- **FR30.** The architecture of an added plateau takes what the import kept for the whole architecture (document values, order and grouping of members, names that named nothing, relationships kept by tags) from the nearest imported plateau under it, even if it removes the element that holds them: unchanged, it says the same as the plateau it overrides
  - from C8
- **FR31.** When the element that holds the moments is gone, the timeline is written from the plateaus and one line says that what the moments, the timeline and the whole documents said is gone, even in a timeline that kept nothing for its documents. A workspace imported from an architecture gets no line about moments
  - from C8
- **FR32.** In a workspace imported from a timeline, the moment of a plateau that was removed or given another id is not written, no `calm.moment.` tag of it appears in any document or is counted among the `tags`, one line names the moment by its `unique-id`, and a `current-moment` that named it is left out with a line
  - from C8, D113
- **FR33.** An imported architecture that gets its first plateau exports into the same folder as a timeline with one architecture for each plateau, and its lines name only what is lost or weakened
  - from C8
- **FR34.** The manual says what a changed imported timeline keeps and loses, with each new `warning:` line, and that an imported architecture with a host at the top needs that host put under an environment before its first plateau
  - from C8, D115

## Non-functional requirements

None is written.

## Checks

- **K46.** In a workspace imported from a timeline and exported, after a description is changed and a relationship added in `baseline`, does a new export into the same folder succeed, accepted by the official tool, with both changes in every architecture that inherits them and the rest, moments included, as before?
  - from C6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- **K47.** When the element that holds the moments is removed from an imported timeline that kept nothing for its whole documents, is the next export accepted, with a line saying that the values of the moments are gone, while an imported architecture with a plateau that loses the same element gets no line about moments?
  - from C8, FR31
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- **K48.** With a plateau `four` added over `three` in an imported timeline with no predecessor, does the export into the same folder give the three imported moments as they were, each but `baseline`'s with a predecessor, then `four`, accepted by the official tool, with only the predecessor line and the no-description lines for `four`?
  - from FR24, FR25, FR27, FR28
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheImportedMomentsWhenAPlateauIsAdded`
- **K49.** With an added plateau `one`, when the imported root moment has the `unique-id` `one`, is the timeline accepted, the root still `one` and the added moment under another `unique-id` that a line gives?
  - from FR26
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveTheAddedMomentAUniqueIdOfItsOwn`
- **K50.** When `three` is re-parented on `baseline`, does each moment but the root name its new predecessor, with the predecessor line if the import named none and without it if the import named them, the official tool accepting both?
  - from FR27, FR28
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameThePredecessorsOnceAPlateauIsReparented`
- **K51.** With moments dated 2026-01-01, 2026-06-01 and 2027-01-01 and no predecessor, after the third plateau is dated 2026-03-01, is the timeline in date order, with predecessors and a line on the order, accepted by the official tool, while an unchanged import of unsorted dates keeps its order with no line?
  - from FR29
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldPutTheDatedMomentsBackInDateOrder`
- **K52.** After the plateau of the `current-moment` is removed and its follower re-parented, is the export accepted, without that moment, its tag or `current-moment`, with the other moments as imported and a line for each of the two losses?
  - from FR24, FR32
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutTheMomentOfAPlateauThatIsGone`
- **K53.** For a plateau added over one whose document values differ from `baseline`'s, and that removes the element holding the moments, does its architecture keep the values, grouping and already dangling names of the plateau it overrides, with no line saying they are gone?
  - from FR30
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`
- **K54.** When an exported imported architecture gets a first plateau that removes its first node, does the export into the same folder give a timeline and two architectures, all accepted, the added one keeping the document values and the `composed-of` and `deployed-in` with their descriptions, with only the lines on plateau descriptions?
  - from FR30, FR33
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`
- **K55.** Does the manual say what a changed imported timeline keeps and loses, give each new `warning:` line as the program writes it, state the limit of a host at the top, and no longer say that an added plateau or a removed holder is silent?
  - from FR34
  - seen by a reading of src/doc/README.adoc: no test can judge what the prose of the manual says

## Left out

- **X8.** Carrying an edit of a node that moved or came back to its other elements in other plateaus
  - the model holds them as separate elements, and the export writes what the model holds
- **X9.** Removing from the export folder the files that a changed timeline no longer writes, such as `architecture.json` after the first plateau or the file of a removed plateau
  - the export deletes no file, and the run asks for no change of that

## Chosen, not confirmed

- **D110.** The line on predecessors is printed only when the imported timeline named none: where it named them, an added or re-parented plateau changes nothing that the architect did not change
  - from C8, N4
  - set aside: the line at every addition or re-parenting, also when no moment is written otherwise than before
- **D111.** A date edit alone that forces another order also names the predecessors: without them the order of the moments is the order of the timeline, which would then say another chain than the plateaus
  - from C6, C8, E23
  - set aside: reordering and naming no predecessor: the timeline would say a wrong chain
  - set aside: keeping the order: the official tool refuses it
- **D112.** Added moments follow the imported ones, in the order of `plateau list`, before the dates are put in order
  - from C6
  - set aside: placing each after the moment it follows: with predecessors the place says nothing
- **D113.** A removed plateau and one given another id are told alike, one line for the moment left out, since the export cannot tell them apart
  - from C8, N4
  - set aside: no line for a removed plateau: a rename would lose the values of its moment in silence
  - set aside: writing a moment that has no plateau
- **D114.** Of an imported moment and an added one with the same `unique-id`, the imported one keeps it and the other takes `-2`, as two things of one architecture do
  - from C8, E96
  - set aside: refusing to export
  - set aside: renaming the imported moment: rules and `current-moment` may name it
- **D115.** For a host at the top of an imported architecture, the import and the plateau rules stay as they are, and the manual tells what to do before the first plateau
  - from E97, N5
  - set aside: not making such a host a host at the import of an architecture: every such import would lose its hosting in the model, with or without plateaus
  - set aside: letting a layered workspace hold a `node` at the top: changes the plateau rules

## Facts

- **E90.** Adding a plateau to an imported timeline makes the export write the whole timeline from the plateaus alone. Tried with a timeline with no predecessor: every moment lost its imported `description` and `unique-id`, the first also its `adrs`, and the timeline its `current-moment` and `metadata`. The only lines were those on plateaus with no description
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/ws/.archicode.yaml expo…, repo:src/main/java/io/morin/archicode/export/CalmMoments.java “return plateaus.stream().allMatch(plateau -\> records.containsKey(plateau.id()));”, repo:src/doc/README.adoc “A plateau that you add, or whose id you change, has no moment: the timeline is then written from the plateaus alone too, without what the imported moments said, and no line names that either.”
- **E91.** An added plateau's architecture takes the whole-document values of `baseline`, not those of the plateau it overrides. Tried: `four` over `three`, whose architecture has `metadata.owner` `team/b` and no `adrs`, was written with `team/a` and the `adrs`
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “Optional.ofNullable(read.tags().get(CalmTags.MOMENT\_BASELINE)).ifPresent(documents::add);”
- **E92.** An imported architecture given its first plateau already exports into the same folder as a timeline and two architectures that keep the document values, and the official tool accepts the added one and the timeline. But when the added plateau removes the first node, its architecture loses `adrs` and `metadata`, and the export says they are gone although `baseline` still holds them
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/arch/.archicode.yaml ex…
- **E93.** In an imported timeline with no predecessor, a plateau re-dated before an earlier moment and re-parented on `baseline` is exported with no predecessor, so the new parent is not shown, and in an order that the official tool refuses
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/t/out…, repo:src/main/java/io/morin/archicode/export/CalmMoments.java “if (moment.has(PREDECESSOR) \&\& plateau.parent() != null) \{”
- **E94.** When a plateau of an imported timeline is given another id, the tag `calm.moment.<old id>` is written under `metadata.tags` in every architecture, with a line on `tags`, and the timeline is written from the plateaus alone. A removed plateau is the same case for the tag (read in the code, not run)
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/ws3/.archicode.yaml exp…, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “only(element.getTags(), tag -\> CalmTags.isReadOnElement(tag) \|\| kept.moments().contains(tag)),”
- **E95.** When the element that holds the records of the moments is gone, the export succeeds and loses every value of the moments, of the timeline and of the whole documents, with no line but those on plateaus with no description (tried by replacing its manifest with another element). The records are then gone, and `calm.imported` is left out when a timeline had nothing to note: such a workspace no longer says it came from a timeline, so FR31 may need the import to write something, in `importer/`, which the files of the run's line do not name
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/ws4/.archicode.yaml exp…, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “documentNames.addAll(texts(imported.path("document")));”, repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “imported.set("moments", ofMoments);”
- **E96.** The official tool refuses a `current-moment` that names no moment and two moments with one `unique-id`, and once one moment has a predecessor it wants one on every moment but one
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/t/rul…, command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/t/rul…, repo:node\_modules/@finos/calm-cli/dist/calm/release/1.4/meta/timeline.json “If one moment in a timeline has a predecessor, all moments except one root moment must have one, and the moments make a tree.”
- **E97.** An imported architecture with a host at the top stops loading once it has a plateau, so `export calm` fails. Putting the host under an environment written by hand makes it export again. This is the knowledge item `an-imported-calm-architecture-with-a-host-at-the-top-stops-l`, relied on and seen again
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/top/.archicode.yaml exp…
- **E98.** A description changed and a relationship added in `baseline` of an imported timeline already show in the next export into the same folder, in every architecture that inherits them. No test covers this for a timeline, so the timeline case of K46 passes on today's code
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/t/ws5/.archicode.yaml exp…

## Changed on purpose

- An imported timeline with an added, renamed or removed plateau is no longer written from the plateaus alone: the imported moments keep their values, and only added plateaus are told as having no description
- An imported timeline with no predecessor gets predecessors once a plateau is added or re-parented, or a date change forces another order
- After a date change, the dated moments of an imported timeline can change places
- The architecture of an added plateau takes the whole-document values of the plateau it overrides, not those of `baseline`
- The record of a removed or renamed plateau is no longer written under `metadata.tags`
- Losing the element that holds the moments is now told
