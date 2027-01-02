---
form: 1
title: "What was not checked at planning"
from: 20270101-an-architect-opens-in-2a2e-r06
at: 2027-01-02T13:33:31.723Z
why: found-on-the-way
---
No test of the kept code was run here. `git apply --check` needed an approval, so T8 brings the code back with the edit tools and checks it with `git diff refs/keep/r06`. That the kept commit fits comes from its parent being `HEAD`.
