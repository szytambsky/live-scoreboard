package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ScoreBoardTest {

    @Test
    void should_return_empty_summary_when_no_match_started() {
        ScoreBoard board = ScoreBoard.inMemory();

        assertThat(board.getSummary()).isEmpty();
    }

    @Test
    void should_list_match_at_0_0_when_match_started() {
        ScoreBoard board = ScoreBoard.inMemory();

        Match started = board.startMatch("Mexico", "Canada");

        assertThat(started).isEqualTo(new Match("Mexico", "Canada", 0, 0));
        assertThat(board.getSummary()).containsExactly(started);
    }
}
