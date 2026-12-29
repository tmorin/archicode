# An architect who describes a system in ArchiCode must be able to have it…: design

Run `20261229-an-architect-who-describes-a-fbcb-r03`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

All there is to say is gathered in `CalmMapper.Findings`, which keeps one `sentences()` and so one order (D75).

1. What is written and weakened, in `CalmMapper`. `add` puts the label of a relationship in `description` and builds the `metadata` of D72, with D73 and D74. `metadata.kind` is written only when the `node-type` is not the kind. Qualifiers are sorted as in the identifiers. `replaces` is `Replaces.getWritten()` when the set is a `Replaces`, else the set. `unique-id`s do not change. While writing, it records:

- the `unique-id` of each node or link that holds each of `kind`, `qualifiers`, `tags`, `replaces` (sets, so once over all plateaus);

- each empty text, keyed by owner `unique-id` and key (and tag name or position): name, type, label, qualifier, tag value, entry of `replaces`. `toTimeline` adds the empty name and horizon of a plateau. Descriptions stay with the lines of today;

- each node and link written, to compare declarations with.

2. What is declared and not written, also in `CalmMapper`.

- In each loaded plateau, `toTree` still writes from the index. It then walks `getApplication()` and `getTechnology()` of the workspace beside an identity map of the index, object to reference (never `getReferenceByElement`, which is by equality). An element found there is already written: nothing is done, and its children are walked from that reference, so a root element whose `header.parent` names nothing keeps `<parent>.<id>`. Any other takes its holder's reference, a dot and its `id` (its `id` at the top) and is mapped by the same `add` into scratch maps and a scratch `Findings`, of which only the empty texts join the real ones. Its node and link ids are kept, and after the last plateau its reference is told when one of them is in no document (D76). So a declaration that a later plateau replaces is not told, since the earlier document holds it, and a tag with no value counts, since it is in the node.

- D78 and D80 then add references from the declarations the tree may not hold: those of the workspace file (step 4) and `parsed().elements()` with their nested elements. D80 passes over a reference that a plateau's removals list as removed.

- After each plateau, a node with a holder in its reference and no `composed-of` from it is recorded (D79). This covers a container that stays under a system declared again without it in a later plateau, and a `header.parent` that names nothing.

3. `CalmExportService`, from each loaded workspace: it adds the ids of `getViews()` and `getStories()` to two sets (the singular `view` and `story` are already in them), and the elements of `getRemovals()` (`removed`, layer and reference) to a third, for D80. It calls `workspaceFactory.facts` in place of `plateauTree` (same checks; the tree is `parsed().plateaus()`).

4. `export/WrittenKeys` (new, `@ApplicationScoped`, uses `MapperFactory`), from `readTree` of the workspace file only. After dropping nulls, then empty lists and maps, it counts styles (`atomic`, `composite`, each entry of `by-qualifiers` and `by-tags`), formatters (each of its groups), facets (each of `settings.facets.customs`) and settings (the keys and entries of D66; `manifests.paths` and `views.path` are not counted). An empty or comment-only file gives zero. It also lists the reference, `type` and `replaces` of each item of `application.elements` and `technology.elements`, nested ones included.

Data: the documents gain `description` and `metadata`; nothing stored in the workspace changes, and a new run writes over the files. Failure: `WrittenKeys` reads before the first file is written, so a failure writes nothing; the warnings are queued after the writes, as today, and the exit code stays 0.

Also, outside the files listed for the run: `export.WrittenKeys`, and any nested class added to `CalmMapper`, go into `META-INF/native-image/.../reflect-config.json` (E61). The package `export` now imports `manifest` (the declarations of `facts`), so the container `export` of `docs/architecture/manifests/archicode.yaml` gains that `imports` relationship, and question Q06 of `src/test/javascript/architecture/impact-questions.json` expects `archicode.commandline.export` too, in the same commit. No help text, guide or command reference changes.

Documents: the section `export-calm` of `src/doc/README.adoc` says what is carried, weakened (with the `metadata` names), left out and only loading, and what each line counts or names, and no longer says anything this makes false. The `export calm` section of `src/main/java/io/morin/archicode/CLAUDE.md` names `WrittenKeys` and the rules: a new key of a class the program reads is carried or told, and the test fails until it is; a declaration is judged by what the documents hold, not by the files.

Tests in `CalmExportTest`: the five named by K26 to K31, each seen failing first. The existing expectations that change on purpose (the whole document of every element and link, the extra lines of the horizon and actor tests) are extended, never loosened.

