// =====================================================================
// The types of nodes (`settings.node-types`) and what is said about them: three sentences, the ones of `NodeTypes.java` word for word (the cases are in
// `node-type-cases.json`, read by `NodeTypeCasesTest` and `node-types.test.js`), and a fourth about a declared shape, with the look of a type (`nodeTypeLookOf`, the cases
// are in `node-type-look-cases.json`, read by `NodeTypeLookCasesTest` and `node-type-looks.test.js`). A type that is not declared is a warning, an element held by a type that does not
// hold it is an error, a declared type with no `label` is an error told before any element is looked at. A workspace that declares no type is checked for nothing.
// =====================================================================

/** The built-in types, which are the kinds of the elements (`NodeTypes.BUILT_IN`). */
const BUILT_IN_NODE_TYPES = ['solution', 'system', 'container', 'component', 'person', 'environment', 'node'];

/** The declared types of the settings as a Map name -> its declaration (an object, or null for a name with nothing under it). */
function declaredNodeTypesOf(settings) {
  const raw = settings && settings.nodeTypes;
  const out = new Map();
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) return out;
  for (const name of Object.keys(raw)) out.set(name, raw[name] && typeof raw[name] === 'object' ? raw[name] : null);
  return out;
}

/** The type of a node of a graph: the one it writes, else its kind. */
function effectiveNodeType(node) {
  return typeof node.type === 'string' ? node.type : String(node.kind);
}

/** The declared types that have no `label`, one sentence each, sorted by type (`NodeTypes.labelProblems`). */
function nodeTypeLabelProblems(settings) {
  return Array.from(declaredNodeTypesOf(settings))
    .filter(([, declaration]) => !declaration || declaration.label === undefined || declaration.label === null)
    .map(([name]) => name)
    .sort(compareUnits)
    .map((name) => 'the type `' + name + '` of `settings.node-types` has no `label`');
}

/** The five words a declared shape may be, in any letter case (`NodeTypes.SHAPES`). */
const NODE_TYPE_SHAPES = ['database', 'node', 'person', 'queue', 'rectangle'];

/** The declared shapes that are not one of the five words, one sentence each, sorted by type (`NodeTypes.shapeProblems`). */
function nodeTypeShapeProblems(settings) {
  return Array.from(declaredNodeTypesOf(settings))
    .filter(
      ([, declaration]) =>
        declaration &&
        declaration.shape !== undefined &&
        declaration.shape !== null &&
        NODE_TYPE_SHAPES.indexOf(String(declaration.shape).toLowerCase()) === -1
    )
    .sort((a, b) => compareUnits(a[0], b[0]))
    .map(
      ([name, declaration]) =>
        'the shape `' +
        declaration.shape +
        '` of the type `' +
        name +
        '` of `settings.node-types` is not one of ' +
        quotedNames(NODE_TYPE_SHAPES)
    );
}

/** What the page tells about the declared types before any element is looked at: the labels, then the shapes. */
function nodeTypeDeclarationProblems(settings) {
  return nodeTypeLabelProblems(settings).concat(nodeTypeShapeProblems(settings));
}

/**
 * What an element draws with (`NodeTypes.lookOf`): `{ name, label, bracket, shape }` for the type it writes, else its kind. A built-in kind that the workspace does not
 * declare gives the strings of the kinds; `shape` is the declared word in lower case, or null.
 */
function nodeTypeLookOf(settings, element) {
  const name = effectiveNodeType(element || {});
  const declared = declaredNodeTypesOf(settings).get(name) || null;
  const labelled = declared !== null && declared.label !== undefined && declared.label !== null;
  const built = BUILT_IN_NODE_TYPES.indexOf(name) !== -1;
  return {
    name,
    label: labelled ? String(declared.label) : built ? name.charAt(0).toUpperCase() + name.slice(1) : name,
    bracket: labelled ? String(declared.label) : name,
    shape:
      declared !== null && declared.shape !== undefined && declared.shape !== null
        ? String(declared.shape).toLowerCase()
        : null
  };
}

function quotedNames(names) {
  return names.map((name) => '`' + name + '`').join(', ');
}

