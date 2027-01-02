# An architect opens in ArchiCode an architecture written in CALM, without…: design

Run `20270101-an-architect-opens-in-2a2e-r03`, of a [wave](../../wave.md). Also: [result](result.md), [needs](needs.md), [plan](plan.md).

\*\*Today is not enough.\*\* The export writes back every kept name and the first label of an `interacts` (E51, E52). The workspace id is only on the first node (E54). Once an element is gone, nothing says what its tags held, or whether a name ever had a target (E55).

\*\*Components.\*\* `importer/CalmImportMapper` records what only the import knows. `export/CalmNames` (new) finds the names in an architecture, for both sides. `export/CalmOverlay` takes out, splits, gives unique identifiers and collects sentences. `CalmMapper` and `CalmExportService` carry them to the warnings. `CalmExportRecord` does not change.

\*\*Import.\*\* In `manifest()`, every element gets `calm.workspace` (D49) and, when not empty, `calm.imported` (D50). `dangling` is `CalmNames.unresolved(model.document())`: entries `["node",x]`, `["relationship",x]`, `["interface",node,x]`, checked against what the start declares, with no cascade. `tagged` is the identifiers of `unheld` and of the shells whose `nodes` is not empty. `CalmTags` gets `IMPORTED`, with `imported` in `RESERVED` and in `OF_AN_ELEMENT`. `CalmOverlay` reads it with a shape check, so a cut tag is today's `error:` line.

\*\*Export, in this order, all in memory before any write:\*\*

1. `CalmMapper.toTree` walks the elements sorted by reference, and `Kept.links` keeps insertion order.

2. Nodes get their final `unique-id` (D53), and copied interfaces are renamed (D54). `ids` then rewrites the ends of the links.

3. Links of an `interacts` are grouped into sets that agree (D52). The set with the first member keeps the identifier; each other takes the hash the export gave its first link.

4. `CalmNames.prune`: first node and interface names, then relationship names in decisions and flows. It marks what it took a name from, and leaves out only a marked thing that CALM would refuse, or a shell (a `composed-of` or `deployed-in` that `shells()` put together) with no member (D51, D56). Anything else, empty or odd as it may be, is not touched.

5. Relationships get unique identifiers (D53).

6. Each identifier of `tagged` that is not written and not already told gets its line. If no element has `calm.moment.baseline` and `document` is not empty, one line lists it, and D55 applies. Last, a line saying that a relationship is left out is dropped when a written relationship has its `unique-id`, as for a copied manifest of a container.

`Findings` gets a sorted set of these sentences, printed after today's, each once even with several architectures.

\*\*Warning lines\*\* (after `warning: `):

- the flow `F` is left out of CALM: no transition of it names a relationship that is left

- the relationship `R` is left out of a transition of the flow `F`: there is no such relationship

- the node `N` is left out of the relationship `R`: there is no such node

- the relationship `S` is left out of the relationship `R`: there is no such relationship

- the interface `I` is left out of the relationship `R`: the node `N` has no such interface

- the relationship `R` is left out of CALM: it names `N`, and there is no such node

- the relationship `R` is left out of CALM: no member of it is left

- the relationship `R` is left out of CALM: the record of the grouping is gone, and every member of the node `N` is written in another relationship

- the relationship `R` is gone with the element that held it in its tags

- the values of the whole document are gone with the element that held them: `adrs`, `flows`, the order and grouping of the members

- the links of the relationship `R` differ: it is written as \<n\> relationships

- more than one node has the `unique-id` `X` in its tags: one keeps it (the same for `relationship`)

- the interface `I` of the node `N` is written as `J`: another node has that `unique-id`

\*\*Data.\*\* Only the tags of newly imported workspaces change. `import calm` is supposed to be in no release. A workspace imported by the earlier build of this branch still exports, but it has no list of names that named nothing (they are left out and told), and removing its first node still gets the refusal: import it again. Coming back: revert the commit and import again, since the earlier export would write `calm.imported` as a key `imported`. A workspace with no `calm.` tag takes today's path.

\*\*Load and failure.\*\* Names are looked up in sets, in time linear in the document. The tag grows as elements times names (not measured); the import's existing manifest size limit covers it. A failure writes nothing, as today.

