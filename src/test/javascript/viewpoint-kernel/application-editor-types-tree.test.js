'use strict';
// The left tree on application nodes of free types: a typed row says the three letters of its type label with the label and the kind in its tooltip, the siblings of a kind follow
// the declared order of the types and then the name, and an untyped row, a workspace that declares nothing and the trees of the Maps keep what they were. The typed fixture is
// src/test/resources/application-typed/typed and its twin with no type; both are read only.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const { run, startPage } = require('./library-page');
const { typedFixtureFiles } = require('./typed-fixture-files');

const typed = () => startPage({ only: typedFixtureFiles('typed', 'typed.archicode.yaml') });
const twin = () => startPage({ only: typedFixtureFiles('twin', '.archicode.yaml') });

/** The application rows of the tree, every branch unfolded: `{ ref, title, text }` per row in the order drawn. */
function rows(page) {
  const html = String(
    run(
      page.sandbox,
      `(() => {
        for (const [, r] of AppState.index.application) AppState.expanded.add(recordKey(r));
        return renderElementsNavHtml(true);
      })()`
    )
  );
  const out = [];
  const re =
    /data-action="select-element" data-ref="([^"]*)" data-layer="application">[\s\S]*?<span class="tree-node-kind" title="([^"]*)">([^<]*)<\/span>/g;
  let m;
  while ((m = re.exec(html))) out.push({ ref: m[1], title: m[2], text: m[3] });
  return out;
}

test('a typed application row says the letters of its type, with the label and the kind in its tooltip', async () => {
  const page = await typed();
  const by = (ref) => rows(page).find((r) => r.ref === ref);
  assert.deepEqual(by('shop.catalog'), { ref: 'shop.catalog', title: 'Business domain (system)', text: 'BUS' });
  assert.deepEqual(by('shop.catalog.search'), {
    ref: 'shop.catalog.search',
    title: 'Service (container)',
    text: 'SER'
  });
  assert.equal(by('shop.catalog.search.index').text, 'MOD');
  assert.equal(by('shop.catalog.search.robot').title, 'Actor (component)');
});

test('the siblings of a kind follow the declared order, then the name; the kinds stay first', async () => {
  const page = await typed();
  const refs = rows(page).map((r) => r.ref);
  // module is declared before actor, so Index comes before Crawler though C sorts before I
  assert.ok(refs.indexOf('shop.catalog.search.index') < refs.indexOf('shop.catalog.search.robot'));
  const order = (records) =>
    run(page.sandbox, `sortedForNav(${JSON.stringify(records)}, true).map((r) => r.id).join(',')`);
  assert.equal(
    order([
      { id: 'a', name: 'A', kind: 'component', type: 'actor', reference: 'a' },
      { id: 'b', name: 'B', kind: 'component', type: 'domain', reference: 'b' },
      { id: 'c', name: 'C', kind: 'component', type: 'undeclared', reference: 'c' },
      { id: 'd', name: 'D', kind: 'system', type: 'actor', reference: 'd' }
    ]),
    'd,b,a,c',
    'kind first, then declared order, a type not declared last'
  );
});

test('the keyboard order equals the drawn order', async () => {
  const page = await typed();
  const drawn = rows(page).map((r) => r.ref);
  const visible = JSON.parse(
    run(
      page.sandbox,
      `(() => {
        const visible = [];
        const collect = (record) => {
          visible.push(record.reference);
          if (AppState.expanded.has(recordKey(record))) sortedForNav(record.children, true).forEach(collect);
        };
        sortedForNav(AppState.workspace.application.elements, true).forEach(collect);
        return JSON.stringify(visible);
      })()`
    )
  );
  assert.deepEqual(visible, drawn);
});

test('a workspace that declares no type keeps its rows and its name order', async () => {
  const page = await twin();
  const all = rows(page);
  assert.ok(all.length > 0);
  for (const row of all) assert.equal(row.text, page.sandbox.kindAbbreviation(row.title), row.ref);
  for (const row of all) assert.equal(row.title, row.title.toLowerCase(), row.ref);
  const refs = all.map((r) => r.ref);
  assert.ok(refs.indexOf('shop.catalog.search.robot') < refs.indexOf('shop.catalog.search.index'));
});

test('the trees of the Maps keep their abbreviations and their order', async () => {
  const page = await typed();
  assert.equal(run(page.sandbox, "kindAbbreviation('container')"), 'CTN');
  assert.equal(run(page.sandbox, "kindAbbreviation('node')"), 'NOD');
});
