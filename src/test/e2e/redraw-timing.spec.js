// The timing of a redraw of the editor on the harbour pair of `replaces-large-pair` (591 elements): seven moves, each from a fresh
// load of the page so that a first visit stays a first visit, and the load of the page with and without the CodeMirror asset.
// Each figure is the median of five fresh loads after one discarded load, printed as one JSON line and written to
// target/e2e/redraw-timing.json. The spec asserts the structure (a drawing is shown, an unfold draws more boxes than a fold) and
// never a time: a ceiling in milliseconds fails on a busy machine.
//
// The moves: (a) unfold, first; (b) fold, revisit (the state drawn at the load); (c) unfold again, revisit; (d) the Environments
// Map, first; (e) back to the Applications Map, revisit; (f) the other viewpoint tab of one selected element, first; (g) back,
// revisit. A move ends when the new `#diagram-canvas svg` is in the document and two animation frames were painted after it.

const fs = require('node:fs');
const path = require('node:path');
const { test, expect } = require('./fixtures');
const { ROOT } = require('./harness');

const HARBOUR = path.join(ROOT, 'src', 'test', 'resources', 'replaces-large-pair');
const ADDRESS = '#/timeline/applications?plateau=after-declared&compare=other:before';
const ELEMENT_HASH = '#/timeline/elements?plateau=after-declared&compare=other:before&ref=quay-maintenance';
const REPEATS = 5;
const OUT = path.join(ROOT, 'target', 'e2e', 'redraw-timing.json');

function harbourFiles() {
  const files = {};
  const walk = (relative) => {
    for (const entry of fs.readdirSync(path.join(HARBOUR, relative), { withFileTypes: true })) {
      const child = path.join(relative, entry.name);
      if (entry.isDirectory()) {
        walk(child);
      } else if (entry.name !== 'generate.mjs') {
        files[child] = fs.readFileSync(path.join(HARBOUR, child), 'utf8');
      }
    }
  };
  walk('');
  return files;
}

const median = (values) => {
  const sorted = [...values].sort((x, y) => x - y);
  return sorted[Math.floor(sorted.length / 2)];
};

// Runs inside the page: marks the drawing there is, runs `act`, waits for another drawing and two painted frames; resolves with ms and boxes.
async function timedMove(page, move) {
  return page.evaluate(async (what) => {
    const act = () => {
      if (what.click) document.querySelector(what.click).click();
      else location.hash = location.hash.replace(what.from, what.to);
    };
    const old = document.querySelector('#diagram-canvas svg');
    if (old) old.setAttribute('data-old', '1');
    const start = performance.now();
    act();
    await new Promise((resolve, reject) => {
      const deadline = start + 60000;
      const poll = () => {
        const now = document.querySelector('#diagram-canvas svg');
        if (now && !now.hasAttribute('data-old')) resolve();
        else if (performance.now() > deadline) reject(new Error('no new drawing after 60 s'));
        else requestAnimationFrame(poll);
      };
      poll();
    });
    await new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve)));
    return {
      ms: performance.now() - start,
      boxes: document.querySelectorAll('#diagram-canvas g.dg-node').length
    };
  }, move);
}

const clickAction = (action) => ({ click: `[data-action="${action}"]` });
const clickTab = (tab) => ({ click: `[data-action="set-element-tab"][data-tab="${tab}"]` });

async function firstDrawing(page) {
  await expect(page.locator('#diagram-canvas svg g.dg-node').first()).toBeVisible({ timeout: 60000 });
  await page.evaluate(() => new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve))));
}

// The page offered by `#/timeline/environments` is the Map of the technology layer: a fresh address inside the same page.
async function openOtherMap(page, name, record) {
  record(name, await timedMove(page, { from: '/timeline/applications', to: '/timeline/environments' }));
  record(
    'e_applications_revisit',
    await timedMove(page, { from: '/timeline/environments', to: '/timeline/applications' })
  );
}

// The tabs of one selected element: Overview and Detailed.
async function tabMoves(page, record) {
  await page.goto(page.url().split('#')[0] + ELEMENT_HASH);
  // the page opens on its Details tab: the Overview is drawn first, not timed, so that the Detailed tab is a state never drawn
  await page.locator('[data-action="set-element-tab"][data-tab="overview"]').click();
  await firstDrawing(page);
  const detailed = page.locator('[data-action="set-element-tab"][data-tab="detailed"]');
  await expect(detailed).toBeVisible();
  record('f_detailed_first', await timedMove(page, clickTab('detailed')));
  record('g_overview_revisit', await timedMove(page, clickTab('overview')));
}

