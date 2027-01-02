# An architect opens in ArchiCode an architecture written in CALM, without…: result

Run `20270101-an-architect-opens-in-2a2e-r05`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20270101-an-architect-opens-in-2a2e` at e526d18012fa039b45f00d6aabce6377e66434e5: the initial state of every file is there.

Chosen without you, not confirmed: 6 in [needs](needs.md), 14 in [design](design.md).

## Not proven

- K44 is read by an agent, not by a test: Do the sections on `import calm` and the command reference of the manual say what FR23 asks of them, with no sentence left that announces the refusal?

## Each demand, and its proof

- **C7. `import calm` prints a `warning:` line for each sort of thing that it keeps only in tags, writes another way or drops, with its count or its name**
  - FR15, required: A timeline in which a node comes back, or moves to another holder or layer (back again or not, along one chain of moments or between alternative ones), is imported with exit 0, and every plateau of the workspace loads
    - K38. In a timeline where `b` leaves and comes back twice, `web` moves from `a` to `b` with what it holds and back, and the first node of the first architecture moves under another and back: do the import and the export exit 0, does every plateau load, and do the exported timeline and architectures say the same as at the start, pass the official tool, and come with no `warning:` line and no `metadata.replaces`? **yes**, the script saw a test pass that has this name: `shouldGiveBackATimelineWhereANodeComesBackOrMoves` (T3)
    - K39. The same question for a timeline where a hosting is added on nodes already there then removed, a host at the top gains a holder, a node is hosted in one moment and a host in another, two alternative moments place one node under different holders, a hosted application moves to another holder, and a node leaves its holder in the moment the holder leaves **yes**, the script saw a test pass that has this name: `shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes` (T3)
    - K40. In a timeline with a node `b-2`, where `web` (linked and hosted) moves from `a` to `b`, then `b` with `web` leaves and comes back: does the graph of each plateau hold exactly the nodes of its moment under their holders, with their links and hosts, the returned `b` under an id that is neither `b` nor `b-2` and with the `unique-id` `b`? **yes**, the script saw a test pass that has this name: `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack` (T1)
  - FR16, required: Each plateau holds in the model what the architecture of its moment says: its nodes and no other, each once, under the holder the model can give it (D93, D105), with its `unique-id`, and with links and hosts that point at each node where it now is. This holds too for a node that leaves its holder in the moment the holder leaves
    - K40, above
  - FR18, required: `diff` of a moment against any moment it stands on, directly or further down, shows no element and no link as new, removed or changed that the two architectures do not differ in, after one change of reference or several, as D94 reads it, but for a node that has two layers (D93) and the links that end on it. This holds for what a moved node holds, for its links and hosts, and for the node that keeps the values of the moments
    - K41. Where `web` (with a child, a caller and a host) moves from `a` to `b` and back, where `b` leaves and comes back twice, where a node comes back, is inherited and then moves, where the first node of the first architecture moves and back, where a hosting is added on nodes already there, and where a host at the top gains a holder: does `diff` of each moment against each moment it stands on show only what differs between the two architectures, with nothing but `moved` rows with no nature when they are the same, no `new` or `removed` row for the added hosting, and no `deployment` for a hosting that both say alike? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange` (T5)
  - FR20, required: For each node that a plateau holds under another reference or layer than the last plateau under it that held it, the import prints one `warning:` line with the node's `unique-id`, the plateau, and the reference and layer it has there. A plateau that only inherits it adds no line
    - K42. For timelines with a move and back, a return, a hosting added on nodes already there, a node hosted in one moment and a host in another, and alternative moments that place one node differently: does the whole list of lines hold one line for each node and plateau of FR20 and the lines of FR21, each only when it applies, none of these for the added hosting, and none when alternative moments add one node at the same place? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldSayEverySortOfThingItWeakensOrLoses` (T2)
  - FR21, required: When a node has more than one reference or layer in the timeline, alternative moments included, one `warning:` line says that `diff` against a moment that is not stood on can show changes the architectures do not have. When a node has two layers, a line also says that `diff` shows it as removed and new. A timeline with neither prints no such line
    - K42, above
  - FR23, required: The manual and the help of `import calm` no longer say that a moving or returning node is refused. The manual also says that such a node can be held under another reference, what `diff` then shows (`moved` rows and ignored entries of `replaces`), that a moment not stood on can show changes the architectures lack, that a node has one layer over a timeline, that a host held by nothing in one moment hosts nothing in any, and that a node hosted in one moment and a host in another shows as removed and new
    - K44. Do the sections on `import calm` and the command reference of the manual say what FR23 asks of them, with no sentence left that announces the refusal? **yes**, judged by an agent (L100), who read `src/doc/README.adoc:2644` (T4)
- **C8. The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`**
  - FR19, required: An unchanged import of such a valid timeline exports with exit 0 and no `warning:` line: the timeline and each architecture say the same as at the start, the official tool accepts them, and no `metadata.replaces` is added
    - K38, above
    - K39, above
  - FR22, required: `export calm` leaves out of `metadata.replaces`, with no warning, an entry that names an element of the same `calm.unique-id`. Any other entry, such as one the architect wrote to another element, is still written with today's `replaces` warning
    - K43. After the architect adds, in a later plateau of an imported timeline with a moved node, a `replaces` that names a removed element of another `unique-id`: does the export write that entry in `metadata.replaces` with the `replaces` warning, and none of the entries that name the same node? **yes**, the script saw a test pass that has this name: `shouldStillWriteAReplacesThatTheArchitectWrote` (T3)
