package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class StreamPrep {

    public static List<String> processStrings(List<String> input) {
        return input.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
