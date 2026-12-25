package com.simplelibrary.scoreboard;

import java.util.Locale;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record Team(String name) {

    private static final Pattern WORD = Pattern.compile("(?<![^ -])(\\p{L})([^ -]*)");
    private static final Set<String> ACRONYMS = Set.of("USA", "UK", "UAE", "DR", "RPA", "ZEA");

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
        return WORD.matcher(lowerCase)
            .replaceAll(word -> Matcher.quoteReplacement(capitalise(word)));
    }

    private static String capitalise(MatchResult word) {
        String upperCase = word.group().toUpperCase(Locale.ROOT);
        if (ACRONYMS.contains(upperCase)) {
            return upperCase;
        }
        if (word.start() > 0 && word.group().equals("and")) {
            return word.group();
        }
        return word.group(1).toUpperCase(Locale.ROOT) + word.group(2);
    }
}
