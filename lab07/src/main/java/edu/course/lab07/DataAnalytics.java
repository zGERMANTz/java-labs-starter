package edu.course.lab07;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Аналитика по наблюдениям DataSample (вариант ИИ) на основе последовательного Stream API.
 * Без циклов, без изменения входных коллекций, без внешнего изменяемого состояния и без parallelStream.
 */
public final class DataAnalytics {

    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        requireValidSamples(samples);
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> normalizedSortedLabels(List<DataSample> samples) {
        requireValidSamples(samples);
        return samples.stream()
                .map(DataSample::getLabel)
                .map(String::strip)
                .map(label -> label.toLowerCase(Locale.ROOT))
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<DataSample> samples) {
        requireValidSamples(samples);
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getSource,
                        LinkedHashMap::new,
                        Collectors.counting()));
    }

    public Optional<DataSample> findMaxFeatureSample(List<DataSample> samples) {
        requireValidSamples(samples);
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId));
    }

    public List<DataSample> sortByFeatureCountAndLabel(List<DataSample> samples) {
        requireValidSamples(samples);
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(sample -> sample.getLabel().strip().toLowerCase(Locale.ROOT))
                        .thenComparing(DataSample::getId))
                .toList();
    }

    /**
     * Дополнительная часть: среднее число признаков по каждому источнику.
     */
    public Map<String, Double> averageFeatureCountBySource(List<DataSample> samples) {
        requireValidSamples(samples);
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getSource,
                        LinkedHashMap::new,
                        Collectors.averagingInt(DataSample::getFeatureCount)));
    }

    private void requireValidSamples(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list must not be null");
        }
        if (samples.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Samples list must not contain null elements");
        }
    }
}
