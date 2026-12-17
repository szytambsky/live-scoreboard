package com.simplelibrary.scoreboard.exceptions;

public class TeamAlreadyPlayingException extends IllegalStateException {

    public TeamAlreadyPlayingException(String team) {
        super(team + " is already playing");
    }
}
