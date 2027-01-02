# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r01`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

\*\*Why today is not enough:\*\* nothing reads CALM, and the export makes identifiers and shape from the model alone (U1, U2).

\*\*Components\*\*

\`\`\`

CALM file -\> cli/ImportCalmCommand -\> importer/CalmImportService (CalmReader -\> CalmImportMapper -\> ImportFiles) -\> workspace with calm. tags

workspace -\> export/CalmExportService -\> CalmMapper (as today) -\> CalmOverlay (new, only with calm. tags) -\> documents + record

export/CalmTags (new): tag names and coding, used by both sides

\`\`\`

- `ImportCalmCommand` (new, subcommand of `ImportGroup`): `<architecture>`, `-o/--output <folder>`, no logic; prints `imported <n> elements and <m> relationships into <folder>`. Its first help sentence is short: `Import a CALM 1.4 architecture into a new ArchiCode workspace.` The `--url-to-local-file-mapping` option of D1 comes with timelines (r04).

- `CalmReader` checks the file and gives its nodes and relationships (D29). `CalmImportMapper` is pure: nesting, layers and kinds (D21), links (D22), tags (D23), warning lines (D28). `CalmImportService` draws the workspace id and hands it to the mapper (D31), serializes with `MapperFactory.forWriting(YAML)` and `ImportSupport.serialize`, writes with `ImportFiles.commit`, and queues the warnings after the write, as `LikeC4ImportService` does. Ids by `ImportIds` (D27).

- `CalmMapper.toTree` also collects, beside the findings, the `calm.` tags of each node and of each link (with its sort and ends). For these it leaves `calm.` tags out of `metadata.tags`, adds no `metadata.kind` to an imported node, and records no missing description or actor rewrite that the kept values answer (D24).

- `CalmOverlay.apply` takes that tree and what was collected and returns a \*\*new\*\* tree: the tree given is never changed, since the findings hold its nodes (E42). It swaps the identifiers of nodes for the kept ones, including at link ends; puts back kept keys; groups `composed-of` and `deployed-in` into their shells with members in the recorded order (a child in no record goes to the first shell); groups the links of one `calm.unique-id` from one actor into one `interacts`; writes `calm.unheld` as it was; merges the document keys of `calm.moment.baseline`; leaves out `relationships` if the start had none; never writes `calm.workspace`. Links with no `calm.` tag (a relationship added by hand) stay as today, on the new node ids. Both lists stay sorted by `unique-id`.

- `CalmExportService`: applies the overlay before `toText` for each architecture; a tag that cannot be decoded, or has not the expected shape, is an `ArchiCodeException` that names the tag and the element (for a relationship, its two ends). For an imported workspace `requireReplaceable` asks the record (D26) in place of `CalmMapper.isExported`. All texts are built and all targets checked before any write, so nothing is written on an error.

\*\*Data:\*\* new format, the `calm.` tags (D23, D31), in ordinary manifests; and `.archicode-calm.json` beside the exported files (D26), hidden, so never read as a manifest. No existing data moves. A workspace without `calm.` tags exports exactly as today (D25).

\*\*Back:\*\* removing the command leaves workspaces that load as any other, tags being tags. Without the `calm.` tags a workspace exports as today. A deleted record, or a lost `calm.workspace`, only makes the next export refuse existing files: move them or use another `-o`. Nothing in this change is impossible to undo.

\*\*Failure and load:\*\* the import is all or nothing (staging folder). If the export stops between a document and its record, the next one refuses that file and loses nothing. Everything is in memory, as the other importers and the export are. A `unique-id` never reaches a path but through the slug; no network is opened. A reference too long for a file name gets the existing `the import stopped at ...` error.

\*\*Technologies:\*\* none added. \*\*Registration:\*\* the new command, service and classes in `reflect-config.json`, as the LikeC4 ones.

\*\*Tests and texts:\*\* samples and the expected workspace in `src/test/resources/calm/` (`calm/expected/`, also named in the lists of `CalmExportTest` and `MistakeSweep`, E44). The workspace id is the only thing that differs from one import to the next: the test that holds `calm/expected/` to the command puts the id of the expected files in place of the one drawn, then compares bytes. `CalmImportIT` keeps the launcher in a `@BeforeEach`, as `CalmExportIT` does, so that its test is found by its name. The manual gets an `[[import-calm]]` section and corrects `[[export-calm]]` (what an imported workspace gives back, the record, what is written over, a folder that another workspace exported); the command reference is regenerated. `guide.md` is shortened by at least what the two new command lines add (about 200 bytes, D20) and `golden.md` regenerated; `HelpIT` lists the command.

\*\*Not in this run:\*\* edits of the imported model (r03: a removed holder of kept values, a shell left with no member, which is not written, copies of one `unique-id`), timelines (r04: one `error:` line; D21 says what r04 must settle), official examples (r02, r07).

## How each check is answered

- **K1.** `customer` is a leaf actor, so a `person` with one relationship to each node of its `interacts`. `shop` has members and its tree no host: a `system` holding containers `web` and `api`. `host` is a host and the tree of `prod` has no hosted application, so it is nested: `prod` is an `environment`, `host` a `node` with `applications: [shop.api]` (tried, E45). Names and descriptions are written, the `node-type` as `type` when not the kind, and `interfaces` is the tag `calm.interfaces` of `api`
- **K2.** The export reads only the workspace. Identifiers come from `calm.unique-id`, keys from `calm.<key>`, the type body from `calm.relationship-type`, shells from the container, `options` from `calm.unheld`, document keys from `calm.moment.baseline`, and the links of the `interacts` are grouped back. The node both composed and deployed is nested in one tree and listed in `applications` of another; were both in one tree, the nesting left out would come back from its shell. Nothing is added that the start lacked, and the test judges the result with the official tool
- **K3.** A second holder, a cycle, or a nesting that would put a host and a hosted application in one tree leaves that member in the `nodes` of the shell, or the whole relationship in `calm.unheld`; a `connects` across layers, an `actor` as `deployed-in` container and an unknown `unique-id` are kept in the same way (D21, D22). None of them is written in the model, so the workspace loads with no dangling reference
- **K4.** Values are kept as compact JSON text, decimals and big integers exact, with `%` and `,` coded and keys encoded. Empty, null and non-text names, descriptions and types are kept and `calm.absent` says what lacked. Member order and grouping are in `members`. Each `connects` has its own `calm.unique-id`, so two with the same ends stay two. An exported document is kept whole, `metadata.tags` and `metadata.kind` included, with its `application:` identifiers as `unique-id`s
- **K5.** The import asks for no `$schema`. An empty description and the control are kept and written back as they were, and the export writes no name in place of the empty description (D24). The control's URL is not read by ArchiCode
- **K6.** Imported nodes get no `metadata.kind`, `calm.` tags are not counted as `tags`, kept descriptions and actor types raise no line, no empty value enters the model, and the workspace file has no name, so no setting is counted
- **K7.** With `calm.` tags, an existing target is written over only when its entry in the record has the digest of its bytes and the id of this workspace. The first two files have no entry, whatever their identifiers. The third has one with the id of the first workspace, and the second drew another id when it was imported (D31). Each gets today's `error:` line before any write
- **K8.** The first export records the digest of each file with the id of the workspace, which its tags keep, so the next one finds both equal and writes, into the default folder as into a `-o` one. A file edited by hand differs, and a removed record has no entry: both are refused, with nothing written
- **K9.** `CalmImportMapper` counts each sort while it maps and adds a line only for a count above zero (D28); `api.v1` gets the line with `api_v1`. `web` already has `shop` as its holder, so it stays in the shell of `platform`, where `db` is nested: one member of a `composed-of`. `cluster` is a host, so it is no application and stays in the shell of `host`, which hosts `api`: one member of a `deployed-in`. A document with `interfaces` only, its `$schema` the 1.4 one and its ids already slugs, gets that one line
- **K10.** Missing file, folder and non-JSON are refused by the reader, a file or non-empty output by `ImportFiles.commit`, all before any write. A cut tag fails to decode in the export and the line names the element and the tag, before any file is written. `../../x` gives the id `x`, `/etc/x` gives `etc_x`, `..` gives `node_<position>`: no path segment comes from the raw text
- **K11.** The refusals of D29: a timeline says timelines are not imported yet; a pattern and a `nodes` that is no list have no `nodes` list; duplicate and missing `unique-id`s are named; with or without flows, a document with no node says why (D18)
- **K12.** No tag begins with `calm.`, so no overlay and no record: the tags stay under `metadata.tags`, with today's identifiers, warnings and rule for writing over
- **K13.** A Java test holds `src/test/resources/calm/expected/` to what the command writes, the random workspace id apart. The JavaScript test opens these files, adds a tag to a relationship whose kept values hold `,`, `%` and `=`, saves and compares every `calm.` value; the coding was tried this way (E38)
- **K14.** Neither `ManifestKind.java` nor `node-kinds.json` changes: the import uses the existing kinds `person`, `system`, `container`, `environment` and `node`
- **K15.** `CalmImportIT` runs the packaged application twice, import then export, and compares in the sense of D2; the command is a subcommand of `ImportGroup` and registered in `reflect-config.json`
- **K16.** The generated command section of the guide and of the manual take the new command; `guide.md` is shortened to stay within 30 KB and `golden.md` regenerated. The test is a new method of `CalmImportTest` that looks for `import calm` in both and for the budget
- **K17.** The `[[import-calm]]` section says what is read, what is refused (a document with no node included) and what is told; `[[export-calm]]` says that an imported workspace writes over a file only when it is as this same workspace recorded it, that a folder another workspace exported is refused, and that the look-alike rule holds for workspaces that no import wrote only

## Chosen, not confirmed

- **D21.** Layer and kind come from the composition trees, and a hosting wins over a nesting. A host is a node named as container of a `deployed-in` whose `node-type` is not `actor`; a hosted application is an existing member of a host's `deployed-in` that is no host itself. The members of `composed-of` are taken in document order, first those that are no host, then the hosts. A member is nested when both nodes exist, it has no holder yet, no cycle results, and the joined tree would not have both a host and a hosted application. So every hosting of an application by a host is held, at the cost of some `composed-of` members kept in tags and told (D28). A tree with a host is of the technology layer: there a node is `node`, except a root that is no host, which is `environment`. Elsewhere a node with members at the root is `system`, a leaf at the root is `person` when its `node-type` is `actor` and `system` otherwise, and any node below is `container`. The `node-type` is written as `type` when it differs from the kind. Cost that stays: what is composed in one tree with a host and hosted by nothing is technology too, and its links with the application layer are kept in tags. A host at the root is a `node` at the top, which only a workspace without plateaus accepts: the run of timelines (r04) has to settle it for its plateaus
  - from C1, FR1, E9, E39, E40, E45, E46
  - set aside: nesting first, whatever it hosts: with `platform composed-of [shop, cluster]`, `shop composed-of [web]` and `cluster deployed-in [web]`, all would be technology, with no hosting and no link from an actor
  - set aside: `environment` for every root, with its `deployed-in` kept in tags: the model can hold the hosting
  - set aside: `component` for leaves: it adds a depth rule and no check needs it
  - set aside: a made-up environment above a hosting root: D10 makes up no element
- **D22.** A `connects` is a relationship of its source when both ends exist in one layer. An `interacts` is one relationship for each node when the actor and all its nodes exist in one layer, else it is kept whole. `composed-of` and `deployed-in` are held member by member (`deployed-in`: a `node` container and an application member): the shell on the container lists in `nodes` only the members the model does not hold. One with no member held, one that names a member twice, `options` and any other type are kept whole in `calm.unheld` on the first element they name, or on the first node of the document when they name none
  - from C1, FR1, FR3, D10, E28
  - set aside: keeping a whole `composed-of` in tags for one member that cannot be nested: the others can be
  - set aside: holding part of an `interacts`: its nodes would be in two places
- **D23.** Contract of the tags (values: compact JSON with `%` as `%25` and `,` as `%2C`; any other `%` is unreadable). Every imported element and relationship has `calm.unique-id`. Every other CALM key of a node or relationship that the model does not hold is one tag `calm.<key>`. In `<key>`, `%`, `,`, `=`, spaces and control characters are percent-encoded, and the first character too when the name would be a reserved one. Reserved: `calm.absent` (which of `name`, `description`, `node-type` the node lacked), `calm.composed-of` and `calm.deployed-in` (lists of shells), `calm.unheld`, `calm.workspace` (D31), and `calm.moment.<plateau>`. `calm.relationship-type` holds what the type body has beyond node ids, and marks an `interacts`. The first node of the document always has `calm.moment.baseline`: `{"document": top-level keys but $schema, nodes, relationships; "absent": ["relationships"] when lacking; "members": {relationship id: member ids}}`, members being recorded when not in sorted order or when a container has several shells
  - from D9, D10, D11, D31, FR2, FR3, E38
  - set aside: one tag holding everything kept of an element: an error could not name the field, and the editor would show one long value
  - set aside: CALM keys written as they are after `calm.`: a key with `,`, `=` or the name `absent` would be cut or mistaken
- **D24.** What the model holds wins over the tags. A kept `name`, `description` or `node-type` is written only while the element has none of its own, or has that same value; a relationship's kept `description` only while it has no label. The import keeps `calm.node-type` for an `actor` that holds or hosts, so that the export writes `actor` again, without its usual rewrite and warning. Every other kept key is written as kept; kept `metadata` is merged with the qualifiers, tags and replaces added since (an object gets the keys, a list gets one more object)
  - from D8, C3, FR2, FR4, FR6
  - set aside: tags that always win: an edit would not show
  - set aside: mapping `metadata.tags` and `metadata.qualifiers` into the model: no check needs it and their shape would have to be rebuilt
- **D25.** A workspace counts as imported when an element or a relationship, in any plateau, has a tag whose key begins with `calm.`. Only then does the export apply the overlay, check the record and write it; otherwise it takes today's code, rules and output
  - from C10, D8, D12, K12
  - set aside: a new key in the settings: a new format for what the tags already say
- **D26.** The record of D12 is `.archicode-calm.json` in the export folder: `{"files": {"<file name>": {"workspace": "<id of D31>", "sha256": "<hex>"}}}`. An existing file is written over only when its entry has the id of the workspace that exports and the digest of its bytes. The record is written after the documents, keeps the entries of other files, and is given to `beforeWriting` like them. No record means no entry; a file of that name that is no such record is refused like any other file
  - from D12, D30, D31, FR7, FR8, C11
  - set aside: digests alone, with no workspace: an export folder imported into another workspace would be written over, against C11
  - set aside: one workspace for the whole record: the documents of two workspaces may be in one folder
- **D27.** The imported workspace file holds `settings.manifests.paths: ["manifests/**"]` and no name; manifests are `manifests/application/<reference>.yaml` and `manifests/technology/<reference>.yaml`, since the two layers may hold one reference. The id is the shared slug of the `unique-id`, else `node_<position>`, suffixed among the siblings of one layer and parent
  - from D16, FR6, E41, C9
  - set aside: a workspace name taken from the file: every export would warn
  - set aside: one folder of manifests: a system and an environment of one id would write over each other
- **D28.** Warnings of the import, each only when its count is not zero. Counting the holders (document, nodes, relationships): `<key>` kept only in tags for `interfaces`, `controls`, `flows`, `adrs`, `details`, `protocol`, `metadata`; keys that CALM does not name; relationships written only in tags (kept whole); `interacts` written as one relationship for each node; descriptions of `composed-of` and `deployed-in` kept only in tags; empty or non-text values kept only in tags; a present `$schema` that differs from the 1.4 one. Counting the members left in a shell: members written only in tags of a `composed-of` whose other members are nested, and, on a line of its own, members written only in tags of a `deployed-in` whose other members are hosted. Then one line for each rewritten id with its `unique-id`
  - from FR9, FR10, C7, D16, D17, D21, D22
  - set aside: counting every item of every list: the project counts holders
  - set aside: counting a relationship held in part among those written only in tags: its other members are in the model
- **D29.** The import reads JSON with a mapper that refuses text after the document and a key written twice, and keeps decimals exact (not measured). An error is only: not JSON, not an object, a timeline (`moments`), no `nodes` list, a `relationships` that is no list, an entry that is no object or has no text `unique-id`, a repeated `unique-id`, no node. Any other odd shape is kept in tags
  - from D19, FR11, FR12, FR13, E43
  - set aside: the shared reader as it is: a second value of a key, or what follows the document, would be lost without a word
  - set aside: an error for a name that is no text: it can be kept and given back
- **D31.** Each import draws a random UUID and keeps it in the tag `calm.workspace` of the first node of the document: it is what makes two workspaces differ for the record. A copy or a clone of a workspace keeps its id and counts as the same workspace. When the tags of a workspace do not hold exactly one such id, its export matches no entry and records none for the files it writes, so the next export into that folder is refused and nothing is lost. The id never goes into a CALM document and gets no warning line
  - from C11, D30, D12, D17, FR8, E47
  - set aside: the path of the workspace file, absolute or relative: a workspace deleted and imported again at the same place from its own export would match and write over the imported file
  - set aside: a digest of the imported file: an export equal to it byte for byte, imported in turn, would give two workspaces one id
  - set aside: a key in the settings: a new format, where the need says tags

## Ways set aside

- build the export of an imported workspace in a second, separate mapper
  - it would repeat `CalmMapper`'s walk of the model, and an element added by hand would need both
- put the overlay inside `CalmMapper.add` and `toTimeline`
  - grouping needs every link of the architecture first, and every workspace never imported would run through the new code
- keep in the tags the whole original text of each node and relationship and compare it at export
  - it holds two descriptions of one thing (set aside with O3)
- change how the editor reads its tags field
  - set aside by D9; the coded value already survives the editor's save (E38)

## Chosen while coding, not confirmed

- **D32.** Only a `deployed-in` of a shape the model can hold (one type, a container text, a non-empty list of distinct node texts) makes a host and a hosted application. Any other is kept whole and changes no layer. An `interacts` with no node, or with one node named twice, is kept whole too
  - by T2
  - from D21, D22
  - set aside: letting a relationship that is kept whole make its container a technology node
- **D33.** Tag details the export must read. A shell is the whole relationship, `container` included, with `nodes` holding only the members left out. `calm.relationship-type` is the `relationship-type` object without the node ids: always there for an `interacts`, only when something is left for a `connects`. `members` records a relationship whose members are not in Java string order, and every shell of a container that has several shells of one sort. `absent` and `members` are left out of `calm.moment.baseline` when empty. `calm.workspace` is the id as JSON text, quotes included
  - by T2
  - from D23, D31
  - set aside: recording the members of every relationship
- **D34.** The line `imported <n> elements and <m> relationships` counts the elements and relationships of the workspace: an `interacts` counts once for each node, a nesting or a hosting does not count
  - by T2
  - from D22
  - set aside: counting the CALM relationships of the document
- **D35.** In `node_<position>`, the position is the place of the node in the `nodes` list of the document, from 1
  - by T2
  - from D27
  - set aside: the place among the siblings
- **D36.** A document with both a `nodes` list and a `moments` key is read as an architecture; `moments` without a `nodes` list is the timeline error
  - by T2
  - from D19, FR11
  - set aside: refusing it as a timeline
- **D37.** `CalmReader` reads the file itself, so its two sentences for a folder and an unreadable file repeat those of `ImportSupport.parse`, which is not touched. Its sentence for bad JSON is `cannot be read as JSON`, because it also refuses a key written twice
  - by T2
  - from D29
  - set aside: extracting the file reading from `ImportSupport`, outside the files of the task
  - set aside: reading the file twice, once with each reader
- **D38.** The warnings for keys look inside `relationship-type` too. A `connects` whose source or destination names `interfaces` counts among the holders of `interfaces`, and a key CALM does not name inside the type body counts its relationship among the holders of such keys. This holds for a relationship kept whole as well, which is also told as written only in tags
  - by T3
  - from FR9, N4, D28
  - set aside: counting only the top-level keys of each object: a point of access named by a link, or an unknown key inside it, would be kept only in tags without being told
- **D39.** The key lines count objects, and an object with several unknown keys counts once. A key that CALM names for another sort of object and that is none of the seven told by name, such as `name` on a relationship, counts among the keys CALM does not name
  - by T3
  - from FR9, D28
  - set aside: counting each key
- **D40.** The line about empty or non-text values counts the nodes with such a name, description or `node-type`, and the `connects` and `interacts` written in the model with such a description. The description of a `composed-of` or a `deployed-in` is told only by its own line, and a relationship kept whole only as written only in tags
  - by T3
  - from D28, FR9
  - set aside: telling the same description in two lines
- **D41.** K2 and K6 use one document with every field. Without its `options` relationship, the official tool accepts the start and the export. With it, both are compared as D2 says and the tool must report the same failure on the export as on the start. The test fails if the tool ever accepts `options`, so that the judgement is then tightened
  - by T4
  - from E49, D5, K2
  - set aside: leaving `options` out of the test
  - set aside: writing no `$schema` in an export with `options`: D2 says the export writes the 1.4 one
- **D42.** An import in which a manifest would be longer than the YAML reader of a load takes (3145728 code points) is refused with an `error:` line that names the manifest, and nothing is written
  - by T4
  - from E50, C1, C9
  - set aside: raising the limit of the project's YAML reader
  - set aside: splitting the kept values of the document over several elements
- **D43.** A `calm.` tag that the export does not read where it is stays a tag like another, under `metadata.tags`, and is counted by the `tags` warning: a `calm.moment.<plateau>` other than `baseline`, and on a relationship `calm.absent`, `calm.composed-of`, `calm.deployed-in`, `calm.unheld` or `calm.moment.baseline`
  - by T4
  - from D23, D25
  - set aside: dropping it: a value written by hand would be lost without a word
  - set aside: refusing it as a broken tag
- **D44.** Every `calm.` tag that the export reads is decoded and refused when it cannot be, even when its value is not written: `calm.workspace`, or a name that the element's own name hides. A comma typed as itself is still read. Where kept `metadata` and what was added since give one key a single value, the added one is written
  - by T4
  - from FR14, D23, D24
  - set aside: decoding only what is written
  - set aside: refusing a raw comma in a value that reads back
- **D45.** Two declarations of one reference that only a `calm.` tag tells apart are told as `not every declaration of … is written in CALM`, as they were when these tags were written under `metadata.tags`
  - by T4
  - from N4, D25
  - set aside: comparing the nodes alone, which no longer show these tags: one declaration would be dropped without a word
- **D46.** The record applies to the same workspaces as the overlay. One whose only `calm.` tags are ones the export reads nowhere keeps today's rule and gets no record, which reads D25 more narrowly than its words
  - by T5
  - from D25, D43, E51
  - set aside: a second test, for any tag whose key begins with `calm.`
- **D47.** A file is a record only when it holds `files` and nothing else, with each entry holding the texts `workspace` and `sha256` and nothing else. Any other file of that name is refused, since writing it again would lose what else it holds
  - by T5
  - from D26, FR8
  - set aside: accepting extra keys and dropping them at the next write
- **D48.** When the tags do not hold exactly one workspace id, the export still writes the record: it removes the entries of the files it writes and keeps the others, even if that leaves `files` empty
  - by T5
  - from D31, D26
  - set aside: leaving the record untouched, with entries that describe earlier bytes
- **D49.** The sample of the expected workspace is a new file, `src/test/resources/calm/kept.architecture.json`: a `web` that `connects` an `api`, with a `protocol` and `metadata` that hold `,`, `%`, `=` and the text `%2C`
  - by T6
  - from E52, K13, D9
  - set aside: adding the values to `shop.architecture.json` and changing what its test expects
- **D50.** The packaged proof uses the existing sample `calm/shop.architecture.json`, which holds an interface, an `interacts`, a `composed-of`, a `deployed-in` and a `connects`. It exports into the default folder and compares the two documents whole, `$schema` included, once `nodes` and `relationships` are sorted by `unique-id`
  - by T7
  - from K15, D2, C14
  - set aside: a new sample for this test
  - set aside: judging the export with the official tool again, which K15 does not ask and the round-trip tests do
- **D51.** The manual's section on `import calm` says that the official tool, in the version the tests run, stops on an architecture that has an `options` relationship and names the CALM 1.4 `$schema`, as an export does
  - by T8
  - from E49, N3, N4
  - set aside: promising that every export of a valid document is accepted, and leaving the limit to the tests
- **D52.** For an imported architecture with an `options` relationship whose `$schema` is absent or not on `https://calm.finos.org/`, the export writes that `$schema`, or none, in place of the 1.4 one. The import keeps it in `calm.moment.baseline` (`$schema` under `document`, or named in `absent`). Every other export names the 1.4 one, as D2 says
  - by T9
  - from E53, D2, D5, D41
  - set aside: writing no `$schema` only when there was none: an `options` architecture that names its own pattern is accepted at the start and its export would still be refused
  - set aside: keeping the `$schema` of every `options` document: one that names a CALM release is refused before and after (D5), so D2 can hold for it
  - set aside: writing no `$schema` in any export with `options`: a start that names the 1.4 one would no longer say the same
