package com.simplelibrary.scoreboard;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class InMemoryScoreBoard implements ScoreBoard {

    private static final Comparator<Entry> SUMMARY_ORDER =
        Comparator.comparingInt(Entry::totalScore).reversed()
            .thenComparing(Comparator.comparingLong(Entry::startNumber).reversed());

    private final Object lock = new Object();
    private final List<Entry> entries = new ArrayList<>();
    private long nextStartNumber;

    private record Entry(MatchKey key, Match match, long startNumber) {

        int totalScore() {
            return match.homeScore() + match.awayScore();
        }

        Entry withMatch(Match updated) {
            return new Entry(key, updated, startNumber);
        }

        Entry withGoal(Side side) {
            return withMatch(switch (side) {
                case HOME -> new Match(match.home(), match.away(), match.homeScore() + 1, match.awayScore());
                case AWAY -> new Match(match.home(), match.away(), match.homeScore(), match.awayScore() + 1);
            });
        }
    }

    @Override
    public Match startMatch(String home, String away) {
        MatchKey key = MatchKey.of(home, away);
        Match match = new Match(home, away, 0, 0);
        synchronized (lock) {
            requireNotPlaying(key.home());
            requireNotPlaying(key.away());
            entries.add(new Entry(key, match, nextStartNumber++));
        }
        return match;
    }

    private void requireNotPlaying(Team team) {
        for (Entry entry : entries) {
            if (entry.key().involves(team)) {
                throw new TeamAlreadyPlayingException(team.name());
            }
        }
    }

    @Override
    public Match updateScore(String home, String away, int homeScore, int awayScore) {
        MatchKey key = MatchKey.of(home, away);
        Match updated = new Match(home, away, homeScore, awayScore);
        synchronized (lock) {
            int index = indexOf(key);
            entries.set(index, entries.get(index).withMatch(updated));
        }
        return updated;
    }

    private int indexOf(MatchKey key) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).key().equals(key)) {
                return i;
            }
        }
        throw new MatchNotFoundException(key.home().name(), key.away().name());
    }

    @Override
    public Match finishMatch(String home, String away) {
        MatchKey key = MatchKey.of(home, away);
        synchronized (lock) {
            return entries.remove(indexOf(key)).match();
        }
    }

    @Override
    public Match scoreGoal(String home, String away, Side side) {
        MatchKey key = MatchKey.of(home, away);
        if (side == null) {
            throw new IllegalArgumentException("Side must not be null");
        }
        synchronized (lock) {
            int index = indexOf(key);
            Entry scored = entries.get(index).withGoal(side);
            entries.set(index, scored);
            return scored.match();
        }
    }

    @Override
    public List<Match> getSummary() {
        synchronized (lock) {
            return entries.stream()
                .sorted(SUMMARY_ORDER)
                .map(Entry::match)
                .toList();
        }
    }
}