- **C15. In an imported timeline, `diff` between two moments whose architectures say the same of the whole document names as changed no element and no link whose node or relationship is the same in both**
  - FR15, above
  - FR16, above
  - FR18, above
  - FR21, above
  - FR23, above
  - X6, **left out**: Making `diff` free of changes the architectures lack against a moment that is not stood on: the other direction, or between alternative moments (C15 is not asked there; the manual and an import warning say it)
- **C17. A timeline in which a node leaves and comes back in a later moment, or moves to another holder and back, is imported into a workspace that loads and is exported saying the same thing as at the start**
  - FR15, above
  - FR16, above
  - FR17, required: An element that would take a reference already declared in a plateau under it takes the element id `x-2`, then `x-3`, skipping an id that another element of the same holder has, and keeps its `unique-id`
    - K40, above
  - FR18, above
  - FR19, above
  - FR21, above
  - FR23, above
- **Tied to no criterion that this run promises**
  - X7, **left out**: Changing the plateau rules or the comparison of ArchiCode, such as declaring a reference again or following a node from one layer to the other (D14 keeps the rules as they are)
  - X8, **left out**: Correcting in this run the instruction file `src/main/java/io/morin/archicode/CLAUDE.md`: its line 84 still announces that a node that moves or comes back is refused, and must be corrected before the next run of the wave reads it (the human decided: "I will correct it myself after the run, from what was actually built.")

## Tests

Before the change: 6095 passed, 0 failed; on the change: 6099 passed, 0 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 12 min 30 s before, 12 min 48 s now; 4 names more.

Slowest tests: `shouldWriteOnlyWhatTheOfficialToolAccepts`, 45 s; `shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine`, 28 s; `anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint(QuarkusMainLauncher)`, 27 s.

## What changed

In the words of its authors:

