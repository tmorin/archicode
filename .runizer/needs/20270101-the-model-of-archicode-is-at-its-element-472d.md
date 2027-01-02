---
form: 1
title: "The model of ArchiCode is at its element limit"
from: 20270101-an-architect-opens-in-2a2e-r01
at: 2027-01-02T13:33:31.482Z
why: found-on-the-way
---
`docs/architecture` holds 50 elements by a count of its ids, and `architecture-model.test.js` allows at most 50: the next command or part cannot be added as an element without raising the limit or merging elements.
