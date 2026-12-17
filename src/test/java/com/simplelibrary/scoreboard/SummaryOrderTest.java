package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SummaryOrderTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_order_by_total_score_when_totals_differ() {
        board.startMatch("Mexico", "Canada");
        board.startMatch("Spain", "Brazil");
        board.startMatch("Germany", "France");
        Match low = board.updateScore("Germany", "France", 1, 0);
        Match high = board.updateScore("Spain", "Brazil", 2, 2);
        Match middle = board.updateScore("Mexico", "Canada", 0, 2);

        assertThat(board.getSummary()).containsExactly(high, middle, low);
    }

    @Test
    void should_put_latest_started_first_when_totals_equal() {
        Match first = board.startMatch("Mexico", "Canada");
        Match second = board.startMatch("Spain", "Brazil");
        Match third = board.startMatch("Germany", "France");

        assertThat(board.getSummary()).containsExactly(third, second, first);
    }

    @Test
    void should_rank_rematch_as_latest_when_totals_equal() {
        board.startMatch("Mexico", "Canada");
        Match other = board.startMatch("Spain", "Brazil");
        board.finishMatch("Mexico", "Canada");

        Match rematch = board.startMatch("Mexico", "Canada");

        assertThat(board.getSummary()).containsExactly(rematch, other);
    }

    @Test
    void should_keep_start_order_when_scores_are_updated_in_different_order() {
        board.startMatch("Mexico", "Canada");
        board.startMatch("Spain", "Brazil");
        Match latestStarted = board.updateScore("Spain", "Brazil", 1, 0);
        Match latestUpdated = board.updateScore("Mexico", "Canada", 0, 1);

        assertThat(board.getSummary()).containsExactly(latestStarted, latestUpdated);
    }

    @Test
    void should_order_summary_like_brief_when_five_matches_played() {
        board.startMatch("Mexico", "Canada");
        board.startMatch("Spain", "Brazil");
        board.startMatch("Germany", "France");
        board.startMatch("Uruguay", "Italy");
        board.startMatch("Argentina", "Australia");
        board.updateScore("Mexico", "Canada", 0, 5);
        board.updateScore("Spain", "Brazil", 10, 2);
        board.updateScore("Germany", "France", 2, 2);
        board.updateScore("Uruguay", "Italy", 6, 6);
        board.updateScore("Argentina", "Australia", 3, 1);

        assertThat(board.getSummary()).extracting(Match::toString).containsExactly(
            "Uruguay 6 – Italy 6",
            "Spain 10 – Brazil 2",
            "Mexico 0 – Canada 5",
            "Argentina 3 – Australia 1",
            "Germany 2 – France 2");
    }
}