- **D53.** A `$schema` kept so that the export gives it back gets no `warning:` line
  - by T9
  - from D17, D28, D52
  - set aside: a new line for a `$schema` kept in a tag

## Facts

- **E38.** A tag value written by the importers' kind of YAML writer (JSON text with `%25` and `%2C`, folded over several lines, with quotes, backslashes, double spaces and U+2028) loads with the command line, is read by the editor exactly as written, and after a tag is added to its relationship in the editor the save adds one line and the export gives the same value
  - command:node .runizer/local/try/edit.js, command:node -e (compares the kept protocol value in the export made before and after the edit)
- **E39.** A workspace with no plateau and no `settings.name` that has a technology `node` at the top with `applications`, and containers typed `webclient` and `actor`, is loaded, drawn and exported by the jar, with no line about settings
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ws/.archicode.yaml export…
- **E40.** A workspace with plateaus refuses at its top a kind that its layer does not hold there, so a `node` with no parent loads only without plateaus
  - repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java “In a layered workspace a layer holds only the kinds its model class holds at its top”
- **E41.** The export counts a written `settings.name` as a setting left out of CALM, so an import that wrote a name would make every export print a warning
  - repo:src/main/java/io/morin/archicode/export/WrittenKeys.java “"/settings/name",”
- **E42.** The node objects of the tree that `toTree` returns are also held by its findings, which `findLost` reads after every architecture is built
  - repo:src/main/java/io/morin/archicode/export/CalmMapper.java “findings.documents().add(new Entries(nodes, links.keySet()));”
