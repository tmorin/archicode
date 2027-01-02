---
form: 1
title: "The editor cuts a relationship tag that holds a comma"
from: 20270101-an-architect-opens-in-2a2e-r01
at: 2027-01-02T13:33:31.449Z
why: found-on-the-way
---
In any workspace, editing the tags of a relationship in the editor splits the text at every comma, so a value that holds one is cut (`src/main/editor/presentation/element-form.js`, `parseCommaKvList`). This run avoids it for kept values by encoding them, and does not fix it.
