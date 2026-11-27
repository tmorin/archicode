'use strict';
// The Type field of the create forms of the technology layer: a node of a free type is created under a holder that holds it, a type the holder does not hold is refused with the
// sentence of the command line (nothing written, the typed fields kept), a blank Type in a workspace that declares no type writes the block it wrote before, and the datalist and
// the hint are escaped. The typed fixture is src/test/resources/technology-typed/typed and its twin with no type; both are read only, the tests work on in-memory copies.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { run, startPage } = require('./library-page');

const ROOT = path.resolve(__dirname, '../../../..', 'src/test/resources/technology-typed');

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

const typed = () => startPage({ only: filesOf('typed', 'typed.archicode.yaml') });
const twin = () => startPage({ only: filesOf('twin', '.archicode.yaml') });
const technology = (page) => run(page.sandbox, 'AppState.index.technology');
const prodText = (page) => page.mem.files.get('manifests/prod.yaml').text;
const dirty = (page) => JSON.stringify(Array.from(run(page.sandbox, 'AppState.dirtyReferences')));

const HELD =
  'the type `service` of `prod.dc.k8s.cache` cannot be held by `prod.dc.k8s` of type `cluster`, which holds `vm`';

test('a node of a type the holder holds is created, type written right after kind and id', async () => {
  const page = await typed();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'prod.dc.k8s',
    layer: 'technology',
    kind: 'node',
    id: 'db-vm2',
    type: 'vm',
    name: 'Second',
    description: 'd'
  });
  assert.equal(created.ok, true);
  assert.equal(technology(page).get('prod.dc.k8s.db-vm2').type, 'vm');
  await page.sandbox.saveAllChanges();
  const text = prodText(page);
  const at = text.indexOf('db-vm2');
  const block = text.slice(text.lastIndexOf('kind', at), text.indexOf('description', at));
  assert.ok(block.indexOf('id') < block.indexOf('type') && block.indexOf('type') < block.indexOf('name'), block);
});

test('a type the holder does not hold is refused with the command line sentence, nothing written', async () => {
  const page = await typed();
  const before = prodText(page);
  const dirtyBefore = dirty(page);
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'prod.dc.k8s',
    layer: 'technology',
    kind: 'node',
    id: 'cache',
    type: 'service'
  });
  assert.equal(created.ok, false);
  assert.equal(created.field, 'type');
  assert.equal(created.error, HELD);
  assert.equal(prodText(page), before);
  assert.equal(dirty(page), dirtyBefore);
  assert.ok(!technology(page).has('prod.dc.k8s.cache'));
});

test('a blank Type under a holder that lists what it holds is refused as its kind', async () => {
  const page = await typed();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'prod.dc.k8s',
    layer: 'technology',
    kind: 'node',
    id: 'cache',
    type: null
  });
  assert.equal(created.ok, false);
  assert.match(
    created.error,
    /^the type `node` of `prod\.dc\.k8s\.cache` cannot be held by `prod\.dc\.k8s` of type `cluster`/
  );
});

test('a type that is not declared is accepted under a holder with no holds', async () => {
  const page = await typed();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'prod.dc',
    layer: 'technology',
    kind: 'node',
    id: 'free',
    type: 'made-up'
  });
  assert.equal(created.ok, true);
  assert.equal(technology(page).get('prod.dc.free').type, 'made-up');
});

test('a top-level creation attached under a holder is refused too, and carries type when it holds it', async () => {
  const page = await typed();
  const before = prodText(page);
  assert.throws(
    () =>
      page.sandbox.commitCreateTopLevelElement({
        category: 'technology',
        headerKind: 'node',
        attachUnderReference: 'prod.dc.k8s',
        id: 'cache',
        type: 'service'
      }),
    (error) => error.message === HELD
  );
  assert.equal(prodText(page), before);
  const written = page.sandbox.commitCreateTopLevelElement({
    category: 'technology',
    headerKind: 'node',
    attachUnderReference: 'prod.dc.k8s',
    id: 'extra',
    type: 'vm',
    name: 'Extra'
  });
  assert.equal(technology(page).get('prod.dc.k8s.extra').type, 'vm');
  await page.sandbox.saveAllChanges();
  const file = page.mem.files.get(written.relPath).text;
  assert.ok(file.indexOf('id') < file.indexOf('type') && file.indexOf('type') < file.indexOf('name'), file);
});

test('a blank Type in a workspace that declares no type writes the block of today', async () => {
  const page = await twin();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'prod.dc.k8s',
    layer: 'technology',
    kind: 'node',
    id: 'plain',
    type: null,
    name: 'Plain'
  });
  assert.equal(created.ok, true);
  await page.sandbox.saveAllChanges();
  assert.doesNotMatch(prodText(page), /type:/);
  assert.ok(!technology(page).get('prod.dc.k8s.plain').type);
  const html = page.sandbox.renderCreateElementFormHtml({
    kind: 'create',
    createMode: 'child',
    category: 'technology',
    parentReference: 'prod.dc.k8s'
  });
  assert.match(html, /id="create-type-input"/);
  assert.doesNotMatch(html, /<datalist id="create-type-options"|create-type-hint/);
});

test('the form lists what the holder holds, escaped, and hints at the declared types', async () => {
  const page = await typed();
  const form = (parentReference, createMode, category) =>
    page.sandbox.renderCreateElementFormHtml({ kind: 'create', createMode, category, parentReference });
  const child = form('prod.dc.k8s', 'child', 'technology');
  assert.match(child, /<datalist id="create-type-options"><option value="vm"><\/datalist>/);
  assert.match(child, /id="create-type-hint"/);
  const underDc = form('prod.dc', 'child', 'technology');
  assert.match(underDc, /option value="cluster"/);
  assert.match(underDc, /option value="datacentre"/);
  // the application layer has a Type row too, since its create commits judge the held type
  assert.match(form(null, 'child', 'application'), /id="create-type-input"/);
  run(page.sandbox, "AppState.workspace.settings.nodeTypes = { 'a\"<b>': { label: 'x' } }");
  const hostile = form('prod.dc', 'child', 'technology');
  assert.doesNotMatch(hostile, /<b>/);
  assert.match(hostile, /a&quot;&lt;b&gt;/);
});
