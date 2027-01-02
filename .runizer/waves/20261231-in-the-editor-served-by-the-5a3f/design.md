# In the editor served by the archicode command, a button exports the workspace…: design

Run `20261231-in-the-editor-served-by-the-5a3f`. Also: [result](result.md), [needs](needs.md), [plan](plan.md).

A click on `Export as CALM` posts to the server of `editor serve`, which runs the existing `CalmExportService` on its own workspace file and answers the folder and sentences; the page shows them in its dialog. Page -\> `POST /api/fs/export-calm` -\> `EditorHttpServer` -\> `CalmExportService` -\> `<views>-calm/`.

Server (`cli/EditorHttpServer.java`): `start` hands `workspaceFilePath.toAbsolutePath()`, the path the command uses, to `handleApi`. New case `export-calm`, POST only (else 405). Under `writeLock`: drain `Warnings`, call `export(path, null, check)`, drain again in `finally`. `check` is the containment rule (D10), thrown as an `ArchiCodeException` before anything is created. Success: `root.relativize(folder.toRealPath())`. An exception: `ErrorOutput.message`, one error per line, 422 (D8). The list of routes in the Javadoc gains this one. `export/CalmExportService.java` gets the `beforeWriting` argument and returns the folder (D9); its `wrote <folder>` line stays, so the server console shows it too.

Page: `persistence/folder-access.js` gets `serverCalmExport()`, which never rejects: 200 or 422 gives the parsed body; any other status gives its text as the error; a failed fetch or unreadable body gives `the server did not answer (<message>)`. `presentation/top-panel.js` draws the button (D15). `composition/events.js` handles `export-calm` by calling `exportCalmFromBar()` in `presentation/dialogs.js`. That function alerts and stops when `workspaceExportIsPending()` or the create form holds text (D12, D13); else it opens the `calm-export` dialog, keeps it, asks the server, and fills that same dialog only if it is still the one on screen (D11). The dialog, wide, with Close alone, shows either `Written to <folder> in the served folder.` with the list of warnings, or `Nothing was left out or weakened.`; or `The export failed.` with the errors, then the warnings. Every sentence and the folder go through `escapeHtml`. The body is `.calm-export-report`, a focusable region (`tabindex="0"`, `data-dialog-autofocus`, so it opens at the top and scrolls by keyboard) with `max-height: 60vh; overflow-y: auto; overflow-wrap: anywhere` in `style.css`. New names go in `names.json` (`node scripts/check-editor.mjs --write-names`); no new part and no new upward pair.

Data and failure: files land where the command puts them; none is deleted; nothing to migrate, and reverting the code is the way back. A refusal writes nothing. A disk failure in the middle of writing leaves the files already written, as with the command: the page then says the export failed, never that it succeeded. A server restarted since the page loaded refuses the token, and that sentence is shown. No new technology and no new reflective class for the native image (the answer is built with `JsonNodeFactory`). Load: one export at a time.

