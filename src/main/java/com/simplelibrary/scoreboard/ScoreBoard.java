package com.simplelibrary.scoreboard;

import java.util.List;

public sealed interface ScoreBoard permits InMemoryScoreBoard {

    static ScoreBoard inMemory() {
        return new InMemoryScoreBoard();
    }

    Match startMatch(String home, String away);

    Match updateScore(String home, String away, int homeScore, int awayScore);

    List<Match> getSummary();
}
