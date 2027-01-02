# An architect opens in ArchiCode an architecture written in CALM, without…: result

Run `20270101-an-architect-opens-in-2a2e-r06`, of a [wave](../../wave.md). Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `runizer/20270101-an-architect-opens-in-2a2e` at 1952b7c38cc0162c6d4117083b068f22b1fe9882: the initial state of every file is there.

Chosen without you, not confirmed: 6 in [needs](needs.md), 9 in [design](design.md).

## Not proven

- K55 is read by an agent, not by a test: Does the manual say what a changed imported timeline keeps and loses, give each new `warning:` line as the program writes it, state the limit of a host at the top, and no longer say that an added plateau or a removed holder is silent?

## Each demand, and its proof

- **C6. After the architect changes a description and adds a relationship in a workspace imported from an architecture or a timeline and already exported, a new `export calm` into the same folder succeeds and shows both changes, with the rest as before**
  - FR24, required: In a workspace imported from a timeline, each moment whose plateau is still there is written with what the import kept of it (its `unique-id`, `description`, decisions, `adrs`, `metadata`, URL), and the timeline with its own keys such as `current-moment`, whatever plateaus were added, re-parented or removed
    - K48. With a plateau `four` added over `three` in an imported timeline with no predecessor, does the export into the same folder give the three imported moments as they were, each but `baseline`'s with a predecessor, then `four`, accepted by the official tool, with only the predecessor line and the no-description lines for `four`? **yes**, the script saw a test pass that has this name: `shouldKeepTheImportedMomentsWhenAPlateauIsAdded` (T8)
    - K52. After the plateau of the `current-moment` is removed and its follower re-parented, is the export accepted, without that moment, its tag or `current-moment`, with the other moments as imported and a line for each of the two losses? **yes**, the script saw a test pass that has this name: `shouldLeaveOutTheMomentOfAPlateauThatIsGone` (T8)
  - FR25, required: An added plateau gets a moment made from the plateau as the export makes one today, listed after the imported moments unless its date places it earlier, and the lines on plateaus with no description name added plateaus only
    - K48, above
  - FR27, required: Once a plateau is added or re-parented, each moment but that of `baseline` names as `predecessor` the `unique-id` written for the plateau it overrides, and that of `baseline` names none
    - K48, above
    - K50. When `three` is re-parented on `baseline`, does each moment but the root name its new predecessor, with the predecessor line if the import named none and without it if the import named them, the official tool accepting both? **yes**, the script saw a test pass that has this name: `shouldNameThePredecessorsOnceAPlateauIsReparented` (T8)
  - FR29, required: When a date or the set of plateaus has changed and the order would put a `valid-from` before an earlier one, the dated moments are written in date order among the places of dated moments, each moment but that of `baseline` names its predecessor, and one line says so if two imported moments change places. With no such change, the imported order is kept, sorted or not
    - K51. With moments dated 2026-01-01, 2026-06-01 and 2027-01-01 and no predecessor, after the third plateau is dated 2026-03-01, is the timeline in date order, with predecessors and a line on the order, accepted by the official tool, while an unchanged import of unsorted dates keeps its order with no line? **yes**, the script saw a test pass that has this name: `shouldPutTheDatedMomentsBackInDateOrder` (T8)
  - K46. In a workspace imported from a timeline and exported, after a description is changed and a relationship added in `baseline`, does a new export into the same folder succeed, accepted by the official tool, with both changes in every architecture that inherits them and the rest, moments included, as before? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldShowAnEditOfTheWorkspaceInTheNextExport` (T8)
  - X8, **left out**: Carrying an edit of a node that moved or came back to its other elements in other plateaus (the model holds them as separate elements, and the export writes what the model holds)
- **C8. The warnings of `export calm` on an imported workspace name what it cannot put back, such as a flow that names a relationship the architect removed, while the documents stay accepted by the official tool, and name nothing that it did put back: an unchanged import of a valid document exports with no `warning:`**
  - FR24, above
  - FR25, above
  - FR26, required: When the id of an added plateau is the `unique-id` of an imported moment, the added moment is written under another `unique-id`, which its successors name as predecessor, and a line says so
    - K49. With an added plateau `one`, when the imported root moment has the `unique-id` `one`, is the timeline accepted, the root still `one` and the added moment under another `unique-id` that a line gives? **yes**, the script saw a test pass that has this name: `shouldGiveTheAddedMomentAUniqueIdOfItsOwn` (T8)
  - FR27, above
  - FR28, required: When the imported timeline named no predecessor and the export names some, one line says that the moments now name their predecessors
    - K48, above
    - K50, above
  - FR29, above
  - FR30, required: The architecture of an added plateau takes what the import kept for the whole architecture (document values, order and grouping of members, names that named nothing, relationships kept by tags) from the nearest imported plateau under it, even if it removes the element that holds them: unchanged, it says the same as the plateau it overrides
    - K53. For a plateau added over one whose document values differ from `baseline`'s, and that removes the element holding the moments, does its architecture keep the values, grouping and already dangling names of the plateau it overrides, with no line saying they are gone? **yes**, the script saw a test pass that has this name: `shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides` (T8)
    - K54. When an exported imported architecture gets a first plateau that removes its first node, does the export into the same folder give a timeline and two architectures, all accepted, the added one keeping the document values and the `composed-of` and `deployed-in` with their descriptions, with only the lines on plateau descriptions? **yes**, the script saw a test pass that has this name: `shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau` (T8)
  - FR31, required: When the element that holds the moments is gone, the timeline is written from the plateaus and one line says that what the moments, the timeline and the whole documents said is gone, even in a timeline that kept nothing for its documents. A workspace imported from an architecture gets no line about moments
    - K47. When the element that holds the moments is removed from an imported timeline that kept nothing for its whole documents, is the next export accepted, with a line saying that the values of the moments are gone, while an imported architecture with a plateau that loses the same element gets no line about moments? **yes**, and it was before the change, the script saw a test pass that has this name: `shouldWarnOfWhatItCannotPutBackAndOfNothingElse` (T8)
  - FR32, required: In a workspace imported from a timeline, the moment of a plateau that was removed or given another id is not written, no `calm.moment.` tag of it appears in any document or is counted among the `tags`, one line names the moment by its `unique-id`, and a `current-moment` that named it is left out with a line
    - K52, above
  - FR33, required: An imported architecture that gets its first plateau exports into the same folder as a timeline with one architecture for each plateau, and its lines name only what is lost or weakened
    - K54, above
  - FR34, required: The manual says what a changed imported timeline keeps and loses, with each new `warning:` line, and that an imported architecture with a host at the top needs that host put under an environment before its first plateau
    - K55. Does the manual say what a changed imported timeline keeps and loses, give each new `warning:` line as the program writes it, state the limit of a host at the top, and no longer say that an added plateau or a removed holder is silent? **yes**, judged by an agent (L122), who read `` src/doc/README.adoc:2773-2782 (what a changed imported timeline keeps and loses), :2866-2889 (the new `warning:` lines, worded as in CalmMoments.java), :2634 (a host at the top before a first plateau) `` (T8)
  - X9, **left out**: Removing from the export folder the files that a changed timeline no longer writes, such as `architecture.json` after the first plateau or the file of a removed plateau (the export deletes no file, and the run asks for no change of that)

## Tests

Before the change: 6099 passed, 0 failed; on the change: 6106 passed, 0 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 12 min 48 s before, 20 min 6 s now; 7 names more.

Slowest tests: `shouldWriteOnlyWhatTheOfficialToolAccepts`, 72 s; `every shipped file with no collection in brackets, saved with an edit of every kind, is the same bytes as the page of archicode-0.18.0 writes`, 47 s; `#81: the elements found by one call are those found by one compute each, on every plateau of the layered Brightcart, alone and compared, through every facet and in every tab`, 43 s.

