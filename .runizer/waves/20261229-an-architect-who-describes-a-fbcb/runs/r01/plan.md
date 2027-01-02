# An architect who describes a system in ArchiCode must be able to have it…: plan

Run `20261229-an-architect-who-describes-a-fbcb-r01`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Bring the official CALM tool into the build, before the export exists.

  1. Add the devDependency `@finos/calm-cli` at exactly `1.78.1` (no `^` or `~`) to `package.json` and the lock file (`npm install --save-dev --save-exact @finos/calm-cli@1.78.1`). Every other direct pin stays as it is. `ci-build.yaml` and `scripts/changes.mjs` do not change.

  2. Create `CalmExportTest` with a small nested helper `CalmTool(Path index)`: it runs `node <index> validate -a <file> -f pretty`, without `--strict`, and requires exit 0; the message of a failure holds the output of the tool. The default index is `node_modules/@finos/calm-cli/dist/index.js`. An absent index file is an `AssertionError` that says to run `npm ci`. It never skips, in CI or elsewhere.

  3. Test `shouldBeRefusedByTheOfficialToolWhenADocumentIsWrong`: a hand-written CALM 1.4 document (`$schema` `https://calm.finos.org/release/1.4/meta/calm.json`, `nodes`, `relationships`) is accepted, and the same document with the description of one node removed is refused.

  4. Test `shouldFailInCiWhenTheOfficialToolIsMissing`: `CalmTool` with a path that does not exist throws `AssertionError`.

  5. In `ci-workflow.test.js`, a test named exactly `the official CALM tool checks every change that can alter what ArchiCode writes`. It asserts: `package.json` and the lock file name `1.78.1` exactly; `CalmExportTest` runs that path of the tool; the job `Java` runs `./mvnw verify` with its tests, and `pom.xml` runs `npm ci` in that build; `decide` of `scripts/changes.mjs` raises `java` for a pull request that changes a path of each family (`src/main/java`, `src/main/resources`, `src/main/rust`, `pom.xml`, `package.json`, `package-lock.json`, `src/doc/examples`, `src/test/resources`, `src/test/workspaces`, `docs/architecture`, `src/test/java`, `.github/workflows/ci-build.yaml`) and for a push.

  Then run the node suite: it stays green with no expectation changed.
  - makes true K4, K5, K6
  - work: sensitive
  - files: `package.json`, `package-lock.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/javascript/ci-workflow.test.js`
