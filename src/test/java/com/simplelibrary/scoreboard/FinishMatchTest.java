package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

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
}
