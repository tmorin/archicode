'use strict';
// The editor reads a manifest and .archicode.yaml as the command line does (run 0072, issues #75 and #76): the same keys, the same kinds, the same
// shapes, in the same order, and the same sentence. The cases that both tools run are in src/test/resources/brightcart/negative-cases.json
// (BrightcartNegativeCasesTest.java and brightcart-negative.test.js read it); this file holds what is the editor's alone: the order of its checks,
// the kinds it accepts, the table it reads with, and the forms it must go on accepting because the command line does.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const vm = require('node:vm');
const { createApp } = require('./harness');
const { memFolder } = require('./mem-folder');

const app = createApp({});
const HEADER = 'header:\n  kind: "archicode.morin.io/system"\n  version: "1"\n';
const manifest = (content, header = HEADER) => header + 'content:\n' + content;
const errorOf = (text) => app.parseManifestText(text).error;
const KNOWN_KINDS =
  'archicode.morin.io/component, archicode.morin.io/container, archicode.morin.io/environment, archicode.morin.io/node, archicode.morin.io/person, archicode.morin.io/plateau, ' +
  'archicode.morin.io/solution, archicode.morin.io/story, archicode.morin.io/system, archicode.morin.io/view';

test('an unknown header.kind gives one sentence, with the value and the kinds there are (#76)', () => {
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: "archicode.morin.io/persn"\n  version: "1"\n')),
    'unrecognized `header.kind` "archicode.morin.io/persn" (known: ' + KNOWN_KINDS + ')'
  );
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: system\n  version: "1"\n')),
    'unrecognized `header.kind` "system" (known: ' + KNOWN_KINDS + ')',
    'the prefix is required, as the command line requires it'
  );
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: ""\n  version: "1"\n')),
    'unrecognized `header.kind` "" (known: ' + KNOWN_KINDS + ')'
  );
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: [a]\n  version: "1"\n')),
    'the value has the wrong shape (found an array) at `header.kind`'
  );
});

test('a kind is read in any case and with spaces around it, as the command line reads it', async () => {
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: "  ARCHICODE.Morin.IO/System "\n  version: "1"\n')),
    null
  );
  const mem = memFolder({
    '.archicode.yaml': 'settings:\n  manifests:\n    paths: [m]\n',
    'm/a.yaml': manifest('  id: s\n  name: S\n', 'header:\n  kind: "ARCHICODE.MORIN.IO/SYSTEM"\n  version: "1"\n')
  });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(state.manifestFiles[0].error, null);
  assert.deepEqual(Array.from(state.index.application.keys()), ['s']);
});

test('the checks come in the order the command line meets them: the file from the top, an object finished before the key it lacks is told (#77)', () => {
  const kind = (value) => '  kind: "archicode.morin.io/' + value + '"\n';
  // the kind and the plateau key are read like any other: the version that is missing is told at the end of the header
  assert.equal(errorOf('header:\n' + kind('plateau') + 'content:\n  id: s\n'), 'Missing header.version');
  assert.equal(errorOf('header:\n' + kind('system') + '  plateau: x\ncontent:\n  id: s\n'), 'Missing header.version');
  // an unknown key of the header comes before the version it lacks, a missing key after the keys that are there
  assert.equal(
    errorOf('header:\n' + kind('system') + '  foo: 1\ncontent:\n  id: s\n'),
    'unknown key `foo` (known: kind, parent, plateau, version) at `header.foo`'
  );
  assert.equal(errorOf('header:\n' + kind('system') + 'content:\n  id: s\n'), 'Missing header.version');
  // the content is read after the header, whichever comes first in the file, but a content of the wrong shape is met where it stands
  assert.equal(
    errorOf('content:\n  id: s\n  foo: 1\nheader:\n  kind: "archicode.morin.io/persn"\n  version: "1"\n'),
    'unrecognized `header.kind` "archicode.morin.io/persn" (known: ' + KNOWN_KINDS + ')'
  );
  assert.equal(
    errorOf('content: x\nheader:\n  foo: 1\n'),
    'the value has the wrong shape (found a string) at `content`'
  );
  assert.equal(
    errorOf('header:\n  foo: 1\ncontent: x\n'),
    'unknown key `foo` (known: kind, parent, plateau, version) at `header.foo`'
  );
  assert.equal(errorOf('content:\n  id: s\n  foo: 1\n'), 'Missing header.kind');
  // inside the content: the keys in the order of the file, then what an object lacks, an element finished before the next one starts
  assert.equal(
    errorOf(manifest('  foo: 1\n')),
    'unknown key `foo` (known: description, elements, id, name, qualifiers, relationships, replaces, tags, type) at `foo`',
    'an unknown key comes before the id that is missing'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: container\n      name: a\n    - kind: zzz\n')),
    'Missing content.elements[0].id'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - foo: 1\n      kind: container\n      id: a\n')),
    'unknown key `foo` (known: description, elements, id, name, qualifiers, relationships, replaces, tags, type) at `elements[0].foo`'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - foo: 1\n      id: a\n')),
    'missing `kind` (known: container) at `elements[0]`',
    'the kind of an element is met before its keys, wherever it is written'
  );
});

