# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r04`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

`import calm` of a timeline with its architectures, named by relative paths or by URLs through `--url-to-local-file-mapping`, writes a plateau for each moment. `export calm` gives back a timeline and architectures that say the same thing, with the same URLs, accepted by the official tool; a second export succeeds and no imported file is written over. An unchanged import of a valid timeline exports with no `warning:`: today's warnings about plateaus with no description do not appear for imported plateaus. Of C8, only this unchanged case is asked here; edits are r06's. `baseline` is the moment with no predecessor, or the first of the array when none has one (D10's `first architecture` is that one too), and a test lists it second. With values to keep and no node in that architecture, an `error:` line says why, and the manual names the case. `diff` of a moment against one it stands on names as changed only what the two architectures change (C15 is read in this direction). Until r05, a timeline in which a node moves or comes back is one `error:` line.

- **C2.** After `import calm` of a timeline with its architectures, the workspace has a plateau for each moment, and the elements and links of each plateau are those of the architecture of that moment, without what only another moment has
  - from N1, E11, E12, D1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- **C4.** A timeline imported with its architectures and then exported gives a timeline and one architecture for each moment that the official tool accepts and that say the same thing as at the start: `unique-id`s, order of the moments, predecessors or their absence, current moment, decisions, dates, adrs, metadata and the content of each architecture
  - from N2, N3, E7, E11, E12, E20, E23, D2, D3
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- **C7.** `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name
  - from N4, N2, E6, E8, E9, E16, D14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **C8.** The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`
  - from N4, N3, E5, D6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- **C9.** A mistake of the author (a file that is no CALM architecture or timeline, a moment whose architecture is in no local file, an output folder that is not empty, a kept value broken by hand before an export) is `error:` lines with exit 1, no stack trace and nothing written, and no `unique-id` or file reference makes the import write outside its output folder
  - from N1, E10, E16, D1, D7
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- **C11.** `export calm -o` into the folder of the files that were imported refuses to write over them
  - from N1, E21
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- **C13.** ArchiCode has the same kinds of manifest and of element as at the start
  - from N5
  - seen by a command, `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json`
- **C15.** In an imported timeline, `diff` between two moments whose architectures say the same of the whole document names as changed no element and no link whose node or relationship is the same in both
  - from N1, E12, E29, D13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- **C18.** A timeline that names its architectures by URL is imported from local files through a mapping, and its export names each of them by the same URL
  - from N1, N2, N3, E31, D7, D15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`

## Functional requirements

- **FR10.** Each plateau overrides `baseline` or another plateau as its moment follows another: its predecessor, or, when no moment has one, the moment before it in the array. Its id, name and horizon are those of D62. A predecessor may be listed after the moment that names it.
  - from C2, D62
- **FR11.** A node that no architecture moves is one element with one reference through the plateaus. The order of the `nodes` and `relationships` lists, and the nodes added or removed beside it, do not change that reference. A changed `node-type`, from or to `actor` included, is a change of that element.
  - from C2, C15
- **FR12.** A timeline with a host that nothing holds is imported, every plateau of the workspace loads, and the export gives its `deployed-in` back.
  - from D63, C2, C4
- **FR13.** A timeline in which a node moves or comes back is one `error:` line that names the node, with exit 1 and nothing written. A node that two alternative futures add at the same place is neither.
  - from D64, C9
- **FR14.** Each of these is `error:` lines that name the file, moment or URL at fault, with exit 1 and nothing written: no moment; two moments with one `unique-id`; a predecessor that names no moment; a cycle; several moments without a predecessor while others have one; a moment with no `detailed-architecture`; an architecture that is not there or cannot be read as one; a URL with no mapping entry; a mapping that cannot be read as an object of texts; a `baseline` architecture with no node while there are values to keep.
  - from C9, D65
- **FR15.** The import of a timeline tells in `warning:` lines, with a count or a name, what the timeline and its moments hold that only tags keep, such as descriptions, `current-moment`, decisions, adrs and metadata.
  - from C7, D66
- **FR16.** The import of a timeline tells which architecture file names the export will not write again, and each plateau id that differs from the `unique-id` of its moment by more than the case of letters.
  - from C7, D3, D62
- **FR17.** When two architectures differ in their flows, controls, adrs or metadata, the import says that `diff` shows no change of these.
  - from C7, D10, D67
- **FR18.** The import opens no network connection. It reads a relative path from the folder of the timeline, and a URL from the file the mapping gives, a relative path in the mapping being read from the folder of the mapping file.
  - from C18, D7, D68
- **FR19.** The values of each moment, and those of each whole architecture, are exported even when the element whose tags keep them is not in that moment.
  - from C4, D10
- **FR20.** A timeline of one moment gives back a timeline of one moment, and a later moment with no node gives a plateau with no element and is exported with no node.
  - from C4, C2
- **FR21.** A second export of an unchanged imported timeline into the same folder succeeds, with no `warning:` line and the same bytes, whether the moments are named by paths or by URLs.
  - from C4, C18, D12

## Non-functional requirements

- **NFR1.** The manual and the help of `import calm` say how a timeline is imported, with the option, the new warning lines and the refusals, including a `baseline` architecture with no node and, for now, a node that moves or comes back. Nothing says any longer that a timeline is not imported.
  - from C7, C9, C18

## Checks

- **K26.** Take a timeline whose root moment is listed second, with two alternative futures, where later moments add and remove nodes and links, reorder the lists and change an `actor` into a `system`. Does `query graph --plateau` of each plateau give exactly the elements and links of its moment's architecture, a node having one reference everywhere? Is the root `baseline`, with the other plateaus overriding, named and dated as FR10 says? With no predecessor at all, do the plateaus form a chain in the order of the array?
  - from C2, FR10, FR11
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldMakeAPlateauOfEachMomentOfATimeline`
- **K27.** With the imported files deleted, does the export give a timeline and architectures equal to the start as D2 says, each accepted by the official tool? The start holds a fork listed out of id order, `current-moment`, decision status and reason, dates, adrs, metadata of the timeline and of moments, and a later moment without the first node of `baseline` but with flows. Do a timeline with no predecessor and one of one moment come back so, and a later moment with no node too? Does a second export into the same folder succeed with the same bytes?
  - from C4, FR19, FR20, FR21
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineThatSaysTheSame`
- **K28.** For a timeline naming one architecture by relative path and others by URLs, mapped by a file in another folder: does the export name each URL as at the start, write each architecture under its own name beside the timeline, name the written file for the relative one, pass the official tool with a mapping, and succeed a second time?
  - from C18, FR18, FR21
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackTheUrlsOfATimeline`
- **K29.** Take two moments where the second reorders its lists, changes every value of the moment and of the whole document, changes one node's description and adds one node with a link to it, and where a relationship that ArchiCode cannot hold is the same in both. Does `diff` of the second against the first name as new the added node and link, as changed only the described node and the source of the new link, and nothing else?
  - from C15, FR11
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- **K30.** For a timeline with every sort of kept value, a path the export will rename, a moment id that ArchiCode rewrites and whole-document values that differ: are the `warning:` lines exactly those of FR15, FR16, FR17 and the architecture lines, each thing counted once? With equal whole-document values, is the `diff` line absent?
  - from C7, FR15, FR16, FR17
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **K31.** Does the export of an unchanged import of a valid timeline with a fork, dated moments and metadata print no `warning:` line, none about plateaus with no description? This run adds only this case; the edited cases of a timeline are r06's.
  - from C8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- **K32.** Is each mistake of FR14, and a kept value of a later moment broken by hand before an export, `error:` lines with exit 1, no stack trace and nothing written? Does a moment `unique-id` or a file reference such as `../../x` make nothing be written outside the output folder?
  - from C9, FR14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- **K33.** Does `export calm -o` into the folder of an imported `timeline.json` and of its architectures, named as the export names its files, refuse and leave every file byte for byte?
  - from C11
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- **K34.** Is each of these one `error:` line naming the node, with nothing written: a node nested under another holder in a later moment, a node that becomes of the other layer, and a node removed then present again further down? Is a timeline whose two alternative futures add the same node at the same place imported?
  - from FR13, D64
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseATimelineWhereANodeMovesOrComesBack`
- **K35.** For a timeline with a `deployed-in` whose host nothing holds: does the import succeed with a warning for it, does each plateau load, and does the exported architecture of each moment hold that `deployed-in` again with no warning?
  - from FR12, D63
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldImportATimelineWhoseHostNothingHolds`
- **K36.** Does the section on `import calm` give the timeline command with the mapping option, its warning lines and its refusals, including the `baseline` architecture with no node and a node that moves or comes back, and no longer say that a timeline is not imported?
  - from NFR1
  - seen by a reading of src/doc/README.adoc: no test judges what the manual explains; the existing tests only find the command and its generated reference
- **K37.** Does ArchiCode still have the same kinds of manifest and of element as at the start?
  - from C13
  - seen by a command, `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json`

## Left out

- **X6.** Importing a timeline in which a node moves or comes back: refused by this run
  - r05 does it
- **X7.** What the export of an imported timeline gives after the architect edits it, such as an added or re-parented plateau
  - r06 does it
- **X8.** The round trip of the official examples of CALM
  - not in the line of this run

## Chosen, not confirmed

- **D62.** The moment with no predecessor, or the first of the array when none has one, is the plateau `baseline`. Every other plateau takes its id from the moment's `unique-id` by the id rule of the imported nodes, with a suffix when the id is taken, `baseline` included. The moment's `name` is the plateau's name, its `valid-from` is the plateau's horizon, and the rest of the moment is kept in tags.
  - from C2, D10, D11, E11
  - set aside: numbered plateau ids
  - set aside: plateaus with no name and no horizon, everything of a moment being in tags: `plateau list` would not say which moment is which
- **D63.** In a timeline, a host that nothing holds is not made a host: it hosts nothing in ArchiCode, its `deployed-in` is kept in tags, and the import says so. The import of an architecture alone stays as it is.
  - from E53, C2, C4, N3, D10, D14
  - set aside: refusing such a timeline: goes against N3
  - set aside: making up an environment above the host: D10 makes up no element
  - set aside: letting a plateau hold a `node` at the top: changes the plateau rules of ArchiCode
- **D64.** Until r05, a node moves when two moments give one `unique-id` another layer or another holder, whether or not one stands on the other. It comes back when a moment removes it and a moment standing on that one has it again.
  - from E26, D14
  - set aside: importing a node that two alternative futures place differently: it needs what r05 does for a move
- **D65.** The import refuses a timeline only when it cannot read it as a tree of moments, each with an architecture. Any other odd or missing value of a moment or of the timeline is kept in tags, as for a node.
  - from C9, C4
  - set aside: validating the timeline against the CALM schema before importing it
- **D66.** The warnings of a timeline count each node and relationship once by `unique-id` over all moments, and count the timeline and its moments among the holders of a key.
  - from C7, D10
  - set aside: counting a thing once for each moment that holds it
- **D67.** The line on what `diff` does not show is printed only when two architectures of the timeline differ in what they hold for the whole document.
  - from D10, C7
  - set aside: printing it whenever an architecture holds a flow, a control or an adr
- **D68.** A `detailed-architecture` that holds `://` is a URL and is looked up in the mapping. Any other is a file path, read from the folder of the timeline when relative, and the export names the file it writes in its place.
  - from D7, D3, D15
  - set aside: looking every name up in the mapping first
- **D69.** With an architecture alone, `--url-to-local-file-mapping` is accepted and not read.
  - from D1
  - set aside: refusing the option for an architecture
- **D70.** The line `imported <n> elements and <m> relationships` of a timeline counts each element and each relationship once over all plateaus.
  - from C2
  - set aside: adding up the counts of the plateaus

## Facts

- **E53.** With plateaus, a workspace does not load when an element with no `header.parent` is of a kind its layer does not hold at the top (only `environment` in the technology layer), and `import calm` writes a host that nothing nests as a `node` at the top. Seen in this step: a one-host architecture was imported, one plateau manifest added, and `query graph --plateau baseline` exited 1 with "unknown kind `node` with no `header.parent` (known: environment)".
  - repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java “In a layered workspace a layer holds only the kinds its model class holds at its top”, repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “return draft.holder == null \&\& !draft.host ? "environment" : "node";”
- **E54.** Today `import calm` of a timeline is one `error:` line with exit 1 (seen in this step with the built jar), no longer the usage error that C2, C9 and C18 describe, and the command has no `--url-to-local-file-mapping`. The existing tests of C7, C8, C9 and C11 hold no imported timeline; they were not run again in this step.
  - repo:src/main/java/io/morin/archicode/importer/CalmReader.java “throw new ArchiCodeException("%s is a CALM timeline: timelines are not imported yet", file);”, repo:src/main/java/io/morin/archicode/cli/ImportCalmCommand.java “A timeline is not imported yet.”

## Changed on purpose

- `import calm` of a CALM timeline writes a workspace, where it was the error `is a CALM timeline: timelines are not imported yet`; the help, the guide and the manual no longer say that a timeline is not imported
- The case `{"moments": []}` of `CalmImportTest › shouldRefuseWhatItCannotReadAsAnArchitecture` is still refused, with another sentence
- `import calm` takes the new option `--url-to-local-file-mapping`
- `export calm` of a workspace imported from a timeline prints no warning about its imported plateaus having no description, gives each moment its own values, names architectures by the URLs of the start, and keeps the imported order of the moments
- In such a workspace, the `calm.moment.<plateau>` tags of its plateaus are read by the export, where any but `calm.moment.baseline` stayed a tag under `metadata.tags`
