package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class TeamTest {

    @ParameterizedTest
    @CsvSource({
        "' Spain ', Spain",
        "SPAIN, Spain",
        "'South  Korea', South Korea",
        "guinea-bissau, Guinea-Bissau"
    })
    void should_normalise_name_when_team_created(String name, String expected) {
        assertThat(new Team(name).name()).isEqualTo(expected);
    }

    @Test
    void should_throw_illegal_argument_when_name_is_null() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> new Team(null))
            .withMessage("Team names must not be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void should_throw_illegal_argument_when_name_is_blank(String blank) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> new Team(blank))
            .withMessage("Team names must not be blank");
    }

    @ParameterizedTest
    @CsvSource({
        "usa, USA",
        "Uk, UK",
        "RPA, RPA",
        "zea, ZEA",
        "uae, UAE",
        "DR Congo, DR Congo",
        "ukraine, Ukraine"
    })
    void should_write_only_whole_acronyms_in_capitals_when_team_created(String name, String expected) {
        assertThat(new Team(name).name()).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bosnia and Herzegovina", "BOSNIA AND HERZEGOVINA"})
    void should_keep_and_in_lower_case_when_it_joins_two_words(String name) {
        assertThat(new Team(name).name()).isEqualTo("Bosnia and Herzegovina");
    }

    @ParameterizedTest
    @ValueSource(strings = {"South\u00A0Korea", "\u00A0South Korea\u00A0", "South \u00A0 Korea"})
    void should_treat_non_breaking_space_as_a_space_when_team_created(String name) {
        assertThat(new Team(name).name()).isEqualTo("South Korea");
    }

    @Test
    void should_throw_illegal_argument_when_name_is_only_non_breaking_spaces() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> new Team("\u00A0\u00A0"))
            .withMessage("Team names must not be blank");
    }
}
