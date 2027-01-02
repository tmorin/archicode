---
form: 1
title: "The existing importers may drop text of a JSON file without a word"
from: 20270101-an-architect-opens-in-2a2e-r01
at: 2027-01-02T13:33:31.458Z
why: found-on-the-way
---
`ImportSupport.parse`, used by `import structurizr` and `import likec4`, reads with a plain `ObjectMapper`. It is supposed, not measured, that a key written twice then keeps one value only and that text after the document is ignored, with no warning.