Documents: `src/doc/README.adoc` gains a paragraph in `[[serve-the-editor]]` (the button, the folder `<views>-calm` in the served folder on the server's machine, nothing is downloaded, save first, a path or link out of the folder is refused) and a line in `[[export-calm]]` that links to it. The `CLAUDE.md` notes on `export calm` and on the editor say the route and the button. The architecture model is left as it is: the package of the commands already imports the export package (E10) and no call from the page to the server is modeled.

## How each check is answered

- **K1.** The route calls the same service with the same workspace path and no output, so the bytes are those of the command; the warnings drained are the set the command prints, load warnings included, in insertion order, without the prefix.
- **K2.** `renderTopPanelHtml` draws the button only when `workspaceIsServedFolder()`, which is false with no server token and in a browser workspace; a picked folder has no token. The bar is on every page. One `data-action` click makes one POST, and the modal covers the button while it waits.
- **K3.** `exportCalmFromBar` tests `workspaceExportIsPending()` (unsaved changes or `draftTyped`) and the create form before any request, then alerts `Save your changes first...` and draws nothing.
- **K4.** The dialog is view state (`appDialog`), drawn again by every redraw with all the sentences in order; `dialog-cancel` removes it, and opening a sample goes through `resetUiState`, which removes it too and makes a late answer dropped.
- **K5.** The sentences are list items in `.calm-export-report`, with wrapping anywhere, no ellipsis or nowrap, its own vertical scroll at 60vh, inside a dialog that is itself capped to the window.
- **K6.** With `warnings` empty and no `errors`, the dialog names the folder and says `Nothing was left out or weakened.`
- **K7.** The warnings are emptied before each export and taken in a `finally`, so a refused one leaves none behind.
- **K8.** Drain, export and drain are one `synchronized (writeLock)` block in `EditorHttpServer`.
- **K9.** `requireWritable` throws before the folder is created; the route answers 422 with the lines of `ErrorOutput.message`, which are those of the command.
- **K10.** A 422, another status or a failed fetch all become `errors`, shown under `The export failed.` with no success line; after Close the button asks again, since no busy flag is kept.
- **K11.** The route sits behind the token (401) and origin (403) checks of `handleApi`, and refuses any method but POST (405); nothing runs before them.
- **K12.** `beforeWriting` judges every file before the folder is made: for `../drawings` the closest existing part is outside the root, and for a `views-calm` linked outside its real path is; both are refused with the sentence of D10.
- **K13.** Each sentence is written with `escapeHtml`.
- **K14.** `EditorHttpServerTest` writes the files of each case of `calm-export-cases.json`, sends its request and compares status and body as JSON; the folder is relative, so the answer does not depend on the machine.
- **K15.** The node test answers the page's fetch with the body of the case, and checks the method and path asked, then the folder and sentences in the dialog.
- **K16.** The route and the service are beans of the packaged application, which already runs the command; `EditorServeIT` posts as the page does and reads the files.
- **K17.** The new paragraph of `[[serve-the-editor]]` says how, where the files go and that saving comes first.

## Chosen, not confirmed

- **D8.** New contract: `POST /api/fs/export-calm`, with the token header and no body. 200 answers `{"folder","warnings"}`; a failed export answers 422 `{"warnings","errors"}`. `folder` is where the files went, relative to the served folder, with `/`. The sentences come without `warning: ` or `error: `, in the order of the command. A failure that nobody expected gives the one error `unexpected <exception>` and its trace goes to the server log.
  - from FR4, FR8, NFR4, E11, E15
  - set aside: to answer the absolute path of the folder, which no shared case could hold
  - set aside: to answer 200 for a refusal
  - set aside: a route outside `/api/fs/`, which would repeat the three checks
- **D9.** New contract: `CalmExportService.export(workspacePath, output, Consumer<Path> beforeWriting)` returns the folder. It calls `beforeWriting` for every file it is about to write, all of them before it creates the folder or writes anything. The two-argument form of today passes a check that does nothing, so the command writes and prints as before.
  - from FR1, NFR2, N3, E2
  - set aside: to work out the folder a second time in the server
  - set aside: to export into a temporary folder and copy, which the service cannot do without changing what it writes
- **D10.** A file is refused when its closest existing part, a link included, does not really lie in the served folder, or is a dangling link. A link that stays inside the folder is written through, as the command does. The refusal is one sentence that names the file and says to change `settings.views.path` or remove the link.
  - from NFR2, FR1, D5, E8
  - set aside: to refuse every link, as the file route does, which would make the button write less than the command
- **D11.** The report is the dialog of the editor, of a new kind `calm-export`. It opens at the click, says `Exporting…`, and is filled by the answer. Being modal, it keeps the user from typing while it waits, so the redraw on the answer loses nothing. If it was closed or removed meanwhile, the answer is dropped.
  - from FR4, FR5, E12, E14, E16
  - set aside: the status line of the top bar, which cuts the text
  - set aside: a panel of its own beside the page, as the story player has
  - set aside: to redraw only when the answer comes, over whatever the user is typing by then
- **D12.** A click that must not export says so with `alert()`, with the sentence `Save your changes first, or finish the form on screen: the export holds what is saved.`, and draws nothing again.
  - from FR3, E12
  - set aside: to put it in the status line and redraw, as Export as a file does, which loses the typed text
  - set aside: to open the dialog, which redraws the page too
- **D13.** A form that creates an element and holds typed text counts as typed text not applied, for this button only.
  - from FR3, E13
  - set aside: to look at `draftTyped` alone: the click would redraw and empty that form
  - set aside: to set `draftTyped` from that form, which would also light Save and change what leaving the form asks
- **D14.** The server runs an export under its existing `writeLock`: it empties the warnings, exports, and takes the warnings in a `finally`. `Warnings.PREFIX` becomes public so that the server can strip it. A save from another tab waits for the export to end.
  - from FR7, E4
  - set aside: one set of warnings per request, which changes every caller of `Warnings`
  - set aside: a lock of its own, which would let a save run while the export reads
- **D15.** The button is `Export as CALM`, after Cancel and Save in the top bar, whenever `workspaceIsServedFolder()` is true, also when the page could not load the workspace: the server then answers with its own sentences.
  - from FR2, D3
  - set aside: to hide it until the workspace is loaded
- **D16.** The shared case file is `src/test/javascript/viewpoint-kernel/calm-export-cases.json`: the request (method and path) once, then cases that each hold the files of a small workspace and the exact status and body of the answer, one that succeeds with warnings and one that is refused.
  - from NFR4, D6
  - set aside: to share the answer without the workspace that gives it

## Ways set aside

- the page builds the CALM documents itself
  - the need reuses the existing export, which is Java
- the server runs `archicode export calm` as a process and reads its output
  - it would need to find the jar or the native runner and parse text, and could not stop a write outside the folder
- the server sends the documents to the browser to download
  - D1 keeps the files where the command puts them, and the service gives no documents back

## Chosen while coding, not confirmed

- **D17.** The refusal reads "`<file>` would be written outside the served folder: change `settings.views.path` or remove the link". `<file>` is the first file refused, named from the folder of the workspace file with `/` (`../drawings-calm/architecture.json`), or by its full path when it is on another drive.
  - by T3
  - from D10, E17
  - set aside: to name the file by its absolute path, which the answers of the server avoid
  - set aside: to name every refused file, one error each
- **D18.** The error card of a served folder that did not load has no `Export as CALM` button, although D15 and T4 expected one there.
  - by T4
  - from FR2, D15, E18
  - set aside: to add the button to the error card, in `presentation/landing.js`, which no check asks for
- **D19.** In a failed report the errors are drawn in the danger colour, so they can be told from the warnings listed after them.
  - by T4
  - from FR8, D11
  - set aside: two lists that look alike, one after the other
- **D20.** A test of `calm-export-button.test.js` opens the files of each shared case in the page and expects every file read and no error, for the refused case too.
  - by T4
  - from NFR4, D16, E19
  - set aside: to expect the refusal sentence from the load of the page, which does not say it
  - set aside: to leave the shipped cases unopened by the editor
- **D21.** A dangling link is refused with "`<file>` goes through a link that leads nowhere: change `settings.views.path` or remove the link"; every other refusal keeps the sentence of D17.
  - by T5
  - from E20, D10, D17
  - set aside: to keep the one sentence, false for a link that points inside the folder
  - set aside: to write one longer sentence that covers both cases
- **D22.** No upgrade note is added for the button: the manual change stays in `[[serve-the-editor]]` and `[[export-calm]]`.
  - by T6
  - from E21, T6
  - set aside: to open an upgrade entry for a release that is not made yet
- **D23.** The sentence of the manual is reworded to name the folder without the code span `-calm`, as "a folder named after the views folder, `views-calm` for the default `views`", and the test is left as it is.
  - by T7
  - from E22, D7
  - set aside: to add `-calm` to the test's list of words that are not options, which would weaken the test for one sentence
- **D24.** Before an export the click compares the text of each live CodeMirror editor with the text it stands for, line ends aside. A plain textarea is not compared, since its edits fire `input` and set `draftTyped`.
  - by T8
  - from E23, E12, FR3
  - set aside: to use `fileHasUnsavedChanges`, which would refuse every untouched CRLF file open in Files
  - set aside: to compare the fallback textarea too, which drops a leading blank line of a file and would refuse it untouched
- **D25.** The text a Settings JSON editor opens with is one function, `viewPropertiesText`, used by the mount, by the textarea and by the comparison of the export button.
  - by T8
  - from D24
  - set aside: to write the same `JSON.stringify` a third time in `dialogs.js`

## Facts

- **E11.** The API handler of the server checks host, origin and token before it looks at the route, so a new route under `/api/fs/` gets the three checks.
  - repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “if (!originAllowed(exchange)) \{”, repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “if (!tokenEquals(exchange.getRequestHeaders().getFirst(TOKEN\_HEADER), token)) \{”
- **E12.** A redraw of the page draws every form again from the model and keeps only a rejected YAML text, so a redraw over typed text loses it.
  - repo:src/main/editor/composition/render.js “draftTyped = !!rawYamlEditDraft; // a redraw gives every form afresh; only a rejected YAML text is kept”
- **E13.** Text typed in the form that creates an element does not set `draftTyped`: the form has a class that the test of typed text does not name.
  - repo:src/main/editor/presentation/element-form.js “if (!draftTyped \&\& e.target.closest \&\& e.target.closest('.element-edition-form, .settings-view, .file-view')) \{”, repo:src/main/editor/presentation/element-form.js “let html = '\<div class="create-element-form"\>';”
- **E14.** The editor has its own modal dialog, with a form that only has a Close button and a wide form that stays inside the window, and the reset of a folder or workspace removes it.
  - repo:src/main/editor/presentation/dialogs.js “'\<button type="button" class="btn-primary" data-action="dialog-cancel" data-dialog-autofocus\>Close\</button\>';”, repo:src/main/editor/style.css “max-height: calc(100vh - 2rem);”, repo:src/main/editor/application/folder-session.js “appDialog = null;”
- **E15.** The function that turns a failure into the `error:` lines of the command line is a static of the package of the server.
  - repo:src/main/java/io/morin/archicode/cli/ErrorOutput.java “static String message(Throwable failure) \{”
- **E16.** The status line of the top bar cuts long messages with an ellipsis, so it cannot hold the report.
  - repo:src/main/editor/presentation/top-panel.js “// title carries the full text: the top bar truncates long messages with an ellipsis.”
- **E17.** A plateau id holds only `[a-z0-9_-]`, so each file the export writes is a bare name below its folder, which the service has normalized: the check can judge the path as it receives it.
  - by T3
  - repo:src/main/java/io/morin/archicode/resource/plateau/PlateauTree.java “an id outside \{@code \[a-z0-9\_-\]\} (so no dot)”, repo:src/main/java/io/morin/archicode/export/CalmExportService.java “texts.keySet().forEach(name -\> beforeWriting.accept(folder.resolve(name)));”
- **E18.** When no workspace is loaded, `render()` draws the landing or error card and returns before the top bar.
  - by T4
  - repo:src/main/editor/composition/render.js “app.innerHTML = renderLandingHtml(landing);”
- **E19.** With no plateau, no load says that a `uses` leads nowhere; only the export does.
  - by T4
  - repo:src/main/java/io/morin/archicode/CLAUDE.md “which without plateaus no load says for a `uses` or a hosted application.”
- **E20.** The server refuses every dangling link on the way to an exported file, wherever it points, so the sentence `would be written outside the served folder` was false for a dangling link that points inside the folder.
  - by T5
  - repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “if (!Files.exists(path)) return !Files.isSymbolicLink(path); // a dangling link may be written through”
- **E21.** The upgrade notes of the manual are written for each release, and the latest entry covers the changes up to release 0.29.0, while the sources are at 0.30.0-SNAPSHOT.
  - by T6
  - repo:src/doc/README.adoc “\*What changes for a reader who knows 0.28.0.\* These are the changes after the release 0.28.0; they are in the release 0.29.0.”, repo:pom.xml “\<version\>0.30.0-SNAPSHOT\</version\>”
- **E22.** The refused test reads every code span of the manual's Commands part, other than a short list of exceptions, as an option of some command, so the `-calm` written in the new \*Export as CALM\* paragraph failed it.
  - by T7
  - repo:src/test/java/io/morin/archicode/doc/CommandReferenceTest.java “problems.add("line " + (i + 1) + " writes `" + name + "`");”, command:./mvnw -o test -B -q -Dplugin.asciidoctor.skip=true -Dsurefire.failIfNoSpecifiedTests=false …
- **E23.** CodeMirror splits a text at CRLF, CR or LF and gives it back joined by LF, so the editor of an untouched CRLF file does not hold the same string as the page.
  - by T8
  - repo:node\_modules/@codemirror/state/dist/index.js “const DefaultSplit = /\\r\\n?\|\\n/;”, repo:node\_modules/@codemirror/state/dist/index.js “sliceString(from, to = this.length, lineSep = "\\n") \{”
