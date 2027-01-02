# An architect opens in ArchiCode an architecture written in CALM, without…: needs

Run `20270101-an-architect-opens-in-2a2e-r05`, of a [wave](../../wave.md). Also: [result](result.md), [design](design.md), [plan](plan.md).

> An architect opens in ArchiCode an architecture written in CALM, without describing anything twice: a command imports CALM 1.4, an architecture alone or a timeline with its architectures, into a new workspace. What CALM holds and ArchiCode has no place for (points of access, controls, flows, links to decisions, protocols, metadata) is kept in the tags of ArchiCode, and the existing export puts it back in its place in CALM. So what is imported and then exported is accepted by the official tool of CALM and says the same thing as at the start, for the official examples of CALM too. What is weakened or lost is always told to the user, in both directions. It stays simple: no new kind of thing in the model of ArchiCode, no engine of rules, no button in the editor.

## What this run does of it

A timeline in which a node leaves and comes back, or moves to another holder and back, is imported into a workspace that loads and is exported saying the same thing, accepted by the official tool; the import says when a later plateau holds the node under another reference (D14). An unchanged import of such a valid timeline exports with no `warning:`. `diff` against a moment that a plateau stands on names no change that the architectures lack. In the other direction, or between alternative moments, it can after a move, as for any moved element: C15 is not asked there, and the manual and an import warning say so. The tests use timelines written for them: nothing here needs the official repository.

- **C7.** `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name
  - from N4, N2, E6, E8, E9, E16, D14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **C8.** The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`
  - from N4, N3, E5, D6
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`
- **C15.** In an imported timeline, `diff` between two moments whose architectures say the same of the whole document names as changed no element and no link whose node or relationship is the same in both
  - from N1, E12, E29, D13
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- **C17.** A timeline in which a node leaves and comes back in a later moment, or moves to another holder and back, is imported into a workspace that loads and is exported saying the same thing as at the start
  - from N1, N3, E26, D2, D14
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereANodeComesBackOrMoves`

## Functional requirements

- **FR15.** A timeline in which a node comes back, or moves to another holder or layer (back again or not, along one chain of moments or between alternative ones), is imported with exit 0, and every plateau of the workspace loads
  - from C17, D14, D93
- **FR16.** Each plateau holds in the model what the architecture of its moment says: its nodes and no other, each once, under the holder the model can give it (D93, D105), with its `unique-id`, and with links and hosts that point at each node where it now is. This holds too for a node that leaves its holder in the moment the holder leaves
  - from C17, D14, D93, D105
- **FR17.** An element that would take a reference already declared in a plateau under it takes the element id `x-2`, then `x-3`, skipping an id that another element of the same holder has, and keeps its `unique-id`
  - from C17, D14
- **FR18.** `diff` of a moment against any moment it stands on, directly or further down, shows no element and no link as new, removed or changed that the two architectures do not differ in, after one change of reference or several, as D94 reads it, but for a node that has two layers (D93) and the links that end on it. This holds for what a moved node holds, for its links and hosts, and for the node that keeps the values of the moments
  - from C15, D93, D94, D96, D105
- **FR19.** An unchanged import of such a valid timeline exports with exit 0 and no `warning:` line: the timeline and each architecture say the same as at the start, the official tool accepts them, and no `metadata.replaces` is added
  - from C17, C8
- **FR20.** For each node that a plateau holds under another reference or layer than the last plateau under it that held it, the import prints one `warning:` line with the node's `unique-id`, the plateau, and the reference and layer it has there. A plateau that only inherits it adds no line
  - from C7, D95
- **FR21.** When a node has more than one reference or layer in the timeline, alternative moments included, one `warning:` line says that `diff` against a moment that is not stood on can show changes the architectures do not have. When a node has two layers, a line also says that `diff` shows it as removed and new. A timeline with neither prints no such line
  - from C7, D93
- **FR22.** `export calm` leaves out of `metadata.replaces`, with no warning, an entry that names an element of the same `calm.unique-id`. Any other entry, such as one the architect wrote to another element, is still written with today's `replaces` warning
  - from C8, D11
- **FR23.** The manual and the help of `import calm` no longer say that a moving or returning node is refused. The manual also says that such a node can be held under another reference, what `diff` then shows (`moved` rows and ignored entries of `replaces`), that a moment not stood on can show changes the architectures lack, that a node has one layer over a timeline, that a host held by nothing in one moment hosts nothing in any, and that a node hosted in one moment and a host in another shows as removed and new
  - from C7, D14, D93, D94, D105