\*\*Files, beyond those of the run's line:\*\* `importer/CalmImportMapper`, `export/CalmTags`, `export/CalmOverlay`, `export/CalmNames` (new), `reflect-config.json` (the new class and its nested ones), `src/test/resources/calm/expected/` (regenerated with `-Darchicode.golden.regenerate=true`), `CalmImportTest`, and `src/main/java/io/morin/archicode/CLAUDE.md` (tags and export).

\*\*Existing tests that change on purpose, each proving the same criterion:\*\* `shouldHoldAnArchitectureAsElementsLinksAndTags` also expects `calm.workspace` and `calm.imported` on `shop.api` (E58). `shouldKeepInTagsWhatTheModelWouldNotGiveBack` also sets `calm.imported` aside. `shouldRefuseToExportAgainWithoutOneWorkspaceId` removes the id from both elements, and for two ids replaces the one of `bank`.

\*\*Manual\*\* (`[[export-calm]]`): the lines above, and what a new export of a changed imported workspace leaves out. That is: names of removed things, relationships and flows from which this leaves nothing CALM accepts, what only the tags of a removed element held, and the values of the whole document with the first node, the grouping of the members included (several `composed-of` or `deployed-in` of one node are then written as one). What was already empty at the start stays. `[[import-calm]]` names `calm.imported` and says that `calm.workspace` is on every element.

## How each check is answered

- **K18.** The model wins over the tags, and a new link has its hashed `connects`. E52 saw it work today, so the test is expected to pass before the change. It compares the whole earlier and new documents and validates the new one. D49 and D50 add tags only, never fields of CALM
- **K19.** A removed link is not in `tagged`. `prune` takes its transition out of the flow and tells flow and relationship. With the second gone, both names are taken out of the kept flow, which has no transition left: it is left out with its own line, and the emptied `flows` key is removed. The unchanged import has no `warning:` because nothing is unresolved
- **K20.** The emptied `composed-of` and `deployed-in` are left out with 'no member of it is left'. The link between layers, held in tags, is left out naming the removed node. The moved link loses `interfaces` with its line. Every kind of name that the tool checks is covered (E60). The names of decisions, which the tool does not check, and what was already so at the start are seen by the test itself, on three starts. (1) The main one names the CALM `$schema` and holds three names that name nothing: the node `nobody`, a relationship in a flow transition and an interface at the end of a link. All three stay with no line, and the errors of the tool are compared by their message alone, since removals shift the places. (2) An `options` architecture with no `$schema`, which the tool accepts: a node and a relationship that a decision names are removed, and the test compares the decision in the exported document and its two lines. (3) One with an `interacts` and a `composed-of` of `nodes: []` and a flow of `transitions: []`: its unchanged import comes back as it was, with no `warning:` (E61, D51)
- **K21.** Every other element still has `calm.workspace`, so the record allows the write. No element has the baseline and `calm.imported.document` is not empty, so the line lists `flows` and `adrs`. D55 keeps an `options` document from getting the 1.4 `$schema`. The start of the test also holds a system with two `composed-of`: the second is left out with the line of D56, and its members are in the first
- **K22.** The relationship's identifier is in `tagged` on the elements that stay, and it is not in the output: one line names it
- **K23.** `shop` is the first member and keeps `customer-uses` with `uses`; `bank` gets the hashed identifier with `pays`, and a line names `customer-uses`. With equal labels, one tag with two values also makes two sets, each with its value
- **K24.** The copied link comes after the original and gets its hashed identifier. The copied node gets its export identifier, and its interfaces are renamed when it has some (D54, E56). One line names each shared identifier. The test copies a manifest that has an interface, and the manifest of a container without its children: the empty `composed-of` of that copy is not written, and the test asserts that no line says a relationship whose `unique-id` is written is left out
- **K25.** `[[export-calm]]` of `src/doc/README.adoc` gives each line of the list in the approach, that of D56 included, and what a new export leaves out

## Chosen, not confirmed

- **D49.** The import writes `calm.workspace` on every element, not on the first node only, so the id and the record still work after any element is removed. An element copied in from another imported workspace brings a second id: the export into the earlier folder is then refused and nothing is lost
  - from FR14, E54, D47
  - set aside: the id on two elements: both can be removed
  - set aside: a record that accepts on digests alone: the imported files could be written over
  - set aside: a file of its own beside the workspace
