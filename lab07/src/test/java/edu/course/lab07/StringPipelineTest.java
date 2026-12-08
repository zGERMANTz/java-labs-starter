package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты подготовительной части ЛР 7.
 */
class StringPipelineTest {

    private final StringPipeline pipeline = new StringPipeline();

    @Test
    void filtersNormalizesAndSortsStringsWithoutMutatingOriginalList() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> snapshot = List.copyOf(input);

        List<String> result = pipeline.normalizeAndSort(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(snapshot, input);
        assertNotSame(input, result);
    }

    @Test
    void ignoresNullAndBlankStringsAndHandlesEmptyList() {
        List<String> input = new ArrayList<>();
        input.add("  dog ");
        input.add(null);
        input.add("   ");
        input.add("cat");

        assertEquals(List.of("CAT", "DOG"), pipeline.normalizeAndSort(input));
        assertTrue(pipeline.normalizeAndSort(List.of()).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> pipeline.normalizeAndSort(null));
    }
}
