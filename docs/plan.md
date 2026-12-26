# Live Football World Cup Scoreboard: master plan

This file records what the brief requires, what has been decided and what is still open.
Progress is tracked in `docs/QA-checklist.md`.

Status labels:
- **Decided (Owner: me)**: D1–D25 and the test naming convention.
- **Proposed by Agent AI**: currently none.
- **Open**: none.

## 1. Goal & scope

**Required by the brief**
- A simple Java library for live Football World Cup scoreboards, packaged as a Maven project.
- Four core operations: start a match, update the score, finish a match, get a summary of matches in progress.
- Multiple simultaneous matches.
- A fifth operation (D24), which must be introduced in its own distinct commit and explained in `README.md`.
- Deliverables `README.md` and `AI.md`.

**Assumptions (not decisions)**
- Out of scope: persistence, network/API, UI, real-time feeds, player or event data.

Focus for now: the four core operations.

## 2. Functional requirements

| Operation | Contract | Decisions |
|-----------|----------|-----------|
| Start a match | Adds a match at 0-0 and returns its snapshot. Rejected if either team is already in a match in progress. | D9, D10, D11, D16, D21 |
| Update the score | Sets the home and away scores of a match in progress and returns its snapshot. A score may decrease. The same score is a no-op. | D10, D11, D12, D13, D15, D16 |
| Finish a match | Removes a match in progress from the board and returns its snapshot. | D10, D11, D13, D16 |
| Get a summary | Returns an unmodifiable list of the matches in progress, in the order below. | D4, D5, D16 |
| Score a goal | Adds one goal to the home or away side of a match in progress and returns its snapshot. | D11, D13, D14, D24 |

**Summary ordering**
1. Total score, descending.
2. If tied, the most recently started match first.

**Acceptance scenario**

| Start order | Match | Total | Expected position |
|-------------|-------|-------|-------------------|
| 1 | Mexico 0 – Canada 5 | 5 | 3 |
| 2 | Spain 10 – Brazil 2 | 12 | 2 |
| 3 | Germany 2 – France 2 | 4 | 5 |
| 4 | Uruguay 6 – Italy 6 | 12 | 1 |
| 5 | Argentina 3 – Australia 1 | 4 | 4 |

Expected summary:
1. Uruguay 6 – Italy 6
2. Spain 10 – Brazil 2
3. Mexico 0 – Canada 5
4. Argentina 3 – Australia 1
5. Germany 2 – France 2

## 3. Decisions

All entries are Decided (Owner: me).

