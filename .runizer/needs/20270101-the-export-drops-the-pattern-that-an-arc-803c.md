---
form: 1
title: "The export drops the pattern that an architecture names as `$schema`"
from: 20270101-an-architect-opens-in-2a2e-r02
at: 2027-01-02T13:33:31.742Z
why: found-on-the-way
---
10 of the 36 official examples, all conference ones, name a pattern as their `$schema`. The export writes the CALM 1.4 schema in its place, which D2 allows and the import warns about, so the official tool no longer checks the exported document against its pattern. D2 was not confirmed by the human: if 'says the same thing' should keep the pattern, that is a change to the export.
