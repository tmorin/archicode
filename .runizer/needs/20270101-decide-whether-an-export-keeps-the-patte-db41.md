---
form: 1
title: "Decide whether an export keeps the pattern that an imported architecture names in `$schema`"
from: 20270101-an-architect-opens-in-2a2e-r02
at: 2027-01-02T13:33:31.782Z
why: found-on-the-way
---
For the human: 10 of the 36 official examples name a pattern, not a CALM release, in `$schema` (9 qcon documents and conference-signup). The export writes the CALM 1.4 schema in its place, so the exported document no longer says which pattern it follows, and the official tool no longer checks it against that pattern. The import says so only with the line it prints for an older release. The round-trip test passes because D2, which you have not confirmed, leaves `$schema` out of "says the same thing". Either confirm this, or ask for the pattern to be kept and given back.
