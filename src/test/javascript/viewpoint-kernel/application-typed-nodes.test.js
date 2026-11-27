'use strict';
// An application tree whose nodes carry free types (src/test/resources/application-typed/typed), three deep, and its twin with no type and no declaration: the page draws the
// same boxes and the same links for the two, says the bracket of each type, and marks a declared shape on a leaf box (`data-type`, `data-shape`, `dg-shape-NAME`).
// ApplicationTypedNodesTest.java asserts the command line for the same folders.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { run, startPage } = require('./library-page');

const ROOT = path.resolve(__dirname, '../../../..', 'src/test/resources/application-typed');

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

async function drawn(folder, workspaceFile, viewId) {
  const page = await startPage({ only: filesOf(folder, workspaceFile) });
  assert.equal(page.state.fatalError, null, folder);
  run(page.sandbox, 'libraryTab = "views"; selectedViewId = ' + JSON.stringify(viewId) + ';');
  page.sandbox.setPerspective('library');
  await page.drawn();
  return page.scene().html;
}

test('the typed tree and its twin have the same boxes and the same links, and the brackets say the types', async () => {
  const typed = await drawn('typed', 'typed.archicode.yaml', 'app-map-open');
  const twin = await drawn('twin', '.archicode.yaml', 'app-map-open');
  assert.deepEqual(boxesOf(typed), boxesOf(twin));
  assert.deepEqual(linksOf(typed), linksOf(twin));
  assert.ok(boxesOf(typed).includes('shop.catalog.search'), 'the tree is drawn: ' + boxesOf(typed));
  assert.ok(linksOf(typed).length > 0, 'a link is drawn');
  assert.match(typed, /\[Partition\]/);
  assert.match(typed, /\[Business domain\]/);
  assert.match(typed, /\[Service\]/);
  assert.match(twin, /\[system\]/);
});

test('the folded map has the same boxes and links as the twin', async () => {
  const typed = await drawn('typed', 'typed.archicode.yaml', 'app-map');
  const twin = await drawn('twin', '.archicode.yaml', 'app-map');
  assert.deepEqual(boxesOf(typed), boxesOf(twin));
  assert.deepEqual(linksOf(typed), linksOf(twin));
  assert.ok(boxesOf(typed).includes('shop'));
});

test('a type marks its box, a declared shape marks a leaf box, and the twin has no mark', async () => {
  const typed = await drawn('typed', 'typed.archicode.yaml', 'app-map-open');
  const leaves = groups(typed).filter((g) => g.includes('dg-leaf'));
  const services = leaves.filter((g) => g.includes('data-type="service"'));
  assert.ok(services.length > 0, 'a service is drawn as a leaf: ' + leaves.join('\n'));
  for (const g of services) assert.ok(!g.includes('data-shape'), 'a type with no shape marks the type only: ' + g);
  const actors = groups(typed).filter((g) => g.includes('data-type="actor"'));
  assert.ok(actors.length > 0, 'the actor is drawn');
  for (const g of actors) assert.match(g, /data-shape="person"/);
  const compounds = groups(typed).filter((g) => g.includes('dg-compound'));
  assert.ok(
    compounds.some((g) => g.includes('data-type="domain"')),
    'the opened domain says its type'
  );
  for (const g of compounds) assert.ok(!g.includes('data-shape'), 'an opened box keeps the rectangle: ' + g);
  const twin = await drawn('twin', '.archicode.yaml', 'app-map-open');
  assert.ok(!/data-type|data-shape|dg-shape-/.test(twin), 'a box that declares nothing has the markup it had');
});

test('a plateau that SETs the type of two application elements: the record of the page says the type of the plateau (layered case K55)', async () => {
  const cases = JSON.parse(fs.readFileSync(path.join(__dirname, 'layer-checks-cases.json'), 'utf8')).cases;
  const c = cases.find((x) => x.id === 'K55');
  const files = {
    ...c.files,
    '.archicode.yaml':
      'settings:\n  manifests:\n    paths: ["manifests/**"]\n  node-types:\n    module:\n      label: Module\n    service:\n      label: Service\n    widget:\n      label: Widget\n'
  };
  const page = await startPage({ only: files });
  assert.equal(page.state.fatalError, null);
  const typesOf = (plateau) => {
    const index = page.sandbox.layerModelOf(plateau, page.state.workspace.settings).index.application;
    return Object.fromEntries(Array.from(index, ([ref, record]) => [ref, record.type]).filter(([, type]) => type));
  };
  assert.deepEqual(typesOf('baseline'), { 'shop.web.ui': 'module' });
  assert.deepEqual(typesOf('p1'), { 'shop.web': 'service', 'shop.web.ui': 'widget' });
});