| ID | Decision |
|----|----------|
| D1 | Java 25 LTS + Maven Wrapper. |
| D2 | TDD (Red, Green, Refactor). Commit per Green (test + implementation together) and per Refactor; never per Red, so `main` always builds. Trade-off: Red steps are not visible in history, and the history only stays meaningful if squash merges are avoided (see D7). The fifth operation lands as one `feat` commit (tests + implementation together, one Green), on its own branch and pull request; any refactor is a separate commit. One-time exception: the first two tests, `should_return_empty_summary_when_no_match_started` and `should_list_match_at_0_0_when_match_started`, share one commit. After the first test alone, `Match` exists as the summary's element type but no test covers it, so the D3 thresholds fail. Each test still gets its own Red and Green. Exception for steps 3, 4, 10 and 11, and for the concurrency and multiple-match tests added after v1.0.0: a test that guards behaviour which already exists has no Red. A scratch copy first shows that it can fail. In steps 3, 4 and 11, and after v1.0.0, it is committed on its own as `test:`; in step 10 it is part of the one `feat` commit. |
| D3 | No runtime dependencies; test-only JUnit 6 + AssertJ. JaCoCo coverage: 80% for the entire project, 90% for the core classes `InMemoryScoreBoard`, `Match`, `MatchKey` and `Team` (D26). Both thresholds apply to the LINE and the BRANCH counter. |
| D4 | Start order comes from a monotonic sequence counter, not the clock. Rationale: two starts in the same millisecond would give a random order and unstable tests. Alternative: injectable `Clock`/`Instant`. To be included in "Trade-offs made" in `README.md`. The start number is stored in a private entry inside `InMemoryScoreBoard`, next to the `Match`; it is not part of the public API. Updating the score preserves it. Alternative: a component of `Match`, which would expose it through the accessor, the constructor and `equals`. |
| D5 | Summary returns an immutable snapshot. Rationale: the caller cannot corrupt the board's state, and later changes do not affect a list already returned. Alternative: a live view or a defensive copy of mutable objects. |
| D6 | Test stack: JUnit 6 + AssertJ, run by Maven Surefire. |
| D7 | Changes reach `main` via pull requests, no squash merges (see D2). As of 2026-12-16, the squash ban is enforced in the GitHub repository settings: merge commits are enabled and squash merging is disabled (`gh repo edit --enable-merge-commit --enable-squash-merge=false`). |
| D8 (from O10) | Build independent of the local machine: `maven.compiler.release=25` instead of source/target; Maven Enforcer requiring Java 25+ and a minimum Maven version; plugin and library versions kept in `<properties>`; CI build on JDK 25; no toolchains. |
| D9 (from O2) | Starting a match is rejected if either team is already in a match in progress. Covers duplicate matches. |
| D10 (from O3) | A match is identified by the ordered pair (home, away); a swapped order is a different match. |
| D11 (from O4) | Team names are normalised when a `Team` is created: leading and trailing whitespace is removed, runs of whitespace inside a name become one space (a non-breaking space counts as a space), then each word (split on a space or a hyphen) is capitalised and the rest is lower case, using `Locale.ROOT`. Two exceptions: the acronyms USA, UK, UAE, DR, RPA and ZEA are always in capitals, and "and" between two words stays in lower case. "spain", "SPAIN" and " Spain " are the same team, always stored and shown as "Spain". Rationale: one team cannot enter the board twice because of case or spacing, and names always look the same. Cost: the library cannot tell an acronym from a word typed in capitals, so the list is fixed in the code and a missing one is treated as a word: "DPR Korea" becomes "Dpr Korea". This is noted in "Trade-offs made" in `README.md`. Alternatives: names shown as given and compared by a separate key; case-sensitive names, where "Spain" and "spain" are different teams. Null or blank team names and the same team on both sides throw `IllegalArgumentException`. State conflicts use two custom exceptions: `MatchNotFoundException` and `TeamAlreadyPlayingException`. |
| D12 (from O5) | Negative scores throw `IllegalArgumentException`. A score may decrease, e.g. from 3:2 to 2:2 after VAR. |
| D13 (from O6) | An operation on an unknown match throws `MatchNotFoundException`, to avoid silent errors. |
| D14 (from O7) | The scoreboard is thread-safe with one private lock. Matches are kept in a map by `MatchKey` and the playing teams in a set, so no operation searches through all matches. Every read and change of this state runs under the lock; the summary is copied under the lock and sorted outside it. Rationale: checking whether a team is playing and adding the match happen as one step (D9), a summary always shows one moment in time (D5), callers cannot lock the board from outside, and one lock is simple. Cost: changes to different matches wait for each other. Alternatives: `synchronized` methods, which lock on `this`, so external code could take the lock; `ReadWriteLock`, which was slower than the plain lock in a simple measurement, because the locked steps are very short; `ConcurrentHashMap`, which lets different matches change at the same time, but a summary could mix scores from different moments. |
| D15 (from O16) | Updating a match with the same score is a no-op; the update is idempotent. |
| D16 (from O17) | `ScoreBoard` is a sealed interface that permits only `InMemoryScoreBoard`, a package-private final class. Callers get a board from the static factory `ScoreBoard.inMemory()`. Rationale: the interface is the only public face, so the implementation can change without breaking callers; sealing prevents outside implementations, so adding the fifth operation is not a breaking change. Cost: library users cannot write their own implementation of `ScoreBoard`, not even a test dummy. Alternatives: a public interface plus a public implementation, where the interface only mirrors the class; a single class without an interface, where extracting one later would break callers. `Match` is a record: immutable, with `equals`/`hashCode` for free; changing the score creates a new object. Operations return this immutable `Match` snapshot. The summary is an unmodifiable list of matches, sorted on read. Rationale: with a handful of matches, O(n log n) is negligible. Alternative: a sorted structure such as `TreeSet`, which breaks when the score of a match already inside it changes. `toString()` uses an en dash, e.g. `Uruguay 6 – Italy 6`. The separator is defined once as a constant, so tests and code cannot mix it up with a hyphen. |
| D17 (from O8) | Sequence counter only, no `Clock` injection. Start time is not part of the requirements (see D4). |
| D18 (from O11) | `only-script` wrapper pinned to a current Maven version, 3.10.3 for now. The Enforcer sets the minimum separately (D8), which stays at 3.9. |
| D19 (from O12) | No formatter or linter for now; `.editorconfig` covers the basics. |
| D20 (from O13) | Plain JAR only, no sources or Javadoc jars. |
| D21 (from O14) | Rematches are allowed after a match has finished. A finished match leaves the board; the new one gets a new start number. |
| D22 (from O17) | Package `com.simplelibrary.scoreboard`, with the exceptions in `com.simplelibrary.scoreboard.exceptions`. Public API: `ScoreBoard`, `Match`, `Side`, `MatchNotFoundException`, `TeamAlreadyPlayingException`. Package-private: `InMemoryScoreBoard` (D16). |
| D23 (from O9) | Classpath only, no `module-info`; revisit if the library grows. |
| D24 (from O15) | Fifth operation: `Match scoreGoal(String home, String away, Side side)` adds one goal to one side of a match in progress and returns its snapshot. `Side` is a public top-level enum: `HOME`, `AWAY`. Rationale: with only `updateScore`, a client must read the score and then write it, so two feeds reporting a goal at once lose one goal. `scoreGoal` reads and writes in one step under the lock (D14). A null side throws `IllegalArgumentException("Side must not be null")`, checked before the lock, like the name checks (D11). An unknown match throws `MatchNotFoundException` (D13). Alternatives: `updateScore` only, where clients read then write, so two feeds lose a goal; `findMatchOf(team)`, which is read-only and adds no new behaviour; `getFinishedMatches()`, which needs new state to keep, and rematches (D21) make the history harder; `cancelMatch()`, which is almost the same as `finishMatch`. |
| D25 | The library is distributed as a plain JAR (D20) attached to a GitHub Release. Pushing a `v*` tag runs `.github/workflows/release.yml`, which checks that the tag is on `main` and matches the `pom.xml` version, runs `verify`, then creates the release. Tags are pushed by hand, after the pull request is merged (D7). Rationale: anyone can download the JAR without an account or token, and it needs no extra infrastructure. Cost: users install the JAR into their local Maven repository by hand. Alternatives: Maven Central, which needs a verified namespace, signing, and sources and Javadoc jars (against D20); GitHub Packages, where even public Maven packages need a token to download. |
| D26 | Two package-private records carry the identity rules: `Team` validates and normalises a name (D11), `MatchKey` is the ordered pair of teams (D10) and rejects the same team on both sides. The board finds matches by `MatchKey`, used as the key of its map (D14). Adding a goal and the total score move to package-private methods of `Match`. The public API (D22) and the normalisation rules (D11) stay the same. The 90% coverage threshold (D3) also covers `Team` and `MatchKey`. Rationale: a lookup no longer needs a `Match` with a made-up 0-0 score, and the domain rules live in the domain types, not in the board. Cost: two more types, and a name is normalised once for the key and once for the `Match`. Alternative: public types and `Match(Team, Team, ...)`, which would break callers. |
| — | Test naming convention: `should_X_when_Y`. |

