package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MatchTest {

    @ParameterizedTest
    @CsvSource({
        "uruguay, ITALY, 6, 6, Uruguay 6 – Italy 6",
        "Spain, Brazil, 10, 2, Spain 10 – Brazil 2"
    })
    void should_format_match_like_brief_when_converted_to_string(
        String home, String away, int homeScore, int awayScore, String expected) {
        assertThat(new Match(home, away, homeScore, awayScore)).hasToString(expected);
    }
}
