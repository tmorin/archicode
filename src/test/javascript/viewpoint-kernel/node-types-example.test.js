'use strict';
// The example of the manual that declares node types (src/doc/examples/domain_node_types, its workspace file named node-types.archicode.yaml) opens whole in the
// editor, workspace file and manifests, with no problem and no warning; NodeTypesExampleTest loads the same folder by the command line.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createApp } = require('./harness');
const { memFolder } = require('./mem-folder');

const EXAMPLE = path.join(__dirname, '..', '..', '..', 'doc', 'examples', 'domain_node_types');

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

test('the whole example opens in the editor with no problem and no warning', async () => {
  const files = read(EXAMPLE, '', {});
  files['.archicode.yaml'] = files['node-types.archicode.yaml'];
  delete files['node-types.archicode.yaml'];
  const { sandbox, state } = await opened(files);
  assert.deepEqual(Object.keys(state.workspace.settings.nodeTypes).sort(), [
    'cluster',
    'datacentre',
    'domain',
    'module',
    'reader',
    'service',
    'vm'
  ]);
  const model = sandbox.layerModelOf('baseline', state.workspace.settings);
  assert.deepEqual(JSON.parse(JSON.stringify(model.problems || [])), []);
  assert.deepEqual(JSON.parse(JSON.stringify(model.warnings)), []);
  assert.equal(model.undrawable, false);
  for (const f of state.manifestFiles) assert.ok(!f.error, f.relPath);
});

test('the workspace file alone opens as the workspace of an empty folder', async () => {
  const { state } = await opened({
    '.archicode.yaml': fs.readFileSync(path.join(EXAMPLE, 'node-types.archicode.yaml'), 'utf8')
  });
  assert.equal(state.fatalError, null);
});
