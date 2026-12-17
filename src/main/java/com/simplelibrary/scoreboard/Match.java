package com.simplelibrary.scoreboard;

public record Match(String home, String away, int homeScore, int awayScore) {

    public Match {
        if (home == null || away == null) {
            throw new IllegalArgumentException("Team names must not be null");
        }
        home = home.strip();
        away = away.strip();
    }
}
