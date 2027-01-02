# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r03`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

After the architect changes a workspace imported from an architecture (a description, a new relationship, a removed element or relationship) and exports again into the same folder, the export succeeds, shows the changes with the rest as before, and stays accepted by the official tool. A `warning:` names each thing it cannot put back, such as a flow that names a removed relationship or values gone with the element that held them, and nothing that it did put back (D6, D10). Imported timelines, and a first plateau added to an imported architecture, are r06's.

- **C6.** After the architect changes a description and adds a relationship in a workspace imported from an architecture or a timeline and already exported, a new `export calm` into the same folder succeeds and shows both changes, with the rest as before
  - from N1, N2, E4, E21, E30
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- **C8.** The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`
  - from N4, N3, E5, D6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`

## Functional requirements

- **FR10.** After the architect changes a description, adds a relationship, or removes an element or a relationship in an imported architecture already exported, `export calm` into the same folder succeeds, shows the change, and says the same as before about everything the change does not touch
  - from C6
- **FR11.** When a change takes away what a kept value names (a relationship named by a flow transition or a decision, a node named by a relationship or a list of members, an interface named at the end of a link), the export writes the document without that name, and without anything CALM then refuses: a flow with no transition, a relationship with no member, no end or no container
  - from C8, D46, E52, E53