## What changed

In the words of its authors:

- T8: The finished code of `refs/keep/r06` is back in the working tree, made with the edit and write tools. `git diff refs/keep/r06 -- src docs` prints nothing, so the nine files are identical to the kept ones and nothing else under `src` or `docs` differs. Nothing was rewritten or changed after that.
- What it brings: an imported CALM timeline keeps what its moments said when plateaus are added, re-parented, removed or renamed; an added plateau's architecture takes the values of the plateau it overrides; predecessors and date order are written as the official tool wants them; each loss gets a `warning:` line; the import always writes `calm.imported` for a timeline, and `unsorted` when dates are out of order; the manual and `CLAUDE.md` say so.
- Tests, as kept (not seen failing in this launch): new in `CalmImportRoundTripTest` are `shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`, `shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`, `shouldKeepTheImportedMomentsWhenAPlateauIsAdded`, `shouldGiveTheAddedMomentAUniqueIdOfItsOwn`, `shouldNameThePredecessorsOnceAPlateauIsReparented`, `shouldPutTheDatedMomentsBackInDateOrder` and `shouldLeaveOutTheMomentOfAPlateauThatIsGone`. `shouldShowAnEditOfTheWorkspaceInTheNextExport` and `shouldWarnOfWhatItCannotPutBackAndOfNothingElse` gain cases. The expected value in `CalmImportTest › shouldMakeAPlateauOfEachMomentOfATimeline` gains `"baseline": {}` (D118).
- Run on this code, all passing:
- The whole Java unit suite: exit 0, no failure or error in the reports (`CalmImportRoundTripTest` 28, `CalmImportTest` 13, `CalmExportTest` 27).
- `./mvnw -o test-compile pmd:check`: exit 0.
- Prettier on the seven Java files: clean.
- The JavaScript suite: 3756 passed, 0 failed, 1 skipped.
- `CalmImportIT` and `CalmExportIT`: 1 test each, both passed.
- K55, read: the manual says what a changed imported timeline keeps and loses, gives the new `warning:` lines with the wording of the code, states the limit of a host at the top, and no longer says that an added plateau or a removed holder is silent.
- Not run: the other integration tests, the coverage floors (`verify` with JaCoCo), the timing suite, the Rust suite and the native image. The manual was not rendered.
- For the human:
- The paragraph of `src/main/java/io/morin/archicode/CLAUDE.md` that still announced the refusal of a moving or returning node (line 84) is corrected in this change, as in the kept code, so it needs no correction by hand.
- The script reported that `CLAUDE.md` had changed while holding uncommitted work, and saved that version under `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L115`. I did not read it. If it holds an edit of yours, that edit is not in this change.
- Knowledge relied on:
- JaCoCo data file: `git status` shows no change to `jacoco-quarkus.exec`.
- `JAVA_TOOL_OPTIONS`: it is set in this shell. Running the integration tests with it emptied needed approval, so I ran them with the normal command, variable set; the two classes passed.
- Host at the top: the manual's limit rests on this item. I saw its two quoted lines still in `CalmPlacement.java` and `ElementIndexFactory.java`, but did not reproduce the load failure.
- T9: F1 is fixed. An imported timeline whose `baseline` has no imported element left, while a later plateau still holds one, now prints `what the moments, the timeline and the whole documents said is gone with the element that held it`, and names each relationship that tags kept. `CalmExportService` loads every plateau before overlaying any, and `CalmMoments.read` takes the `calm.imported` parts from all of them when no record is left. This is on top of the work already put back, which is otherwise unchanged.
- Subject of the commit: `fix(calm): tell a lost timeline when baseline has no imported element left`, if this change is committed alone.
- Test: a case added to `CalmImportRoundTripTest › shouldWarnOfWhatItCannotPutBackAndOfNothingElse`. It failed before the fix, and the official tool accepts the three files of its export.
- Documents: `CLAUDE.md` now says where the parts are read from. The manual states one limit, read in the code and not run: once no element of the import is left in any plateau, nothing says there was an import, and none of these losses is told.
- Passing: `Calm*Test`, `NativeReflectionConfigTest`, `ArchitectureDriftTest`, `ArchitectureModelTest`, `ShippedFilesTest`, `ManualExamplesTest`, `EditorHttpServerTest`, `CalmImportIT`, `test-compile pmd:check`, Prettier on the three Java files changed in this task, and the three `manual-*.test.js`.
- Not run: the whole suites, the coverage floors (JaCoCo was skipped) and the native image. The manual was not rendered.
- `jacoco-quarkus.exec` shows as modified after my test runs and is no part of this work; I left it for the script to put back.

