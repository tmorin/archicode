'use strict';
// The shape of .github/workflows/ci-build.yaml and of the composite action it uses: which jobs call the action, the E2E
// matrix and its Firefox shards, the artifact names, the Rust cache key that Build keeps a copy of, and the job that runs
// the official CALM tool. Text-based, as changes-map.test.js is: no YAML library.

const { execFileSync } = require('node:child_process');
const { test } = require('node:test');
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');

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
  ['Page', './.github/actions/setup-toolchain', ['npm-ci: "true"']],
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

test('the Maven wrapper is in git, the jar of the version the properties name', () => {
  // in git, so that no job asks Maven Central for it: Central refuses some runners (HTTP 429), and mvnw hides the refusal
  const tracked = execFileSync('git', ['ls-files', '.mvn/wrapper'], { cwd: REPO, encoding: 'utf8' });
  assert.match(tracked, /^\.mvn\/wrapper\/maven-wrapper\.jar$/m);
  // on an upgrade of the wrapper: replace the jar and copy its SHA-1 from `<wrapperUrl>.sha1`
  assert.match(read('.mvn/wrapper/maven-wrapper.properties'), /^wrapperUrl=.*\/maven-wrapper-3\.2\.0\.jar$/m);
  const jar = fs.readFileSync(path.join(REPO, '.mvn/wrapper/maven-wrapper.jar'));
  assert.equal(crypto.createHash('sha1').update(jar).digest('hex'), 'daa475c180514b4f190714f7a4df4ce4ec7b772d');
});

test('the Rust cache key of Build is that of the action', () => {
  assert.equal(rustKey(ACTION).length, 1);
  assert.deepEqual(rustKey(job('Build')), rustKey(ACTION));
});

test('the official CALM tool checks every change that can alter what ArchiCode writes', async () => {
  // one version, exact, so that a pull request and the push that follows it are judged by the same tool
  const lock = JSON.parse(read('package-lock.json')).packages;
  assert.equal(JSON.parse(read('package.json')).devDependencies['@finos/calm-cli'], '1.78.1');
  assert.equal(lock[''].devDependencies['@finos/calm-cli'], '1.78.1');
  assert.equal(lock['node_modules/@finos/calm-cli'].version, '1.78.1');

  // the Java tests run it, in the job Java, whose Maven build installs it
  assert.ok(
    read('src/test/java/io/morin/archicode/cli/CalmExportTest.java').includes(
      '"node_modules/@finos/calm-cli/dist/index.js"'
    )
  );
  const block = job('Java');
  assert.match(block, /^ {10}\.\/mvnw verify \\$/m);
  assert.doesNotMatch(block, /maven\.test\.skip|skipTests|-Dtest=/);
  assert.match(block, /needs\.Changes\.outputs\.java == 'true'/);
  assert.match(read('pom.xml'), /<exec executable="npm"[^>]*>\s*<arg value="ci" \/>/);

  // the workflow runs on a push to main, where the filter below leaves no job out
  assert.match(WORKFLOW, /^on:\n {2}push:\n {4}branches: \[main\]$/m);

  const { decide } = await import(pathToFileURL(path.join(REPO, 'scripts/changes.mjs')).href);
  for (const file of [
    'src/main/java/io/morin/archicode/cli/ArchiCode.java',
    'src/main/resources/guide/guide.md',
    'src/main/rust/viewpoint-kernel/src/lib.rs',
    'pom.xml',
    'package.json',
    'package-lock.json',
    'src/doc/examples/domain_plateaus/.archicode.yaml',
    'src/test/resources/brightcart/layered/.archicode.yaml',
    'src/test/workspaces/case_a.yaml',
    'docs/architecture/.archicode.yaml',
    'src/test/java/io/morin/archicode/cli/CalmExportTest.java',
    '.github/workflows/ci-build.yaml'
  ]) {
    assert.equal((await decide({ event: 'pull_request', files: [file] })).java, true, file);
  }
  assert.equal((await decide({ event: 'push', files: ['README.md'] })).java, true);
});
