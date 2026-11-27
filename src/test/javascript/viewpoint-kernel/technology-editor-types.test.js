'use strict';
// The baseline of the page Environments on nodes of free types: the page reads the typed fixture (src/test/resources/technology-typed/typed) and its twin with no type and no
// declaration, keeps `type` on a node it renames (the descendants and the views that name the node follow), and deletes a node of a free type with what it holds, leaving no
// reference that points at what went. The two folders are read only: the tests work on an in-memory copy.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { run, startPage } = require('./library-page');

const ROOT = path.resolve(__dirname, '../../../..', 'src/test/resources/technology-typed');

/** The files of a folder of the fixture, the workspace file under the name `.archicode.yaml`. */
function filesOf(folder, workspaceFile) {
  const files = { '.archicode.yaml': fs.readFileSync(path.join(ROOT, folder, workspaceFile), 'utf8') };
  const walk = (dir) => {
    for (const entry of fs.readdirSync(path.join(ROOT, folder, dir), { withFileTypes: true })) {
      const rel = dir + '/' + entry.name;
      if (entry.isDirectory()) walk(rel);
      else files[rel] = fs.readFileSync(path.join(ROOT, folder, rel), 'utf8');
    }
  };
  walk('manifests');
  return files;
}

const FOLDERS = [
  { name: 'typed', workspaceFile: 'typed.archicode.yaml', typed: true },
  { name: 'twin', workspaceFile: '.archicode.yaml', typed: false }
];

async function open(folder) {
  const page = await startPage({ only: filesOf(folder.name, folder.workspaceFile) });
  assert.equal(page.state.fatalError, null, folder.name);
  return page;
}

const technology = (page) => run(page.sandbox, 'AppState.index.technology');
const referencesOf = (page) => Array.from(technology(page).keys()).sort();
const recordOf = (page, reference) => technology(page).get(reference);
const textOf = (page, file) => page.mem.files.get(file).text;

/** The form of an element on screen: the three fields the draft reads, typed by the author. */
function giveForm(page, values) {
  const doc = page.sandbox.document;
  const fields = {};
  for (const [id, value] of Object.entries(values)) {
    fields[id] = { id, value, defaultValue: value, tagName: 'INPUT', className: '', getAttribute: () => null };
  }
  const original = {
    getElementById: doc.getElementById,
    querySelector: doc.querySelector,
    querySelectorAll: doc.querySelectorAll
  };
  doc.getElementById = (name) => fields[name] || original.getElementById.call(doc, name);
  doc.querySelector = (selector) =>
    selector === '.element-edition-form' ? { querySelectorAll: () => [] } : original.querySelector.call(doc, selector);
  doc.querySelectorAll = (selector) =>
    selector.includes('relationship-edit-row') ? [] : original.querySelectorAll.call(doc, selector);
}

/** Rename `reference` to `id` through the Details form, then Save all changes. */
async function rename(page, reference, id) {
  const record = recordOf(page, reference);
  giveForm(page, {
    'edit-id-input': id,
    'edit-name-input': String(record.name),
    'edit-description-input': record.description ? String(record.description) : ''
  });
  assert.notEqual(page.sandbox.commitElementWithDraft(reference, null), false, 'the rename is written');
  await page.sandbox.saveAllChanges();
}

/** Delete `reference` through the confirmation of its form, then Save all changes. Returns what the confirmation said. */
async function remove(page, reference) {
  const { sandbox } = page;
  const click = (action) => {
    const attributes = { 'data-action': action, 'data-ref': reference };
    const button = { getAttribute: (name) => (name in attributes ? attributes[name] : null) };
    sandbox.handleAppClick({ target: { closest: () => button } });
  };
  const wait = () => run(sandbox, 'pendingDeleteConfirmation');
  click('request-delete-element');
  const confirmation = JSON.parse(JSON.stringify(wait()));
  click('confirm-delete-element');
  await sandbox.saveAllChanges();
  return confirmation;
}

