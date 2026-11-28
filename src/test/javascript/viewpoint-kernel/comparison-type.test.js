'use strict';
// A retyping is a change of the comparison (the nature `kind`, said as `type`): the elements the editor sends to the kernel carry the `type` an element writes, and only then,
// so that the input of a workspace with no type is what it was. The command line says the same (`PlateauComparerTest`, `compare_tests.rs`).
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const { createApp } = require('./harness');
const { memFolder } = require('./mem-folder');

const manifest = (type) =>
  'header:\n  kind: "archicode.morin.io/system"\n  version: "1"\ncontent:\n  id: "shop"\n  name: "Shop"\n' +
  (type ? '  type: "' + type + '"\n' : '');

async function elementsOf(type) {
  const mem = memFolder({
    '.archicode.yaml': 'settings:\n  views:\n    path: out\n',
    'manifests/app.shop.yaml': manifest(type)
  });
  const sandbox = createApp();
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(state.fatalError, null);
  const kernel = await sandbox.loadViewpointKernel();
  return {
    kernel,
    elements: JSON.parse(JSON.stringify(sandbox.toKernelElements(state.index.application, true).elements))
  };
}

const input = (base, target) => ({
  base: { application: base, technology: [] },
  target: { application: target, technology: [] },
  on_one_chain: true
});

test('the elements sent to the kernel carry the type an element writes, and none when it writes none', async () => {
  const typed = await elementsOf('vm');
  assert.equal(typed.elements[0].type, 'vm');
  const plain = await elementsOf(null);
  assert.equal('type' in plain.elements[0], false);
});

test('a retyping is a change of the nature kind, said as type; the same type is no change', async () => {
  const vm = await elementsOf('vm');
  const cluster = await elementsOf('cluster');
  const out = JSON.parse(JSON.stringify(vm.kernel.compare(input(vm.elements, cluster.elements))));
  assert.equal(out.error, undefined);
  const row = out.changes.find((c) => c.reference === 'shop');
  assert.deepEqual(row.natures, ['kind']);
  assert.deepEqual(row.before, { type: 'vm' });
  assert.deepEqual(row.after, { type: 'cluster' });
  const same = JSON.parse(JSON.stringify(vm.kernel.compare(input(vm.elements, vm.elements))));
  assert.equal(same.changes.length, 0);
});
