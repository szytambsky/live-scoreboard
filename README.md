# Live Football World Cup Scoreboard

A small Java library that keeps the scores of football matches while they are being played.
You can start a match, update its score, finish it, and get a sorted summary of the matches in progress.

> **Status:** in progress. You can start a match, update its score, add a goal, finish it and get the sorted summary, safely from many threads. Progress: [QA checklist](docs/QA-checklist.md).

## Build and test

Requires Java 25 or newer.

```bash
./mvnw verify
```

On the first run, the wrapper downloads the pinned Maven version, and Maven downloads the plugins and test dependencies.
Later runs use the local cache. CI runs the same command on JDK 25.

## Usage

```java
ScoreBoard board = ScoreBoard.inMemory();

Match started = board.startMatch("Mexico", "Canada"); // starts at 0-0
// System.out.println(started); // Mexico 0 – Canada 0

Match updated = board.updateScore("Mexico", "Canada", 0, 5); // sets both scores
// System.out.println(updated); // Mexico 0 – Canada 5

List<Match> summary = board.getSummary(); // contains the updated match

Match scored = board.scoreGoal("Mexico", "Canada", Side.HOME); // adds one goal
// System.out.println(scored); // Mexico 1 – Canada 5

Match finished = board.finishMatch("Mexico", "Canada"); // removes it and returns the final score
// System.out.println(finished); // Mexico 1 – Canada 5
```

## Assumptions

- Out of scope: persistence, network/API, UI, real-time feeds, player or event data.
- A team plays one match at a time; starting a second match with it fails (D9).
- A match is the ordered pair (home, away): `Mexico – Canada` and `Canada – Mexico` are different matches (D10).
- A score can go down (VAR), but never below zero (D12).
- A team can play again once its match has finished (D21).

## Reasoning

D-numbers refer to the [plan](docs/plan.md#3-decisions).

| ID | Decision | Why | Rejected |
|----|----------|-----|----------|
| D5 | The summary is an immutable snapshot | Callers cannot corrupt the board, and later changes do not affect a list already returned | Live view; defensive copy of mutable objects |
| D9 | A start fails if either team is already playing | A team cannot play two matches at once; this also blocks duplicate matches | Blocking only the identical pair; allowing it |
| D10 | A match is the ordered pair (home, away); a swapped order is a different match | Same as the brief's example | Unordered pair; generated ID |
| D12 | A score can go down, but a negative score throws `IllegalArgumentException` | VAR can cancel a goal | Forbidding decreases |
| D13 | An unknown match throws `MatchNotFoundException` | No silent errors | Ignoring it; returning a boolean or `Optional` |
| D15 | Updating to the same score changes nothing | Updates are idempotent | Throwing an error |
| D16 | `Match` is a record; a score change creates a new object | Immutable, with `equals`/`hashCode` for free | – |
| D16 | `ScoreBoard` is a sealed interface; `ScoreBoard.inMemory()` creates the board and the implementation is hidden | The implementation can change without breaking callers. No outside implementations, so adding the fifth operation is not a breaking change | Public interface plus public implementation (the interface only mirrors the class); a single class without an interface (extracting one later would break callers) |
| D21 | Rematches are allowed | A finished match leaves the board; the new one gets a new start number | Forbidding them |
| D22 | Public API: `ScoreBoard`, `Match`, `Side`, and in the `exceptions` subpackage `MatchNotFoundException`, `TeamAlreadyPlayingException` | See D16 | – |

## Trade-offs made

- **Counter instead of a clock (D4, D17).** Two starts in the same millisecond still have a clear order, and tests stay stable.
  - Cost: no start time is stored.
  - Rejected: an injectable `Clock`.
  - The start number stays inside the board and survives score updates. Rejected: a component of `Match`, which would expose it through the accessor, the constructor and `equals`.
- **Names are normalised (D11).** `"spain"`, `"SPAIN"` and `" Spain "` are the same team, always stored and shown as `"Spain"`. Each word is capitalised, also after a hyphen: `"Guinea-Bissau"`. Extra spaces inside a name become one: `"South  Korea"` is `"South Korea"`.
  - Null or blank names, or the same team on both sides, throw `IllegalArgumentException`.
  - Cost: `"USA"` becomes `"Usa"` and `"DR Congo"` becomes `"Dr Congo"`; there are no special cases.
  - Rejected: case-sensitive names, where `"Spain"` and `"spain"` are different teams.
- **Thread-safe with one lock (D14).** The board is thread-safe: every operation runs under one private lock, so checking whether a team is playing and adding the match happen as one step. Simple and correct at this scale.
  - Rejected: `synchronized` methods, because callers could lock the board from outside.
  - Rejected: `ConcurrentHashMap`, because it cannot make the check and the add one step.
- **`ScoreBoard` is sealed (D16).** The implementation stays hidden, and new operations do not break callers.
  - Cost: library users cannot write their own implementation, not even a test dummy.
- **The summary is sorted on every read (D16).** With a handful of matches, O(n log n) is negligible.
  - Rejected: a sorted structure such as `TreeSet`. It breaks when the score of a match already inside it changes.
- **The summary became a snapshot before it was sorted (D5).** Sorting returns an unmodifiable copy anyway, so tests written after it would have passed right away and proved nothing new. Written first, they failed first.
  - Cost: the copying code was replaced when sorting was added: `List.copyOf` became the sort's `toList()`. Both snapshot tests still pass.
  - Rejected: testing the snapshot after sorting.

## Additional operation

`scoreGoal(home, away, side)` adds one goal to the home or away team and returns the new `Match` (D24).

```java
Match scored = board.scoreGoal("Mexico", "Canada", Side.HOME); // Mexico 1 – Canada 5
```

- **Why:** with only `updateScore`, a client reads the score and then writes it. If two feeds report a goal at once, both read 0-5 and both write 1-5, so one goal is lost. `scoreGoal` reads and writes in one step under the board's lock (D14), so every goal counts.
- `Side` is a public enum: `HOME`, `AWAY`. A null side throws `IllegalArgumentException`.
- An unknown match throws `MatchNotFoundException`, like `updateScore` (D13).
- To take a goal back (VAR), use `updateScore` (D12).

## More

- [Plan](docs/plan.md): all decisions, including process and build
- [AI.md](AI.md): how AI was used
