# In the editor served by the archicode command, a button exports the workspace…: result

Run `20261231-in-the-editor-served-by-the-5a3f`. Also: [needs](needs.md), [design](design.md), [plan](plan.md).

**Done.**

Full form, profile LOW, with claude-code. It started from `main` at 7449cb3128049b0f4026bc89443c0baaa9854df5: the initial state of every file is there.

Chosen without you, not confirmed: 7 in [needs](needs.md), 18 in [design](design.md).

## Not proven

- K5 is read by an agent, not by a test: Can each sentence of the report be read in full, with no ellipsis or hidden overflow, and a long list be scrolled inside the window?
- K8 is read by an agent, not by a test: Are two exports asked at the same time kept from taking the sentences of each other?
- K17 is read by an agent, not by a test: Does the manual say how to export from the served editor, where the files go and that saving comes first?

## Each demand, and its proof

- **N1. In the editor served by the archicode command, a button exports the workspace as CALM.**
  - FR1, required: On the served folder, one click writes what `archicode export calm` with no option writes for that folder: the same files, the same bytes, in the same place.
    - K1. On a workspace with two plateaus and things CALM cannot hold, does the request of the button leave the same files, byte for byte, as `export calm` on a copy, and answer the sentences the command prints after `warning: `, in the same order? **yes**, the script saw a test pass that has this name: `exportsCalmWithTheFilesAndWarningsOfTheCommand` (T2)
    - K2. Is the button on every page of a served folder, one click sending one export request, and is it absent on a page with no server, in a picked folder and in a browser workspace opened from a served page? **yes**, the script saw a test pass that has this name: `the CALM export button is on every page of a served folder and nowhere else` (T4)
  - FR2, required: The button is on every page of the served folder and nowhere else: not on a page with no server (published, or opened from a disk), not in a folder picked in the browser, not in a browser workspace opened from a served page.
    - K2, above
  - FR3, required: While a change is not saved, or typed text is not applied, a click exports nothing and tells the user to save first.
    - K3. With an unsaved change, then with typed text not applied, does a click send no export request and say to save first? **yes**, the script saw a test pass that has this name: `an unsaved change or typed text stops the CALM export with a sentence` (T5)
  - FR8, required: When the export is refused, the page shows the sentences of the `error:` lines the command line would print, shows no success, and no CALM file is written.
    - K9. On a workspace with no plateau whose `uses` leads nowhere, is the answer a failure that holds the sentence of the command, with no CALM folder made? **yes**, the script saw a test pass that has this name: `refusesACalmExportWithTheErrorOfTheCommand` (T2)
    - K10. On a refusal, then on a server that does not answer, does the page say so with the sentence it got, show no success, and send a new request at the next click? **yes**, the script saw a test pass that has this name: `a refused or unanswered CALM export says so and can be asked again` (T4)
  - FR9, required: When the server does not answer, or refuses the request, the page says that the export failed, and the button can be used again.
    - K10, above
  - NFR1, required: Only the page of this server can start an export: a request without the token, from another origin or by GET writes nothing.
    - K11. Is an export asked without the token, from another origin or by GET refused, with no CALM folder made? **yes**, the script saw a test pass that has this name: `refusesACalmExportNotAskedByThePageOfTheServer` (T2)
  - NFR2, required: An export started from the page writes nothing outside the served folder: when the settings or a link would take a file out of it, it is refused with a sentence and writes nothing.
    - K12. With a views path of `../drawings`, then with a `views-calm` that is a link out of the folder, is the export refused with a sentence and nothing written outside? **yes**, the script saw a test pass that has this name: `writesNoCalmFileOutsideTheServedFolder` (T3)
  - NFR5, required: The export from the page works in the packaged application.
    - K16. Does `editor serve` of the packaged application write the CALM documents when asked as the page asks? **yes**, the script saw a test pass that has this name: `exportsCalmFromThePackagedApplication` (T2)
  - NFR6, required: The manual says how to export from the served editor, where the files go and that saving comes first.
    - K17. Does the manual say how to export from the served editor, where the files go and that saving comes first? **yes**, judged by an agent (L18), who read `` src/doc/README.adoc:2730: the paragraph *Export as CALM* says to use the button in the top bar, that the files go to `<views>-calm` (`views-calm` by default) in the served folder on the server's machine, and to save first. `` (T6)
  - X1, **left out**: Choosing the output folder or one plateau from the page. (nobody asked for it, and the command with no option writes every plateau)
  - X2, **left out**: Exporting from the published page, a page opened from a disk or a browser workspace. (the need names the editor served by the command, and the existing export runs in the Java program)
  - X3, **left out**: Downloading or viewing the CALM documents in the page. (nobody asked for it; the files are in the folder of the user)
