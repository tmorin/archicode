---
form: 1
title: "The manual says `plateau fold` can refuse a timeline where a node comes back, and not one where nodes only move"
from: 20270101-an-architect-opens-in-2a2e-r05
at: 2027-01-02T13:33:31.658Z
why: found-on-the-way
---
The verification of r05 reproduced a refusal with moves only: `p` holds `q`, which holds `r`, the order is inverted, restored, kept and inverted again, no moment removes a node, and `plateau fold m1 --dry-run` exits 1. The sentence in `[[import-calm]]` of `src/doc/README.adoc` should say a node that moves or comes back. Not run again here.
