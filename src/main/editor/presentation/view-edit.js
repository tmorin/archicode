// ---- Editing a view from its page in the Library ----
// The attributes of a view are controls on its page (run 0029, TDD-0029). An edit changes the entry of the view in memory: it is marked
// changed like any entry (its manifest is re-serialised, "modified" shows, "Save all changes" writes it, "Cancel" gives it up), the
// page's recipe is built from that entry, so the diagram follows. Nothing the Map and Elements read is involved.

/** The view the page of the Library shows now (the Views side, a view open), or null. */
function libraryPageView() {
  return currentPerspective === 'library' && libraryTab === 'views' ? findSavedView(selectedViewId) : null;
}

function refuseViewEdit(view, field, text, typed) {
  viewEditNotice = { view: view.id, field, text, typed: typed === undefined ? null : String(typed) };
  return false;
}

/**
 * Applies `change(view, properties)` to the view of the page. `change` returns false when nothing changed (the same value, or a refusal said with
 * `refuseViewEdit`): then the view is not marked and the page is only redrawn to say the refusal. `later`: redraw a moment later. Returns whether the view changed.
 */
function editSavedView(change, later) {
  const view = libraryPageView();
  if (!view) return false;
  if (!isPlainObject(view.properties)) view.properties = {};
  viewEditNotice = null;
  const changed = change(view, view.properties) !== false;
  if (changed) markEntryChanged(view);
  if (!changed && !viewEditNotice) return false;
  if (later) {
    // see handleViewFieldChange: the button that is being pressed is still there, and "Save all changes" is already lit
    if (changed) syncSaveAllButtonsInPlace();
    setTimeout(() => {
      if (libraryPageView() === view) requestRedraw();
    }, 250);
  } else {
    requestRedraw();
  }
  return changed;
}

/** The kind of diagram a viewpoint draws: it decides the defaults of the texts. */
function viewKindOf(view) {
  return view.viewpoint === 'map' ? 'map' : 'elements';
}

/**
 * The layer a view draws, or a step that carries its own recipe, or a view definition: `technology` or else `application`, and the `layer` is read in any case, as the command
 * line reads it (`layer: Technology` is the technology layer, wave 016 run 0108, issue #108). The one place the page reads the `layer` of a view; what is written is never changed
 * by it (a view is not rewritten because of the case of its layer).
 */
function viewLayerOf(view) {
  return entryLayerOf(view ? view.layer : undefined);
}

/** The texts a view draws: what it says, else the defaults of its kind of diagram. */
function shownTextsOf(view) {
  const properties = isPlainObject(view.properties) ? view.properties : {};
  const defaults = DIAGRAM_SHOW_DEFAULTS[viewKindOf(view)];
  const shows = {};
  for (const name of DIAGRAM_SHOW_NAMES)
    shows[name] = typeof properties[name] === 'boolean' ? properties[name] : defaults[name];
  return shows;
}

/** A text of a view: the default of its kind of diagram is no choice, so it is not kept (the canonical form of the view). */
// `layout` (wave 027, run 0202) stands after the parts of a Map: the first array literal holds every key but the parts and the texts, as the guide's test reads it
const VIEW_PROPERTY_ORDER = ['element', 'pinned', 'hidden', 'opened', 'links', 'facet', 'hide-unlinked', 'layout']
  .flatMap((key) => (key === 'layout' ? MAP_PARTS.concat(key) : [key]))
  .concat(DIAGRAM_SHOW_NAMES);

/**
 * Writes a property of a view. One the view already has keeps its place; one it has not (a default that an earlier edit took out, written again)
 * goes where the editor writes it, before the first property that follows it in that order, so that a property put back is not moved to the end
 * of the file. A key the editor does not know goes last.
 */
function putViewProperty(properties, key, value) {
  if (Object.prototype.hasOwnProperty.call(properties, key)) {
    properties[key] = value;
    return;
  }
  const rank = VIEW_PROPERTY_ORDER.indexOf(key);
  const keys = Object.keys(properties);
  const before = rank < 0 ? undefined : keys.find((other) => VIEW_PROPERTY_ORDER.indexOf(other) > rank);
  if (before === undefined) {
    properties[key] = value;
    return;
  }
  const kept = keys.map((other) => [other, properties[other]]);
  for (const other of keys) delete properties[other];
  for (const [other, current] of kept) {
    if (other === before) properties[key] = value;
    properties[other] = current;
  }
}

