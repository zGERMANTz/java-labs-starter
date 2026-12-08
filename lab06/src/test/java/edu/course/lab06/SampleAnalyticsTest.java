package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private final SampleAnalytics analytics = new SampleAnalytics();

    @Test
    void countsSamplesByStatusInEnumMap() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam-1", 128, SampleStatus.READY),
                new DataSample("S-2", "dog", "cam-2", 64, SampleStatus.RAW),
                new DataSample("S-3", "bird", "cam-1", 128, SampleStatus.READY),
                new DataSample("S-4", "fox", "mic-1", 32, SampleStatus.VALIDATED),
                new DataSample("S-5", "wolf", "cam-2", 64, SampleStatus.READY)
        );

        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples);

        assertEquals(3, counts.size());
        assertEquals(1, counts.get(SampleStatus.RAW));
        assertEquals(1, counts.get(SampleStatus.VALIDATED));
        assertEquals(3, counts.get(SampleStatus.READY));
        assertEquals(
                List.of(SampleStatus.RAW, SampleStatus.VALIDATED, SampleStatus.READY),
                new ArrayList<>(counts.keySet()));
    }

    @Test
    void collectsUniqueSourcesPreservingFirstSeenOrder() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam-2", 128, SampleStatus.READY),
                new DataSample("S-2", "dog", "cam-1", 64, SampleStatus.RAW),
                new DataSample("S-3", "bird", "cam-2", 128, SampleStatus.READY),
                new DataSample("S-4", "fox", "mic-1", 32, SampleStatus.VALIDATED),
                new DataSample("S-5", "wolf", "cam-1", 64, SampleStatus.READY)
        );

        Set<String> sources = analytics.uniqueSources(samples);

        assertEquals(3, sources.size());
        assertEquals(List.of("cam-2", "cam-1", "mic-1"), new ArrayList<>(sources));
    }

    @Test
    void sortsByFeatureCountThenIdWithoutModifyingOriginalList() {
        DataSample s1 = new DataSample("S-20", "cat", "cam-1", 128, SampleStatus.READY);
        DataSample s2 = new DataSample("S-05", "dog", "cam-2", 64, SampleStatus.RAW);
        DataSample s3 = new DataSample("S-10", "bird", "cam-1", 128, SampleStatus.VALIDATED);
        DataSample s4 = new DataSample("S-01", "fox", "mic-1", Integer.MAX_VALUE, SampleStatus.READY);
        DataSample s5 = new DataSample("S-02", "wolf", "cam-3", 64, SampleStatus.READY);

        List<DataSample> original = new ArrayList<>(List.of(s1, s2, s3, s4, s5));
        List<DataSample> snapshot = List.copyOf(original);

        List<DataSample> sorted = analytics.sortByFeatureCountAndId(original);

        assertEquals(List.of(s5, s2, s3, s1, s4), sorted);
        assertEquals(snapshot, original);
        assertNotSame(original, sorted);
    }

    @Test
    void handlesEmptyInputListForAllAnalyticsMethods() {
        List<DataSample> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.uniqueSources(empty).isEmpty());
        assertTrue(analytics.sortByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    void rejectsNullListAndNullElements() {
        List<DataSample> withNull = new ArrayList<>();
        withNull.add(new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.READY));
        withNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.uniqueSources(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndId(null));

        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.uniqueSources(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndId(withNull));
    }
}
