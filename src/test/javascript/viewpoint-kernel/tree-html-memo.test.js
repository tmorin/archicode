'use strict';
// The HTML of the left tree of Elements and of the Map scope is built once per state and reused until an input changes (`treeHtmlMemo`). The guard replays a sequence of
// inputs (select, fold, an edit, a save, a facet, a comparison, a plateau change, a pin, a drawing) with the memo off and on and requires the same bytes at every step; the
// second part counts the row builds of a repeated render (none) and of a render after an input changed (some). The Brightcart is the layered example of the repository.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const path = require('node:path');
const { createApp, run } = require('./harness');
const { memFolder, walk } = require('./mem-folder');
const { openLayered, chooseOnBand } = require('./layered-folders');

const LAYERED = path.resolve(__dirname, '../../resources/brightcart/layered');
const FILES = walk(LAYERED, LAYERED, {});

async function openBrightcart() {
  const { sandbox } = await openLayered(createApp, memFolder, Object.assign({}, FILES), { check: true });
  sandbox.render = () => {
    sandbox.syncHashFromState();
  };
  run(
    sandbox,
    `
    globalThis.__rows = 0;
    { const one = renderTreeNodeHtml; renderTreeNodeHtml = function (...a) { __rows++; return one.apply(this, a); }; }
    { const two = renderMapScopeNodeHtml; renderMapScopeNodeHtml = function (...a) { __rows++; return two.apply(this, a); }; }
  `
  );
  return sandbox;
}

const rows = (sandbox) => run(sandbox, '__rows');
const both = (sandbox) => run(sandbox, 'renderElementsNavHtml(true)'); // one entry per builder: a second call with another showAddButton would replace it

/** The two trees as they are written now, built with the memo (`on`) or without. */
function trees(sandbox, off, tabStop) {
  run(sandbox, 'treeMemoOff = ' + off + '; navActiveKey = ' + JSON.stringify(tabStop));
  try {
    return [
      both(sandbox),
      run(sandbox, 'currentPerspective = "applications"; renderMapScopeHtml()'),
      run(sandbox, 'currentPerspective = "environments"; renderMapScopeHtml()')
    ];
  } finally {
    // the pages are drawn one after the other: the next step starts from the tab stop the person had, not the one the last tree gave itself
    run(sandbox, 'treeMemoOff = false; currentPerspective = "elements"; navActiveKey = ' + JSON.stringify(tabStop));
  }
}

function sameBytes(sandbox, label) {
  const tabStop = run(sandbox, 'navActiveKey'); // each tree moves the tab stop to a row it has, so both passes start from the same one
  const off = trees(sandbox, true, tabStop);
  const on = trees(sandbox, false, tabStop);
  assert.deepEqual(on, off, label + ': the memo gives the bytes of a build with none');
  return on;
}

function firstReference(sandbox) {
  return run(sandbox, 'AppState.workspace.application.elements[0].reference');
}