- **T2, done.** Add `archicode export calm [-o, --output=PATH]` (no `--plateau`), for a workspace with no plateau; the plateaus are the next task's.

  Code: `cli/ExportGroup` (`export`) and `cli/ExportCalmCommand`, with no logic; `ArchiCode.java` lists the group. `export/CalmExportService` loads the workspace, builds the whole text, then writes and prints `wrote <folder>`; a failed write is the usual `error:` line. `export/CalmMapper` turns one loaded workspace into one JSON tree with a JSON mapper of its own, not the project's one, which leaves out empty values.

  Document: `$schema` `https://calm.finos.org/release/1.4/meta/calm.json`, `nodes` and `relationships` (lists even when empty), nothing else, UTF-8, line feeds, both lists sorted by `unique-id`, no empty string anywhere.

  Nodes, from both element indexes: `unique-id` `application:<reference>` or `technology:<reference>`; `name` is the name, else the id; `description` is the description, else that same name; `node-type` is the written `type`, else the kind; an empty text counts as missing.

  Links, one CALM relationship each: a child gives `composed-of` (the holder is the container; child reference = parent reference + `.` + child id, never looked up from the object, since equal twins collide); a hosted application gives `deployed-in` (the technology node is the container); a relationship and a `uses` give `connects` from source to destination. Read the keys by kind as `workspace/DanglingReferences` does. The exact CALM shapes are in `node_modules/@finos/calm-cli/dist/calm/release/1.4/meta/core.json`. A relationship holds `unique-id` and `relationship-type` only. Its `unique-id` is `<sort>:` + a compact JSON array, sort being composed-of, deployed-in, relationship or uses: the two node identifiers and, for a relationship, the label (null when absent or empty), the sorted qualifiers and the sorted tags. Keep links in a map by identifier.

  Files: `architecture.json` in the folder `<views.path as written>-calm` beside the workspace file (`views-calm`). `-o` names another folder, relative to the workspace folder or absolute; it is not handed to the load as a folder to leave out. A second run overwrites; no file is deleted.

  Help, written once for the final behaviour: CALM 1.4 is the version aimed at; one `architecture.json`, or one `<plateau>.architecture.json` for each plateau; no file is deleted, so a file of a renamed or removed plateau stays. The first sentence of each help is short; the second sentence of the help of `-o` says that a folder below a `/**` manifests path that is not a views folder is read as manifests.

  Documents: the guide has 8 bytes free under 30720, so shorten the opening paragraph and the introduction of Commands in `guide.md` by about 300 bytes (budget unchanged, `GuideTest` assertions kept), then regenerate `golden.md` (`archicode guide` with the version of line 1 written `@VERSION@`). In the manual, add the bullet `export` to the list of Commands (its text is the first description of the group), a section `[[export-calm]]` with the same facts as the help, and regenerate the command reference (`ARCHICODE_MANUAL_REGENERATE=1 ./mvnw test -Dtest=CommandReferenceTest`). Add a test of `export calm --help` to `HelpIT`. Register every new class, nested ones included, in `reflect-config.json`.

  Model: add ONE element only, a container `export` in the command line (`tags.path`: the `export` package and the two new `cli` files), which imports `workspace` and `resource` and is imported by `commands`. No component `export_calm`: the model has 49 elements and its tests allow 50.

  Tests in `CalmExportTest` (now using `CliHarness`): `shouldGiveEveryElementAndEveryLinkOfTheWorkspace` (seven kinds, a declared type, nestings in both layers, a relationship in each, a `uses`, a hosted application; whole lists of nodes and relationships compared; `CalmTool` accepts the document), `shouldLeaveTheWorkspaceAsItWas` (manifests path `./**`, two exports, `query graph` and the author's bytes unchanged), `shouldWriteTheFilesInTheFolderOfTheOutputOption` (relative and absolute `-o`, nothing in `views-calm`, the help of `-o` warns), `shouldBeListedInTheGuideAndTheManual` (`archicode export calm` in the printed guide and in the manual, guide at most 30720 bytes).
  - makes true K1, K10, K14, K15
  - after T1
  - work: hard
  - files: `src/main/java/io/morin/archicode/cli/ArchiCode.java`, `src/main/java/io/morin/archicode/cli/ExportGroup.java`, `src/main/java/io/morin/archicode/cli/ExportCalmCommand.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/main/resources/guide/guide.md`, `src/test/resources/guide/golden.md`, `src/doc/README.adoc`, `docs/architecture/manifests/archicode.yaml`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/java/io/morin/archicode/it/HelpIT.java`
- **T3, done.** `export calm` writes one architecture for every plateau. `CalmExportService` takes the ids from `WorkspaceFactory.plateauTree(path)`: with no plateau, one load and `architecture.json` as now; else each id, forks included, is loaded with `create(path, null, id)`, so that neither `settings.current` nor a facet removes anything, and goes to `<id>.architecture.json`. All texts are built before the first file is written. A layered load reads `views.path` as `views-<plateau>`: remove that suffix before adding `-calm`, as `PlateauMatrixCommand` does, so that all files are in `views-calm`. An unchanged element or link has the same identifier in every plateau.

  Tests in `CalmExportTest`:

  - `shouldWriteOneArchitectureForEveryPlateau`: a copy of `src/test/resources/brightcart/layered` with a `settings.current` and a facet that removes elements added; `baseline`, `inhouse`, `marketplace` and `saas` each have their file in `views-calm`, with all the elements and links of that plateau (`GetGraphQuery.buildGraph`, plus `uses` and nestings); no other file; `CalmTool` accepts each.

  - `shouldMakeTheSameIdentifiersWhateverElseIsThere`: files and declarations reordered and unrelated elements and links added, and two plateaus: unchanged things keep their identifiers; none is used twice (qualifiers `["a,b"]` against `["a", "b"]`, ids holding `:` or `>`); `label: ""` and no label are one relationship.

  - `shouldNameCalm14InEveryDocumentAndInItsHelp`: `$schema` is `https://calm.finos.org/release/1.4/meta/calm.json` in every file, with and without plateaus, and `export calm --help` says that 1.4 is the version aimed at.
  - makes true K2, K8, K9
  - after T2
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T4, done.** `export calm` says what is missing and what CALM refuses of an actor. Warnings go through the `Warnings` bean, queued once the files are written; a run that only warns exits 0. Each element is told once by layer and reference, whatever the number of plateaus.

  - Elements with no description (an empty text counts): one line `elements with no description, the name is written in its place: <n>`, then one line each `no description: <layer> `\<reference\>\`\`. A missing name alone gives no warning; a link with no label gets no text.

  - An element of type `actor` that is the container of a `composed-of` or a `deployed-in` in a plateau has its kind as `node-type` there (the official tool refuses an actor that holds), with the warning \`\`the type `actor` of \<layer\> `<reference>` is written `<kind>`: CALM lets no actor hold or host\`\`. An actor that holds nothing stays `actor`, with no warning.

  Tests in `CalmExportTest`:

  - `shouldPutTheNameForAMissingDescriptionAndSayIt`: elements with no description (one with a name, one without, one with `description: ""`, one reference in both layers, one in several plateaus) and a relationship with no label: the texts, the count and the lines, a relationship with its two keys only, and no other text or date in the documents.

  - `shouldGiveTheKindToAnActorThatHoldsAndSayIt`: an actor that holds a child, a technology node of type `actor` that hosts an application, an actor that holds nothing; `CalmTool` accepts the document.
  - makes true K7, K13
  - after T3
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T5, done.** `export calm` writes nothing from a workspace it cannot write whole. In `CalmExportService`, on each loaded plateau and before the first file of any plateau is written:

  - an element whose id is the empty text is one `error:` line (`ArchiCodeException`) that names its file (`ElementIndex.sourceByReference`);

  - `DanglingReferences.find` on both layers, then `sentences(problems, null)`, raises `ArchiCodeException` with the sentence of the other outputs. It is needed without plateaus, where the load does not check a `uses` or a hosted application; with plateaus `LayerLoader` already stops at the load.

  Exit 1, no stack trace, no file.

  Tests in `CalmExportTest`:

  - `shouldWriteNothingWhenALinkLeadsNowhere`: a relationship destination, a `uses` and a hosted application towards nothing, without plateaus and in one plateau only of several: the `error:` sentence names it, exit 1, no file.

  - `shouldRefuseAnElementWithAnEmptyId`: an element written `id: ""`: one `error:` line, exit 1, no file.
  - makes true K11, K12
  - after T3
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- **T6, done.** Have the official tool judge what `export calm` writes for every shipped workspace and every hard case, in the test `shouldWriteOnlyWhatTheOfficialToolAccepts` of `CalmExportTest`, and correct the export where the tool reports an error (never by dropping an element or a link). Architectures only; there is no timeline yet.

  Shipped files, each exported from a copy of its whole folder (some manifests paths are beside the file):

  - every `.archicode.yaml` and `*.archicode.yaml` under `src/doc/examples`, `src/test/resources` and `docs/architecture` (the node types examples and `twin-deep` are among the second form);

  - `src/test/workspaces/*.yaml`, given with `-w`;

  - the manual's other workspace files, each alone as `.archicode.yaml` (the selection of `ShippedFilesTest.workspaceFilesUnderAnotherName`);

  - the folder `archicode init` writes.

  The test asserts the list of files it checked. A file that does not load, or that the export refuses (those named `*_dangling`, and any other found), is listed in the test with its `error:` sentence, and the test asserts that sentence and that nothing is written.

  Hard cases, written by the test: no name; no description; an empty text in name, description, type, label, qualifier, tag key and tag value; one reference in both layers; two links between the same ends that differ only by qualifiers, and by tags; an element no link touches; a workspace with no link; one with no element; plateaus that fork with a free horizon such as `2027-Q1`; an `actor` that holds; a `uses` towards nothing (nothing is written).

  `CalmTool` takes one file a call: run the calls in parallel.
  - makes true K3
  - after T4, T5
  - work: other
  - files: `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`
- **T7, done.** Settle what the verification of the whole change refused, and nothing else:

  - the reader of the change refuses it: F4: An unchanged link gets another identifier in a plateau that has a patch when one of its tags has no value. Tried: `a -> b` with `tags: { n: , e: "" }` and `qualifiers: [""]`, plus a plateau `next` whose patches only SET names. `baseline` writes `relationship:["application:a","application:b",null,[""],{"e":"","n":null}]` and `next` writes `...[""],{"e":""}]`: the null tag does not come back from the patch round trip. A CALM rule or timeline that names the link sees one link removed and another added, so C6 and FR10 are not met. `tags: { critical: }` is a form both tools load. Right when such a link has the same unique-id in `baseline` and in a patched plateau, without merging two links of one document, and a test holds a patched plateau with a tag that has no value. (src/main/java/io/morin/archicode/export/CalmMapper.java:193 (tags as loaded), after LayerLoader.applyPatches (src/main/java/io/morin/archicode/workspace/LayerLoader.java:180-237))

  - the reader of the change refuses it: F5: With `views.path: "./"` (or `""`) and `manifests.paths: ["./**"]`, `export calm` writes into a folder `-calm` that is read as manifests. Tried with `./`: the workspace loads and `views generate` runs; after one export, `query graph` fails with \`\`error: `-calm/architecture.json` is not valid: unknown key `$schema` \`\`, and so does every later load, a second export included. `""` gives the same error. D27 covers `.` only (hidden `.-calm`): discovery sees no segment in `./` or an empty path, so `-calm` is neither hidden nor a views folder. C10 is not met for this workspace. Right when, for `.`, `./` and an empty path alike, the workspace loads after two exports with no option. (src/main/java/io/morin/archicode/export/CalmExportService.java:70 (`Path.of(views + "-calm")`); src/main/java/io/morin/archicode/manifest/ManifestDiscovery.java:195)
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `package.json`, `package-lock.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/javascript/ci-workflow.test.js`, `src/main/java/io/morin/archicode/cli/ArchiCode.java`, `src/main/java/io/morin/archicode/cli/ExportGroup.java`, `src/main/java/io/morin/archicode/cli/ExportCalmCommand.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/main/resources/guide/guide.md`, `src/test/resources/guide/golden.md`, `src/doc/README.adoc`, `docs/architecture/manifests/archicode.yaml`, `src/test/java/io/morin/archicode/it/HelpIT.java`, `CLAUDE.md`, `src/main/java/io/morin/archicode/CLAUDE.md`, `src/test/CLAUDE.md`, `src/test/java/io/morin/archicode/doc/ShippedFilesTest.java`
- **T8, done.** Settle what the verification of the whole change refused, and nothing else:

  - the reader of the change refuses it: F7: The fix for F4 makes `archicode diff` silently miss a tag with no value that a plateau adds or removes. Tried: systems `a` and `b`, and a plateau `next` with `{ operator: SET, target: b, field: tags, value: { critical: } }`. `diff --plateau next --fail-on changed` now prints `no difference` and exits 0. The same patch with `critical: "high"` lists `b` as changed and exits 3. Before this change the patch value kept its null, `KernelGraph` passed it on, and `compare` reported `b` as changed, nature `tags` (tried on the kernel: given `{critical: null}` it says changed, given `{}` it says nothing). `KernelGraph` now drops the tag for the comparison as well as for the views, so `diff`, the comparison views and `plateau matrix` no longer see it, and a CI gate passes in silence. The command line also disagrees with the editor now: `kernelTagsOf` (src/main/editor/model/kernel-bridge.js:159) gives the kernel `String(value)`, that is `"null"`, so the editor still shows the change. Nobody asked for this change. D41 does not weigh the editor's way. Right when `diff` lists `b` as changed (tags) on that workspace and exits 3, as the editor does, patched plateaus that hold such a tag are still drawn, and a test holds it. For instance, give the kernel the text the editor gives it, and have the match of a link with its declaration follow. (src/main/java/io/morin/archicode/viewpoint/kernel/KernelGraph.java:106-124 (used at lines 91 and 99, also for the comparison))
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `package.json`, `package-lock.json`, `src/test/java/io/morin/archicode/cli/CalmExportTest.java`, `src/test/javascript/ci-workflow.test.js`, `src/main/java/io/morin/archicode/cli/ArchiCode.java`, `src/main/java/io/morin/archicode/cli/ExportGroup.java`, `src/main/java/io/morin/archicode/cli/ExportCalmCommand.java`, `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/export/CalmMapper.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/main/resources/guide/guide.md`, `src/test/resources/guide/golden.md`, `src/doc/README.adoc`, `docs/architecture/manifests/archicode.yaml`, `src/test/java/io/morin/archicode/it/HelpIT.java`, `CLAUDE.md`, `src/main/java/io/morin/archicode/CLAUDE.md`, `src/main/java/io/morin/archicode/viewpoint/kernel/KernelGraph.java`, `src/main/java/io/morin/archicode/viewpoint/kernel/KernelViewpointFactory.java`, `src/main/java/io/morin/archicode/workspace/LayerLoader.java`, `src/test/CLAUDE.md`, `src/test/java/io/morin/archicode/cli/LayeredPlateauTest.java`, `src/test/java/io/morin/archicode/doc/ShippedFilesTest.java`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/GuideTest.java › itIsUnderItsBudget`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › twoRunsGiveTheSameBytesAndTheyAreTheGoldenFile`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › everyCommandAndEveryOptionIsInTheGuide`
- `src/test/java/io/morin/archicode/cli/GuideTest.java › theHandWrittenPartNamesQueryImpactItsOptionsAndTheContainmentRule`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theBlockOfTheManualIsTheUsageOfEveryCommand`
- `src/test/java/io/morin/archicode/doc/CommandReferenceTest.java › theListOfTheCommandsNamesTheCommandsOfTheFirstLevelWithTheirDescriptions`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java › everyClassOfTheModelIsRegisteredForReflection`
- `src/test/java/io/morin/archicode/doc/ArchitectureModelTest.java › shouldLoadBetween35And50ElementsWhoseRelationshipsLeadToAnElement`
- `src/test/javascript/architecture-model.test.js › the model of ArchiCode opens in the editor with no problem and no console error`
- `src/test/javascript/architecture/impact-questions.json`
- `src/test/javascript/editor-build/editor-assets.test.js › package-lock.json holds one copy of @codemirror/state and of @codemirror/view, none nested`
- `src/test/javascript/editor-build/editor-assets.test.js › the seven build inputs are pinned exactly in package.json`
- `src/test/javascript/ci-workflow.test.js › every job that runs mvnw fetches the Maven wrapper first`
- `src/test/java/io/morin/archicode/doc/ShippedFilesTest.java › shouldLoadEveryWorkspaceTheRepositoryShipsOnEveryPlateau`
- `src/test/resources/shipped-files/exceptions.json`