- T1: Design: the refusal of moves and returns is gone; the new `importer/CalmLineage` gives each node its id, kind and `replaces` in each plateau (D98, D99), and `CalmTimelineMapper` removes and adds again every node whose layer or reference changes, with holders chosen as D100 says. The choice of each moment's layers and hosts is unchanged. Commit subject: `feat(calm): import a timeline in which a node moves or comes back`.
- Also done: relationships are counted by their `unique-id` and that of their destination (D103); `map` no longer takes the file name; `reflect-config.json` registers `CalmLineage` with its nested records, and `$Claim` and `$Holders` in place of `$Shared` and `$Siblings`; the javadoc of `CalmTimelineMapper` is corrected, as is one sentence of `CalmPlacement.ofMoment` that had become false. `CalmImportMapper` needed no change.
- Tests, all in `CalmImportTest`:
- `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack` is new.
- `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange` keeps its assertions and also compares ten moments, each with every moment under it. The expected rows come from a short description of each moment, and the holders of each plateau are checked too.
- `shouldRefuseATimelineWhereANodeMovesOrComesBack` keeps its name. Its four refusals are now imports, as D97 asks, and its case of alternative moments stays.
- Seen failing: the new test and the changed refusal test failed before the code, on today's refusal. The new `diff` cases were written before the code but not run then. I saw them fail by breaking the code for a moment: once with inherited elements keeping the parent's `replaces` (D99), once with D100 switched off. Both breaks are undone. The first run after the code also showed a mistake in my new test (the `job` node missing from its expected graph), which I fixed.
- Checked on the final code: `pmd:check`, `CalmImport*Test`, `CalmExportTest`, `CalmMapperTest`, `NativeReflectionConfigTest` and the `Plateau*Test` classes pass. `Architecture*Test`, `ShippedFilesTest`, `CommandReferenceTest`, `GuideTest` and `ManualExamplesTest` were in the same runs, which ended with no error. Prettier accepts the changed files. Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image.
- Refused to me, as needing approval: running a Python script to edit the test file (I used the edit tool instead), a `grep` command (I used the search tool), and `git status` and `git diff`. So I have not checked the list of changed files with git, the tracked `jacoco-quarkus.exec` included.
- The help and the manual still announce the refusal; T4 corrects them. `export calm` of a workspace with moved nodes is T3's and was not tried.
- T5: Design: the new `importer/CalmLayers` decides over all the moments which containers are hosts and which layer each node has (D105, D106, D107). `CalmPlacement.ofMoment` is now one pass under those marks, and `CalmTimelineMapper` places the moments again until the layers settle. Commit subject of the task: `feat(calm): give each node of a timeline one layer over its moments`.
- Also done: the rule that says who is a host and who is hosted is written once, in `CalmPlacement.roles`; `reflect-config.json` registers `CalmLayers`, its two records and `CalmPlacement$Roles`; the javadoc of `CalmPlacement` and `CalmTimelineMapper` is corrected. `CalmPlacement.of`, used for an architecture alone, places as before. The line on hosts held by nothing needed no change in the code: it reads the dropped hosts. `CalmImportMapper` and `CalmLineage` needed no change.
- Tests, all in `CalmImportTest`:
- `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`: a hosting added then removed, and a host at the top that gains a holder, comparing each moment with those under it.
- `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`: a node of two layers and the node it holds, in each plateau. It also takes the node back to a layer it had left, which the design had not measured: it loads, as `x-2`.
- `shouldRefuseATimelineWhereANodeMovesOrComesBack`: `env` and `env.box` are of the technology layer in both plateaus. One case was added for D109. Its helper `importsTheMoves` now returns nothing.
- Seen failing on the old code: the three changed tests, each for a layer that a hosting changed. The D109 case and the check of the count of hosts held by nothing were added after the code and not seen failing. The branches inside the two-layer case were not seen failing one by one. That a timeline with no move is placed as before rests on the existing tests.
- Checked on the final code: `CalmImportTest` (13), `CalmImportRoundTripTest` (18), `CalmExportTest` (27), `CalmMapperTest`, `NativeReflectionConfigTest`, `ShippedFilesTest`, `CommandReferenceTest` and the three `Architecture*Test` classes pass, `pmd:check` passes and Prettier accepts the Java files. By hand, the packaged jar imported a timeline with a node of two layers and exported it with one `warning:` line, on `replaces`, which T3 is to remove. I did not compare those exported files with the start.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. `jacoco-quarkus.exec` shows as modified in `git status` and is no part of this work; I left it. `CalmImportService.java` and the untracked `CalmLineage.java` are the work of T1.
- Line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` still announces that a node that moves or comes back is refused. It must be corrected before the next run of the wave reads it. The manual is also still false on hosts held by nothing and on layers (`src/doc/README.adoc`, near line 2639); T4 corrects it.
- T2: Design: `CalmLineage` remembers, along each chain of moments, where every node was last held, and gathers every place a node takes; `CalmTimelineMapper` adds its lines after the count lines and before the rewritten ids. Commit subject: `feat(calm): say which nodes of a timeline change reference or layer`.
- The import of a timeline now prints the three sorts of lines with the wording of D102. `follow` takes the id of the plateau, so `CalmTimelineMapper` works out the plateau ids before it names the moments. No new class or record, so `reflect-config.json` is unchanged.
- Tests written: none new. `CalmImportTest › shouldSayEverySortOfThingItWeakensOrLoses` keeps its assertions and also compares the whole error output of six small timelines: a move and back, a return, alternative moments that place one node differently, alternative moments that add it at the same place, a hosting added on nodes already there, and a node hosted then host. It failed before the change on the first of them (no line at all); the later cases were not seen failing on their own.
- Checked: `CalmImport*Test`, `CalmExportTest`, `CalmMapperTest`, `NativeReflectionConfigTest`, `Architecture*Test` and `ShippedFilesTest` ran with no error before Prettier reformatted `CalmLineage` and `CalmImportTest`. After it, `CalmImport*Test` and `pmd:check` pass. Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. I did not run `git status`, so the tracked `jacoco-quarkus.exec` was not looked at.
- The manual does not give these lines yet; T4 does. As you decided, line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` is unchanged: it still announces that a node that moves or comes back is refused, and must be corrected before the next run of the wave reads it.
- T3: Design: `CalmMapper` collects the `calm.unique-id` of every element of the plateau and of those under it, by layer and reference. It does not write in `metadata.replaces` an entry that names an element with the id of the node itself, and remembers it so that no declaration is told as lost, passed-over ones included (D101). The round trips showed nothing else lost, changed or warned of by the export, so only `export/CalmMapper` changed in the program. Commit subject: `feat(calm): leave a node's former references out of an exported timeline`.
- Tests written, all in `CalmImportRoundTripTest`: `shouldGiveBackATimelineWhereANodeComesBackOrMoves`, `shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes` and `shouldStillWriteAReplacesThatTheArchitectWrote`. `shouldReadCalmTagsWrittenByHand` has one more case, for hand-written entries that name the element itself: twin declarations, passed-over ones and a `replaces` that is no list. Its earlier assertions are unchanged.
- Seen failing: the three new tests and the added case without the filter (the hostings one with the filter switched off, after I had corrected a duplicate `unique-id` in its own input). The two lines that count a left-out entry as held were each broken for a moment and seen failing, then restored. The single-value `replaces` was added after the code and not seen failing on its own.
- Checked: `CalmImportRoundTripTest` (21) and `pmd:check` pass on the final code. `CalmImportTest`, `CalmExportTest`, `CalmMapperTest` and `NativeReflectionConfigTest` pass with the final program; `Architecture*Test`, `ShippedFilesTest` and `CommandReferenceTest` passed too, before the last additions to the round-trip test.
- Not done: \*\*Prettier was not run\*\*, as both its write and its check command needed approval, so the formatting of `CalmMapper.java` and `CalmImportRoundTripTest.java` is unchecked. Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. `jacoco-quarkus.exec` shows as modified and is no part of this work; I left it.
- The manual does not yet say that such an entry is not written; T4 does. Line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` still announces that a node that moves or comes back is refused, and must be corrected before the next run of the wave reads it.
- T4: Design: the help of `import calm` and the manual now say what the program does with a node that moves or comes back, with rules and warning lines taken from the code; no behaviour changes. Commit subject: `docs(calm): say what importing a moved or returning node gives`.
- `cli/ImportCalmCommand`: the help no longer announces the refusal. The command reference was regenerated by `CommandReferenceTest`.
- `src/doc/README.adoc`:
- `[[import-calm]]`: the refusal bullet and its error sample are gone. Added: moves and returns, what `diff` then shows, one layer for each node, hosts held by nothing, and the three new `warning:` lines with their place. Corrected: the sentences on one reference and kind, the patches (`replaces` too), the kinds, holders and ids over the moments, and the count line.
- `[[export-calm]]`: an entry of `replaces` naming the node itself is not written, with no warning, even when written by hand.
- `[[errors-and-warnings]]`: its line on the warnings of `import calm` now includes nodes that change reference or layer.
- Tests written: none, K44 is a reading.
- Run and passing: `CommandReferenceTest`, `ManualExamplesTest` and `ShippedFilesTest` on the final text; `GuideTest`, `CalmImportTest` and `Architecture*Test` before a last one-sentence edit of the manual; the JavaScript tests that read the manual or the architecture document (70 tests, 0 failures); Prettier on the Java file. By hand, with the jar I packaged, I imported two small timelines (a return, a node of two layers), ran `diff` and `plateau fold --dry-run`, and exported both with no `warning:` line. The other sentences come from reading the code.
- Not run: the whole suites, `verify` (coverage floors, JaCoCo was skipped), `CalmImportIT`, the JavaScript editor test and the native image. The manual was not rendered with Asciidoctor. The tracked `jacoco-quarkus.exec` is modified and is no part of this work; I left it.
- As you decided, `src/main/java/io/morin/archicode/CLAUDE.md` is unchanged. Its line 84 still announces that a node that moves or comes back is refused, and must be corrected before the next run of the wave reads it.

Seen by the script:

- `src/doc/README.adoc`, changed, planned for T4
- `src/main/java/io/morin/archicode/cli/ImportCalmCommand.java`, changed, planned for T4
- `src/main/java/io/morin/archicode/export/CalmMapper.java`, changed, planned for T3
- `src/main/java/io/morin/archicode/importer/CalmImportService.java`, changed, planned for T1
- `src/main/java/io/morin/archicode/importer/CalmLayers.java`, added, planned for T5, T3
- `src/main/java/io/morin/archicode/importer/CalmLineage.java`, added, planned for T1, T5, T2, T3
- `src/main/java/io/morin/archicode/importer/CalmPlacement.java`, changed, planned for T1, T5, T3
- `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, changed, planned for T1, T5, T2, T3
- `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, changed, planned for T1, T5, T2, T3
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, changed, planned for T3
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, changed, planned for T1, T5, T2

One commit, on the branch `runizer/20270101-an-architect-opens-in-2a2e`; its last line is `Runizer: 20270101-an-architect-opens-in-2a2e-r05 run`.

## Where it did not pass, and the direction taken

- **planning, L90: ask.** planning: handed back: K45 cannot be served. It asks for a change to `src/main/java/io/morin/archicode/CLAUDE.md`, and no task may list a file that sets up an agent. The design names that file too. Everything else is cut into the tasks given here (T1, T5, T2, T3, T4, in this order), which serve K38 to K44. To decide, one of two: (a) Allow an edit of the `import calm` part of that file: add it to the `files` of T4, add K45 to the `from` and `check` of T4, and drop the last sentence of T4. (b) Drop K45 and have a human correct the file after the run. On its line 84, "`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back." would become: "A node that moves or comes back is imported: `CalmLayers` gives each node one layer over the timeline (two only when one moment hosts it and another makes it a host), `CalmLineage` follows it through the plateaus (removed and added again, with `replaces`) and gives a `warning:` line for each change, and \`e
  - what shows it: Planning cut K38 to K44 into tasks and stopped on K45 alone. K45 needs a change to `src/main/java/io/morin/archicode/CLAUDE.md`, and planning reports that no task may list a file that sets up an agent. That is a missing right, which another design or another cut cannot supply. The sentence to correct is there, at line 84: the import "refuses, for now, a node that moves (another holder or layer in two moments) or comes back". Earlier commits of this wave did change the file (`git log`, e526d180 among them). I have not seen the rule itself, only what planning says of it.
  - learnt: Do not list that instruction file in a task, and do not drop or soften K45 without the human's word: FR23 asks for the correction too. The plan review's serious finding (F1, a change of layer for a whole tree) is answered by D93, D105, D106 and K41 as they now stand: do not reopen it. Those needs, the design and the task cut that serves K38 to K44 can be kept. The two noted findings are also taken up: K45 was written for the instruction file, and K41 now holds a node that comes back and then moves.
  - F1, **closed** by it: The needs and design given now do what it asked. D93 gives a node one layer over the whole timeline, and keeps two layers only for a node hosted in one moment and a host in another. D106 computes this over all moments. K41 holds a hosting added on existing nodes, with no `new` or `removed` row.
  - **q-2, asked to the human: No task of this run may edit `src/main/java/io/morin/archicode/CLAUDE.md`, whose line 84 will be false once moving and returning nodes are imported: how do you want it corrected?**
    - a, I will correct it myself after the run, from what was actually built.: K45 and the mention of that file in FR23 leave this run, and everything else stays as it is. The result says that line 84 still announces the refusal and must be corrected before the next run of the wave reads it.
    - b, Done: I have corrected line 84 now and committed it on the branch of the work.: K45 stays and is met by reading the file, with no task listing it. The text then describes the accepted design before its code exists: `CalmLayers` gives each node its layer, `CalmLineage` follows it through the plateaus with `replaces`, and each change gets a `warning:` line. I do not know whether the script keeps an edit made during the run, above all an uncommitted one.
    - give-up, give up: nothing more is tried for r05: what it left is put aside, and the runs that do not need it go on
  - advised: The first. The paragraph is then written from the code as built, and no hand edit can be lost when the run goes on. The cost is that this run does not check it, so correct it before the next run starts.
  - **answered: a**, passed on by an assistant, with these words: “The line is corrected by hand after the run, before the next one starts.”

## Refused on the way, and noted by the readers

- L84, planning: refused by the script
  - fields.partial: "src/test/javascript/manual-skeleton.test.js › no line of the manual is a draft line (starts with //)": no command may be given this name: leave it out, and say an effect that is wide
  - fields.partial: "src/test/javascript/manual-howto.test.js › \[\[command-reference\]\] is a === section that holds the BEGIN marker line and then the END marker line, once each": no command may be given this name: leave it out, and say an effect that is wide
- L86, review-plan: **refused**
  - F1, serious: D93 lets `diff`, against a moment that is stood on, show nodes that both architectures say alike as removed and new. This goes against C15 and against this run's words "`diff` against a moment that a plateau stands on names no change that the architectures lack". Case: moment one has `env composed-of box` and a system `api`; moment two is the same plus `box deployed-in api`. `env` and `box` then go from the application layer to the technology layer, so `diff` shows both removed and new, although only the hosting differs. Every check would still say yes: K39 asks only the round trip, and K41 holds no change of layer. D93 weighs keeping the refusal or changing the comparison, but not one layer for such a tree over the whole timeline. r04 set that aside only because a change of layer was then refused (K34), and this run lifts that refusal. Tried by hand: with `env` and `env.box` in the technology layer from `baseline`, adding `applications: [api]` in the next plateau gives one row, `env.box changed deployment`. Right when a tree that hosts in some moment is of the technology layer in every moment where the placement rules allow it (links that then stay in tags being told), D93 is kept only for a real conflict, such as a node that is hosted in one moment and a host in another, and K41 holds a hosting added on existing nodes. (needs, D93 and FR18; design, `approach` point 5; checks K39 and K41)
  - F2, noted: T4 forbids editing any CLAUDE.md, so `src/main/java/io/morin/archicode/CLAUDE.md` would still say that `CalmTimelineMapper` refuses a node that moves or comes back, and would not name `CalmLineage`. The next runs of the wave read it and would take a refusal that is gone for a rule. Earlier runs of this wave edited that file (r01 T8, r03 T5), and the design lists it among the texts to change. Right when T4 corrects that paragraph, or, if this launch really may not touch it, when the result keeps saying so as it does in `other_needs`. (planning, T4; src/main/java/io/morin/archicode/CLAUDE.md:84)
  - F3, noted: No check or task runs `diff` after a move that follows a return on the same chain. That is the one path where D99 names both the former references and the parent's reference, and E74 measured only a return that is then inherited. K41 can be met by moves and returns that never meet in that order, so a wrong `replaces` there would pass unseen. Tried by hand (return, inherit, move, inherit, inherit): the scheme of D99 gives only `moved` rows today, so the design holds. My Python simulation of longer chains needed an approval and was not run. Right when K41 and T1 ask for a node that comes back and then moves, compared with each moment under it. (checks, K41; planning, T1)
- L94, review-plan: passed
  - F4, noted: With the `replaces` of D99, `plateau fold` (a documented command) can refuse a workspace that the import wrote. Tried by hand: `a`, `b`, and `c` linked to `b`; plateau `two` removes `b`; `three` adds `b-2` with `replaces: [b]` and links `c` to it; `four` sets `[b, b-2]`; `five` sets `[b]`. `diff` and `plateau matrix` read it. `plateau fold --dry-run` of `two`, of `three` and of `four` each ends in an `error:` line, "no file is written". Without the repeated entries, the fold of `four` goes through, and that of `two` is still refused. Nothing is lost, and D99 is still what `diff` needs, but an architect could not fold such a timeline and nothing would have told them. Right when `[[import-calm]]` (T4) or the result states this limit. (design, D99; planning, T4; src/main/java/io/morin/archicode/workspace/PlateauFoldService.java)
  - F5, noted: D105 and D106 can be read as two rules. D105 drops a host that some moment has "as a host held by nothing". D106 says "if a host has no holder in some moment", where a host may be any node that some moment makes one. Case: moment one has `api` and `box` at the top with no hosting; moment two adds `env composed-of box` and `box deployed-in api`. By D105, `env.box` hosts `api` in the second plateau. By the wide reading of D106, the hosting stays only in tags, although the model can hold it, and the import says the host is held by nothing. No check tells the two apart, since the host of K41 hosts in both moments, and T5 reads both ways. Right when D106 or T5 says that only a moment in which the node is a host counts. (design, D105 and D106; planning, T5)
- L100, verification: passed
  - F6, noted: For a node of two layers, `diff` of two moments with the same architecture also names its container as changed, not only the node. Reproduced: moments neither, hosted, host, neither; `diff --plateau four --against baseline` gives `x` removed and new, and `env` changed (`tags: calm.composed-of`). FR18 excepts only the node and the links that end on it, and the import line says only that the node shows as removed and new. It follows from D93 and D107, was recorded in E82 and E84, and the manual tells it (`src/doc/README.adoc:2646`), hence noted. An architect who goes by the import lines alone would take the container for changed. Right when the import line also says that what holds or links to such a node can show as changed (src/main/java/io/morin/archicode/importer/CalmLineage.java:235)
  - F7, noted: A later hosting can take a hosting out of an earlier moment's model, and the warning then gives a wrong cause. Reproduced: moment one has `env composed-of [svc, box]` and `box deployed-in api`; moment two adds `box deployed-in svc`. The import prints `deployed-in` relationships written only in tags, their host being held by nothing: 2, although `env` holds `box` (the model has `env.box`), and moment one, which alone could host `api` on `box`, no longer does. The architect would look in their file for a host with no container and find none. r04 refused this timeline, so nothing that worked is lost; the wording is from r04. Right when the line and the manual also name this cause: the host was left out because one tree cannot hold both a host and a hosted application (src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java:313)
  - F8, noted: The manual says `plateau fold` can refuse a timeline in which a node comes back, but it also refuses one in which nodes only move. Reproduced: `p` holds `q`, which holds `r`; the order is inverted, restored, kept, inverted again, and no moment removes a node. `plateau fold m1 --dry-run` exits 1 (`would change how the plateau m2 compares with m4`). An architect whose nodes only moved would not expect the refusal. Right when the sentence says a node that moves or comes back (src/doc/README.adoc:2646)
  - F9, noted: Line 84 is not the only line of this file that the run makes wrong, and the question put to the human named only that one. Line 83 lists the classes of `importer` without `CalmLayers` and `CalmLineage`, and line 94 says `replaces` is in `metadata` as written, while `export calm` now leaves out the entries that name the node itself. The design's other needs said so; the author's last notes name line 84 only. The next run would read a wrong rule. Right when lines 83 and 94 are corrected by hand together with line 84 (src/main/java/io/morin/archicode/CLAUDE.md:94)
- L102, review-knowledge: passed
  - F10, noted: The sentence says the element stays `moved` when the plateau sets `replaces` itself with another value than the plateau it overrides. It leaves out that the value must still name the removed reference. Tried in `.runizer/local/try/gap`: a plateau that sets `replaces: ["zzz"]` shows `b` removed and `b-2` new, while one that sets `["b", "b-2"]` shows `b-2` moved. An agent that took the difference in value to be enough would write a `replaces` that does nothing. Right when the sentence says the plateau sets `replaces` again, still naming the removed reference, with another value. The rest of P1 reproduced with the packaged jar. (P1, third sentence of the text)

## Knowledge

- `architecture/diff-loses-a-replaces-that-a-plateau-only-inherits-after-a`: added
- `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: seen again
- `operational/a-test-run-can-modify-the-tracked-file-jacoco-quarkus-exec`: seen again
- `operational/integration-tests-fail-where-java-tool-options-is-set`: seen again
- A decision proposed: Proposed, not confirmed by the human (D14, D93). Context: ArchiCode declares a reference once in a chain of plateaus, and `diff` identifies an element by its reference within one layer. Decision: the import of a CALM timeline keeps these rules as they are; a node that moves or comes back is added again as another element with the same `calm.unique-id` and a `replaces`, and a node has one layer over the whole timeline, except one that is hosted in one moment and a host in another. Rejected: letting a plateau declare a reference again, or `diff` follow a node from one layer to the other; deciding the layer moment by moment, which makes `diff` show as removed and new what both architectures say alike. Evidence: `src/main/rust/viewpoint-kernel/src/compare.rs`: "\*\*Identity is the dotted reference, per layer.\*\*"; `src/main/java/io/morin/archicode/importer/CalmLayers.java`: "takes, so that a hosting added or removed changes no layer".
- Advice for what comes next: `src/main/java/io/morin/archicode/CLAUDE.md` line 84 still says that `CalmTimelineMapper` refuses a node that moves or comes back. The human said they will correct it by hand before the next run; if it is still there, it is not a rule. Line 83 also lacks `CalmLayers` and `CalmLineage`, and line 94 says `replaces` is in `metadata` as written, while `export calm` of an imported workspace now leaves out the entries that name the same `calm.unique-id`.
- Advice for what comes next: r06: in an imported timeline, a node that moved or came back is several elements with one `calm.unique-id`, each added by its own manifest with its own `name`, `description` and tags (seen in `plateaus/<plateau>/application/b-2.yaml` of a trial import). An edit made to the node in an earlier plateau does not reach the later element: test edits of such a node, and what the next export says.

