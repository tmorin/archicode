# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r01`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

`archicode import calm <architecture> --output <folder>` writes a workspace from which `export calm` alone gives back an architecture that says the same thing (D2), accepted by the official tool, with no `warning:` on an unchanged import of a valid document. A second export into the same folder succeeds and the imported file is never written over. The import tells what it keeps only in tags, writes another way or drops. A mistake, a kept value broken by hand included, is `error:` lines with nothing written. A tag added in the editor to an imported relationship keeps every kept value. The packaged application imports and exports, a workspace that no import wrote exports as today, and the manual and the guide name the command. A document with values of the whole architecture to keep and no node (D10) gets an `error:` line that says why, and the manual names this case. Not in this run: timelines (one `error:` line until r04), edits of the imported model (r03) and the official examples (r02, r07).

- **C1.** After `import calm` of an architecture, the new workspace loads with the command line and holds each CALM node as an element with its name, its description and its `node-type` as its kind or `type`, each `composed-of`, `deployed-in` and `connects` that the model of ArchiCode can hold as a nesting, a hosted application or a relationship, each `interacts` that it can hold as a relationship from the element of the actor to each node named, and what ArchiCode has no place for in tags of its manifests
  - from N1, N2, E6, E7, E8, E9, E27, E28, D1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- **C3.** An architecture imported and then exported by `export calm`, from the workspace alone, is accepted by the official tool and says the same thing as at the start, when it holds interfaces, controls, flows, adrs, details, protocols and metadata, `interacts` and `options` relationships, a node both `composed-of` one node and `deployed-in` another, and `unique-id`s with dots or slashes
  - from N2, N3, E2, E3, E4, E9, E10, E14, E18, D2
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- **C7.** `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name
  - from N4, N2, E6, E8, E9, E16, D14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **C9.** A mistake of the author (a file that is no CALM architecture or timeline, a moment whose architecture is in no local file, an output folder that is not empty, a kept value broken by hand before an export) is `error:` lines with exit 1, no stack trace and nothing written, and no `unique-id` or file reference makes the import write outside its output folder
  - from N1, E10, E16, D1, D7
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- **C10.** A workspace that no import wrote exports as it does today, also when its tags are named like fields of CALM (`interfaces`, `controls`, `flows`, `adrs`, `protocol`, `metadata`): they stay under `metadata.tags`
  - from N2, E3, E4
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- **C11.** `export calm -o` into the folder of the files that were imported refuses to write over them
  - from N1, E21
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- **C12.** A tag added in the editor to an imported relationship is saved with every kept value unchanged
  - from N1, N2, N4, E15
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- **C13.** ArchiCode has the same kinds of manifest and of element as at the start
  - from N5
  - seen by a command, `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json`
- **C14.** The packaged application, as users get it, imports a CALM architecture and exports the workspace it wrote
  - from N1, N3, D1
  - seen by a test, `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`

## Functional requirements

- **FR1.** What the model cannot hold as a nesting, a hosted application or a relationship (a second holder, a cycle of `composed-of`, a `connects` between the two layers, a `deployed-in` whose container can host nothing, a relationship naming a `unique-id` that no node has) is kept in tags: the import succeeds, the workspace loads and the export gives it back
  - from C1, C3, D10
- **FR2.** A key or value comes back as it was, in its place, when the model alone would not give it back: a key CALM does not name, at any depth; an empty text, null, empty list or empty object; `metadata` written as a list; a text holding `%`, `%2C`, `,` or `=`; an integer beyond 2^53
  - from C3, D2, D8, D9
- **FR3.** Lists keep their order and grouping: one `composed-of` with several nodes comes back as one, two of the same container as two, an `interacts` as one relationship with its nodes in order, and two `connects` with the same ends and description stay two
  - from C3, D2, D8
- **FR4.** A document that `export calm` wrote from a hand-written workspace (identifiers `application:...`, `metadata.tags`, `metadata.kind`) is imported and exported equal
  - from C3, D2
- **FR5.** For a document that the official tool refuses as it stands, the tool reports on the export no error that it does not report on the start
  - from C3, N3, D5
- **FR6.** The export of an unchanged import of a valid document prints no `warning:` line
  - from C3, N4, D2
- **FR7.** A second export of an imported workspace into the folder of the first succeeds, the default folder included
  - from C11, D12
- **FR8.** The export of an imported workspace writes over a file only when its bytes are those that an export of this same workspace last wrote there. An imported file, even with `application:` identifiers or written there by the export of another workspace, an exported file edited by hand, or any file once the record is lost, is refused with today's `error:` line and nothing is written
  - from C11, D12, D30, E36
- **FR9.** The import prints a `warning:` line with a count for each of these that the document holds: interfaces, controls, flows, adrs, details, protocols, metadata, keys CALM does not name, relationships written only in tags, members written only in tags of a `composed-of` whose other members are nested, members written only in tags of a `deployed-in` whose other members are hosted, `interacts` written as one relationship for each node, and a `$schema` that the export will replace by the 1.4 one; and it names each rewritten id with its `unique-id`
  - from C7, N4, D16, D17
- **FR10.** A sort of thing that the document does not hold gets no `warning:` line
  - from C7, N4
- **FR11.** A timeline given to `import calm` is one `error:` line that says timelines are not imported yet, and nothing is written
  - from C9, N1
- **FR12.** A JSON file with neither a `nodes` list nor `moments`, a node or relationship with no text `unique-id`, two nodes or two relationships with one `unique-id`, or a part of a shape the import cannot read is `error:` lines with exit 1, no stack trace and nothing written
  - from C9, D19, E34
- **FR13.** A document with no node is an `error:` line that says why, with nothing written, whether or not it holds values of the whole architecture
  - from C9, D10, D18
- **FR14.** When a `calm.` tag was changed by hand so that its value can no longer be read back, `export calm` prints an `error:` line that names the element and the tag, and writes no file
  - from C9, D9
- **FR15.** The guide, still within its budget, and the manual name `import calm`, and the manual says that a document with no node is refused
  - from N1, E25, D18, D20

## Non-functional requirements

None is written.

## Checks

- **K1.** Actor `customer` `interacts` with `shop` and `bank`; `shop` is `composed-of` `web` and `api`; `web` `connects` `api`, which has an interface; `prod` is `composed-of` `host`; `api` is `deployed-in` `host`. After import, does the workspace load with each node's name, description and `node-type` (kind or `type`), `web` and `api` nested in `shop`, `api` hosted by `host`, one relationship from `customer` to each of `shop` and `bank`, one from `web` to `api`, and the interface in a tag of `api`?
  - from C1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldAnArchitectureAsElementsLinksAndTags`