- **N2. What the export leaves out or weakens is shown to the user.**
  - FR4, required: After an export, the page shows the folder written and every sentence the command line prints as a `warning:` for the same workspace, in the same order, each readable in full.
    - K1, above
    - K4. Given an answer of 40 sentences, does the page show the folder and the 40 in order, still after a redraw, and no more once closed or once a sample is opened? **yes**, the script saw a test pass that has this name: `the CALM report shows the folder and every sentence until closed or another workspace opens` (T4)
    - K5. Can each sentence of the report be read in full, with no ellipsis or hidden overflow, and a long list be scrolled inside the window? **yes**, judged by an agent (L18), who read `` src/main/editor/style.css:700-708: `.calm-export-report` has `max-height: 60vh`, `overflow-y: auto` and `overflow-wrap: anywhere`, with no ellipsis or `nowrap`, inside `.app-dialog-wide`, itself capped to the window (style.css:2629-2633). Read, not laid out in a browser. `` (T4)
  - FR5, required: The report stays through redraws until the user closes it, and never stays over another workspace.
    - K4, above
  - FR6, required: When the command would print no warning, the page says that nothing was left out or weakened, and names the folder.
    - K6. When the answer holds no sentence, does the page name the folder and say that nothing was left out or weakened? **yes**, the script saw a test pass that has this name: `a CALM export with no warning says that nothing was left out or weakened` (T4)
  - FR7, required: A report holds the sentences of its own export only: none of an earlier export, done or refused, nor of one asked at the same time.
    - K7. After an export with losses, then one that warns while loading and is refused, then one of a workspace with no loss, does each answer hold its own sentences only? **yes**, the script saw a test pass that has this name: `answersEachCalmExportWithItsOwnSentencesOnly` (T2)
    - K8. Are two exports asked at the same time kept from taking the sentences of each other? **yes**, judged by an agent (L18), who read `` src/main/java/io/morin/archicode/cli/EditorHttpServer.java:504-517: emptying the warnings, the export and taking them in `finally` are one `synchronized (writeLock)` block, and no other route of the server adds a warning. `` (T2)
  - NFR3, required: A sentence of the report is shown as text, whatever the manifests put in it.
    - K13. Does a sentence that holds `<img src=x>` appear in the report as those characters and not as an element? **yes**, the script saw a test pass that has this name: `the CALM report shows the markup of a sentence as text` (T4)
- **N3. The button reuses the export that already exists.**
  - FR1, above
  - FR4, above
  - FR8, above
  - NFR4, required: The page and the server are held to the same request and the same answer by one case file.
    - K14. For the request of the shared case file, does the server give the answer written in it? **yes**, the script saw a test pass that has this name: `answersACalmExportAsTheSharedCaseSays` (T2)
    - K15. Does the page send the request of the shared case file, and show the folder and sentences of its answer? **yes**, the script saw a test pass that has this name: `the page sends the CALM export request of the shared case and shows its answer` (T4)
  - X1, above
  - X2, above
  - X4, **left out**: Changing what `archicode export calm` writes or prints, its folder outside the workspace included. (the need reuses the export and asks no change of the command)
  - X5, **left out**: Deleting the files of a plateau that was renamed or removed. (the existing export deletes no file)

## Tests