Seen by the script:

- `src/doc/README.adoc`, changed, planned for T8
- `src/main/java/io/morin/archicode/CLAUDE.md`, changed, planned for T8
- `src/main/java/io/morin/archicode/export/CalmExportService.java`, changed, planned for T8
- `src/main/java/io/morin/archicode/export/CalmMapper.java`, changed, planned for T8
- `src/main/java/io/morin/archicode/export/CalmMoments.java`, changed, planned for T8
- `src/main/java/io/morin/archicode/export/CalmOverlay.java`, changed, planned for T8
- `src/main/java/io/morin/archicode/importer/CalmTimelineMapper.java`, changed, planned for T8
- `src/test/java/io/morin/archicode/cli/CalmImportRoundTripTest.java`, changed, planned for T8
- `src/test/java/io/morin/archicode/cli/CalmImportTest.java`, changed, planned for T8

One commit, on the branch `runizer/20270101-an-architect-opens-in-2a2e`; its last line is `Runizer: 20270101-an-architect-opens-in-2a2e-r06 run`.

## Where it did not pass, and the direction taken

- **code.** files that held your work, not committed, changed: src/main/java/io/morin/archicode/CLAUDE.md; as they were in .runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L115
  - **q-3, asked to the human: How does this work go on?**
    - go-on, go on: it is done again, at planning, and is counted from zero; your words are its direction
    - give-up, give up: nothing more is tried for r06: what it left is put aside, and the runs that do not need it go on
  - advised: go on if you can say what must be different, or once you have put right what it lacks
  - **answered: go-on**, passed on by an assistant, with these words: “The code of this run was finished: its seven tasks had passed, and only its verification was left. Nothing in it was refused. It is kept in git as the commit refs/keep/r06, made on the last commit of the branch. Keep the same needs and the same design. Plan as few tasks as possible: take that code back as it is (git diff HEAD refs/keep/r06 shows it, git show refs/keep/r06:\<path\> gives a file, its tests, README.adoc and CLAUDE.md included), run its tests, and change only what does not pass. Do not write it again.”