- **E43.** The JSON reader the importers share is a plain `ObjectMapper`, with no option set
  - repo:src/main/java/io/morin/archicode/importer/ImportSupport.java “return new ObjectMapper().readTree(bytes);”
- **E44.** A golden workspace shipped under `src/test/resources` is named in hand-written lists of `CalmExportTest` and `MistakeSweep`, as the one of `import likec4` is
  - repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java “"src/test/resources/likec4-expected/.archicode.yaml",”, repo:src/test/java/io/morin/archicode/doc/MistakeSweep.java “RES + "likec4-expected/.archicode.yaml",”
- **E45.** A script of the nesting rule of D21 loses no hosting of an application on 20000 random graphs; on the graph of K1 it nests `web`, `api` and `host`; on `platform composed-of [shop, cluster]`, `shop composed-of [web]`, `cluster deployed-in [web]`, in either order, only `cluster` is technology and only its nesting is left out
  - command:node .runizer/local/try/nest.js
- **E46.** The workspace D21 gives for `platform`, `shop`, `web` and `cluster` (a container within a container, `cluster` a `node` at the top that hosts `platform.shop.web`, a link from a person to `web`, a tag `calm.workspace`) is loaded and exported by the jar, and the official tool accepts the export
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/f2/.archicode.yaml export…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/f2/out/archit…
- **E47.** The project already draws random identifiers with `java.util.UUID`, for its temporary files
  - repo:src/main/java/io/morin/archicode/Utilities.java “target.resolveSibling(".archicode-" + UUID.randomUUID() + ".tmp")”