## Met on the way, not done when it was said

- Line 84 of the command line's instruction file must be corrected before the next run: Line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` still announces that `CalmTimelineMapper` refuses a node that moves or comes back. This run leaves it: it is corrected by hand after the run, and must be before the next run of the wave reads it. Line 94 of the same file also says that `metadata` holds `replaces` as written, which FR22 changes for an entry that names the same node of an imported workspace: correct it at the same time. (`runizer start needs/20270101-line-84-of-the-command-line-s-instructio-23a2.md`)
- `diff` cannot say that an element changed layer: The comparison identifies an element by its reference within one layer, so an element that goes from the application layer to the technology layer, or back, shows as removed and new even with `replaces`. (`runizer start needs/20270101-diff-cannot-say-that-an-element-changed--37bc.md`)
- Correct `src/main/java/io/morin/archicode/CLAUDE.md` by hand before the next run of the wave: Line 84 still announces the refusal and must be corrected before the next run of the wave reads it: "`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back." This run does not change the file (X8). The same change makes two other lines of that file incomplete: line 83 lists the classes of the package `importer` and would not name `CalmLayers` nor `CalmLineage`; line 94 says a node's `replaces` is in `metadata` "as written", while `export calm` of an imported workspace will leave out the entries that name the same `calm.unique-id` (D101). (`runizer start needs/20270101-correct-src-main-java-io-morin-archicode-e97d.md`)
- `diff` loses a `replaces` written after a gap: In any layered workspace, hand-written ones included: when an element is removed, comes back under another id with `replaces`, and a later plateau only inherits it, `diff` of that later plateau against one before the removal shows it removed and new (E73). The import works around it (D99); the comparison itself is unchanged. (`runizer start needs/20270101-diff-loses-a-replaces-written-after-a-ga-bec1.md`)
- Correct line 84 of `src/main/java/io/morin/archicode/CLAUDE.md` before the next run of the wave reads it: Line 84 still announces the refusal: "`CalmTimelineMapper` refuses, for now, a node that moves (another holder or layer in two moments) or comes back." It must be corrected by hand after this run and before the next one starts, as decided (human:q-2: "I will correct it myself after the run, from what was actually built."). No task touches the file. The correction can also name `importer/CalmLayers` and `importer/CalmLineage`, and say that `export calm` of an imported workspace leaves out of `metadata.replaces` the entries that name the same `calm.unique-id`. (`runizer start needs/20270101-correct-line-84-of-src-main-java-io-mori-a905.md`)
- The import line on a node of two layers does not say that what holds or links to it can show as changed: `import calm` prints "nodes change layer: `diff` shows them as removed and new". The verification of r05 reproduced, for moments neither, hosted, host, neither: `diff` of the fourth plateau against `baseline`, whose architectures are the same, also names the container of the node as changed (`tags: calm.composed-of`). The manual says it; the line does not. Not run again here. (`runizer start needs/20270101-the-import-line-on-a-node-of-two-layers--c04b.md`)
- The import can give a wrong cause for a `deployed-in` kept only in tags: Reproduced by the verification of r05: moment one has `env composed-of [svc, box]` and `box deployed-in api`, moment two adds `box deployed-in svc`. The import says the host is held by nothing, although `env` holds `box`: the host was left out because one tree cannot hold both a host and a hosted application. The line is in `importer/CalmTimelineMapper`; the manual should name this cause too. Not run again here. (`runizer start needs/20270101-the-import-can-give-a-wrong-cause-for-a--5036.md`)
- The manual says `plateau fold` can refuse a timeline where a node comes back, and not one where nodes only move: The verification of r05 reproduced a refusal with moves only: `p` holds `q`, which holds `r`, the order is inverted, restored, kept and inverted again, no moment removes a node, and `plateau fold m1 --dry-run` exits 1. The sentence in `[[import-calm]]` of `src/doc/README.adoc` should say a node that moves or comes back. Not run again here. (`runizer start needs/20270101-the-manual-says-plateau-fold-can-refuse--6268.md`)

