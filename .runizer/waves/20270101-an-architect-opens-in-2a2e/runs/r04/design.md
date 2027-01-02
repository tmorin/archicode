# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r04`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

COMPONENTS (paths under src/main/java/io/morin/archicode/).

- `cli/ImportCalmCommand`: parameter `<file>`, new option `--url-to-local-file-mapping <json>` (a Path), help that says how a timeline is imported. It calls `importer/CalmImportService`.

- `importer/CalmReader`: parses the file once. An object with no `nodes` list and with `moments` is a timeline; any other is read as today. A moment's architecture is read by the same code, which then accepts no node.

- `importer/CalmTimelineReader` (new): the moments as a tree from the root (no predecessor at all: the chain of the array), the mapping (read only for a timeline, D69), each architecture from the folder of the timeline or, for a name with `://`, from the mapped path, relative to the folder of the mapping (D68). No network. All FR14 refusals are `error:` lines naming the file, moment or URL, thrown before anything is written; an invalid path is caught.

- `importer/CalmImportMapper`: split into placement (hosts, nesting, ids, kind) and content (tags, links, shells) so that both are shared; `map(architecture)` gives the same bytes as today. `importer/CalmTimelineMapper` (new): places every moment (D73), refuses a move (another layer or holder) or a return (a node a moment lacks that a moment below it has again, while one above had it), gives ids and kinds (D74), then records (D71), `calm.imported` (D72), plateaus (D75), warnings (D78), and the D70 count. A node that two sibling moments add at one place is declared in each.

- `export/CalmExportService`, `CalmMapper`, `CalmOverlay`, `CalmTags`, and `export/CalmMoments` (new: reads the records, builds the timeline).

- `resource/plateau/PlateauTree` gives the horizon warning of one plateau by its id; `Warnings` gets `withdraw(sentence)` (D76).

DATA. Workspace: `manifests/<layer>/<reference>.yaml` for `baseline`; `manifests/plateaus/<p>.yaml` (kind plateau: `id`, `name`, `horizon` = the text of `valid-from`, `override`, `patches`), written for `baseline` too so that a timeline of one moment has plateaus; `manifests/plateaus/<p>/<layer>/<reference>.yaml` for the elements a plateau adds. Plateau ids (D62): `ImportIds` slug, `plateau_<position>` with no letter or digit, `baseline` taken first. The first node of `baseline` holds the records, and no patch changes them; if its other tags change, the SET repeats them. The 3 MiB check of today covers plateau manifests, so a very large timeline is refused. Workspaces imported from an architecture keep their format.

EXPORT. The baseline is loaded first. If one of its elements has `calm.moment.baseline` with `moment`: the tags `calm.moment.<plateau of the tree>` are read (no longer metadata); all records and `calm.imported` are taken from that load and decoded before anything is written; every plateau is overlaid, one with no element too, as `CalmOverlay.apply(architecture, kept, moment, notPutBack)`, where `moment` gives the record (`document`, `absent`, `members`, `unheld`) and the `calm.imported` part of that plateau in place of the ones found on the nodes. The timeline: when every plateau has a record, moments in `position` order, each from its `values`, then the model: `unique-id` = kept or plateau id; `node-type` `moment`; `name` = the plateau's, else kept, else the id (never one listed as absent); `description` = kept, else the name unless absent; `details.detailed-architecture` = the kept URL, else `<plateau>.architecture.json`; a date horizon is `valid-from`, another one is `metadata.horizon` unless it equals the kept `valid-from`; `predecessor`, only if one was kept, = the moment `unique-id` of the overridden plateau. Then the timeline keys and the 1.4 timeline `$schema`. Such plateaus are not told as lacking a description, nor as undated when the horizon is the kept one. A plateau with no record (an edit: r06) keeps today's rules. The record `.archicode-calm.json` is unchanged and covers every file.

ALSO: `reflect-config.json` for the new classes; `src/main/resources/guide/guide.md` (shorten other words) and `src/test/resources/guide/golden.md`; `src/doc/README.adoc` (`[[import-calm]]`, `[[export-calm]]`, command reference); `src/main/java/io/morin/archicode/CLAUDE.md`; the importer description of the architecture document. Tests: the `{"moments": []}` case now expects `has no moment`. Several of these files are outside the list of the run's line. Nothing that cannot be undone.

NOT MEASURED: no timeline import exists, so the whole round trip is untried; only hand-written plateaus were loaded, compared and exported (E55, E57).

