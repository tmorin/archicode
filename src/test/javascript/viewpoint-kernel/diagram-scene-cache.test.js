'use strict';
// The diagram cache of a host keeps several scenes, most recently used first, at most DIAGRAM_SCENES_MAX: a state seen before is drawn with no kernel input,
// no kernel call and no layout, an entry of the same key is replaced and never doubled, and the entries of other models are dropped.
// The harness has no DOM and no layout engine; the kernel is the real embedded module. The ferry company is invented. Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const { createApp, plain, run } = require('./harness');
const { memFolder } = require('./mem-folder');
const { layeredFiles, element, rel } = require('./layered-folders');

const FILES = {
  'plateaus/10_now/app.fleet.yaml': element('system', null, 'fleet', 'Fleet'),
  'plateaus/10_now/app.fleet.dock.yaml': element(
    'container',
    'fleet',
    'dock',
    'Dock planner',
    rel('fleet.ferry', 'schedules')
  ),
  'plateaus/10_now/app.fleet.ferry.yaml': element('container', 'fleet', 'ferry', 'Ferry log'),
  'plateaus/10_now/app.fleet.radio.yaml': element(
    'container',
    'fleet',
    'radio',
    'Radio desk',
    rel('fleet.dock', 'calls')
  )
};

async function openFleet() {
  const mem = memFolder(layeredFiles([{ id: 'now', path: 'plateaus/10_now' }], FILES, '  current: now\n'));
  const sandbox = createApp();
  const state = sandbox.__state();
  state.folder = { handle: mem.handle, name: 'ws' };
  state.permissionState = 'granted';
  await sandbox.loadWorkspace(mem.handle);
  await sandbox.loadViewpointKernel();
  sandbox.drawPlateau('now');
  const realGet = sandbox.document.getElementById.bind(sandbox.document);
  const canvas = { id: 'diagram-canvas' };
  sandbox.document.getElementById = (id) => (id === 'diagram-canvas' ? canvas : realGet(id));
  sandbox.console = Object.assign({}, console, { error() {} });
  sandbox.__scenes = [];
  sandbox.__recipe = null;
  run(
    sandbox,
    `
    globalThis.__count = { kernelInputs: 0, computes: 0, layouts: 0 };
    showDiagramScene = (scene) => { __scenes.push(scene); };
    diagramRecipeOf = () => __recipe;
    loadElk = async () => null;
    { const toKernel = toKernelElements; toKernelElements = function (...a) { __count.kernelInputs++; return toKernel.apply(this, a); }; }
    { const kernel = loadedKernel; const compute = kernel.compute; kernel.compute = function (input) { __count.computes++; return compute.call(this, input); }; }
    { const layout = computeDiagramScene; computeDiagramScene = function (...a) { __count.layouts++; return layout.apply(this, a); }; }
  `
  );
  return { sandbox, state, count: () => plain(run(sandbox, '__count')) };
}

const recipeOf = (state, reference) => ({
  host: 'main',
  view: null,
  isMap: false,
  reference,
  record: state.index.application.get(reference),
  layer: 'application',
  viewpoint: 'overview',
  facet: null,
  mapState: null,
  hideUnlinked: false,
  shows: { labels: true, qualifiers: false, descriptions: false, wrap: false }
});

async function draw(ctx, recipe) {
  ctx.sandbox.__recipe = recipe;
  ctx.sandbox.__scenes.length = 0;
  ctx.sandbox.mountDiagramIfNeeded();
  for (let i = 0; i < 100 && !ctx.sandbox.__scenes.length; i++) await new Promise((resolve) => setTimeout(resolve, 5));
  assert.equal(ctx.sandbox.__scenes.length, 1, 'one scene is shown');
  return ctx.sandbox.__scenes[0];
}

test('a state seen before is drawn with no kernel input, no kernel call and no layout, also after other states', async () => {
  const ctx = await openFleet();
  const first = await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  await draw(ctx, recipeOf(ctx.state, 'fleet.ferry'));
  await draw(ctx, recipeOf(ctx.state, 'fleet.radio'));
  const before = ctx.count();
  assert.ok(before.kernelInputs > 0 && before.computes > 0 && before.layouts > 0, 'the first renders did the work');
  const again = await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  assert.equal(again.html, first.html, 'the same drawing');
  assert.deepEqual(ctx.count(), before, 'nothing was computed');
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), 3, 'three entries, no double');
  assert.equal(
    run(
      ctx.sandbox,
      'diagramCache[0].key === diagramCacheKey(__recipe, comparisonState(), diagramCache[0].scene.viewKey)'
    ),
    true
  );
});

test('the cache keeps at most DIAGRAM_SCENES_MAX entries and drops the least recently used', async () => {
  const ctx = await openFleet();
  const max = run(ctx.sandbox, 'DIAGRAM_SCENES_MAX');
  assert.equal(max, 6);
  const views = ['overview', 'detailed', 'deep'];
  const references = ['fleet.dock', 'fleet.ferry', 'fleet.radio'];
  let drawn = 0;
  for (const viewpoint of views)
    for (const reference of references) {
      await draw(ctx, Object.assign(recipeOf(ctx.state, reference), { viewpoint }));
      drawn++;
    }
  assert.equal(drawn, 9);
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), max);
  const before = ctx.count();
  await draw(ctx, Object.assign(recipeOf(ctx.state, 'fleet.radio'), { viewpoint: 'deep' }));
  assert.deepEqual(ctx.count(), before, 'the last one is kept');
  await draw(ctx, Object.assign(recipeOf(ctx.state, 'fleet.dock'), { viewpoint: 'overview' }));
  assert.ok(ctx.count().computes > before.computes, 'the first one was dropped and is computed again');
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), max);
});

test('an entry of the same key is replaced, never doubled, and a use moves it to the front', async () => {
  const ctx = await openFleet();
  await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  await draw(ctx, recipeOf(ctx.state, 'fleet.ferry'));
  run(ctx.sandbox, 'diagramCacheStore(diagramCache[0].key, diagramCache[0].scene, modelsNow())');
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), 2);
  await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  assert.equal(run(ctx.sandbox, 'diagramCache[0].scene.viewKey.includes("fleet.dock")'), true, 'the one used is first');
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), 2);
});

test('the entries of other models are dropped, and a reset leaves an empty array', async () => {
  const ctx = await openFleet();
  await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  run(ctx.sandbox, 'diagramCache.forEach((entry) => { entry.index = {}; })');
  assert.equal(
    run(ctx.sandbox, 'diagramCacheFind(diagramCache[0].key)'),
    null,
    'an entry of another model is not served'
  );
  await draw(ctx, recipeOf(ctx.state, 'fleet.ferry'));
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), 1, 'the stale entry went');
  await ctx.sandbox.closeFolder();
  assert.deepEqual(plain(run(ctx.sandbox, 'diagramCache')), []);
  assert.deepEqual(plain(run(ctx.sandbox, 'parkedDiagramHost.cache')), []);
});

test('each host keeps its own array across a switch', async () => {
  const ctx = await openFleet();
  await draw(ctx, recipeOf(ctx.state, 'fleet.dock'));
  run(ctx.sandbox, "useDiagramHost('library')");
  assert.deepEqual(plain(run(ctx.sandbox, 'diagramCache')), []);
  run(ctx.sandbox, "useDiagramHost('main')");
  assert.equal(run(ctx.sandbox, 'diagramCache.length'), 1);
});