- **D50.** New contract: the tag `calm.imported`, the same on every element, coded as any `calm.` value: `{"dangling": names that named nothing at the start, "document": the names of the keys kept for the whole document, `members` among them when an order is recorded, "tagged": identifiers of the relationships written in tags, whole or for some members}`. An empty part is left out, and the tag too when all are. `imported` becomes a reserved name, so a CALM key of that name is encoded. Cost: its size is the elements times these names, and the editor shows it
  - from FR13, FR15, FR16, E55, E54, D9
  - set aside: a file beside the workspace, or lines in the record: the need keeps this in tags, and the record belongs to one export folder
  - set aside: a note only on the elements that a relationship names: removing all of them loses the warning
  - set aside: the export guessing which names never named anything: it cannot tell them from removed ones
- **D51.** One class, `export/CalmNames`, knows where CALM names another thing: ends and interfaces of `connects`, actor and nodes of `interacts`, container and nodes of `composed-of` and `deployed-in`, nodes and relationships of decisions, transitions of the flows of the document. The import asks it what names nothing in the start, without removing anything; the export takes out what names nothing and is not in that list. Only what this export emptied or broke is left out: a `connects`, `interacts`, `composed-of`, `deployed-in` or flow from which a name was taken out here and that CALM refuses without it, and a `composed-of` or `deployed-in` kept on its container (it had a member at the import) that neither the model nor its tags give a member. What was already empty or incomplete at the start, such as an `interacts` with `nodes: []` or a flow with `transitions: []`, is written as it was, with no line. An `interfaces` or `flows` key is removed only when this emptied it. A decision stays with an empty list. A line saying that a relationship is left out is printed only when no relationship of the exported document has its `unique-id`
  - from FR11, FR12, FR13, D46, N3, E52, E53, E60, E61
  - set aside: one list of names in the import and another in the export: they would drift, and an unchanged import would lose names
  - set aside: leaving out every empty or incomplete thing, whatever caused it: an unchanged import would lose what its start held
  - set aside: leaving out a decision whose lists are empty: CALM accepts it
- **D52.** The links of one `interacts` from one actor are taken in the order of their members; each joins the first set with the same label (or none, for all) in which no tag, `calm.` or not, has another value. A set is written from all the tags of its links, not from those of its first link alone as today. Qualifiers are united, as today
  - from FR17, D43, E51
  - set aside: agreement on the label alone: one value of a tag would be lost
  - set aside: one set for each link: a single change would undo the whole grouping
- **D53.** A shared `unique-id` stays with the first claimant: nodes by the identifier the export gives them; relationships, first the links by source identifier then place in that element (so a link added to that element after the original does not take its place), then those held in tags, by holder. An identifier already taken gets `-2`, `-3`. A relationship held in tags with no identifier of the export gets one made the same way, as sort and hash
  - from FR18, D48, E59
  - set aside: the order of the hashes: a copied link could take the identifier, and a flow would then point at the copy
- **D54.** On a node that does not keep its `unique-id`, an interface whose `unique-id` the keeper also has is written `<interface>:<identifier of the node>`, the links that end on that node follow, and a `warning:` says so
  - from FR18, C8, E56
  - set aside: leaving the interface out: the copy and its links would lose it
  - set aside: writing it twice: the official tool refuses
- **D55.** When the values of the whole document are gone and `calm.imported` lists `$schema` among them, the export writes no `$schema`: this is an `options` architecture that the official tool accepts only without the CALM 1.4 one
  - from FR14, E57, D10
  - set aside: writing the 1.4 one: the official tool would stop on the export
- **D56.** When the record of members is gone with the values of the whole document, a later `composed-of` or `deployed-in` of a container is left empty because the first one received all its members. Its line then says so, and not that no member is left: `the relationship R is left out of CALM: the record of the grouping is gone, and every member of the node N is written in another relationship`
  - from FR12, FR14, D10, E57, E62
  - set aside: the line `no member of it is left`, explained in the manual only: the architect would look for a removal they did not make
  - set aside: the record of members on other elements too: the wave keeps the values of the whole document on one element (D10)