API shape (D4, D11, D16, D22):

```java
public sealed interface ScoreBoard permits InMemoryScoreBoard {
    static ScoreBoard inMemory() { return new InMemoryScoreBoard(); }
    Match startMatch(String home, String away);
    Match updateScore(String home, String away, int homeScore, int awayScore);
    Match finishMatch(String home, String away);
    Match scoreGoal(String home, String away, Side side);
    List<Match> getSummary();
    /* ... */
}
public record Match(String home, String away, int homeScore, int awayScore) {
    public Match { /* validates and normalises the names (D11) */ }
    /* ... */
}
public enum Side { HOME, AWAY }
final class InMemoryScoreBoard implements ScoreBoard {
    private record Entry(Match match, long startNumber) { /* ... */ }
    /* ... */
}

// package com.simplelibrary.scoreboard.exceptions
public class MatchNotFoundException extends IllegalStateException { /* ... */ }
public class TeamAlreadyPlayingException extends IllegalStateException { /* ... */ }
```

## 4. Project structure

Maven directories only; the package and type names are in D22.

```
live-scoreboard/
├── pom.xml
├── README.md
├── AI.md
├── mvnw, mvnw.cmd
├── .mvn/wrapper/
├── docs/
│   ├── plan.md
│   └── QA-checklist.md
└── src/
    ├── main/java
    ├── main/resources
    └── test/java
```

