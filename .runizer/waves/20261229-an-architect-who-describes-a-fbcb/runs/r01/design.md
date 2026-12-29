# An architect who describes a system in ArchiCode must be able to have it…: design

Run `20261229-an-architect-who-describes-a-fbcb-r01`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

\*\*Why.\*\* ArchiCode writes nothing in CALM (U1). `archicode export calm [-o=PATH]` is added.

\*\*Components.\*\* `cli/ExportGroup` + `cli/ExportCalmCommand` -\> `export/CalmExportService` -\> `WorkspaceFactory` and `DanglingReferences` (as they are), then `export/CalmMapper`. `ArchiCode.java` lists `ExportGroup`.

\*\*Service, in order.\*\*

1. `plateauTree(path)` gives the ids, or one load with no id when there are no plateaus. Each is loaded with `create(path, null, id)`, so `settings.current` and facets remove nothing.

2. On each loaded plateau: an element with an empty id is one `error:` line with its file. Then `DanglingReferences.find` on both layers, with `sentences(problems, null)`, raises `ArchiCodeException`. This is needed without plateaus, where the load does not check; with them `LayerLoader` already stops.

3. Every text is built. Only after the last plateau is loaded and checked is the folder created and written. Then the warnings are queued and `wrote <folder>` is printed.

\*\*Mapper.\*\*

- Nodes come from the two element indexes, as in `query graph`. The reference is the index key, the identifier `application:<reference>` or `technology:<reference>`.

- `name` is the name, else the id. `description` is the description, else that name. `node-type` is the written type, else the kind. An empty text counts as missing.

- Links, each one CALM relationship: each child in an element's `elements` gives `composed-of` (child reference = parent reference + `.` + child id, never looked up from the object, since equal twins collide). Each hosted application gives `deployed-in`. Each relationship and each `uses` gives `connects`. Keys are read by kind as `DanglingReferences` does.

- Links are kept in a map by identifier (D23), so an identifier cannot appear twice.

- An `actor` that is the container of a `composed-of` or `deployed-in` takes its kind.

- The elements without description and the actors are collected over all plateaus, each once.

\*\*Data.\*\* JSON, UTF-8, with `$schema` `https://calm.finos.org/release/1.4/meta/calm.json`, `nodes` and `relationships` (lists even when empty), and nothing else. Files: `architecture.json`, or `<plateau>.architecture.json` (plateau ids are `[a-z0-9_-]`). Folder: `views.path` + `-calm` beside the workspace file; for a layered load the `-<plateau>` suffix is removed first, as `PlateauMatrixCommand` does. `-o` resolves against the workspace folder. A second run overwrites. A failed write is the usual `error:` line and exit 1; the files are then to be written again.

\*\*Tool and CI.\*\* `@finos/calm-cli` 1.78.1 (Apache-2.0) goes into devDependencies and `package-lock.json` (D25). `CalmExportTest` holds a small helper, `CalmTool(Path index)`, that runs `node <index> validate -a <file> -f pretty` without `--strict` and requires exit 0. It takes one file a call, so the test runs the calls in parallel. The time of a call was not measured. The tool needs no network (E41).

\*\*Shipped files the test walks\*\*, each on a copy:

- every `.archicode.yaml` and `*.archicode.yaml` under `src/doc/examples`, `src/test/resources` and `docs/architecture`;

- `src/test/workspaces/*.yaml` with `-w`;

- the manual's other workspace files, each alone as `.archicode.yaml`, as `ShippedFilesTest` does;

- the folder `archicode init` writes.

The list is asserted. A file the export refuses (the two `*_dangling` ones, and any other the run finds) is listed with its `error:` sentence.

\*\*Also.\*\*

- `guide/guide.md`: shorten the opening paragraph and the introduction of Commands by about 300 bytes (8 are free). The new entries take about 200. The help's first sentences and the `-o` first sentence are short; the warning about `/**` is its second sentence.

- Regenerate `golden.md` and the command reference. In the manual, add `export` to the list of Commands and a section `[[export-calm]]`.

- Add `export calm --help` to `HelpIT`; every new class to `reflect-config.json`; a section to the Java `CLAUDE.md`.

- Model: a container `export` (imports `workspace` and `resource`, imported by `commands`) and a component `export_calm`. It imports neither `manifest` nor `rendering`, so the impact questions keep their answers.

