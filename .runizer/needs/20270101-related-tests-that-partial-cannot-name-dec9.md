---
form: 1
title: "Related tests that `partial` cannot name"
from: 20270101-an-architect-opens-in-2a2e-r04
at: 2027-01-02T13:33:31.550Z
why: found-on-the-way
---
These can be broken by the change (help of `import calm`, guide, manual) but are left out of `partial`, which is why the effect is `wide`: `HelpIT.helpOfTheCalmImportCommandStartsWithItsPath`, `GuideIT.theGuideIsTheGoldenFile`, `GuideIT.itIsUnderItsBudgetAndStartsWithTheVersion`, `AgentWalkIT.anAgentGoesFromAnEmptyFolderToADrawnWorkspaceWithAPlateauUsingOnlyWhatTheToolsPrint` (their whole names end with `(QuarkusMainLauncher)`), and `manual-howto.test.js`, test `the Commands part is found (the test is not vacuous)`. A search over the whole project also matched lines of earlier results under `.runizer/`, one saying that no command may be given such a name; those files were only read.
