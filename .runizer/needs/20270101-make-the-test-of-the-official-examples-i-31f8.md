---
form: 1
title: "Make the test of the official examples independent of calm.finos.org"
from: 20270101-an-architect-opens-in-2a2e-r02
at: 2027-01-02T13:33:31.790Z
why: found-on-the-way
---
`shouldGiveBackEveryOfficialExample` lets the official tool load what the examples name on calm.finos.org. It was run with that host refused only, so where the host answers, or answers for one judgement and not for the other, the Java suite may fail with no change of the project. Run it once with the host reachable, or have it load nothing from the network.
