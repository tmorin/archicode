---
form: 1
title: "Editing the tags of a relationship in the editor cuts values that hold a comma"
from: 20270101-an-architect-opens-in-2a2e
at: 2027-01-02T13:33:31.438Z
why: found-on-the-way
---
The tags of a relationship are one `k=v, comma-separated` field (src/main/editor/presentation/element-form.js). Once the user edits it, every value is split at its commas, so a hand-written tag such as `ports=80,443` is cut. The import avoids this by writing no comma in its own values; hand-written tags are still affected.