## How each check is answered

- **K26.** Carried values are in the documents: ids, names, descriptions, types, `destination`, `uses`, `applications`, `elements`, the labels as `description`, the plateau keys in the timeline. Kind, qualifiers (the singular `qualifier` is already in the set), tags and replaces are in `metadata` with their lines. Views, stories (with `highlight`), styles, formatters, facets and settings (with `node-types`) have their counted lines. The test names the loading keys of FR17 and expects no line for them. Nothing in that workspace makes the export refuse, so it exits 0
- **K27.** `shop` gets `metadata` \{kind: system, qualifiers: \[a, b\], tags: \{critical: null, zone: public\}, replaces: \[old\]\}; its link gets `description: pays` and its own `metadata`; `bank` (node-type equals kind) and the second link have nothing to hold, so neither key. The identifier code is untouched. The test compares the documents whole and gives them to `CalmTool`
- **K28.** No node-type differs from its kind and there are no qualifiers, tags or replaces; `manifests.paths` and `views.path` are never counted; default styles and formatters are not in the raw tree; no reference is declared twice; the container declared with `header.parent` is held by its system, and every declared element has its node. All sets are empty, so no line; the label is the `description`
- **K29.** Views are a set of ids over every load, so 1; the written `styles.composite` is in the raw tree, so 1; `formatters: {}`, the empty list of facets and the empty `name:` are pruned; the element of both plateaus has one `unique-id`, so qualifiers on 1; patches and headers are read by no count; no element is declared twice or left without its holder
- **K30.** Each of the 8 has its own key in one set that lasts over the plateaus, so the line says 8. None is written: the name falls back to the id, the type to the kind, the label gives no `description`, the qualifier and the entry of `replaces` leave their lists, the tag value is null, the plateau name falls back to its id and the horizon is left out. The empty description is only in today's lines. `CalmTool` judges the documents
- **K31.** The tree holds both unequal `shop.web` and the set keeps one `shop.api`; `bank` of `.archicode.yaml` is in the tree beside the manifest's, which the index keeps. The `web` and the `bank` that the index does not hold are in no document: two lines, application `bank` and application `shop.web`, not `shop.api`, exit 0. The test also holds these cases, each with its exact lines: a system whose only difference in `.archicode.yaml` is a tag with no value that its manifest lacks (told); a system with a container `core` in `.archicode.yaml`, declared again with another name by a manifest of a later plateau (no line on its declarations, one line that `bank.core` is held by nothing); a system that holds nothing, declared again by a manifest of a later plateau with only `type: actor` added (told, both architectures saying `system`); the same with only `type: ""` added (no declaration line, one empty value); two items of one list that differ by `type` alone (told); in a workspace with no plateau, a system with a container, under a `header.parent` that names nothing (one line, that `retial.payments` is declared under `retial`, no line on its declarations and none for its container); a system that a plateau declares and removes with its own patch (no line about it)
- **K32.** The test reads `{"zzz": 1}` into Workspace, Settings and its Manifests, Relationships, Views and Facets, Manifest and Header, Application, Technology, Node for each kind of `NodeKinds`, Relationship, Plateau, Patch and Where, as `EditorFileKeysTest` does, and adds `ManifestKind.values()`. It asserts that these keys are exactly the keys of its table of fates, where each loading-only key is listed by name. View, story, style, formatter, facet and node type keys are under a key classed as left out
- **K33.** The section is rewritten along FR20, with each line in the words of D75, the two on declarations and holders included, and reread for the sentences that say a relationship or a label is not written

## Chosen, not confirmed

- **D71.** What neither the loaded model nor the parsed manifests tell is read again from the raw tree of the workspace file alone, by a new class `export/WrittenKeys`: the counts of styles, formatters, facets and settings, and, for each element reference the file declares, how many times, with the `type` and `replaces` of each
  - from K28, K29, E56, E60, E62
  - set aside: counting from the loaded model, which holds defaults
  - set aside: reading the element manifests again as raw trees
  - set aside: having `ManifestParser`, `ElementIndexFactory` or `LayerLoader` keep what was written, which changes the loading of every command
- **D72.** Contract of the documents: a node is `unique-id`, `node-type`, `name`, `description`, then `metadata` \{`kind`, `qualifiers`, `tags`, `replaces`\}; a `connects` made from a relationship is `unique-id`, `relationship-type`, then `description`, then `metadata` \{`qualifiers`, `tags`\}. Tags are in the order of their keys. A key with nothing to hold is not written
  - from K27, FR12, FR13
  - set aside: writing empty lists and maps
