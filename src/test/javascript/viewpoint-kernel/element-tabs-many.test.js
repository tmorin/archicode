'use strict';
// The tabs of an element are marked with one kernel call (`computeMany`) and the same tabs are off as when one `compute` was made for each tab.
// Run with: node --test "src/test/javascript/**/*.test.js"
const test = require('node:test');
const assert = require('node:assert/strict');
const path = require('node:path');
const { createApp, makeDirHandle, run } = require('./harness');
const { openLayered } = require('./layered-folders');

const EXAMPLE = path.resolve(__dirname, '../../../doc/examples/domain_plateaus');
const facet = (name, jsonPath) => ({ name, hideUnlinked: false, actions: [{ operator: 'REMOVE', jsonPath }] });
const facets = [
  null,
  facet('by-id', "$.application..elements[?(@.id == 'catalog')]"),
  facet('whole-layer', '$.application.elements[*]'),
  {
    name: 'broken',
    hideUnlinked: false,
    actions: [{ operator: 'REMOVE', jsonPath: '$.application..elements[?(@.id ==' }]
  }
];

test('markElementTabs asks the kernel once for all the tabs and turns off the tabs a compute per tab would', async () => {
  const handle = makeDirHandle(EXAMPLE);
  const { sandbox, state } = await openLayered(createApp, null, null, {
    handle,
    name: 'domain_plateaus',
    kernel: false
  });
  const kernel = await sandbox.loadViewpointKernel();
  sandbox.drawPlateau('to-be');
  for (const own of facets) if (own) state.workspace.settings.facets.customs.push(own);
  run(
    sandbox,
    `globalThis.__calls = { compute: 0, computeMany: 0 };
     for (const name of ['compute', 'computeMany']) { const original = loadedKernel[name]; loadedKernel[name] = function (input) { __calls[name]++; return original.call(this, input); }; }`
  );
  const references = [...state.index.application.keys()];
  let checked = 0;
  let turnedOff = 0;
  for (const facetUsed of facets) {
    const oracle = (reference, tab) => {
      const record = state.index.application.get(reference);
      const out = kernel.compute(sandbox.buildKernelInput(tab, reference, { facet: facetUsed }).input);
      if (out.error)
        return (
          !!facetUsed &&
          !kernel.compute(sandbox.buildKernelInput(tab, reference, {}).input).error &&
          !/^(the facet path |unsupported facet action|invalid facet JSONPath|a facet cannot remove the whole|a facet left )/.test(
            out.error
          )
        );
      const ghosts = sandbox.buildDiagramGhosts(out, reference, 'application');
      return (
        !out.links.concat(ghosts.links).some((link) => !link.secondary) &&
        out.items.concat(ghosts.items).length <= 1 &&
        !!record
      );
    };
    run(sandbox, 'diagramFacet = ' + JSON.stringify(facetUsed && facetUsed.name) + ';');
    for (const reference of references) {
      state.selection = { kind: 'element', key: reference, mode: 'view' };
      run(sandbox, "currentPerspective = 'elements'; elementTab = 'details';");
      const list = ['details', 'overview', 'detailed', 'deep'].map((tab) => ({
        tab,
        disabled: false,
        title: '',
        getAttribute: () => tab
      }));
      sandbox.document.querySelector = () => ({ querySelectorAll: () => list });
      run(sandbox, '__calls.compute = 0; __calls.computeMany = 0;');
      await sandbox.markElementTabs();
      const calls = JSON.parse(JSON.stringify(run(sandbox, '__calls')));
      assert.equal(calls.computeMany, 1, reference);
      const record = state.index.application.get(reference);
      for (const entry of list) {
        if (entry.tab === 'details' || (entry.tab === 'detailed' && run(sandbox, 'LEAF_KINDS').includes(record.kind))) {
          assert.equal(entry.disabled, false);
          continue;
        }
        const expected = oracle(reference, entry.tab);
        if (facetUsed && facetUsed.name === 'broken')
          assert.equal(entry.disabled, false, 'a refused facet is an error, not an empty tab');
        else assert.equal(entry.disabled, expected, reference + ' ' + entry.tab + ' ' + (facetUsed && facetUsed.name));
        checked++;
        if (entry.disabled) {
          turnedOff++;
          assert.match(entry.title, /^Nothing to show: this element has no relationships here/);
        }
      }
    }
  }
  assert.ok(checked > 20 && turnedOff > 0, checked + ' checked, ' + turnedOff + ' off');
});
