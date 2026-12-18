# How I used AI

## Usage

### Summary

- **Claude Code (agent)** drafted the documents and the build setup. I reviewed each draft and sent it back until it was right.
- I used Claude (chat) to review the agent's plans and to refine my prompts: more precise wording, no repetition, same meaning.
- Every decision was mine.

### Prompt history

**Context given to the agent:** the plan as the source of truth, plus my working rules: I make every decision, strict TDD, no commit or push without my approval.

#### 1. Plan ([export](docs/ai/session-01-plan.md))

- **Goal:** a master plan before any code.
- **Key prompt:** "If you think something is missing, list it in your response under 'Suggestions'; do not add it to the plan."
- **Result:** [docs/plan.md](docs/plan.md), with D1–D23 decided and only O15 open.
- **My changes:** five rounds of review before I approved it.

#### 2. QA checklist ([export](docs/ai/session-02-checklist.md))

- **Goal:** track progress against the plan.
- **Key prompt:** "Make each test name a checkbox under its step, so progress is tracked per Green commit."
- **Result:** [docs/QA-checklist.md](docs/QA-checklist.md).
- **My changes:** removed items that repeated the Definition of Done.

#### 3. PR template and merge settings ([export](docs/ai/session-03-pr-and-gh.md))

- **Goal:** one convention for every pull request.
- **Key prompt:** "Dont push anything to main, always ask me before."
- **Result:** the template, a note under D7, and the first pull request.
- **My changes:** I wrote the template and turned off squash merging myself.

#### 4. Bootstrap ([export](docs/ai/session-04-bootstrap.md))

- **Goal:** a working build and CI before the first TDD step.
- **Key prompt:** "Show me the source of the checksum."
- **Result:** Maven Wrapper, [pom.xml](pom.xml), [CI workflow](.github/workflows/ci.yml) and one smoke test.
- **My changes:** I chose a simpler smoke test, asked for a pinned Maven checksum and verified it myself, and tested the build locally before any build file was committed.

#### 5. Sealed scoreboard ([export](docs/ai/session-05-sealed-scoreboard.md))

- **Goal:** find useful skills and settle the public API before the first TDD step.
- **Key prompt:** "ScoreBoard becomes a sealed interface that permits only InMemoryScoreBoard, with a static factory ScoreBoard.inMemory()."
- **Result:** D4, D16 and D22 updated in the [plan](docs/plan.md), and one new tie-break test in step 6.
- **My changes:** kept the interface but sealed it, asked for its cost to be documented, and put the start number in a private entry.

#### 6. Start a match ([export](docs/ai/session-06-start-match.md))

- **Goal:** the first working feature: start a match and see it in the summary.
- **Key prompt:** "If a new test passes right away, stop and let me know. Don't break the code just to force a Red result."
- **Result:** the first two tests and the code behind them, plus a one-time D2 exception and a new test order in the [plan](docs/plan.md).
- **My changes:** made the code commits myself, moved the board into a shared test field, and split step 2 into two pull requests.

#### 7. Start a match: the rules ([export](docs/ai/session-07-start-match-rules.md))

- **Goal:** finish step 2: name checks, busy teams, text format and an immutable summary.
- **Key prompt:** "Normalise in the Match constructor, not in toString()."
- **Result:** the other 12 tests of step 2 and the code behind them, with D11 and D22 updated in the [plan](docs/plan.md).
- **My changes:** made team names case-insensitive, kept the exceptions in their own package, tightened the already-playing test, and applied most of the Green code myself.

#### 8. Update the score ([export](docs/ai/session-08-update-score.md))

- **Goal:** step 3: update the score of a match in progress.
- **Key prompt:** "For each one, break the code in a scratch copy to prove the test can fail."
- **Result:** `updateScore`, `MatchNotFoundException` and 12 tests, plus a D2 exception for guard tests in the [plan](docs/plan.md).
- **My changes:** approved the API, error messages and test order up front, in a prompt drafted with a second Claude (chat), accepted two extra tests for gaps the agent found, and chose one of five refactors.

#### 9. Finish a match ([export](docs/ai/session-09-finish-match.md))

- **Goal:** step 4: finish a match and return its final score.
- **Key prompt:** "It removes the match and returns its last snapshot, with the final score, not 0-0."
- **Result:** `finishMatch` and 8 tests, plus `ScoreBoardTest` split into one test class per operation.
- **My changes:** approved the API and return value up front, in prompts drafted with Claude (chat); asked for the test split and a second match in the first test; added a guard test for a swapped team order; committed the split and that test myself.

#### 10. Sort the summary ([export](docs/ai/session-10-sort-summary.md))