## Refused on the way, and noted by the readers

- L106, planning: refused by the script
  - no task changes src/main/java/io/morin/archicode/CLAUDE.md, which the design says to change
  - fields.partial: "src/test/javascript/manual-skeleton.test.js › no line of the manual is a draft line (starts with //)": no command may be given this name: leave it out, and say an effect that is wide
- L108, review-plan: passed
  - F1, noted: An imported architecture whose `deployed-in` container is nested in nothing still cannot take a first plateau: the load stops with `unknown kind node with no header.parent`, so the export fails. FR33 and the run's line promise that export with no such condition. K54 uses a host held inside a `composed-of`, so no check sees this shape. The import says nothing about it, and the planning's `other_needs` does not tell the human; only the manual will (D115, FR34). The limit is a visible, unconfirmed choice, hence noted. Seen again for the knowledge item: `CalmPlacement.java:386` makes such a host a `node` at the top. Relied on E97 for the failing load, which I did not run again. Right when the result says this limit to the human, who can then accept it or ask for a warning line at import (needs FR33 and FR34; design D115; src/main/java/io/morin/archicode/importer/CalmPlacement.java:386)
  - F2, noted: A plateau given another id is treated as added, so its architecture takes the whole-document values of the nearest imported plateau under it (D117, FR30). If the renamed moment had its own `flows`, `controls`, `adrs` or `metadata`, they are replaced by the other plateau's. The only line planned says that the moment `two` is left out, not that the architecture's values changed, so the architect can take the new file for the old one under another name. D117's stated cost names only the tagged relationships. Right when the D123 line, or at least the manual (T7), says that a renamed plateau's architecture takes these values from the plateau under it (design D113, D117, D123; planning T5 and T7)
  - F3, noted: FR30 lists `relationships kept by tags` among what an added plateau keeps `even if it removes the element that holds them`. The design does not keep them: `calm.unheld` and the shells go with their element, and the `tagged` part only lets the export say they are gone. K53 names values, grouping and dangling names, not these relationships. T2 repeats the wide wording, so its agent may try to carry them over. It bites, for example, when the removed first node holds an `options` relationship that names no node. Right when FR30 and T2 say that such a relationship is told as gone with its element (needs FR30; planning T2, first sentence)
  - F4, noted: K47 is marked as already true and points to a test that exists and passes today, while no line about moments is printed today (E95, E104). Run by name, the check says yes even if the case is never added. T6 does ask for the case and to see it fail, which is what protects it. Right when K47 is marked as not yet true, or its verification looks for the new case in the test (needs K47)
  - F5, noted: T5 asks for a test of `a broken record that no plateau has` without saying what it must show. By D122 a record is a tag that holds a `moment`: a readable tag with a wrong shape can be refused, but an unreadable one cannot be known to hold a `moment`, and would stay under `metadata.tags`, against the words of FR32. `So that a broken one is still refused` does not settle which case is meant, so the agent has to guess. Right when T5 says which broken tag is refused and what happens to an unreadable one of a plateau that is gone (planning T5)
