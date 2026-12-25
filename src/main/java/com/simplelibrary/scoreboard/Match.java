package com.simplelibrary.scoreboard;

/**
 * An immutable snapshot of one match.
 *
 * @param home the home team, normalised
 * @param away the away team, normalised
 * @param homeScore the home score
 * @param awayScore the away score
 */
public record Match(String home, String away, int homeScore, int awayScore) {

    private static final String SEPARATOR = " \u2013 ";

    /**
     * Validates the scores and normalises the team names: whitespace is stripped and collapsed, and each word
     * (after a space or a hyphen) is capitalised, so {@code " spain "} becomes {@code "Spain"}.
     *
     * @throws IllegalArgumentException if a name is null or blank, both names are the same team, or a score is
     *     negative
     */
    public Match {
        home = new Team(home).name();
        away = new Team(away).name();
        if (home.equals(away)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Scores must not be negative");
        }
    }

    /**
     * Formats the match with an en dash, e.g. {@code Uruguay 6 – Italy 6}.
     */
    @Override
    public String toString() {
        return home + " " + homeScore + SEPARATOR + away + " " + awayScore;
    }
}
