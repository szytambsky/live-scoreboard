# How I used AI

## Usage

### Summary

- **Claude Code (agent)** drafted the documents and the build setup. I reviewed each draft and sent it back until it was right.
- I used Claude (chat) to review the agent's plans and to refine my prompts: more precise wording, no repetition, same meaning.
- Every decision was mine.

### Prompt history

**Context given to the agent:** the plan as the source of truth, plus my working rules: I make every decision, strict TDD, no commit or push without my approval.

#### 1. A master plan before any code ([export](docs/ai/session-01-plan.md))

- **Key prompt:** "If you think something is missing, list it in your response under 'Suggestions'; do not add it to the plan."
- **My changes:** five rounds of review before I approved it.

#### 2. A QA checklist to track progress against the plan ([export](docs/ai/session-02-checklist.md))

- **Key prompt:** "Make each test name a checkbox under its step, so progress is tracked per Green commit."
- **My changes:** removed items that repeated the Definition of Done.

#### 3. One convention for every pull request ([export](docs/ai/session-03-pr-and-gh.md))

- **Key prompt:** "Dont push anything to main, always ask me before."
- **My changes:** I wrote the template and turned off squash merging myself.

#### 4. A working build and CI before the first TDD step ([export](docs/ai/session-04-bootstrap.md))

- **Key prompt:** "Show me the source of the checksum."
- **My changes:** I chose a simpler smoke test, asked for a pinned Maven checksum and verified it myself, and tested the build locally before any build file was committed.

#### 5. Useful skills and the public API before the first TDD step ([export](docs/ai/session-05-sealed-scoreboard.md))

- **Key prompt:** "ScoreBoard becomes a sealed interface that permits only InMemoryScoreBoard, with a static factory ScoreBoard.inMemory()."
- **My changes:** kept the interface but sealed it, asked for its cost to be documented, and put the start number in a private entry.

#### 6. Step 2: start a match and see it in the summary ([export](docs/ai/session-06-start-match.md))

- **Key prompt:** "If a new test passes right away, stop and let me know. Don't break the code just to force a Red result."
- **My changes:** made the code commits myself, moved the board into a shared test field, and split step 2 into two pull requests.

#### 7. Step 2: name checks, busy teams, text format and an immutable summary ([export](docs/ai/session-07-start-match-rules.md))

- **Key prompt:** "Normalise in the Match constructor, not in toString()."
- **My changes:** made team names case-insensitive, kept the exceptions in their own package, tightened the already-playing test, and applied most of the Green code myself.

#### 8. Step 3: update the score of a match in progress ([export](docs/ai/session-08-update-score.md))

- **Key prompt:** "For each one, break the code in a scratch copy to prove the test can fail."
- **My changes:** approved the API, error messages and test order up front, in a prompt drafted with Claude (chat), accepted two extra tests for gaps the agent found, and chose one of five refactors.

#### 9. Step 4: finish a match and return its final score ([export](docs/ai/session-09-finish-match.md))

- **Key prompt:** "It removes the match and returns its last snapshot, with the final score, not 0-0."
- **My changes:** approved the API and return value up front, in prompts drafted with Claude (chat); asked for the test split and a second match in the first test; added a guard test for a swapped team order; committed the split and that test myself.

#### 10. Steps 5–7: sort by total score, newest first on a tie, and pass the five-match scenario ([export](docs/ai/session-10-sort-summary.md))

- **Key prompt:** "Start number: a private record Entry(Match match, long startNumber) with a counter (D4). Update keeps it, and a rematch gets a new one."
- **My changes:** decided the total score and the start number stay private up front; when the sort broke an order-dependent update test, I fixed it myself and committed it with test 1; chose two of three refactors.

#### 11. Steps 8 and 9: confirm the snapshot tests, then make the board thread-safe ([export](docs/ai/session-11-thread-safety.md))

- **Key prompt:** "Collect each thread's result through Future.get(), so exceptions from threads fail the test."
- **Result:** `ConcurrencyTest` (32 threads, `@RepeatedTest(20)`) failed 9 of 20 runs without the lock.
- **My changes:** made the step 8 commit myself; approved the test design and the lock shape in a prompt drafted with Claude (chat); kept the same-team race test (D9) as a suggestion only.

#### 12. Step 10: the fifth operation, score a goal, in one `feat` commit ([export](docs/ai/session-12-score-goal.md))

- **Key prompt:** "scoreGoal reads and writes in one step under the lock (D14)."
- **Result:** without the lock, the `scoreGoal` thread test failed 20 of 20 runs.
- **My changes:** chose the operation and its API up front; added the null-side test; wrote the alternatives and their reasons for D24; skipped two suggestions; made the commit myself.

#### 13. Step 11: a last refactor, Javadoc, one more guard test, and the docs closed ([export](docs/ai/session-13-refactor-pass.md))

- **Key prompt:** "Many threads start a match with the same team, and only one succeeds (D9). It's a guard: prove it in a scratch copy."
- **Result:** without the lock, the same-team race test failed 2–5 of 20 runs in a scratch copy.
- **My changes:** chose two of the five items parked from steps 9–10; kept D9, D10, D12 and D21 in the README Reasoning table as well; left the README status line for submission.

#### 14. Domain refactor: identity and behaviour move into the domain types

- **Key prompt (translated):** "Let's move on to the pure refactor of Team, MatchKey, Match and InMemoryScoreBoard. Keep the visibility package-private."
- **Result:** the board finds matches by `MatchKey` instead of a made-up 0-0 `Match` (D26); no existing test changed.
- **My changes:** split the work into four pull requests, with the domain first; kept the new types out of the public API; asked for tests for both of them; put the README example fix in the same pull request.

#### Without an export

- **README and AI.md:** one page each, with TODO instead of guesses. I approved the outline first, wrote the reasons for D11, D14 and D16, and replaced synchronised methods with one private lock (D14).
- **Privacy audit:** a read-only check of the files and git history; it found no secrets.
- **Secrets check:** a local commit hook that blocks tokens, private keys, emails and local paths. Fix: made the script executable and masked local paths in export 3.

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
| Names shown as typed, compared by a separate key | Each word stays capitalised; only listed acronyms are written in capitals (D11) |