test('a nested element says its kind is missing, not that it is unknown (#77)', () => {
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - id: c\n')),
    'missing `kind` (known: container) at `elements[0]`'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: [a]\n      id: c\n')),
    'missing `kind` (known: container) at `elements[0]`'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: component\n      id: c\n')),
    'unknown kind `component` (known: container) at `elements[0]`',
    'the kinds depend on the parent'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: Container\n      id: c\n')),
    'unknown kind `Container` (known: container) at `elements[0]`',
    'a nested kind is case sensitive'
  );
});

test('the keys each kind takes are the keys of its class: a person takes no elements, an environment takes uses, a node takes applications', () => {
  const person = (extra) =>
    manifest('  id: p\n' + extra, 'header:\n  kind: "archicode.morin.io/person"\n  version: "1"\n');
  assert.match(
    errorOf(person('  elements: []\n')),
    /^unknown key `elements` \(known: description, id, name, qualifiers, relationships, replaces, tags, type\) at `elements`$/
  );
  const environment = (extra) =>
    manifest('  id: e\n' + extra, 'header:\n  kind: "archicode.morin.io/environment"\n  version: "1"\n');
  assert.equal(errorOf(environment('  uses: [a]\n')), null);
  assert.equal(errorOf(environment('  uses: a\n')), 'the value has the wrong shape (found a string) at `uses`');
  const node = (extra) => manifest('  id: n\n' + extra, 'header:\n  kind: "archicode.morin.io/node"\n  version: "1"\n');
  assert.equal(
    errorOf(node('  applications:\n    a: 1\n')),
    'the value has the wrong shape (found an object) at `applications`'
  );
});

test('a view needs its id and its viewpoint, ignores the keys it does not know, and reads its layer in any case', () => {
  const view = (content) => manifest(content, 'header:\n  kind: "archicode.morin.io/view"\n  version: "1"\n');
  assert.equal(errorOf(view('  id: v\n')), 'Missing content.viewpoint');
  assert.equal(errorOf(view('  id: v\n  viewpoint: p\n  foo: 1\n  layer: TECHNOLOGY\n  properties: {a: 1}\n')), null);
  assert.equal(
    errorOf(view('  id: v\n  viewpoint: p\n  layer: foo\n')),
    'unrecognized `layer` "foo" (known: APPLICATION, TECHNOLOGY)'
  );
});

test('what the command line accepts, the editor accepts', () => {
  // a number and a boolean are read as the text they are, an empty text is no number and no boolean, null is no value
  assert.equal(
    errorOf(
      manifest(
        '  id: 5\n  name: 12\n  description: true\n  qualifiers: [a, 1, true]\n  tags:\n    a: 1\n    b: true\n    c:\n'
      )
    ),
    null
  );
  assert.equal(
    errorOf(manifest('  id: s\n  replaces: x\n')),
    null,
    'what replaces holds is read by the comparison, not by the reader'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  kind: container\n')),
    null,
    'the kind of the root is the one of the header'
  );
  // a group is no kind any more (#114): group, container-group, solution-group and system-group give the one sentence of an unknown kind, with what to write instead, as on the command line (N56 to N58 and N90 of negative-cases.json)
  for (const group of ['group', 'container-group', 'solution-group', 'system-group']) {
    assert.equal(
      errorOf(manifest('  id: g\n', 'header:\n  kind: "archicode.morin.io/' + group + '"\n  version: "1"\n')),
      'unrecognized `header.kind` "archicode.morin.io/' +
        group +
        '", a group is no kind any more: write its children in the `elements` of its parent (known: ' +
        KNOWN_KINDS +
        ')'
    );
  }
  // and as a nested element (N89)
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: group\n      id: g\n')),
    'unknown kind `group`, a group is no kind any more: write its children in the `elements` of its parent (known: container) at `elements[0]`'
  );
});

