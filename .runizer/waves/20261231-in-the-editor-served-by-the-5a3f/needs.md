# In the editor served by the archicode command, a button exports the workspace…: needs

Run `20261231-in-the-editor-served-by-the-5a3f`. Also: [result](result.md), [design](design.md), [plan](plan.md).

> In the editor served by the archicode command, a button exports the workspace as CALM, with what the export leaves out or weakens shown to the user. It reuses the existing export.

## What is asked

- **N1.** In the editor served by the archicode command, a button exports the workspace as CALM.
  - “In the editor served by the archicode command, a button exports the workspace as CALM”
  - for whom: the user of the served editor
- **N2.** What the export leaves out or weakens is shown to the user.
  - “with what the export leaves out or weakens shown to the user”
  - for whom: the user
- **N3.** The button reuses the export that already exists.
  - “It reuses the existing export.”

## Functional requirements

- **FR1.** On the served folder, one click writes what `archicode export calm` with no option writes for that folder: the same files, the same bytes, in the same place.
  - from N1, N3, D1
- **FR2.** The button is on every page of the served folder and nowhere else: not on a page with no server (published, or opened from a disk), not in a folder picked in the browser, not in a browser workspace opened from a served page.
  - from N1, D3
- **FR3.** While a change is not saved, or typed text is not applied, a click exports nothing and tells the user to save first.
  - from N1, D2
- **FR4.** After an export, the page shows the folder written and every sentence the command line prints as a `warning:` for the same workspace, in the same order, each readable in full.
  - from N2, N3, D4
- **FR5.** The report stays through redraws until the user closes it, and never stays over another workspace.
  - from N2
- **FR6.** When the command would print no warning, the page says that nothing was left out or weakened, and names the folder.
  - from N2
- **FR7.** A report holds the sentences of its own export only: none of an earlier export, done or refused, nor of one asked at the same time.
  - from N2
- **FR8.** When the export is refused, the page shows the sentences of the `error:` lines the command line would print, shows no success, and no CALM file is written.
  - from N1, N3
- **FR9.** When the server does not answer, or refuses the request, the page says that the export failed, and the button can be used again.
  - from N1

## Non-functional requirements

- **NFR1.** Only the page of this server can start an export: a request without the token, from another origin or by GET writes nothing.
  - from N1
- **NFR2.** An export started from the page writes nothing outside the served folder: when the settings or a link would take a file out of it, it is refused with a sentence and writes nothing.
  - from N1, D5
- **NFR3.** A sentence of the report is shown as text, whatever the manifests put in it.
  - from N2
- **NFR4.** The page and the server are held to the same request and the same answer by one case file.
  - from N3, D6
- **NFR5.** The export from the page works in the packaged application.
  - from N1
- **NFR6.** The manual says how to export from the served editor, where the files go and that saving comes first.
  - from N1, D7

## Around the change, asked by nobody

- Those who run the server where a network reaches it get one more way to write on their disk.: NFR1, NFR2
- The manifests put their own words in the sentences the page shows, and the page holds the token of the server.: NFR3
- Those who run the native binary or the image use the packaged application, not the classes the unit tests load.: NFR5
- The files written inside the workspace are not read back as manifests when the folder is opened again.: E9
- Those who maintain the page and the server could let the request and the answer drift apart, since no suite listed for this work runs the page against the real server.: NFR4
- The model of ArchiCode already holds the dependency of the commands on the export package.: E10
- Those who use the command line, and their scripts, see no change.: X4
- Readers of the manual learn of the export only from the command line today.: NFR6

## Checks

- **K1.** On a workspace with two plateaus and things CALM cannot hold, does the request of the button leave the same files, byte for byte, as `export calm` on a copy, and answer the sentences the command prints after `warning: `, in the same order?
  - from FR1, FR4
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › exportsCalmWithTheFilesAndWarningsOfTheCommand`
- **K2.** Is the button on every page of a served folder, one click sending one export request, and is it absent on a page with no server, in a picked folder and in a browser workspace opened from a served page?
  - from FR1, FR2
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › the CALM export button is on every page of a served folder and nowhere else`
- **K3.** With an unsaved change, then with typed text not applied, does a click send no export request and say to save first?
  - from FR3
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › an unsaved change or typed text stops the CALM export with a sentence`
- **K4.** Given an answer of 40 sentences, does the page show the folder and the 40 in order, still after a redraw, and no more once closed or once a sample is opened?
  - from FR4, FR5
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › the CALM report shows the folder and every sentence until closed or another workspace opens`
- **K5.** Can each sentence of the report be read in full, with no ellipsis or hidden overflow, and a long list be scrolled inside the window?
  - from FR4
  - seen by a reading of src/main/editor/style.css: no test of these suites lays out the page
