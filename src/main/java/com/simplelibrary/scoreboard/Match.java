package com.simplelibrary.scoreboard;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * An immutable snapshot of one match.
 *
 * @param home the home team, normalised
 * @param away the away team, normalised
 * @param homeScore the home score
 * @param awayScore the away score
 */
public record Match(String home, String away, int homeScore, int awayScore) {

    private static final Pattern WORD_START = Pattern.compile("(?:^|[ -])\\p{L}");
    private static final String SEPARATOR = " \u2013 ";

    /**
     * Validates the scores and normalises the team names: whitespace is stripped and collapsed, and each word
     * (after a space or a hyphen) is capitalised, so {@code " spain "} becomes {@code "Spain"}.
     *
     * @throws IllegalArgumentException if a name is null or blank, both names are the same team, or a score is
     *     negative
     */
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

    /**
     * Formats the match with an en dash, e.g. {@code Uruguay 6 – Italy 6}.
     */
    @Override
    public String toString() {
        return home + " " + homeScore + SEPARATOR + away + " " + awayScore;
    }
}
