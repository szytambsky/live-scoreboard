package com.simplelibrary.scoreboard;

import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException;

import java.util.ArrayList;
import java.util.Collections;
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
    public List<Match> getSummary() {
        return Collections.unmodifiableList(matches);
    }
}
