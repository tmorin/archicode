'use strict';
// The fixture that declares node types (src/test/resources/node-types) opens in the editor with no problem and no warning; NodeTypesFixtureTest loads the same folder by the command line.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createApp } = require('./harness');
const { memFolder } = require('./mem-folder');

const FIXTURE = path.join(__dirname, '..', '..', 'resources', 'node-types');

function read(dir, prefix, into) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (entry.isDirectory()) read(path.join(dir, entry.name), prefix + entry.name + '/', into);
    else into[prefix + entry.name] = fs.readFileSync(path.join(dir, entry.name), 'utf8');
  }
  return into;
}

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

function asWorkspace() {
  const files = read(FIXTURE, '', {});
  files['.archicode.yaml'] = files['node-types.archicode.yaml'];
  delete files['node-types.archicode.yaml'];
  return files;
}

test('the fixture opens in the editor with no problem and no warning', async () => {
  const { sandbox, state } = await opened(asWorkspace());
  assert.deepEqual(Object.keys(state.workspace.settings.nodeTypes).sort(), ['cluster', 'datacentre', 'vm']);
  const model = sandbox.layerModelOf('baseline', state.workspace.settings);
  assert.deepEqual(JSON.parse(JSON.stringify(model.problems || [])), []);
  assert.deepEqual(JSON.parse(JSON.stringify(model.warnings)), []);
  assert.equal(model.undrawable, false);
});

test('a node held by a type that does not hold it is the one sentence the command line tells', async () => {
  const files = asWorkspace();
  files['manifests/prod.yaml'] += '            - kind: node\n              id: box\n              type: datacentre\n';
  const { sandbox, state } = await opened(files);
  const model = sandbox.layerModelOf('baseline', state.workspace.settings);
  assert.deepEqual(JSON.parse(JSON.stringify(model.problems || [])), [
    'the type `datacentre` of `prod.dc1.c1.box` (in `manifests/prod.yaml`) cannot be held by `prod.dc1.c1` of type `cluster`, which holds `vm`'
  ]);
});