test.describe('the timing of a redraw', () => {
  test.skip(({ browserName }) => browserName !== 'chromium', 'the figures are those of Chromium');

  test('seven moves and two loads on the harbour pair, median of five fresh loads', async ({ page, serve }) => {
    test.setTimeout(900000);
    // a big unfold asks first (window.confirm); the reader says yes
    page.on('dialog', (dialog) => dialog.accept());
    const server = await serve(null, harbourFiles());
    const url = `${server.url}${ADDRESS}`;

    // the seven moves
    const runs = [];
    for (let repeat = 0; repeat <= REPEATS; repeat += 1) {
      await page.goto(url);
      await firstDrawing(page);
      const figures = {};
      const boxes = {};
      const record = (name, result) => {
        figures[name] = result.ms;
        boxes[name] = result.boxes;
      };
      const folded = await page.locator('#diagram-canvas g.dg-node').count();
      record('a_unfold_first', await timedMove(page, clickAction('unfold-all')));
      record('b_fold_revisit', await timedMove(page, clickAction('fold-all')));
      record('c_unfold_revisit', await timedMove(page, clickAction('unfold-all')));
      expect(boxes.a_unfold_first, 'an unfold draws more boxes than the fold').toBeGreaterThan(folded);
      expect(boxes.b_fold_revisit).toBe(folded);
      expect(boxes.c_unfold_revisit).toBe(boxes.a_unfold_first);
      await openOtherMap(page, 'd_environments_first', record);
      await page.goto(url);
      await firstDrawing(page);
      await tabMoves(page, record);
      if (repeat > 0) runs.push(figures);
    }
    const moves = {};
    for (const name of Object.keys(runs[0])) {
      const values = runs.map((run) => run[name]);
      moves[name] = {
        label: name.endsWith('_first') ? 'first' : 'revisit',
        median_ms: Math.round(median(values)),
        all_ms: values.map(Math.round)
      };
    }

    // the two loads: time to the first drawing, with and without the CodeMirror asset
    const loads = { with_codemirror: [], without_codemirror: [] };
    for (const mode of ['with_codemirror', 'without_codemirror']) {
      for (let repeat = 0; repeat <= REPEATS; repeat += 1) {
        const context = await page.context().browser().newContext();
        const fresh = await context.newPage();
        if (mode === 'without_codemirror') {
          await fresh.route('**/assets/codemirror.js*', (route) => route.abort());
        }
        await fresh.addInitScript(() => {
          window.__firstDrawingMs = null;
          const seen = () => {
            if (window.__firstDrawingMs === null && document.querySelector('#diagram-canvas svg g.dg-node')) {
              window.__firstDrawingMs = -1;
              requestAnimationFrame(() => requestAnimationFrame(() => (window.__firstDrawingMs = performance.now())));
            }
          };
          new MutationObserver(seen).observe(document, { childList: true, subtree: true });
        });
        await fresh.goto(url);
        await fresh.waitForFunction(() => window.__firstDrawingMs > 0, null, { timeout: 60000 });
        const ms = await fresh.evaluate(() => window.__firstDrawingMs);
        const cm = await fresh.evaluate(() => typeof window.CM !== 'undefined');
        expect(cm, `window.CM is ${mode === 'with_codemirror' ? '' : 'not '}defined`).toBe(mode === 'with_codemirror');
        if (repeat > 0) loads[mode].push(ms);
        await context.close();
      }
    }
    const loadFigures = {};
    for (const mode of Object.keys(loads)) {
      loadFigures[mode] = { median_ms: Math.round(median(loads[mode])), all_ms: loads[mode].map(Math.round) };
    }

    const result = { fixture: 'replaces-large-pair', repeats: REPEATS, moves, loads: loadFigures };
    fs.mkdirSync(path.dirname(OUT), { recursive: true });
    fs.writeFileSync(OUT, `${JSON.stringify(result, null, 2)}\n`);
    console.log(`redraw-timing ${JSON.stringify(result)}`);
  });
});
