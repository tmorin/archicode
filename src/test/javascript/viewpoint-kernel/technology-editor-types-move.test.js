'use strict';
// The Move dialog judges the type of the moved node as well as its kind: a parent whose type does not hold it is listed among the places not offered with the sentence of the
// command line, a parent that holds it is offered, and the block keeps its `type` by each route of a move the typed fixture reaches. The fixture is
// src/test/resources/technology-typed/typed and its twin with no type; both are read only, the tests work on in-memory copies.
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

const SERVICE_NODE = [
  'header:',
  '  kind: "archicode.morin.io/environment"',
  '  version: "1"',
  'content:',
  '  id: "extra"',
  '  name: "Extra"',
  '  elements:',
  '    - kind: "node"',
  '      id: "cache"',
  '      name: "Cache"',
  '      type: service',
  ''
].join('\n');
const OWN_VM = [
  'header:',
  '  kind: "archicode.morin.io/node"',
  '  version: "1"',
  '  parent: "partners"',
  'content:',
  '  id: "solo-vm"',
  '  name: "Solo VM"',
  '  type: vm',
  ''
].join('\n');

const typed = (extra) => startPage({ only: Object.assign(filesOf('typed', 'typed.archicode.yaml'), extra || {}) });
const twin = () => startPage({ only: filesOf('twin', '.archicode.yaml') });
const technology = (page) => run(page.sandbox, 'AppState.index.technology');
const plain = (value) => JSON.parse(JSON.stringify(value));
const candidates = (page, reference) => plain(page.sandbox.moveParentCandidates(reference, 'technology'));
const move = (page, reference, parent) => plain(page.sandbox.commitMoveElement(reference, 'technology', parent));
const HELD =
  'the type `service` of `prod.dc.k8s.cache` cannot be held by `prod.dc.k8s` of type `cluster`, which holds `vm`';

test('a vm is offered under the cluster that holds it, and moved inline it keeps its type and the applications that name it', async () => {
  const page = await typed();
  const result = candidates(page, 'prod.dc.db-vm');
  assert.ok(result.parents.some((p) => p.reference === 'prod.dc.k8s'));
  assert.equal(result.routes['prod.dc.k8s'].route, 'inline');
  assert.deepEqual(move(page, 'prod.dc.db-vm', 'prod.dc.k8s'), { ok: true, reference: 'prod.dc.k8s.db-vm' });
  const moved = technology(page).get('prod.dc.k8s.db-vm');
  assert.equal(moved.type, 'vm');
  assert.deepEqual(plain(moved.applications || []), ['shop.db']);
  assert.ok(!technology(page).has('prod.dc.db-vm'));
  await page.sandbox.saveAllChanges();
  assert.match(page.mem.files.get('manifests/prod.yaml').text, /id: "db-vm"\s+name: "Database VM"\s+type: vm/);
});

test('a vm of another file moves by paste and keeps its type', async () => {
  const page = await typed();
  const result = candidates(page, 'partners.region.psp-vm');
  assert.equal(result.routes['prod.dc.k8s'].route, 'paste');
  assert.deepEqual(move(page, 'partners.region.psp-vm', 'prod.dc.k8s'), {
    ok: true,
    reference: 'prod.dc.k8s.psp-vm'
  });
  assert.equal(technology(page).get('prod.dc.k8s.psp-vm').type, 'vm');
  await page.sandbox.saveAllChanges();
  assert.match(page.mem.files.get('manifests/prod.yaml').text, /id: "psp-vm"[\s\S]*type: vm/);
  assert.doesNotMatch(page.mem.files.get('manifests/partners.yaml').text, /psp-vm/);
});

test('a vm with a manifest of its own moves by header and keeps its type', async () => {
  const page = await typed({ 'manifests/solo.yaml': OWN_VM });
  const result = candidates(page, 'partners.solo-vm');
  assert.equal(result.routes['prod.dc.k8s'].route, 'header');
  assert.deepEqual(move(page, 'partners.solo-vm', 'prod.dc.k8s'), { ok: true, reference: 'prod.dc.k8s.solo-vm' });
  assert.equal(technology(page).get('prod.dc.k8s.solo-vm').type, 'vm');
  assert.match(page.mem.files.get('manifests/solo.yaml').text, /type: vm/);
});

test('a service is listed under the cluster with the sentence and offers no button, and the move is refused', async () => {
  const page = await typed({ 'manifests/extra.yaml': SERVICE_NODE });
  const result = candidates(page, 'extra.cache');
  assert.ok(!result.parents.some((p) => p.reference === 'prod.dc.k8s'));
  const entry = result.excluded.find((e) => e.reference === 'prod.dc.k8s');
  assert.equal(entry.reason, HELD);
  assert.ok(
    result.parents.some((p) => p.reference === 'prod.dc'),
    'a datacentre declares no holds'
  );
  const refused = move(page, 'extra.cache', 'prod.dc.k8s');
  assert.equal(refused.ok, false);
  assert.ok(refused.message.indexOf(HELD) === 0, refused.message);
  assert.ok(technology(page).has('extra.cache'));
  const dialog = run(
    page.sandbox,
    `renderMoveDialogBodyHtml({ kind: 'move', reference: 'extra.cache', layer: 'technology', query: '' }).body`
  );
  assert.ok(dialog.indexOf('value="prod.dc.k8s"') === -1);
  assert.ok(dialog.indexOf('which holds') !== -1);
});

test('the top level, itself, its parent and a taken id keep their sentences', async () => {
  const page = await typed();
  const result = candidates(page, 'prod.dc.k8s.web-vm');
  assert.match(result.top.reason, /^A node is never at the top level/);
  const reasons = Object.fromEntries(result.excluded.map((e) => [e.reference, e.reason]));
  assert.match(reasons['prod.dc.k8s.web-vm'], /is the element itself/);
  assert.match(reasons['prod.dc.k8s'], /is already under/);
  const own = candidates(page, 'prod.dc.k8s');
  assert.match(plain(own.excluded).find((e) => e.reference === 'prod.dc.k8s.web-vm').reason, /is inside/);
});

test('a workspace with no declared type judges a move by kind alone', async () => {
  const page = await twin();
  const result = candidates(page, 'prod.dc.db-vm');
  assert.ok(result.parents.some((p) => p.reference === 'prod.dc.k8s'));
  assert.ok(!result.excluded.some((e) => e.reason.indexOf('cannot be held by') !== -1));
});
