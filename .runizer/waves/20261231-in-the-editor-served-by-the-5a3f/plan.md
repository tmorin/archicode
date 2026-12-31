# In the editor served by the archicode command, a button exports the workspace…: plan

Run `20261231-in-the-editor-served-by-the-5a3f`. Also: [result](result.md), [needs](needs.md), [design](design.md).

One after the other.

## Tasks

- **T1, done.** Preparatory refactoring of `CalmExportService`, with no change of behaviour and no change of test (D9). Add `export(workspacePath, output, Consumer<Path> beforeWriting)`, which returns the folder written. It calls `beforeWriting` for every file it is about to write, all of them before it creates the folder or writes anything, so that a check that throws leaves nothing on disk. The two-argument `export` keeps its signature and passes a check that does nothing, so `export calm` writes and prints as before, its `wrote <folder>` line included.
  - seen by a test, `src/test/java/io/morin/archicode/cli/CalmExportTest.java › shouldWriteOneArchitectureForEveryPlateau`
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`
- **T2, done.** Add the route `POST /api/fs/export-calm` (no body) to `EditorHttpServer`, behind the host, origin and token checks of `handleApi`; any other method is 405. Add it to the list of routes in the class Javadoc. `start` hands `workspaceFilePath.toAbsolutePath()`, the path the command uses, to the handler. Under the existing `writeLock`, in one block: drain `Warnings`, run `CalmExportService.export(path, null, check)` with a check that does nothing (the containment rule is the next task), and drain again in a `finally`. Make `Warnings.PREFIX` public and strip it. The answers are those of D8: 200 `{"folder","warnings"}`, with `folder` = `root.relativize(folder.toRealPath())` written with `/`; a failed export answers 422 `{"warnings","errors"}`, the errors being the lines of `ErrorOutput.message`, without `error: `; a failure nobody expected gives the one error `unexpected <exception>` and its trace goes to the server log. Build the answer with `JsonNodeFactory`; a class added under `io.morin.archicode`, nested ones included, is registered in `reflect-config.json`. Write `calm-export-cases.json` (D16): the request (method and path) once, then cases that each hold the files of a small workspace and the exact status and body, one that succeeds with warnings and one that is refused. Add the tests of K1, K7, K9, K11 and K14 to `EditorHttpServerTest` under the names the checks give, and the test of K16 to `EditorServeIT`, which posts to the packaged application as the page does and reads the files written.
  - makes true K1, K7, K8, K9, K11, K14, K16
  - after T1
  - work: sensitive
  - files: `src/main/java/io/morin/archicode/cli/EditorHttpServer.java`, `src/main/java/io/morin/archicode/Warnings.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java`, `src/test/java/io/morin/archicode/it/EditorServeIT.java`, `src/test/javascript/viewpoint-kernel/calm-export-cases.json`
- **T3, done.** Give the `beforeWriting` check of the route `export-calm` the containment rule (D10). A file is refused when its closest existing part, a link included, does not really lie in the served folder, or is a dangling link. Real paths decide, so a link that stays inside the folder is written through, as the command does. The refusal is an `ArchiCodeException`, thrown before anything is created, with one sentence that names the file and says to change `settings.views.path` or remove the link; the route answers it as any failed export (422). Add the test `writesNoCalmFileOutsideTheServedFolder` to `EditorHttpServerTest`: a views path of `../drawings`, then a `views-calm` that is a link out of the folder, each refused with nothing written outside.
  - makes true K12
  - after T2
  - work: sensitive
  - files: `src/main/java/io/morin/archicode/cli/EditorHttpServer.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java`
- **T4, done.** The page's button and report. `folder-access.js`: `serverCalmExport()` posts to `/api/fs/export-calm` through `serverFetch` and never rejects: 200 or 422 gives the parsed body; any other status gives its text as the error; a failed fetch or an unreadable body gives `the server did not answer (<message>)`. `top-panel.js`: the button `Export as CALM`, after Cancel and Save, whenever `workspaceIsServedFolder()` is true, also when the page could not load the workspace (D15). `events.js`: the action `export-calm` calls `exportCalmFromBar()` in `dialogs.js`. That function opens the app dialog of a new kind `calm-export` (wide, with Close alone), which says `Exporting…`, keeps it, asks the server, and fills that same dialog only if it is still on screen, else drops the answer (D11); the redraw on the answer goes through `whenPointerIsUp`. It shows either `Written to <folder> in the served folder.` with the list of warnings, or, with no warning, the folder and `Nothing was left out or weakened.`; or `The export failed.` with the errors, then the warnings, and no success line. The folder and every sentence go through `escapeHtml`. The body is `.calm-export-report`, a focusable region (`tabindex="0"`, `data-dialog-autofocus`) that the Tab cycle of the dialog can reach again, with `max-height: 60vh; overflow-y: auto; overflow-wrap: anywhere` in `style.css`, and no ellipsis or `nowrap`. Run `node scripts/check-editor.mjs --write-names`; add no upward pair between layers. Write `calm-export-button.test.js` with the tests of K2, K4, K6, K10, K13 and K15 under the names the checks give; the K15 test reads `calm-export-cases.json`.
  - makes true K2, K4, K5, K6, K10, K13, K15
  - after T2
  - work: other
  - files: `src/main/editor/persistence/folder-access.js`, `src/main/editor/presentation/top-panel.js`, `src/main/editor/presentation/dialogs.js`, `src/main/editor/composition/events.js`, `src/main/editor/style.css`, `src/main/editor/names.json`, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js`, `src/test/javascript/viewpoint-kernel/served-fake.js`