- **D73.** A tag whose value is an empty text is written with the value null, as a tag with no value, and counts both as an empty value and as a tag. An empty qualifier or entry of `replaces` is taken out of its list. The `unique-id` keeps the text as today, so it can still hold `""` inside
  - from K30, K27, D5, D65
  - set aside: leaving out the tag, which loses its name
  - set aside: changing the identifiers
- **D74.** `metadata.replaces` is the value as written, even when it is not a list, with empty texts, nulls and empty lists or maps taken out at any depth
  - from K27, D64
  - set aside: the set of references the model holds, which drops duplicates and entries that are not texts
- **D75.** Contract of the new lines, after today's, in this order, each only when there is something to tell: `views left out of CALM: <n>`, then the same for `stories`, `styles`, `formatters`, `facets`, `settings`; \`\` `kind` kept only as metadata in CALM: \<n\> \`\`, then the same for `qualifiers`, `tags`, `replaces`; `empty values not written in CALM: <n>`; \`\` not every declaration of \<layer\> `<reference>` is written in CALM \`\`; \`\` \<layer\> `<reference>` is declared under `<parent>`, and a CALM document writes it with nothing that holds it \`\`. The last two go application before technology, by reference
  - from K29, K30, K31, D70
  - set aside: one line for all that is left out
  - set aside: sorting today's lines with the new ones
- **D76.** Each element of the two layer trees of each loaded plateau that the index does not hold, looked up by identity, is turned into its node and links by the code that writes, under its holder's reference, a dot and its `id` (its `id` at the top). Its reference is told as not all written when no CALM document of any plateau holds an equal node with all those links. An element the index holds is written, under the reference the index gives it, and is compared with nothing
  - from K31, FR18, E64, E65
  - set aside: building every reference from the walk of the tree, which misnames an element whose `header.parent` names nothing
  - set aside: comparing the forms in the files, which is blind to plateaus and to a tag with no value
  - set aside: judging each plateau alone, which calls unwritten a declaration that the document of an earlier plateau holds
- **D78.** Equality sees neither `type` nor how `replaces` is written. So for a reference that has a written node, that `.archicode.yaml` declares and that is declared twice or more (there, or also in a manifest of any plateau), each written non-empty `type` must be the `node-type` of a written node of that reference and each non-empty entry of `replaces` must be in one, else the reference is told by the line of D76. A type `actor` is also held when the actor line of that node is told. An empty `type` written there is not looked for: it is counted with the empty values, once under its node
  - from FR18, FR16, E59, E62, E63, E66, D71
  - set aside: excusing every `actor`, which loses without a word one added to an element that holds nothing
  - set aside: telling a declaration that only adds an empty `type`
  - set aside: leaving a difference of `type` alone as a limit
  - set aside: making equality see `type`, which reorders the output of other commands
- **D79.** A written node whose reference is that of a holder, a dot and its own `id`, and that no `composed-of` of its document holds, is told once by the last line of D75. A `header.parent` whose nesting is written gets no line, as FR17 asks; one whose nesting is in no document is not only loading
  - from C4, FR17, FR18, E64, E65
  - set aside: refusing the workspace with an `error:` line, when the other commands load it
  - set aside: leaving it for a later run
- **D80.** A reference that a manifest declares, in any plateau, that has no node in any document and that no `REMOVE` patch took out is told by the line of D76
  - from C4, FR17, FR18, E60, E67
  - set aside: trusting the loaded tree to hold every declared element
  - set aside: telling an element that a patch of its own plateau removes, which is the effect of a patch
- **D77.** The test of C4 takes the keys from the reader itself (the known keys it lists when it refuses `zzz`), for each class read key by key, and holds one table that gives each `class.key` its fate. The workspaces of the new tests are written by the tests, so no file is added under `src/test/resources`
  - from K26, K32, FR19
  - set aside: the printed schemas, which hide keys
  - set aside: reflection over the fields, which misses the accepted spellings
  - set aside: a fixture shipped in the repository, which the command line and the editor would both have to load

## Ways set aside

- counting from the loaded model alone
  - it holds defaults the author did not write
- comparing the declarations as the files write them
  - it has to repeat the rules of reading (empty values, spellings, tags of kind), it calls unwritten what an earlier plateau's document holds, and dropping nulls hides a tag with no value