Before the change: 6038 passed, 0 failed; on the change: 6053 passed, 0 failed. Run by `cargo nextest run --profile ci`, then `npm run editor:build && node --test --test-reporter=junit --test-reporter-destination=target/junit-node.xml "src/test/javascript/**/*.test.js"`, then `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, then `./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true`, then `./mvnw -o verify -B -q -DskipITs=false -Dtest=NoUnitTest -Dsurefire.failIfNoSpecifiedTests=false -Dplugin.asciidoctor.skip=true -Djacoco.skip=true -Dpmd.skip=true`: a test that is not among them was seen by nobody.

All the tests: about 9 min 17 s before, 10 min 31 s now; 15 names more.

Slowest tests: `shouldEndEveryOneKeyMistakeInSuccessOrAnErrorLine`, 36 s; `shouldWriteOnlyWhatTheOfficialToolAccepts`, 27 s; `anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint(QuarkusMainLauncher)`, 27 s.

## Suites with no test that can be run alone: they count only as a whole (CG-AE)

- `npm run kernel:build && ARCHICODE_TIMING=1 node --test --test-reporter=junit --test-reporter-destination=target/junit-timing.xml --test-name-pattern="#125: the first" src/test/javascript/viewpoint-kernel/performance-budget.test.js`, in `.`

## What changed

In the words of its authors:

- T1: Commit subject: `refactor: let a caller of the CALM export check each file before it is written`.
- `CalmExportService` has a new `export(workspacePath, output, beforeWriting)` that returns the folder. It gives every file to `beforeWriting` before the folder is made or anything is written. The two-argument `export` keeps its signature and passes a check that does nothing. No test was added or changed.
- Seen failing: with the two-argument form temporarily printing each file checked and whether its folder existed, `shouldWriteOneArchitectureForEveryPlateau` failed on that output. It listed the four architectures and `timeline.json`, each with `false`. The temporary line was then removed.
- After that, `CalmExportTest` (25 tests) and `NativeReflectionConfigTest` (3) passed, `./mvnw -o test-compile pmd:check` passed, and Prettier accepts the file. No test makes the check throw: that nothing is left on disk then is read in the code, and T3's `writesNoCalmFileOutsideTheServedFolder` is the test planned to show it.
- For whoever follows: the design says the `CLAUDE.md` notes on `export calm` and on the editor will name the route and the button, but none of T2 to T6 lists a `CLAUDE.md` among its files. This task changes no behaviour, so I left them as they are.
- T2: Design: `editor serve` now has `POST /api/fs/export-calm`, which runs the existing `CalmExportService` on its own workspace file under the write lock and answers as D8 says (200 `folder` and `warnings`, 422 `warnings` and `errors`). The warnings are emptied before the export and taken in a `finally`, and `Warnings.PREFIX` is public so the server can strip it; the check before writing does nothing yet, which is T3's job.
- Commit subject: `feat: export the workspace as CALM from the server of editor serve`.
- Tests written, in `EditorHttpServerTest`: `exportsCalmWithTheFilesAndWarningsOfTheCommand` (K1), `answersEachCalmExportWithItsOwnSentencesOnly` (K7), `refusesACalmExportWithTheErrorOfTheCommand` (K9), `refusesACalmExportNotAskedByThePageOfTheServer` (K11), `answersACalmExportAsTheSharedCaseSays` (K14), and one more, `namesAFailureOfTheCalmExportThatNobodyExpected`, for the `unexpected <exception>` answer, which no named test reaches. In `EditorServeIT`: `exportsCalmFromThePackagedApplication` (K16); the start and stop of the process moved into a `serving` helper, and `servesTheEditorAndStops` keeps its assertions. The new shared file is `calm-export-cases.json`, with one written case (C01) and one refused case (C02). K8: emptying, export and taking the warnings are one `synchronized (writeLock)` block.
- Seen failing: the six new server tests failed before the route existed (404 `unknown route: export-calm`). The integration test was written after the route, so I disabled the route for one run: it failed with the same 404, and passed once the route was restored.
- Passed: `EditorHttpServerTest` (42 tests, 1 skipped), `EditorServeIT` (2 tests, on the jar), `./mvnw -o test`, `./mvnw -o test-compile pmd:check`, `npm run format:check`, the node suite on the page already built in `target/`, and `node scripts/check-editor.mjs --layers`.
- Not checked: the native image (the CI Native job runs `EditorServeIT` on it). `reflect-config.json` is unchanged, as no class was added.
- For T4: only the server test reads `calm-export-cases.json` so far. I have not opened its two workspaces in the editor, which the project's rule on shipped fixtures asks of a test (F2).
- T3: Design: the route `export-calm` now gives the service a check that refuses any file whose closest existing part, a link included, does not really lie in the served folder, or is a dangling link. The walk to that part was already in `resolve`, so it is now one method, `closestExisting`, used by both.
- Commit subject: `feat: refuse a CALM export of the editor server that would leave the served folder`.
- Test written: `writesNoCalmFileOutsideTheServedFolder` in `EditorHttpServerTest`.
- Seen failing: before the check, a views path of `../drawings` answered 200 and wrote `drawings-calm` beside the served folder.
- The test covers a views path of `../drawings`; a `views-calm` that is a link out, then a dangling link; a file inside `views-calm` that is a link out; and a link that stays inside, which is written through. It checks that the folder outside is unchanged.
- Passed: `./mvnw -o test`, `./mvnw -o test-compile pmd:check`, `npm run format:check`, `node scripts/check-editor.mjs --layers`. Not run: the integration tests, the native image and the node suite (no JavaScript changed). `reflect-config.json` is unchanged, as no class was added.
- Not covered: the full-path name for a file on another Windows drive has no test. A link put in place by another program between the check and the write would not be seen; this is read in the code, not tried.
- T4: Design: the top bar of a served folder has `Export as CALM` after Cancel and Save; a click opens the app dialog of kind `calm-export`, asks the server through `serverCalmExport()`, and fills that dialog with the folder and the warnings, or with the errors. A dialog closed or removed meanwhile drops the answer with no redraw.
- Commit subject: `feat: add the Export as CALM button and its report to the served editor`.
- The six button tests failed before the code existed. After it: the whole node suite passes with the coverage floor (3750 tests, 3748 passed, 2 skipped, 0 failed), and `npm run format:check`, `npm run lint` and `npm run editor:check` pass (99 upward pairs, max 99).
- K5, by reading `style.css`: the report has `max-height: 60vh`, its own vertical scroll and `overflow-wrap: anywhere`, with no ellipsis or `nowrap`, inside a dialog already capped to the window.
- Not seen in a real browser: Playwright's Chromium for this version is not installed and listing the browser folder was refused, so layout, focus and scrolling are untried. The node tests stub the DOM for the Tab cycle. The e2e suite and the Java suites were not run (no Java code changed here). A redraw while the report is open should put its scroll back at the top (read in the code, not tried).
- Until T5 is done, a click with typed text not applied exports what is on disk, and the redraw loses the typed text.
- In the test support, `served-fake.js` answers `export-calm`, and its `json()` now parses a text body as a browser does.
- T5: Design: a click on `Export as CALM` now only says `Save your changes first, or finish the form on screen: the export holds what is saved.` in an `alert()` when `workspaceExportIsPending()` is true or a text field or textarea of the create form is not empty (`createFormHoldsText`). It sends no request and draws nothing, so the typed text stays, and `draftTyped` and Save behave as before.
- Commit subject: `feat: stop the CALM export of the page while something is not saved`.
- Test written: `an unsaved change or typed text stops the CALM export with a sentence` (K3), in `calm-export-button.test.js`. It covers text in an input and in a textarea of the create form, an untouched create form (which exports), typed text not applied and an unsaved change. It failed before the fix because text in the create form still sent a request.
- Settled from the readers' note: a dangling link now has its own refusal sentence (D21). `writesNoCalmFileOutsideTheServedFolder`, added earlier in this run, now expects it for a dangling link pointing out of the folder and one pointing inside, and failed on the old sentence first.
- Passed: `npm run test:coverage` (3751 tests, 3749 passed, 2 skipped, 0 failed, floor held), `npm run lint`, `npm run editor:check` (99 upward pairs, max 99), all the Java unit tests, PMD, and `npm run format:check`. After the coverage and lint runs, the only JavaScript change was Prettier's layout of the test file; the CALM button tests and `manual-voice` passed again after it.
- Not run: the integration tests, the e2e suite and a real browser, so the `alert()` is seen only through the node sandbox.
- T6: Design: `[[serve-the-editor]]` gains one paragraph, \*Export as CALM\*: what the button does, where the files go (nothing is downloaded), save first, what the page shows, what is refused outside the served folder, and that a browser workspace has no such button. `[[export-calm]]` gains one line that links to it.
- Commit subject: `docs: say how to export as CALM from the served editor`.
- Passed: `manual-voice`, `manual-howto` and `manual-skeleton` (31 tests, 0 failed), run again after the last rewording.
- K17, by reading the paragraph: it says how to export (the button in the top bar of the served folder), where the files go (`<views>-calm` in the served folder, on the machine of the server) and that saving comes first. The behaviour described was checked against the button, dialog and server code, not tried in a browser.
- Not run: the Asciidoctor build of the manual (the change adds two plain paragraphs with links to existing anchors), and the other suites, since no code changed in this task.
- T7: Design: one sentence of the \*Export as CALM\* paragraph in `[[serve-the-editor]]` (`src/doc/README.adoc`) no longer writes `-calm` as a code span, which the command reference test read as an option. It now names the folder as `views-calm` for the default `views`; no code or test changed.
- Commit subject: `docs: name the CALM folder without a code span that reads as an option`.
- Seen failing before the edit: `everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand`, with "line 2730 writes `-calm`". It was run again on the files as they are now and passes.
- Passed after the edit, on the first try of this task: all the Java unit tests (`./mvnw -o test`), and the node test files that read the manual (31 tests in the three `manual-*` files, 126 in the eight others, 0 failed; run on the page already built in `target/`).
- Not run: the whole node suite, the integration tests, the e2e suite and the Asciidoctor build of the manual.
- T8: Design: before it exports, a click on `Export as CALM` now also compares the text of the CodeMirror editor of Files, and of each Settings JSON editor, with what the page holds (`codeEditorHoldsOtherText` in `presentation/dialogs.js`). If one differs, even with no `input` event, it only says to save first: it sends no request and draws nothing, so the pasted, cut or deleted text stays.
- Commit subject: `fix: stop the CALM export while a code editor holds text the page does not`.
- Test written: more cases in `an unsaved change or typed text stops the CALM export with a sentence` (`calm-export-button.test.js`), with a stand-in for CodeMirror mounted by the page's own mount functions and changed with no `input` event: a paste and a cut of everything in Files, a delete in a Settings editor. It also checks that untouched editors still export, a CRLF file included. It failed before the fix (`a paste in the editor of Files: no request`).
- The note in `presentation/CLAUDE.md` now says this.
- Passed on the final files: `npm run test:coverage` (3751 tests, 3749 passed, 2 skipped, 0 failed, floor held), `npm run lint`, `npm run editor:check` (99 upward pairs, max 99), `npm run format:check`. The Java unit tests passed too, run before a last simplification of `dialogs.js`; no Java file changed in this task.
- Not run: the integration tests, the native image, the e2e suite and a real browser, so this is not tried with the real CodeMirror. The manual is unchanged: its `save first` still holds.

Seen by the script:

- `src/doc/README.adoc`, changed, planned for T6
- `src/main/editor/composition/events.js`, changed, planned for T4
- `src/main/editor/names.json`, changed, planned for T4, T5
- `src/main/editor/persistence/folder-access.js`, changed, planned for T4
- `src/main/editor/presentation/CLAUDE.md`, changed, outside the plan
- `src/main/editor/presentation/dialogs.js`, changed, planned for T4, T5
- `src/main/editor/presentation/element-form.js`, changed, planned for T5
- `src/main/editor/presentation/help-and-settings.js`, changed, outside the plan
- `src/main/editor/presentation/theme.js`, changed, outside the plan
- `src/main/editor/presentation/top-panel.js`, changed, planned for T4
- `src/main/editor/style.css`, changed, planned for T4
- `src/main/java/io/morin/archicode/CLAUDE.md`, changed, outside the plan
- `src/main/java/io/morin/archicode/Warnings.java`, changed, planned for T2
- `src/main/java/io/morin/archicode/cli/EditorHttpServer.java`, changed, planned for T2, T3
- `src/main/java/io/morin/archicode/export/CalmExportService.java`, changed, planned for T1
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java`, changed, planned for T2, T3
- `src/test/java/io/morin/archicode/it/EditorServeIT.java`, changed, planned for T2
- `src/test/javascript/viewpoint-kernel/calm-export-button.test.js`, added, planned for T4, T5
- `src/test/javascript/viewpoint-kernel/calm-export-cases.json`, added, planned for T2
- `src/test/javascript/viewpoint-kernel/served-fake.js`, changed, planned for T4