test(".archicode.yaml: the keys and the shapes of the settings, the styles and the formatters are the command line's", () => {
  const problem = (text) => app.workspaceProblem(app.parseYaml(text));
  assert.equal(problem('settings:\n  name: Shop\n'), null);
  assert.equal(
    problem('settings:\n  foo: 1\n'),
    'unknown key `foo` (known: current, facets, manifests, name, node-types, relationships, views) at `settings.foo`'
  );
  assert.equal(
    problem('foo: 1\n'),
    'unknown key `foo` (known: application, formatters, settings, stories, story, styles, technology, view, views) at `foo`'
  );
  assert.equal(
    problem(
      'settings:\n  facets:\n    global-enabled: false\n    customs:\n      - name: a\n        hide-unlinked: true\n        actions:\n          - operator: REMOVE\n            json-path: "$"\n'
    ),
    null,
    'the other names of a key'
  );
  assert.equal(
    problem('settings:\n  facets:\n    customs:\n      - name: a\n        actions:\n          - operator: REMOVE\n'),
    'Missing settings.facets.customs[0].actions[0].json-path'
  );
  assert.equal(
    problem('settings:\n  manifests:\n    paths: m\n'),
    'the value has the wrong shape (found a string) at `settings.manifests.paths`'
  );
  assert.equal(problem('settings:\n  views:\n    labels:\n      a: b\n    properties:\n      a: {x: 1}\n'), null);
  assert.equal(
    problem('styles:\n  composite:\n    line-style: x\n'),
    'the value has the wrong shape (found a string) at `styles.composite.line-style`'
  );
  assert.equal(
    problem('styles:\n  composite:\n    line-style: ""\n    shadowing: ""\n'),
    null,
    'an empty text is no number and no boolean'
  );
  assert.equal(
    problem('formatters:\n  link:\n    labl: x\n'),
    'unknown key `labl` (known: label, qualifiers) at `formatters.link.labl`'
  );
  assert.equal(
    problem(
      'technology:\n  elements:\n    - kind: environment\n      id: e\n      elements:\n        - kind: node\n          id: n\n'
    ),
    null
  );
  assert.equal(
    problem('technology:\n  elements:\n    - id: e\n'),
    'missing `kind` (known: environment) at `technology.elements[0]`'
  );
  assert.equal(
    problem('settings:\n  current: [a]\n'),
    'the value has the wrong shape (found an array) at `settings.current`'
  );
  assert.equal(
    problem('settings:\n  plateaus:\n    - id: a\n      path: p\n      colour: red\n'),
    vm.runInContext('REMOVED_PLATEAUS_KEY', app),
    'the key that no longer exists is told first, and nothing else is'
  );
  assert.equal(
    problem('settings:\n  foo: 1\n  plateaus: []\n'),
    vm.runInContext('REMOVED_PLATEAUS_KEY', app),
    'whatever else the file holds'
  );
});

test('a .archicode.yaml the editor refuses is a fatal error that says the sentence, and the folder is not opened', async () => {
  const mem = memFolder({ '.archicode.yaml': 'settings:\n  foo: 1\n' });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(
    state.fatalError,
    'Could not read/parse .archicode.yaml: unknown key `foo` (known: current, facets, manifests, name, node-types, relationships, views) at `settings.foo`'
  );
  assert.equal(state.workspace, null);
});

