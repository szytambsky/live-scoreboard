package com.simplelibrary.scoreboard;

public record Match(String home, String away, int homeScore, int awayScore) {

    public Match {
        if (home == null || away == null) {
            throw new IllegalArgumentException("Team names must not be null");
        }
        if (home.isBlank() || away.isBlank()) {
            throw new IllegalArgumentException("Team names must not be blank");
        }
        home = home.strip().replaceAll("\\s+", " ");
        away = away.strip().replaceAll("\\s+", " ");
        if (home.equalsIgnoreCase(away)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
    }
}
