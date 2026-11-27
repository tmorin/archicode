'use strict';
// The left tree of the page Environments on nodes of free types: a typed row says the three letters of its type label and the label and the kind in its tooltip, and the
// nodes of one level follow the declared order of the types; an untyped row, an application row and the order of any other tree stay what they were. The fixture is
// src/test/resources/technology-typed/typed and its twin with no type; both are read only.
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

/** The rows of the tree, every branch unfolded: `{ ref, kind, title, text }` per row, in the order drawn. */
function rowsOf(page, layer) {
  const out = run(
    page.sandbox,
    `(() => {
      for (const [, r] of AppState.index.technology) AppState.expanded.add(recordKey(r));
      for (const [, r] of AppState.index.application) AppState.expanded.add(recordKey(r));
      return renderElementsNavHtml(true);
    })()`
  );
  const html = String(out);
  const rows = [];
  const re =
    /data-action="select-element" data-ref="([^"]*)" data-layer="([^"]*)">[\s\S]*?<span class="tree-node-kind" title="([^"]*)">([^<]*)<\/span>/g;
  let m;
  while ((m = re.exec(html))) rows.push({ ref: m[1], layer: m[2], title: m[3], text: m[4] });
  return rows.filter((r) => r.layer === layer);
}

test('a typed technology row says the letters of its type and the label and the kind in its tooltip', async () => {
  const page = await typed();
  const rows = rowsOf(page, 'technology');
  const by = (ref) => rows.find((r) => r.ref === ref);
  assert.deepEqual(by('prod.dc'), {
    ref: 'prod.dc',
    layer: 'technology',
    title: 'Data centre (node)',
    text: 'DAT'
  });
  assert.equal(by('prod.dc.k8s').text, 'KUB');
  assert.equal(by('prod.dc.k8s.web-vm').text, 'VIR');
  assert.equal(by('prod.dc.k8s.web-vm').title, 'Virtual machine (node)');
  assert.equal(by('prod').title, 'environment', 'an environment has no type');
});

// Moved: application rows used to say their kind whatever their type; a typed application row now says its type, as a technology row does (the same rule for both
// layers), and an application row with no type keeps its kind.
test('the application rows of a typed workspace say their type when they have one and their kind when they have none', async () => {
  const page = await typed();
  const rows = rowsOf(page, 'application');
  assert.ok(rows.length > 0);
  const typedRefs = new Set(
    Array.from(run(page.sandbox, 'AppState.index.application').values())
      .filter((r) => typeof r.type === 'string')
      .map((r) => r.reference)
  );
  assert.ok(typedRefs.size > 0, 'the fixture has a typed application node');
  const api = rows.find((r) => r.ref === 'shop.api');
  assert.deepEqual({ title: api.title, text: api.text }, { title: 'Service (container)', text: 'SER' });
  for (const row of rows) {
    if (typedRefs.has(row.ref)) assert.match(row.title, /\(.+\)$/, row.ref);
    else assert.equal(row.title, row.title.toLowerCase(), row.ref);
  }
});

test('a workspace with no type keeps its rows: the letters and the tooltip of the kind', async () => {
  const page = await twin();
  const rows = rowsOf(page, 'technology');
  assert.ok(rows.length > 0);
  for (const row of rows) {
    assert.ok(row.title === 'node' || row.title === 'environment', row.ref + ' ' + row.title);
    assert.equal(row.text, row.title === 'node' ? 'NOD' : 'ENV', row.ref);
  }
});

test('the nodes of a level follow the declared order, then the name; other calls keep the name order', async () => {
  const page = await typed();
  const order = (records, flag) =>
    run(page.sandbox, `sortedForNav(${JSON.stringify(records)}, ${flag}).map((r) => r.id).join(',')`);
  const records = [
    { id: 'a', name: 'A', kind: 'node', type: 'vm', reference: 'a', layer: 'technology' },
    { id: 'b', name: 'B', kind: 'node', type: 'service', reference: 'b', layer: 'technology' },
    { id: 'c', name: 'C', kind: 'node', type: 'datacentre', reference: 'c', layer: 'technology' },
    { id: 'd', name: 'D', kind: 'node', type: 'cluster', reference: 'd', layer: 'technology' },
    { id: 'e', name: 'E', kind: 'node', type: 'unknown', reference: 'e', layer: 'technology' },
    { id: 'f', name: 'F', kind: 'node', reference: 'f', layer: 'technology' }
  ];
  assert.equal(order(records, true), 'c,d,a,b,e,f', 'declared order: datacentre, cluster, vm, service');
  assert.equal(order(records, false), 'a,b,c,d,e,f', 'no flag: by name, as before');
  assert.equal(run(page.sandbox, `sortedForNav(${JSON.stringify(records)}).map((r) => r.id).join(',')`), 'a,b,c,d,e,f');
});

test('a workspace that declares nothing keeps the name order with the flag too', async () => {
  const page = await twin();
  const records = [
    { id: 'b', name: 'B', kind: 'node', type: 'vm', reference: 'b' },
    { id: 'a', name: 'A', kind: 'node', reference: 'a' }
  ];
  assert.equal(run(page.sandbox, `sortedForNav(${JSON.stringify(records)}, true).map((r) => r.id).join(',')`), 'a,b');
});
