package com.simplelibrary.scoreboard;

import java.util.ArrayList;
import java.util.List;

final class InMemoryScoreBoard implements ScoreBoard {

    private final List<Match> matches = new ArrayList<>();

    @Override
    public Match startMatch(String home, String away) {
        Match match = new Match(home, away, 0, 0);
        matches.add(match);
        return match;
    }

    @Override
    public List<Match> getSummary() {
        return matches;
    }
}