One commit, on the branch `runizer/20261231-in-the-editor-served-by-the-5a3f`; its last line is `Runizer: 20261231-in-the-editor-served-by-the-5a3f run`.

## Refused on the way, and noted by the readers

- L4, review-plan: passed
  - F1, noted: D15 and T4 say the button is there also when the page could not load the workspace, so that the server answers with its own sentences. It will not be: a failed load leaves `AppState.workspace` null, and `render()` draws the error card and returns before the top bar (`composition/render.js:22-39`). Tried on a served folder with a broken `.archicode.yaml`: top bar drawn false, error card true. If this stays, the T4 agent either believes a test of `renderTopPanelHtml()` that no user can see, or changes `presentation/landing.js`, which is not in its files. No check needs the button there. It is right when D15 and T4 say that the error card has no button. (design D15, task T4; src/main/editor/composition/render.js:22-39)
  - F2, noted: `calm-export-cases.json` ships small workspaces (T2). The Java test loads them, but no planned test opens them in the editor: K15 only replays the recorded answer. The project's `CLAUDE.md` says every shipped fixture is loaded by the command line and by the editor in a test, that a failing one is pinned by its error message, and that the plan names that test. If this stays, a case workspace that the editor reads differently goes unnoticed and the rule is broken. It is right when T4 has `calm-export-button.test.js` open the files of each case in the page: no fatal error for the one that succeeds, and the author's sentence for the refused one. (planning T2 and T4; CLAUDE.md, Conventions)
  - F3, noted: No task or check runs the gates that CI holds on the code these tasks write: `npm run format:check` (Java, page sources and tests), `npm run lint`, and PMD (`./mvnw test-compile pmd:check`). The listed Java suites either stop before `verify` or skip PMD. If this stays, every check can say yes and the pull request still fails. It is right when T2, T3, T4 and T5 say to run these commands before they end. (planning; CLAUDE.md, Build \& Test)