## How each check is answered

- **K26.** A plateau for each moment, overriding its predecessor or the moment before it; the root is `baseline`; name and horizon from the moment. Patches make each plateau's contents equal to its moment's (D75). One id and kind for the whole timeline, and holders that a reordered list does not move (D73, D74).
- **K27.** Records on the first node of `baseline`, read from the baseline load, give every moment and architecture their values even where that node is gone; `position` gives the order, `predecessor` is written only if it was there; a moment with no node is overlaid from its record (`unheld`, `absent`). The record file lets the second export write the same bytes.
- **K28.** A URL stays in the kept `details`; a path is replaced by `<plateau>.architecture.json`, and each architecture is written under that name beside the timeline. The mapping is read from its own folder. The official tool does not fetch the URL (E32).
- **K29.** Moment and whole-document values are only on one element, identical in all plateaus; `calm.imported` is identical on all; relationships are walked by `unique-id` and object keys in tags are sorted, so a reordering changes no tag. Only the described node (`description`) and the source of the new link (`relationships`) get a patch that `diff` counts, and the added node is new.
- **K30.** The lines of D78, counted by `unique-id` over all moments; the `diff` line compares the `document` values of the architectures and is printed only when two differ.
- **K31.** No line about missing descriptions or undated horizons for plateaus with a record; the horizon warning of the imported dates is withdrawn (D76); elements carry `calm.absent` and `calm.node-type` as today, so no element line appears; the overlay reads only the part of its own plateau, so nothing is said to be gone.
- **K32.** Every refusal is raised before `ImportFiles.commit`. Ids and plateau ids are slugs, so `../../x` gives `x` and every written path is below the output; a file reference is only read. The export builds all texts before writing, so a broken tag of a later moment, on an element or in a record, writes nothing.
- **K33.** The imported files are in no entry of `.archicode-calm.json`, so today's rule for an imported workspace refuses each of them.
- **K34.** Layer and holder of each node are compared across moments, and presence along each chain; the first fault is one `error:` line naming the node, before anything is written. Two alternatives with one node at one place give equal placements.
- **K35.** The host is dropped from the hosts in that moment, so no `node` is at a top; its `deployed-in` goes whole into `calm.unheld` on it, which the export writes back with no line; the import prints the D63 line.
- **K36.** `[[import-calm]]` gets the timeline command with the mapping option, the lines of D78, the refusals (with the `baseline` with no node and the node that moves or comes back, including a hosting that changes a layer), and loses the sentence that a timeline is not imported.
- **K37.** Neither `ManifestKind.java` nor `node-kinds.json` is touched: plateaus and patches exist already.

## Chosen, not confirmed

