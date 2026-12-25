package com.simplelibrary.scoreboard;

import java.util.Locale;
import java.util.regex.Pattern;

record Team(String name) {

    private static final Pattern WORD_START = Pattern.compile("(?:^|[ -])\\p{L}");

    Team {
        if (name == null) {
            throw new IllegalArgumentException("Team names must not be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Team names must not be blank");
        }
        name = normalise(name);
    }

    private static String normalise(String name) {
        String lowerCase = name.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return WORD_START.matcher(lowerCase)
            .replaceAll(start -> start.group().toUpperCase(Locale.ROOT));
    }
}
