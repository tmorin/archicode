---
form: 1
title: "Integration tests fail where `JAVA_TOOL_OPTIONS` is set"
from: 20270101-an-architect-opens-in-2a2e-r04
at: 2027-01-02T13:33:31.568Z
why: found-on-the-way
---
Java prints `Picked up JAVA_TOOL_OPTIONS` on the error output of the packaged application, and the integration tests that expect that output empty, or starting with the program's message, fail. The tests could clear the variable for the processes they launch.
