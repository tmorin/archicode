'use strict';
// The files of a folder of the typed application fixture (src/test/resources/application-typed), as startPage reads them with `only`: the workspace file under the name
// `.archicode.yaml` and every file of the folders `manifests` and `manifests-deep` that exist. The fixture is read only.
const fs = require('node:fs');
const path = require('node:path');

const ROOT = path.resolve(__dirname, '../../../..', 'src/test/resources/application-typed');

/** `folder` is `typed` or `twin`, `workspaceFile` the file that declares the workspace (`typed.archicode.yaml`, `typed-deep.archicode.yaml`, ...). */
function typedFixtureFiles(folder, workspaceFile) {
  const base = path.join(ROOT, folder);
  const files = { '.archicode.yaml': fs.readFileSync(path.join(base, workspaceFile), 'utf8') };
  const walk = (dir) => {
    for (const entry of fs.readdirSync(path.join(base, dir), { withFileTypes: true })) {
      const rel = dir + '/' + entry.name;
      if (entry.isDirectory()) walk(rel);
      else files[rel] = fs.readFileSync(path.join(base, rel), 'utf8');
    }
  };
  for (const dir of ['manifests', 'manifests-deep']) if (fs.existsSync(path.join(base, dir))) walk(dir);
  return files;
}

module.exports = { typedFixtureFiles };