test('every type the table names is in the table, and every spec is one the reader knows', () => {
  const schema = JSON.parse(vm.runInContext('JSON.stringify(FILE_KEYS)', app));
  const nodeKinds = JSON.parse(vm.runInContext('JSON.stringify(NODE_KINDS)', app));
  const types = Object.keys(schema.types);
  const specs = new Set(['text', 'int', 'bool', 'any', 'texts', 'text-map', 'object-map']);
  for (const [name, def] of Object.entries(schema.types)) {
    if (def.extends) assert.ok(types.includes(def.extends), name + ' extends ' + def.extends);
    for (const [field, spec] of Object.entries(def.fields || {})) {
      const bare = spec.replace(/^\[\*?|\]$|^\{|\}$/g, '');
      const layer = /^\[\*@(.*)\]$/.exec(spec);
      assert.ok(
        specs.has(spec) ||
          spec.startsWith('enum:') ||
          types.includes(bare) ||
          (layer && ['application', 'technology'].includes(layer[1])),
        name + '.' + field + ': ' + spec
      );
    }
    for (const alias of Object.values(def.aliases || {}))
      assert.ok(def.fields[alias], name + ': the alias names a field');
    for (const required of def.required || [])
      assert.ok(Object.keys(def.fields || {}).includes(required) || def.extends, name + ': ' + required);
  }
  for (const type of Object.values(schema.manifestKinds)) assert.ok(types.includes(type), String(type));
  for (const kind of Object.keys(nodeKinds))
    assert.ok(!(kind in schema.manifestKinds), kind + ' is a node, not a file key');
});

// ---- run 0092 (wave 015, W-4): issues #80 and #85. The cases that both tools run are in negative-cases.json (N59 to N77) and plateau-model-cases.json (M65 to M80).

test('a header field the command line types as text is the text as written: yes, On and TRUE are not booleans there (#85)', () => {
  const header = (extra) =>
    'header:\n  kind: "archicode.morin.io/container"\n' + extra + '  version: "1"\ncontent:\n  id: c\n';
  for (const word of [
    'yes',
    'Yes',
    'YES',
    'on',
    'On',
    'ON',
    'no',
    'No',
    'off',
    'OFF',
    'True',
    'TRUE',
    'False',
    'true',
    'false'
  ]) {
    const parsed = app.parseManifestText(header('  parent: ' + word + '\n  plateau: ' + word + '\n'));
    assert.equal(parsed.header.parent, word, 'parent: ' + word);
    assert.equal(parsed.header.plateau, word, 'plateau: ' + word);
  }
  const flow = app.parseManifestText(
    'header: {kind: "archicode.morin.io/container", version: yes, parent: On, plateau: "yes"}\ncontent: {id: c}\n'
  );
  assert.deepEqual(
    [flow.header.version, flow.header.parent, flow.header.plateau],
    ['yes', 'On', 'yes'],
    'in a flow mapping too'
  );
  // nothing else of the header changes: null is no value, a quoted text is a text; a number is the text as written too (issue #103: `parent: 0` is the reference `0.c`)
  const other = app.parseManifestText(header('  parent: 5\n  plateau: ~\n'));
  assert.deepEqual([other.header.parent, other.header.plateau], ['5', null]);
  // the kind is an enum, which the command line reads by the kind of the value: a boolean is the wrong shape, not an unknown kind
  assert.equal(
    errorOf(manifest('  id: s\n', 'header:\n  kind: yes\n  version: "1"\n')),
    'the value has the wrong shape (found a boolean) at `header.kind`'
  );
  // the content keeps reading a YAML 1.1 boolean as the boolean, as the command line does (it says `true` for it)
  const content = app.parseManifestText(manifest('  id: yes\n  name: No\n'));
  assert.deepEqual([content.content.id, content.content.name], [true, false]);
  assert.equal(content.error, null);
});

test('a manifest that says parent: yes is saved with that line as it was written (#85)', () => {
  const text =
    '# the cart\nheader:\n  kind: "archicode.morin.io/container"\n  parent: yes\n  plateau: On\n  version: "1"\ncontent:\n  id: c\n  name: C\n';
  const parsed = app.parseManifestText(text);
  parsed.content.name = 'Cart';
  assert.equal(
    app.patchYamlText(text, { header: parsed.header, content: parsed.content }),
    text.replace('name: C', 'name: Cart')
  );
  const untouched = app.parseManifestText(text);
  assert.equal(
    app.patchYamlText(text, { header: untouched.header, content: untouched.content }),
    text,
    'no edit, no change'
  );
});

