'use strict';
// What the six map-links-*.test.js files share (wave 026, run 0199, issue #143, W-5): the cases of the entry model, the contract file of the command line and the editor, a page
// opened on the bookshop of the manual (domain_plateaus) or on the layered Brightcart in an in-memory folder, and the readings of a drawing. Not a test: `node --test` does not run it.
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const library = require('./viewpoint-kernel/library-page');
const { filesOf } = require('./viewpoint-kernel/mem-folder');

const REPO = path.resolve(__dirname, '../../..');
const BOOKSHOP = path.join(REPO, 'src/doc/examples/domain_plateaus');
const BRIGHTCART = path.join(REPO, 'src/test/resources/brightcart/layered');
const CASES = JSON.parse(fs.readFileSync(path.join(__dirname, 'viewpoint-kernel/map-links-cases.json'), 'utf8'));
const CONTRACT = JSON.parse(
  fs.readFileSync(path.join(REPO, 'src/test/resources/map-links/expected-boxes.json'), 'utf8')
);
const { run, plain, startPage, click } = library;

/** An entry as the page holds it: `label` is absent when there is none. */
const entry = (source, destination, label) =>
  label === undefined ? { source, destination } : { source, destination, label };

/** The ids of the boxes and the pairs of the links of a drawing, sorted, as the contract file lists them. */
const boxIdsOf = (html) => Array.from(html.matchAll(/<g class="dg-node[^>]*? data-id="([^"]*)"/g), (m) => m[1]).sort();
const linkPairsOf = (html) =>
  Array.from(
    new Set(
      Array.from(
        html.matchAll(/<g class="dg-link" data-from="([^"]*)" data-to="([^"]*)"/g),
        (m) => m[1] + ' -> ' + m[2]
      )
    )
  ).sort();

/** A page on a folder of the repository (the bookshop, the layered Brightcart) in memory, on a plateau; `extra` adds or replaces files. */
async function openWorkspace(dir, plateau, extra) {
  const page = await startPage({
    only: Object.assign(filesOf(dir, null, { skip: (name) => name.startsWith('views') }), extra || {})
  });
  if (page.state.fatalError) throw new Error(String(page.state.fatalError));
  if (plateau && plateau !== 'baseline') page.sandbox.drawPlateau(plateau);
  run(page.sandbox, 'revealDiagramNode = function () {};'); // the marks of the fake canvas have no geometry to scroll to
  return page;
}

/** A saved Map view of the application layer, added to the page (not written until Save all changes). */
function addMapView(page, id, properties) {
  return page.sandbox.createManifestEntry('view', { id, name: id, viewpoint: 'map', layer: 'application', properties });
}

/** The page of a view in Stories, drawn. */
async function openViewPage(page, view) {
  run(page.sandbox, "libraryTab = 'views'; selectedViewId = " + JSON.stringify(view.id) + ';');
  page.sandbox.setPerspective('library');
  return page.drawn().catch(() => null);
}

/** The model of the layer on screen, as `linkEntryExists` reads it: reference -> record, from a workspace of the cases file. */
function indexOfCaseWorkspace(elements) {
  return new Map(
    elements.map((spec) => [
      spec.reference,
      {
        reference: spec.reference,
        relationships: (spec.relationships || []).map((rel) => ({
          destination: rel.destination,
          label: rel.label === undefined ? 'depends on' : rel.label,
          rawLabel: rel.label === undefined ? null : rel.label,
          qualifiers: rel.qualifiers || [],
          tags: {}
        }))
      }
    ])
  );
}

/** `text` with the sentences of the page flattened: markup out, spaces collapsed. */
const textOf = (html) =>
  String(html)
    .replace(/<[^>]+>/g, ' ')
    .replace(/\s+/g, ' ');

// ---- an invented bakery, a shop, a delivery service and a company: the fixture of the tests of a rename and of a move ----

const manifest = (kind, parent, body) =>
  'header:\n  kind: "archicode.morin.io/' +
  kind +
  '"\n' +
  (parent ? '  parent: "' + parent + '"\n' : '') +
  '  version: "1"\ncontent:\n' +
  body;

const BAKERY = manifest(
  'system',
  null,
  [
    '  id: "bakery"',
    '  name: "Bakery"',
    '  elements:',
    '    - kind: container',
    '      id: "oven"',
    '      name: "Oven"',
    '      elements:',
    '        - kind: component',
    '          id: "gauge"',
    '          name: "Gauge"',
    '        - kind: component',
    '          id: "timer"',
    '          name: "Timer"',
    '    - kind: container',
    '      id: "mixer"',
    '      name: "Mixer"',
    '      relationships:',
    '        - destination: "bakery.oven.gauge"',
    '          label: "checks"',
    ''
  ].join('\n')
);
const SHOP = manifest('system', null, '  id: "shop"\n  name: "Shop"\n');
const TILL = manifest(
  'container',
  'shop',
  '  id: "till"\n  name: "Till"\n  relationships:\n    - destination: "bakery.oven.timer"\n      label: "asks"\n'
);
const DELIVERY = manifest('system', null, '  id: "delivery"\n  name: "Delivery"\n');
const VAN = manifest(
  'container',
  'delivery',
  '  id: "van"\n  name: "Van"\n  relationships:\n    - destination: "bakery.oven"\n      label: "collects from"\n'
);
const CORP = manifest(
  'solution',
  null,
  [
    '  id: "corp"',
    '  name: "Corp"',
    '  elements:',
    '    - kind: system',
    '      id: "hq"',
    '      name: "Head office"',
    '      relationships:',
    '        - destination: "bakery.mixer"',
    '          label: "feeds"',
    ''
  ].join('\n')
);

const GAUGE = entry('bakery.mixer', 'bakery.oven.gauge', 'checks');
const TIMER = entry('shop.till', 'bakery.oven.timer', 'asks');
const HQ = entry('corp.hq', 'bakery.mixer', 'feeds');
const OVEN = entry('delivery.van', 'bakery.oven', 'collects from');
const ALL = [GAUGE, TIMER, HQ, OVEN];

const yamlEntries = (list, indent = 6) =>
  list
    .map(
      (e) =>
        ' '.repeat(indent) +
        '- {source: "' +
        e.source +
        '", destination: "' +
        e.destination +
        '", label: "' +
        e.label +
        '"}'
    )
    .join('\n');

const retargeted = (list, from, to) =>
  list.map((e) => ({
    source: e.source === from || e.source.startsWith(from + '.') ? to + e.source.slice(from.length) : e.source,
    destination:
      e.destination === from || e.destination.startsWith(from + '.')
        ? to + e.destination.slice(from.length)
        : e.destination,
    label: e.label
  }));

/** The form of the element as the page reads it, with the id typed, then the save the form does (`commitElementWithDraft`), as the rename-siblings tests do. */
function rename(sandbox, reference, id) {
  const record = sandbox.findElementRecord(reference, 'application');
  const byId = {
    'edit-id-input': { value: id },
    'edit-name-input': { value: record.name === null ? '' : String(record.name) },
    'edit-description-input': { value: record.description === null ? '' : String(record.description) }
  };
  const doc = sandbox.document;
  const original = { getElementById: doc.getElementById, querySelectorAll: doc.querySelectorAll };
  doc.getElementById = (name) => byId[name] || original.getElementById.call(doc, name);
  doc.querySelectorAll = (selector) =>
    selector.includes('relationship-edit-row') ? [] : original.querySelectorAll.call(doc, selector);
  try {
    return sandbox.commitElementWithDraft(reference, null);
  } finally {
    Object.assign(doc, original);
  }
}

module.exports = {
  manifest,
  BAKERY,
  SHOP,
  TILL,
  DELIVERY,
  VAN,
  CORP,
  GAUGE,
  TIMER,
  HQ,
  OVEN,
  ALL,
  yamlEntries,
  retargeted,
  rename,
  REPO,
  BOOKSHOP,
  BRIGHTCART,
  CASES,
  CONTRACT,
  run,
  plain,
  click,
  vm,
  startPage,
  entry,
  boxIdsOf,
  linkPairsOf,
  openWorkspace,
  addMapView,
  openViewPage,
  indexOfCaseWorkspace,
  textOf
};