- building every reference from the walk of the loaded tree
  - an element whose `header.parent` names nothing is at the top of the tree and written as `<parent>.<id>`: it and what it holds would be told under references that do not exist
- recording the lost declaration where the index overwrites it
  - it changes a class that every command uses, and it cannot say whether a document of another plateau holds the declaration
- making equality of elements see `type`
  - its hash orders the output of other commands
- writing each element with the mapper of the project into `metadata`
  - it writes what CALM already has a field for and drops empty values without a word

## Chosen while coding, not confirmed

- **D81.** A tag whose name is an empty text stays in `metadata.tags` under that name, because leaving it out would lose its value
  - by T1
  - from E58, D65, D73
  - set aside: leaving out the tag, which loses its value with no line to say so
- **D82.** An empty qualifier is kept under its owner and `qualifiers` only, with no position in the list
  - by T2
  - from E68, FR16
  - set aside: its position in the set, which can change when a patch changes the other qualifiers, so that one value would be counted twice
- **D83.** `WrittenKeys.count(workspacePath)` returns a map from `styles`, `formatters`, `facets` and `settings` to a number. `CalmExportService` puts it in `CalmMapper.Findings.leftOut`, beside the numbers of views and stories, and `sentences()` gives the order of the six lines
  - by T3
  - from D71, D75
  - set aside: a nested record of the four counts, which would be one more class to declare for the native image
- **D84.** The test of the check also holds the workspace of F13, read from files, beside the data test of the comparison, so that an export that never passes it the declared references fails
  - by T4
  - from E69, F13, D80
  - set aside: the data test alone
- **D85.** The `composed-of` looked for is the one from the holder that the node's reference names, told by its identifier; the holder is the reference without a dot and the element's own `id`
  - by T7
  - from D79
  - set aside: reading the contained nodes back out of every `composed-of` of the architecture
  - set aside: cutting the reference at its last dot, which invents a holder for an `id` that holds a dot
- **D86.** The test also reads `Styles` and `Formatters` for their keys and classes their seven groups as left out, so that a new group fails it
  - by T5
  - from E73, FR19, D77
  - set aside: only the classes the task lists, under which a new group passes the test and is dropped in silence
- **D87.** `Node.kind` is added to the names by hand, since the reader of a node takes `kind` before it lists the keys it knows. It is classed weakened, as is `Plateau.horizon`: each has a CALM field in some cases only
  - by T5
  - from K32, D77
  - set aside: leaving `kind` out, though the program reads it on every nested element
- **D88.** The test also checks that its workspace writes each name of the table (a `key:`, or the `header.kind` of each kind of manifest), so that a key added to the table has to be set there too
  - by T5
  - from K26, FR19
  - set aside: trusting by reading that the workspace sets every key
- **D89.** The manual gives the warning lines as one listing, in the order the program prints them, then explains them by sort. It says that the empty values are counted by place, each once whatever the number of plateaus
  - by T6
  - from K33, FR20, E74
  - set aside: the lines quoted inside running sentences, which would not show their order
  - set aside: counted by value, which is not what the program keeps

## Facts

- **E57.** The workspace file also takes the singular spellings `view` and `story`: an unknown key is refused with the list of the known ones, which names both
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/unknown/.archicode.yaml e… “(known: application, formatters, settings, stories, story, styles, technology, view, views)”
- **E58.** The official tool reports no error and no warning on `metadata` with `replaces` holding an object and a number, a tag with the value null, tags keyed `unique-id`, `nodes` or an empty text, and a relationship with `description` and `metadata`
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/meta/architec… “- Errors: no (0)”
- **E59.** `type` is left out of the equality of elements, so a set of the loaded tree keeps only one of two declarations that differ by `type` alone
  - repo:src/main/java/io/morin/archicode/resource/element/AbstractElement.java “@EqualsAndHashCode.Exclude”
- **E60.** `WorkspaceFactory.facts` is public and gives the tree of the plateaus and what the manifests declare, without loading a plateau
  - repo:src/main/java/io/morin/archicode/workspace/WorkspaceFactory.java “public record Facts(ManifestParser.Parsed parsed, String current, List\<Path\> manifestFiles) \{\}”
- **E61.** A test fails for any class of the program that `reflect-config.json` does not name
  - repo:src/test/java/io/morin/archicode/NativeReflectionConfigTest.java “(allDeclared\* and allPublic\* members): ”
