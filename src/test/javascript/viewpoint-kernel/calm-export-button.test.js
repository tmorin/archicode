'use strict';
// The button `Export as CALM` of a served page and the report it opens. The server is played by `served-fake.js`, whose `export-calm` route gives the answer each test writes;
// the request and the two answers that the server is held to are those of `calm-export-cases.json`, which EditorHttpServerTest reads too.
// Run with: node --test src/test/javascript/viewpoint-kernel/calm-export-button.test.js
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { createApp, fakeIndexedDB, makeDirHandle, waitFor, run, FIXTURE } = require('./harness');
const { TOKEN, fakeServer } = require('./served-fake');
const { click } = require('./library-page');
const CASES = require('./calm-export-cases.json');

const SAMPLE =
  '--- # file: .archicode.yaml\nsettings:\n  name: Brightcart\n' +
  '--- # file: manifests/app.s1.yaml\nheader:\n  kind: archicode.morin.io/system\n  version: "1"\ncontent:\n  id: s1\n  name: S1\n';

/** A click on the button of this action. */
const press = (sandbox, action) => click(sandbox, { 'data-action': action });

/** A served page with the folder of the server open; `server.answer` is what the next export is answered with. */
async function served() {
  const answering = { answer: () => [200, { folder: 'views-calm', warnings: [] }] };
  const server = fakeServer({ sample: SAMPLE, exportCalm: () => answering.answer() });
  const sandbox = createApp({ serverToken: TOKEN, fetch: server.fetch, indexedDB: fakeIndexedDB(), withFile: true });
  sandbox.console.error = () => {};
  // a redraw with a dialog open looks for the control of the dialog that takes the focus: the sandbox draws text, it has none
  sandbox.document.getElementById('app').querySelector = () => null;
  await sandbox.openServedFolder();
  await sandbox.probeBrowserStore();
  assert.equal(sandbox.__state().fatalError, null);
  return { server, sandbox, answering };
}

const page = (sandbox) => sandbox.document.getElementById('app').innerHTML;
/** The report on screen, or null when there is none. */
function report(sandbox) {
  const found = page(sandbox).match(/<div class="calm-export-report"[^>]*>([\s\S]*?)<\/div>/);
  return found ? found[1] : null;
}
const unescape = (html) =>
  html
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&amp;/g, '&');
/** What the report says, without its markup. */
const words = (sandbox) => unescape((report(sandbox) || '').replace(/<[^>]*>/g, ' ')).replace(/\s+/g, ' ');
const sentences = (sandbox) =>
  Array.from((report(sandbox) || '').matchAll(/<li>([\s\S]*?)<\/li>/g), (found) => unescape(found[1]));
const exportsAsked = (server) => server.requests.filter((r) => r.url.includes('export-calm'));
const answered = (sandbox) =>
  waitFor(() => report(sandbox) !== null && !report(sandbox).includes('Exporting…'), 'the report to be filled');
const settle = () => new Promise((resolve) => setTimeout(resolve, 20));

/**
 * Plays CodeMirror for a served page: the editors are mounted in the hosts the page draws. Like it, one holds lines and gives them back joined by `\n`, and
 * `replaceText` changes them with no `input` event, telling its update listeners alone. `open` lists the editors on screen, `remove` takes CodeMirror away.
 */
