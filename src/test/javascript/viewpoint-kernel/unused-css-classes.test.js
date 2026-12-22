'use strict';
// A class the stylesheet styles but no source names is dead weight in the page: this test lists the class names of `style.css` that no other file of
// `src/main/editor` names (a whole word), and requires the list to be empty. A class a source builds by concatenation is kept through its prefix below.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { rulesOf } = require('./stylesheet');

const ROOT = path.join(__dirname, '..', '..', '..', 'main', 'editor');

/** The prefixes a source concatenates with a value, and where; a class that starts with one is named by that source. */
const BUILT_PREFIXES = {
  'dg-shape-': 'presentation/diagram-layout.js: the declared shape of a leaf box',
  'matrix-': 'presentation/plateau-matrix-page.js: the state of a cell',
  'map-chip-': 'presentation/diagram-page.js: pin or hidden chip'
};

const filesUnder = (dir) =>
  fs
    .readdirSync(dir, { withFileTypes: true })
    .flatMap((entry) => (entry.isDirectory() ? filesUnder(path.join(dir, entry.name)) : [path.join(dir, entry.name)]));

function classesOfStylesheet() {
  const css = fs.readFileSync(path.join(ROOT, 'style.css'), 'utf8').replace(/\/\*[\s\S]*?\*\//g, '');
  const names = new Set();
  for (const rule of rulesOf(css)) {
    if (rule.atRule || rule.at.some((one) => /keyframes/.test(one))) continue;
    for (const found of rule.selector.matchAll(/\.(-?[_a-zA-Z][\w-]*)/g)) names.add(found[1]);
  }
  return names;
}

test('every class of the stylesheet is named by a source of the editor, or built from a listed prefix', () => {
  const sources = filesUnder(ROOT)
    .filter((file) => path.basename(file) !== 'style.css')
    .map((file) => fs.readFileSync(file, 'utf8'))
    .join('\n');
  const escape = (name) => name.replace(/-/g, '\\-');
  const unused = [...classesOfStylesheet()].filter(
    (name) =>
      !new RegExp('(^|[^\\w-])' + escape(name) + '(?![\\w-])').test(sources) &&
      !Object.keys(BUILT_PREFIXES).some((prefix) => name.startsWith(prefix) && sources.includes(prefix))
  );
  assert.deepEqual(unused, [], 'classes of style.css that no source names: remove their rules');
});

test('the prefixes of the list are still built by a source', () => {
  const sources = filesUnder(ROOT)
    .filter((file) => path.basename(file) !== 'style.css')
    .map((file) => fs.readFileSync(file, 'utf8'))
    .join('\n');
  for (const prefix of Object.keys(BUILT_PREFIXES)) assert.ok(sources.includes(prefix), prefix + ' is no longer built');
});