\*\*There and back.\*\* Nothing to migrate; reverting the commit removes the command and the tool. Good: the model is described once. Bad: a heavier `npm ci`, and after a release the identifiers are something others rely on.

## How each check is answered

- **K1.** Nodes come from both indexes and links from the four sources (children, hosted applications, relationships, `uses`), with the holder or the source first. The test compares the whole lists with the expected ones for a small workspace with the seven kinds and a declared type.
- **K2.** Every id of the tree is loaded by name, so `settings.current` is not read and no facet is applied. Each goes to `views-calm/<id>.architecture.json`. The test compares each file with `GetGraphQuery.buildGraph` of that plateau, plus its `uses` and nestings, and lists the folder.
- **K3.** By construction: identifiers are disjoint between layers and sorts and kept once, no string is empty, both lists are always written, and an `actor` container takes its kind. The test walks the listed shipped files and writes the hard cases, asserts the list, and has the tool judge every document. The `uses` towards nothing is asserted to write nothing. Architectures only.
- **K4.** The same `CalmTool` call is given a document whose node has no description, and the test expects it to fail on a non-zero exit.
- **K5.** `CalmTool` fails with an assertion when its index file is absent and has no skip, whatever the environment. The test gives it a path that does not exist and expects the `AssertionError`.
- **K6.** The node test reads that package.json and the lock name `1.78.1` exactly, that `CalmExportTest` runs that path, that the job Java runs `./mvnw verify` with tests and its Maven build runs `npm ci`, and that `scripts/changes.mjs` raises `java` for a path of each family and everything on a push. The existing rules already do.
- **K7.** Name and description follow the fallback, the collected set is by layer and reference over all plateaus, and a relationship has no text field (D24). The test asserts each node's texts, the warning lines, and that a relationship has two keys only.
- **K8.** Identifiers come from layer and reference, or from sort, ends, label, sorted qualifiers and sorted tags, encoded as JSON, so `["a,b"]` differs from `["a","b"]`. An empty label is null and the map keeps one. Output is sorted. The test compares two permuted and enlarged workspaces, and two plateaus.
- **K9.** `$schema` is one constant used by every document. The description of `export calm` says that CALM 1.4 is the version aimed at. The test reads both, with and without plateaus.
- **K10.** `views-calm` begins with the views name and a dash, so the recursive walk of `./**` leaves it out, and the export writes only there. The test runs it twice and compares `query graph` and the bytes of the author's files.
- **K11.** `LayerLoader` stops a layered load, and `DanglingReferences.find` stops a plain one, before the first file is written. The test runs the three sorts, without plateaus and in one plateau of several.
- **K12.** The service looks at each element's id before mapping and raises one `ArchiCodeException` for the first empty one, before any write.
- **K13.** The mapper knows the containers once the links are made. An `actor` among them gets `getKind()` and is collected for a warning; any other `actor` keeps its type.
- **K14.** `-o` replaces the default folder and is resolved against the folder of the workspace file; an absolute path stays. The second sentence of its help says that a folder below a `/**` path that is not a views folder is read as manifests.
- **K15.** The guide lists commands from the Picocli tree and the manual's reference is regenerated; `guide.md` is shortened. The test looks for `archicode export calm` in the printed guide and in README.adoc, and measures the printed guide against 30720 bytes.

## Chosen, not confirmed

- **D22.** cli/ExportGroup and cli/ExportCalmCommand hold no logic. export/CalmExportService loads every plateau, checks, builds every text, then writes. export/CalmMapper turns one loaded workspace into one JSON tree with a JSON mapper of its own
  - from D12, D13
  - set aside: the logic in the command
  - set aside: new classes mirroring CALM, written by the project's JSON mapper, which leaves out empty values
- **D23.** The identifier of a link is `<sort>:` followed by a compact JSON array. The sort is the one of ArchiCode: composed-of, deployed-in, relationship or uses. The array holds the two node identifiers and, for a relationship, the label (null when absent or empty), the sorted qualifiers and the sorted tags
  - from D7, D16, FR10, C6
  - set aside: a hash
  - set aside: texts joined with separators, which ids holding `:` or `>` can confuse
  - set aside: the CALM sort as the prefix, which gives a `uses` and a bare relationship between the same ends one identifier
