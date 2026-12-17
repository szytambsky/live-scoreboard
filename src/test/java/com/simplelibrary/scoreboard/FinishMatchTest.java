package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
}
