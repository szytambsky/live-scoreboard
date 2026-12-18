package com.simplelibrary.scoreboard;

import java.util.List;

/**
 * A live scoreboard of the football matches in progress.
 *
 * <p>A match is identified by its ordered pair of team names (home, away). Names are normalised as in
 * {@link Match}. Every operation is thread-safe.
 */
public sealed interface ScoreBoard permits InMemoryScoreBoard {

    /**
     * Creates an empty scoreboard that keeps its matches in memory.
     *
     * @return a new, empty scoreboard
     */
    static ScoreBoard inMemory() {
        return new InMemoryScoreBoard();
    }

    /**
     * Starts a match at 0-0.
     *
     * @param home the home team
     * @param away the away team
     * @return the new match
     * @throws IllegalArgumentException if a name is null or blank, or both names are the same team
     * @throws com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlayingException if either team is already
     *     in a match in progress
     */
    Match startMatch(String home, String away);

    /**
     * Sets both scores of a match in progress. A score may go down; the same score changes nothing.
     *
     * @param home the home team
     * @param away the away team
     * @param homeScore the new home score
     * @param awayScore the new away score
     * @return the updated match
     * @throws IllegalArgumentException if a name is invalid or a score is negative
     * @throws com.simplelibrary.scoreboard.exceptions.MatchNotFoundException if no such match is in progress
     */
    Match updateScore(String home, String away, int homeScore, int awayScore);

    /**
     * Finishes a match in progress and removes it from the board.
     *
     * @param home the home team
     * @param away the away team
     * @return the match with its final score
     * @throws IllegalArgumentException if a name is invalid
     * @throws com.simplelibrary.scoreboard.exceptions.MatchNotFoundException if no such match is in progress
     */
    Match finishMatch(String home, String away);

    /**
     * Adds one goal to one side of a match in progress, reading and writing the score in one step.
     *
     * @param home the home team
     * @param away the away team
     * @param side the side that scored
     * @return the updated match
     * @throws IllegalArgumentException if a name is invalid or the side is null
     * @throws com.simplelibrary.scoreboard.exceptions.MatchNotFoundException if no such match is in progress
     */
    Match scoreGoal(String home, String away, Side side);

    /**
     * Returns the matches in progress, by total score descending; on a tie, the most recently started first.
     *
     * @return an unmodifiable snapshot that later changes to the board do not affect
     */
    List<Match> getSummary();
}