## Non-functional requirements

None is written.

## Checks

- **K38.** In a timeline where `b` leaves and comes back twice, `web` moves from `a` to `b` with what it holds and back, and the first node of the first architecture moves under another and back: do the import and the export exit 0, does every plateau load, and do the exported timeline and architectures say the same as at the start, pass the official tool, and come with no `warning:` line and no `metadata.replaces`?
  - from C17, C8, FR15, FR19
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereANodeComesBackOrMoves`
- **K39.** The same question for a timeline where a hosting is added on nodes already there then removed, a host at the top gains a holder, a node is hosted in one moment and a host in another, two alternative moments place one node under different holders, a hosted application moves to another holder, and a node leaves its holder in the moment the holder leaves
  - from FR15, FR19, D93, D105
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes`
- **K40.** In a timeline with a node `b-2`, where `web` (linked and hosted) moves from `a` to `b`, then `b` with `web` leaves and comes back: does the graph of each plateau hold exactly the nodes of its moment under their holders, with their links and hosts, the returned `b` under an id that is neither `b` nor `b-2` and with the `unique-id` `b`?
  - from FR15, FR16, FR17
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`
- **K41.** Where `web` (with a child, a caller and a host) moves from `a` to `b` and back, where `b` leaves and comes back twice, where a node comes back, is inherited and then moves, where the first node of the first architecture moves and back, where a hosting is added on nodes already there, and where a host at the top gains a holder: does `diff` of each moment against each moment it stands on show only what differs between the two architectures, with nothing but `moved` rows with no nature when they are the same, no `new` or `removed` row for the added hosting, and no `deployment` for a hosting that both say alike?
  - from C15, FR18, D93, D105
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`
- **K42.** For timelines with a move and back, a return, a hosting added on nodes already there, a node hosted in one moment and a host in another, and alternative moments that place one node differently: does the whole list of lines hold one line for each node and plateau of FR20 and the lines of FR21, each only when it applies, none of these for the added hosting, and none when alternative moments add one node at the same place?
  - from C7, FR20, FR21, D93
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportTest.java › shouldSayEverySortOfThingItWeakensOrLoses`
- **K43.** After the architect adds, in a later plateau of an imported timeline with a moved node, a `replaces` that names a removed element of another `unique-id`: does the export write that entry in `metadata.replaces` with the `replaces` warning, and none of the entries that name the same node?
  - from FR22
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java › shouldStillWriteAReplacesThatTheArchitectWrote`
- **K44.** Do the sections on `import calm` and the command reference of the manual say what FR23 asks of them, with no sentence left that announces the refusal?
  - from FR23
  - seen by a reading of src/doc/README.adoc: no test can say whether the prose tells the limits of `diff` truly

## Left out

- **X6.** Making `diff` free of changes the architectures lack against a moment that is not stood on: the other direction, or between alternative moments
  - C15 is not asked there; the manual and an import warning say it
- **X7.** Changing the plateau rules or the comparison of ArchiCode, such as declaring a reference again or following a node from one layer to the other
  - D14 keeps the rules as they are
- **X8.** Correcting in this run the instruction file `src/main/java/io/morin/archicode/CLAUDE.md`: its line 84 still announces that a node that moves or comes back is refused, and must be corrected before the next run of the wave reads it
  - the human decided: "I will correct it myself after the run, from what was actually built."

## Chosen, not confirmed

- **D93.** A node has one layer over the whole timeline, so that a hosting added or removed changes no layer; what a moment then cannot hold in the model, such as a nesting or a link across layers, is kept in tags and told. Only a node that one moment hosts and another makes a host has two layers: it is imported like any other move, `diff` shows it, and the links that cannot follow it, as removed or new, and the import says so
  - from C15, C17, C7, D14, E70, E78, E79
  - set aside: the layer decided moment by moment: a hosting added changes the layer of its whole tree, and `diff` shows as removed and new what both architectures say alike
  - set aside: keeping the refusal for a node with two layers
  - set aside: making the comparison follow `replaces` from one layer to the other
- **D105.** A node that some moment has as a host held by nothing is made a host in no moment of the timeline: its `deployed-in` stays in tags in all of them, and the import says so
  - from C15, C7, E80
  - set aside: hosting it in the moments where something holds it: `diff` then names `deployment` and `tags` on a host whose hosting did not change
  - set aside: refusing such a timeline
