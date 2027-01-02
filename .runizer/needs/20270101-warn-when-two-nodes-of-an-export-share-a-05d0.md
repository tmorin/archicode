---
form: 1
title: "Warn when two nodes of an export share an interface `unique-id`"
from: 20270101-an-architect-opens-in-2a2e-r03
at: 2027-01-02T13:33:31.505Z
why: found-on-the-way
---
The manual says of `export calm` on an imported workspace: "two nodes with two `unique-id`s and one interface of the same `unique-id` are written as they are, and the official tool refuses them". This can follow, for instance, from a manifest copied and given another `calm.unique-id`. The export then writes a refused document, and no warning line covers this case, while the wave promises that a changed imported workspace stays accepted (D6, C8).