- **Goal:** steps 5–7: sort the summary by total score, newest first on a tie, and pass the brief's five-match scenario.
- **Key prompt:** "Start number: a private record Entry(Match match, long startNumber) with a counter (D4). Update keeps it, and a rematch gets a new one."
- **Result:** the sorted summary, 5 tests in `SummaryOrderTest`, two refactors on `Entry`, and the acceptance test named in the [plan](docs/plan.md).
- **My changes:** decided the total score and the start number stay private up front; when the sort broke an order-dependent update test, I fixed it myself and committed it with test 1; chose two of three refactors.

#### 11. Snapshot check and thread safety ([export](docs/ai/session-11-thread-safety.md))

- **Goal:** steps 8 and 9: confirm the snapshot tests, then make the board thread-safe.
- **Key prompt:** "Collect each thread's result through Future.get(), so exceptions from threads fail the test."
- **Result:** step 8 ticked; `ConcurrencyTest` (32 threads, `@RepeatedTest(20)`) failed 9 of 20 runs without the lock; one private lock around every operation (D14).
- **My changes:** made the step 8 commit myself; approved the test design and the lock shape in a prompt drafted with a second Claude (chat); kept the same-team race test (D9) as a suggestion only.

#### 12. Fifth operation: score a goal ([export](docs/ai/session-12-score-goal.md))

- **Goal:** step 10: the fifth operation (O15), in one `feat` commit.
- **Key prompt:** "scoreGoal reads and writes in one step under the lock (D14)."
- **Result:** `scoreGoal` and `Side`, 5 tests in `ScoreGoalTest`; without the lock, the thread test failed 20 of 20 runs; D24 added and D2 extended to step 10 in the [plan](docs/plan.md); README section written.
- **My changes:** chose the operation and its API up front; added the null-side test; wrote the alternatives and their reasons for D24; skipped two suggestions; made the commit myself.

#### 13. Refactor pass ([export](docs/ai/session-13-refactor-pass.md))

- **Goal:** step 11: a last refactor, Javadoc, one more guard test, and the docs closed.
- **Key prompt:** "Many threads start a match with the same team, and only one succeeds (D9). It's a guard: prove it in a scratch copy."
- **Result:** `Entry.withGoal(Side)`, Javadoc on the public API, and a same-team race test that failed 2–5 of 20 runs in a scratch copy without the lock. D2 now covers step 11. Four new README assumptions; plan section 8 closed.
- **My changes:** chose two of the five items parked from steps 9–10; kept D9, D10, D12 and D21 in the README Reasoning table as well; left the README status line for submission; had the Javadoc redone.

#### Without an export

- **README and AI.md:** one page each, with TODO instead of guesses. I approved the outline first, wrote the reasons for D11, D14 and D16, and replaced synchronised methods with one private lock (D14).
- **Privacy audit:** a read-only check of the files and git history; it found no secrets.
- **Secrets check:** a local commit hook that blocks tokens, private keys, emails and local paths.
- **Hook fix:** made the hook script executable and masked local paths in export 3.

### Artefacts that guided the implementation

- [Plan](docs/plan.md): requirements, decisions, TDD roadmap
- [QA checklist](docs/QA-checklist.md): progress and acceptance checks
- [PR template](.github/pull_request_template.md)
- Merge settings: merge commits on, squash merging off (D7)

## Corrections

Where I overrode the AI:

| AI proposed | I decided |
|-------------|-----------|
| Its own choices marked as "Decided" | Only my decisions count as decided; D4 and D5 stayed proposals until I accepted them |
| JUnit 5 | JUnit 6 (D6) |
| Single-threaded board | Thread-safe board (D14) |
| Standard exceptions, names kept as typed | Two custom exceptions for state conflicts, names stripped (D11) |
| Validation tests as one late step | Validation tests next to the operation they cover |
| Wrapper version tied to the Enforcer minimum | The two are set separately (D18) |
| Pushing `main` after a commit | No push to `main` without asking me |
| Smoke test that checks the Java version | A plain smoke test, `should_run_tests_when_build_starts` |
| The `codebase-design` skill flagged the interface with a single implementation | Kept the interface, but made it sealed with a hidden implementation (D16) |
| Snapshot tests left in step 8, after sorting | Moved to the end of step 2, so they can fail first (D5) |
| A new board created inside every test | One `private final` board field; JUnit still gives each test a fresh board |
| Case-sensitive names, so "Spain" and "spain" are two teams | One normalised form, always stored and shown as "Spain" (D11) |
| An already-playing test that checked only the exception type, with padding only on the home side | It also checks which team the exception names, and padding on the away side |
| Moving the exceptions back to the main package | Kept them in the `exceptions` subpackage (D22) |
| A finish test with one match, ending in an empty summary | A second match that must stay on the board |
| Moving the D9, D10, D12 and D21 rows from Reasoning to Assumptions | Kept in both sections |
