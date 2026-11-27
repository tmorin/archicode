'use strict';
// The types of nodes (`settings.node-types`) and the `type` of an element, in the editor: the page tells the sentences the command line tells (`NodeTypes.java`, the cases in
// node-type-cases.json, which NodeTypeCasesTest runs too), keeps the block and the key when it saves, and refuses a key it does not know inside a type.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createApp } = require('./harness');
const { memFolder } = require('./mem-folder');

const DOCUMENT = JSON.parse(fs.readFileSync(path.join(__dirname, 'node-type-cases.json'), 'utf8'));
const SETTINGS = 'settings:\n  manifests:\n    paths: ["manifests/**"]\n';
const plain = (value) => JSON.parse(JSON.stringify(value));

async function opened(files) {
  const mem = memFolder(files);
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  await sandbox.loadViewpointKernel();
  assert.equal(state.fatalError, null, 'the folder opens: ' + state.fatalError);
  return { sandbox, state };
}

for (const c of DOCUMENT.cases) {
  test(c.id + ': ' + c.what, async () => {
    const { sandbox, state } = await opened(Object.assign({ '.archicode.yaml': SETTINGS + c.settings }, c.files));
    const model = sandbox.layerModelOf(c.plateau === null ? 'baseline' : c.plateau, state.workspace.settings);
    assert.deepEqual(plain(model.problems || []), c.editor.problems, 'the errors');
    assert.deepEqual(plain(model.warnings), c.editor.warnings, 'the warnings');
    // the command line tells the same sentences, whichever command it fails on
    for (const [command, lines] of Object.entries(c.cli)) {
      if (lines !== null)
        assert.deepEqual(lines, c.editor.problems, command + ': the page tells what the command line tells');
    }
    // the page draws what it can all the same, so that the mistake can be repaired
    assert.equal(model.undrawable, false);
  });
}

test('a type of settings.node-types is read as written, and a workspace with no block has none', async () => {
  const settings = '  node-types:\n    cluster:\n      label: Cluster\n      holds: [vm]\n';
  const { state } = await opened({ '.archicode.yaml': SETTINGS + settings });
  assert.deepEqual(plain(state.workspace.settings.nodeTypes), { cluster: { label: 'Cluster', holds: ['vm'] } });
  const none = await opened({ '.archicode.yaml': SETTINGS });
  assert.deepEqual(plain(none.state.workspace.settings.nodeTypes), {});
});

test('an unknown key inside a declared type is refused with the known keys', async () => {
  const settings = '  node-types:\n    cluster:\n      label: Cluster\n      colour: red\n';
  const mem = memFolder({ '.archicode.yaml': SETTINGS + settings });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.match(String(state.fatalError), /unknown key `colour`.*\(known: holds, label, layer, shape\)/);
});

test('a save keeps the block node-types and the type of a manifest', async () => {
  const manifest =
    'header:\n  kind: archicode.morin.io/system\n  version: "1"\ncontent:\n  id: shop\n  name: Shop\n  type: servce\n';
  const workspace =
    SETTINGS +
    '  node-types:\n    cluster:\n      label: Cluster\n      holds: [vm]\n    vm:\n      label: VM\n' +
    '  views:\n    path: out\n';
  const mem = memFolder({ '.archicode.yaml': workspace, 'manifests/shop.yaml': manifest });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(state.fatalError, null);
  // a change of another setting and of another field of the element: both files are written
  sandbox.commitSettingsEdit((settings) => {
    settings.views.path = 'views';
  });
  sandbox.commitElementEdit(
    'shop',
    (node) => {
      node.name = 'Shop 2';
    },
    'application'
  );
  await sandbox.saveAllChanges();
  const settings = plain(sandbox.parseYaml(mem.files.get('.archicode.yaml').text)).settings;
  assert.equal(settings.views.path, 'views');
  assert.deepEqual(settings['node-types'], { cluster: { label: 'Cluster', holds: ['vm'] }, vm: { label: 'VM' } });
  const element = plain(sandbox.parseYaml(mem.files.get('manifests/shop.yaml').text));
  assert.equal(element.content.name, 'Shop 2');
  assert.equal(element.content.type, 'servce');
});

