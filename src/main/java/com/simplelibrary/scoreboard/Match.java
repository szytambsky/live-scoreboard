package com.simplelibrary.scoreboard;

import java.util.Locale;
import java.util.regex.Pattern;

public record Match(String home, String away, int homeScore, int awayScore) {

    private static final Pattern WORD_START = Pattern.compile("(?:^|[ -])\\p{L}");
    private static final String SEPARATOR = " \u2013 ";

    public Match {
        if (home == null || away == null) {
            throw new IllegalArgumentException("Team names must not be null");
        }
        if (home.isBlank() || away.isBlank()) {
            throw new IllegalArgumentException("Team names must not be blank");
        }
        home = normalise(home);
        away = normalise(away);
        if (home.equals(away)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Scores must not be negative");
        }
    }

    private static String normalise(String name) {
        String lowerCase = name.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return WORD_START.matcher(lowerCase)
            .replaceAll(start -> start.group().toUpperCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return home + " " + homeScore + SEPARATOR + away + " " + awayScore;
    }
}