- L118, review-plan: passed
- L120, verification: **refused**
  - F1, serious: In an imported timeline, the line saying that what the moments said is gone is not printed when `baseline` has no imported element left, although later plateaus still hold some. The kept data is read only if the load of `baseline` has `calm.` tags (`if (isFirst && !kept.isEmpty())`), so `moments` stays null and `calm.imported` of the other plateaus is never asked. Tried with the packaged jar: moment `one` holds `shop`, moment `two` adds `web`, both with `adrs` and `metadata`; `shop.yaml` replaced by an element with no tag. The export prints only the three lines on plateaus with no description. The timeline is written from the plateaus alone: the moments' `unique-id` `one`, descriptions and `adrs`, `current-moment`, the timeline's `metadata` and both architectures' `adrs` and `metadata` are all lost. A relationship kept in the removed element's tags would by the same reading not be named either. This breaks FR31, D119 and the need that a loss is always told, and makes false the manual's 'one line says that all this is gone'. Right when this case prints `what the moments, the timeline and the whole documents said is gone with the element that held it`, with a case in the test where `baseline` is left with no imported element (src/main/java/io/morin/archicode/export/CalmExportService.java:108)
- L122, verification: passed
- L124, review-knowledge: passed
  - F1, noted: The item holds today. Seen with the packaged jar built today: an architecture with a host at the top, once given a plateau, stops `export calm` with "unknown kind `node` with no `header.parent` (known: environment)"; a timeline of the same architecture exports, and its import says the `deployed-in` is kept in tags because nothing holds the host. Both quotes of P1 are in the files. But neither of them covers the last sentence, on the timeline: if the timeline import stopped leaving such hosts out, no quote would go stale and the sentence would stay. Right when a source from `importer/CalmLayers` (its javadoc: "A host that some moment has held by nothing is a host in no moment", quoted as the file wraps it) stands behind that sentence. The manual, changed by this run (`src/doc/README.adoc`, "Before a first plateau"), now tells the same limit: a later change of it has to correct both. (docs/knowledge/architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l.md:17)

## Knowledge

- `architecture/an-imported-calm-architecture-with-a-host-at-the-top-stops-l`: seen again
- A decision proposed: Decision, architecture (not confirmed by the human): an imported architecture keeps a host that nothing holds as a `node` at the top. Context: such a workspace stops loading once it has a plateau, and `export calm` then writes nothing. Decision: the import of an architecture alone and the plateau rules stay as they are, and the manual says what to do before the first plateau. Rejected: not making such a host a host at that import (every such import would lose its hosting in the model, with or without plateaus); letting a workspace with plateaus hold a `node` at the top (changes the plateau rules). Evidence: `src/doc/README.adoc`: "An architecture imported alone writes a host that nothing holds as a `node` with no parent."
- Reported: src/main/java/io/morin/archicode/CLAUDE.md: Under `## export calm`, the bullet on `metadata` says a node's `replaces` is written as written. That is incomplete for an imported workspace: `export calm` leaves out each entry that names an element with the same `calm.unique-id` as the node (`export/CalmMapper.withoutItself`, read, not run here), and no other line of the file says so.

## Met on the way, not done when it was said