- **FR12.** Each thing left out in this way gets a `warning:` line with its CALM identifier (for a name taken out of a flow or a relationship: that one's identifier and the name), and no warning names something that the document does hold
  - from C8, D44
- **FR13.** A name that already named nothing in the imported document is written as it was, with no warning
  - from C8, E55
- **FR14.** When the architect removes the first node of the imported document, which keeps the values of the whole document, and other imported elements remain, the export into the same folder still succeeds
  - from C6, E54
- **FR15.** When the values of the whole document are gone with the element that held them, a `warning:` says that they are gone
  - from C8, E54
- **FR16.** When the architect removes an element, a `warning:` names, by its CALM identifier, each relationship that only the tags of that element held, whole or for some of its members
  - from C8, D45
- **FR17.** The links of one `interacts` are written as one relationship only while they have the same label and no tag with two values. Otherwise every label and value is written, in as many relationships as needed, each with the kept values of the `interacts`, and a `warning:` names the `interacts`
  - from C6, C8, D43, E51
- **FR18.** No two nodes and no two relationships of the exported document have the same `unique-id`: when the tags of two things give the same one, as after a copy, only one keeps it, and a `warning:` names it
  - from C8, D48, E53

## Non-functional requirements

- **NFR1.** The section of the manual on `export calm` gives each new warning line, and says what a new export of a changed imported workspace leaves out
  - from N4

## Checks

- **K18.** In an imported architecture already exported, the architect changes the description of a node and adds a relationship between two elements. Does a new export into the same folder succeed, differ from the earlier document only by that description and one more `connects`, and get accepted by the official tool?
  - from C6, FR10
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldShowAnEditOfTheWorkspaceInTheNextExport`
- **K19.** A valid document has a flow with two transitions, and its unchanged import exports with no `warning:`. After the architect removes the relationship of one transition, is the flow written with the other one only, the removal of the transition told with the identifiers of the flow and the relationship and nothing else told, and the document accepted? After the second relationship goes too, is the flow left out and named?
  - from C8, FR11, FR12, D46
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- **K20.** The architect removes every nested member of a `composed-of`, the only application of a `deployed-in` and the destination of a link between the two layers, and points a link that names an interface to a node without it. Does the export write no empty list of members, no name of a removed node and no such interface, name each one left out, keep a name `nobody` of the start with no warning, and get no error from the official tool that the start did not get?
  - from FR10, FR11, FR12, FR13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldLeaveOutWhatNamesARemovedThingAndNothingElse`
- **K21.** The architect removes the first node of an imported document that has `flows`, `adrs` and other nodes. Does a new export into the same folder succeed without that node, say in a `warning:` that the values of the whole document are gone, and get accepted by the official tool?
  - from FR14, FR15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainAfterTheFirstNodeIsRemoved`
- **K22.** The architect removes an element, not the first node, whose tags alone held a relationship that also names an element that stays. Does the export succeed and name that relationship's `unique-id` in a `warning:`?
  - from FR16
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNameTheRelationshipThatOnlyARemovedElementKept`
- **K23.** `customer-uses` links a customer to `shop` and `bank` with `uses`. After the link to `bank` is relabelled `pays`, does the export write `uses` for `shop` and `pays` for `bank`, name `customer-uses` in a `warning:` and get accepted? With equal labels and one tag with two values, are both values written?
  - from FR17, D43
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWriteEveryLabelOfAnInteractsWhoseLinksDiffer`
- **K24.** The architect copies the link `web-to-api`, tags included, to another destination, and copies a manifest under a new element id. Does the export write each `unique-id` once, name the two shared ones in `warning:` lines, and get accepted by the official tool?
  - from FR18
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveEachThingItsOwnIdentifier`
- **K25.** Does the manual's section on `export calm` give every new warning line and say what a new export of a changed imported workspace leaves out?
  - from NFR1
  - seen by a reading of src/doc/README.adoc: no test compares the warning lines of the manual with those of the program

## Left out

- **X6.** Exporting a workspace in which a link of the model still points at a removed element
  - it is refused with today's `error:`, as for any workspace
- **X7.** A new export of an imported timeline, or of an imported architecture given its first plateau
  - it is the run r06's

## Chosen, not confirmed

- **D43.** When the links of one `interacts` differ, they are written as one relationship for each set of links that agree: the set with the first member keeps the `unique-id`, and the others get the identifier the export gives a link with no kept one. This narrows D8, which groups them back into one
  - from C6, E51
  - set aside: one relationship with the first label and a warning for the others: an edit would not show
  - set aside: refusing to export
- **D44.** What is left out is told one line for each thing, with its CALM identifier, not as a count
  - from C8
  - set aside: one line for each sort with a count, which does not name what is lost
- **D45.** What belongs to a removed element or relationship itself (its interfaces, controls, protocol, metadata, and its links and nestings that the model shows) is the change the architect made, and gets no line. Told are the names dropped elsewhere, and what only its tags held: relationships not in the model and the values of the whole document
  - from C8, D10
  - set aside: a line for every value of every removed thing
- **D46.** A flow or a relationship loses only the transitions, members or names whose target is gone, and is left out whole only when CALM would refuse what remains
  - from C8, D6
  - set aside: leaving out the whole flow or relationship at the first missing name
- **D47.** When no element of the import is left, the workspace is no longer an imported one: today's rule applies, the export into the earlier folder is refused, and nothing is lost
  - from C6, D12
  - set aside: a new key in the settings that marks the workspace as imported
- **D48.** Of two things whose tags give one `unique-id`, the same one keeps it on every run, and the other is written with the identifier the export gives a thing with no kept one
  - from C8, D6
  - set aside: refusing to export
  - set aside: writing both, which the official tool refuses

## Facts

- **E51.** Today, when the architect relabels one of the two links of an imported `interacts`, the export writes one relationship with one label for both nodes and prints no warning. Tried on the project's sample: `uses` to `bank` changed to `pays` gave `customer-uses` with `pays` for `shop` and `bank`, and the `uses` of `shop` was gone
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/shop/.archicode.yaml expo…, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “val interaction = interactions.computeIfAbsent(List.of(uniqueId, source), absent -\> \{”
- **E52.** Today a changed description and an added relationship already reach the next export into the same folder, so K18 is expected to pass before the work. A removed relationship that a flow names does not: the flow is written as it was, no warning is printed, and the official tool refuses the document
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/flow/.archicode.yaml expo…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/flow/out/arch…, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “.forEach(key -\> architecture.set(key.getKey(), key.getValue()));”
- **E53.** The official tool also refuses an empty list of members, an interface that the node of a link's end does not have, and a `unique-id` used twice
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/empty.archite…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/iface.archite…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/twice.archite…
- **E54.** The workspace id and the values of the whole document are only on the first node, and without the id the export refuses to write over its earlier files. So removing that element should get the next export refused. This was read, not run: removing a manifest in a trial workspace was refused to the author. Keeping the export possible, and telling what a removed element held (FR14, FR16), probably needs the import to write more, in files that the line of this run does not list (`importer/CalmImportMapper`, the expected workspace of the tests, and `shouldRefuseToExportAgainWithoutOneWorkspaceId`, which takes the id from one element only)
  - repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “first.tags.put(CalmTags.WORKSPACE, CalmTags.value(TextNode.valueOf(workspaceId)));”, repo:src/main/java/io/morin/archicode/export/CalmExportRecord.java “workspace != null \&\&”, repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “// the tag is lost: a file that is gone is written again, and the record no longer claims it”
- **E55.** An import keeps names that name nothing, and the export gives them back: the export cannot simply drop every name that has no target
  - repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “"relationship-type": \{ "connects": \{ "source": \{ "node": "nobody" \}, "destination": \{ "node": "vm" \} \} \}”

## Changed on purpose

- A kept name of something the architect removed (in a flow, a decision, a relationship, a list of members, an interface at the end of a link) is no longer written as it was: it is left out and told
- A `composed-of` or `deployed-in` with no member left is no longer written with an empty list
- The links of one `interacts` that differ are no longer written as one relationship with the first label
- Two things whose tags give one `unique-id` are no longer both written with it
- Removing the first node of an imported document no longer gets the next export into the same folder refused
- The export of a changed imported workspace prints new `warning:` lines
