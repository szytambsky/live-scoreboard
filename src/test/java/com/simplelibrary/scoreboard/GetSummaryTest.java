package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import java.util.List;

class GetSummaryTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_return_empty_summary_when_no_match_started() {
        assertThat(board.getSummary()).isEmpty();
    }

    @Test
    void should_throw_when_caller_modifies_summary() {
        Match started = board.startMatch("Mexico", "Canada");
        Match other = new Match("Spain", "Brazil", 0, 0);
        List<Match> summary = board.getSummary();

        assertThatThrownBy(() -> summary.add(other))
            .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> summary.remove(started))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void should_keep_returned_summary_unchanged_when_board_changes_later() {
        Match first = board.startMatch("Mexico", "Canada");
        List<Match> summary = board.getSummary();

        board.startMatch("Spain", "Brazil");

        assertThat(summary).containsExactly(first);
    }
}