function setViewShow(view, name, value) {
  const properties = view.properties;
  if (value === DIAGRAM_SHOW_DEFAULTS[viewKindOf(view)][name]) {
    if (!(name in properties)) return false;
    delete properties[name];
    return true;
  }
  if (properties[name] === value) return false;
  putViewProperty(properties, name, value);
  return true;
}

/** Sets the `layout.columns` of a view; none, or the value the workspace gives, takes the key out (a value equal to the default is not remembered). True when the view changed. */
function setViewLayout(view, columns) {
  const properties = view.properties;
  const inherited = workspaceColumnsOf(String(view.viewpoint));
  if (columns === null || columns === undefined || columns === inherited) {
    if (!('layout' in properties)) return false;
    delete properties.layout;
    return true;
  }
  const current = properties.layout;
  if (isPlainObject(current) && current.columns === columns && Object.keys(current).length === 1) return false;
  putViewProperty(properties, 'layout', { columns });
  return true;
}

function setViewHideUnlinked(view, value) {
  const properties = view.properties;
  if (!value) {
    if (!('hide-unlinked' in properties)) return false;
    delete properties['hide-unlinked'];
    return true;
  }
  if (properties['hide-unlinked'] === true) return false;
  putViewProperty(properties, 'hide-unlinked', true);
  return true;
}

/** Draws (or leaves out) the applications or the relationships of a Map view of the technology layer: drawn is the default, so only `false` is written (issue #107). */
function setViewMapPart(view, part, drawn) {
  if (view.viewpoint !== 'map' || !MAP_PARTS.includes(part)) return false;
  const properties = view.properties;
  if (drawn) {
    if (!(part in properties)) return false;
    delete properties[part];
    return true;
  }
  if (properties[part] === false) return false;
  putViewProperty(properties, part, false);
  return true;
}

/** Writes the whole list of the open boxes of a Map view (Fold all writes none, Unfold all the union); sorted, and removed when empty. */
function setViewOpened(view, references) {
  if (view.viewpoint !== 'map') return false;
  const properties = view.properties;
  const wanted = Array.from(new Set(references.map(String))).sort();
  const current = stringList(properties.opened);
  if (!wanted.length) {
    if (!('opened' in properties)) return false;
    delete properties.opened;
    return true;
  }
  if (current.length === wanted.length && current.every((reference, i) => reference === wanted[i])) return false;
  putViewProperty(properties, 'opened', wanted);
  return true;
}

function setViewFacet(view, name) {
  const properties = view.properties;
  if (!name) {
    if (!('facet' in properties)) return false;
    delete properties.facet;
    return true;
  }
  if (properties.facet === name) return false;
  if (!AppState.workspace.settings.facets.customs.some((facet) => facet.name === name))
    return refuseViewEdit(view, 'facet', '“' + name + '” is not a facet of the workspace.', name);
  putViewProperty(properties, 'facet', name);
  return true;
}

/** The element a view is about (the element viewpoints). A reference that is not an element of the view's layer is refused. */
function setViewElement(view, reference) {
  if (view.viewpoint === 'map') return false;
  const layer = viewLayerOf(view);
  const wanted = String(reference).trim();
  if (!wanted) return refuseViewEdit(view, 'element', 'Type the reference of an element.', reference);
  if (!AppState.index[layer].has(wanted))
    return refuseViewEdit(view, 'element', '“' + wanted + '” is not an element of the ' + layer + ' layer.', wanted);
  if (view.properties.element === wanted) return false;
  putViewProperty(view.properties, 'element', wanted);
  return true;
}

/**
 * The layer of a view. An element viewpoint: the element stays when it exists in the other layer, else the view needs one. The Map: the pinned, hidden
 * and open elements that are elements of the other layer stay, the others go (they named elements of the layer the Map no longer draws).
 */
