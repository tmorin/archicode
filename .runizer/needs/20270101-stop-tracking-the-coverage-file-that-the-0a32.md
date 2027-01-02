---
form: 1
title: "Stop tracking the coverage file that the tests rewrite"
from: 20270101-an-architect-opens-in-2a2e-r03
at: 2027-01-02T13:33:31.515Z
why: found-on-the-way
---
`jacoco-quarkus.exec` is tracked at the root and rewritten by test runs, and the script had to put it back several times in this wave. `application.properties` names `jacoco-quarkus.exec`, while `pom.xml` and `src/test/CLAUDE.md` speak of `target/jacoco-quarkus.exec`. Whether the coverage figure of `verify` includes the `@QuarkusTest` classes was not checked.