- L7, T2, read-task: passed
- L9, T3, read-task: passed
  - F4, noted: A dangling link is refused whatever it points to, and the sentence then says the file `would be written outside the served folder`. For a link such as `views-calm/architecture.json -> ../kept/new.json`, whose target is inside the folder and does not exist yet, that is false. The refusal is what D10 asks; only the reason given is wrong. If it stays, a user with such a link looks for a way out of the folder that is not there, although the advice to remove the link still works. Read in the code, not run. It is right when the sentence also holds for a dangling link, for instance by saying that the link leads nowhere. (src/main/java/io/morin/archicode/cli/EditorHttpServer.java:529-536 (`requireExportInside`), 639-642 (`stayInside`))
- L13, T7, task: refused by the script
  - D23: from: T7 does not exist
- L15, verification: **refused**
  - F1, serious: Text pasted, cut or deleted in the code editor of Files is not seen as typed text, so `Export as CALM` exports anyway and the redraw throws the text away. CodeMirror handles these edits itself and cancels the native event (`handlers.paste` in `node_modules/@codemirror/view`; `preventDefault: true` on Backspace and Delete in the keymap), so no `input` event sets `draftTyped`. Tried in Node with an editor whose document differs from the file and no `input` event (`.runizer/local/try/paste.test.js`): `draftTyped` false, `fileHasUnsavedChanges` true, no alert, one export request, the editor destroyed, the report opened. The user loses what they pasted and is shown a successful export of the old file. The JSON editors of Settings are the same editor and `draftTyped` is their only guard too (read, not tried). Not tried in a real browser. Right when: with a Files or Settings code editor whose text differs from what the page holds, however it got there, a click only says to save first, sends nothing and draws nothing (for Files, `fileHasUnsavedChanges` already compares the text), and a test does it without an `input` event. (src/main/editor/presentation/dialogs.js:124)