- **D24.** In this run a CALM relationship holds its unique-id and relationship-type only. A label is inside the identifier and is not written as a description
  - from X7, FR6
  - set aside: the label as the description of the relationship, which is r03's
- **D25.** The tool is the devDependency `@finos/calm-cli` at exactly `1.78.1` in package.json and the lock file, installed by the `npm ci` of every build. ci-build.yaml does not change. It costs up to 263 MB more on each install; `hasInstallScript` was not found in the lock file of the trial install
  - from D10, FR12, E26, E42, E43
  - set aside: a package folder of its own, installed by a new step of the job Java: lighter for the other builds, but a second lock file and a tool that a local build does not have
  - set aside: `npx` at the time of the test, whose dependencies are not locked
- **D26.** The test that runs the tool never skips: where the tool is missing it fails, in CI and elsewhere, and says to run `npm ci`
  - from FR12, D25
  - set aside: skipping outside CI as HyphenIdViewsTest does for PlantUML, whose jar the build does not install: here a skip would only hide a broken install
- **D27.** The default folder is views.path as written followed by `-calm`, as a plateau's folder is named, so that the discovery of manifests leaves it out, `views.path: .` included (it gives the hidden folder `.-calm`)
  - from D14, D11, E45
  - set aside: a path normalised before `-calm` is added, which for `.` gives a folder read as manifests
- **D28.** The export deletes no file: a file left by an earlier run under another name (a plateau since renamed or removed) stays, and the help and the manual say so
  - from FR2
  - set aside: emptying the folder first, which can remove files that are not ours when -o names the folder
- **D29.** The folder of -o is not handed to the load as a folder to leave out, unlike `views generate`: the export reads the workspace as the other commands do
  - from FR11, D15
  - set aside: leaving it out of the discovery, where `-o manifests/orders` would drop the manifests of that folder from the documents without a word
