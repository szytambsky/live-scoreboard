package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException;
import org.junit.jupiter.api.RepeatedTest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class ConcurrencyTest {

    private static final int THREADS = 32;
    private static final int UPDATES_PER_THREAD = 100;
    private static final int READERS = 4;
    private static final int ROUNDS = 20;
    private static final int FINISHES = 100;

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

    @RepeatedTest(20)
    void should_start_only_one_match_when_many_threads_start_with_same_team() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < THREADS; i++) {
                String away = "Away " + i;
                results.add(executor.submit(() -> {
                    start.await();
                    try {
                        board.startMatch("Spain", away);
                        return true;
                    } catch (TeamAlreadyPlayingException _) {
                        return false;
                    }
                }));
            }
            start.countDown();

            int started = 0;
            for (Future<Boolean> result : results) {
                if (result.get()) {
                    started++;
                }
            }

            assertThat(started).isEqualTo(1);
            assertThat(board.getSummary()).hasSize(1);
        }
    }

    @RepeatedTest(20)
    void should_return_consistent_summaries_when_matches_start_change_and_finish() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch writing = new CountDownLatch(THREADS);
        List<Future<Match>> lastMatches = new ArrayList<>();
        List<Future<?>> reads = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS + READERS)) {
            for (int i = 0; i < THREADS; i++) {
                String home = "Home " + i;
                String away = "Away " + i;
                lastMatches.add(executor.submit(() -> {
                    try {
                        start.await();
                        for (int round = 0; round < ROUNDS; round++) {
                            playMatch(home, away);
                            board.finishMatch(home, away);
                        }
                        return playMatch(home, away);
                    } finally {
                        writing.countDown();
                    }
                }));
            }
            for (int i = 0; i < READERS; i++) {
                reads.add(executor.submit(() -> {
                    start.await();
                    do {
                        assertConsistent(board.getSummary());
                    } while (writing.getCount() > 0);
                    return null;
                }));
            }
            start.countDown();

            List<Match> expected = new ArrayList<>();
            for (Future<Match> lastMatch : lastMatches) {
                expected.add(lastMatch.get());
            }
            for (Future<?> read : reads) {
                read.get();
            }

            assertThat(board.getSummary()).containsExactlyInAnyOrderElementsOf(expected);
        }
    }

    private Match playMatch(String home, String away) {
        board.startMatch(home, away);
        board.scoreGoal(home, away, Side.HOME);
        board.updateScore(home, away, 2, 1);
        return board.scoreGoal(home, away, Side.AWAY);
    }

    private static void assertConsistent(List<Match> summary) {
        assertThat(summary).isSortedAccordingTo(
            Comparator.comparingInt((Match match) -> match.homeScore() + match.awayScore()).reversed());
        assertThat(summary).extracting(Match::home).doesNotHaveDuplicates();
    }

    @RepeatedTest(20)
    void should_finish_match_only_once_when_many_threads_finish_it() throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            for (int round = 0; round < ROUNDS; round++) {
                board.startMatch("Mexico", "Canada");
                Match played = board.updateScore("Mexico", "Canada", 0, 5);
                Match other = board.startMatch("Spain", "Brazil");
                CountDownLatch start = new CountDownLatch(1);
                List<Future<Match>> results = new ArrayList<>();

                for (int i = 0; i < THREADS; i++) {
                    results.add(executor.submit(() -> {
                        start.await();
                        try {
                            return board.finishMatch("Mexico", "Canada");
                        } catch (MatchNotFoundException _) {
                            return null;
                        }
                    }));
                }
                start.countDown();

                List<Match> finished = new ArrayList<>();
                for (Future<Match> result : results) {
                    if (result.get() != null) {
                        finished.add(result.get());
                    }
                }

                assertThat(finished).containsExactly(played);
                assertThat(board.getSummary()).containsExactly(other);
                board.finishMatch("Spain", "Brazil");
            }
        }
    }

    @RepeatedTest(20)
    void should_not_bring_match_back_when_it_is_updated_while_finishing() throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            for (int i = 0; i < FINISHES; i++) {
                Match started = board.startMatch("Mexico", "Canada");
                Match other = board.startMatch("Spain", "Brazil");
                CountDownLatch updating = new CountDownLatch(1);
                Future<Match> finished = executor.submit(() -> {
                    updating.await();
                    return board.finishMatch("Mexico", "Canada");
                });

                updating.countDown();
                Match lastUpdate = updateUntilFinished(started, finished);

                assertThat(finished.get()).isEqualTo(lastUpdate);
                assertThat(board.getSummary()).containsExactly(other);
                board.finishMatch("Spain", "Brazil");
            }
        }
    }

    private Match updateUntilFinished(Match started, Future<Match> finished) {
        Match last = started;
        try {
            for (int score = 1; ; score++) {
                boolean alreadyFinished = finished.isDone();
                last = board.updateScore(started.home(), started.away(), score, score);
                assertThat(alreadyFinished).as("updated after it was finished").isFalse();
            }
        } catch (MatchNotFoundException _) {
            return last;
        }
    }
}
