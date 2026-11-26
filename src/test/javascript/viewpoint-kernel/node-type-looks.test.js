'use strict';
// The look of a type (its name, label, bracket and shape) in the editor: the page applies the rule the command line applies (`NodeTypes.lookOf`, the cases in
// node-type-look-cases.json, which NodeTypeLookCasesTest runs too), and tells a declared shape that is not one of the five words (T09 and T10 of node-type-cases.json are read by node-types.test.js).
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createApp } = require('./harness');
const { run, plain } = require('./library-page');

const DOCUMENT = JSON.parse(fs.readFileSync(path.join(__dirname, 'node-type-look-cases.json'), 'utf8'));
const SETTINGS = 'settings:\n  manifests:\n    paths: ["manifests/**"]\n';

/** The settings of a case as the page reads them (`nodeTypes`), through the page's own YAML reader. */
function settingsOf(sandbox, text) {
  const parsed = text.trim() === '' ? {} : plain(sandbox.parseYaml(SETTINGS + text)).settings;
  return { nodeTypes: parsed['node-types'] || {} };
}

for (const c of DOCUMENT.cases) {
  test(c.id + ': ' + c.what, () => {
    const sandbox = createApp({});
    const look = plain(
      run(sandbox, 'nodeTypeLookOf')(settingsOf(sandbox, c.settings), { kind: c.element.kind, type: c.element.type })
    );
    assert.deepEqual(look, c.look);
  });
}

test('the page lists the five words of the shapes the command line lists, and tells a shape that is none of them', () => {
  const sandbox = createApp({});
  assert.deepEqual(plain(run(sandbox, 'NODE_TYPE_SHAPES')), ['database', 'node', 'person', 'queue', 'rectangle']);
  const problems = (shape) =>
    plain(run(sandbox, 'nodeTypeShapeProblems')({ nodeTypes: { cluster: { label: 'C', shape } } }));
  assert.deepEqual(problems('Database'), []);
  assert.deepEqual(problems(undefined), []);
  assert.deepEqual(problems('cloud'), [
    'the shape `cloud` of the type `cluster` of `settings.node-types` is not one of `database`, `node`, `person`, `queue`, `rectangle`'
  ]);
});

test('the record of an element carries the type it writes, and null when it writes none', async () => {
  const { memFolder } = require('./mem-folder');
  const mem = memFolder({
    '.archicode.yaml': SETTINGS + '  node-types:\n    cluster:\n      label: Cluster\n',
    'manifests/prod.yaml':
      'header:\n  kind: archicode.morin.io/environment\n  version: "1"\ncontent:\n  id: prod\n  elements:\n    - kind: node\n      id: k8s\n      type: cluster\n    - kind: node\n      id: plain\n'
  });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(state.fatalError, null);
  const records = plain(
    run(
      sandbox,
      '[findElementRecord("prod.k8s", "technology"), findElementRecord("prod.plain", "technology")].map((r) => [r.kind, r.type])'
    )
  );
  assert.deepEqual(records, [
    ['node', 'cluster'],
    ['node', null]
  ]);
});
