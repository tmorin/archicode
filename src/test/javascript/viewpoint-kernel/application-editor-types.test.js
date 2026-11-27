'use strict';
// The baseline of the application pages on nodes of free types, on the unchanged code: the typed fixture (src/test/resources/application-typed/typed, with its deep manifest
// read through typed-deep.archicode.yaml) and its twin with no type. A move is judged by type as well as by kind and keeps `type` by each route the fixture reaches, a rename
// keeps `type` and rewrites what names the node, a delete lists the subtree and what would dangle. Both folders are read only: the tests work on in-memory copies.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const { run, startPage } = require('./library-page');
const { typedFixtureFiles } = require('./typed-fixture-files');

const typed = () => startPage({ only: typedFixtureFiles('typed', 'typed-deep.archicode.yaml') });
const twin = () => startPage({ only: typedFixtureFiles('twin', 'twin-deep.archicode.yaml') });
const application = (page) => run(page.sandbox, 'AppState.index.application');
const technology = (page) => run(page.sandbox, 'AppState.index.technology');
const plain = (value) => JSON.parse(JSON.stringify(value));
const candidates = (page, reference) => plain(page.sandbox.moveParentCandidates(reference, 'application'));
const move = (page, reference, parent) => plain(page.sandbox.commitMoveElement(reference, 'application', parent));
const textOf = (page, file) => page.mem.files.get(file).text;
const allText = (page) => Array.from(page.mem.files.values(), (f) => f.text).join('\n');

/** The sentence of the command line for a node whose type is not held: the shape of the cases of node-type-cases.json, read from the file and filled with this input. */
const CASES = require('./node-type-cases.json');
function heldSentence(type, reference, holder, holderType, holds) {
  const lines = [].concat(...CASES.cases.map((c) => (c.editor || {}).problems || []));
  const model = lines.find((line) => line.includes('cannot be held by'));
  assert.ok(model, 'node-type-cases.json has the sentence');
  const [head, tail] = model.split(/ cannot be held by /);
  assert.match(head, /^the type `[^`]+` of `[^`]+`/);
  assert.match(tail, /^`[^`]+` of type `[^`]+`, which holds `[^`]+`$/);
  return (
    'the type `' +
    type +
    '` of `' +
    reference +
    '` cannot be held by `' +
    holder +
    '` of type `' +
    holderType +
    '`, which holds ' +
    holds
      .slice()
      .sort()
      .map((h) => '`' + h + '`')
      .join(', ')
  );
}
const HELD = heldSentence('service', 'shop.catalog.search.pricing', 'shop.catalog.search', 'service', [
  'module',
  'actor'
]);

const MOVED_OWN = [
  'header:',
  '  kind: "archicode.morin.io/container"',
  '  version: "1"',
  '  parent: "shop.catalog"',
  'content:',
  '  id: "solo"',
  '  name: "Solo"',
  '  type: service',
  ''
].join('\n');

test('the page reads the types of the typed fixture, including the deep manifest, and none on the twin', async () => {
  const page = await typed();
  assert.equal(page.state.fatalError, null);
  assert.equal(application(page).get('shop.catalog.search').type, 'service');
  assert.equal(application(page).get('shop.catalog.search.engine').type, 'module');
  assert.equal(application(page).get('shop.catalog.search.engine.shard').type, 'partition');
  const other = await twin();
  assert.equal(other.state.fatalError, null);
  assert.deepEqual(Array.from(application(other).keys()).sort(), Array.from(application(page).keys()).sort());
  for (const [reference, record] of application(other)) assert.ok(!record.type, reference + ' has no type');
});

test('a service is offered under the domain that holds it and moved inline keeps its type and what names it', async () => {
  const page = await typed();
  const result = candidates(page, 'shop.catalog.pricing');
  assert.ok(result.parents.some((p) => p.reference === 'shop.billing'));
  assert.equal(result.routes['shop.billing'].route, 'inline');
  assert.deepEqual(move(page, 'shop.catalog.pricing', 'shop.billing'), {
    ok: true,
    reference: 'shop.billing.pricing'
  });
  const moved = application(page).get('shop.billing.pricing');
  assert.equal(moved.type, 'service');
  assert.equal(application(page).get('shop.billing.pricing.rules').type, 'module');
  assert.ok(!application(page).has('shop.catalog.pricing'));
  await page.sandbox.saveAllChanges();
  assert.match(textOf(page, 'manifests/shop.yaml'), /id: "pricing"\s+name: "Pricing"\s+type: service/);
});

