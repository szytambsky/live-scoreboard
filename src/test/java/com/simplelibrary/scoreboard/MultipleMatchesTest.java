package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MultipleMatchesTest {

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_keep_summary_correct_after_every_step_when_matches_run_at_the_same_time() {
        Match mexico = board.startMatch("Mexico", "Canada");
        Match spain = board.startMatch("Spain", "Brazil");
        Match germany = board.startMatch("Germany", "France");
        assertThat(board.getSummary()).containsExactly(germany, spain, mexico);

        mexico = board.scoreGoal("Mexico", "Canada", Side.HOME);
        assertThat(board.getSummary()).containsExactly(mexico, germany, spain);

        germany = board.scoreGoal("Germany", "France", Side.AWAY);
        assertThat(board.getSummary()).containsExactly(germany, mexico, spain);

        mexico = board.updateScore("Mexico", "Canada", 1, 1);
        assertThat(board.getSummary()).containsExactly(mexico, germany, spain);

        Match corrected = board.updateScore("Mexico", "Canada", 1, 0);
        assertThat(board.getSummary()).containsExactly(germany, corrected, spain);

        Match finished = board.finishMatch("Germany", "France");
        assertThat(finished).isEqualTo(new Match("Germany", "France", 0, 1));
        assertThat(board.getSummary()).containsExactly(corrected, spain);

        Match rematch = board.startMatch("Germany", "France");
        assertThat(board.getSummary()).containsExactly(corrected, rematch, spain);

        rematch = board.scoreGoal("Germany", "France", Side.HOME);
        assertThat(board.getSummary()).containsExactly(rematch, corrected, spain);
    }
}
