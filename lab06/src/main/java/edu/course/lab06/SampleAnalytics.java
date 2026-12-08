package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Аналитика по наблюдениям DataSample (вариант ИИ) с использованием
 * стандартных коллекций, Comparator и обычных циклов (без Stream API).
 */
public final class SampleAnalytics {

    private static final Comparator<DataSample> BY_FEATURE_COUNT_AND_ID =
            new FeatureCountAndIdComparator();

    private static final class FeatureCountAndIdComparator implements Comparator<DataSample> {
        @Override
        public int compare(DataSample first, DataSample second) {
            int byFeatures = Integer.compare(first.getFeatureCount(), second.getFeatureCount());
            if (byFeatures != 0) {
                return byFeatures;
            }
            return first.getId().compareTo(second.getId());
        }
    }

    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list must not be null");
        }

        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("Sample element must not be null");
            }
            SampleStatus status = sample.getStatus();
            Integer current = counts.get(status);
            counts.put(status, current == null ? 1 : current + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list must not be null");
        }

        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("Sample element must not be null");
            }
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<DataSample> sortByFeatureCountAndId(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list must not be null");
        }

        List<DataSample> sorted = new ArrayList<>(samples.size());
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("Sample element must not be null");
            }
            sorted.add(sample);
        }
        sorted.sort(BY_FEATURE_COUNT_AND_ID);
        return sorted;
    }
}