function setViewLayer(view, layer) {
  if ((layer !== 'application' && layer !== 'technology') || viewLayerOf(view) === layer) return false;
  view.layer = layer;
  if (view.viewpoint === 'map') {
    for (const list of VIEW_LISTS) {
      if (!Array.isArray(view.properties[list])) continue;
      const kept = view.properties[list].filter((reference) => AppState.index[layer].has(reference));
      if (kept.length) view.properties[list] = kept;
      else delete view.properties[list];
    }
    if (layer === 'technology') {
      delete view.properties.links; // the relationships a Map is narrowed to are the application layer's alone (issue #143)
      delete view.properties.highlight;
    }
    if (layer !== 'technology') for (const part of MAP_PARTS) delete view.properties[part]; // only the Map of the technology layer draws the applications and the relationships of the model (issue #107)
  } else if (typeof view.properties.element !== 'string' || !AppState.index[layer].has(view.properties.element))
    delete view.properties.element;
  return true;
}

/**
 * The viewpoint. Between the three element viewpoints only the viewpoint changes. To the Map the element becomes the pinned element (the Map is the one
 * of the layer of the view); back from it the first pinned element becomes the element and the Map's lists go. What the view showed of the texts is kept:
 * the two kinds of diagram have other defaults.
 */
function setViewViewpoint(view, viewpoint) {
  if (viewpoint !== 'map' && !STORY_DIAGRAM_VIEWPOINTS.includes(viewpoint)) return false;
  if (view.viewpoint === viewpoint) return false;
  const properties = view.properties;
  const shows = shownTextsOf(view);
  if (viewpoint === 'map' && view.viewpoint !== 'map') {
    const element = properties.element;
    const pinned = typeof element === 'string' && element ? [element] : [];
    delete properties.element;
    if (pinned.length) putViewProperty(properties, 'pinned', pinned);
  } else if (viewpoint !== 'map' && view.viewpoint === 'map') {
    const first = stringList(properties.pinned).find((reference) => AppState.index[viewLayerOf(view)].has(reference)); // the first pin that is still an element, in the order of the file
    for (const key of ['pinned', 'hidden', 'opened', 'links', 'highlight'].concat(MAP_PARTS)) delete properties[key]; // the Map's own keys go with it
    if (first) putViewProperty(properties, 'element', first);
    else delete properties.element;
  }
  view.viewpoint = viewpoint;
  for (const name of DIAGRAM_SHOW_NAMES) setViewShow(view, name, shows[name]);
  return true;
}

const VIEW_LISTS = ['pinned', 'hidden', 'opened'];

/** The entry of a key made by `linkEntryKey`, or null. */
function linkEntryOfKey(key) {
  try {
    const parts = JSON.parse(String(key));
    if (!Array.isArray(parts) || typeof parts[0] !== 'string' || typeof parts[1] !== 'string') return null;
    const entry = { source: parts[0], destination: parts[1] };
    if (typeof parts[2] === 'string' && parts[2]) entry.label = parts[2];
    return entry;
  } catch {
    return null;
  }
}

/**
 * Adds a relationship to the `links` of a Map view of the application layer, or takes one out (the last one takes the key out). One that names no relationship of the model, or
 * is already there, is refused. The `highlight` is never touched.
 */
function setViewLink(view, entry, add) {
  return setViewLinkList(view, 'links', entry, add);
}

/** The same for the `highlight` of the view (run 0200, DEC-5); the `links` are never touched. */
function setViewHighlight(view, entry, add) {
  return setViewLinkList(view, 'highlight', entry, add);
}

function setViewLinkList(view, name, entry, add) {
  if (view.viewpoint !== 'map' || viewLayerOf(view) !== 'application' || !entry) return false;
  const key = linkEntryKey(entry);
  const items = Array.isArray(view.properties[name]) ? view.properties[name] : [];
  const isThis = (item) => isLinkEntry(item) && linkEntryKey(item) === key;
  if (add) {
    if (!linkEntryExists(entry, AppState.index.application)) return false;
    if (items.some(isThis)) return false;
    const written = { source: entry.source, destination: entry.destination };
    if (normalLinkLabel(entry.label)) written.label = normalLinkLabel(entry.label);
    putViewProperty(view.properties, name, items.concat([written]));
    return true;
  }
  if (!items.some(isThis)) return false;
  const rest = items.filter((item) => !isThis(item));
  if (rest.length) view.properties[name] = rest;
  else delete view.properties[name];
  return true;
}

