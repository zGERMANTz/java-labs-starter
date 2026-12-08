package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Подготовительная часть ЛР 7: обработка списка строк через последовательный Stream API
 * без изменения исходного списка.
 */
public final class StringPipeline {

    public List<String> normalizeAndSort(List<String> input) {
        if (input == null) {
            throw new IllegalArgumentException("Input list must not be null");
        }
        return input.stream()
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
