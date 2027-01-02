# An architect who describes a system in ArchiCode must be able to have it…
**Closed, objective reached.**

**Left out of the need:** X1, Reading CALM back into ArchiCode; X2, A shared catalogue, an engine of rules and a site of documentation; X3, Points of access (CALM interfaces) and links to decisions and rules (CALM adrs and controls); X4, ArchiCode writes no CALM rule or pattern and runs no CALM check for the architect: the architect runs the official tool on the files; X5, Getting the CALM documents from the editor page.

Wave `20261229-an-architect-who-describes-a-fbcb`, profile LOW, with claude-code. It looked at `main` at 6a430bc2f269160c4583bd07f9ae28654b40b422. On the branch `runizer/20261229-an-architect-who-describes-a-fbcb`: the commits of 3 runs, then that of the closing.

## What was asked

> An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice. ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them. The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included. What is weakened or lost on the way is always said, never passed over in silence. When a description is missing, the name is used and the user is told: nothing is invented. The identifier of a link is always made in the same way. One version of CALM is aimed at, 1.4, and it is shown. All this is tested at each change of ArchiCode. We do not want to read CALM back into ArchiCode, nor a shared catalogue, an engine of rules or a site of documentation. Points of access and links to decisions and rules come later, if this is really used.

## What must be true at the end

- C1, **confirmed**. With nothing written for CALM beside the workspace, ArchiCode gives CALM documents in which every element of both layers is a node with its reference, name, description and kind or declared type, and every nesting, relationship, `uses` and hosted application is a CALM relationship between the same two elements
  - asked by: N1 “An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice.”; N2 “ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them.”; and comes from E1, E2, D1
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryElementAndEveryLinkOfTheWorkspace`
  - before: false: ArchiCode writes nothing in CALM; no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K1 yes, K2 yes
  - at the end: the script saw it pass, among all the tests
- C2, **confirmed**. The official CALM tool reports no error on any document ArchiCode writes, from each workspace file the repository ships that loads, whatever its name (`.archicode.yaml`, a `*.archicode.yaml` such as those that declare node types, or a file the manual includes under another name), and from workspaces that hold each hard case: no name, no description, an empty text, one reference in both layers, two links between the same ends that differ only by qualifiers or tags, an element that no link touches, plateaus that fork with a free horizon, and a `uses` towards nothing
  - asked by: N3 “The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included.”; and comes from E4, E5, E6, E8, E9, E10, E13, E14, E15, E22, E23, E32, D2, D8
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOnlyWhatTheOfficialToolAccepts`
  - before: false: nothing is written, and a field by field copy of a valid workspace is refused (E22, E23); no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K3 yes, K4 yes, K5 yes, K6 yes, K11 yes, K12 yes, K13 yes
  - promised by [r02](runs/r02/result.md), done: K16 yes, K25 yes, K17 yes, K18 yes, K20 yes, K23 yes
  - at the end: the script saw it pass, among all the tests
- C3, **confirmed**. For a workspace with plateaus, one run gives an architecture for every plateau, forks included, and a CALM timeline that names each plateau once, with the plateau it overrides as its predecessor and its own architecture as its details
  - asked by: N3 “The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included.”; and comes from E11, E12, E13, E14, D9
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveEveryPlateauAndTheirTreeAsATimeline`
  - before: false: no command writes a timeline, and a command reads one plateau at a time; no such test; not yet, the script saw no test of this name pass
  - promised by [r02](runs/r02/result.md), done: K16 yes, K25 yes, K19 yes, K21 yes, K22 yes, K23 yes
  - at the end: the script saw it pass, among all the tests
- C4, **confirmed**. For a workspace that sets every key the program reads from the manifests and the workspace file, `settings.node-types` and the other keys a printed schema hides included, each value is in the CALM documents as written or a `warning:` line says that its kind is left out or weakened, while a plain workspace from which nothing is lost or weakened gets no warning
  - asked by: N4 “What is weakened or lost on the way is always said, never passed over in silence.”; and comes from E2, E5, E17, E31, D3, D4
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`
  - before: false: nothing is written and nothing is said; no such test; not yet, the script saw no test of this name pass
  - promised by [r03](runs/r03/result.md), done: K26 yes, K27 yes, K28 yes, K29 yes, K32 yes
  - at the end: the script saw it pass, among all the tests
- C5, **confirmed**. An element or a plateau with no description gets its name there, or its identifier when it has no name either, a warning names it, and the documents hold no other text or date that the author did not write, apart from identifiers and the fixed words of CALM
  - asked by: N5 “When a description is missing, the name is used and the user is told: nothing is invented.”; and comes from E4, E6, E7, E13, D5, D6, D9
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldPutTheNameForAMissingDescriptionAndSayIt`
  - before: false: nothing is written; no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K7 yes
  - promised by [r02](runs/r02/result.md), done: K16 yes, K25 yes, K19 yes, K20 yes, K22 yes
  - at the end: the script saw it pass, among all the tests
- C6, **confirmed**. No identifier is used twice in a document, and an element or a link keeps its identifier from one run to the next and from one plateau to another where it is unchanged, whatever the order of the files and declarations and whatever other elements or links are added
  - asked by: N6 “The identifier of a link is always made in the same way.”; and comes from E8, E9, E10, D7
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldMakeTheSameIdentifiersWhateverElseIsThere`
  - before: false: a link has no identifier and nothing is written; no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K1 yes, K8 yes
  - at the end: the script saw it pass, among all the tests
