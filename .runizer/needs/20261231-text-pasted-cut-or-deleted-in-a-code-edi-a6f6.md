---
form: 1
title: "Text pasted, cut or deleted in a code editor is seen only by Export as CALM"
from: 20261231-in-the-editor-served-by-the-5a3f
at: 2026-12-31T08:22:52.602Z
why: found-on-the-way
---
CodeMirror handles these edits with no `input` event, so `draftTyped` stays false, and this change adds the text comparison (`codeEditorHoldsOtherText`) to the CALM button alone. `Save all changes` and `Cancel` stay disabled (`presentation/top-panel.js`), so a user told by the button to save first cannot, until they type a character. The question asked on leaving the form, `Export as a file` and the opening of a sample rely on the same flag (`composition/events.js`), so the pasted text can be lost without a word. Read in the code, not tried in a browser.
