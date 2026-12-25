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
     * (after a space or a hyphen) is capitalised, so {@code " spain "} becomes {@code "Spain"}. The acronyms USA,
     * UK, UAE, DR, RPA and ZEA stay in capitals, and "and" between two words stays in lower case.
     *
     * @throws IllegalArgumentException if a name is null or blank, both names are the same team, or a score is
     *     negative
     */
    public Match {
        MatchKey key = MatchKey.of(home, away);
        home = key.home().name();
        away = key.away().name();
        if (homeScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Scores must not be negative");
        }
    }

    int totalScore() {
        return homeScore + awayScore;
    }

    Match withGoal(Side side) {
        return switch (side) {
            case HOME -> new Match(home, away, homeScore + 1, awayScore);
            case AWAY -> new Match(home, away, homeScore, awayScore + 1);
        };
    }

    /**
     * Formats the match with an en dash, e.g. {@code Uruguay 6 – Italy 6}.
     */
    @Override
    public String toString() {
        return home + " " + homeScore + SEPARATOR + away + " " + awayScore;
    }
}