- **K2.** For a valid document with interfaces, controls, flows, adrs, details, protocol, metadata, `interacts`, `options`, a node both `composed-of` one node and `deployed-in` another, and the ids `api.v1` and `team/db`: with the input file deleted, is the export equal to it in the sense of D2, and accepted by the official tool?
  - from C3
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackAnArchitectureThatSaysTheSame`
- **K3.** For a document with each case of FR1, does the import succeed, the workspace load and the export give every node and relationship back as it was?
  - from FR1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackWhatTheModelCannotHold`
- **K4.** Are the values of FR2, the lists and groups of FR3 (members out of alphabetical order) and a document that an export wrote (FR4) exported equal to what was imported?
  - from FR2, FR3, FR4
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackEveryValueAsItWasWritten`
- **K5.** For a document with no `$schema`, an empty description and a control whose `requirement-url` is on `example.com`, is it imported, and does the official tool report on the export no error that it did not report on the start?
  - from FR5
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldAddNoErrorToADocumentTheOfficialToolRefuses`
- **K6.** Does the export of the unchanged import of the document of K2 print no `warning:` line?
  - from FR6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAnUnchangedImportWithNoWarning`
- **K7.** With `-o` on the folder of the imported files, is each of these refused with an `error:` line and left byte for byte: an imported `architecture.json`, one with `application:` identifiers, and one that the export of a first imported workspace wrote there, with its record, before it was imported into a second workspace that now exports? (Architectures only; timelines come with r04.)
  - from C11, FR8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldNeverWriteOverTheDocumentsThatWereImported`
- **K8.** Does a second export succeed, into the default folder and into a `-o` folder, and is a third refused, with nothing written, after the exported file is edited by hand or the record is removed?
  - from FR7, FR8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldExportAgainIntoTheSameFolder`
- **K9.** For an architecture with each sort of FR9, does the import print a line for each with its count, and `api.v1` with the id written for it? It holds `shop` `composed-of` \[`web`\] then `platform` `composed-of` \[`web`, `db`\], and `host` `deployed-in` \[`api`, `cluster`\] where `cluster` itself hosts `job`: one member of a `composed-of` and one of a `deployed-in` are counted as kept only in tags. And for an architecture with none of these sorts but `interfaces`, is there only the line about interfaces? (The sorts of a timeline come with r04.)
  - from C7, FR9, FR10
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **K10.** Are a missing file, a folder, a non-JSON file, an output that is a file or a non-empty folder, and a `calm.` tag cut short before an export each `error:` lines with exit 1, no stack trace and nothing written, the last naming element and tag; and do the `unique-id`s `../../x`, `/etc/x` and `..` leave everything outside the output folder untouched? (Moments' files come with r04.)
  - from C9, FR14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseAMistakeAndWriteNothingOutsideTheOutputFolder`
- **K11.** Are a timeline, a CALM pattern, a duplicate `unique-id` of a node and of a relationship, a missing one, a `nodes` that is no list, an empty architecture and one with flows but no node each refused with an `error:` line that says why, with nothing written?
  - from FR11, FR12, FR13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldRefuseWhatItCannotReadAsAnArchitecture`
- **K12.** Does a hand-written workspace with the tags `interfaces`, `controls`, `flows`, `adrs`, `protocol` and `metadata` export them under `metadata.tags`, with today's identifiers and warnings, and no record file in the folder?
  - from C10, D12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepTagsNamedLikeCalmFieldsAsTagsWithoutAnImport`