- **E48.** A workspace with a relationship from an element to itself, to its child and to its parent loads, so the import writes such a `connects` as a relationship
  - by T2
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/loop/.archicode.yaml quer…
- **E49.** The installed official tool crashes on an architecture that has an `options` relationship and names the CALM `$schema`, even a minimal one with an empty or well-formed decision. The same minimal document with no `$schema` is accepted
  - by T4
  - command:node .runizer/local/try/variants3.js, repo:node\_modules/@finos/calm-cli/dist/index.js “const declarations = pattern3\["properties"\]\[calmType\];”
- **E50.** Before this change, the import of an architecture with 4 MB of document metadata succeeded and wrote a workspace that does not load
  - by T4
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/big-ws/.archicode.yaml ex…
- **E51.** The export already tells an imported workspace by the `calm.` tags it reads, which leaves out the ones it reads nowhere (D43)
  - by T5
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “// only a workspace with `calm.` tags is overlaid: any other is written as the model gives it”, repo:src/main/java/io/morin/archicode/export/CalmTags.java “// of the moments, only that of the root plateau is read”
- **E52.** A test of `CalmImportTest` compares the exact warnings and the exact relationship tags of the import of `shop.architecture.json`, so a `protocol` or `metadata` added to that sample would change what it expects
  - by T6
  - repo:src/test/java/io/morin/archicode/cli/CalmImportTest.java “Map.of("calm.unique-id", "\\"web-to-api\\""),”
- **E53.** On a two-node architecture with an `options` relationship, the installed official tool accepts it with no `$schema` and with a pattern of its own as `$schema`, and stops with `Cannot read properties of undefined (reading 'nodes')` when `$schema` is the `calm.json` of release 1.0, 1.2 or 1.4
  - by T9
  - command:node .runizer/local/try/schemas.js, command:node .runizer/local/try/pattern.js, repo:node\_modules/@finos/calm-cli/dist/index.js “const declarations = pattern3\["properties"\]\[calmType\];”

## Architecture

Written in `src/main/java/io/morin/archicode/CLAUDE.md`, in the project.
