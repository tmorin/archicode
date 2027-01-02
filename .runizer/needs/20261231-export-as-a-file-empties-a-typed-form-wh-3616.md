---
form: 1
title: "Export as a file empties a typed form when it refuses"
from: 20261231-in-the-editor-served-by-the-5a3f
at: 2026-12-31T08:22:52.588Z
why: found-on-the-way
---
In a browser workspace, `workspace-export` with typed text sets the status line and calls `requestRedraw()` (`composition/events.js`), and a redraw draws the forms again from the model, so the typed text should be lost. Read in the code, not run.