- CLAUDE.md will be wrong on added plateaus: `src/main/java/io/morin/archicode/CLAUDE.md`, line 106, says that with a plateau added the timeline is that of `toTimeline`. This run makes it false. In r05 no task could edit this file, and the human corrected it by hand; line 84 is now right. (`runizer start needs/20270101-claude-md-will-be-wrong-on-added-plateau-5e30.md`)
- An imported architecture with a host at the top takes no plateau: Its first plateau stops every load until the architect puts the host under an environment (E97). This run only documents it (D115). The human may want the import or the plateau rules changed. (`runizer start needs/20270101-an-imported-architecture-with-a-host-at--ba8c.md`)
- A host that nothing holds still blocks a first plateau: An architecture imported alone writes such a host as a `node` at the top (`importer/CalmPlacement.java:386`). After a first plateau the workspace no longer loads, so the export writes nothing. The import says nothing about it: only the manual does, once this run is taken back (D115, not confirmed by you), and no check covers this shape. If you want a `warning:` line at import, that is a new need. (`runizer start needs/20270101-a-host-that-nothing-holds-still-blocks-a-3ba9.md`)
- Two lines of the instruction file stay wrong: In `src/main/java/io/morin/archicode/CLAUDE.md`, also in the kept version: the list of the `importer` classes under `## import calm` does not give `CalmLayers` and `CalmLineage`, and the `metadata` sentence of `## export calm` says `replaces` is there as written, while the export of an imported workspace leaves out the entries that name the same `calm.unique-id`. T8 does not correct them. (`runizer start needs/20270101-two-lines-of-the-instruction-file-stay-w-a63c.md`)
- Your correction of the instruction file comes back from the kept commit: The working tree now equals `HEAD`, whose paragraph still says a node that moves or comes back is refused. `refs/keep/r06` has that paragraph corrected, and T8 takes it from there, so the commit of this run will carry it. I did not open the copy saved under `.runizer/local/waves/`: if your own wording differs from the one in `refs/keep/r06`, compare them. (`runizer start needs/20270101-your-correction-of-the-instruction-file--9faa.md`)
- What was not checked at planning: No test of the kept code was run here. `git apply --check` needed an approval, so T8 brings the code back with the edit tools and checks it with `git diff refs/keep/r06`. That the kept commit fits comes from its parent being `HEAD`. (`runizer start needs/20270101-what-was-not-checked-at-planning-8300.md`)
- An imported architecture with a host at the top cannot take a first plateau: `import calm` of an architecture alone writes a host that nothing holds as a `node` with no parent. Once a plateau is added, the workspace no longer loads and `export calm` writes nothing, until the architect puts the host under an environment by hand. The wave left this as it is: only the manual tells it, and no check covers that shape. The human may accept the limit, or ask for a `warning:` line at import or for another placement. (`runizer start needs/20270101-an-imported-architecture-with-a-host-at--c180.md`)

## Also

