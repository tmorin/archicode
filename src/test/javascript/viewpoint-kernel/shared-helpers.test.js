'use strict';
// The helpers of the support modules that no other test covers: the kernel loader, the line diff, the readers of a folder of the disk and the options of `openLayered`.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { createApp, makeDirHandle, FIXTURE } = require('./harness');
const { loadEmbeddedKernel } = require('./kernel-wasm');
const { memFolder, walk, filesOf, lineDiff } = require('./mem-folder');
const { openLayered } = require('./layered-folders');

function temporaryFolder(t) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'shared-helpers-'));
  t.after(() => fs.rmSync(dir, { recursive: true, force: true }));
  for (const [file, text] of Object.entries({
    '.archicode.yaml': 'ws\n',
    'other.yaml': 'other\n',
    'manifests/a.yaml': 'a\n',
    'manifests/views/v.yaml': 'v\n',
    'views-x/w.yaml': 'w\n'
  })) {
    fs.mkdirSync(path.dirname(path.join(dir, file)), { recursive: true });
    fs.writeFileSync(path.join(dir, file), text);
  }
  return dir;
}

test('loadEmbeddedKernel returns the entries of the kernel: compute, compare and the protocol itself', async () => {
  const kernel = await loadEmbeddedKernel();
  assert.ok(kernel.bytes.length > 0);
  for (const name of ['alloc', 'dealloc', 'compute', 'compare', 'result_ptr', 'memory'])
    assert.ok(name in kernel.exports, name);
  const answer = kernel.compute({ elements: [], relationships: [] });
  assert.equal(typeof answer, 'object');
  assert.equal(typeof kernel.rawCompute({ elements: [], relationships: [] }), 'string');
  assert.deepEqual(kernel.json('compute', Buffer.from('{"elements":[],"relationships":[]}')), answer);
  assert.equal(typeof kernel.call('compare', '{}'), 'string');
});

test('lineDiff answers the lines that went and the lines that came, in order', () => {
  assert.deepEqual(lineDiff('a\nb\nc', 'a\nB\nc\nd'), { removed: ['b'], added: ['B', 'd'] });
  assert.deepEqual(lineDiff('same\ntext', 'same\ntext'), { removed: [], added: [] });
});

test('walk reads the files below a folder by path, in the order of the names, and leaves out the folders skip names', (t) => {
  const dir = temporaryFolder(t);
  assert.deepEqual(Object.keys(walk(dir, dir, {})), [
    '.archicode.yaml',
    'manifests/a.yaml',
    'manifests/views/v.yaml',
    'other.yaml',
    'views-x/w.yaml'
  ]);
  const out = { kept: 'yes' };
  assert.equal(
    walk(dir, dir, out, (name) => name.startsWith('views')),
    out
  );
  assert.deepEqual(Object.keys(out), ['kept', '.archicode.yaml', 'manifests/a.yaml', 'other.yaml']);
  assert.equal(out['manifests/a.yaml'], 'a\n');
});

test('filesOf reads a folder whole, or a fixture: its workspace file as .archicode.yaml and its manifests', (t) => {
  const dir = temporaryFolder(t);
  assert.deepEqual(Object.keys(filesOf(dir)).length, 5);
  assert.deepEqual(Object.keys(filesOf(dir, null, { skip: (name) => name === 'views-x' })).length, 4);
  assert.deepEqual(filesOf(dir, 'other.yaml'), {
    '.archicode.yaml': 'other\n',
    'manifests/a.yaml': 'a\n',
    'manifests/views/v.yaml': 'v\n'
  });
  assert.deepEqual(Object.keys(filesOf(dir, 'other.yaml', { skip: (name) => name === 'views' })), [
    '.archicode.yaml',
    'manifests/a.yaml'
  ]);
});

test('openLayered opens a memory folder, or a directory handle with a name, and checks the load when asked', async () => {
  const viaFiles = await openLayered(createApp, memFolder, filesOf(FIXTURE, '.archicode.yaml'), { check: true });
  assert.equal(viaFiles.state.fatalError, null);
  assert.equal(viaFiles.state.folder.name, 'ws');
  assert.ok(viaFiles.mem.files.has('.archicode.yaml'));
  const handle = makeDirHandle(FIXTURE);
  const viaHandle = await openLayered(createApp, memFolder, null, { handle, name: 'fixture', check: true });
  assert.equal(viaHandle.mem, null);
  assert.equal(viaHandle.state.folder.name, 'fixture');
  assert.equal(viaHandle.state.folder.handle, handle);
});