test('a null where the command line reads an absent value is absent here too (#80)', () => {
  const settings = (text) => JSON.parse(JSON.stringify(app.parseSettings(app.parseYaml(text).settings)));
  assert.deepEqual(
    settings('settings:\n  manifests:\n    paths: [null, a, ~, "", b]\n').manifests.paths,
    ['a', '', 'b'],
    'an item with no value is no item'
  );
  assert.deepEqual(
    settings('settings:\n  manifests:\n    paths: [null]\n').manifests.paths,
    [],
    'a list of nothing is an empty list, not the default folder'
  );
  assert.deepEqual(
    settings('settings:\n  manifests:\n    paths:\n').manifests.paths,
    ['manifests'],
    'a key with nothing after it is absent'
  );
  assert.equal(errorOf(manifest('  id: s\n  elements:\n')), null);
  assert.equal(errorOf(manifest('  id: s\n  elements: [null, ~]\n')), null);
  assert.equal(
    errorOf(manifest('  id: s\n  relationships:\n    - destination: s\n      qualifiers:\n      tags:\n')),
    null
  );
  assert.equal(
    errorOf('header:\n  kind: "archicode.morin.io/story"\n  version: "1"\ncontent:\n  id: t\n  steps:\n'),
    null
  );
});

test('an item of a list of elements that is a list is the wrong shape, as it is for the command line (#80)', () => {
  assert.equal(
    errorOf(manifest('  id: s\n  elements: [[1]]\n')),
    'the value has the wrong shape (found an array) at `elements[0]`'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements:\n    - kind: container\n      id: c\n      elements:\n        - [a]\n')),
    'the value has the wrong shape (found an array) at `elements[0].elements[0]`'
  );
  assert.equal(
    errorOf(manifest('  id: s\n  elements: [5]\n')),
    'missing `kind` (known: container) at `elements[0]`',
    'a scalar is an element with no kind'
  );
});

test('the sentences name the keys of the facets as the manual writes them, and the camel-case spelling is refused with the key to write (#80, #128)', () => {
  const problem = (text) => app.workspaceProblem(app.parseYaml(text));
  assert.equal(
    problem('settings:\n  facets:\n    nothing: 1\n'),
    'unknown key `nothing` (known: customs, directory-name-template, global-enabled) at `settings.facets.nothing`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    customs:\n      - nothing: 1\n'),
    'unknown key `nothing` (known: actions, hide-unlinked, name) at `settings.facets.customs[0].nothing`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    customs:\n      - name: a\n        actions:\n          - nothing: 1\n'),
    'unknown key `nothing` (known: json-path, operator) at `settings.facets.customs[0].actions[0].nothing`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    globalEnabled: false\n'),
    'unknown key `globalEnabled`, write `global-enabled` (known: customs, directory-name-template, global-enabled) at `settings.facets.globalEnabled`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    directoryNameTemplate: "%s"\n'),
    'unknown key `directoryNameTemplate`, write `directory-name-template` (known: customs, directory-name-template, global-enabled) at `settings.facets.directoryNameTemplate`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    customs:\n      - name: a\n        hideUnlinked: true\n'),
    'unknown key `hideUnlinked`, write `hide-unlinked` (known: actions, hide-unlinked, name) at `settings.facets.customs[0].hideUnlinked`'
  );
  assert.equal(
    problem(
      'settings:\n  facets:\n    customs:\n      - name: a\n        actions:\n          - operator: REMOVE\n            jsonPath: "$"\n'
    ),
    'unknown key `jsonPath`, write `json-path` (known: json-path, operator) at `settings.facets.customs[0].actions[0].jsonPath`'
  );
  assert.equal(
    problem('settings:\n  facets:\n    customs:\n      - name: a\n        actions:\n          - jsonPath: "$"\n'),
    'unknown key `jsonPath`, write `json-path` (known: json-path, operator) at `settings.facets.customs[0].actions[0].jsonPath`'
  );
});

test('a number is no value of an enum, a value of an enum is told without the blanks around it, and a whole number fits an int (#80)', () => {
  const problem = (text) => app.workspaceProblem(app.parseYaml(text));
  const view = (layer) =>
    errorOf(
      'header:\n  kind: "archicode.morin.io/view"\n  version: "1"\ncontent:\n  id: v\n  viewpoint: p\n  layer: ' +
        layer +
        '\n'
    );
  assert.equal(view('1'), 'unrecognized `layer` "1" (known: APPLICATION, TECHNOLOGY)');
  assert.equal(view('"  tech  "'), 'unrecognized `layer` "tech" (known: APPLICATION, TECHNOLOGY)');
  assert.equal(view('" technology "'), null, 'the blanks do not count when it is a value');
  const gap = (value) => problem('styles:\n  composite:\n    line-gap: ' + value + '\n');
  assert.equal(gap('2147483647'), null);
  assert.equal(gap('-2147483648'), null);
  assert.equal(
    gap('2147483648'),
    'Numeric value (2147483648) out of range of int (-2147483648 - 2147483647) at `styles.composite.line-gap`'
  );
  assert.equal(
    gap('-9999999999'),
    'Numeric value (-9999999999) out of range of int (-2147483648 - 2147483647) at `styles.composite.line-gap`'
  );
  assert.equal(
    gap('"9999999999"'),
    'the value has the wrong shape (found a string) at `styles.composite.line-gap`',
    'a text is a text that is no int, as it is for the command line'
  );
  assert.equal(gap('"５"'), null, 'any digit, as the command line reads it');
});

