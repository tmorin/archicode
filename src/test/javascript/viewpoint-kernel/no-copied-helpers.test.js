'use strict';
// The helpers the tests share live once, in a support module: a test file that defines one of these names at the top level is a copy. A function of another name is not caught,
// so a function that does something else under one of these names is renamed to say what it does.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const ROOT = path.resolve(__dirname, '..');
const NAMES = ['open', 'fakeLayout', 'walk', 'filesOf', 'click', 'lineDiff', 'loadEmbeddedKernel'];

/** The support modules, which define their helper once: file (from `src/test/javascript`) -> the names it may define. */
const HOMES = {
  'viewpoint-kernel/kernel-wasm.js': ['loadEmbeddedKernel'],
  'viewpoint-kernel/mem-folder.js': ['walk', 'filesOf', 'lineDiff'],
  'viewpoint-kernel/library-page.js': ['fakeLayout', 'click']
};

/** The test files that may still define a name, file -> the names: none, each such file would be named here with its reason. */
const NOT_MIGRATED = {};

/** The names of NAMES that `text` defines at the top level (column 0), as `function`, `async function`, `const` or `let`. */
function definitionsIn(text) {
  const found = [];
  for (const name of NAMES) {
    const pattern = new RegExp(`^(?:(?:async\\s+)?function\\s*\\*?\\s*|(?:const|let|var)\\s+)${name}\\b`, 'm');
    if (pattern.test(text)) found.push(name);
  }
  return found;
}

/** Every `.js` file below `dir`, as a path from `ROOT`. */
function sourcesOf(dir) {
  const out = [];
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, entry.name);
    if (entry.isDirectory()) out.push(...sourcesOf(p));
    else if (entry.name.endsWith('.js')) out.push(path.relative(ROOT, p).split(path.sep).join('/'));
  }
  return out.sort();
}

/** file -> the names it defines that it should not, for the given texts. */
function copiesIn(texts, homes) {
  const out = {};
  for (const [file, text] of Object.entries(texts)) {
    const own = (homes[file] || []).concat(file === 'viewpoint-kernel/no-copied-helpers.test.js' ? NAMES : []);
    const names = definitionsIn(text).filter((name) => !own.includes(name));
    if (names.length) out[file] = names;
  }
  return out;
}

test('the guard finds a definition of each name, and only a definition', () => {
  assert.deepEqual(definitionsIn('function open(a) {}\nasync function filesOf() {}\nconst walk = () => 1;'), [
    'open',
    'walk',
    'filesOf'
  ]);
  assert.deepEqual(definitionsIn('let click = null;\nfunction* lineDiff() {}'), ['click', 'lineDiff']);
  assert.deepEqual(definitionsIn('const kernel = await loadEmbeddedKernel();\nopen(x);\n  const walk = (a) => a;'), []);
  assert.deepEqual(definitionsIn('function openLayered() {}\nconst fakeLayouts = 1;'), []);
  assert.deepEqual(definitionsIn('const text = `\nfunction textsOf() {}`;'), []);
});

test('a support module may define its own helpers and no other, and a copy is reported with its file and name', () => {
  const homes = { 'a/home.js': ['walk'] };
  const texts = {
    'a/home.js': 'function walk() {}',
    'a/copy.test.js': 'function walk() {}\nconst click = 1;',
    'a/ok.test.js': ''
  };
  assert.deepEqual(copiesIn(texts, homes), { 'a/copy.test.js': ['walk', 'click'] });
  assert.deepEqual(copiesIn({ 'a/home.js': 'function open() {}' }, homes), { 'a/home.js': ['open'] });
});

test('no test file defines a helper of the support modules, but the files of the list of those not migrated yet', () => {
  const texts = {};
  for (const file of sourcesOf(ROOT)) texts[file] = fs.readFileSync(path.join(ROOT, file), 'utf8');
  const copies = copiesIn(texts, HOMES);
  const unexpected = {};
  for (const [file, names] of Object.entries(copies)) {
    const left = names.filter((name) => !(NOT_MIGRATED[file] || []).includes(name));
    if (left.length) unexpected[file] = left;
  }
  assert.deepEqual(
    unexpected,
    {},
    'a copy of a shared helper: import it from the support module (or rename the function)'
  );
  const stale = Object.entries(NOT_MIGRATED).filter(([file, names]) =>
    names.some((name) => !(copies[file] || []).includes(name))
  );
  assert.deepEqual(stale, [], 'listed as not migrated and no longer a copy: take it off the list');
});

test('each home defines what it is the home of', () => {
  for (const [file, names] of Object.entries(HOMES)) {
    const found = definitionsIn(fs.readFileSync(path.join(ROOT, file), 'utf8'));
    for (const name of names) assert.ok(found.includes(name), `${file} defines ${name}`);
  }
});
