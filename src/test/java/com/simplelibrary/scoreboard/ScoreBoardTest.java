package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ScoreBoardTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_return_empty_summary_when_no_match_started() {
        assertThat(board.getSummary()).isEmpty();
    }

    @Test
    void should_list_match_at_0_0_when_match_started() {
        Match started = board.startMatch("Mexico", "Canada");

        assertThat(started).isEqualTo(new Match("Mexico", "Canada", 0, 0));
        assertThat(board.getSummary()).containsExactly(started);
    }

    @Test
    void should_strip_whitespace_when_team_name_is_padded() {
        Match started = board.startMatch("  Mexico", "Canada  ");

        assertThat(started).isEqualTo(new Match("Mexico", "Canada", 0, 0));
    }

    @Test
    void should_throw_illegal_argument_when_starting_with_null_team_name() {
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch(null, "Canada"));
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch("Mexico", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void should_throw_illegal_argument_when_starting_with_blank_team_name(String blank) {
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch(blank, "Canada"));
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch("Mexico", blank));
    }

    @Test
    void should_throw_illegal_argument_when_starting_with_same_team_on_both_sides() {
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch("Mexico", "Mexico"));
        assertThatIllegalArgumentException().isThrownBy(() -> board.startMatch("Mexico", " Mexico "));
    }
}