## 5. TDD roadmap

JUnit 6 + AssertJ. Each slice is Red, Green (commit), Refactor (commit), as set out in D2.

**0. Bootstrap**
- Maven Wrapper (D18).
- `pom.xml` (D3, D6, D8, D20): JUnit 6, AssertJ, Surefire, JaCoCo thresholds, release 25, versions in `<properties>`,
  Enforcer with Java 25+ and minimum Maven version 3.9. Plain JAR only.
- CI on JDK 25, using GitHub Actions.
- One smoke test to prove the pipeline: `should_run_tests_when_build_starts`.

**1. Summary**
- `should_return_empty_summary_when_no_match_started`

**2. Start a match**
- `should_list_match_at_0_0_when_match_started`
- `should_strip_whitespace_when_team_name_is_padded` (D11)
- `should_throw_illegal_argument_when_starting_with_null_team_name` (D11)
- `should_throw_illegal_argument_when_starting_with_blank_team_name` (D11)
- `should_throw_illegal_argument_when_starting_with_same_team_on_both_sides` (D11)
- `should_throw_team_already_playing_when_either_team_is_in_progress` (D9)
- `should_throw_team_already_playing_when_name_case_differs` (D9, D11)
- `should_throw_illegal_argument_when_team_names_differ_only_in_case` (D11)
- `should_collapse_spaces_when_team_name_has_extra_spaces_inside` (D11)
- `should_capitalise_team_names_when_match_started` (D11)
- `should_format_match_like_brief_when_converted_to_string` (D16)
- `should_throw_when_caller_modifies_summary` (D5)
- `should_keep_returned_summary_unchanged_when_board_changes_later` (D5)

**3. Update the score**
- `should_show_new_score_when_score_updated`
- `should_update_match_when_name_has_different_case_or_padding` (D11)
- `should_throw_illegal_argument_when_score_is_negative` (D12)
- `should_throw_illegal_argument_when_updating_with_null_team_name` (D11)
- `should_throw_illegal_argument_when_updating_with_blank_team_name` (D11)
- `should_throw_illegal_argument_when_updating_with_same_team_on_both_sides` (D11)
- `should_accept_update_when_score_decreases` (D12)
- `should_leave_match_unchanged_when_score_is_the_same` (D15)
- `should_throw_match_not_found_when_updating_unknown_match` (D13)
- `should_throw_match_not_found_when_team_order_is_swapped` (D10, D13)
- `should_update_only_that_match_when_it_was_not_started_first` (D10)
- `should_show_normalised_names_when_match_not_found` (D11, D13)

**4. Finish a match**
- `should_remove_match_when_finished`
- `should_finish_match_when_name_has_different_case_or_padding` (D11)
- `should_throw_illegal_argument_when_finishing_with_null_team_name` (D11)
- `should_throw_illegal_argument_when_finishing_with_blank_team_name` (D11)
- `should_throw_illegal_argument_when_finishing_with_same_team_on_both_sides` (D11)
- `should_throw_match_not_found_when_finishing_unknown_match` (D13)
- `should_throw_match_not_found_when_finishing_with_swapped_team_order` (D10, D13)
- `should_allow_rematch_when_previous_match_finished` (D21)

