# Live Football World Cup Scoreboard

A small Java library that keeps the scores of football matches while they are being played.
You can start a match, update its score, add a goal, finish it, and get a sorted summary of the matches in progress.

## Build and test

Requires Java 25 or newer.

```bash
./mvnw verify
```

CI runs the same command on JDK 25.

## Install

The library is not on Maven Central. Download `live-scoreboard-1.1.0.jar` from the
[v1.1.0 release](https://github.com/szytambsky/live-scoreboard/releases/tag/v1.1.0) and install it in your local Maven repository:

```bash
mvn install:install-file -Dfile=live-scoreboard-1.1.0.jar
```

Then add the dependency:

```xml
<dependency>
    <groupId>com.simplelibrary</groupId>
    <artifactId>live-scoreboard</artifactId>
    <version>1.1.0</version>
</dependency>
```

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
- A team plays one match at a time, starting a second match with it fails (D9).
- A match is the ordered pair (home, away): `Mexico – Canada` and `Canada – Mexico` are different matches (D10).
- A score can go down (VAR), but never below zero (D12).
- A team can play again once its match has finished (D21).

## Reasoning

D-numbers refer to the [plan](docs/plan.md#3-decisions).

| ID | Decision | Why | Rejected |
|----|----------|-----|----------|
| D5 | The summary is an immutable snapshot | Callers cannot corrupt the board, and later changes do not affect a list already returned | Live view, defensive copy of mutable objects |
| D9 | A start fails if either team is already playing | A team cannot play two matches at once, this also blocks duplicate matches | Blocking only the identical pair, allowing it |
| D10 | A match is the ordered pair (home, away), a swapped order is a different match | Same as the brief's example | Unordered pair, generated ID |
| D12 | A score can go down, but a negative score throws `IllegalArgumentException` | VAR can cancel a goal | Forbidding decreases |
| D13 | An unknown match throws `MatchNotFoundException` | No silent errors | Ignoring it, returning a boolean or `Optional` |
| D15 | Updating to the same score changes nothing | Updates are idempotent | Throwing an error |
| D16 | `Match` is an immutable record, `ScoreBoard` is a sealed interface with a hidden implementation | `equals`/`hashCode` for free, the implementation can change without breaking callers | Public interface plus public implementation, a single class without an interface |
| D21 | Rematches are allowed | A finished match leaves the board, the new one gets a new start number | Forbidding them |
| D22 | Public API: `ScoreBoard`, `Match`, `Side`, and in the `exceptions` subpackage `MatchNotFoundException`, `TeamAlreadyPlayingException` | See D16 | – |

## Trade-offs made

- **Counter instead of a clock (D4, D17).** Two starts in the same millisecond still have a clear order, and tests stay stable.
  - Cost: no start time is stored.
  - Rejected: an injectable `Clock`.
  - The start number stays inside the board and survives score updates. Rejected: a component of `Match`, which would expose it through the accessor, the constructor and `equals`.
- **Names are normalised (D11).** `"spain"`, `"SPAIN"` and `" Spain "` are the same team, always stored and shown as `"Spain"`. Each word is capitalised, also after a hyphen: `"Guinea-Bissau"`. Extra spaces inside a name become one: `"South  Korea"` is `"South Korea"`. A non-breaking space counts as a space.
  - Null or blank names, or the same team on both sides, throw `IllegalArgumentException`.
  - `"and"` between two words stays in lower case: `"Bosnia and Herzegovina"`.
  - Acronyms from a fixed list stay in capitals: `USA`, `UK`, `UAE`, `DR`, `RPA`, `ZEA`, so `"DR Congo"` is kept.
  - Cost: the library cannot tell an acronym from a word typed in capitals, so one missing from the list is treated as a word: `"DPR Korea"` becomes `"Dpr Korea"`.
  - Rejected: case-sensitive names, where `"Spain"` and `"spain"` are different teams.
- **Thread-safe with one lock (D14).** Checking whether a team is playing and adding the match happen as one step, and a summary always shows one moment in time. Matches are found by key in a map, and the summary is copied under the lock and sorted outside it.
  - Cost: changes to different matches wait for each other.
  - Rejected: `synchronized` methods, because callers could lock the board from outside.
  - Rejected: `ReadWriteLock`, slower than the plain lock in a simple measurement, because the locked steps are very short.
  - Rejected: `ConcurrentHashMap`, because a summary could mix scores from different moments.
- **`ScoreBoard` is sealed (D16).** The implementation stays hidden, and new operations do not break callers.
  - Cost: library users cannot write their own implementation, not even a test dummy.
- **The summary is sorted on every read (D16).** With a handful of matches, O(n log n) is negligible.
  - Rejected: a sorted structure such as `TreeSet`. It breaks when the score of a match already inside it changes.

## Additional operation

`scoreGoal(home, away, side)` adds one goal to the home or away team and returns the new `Match` (D24).

- **Why:** with only `updateScore`, a client reads the score and then writes it. If two feeds report a goal at once, both read 0-5 and both write 1-5, so one goal is lost. `scoreGoal` reads and writes in one step under the board's lock (D14), so every goal counts.
- `Side` is a public enum: `HOME`, `AWAY`. A null side throws `IllegalArgumentException`.
- An unknown match throws `MatchNotFoundException`, like `updateScore` (D13), to take a goal back (VAR), use `updateScore` (D12).
- Considered: `findMatchOf`, `getFinishedMatches`, `cancelMatch`.

## More

- [Plan](docs/plan.md): all decisions, including process and build
- [QA checklist](docs/QA-checklist.md): progress and acceptance checks
- [AI.md](AI.md): how AI was used