test('a plain scalar that YAML 1.1 reads as a number is read as the command line reads it (issue #103, run 0134; the cases both tools run are in yaml-number-cases.json)', () => {
  const problem = (text) => app.workspaceProblem(app.parseYaml(text));
  // where a number is expected the page takes each of the spellings the command line takes
  for (const spelled of ['0x1F', '0b11', '1_0', '5.0', '1e2', '1E2', '.5', '1.', '012', '+5']) {
    assert.equal(problem('styles:\n  composite:\n    line-gap: ' + spelled + '\n'), null, spelled);
  }
  for (const spelled of ['0x1', '012'])
    assert.equal(problem('styles:\n  composite:\n    shadowing: ' + spelled + '\n'), null, spelled);
  // and a quoted one is a text, which is no number for the command line either
  assert.equal(
    problem('styles:\n  composite:\n    line-gap: "0x1F"\n'),
    'the value has the wrong shape (found a string) at `styles.composite.line-gap`'
  );
  // where a text is expected, the content of a manifest says the number (`id: 010` is the reference `8`) and .archicode.yaml the text as written, as the command line does
  const id = (spelled) => app.parseManifestText(manifest('  id: ' + spelled + '\n')).content.id;
  assert.equal(id('010'), 8);
  assert.equal(id('0x1F'), 31);
  assert.equal(id('1_000'), 1000);
  assert.equal(id('1.50'), 1.5);
  assert.equal(id('"010"'), '010');
  assert.equal(
    app.parseYaml('settings:\n  name: 010\n').settings.name,
    '010',
    '.archicode.yaml hands a text field the text as written'
  );
  // a dotted number is an id with a dot, in the words of the number the command line makes of it
  assert.equal(
    app.parseManifestText(manifest('  id: 1.50\n')).error,
    'the id `1.5` contains a dot, which separates the levels of a reference, at `content.id`'
  );
  assert.equal(
    app.parseManifestText(manifest('  id: 1e3\n')).error,
    'the id `1000.0` contains a dot, which separates the levels of a reference, at `content.id`'
  );
  // the reader refuses .inf and .nan, with its sentence (it names `content` wherever the number stands in a manifest)
  assert.equal(
    app.parseManifestText(manifest('  id: s\n  name: .inf\n')).error,
    "Malformed numeric value '.inf' at `content`"
  );
  // a header.parent of 0 is the reference `0.c`: a text, and a truthy one
  const parent = app.parseManifestText(
    'header:\n  kind: "archicode.morin.io/container"\n  parent: 0\n  version: "1"\ncontent:\n  id: c\n'
  ).header.parent;
  assert.equal(parent, '0');
});

test('a number the reader refuses under a key the header does not take is the unknown key, as the command line says it (issue #136, was a known difference of #103)', () => {
  // the command line meets the key first and never decodes its value; so does the page, which holds the scalar it cannot read as a mark until it gets to the key (Y125 to Y144)
  const header = (body) =>
    'header:\n  kind: "archicode.morin.io/system"\n  version: "1"\n' + body + 'content:\n  id: s\n';
  assert.equal(
    errorOf(header('  foo: .inf\n')),
    'unknown key `foo` (known: kind, parent, plateau, version) at `header.foo`'
  );
  assert.equal(errorOf(header('  parent: .inf\n  foo: 1\n')), "Malformed numeric value '.inf' at `header.parent`");
  assert.equal(
    errorOf(header('  foo: 1\n  parent: .inf\n')),
    'unknown key `foo` (known: kind, parent, plateau, version) at `header.foo`'
  );
  // a tagged integer is refused when the reader gets to the token, under an unknown key too, and with the place `header`
  assert.equal(
    errorOf(header('  foo: !!int 09\n')),
    'Invalid base-8 number (\'9\'), problem: For input string: "9" under radix 8 at `header`'
  );
});