- **K6.** When the answer holds no sentence, does the page name the folder and say that nothing was left out or weakened?
  - from FR6
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › a CALM export with no warning says that nothing was left out or weakened`
- **K7.** After an export with losses, then one that warns while loading and is refused, then one of a workspace with no loss, does each answer hold its own sentences only?
  - from FR7
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › answersEachCalmExportWithItsOwnSentencesOnly`
- **K8.** Are two exports asked at the same time kept from taking the sentences of each other?
  - from FR7
  - seen by a reading of src/main/java/io/morin/archicode/cli/EditorHttpServer.java: no test can make two requests overlap for certain
- **K9.** On a workspace with no plateau whose `uses` leads nowhere, is the answer a failure that holds the sentence of the command, with no CALM folder made?
  - from FR8
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › refusesACalmExportWithTheErrorOfTheCommand`
- **K10.** On a refusal, then on a server that does not answer, does the page say so with the sentence it got, show no success, and send a new request at the next click?
  - from FR8, FR9
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › a refused or unanswered CALM export says so and can be asked again`
- **K11.** Is an export asked without the token, from another origin or by GET refused, with no CALM folder made?
  - from NFR1
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › refusesACalmExportNotAskedByThePageOfTheServer`
- **K12.** With a views path of `../drawings`, then with a `views-calm` that is a link out of the folder, is the export refused with a sentence and nothing written outside?
  - from NFR2
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › writesNoCalmFileOutsideTheServedFolder`
- **K13.** Does a sentence that holds `<img src=x>` appear in the report as those characters and not as an element?
  - from NFR3
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › the CALM report shows the markup of a sentence as text`
- **K14.** For the request of the shared case file, does the server give the answer written in it?
  - from NFR4
  - seen by a test, `src/test/java/io/morin/archicode/cli/EditorHttpServerTest.java › answersACalmExportAsTheSharedCaseSays`
- **K15.** Does the page send the request of the shared case file, and show the folder and sentences of its answer?
  - from NFR4
  - seen by a test, `src/test/javascript/viewpoint-kernel/calm-export-button.test.js › the page sends the CALM export request of the shared case and shows its answer`
- **K16.** Does `editor serve` of the packaged application write the CALM documents when asked as the page asks?
  - from NFR5
  - seen by a test, `src/test/java/io/morin/archicode/it/EditorServeIT.java › exportsCalmFromThePackagedApplication`
- **K17.** Does the manual say how to export from the served editor, where the files go and that saving comes first?
  - from NFR6
  - seen by a reading of src/doc/README.adoc: no test can say that a page of the manual is clear

## Left out

- **X1.** Choosing the output folder or one plateau from the page.
  - nobody asked for it, and the command with no option writes every plateau
- **X2.** Exporting from the published page, a page opened from a disk or a browser workspace.
  - the need names the editor served by the command, and the existing export runs in the Java program
- **X3.** Downloading or viewing the CALM documents in the page.
  - nobody asked for it; the files are in the folder of the user
- **X4.** Changing what `archicode export calm` writes or prints, its folder outside the workspace included.
  - the need reuses the export and asks no change of the command
- **X5.** Deleting the files of a plateau that was renamed or removed.
  - the existing export deletes no file

## Chosen, not confirmed

- **D1.** The button writes the files where `archicode export calm` writes them by default, in the served folder on the machine of the server; the browser downloads nothing.
  - from N1, N3
  - set aside: to download the documents through the browser, as one file or several
  - set aside: to ask the user for a folder
- **D2.** With changes not saved, the export is refused with a request to save, as Export as a file does.
  - from N1
  - set aside: to save for the user and then export
  - set aside: to export what is on disk without a word
- **D3.** The button is reachable from every page of the served folder, since it exports the whole workspace.
  - from N1
  - set aside: to put it on one page only, such as Files or Settings
- **D4.** The report holds every warning line the command would print, those said while the workspace loads included, with the same words.
  - from N2, N3
  - set aside: to show only the lines of the CALM mapping
  - set aside: to sum the lines up in counts
- **D5.** From the page, an export that would write outside the served folder is refused, as the server refuses any such path.
  - from N1
  - set aside: to write outside the folder as the command line does
- **D6.** The request and the answer of the export are written once, in a case file that a Java test and a node test read.
  - from N3
  - set aside: to test the page and the server each against its own idea of the answer
- **D7.** The manual says how to export from the served editor.
  - from N1
  - set aside: to leave the manual with the command line alone

## Why it is so today

- **U1.** The export can only be reached through the command line: the server has no route that runs it, its service gives back neither the folder nor its sentences, and the page has no button.

## Facts

- **E1.** No source of the editor page names CALM, so no page offers this export today.
  - command:grep -rn CALM src/main/editor
- **E2.** The existing export is a Java service that takes the workspace file, writes the documents into the folder named after the views folder with `-calm`, and gives nothing back to its caller.
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “public void export(@NonNull Path workspacePath, Path output) \{”, repo:src/main/java/io/morin/archicode/export/CalmExportService.java “.resolve(output == null ? Path.of(base + "-calm") : output)”
- **E3.** What the export leaves out or weakens is a list of sentences put in the warnings of the application, which the command line prints and forgets when the command ends.
  - repo:src/main/java/io/morin/archicode/export/CalmExportService.java “warnings.warnAll(findings.sentences());”, repo:src/main/java/io/morin/archicode/cli/ErrorOutput.java “print(parseResult.commandSpec().commandLine().getErr(), warnings.drain());”
- **E4.** The warnings are one set for the whole process, so in a server that stays up they would pile up and mix from one export to the next unless each export takes its own.
  - repo:src/main/java/io/morin/archicode/Warnings.java “private final Set\<String\> pending = new LinkedHashSet\<\>();”
- **E5.** The editor server has no route that runs a command on the workspace: its API knows info, list and file, and any failure it does not expect is answered with a sentence that does not say what is wrong with the workspace.
  - repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “default -\> text(exchange, 404, "unknown route: " + route);”, repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “if (!started) text(exchange, 500, "the editor server failed, see its log");”
- **E6.** The page holds edits in memory until they are saved, while the export reads the disk; the existing Export as a file of a browser workspace waits for the save.
  - repo:src/main/editor/presentation/top-panel.js “Until then, edits live in memory only.”, repo:src/main/editor/presentation/top-panel.js “const WORKSPACE\_EXPORT\_PENDING\_SENTENCE = 'Save your changes first: the file holds what is saved.';”
- **E7.** A served page can show a browser workspace, a sample, that is not the served folder.
  - repo:src/main/editor/persistence/folder-access.js “return isServedByArchiCode() \&\& !(AppState.folder \&\& AppState.folder.browserWorkspace);”
- **E8.** The server promises that no path of its API leaves the folder, but the export takes its folder from `settings.views.path`, which it resolves without such a check: a `..` or absolute views path would take the files elsewhere (read in the code, not run).
  - repo:src/main/java/io/morin/archicode/cli/EditorHttpServer.java “and a path can neither leave the folder, nor reach a”, repo:src/main/java/io/morin/archicode/export/CalmExportService.java “Files.writeString(folder.resolve(text.getKey()), text.getValue(), StandardCharsets.UTF\_8);”
- **E9.** Neither tool reads the exported folder back as manifests, since its name begins with the views folder and a dash.
  - repo:src/main/editor/model/settings.js “return found === name \|\| found.startsWith(name + '-');”, repo:src/main/java/io/morin/archicode/manifest/ManifestDiscovery.java “return found.equals(name) \|\| found.startsWith(name + "-");”
- **E10.** The model of ArchiCode already says that the package of the commands, which holds the editor server, imports the export package.
  - repo:docs/architecture/manifests/archicode.yaml “- destination: "archicode.commandline.export"”

## Changed on purpose

- The top bar of a served folder gains a button that exports the workspace as CALM.
- The editor server, which today writes only the files the page sends, also writes CALM documents when the page asks for them.
