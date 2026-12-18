package com.simplelibrary.scoreboard.exceptions;

/**
 * Thrown when a match cannot start because one of its teams is already in a match in progress.
 */
public class TeamAlreadyPlayingException extends IllegalStateException {

    /**
     * Creates the exception with a message that names the team.
     *
     * @param team the normalised name of the team that is already playing
     */
    public TeamAlreadyPlayingException(String team) {
        super(team + " is already playing");
    }
}
