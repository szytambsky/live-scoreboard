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

    private record Entry(Match match, long startNumber) {

        int totalScore() {
            return match.homeScore() + match.awayScore();
        }

        Entry withMatch(Match updated) {
            return new Entry(updated, startNumber);
        }
    }

    @Override
    public Match startMatch(String home, String away) {
        Match match = new Match(home, away, 0, 0);
        synchronized (lock) {
            requireNotPlaying(match.home());
            requireNotPlaying(match.away());
            entries.add(new Entry(match, nextStartNumber++));
        }
        return match;
    }

    private void requireNotPlaying(String team) {
        for (Entry entry : entries) {
            Match match = entry.match();
            if (match.home().equals(team) || match.away().equals(team)) {
                throw new TeamAlreadyPlayingException(team);
            }
        }
    }

    @Override
    public Match updateScore(String home, String away, int homeScore, int awayScore) {
        Match updated = new Match(home, away, homeScore, awayScore);
        synchronized (lock) {
            int index = indexOf(updated);
            entries.set(index, entries.get(index).withMatch(updated));
        }
        return updated;
    }

    private int indexOf(Match wanted) {
        for (int i = 0; i < entries.size(); i++) {
            Match match = entries.get(i).match();
            if (match.home().equals(wanted.home()) && match.away().equals(wanted.away())) {
                return i;
            }
        }
        throw new MatchNotFoundException(wanted.home(), wanted.away());
    }

    @Override
    public Match finishMatch(String home, String away) {
        Match wanted = new Match(home, away, 0, 0);
        synchronized (lock) {
            return entries.remove(indexOf(wanted)).match();
        }
    }

    @Override
    public Match scoreGoal(String home, String away, Side side) {
        Match wanted = new Match(home, away, 0, 0);
        if (side == null) {
            throw new IllegalArgumentException("Side must not be null");
        }
        synchronized (lock) {
            int index = indexOf(wanted);
            Entry entry = entries.get(index);
            Match current = entry.match();
            Match scored = switch (side) {
                case HOME -> new Match(current.home(), current.away(), current.homeScore() + 1, current.awayScore());
                case AWAY -> new Match(current.home(), current.away(), current.homeScore(), current.awayScore() + 1);
            };
            entries.set(index, entry.withMatch(scored));
            return scored;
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
