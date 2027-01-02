---
form: 1
title: "The import can give a wrong cause for a `deployed-in` kept only in tags"
from: 20270101-an-architect-opens-in-2a2e-r05
at: 2027-01-02T13:33:31.645Z
why: found-on-the-way
---
Reproduced by the verification of r05: moment one has `env composed-of [svc, box]` and `box deployed-in api`, moment two adds `box deployed-in svc`. The import says the host is held by nothing, although `env` holds `box`: the host was left out because one tree cannot hold both a host and a hosted application. The line is in `importer/CalmTimelineMapper`; the manual should name this cause too. Not run again here.