- **D94.** That `diff` names no change the architectures lack means: no new, removed or changed row and no nature that the two architectures do not have. An element under another reference is a `moved` row, even when it is back under its first holder; it may carry `kind` when its holder differs and gives it another kind; and `diff` may warn on its error output that an entry of `replaces` is ignored
  - from C15, D11, E69
  - set aside: no row and no warning at all for a node that moved back or came back: it needs other plateau or comparison rules, which D14 keeps
- **D95.** The import tells every change of reference or layer, one line for each node and plateau: a move, a move back and a return alike, not only an id that takes a suffix
  - from N4, C7, D14
  - set aside: a line only for an element id that takes a suffix
  - set aside: one line with a count
- **D96.** D11's words that a returned node says `replaces` with its last reference are not held to: what `diff` shows against every moment a plateau stands on decides which references its `replaces` names
  - from C15, D11, E69
  - set aside: naming the last reference only: after two changes of reference `diff` shows the node removed and new
- **D97.** The test `shouldRefuseATimelineWhereANodeMovesOrComesBack` keeps its name, by which earlier work finds it. Its four refused timelines become imports that write only in their output folder, and its case of alternative moments stays
  - from D14
  - set aside: renaming it
  - set aside: removing it

## Facts

- **E68.** Today `import calm` refuses a timeline in which `web` is under `a` in one moment and under `b` in the next, with exit 1; the same code refuses a node that comes back
  - command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/cm/timeline.json…, repo:src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java “a timeline in which a node comes back is not imported yet”
- **E69.** D11's `replaces` with the last reference is not enough. In a workspace written by hand, `b` was removed, came back as `b-2` (replaces `b`), was removed and came back as `b-3` (replaces `b-2`): `diff --plateau five --against baseline` showed `b` removed and `b-3` new. With `replaces: [b, b-2]` it showed `b-3` moved with no nature, and warned that the entry `b-2` was ignored
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/ret/.archicode.yaml diff …
- **E70.** The comparison of two plateaus identifies an element by its reference within one layer, so a `replaces` cannot follow a node from one layer to the other
  - repo:src/main/rust/viewpoint-kernel/src/compare.rs “\*\*Identity is the dotted reference, per layer.\*\*”
- **E71.** The manual, the help of `import calm` and the project's instruction file for the command line (line 84) say today that a timeline in which a node moves or comes back is refused. Earlier runs of this wave changed that instruction file in their commits
  - repo:src/doc/README.adoc “\* for now, a node that moves or comes back.”, repo:src/main/java/io/morin/archicode/cli/ImportCalmCommand.java “or, for now, a timeline in which a node moves or comes back, is one error line and nothing is written.”, repo:src/main/java/io/morin/archicode/CLAUDE.md “`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back.”, command:git log --format=%h%x09%s -4 -- src/main/java/io/morin/archicode/CLAUDE.md
- **E72.** The existing tests of C7 and C15 pass today (2 tests, 0 failures); they hold no moving or returning node
  - command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dsurefire.failIfNoSp…
- **E78.** A hosting added on nodes already there changes the layer of their tree when each moment is placed on its own: a timeline whose second moment only adds `box deployed-in api` to `env composed-of box` is refused today because `env` moves
  - command:java -jar target/quarkus-app/quarkus-run.jar import calm .runizer/local/try/host/timeline.js…
- **E79.** In a workspace written by hand where `env` and `env.box` are of the technology layer from `baseline`, a plateau that adds a hosted application to `env.box` gives one row of `diff`: `env.box` changed, `deployment`
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/lay/.archicode.yaml diff …
- **E80.** A host at the top cannot be held as a host in a workspace with plateaus, and holding its hosting only once it has a holder shows: in a workspace written by hand where the top environment `box` is replaced by the node `env.box` that hosts `api`, `diff` names `kind`, `tags` and `deployment` on it
  - command:java -jar target/quarkus-app/quarkus-run.jar -w .runizer/local/try/loose/.archicode.yaml dif…, repo:src/main/resources/io/morin/archicode/resource/element/node-kinds.json “"keys": \["uses"\]”, repo:src/main/java/io/morin/archicode/importer/CalmPlacement.java “A host that nothing holds is not made a host, since a layer that has plateaus holds no”

## Changed on purpose

- `import calm` imports a timeline in which a node moves or comes back, a change of layer included, where it printed one `error:` line and wrote nothing; the refusals in `shouldRefuseATimelineWhereANodeMovesOrComesBack` become imports
- `export calm` of an imported workspace no longer writes in `metadata.replaces` an entry that names an element of the same `calm.unique-id`, even one written by hand
- The help of `import calm`, hence the command reference, and the manual no longer announce that refusal
