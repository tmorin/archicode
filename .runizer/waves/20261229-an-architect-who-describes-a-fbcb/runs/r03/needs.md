# An architect who describes a system in ArchiCode must be able to have it…: needs

Run `20261229-an-architect-who-describes-a-fbcb-r03`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect who describes a system in ArchiCode must be able to have it checked by the tools of CALM, without describing anything twice. ArchiCode stays the place where the model is written, seen and told; CALM stays the one that holds the rules and checks them. The official tool of CALM accepts without error what ArchiCode gives it, for all that a workspace can hold, the steps in time included. What is weakened or lost on the way is always said, never passed over in silence. When a description is missing, the name is used and the user is told: nothing is invented. The identifier of a link is always made in the same way. One version of CALM is aimed at, 1.4, and it is shown. All this is tested at each change of ArchiCode. We do not want to read CALM back into ArchiCode, nor a shared catalogue, an engine of rules or a site of documentation. Points of access and links to decisions and rules come later, if this is really used.

## What this run does of it

Nothing is weakened or lost in silence. Every key the program reads from the workspace file and the manifests, taken from the classes it reads them into (hidden from a printed schema or not, `settings.node-types` among them), is in the CALM documents as written, or a `warning:` line says that its kind is left out (views, stories, styles, formatters, facets, settings) or weakened (kept only as free metadata), once for each kind with its count. An empty value that is not written is said too. A plain workspace from which nothing is lost gets no warning, and a new key fails the test until it is carried or said. Choice of this roadmap, not confirmed: a key that only shapes the loading (`header.version`, `patches`, `settings.manifests.paths`, and any other whose whole effect is found in the documents) counts as nothing lost, and the test lists each such key by name. The manual says what is carried, weakened and left out.

