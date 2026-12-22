// The measures of scripts/bench.sh, which builds both sides and runs this: `node scripts/bench.mjs --base DIR --runs N`, DIR holding the
// built base. Prints the table `case | base ms | new ms` (medians, sides alternating); exit 1, with one line, on the first case that fails.
import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import { createRequire } from 'node:module';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';
import vm from 'node:vm';
import { writeWorkspace } from './bench-workspace.mjs';

const require = createRequire(import.meta.url);
const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const SUPPORT = path.join(ROOT, 'src/test/javascript/viewpoint-kernel');
const RESOURCES = path.join(ROOT, 'src/test/resources');
const SIDES = ['base', 'new'];
const JAVA = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, 'bin/java') : 'java';
// the facet of performance-budget.test.js, which cannot be loaded from there without running its tests
const BUDGET_FACET = {
  name: 'budget-facet',
  actions: [
    { operator: 'REMOVE', jsonPath: "$.application..elements[?(@.id == 'customs-officer' || @.id == 'pilot')]" }
  ]
};

// what is being measured, for the line of a failure
let current = 'setup';
function fail(error) {
  const message = String((error && error.message) || error).split('\n')[0];
  process.stderr.write(`bench: ${current}: ${message}\n`);
  process.exit(1);
}
process.on('uncaughtException', fail);
process.on('unhandledRejection', fail);

const { values } = parseArgs({
  options: {
    base: { type: 'string' },
    runs: { type: 'string' },
    'new-wasm': { type: 'string' },
    'kernel-only': { type: 'boolean' }
  }
});
const runs = Number(values.runs);
const built = { base: path.join(values.base, 'target'), new: path.join(ROOT, 'target') };
const scratch = fs.mkdtempSync(path.join(os.tmpdir(), 'archicode-bench-'));
process.on('exit', () => fs.rmSync(scratch, { recursive: true, force: true }));
for (const [signal, code] of [
  ['SIGINT', 130],
  ['SIGTERM', 143]
])
  process.on(signal, () => process.exit(code));

// --new-wasm FILE: the new side's kernel is FILE instead of target/kernel/viewpoint_kernel.wasm; --kernel-only: the kernel rows alone
const newWasm = values['new-wasm'] ? path.resolve(values['new-wasm']) : null;

const rows = [];

function median(samples) {
  const sorted = [...samples].sort((a, b) => a - b);
  const middle = Math.floor(sorted.length / 2);
  return sorted.length % 2 ? sorted[middle] : (sorted[middle - 1] + sorted[middle]) / 2;
}

/** `runs` samples of each side, the sides alternating; `sample(side)` gives one time, or several under their names. */
async function alternate(sample) {
  const taken = { base: [], new: [] };
  for (let i = 0; i < runs; i++) for (const side of SIDES) taken[side].push(await sample(side));
  return taken;
}

function row(name, base, next) {
  rows.push(`${name} | ${median(base).toFixed(2)} | ${median(next).toFixed(2)}`);
}

// ---- views generate

function viewsGenerate(side, workspace) {
  const copy = path.join(scratch, 'ws');
  fs.rmSync(copy, { recursive: true, force: true });
  fs.cpSync(workspace, copy, { recursive: true });
  const jar = path.join(built[side], 'quarkus-app/quarkus-run.jar');
  const start = performance.now();
  const done = spawnSync(JAVA, ['-jar', jar, '-w', path.join(copy, '.archicode.yaml'), 'views', 'generate'], {
    cwd: copy,
    encoding: 'utf8',
    maxBuffer: 64 * 1024 * 1024
  });
  const time = performance.now() - start;
  if (done.status !== 0) {
    const said = done.error ? done.error.message : (done.stderr || done.stdout).trim().split('\n')[0];
    throw new Error(`the ${side} command exited with ${done.status}: ${said}`);
  }
  return time;
}

async function generateCases() {
  const workspaces = [111, 221, 441].map((elements) => {
    const folder = path.join(scratch, `synthetic-${elements}`);
    writeWorkspace(folder, elements);
    return [`synthetic ${elements}`, folder];
  });
  workspaces.push(['docs/architecture', path.join(ROOT, 'docs/architecture')]);
  for (const [label, folder] of workspaces) {
    current = `views generate, ${label}`;
    const taken = await alternate((side) => viewsGenerate(side, folder));
    row(current, taken.base, taken.new);
  }
}

// ---- the kernel entries: inputs recorded once from the working-tree page, replayed on both kernels

const { startPage, run, click } = require(path.join(SUPPORT, 'library-page.js'));
const { compareWith } = require(path.join(SUPPORT, 'layered-folders.js'));

/** Wraps the entries of the kernel the page holds: each call adds its input, as JSON, to the list the returned `take` empties. */
function record(page) {
  run(
    page.sandbox,
    `globalThis.__inputs = [];
    for (const name of ['compute', 'quiet', 'compare', 'applyPatches']) {
      const original = loadedKernel[name];
      loadedKernel[name] = function (input) { __inputs.push([name, JSON.stringify(input)]); return original.call(this, input); };
    }`
  );
  return (name) => {
    const inputs = run(page.sandbox, '__inputs.splice(0)');
    const named = Array.from(inputs)
      .filter(([entry]) => entry === name)
      .map(([, input]) => input);
    if (!named.length) throw new Error(`the page made no call of ${name}`);
    return named;
  };
}

