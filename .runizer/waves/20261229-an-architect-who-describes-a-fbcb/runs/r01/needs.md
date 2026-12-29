# An architect who describes a system in ArchiCode must be able to have it…: needs

Run `20261229-an-architect-who-describes-a-fbcb-r01`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice. ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them. The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included. What is weakened or lost on the way is always said, never passed over in silence. When a description is missing, the name is used and the user is told: nothing is invented. The identifier of a link is always made in the same way. One version of CALM is aimed at, 1.4, and it is shown. All this is tested at each change of ArchiCode. We do not want to read CALM back into ArchiCode, nor a shared catalogue, an engine of rules or a site of documentation. Points of access and links to decisions and rules come later, if this is really used.

## What this run does of it

A new command of the command line, in Java (such as `archicode export calm`), writes CALM 1.4 architectures from a workspace: one when it has no plateau, otherwise one for every plateau, forks included, with no plateau named (the timeline that links them is r02's). Each holds every element of both layers and every link. Identifiers are made only of what the thing is. A missing description takes the name, else the identifier, and a warning names the element. A link towards nothing is the one `error:` line and nothing is written. The default folder is not read as manifests. The official tool (`@finos/calm-cli` at one pinned version; 1.78.1 was tried) finds no error in what is written for every shipped workspace file that loads, whatever its name, and for each hard case of C2; CI runs it and fails if it is missing. The guide, its golden file, the command reference of the manual and the native reflection list follow the new command. To try first, since neither was tried: how the tool takes containment and deployment, and whether it validates with no network. Saying what else is weakened or left out is r03's.

- **C1.** With nothing written for CALM beside the workspace, ArchiCode gives CALM documents in which every element of both layers is a node with its reference, name, description and kind or declared type, and every nesting, relationship, `uses` and hosted application is a CALM relationship between the same two elements
  - from N1, N2, E1, E2, D1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
- **C2.** The official CALM tool reports no error on any document ArchiCode writes, from each workspace file the repository ships that loads, whatever its name (`.archicode.yaml`, a `*.archicode.yaml` such as those that declare node types, or a file the manual includes under another name), and from workspaces that hold each hard case: no name, no description, an empty text, one reference in both layers, two links between the same ends that differ only by qualifiers or tags, an element that no link touches, plateaus that fork with a free horizon, and a `uses` towards nothing
  - from N3, E4, E5, E6, E8, E9, E10, E13, E14, E15, E22, E23, E32, D2, D8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- **C5.** An element or a plateau with no description gets its name there, or its identifier when it has no name either, a warning names it, and the documents hold no other text or date that the author did not write, apart from identifiers and the fixed words of CALM
  - from N5, E4, E6, E7, E13, D5, D6, D9
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- **C6.** No identifier is used twice in a document, and an element or a link keeps its identifier from one run to the next and from one plateau to another where it is unchanged, whatever the order of the files and declarations and whatever other elements or links are added
  - from N6, E8, E9, E10, D7
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldMakeTheSameIdentifiersWhateverElseIsThere`
- **C7.** Every document ArchiCode writes names CALM 1.4 as its schema, and the help of what writes it says that 1.4 is the version aimed at
  - from N7, E3, E16
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- **C8.** CI runs the official tool, at one pinned version, on what ArchiCode writes for every pull request that can alter it and for every push to main, and a missing tool fails the run there instead of skipping the check
  - from N8, E16, E27, E28, D10
  - seen by a test, `src/test/javascript/ci-workflow.test.js › the official CALM tool checks every change that can alter what ArchiCode writes`
- **C10.** After the documents are written twice at their default place, in a workspace whose manifests are read recursively from its own folder, the workspace loads and answers as before and no file of the author has changed
  - from N2, E24, D11
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldLeaveTheWorkspaceAsItWas`

## Functional requirements

- **FR1.** A workspace with plateaus gives one architecture for every plateau, forks included, holding the elements and links ArchiCode reads for that plateau; neither `settings.current` nor a facet of the settings removes a plateau, an element or a link
  - from C1, D9, D13
- **FR2.** With no option, the files are in the folder and have the names of D14, a second run replaces them, and a run that only warns exits 0
  - from C10, D14, D1
- **FR3.** Each link has the CALM sort and the direction of D16, and the documents hold no node and no relationship that the workspace does not have
  - from C1, D16
- **FR4.** A node has the identifier of D17 and the node type of D18
  - from C1, D17, D18
- **FR5.** An element of type `actor` that holds or hosts something in a plateau has its kind as node type there, and a warning gives its layer and reference; one that holds nothing stays `actor`
  - from C2, D19
- **FR6.** A node's name is the element's name, else its id (the last part of the reference); its description is the element's description, else that same name. An empty text counts as missing. One `warning:` line gives the number of elements that lack a description, then one line each gives layer and reference, each element once whatever the number of plateaus. A missing name alone gives no warning, and a link with no label gets no text (not the default synthetic label)
  - from C5, D5, D6
- **FR7.** Every document has a `nodes` and a `relationships` list, even empty, and holds no empty string, wherever the workspace writes an empty text (name, description, type, label, qualifier, tag key or value)
  - from C2, E5, E36
- **FR8.** An element with an empty id gives one `error:` line, exit 1, and no file
  - from C2, D20
- **FR9.** A relationship destination, a `uses` or a hosted application towards nothing gives the `error:` sentence of the other outputs, exit 1 and no stack trace, with or without plateaus; when only one plateau has it, no architecture of any plateau is written
  - from C2, D8, E39
- **FR10.** No identifier is used twice among nodes and relationships, even when ids, labels, qualifiers or tags hold the characters identifiers are built with. The identifier of a link changes only with its ends, sort, label, qualifiers or tags, not with their order; two entries that differ only by an empty label against none are one link, written once
  - from C6, D7, E35
- **FR11.** With `-o`, the files go to the folder it names, and the help of the option says that a folder below a `/**` manifests path that is not one of the views folders is read as manifests
  - from D15, C10, E24
- **FR12.** The official tool is pinned at one exact version, and the test that runs it judges each document without `--strict`, on every plateau of every shipped workspace file that loads (those of E32 and E38 included); where `GITHUB_ACTIONS` is set and the tool is missing, that test fails and is not skipped
  - from C2, C8, D2, D10, E28, E38
- **FR13.** The guide and the command reference of the manual list `archicode export calm`, and the guide stays within 30720 bytes
  - from C7, D21, E18

## Non-functional requirements

None is written.

## Checks

- **K1.** For a workspace with the seven kinds, a declared type, nestings in both layers, a relationship in each layer, a `uses` and a hosted application, are the nodes exactly the elements (identifier, name, description, node type) and the relationships exactly the links, each with its CALM sort and its two ends the right way round?
  - from C1, FR3, FR4, FR10
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
- **K2.** For the layered Brightcart, with a `settings.current` and a facet that removes elements added, are `baseline`, `inhouse`, `marketplace` and `saas` each written to their own file in `views-calm`, with all the elements and links of that plateau and no other file?
  - from FR1, FR2
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOneArchitectureForEveryPlateau`
- **K3.** Does the official tool report no error on every architecture written for each shipped workspace file that loads, whatever its name, `docs/architecture` and the `init` workspace included (the list checked is asserted), and for the hard cases: no name, no description, every kind of empty text, one reference in both layers, links that differ only by qualifiers or tags, an element no link touches, a workspace with no link and one with no element, a fork with a free horizon, an `actor` that holds (and, for the `uses` towards nothing, is nothing written)? This run does it for architectures; the timeline is r02's
  - from C2, FR5, FR7, FR12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
- **K4.** Does the same call of the tool report an error on a document whose node has no description, so that K3 cannot pass by a call that judges nothing?
  - from FR12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`
- **K5.** With `GITHUB_ACTIONS` set and no tool where it is looked for, does the check of the documents fail instead of being skipped?
  - from C8, FR12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldFailInCiWhenTheOfficialToolIsMissing`
- **K6.** Is the tool at one exact version, installed and run in a CI job that the change filter raises for every pull request touching the program, the build files, the shipped workspaces, the tests or the workflow, and that runs on every push to main?
  - from C8, FR12
  - seen by a test, `src/test/javascript/ci-workflow.test.js › the official CALM tool checks every change that can alter what ArchiCode writes`
- **K7.** For elements with no description (one with a name, one without, one with `description: ""`, one reference in both layers, one present in several plateaus) and a relationship with no label, are the texts those of FR6, the count and the lines right, and no other text or date written? The plateau's own description is r02's
  - from C5, FR6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
- **K8.** After files and declarations are reordered and unrelated elements and links added, and from one plateau to another, does each unchanged element and link keep its identifier, is none used twice (qualifiers `["a,b"]` against `["a", "b"]`, ids holding `:` or `>`), and are `label: ""` and no label one relationship?
  - from C6, FR10
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldMakeTheSameIdentifiersWhateverElseIsThere`
- **K9.** Is `$schema` `https://calm.finos.org/release/1.4/meta/calm.json` in every architecture, with and without plateaus, and does `export calm --help` say that 1.4 is the version aimed at? The timeline is r02's
  - from C7
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
- **K10.** In a workspace whose manifests path is `./**`, after two exports with no option, does it load and answer `query graph` as before, with every file of the author byte for byte the same?
  - from C10, FR2
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldLeaveTheWorkspaceAsItWas`
- **K11.** For a destination, a `uses` and a hosted application towards nothing, without plateaus and in one plateau of several, is there the `error:` sentence that names it, exit 1, and no file written?
  - from FR9
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteNothingWhenALinkLeadsNowhere`
- **K12.** For an element written `id: ""`, is there one `error:` line, exit 1, and no file?
  - from FR8
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldRefuseAnElementWithAnEmptyId`
- **K13.** For an element of type `actor` that holds a child, and a technology node of that type that hosts an application, is the node type the kind and is each named by a warning, while an `actor` that holds nothing stays `actor` with no warning?
  - from FR5
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveTheKindToAnActorThatHoldsAndSayIt`
- **K14.** With `-o` given a relative and an absolute folder, are the files there and not in `views-calm`, and does the help of `-o` warn about a folder that is read as manifests?
  - from FR11
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteTheFilesInTheFolderOfTheOutputOption`
- **K15.** Do the golden guide and the command reference of the manual both name `archicode export calm`, and is the guide still at most 30720 bytes?
  - from FR13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldBeListedInTheGuideAndTheManual`

## Left out

- **X6.** The timeline that links the architectures, and with it what a plateau's name, description and horizon become
  - it is r02's
- **X7.** Carrying or saying what else is weakened or left out (labels, qualifiers, tags, replaces, views, stories, styles, settings)
  - it is r03's; this run asks for no such text and only the warnings of FR5 and FR6
- **X8.** Trying the export with the packaged native program
  - it is another run's; this run only keeps the reflection list complete

## Chosen, not confirmed

- **D13.** The command is `archicode export calm`; it has no `--plateau`
  - from N1, D1, D9
  - set aside: an engine or an option of `views generate`
  - set aside: a kind of `query`
- **D14.** The default folder is `<views.path>-calm` beside the workspace file (`views-calm`); it holds `architecture.json` for a workspace with no plateau, else one `<plateau>.architecture.json` for each plateau
  - from C10, D11, D9
  - set aside: a folder for each plateau
  - set aside: a folder that is outside the views family
- **D15.** `-o, --output` names another folder that receives the same files, relative to the folder of the workspace file or absolute
  - from D11
  - set aside: no option
  - set aside: a beginning of folder name, as `views generate` takes it
- **D16.** One CALM relationship stands for each link: a nesting is a `composed-of` (the holder is the container), a hosted application a `deployed-in` (the technology node is the container), a relationship or a `uses` a `connects` from its source to its destination
  - from C1, D7
  - set aside: one composed-of or deployed-in that lists all the children of a container
  - set aside: `interacts` for a link from a person
  - set aside: `deployed-in` for the nesting of the technology layer
- **D17.** The identifier of a node is its layer and reference, readable: `application:shop.web`, `technology:prod`
  - from C1, C6, D7
  - set aside: a hash
  - set aside: the bare reference, which two layers can share
- **D18.** The node type is the word ArchiCode uses for the element: the `type` it writes, else its kind
  - from C1, N5
  - set aside: CALM's `actor` in place of `person`
  - set aside: the label of a declared type
- **D19.** An element of type `actor` that holds or hosts something takes its kind as node type, and a warning names it
  - from N3, N4, E34
  - set aside: keeping `actor`, which the tool refuses
  - set aside: leaving its nestings out
  - set aside: refusing the workspace
- **D20.** An element whose id is empty is one `error:` line and nothing is written, since it has no name, identifier or reference to give
  - from N3, N5, E35
  - set aside: an invented name
  - set aside: leaving the element out
- **D21.** The guide keeps its budget of 30 KB: the room for the new command is made by shortening the text of the guide
  - from N8, E33
  - set aside: raising the budget
  - set aside: leaving the command out of the guide

## Facts

- **E33.** The guide has almost no room for a new command: the golden file is 30706 bytes with `@VERSION@` in place of the version, so the guide of 0.29.0-SNAPSHOT is 30712 bytes, 8 under the budget of 30720 that the tests hold
  - command:wc -c src/test/resources/guide/golden.md “30706 src/test/resources/guide/golden.md”, repo:src/test/java/io/morin/archicode/cli/GuideTest.java “static final int BUDGET = 30 \* 1024;”, repo:pom.xml “\<version\>0.29.0-SNAPSHOT\</version\>”
- **E34.** The official tool 1.78.1 reports an error when a node of type `actor` is the container of a composed-of or deployed-in, and ArchiCode loads an element written `type: actor` that holds a child
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “ERROR containers-must-not-be-actors-in-architecture: 'a' is an actor and cannot be the container of a composed-of or deployed-in relationship.”, command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws-actor/.arc… “\{"reference":"desk","layer":"application","element":\{"id":"desk","type":"actor"”
- **E35.** ArchiCode loads an element whose id is the empty text, and it loads as two links a relationship with `label: ""` and one with no label towards the same element
  - command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws/.archicode… “\{"layer":"application","element":\{\}\}”, command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws/.archicode… “"relationships":\[\{"destination":"bank"\},\{"destination":"bank"\}\]”
- **E36.** The official tool refuses a document that has no `relationships` key, and accepts one whose `nodes` and `relationships` are empty lists
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “ERROR architecture-has-nodes-relationships: Should have nodes and relationships as top level properties on the CALM document”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “No issues found.”
- **E37.** A trial document with composed-of in both layers, applications deployed-in a technology node, a connects between two environments and a self-link has no error and no warning; the tool carries the 1.4 schema under its public address. Whether it validates with no network was not observed: the command that cuts the network (`unshare`) was refused
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “No issues found.”, command:grep -o "https://calm.finos.org/release/1.4/meta/calm.json" .runizer/local/try/calm/node\_mod… “https://calm.finos.org/release/1.4/meta/calm.json”
- **E38.** Two shipped workspaces are outside the folders that the test of the shipped files walks: the model in `docs/architecture` and the one `archicode init` writes
  - repo:src/test/java/io/morin/archicode/doc/ShippedFilesTest.java “private static final List\<String\> ROOTS = List.of("src/doc/examples", "src/test/resources");”, repo:CLAUDE.md “`docs/architecture/` is the ArchiCode model of ArchiCode”, repo:src/main/java/io/morin/archicode/CLAUDE.md “from `src/main/resources/init/` (`archicode.yaml` is written as `.archicode.yaml`”
- **E39.** In a workspace with no plateau, `query graph` checks the destination of a relationship only: a `uses` or a hosted application towards nothing passes it
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “`GetGraphQuery.collect` (`query graph`, a relationship only: `uses` and a hosted application are not read)”
- **E40.** An existing test already fails when a class of the program is missing from the native reflection list, so this run needs no check of its own for that list
  - repo:src/test/java/io/morin/archicode/NativeReflectionConfigTest.java “void everyClassOfTheModelIsRegisteredForReflection() throws IOException \{”

## Changed on purpose

- The command line has a new command group, `export`, with `calm`: the top help, the guide and the command reference of the manual list it
- Some text of `archicode guide` is shortened so that it stays within 30 KB
- CI runs the official CALM tool on what ArchiCode writes, so the job that runs it fails when the tool finds an error or is missing
- If the tool joins the npm dependencies, every Maven build installs it, the publishing builds included
