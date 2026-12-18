package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class ScoreGoalTest {

    private static final int THREADS = 32;
    private static final int GOALS_PER_THREAD = 100;

    private final ScoreBoard board = ScoreBoard.inMemory();

    @Test
    void should_add_goal_to_home_team_when_home_scores() {
        board.startMatch("Mexico", "Canada");
        board.updateScore("Mexico", "Canada", 1, 2);

        Match scored = board.scoreGoal("Mexico", "Canada", Side.HOME);

        assertThat(scored).isEqualTo(new Match("Mexico", "Canada", 2, 2));
        assertThat(board.getSummary()).containsExactly(scored);
    }

    @Test
    void should_add_goal_to_away_team_when_away_scores() {
        board.startMatch("Mexico", "Canada");
        board.updateScore("Mexico", "Canada", 1, 2);

        Match scored = board.scoreGoal("Mexico", "Canada", Side.AWAY);

        assertThat(scored).isEqualTo(new Match("Mexico", "Canada", 1, 3));
        assertThat(board.getSummary()).containsExactly(scored);
    }

    @Test
    void should_throw_when_scoring_in_unknown_match() {
        board.startMatch("Mexico", "Canada");

        assertThatThrownBy(() -> board.scoreGoal("Spain", "Brazil", Side.HOME))
            .isInstanceOf(MatchNotFoundException.class)
            .hasMessage("No match in progress with home team Spain and away team Brazil");
    }

    @RepeatedTest(20)
    void should_count_every_goal_when_scored_from_many_threads() throws Exception {
        board.startMatch("Mexico", "Canada");
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < THREADS; i++) {
                Side side = i % 2 == 0 ? Side.HOME : Side.AWAY;
                results.add(executor.submit(() -> {
                    start.await();
                    for (int goal = 0; goal < GOALS_PER_THREAD; goal++) {
                        board.scoreGoal("Mexico", "Canada", side);
                    }
                    return null;
                }));
            }
            start.countDown();

            for (Future<?> result : results) {
                result.get();
            }
        }

        int goalsPerSide = THREADS / 2 * GOALS_PER_THREAD;
        assertThat(board.getSummary()).containsExactly(new Match("Mexico", "Canada", goalsPerSide, goalsPerSide));
    }

    @Test
    void should_throw_when_side_is_null() {
        board.startMatch("Mexico", "Canada");

        assertThatIllegalArgumentException()
            .isThrownBy(() -> board.scoreGoal("Mexico", "Canada", null))
            .withMessage("Side must not be null");
        assertThat(board.getSummary()).containsExactly(new Match("Mexico", "Canada", 0, 0));
    }
}