async function recordInputs() {
  current = 'kernel compute (Brightcart map)';
  const brightcart = await startPage({ dir: path.join(RESOURCES, 'brightcart/layered') });
  const takeBrightcart = record(brightcart);
  await brightcart.go('map');
  const compute = takeBrightcart('compute');

  current = 'kernel apply_patches (replaces-large-pair)';
  const large = await startPage({ dir: path.join(RESOURCES, 'replaces-large-pair') });
  const take = record(large);
  large.state.workspace.settings.facets.customs.push(BUDGET_FACET);
  large.sandbox.drawPlateau('after');
  const applyPatches = take('applyPatches');

  current = 'kernel compare (replaces-large-pair)';
  compareWith(large.sandbox, 'before');
  large.sandbox.comparisonState();
  const compare = take('compare');

  current = 'kernel quiet (replaces-large-pair)';
  click(large.sandbox, {
    'data-action': 'select-element',
    'data-ref': 'berth-allocation',
    'data-layer': 'application'
  });
  run(large.sandbox, `elementTab = 'overview'; diagramFacet = ${JSON.stringify(BUDGET_FACET.name)};`);
  large.sandbox.setPerspective('elements');
  await large.drawn();
  // the `quiet` of the tree starts after the drawing
  await new Promise((resolve) => setTimeout(resolve, 100));
  const quiet = take('quiet');

  return [
    ['kernel compute (Brightcart map)', 'compute', compute],
    ['kernel quiet (replaces-large-pair)', 'quiet', quiet],
    ['kernel compare (replaces-large-pair)', 'compare', compare],
    ['kernel apply_patches (replaces-large-pair)', 'apply_patches', applyPatches]
  ];
}

/** The C ABI of a kernel: the returned function makes the calls of one entry and gives their total time. */
async function loadKernel(side) {
  const file = side === 'new' && newWasm ? newWasm : path.join(built[side], 'kernel/viewpoint_kernel.wasm');
  const bytes = fs.readFileSync(file);
  const x = (await WebAssembly.instantiate(bytes, {})).instance.exports;
  const decoder = new TextDecoder();
  return (entry, inputs) => {
    let time = 0;
    for (const data of inputs) {
      const start = performance.now();
      const ptr = x.alloc(data.length);
      new Uint8Array(x.memory.buffer, ptr, data.length).set(data);
      const length = x[entry](ptr, data.length);
      const output = decoder.decode(new Uint8Array(x.memory.buffer, x.result_ptr(), length));
      x.dealloc(ptr, data.length);
      time += performance.now() - start;
      const result = JSON.parse(output);
      if (result.error) throw new Error(`the ${side} kernel answered: ${JSON.stringify(result.error)}`);
    }
    return time;
  };
}

async function kernelCases() {
  const cases = await recordInputs();
  current = 'kernel load';
  const kernels = { base: await loadKernel('base'), new: await loadKernel('new') };
  const encoder = new TextEncoder();
  for (const [name, entry, inputs] of cases) {
    current = name;
    const data = inputs.map((input) => encoder.encode(input));
    for (const side of SIDES) kernels[side](entry, data); // the warm-up
    const taken = await alternate((side) => kernels[side](entry, data));
    row(name, taken.base, taken.new);
  }
}

// ---- the load of the kernel by the editor page

const { createApp } = require(path.join(SUPPORT, 'harness.js'));

/** A fresh page of a side loads its kernel: `decode` from the read of the string to the call of `instantiate`, `load` to its result. */
async function editorLoad(side) {
  const webapp = path.join(built[side], 'editor-webapp');
  const sandbox = createApp({
    html: fs.readFileSync(path.join(webapp, 'standalone.html'), 'utf8'),
    kernelScriptPath: path.join(webapp, 'assets/viewpoint_kernel.js')
  });
  const marks = {};
  sandbox.__mark = (name) => {
    marks[name] = performance.now();
  };
  vm.runInContext(
    `{
      let encoded;
      Object.defineProperty(globalThis, 'ArchiCodeKernelWasm', {
        configurable: true,
        get() { __mark('read'); return encoded; },
        set(value) { encoded = value; }
      });
      const instantiate = WebAssembly.instantiate;
      WebAssembly.instantiate = async (...args) => {
        __mark('call');
        const result = await instantiate(...args);
        __mark('result');
        return result;
      };
    }`,
    sandbox
  );
  await sandbox.loadViewpointKernel();
  const decode = marks.call - marks.read;
  const load = marks.result - marks.read;
  if (!(decode >= 0 && load >= 0)) throw new Error(`the ${side} page did not load its kernel as expected`);
  return { decode, load };
}

async function editorCases() {
  current = 'editor kernel load';
  for (const side of SIDES) await editorLoad(side); // the warm-up
  const taken = await alternate(editorLoad);
  for (const [name, key] of [
    ['editor kernel decode', 'decode'],
    ['editor kernel load (decode and instantiate)', 'load']
  ])
    row(
      name,
      taken.base.map((sample) => sample[key]),
      taken.new.map((sample) => sample[key])
    );
}

if (!values['kernel-only']) await generateCases();
await kernelCases();
if (!values['kernel-only']) await editorCases();
console.log(['case | base ms | new ms', ...rows].join('\n'));