function codeEditors(sandbox, relPath) {
  const app = sandbox.document.getElementById('app');
  const { getElementById, querySelectorAll } = sandbox.document;
  const mounted = new Set();
  class Editor {
    static updateListener = { of: (listen) => ({ listen }) };
    constructor({ doc, extensions }) {
      this.replaceText(doc);
      this.listeners = extensions.filter((extension) => extension.listen);
      mounted.add(this);
    }
    replaceText(text) {
      const lines = text.split(/\r\n?|\n/).join('\n');
      this.state = { doc: { toString: () => lines } };
      for (const { listen } of this.listeners || []) listen({ docChanged: true });
    }
    destroy() {
      mounted.delete(this);
    }
  }
  const host = (value) => ({ getAttribute: () => value });
  sandbox.window.CM = { EditorView: Editor, basicSetup: [], yaml: () => [], json: () => [] };
  sandbox.document.getElementById = (id) => {
    if (id !== 'file-edit-codemirror-host') return getElementById(id);
    return app.innerHTML.includes('id="' + id + '"') ? host(relPath) : null;
  };
  sandbox.document.querySelectorAll = (selector) =>
    selector === '.json-editor-host'
      ? Array.from(app.innerHTML.matchAll(/class="json-editor-host" data-viewpoint="(\w+)"/g), (found) =>
          host(found[1])
        )
      : querySelectorAll(selector);
  return {
    open: () => Array.from(mounted),
    remove() {
      delete sandbox.window.CM;
      Object.assign(sandbox.document, { getElementById, querySelectorAll });
    }
  };
}