- **D71.** Contract of the moment tags. The first node of the `baseline` architecture holds one tag `calm.moment.<plateau>` for each plateau, coded as any `calm.` value: `{"document", "absent", "members"` (as `calm.moment.baseline` today, for that moment's architecture), `"unheld"` (the relationships of an architecture with no node), `"moment": {"position": place in the array from 0, "values": {…}, "absent": [which of name, description, node-type it lacked]}`, and on `baseline` only `"timeline"`: its keys but `moments` and `$schema`\}. Empty parts are left out, `moment` never. `values` holds every key of the moment that the model does not give back: `unique-id` if not the plateau id; `name` if not a non-empty text; `node-type` if not `moment`; `description`; `valid-from` if not a date written yyyy-mm-dd; `predecessor` if written; `details` without `detailed-architecture` unless that is a URL; all other keys. A workspace is imported from a timeline when `calm.moment.baseline` has `moment`.
  - from C4, FR19, D10, D62, D68
  - set aside: each moment's record on a node of its own architecture: `diff` would name it changed, and a moment may have no node
  - set aside: a file beside the workspace: the need keeps this in tags
  - set aside: the whole moment object kept: a name or a date edited in the plateau would not show
- **D72.** In a timeline, `calm.imported` is `{"moments": {"<plateau>": <the object of today>}}`, the same text on every element of every plateau. The export reads the part of the plateau it writes. Its size grows with elements times moments.
  - from C8, C15, D10
  - set aside: one union over all moments: the export of a moment would warn that a relationship of another moment is gone
  - set aside: each moment's own object on its elements: `diff` would name every element changed
- **D73.** Each moment is placed as an architecture alone (hosts, nesting, layer), with D63: a host held by nothing is dropped from the hosts and the moment placed again, until none is left. Relationships are walked in the order of their `unique-id`, and a holder a node had in an earlier moment of the chain is applied before any other. Two moments that give one node another layer or another holder are a move. So a later moment that adds or removes the hosting that puts a tree in the technology layer is refused until r05, although no `composed-of` changed.
  - from D63, D64, FR11, FR13, E58
  - set aside: one placement over the union of all moments: a node that becomes of the other layer would be imported with no line, against K34
  - set aside: placing in the order of the document: a reordered list would give another holder, or another shell, and so a move or a change the architectures do not have
- **D74.** Id, reference and kind are given once for the whole timeline. Ids are assigned over all nodes by holder and layer, in the order of first appearance (moments from the root down, nodes in document order). A root of the application layer is a `person` only if it is an actor with no member in every moment that has it, else a `system`. An actor that holds or hosts in any moment keeps `calm.node-type` in each moment where it is an actor.
  - from FR11, C2, C15
  - set aside: ids and kinds for each moment: a node added beside would change a suffix, and a patch cannot change a kind
- **D75.** Each plateau but `baseline` is the difference between the manifest contents of its moment and of the moment it overrides: REMOVE of each removed element whose holder stays (`layer: technology` when so), then for each element in both a SET of each of `name`, `description`, `type`, `tags`, `relationships`, `applications` that differs, or a REMOVE of that field when it is gone; new elements are manifests with `header.plateau`. In a timeline only, the keys of the objects in a tag value are sorted, so that a reordered object is no change. A number written another way (1.5, 1.50) is a change.
  - from D11, C15, E55
  - set aside: each plateau a whole copy: D11 rules it out
  - set aside: MERGE of the changed tags: D11 says SET of the whole map
- **D76.** `export calm` takes back the horizon warning of a plateau when its horizon and that of the plateau it overrides are the imported `valid-from` of their moments. The other commands still print it.
  - from C8, D62, E56, E57
  - set aside: leaving the horizon out when it is earlier: against D62
  - set aside: leaving the warning: an unchanged import of a valid timeline would export with one
- **D77.** A timeline whose `baseline` architecture has no node is always refused: every timeline has values to keep (the record of each moment, the workspace id).
  - from FR14, D10
  - set aside: looking for a timeline with nothing to keep: none exists, since D10 writes the tags always
- **D78.** Warnings of a timeline import, each only for a count above zero. The architecture lines of today, each node and relationship counted once by `unique-id`, the holders of a key being also the timeline, each moment and each architecture file (once). New: `descriptions of moments kept only in tags: N`; \`\` `current-moment` kept only in tags: 1 \`\`; \`\` `decision-status` kept only in tags: N \`\`; \`\` `decision-reason` kept only in tags: N \`\`; \`\` `deployed-in` relationships written only in tags, their host being held by nothing: N \`\` (not counted again as written only in tags); \`\` `diff` shows no change of the flows, controls, adrs and metadata of a whole architecture: they differ between the moments \`\`; \`\` the architecture `<path>` of the moment `<id>` is written as `<plateau>.architecture.json` by an export \`\` (a path that is not already that name); \`\` the id of the CALM moment `<id>` is written as \<plateau\> \`\` (more than case). `adrs`, `metadata`, `details`, `controls` and unknown keys of moments fall under today's key lines.
  - from FR15, FR16, FR17, D63, D66, D67
  - set aside: one line for all that a timeline keeps: it would name no sort
- **D79.** The parameter of `import calm` is `<file>`, as D1 writes it. The line that `shouldListImportCalmInTheGuideAndTheManual` looks for in the guide changes with it, and the test still proves that the command is listed.
  - from D1, NFR1
  - set aside: keeping `<architecture>`: a timeline would be given as an architecture

## Ways set aside

- a new manifest key or kind to hold moment values
  - the need adds no kind of thing and keeps these values in tags
- one whole set of manifests for each plateau
  - a reference cannot be declared again over the plateau that holds it (E26), and D11 asks for patches
- writing `settings.current` from `current-moment`
  - the export would tell a setting left out, on an unchanged import
- building the timeline of the export from the plateaus alone and merging tags into it by plateau name
  - order, predecessors and absent keys are not in the plateaus (E20)

## Chosen while coding, not confirmed

- **D80.** The new `CalmPlacement` holds the ends, hosts, nesting, hosting, ids, references, kinds and the CALM keys both classes read. `CalmImportMapper.map` calls it, then a package method `write(model, ends, placement, workspaceId)` for the content. No parameter or setter is added yet for D73 and D74.
  - by T1
  - from T1, D73, D74
  - set aside: one mutable object per node for both its place and its tags
  - set aside: adding now the parameters that a timeline will need
- **D81.** In the count line of a timeline, a relationship is a link of the workspace, told apart by its `unique-id` and its destination: a `connects` whose destination changes from one moment to another counts twice
  - by T2
  - from D70
  - set aside: counting by `unique-id` alone: an `interacts` would no longer count once for each node
- **D82.** In `plateau_<position>`, the position is the place of the moment in the array from 1, as for `node_<position>`, while `position` in the moment record is from 0
  - by T2
  - from D62, D71
  - set aside: the place from 0
- **D83.** In the `calm.imported` of a timeline, a plateau with nothing to keep has no entry under `moments`, and the tag is left out when no plateau has one
  - by T2
  - from D72
  - set aside: an empty object for each such plateau
- **D84.** In a timeline the keys are sorted in the documents before they are mapped, so the tags of elements and links, the moment records and `calm.imported` are all coded from sorted objects
  - by T2
  - from D75
  - set aside: sorting at each place that codes a tag value
- **D85.** An empty `detailed-architecture` counts as none: the refusal names the moment, not the folder of the timeline
  - by T3
  - from D65, FR14
  - set aside: reading it as a path, which gives the error that the folder of the timeline is a folder
- **D86.** The lines of a timeline come in this order: those of an architecture, in today's order; moment descriptions, `current-moment`, `decision-status`, `decision-reason`, loose hosts and `diff`; then the rewritten node ids, the architecture paths and the moment ids, moments from the root down
  - by T4
  - from D78
  - set aside: the node ids before the lines of the timeline: counts and names would be mixed
- **D87.** An architecture file is told from another by its normalised absolute path, so a file named twice counts once, even by a path and a URL; two files with the same content count twice
  - by T4
  - from D66, D78
  - set aside: the name written in the timeline: one file named two ways would count twice
  - set aside: the content: two files would count once
- **D88.** A moment whose `node-type` is a text other than `moment` keeps it in its record and gets no `warning:` line; an empty or non-text one counts among the empty or non-text values
  - by T4
  - from D71, D78, E60
  - set aside: counting it among the empty or non-text values: the line would say something false
  - set aside: a new line, which D78 does not have
- **D89.** An empty text given by the mapping for a URL is one `error:` line that names the mapping file, the URL and the moment
  - by T4
  - from FR14, D85
  - set aside: reading it as a path: the line named only the folder of the mapping
  - set aside: treating it as no entry: the line would say that no file is given, without pointing at the mapping
- **D90.** The record of a moment gains `moment.earlier`, the two texts `[its valid-from, that of the moment it follows]`, written only when its own period ends before the other begins (`PlateauTree.isEarlier`, the rule of the load warning). The export withdraws the horizon warning only while both horizons are still these. This adds to the contract of D71 so that D76 can be met.
  - by T5
  - from D71, D76, E61
  - set aside: keeping every date in the record: it changes the records of all dated moments
  - set aside: withdrawing the warning for any imported plateau with date horizons: a date changed since the import would be silenced
- **D91.** When several elements of `baseline` hold a record for one plateau, as after a copy, the first by node identifier is read. Their `calm.imported` parts for a plateau are all taken, as the union made for an architecture.
  - by T5
  - from D71, D72
  - set aside: refusing two records of one plateau
- **D92.** The manual states today's limit of an edited imported timeline: removing the element that holds the moments, adding a plateau or changing a plateau id makes the export write the timeline from the plateaus alone, with no line naming what is lost. It says nothing more about edited timelines, which r06 will settle.
  - by T6
  - from E62, X7
  - set aside: saying nothing: the manual would keep saying that the export tells when the values of the whole document are gone, which is false for a timeline
  - set aside: changing the program: this task changes no code
- **D93.** No file is changed: the four suites that could be run here each write their report on the tree as it is, so nothing in the change was found to stop one. The verification run after this task is what settles it.
  - by T7
  - from E63, E64, E65, E66, E67
  - set aside: changing the build or the tests to bear another Java or the `JAVA_TOOL_OPTIONS` line: these are settings of the machine, and the task asks for nothing else
  - set aside: handing back: the suites that could be run do write their reports here

## Facts

- **E55.** A hand-written second plateau over an imported architecture loads, is compared and is exported. It added a container under `header.plateau`, and had patches that REMOVE an element, SET a description and a `relationships` list holding `calm.` tags, SET a whole `tags` map, and REMOVE the field `type`. `diff` reported `+1 ~3 -1` elements. In a later try, a plateau that removes every root element exported an architecture with no `unique-id`, and a SET of `applications` on a technology node loaded.
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ws/.archicode.yaml diff -…, command:grep -c unique-id .runizer/local/try/ws/out3/empty.architecture.json .runizer/local/try/ws/o…
- **E56.** The official tool accepts a timeline in which a moment is listed before the moment it follows and has an earlier `valid-from` than it (2026-01-01 following 2027-01-01).
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate --timeline .runizer/local/try/t/tim…
- **E57.** A plateau whose horizon is a date earlier than that of the plateau it overrides makes `export calm` print a `warning:` line. The line comes from the tree of the plateaus at load, and `Warnings` has no method that takes a sentence back.
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ws/.archicode.yaml export…, repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “horizonWarning(node, nodes.get(node.parent())).ifPresent(out::add);”, repo:src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java “warnings.warnAll(parsed.plateaus().warnings());”
- **E58.** The export reads no `calm.moment.` tag but `calm.moment.baseline`, and the import holds a member of a `composed-of` under the first relationship that offers it, in the order it walks them.
  - repo:src/main/java/io/morin/archicode/export/CalmTags.java “return name.startsWith(PREFIX) \&\& (!name.startsWith(PREFIX + "moment.") \|\| MOMENT\_BASELINE.equals(name));”, repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “if (member == null \|\| member.host != hosts \|\| member.holder != null) \{”
- **E59.** The guide golden file is 30647 bytes and the budget of the guide is 30720, so a line for a new option does not fit unless other words are shortened.
  - command:wc -c src/test/resources/guide/golden.md src/main/resources/guide/guide.md, repo:src/test/java/io/morin/archicode/cli/GuideTest.java “static final int BUDGET = 30 \* 1024;”
- **E60.** The CALM 1.4 timeline schema allows only `moment` as the `node-type` of a moment
  - by T4
  - repo:node\_modules/@finos/calm-cli/dist/calm/release/1.4/meta/timeline.json “"const": "moment"”
- **E61.** The import records no `valid-from` that is a date in a moment's record: only the plateau horizon holds it, so the record of D71 cannot tell an imported date from one changed since.
  - by T5
  - repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “case "valid-from" -\> CalmMapper.isDate(value.textValue()) ? null : value;”
- **E62.** By reading the code (not run): in a workspace imported from a timeline, removing the first node of the `baseline` architecture removes every `calm.moment.` record. The export then builds the timeline from the plateaus alone, and no `warning:` line names what is gone, because `calm.imported` is keyed by `moments` there and the export reads its `document` and `tagged` parts only through a moment's record.
  - by T6
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “moments != null \&\& moments.covers(tree.nodes())”, repo:src/main/java/io/morin/archicode/export/CalmMoments.java “.filter(record -\> record.has(MOMENT))”, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “documentNames.addAll(texts(imported.path("document")));”, repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “imported.set("moments", ofMoments);”
- **E63.** On the tree as it is, the Java unit suite passes and writes its `TEST-*.xml` reports.
  - by T7
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true
- **E64.** On the tree as it is, the JavaScript suite passes (3756 passed, 1 skipped, 0 failed) and writes `target/junit-node.xml`.
  - by T7
  - command:npm run editor:build \&\& node --test --test-reporter=junit --test-reporter-destination=target…, repo:target/junit-node.xml “\<!-- pass 3756 --\>”
- **E65.** The Rust kernel suite passes and writes `target/nextest/ci/junit.xml` in the kernel folder. It was run from the root with `--manifest-path`.
  - by T7
  - command:cargo nextest run --profile ci --manifest-path src/main/rust/viewpoint-kernel/Cargo.toml
- **E66.** The integration suite writes a report for each of its 18 classes. In this shell 16 of its 69 tests fail: Java prints a `Picked up JAVA_TOOL_OPTIONS` line on the error output, and each failed assertion met that line where it expected nothing or the program's own message.
  - by T7
  - command:./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=f…
- **E67.** In this launch `./mvnw` runs on Java 25.
  - by T7
  - command:./mvnw -v

## Architecture

Written in `docs/architecture/manifests/archicode.yaml`, in the project.