- **T5, done.** Stop the CALM export while something is not saved. In `exportCalmFromBar`, before any dialog or request: when `workspaceExportIsPending()` is true, or a text field or textarea of `.create-element-form` is not empty (they all start empty), call `alert()` with `Save your changes first, or finish the form on screen: the export holds what is saved.` and return, with no redraw and no status line, so the typed text stays (D12). The create form counts for this button only: `draftTyped`, the Save button and the question asked when leaving a form stay as they are (D13). Run `node scripts/check-editor.mjs --write-names` if a top-level name is added. Add the test of K3 to `calm-export-button.test.js`, covering an unsaved change, typed text not applied, and text in the create form.
  - makes true K3
  - after T4
  - work: other
  - files: `src/main/editor/presentation/dialogs.js`, `src/main/editor/presentation/element-form.js`, `src/main/editor/names.json`, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js`
- **T6, done.** Say in the manual how to export from the served editor. In `[[serve-the-editor]]`, a paragraph: the button `Export as CALM`; the files go to `<views>-calm` in the served folder, on the machine of the server, and the browser downloads nothing; save first; the page shows what was left out or weakened; an export that a path or a link would take out of the folder is refused. In `[[export-calm]]`, one line that links to that paragraph. The node tests that read the manual (`manual-voice`, `manual-howto`, `manual-skeleton`) stay green.
  - makes true K17
  - after T3, T5
  - work: other
  - files: `src/doc/README.adoc`
- **T7, done.** Settle what the verification of the whole change refused, and nothing else:

  - after the change, tests are red: everyOptionInACodeSpanOfTheCommandsPartIsAnOptionOfSomeCommand
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/cli/EditorHttpServer.java`, `src/main/java/io/morin/archicode/Warnings.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java`, `src/test/java/io/morin/archicode/it/EditorServeIT.java`, `src/test/javascript/viewpoint-kernel/calm-export-cases.json`, `src/main/editor/persistence/folder-access.js`, `src/main/editor/presentation/top-panel.js`, `src/main/editor/presentation/dialogs.js`, `src/main/editor/composition/events.js`, `src/main/editor/style.css`, `src/main/editor/names.json`, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js`, `src/test/javascript/viewpoint-kernel/served-fake.js`, `src/main/editor/presentation/element-form.js`, `src/doc/README.adoc`, `src/main/editor/presentation/CLAUDE.md`, `src/main/java/io/morin/archicode/CLAUDE.md`
- **T8, done.** Settle what the verification of the whole change refused, and nothing else:

  - the reader of the change refuses it: F1: Text pasted, cut or deleted in the code editor of Files is not seen as typed text, so `Export as CALM` exports anyway and the redraw throws the text away. CodeMirror handles these edits itself and cancels the native event (`handlers.paste` in `node_modules/@codemirror/view`; `preventDefault: true` on Backspace and Delete in the keymap), so no `input` event sets `draftTyped`. Tried in Node with an editor whose document differs from the file and no `input` event (`.runizer/local/try/paste.test.js`): `draftTyped` false, `fileHasUnsavedChanges` true, no alert, one export request, the editor destroyed, the report opened. The user loses what they pasted and is shown a successful export of the old file. The JSON editors of Settings are the same editor and `draftTyped` is their only guard too (read, not tried). Not tried in a real browser. Right when: with a Files or Settings code editor whose text differs from what the page holds, however it got there, a click only says to save first, sends nothing and draws nothing (for Files, `fileHasUnsavedChanges` already compares the text), and a test does it without an `input` event. (src/main/editor/presentation/dialogs.js:124)
  - seen by a reading of the whole change: all is verified again after it
  - work: other
  - files: `src/main/java/io/morin/archicode/export/CalmExportService.java`, `src/main/java/io/morin/archicode/cli/EditorHttpServer.java`, `src/main/java/io/morin/archicode/Warnings.java`, `src/main/resources/META-INF/native-image/io.morin.archicode/archicode/reflect-config.json`, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java`, `src/test/java/io/morin/archicode/it/EditorServeIT.java`, `src/test/javascript/viewpoint-kernel/calm-export-cases.json`, `src/main/editor/persistence/folder-access.js`, `src/main/editor/presentation/top-panel.js`, `src/main/editor/presentation/dialogs.js`, `src/main/editor/composition/events.js`, `src/main/editor/style.css`, `src/main/editor/names.json`, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js`, `src/test/javascript/viewpoint-kernel/served-fake.js`, `src/main/editor/presentation/element-form.js`, `src/doc/README.adoc`, `src/main/editor/presentation/CLAUDE.md`, `src/main/java/io/morin/archicode/CLAUDE.md`

## Tests that must stay

- `src/test/java/io/morin/archicode/cli/CalmExportTest.java`
- `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java (the tests that exist today)`
- `src/test/java/io/morin/archicode/it/EditorServeIT.java › servesTheEditorAndStops`
- `src/test/java/io/morin/archicode/NativeReflectionConfigTest.java`
- `src/test/javascript/viewpoint-kernel/sample-served-mode.test.js`
- `src/test/javascript/viewpoint-kernel/server-mode.test.js`
- `src/test/javascript/viewpoint-kernel/ui-fixes.test.js`
- `src/test/javascript/manual-voice.test.js`
- `src/test/javascript/manual-howto.test.js`
- `src/test/javascript/manual-skeleton.test.js`
- `src/main/editor/layers.json (ratchet.max)`
- `scripts/editor-coverage-floor.json`
- `scripts/byte-identity-exceptions.txt`