test('a moved service with what names it: the applications of the technology layer and the relationships follow', async () => {
  const page = await typed();
  assert.deepEqual(move(page, 'shop.catalog.search', 'shop.billing'), { ok: true, reference: 'shop.billing.search' });
  assert.deepEqual(Array.from(technology(page).get('prod.cluster.search-vm').applications), ['shop.billing.search']);
  assert.equal(application(page).get('shop.billing.search').type, 'service');
  await page.sandbox.saveAllChanges();
  assert.match(textOf(page, 'manifests/prod.yaml'), /"shop\.billing\.search"/);
  assert.match(textOf(page, 'manifests/customer.yaml'), /destination: "shop\.billing\.search"/);
  assert.match(textOf(page, 'manifests/shop.yaml'), /destination: "shop\.billing\.search\.index"/);
  assert.doesNotMatch(allText(page), /shop\.catalog\.search/);
});

test('a node of another file moves by paste and keeps its type', async () => {
  const page = await typed();
  const result = candidates(page, 'shop.catalog.pricing');
  assert.equal(result.routes['shop.catalog.search.engine'].route, 'paste');
  assert.deepEqual(move(page, 'shop.catalog.pricing', 'shop.catalog.search.engine'), {
    ok: true,
    reference: 'shop.catalog.search.engine.pricing'
  });
  assert.equal(application(page).get('shop.catalog.search.engine.pricing').type, 'service');
  await page.sandbox.saveAllChanges();
  assert.match(textOf(page, 'manifests-deep/deep.yaml'), /id: "pricing"[\s\S]*type: service/);
  assert.doesNotMatch(textOf(page, 'manifests/shop.yaml'), /id: "pricing"/);
});

test('a node with a manifest of its own moves by header and keeps its type', async () => {
  const page = await startPage({
    only: Object.assign(typedFixtureFiles('typed', 'typed-deep.archicode.yaml'), { 'manifests/solo.yaml': MOVED_OWN })
  });
  const result = candidates(page, 'shop.catalog.solo');
  assert.equal(result.routes['shop.billing'].route, 'header');
  assert.deepEqual(move(page, 'shop.catalog.solo', 'shop.billing'), { ok: true, reference: 'shop.billing.solo' });
  assert.equal(application(page).get('shop.billing.solo').type, 'service');
  await page.sandbox.saveAllChanges();
  assert.match(textOf(page, 'manifests/solo.yaml'), /parent: "shop\.billing"/);
  assert.match(textOf(page, 'manifests/solo.yaml'), /type: service/);
});

test('a service is listed under a service with the sentence of the command line and offers no button', async () => {
  const page = await typed();
  const result = candidates(page, 'shop.catalog.pricing');
  assert.ok(!result.parents.some((p) => p.reference === 'shop.catalog.search'));
  const entry = result.excluded.find((e) => e.reference === 'shop.catalog.search');
  assert.equal(entry.reason, HELD);
  const refused = move(page, 'shop.catalog.pricing', 'shop.catalog.search');
  assert.equal(refused.ok, false);
  assert.ok(refused.message.indexOf(HELD) === 0, refused.message);
  assert.ok(application(page).has('shop.catalog.pricing'));
  const dialog = run(
    page.sandbox,
    `renderMoveDialogBodyHtml({ kind: 'move', reference: 'shop.catalog.pricing', layer: 'application', query: '' }).body`
  );
  assert.ok(dialog.indexOf('value="shop.catalog.search"') === -1);
  assert.ok(dialog.indexOf('which holds') !== -1);
});

test('the top level, itself, its parent and a taken id keep their sentences', async () => {
  const page = await typed();
  const result = candidates(page, 'shop.catalog.pricing');
  assert.match(result.top.reason, /^A /);
  assert.ok(!result.top.ok && !result.top.allowed, 'the top level is not offered: ' + JSON.stringify(result.top));
  const reasons = Object.fromEntries(result.excluded.map((e) => [e.reference, e.reason]));
  assert.match(reasons['shop.catalog.pricing'], /is the element itself/);
  assert.match(reasons['shop.catalog'], /is already under/);
  const own = candidates(page, 'shop.catalog.search');
  assert.match(own.excluded.find((e) => e.reference === 'shop.catalog.search.index').reason, /is inside/);
});

test('a workspace with no declared type judges a move by kind alone', async () => {
  const page = await twin();
  const result = candidates(page, 'shop.catalog.pricing');
  assert.ok(result.parents.some((p) => p.reference === 'shop.billing'));
  assert.ok(!result.excluded.some((e) => e.reason.indexOf('cannot be held by') !== -1));
  assert.deepEqual(move(page, 'shop.catalog.pricing', 'shop.billing'), { ok: true, reference: 'shop.billing.pricing' });
  assert.ok(!application(page).get('shop.billing.pricing').type);
});