test('KNOWN DIFFERENCE (issue #136): a float that JavaScript prints another way than Java is held as the text Java prints, also as the value of a patch, where the command line holds a number', () => {
  const plateau =
    'header:\n  kind: "archicode.morin.io/plateau"\n  version: "1"\ncontent:\n  id: later\n  override: baseline\n  patches:\n    - operator: SET\n      target: s\n      field: qualifiers\n      value: [5.0, 1e3, 7.5, 12]\n';
  const parsed = app.parseManifestText(plateau);
  assert.equal(parsed.error, null);
  // `5.0` and `1e3` are `5.0` and `1000.0` for the command line, which holds them as numbers; the page has no number that prints `5.0` and holds the text (`7.5` and `12` are the numbers)
  assert.deepEqual(JSON.parse(JSON.stringify(parsed.content.patches[0].value)), ['5.0', '1000.0', 7.5, 12]);
  // what the patch makes is the same: the qualifiers are texts, `5.0` and `1000.0` for both tools (yaml-number-cases.json, Y252)
});

test('KNOWN DIFFERENCE (issue #136): the page does not tell the line and the column of a file, the command line does (negative-cases.json)', () => {
  // The command line's position is where its reader (SnakeYAML under Jackson) stopped, which depends on the kind of mistake and not on the place of the value (measured on
  // the jar of 0.17.0): the end of the value for an unknown key (`  foo: 1` on line 4 is column 9), one past the end of a number it cannot read (`  name: .inf` is column 13),
  // the start of the value for a value of the wrong shape (`  kind: .inf` is column 9). The page reads a file into a tree that has no positions, so a column from the page
  // would be a guess, and it says none. The sentence is the same without the position (the Java tests strip it: YamlOneDotOneNumbersTest).
  const sentence = errorOf(manifest('  id: s\n  foo: 1\n'));
  assert.equal(
    sentence,
    'unknown key `foo` (known: description, elements, id, name, qualifiers, relationships, replaces, tags, type) at `foo`'
  );
  assert.doesNotMatch(sentence, /\(line \d+, column \d+\)/);
});

test('a header line that says parent: yes stays as written when the file is saved with its comments and a flow list (#85)', () => {
  const text =
    '# the cart\nheader: {kind: "archicode.morin.io/container", parent: yes, version: "1"}\ncontent:\n  id: c\n  name: C  # the name\n  qualifiers: [a, b]\n';
  const parsed = app.parseManifestText(text);
  assert.equal(parsed.header.parent, 'yes');
  parsed.content.name = 'Cart';
  assert.equal(
    app.patchYamlText(text, { header: parsed.header, content: parsed.content }),
    text.replace('name: C ', 'name: Cart ')
  );
  const keyColumn =
    '# the cart\nheader:\n  kind: "archicode.morin.io/container"\n  parent: On\n  version: "1"\ncontent:\n  id: c\n  name: C\n  qualifiers:\n  - a\n  - b\n';
  const again = app.parseManifestText(keyColumn);
  again.content.name = 'Cart';
  assert.equal(
    app.patchYamlText(keyColumn, { header: again.header, content: again.content }),
    keyColumn.replace('name: C', 'name: Cart'),
    'a list written at the column of its key too'
  );
});

test('a scalar of settings that has nothing after its key is absent: the default is read (#80)', () => {
  const settings = (text) => JSON.parse(JSON.stringify(app.parseSettings(app.parseYaml(text).settings)));
  const read = settings(
    'settings:\n  name:\n  current:\n  relationships:\n    default-synthetic-label:\n  views:\n    path:\n  facets:\n    global-enabled:\n    directory-name-template:\n'
  );
  assert.equal(read.relationships.defaultSyntheticLabel, 'uses');
  assert.equal(read.views.path, 'views');
  assert.equal(read.facets.globalEnabled, true, 'the default, as the command line reads it');
  assert.equal(read.facets.directoryNameTemplate, '%s-%s');
  assert.equal(read.current, '');
});

