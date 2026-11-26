'use strict';
// A technology tree whose nodes carry free types (src/test/resources/technology-typed/typed) and its twin with no type and no declaration: the page draws the same boxes and the
// same links for the two, says the bracket of each type, marks a declared shape on a leaf box (`data-type`, `data-shape`, `dg-shape-NAME`), and draws the twin as a box of a
// workspace that declares no type has always been drawn. TechnologyTypedNodesTest.java asserts the command line for the same folders.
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

const boxesOf = (html) => Array.from(html.matchAll(/<g class="dg-node[^>]*? data-id="([^"]*)"/g), (m) => m[1]).sort();
const linksOf = (html) =>
  Array.from(
    html.matchAll(/<g class="dg-link" data-from="([^"]*)" data-to="([^"]*)"/g),
    (m) => m[1] + ' -> ' + m[2]
  ).sort();
const groups = (html) => Array.from(html.matchAll(/<g class="dg-node[^>]*>/g), (m) => m[0]);

async function drawn(folder, workspaceFile) {
  const page = await startPage({ only: filesOf(folder, workspaceFile) });
  assert.equal(page.state.fatalError, null, folder);
  run(page.sandbox, 'libraryTab = "views"; selectedViewId = "tech-map-open";');
  page.sandbox.setPerspective('library');
  await page.drawn();
  return page.scene().html;
}

test('the typed tree and its twin have the same boxes and the same links, and the brackets say the types', async () => {
  const typed = await drawn('typed', 'typed.archicode.yaml');
  const twin = await drawn('twin', '.archicode.yaml');
  assert.deepEqual(boxesOf(typed), boxesOf(twin));
  assert.deepEqual(linksOf(typed), linksOf(twin));
  assert.ok(boxesOf(typed).length > 3, 'the tree is drawn: ' + boxesOf(typed));
  assert.match(typed, /\[Data centre\]/);
  assert.match(typed, /\[Virtual machine\]/);
  assert.match(twin, /\[node\]/);
});

test('a declared shape marks a leaf box, a type with none marks the type only, and the twin has no mark', async () => {
  const typed = await drawn('typed', 'typed.archicode.yaml');
  const leaves = groups(typed).filter((g) => g.includes('dg-leaf'));
  const vms = leaves.filter((g) => g.includes('data-type="vm"'));
  assert.ok(vms.length > 0, 'a virtual machine is drawn as a leaf');
  for (const g of vms) {
    assert.match(g, /data-shape="rectangle"/);
    assert.match(g, /class="[^"]*\bdg-shape-rectangle\b/);
  }
  const compounds = groups(typed).filter((g) => g.includes('dg-compound'));
  assert.ok(
    compounds.some((g) => g.includes('data-type="datacentre"')),
    'the opened data centre says its type'
  );
  for (const g of compounds) assert.ok(!g.includes('data-shape'), 'an opened box keeps the rectangle: ' + g);
  const twin = await drawn('twin', '.archicode.yaml');
  assert.ok(!/data-type|data-shape|dg-shape-/.test(twin), 'a box that declares nothing has the markup it had');
});

test('a plateau that SETs the type of a node: the record of the page says the type of the plateau (layered case K50)', async () => {
  const cases = JSON.parse(fs.readFileSync(path.join(__dirname, 'layer-checks-cases.json'), 'utf8')).cases;
  const c = cases.find((x) => x.id === 'K50');
  const files = {
    ...c.files,
    '.archicode.yaml':
      'settings:\n  manifests:\n    paths: ["manifests/**"]\n  node-types:\n    vm:\n      label: VM\n    cluster:\n      label: Cluster\n    queue:\n      label: Queue\n'
  };
  const page = await startPage({ only: files });
  assert.equal(page.state.fatalError, null);
  const typesOf = (plateau) => {
    const index = page.sandbox.layerModelOf(plateau, page.state.workspace.settings).index.technology;
    return Object.fromEntries(Array.from(index, ([ref, record]) => [ref, record.type]).filter(([, type]) => type));
  };
  assert.deepEqual(typesOf('baseline'), { 'prod.vm': 'vm' });
  assert.deepEqual(typesOf('p1'), { 'prod.vm': 'cluster', 'prod.bare': 'queue' });
});
