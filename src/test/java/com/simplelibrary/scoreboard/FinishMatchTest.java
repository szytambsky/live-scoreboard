package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FinishMatchTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_remove_match_when_finished() {
        board.startMatch("Mexico", "Canada");
        Match other = board.startMatch("Spain", "Brazil");
        board.updateScore("Mexico", "Canada", 0, 5);

        Match finished = board.finishMatch("Mexico", "Canada");

        assertThat(finished).isEqualTo(new Match("Mexico", "Canada", 0, 5));
        assertThat(board.getSummary()).containsExactly(other);
    }

    @ParameterizedTest
    @CsvSource({
        "mexico, Canada",
        "Mexico, CANADA",
        "' Mexico ', Canada",
        "Mexico, ' Canada '"
    })
    void should_finish_match_when_name_has_different_case_or_padding(String home, String away) {
        board.startMatch("Mexico", "Canada");

        Match finished = board.finishMatch(home, away);

        assertThat(finished).isEqualTo(new Match("Mexico", "Canada", 0, 0));
        assertThat(board.getSummary()).isEmpty();
    }

    @Test
    void should_throw_illegal_argument_when_finishing_with_null_team_name() {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch(null, "Canada"))
            .withMessage("Team names must not be null");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch("Mexico", null))
            .withMessage("Team names must not be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void should_throw_illegal_argument_when_finishing_with_blank_team_name(String blank) {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch(blank, "Canada"))
            .withMessage("Team names must not be blank");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch("Mexico", blank))
            .withMessage("Team names must not be blank");
    }

    @Test
    void should_throw_illegal_argument_when_finishing_with_same_team_on_both_sides() {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch("Mexico", "Mexico"))
            .withMessage("A team cannot play against itself");
        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.finishMatch("Mexico", " mexico "))
            .withMessage("A team cannot play against itself");
    }

    @ParameterizedTest
    @CsvSource({
        "Spain, Brazil",
        "Mexico, Brazil",
        "Brazil, Canada"
    })
    void should_throw_match_not_found_when_finishing_unknown_match(String home, String away) {
        board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.finishMatch(home, away))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team " + home + " and away team " + away);
    }

    @Test
    void should_throw_match_not_found_when_finishing_with_swapped_team_order() {
        Match started = board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.finishMatch("Canada", "Mexico"))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team Canada and away team Mexico");
        assertThat(board.getSummary()).containsExactly(started);
    }

    @Test
    void should_allow_rematch_when_previous_match_finished() {
        board.startMatch("Mexico", "Canada");
        board.updateScore("Mexico", "Canada", 0, 5);
        board.finishMatch("Mexico", "Canada");

        Match rematch = board.startMatch("Mexico", "Canada");

        assertThat(rematch).isEqualTo(new Match("Mexico", "Canada", 0, 0));
        assertThat(board.getSummary()).containsExactly(rematch);
    }
}