- **D30.** The warnings are `elements with no description, the name is written in its place: <n>`, then `no description: <layer> `\<reference\>\`\`, and `the type `actor` of <layer> `\<reference\>` is written `\<kind\>`: CALM lets no actor hold or host`. They are queued once the files are written
  - from D6, D19, FR5, FR6
  - set aside: a warning told for each plateau
- **D31.** Nodes and relationships are sorted by unique-id and lines end with a line feed, so that one workspace gives the same bytes on each run
  - from C6
  - set aside: the order of the files

## Ways set aside

- The tool in a package folder of its own, installed by a step of the job Java only
  - The project keeps its tools in the root package.json, and a local run of the tests would not have the tool. It remains the way back if the weight of each install becomes a problem.
- Validating in Java against the CALM 1.4 schema, without the tool
  - The need names the official tool, and several of its errors (duplicate ids, empty strings, actor containers) come from its own rules, not from the schema.
- One run of the tool for all the documents
  - `validate` takes one architecture file a call.
- Building the documents from the JSON of `query graph`
  - It does not give the kind of a top-level element and leaves out empty values.

## Chosen while coding, not confirmed

- **D32.** The `name` of the lock file is put back to `archicode`, by hand
  - by T1
  - from E47
  - set aside: keeping the name of this clone's folder
  - set aside: adding a `name` to package.json, which nobody asked for
- **D33.** In the identifier of a relationship the qualifiers are a JSON array in sorted order and the tags a JSON object with its keys in sorted order, both written even when empty: `relationship:["application:a","application:b",null,[],{}]`
  - by T2
  - from D23, FR10
  - set aside: the tags as an array of key and value pairs
  - set aside: leaving out the empty parts
- **D34.** The help of `-o` and the manual also name a folder listed in `settings.manifests.paths` as one that is read as manifests, not only a folder below a `/**` path
  - by T2
  - from E49, F1, FR11
  - set aside: naming only a folder below a `/**` path, as the task words it
- **D35.** To keep the guide within its budget, the first sentences of the help are `Write the workspace as CALM architectures.` and `The folder to write in (default: views-calm).`; the rest of what they said is in the following sentences
  - by T2
  - from D21, E48, FR13
  - set aside: raising the budget
  - set aside: cutting conventions out of `guide.md`
- **D36.** The warning lines of `export calm` have a fixed order: the count, then the elements with no description in the order of their node identifiers (`application` before `technology`), then the actor lines in that same order, whatever the plateau an element was first seen in
  - by T4
  - from D30, D31, FR6
  - set aside: the order in which the plateaus and their elements are read
- **D37.** The line for an empty id is \`\`an element of the \<layer\> layer has an empty `id`, in `<file>`: write one\`\`. The file is left out when it is not known. Only the first such element is told: application before technology, then by reference
  - by T5
  - from FR8, D20, E50, F3
  - set aside: keeping the files of a layered workspace in `LayerLoader`, which is not in the task
  - set aside: one line for each element with an empty id
  - set aside: naming the holder or the plateau when no file is known
- **D38.** Each distinct document text is given to the official tool once, under the first workspace and file that wrote it, and the calls run in parallel on the common pool
  - by T6
  - from T6, K3
  - set aside: one call for each file written, which judges the same text again
  - set aside: one new thread for each call, which starts every Node process at once
- **D39.** The test takes the manual's other workspace files from `ShippedFilesTest.workspaceFilesUnderAnotherName`, so that class and method are now public
  - by T6
  - from T6
  - set aside: writing the same selection a second time in `CalmExportTest`
- **D40.** F4 is mended where the tag is lost: the mapper that writes a plateau for its patches keeps every entry of a map, a null one included. So every command reads the same links in a patched plateau, and `CalmMapper` and the identifiers do not change
  - by T7
  - from E51, FR10, C6, FR1
  - set aside: leaving a tag with no value out of the identifier, which merges two links of the baseline document
  - set aside: keeping the tag for the load of the export only, so that the export and `query graph` would read different links
- **D41.** The view kernel is not given a tag with no value. Patched plateaus are still drawn, and a workspace with no patch that holds such a tag, which ended with `invalid input`, is now drawn too. The kernel cannot see the tag, so a comparison cannot tell it is added or removed
  - by T7
  - from E52, D40
  - set aside: giving it as it is, which stops drawing a patched plateau that was drawn
  - set aside: giving it as an empty text, which the match of a drawn link with its declaration would also have to follow
- **D42.** A `views.path` that names the folder of the workspace file itself (`.`, `./`, empty, anything that normalises to nothing) is taken as `.` for the default folder, which is the hidden `.-calm`; any other path is used as written
  - by T7
  - from D27, C10
  - set aside: normalising every views path before `-calm` is added
  - set aside: refusing such a `views.path`
- **D43.** The view kernel is given every tag with no value as the text `null`, `rendering-*` tags included, and a link is matched with its declaration on the same texts. This replaces D41. One effect: `rendering-stereotypes:` with no value draws the stereotype `null`, as the editor's input to the kernel gives it (read in the code, the drawing not looked at)
  - by T8
  - from E53, E54, F7
  - set aside: leaving the tag out (D41), which hides it from `diff`
  - set aside: an empty text, which the editor does not give
  - set aside: leaving out only the `rendering-*` tags with no value, which would draw otherwise than the editor
- **D44.** `rendering-shape` with no value chooses no shape: the box takes the shape of its type, else of its kind
  - by T8
  - from E55, D43
  - set aside: refusing it with an `error:` line, where a patched plateau was drawn

## Facts

- **E41.** Validating a 1.4 document with the official tool 1.78.1 made no connection, name lookup or fetch that a preload in its process could record. The document had ids with spaces and quotes, names made of a space and placeholder-like texts, and had warnings and no error. The network itself was not cut
  - command:node -r ./.runizer/local/try/net-trace.cjs ./.runizer/local/try/calm/node\_modules/@finos/cal… “NET trace ended”, command:node -r ./.runizer/local/try/net-trace.cjs ./.runizer/local/try/calm/node\_modules/@finos/cal… “- Errors: no (0)”
- **E42.** Installed alone, the tool 1.78.1 is 155 packages and 263 MB
  - command:npm install --prefix ./.runizer/local/try/calm --no-audit --no-fund @finos/calm-cli@1.78.1 “added 155 packages”, command:du -sh ./.runizer/local/try/calm/node\_modules “263M”
- **E43.** A change to package.json or to the lock file already makes a pull request run the job Java, whose Maven build installs the npm dependencies
  - repo:scripts/changes.mjs “reason: 'npm ci in Page and E2E, and in the Maven build of the page (Java, and the jar E2E runs)'”
- **E44.** The repository also ships workspace files under src/test/workspaces, given to the command line with -w, and some of them hold a reference towards nothing
  - repo:src/test/workspaces/case\_graph\_deployments\_dangling.yaml “- "sol.sys\_missing"”, repo:src/test/java/io/morin/archicode/cli/CaseATest.java “renderWithPlantuml(Path.of("src/test/workspaces/case\_a.yaml"));”
- **E45.** The folder of a plateau's views is named by adding a text to views.path as written
  - repo:src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java “withViewsPath(workspace, workspace.getSettings().getViews().getPath() + "-" + id),”
- **E46.** In the merged lock file the CALM tool shares the project's `playwright-core` 1.64.1: it asks for ^1.56.0 and no second copy is installed. Its `elkjs` 0.12 sits in nested folders, and the root `elkjs` stays 0.9.3
  - by T1
  - repo:package-lock.json “"playwright-core": "^1.56.0",”, command:node -e "(compares the packages of `git show HEAD:package-lock.json` with those of package-l… “"gone":\[\],"ver":\[\]”
- **E47.** `package.json` has no name, so `npm install` renamed the lock file's `name` after the folder of this clone (`archi`)
  - by T1
  - command:git diff -U0 --output=.runizer/local/try/lock.diff -- package-lock.json “+  "name": "archi",”
- **E48.** The guide of 0.29.0-SNAPSHOT with `export calm` in it is 30689 bytes, 31 under the budget of 30720: the golden file is 30683 bytes and holds `@VERSION@`, 6 bytes shorter than the version
  - by T2
  - command:wc -c src/test/resources/guide/golden.md “30683 src/test/resources/guide/golden.md”, repo:pom.xml “\<version\>0.29.0-SNAPSHOT\</version\>”, repo:src/test/java/io/morin/archicode/cli/GuideTest.java “static final int BUDGET = 30 \* 1024;”
- **E49.** After `export calm -o manifests`, where `manifests` is the default manifests folder and no path ends in `/**`, the next load fails on the file just written
  - by T2
  - command:java -jar target/quarkus-app/quarkus-run.jar query graph -w .runizer/local/try/ws-listed/.ar… “error: `manifests/architecture.json` is not valid: unknown key `$schema`”
- **E50.** `sourceByReference` holds no file for an element of a workspace with plateaus or for one written in `.archicode.yaml`
  - by T5
  - repo:src/main/java/io/morin/archicode/workspace/ElementIndex.java “An element of \{@code .archicode.yaml\} has none.”, repo:src/main/java/io/morin/archicode/workspace/LayerLoader.java “the patches rebuild the graph and lose it”
- **E51.** Before this task, a plateau with a patch lost a tag with no value: the elements are written for the view kernel and read back without it, so two links that differed only by it became one, in `query graph` as in the export
  - by T7
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/tags/.archicode.yaml quer… “"relationships":\[\{"source":"a","layer":"application","relationship":\{"destination":"b","qualifiers":\[""\]\}\}\]”
- **E52.** The view kernel refuses a tag with no value. A workspace with no patch that holds one was already not drawn, and with only the round trip mended a patched plateau that declares one was no longer drawn either
  - by T7
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/tags/.archicode.yaml view… “error: invalid input: invalid type: null, expected a string at line 1 column 243”, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/tags/.archicode.yaml view… “error: invalid input: invalid type: null, expected a string at line 1 column 405”
- **E53.** The editor gives the kernel a tag with no value as the text `null`
  - by T8
  - repo:src/main/editor/model/kernel-bridge.js “setOwnKey(out, key, String(tags\[key\]));”
- **E54.** Before this task, `diff --fail-on changed` found nothing and exited 0 for a plateau that adds or removes a tag with no value, on an element or on a link
  - by T8
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false … “expected: \<3\> but was: \<0\>”
- **E55.** Before this task, since the patches keep a tag with no value, `views generate` on a plateau with a patch ended in a stack trace for `rendering-shape:` with no value
  - by T8
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false … “Cannot invoke "String.toUpperCase(java.util.Locale)" because the return value of "java.util.Map.getOrDefault(Object, Object)" is null”

## Architecture

Written in `docs/architecture/manifests/archicode.yaml`, in the project.
