package com.simplelibrary.scoreboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BuildSmokeTest {

    @Test
    void should_run_tests_when_build_starts() {
        assertThat(1 + 1).isEqualTo(2);
    }
}
