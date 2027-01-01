'use strict';
// The workspace `archicode import calm` writes from the sample src/test/resources/calm/kept.architecture.json: the folder expected/ beside it, which CalmImportTest holds
// to what the command writes. The `calm.` tags keep what CALM holds and ArchiCode has no place for, and the editor shows the tags of a relationship as one
// comma-separated field: a tag added there leaves every kept value as it was.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createApp } = require('./harness');
const { openLayered } = require('./layered-folders');
const { memFolder, filesOf, lineDiff } = require('./mem-folder');

const CALM = path.resolve(__dirname, '../../resources/calm');
/** The manifest of `web`, which holds the relationship to `api`. */
const HOLDER = 'manifests/application/web.yaml';

/** What a `calm.` tag keeps: a JSON text, `,` written `%2C` and `%` written `%25`. */
const kept = (text) => JSON.parse(text.replaceAll('%2C', ',').replaceAll('%25', '%'));

/** The tags of the relationship of `web`, as the editor holds them. */
const tagsOf = (sandbox) => JSON.parse(JSON.stringify(sandbox.locateContentNode('web').node.relationships[0].tags));

/** The text the browser shows in the tags field of that relationship, in the edit form of `web`. */
function tagsField(sandbox) {
  const html = sandbox.renderElementEditionFormHtml('web');
  return html
    .match(/class="rel-tags-input"[^>]*\svalue="([^"]*)"/)[1]
    .replaceAll('&quot;', '"')
    .replaceAll('&#39;', "'")
    .replaceAll('&lt;', '<')
    .replaceAll('&gt;', '>')
    .replaceAll('&amp;', '&');
}

/** The edit form of `web` applied, with `typed` in the tags field of its relationship and every other field as it was shown. */
function typeTags(sandbox, shown, typed) {
  const input = (value, initial) => ({ value, getAttribute: (n) => (n === 'data-initial' ? initial : null) });
  const inputs = {
    '.rel-destination-input': input('api'),
    '.rel-label-input': input('calls'),
    '.rel-qualifiers-input': input('', ''),
    '.rel-tags-input': input(typed, shown)
  };
  const row = {
    getAttribute: (n) => (n === 'data-index' ? '0' : null),
    querySelector: (selector) => inputs[selector] || null
  };
  const byId = {
    'edit-id-input': { value: 'web' },
    'edit-name-input': { value: 'Web site' },
    'edit-description-input': { value: 'Where the customer orders' }
  };
  const doc = sandbox.document;
  const { getElementById, querySelectorAll } = doc;
  doc.getElementById = (id) => byId[id] || getElementById.call(doc, id);
  doc.querySelectorAll = (selector) =>
    selector.includes('relationship-edit-row') ? [row] : querySelectorAll.call(doc, selector);
  try {
    assert.equal(sandbox.commitElementWithDraft('web', null), true);
  } finally {
    Object.assign(doc, { getElementById, querySelectorAll });
  }
}

test('a tag added to an imported relationship keeps every kept value', async () => {
  const files = filesOf(path.join(CALM, 'expected'));
  const { sandbox, state, mem } = await openLayered(createApp, memFolder, files, { check: true });
  for (const f of state.manifestFiles) assert.equal(f.error, null, f.relPath);

  // the editor reads what CALM holds, with the `,`, `%` and `=` that a comma-separated `k=v` field could cut
  const imported = tagsOf(sandbox);
  const [source] = JSON.parse(fs.readFileSync(path.join(CALM, 'kept.architecture.json'), 'utf8')).relationships;
  for (const text of [source.protocol, source.metadata.sla])
    for (const sign of [',', '=']) assert.ok(text.includes(sign), `the sample holds ${sign} in ${text}`);
  assert.ok(source.metadata.sla.includes('%'));
  assert.equal(kept(imported['calm.protocol']), source.protocol);
  assert.deepEqual(kept(imported['calm.metadata']), source.metadata);

  const shown = tagsField(sandbox);
  typeTags(sandbox, shown, shown + ', note=added');
  await sandbox.saveAllChanges();

  assert.deepEqual(mem.writes, [HOLDER]);
  const saved = mem.files.get(HOLDER).text;
  assert.deepEqual(lineDiff(files[HOLDER], saved), { removed: [], added: ['        note: "added"'] });
  // the saved folder, read afresh, holds every value as the import wrote it
  const reread = await openLayered(createApp, memFolder, { ...files, [HOLDER]: saved }, { check: true });
  assert.deepEqual(tagsOf(reread.sandbox), { ...imported, note: 'added' });
});
