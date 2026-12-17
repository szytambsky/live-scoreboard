package com.simplelibrary.scoreboard.exceptions;

public class MatchNotFoundException extends IllegalStateException {

    public MatchNotFoundException(String home, String away) {
        super("No match in progress with home team " + home + " and away team " + away);
    }
}
