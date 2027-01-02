'use strict';
// What "the editor opens a workspace with no mistake" means, for the tests that require it: shipped-files.test.js and
// calm-import-workspace.test.js.

/** What is wrong with the plateau the editor has just loaded, as sentences; none when it opened. */
function problemsOf(state) {
  const problems = [];
  if (state.fatalError) problems.push(state.fatalError);
  if (state.layerProblems) problems.push(...state.layerProblems); // the first layer of the chain of the plateau drawn that the command line refuses
  for (const f of state.manifestFiles) if (f.error) problems.push('`' + f.relPath + '` is not valid: ' + f.error);
  for (const d of state.duplicateReferences) problems.push(d.message);
  if (state.plateauTree) problems.push(...state.plateauTree.problems, ...state.plateauTree.redeclared); // the tree of the layered plateaus (run 0077)
  for (const f of state.unreadManifestFiles)
    problems.push('`' + f + '` is read by the command line and not by the editor');
  if (state.baseline && state.baseline.problem) problems.push(state.baseline.problem);
  return problems;
}

module.exports = { problemsOf };