/** Rename `reference` to `id` through the Details form, then Save all changes. */
async function rename(page, reference, id) {
  const record = application(page).get(reference);
  const doc = page.sandbox.document;
  const values = {
    'edit-id-input': id,
    'edit-name-input': String(record.name),
    'edit-description-input': record.description ? String(record.description) : ''
  };
  const fields = {};
  for (const [name, value] of Object.entries(values))
    fields[name] = { id: name, value, defaultValue: value, tagName: 'INPUT', className: '', getAttribute: () => null };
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
  click('request-delete-element');
  const confirmation = plain(run(sandbox, 'pendingDeleteConfirmation'));
  click('confirm-delete-element');
  await sandbox.saveAllChanges();
  return confirmation;
}

for (const folder of [
  { name: 'typed', load: typed, typed: true },
  { name: 'twin', load: twin, typed: false }
]) {
  test('rename of a node of a free type (' + folder.name + '): the type stays, what names it follows', async () => {
    const page = await folder.load();
    const before = Array.from(application(page).keys());
    await rename(page, 'shop.catalog.search', 'lookup');
    const after = Array.from(application(page).keys()).sort();
    assert.deepEqual(after, before.map((r) => r.replace('shop.catalog.search', 'shop.catalog.lookup')).sort());
    for (const r of ['shop.catalog.lookup.index', 'shop.catalog.lookup.robot', 'shop.catalog.lookup.engine.shard.cell'])
      assert.ok(after.includes(r), r);
    const shop = textOf(page, 'manifests/shop.yaml');
    assert.match(shop, /id: "lookup"/);
    assert.match(shop, /destination: "shop\.catalog\.lookup\.index"/);
    assert.match(textOf(page, 'manifests/customer.yaml'), /destination: "shop\.catalog\.lookup"/);
    assert.deepEqual(Array.from(technology(page).get('prod.cluster.search-vm').applications), ['shop.catalog.lookup']);
    assert.match(textOf(page, 'manifests/prod.yaml'), /"shop\.catalog\.lookup"/);
    assert.match(textOf(page, 'manifests-deep/deep.yaml'), /parent: "shop\.catalog\.lookup"/);
    assert.doesNotMatch(allText(page), /shop\.catalog\.search|"search"/);
    if (folder.typed) {
      assert.equal(application(page).get('shop.catalog.lookup').type, 'service');
      assert.equal(application(page).get('shop.catalog.lookup.index').type, 'module');
      assert.equal(application(page).get('shop.catalog.lookup.robot').type, 'actor');
      assert.match(shop, /id: "lookup"\s+name: "Search"\s+type: service/);
    } else {
      assert.doesNotMatch(shop, /type:/);
    }
  });

  test('delete of a node of a free type (' + folder.name + '): the subtree goes and nothing dangles', async () => {
    const page = await folder.load();
    const before = Array.from(application(page).keys());
    const confirmation = await remove(page, 'shop.catalog.search');
    const gone = before.filter((r) => r.startsWith('shop.catalog.search')).sort();
    assert.ok(gone.length >= 6, 'the subtree is listed: ' + gone);
    assert.deepEqual(Array.from(confirmation.deletedReferences).sort(), gone, 'the confirmation lists the subtree');
    const dialog = JSON.stringify(confirmation);
    assert.match(dialog, /customer/, 'the relationship of customer is listed as dangling');
    assert.match(dialog, /prod\.cluster\.search-vm/, 'the technology node that deploys it is listed');
    const after = Array.from(application(page).keys()).sort();
    assert.deepEqual(after, before.filter((r) => !gone.includes(r)).sort());
    assert.ok(after.includes('shop.catalog.pricing') && after.includes('shop.billing.invoicing'));
    for (const [file, { text }] of page.mem.files)
      if (!file.startsWith('manifests/views-')) assert.doesNotMatch(text, /shop\.catalog\.search/, file);
    assert.deepEqual(Array.from(technology(page).get('prod.cluster.search-vm').applications || []), []);
    const files = Object.fromEntries(Array.from(page.mem.files, ([file, { text }]) => [file, text]));
    const reopened = await startPage({ only: files });
    assert.equal(reopened.state.fatalError, null, 'the saved workspace is read again');
    assert.deepEqual(Array.from(application(reopened).keys()).sort(), after);
  });
}