/** Adds an element of the layer of the view to the pinned, hidden or opened elements of a Map view, or takes one out. A reference that is not an element of that layer is refused. */
function setViewListItem(view, list, reference, add) {
  if (view.viewpoint !== 'map' || !VIEW_LISTS.includes(list)) return false;
  const items = stringList(view.properties[list]);
  const wanted = String(reference).trim();
  if (add) {
    if (!wanted) return false;
    if (!AppState.index[viewLayerOf(view)].has(wanted))
      return refuseViewEdit(
        view,
        list,
        '“' + wanted + '” is not an element of the ' + viewLayerOf(view) + ' layer.',
        wanted
      );
    if (items.includes(wanted)) return refuseViewEdit(view, list, '“' + wanted + '” is already there.', wanted);
    putViewProperty(view.properties, list, items.concat(wanted));
    return true;
  }
  if (!items.includes(wanted)) return false;
  const rest = items.filter((item) => item !== wanted);
  if (rest.length) view.properties[list] = rest;
  else delete view.properties[list];
  return true;
}

/**
 * A control of the form of a view was changed (a select, a checkbox, a text committed by Enter or by leaving it). A text committed by leaving
 * it for another control is applied at once but redrawn a moment later: the redraw replaces the controls, and the click that made the text
 * lose the focus (Save all changes, a tab, a button) must still land on the control it was made on. `immediate`: redraw now.
 */
function handleViewFieldChange(control, immediate) {
  const field = control.getAttribute('data-view-field');
  const list = control.getAttribute('data-view-list');
  if (control.getAttribute('data-view-link') === 'add') {
    const chosen = control.value;
    control.value = '';
    pendingFocusSelector = '#view-edit-add-links';
    return editSavedView((view) =>
      setViewLink(
        view,
        chosen.startsWith('#') ? viewLinkChoices(view.properties)[Number(chosen.slice(1))] : linkEntryOfKey(chosen),
        true
      )
    );
  }
  if (control.getAttribute('data-view-highlight') === 'add') {
    const chosen = control.value;
    control.value = '';
    pendingFocusSelector = '#view-edit-add-highlight';
    return editSavedView((view) =>
      setViewHighlight(
        view,
        chosen.startsWith('#')
          ? viewLinkChoices(view.properties, 'highlight')[Number(chosen.slice(1))]
          : linkEntryOfKey(chosen),
        true
      )
    );
  }
  const active = typeof document !== 'undefined' ? document.activeElement : null;
  // the focus is on another control already, or a pointer button is down on something else: the text is being left by a click that is not over
  // yet (Firefox says the focus is on the body while the field loses it, and a redraw then replaces the button before its click)
  const pressed =
    !!pointerPressedOn && pointerPressedOn !== control && !(control.contains && control.contains(pointerPressedOn));
  const left = pressed || (!!active && active !== control && active !== document.body);
  if (control.id && !left) pendingFocusSelector = '#' + control.id;
  const isText = control.tagName === 'INPUT' && control.type === 'text';
  const later = isText && left && !immediate;
  let changed;
  const apply = (change) => {
    changed = editSavedView(change, later);
  };
  if (list) {
    const reference = control.value;
    control.value = '';
    apply((view) => setViewListItem(view, list, reference, true));
  } else if (field === 'viewpoint') apply((view) => setViewViewpoint(view, control.value));
  else if (field === 'layer') apply((view) => setViewLayer(view, control.value));
  else if (field === 'element') apply((view) => setViewElement(view, control.value));
  else if (field === 'facet') apply((view) => setViewFacet(view, control.value));
  else if (field === 'layout:columns') {
    if (control.value === 'invalid') return false; // the entry that says what the view holds, not a choice
    const columns = control.value === '' ? null : Number(control.value);
    if (columns === null || Number.isInteger(columns)) apply((view) => setViewLayout(view, columns));
  } else if (field === 'hide-unlinked') apply((view) => setViewHideUnlinked(view, !!control.checked));
  else if (field && field.startsWith('part:') && MAP_PARTS.includes(field.slice(5)))
    apply((view) => setViewMapPart(view, field.slice(5), !!control.checked));
  else if (field && field.startsWith('show:') && DIAGRAM_SHOW_NAMES.includes(field.slice(5)))
    apply((view) => setViewShow(view, field.slice(5), !!control.checked));
  return changed;
}

