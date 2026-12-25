package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MatchKeyTest {

    @Test
    void should_identify_teams_by_normalised_name_when_created_from_names() {
        MatchKey key = MatchKey.of(" mexico ", "CANADA");

        assertThat(key).isEqualTo(new MatchKey(new Team("Mexico"), new Team("Canada")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Mexico", " mexico "})
    void should_throw_illegal_argument_when_both_teams_are_the_same(String away) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> MatchKey.of("Mexico", away))
            .withMessage("A team cannot play against itself");
    }

    @ParameterizedTest
    @CsvSource({
        "Mexico, true",
        "Canada, true",
        "Spain, false"
    })
    void should_involve_only_its_own_teams_when_asked(String team, boolean expected) {
        MatchKey key = MatchKey.of("Mexico", "Canada");

        assertThat(key.involves(new Team(team))).isEqualTo(expected);
    }
}