test('an item with no value is no qualifier, no application and no use (#80)', async () => {
  const mem = memFolder({
    '.archicode.yaml': 'settings:\n  manifests:\n    paths: [m]\n',
    'm/a.yaml': manifest(
      '  id: s\n  qualifiers: [a, null, b]\n  relationships:\n    - destination: s\n      qualifiers:\n        -\n        - q\n'
    ),
    'm/e.yaml':
      'header:\n  kind: "archicode.morin.io/environment"\n  version: "1"\ncontent:\n  id: e\n  uses: [~, s]\n  elements:\n    - kind: node\n      id: n\n      applications: [null, s]\n'
  });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  const s = state.index.application.get('s');
  assert.deepEqual(JSON.parse(JSON.stringify(s.qualifiers)), ['a', 'b']);
  assert.deepEqual(JSON.parse(JSON.stringify(s.relationships[0].qualifiers)), ['q']);
  assert.deepEqual(JSON.parse(JSON.stringify(state.index.technology.get('e').uses)), ['s']);
  assert.deepEqual(JSON.parse(JSON.stringify(state.index.technology.get('e.n').applications)), ['s']);
});

test('an item with no value in relationships is no relationship, and the forms go on addressing the others by their place in the file (#105, case N87)', async () => {
  const mem = memFolder({
    '.archicode.yaml': 'settings:\n  manifests:\n    paths: [m]\n',
    'm/a.yaml': manifest(
      '  id: s\n  relationships:\n    -\n    - destination: s\n      label: a\n    - null\n    - destination: s\n      label: b\n'
    )
  });
  const sandbox = createApp({});
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  assert.equal(state.manifestFiles[0].error, null, 'it is read, not refused, as it is by the command line');
  const record = state.index.application.get('s');
  assert.deepEqual(
    JSON.parse(JSON.stringify(record.relationships.map((rel) => [rel.fileIndex, rel.rawLabel]))),
    [
      [1, 'a'],
      [3, 'b']
    ],
    'two relationships, each with its place in the file'
  );
  assert.equal(state.relationshipStats.dangling, 0, 'an item with no value is not a relationship with no destination');
  // the form: one row for each relationship, addressed by the place in the file (the Remove button too)
  const html = sandbox.renderElementEditionFormHtml('s');
  assert.deepEqual(
    Array.from(html.matchAll(/class="relationship-edit-row" data-index="(\d+)"/g), (m) => m[1]),
    ['1', '3']
  );
  assert.deepEqual(
    Array.from(html.matchAll(/data-action="remove-relationship"[^>]*data-index="(\d+)"/g), (m) => m[1]),
    ['1', '3']
  );
  // a label typed in the second row is written on the second relationship of the file, and nothing else moves (`fakeForm` of model-ops.test.js, with the places of the form)
  const input = (value, initial) => ({ value, getAttribute: (n) => (n === 'data-initial' ? initial : null) });
  const rows = record.relationships.map((rel, shown) => {
    const inputs = {
      '.rel-destination-input': input(String(rel.destination)),
      '.rel-label-input': input(shown === 1 ? 'c' : String(rel.rawLabel)),
      '.rel-qualifiers-input': input('', ''),
      '.rel-tags-input': input('', '')
    };
    return {
      getAttribute: (n) => (n === 'data-index' ? String(rel.fileIndex) : null),
      querySelector: (selector) => inputs[selector] || null
    };
  });
  const doc = sandbox.document;
  const original = { getElementById: doc.getElementById, querySelectorAll: doc.querySelectorAll };
  const byId = {
    'edit-id-input': { value: 's' },
    'edit-name-input': { value: '' },
    'edit-description-input': { value: '' }
  };
  doc.getElementById = (id) => byId[id] || original.getElementById.call(doc, id);
  doc.querySelectorAll = (selector) =>
    selector.includes('relationship-edit-row') ? rows : original.querySelectorAll.call(doc, selector);
  try {
    assert.equal(sandbox.commitElementWithDraft('s', null), true);
    const written = () => JSON.parse(JSON.stringify(sandbox.locateContentNode('s').node.relationships));
    assert.deepEqual(written(), [null, { destination: 's', label: 'a' }, null, { destination: 's', label: 'c' }]);
    // and a Remove removes the relationship it stands on
    assert.equal(
      sandbox.commitElementWithDraft('s', (node) => {
        node.relationships.splice(1, 1);
      }),
      true
    );
    assert.deepEqual(written(), [null, null, { destination: 's', label: 'c' }]);
  } finally {
    Object.assign(doc, original);
  }
});