/**
 * A text typed in a field of the form of a view is applied when the field is left, and the click that leaves it may be on Save all changes:
 * a disabled button takes no click, and the edit lights it only after the click is lost. So Save is lit, where it is, as soon as something is
 * typed. If the text turns out to be refused or unchanged, the next redraw dims it again.
 */
function lightSaveForTypedViewText() {
  const button = document.querySelector('[aria-label="Changes"] [data-action="save-all-changes"]');
  if (!button || !button.disabled || saveInFlight) return;
  button.disabled = false;
  button.title = 'Applies what you typed, then writes it to disk.';
}

/**
 * Runs `redraw` now, or once the pointer button that is down is released. For what arrives by itself (the storage was probed, a script was loaded): no action of the user asked for
 * it, and a redraw replaces every control, so the browser would send no click for the one being pressed.
 */
let redrawsAfterPress = [];
function whenPointerIsUp(redraw) {
  if (pointerPressedOn === null) redraw();
  else redrawsAfterPress.push(redraw);
}

/** What a pointer button is down on, from its press to its release (null otherwise): a field that loses its focus to a click says so by it. */
let pointerPressedOn = null;
function notePointer(e) {
  pointerPressedOn = e.type === 'pointerdown' ? e.target : null;
  if (pointerPressedOn !== null || redrawsAfterPress.length === 0) return;
  const waiting = redrawsAfterPress;
  redrawsAfterPress = [];
  setTimeout(() => waiting.forEach(whenPointerIsUp), 0); // the click comes with the release: it is handled first
}
document.addEventListener('pointerdown', notePointer, true);
document.addEventListener('pointerup', notePointer, true);
document.addEventListener('pointercancel', notePointer, true);

/**
 * The Columns list of the toolbar (wave 027, run 0202, DEC-4): on the page of a view it edits the view, as the four texts do; elsewhere it sets the toolbar level of the diagram on screen.
 * A choice equal to what the lower levels give is no choice (null). View state: no `modelsChanged()`.
 */
function chooseColumns(text) {
  const columns = text === '' ? null : Number(text);
  if (columns !== null && !Number.isInteger(columns)) return;
  if (currentPerspective === 'library') {
    editSavedView((view) => setViewLayout(view, columns));
    return;
  }
  const record = mapIsShown() ? null : findElementRecord(elementSelection().key);
  const viewpoint = mapIsShown() ? 'map' : record ? effectiveDiagramViewpoint(record) : null;
  if (viewpoint === null) return;
  diagramColumns = columns === workspaceColumnsOf(viewpoint) ? null : columns;
  requestRedraw();
}

/** Delegated `change` listener: the form of a view on its page, the list of Settings. (The menu of the steps of a story is the player's, `handleStoryPlayerChange`.) */
function handleAppChange(e) {
  if (e.target && e.target.getAttribute && e.target.getAttribute('data-action') === 'set-columns') {
    chooseColumns(e.target.value);
    return;
  }
  if (handleMapLinksControl(e.target)) return; // the kind and "Ticked only" of the list of relationships
  if (e.target.matches && e.target.matches('[data-story-step-highlight]')) {
    const chosen = e.target.value;
    e.target.value = '';
    setStepHighlight(
      e.target.getAttribute('data-story'),
      Number(e.target.getAttribute('data-step')),
      linkEntryOfKey(chosen),
      true
    );
    return;
  }
  if (e.target && e.target.matches && e.target.matches('[data-settings-current]')) {
    chooseCurrentPlateau(e.target);
    return;
  }
  const control =
    e.target && e.target.closest
      ? e.target.closest('[data-view-field], [data-view-list], [data-view-link], [data-view-highlight]')
      : null;
  if (control) handleViewFieldChange(control);
}

/** A text field of a story, typed in: the model follows at once (there is no form to apply), and "Save all changes" lights up. */
function updateStoryField(field) {
  const story = findStory(field.getAttribute('data-story'));
  if (!story) return;
  const name = field.getAttribute('data-story-field');
  const value = field.value;
  let target = story;
  let key = name;
  if (name === 'step-text') {
    target = Array.isArray(story.steps) ? story.steps[Number(field.getAttribute('data-step'))] : null;
    key = 'text';
  } else if (name !== 'name' && name !== 'description') {
    return;
  }
  if (!isPlainObject(target)) return;
  if (value === '') delete target[key];
  else target[key] = value;
  markEntryChanged(story);
  refreshSaveAllButton();
}