- **C4.** For a workspace that sets every key the program reads from the manifests and the workspace file, `settings.node-types` and the other keys a printed schema hides included, each value is in the CALM documents as written or a `warning:` line says that its kind is left out or weakened, while a plain workspace from which nothing is lost or weakened gets no warning
  - from N4, E2, E5, E17, E31, D3, D4
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`

## Functional requirements

- **FR12.** A relationship with a label has that text, as written, as its CALM `description`. With no label, or an empty one, it has no `description`
  - from C4, D63
- **FR13.** What CALM has no field for is in `metadata`: `qualifiers` and `tags` of a node or a relationship, and `replaces` and `kind` of a node, `kind` only when the `node-type` is not the kind. A tag with no value is there with the value null. A node or relationship with nothing to keep has no `metadata`. Every `unique-id` stays as today
  - from C4, D64, D65
- **FR14.** For each of views, stories, styles, formatters, facets and settings of which the author writes something, one `warning:` line names the kind, says it is left out of CALM and gives its count, as D66 counts. The exit code stays 0
  - from C4, D66
- **FR15.** For each of kind, qualifiers, tags and replaces that goes into `metadata`, one `warning:` line names it, says it is kept only as metadata and gives the number of nodes and relationships that hold it, each counted once whatever the number of plateaus. Horizons keep the line of today as their only one. The lines of today keep their words and order, and the new lines follow them
  - from C4, D70
- **FR16.** An empty text written as a name, a type, a label, a qualifier, a tag value, an entry of `replaces`, or the name or horizon of a plateau is in no document, and one `warning:` line gives the number of such values, each counted once whatever the number of plateaus. An empty description is told by the description lines of today only. A key with nothing after it, an empty list and an empty map are as not written and get no line, except that a tag with no value is a tag (FR13)
  - from N4, D65, D68
- **FR17.** No line is said for a key that only shapes the loading (`header.kind`, `header.version`, `header.parent`, `header.plateau`, `patches` with all their keys, `settings.manifests.paths`, `settings.views.path`), nor for a default that the author did not write
  - from C4, D67
- **FR18.** When two declarations of one layer of a loaded plateau give one reference and differ, so that one of them is in no document, a `warning:` line names the layer and the reference, once whatever the number of plateaus. Declarations that do not differ get no line
  - from N4, D69
- **FR19.** When a class that the program reads the workspace file or a manifest into gains a key that the test does not class as carried, weakened, left out or only loading, the test of C4 fails
  - from C4
- **FR20.** The manual's section on the export says which keys are carried, which are weakened and under what `metadata` names, which are left out, which only shape the loading, and what each new `warning:` line counts
  - from N4

## Non-functional requirements

- **NFR1.** The official tool reports no error on documents that carry relationship descriptions and `metadata`, for a workspace with empty texts and a tag with no value too
  - from N3

## Checks

- **K26.** For a workspace that sets every key the program reads from the workspace file and the manifests (`settings.node-types`, the `highlight` of a story step, `applications`, `uses`, `replaces`, patches and the singular `qualifier` included), does the export exit 0, and is each value in the CALM documents as written, or told by a `warning:` line with the count of its kind (views, stories, styles, formatters, facets, settings left out; kind, qualifiers, tags, replaces kept only as metadata; horizons as today), or one of the loading keys that FR17 names?
  - from C4, FR14, FR15
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEveryThingItLeavesOutOrWeakens`
- **K27.** `shop` has `kind: system`, `type: service`, `qualifiers: [b, a]`, a tag `critical` with no value, a tag `zone: public`, `replaces: [old]` and a relationship to `bank` labelled `pays` with a qualifier and a tag; `bank` has a relationship to `shop` with nothing. Does the node of `shop` have `metadata` with `kind`, `qualifiers` in order `a, b`, `tags` (`critical` null) and `replaces`; does the first relationship have `description: pays` and its `qualifiers` and `tags` in `metadata`; do `bank` and the second relationship have neither; is each `unique-id` the one of today; and does the official tool report no error?
  - from FR12, FR13, NFR1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldKeepWhatCalmHasNoFieldForAsMetadataTheOfficialToolAccepts`
- **K28.** A workspace with no plateau has names and descriptions everywhere, a labelled relationship, a container declared by a manifest with `header.parent`, an environment node that hosts it, `settings.manifests.paths` and `settings.views.path` written, and no styles or formatters. Is the error output empty, and is the label the relationship's `description`?
  - from FR17, FR12
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldGiveNoWarningForAPlainWorkspace`
- **K29.** A workspace has two plateaus, the second with a patch and an element of its own; one element with a qualifier is in both; one view id is declared in `.archicode.yaml` and in a manifest; `styles.composite` is written with its default values; `formatters: {}`, an empty list of facets and a `name:` with nothing after it are written. Does the error output hold, besides the lines of today, exactly one line for 1 view, one for 1 style and one for qualifiers on 1 element, and nothing for the rest, the patch and `header.plateau` included?
  - from FR14, FR15, FR16, FR17
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldCountWhatItLeavesOutOrWeakensOnce`
- **K30.** In a workspace with two plateaus, an empty name, type, label, qualifier, tag value and entry of `replaces`, each on an element or link of both plateaus, and an empty name and horizon of a plateau, are written with one empty description. Is none of them in a document, does one line give 8 empty values, is the empty description told by the description lines only, and does the official tool report no error?
  - from FR16, NFR1
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayEachEmptyValueItDoesNotWrite`
- **K31.** `.archicode.yaml` gives a system two different containers `web` and two identical containers `api`, and declares a system `bank` that a manifest declares again with another description. Does the export exit 0 and warn once of application `shop.web` and once of application `bank`, and not of `shop.api`?
  - from FR18
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldSayWhichElementIsLeftOutWhenTwoGiveOneReference`
- **K32.** Does the test of C4 take the keys from the classes the program reads (builders and accepted spellings, hidden from a schema or not) rather than from a list kept by hand, fail for a key it does not class, and list each loading-only key by name?
  - from FR19
  - seen by a reading of src/test/java/io/morin/archicode/cli/CalmExportTest.java: a passing test does not show where it takes its keys from, and no test can add a key to a class
- **K33.** Does the manual's section on the export say which keys are carried, weakened (with their `metadata` names), left out or only loading, and what each new line counts, with nothing it says now contradicting the program?
  - from FR20
  - seen by a reading of src/doc/README.adoc: no test can judge that the words say what the program does

## Left out

- **X6.** Naming each view, story, style, facet or setting that is left out, or each element whose value is weakened or empty
  - the run asks for one line for each kind with its count
- **X7.** Deriving a CALM field such as `protocol` from qualifiers or tags
  - it would invent what the author did not say
- **X8.** Changing how the other commands read two declarations of one reference
  - this run is about what the CALM documents lose

## Chosen, not confirmed

- **D63.** The label of a relationship is carried as the CALM `description` of the relationship
  - from C4, E53
  - set aside: keeping it only inside the identifier
  - set aside: keeping it in `metadata`, which would weaken what CALM has a field for
- **D64.** Qualifiers, tags, `replaces` and a kind that is not the `node-type` are kept in a `metadata` object under the names ArchiCode writes them. Qualifiers and tags are in sorted order, as in the identifiers, and `replaces` holds what the author wrote
  - from C4, E53
  - set aside: leaving them out with a line
  - set aside: reading a CALM `protocol` out of a qualifier
  - set aside: other names for the keys
  - set aside: qualifiers in the order written, which gives one link two texts in two files
- **D65.** A tag with no value is written with the value null, which the tool accepts, so that the tag is not lost. An empty text is never written
  - from C4, E5, E53
  - set aside: leaving out a tag with no value and counting it as empty
  - set aside: writing it as `true`
- **D66.** Counts of what is left out: views and stories by distinct id, wherever declared; styles one for `atomic`, one for `composite` and one for each entry of `by-qualifiers` and `by-tags`; formatters one for each of `atomic`, `composite` and `link`; facets one for each custom facet; settings one for each of `name`, `current`, `relationships.default-synthetic-label`, `facets.global-enabled` and `facets.directory-name-template`, and one for each entry of `node-types`, `views.labels` and `views.properties`. A key written with its default value counts
  - from C4, D3
  - set aside: counting only values that differ from the default
  - set aside: one line for everything left out
- **D67.** `settings.views.path` counts as only shaping the loading, since it names folders and says nothing of the system. `settings.current` does not: it is told as a setting left out
  - from C4
  - set aside: telling `views.path` as a setting left out
  - set aside: counting `current` as loading
- **D68.** The empty texts have one line with one count, without the names of what holds them
  - from N4
  - set aside: a line for each sort of key
  - set aside: a line naming each element
- **D69.** A declaration lost to another of the same reference is warned of, and the export succeeds with what the other commands read
  - from N3, N4, E54
  - set aside: refusing the workspace with an `error:` line, which would give the tool nothing for a workspace that loads
  - set aside: leaving it unsaid for a later run
- **D70.** The new warning lines come after those of today, which keep their words and order
  - from N4
  - set aside: sorting all the lines by kind of loss

## Facts

- **E52.** Today `export calm` says nothing about what it drops. On a trial workspace with `settings.name`, a declared node type, styles, formatters, a view, qualifiers, tags and a labelled relationship, it printed only the `wrote` line. The file, read afterwards, held no label, qualifier or tag, and a relationship is written with its identifier and type only
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ws/.archicode.yaml export… “wrote ./.runizer/local/try/ws/views-calm”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “val link = json.createObjectNode().put("unique-id", identifier);”
- **E53.** The official tool 1.78.1 reports no error on a CALM 1.4 architecture with a `description` on a relationship and a `metadata` object on a node and on a relationship, nor on a tag whose metadata value is null (tried apart)
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/forms/archite… “- Errors: no (0)”, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/nulls/archite… “- Errors: no (0)”
- **E54.** Declarations that give one reference can lose an element with no word. Two containers `web` of one system in `.archicode.yaml` export as one node (the second), and a system declared both in `.archicode.yaml` and in a manifest exports with the manifest's name and description only. Both runs exit 0 and print only the `wrote` line
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/twins/.archicode.yaml exp… “wrote ./.runizer/local/try/twins/views-calm”, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/shadow/.archicode.yaml ex… “wrote ./.runizer/local/try/shadow/views-calm”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “workspace.appIndex.elementByReferenceIndex.forEach((reference, element) -\>”
- **E55.** The classes read keys that no printed schema lists beyond those of E31: a relationship also takes the singular `qualifier`. Whether the workspace file and a story also take `view`, `story` and `step` was not tried
  - repo:src/test/java/io/morin/archicode/manifest/ManifestSchemaTest.java “// `qualifier` is the singular spelling of the builder (a single text); the schema, written from the getters, leaves it out on purpose”
- **E56.** The loaded model holds defaults the author did not write, a composite style among them, so the model alone does not tell what was written
  - repo:src/main/java/io/morin/archicode/resource/workspace/Styles.java “Style composite = Style.builder()”

## Changed on purpose

- A relationship with a label now has a CALM `description` in the documents of `export calm`
- Nodes and relationships with qualifiers, tags, `replaces` or a kind that is not the node type now have `metadata`
- `export calm` prints new `warning:` lines, on most existing workspaces, for what is left out, weakened, empty or lost to a second declaration
- `shouldGiveEveryElementAndEveryLinkOfTheWorkspace` expects a document with these descriptions and `metadata`; it still proves every element and link
- `shouldKeepAHorizonThatIsNoDateAsTextAndSayIt` expects one more line, for its empty plateau name and horizon
- `shouldGiveTheKindToAnActorThatHoldsAndSayIt` expects one more line, for the kind of the `actor` elements that hold nothing
