# Testing guidelines for coding agents

2026-12-28

Keep the tests that catch real bugs, drop the rest, and keep the feedback loop short. The goal is maximum coverage in minimum time, never below the project’s minimum for lines and branches. These rules apply to any AI agent writing or running tests in this codebase, including subagents. Explicit instructions from the user or the project override them. Agents follow sections 1 and 2, and section 3 only for a requested cleanup.

## 1. Rules

### Coverage and time

- **Aim for maximum coverage in minimum time.** The project sets a minimum for lines and one for branches. Never go below either. Above them, keep gaining coverage where it costs little run time and the test catches something new. If the minimum or the coverage tool is missing, report it and continue. Do not install a tool unasked or invent figures.
- **A test must still name its bug.** Below the floor, look for real defects in the uncovered lines and branches. If reaching it would need tests that name no bug, report the gap. Do not pad, and do not lower the floor.
- **Close gaps in rounds.** Read the uncovered lines and branches of the changed code, add tests for the real behavior there, then measure again. Stop when a round adds nothing, and report what is left.
- **Do not trade coverage for speed.** When you speed up, merge or remove tests, compare line and branch coverage before and after, on the same scope. No line or branch that still exists may lose its coverage.
- **Judge the floor on the full suite,** in CI or at the merge gate. During work, measure only the changed code, with the affected tests. That shows what you left uncovered, not whether the whole codebase meets the floor.

### Before writing a test

- **Name the bug.** State in one sentence which realistic defect the test would catch. If you cannot, do not write it.
- **Check for existing coverage.** Extend or parameterize an existing test before creating a new one or a new file.
- **Prefer integration tests.** They are the default compromise between coverage and time. Write a unit test when it catches the bug for less time, for example in logic with many branches. Add an end-to-end test only for a critical user journey or when asked: its coverage can be hard to measure. When it is, list the critical journeys with and without a test, and keep that list separate from the coverage percentage.
- **Keep integration tests cheap.** Build the database schema once and copy it for each worker or test. Call the application in process when no real process is needed. Keep a few tests that commit for real.

### What to test

**This is not permission to skip tests.** Risky changed behavior with no test is a defect in your work. Error paths deserve priority, because they are often left uncovered. If both columns below apply, write the test.

| Write a test for | Do not write a test for |
|---|---|
| A bug you just fixed (regression) | Framework, library or generated code |
| Business logic with real branches | Constants, config values, trivial getters |
| Behavior that users or API clients rely on | Anything the type checker or linter already proves |
| Error paths in changed code | Large snapshots nobody will review |
| Money, auth, permissions, data loss | “Mock was called”, when an observable result proves it |
| A distinct risk not yet covered | A variation that would catch the same bug as another test |

### How to write it

- **Take expected results from the requirement, not from the code.** List the rules first, then write one test per rule. Never copy the current output into an assertion. If the code and the requirement disagree, report it. One exception: before changing untested code that has no specification, pin its current results. Label those tests as current behavior, not verified as correct.
- **Assert on observable behavior,** not on internal calls or structure.
- **Mock only at external boundaries** (network, third-party services, clock). Do not mock the code under test.
- **No real sleeps, timers, randomness or external network.** Inject or fake them. A local test database is fine.
- **Make failures explain themselves.** Show where the test failed, the actual value and the expected value.
- **Do not raise a timeout to make a test pass.** Find out why it is slow.
- **Use property-based tests for parsers, round trips and numeric code.** One test then covers many inputs. Record the seed, and check each failure before calling it a bug.
- **Prove that it can fail.** For a bug fix, run the test without the fix and see it fail for the expected reason. Then apply the fix and see it pass. For new logic, briefly break the code to check that the test notices, then undo only that edit. Never use git checkout, reset or stash for this: they can lose other work.
- **Never go green by cheating.** Do not weaken or delete an assertion, skip a test, or lower a coverage threshold to get a pass. Edit an existing test only when the requested change makes it obsolete, or when it asserts internals that a refactor changed. Keep it as strict, and list the edit in the report. If a test contradicts the requirement for any other reason, leave it alone, report it, and continue with work that does not depend on it. Never special-case the code.
- **Delete scratch tests and probe scripts** before finishing. Do not commit them.