test('the CALM export button is on every page of a served folder and nowhere else', async () => {
  const { server, sandbox } = await served();
  const pages = Array.from(run(sandbox, 'Object.keys(PERSPECTIVES)'));
  assert.ok(pages.length > 5);
  for (const id of pages) {
    sandbox.setPerspective(id);
    assert.equal(page(sandbox).match(/data-action="export-calm"[^>]*>Export as CALM</g)?.length, 1, id);
  }
  press(sandbox, 'export-calm');
  await answered(sandbox);
  await settle();
  assert.deepEqual(exportsAsked(server), [{ url: '/api/fs/export-calm', method: 'POST' }], 'one click, one request');
  press(sandbox, 'dialog-cancel');

  press(sandbox, 'workspace-open-sample');
  await waitFor(() => sandbox.__state().folder?.browserWorkspace && sandbox.__state().workspace, 'the sample to open');
  assert.match(page(sandbox), /class="top-panel/);
  assert.doesNotMatch(page(sandbox), /export-calm/, 'a browser workspace of a served page');

  // no server (a page published or opened from a disk), and a folder picked in the browser
  const alone = createApp();
  alone.window.showDirectoryPicker = async () => makeDirHandle(FIXTURE);
  await alone.openFolder();
  assert.ok(alone.__state().workspace);
  assert.match(page(alone), /class="top-panel/);
  assert.doesNotMatch(page(alone), /export-calm/, 'a picked folder');
});

test('an unsaved change or typed text stops the CALM export with a sentence', async () => {
  const { server, sandbox } = await served();
  const said = [];
  sandbox.alert = (sentence) => said.push(sentence);
  const app = sandbox.document.getElementById('app');

  /** A click on the button that must say to save first, send nothing and draw nothing, so that what is on screen stays. */
  const stopped = async (why) => {
    const asked = exportsAsked(server).length;
    const before = said.length;
    const shown = app.innerHTML;
    app.innerHTML = 'what is on screen';
    press(sandbox, 'export-calm');
    await settle();
    assert.equal(exportsAsked(server).length, asked, why + ': no request');
    assert.deepEqual(
      said.slice(before),
      ['Save your changes first, or finish the form on screen: the export holds what is saved.'],
      why
    );
    assert.equal(app.innerHTML, 'what is on screen', why + ': nothing is drawn again');
    assert.equal(run(sandbox, 'appDialog'), null, why + ': no dialog');
    app.innerHTML = shown;
  };

  // the form that creates an element: its typed text does not set `draftTyped`, and a redraw would empty it
  sandbox.setPerspective('elements');
  click(sandbox, { 'data-action': 'open-create-top-level-form', 'data-category': 'application' });
  assert.match(page(sandbox), /<div class="create-element-form">/);
  const id = { tag: 'input', value: '' };
  const description = { tag: 'textarea', value: '' };
  const form = { querySelectorAll: (list) => [id, description].filter((f) => list.split(/,\s*/).includes(f.tag)) };
  const querySelector = sandbox.document.querySelector;
  sandbox.document.querySelector = (selector) => (selector === '.create-element-form' ? form : querySelector(selector));
  press(sandbox, 'export-calm');
  await answered(sandbox);
  assert.equal(exportsAsked(server).length, 1, 'an untouched create form stops nothing');
  press(sandbox, 'dialog-cancel');
  for (const field of [id, description]) {
    field.value = 'x';
    await stopped('text in the ' + field.tag + ' of the create form');
    field.value = '';
  }
  assert.equal(run(sandbox, 'draftTyped'), false, 'for this button only: Save and leaving the form are as before');
  sandbox.document.querySelector = querySelector;
  click(sandbox, { 'data-action': 'cancel-create' });

  sandbox.setPerspective('settings');
  sandbox.handleAppInput({ target: { closest: (list) => (list.includes('.settings-view') ? {} : null) } });
  await stopped('typed text not applied');
  assert.equal(run(sandbox, 'draftTyped'), true);
  run(sandbox, 'draftTyped = false');

  // the code editors of Files and Settings: CodeMirror takes a paste, a cut or a delete itself, so no `input` event says that the text changed
  const [file] = sandbox.__state().manifestFiles;
  const editors = codeEditors(sandbox, file.relPath);
  /** A click that must export: nothing differs from what the page holds. */
  const exported = async (why) => {
    const asked = exportsAsked(server).length;
    press(sandbox, 'export-calm');
    await answered(sandbox);
    assert.equal(exportsAsked(server).length, asked + 1, why);
    press(sandbox, 'dialog-cancel');
  };
  /** What a paste, a cut or a delete does at once: the text counts as typed, and Save and Cancel are lit. */
  const lit = (why) => {
    assert.equal(run(sandbox, 'draftTyped'), true, why);
    assert.doesNotMatch(sandbox.renderSaveAllButtonHtml(), /disabled/, why);
  };
  const showFile = () => {
    sandbox.setPerspective('files');
    click(sandbox, { 'data-action': 'select-file', 'data-relpath': file.relPath });
  };

  showFile();
  await exported('the editor of Files, untouched');
  editors
    .open()
    .at(-1)
    .replaceText(file.rawText + '# pasted\n');
  lit('a paste in the editor of Files');
  await stopped('a paste in the editor of Files');
  run(sandbox, 'draftTyped = false');
  editors.open().at(-1).replaceText('');
  lit('all cut from the editor of Files');
  await stopped('all cut from the editor of Files');
  run(sandbox, 'draftTyped = false');

  const lineFeeds = file.rawText;
  file.rawText = lineFeeds.replace(/\n/g, '\r\n');
  showFile();
  await exported('a file with CRLF, untouched: CodeMirror gives its line ends back as LF');
  file.rawText = lineFeeds;

  sandbox.__state().workspace.settings.views.properties.overview = { layout: { columns: 3 } };
  sandbox.setPerspective('settings');
  assert.ok(editors.open().length > 1, 'one JSON editor per viewpoint');
  await exported('the editors of Settings, untouched');
  editors.open()[0].replaceText('{}');
  lit('a delete in an editor of Settings');
  await stopped('a delete in an editor of Settings');
  run(sandbox, 'draftTyped = false');
  editors.remove();

  sandbox.commitFileEdit(file.relPath, file.rawText.replace('name: S1', 'name: S2'));
  assert.equal(run(sandbox, 'draftTyped'), false);
  await stopped('an unsaved change');
  sandbox.setPerspective('files');
  assert.doesNotMatch(page(sandbox), /finish the form on screen/, 'no status line');
});

test('a text refused by the form of a saved view stops the CALM export', async () => {
  const { server, sandbox } = await served();
  const said = [];
  sandbox.alert = (sentence) => said.push(sentence);
  run(sandbox, "libraryPageView = () => ({ id: 'v1' })");
  run(sandbox, "viewEditNotice = { view: 'v1', field: 'element', text: 'not an element', typed: 'nope' }");
  press(sandbox, 'export-calm');
  await settle();
  assert.equal(exportsAsked(server).length, 0);
  assert.equal(said.length, 1);
});

test('the CALM report shows the folder and every sentence until closed or another workspace opens', async () => {
  const { server, sandbox, answering } = await served();
  const warnings = Array.from({ length: 40 }, (_, i) => 'left out `n' + (i + 1) + '`: ' + (i + 1));
  let give;
  const held = () => new Promise((resolve) => (give = () => resolve([200, { folder: 'views-calm', warnings }])));
  answering.answer = held;

  press(sandbox, 'export-calm');
  await waitFor(() => give, 'the request');
  assert.match(words(sandbox), /Exporting…/);
  // the answer comes while a pointer button is down: the page is drawn again at its release
  sandbox.notePointer({ type: 'pointerdown', target: {} });
  give();
  await settle();
  assert.match(words(sandbox), /Exporting…/, 'held while the button is down');
  sandbox.notePointer({ type: 'pointerup' });
  await answered(sandbox);
  assert.match(words(sandbox), /Written to views-calm in the served folder\./);
  assert.doesNotMatch(words(sandbox), /Nothing was left out|The export failed/);
  assert.deepEqual(sentences(sandbox), warnings);

  sandbox.setPerspective('files');
  assert.deepEqual(sentences(sandbox), warnings, 'still there after a redraw');

  // the Tab cycle of the dialog goes from its last button back to the report, which scrolls by keyboard
  assert.match(page(sandbox), /class="calm-export-report"[^>]* tabindex="0"[^>]* data-dialog-autofocus/);
  const focused = [];
  const control = (kind) => ({ kind, focus: () => focused.push(kind) });
  const region = control('.calm-export-report');
  const close = control('button');
  const querySelector = sandbox.document.querySelector;
  sandbox.document.querySelector = (selector) =>
    selector === '.app-dialog'
      ? { querySelectorAll: (list) => [region, close].filter((el) => list.split(/,\s*/).includes(el.kind)) }
      : querySelector(selector);
  sandbox.document.activeElement = close;
  sandbox.handleAppDialogKeydown({ key: 'Tab', preventDefault() {} });
  assert.deepEqual(focused, ['.calm-export-report']);
  sandbox.document.querySelector = querySelector;
  sandbox.document.activeElement = null;

  press(sandbox, 'dialog-cancel');
  assert.equal(report(sandbox), null, 'closed');
  sandbox.setPerspective('map');
  assert.equal(report(sandbox), null);

  // closed before the answer: the answer is dropped, and does not fill the report of the next export
  give = null;
  press(sandbox, 'export-calm');
  await waitFor(() => give, 'the request');
  const first = give;
  press(sandbox, 'dialog-cancel');
  run(sandbox, 'draftTyped = true'); // the user types in the page again
  first();
  await settle();
  assert.equal(report(sandbox), null, 'a late answer opens nothing');
  assert.equal(run(sandbox, 'draftTyped'), true, 'and draws nothing again, so what is being typed stays');
  run(sandbox, 'draftTyped = false');
  give = null;
  press(sandbox, 'export-calm');
  await waitFor(() => give, 'the request');
  first();
  await settle();
  assert.match(words(sandbox), /Exporting…/);
  give();
  await answered(sandbox);

  press(sandbox, 'workspace-open-sample');
  await waitFor(() => sandbox.__state().folder?.browserWorkspace && sandbox.__state().workspace, 'the sample to open');
  assert.equal(report(sandbox), null, 'another workspace');
  assert.equal(exportsAsked(server).length, 3);
});

test('a CALM export with no warning says that nothing was left out or weakened', async () => {
  const { sandbox, answering } = await served();
  answering.answer = () => [200, { folder: 'drawings/views-calm', warnings: [] }];
  press(sandbox, 'export-calm');
  await answered(sandbox);
  assert.match(words(sandbox), /Written to drawings\/views-calm in the served folder\./);
  assert.match(words(sandbox), /Nothing was left out or weakened\./);
  assert.deepEqual(sentences(sandbox), []);
});

test('a refused or unanswered CALM export says so and can be asked again', async () => {
  const { server, sandbox, answering } = await served();
  const cases = [
    ['refused', () => [422, { warnings: ['w1'], errors: ['e1', 'e2'] }], ['e1', 'e2', 'w1']],
    [
      'no answer',
      () => {
        throw new TypeError('fetch failed');
      },
      ['the server did not answer (fetch failed)']
    ],
    ['another status', () => [403, 'missing or wrong token'], ['missing or wrong token']],
    ['another status with no text', () => [500, ''], ['the server answered 500']],
    ['an unreadable body', () => [200, 'not json'], [/^the server did not answer \(.*JSON.*\)$/]],
    [
      'a server that stays silent',
      () => new Promise(() => {}),
      ['the server did not answer (nothing after 2 minutes; the files may still be written)']
    ]
  ];
  for (const [name, answer, expected] of cases) {
    answering.answer = answer;
    // for the silent server, the two minutes of the page pass at once; the timer is set before the request goes
    if (name === 'a server that stays silent') sandbox.setTimeout = (fn, ms) => setTimeout(fn, ms >= 120000 ? 50 : ms);
    const before = exportsAsked(server).length;
    press(sandbox, 'export-calm');
    await answered(sandbox);
    assert.equal(exportsAsked(server).length, before + 1, name + ': a new request');
    assert.match(words(sandbox), /^\s*The export failed\./, name);
    assert.doesNotMatch(words(sandbox), /Written to|Nothing was left out/, name);
    const shown = sentences(sandbox);
    assert.equal(shown.length, expected.length, name);
    expected.forEach((sentence, i) =>
      sentence instanceof RegExp ? assert.match(shown[i], sentence, name) : assert.equal(shown[i], sentence, name)
    );
    press(sandbox, 'dialog-cancel');
  }
});

test('the CALM report shows the markup of a sentence as text', async () => {
  const { sandbox, answering } = await served();
  const markup = '<img src=x>';
  for (const answer of [
    [200, { folder: markup, warnings: [markup] }],
    [422, { warnings: [markup], errors: [markup] }]
  ]) {
    answering.answer = () => answer;
    press(sandbox, 'export-calm');
    await answered(sandbox);
    assert.doesNotMatch(page(sandbox), /<img src=x>/);
    assert.equal(report(sandbox).match(/&lt;img src=x&gt;/g).length, 2, String(answer[0]));
    press(sandbox, 'dialog-cancel');
  }
});

test('the page sends the CALM export request of the shared case and shows its answer', async () => {
  const { server, sandbox, answering } = await served();
  for (const shared of CASES.cases) {
    answering.answer = () => [shared.status, shared.body];
    press(sandbox, 'export-calm');
    await answered(sandbox);
    assert.deepEqual(exportsAsked(server).at(-1), { url: CASES.request.path, method: CASES.request.method });
    if (shared.status === 200) {
      assert.ok(words(sandbox).includes('Written to ' + shared.body.folder + ' in the served folder.'), shared.id);
    } else {
      assert.match(words(sandbox), /The export failed\./, shared.id);
    }
    assert.deepEqual(sentences(sandbox), (shared.body.errors || []).concat(shared.body.warnings), shared.id);
    press(sandbox, 'dialog-cancel');
  }
});

// The refused case is one the load does not refuse, in either tool: with no plateau, only the export says that a `uses` leads nowhere (its sentence is shown by the test above).
test('the workspaces of the shared CALM export cases open in the editor with every file read and no error', async () => {
  for (const shared of CASES.cases) {
    const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'calm-case-'));
    for (const [file, text] of Object.entries(shared.files)) {
      fs.mkdirSync(path.dirname(path.join(folder, file)), { recursive: true });
      fs.writeFileSync(path.join(folder, file), text);
    }
    const sandbox = createApp();
    sandbox.console.warn = () => {}; // a case with no `manifests` folder
    await sandbox.loadWorkspace(makeDirHandle(folder));
    const state = sandbox.__state();
    fs.rmSync(folder, { recursive: true });
    assert.equal(state.fatalError, null, shared.id);
    assert.deepEqual(
      Array.from(state.manifestFiles, (file) => [file.relPath, file.error]),
      Object.keys(shared.files)
        .filter((file) => file !== '.archicode.yaml')
        .map((file) => [file, null]),
      shared.id
    );
  }
});
