package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class UpdateScoreTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_show_new_score_when_score_updated() {
        board.startMatch("Mexico", "Canada");
        Match other = board.startMatch("Spain", "Brazil");

        Match updated = board.updateScore("Mexico", "Canada", 0, 5);

        assertThat(updated).isEqualTo(new Match("Mexico", "Canada", 0, 5));
        assertThat(board.getSummary()).containsExactly(updated, other);
    }

    @ParameterizedTest
    @CsvSource({
        "mexico, Canada",
        "Mexico, CANADA",
        "' Mexico ', Canada",
        "Mexico, ' Canada '"
    })
    void should_update_match_when_name_has_different_case_or_padding(String home, String away) {
        board.startMatch("Mexico", "Canada");

        board.updateScore(home, away, 0, 5);

        assertThat(board.getSummary()).containsExactly(new Match("Mexico", "Canada", 0, 5));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 0",
        "0, -1"
    })
    void should_throw_illegal_argument_when_score_is_negative(int homeScore, int awayScore) {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore("Mexico", "Canada", homeScore, awayScore))
            .withMessage("Scores must not be negative");
    }

    @ParameterizedTest
    @CsvSource({
        "Spain, Brazil",
        "Mexico, Brazil",
        "Brazil, Canada"
    })
    void should_throw_match_not_found_when_updating_unknown_match(String home, String away) {
        board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.updateScore(home, away, 0, 5))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team " + home + " and away team " + away);
    }

    @Test
    void should_throw_illegal_argument_when_updating_with_null_team_name() {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore(null, "Canada", 0, 5))
            .withMessage("Team names must not be null");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore("Mexico", null, 0, 5))
            .withMessage("Team names must not be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void should_throw_illegal_argument_when_updating_with_blank_team_name(String blank) {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore(blank, "Canada", 0, 5))
            .withMessage("Team names must not be blank");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore("Mexico", blank, 0, 5))
            .withMessage("Team names must not be blank");
    }

    @Test
    void should_throw_illegal_argument_when_updating_with_same_team_on_both_sides() {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore("Mexico", "Mexico", 0, 5))
            .withMessage("A team cannot play against itself");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.updateScore("Mexico", " mexico ", 0, 5))
            .withMessage("A team cannot play against itself");
    }

    @ParameterizedTest
    @CsvSource({
        "2, 2",
        "3, 1"
    })
    void should_accept_update_when_score_decreases(int homeScore, int awayScore) {
        board.startMatch("Mexico", "Canada");
        board.updateScore("Mexico", "Canada", 3, 2);

        Match updated = board.updateScore("Mexico", "Canada", homeScore, awayScore);

        assertThat(updated).isEqualTo(new Match("Mexico", "Canada", homeScore, awayScore));
        assertThat(board.getSummary()).containsExactly(updated);
    }

    @Test
    void should_leave_match_unchanged_when_score_is_the_same() {
        board.startMatch("Mexico", "Canada");
        Match first = board.updateScore("Mexico", "Canada", 0, 5);

        Match second = board.updateScore("Mexico", "Canada", 0, 5);

        assertThat(second).isEqualTo(first);
        assertThat(board.getSummary()).containsExactly(first);
    }

    @Test
    void should_throw_match_not_found_when_team_order_is_swapped() {
        board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.updateScore("Canada", "Mexico", 5, 0))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team Canada and away team Mexico");
    }

    @Test
    void should_update_only_that_match_when_it_was_not_started_first() {
        Match first = board.startMatch("Mexico", "Canada");
        board.startMatch("Spain", "Brazil");

        Match updated = board.updateScore("Spain", "Brazil", 10, 2);

        assertThat(updated).isEqualTo(new Match("Spain", "Brazil", 10, 2));
        assertThat(board.getSummary()).containsExactlyInAnyOrder(first, updated);
    }

    @Test
    void should_show_normalised_names_when_match_not_found() {
        board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.updateScore(" spain ", "BRAZIL", 10, 2))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team Spain and away team Brazil");
    }
}