### Running tests

- **Before the first run, check for side effects.** Read the test configuration and environment. If tests can reach production services, shared databases or real alerts, or if you cannot tell, do not run them. Tell the user.
- **During work, run only the affected test files,** or the affected package. Affected means the tests of the changed code and of its direct callers. While iterating, run single tests by name.
- **Show failures only, and save the full log to a file.** Read that file instead of rerunning. Skip the file when a run lasts a few seconds. Check how many tests ran, because a short output can hide an empty run.
- **Do not run the full suite unless the user asks.** CI or the merge gate does that, and measures coverage. If you believe a full run is needed, say why and ask. If working unattended, skip it and report that. If no CI exists, say that nothing checks the full suite or the floor.
- **Do not rerun unchanged code.** A rerun needs a change to the code, tests or environment, or a specific flakiness hypothesis. One run to confirm the code after undoing a deliberate break is fine. After context compaction, check your notes before running again.
- **Subagents do not each run the suite.** A subagent runs only the tests it wrote or changed. The coordinating agent runs the relevant tests once, after merging the work. Agents that do test at the same time need separate databases and ports, and a limited share of the workers.
- **Keep runs during work within 10 to 20 minutes.** Up to 30 minutes is borderline but acceptable. Past 30, end the test process and report the slowest tests from its log. Do not keep polling. This limit does not apply to suites reserved for CI.
- **Use parallelism to offset a long suite.** Run tests in parallel workers, or split them across CI machines, when they are isolated: no shared database, files, ports or global state. Give each worker its own database, and check that coverage matches a serial run. Fix abnormally slow tests first, because parallelism hides their cost.

### Budget

Write only as many new test cases as the change has distinct risks. There is no fixed number: a small fix may need one, a risky feature many. Each test must cover a risk that no other test covers. That means real behavior in an uncovered branch, a deliberate break that only this test catches, or a named bug or requirement. Stop when the next test would catch nothing new.

The time limits under “Running tests” are orders of magnitude, not research findings. Tune them to the project.

The preference for integration tests is also a choice, not a research finding. Only the human maintainer changes the coverage floor.

## 2. Definition of done

- The changed behavior works, and the affected tests pass. Failures that also occur without your change are reported, not fixed or hidden.
- Each new test names a distinct bug and was seen failing.
- No remaining line or branch lost its coverage, and the project’s floor is met, or the gap is reported. If the full suite is left to CI, so is the check of the floor.
- No assertion, threshold or timeout was loosened to get a pass.
- Scratch tests are deleted.
- The final message includes this report:

```text
Tests added: <n>, and the bug each one catches
Tests changed or removed: <which, and why>
Tests run: <exact command>, <duration>, <result>
Full suite: not run (left to CI | no CI found) | run because <reason>, <duration>
Coverage: <lines> and <branches>, before and after, <scope measured> | left to CI
Not covered: <known gaps and risks>
```

## 3. Cleaning up an existing slow suite

Do this only when asked. The request covers the full runs needed to measure. Follow this order:

1. **Measure.** Record line and branch coverage. List the 20 slowest tests and their share of total time. Runtime is often concentrated in a few tests, so deleting many fast ones may gain nothing.
2. **Fix the slow ones.** Look for real timers, network calls, repeated setup and inflated timeouts.
3. **Find weak tests:** duplicates, no assertions, mock-only checks, tests of the framework.
4. **Propose deletions and wait for approval.** For each, name the test that still covers the behavior, or state that nothing does. A test with no unique coverage needs a review, not automatic deletion: first propose merging it or moving it to the full suite.
5. **Verify.** Compare runtime and coverage before and after: runtime should fall, coverage must not. On high-risk modules, use mutation testing to check that bug detection held. Limit it to lines that tests already cover, and to the changed lines when reviewing a change, because it is slow.
