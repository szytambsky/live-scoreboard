package com.simplelibrary.scoreboard.exceptions;

/**
 * Thrown when no match with the given home and away teams is in progress.
 */
public class MatchNotFoundException extends IllegalStateException {

    /**
     * Creates the exception with a message that names both teams.
     *
     * @param home the normalised home team
     * @param away the normalised away team
     */
    public MatchNotFoundException(String home, String away) {
        super("No match in progress with home team " + home + " and away team " + away);
    }
}
