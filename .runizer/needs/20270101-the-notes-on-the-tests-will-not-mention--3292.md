---
form: 1
title: "The notes on the tests will not mention the CALM import golden"
from: 20270101-an-architect-opens-in-2a2e-r01
at: 2027-01-02T13:33:31.467Z
why: found-on-the-way
---
`src/test/CLAUDE.md` has a section for each import golden (Structurizr, LikeC4). The new golden `src/test/resources/calm/expected/` will have none: a task may not touch a file that sets up an agent, and only `src/main/java/io/morin/archicode/CLAUDE.md` is the architecture document of the design. It is left to a human or to the retrospective.
