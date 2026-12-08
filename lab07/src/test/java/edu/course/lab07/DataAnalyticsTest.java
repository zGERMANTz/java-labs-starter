package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void handlesEmptyListForAllOperations() {
        List<DataSample> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(analytics.normalizedSortedLabels(empty).isEmpty());
        assertTrue(analytics.countBySource(empty).isEmpty());
        assertTrue(analytics.findMaxFeatureSample(empty).isEmpty());
        assertTrue(analytics.sortByFeatureCountAndLabel(empty).isEmpty());
        assertTrue(analytics.averageFeatureCountBySource(empty).isEmpty());
    }

    @Test
    void handlesSingleElementForAllOperations() {
        DataSample single = new DataSample("S-1", " Cat ", "cam-1", 128, SampleStatus.READY);
        List<DataSample> samples = List.of(single);

        assertEquals(List.of(single), analytics.filterByStatus(samples, SampleStatus.READY));
        assertTrue(analytics.filterByStatus(samples, SampleStatus.RAW).isEmpty());
        assertEquals(List.of("cat"), analytics.normalizedSortedLabels(samples));
        assertEquals(Map.of("cam-1", 1L), analytics.countBySource(samples));

        Optional<DataSample> maxSample = analytics.findMaxFeatureSample(samples);
        assertTrue(maxSample.isPresent());
        assertEquals(single, maxSample.orElseThrow());

        assertEquals(List.of(single), analytics.sortByFeatureCountAndLabel(samples));
        assertEquals(128.0, analytics.averageFeatureCountBySource(samples).get("cam-1"), 1e-9);
    }

    @Test
    void filtersNormalizesGroupsAndComputesGroupAveragesForMultipleStatusesAndSources() {
        DataSample s1 = new DataSample("S-1", " Cat ", "cam-1", 100, SampleStatus.READY);
        DataSample s2 = new DataSample("S-2", "DOG", "cam-2", 64, SampleStatus.RAW);
        DataSample s3 = new DataSample("S-3", "cat", "cam-1", 200, SampleStatus.READY);
        DataSample s4 = new DataSample("S-4", "Bird", "mic-1", 32, SampleStatus.VALIDATED);
        DataSample s5 = new DataSample("S-5", "dog", "cam-2", 96, SampleStatus.VALIDATED);
        List<DataSample> samples = List.of(s1, s2, s3, s4, s5);

        assertEquals(List.of(s1, s3), analytics.filterByStatus(samples, SampleStatus.READY));
        assertEquals(List.of(s4, s5), analytics.filterByStatus(samples, SampleStatus.VALIDATED));
        assertEquals(List.of("bird", "cat", "dog"), analytics.normalizedSortedLabels(samples));

        Map<String, Long> counts = analytics.countBySource(samples);
        assertEquals(List.of("cam-1", "cam-2", "mic-1"), new ArrayList<>(counts.keySet()));
        assertEquals(2L, counts.get("cam-1"));
        assertEquals(2L, counts.get("cam-2"));
        assertEquals(1L, counts.get("mic-1"));

        Map<String, Double> averages = analytics.averageFeatureCountBySource(samples);
        assertEquals(List.of("cam-1", "cam-2", "mic-1"), new ArrayList<>(averages.keySet()));
        assertEquals(150.0, averages.get("cam-1"), 1e-9);
        assertEquals(80.0, averages.get("cam-2"), 1e-9);
        assertEquals(32.0, averages.get("mic-1"), 1e-9);
    }

    @Test
    void sortsByFeatureCountAndBreaksTiesByNormalizedLabelAndId() {
        DataSample s1 = new DataSample("S-3", "dog", "cam-1", 64, SampleStatus.READY);
        DataSample s2 = new DataSample("S-2", "Cat", "cam-2", 64, SampleStatus.RAW);
        DataSample s3 = new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.VALIDATED);
        DataSample s4 = new DataSample("S-4", "bird", "mic-1", 32, SampleStatus.READY);
        DataSample s5 = new DataSample("S-5", "ant", "cam-3", 128, SampleStatus.READY);

        List<DataSample> sorted = analytics.sortByFeatureCountAndLabel(List.of(s1, s2, s3, s4, s5));

        assertEquals(List.of(s4, s3, s2, s1, s5), sorted);
    }

    @Test
    void returnsEmptyOptionalWhenNoMaxElementAndPresentOptionalOtherwise() {
        Optional<DataSample> missing = analytics.findMaxFeatureSample(List.of());
        assertTrue(missing.isEmpty());
        assertNull(missing.orElse(null));

        DataSample low = new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.RAW);
        DataSample high = new DataSample("S-2", "dog", "cam-2", 256, SampleStatus.READY);

        Optional<DataSample> found = analytics.findMaxFeatureSample(List.of(low, high));
        assertEquals(Optional.of(high), found);
    }

    @Test
    void doesNotModifyInputListAcrossAllAnalyticsMethods() {
        List<DataSample> input = new ArrayList<>(List.of(
                new DataSample("S-3", "Dog", "cam-2", 128, SampleStatus.READY),
                new DataSample("S-1", "Cat", "cam-1", 64, SampleStatus.RAW),
                new DataSample("S-2", "Bird", "cam-1", 64, SampleStatus.VALIDATED)
        ));
        List<DataSample> snapshot = List.copyOf(input);

        analytics.filterByStatus(input, SampleStatus.READY);
        analytics.normalizedSortedLabels(input);
        analytics.countBySource(input);
        analytics.findMaxFeatureSample(input);
        analytics.sortByFeatureCountAndLabel(input);
        analytics.averageFeatureCountBySource(input);

        assertEquals(snapshot, input);
    }

    @Test
    void rejectsNullArgumentsAndNullElements() {
        List<DataSample> withNull = new ArrayList<>();
        withNull.add(new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.READY));
        withNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(null, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(withNull, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class, () -> analytics.normalizedSortedLabels(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.countBySource(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.findMaxFeatureSample(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndLabel(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.averageFeatureCountBySource(null));
    }
}