## Ways set aside

- leaving the import as it is and changing only the export
  - after the first node is removed there is no workspace id (FR14), and nothing left to say what a removed element held (FR16) or which names never had a target (FR13)
- a file of the import beside the workspace, listing ids, names and relationships
  - the need keeps what CALM holds in the tags; it would be a second format that a copy of the manifests can leave behind
- keeping these lists in `.archicode-calm.json`
  - a first export into a new folder would warn of nothing, and the record would change format
- comparing the new export with the earlier file of the folder to find what was lost
  - it depends on an earlier export into that folder, and cannot tell an edit from a loss
- moving the values of the whole document to another element, or copying them on all
  - the wave chose one element for them (D10); their loss is told

## Chosen while coding, not confirmed

- **D57.** `shouldShowAnEditOfTheWorkspaceInTheNextExport` starts from the test's `everyField()` architecture, without `options`, so that "the rest as before" covers flows, controls, adrs, metadata, protocol, interfaces, nesting, hosting and an `interacts`
  - by T1
  - from K18, FR10
  - set aside: the two-system `SHOP` document: it holds almost nothing that an export could lose
  - set aside: extending `shouldExportAgainIntoTheSameFolder`: the check names its own test
- **D58.** In the `document` list of `calm.imported`, a key of the CALM document named `members` is written `%6Dembers`; `members` there always means the order of members. Without this, the warning would word that key as the order, or not name it
  - by T2
  - from E63, D50, FR15
  - set aside: listing both as `members`: the warning could name what was not there and omit what was
  - set aside: another part of `calm.imported` for the order: D50 puts `members` in `document`
- **D59.** The warning on the values of the whole document lists the keys in the order of their names, then `the order and grouping of the members`
  - by T2
  - from D50, FR15
  - set aside: the order of the keys in the imported document: the union of the tags of several elements has none to keep
- **D60.** `calm.imported` has a third part, `absent`, which holds `$schema` when the document had none and the export is to write none; `document` then does not list it. This departs from the words of T2 and adds a part to the contract of D50: the export still writes no `$schema` (D55), and the warning names only a `$schema` that the start held
  - by T2
  - from E64, D50, D55, C8, F2
  - set aside: listing it in `document` as T2 words it: the warning would name as lost something the start did not have
  - set aside: a marked name inside `document`: a key of the document could have the same name
- **D61.** The `absent` part of `calm.imported` also holds `relationships` when the document had no such key, so the export does not write an empty list once the first node is removed
  - by T3
  - from E65, D60, FR10
  - set aside: leaving it: the export would differ, with no warning, on something the architect did not change
- **D62.** A relationship or a flow that is left out whole gets only its own line: the names taken out of it are not also told, and a `connects` that lost both ends names the first
  - by T3
  - from D44, D46, FR12
  - set aside: a line for each name too, about a thing the document no longer holds
- **D63.** Two links of one `interacts` have another value for a `calm.` tag when the texts of the tag differ, not only their decoded values: `1.5` and `1.50` give two relationships, so each value is written as it is
  - by T4
  - from D52
  - set aside: comparing the decoded JSON: equal numbers written differently would join, and one of the two texts would be dropped without a word
- **D64.** A thing whose tags give no `unique-id` claims after all those whose tags give one. When its export identifier is taken, it gets `-2`, `-3` with no `warning:` line
  - by T5
  - from E66, D53, D48, FR18
  - set aside: one pass in the order of the export identifiers: a thing added since could take the identifier that a flow names, and the line would say that the tags of two things gave it
- **D65.** A relationship held in tags that loses a shared `unique-id` is written as its sort (the first key of its `relationship-type`, else `relationship`) and the hash of the holder's export identifier and the shared `unique-id`
  - by T5
  - from D53
  - set aside: hashing the whole relationship too: the identifier would change with each change of its members
- **D66.** A line about a name taken out of a relationship that stays gives the identifier the relationship is written with, not the shared one it lost. So `CalmNames.prune` runs the claim after it has left relationships out and before it tells about the others
  - by T5
  - from FR12, D53
  - set aside: the shared identifier: for a link copied to a node without its interface, the line would say that the original lost an interface that it still holds
