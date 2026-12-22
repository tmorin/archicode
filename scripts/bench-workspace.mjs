// The synthetic workspaces of the bench: a deterministic application layer of exactly N = 1 + 11k elements, one person and k blocks of one
// system, two containers and eight components, each component with two relationships to other components. No saved view.
import fs from 'node:fs';
import path from 'node:path';

const BLOCK = 11;
const CONTAINERS = 2;
const COMPONENTS = 4; // per container
// The next component, and one of a later block (odd, so never the component itself, since the number of components is even).
const OFFSETS = [1, BLOCK];

function manifest(kind, content) {
  // JSON is YAML
  return JSON.stringify({ header: { kind: 'archicode.morin.io/' + kind, version: '1' }, content }, null, 2) + '\n';
}

function referenceOf(component) {
  const block = Math.floor(component / (CONTAINERS * COMPONENTS));
  const rest = component % (CONTAINERS * COMPONENTS);
  return `system_${block}.container_${Math.floor(rest / COMPONENTS)}.component_${rest % COMPONENTS}`;
}

function system(block, total) {
  const containers = [];
  for (let c = 0; c < CONTAINERS; c++) {
    const components = [];
    for (let p = 0; p < COMPONENTS; p++) {
      const index = (block * CONTAINERS + c) * COMPONENTS + p;
      components.push({
        kind: 'component',
        id: `component_${p}`,
        name: `Component ${block}.${c}.${p}`,
        relationships: OFFSETS.map((offset) => ({ destination: referenceOf((index + offset) % total), label: 'calls' }))
      });
    }
    containers.push({ kind: 'container', id: `container_${c}`, name: `Container ${block}.${c}`, elements: components });
  }
  return { id: `system_${block}`, name: `System ${block}`, elements: containers };
}

/** Writes a workspace of exactly `elements` elements (1 + 11k, k at least 1) into `folder`, created when missing. */
export function writeWorkspace(folder, elements) {
  const blocks = (elements - 1) / BLOCK;
  if (!Number.isInteger(blocks) || blocks < 1) throw new Error(`the number of elements is not 1 + 11k: ${elements}`);
  const manifests = path.join(folder, 'manifests');
  fs.mkdirSync(manifests, { recursive: true });
  fs.writeFileSync(
    path.join(folder, '.archicode.yaml'),
    `settings:\n  name: "Bench ${elements}"\n  manifests:\n    paths: ["manifests/**"]\n`
  );
  fs.writeFileSync(path.join(manifests, 'user.yaml'), manifest('person', { id: 'user', name: 'User' }));
  const total = blocks * CONTAINERS * COMPONENTS;
  for (let block = 0; block < blocks; block++)
    fs.writeFileSync(path.join(manifests, `system_${block}.yaml`), manifest('system', system(block, total)));
}
