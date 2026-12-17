package com.simplelibrary.scoreboard;

public record Match(String home, String away, int homeScore, int awayScore) {

    public Match {
        home = home.strip();
        away = away.strip();
    }
}