- **E62.** Manifests already refuse a reference declared twice in one plateau, so two declarations of one plateau can lose one in silence only when `.archicode.yaml` declares the reference
  - repo:src/main/java/io/morin/archicode/manifest/ManifestParser.java “whichever way it is declared (a manifest of its own, an element nested in another, a manifest”
- **E63.** `replaces` is compared as the set of its references, whatever was written, since `Replaces` is a set that keeps the written value apart
  - repo:src/main/java/io/morin/archicode/resource/element/Replaces.java “public class Replaces extends LinkedHashSet\<String\> \{”
- **E64.** An element a manifest declares is added to the set of its holder, or of its layer, beside what is already there, so the loaded tree holds both of two unequal declarations of one reference while the index keeps one
  - repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java “root.getElements().add((Node) appCandidate.getElement());”
- **E65.** When `header.parent` names nothing in a workspace with no plateau, the element is indexed and written as `<parent>.<id>` and no element holds it, while one of a kind its layer holds at the top still joins the layer's tree; `export calm` says nothing of the parent
  - repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java “val parentCandidate = index.elementByReferenceIndex.get(appCandidate.getParent());”, repo:src/main/java/io/morin/archicode/workspace/ElementIndexFactory.java “\} else if (Nesting.holdsAtTheTop(root, appCandidate.getElement())) \{”, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ghost/.archicode.yaml exp… “warning: no description: application `retial.payments`”
- **E66.** A system of `.archicode.yaml` that a manifest of a later plateau declares again with only `type: actor` added is written `system` in both architectures
  - command:node -p "const d='./.runizer/local/try/'; JSON.stringify(Object.fromEntries(\['actor/views-ca… “"actor/views-calm/next":\["application:desk system"\]”
- **E67.** An element that a plateau both declares and removes with its own patch is in no architecture, and the load records the removal
  - command:node -p "const d='./.runizer/local/try/'; JSON.stringify(Object.fromEntries(\['actor/views-ca… “"gone/views-calm/baseline":\[\],"gone/views-calm/next":\[\]”, repo:src/main/java/io/morin/archicode/workspace/LayerLoader.java “if ("REMOVE".equals(report.path("operator").asText()) \&\& report.has("removed")) \{”
- **E68.** The qualifiers of an element or a relationship are read into a set, so each holds the empty text once at most
  - by T2
  - repo:src/main/java/io/morin/archicode/resource/element/AbstractElement.java “Set\<String\> qualifiers = new LinkedHashSet\<\>();”, repo:src/main/java/io/morin/archicode/resource/element/application/Relationship.java “@JsonDeserialize(as = LinkedHashSet.class)”
- **E69.** With no patch, a workspace with a plateau can lose a container declared by its own manifest under a system that `.archicode.yaml` and a manifest declare identically: the export now tells application `bank.core`
  - by T4
  - repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java “assertEquals(List.of(notEvery("application", "bank.core")), lost(child), child);”, command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …
- **E70.** No shipped workspace of `SHIPPED`, nor any hard case of the same test, gets a line of the new kind (seen with a temporary print of those lines, since removed)
  - by T7
  - command:./mvnw -o test -B -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false "-D…
- **E71.** The export needed no correction: a workspace that sets every key the program reads gets each carried or weakened value in its documents and a counted line for each kind left out or weakened, and no line for a key that only shapes the loading
  - by T5
  - command:./mvnw -o test-compile pmd:check surefire:test -B -q -Dplugin.asciidoctor.skip=true -Dsurefi…, repo:src/test/java/io/morin/archicode/cli/CalmExportTest.java “warning: settings left out of CALM: 9”
- **E72.** The official tool reports no error on the three architectures and the timeline of that workspace, checked by lines added to the test for one run and then taken out
  - by T5
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …
- **E73.** The export counts styles and formatters group by group from a fixed list, so a group that one of these two classes gained would be neither counted nor said unless someone adds it
  - by T5
  - repo:src/main/java/io/morin/archicode/export/WrittenKeys.java “present(file, "/formatters/atomic", "/formatters/composite", "/formatters/link"),”
- **E74.** A reference declared in a plateau and again in one of its descendants is an error of the manifests, so a later manifest cannot silently redeclare with another `type` an element that an earlier manifest declares
  - by T6
  - repo:src/main/java/io/morin/archicode/manifest/ManifestParser.java “then the references declared twice in a plateau, then those declared again in an ancestor, one sentence each.”

## Architecture

Written in `docs/architecture/manifests/archicode.yaml`, in the project.