**5. Ordering by total score**
- `should_order_by_total_score_when_totals_differ`

**6. Tie-break**
- `should_put_latest_started_first_when_totals_equal` (D4)
- `should_rank_rematch_as_latest_when_totals_equal` (D21)
- `should_keep_start_order_when_scores_are_updated_in_different_order` (D4): start A, then B;
  update B first, then A to the same total; B stays on top.

**7. Acceptance**
- `should_order_summary_like_brief_when_five_matches_played`: the five-match scenario from section 2.

**8. Snapshot immutability**
- Both D5 tests moved to the end of step 2, so they could fail first. In step 5, `List.copyOf` was replaced by the
  sort's `toList()`, which is also unmodifiable; both D5 tests still pass. The step number stays, so references to
  other steps remain valid.

**9. Concurrency**
- `should_keep_all_updates_consistent_when_called_from_many_threads` (D14)
- Uses many threads and `@RepeatedTest`. Note: a race may not appear in the Red phase, so the test can pass by luck
  before synchronisation is added.

**10. Fifth operation: score a goal (D24)**
- `should_add_goal_to_home_team_when_home_scores` (D24)
- `should_add_goal_to_away_team_when_away_scores` (D24)
- `should_throw_when_scoring_in_unknown_match` (D13, D24)
- `should_count_every_goal_when_scored_from_many_threads` (D14, D24)
- `should_throw_when_side_is_null` (D11, D24)
- Lands as one `feat` commit (tests + implementation together, one Green), on its own branch and pull request.
  Any refactor is a separate commit (D2).

**11. Refactor pass**
- `should_start_only_one_match_when_many_threads_start_with_same_team` (D9, D14): a guard test (D2).
- Update `README.md`, `AI.md` and `docs/QA-checklist.md`.

**12. After v1.0.0: domain types, team names and concurrency**
- `should_normalise_name_when_team_created` (D11)
- `should_throw_illegal_argument_when_name_is_null` (D11)
- `should_throw_illegal_argument_when_name_is_blank` (D11)
- `should_identify_teams_by_normalised_name_when_created_from_names` (D10, D11, D26)
- `should_throw_illegal_argument_when_both_teams_are_the_same` (D11, D26)
- `should_involve_only_its_own_teams_when_asked` (D9, D26)
- `should_write_only_whole_acronyms_in_capitals_when_team_created` (D11)
- `should_keep_and_in_lower_case_when_it_joins_two_words` (D11)
- `should_treat_non_breaking_space_as_a_space_when_team_created` (D11)
- `should_throw_illegal_argument_when_name_is_only_non_breaking_spaces` (D11)
- `should_return_consistent_summaries_when_matches_start_change_and_finish` (D5, D14)
- `should_finish_match_only_once_when_many_threads_finish_it` (D13, D14)
- `should_not_bring_match_back_when_it_is_updated_while_finishing` (D13, D14)
- `should_keep_summary_correct_after_every_step_when_matches_run_at_the_same_time` (D4, D12, D21)
- The last four are guard tests (D2).

## 6. Definition of Done

- `./mvnw verify` is green.
- JaCoCo thresholds from D3 are met.
- The acceptance scenario passes.
- `README.md` has Assumptions, Reasoning and Trade-offs made; `AI.md` is complete.
- The fifth operation is in its own `feat` commit.
- No TODOs remain.

## 7. Companion documents

- `docs/QA-checklist.md`: tracks progress and acceptance checks.
- `README.md` (updated as we go): Assumptions, Reasoning, Trade-offs made. It documents the decisions that affect
  behaviour and the API; process and build decisions stay in this plan.
- `AI.md`: brief summary of how AI was used, prompt history, artefacts that guided the implementation.

## 8. Outstanding issues

None.