- L16, T8, task: refused by the script
  - D24: from: T8 does not exist
  - D25: from: T8 does not exist
- L18, verification: passed
  - F2, noted: After a paste, a cut or a delete in a code editor, the click says `Save your changes first`, but `Save all changes` and `Cancel` stay disabled: they light only when `countUnsavedChanges()` or `draftTyped` says so (`presentation/top-panel.js:102-116`), and these edits set neither. The user cannot follow the sentence until they type a character; leaving the page instead drops the text. Save was already disabled after such an edit before this change. Read in the code, not tried in a browser. Right when this refusal leaves Save usable for that text, or says how to light it. (src/main/editor/presentation/dialogs.js:152)

## Knowledge

- Advice for what comes next: The test suites listed at launch do not run `npm run format:check`, `npm run lint` or PMD (`./mvnw test-compile pmd:check`), which CI enforces: a task that writes Java or page code should be told to run the ones that apply before it ends.

## Met on the way, not done when it was said

- Export as a file empties a typed form when it refuses: In a browser workspace, `workspace-export` with typed text sets the status line and calls `requestRedraw()` (`composition/events.js`), and a redraw draws the forms again from the model, so the typed text should be lost. Read in the code, not run. (`runizer start needs/20261231-export-as-a-file-empties-a-typed-form-wh-3616.md`)
- Typed text in the create form is not seen as a draft: `handleAppInput` sets `draftTyped` for `.element-edition-form`, `.settings-view` and `.file-view` only, so leaving or redrawing `.create-element-form` drops what was typed without asking. Read in the code, not run. (`runizer start needs/20261231-typed-text-in-the-create-form-is-not-see-2acf.md`)
- The CLAUDE.md notes will not mention the new route and button: The design asks for the `CLAUDE.md` notes on `export calm` and on the editor to say the route and the button. No task holds it, since a task may not touch a file that sets up an agent: `src/main/java/io/morin/archicode/CLAUDE.md` and `src/main/editor/CLAUDE.md` are left for a human or the retrospective to update. (`runizer start needs/20261231-the-claude-md-notes-will-not-mention-the-686d.md`)
- Text pasted, cut or deleted in a code editor is seen only by Export as CALM: CodeMirror handles these edits with no `input` event, so `draftTyped` stays false, and this change adds the text comparison (`codeEditorHoldsOtherText`) to the CALM button alone. `Save all changes` and `Cancel` stay disabled (`presentation/top-panel.js`), so a user told by the button to save first cannot, until they type a character. The question asked on leaving the form, `Export as a file` and the opening of a sample rely on the same flag (`composition/events.js`), so the pasted text can be lost without a word. Read in the code, not tried in a browser. (`runizer start needs/20261231-text-pasted-cut-or-deleted-in-a-code-edi-a6f6.md`)