test('the page reads the type of a node of the typed folder, and none on the twin', async () => {
  const typed = await open(FOLDERS[0]);
  assert.equal(recordOf(typed, 'prod.dc').type, 'datacentre');
  assert.equal(recordOf(typed, 'prod.dc.k8s').type, 'cluster');
  assert.equal(recordOf(typed, 'prod.dc.k8s.web-vm').type, 'vm');
  assert.equal(recordOf(typed, 'prod.dc.db-vm').type, 'vm');
  const twin = await open(FOLDERS[1]);
  assert.deepEqual(referencesOf(twin), referencesOf(typed));
  for (const reference of referencesOf(twin)) assert.ok(!recordOf(twin, reference).type, reference + ' has no type');
});

for (const folder of FOLDERS) {
  test(
    'rename of a node of a free type (' + folder.name + '): the type stays, the descendants and the views follow',
    async () => {
      const page = await open(folder);
      const before = referencesOf(page);
      await rename(page, 'prod.dc.k8s', 'cluster-a');
      const after = referencesOf(page);
      assert.deepEqual(
        after,
        before.map((r) => r.replace('prod.dc.k8s', 'prod.dc.cluster-a')).sort(),
        'every reference under the node follows'
      );
      assert.ok(after.includes('prod.dc.cluster-a.web-vm') && after.includes('prod.dc.cluster-a.app-vm'));
      const prod = textOf(page, 'manifests/prod.yaml');
      assert.match(prod, /id: "cluster-a"/);
      assert.doesNotMatch(prod, /k8s/);
      if (folder.typed) {
        assert.equal(recordOf(page, 'prod.dc.cluster-a').type, 'cluster');
        assert.equal(recordOf(page, 'prod.dc.cluster-a.web-vm').type, 'vm');
        assert.match(prod, /type: cluster\b/);
        assert.deepEqual(Array.from(recordOf(page, 'prod.dc.cluster-a.web-vm').applications), ['shop.web']);
      } else {
        assert.doesNotMatch(prod, /type:/);
      }
      assert.match(textOf(page, 'manifests/views-open.yaml'), /"prod\.dc\.cluster-a"/);
      assert.doesNotMatch(textOf(page, 'manifests/views-open.yaml'), /k8s/);
    }
  );

  test('delete of a node of a free type (' + folder.name + '): the subtree goes and nothing dangles', async () => {
    const page = await open(folder);
    const before = referencesOf(page);
    const confirmation = await remove(page, 'prod.dc.k8s');
    assert.deepEqual(
      confirmation.deletedReferences,
      ['prod.dc.k8s', 'prod.dc.k8s.app-vm', 'prod.dc.k8s.web-vm'],
      'the confirmation lists the node and what it holds'
    );
    const after = referencesOf(page);
    assert.deepEqual(after, before.filter((r) => !r.startsWith('prod.dc.k8s')).sort());
    assert.ok(after.includes('prod.dc') && after.includes('prod.dc.db-vm'), 'the siblings stay');
    const prod = textOf(page, 'manifests/prod.yaml');
    assert.doesNotMatch(prod, /k8s|web-vm|app-vm/);
    assert.match(prod, /db-vm/);
    // no manifest of an element names a reference that went; the `opened` list of a saved map is a list of what to open, and the command line leaves out what is not there
    for (const [file, { text }] of page.mem.files)
      if (file !== 'manifests/views-open.yaml') assert.doesNotMatch(text, /prod\.dc\.k8s/, file);
    const files = Object.fromEntries(Array.from(page.mem.files, ([file, { text }]) => [file, text]));
    const reopened = await startPage({ only: files });
    assert.equal(reopened.state.fatalError, null, 'the saved workspace is read again');
    assert.deepEqual(referencesOf(reopened), after);
    assert.ok(recordOf(page, 'prod.dc.db-vm'), 'the node left is still read');
    if (folder.typed) assert.equal(recordOf(page, 'prod.dc.db-vm').type, 'vm');
  });
}
