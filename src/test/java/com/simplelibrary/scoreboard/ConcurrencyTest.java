package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.RepeatedTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class ConcurrencyTest {

    private static final int THREADS = 32;
    private static final int UPDATES_PER_THREAD = 100;

    private final ScoreBoard board = ScoreBoard.inMemory();

    @RepeatedTest(20)
    void should_keep_all_updates_consistent_when_called_from_many_threads() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Match>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < THREADS; i++) {
                String home = "Home " + i;
                String away = "Away " + i;
                results.add(executor.submit(() -> {
                    start.await();
                    board.startMatch(home, away);
                    Match last = null;
                    for (int score = 1; score <= UPDATES_PER_THREAD; score++) {
                        last = board.updateScore(home, away, score, score);
                    }
                    return last;
                }));
            }
            start.countDown();

            List<Match> expected = new ArrayList<>();
            for (Future<Match> result : results) {
                expected.add(result.get());
            }

            assertThat(board.getSummary()).containsExactlyInAnyOrderElementsOf(expected);
        }
    }
}
