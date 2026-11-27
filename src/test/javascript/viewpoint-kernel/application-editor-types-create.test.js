'use strict';
// The Type field of the create forms of the application layer: a node of a free type is created under a holder that holds it, a type the holder does not hold is refused with the
// sentence of the command line (nothing written), a blank Type in a workspace that declares no type writes the block it wrote before and the form draws no list and no hint.
// The typed fixture is src/test/resources/application-typed/typed and its twin with no type; both are read only, the tests work on in-memory copies.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const { run, startPage } = require('./library-page');
const { typedFixtureFiles } = require('./typed-fixture-files');
const CASES = require('./node-type-cases.json');

const typed = () => startPage({ only: typedFixtureFiles('typed', 'typed.archicode.yaml') });
const twin = () => startPage({ only: typedFixtureFiles('twin', '.archicode.yaml') });
const application = (page) => run(page.sandbox, 'AppState.index.application');
const shopText = (page) => page.mem.files.get('manifests/shop.yaml').text;
const dirty = (page) => JSON.stringify(Array.from(run(page.sandbox, 'AppState.dirtyReferences')));
const form = (page, parentReference, createMode) =>
  page.sandbox.renderCreateElementFormHtml({ kind: 'create', createMode, category: 'application', parentReference });

/** The sentence of the command line, its shape read from the cases file and filled with this input. */
function heldSentence(type, reference, holder, holderType, holds) {
  const lines = [].concat(...CASES.cases.map((c) => (c.editor || {}).problems || []));
  const model = lines.find((line) => line.includes('cannot be held by'));
  assert.ok(model, 'node-type-cases.json has the sentence');
  assert.match(
    model,
    /^the type `[^`]+` of `[^`]+`( \(in `[^`]+`\))? cannot be held by `[^`]+` of type `[^`]+`, which holds `[^`]+`/
  );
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
const HELD = heldSentence('module', 'shop.catalog.extra', 'shop.catalog', 'domain', ['service']);

test('a child of a type the holder holds is created, type written right after kind and id', async () => {
  const page = await typed();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'shop.catalog',
    layer: 'application',
    kind: 'container',
    id: 'reco',
    type: 'service',
    name: 'Reco',
    description: 'd'
  });
  assert.equal(created.ok, true, JSON.stringify(created));
  assert.equal(application(page).get('shop.catalog.reco').type, 'service');
  await page.sandbox.saveAllChanges();
  const text = shopText(page);
  const at = text.indexOf('"reco"');
  const block = text.slice(text.lastIndexOf('kind', at), text.indexOf('description', at));
  assert.ok(block.indexOf('id') < block.indexOf('type') && block.indexOf('type') < block.indexOf('name'), block);
});

test('a type the holder does not hold is refused with the command line sentence, nothing written', async () => {
  const page = await typed();
  const before = shopText(page);
  const dirtyBefore = dirty(page);
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'shop.catalog',
    layer: 'application',
    kind: 'container',
    id: 'extra',
    type: 'module'
  });
  assert.equal(created.ok, false);
  assert.equal(created.field, 'type');
  assert.equal(created.error, HELD);
  assert.equal(shopText(page), before);
  assert.equal(dirty(page), dirtyBefore);
  assert.ok(!application(page).has('shop.catalog.extra'));
});

test('a top-level creation attached under a holder is refused too, and carries type when it holds it', async () => {
  const page = await typed();
  const files = Array.from(page.mem.files.values(), (f) => f.text).join('\n');
  assert.throws(
    () =>
      page.sandbox.commitCreateTopLevelElement({
        category: 'application',
        headerKind: 'container',
        attachUnderReference: 'shop.catalog',
        id: 'extra',
        type: 'module'
      }),
    (error) => error.message === HELD
  );
  assert.equal(Array.from(page.mem.files.values(), (f) => f.text).join('\n'), files);
  const written = page.sandbox.commitCreateTopLevelElement({
    category: 'application',
    headerKind: 'container',
    attachUnderReference: 'shop.catalog',
    id: 'reco',
    type: 'service',
    name: 'Reco'
  });
  assert.equal(application(page).get('shop.catalog.reco').type, 'service');
  await page.sandbox.saveAllChanges();
  const file = page.mem.files.get(written.relPath).text;
  assert.ok(file.indexOf('id') < file.indexOf('type') && file.indexOf('type') < file.indexOf('name'), file);
});

test('a blank Type in a workspace that declares no type writes the block of today, with no list and no hint', async () => {
  const page = await twin();
  const created = page.sandbox.commitCreateChildElement({
    parentReference: 'shop.catalog',
    layer: 'application',
    kind: 'container',
    id: 'plain',
    type: null,
    name: 'Plain'
  });
  assert.equal(created.ok, true, JSON.stringify(created));
  await page.sandbox.saveAllChanges();
  assert.doesNotMatch(shopText(page), /type:/);
  assert.ok(!application(page).get('shop.catalog.plain').type);
  const html = form(page, 'shop.catalog', 'child');
  assert.match(html, /id="create-type-input"/);
  assert.doesNotMatch(html, /<datalist id="create-type-options"|create-type-hint/);
});

test('the form of a typed workspace lists what the holder holds and hints at the declared types', async () => {
  const page = await typed();
  const html = form(page, 'shop.catalog', 'child');
  assert.match(html, /<datalist id="create-type-options"><option value="service"><\/datalist>/);
  assert.match(html, /id="create-type-hint"/);
  assert.match(form(page, null, 'topLevel'), /id="create-type-input"/);
});