- **K13.** In a workspace that the import wrote (the very files, held to the command's output by a test), when a tag is added in the editor to a relationship whose kept values hold `,`, `%` and `=`, is the file saved with the new tag and every `calm.` value unchanged?
  - from C12
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-import-workspace.test.js › a tag added to an imported relationship keeps every kept value`
- **K14.** Are the kinds of manifest and of element those of the start commit?
  - from C13
  - seen by a command, `git diff --exit-code 05e93ddea7742da5cc3de688b9e2e6bcc6ba60c1 -- src/main/java/io/morin/archicode/manifest/ManifestKind.java src/main/resources/io/morin/archicode/resource/element/node-kinds.json`
- **K15.** Does the packaged application import an architecture and then export the workspace it wrote, both with exit 0, giving one that says the same?
  - from C14
  - seen by a test, `src/test/java/io/morin/archicode/it/CalmImportIT.java › shouldImportAndExportWithThePackagedApplication`
- **K16.** Do the guide, within its budget, and the command reference of the manual name `archicode import calm`?
  - from FR15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldListImportCalmInTheGuideAndTheManual`
- **K17.** Does the manual say what `import calm` reads and refuses, a document with no node included, and is what it says about the files an export writes over still true for an imported workspace, a folder that another workspace exported included?
  - from FR15, FR8
  - seen by a reading of src/doc/README.adoc: whether prose says this, and stays true, is not something a test can judge

## Chosen, not confirmed

- **D16.** The id of an imported element is its `unique-id` rewritten by the id rule the importers share, with a suffix when two siblings collide; each id that differs from its `unique-id` by more than letter case is told
  - from C1, C7, E10
  - set aside: an id made from the name of the node
- **D17.** A `unique-id` kept in a tag only so that the export gives it back gets no `warning:` line of its own
  - from C7, N4
  - set aside: a line for every identifier kept in a tag, which every import would print
- **D18.** An architecture with no node is refused, even with nothing else to keep and although the official tool accepts it: no element could say it was imported, and today's rule would let an export write over it. This widens D10
  - from C9, C11, D10, E35, E36
  - set aside: importing it into an empty workspace
- **D19.** A JSON object with a `nodes` list is read as an architecture whatever its `$schema` says or lacks, and one with `moments` as a timeline. The import refuses only what it cannot read or tell apart, not everything the official tool refuses
  - from N1, N5, C9, D4, D5
  - set aside: validating against the schemas of CALM before importing
  - set aside: requiring the CALM 1.4 `$schema`
- **D20.** The guide names the new command within its present budget: other words of it are shortened
  - from E37
  - set aside: raising the budget of the guide
  - set aside: leaving the command out of the guide
- **D30.** The record of D12 lets an export write over a file only when an export of the same workspace wrote it. An export folder that is imported into another workspace is then protected like any imported file, as C11 says without exception. Cost: a workspace that can no longer be told to be the one that wrote the files is refused, and nothing is lost
  - from C11, D12
  - set aside: letting any workspace write over a recorded file and only saying so in the manual: the imported file would be lost

## Facts

- **E34.** The official tool refuses an architecture in which two nodes have the same `unique-id`
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/dup.architect…
- **E35.** The official tool accepts an architecture with an empty `nodes` list and an empty `relationships` list
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/empty.archite…
- **E36.** Today's rule lets an export write over an architecture whose `nodes` are empty or all have identifiers beginning with `application:` or `technology:`, so it would not protect an imported file of that sort
  - repo:src/doc/README.adoc “A CALM document written by hand is refused as well, unless it cannot be told from an export and is written over: an architecture whose `nodes` are empty or all have a `unique-id` that starts with `application:` or `technology:`”
- **E37.** The guide has a tested budget of 30 KB and its golden file is already 30683 bytes (about 30 left once the version is filled in), so the lines of a new command do not fit without shortening something
  - command:wc -c src/test/resources/guide/golden.md, repo:src/test/java/io/morin/archicode/cli/GuideTest.java “static final int BUDGET = 30 \* 1024;”

## Changed on purpose

- `export calm` of a workspace with `calm.` tags puts the kept values back in their places in CALM instead of under `metadata.tags`, keeps the imported identifiers and adds no `metadata.kind` to an imported node; a tag written by hand whose key begins with `calm.` is read the same way
- For such a workspace, `export calm` and the editor's Export as CALM write a hidden record in the export folder and write over a file only when it is as an export of the same workspace recorded it, no longer because its identifiers look like their own
- `import --help`, the guide and the command reference of the manual list one more command, and other words of the guide get shorter to stay within 30 KB