// The sentence of a type that its holder does not hold, said for one element (`nodeTypeHeldProblem`): the one of the cases file, with its place removed when the element has no file.
const HELD = /^the type `(.+?)` of `(.+?)` \(in `(.+?)`\) cannot be held by `(.+?)` of type `(.+?)`, which holds/;

test('nodeTypeHeldProblem says the sentence of a case, with its place or without it', () => {
  const sandbox = createApp({});
  const settings = { nodeTypes: { cluster: { label: 'Cluster', holds: ['vm'] }, vm: { label: 'VM' } } };
  const holder = { kind: 'node', type: 'cluster' };
  const sentences = DOCUMENT.cases.flatMap((c) => c.editor.problems).filter((sentence) => HELD.test(sentence));
  assert.ok(sentences.length > 0, 'the cases file holds at least one such sentence');
  for (const sentence of sentences) {
    const [, type, reference, file, holderReference, holderType] = HELD.exec(sentence);
    const holderRecord = { kind: 'node', type: holderType };
    const holds = sentence.slice(sentence.indexOf(', which holds ') + ', which holds '.length).split(', ');
    const declared = { nodeTypes: { [holderType]: { holds: holds.map((name) => name.replace(/`/g, '')) } } };
    assert.equal(
      sandbox.nodeTypeHeldProblem(declared, holderReference, holderRecord, reference, type, file),
      sentence,
      'with its place'
    );
    assert.equal(
      sandbox.nodeTypeHeldProblem(declared, holderReference, holderRecord, reference, type, null),
      sentence.replace('(in `' + file + '`) ', ''),
      'without its place'
    );
  }
  assert.equal(sandbox.nodeTypeHeldProblem(settings, 'a', holder, 'a.b', 'vm', null), null, 'a held type says nothing');
  assert.match(
    sandbox.nodeTypeHeldProblem(settings, 'a', holder, 'a.b', 'x', ''),
    /^the type `x` of `a\.b` cannot be held by `a` of type `cluster`, which holds `vm`$/
  );
  assert.equal(sandbox.nodeTypeHeldProblem({}, 'a', holder, 'a.b', 'x', null), null, 'no type declared, nothing said');
  assert.equal(
    sandbox.nodeTypeHeldProblem(settings, 'a', { kind: 'node', type: 'vm' }, 'a.b', 'x', null),
    null,
    'no holds'
  );
});

test('typesHeldBy, declaredTypeRank and typeAbbreviation', () => {
  const sandbox = createApp({});
  const settings = {
    nodeTypes: { dc: { label: 'Datacentre' }, cluster: { label: 'Cluster', holds: ['vm', 'vm', 'x'] }, vm: {} }
  };
  assert.deepEqual(plain(sandbox.typesHeldBy(settings, { kind: 'node', type: 'cluster' })), ['vm', 'x']);
  assert.equal(sandbox.typesHeldBy(settings, { kind: 'node', type: 'dc' }), null);
  assert.equal(sandbox.typesHeldBy(settings, null), null);
  assert.equal(sandbox.declaredTypeRank(settings, { kind: 'node', type: 'dc' }), 0);
  assert.equal(sandbox.declaredTypeRank(settings, { kind: 'node', type: 'vm' }), 2);
  assert.equal(sandbox.declaredTypeRank(settings, { kind: 'node', type: 'other' }), 3);
  assert.equal(sandbox.declaredTypeRank({}, { kind: 'node', type: 'other' }), 0);
  assert.equal(sandbox.typeAbbreviation(sandbox.nodeTypeLookOf(settings, { kind: 'node', type: 'dc' })), 'DAT');
  assert.equal(sandbox.typeAbbreviation({ label: 'ab' }), 'AB');
});
