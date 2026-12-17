package com.simplelibrary.scoreboard;

import com.simplelibrary.scoreboard.exceptions.MatchNotFoundException;
import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class InMemoryScoreBoard implements ScoreBoard {

    private final List<Match> matches = new ArrayList<>();

    @Override
    public Match startMatch(String home, String away) {
        Match match = new Match(home, away, 0, 0);
        requireNotPlaying(match.home());
        requireNotPlaying(match.away());
        matches.add(match);
        return match;
    }

    private void requireNotPlaying(String team) {
        for (Match match : matches) {
            if (match.home().equals(team) || match.away().equals(team)) {
                throw new TeamAlreadyPlayingException(team);
            }
        }
    }

    @Override
    public Match updateScore(String home, String away, int homeScore, int awayScore) {
        Match updated = new Match(home, away, homeScore, awayScore);
        matches.set(indexOf(updated), updated);
        return updated;
    }

    private int indexOf(Match wanted) {
        for (int i = 0; i < matches.size(); i++) {
            Match match = matches.get(i);
            if (match.home().equals(wanted.home()) && match.away().equals(wanted.away())) {
                return i;
            }
        }
        throw new MatchNotFoundException(wanted.home(), wanted.away());
    }

    @Override
    public Match finishMatch(String home, String away) {
        Match wanted = new Match(home, away, 0, 0);
        return matches.remove(indexOf(wanted));
    }

    @Override
    public List<Match> getSummary() {
        return matches.stream()
            .sorted(Comparator.comparingInt(InMemoryScoreBoard::totalScore).reversed())
            .toList();
    }

    private static int totalScore(Match match) {
        return match.homeScore() + match.awayScore();
    }
}