## Also

- Changed by the tests, and put back: `jacoco-quarkus.exec`. What the tests wrote: `.runizer/local/waves/20261231-in-the-editor-served-by-the-5a3f/saved/P2-written`
- L6: changed, named by nobody, and put back: `jacoco-quarkus.exec`; a copy is in `.runizer/local/waves/20261231-in-the-editor-served-by-the-5a3f/saved/L6`
- L7: 14545 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- L17: 15263 files that git ignores were written meanwhile. They are not in the commit, and have no copy: `node_modules/.bin/acorn`, `node_modules/.bin/calm`, `node_modules/.bin/csv2json`…
- Tests that passed before the change, and that no pass shows now (1): the real page: --statements HEAD passes

## Time and tokens

L: an agent. P: tests, run by the script.

| | What | Time | Tokens read | Tokens written |
| --- | --- | --- | --- | --- |
| P1 | all the tests: 6038 passed, 0 failed | 9 min 17 s | | |
| P2 | one test, to try: 203 passed, 0 failed | 2 min 4 s | | |
| L1 | needs | 3 min 16 s | 1,752,617 | 30,987 |
| L2 | design | 3 min 53 s | 2,325,815 | 36,462 |
| L3 | planning | 2 min 8 s | 1,323,783 | 21,146 |
| L4 | review-plan | 3 min 53 s | 3,329,737 | 35,113 |
| L5 | T1, task | 3 min 13 s | 929,443 | 7,033 |
| P3 | T1, `shouldWriteOneArchitectureForEveryPlateau`, seen to pass | 40 s | | |
| L6 | T2, task | 13 min 59 s | 4,595,293 | 36,134 |
| P4 | T2, `exportsCalmWithTheFilesAndWarningsOfTheCommand`, seen to pass | 36 s | | |
| P5 | T2, `answersEachCalmExportWithItsOwnSentencesOnly`, seen to pass | 37 s | | |
| P6 | T2, `refusesACalmExportWithTheErrorOfTheCommand`, seen to pass | 36 s | | |
| P7 | T2, `refusesACalmExportNotAskedByThePageOfTheServer`, seen to pass | 35 s | | |
| P8 | T2, `answersACalmExportAsTheSharedCaseSays`, seen to pass | 35 s | | |
| P9 | T2, `exportsCalmFromThePackagedApplication`, seen to pass | 36 s | | |
| L7 | T2, read-task | 4 min 39 s | 1,725,677 | 16,262 |
| L8 | T3, task | 8 min 12 s | 1,236,761 | 15,896 |
| P10 | T3, `writesNoCalmFileOutsideTheServedFolder`, seen to pass | 35 s | | |
| L9 | T3, read-task | 67 s | 329,870 | 9,937 |
| L10 | T4, task | 18 min 33 s | 6,421,362 | 42,241 |
| P11 | T4, `the CALM export button is on every page of a served folder and nowhere else`, seen to pass | 5.4 s | | |
| P12 | T4, `the CALM report shows the folder and every sentence until closed or another workspace opens`, seen to pass | 5.2 s | | |
| P13 | T4, `a CALM export with no warning says that nothing was left out or weakened`, seen to pass | 5.2 s | | |
| P14 | T4, `a refused or unanswered CALM export says so and can be asked again`, seen to pass | 5.1 s | | |
| P15 | T4, `the CALM report shows the markup of a sentence as text`, seen to pass | 5.1 s | | |
| P16 | T4, `the page sends the CALM export request of the shared case and shows its answer`, seen to pass | 5.2 s | | |
| L11 | T5, task | 13 min 42 s | 3,177,040 | 19,558 |
| P17 | T5, `an unsaved change or typed text stops the CALM export with a sentence`, seen to pass | 5.1 s | | |
| L12 | T6, task | 56 s | 844,857 | 8,544 |
| P18 | all the tests: 6052 passed, 1 failed | 10 min 10 s | | |
| L13 | T7, task | 6 min 0 s | 646,341 | 4,736 |
| L14 | T7, task | 56 s | 158,859 | 3,484 |
| P19 | all the tests: 6053 passed, 0 failed | 9 min 47 s | | |
| L15 | verification | 2 min 44 s | 3,945,827 | 24,705 |
| L16 | T8, task | 15 min 13 s | 2,841,421 | 26,982 |
| L17 | T8, task | 42 s | 177,233 | 4,223 |
| P20 | all the tests: 6053 passed, 0 failed | 10 min 31 s | | |
| L18 | verification | 3 min 12 s | 3,528,156 | 25,432 |
| L19 | retrospective | 84 s | 907,281 | 12,098 |

