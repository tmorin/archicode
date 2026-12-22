'use strict';
// The synthetic workspaces of the bench (scripts/bench-workspace.mjs): the editor loads each with no problem and exactly N elements, and the
// same N gives the same bytes.
// Run with: node --test src/test/javascript/bench-workspace.test.js
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { createApp, makeDirHandle } = require('./viewpoint-kernel/harness');

const generator = import('../../../scripts/bench-workspace.mjs');

function temporaryFolder(t) {
  const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'archicode-bench-'));
  t.after(() => fs.rmSync(folder, { recursive: true, force: true }));
  return folder;
}

function entriesOf(folder) {
  return fs
    .readdirSync(folder, { recursive: true, withFileTypes: true })
    .filter((entry) => entry.isFile())
    .map((entry) => path.join(entry.parentPath, entry.name))
    .sort()
    .map((file) => [path.relative(folder, file), fs.readFileSync(file)]);
}

for (const count of [111, 221, 441]) {
  test(`the editor loads the workspace of ${count} elements with no problem`, async (t) => {
    const { writeWorkspace } = await generator;
    const folder = temporaryFolder(t);
    writeWorkspace(folder, count);
    const error = t.mock.method(console, 'error', () => {});
    const warn = t.mock.method(console, 'warn', () => {});
    const sandbox = createApp();
    const state = sandbox.__state();
    const handle = makeDirHandle(folder);
    state.folder = { handle, name: 'bench' };
    state.permissionState = 'granted';
    await sandbox.loadWorkspace(handle);
    await sandbox.loadViewpointKernel();

    assert.ok(!state.fatalError, state.fatalError);
    assert.deepEqual([...(state.layerProblems || [])], []);
    assert.deepEqual(
      [...state.manifestFiles].filter((file) => file.error).map((file) => file.error),
      []
    );
    assert.deepEqual([...state.duplicateReferences], []);
    assert.deepEqual([...state.unreadManifestFiles], []);
    assert.equal(state.index.application.size, count);
    assert.equal(state.index.technology.size, 0);
    const relationships = [...state.index.application.values()].flatMap((record) => [...record.relationships]);
    assert.equal(relationships.length, ((count - 1) / 11) * 8 * 2);
    assert.ok(relationships.every((relationship) => relationship.resolved));
    assert.equal(error.mock.callCount(), 0, 'the console received an error');
    assert.equal(warn.mock.callCount(), 0, 'the console received a warning');
  });

  test(`the workspace of ${count} elements is the same bytes each time`, async (t) => {
    const { writeWorkspace } = await generator;
    const first = temporaryFolder(t);
    const second = temporaryFolder(t);
    writeWorkspace(first, count);
    writeWorkspace(second, count);
    assert.deepEqual(entriesOf(first), entriesOf(second));
  });
}

test('a number of elements that is not 1 + 11k is refused', async (t) => {
  const { writeWorkspace } = await generator;
  for (const count of [1, 101]) assert.throws(() => writeWorkspace(temporaryFolder(t), count), /1 \+ 11k/);
});