## Put back after an agent that had to change nothing, or was stopped

- L82: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L82`

## Also

- L82: 14585 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L95: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L95`
- L96: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L96`
- L97: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L97`
- L98: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L98`
- L99: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L99`
- L99: 14694 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L82 | needs | 5 min 56 s | 3,364,490 | 47,479 |
| L83 | design | 6 min 41 s | 4,187,749 | 57,773 |
| L84 | planning | 2 min 51 s | 1,133,633 | 28,854 |
| L85 | planning | 62 s | 383,319 | 11,456 |
| L86 | review-plan | 6 min 8 s | 1,989,243 | 52,464 |
| L87 | needs | 4 min 10 s | 1,026,763 | 38,623 |
| L88 | design | 6 min 5 s | 2,908,566 | 52,149 |
| L89 | planning | 3 min 35 s | 617,622 | 35,744 |
| L90 | diagnosis | 47 s | 283,268 | 6,851 |
| L91 | needs | 81 s | 324,730 | 13,790 |
| L92 | design | 80 s | 515,315 | 14,300 |
| L93 | planning | 2 min 23 s | 860,518 | 24,532 |
| L94 | review-plan | 3 min 47 s | 1,876,126 | 32,047 |
| L95 | T1, task | 17 min 34 s | 6,812,207 | 71,867 |
| P59 | T1, `shouldHoldEachMomentOfATimelineWhereNodesMoveOrComeBack`, seen to pass | 51 s | | |
| L96 | T5, task | 12 min 54 s | 5,463,462 | 61,459 |
| P60 | T5, `shouldNameAsChangedOnlyWhatTheTwoArchitecturesChange`, seen to pass | 48 s | | |
| L97 | T2, task | 6 min 11 s | 1,352,267 | 15,468 |
| P61 | T2, `shouldSayEverySortOfThingItWeakensOrLoses`, seen to pass | 39 s | | |
| L98 | T3, task | 15 min 18 s | 6,502,893 | 42,452 |
| P62 | T3, `shouldGiveBackATimelineWhereANodeComesBackOrMoves`, seen to pass | 56 s | | |
| P63 | T3, `shouldGiveBackATimelineWhereHostingsAndAlternativeMomentsMoveNodes`, seen to pass | 59 s | | |
| P64 | T3, `shouldStillWriteAReplacesThatTheArchitectWrote`, seen to pass | 43 s | | |
| L99 | T4, task | 6 min 1 s | 3,634,884 | 33,797 |
| P65 | all the tests: 6099 passed, 0 failed | 12 min 48 s | | |
| P66 | the command of C13, as announced | 0.0 s | | |
| L100 | verification | 7 min 53 s | 9,337,520 | 64,859 |
| L101 | retrospective | 2 min 14 s | 1,866,713 | 20,446 |
| L102 | review-knowledge | 107 s | 1,995,135 | 16,177 |
| P67 | the command of P3, as announced | 0.0 s | | |

- T1: 18 min 25 s; 6,812,207 tokens read, 71,867 written
- T5: 13 min 41 s; 5,463,462 tokens read, 61,459 written
- T2: 6 min 51 s; 1,352,267 tokens read, 15,468 written
- T3: 17 min 56 s; 6,502,893 tokens read, 42,452 written
- T4: 6 min 1 s; 3,634,884 tokens read, 33,797 written

In all: 133 min 43 s; 56,436,423 tokens read, 742,587 written. Stopped once before the end, then gone on.

## What this version does not do

An agent that gives no result, or a wrong form, is asked once more. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
