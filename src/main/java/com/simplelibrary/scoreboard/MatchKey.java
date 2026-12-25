package com.simplelibrary.scoreboard;

record MatchKey(Team home, Team away) {

    MatchKey {
        if (home.equals(away)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
    }

    static MatchKey of(String home, String away) {
        return new MatchKey(new Team(home), new Team(away));
    }

    boolean involves(Team team) {
        return home.equals(team) || away.equals(team);
    }
}