- C7, **confirmed**. Every document ArchiCode writes names CALM 1.4 as its schema, and the help of what writes it says that 1.4 is the version aimed at
  - asked by: N7 “One version of CALM is aimed at, 1.4, and it is shown.”; and comes from E3, E16
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldNameCalm14InEveryDocumentAndInItsHelp`
  - before: false: no document and no help speak of CALM; no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K9 yes, K15 yes
  - promised by [r02](runs/r02/result.md), done: K16 yes, K19 yes, K22 yes
  - at the end: the script saw it pass, among all the tests
- C8, **confirmed**. CI runs the official tool, at one pinned version, on what ArchiCode writes for every pull request that can alter it and for every push to main, and a missing tool fails the run there instead of skipping the check
  - asked by: N8 “All this is tested at each change of ArchiCode.”; and comes from E16, E27, E28, D10
  - to be seen by the test `src/test/javascript/ci-workflow.test.js › the official CALM tool checks every change that can alter what ArchiCode writes`
  - before: false: no CALM tool is in the build or in CI (E1); no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K3 yes, K4 yes, K5 yes, K6 yes
  - at the end: the script saw it pass, among all the tests
- C9, **confirmed**. The packaged program, jar or native binary, writes the CALM documents of a shipped workspace with plateaus
  - asked by: N1 “An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice.”; N3 “The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included.”; N8 “All this is tested at each change of ArchiCode.”; and comes from E29
  - to be seen by the test `src/test/java/io/morin/archicode/it/CalmExportIT.java › shouldWriteCalmFromThePackagedProgram`
  - before: false: the program writes no CALM; no such test; not yet, the script saw no test of this name pass
  - promised by [r02](runs/r02/result.md), done: K24 yes
  - at the end: the script saw it pass, among all the tests
- C10, **confirmed**. After the documents are written twice at their default place, in a workspace whose manifests are read recursively from its own folder, the workspace loads and answers as before and no file of the author has changed
  - asked by: N2 “ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them.”; and comes from E24, D11
  - to be seen by the test `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldLeaveTheWorkspaceAsItWas`
  - before: false: nothing writes these documents; no such test; not yet, the script saw no test of this name pass
  - promised by [r01](runs/r01/result.md), done: K2 yes, K10 yes, K14 yes
  - at the end: the script saw it pass, among all the tests

## Not proven by a test, in the runs done

- [r03](runs/r03/result.md): K32 is read by an agent, not by a test: Does the test of C4 take the keys from the classes the program reads (builders and accepted spellings, hidden from a schema or not) rather than from a list kept by hand, fail for a key it does not class, and list each loading-only key by name?
- [r03](runs/r03/result.md): K33 is read by an agent, not by a test: Does the manual's section on the export say which keys are carried, weakened (with their `metadata` names), left out or only loading, and what each new line counts, with nothing it says now contradicting the program?

## Time of the tests

All the tests: 9 min 19 s now; 31 names more.

## To try by hand

- First, a cleanup that I owe you: remove `src/doc/examples/domain_plateaus/.runizer/` before anything is merged. I created it by mistake, by exporting with a relative `-o`, which is read from the workspace folder and not from where the command is run. Removing it needed an approval that I did not have. It holds three exported JSON files that git sees as untracked: if a commit of this branch holds them, take them out.
- Check a real workspace of your own, with plateaus if you have one. In a checkout of this branch, run `npm ci`, then `./mvnw package -DskipTests`, then `java -jar target/quarkus-app/quarkus-run.jar export calm -w <your folder>/.archicode.yaml -o /tmp/calm` (keep `-o` absolute). Run `node_modules/.bin/calm validate -a <file>` on each architecture file (`architecture.json`, or `<plateau>.architecture.json` with plateaus) and, with plateaus, `node_modules/.bin/calm validate --timeline /tmp/calm/timeline.json`. You should see no error; warnings from CALM are allowed, such as no current moment. Then compare your model with the `warning:` lines: nothing you care about should be missing or weakened without a line that says so. I did not run the CALM tool by hand, here or in the next items, because the command needed an approval: what it answers is what is expected, not what I saw.
- Copy `src/doc/examples/domain_plateaus` to `/tmp/bookshop` and run `java -jar target/quarkus-app/quarkus-run.jar export calm -w /tmp/bookshop/.archicode.yaml`. In `/tmp/bookshop/views-calm` you should see `baseline.architecture.json`, `to-be.architecture.json` and `timeline.json`. The timeline has `As is`, then `To be` with `baseline` as its predecessor, and `2026-Q3` and `2027-Q1` kept as text, not as dates. The warnings include 5 elements and 2 plateaus with no description, 1 story and 1 setting left out, and `replaces` kept only as metadata 5 times. Decide whether counting the stories, settings and metadata, without naming them, tells you enough.
- Write a rule as a CALM pattern and check the Bookshop against it. Use JSON Schema `contains`, which looks for a node or a link anywhere in the list. Do not use `prefixItems`, the form of the CALM guide's examples: it checks positions (`shop.web` is the 11th node of the baseline), so it would fail on an unchanged export, and positions move when elements are added. Save this as `/tmp/bookshop/pattern.json`: `{"$schema":"https://calm.finos.org/release/1.4/meta/calm.json","$id":"https://example.com/shop-pattern.json","type":"object","properties":{"nodes":{"type":"array","contains":{"type":"object","required":["unique-id"],"properties":{"unique-id":{"const":"application:shop.web"}}}},"relationships":{"type":"array","contains":{"type":"object","required":["unique-id"],"properties":{"unique-id":{"const":"relationship:[\"application:customer\",\"application:shop.web\",\"orders on\",[],{}]"}}}}},"required":["nodes","relationships"]}`. Run `node_modules/.bin/calm validate -p /tmp/bookshop/pattern.json -a /tmp/bookshop/views-calm/baseline.architecture.json`: it should pass. Then delete the last three lines of `/tmp/bookshop/plateaus/baseline/customer.yaml` (the link), export and validate again: it should fail on `relationships`. To require several nodes or links, put one `contains` for each under `allOf`. Judge whether identifiers written like this are usable in your rules.
- Put those three lines back, change the label `orders on`, export again and validate with the same pattern. The link has a new identifier in both architectures, so the rule no longer finds it and should fail. This was chosen without your confirmation: check that you accept it.

## Why it was so when the work began

- U1. ArchiCode writes nothing in CALM's form (its outputs are diagrams, tables and data in shapes of its own), so an architect who wants CALM's checks has to describe the system a second time, or write and maintain a converter of their own
- U2. ArchiCode allows what CALM refuses (no name or description, one reference in both layers, links with no identifier of their own, empty text), so even a converter that copies field by field is refused on some valid workspaces: each of these gaps needs a stated rule

## The way chosen

- O1, set aside. Do nothing. The architect describes the system a second time for CALM, or writes a converter of their own. Leaves C1 to C10 false
- O2, **chosen**. A command of the command line, such as `archicode export calm`, written in Java. It loads each plateau as the other commands do, writes one CALM 1.4 architecture for each and the timeline, and says what it weakens or leaves out. CI runs the official tool, at one pinned version, on its files. Can make C1 to C10 true
- O3, set aside. A converter beside the program: `query graph`, or a new output, writes all that a workspace holds (kinds, plateaus, views, stories, settings with its declared node types, empty values), and a script shipped with ArchiCode turns it into CALM, run with the Node that the official tool needs anyway. Can make C1 to C8 and C10 true. Leaves C9 false: the packaged program writes no CALM
- O4, set aside. A `calm` engine of `views generate` (`-e calm`), beside PlantUML: one CALM document for each view, as the view selects it. Makes C7 true. Leaves C1 false (what no view shows is missing, and a workspace with no view gives nothing), C3 false (no timeline) and C4 false

## The runs, in order

A run is one piece of work, whose result can be checked on its own. A light one is coded at once; a full one is designed and cut into tasks first. C1, C2… are said above.

- r01. A new command of the command line, in Java (such as `archicode export calm`), writes CALM 1.4 architectures from a workspace: one when it has no plateau, otherwise one for every plateau, forks included, with no plateau named (the timeline that links them is r02's). Each holds every element of both layers and every link. Identifiers are made only of what the thing is. A missing description takes the name, else the identifier, and a warning names the element. A link towards nothing is the one `error:` line and nothing is written. The default folder is not read as manifests. The official tool (`@finos/calm-cli` at one pinned version; 1.78.1 was tried) finds no error in what is written for every shipped workspace file that loads, whatever its name, and for each hard case of C2; CI runs it and fails if it is missing. The guide, its golden file, the command reference of the manual and the native reflection list follow the new command. To try first, since neither was tried: how the tool takes containment and deployment, and whether it validates with no network. Saying what else is weakened or left out is r03's.
  - Done. See [r01](runs/r01/result.md).
  - its commit: feat: export a workspace as CALM 1.4 architectures
  - for C1, C2, C5, C6, C7, C8, C10
  - full: a new command and a format of data, more than five files, and third-party code that CI installs and runs (every Maven build runs `npm ci`, the publishing ones included, if the tool joins the npm dependencies)
- r02. For a workspace with plateaus, the same command also writes a CALM 1.4 timeline: each plateau once, with the plateau it overrides as its predecessor (alternative futures where the tree forks) and its own architecture as its details. A horizon that is not a date is never given as one: it is kept as text where CALM takes it, and said. A plateau with no description gets its name, else its identifier, and a warning names it. A workspace with no plateau still gives no timeline. The official tool accepts the timeline, and each architecture is still validated on its own, since validating a timeline does not check them. The packaged program (the jar, and the native binary in CI) writes all these documents for a shipped workspace with plateaus.
  - Done. See [r02](runs/r02/result.md).
  - its commit: feat: give the plateaus of a workspace as a CALM timeline
  - for C2, C3, C5, C7, C9
  - full: a format of data (the timeline), and how the official tool takes a tree that forks was not tried
  - after r01: the timeline points to the architectures r01 writes, and is added to its command and to its check by the official tool
- r03. Nothing is weakened or lost in silence. Every key the program reads from the workspace file and the manifests, taken from the classes it reads them into (hidden from a printed schema or not, `settings.node-types` among them), is in the CALM documents as written, or a `warning:` line says that its kind is left out (views, stories, styles, formatters, facets, settings) or weakened (kept only as free metadata), once for each kind with its count. An empty value that is not written is said too. A plain workspace from which nothing is lost gets no warning, and a new key fails the test until it is carried or said. Choice of this roadmap, not confirmed: a key that only shapes the loading (`header.version`, `patches`, `settings.manifests.paths`, and any other whose whole effect is found in the documents) counts as nothing lost, and the test lists each such key by name. The manual says what is carried, weakened and left out.
  - Done. See [r03](runs/r03/result.md).
  - its commit: feat: say what export calm leaves out or weakens
  - for C4
  - full: it changes what the command tells its user, and which keys count as carried, weakened, left out or only loading is not one obvious way
  - after r01: it says what is lost from the architectures r01 writes
  - after r02: what becomes of the keys of a plateau (name, horizon, parent) is known once the timeline is written

## Around the change, asked by nobody

- The workspace itself could be broken by its own export, since a JSON file written among the manifests is read as one.: C10, E24
- Those who run the released native binary could get a failure that the tests of the Java classes do not see.: C9, E29
- The official tool is code of others under Apache-2.0, needed to test ArchiCode only, and each Maven build would install it if it joins the npm dependencies.: E25, E26, X4
- The model of a system is private: ArchiCode only writes files and runs no CALM tool, so the architect decides what is run on them.: X4
- Those who maintain ArchiCode could add a key to the model that the export then drops in silence.: C4
- A new command or option also has to reach the guide and the command reference of the manual, which existing tests already check.: E18

## Refused on the way, and noted by the readers

- L5, review-analysis: **refused**
  - F1, serious: D3 lists 'all that a workspace can hold' as every key of the manifest and workspace schemas, and sets aside a list kept by hand. `settings.node-types` (label, shape, holds, layer) is in neither schema: the workspace schema hides it on purpose (cli/GetSchemasQuery.java:144 and :156-158, to stay byte for byte that of 0.19.0), and the manifest schema covers manifest content only. `java -jar target/quarkus-app/quarkus-run.jar query schemas workspace` prints no `node-types`, while the shipped src/doc/examples/domain\_node\_types/node-types.archicode.yaml declares seven types and loads. A test built as D3 says would pass while these declarations are dropped with no warning, against N4, and a later key hidden from that schema in the same way would not fail it either. C4 ('every key of the manifests and of the workspace file') would then be shown as met and be false. Right when D3 takes the keys from what the program reads (the classes of the workspace file and of the manifests, as EditorFileKeysTest already compares classes), or from the schemas plus what they hide, with `settings.node-types` among those carried or said. (objective, D3 (and the test of C4))
  - F2, noted: E6 counts 'the 22 shipped workspaces', and leaves out those whose workspace file is not named `.archicode.yaml`: six `*.archicode.yaml` files under src/doc/examples/domain\_node\_types and src/test/resources (node-types, application-typed, technology-typed). They are the ones with declared types. If the test of C2 finds 'each shipped workspace that loads' by the name `.archicode.yaml` only, no declared type is ever given to the official tool. Right when the test of C2 takes these files too. (findings, E6; objective, C2)
- L8, review-analysis: passed
  - F3, noted: D3 and C4 ask that every key read into a class be in the documents as written or be warned as left out or weakened. Some keys only drive the loading and do neither: `header.version` is required in every manifest (manifest/Manifest.java:42-44), and no use of it in the model was found; `patches` and `settings.manifests.paths` are consumed to build or find the model. Taken to the letter, every workspace read from manifests gets a warning about `header.version`, against C4's 'a plain workspace gets no warning'; or the implementer exempts keys without a stated rule. Right when D3 says which keys only shape the loading and count as nothing lost, and the test of C4 lists them by name. (objective, D3 and C4)
- L10, review-roadmap: passed
  - F1, noted: The guide has almost no room left for a new command, and r01's line does not say so. `src/test/resources/guide/golden.md` is 30,706 bytes with `@VERSION@`, so 30,712 once 0.29.0-SNAPSHOT replaces it. `GuideTest.BUDGET` is 30,720 (GuideTest.java:39, checked by `itIsUnderItsBudget`), which leaves 8 bytes. `everyCommandAndEveryOptionIsInTheGuide` requires `export` and `export calm` to be listed, so r01 is sure to turn that test red. It must then shorten `src/main/resources/guide/guide.md`, which its files do not name, or raise the budget, which weakens a check. Right when r01's line says that room is made in the hand-written part of the guide, or states a raised budget as a choice. (r01, 'The guide, its golden file ... follow the new command', and its files)
  - F2, noted: r01 says the native reflection list follows the new command, but nothing in r01 can show it. The Native job runs only the `*IT` classes. The one IT r01 names, `HelpIT`, only asks for `--help` and usage texts, and `CalmExportIT` is r02's. A missing registration for the classes that write the CALM documents would pass r01, leaving `export calm` broken in the native binary on main until r02. Right when `CalmExportIT`, with one export from the packaged program, starts in r01 and r02 adds the timeline to it. (r01 and r02, text and files)
  - F3, noted: r01's line asks for no error on 'each hard case of C2' without listing them, and a run receives its line alone. The rest of the line does not mention an empty text, one reference used in both layers, or two links that differ only by qualifiers or tags. A run that does not also get C2 could leave these untested, although the official tool refuses them (E5, E8, E23). Right when the line lists the cases. (r01, 'for each hard case of C2')
  - F4, noted: The only workspace that sets every key is built in r03, and r03's line does not say that the official tool must accept what is written for it. r03 may also add free metadata to the documents, where one empty string is an error (E5). r01's walk would check it only if it is shipped as a workspace file under `src/test/resources`; built in a temporary folder by the C4 test, it is never shown to the tool, and 'all that a workspace can hold' (N3) goes unverified. Right when r03's line says its all-keys workspace is shipped there, or that its documents pass the official tool. (r03, text and `src/test/resources/calm/**`)
- L63, review-observation: **refused**
  - F1, serious: The second thing to try says a CALM pattern naming `application:shop.web` and one link "should pass", without saying how to write it. The usual CALM form, `prefixItems`, matches by position. The bundled CALM guide says so, and the validator is a plain Ajv 2020 JSON Schema check, with no matching by `unique-id`. In the bookshop baseline, `nodes[0]` is `application:customer` and `shop.web` is the 11th node; the `orders on` link is the 11th relationship. So a one-entry `prefixItems` pattern fails on the unchanged export. The human would think the export or the identifiers are wrong. They would also not learn that such a rule depends on order, which shifts when elements are added. This comes from reading the tool and the exported file, as running `calm validate` needed an approval. Right when the item says to write the pattern with JSON Schema `contains` (one per element or link, with `required: ["unique-id"]` and a `const`), or gives such a pattern, and says that `prefixItems` checks positions. (to\_try, second item; node\_modules/@finos/calm-cli/dist/index.js:75061-75090 and :74981-75007; node\_modules/@finos/calm-cli/dist/calm-ai/tools/pattern-creation.md:171-173)
  - F2, noted: `node_modules/.bin/calm validate` was refused here too, so no expected result of the CALM tool in the list was observed by hand. The export and the third item's files, moments and warning counts were checked by running the jar, and they match. Without this note, a reader could take "no error" and "should pass" as seen. Right when a hand run of `calm validate` has been made, or the final page keeps saying it was not. (to\_try, first and second items)
- L65, review-observation: passed
  - F3, noted: The first item says the stray folder `src/doc/examples/domain_plateaus/.runizer/` holds three exported JSON files that git sees as untracked. It no longer does: it holds only empty directories (down to `.runizer/local/try/calm/`), `git ls-files --others` lists nothing there, and `git log --all` shows no commit that ever held it. If this stays, the human looks for files to take out of the branch that are not there. Right when the item is dropped, or says only that an empty folder may be left in this working copy and that no commit holds it. (to\_try, first item; src/doc/examples/domain\_plateaus/.runizer/local/try/calm)
- [r01](runs/r01/result.md): 6 not acted on, told on its page
- [r02](runs/r02/result.md): 1 not acted on, told on its page
- [r03](runs/r03/result.md): 1 not acted on, told on its page

## Chosen without you, not confirmed

- **D1.** The documents are files written by the command line, and a run that only warns succeeds
  - from N1, E1, E17, E18
  - set aside: a button in the editor page
  - set aside: a template of the user over the output of a query
- **D2.** Accepted without error means that the validation of the official tool has no error without its strict mode: its warnings, such as a node that no link touches, are allowed
  - from N3, E15
  - set aside: no warning either, under --strict
- **D3.** All that a workspace can hold is every key the program reads from the workspace file and the manifests, taken from the classes it reads them into, hidden from a printed schema or not: views, stories, styles, formatters, facets and settings (the declarations of `settings.node-types` among them) are not turned into CALM and are each said, and a new key fails the test until it is carried or said
  - from N2, N3, N4, E2, E3, E17, E31
  - set aside: every key of the printed schemas, which hide `settings.node-types`
  - set aside: the printed schemas with the hidden keys added by hand
  - set aside: putting views and stories into free CALM metadata
  - set aside: a list of keys kept by hand in the test
- **D4.** What CALM has no field for and is kept only as free metadata counts as weakened, and is said once for each kind with its count
  - from N4, E3
  - set aside: counting it as carried whole and saying nothing
- **D5.** An empty text counts as missing, and the identifier stands for a name that is missing, as in the drawings of the command line
  - from N5, E5, E6, E7
  - set aside: refusing the workspace
  - set aside: a fixed text such as no description
- **D6.** The warning for a description that was missing names each element by its reference, after a count
  - from N5, E6, E30
  - set aside: a count only
- **D7.** An identifier is made only of what the thing is (the layer and reference of an element; the ends, sort, label, qualifiers and tags of a link), so editing one of these gives a new identifier
  - from N6, E8, E9, E10
  - set aside: a counter in the order of the files
  - set aside: a suffix added only when two identifiers meet
- **D8.** A link towards an element that does not exist is the one `error:` line the other outputs give, and nothing is written
  - from N3, E17
  - set aside: leaving the link out with a warning
- **D9.** A run takes all the plateaus without one being named, a workspace with no plateau gives one architecture and no timeline, and a horizon that is not a date is never given as one: it is kept as text where CALM takes it, and said
  - from N3, N4, N5, E11, E12, E13
  - set aside: one plateau a run, as the other commands
  - set aside: a day made up from the horizon
- **D10.** Each change of ArchiCode is each pull request that can alter the result, as the filter of CI decides, and each push to main, with the official tool pinned at one version
  - from N8, E16, E27
  - set aside: running the check on pull requests that cannot alter the result
  - set aside: taking the latest tool at each run
- **D11.** The default place of the documents is a folder that is not read as manifests, as the folders of the views are
  - from N2, E24
  - set aside: beside the manifests
  - set aside: the standard output only
- **D12.** O2: a command inside the program, in Java, from the loaded model of each plateau. O1 fails N1, and O4 fails N3 (all that a workspace can hold). O3 can satisfy the need only once the program writes out all it holds; what then decides is that the project already converts inside the program, in Java (`import structurizr`, `import likec4`, `plateau matrix`), and O3 also leaves D1. Not measured: how the official tool takes containment, deployment and a timeline with a fork. Every option that writes CALM meets the same forms, so the first run that writes each form checks it with the tool
  - from O1, O2, O3, O4, N1, N3, N4, D1, D3, E22
  - set aside: O1 and O4, on what the human said
  - set aside: O3, a converter beside the program
  - set aside: the mapping as a new entry point of the Rust kernel: the editor gives no CALM document (X5), so no second host needs it
- [r01](runs/r01/result.md): 9 in [needs](runs/r01/needs.md), 23 in [design](runs/r01/design.md)
- [r02](runs/r02/result.md): 7 in [needs](runs/r02/needs.md), 12 in [design](runs/r02/design.md)
- [r03](runs/r03/result.md): 8 in [needs](runs/r03/needs.md), 19 in [design](runs/r03/design.md)

## Left out of the need, and why

- X1. the human does not want it
- X2. the human does not want them
- X3. the human puts them later, if this is really used
- X4. CALM stays the one that holds the rules and checks them
- X5. nothing in the need asks for it, the official tool works on files, and it can be added later

## Met on the way, not done when it was said

- `query graph` does not say the kind of a top-level element: In the output of `query graph`, a nested element carries `kind` inside its parent's `elements` list, but the entry of a top-level element (a system, a person, an environment) carries none: a script that reads the graph cannot tell them apart. Seen on src/doc/examples/domain\_technology\_map and on a trial workspace; `kind` is write-only in resource/element/Node.java.
- Interfaces and links to decisions and rules: The human wrote: "Points of access and links to decisions and rules come later, if this is really used."
- A comment of `Settings.Facets` says the camel-case keys are still read: The comment on `Settings.Facets` (src/main/java/io/morin/archicode/resource/workspace/Settings.java) says the camel-case spelling of the facet keys "is still read", while src/main/java/io/morin/archicode/CLAUDE.md says it "is not read" and is an `unknown key` line. One of the two is out of date; which one was not run.
- [r01](runs/r01/result.md), An empty element id is accepted: A workspace with an element written `id: ""` loads and `query graph` writes it with no id and no reference, although the manifest schema says an element id is one level of its reference (pattern without a dot, at least one character). The other commands say nothing.
- [r01](runs/r01/result.md), A parent that does not exist is silent without plateaus: From the code of `ElementIndexFactory.create` (not tried): an element whose `header.parent` names nothing is indexed but held by no element, with no message. The export will hold it as a node with no nesting.
- [r01](runs/r01/result.md), The manual gives an old size for the guide: `src/doc/README.adoc` says the guide is about 24 KB; the golden file is 30706 bytes.
- [r01](runs/r01/result.md), The guide says files are never written elsewhere: `guide.md` says files are written next to `.archicode.yaml`, never elsewhere, while `--output` accepts an absolute folder.
- [r01](runs/r01/result.md), The notes for agents do not get the export: The design asks for a section on the export in `src/main/java/io/morin/archicode/CLAUDE.md`, and `src/test/CLAUDE.md` would also lack the official tool that the tests now need. No task holds them: a task may not change a file that sets up an agent.
- [r01](runs/r01/result.md), The model of ArchiCode is at its limit: `docs/architecture` has 49 elements and `ArchitectureModelTest` and `architecture-model.test.js` allow 50. The design asks for a container `export` and a component `export_calm`, which would make 51, so T2 adds the container only. Any later element needs the limit to be raised on purpose.
- [r01](runs/r01/result.md), The commit subject was not compared with the history: `git log` was refused to this step. The subject follows the rule written in the root `CLAUDE.md` (Conventional Commits, no scope).
- [r02](runs/r02/result.md), The model's description of the export is narrower than what it does: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing 'a CALM architecture'. After this run it writes one for each plateau and a timeline. No coupling changes, and the model is not among this run's files.
- [r02](runs/r02/result.md), The model's description of the export is narrower than what it does: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing 'a CALM architecture'. It already writes one for each plateau, and after this run a timeline too. No coupling changes, and the model is not among this run's files.
- [r03](runs/r03/result.md), A second declaration of one reference is dropped by every command: In `.archicode.yaml`, two children with one id, or an element that a manifest declares again, load with no word and only one is kept, although a reference declared twice in manifests is refused. This run only makes `export calm` say it.
- [r03](runs/r03/result.md), The model still says export writes one CALM architecture: `docs/architecture/manifests/archicode.yaml` describes the container `export` as writing a CALM architecture, while it now writes one for each plateau and a timeline (left open by the readers of r02).
- [r03](runs/r03/result.md), In a layered workspace, a later manifest that changes only the `type` of an element of `.archicode.yaml` is ignored: Tried with `export calm`: a system declared again with `type: actor` by a manifest of a later plateau is still a `system` in that plateau's architecture. The two declarations are equal, so the tree keeps the first. `export calm` will say it (D78); by a reading of the code, the drawings and queries read the old type and say nothing.
- [r03](runs/r03/result.md), In a layered workspace, a child added by `header.parent` may vanish: Read in the code, not tried. When a manifest declares again, identically, a system of `.archicode.yaml`, and another puts a child under that system by `header.parent`, the child can be added to the copy that the tree does not keep, depending on the order of a hash set. `export calm` will say it (D80); the other commands say nothing.
- [r03](runs/r03/result.md), A `header.parent` that names nothing is accepted in a workspace with no plateau: Tried with `export calm`: a system under `parent: retial`, which no element declares, loads and is referenced as `retial.payments` with no word about the parent. `export calm` will say that nothing holds it (D79); by a reading of the code, the other commands say nothing.

## Not seen when the work began, and why

- The rules themselves: no CALM pattern was validated against an architecture, so what a pattern needs from identifiers or node types is unknown
- Whether the official tool validates with no network: the tries were not run offline
- Flows, controls, decorators and interfaces of CALM 1.4 were not tried
- The jar in target/quarkus-app used for the tries was not rebuilt from commit 6a430bc2
- The counts of names, descriptions and links read the default plateau only, and leave out the three shipped workspaces whose plateaus fork
- The CALM tool and the trial files were in the folder for tries, which is removed: to run those commands again, install @finos/calm-cli@1.78.1 and write the files anew

## Facts

- **E1.** ArchiCode writes nothing in CALM today and no CALM tool is in its build or CI: the top command has no export, and a search of src/main, the build files, scripts and workflows for 'finos' or 'CALM' finds only a colour constant named CALM
  - repo:src/main/java/io/morin/archicode/cli/ArchiCode.java “ImportGroup.class,”, command:grep -rnE "finos\|CALM" src/main pom.xml package.json scripts .github “private static final String CALM = "\#A6A6A6";”
- **E2.** A workspace holds more than elements and links: two layers of nested elements (seven kinds, with uses and hosted applications, and also declared types, qualifiers, tags, replaces), views, stories, styles, formatters, settings with facets, and plateaus with patches
  - repo:src/main/java/io/morin/archicode/resource/workspace/Workspace.java “Set\<Story\> stories;”, repo:src/main/java/io/morin/archicode/resource/workspace/Workspace.java “Styles styles = Styles.builder().build();”, repo:src/main/resources/io/morin/archicode/resource/element/node-kinds.json “"keys": \["applications"\]”
- **E3.** A CALM 1.4 architecture names nodes, relationships, metadata, controls, flows and adrs, none of them for a view, a story or a style; its link types are interacts, connects, deployed-in, composed-of and options, and a node type may be any string
  - command:node -p "const c=require('./.runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/r… “"document":\["nodes","relationships","metadata","controls","flows","adrs"\]”, command:node -p "const c=require('./.runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/r… “"links":\["interacts","connects","deployed-in","composed-of","options"\],"nodeType":\{"type":"string"\}”
- **E4.** CALM 1.4 requires a node to have a unique-id, a node-type, a name and a description, while a relationship needs only a unique-id and a type
  - command:node -p "const c=require('./.runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/r… “"node":\["unique-id","node-type","name","description"\],"relationship":\["unique-id","relationship-type"\]”
- **E5.** The official tool refuses any empty string as an error, including one inside the free metadata of a node (an empty tag value, for example)
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “ERROR architecture-has-no-empty-string-properties: All properties must be set to a nonempty value.”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “path: /nodes/a/metadata/tags/note”
- **E6.** ArchiCode requires neither a name nor a description: of 283 elements in the 22 shipped workspaces that load without naming a plateau, 66 have no name and 179 no description, so 'use the name' does not always give a text
  - command:node .runizer/local/try/census.mjs “"noName": 66,”, command:node .runizer/local/try/census.mjs “"noDescription": 179,”, command:node .runizer/local/try/census.mjs “"elements": 283,”
- **E7.** When an element has no name, the command line draws its id in its place
  - repo:src/main/java/io/morin/archicode/rendering/plantuml/ItemRenderer.java “Optional.ofNullable(item.getElement().getName()).orElse(item.getElement().getId()),”
- **E8.** CALM wants each unique-id to be used once across nodes and relationships together
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “Duplicate unique-id detected. ID: b, path: /relationships/3/unique-id”
- **E9.** In ArchiCode an element is identified by its dotted reference within its layer only: an application element and a technology element may both be 'shop', and the workspace loads
  - repo:src/main/rust/viewpoint-kernel/README.md “\*\*Identity is the dotted reference\*\*, per layer.”, command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws/.archicode… “\{"reference":"shop","layer":"technology","element":\{"id":"shop"\}\}”
- **E10.** A link has no id in ArchiCode, its label is optional (59 of 210 shipped links have none), and two links with the same source, destination and label that differ by qualifiers both load; the shipped workspaces counted hold no such pair
  - repo:src/main/java/io/morin/archicode/resource/plateau/Patch.java “a relationship has no id of its own”, command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws/.archicode… “\{"destination":"bank","label":"pays","qualifiers":\["https"\]\},\{"destination":"bank","label":"pays","qualifiers":\["amqp"\]\}”, command:node .runizer/local/try/census.mjs “"noLabel": 59,”, command:node .runizer/local/try/census.mjs “"duplicateTripleInOneWorkspace": \[\],”
- **E11.** The steps in time are plateaus that form a tree from 'baseline'; a command reads one plateau at a time, and a tree that forks has no default one (three shipped workspaces)
  - repo:src/main/java/io/morin/archicode/cli/PlateauOption.java “a tree that forks needs”, command:node .runizer/local/try/census.mjs “the plateaus of this workspace are not one line (`before` is overridden by `after`, `after-declared`)”
- **E12.** A CALM 1.4 timeline can hold such a tree: each moment names its predecessor, moments with the same predecessor are alternative futures, and each moment must have 'details'
  - command:node -p "const t=require('./.runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/r… “Moments that have the same predecessor are alternative futures.”, command:node -p "const t=require('./.runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/r… “"required":\["details"\]”
- **E13.** A plateau's horizon is a free label such as '2027-Q1', which the official tool refuses as the date of a moment; a plateau has an optional name and no description
  - repo:src/doc/examples/domain\_plateaus/plateaus/to-be/plateau.to-be.yaml “horizon: "2027-Q1"”, repo:src/main/java/io/morin/archicode/resource/plateau/Plateau.java “as soon as a header names it, and the manifest gives it a name, a horizon, a parent and patches”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate --timeline … “ERROR json-schema: must match format "date"”
- **E14.** Validating a timeline does not check the architectures it points to: a moment naming a missing file and one naming a wrong architecture both passed, so each architecture has to be validated on its own
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate --timeline … “No issues found.”
- **E15.** A warning of the official tool does not fail a validation unless --strict is given; an element that no link touches, for example, gets a warning and no error
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “WARN architecture-nodes-must-be-referenced: Node with ID 'lonely' is not referenced by any relationships.”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate --help “When run in strict mode, the CLI will fail if any warnings are reported.”
- **E16.** The current official tool, @finos/calm-cli 1.78.1, carries CALM 1.0 to 1.4 and asks for Node ^22.18.0 or some later lines; CI sets up Node 22
  - command:npm view @finos/calm-cli name version versions engines time.modified “version = '1.78.1'”, command:ls .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/calm/release “1.4”, repo:.github/actions/setup-toolchain/action.yml “node-version: "22"”
- **E17.** The project already says what a conversion loses as 'warning:' lines with counts (its importers), and a message logged with log.warn never reaches the user
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “Views, deployment, styles, documentation and properties are not carried: each is a `warning:` with its count”, repo:src/main/java/io/morin/archicode/CLAUDE.md “Nothing uses `log.warn` for the user”
- **E18.** A new command or option of the command line also changes the golden file of the guide and the generated command reference of the manual, each checked by a test
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “A command, an option or a key that changes the guide changes the golden file in the same commit”, repo:src/main/java/io/morin/archicode/CLAUDE.md “A change to a command, an option or its description changes the generated block”
- **E19.** The JSON that `query graph` writes for a shipped example, given as it is to the official CALM tool, is refused with 9 errors
  - command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “- Errors: yes (9)”
- **E20.** `query views`, the query that takes a template of the user's own, gives it the views only (id, viewpoint, layer, name, description, properties, saved), with no list of elements or links
  - repo:src/main/java/io/morin/archicode/cli/GetViewsQuery.java “record Entry(View view, boolean saved) \{\}”, command:java -jar target/quarkus-app/quarkus-run.jar query views -w src/doc/examples/domain\_technolo… “\{"id":"backup-deep","viewpoint":"deep","layer":"technology","description":"Environment - Backup site - Deep View","properties":\{"element":"backup"\},"saved":false\}”
- **E21.** `query graph` does not give the kind of a top-level element, which a CALM node type would come from, and it leaves out empty values (an empty tag value, for example) without saying so
  - repo:src/main/java/io/morin/archicode/resource/element/Node.java “@JsonProperty(value = "kind", access = JsonProperty.Access.WRITE\_ONLY)”, repo:src/main/java/io/morin/archicode/MapperFactory.java “.serializationInclusion(JsonInclude.Include.NON\_EMPTY)”, command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws/.archicode… “\{"reference":"bank","layer":"application","element":\{"id":"bank"\}\}”
- **E22.** A field-by-field copy of the example `domain_technology_map` into CALM (containment left out) is refused only for missing descriptions, and has no error once each name stands for its description
  - command:node -p "const r=require('./.runizer/local/try/copy-raw.report.json'); JSON.stringify(\[...ne… “\["must have required property 'description'"\] spectral errors: 0”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “- Errors: no (0)”
- **E23.** A workspace that ArchiCode loads, copied the same way with names filled in, is still refused: 'shop' is used by an element of each layer, and two links from 'shop' to 'bank' get the same identifier; with only those two identifiers made unique it has no error
  - command:node -p "const r=require('./.runizer/local/try/ws-copy.report.json'); JSON.stringify(\[...r.j… “\["Duplicate unique-id detected. ID: shop, path: /nodes/2/unique-id","Duplicate unique-id detected. ID: shop-\>bank, path: /relationships/1/unique-id"\]”, command:node .runizer/local/try/calm/node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer… “- Errors: no (0)”
- **E24.** A JSON file that ArchiCode writes below a manifests path ending in `/**`, outside the folders of the views family, is read as a manifest on the next load
  - repo:src/doc/README.adoc “With `-o` outside that family (`-o reports` below `manifests/**`, for instance), `matrix.json` is read as a manifest on the next load.”
- **E25.** The official tool 1.78.1 is under the Apache-2.0 licence
  - command:npm view @finos/calm-cli@1.78.1 license dist.unpackedSize engines dependencies “license = 'Apache-2.0'”
- **E26.** Every Maven build runs `npm ci`, so a tool added to the npm dependencies is installed by each build
  - repo:pom.xml “so npm ci runs on every build”
- **E27.** CI filters only pull requests by the files they change: a push to main runs every job
  - repo:.github/CLAUDE.md “Only a pull request is filtered: a push to `main`, a tag and any diff that is empty or fails give four `true`”
- **E28.** The project already makes a test fail in CI, instead of skipping it, when the outside tool it needs is missing
  - repo:src/test/CLAUDE.md “fails instead of skipping when `GITHUB_ACTIONS` is set and the jar is missing”
- **E29.** The native binary is tried by the `*IT` classes, and a class read by reflection has to be declared for it
  - repo:src/test/CLAUDE.md “The Native job runs them on the native image, on each target it builds”, repo:src/test/CLAUDE.md “a new class that the application reads by reflection goes to `reflect-config.json`”
- **E30.** An importer of the project already names each thing it drops, one warning line each after the count
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “as one warning line each after the count `dropped elements: <n>`”
- **E31.** The printed schemas do not list all that the program reads: the workspace schema hides on purpose `settings.node-types`, the `highlight` of a story step and what only a node has on an element, and the manifest schema covers the content of manifests, not the settings
  - repo:src/main/java/io/morin/archicode/cli/GetSchemasQuery.java “@JsonIgnoreProperties("node-types")”, repo:src/main/java/io/morin/archicode/cli/GetSchemasQuery.java “.addMixIn(Story.Step.class, StepWithoutHighlight.class)”, repo:src/main/java/io/morin/archicode/cli/GetSchemasQuery.java “.addMixIn(Element.class, ElementWithoutTheNode.class);”, repo:src/main/java/io/morin/archicode/CLAUDE.md “`archicode query schemas manifest` gives the envelope (`Manifest`: `header` and `content`)”, repo:src/doc/examples/domain\_node\_types/node-types.archicode.yaml “node-types:”
- **E32.** Six shipped workspace files are named `*.archicode.yaml` and not `.archicode.yaml`, among them all five that declare node types, and the walk of the shipped workspaces takes the name `.archicode.yaml` only
  - repo:src/test/java/io/morin/archicode/doc/ShippedFilesTest.java “.filter(f -\> ".archicode.yaml".equals(f.getFileName().toString()))”, repo:src/test/java/io/morin/archicode/cli/NodeTypesExampleTest.java “so that the walks of the shipped files and of the byte identity leave it alone”, repo:src/doc/examples/domain\_node\_types/node-types.archicode.yaml “node-types:”, repo:src/test/resources/node-types/node-types.archicode.yaml “node-types:”, repo:src/test/resources/application-typed/typed/typed.archicode.yaml “node-types:”, repo:src/test/resources/application-typed/typed/typed-deep.archicode.yaml “node-types:”, repo:src/test/resources/technology-typed/typed/typed.archicode.yaml “node-types:”, repo:src/test/resources/application-typed/twin/twin-deep.archicode.yaml “manifests-deep/\*\*”

## Suites with no test that can be run alone: they count only as a whole (CG-AE)

- `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, in `.`

## Tests already red before the work, and that no run answers for

- `shouldRunTheCaseTheEditorRunsToo(String)[17]`
- `theGuideIsTheGoldenFile(QuarkusMainLauncher)`

## Put back after an agent that had to change nothing, or was stopped

- L64: `src/doc/examples/domain_plateaus/.runizer/local/try/calm/baseline.architecture.json`, `src/doc/examples/domain_plateaus/.runizer/local/try/calm/timeline.json`, `src/doc/examples/domain_plateaus/.runizer/local/try/calm/to-be.architecture.json`; a copy is in `.runizer/local/waves/20261229-an-architect-who-describes-a-fbcb/saved/L64`

## Also

- L60: 14756 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| P1 | all the tests: 5991 passed, 2 failed | 14 min 29 s | | |
| P2 | one test, to try: 203 passed, 0 failed | 114 s | | |
| L1 | findings | 5 min 7 s | 2,753,458 | 40,349 |
| L2 | cause | 2 min 17 s | 1,383,305 | 18,411 |
| L3 | objective | 3 min 23 s | 604,976 | 28,219 |
| L4 | solution | 109 s | 712,215 | 15,515 |
| L5 | review-analysis | 3 min 14 s | 1,775,682 | 27,866 |
| L6 | objective | 102 s | 592,790 | 17,388 |
| L7 | solution | 56 s | 242,523 | 8,758 |
| L8 | review-analysis | 85 s | 339,142 | 13,270 |
| L9 | roadmap | 91 s | 253,512 | 13,832 |
| L10 | review-roadmap | 2 min 19 s | 911,987 | 21,025 |
| P44 | all the tests: 6022 passed, 2 failed | 9 min 19 s | | |
| L62 | observation | 63 s | 462,785 | 8,276 |
| L63 | review-observation | 102 s | 982,716 | 14,590 |
| L64 | observation | 87 s | 519,507 | 12,172 |
| L65 | review-observation | 81 s | 585,480 | 11,886 |

- [r01](runs/r01/result.md): 170 min 36 s; 66,584,168 tokens read, 588,067 written
- [r02](runs/r02/result.md): 57 min 14 s; 16,823,639 tokens read, 247,034 written
- [r03](runs/r03/result.md): 122 min 56 s; 52,409,265 tokens read, 629,921 written

In all: 405 min 43 s; 147,937,150 tokens read, 1,716,579 written. Cost: 54.634606 $. Limit: 66.00 $.

## To keep the work, or to drop it

To keep it:

    git switch main && git merge --no-edit runizer/20261229-an-architect-who-describes-a-fbcb

To drop it:

    git switch main && git branch -D runizer/20261229-an-architect-who-describes-a-fbcb