- T1: 3 min 54 s; 929,443 tokens read, 7,033 written
- T2: 22 min 13 s; 6,320,970 tokens read, 52,396 written
- T3: 9 min 54 s; 1,566,631 tokens read, 25,833 written
- T4: 19 min 4 s; 6,421,362 tokens read, 42,241 written
- T5: 13 min 48 s; 3,177,040 tokens read, 19,558 written
- T6: 56 s; 844,857 tokens read, 8,544 written
- T7: 6 min 56 s; 805,200 tokens read, 8,220 written
- T8: 15 min 55 s; 3,018,654 tokens read, 31,205 written

In all: 154 min 58 s; 40,197,373 tokens read, 380,973 written. Cost: 15.529625 $. Limit: 30.00 $.

## What this version does not do

An agent that gives no result, or a wrong form, is asked once more. All the tests are run each time. Tests made weaker are not looked for by the script: the reader judges them, as well as a change of what the test command runs. Files that git ignores are neither put back nor committed.

## To keep the work, or to drop it

Origin `main`, as known on this machine: no commit that this work lacks.

To keep it:

    git switch main && git merge --no-edit runizer/20261231-in-the-editor-served-by-the-5a3f

To drop it:

    git switch main && git branch -D runizer/20261231-in-the-editor-served-by-the-5a3f
