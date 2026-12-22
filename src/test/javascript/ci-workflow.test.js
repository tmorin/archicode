'use strict';
// The shape of .github/workflows/ci-build.yaml and of the composite action it uses: which jobs call the action, the E2E
// matrix and its Firefox shards, the artifact names, and the Rust cache key that Build keeps a copy of. Text-based, as
// changes-map.test.js is: no YAML library.

const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const REPO = path.resolve(__dirname, '../../..');
const read = (file) => fs.readFileSync(path.join(REPO, file), 'utf8');
const WORKFLOW = read('.github/workflows/ci-build.yaml');
const ACTION = read('.github/actions/setup-toolchain/action.yml');

/** The text of one job: from its name to the next line indented as a job name (or a comment of that level). */
function job(name) {
  const start = WORKFLOW.indexOf(`\n  ${name}:\n`);
  assert.ok(start >= 0, `the workflow has a job ${name}`);
  const body = WORKFLOW.slice(start + 1);
  const next = body.slice(1).search(/\n {2}[A-Za-z]/);
  return next < 0 ? body : body.slice(0, next + 1);
}

/** The steps of a text whose list items are indented by `indent` spaces. */
const steps = (text, indent) => text.split(new RegExp(`\\n(?= {${indent}}- )`)).slice(1);

const rustKey = (text) => [...text.matchAll(/key: (.*-rust-.*)$/gm)].map((match) => match[1]);

const CALLERS = [
  ['Java', './.github/actions/setup-toolchain', ['java: "true"', 'maven-cache: maven']],
  ['Page', './.github/actions/setup-toolchain', ['maven-wrapper: "false"', 'npm-ci: "true"']],
  ['E2E', './.github/actions/setup-toolchain', ['java: "true"', 'npm-ci: "true"']],
  ['Native', './.release-scripts/.github/actions/setup-toolchain', []]
];

for (const [name, action, inputs] of CALLERS) {
  test(`${name} calls the action and has no set-up step of its own`, () => {
    const block = job(name);
    const call = steps(block, 6).filter((step) => step.includes(`uses: "${action}"`));
    assert.equal(call.length, 1);
    assert.deepEqual(
      [...call[0].matchAll(/^ {10}([\w-]+: .*)$/gm)].map((match) => match[1]),
      inputs
    );
    assert.doesNotMatch(block, /actions\/setup-java|actions\/setup-node|~\/\.rustup/);
  });
}

test('Native checks the action out with the scripts of the release', () => {
  assert.match(job('Native'), /sparse-checkout: \|\n {12}\.github\/scripts\n {12}\.github\/actions\n/);
});

test('the E2E matrix is chromium, webkit and the four shards of firefox', () => {
  const block = job('E2E');
  const include = block.slice(block.indexOf('include:'), block.indexOf('\n    steps:'));
  const entries = include
    .split('\n')
    .slice(1)
    .map((line) => line.trim());
  assert.deepEqual(entries, [
    '- project: chromium',
    '- project: webkit',
    ...[1, 2, 3, 4].map((shard) => `- { project: firefox, shard: ${shard} }`)
  ]);
});

test('the run step passes the shard, and each entry of the matrix has its own artifact name', () => {
  const block = job('E2E');
  assert.ok(
    block.includes(
      "run: npm run test:e2e -- --project=${{ matrix.project }} ${{ matrix.shard && format('--shard={0}/4', matrix.shard) || '' }}\n"
    )
  );
  // the expression of the name: the project, then `-<shard>` when there is one; with the entries above, six names
  assert.ok(
    block.includes("name: e2e-results-${{ matrix.project }}${{ matrix.shard && format('-{0}', matrix.shard) || '' }}\n")
  );
});

test('each run step of the action declares its shell', () => {
  const running = steps(ACTION, 4).filter((step) => /^ {6}run:/m.test(step));
  assert.ok(running.length > 0);
  for (const step of running) assert.match(step, /^ {6}shell: bash$/m);
});

test('every job that runs mvnw fetches the Maven wrapper first', () => {
  assert.match(ACTION, /^ {2}maven-wrapper:\n.*\n.*\n {4}default: "true"$/m);
  assert.match(ACTION, /^ {6}run: .*\/scripts\/fetch-maven-wrapper\.sh/m);
  const jobs = [...WORKFLOW.matchAll(/^ {2}([A-Z]\w+):$/gm)].map((match) => match[1]);
  const running = jobs.filter((name) => /^\s*(run: )?\.\/mvnw /m.test(job(name)));
  assert.deepEqual(running, ['Java', 'E2E', 'Build', 'Native']);
  for (const name of running) {
    const block = job(name);
    assert.doesNotMatch(block, /maven-wrapper: "false"/);
    const fetched = block.search(/setup-toolchain"|run: \.github\/scripts\/fetch-maven-wrapper\.sh/);
    assert.ok(fetched >= 0 && fetched < block.search(/^\s*(run: )?\.\/mvnw /m), name);
  }
});

test('the Rust cache key of Build is that of the action', () => {
  assert.equal(rustKey(ACTION).length, 1);
  assert.deepEqual(rustKey(job('Build')), rustKey(ACTION));
});