test('the memo gives the bytes of a build with no memo at every step of a replayed sequence', async () => {
  const sandbox = await openBrightcart();
  const ref = firstReference(sandbox);
  const steps = [
    ['opened', () => {}],
    [
      'a selection',
      () => run(sandbox, `AppState.selection = { kind: 'element', key: ${JSON.stringify(ref)}, mode: 'view' }`)
    ],
    ['an unfold', () => run(sandbox, `AppState.expanded.add(nodeKey(${JSON.stringify(ref)}, 'application'))`)],
    ['a fold', () => run(sandbox, `AppState.expanded.delete(nodeKey(${JSON.stringify(ref)}, 'application'))`)],
    [
      'unfold all',
      () =>
        run(
          sandbox,
          `AppState.index.application.forEach((r) => AppState.expanded.add(nodeKey(r.reference, 'application')))`
        )
    ],
    ['a branch folded', () => run(sandbox, 'treeExpandedEnvironments = false')],
    ['the branch unfolded', () => run(sandbox, 'treeExpandedEnvironments = true')],
    ['the tab stop moved', () => run(sandbox, 'navActiveKey = null')],
    [
      'a facet on, then a diagram shown',
      () =>
        run(
          sandbox,
          `AppState.workspace.settings.facets.customs = [{ name: 'quiet', actions: [] }]; diagramFacet = 'quiet'; currentPerspective = 'applications'`
        )
    ],
    ['the facet off', () => run(sandbox, 'diagramFacet = null; currentPerspective = "elements"')],
    [
      'an edit',
      () => {
        run(sandbox, `AppState.index.application.get(${JSON.stringify(ref)}).name = 'Renamed here'; modelsChanged()`);
      }
    ],
    [
      'an unsaved element',
      () => run(sandbox, `AppState.dirtyReferences.add(nodeKey(${JSON.stringify(ref)}, 'application'))`)
    ],
    ['a save, which clears it with no modelsChanged', () => run(sandbox, 'AppState.dirtyReferences.clear()')],
    ['a comparison', () => chooseOnBand(sandbox, 'compare', 'past')],
    ['the comparison stopped', () => chooseOnBand(sandbox, 'compare', '')],
    ['a plateau change', () => chooseOnBand(sandbox, 'plateau', run(sandbox, 'AppState.plateauTree.ids[1]'))],
    ['a pin', () => run(sandbox, `mapPinned = [${JSON.stringify(ref)}]`)],
    ['a hidden element', () => run(sandbox, `mapPinned = []; mapHidden = [${JSON.stringify(ref)}]`)],
    ['a drawing shown', () => run(sandbox, 'diagramScene = { viewKey: "map|x", boxes: {}, expandable: [] }')],
    ['the styles changed', () => run(sandbox, 'AppState.workspace.styles = { "by-tags": { x: { fill: "#fff" } } }')],
    ['the node types changed', () => run(sandbox, 'AppState.workspace.settings.nodeTypes = { box: { label: "Box" } }')],
    [
      'a duplicate reference told',
      () => run(sandbox, 'AppState.duplicateReferences = [{ layer: "application", message: "`a` twice", sources: [] }]')
    ],
    ['an unread manifest', () => run(sandbox, 'AppState.unreadManifestFiles = ["a.toml"]')]
  ];
  let previous = null;
  let changes = 0;
  for (const [label, step] of steps) {
    step();
    const on = sameBytes(sandbox, label);
    if (previous && JSON.stringify(previous) !== JSON.stringify(on)) changes++;
    previous = on;
  }
  assert.ok(changes >= 10, 'the sequence changed the trees often enough to mean something: ' + changes);
});

test('a repeated render builds no row and a render after an input changed builds some', async () => {
  const sandbox = await openBrightcart();
  const ref = firstReference(sandbox);
  // the pages one after the other as a person meets them: Elements, then Applications (the tab stop stays on a row both have)
  const settle = () => {
    run(
      sandbox,
      'currentPerspective = "elements"; renderElementsNavHtml(true); currentPerspective = "applications"; renderMapScopeHtml(); currentPerspective = "elements"'
    );
  };
  const changed = [
    [
      'a selection',
      () => run(sandbox, `AppState.selection = { kind: 'element', key: ${JSON.stringify(ref)}, mode: 'view' }`)
    ],
    ['an unfold', () => run(sandbox, `AppState.expanded.add(nodeKey(${JSON.stringify(ref)}, 'application'))`)],
    ['an edit', () => run(sandbox, 'modelsChanged()')],
    [
      'a dirty element',
      () => run(sandbox, `AppState.dirtyReferences.add(nodeKey(${JSON.stringify(ref)}, 'application'))`)
    ],
    ['a pin', () => run(sandbox, `mapPinned = [${JSON.stringify(ref)}]`)],
    ['a drawing', () => run(sandbox, 'diagramScene = { viewKey: "map|y", boxes: {}, expandable: [] }')]
  ];
  settle();
  const before = rows(sandbox);
  assert.ok(before > 0, 'the first render built rows');
  settle();
  assert.equal(rows(sandbox), before, 'a repeated render built no row');
  for (const [label, step] of changed) {
    step();
    const at = rows(sandbox);
    settle();
    assert.ok(rows(sandbox) > at, label + ': the render after it built rows');
    const done = rows(sandbox);
    settle();
    assert.equal(rows(sandbox), done, label + ': and the next one none');
  }
});

test('showAddButton is part of the key', async () => {
  const sandbox = await openBrightcart();
  const withAdd = run(sandbox, 'renderElementsNavHtml(true)');
  const without = run(sandbox, 'renderElementsNavHtml(false)');
  assert.notEqual(without, withAdd);
  assert.equal(run(sandbox, 'renderElementsNavHtml(true)'), withAdd);
});

test('models replaced with no modelsChanged are not shown stale', async () => {
  const sandbox = await openBrightcart();
  trees(sandbox, false);
  run(
    sandbox,
    'AppState.index = { application: new Map(AppState.index.application), technology: new Map(AppState.index.technology) }'
  );
  const at = rows(sandbox);
  sameBytes(sandbox, 'a new index');
  assert.ok(rows(sandbox) > at);
});
