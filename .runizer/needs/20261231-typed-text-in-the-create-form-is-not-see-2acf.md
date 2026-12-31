---
form: 1
title: "Typed text in the create form is not seen as a draft"
from: 20261231-in-the-editor-served-by-the-5a3f
at: 2026-12-31T08:22:52.593Z
why: found-on-the-way
---
`handleAppInput` sets `draftTyped` for `.element-edition-form`, `.settings-view` and `.file-view` only, so leaving or redrawing `.create-element-form` drops what was typed without asking. Read in the code, not run.
