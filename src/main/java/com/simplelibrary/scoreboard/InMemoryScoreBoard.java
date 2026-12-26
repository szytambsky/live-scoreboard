package com.simplelibrary.scoreboard;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class InMemoryScoreBoard implements ScoreBoard {

    private static final Comparator<Entry> SUMMARY_ORDER =
        Comparator.comparingInt((Entry entry) -> entry.match().totalScore()).reversed()
            .thenComparing(Comparator.comparingLong(Entry::startNumber).reversed());

    private final Object lock = new Object();
    private final Map<MatchKey, Entry> matches = new HashMap<>();
    private final Set<Team> playingTeams = new HashSet<>();
    private long nextStartNumber;

    private record Entry(Match match, long startNumber) {

        Entry withMatch(Match updated) {
            return new Entry(updated, startNumber);
        }
    }

    @Override
    public Match startMatch(String home, String away) {
        MatchKey key = MatchKey.of(home, away);
        Match match = new Match(home, away, 0, 0);
        synchronized (lock) {
            requireNotPlaying(key.home());
            requireNotPlaying(key.away());
            matches.put(key, new Entry(match, nextStartNumber++));
            playingTeams.add(key.home());
            playingTeams.add(key.away());
        }
        return match;
    }

    private void requireNotPlaying(Team team) {
        if (playingTeams.contains(team)) {
            throw new TeamAlreadyPlayingException(team.name());
        }
    }

    @Override
    public Match updateScore(String home, String away, int homeScore, int awayScore) {
        MatchKey key = MatchKey.of(home, away);
        Match updated = new Match(home, away, homeScore, awayScore);
        synchronized (lock) {
            matches.put(key, find(key).withMatch(updated));
        }
        return updated;
    }

    private Entry find(MatchKey key) {
        Entry entry = matches.get(key);
        if (entry == null) {
            throw new MatchNotFoundException(key.home().name(), key.away().name());
        }
        return entry;
    }

    @Override
    public Match finishMatch(String home, String away) {
        MatchKey key = MatchKey.of(home, away);
        synchronized (lock) {
            Match finished = find(key).match();
            matches.remove(key);
            playingTeams.remove(key.home());
            playingTeams.remove(key.away());
            return finished;
        }
    }

    @Override
    public Match scoreGoal(String home, String away, Side side) {
        MatchKey key = MatchKey.of(home, away);
        if (side == null) {
            throw new IllegalArgumentException("Side must not be null");
        }
        synchronized (lock) {
            Entry entry = find(key);
            Match scored = entry.match().withGoal(side);
            matches.put(key, entry.withMatch(scored));
            return scored;
        }
    }

    @Override
    public List<Match> getSummary() {
        List<Entry> snapshot;
        synchronized (lock) {
            snapshot = new ArrayList<>(matches.values());
        }
        return snapshot.stream()
            .sorted(SUMMARY_ORDER)
            .map(Entry::match)
            .toList();
    }
}