- **D67.** The manual does not say that several `composed-of` or `deployed-in` of one node are then written as one, as T6 words it. It says that the first takes every member the model holds, and that a later one keeps only its members written in tags, or is left out
  - by T6
  - from E67, K25, D56
  - set aside: the words of T6: false for a later relationship that has members in tags
- **D68.** The manual states this limit: two nodes with two `unique-id`s and one interface of the same `unique-id` are written as they are, and the official tool refuses them
  - by T6
  - from E68, E56, D54
  - set aside: saying only what is renamed: the reader would think that every shared interface identifier is handled

## Facts

- **E56.** The official tool counts the `unique-id` of an interface with those of the other things: two nodes with one interface `https`, as a copied manifest would give, are refused
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/copy.architec…
- **E57.** The order and grouping of the members of a relationship, where they are not the model's, are kept with the values of the whole document, on the first node only
  - repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “baseline.set("members", members);”
- **E58.** A protected test compares the exact tags of an imported element that is not the first node, so any tag added to every element changes what it expects
  - repo:src/test/java/io/morin/archicode/cli/CalmImportTest.java “Map.of("calm.unique-id", "\\"api\\"", "calm.interfaces", "\[\{\\"unique-id\\":\\"https\\"%2C\\"port\\":443\}\]"),”
- **E59.** The export loses the order in which links are written: it keeps their tags in a `HashMap` and their relationships sorted by a hash
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “this(new HashMap\<\>(), new HashMap\<\>());”, repo:src/main/java/io/morin/archicode/export/CalmMapper.java “val links = new TreeMap\<String, JsonNode\>();”
- **E60.** The official tool reports a name that names nothing at the ends and link-end interfaces of `connects`, at the actor, container and members of the other relationships and in the transitions of flows. It reports none in a decision of an `options` relationship, and accepts a decision with empty lists (tried on a document with no `$schema`)
  - command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/dangling.arch…, command:node node\_modules/@finos/calm-cli/dist/index.js validate -a .runizer/local/try/decision.arch…
- **E61.** Today an `interacts` and a `composed-of` with `nodes: []` and a flow with `transitions: []`, already so in the imported document, come back as they were from an import and an export, which prints no `warning:`
  - command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/empty-start.arch…, command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/empty-ws/.archicode.yaml …, repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “if (from == null \|\| !list.isArray() \|\| list.isEmpty()) \{”
- **E62.** Without the record of members, the export gives every member the model holds to the first `composed-of` (or `deployed-in`) of a container, so a later one with no member of its own in tags is left empty
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “A member that no record names goes to the first of them.”, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “own.addAll(unrecorded);”
- **E63.** The import keeps every key of a CALM document but `$schema`, `nodes` and `relationships`, whatever its name, so a document may hold a key named `members`, the name `calm.imported` gives the recorded order of members
  - by T2
  - repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “.filter(field -\> !NOT\_OF\_THE\_DOCUMENT.contains(field.getKey()))”
- **E64.** `calm.moment.baseline` already names, in a list `absent`, what the imported document did not have, `$schema` included
  - by T2
  - repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “baseline.putArray("absent").add(SCHEMA\_KEY);”
- **E65.** The only note that an imported document had no `relationships` key was in `calm.moment.baseline`, which goes with the first node
  - by T3
  - repo:src/main/java/io/morin/archicode/importer/CalmImportMapper.java “baseline.putArray("absent").add("relationships");”
- **E66.** An imported document may already use identifiers of the form the export makes, so a thing added since can have as its export identifier one that a tag gives to another thing
  - by T5
  - repo:src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java “// what an export wrote from a workspace written by hand: its identifiers and its metadata are now the start”
- **E67.** Once the record of members is gone, the first `composed-of` or `deployed-in` of a node receives every member the model holds, and a later one is still written when it has members of its own in tags
  - by T6
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “val own = new LinkedHashSet\<\>(texts(body.get(NODES)));”, repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “own.addAll(unrecorded);”
- **E68.** The export renames an interface only on a node whose tags give a `unique-id` that it did not keep
  - by T6
  - repo:src/main/java/io/morin/archicode/export/CalmOverlay.java “if (kept == null \|\| kept.equals(id)) \{”