/**
 * The sentence of a type that its holder does not hold (`NodeTypes.java`, word for word), or null: `holderRecord` is the node that would hold `reference`, `type` the
 * effective type of the child, `where` the file of the child (left out of the sentence, with its parentheses, when it is empty or null: an element with no file yet).
 * Null too when the workspace declares no type or the holder's type declares no `holds`.
 */
function nodeTypeHeldProblem(settings, holderReference, holderRecord, reference, type, where) {
  if (!holderRecord) return null;
  const declaration = declaredNodeTypesOf(settings).get(effectiveNodeType(holderRecord));
  const holds = declaration && Array.isArray(declaration.holds) ? declaration.holds.map(String) : null;
  if (holds === null || holds.indexOf(type) !== -1) return null;
  const place = where ? '(in `' + where + '`) ' : '';
  return (
    'the type `' +
    type +
    '` of `' +
    reference +
    '` ' +
    place +
    'cannot be held by `' +
    holderReference +
    '` of type `' +
    effectiveNodeType(holderRecord) +
    '`, which holds ' +
    quotedNames(Array.from(new Set(holds)).sort(compareUnits))
  );
}

/** The types that the holder's type lists in `holds`, as written and without a repeat, or null when its type declares no `holds` (everything is held). */
function typesHeldBy(settings, holderRecord) {
  if (!holderRecord) return null;
  const declaration = declaredNodeTypesOf(settings).get(effectiveNodeType(holderRecord));
  if (!declaration || !Array.isArray(declaration.holds)) return null;
  return Array.from(new Set(declaration.holds.map(String)));
}

/** The rank of the effective type of a record among the declared types, in the order written; the count of declared types for a type not in the list. */
function declaredTypeRank(settings, record) {
  const names = Array.from(declaredNodeTypesOf(settings).keys());
  const at = names.indexOf(effectiveNodeType(record || {}));
  return at === -1 ? names.length : at;
}

/** The three letters of a row of a typed node: the first three of the label of its look (`nodeTypeLookOf`), in upper case. */
function typeAbbreviation(look) {
  return String(look.label).slice(0, 3).toUpperCase();
}

/**
 * What is said about the types of the elements of a graph: `{ errors, warnings }`, each sorted by element and then by sentence. `graph` is the graph of a plateau
 * (`{ application, technology }`), `roots` is `state.roots`, which knows the file of each manifest. Nothing when the workspace declares no type.
 */
function nodeTypeProblemsOf(settings, graph, roots) {
  const declared = declaredNodeTypesOf(settings);
  const out = { errors: [], warnings: [] };
  if (declared.size === 0) return out;
  const known = new Set(BUILT_IN_NODE_TYPES.concat(Array.from(declared.keys())));
  const names = Array.from(declared.keys())
    .filter((name) => BUILT_IN_NODE_TYPES.indexOf(name) === -1)
    .sort(compareUnits);
  const refs = graphReferencesOf(graph);
  const errors = [];
  const warnings = [];
  for (const layer of LAYER_NAMES) {
    for (const [reference, node] of refs[layer]) {
      const where = layerFileOf(roots, layer, reference);
      const place = where ? '(in `' + where + '`) ' : '';
      const type = effectiveNodeType(node);
      if (!known.has(type))
        warnings.push({
          element: reference,
          sentence:
            'the type `' +
            type +
            '` of `' +
            reference +
            '` ' +
            place +
            'is not declared in `settings.node-types`' +
            (names.length ? ' (declared: ' + quotedNames(names) + ')' : '')
        });
      const cut = reference.lastIndexOf('.');
      const holder = cut < 0 ? null : refs[layer].get(reference.slice(0, cut));
      const problem = holder
        ? nodeTypeHeldProblem(settings, reference.slice(0, cut), holder, reference, type, where)
        : null;
      if (problem !== null) errors.push({ element: reference, sentence: problem });
    }
  }
  const sentences = (found) =>
    found
      .sort((a, b) => compareUnits(a.element, b.element) || compareUnits(a.sentence, b.sentence))
      .map((entry) => entry.sentence);
  out.errors = sentences(errors);
  out.warnings = sentences(warnings);
  return out;
}