- Changed during the stop, and left alone: src/main/java/io/morin/archicode/CLAUDE.md
- L109: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L109`
- L110: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L110`
- L111: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L111`
- L112: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L112`
- L113: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L113`
- L114: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L114`
- What r06 left is put back; it is kept in refs/runizer/20270101-an-architect-opens-in-2a2e/r06.
- Changed during the stop, and left alone: src/main/java/io/morin/archicode/CLAUDE.md
- L121: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20270101-an-architect-opens-in-2a2e/saved/L121`
- L121: 14903 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `.runizer/local/tests/main.json`, `node_modules/.bin/acorn`, `node_modules/.bin/calm`…

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| L104 | needs | 6 min 30 s | 7,790,454 | 57,700 |
| L105 | design | 5 min 41 s | 2,718,997 | 52,224 |
| L106 | planning | 4 min 56 s | 2,755,598 | 49,420 |
| L107 | planning | 2 min 55 s | 990,389 | 30,915 |
| L108 | review-plan | 6 min 9 s | 3,200,386 | 56,340 |
| L109 | T1, task | 7 min 3 s | 1,658,084 | 12,490 |
| P68 | T1, `shouldShowAnEditOfTheWorkspaceInTheNextExport`, seen to pass | 62 s | | |
| L110 | T2, task | 13 min 10 s | 4,324,935 | 50,804 |
| P69 | T2, `shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`, seen to pass | 43 s | | |
| P70 | T2, `shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`, seen to pass | 44 s | | |
| L111 | T3, task | 11 min 44 s | 3,844,614 | 32,278 |
| P71 | T3, `shouldKeepTheImportedMomentsWhenAPlateauIsAdded`, seen to pass | 65 s | | |
| P72 | T3, `shouldGiveTheAddedMomentAUniqueIdOfItsOwn`, seen to pass | 51 s | | |
| P73 | T3, `shouldNameThePredecessorsOnceAPlateauIsReparented`, seen to pass | 49 s | | |
| L112 | T4, task | 15 min 47 s | 3,263,417 | 29,756 |
| P74 | T4, `shouldPutTheDatedMomentsBackInDateOrder`, seen to pass | 111 s | | |
| L113 | T5, task | 12 min 1 s | 3,653,503 | 42,745 |
| P75 | T5, `shouldLeaveOutTheMomentOfAPlateauThatIsGone`, seen to pass | 96 s | | |
| L114 | T6, task | 61 min 13 s | 4,814,701 | 36,219 |
| P76 | T6, `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`, seen to pass | 2 min 21 s | | |
| L115 | T7, task | 6 min 44 s | 5,167,126 | 35,798 |
| L117 | planning | 2 min 32 s | 1,976,085 | 25,185 |
| L118 | review-plan | 81 s | 901,591 | 12,628 |
| L119 | T8, task | 22 min 36 s | 5,384,179 | 54,608 |
| P77 | T8, `shouldShowAnEditOfTheWorkspaceInTheNextExport`, seen to pass | 52 s | | |
| P78 | T8, `shouldWarnOfWhatItCannotPutBackAndOfNothingElse`, seen to pass | 55 s | | |
| P79 | T8, `shouldKeepTheImportedMomentsWhenAPlateauIsAdded`, seen to pass | 48 s | | |
| P80 | T8, `shouldGiveTheAddedMomentAUniqueIdOfItsOwn`, seen to pass | 48 s | | |
| P81 | T8, `shouldNameThePredecessorsOnceAPlateauIsReparented`, seen to pass | 51 s | | |
| P82 | T8, `shouldPutTheDatedMomentsBackInDateOrder`, seen to pass | 56 s | | |
| P83 | T8, `shouldLeaveOutTheMomentOfAPlateauThatIsGone`, seen to pass | 56 s | | |
| P84 | T8, `shouldGiveAnAddedPlateauTheValuesOfTheOneItOverrides`, seen to pass | 53 s | | |
| P85 | T8, `shouldKeepTheDocumentWhenAnArchitectureGetsItsFirstPlateau`, seen to pass | 52 s | | |
| P86 | all the tests: 6106 passed, 0 failed | 23 min 0 s | | |
| P87 | the command of C13, as announced | 0.0 s | | |
| L120 | verification | 4 min 43 s | 4,606,076 | 40,041 |
| L121 | T9, task | 14 min 37 s | 1,809,674 | 26,119 |
| P88 | all the tests: 6106 passed, 0 failed | 20 min 6 s | | |
| P89 | the command of C13, as announced | 0.0 s | | |
| L122 | verification | 2 min 35 s | 3,089,071 | 22,650 |
| L123 | retrospective | 86 s | 1,031,745 | 13,369 |
| L124 | review-knowledge | 69 s | 1,031,444 | 9,882 |

- T1: 8 min 6 s; 1,658,084 tokens read, 12,490 written
- T2: 14 min 36 s; 4,324,935 tokens read, 50,804 written
- T3: 14 min 29 s; 3,844,614 tokens read, 32,278 written
- T4: 17 min 39 s; 3,263,417 tokens read, 29,756 written
- T5: 13 min 37 s; 3,653,503 tokens read, 42,745 written
- T6: 63 min 34 s; 4,814,701 tokens read, 36,219 written
- T7: 6 min 44 s; 5,167,126 tokens read, 35,798 written
- T8: 30 min 27 s; 5,384,179 tokens read, 54,608 written
- T9: 14 min 37 s; 1,809,674 tokens read, 26,119 written

In all: 266 min 53 s; 64,012,069 tokens read, 691,171 written. Stopped 4 times before the end, then gone on. What L103 and L116 had used is not known.

## What this version does not do

An agent that gives no result, or a wrong form, is asked once more. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.
