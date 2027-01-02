---
form: 1
title: "A host that nothing holds still blocks a first plateau"
from: 20270101-an-architect-opens-in-2a2e-r06
at: 2027-01-02T13:33:31.692Z
why: found-on-the-way
---
An architecture imported alone writes such a host as a `node` at the top (`importer/CalmPlacement.java:386`). After a first plateau the workspace no longer loads, so the export writes nothing. The import says nothing about it: only the manual does, once this run is taken back (D115, not confirmed by you), and no check covers this shape. If you want a `warning:` line at import, that is a new need.
