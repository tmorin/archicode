---
form: 1
title: "`diff` loses a `replaces` written after a gap"
from: 20270101-an-architect-opens-in-2a2e-r05
at: 2027-01-02T13:33:31.617Z
why: found-on-the-way
---
In any layered workspace, hand-written ones included: when an element is removed, comes back under another id with `replaces`, and a later plateau only inherits it, `diff` of that later plateau against one before the removal shows it removed and new (E73). The import works around it (D99); the comparison itself is unchanged.
