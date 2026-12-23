// A press that a redraw of the page's own would cross. Once a served folder is open, the page probes the storage of the browser and
// draws itself again, with nothing asked by the user. A redraw replaces every button, and a browser sends no click for a button that is
// gone when the pointer is released: the redraw waits for the release. The probe is held back here, so that it ends during the press.

const { test, expect } = require('./fixtures');

// Holds the opening of the database of the browser workspaces until the page calls `letProbeEnd()`.
function holdProbe() {
  const open = indexedDB.open.bind(indexedDB);
  const ended = new Promise((resolve) => (window.letProbeEnd = resolve));
  indexedDB.open = (name, version) => {
    if (name !== 'archicode-browser-workspaces') return open(name, version);
    const held = {};
    ended.then(() => {
      const request = open(name, version);
      for (const event of ['onupgradeneeded', 'onsuccess', 'onerror']) {
        request[event] = (e) => {
          held.result = request.readyState === 'done' && !request.error ? request.result : undefined;
          held.error = request.error;
          if (held[event]) held[event](e);
        };
      }
    });
    return held;
  };
}

// Presses the button Elements while the probe ends, and returns that very button.
async function pressElementsAcrossTheProbe(page, url) {
  await page.addInitScript(holdProbe);
  await page.goto(url);
  await expect(page.locator('g.dg-node').first()).toBeVisible();
  const elements = page.locator('[data-action="set-page"]', { hasText: 'Elements' });
  const pressed = await elements.elementHandle();
  await elements.hover();
  await page.mouse.down();
  await page.evaluate(() => window.letProbeEnd());
  await expect.poll(() => page.evaluate('browserStoreState')).toBe('ready');
  return pressed;
}

test('a click is kept when the page has something to redraw between the press and the release', async ({
  page,
  serve
}) => {
  const server = await serve('domain_plateaus');
  await pressElementsAcrossTheProbe(page, server.url);
  await page.mouse.up();

  await expect(page.locator('[data-action="set-page"]', { hasText: 'Elements' })).toHaveAttribute(
    'aria-pressed',
    'true'
  );
  await expect(page.locator('[data-action="select-element"]', { hasText: 'Shop' }).first()).toBeVisible();
});

test('the redraw that waited is made when the press ends elsewhere and clicks nothing', async ({ page, serve }) => {
  const server = await serve('domain_plateaus');
  const pressed = await pressElementsAcrossTheProbe(page, server.url);
  expect(await pressed.evaluate((el) => el.isConnected)).toBe(true);
  await page.mouse.move(5, 700);
  await page.mouse.up();

  await expect.poll(() => pressed.evaluate((el) => el.isConnected)).toBe(false);
  await expect(page.locator('[data-action="set-page"]', { hasText: 'Applications' })).toHaveAttribute(
    'aria-pressed',
    'true'
  );
});
