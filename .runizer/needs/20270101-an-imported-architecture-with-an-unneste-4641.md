---
form: 1
title: "An imported architecture with an unnested host stops loading once it has a plateau"
from: 20270101-an-architect-opens-in-2a2e-r04
at: 2027-01-02T13:33:31.523Z
why: found-on-the-way
---
`import calm` of an architecture alone writes a host that nothing nests as a `node` at the top. After one plateau manifest is added by hand, `query graph --plateau baseline` exits 1: unknown kind `node` with no `header.parent` (known: environment). Seen in this step. This run settles it for timelines only (D63).
