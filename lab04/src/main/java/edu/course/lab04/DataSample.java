package edu.course.lab04;

import java.util.Arrays;
import java.util.Objects;

/**
 * Наблюдение (элемент датасета) для профильного варианта ИИ.
 * Самостоятельная модель внутри модуля lab04 без зависимости от lab02.
 */
public class DataSample {

    private final String id;
    private final String label;
    private SampleStatus status;
    private final double[] features;

    public DataSample(String id, String label, SampleStatus status, double[] features) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Sample id must not be null or blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Label must not be null or blank");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Features array must not be null or empty");
        }

        this.id = id;
        this.label = label;
        this.status = status;
        this.features = Arrays.copyOf(features, features.length);
    }

    public void changeStatus(SampleStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("New status must not be null");
        }
        this.status = newStatus;
    }

    public boolean isReady() {
        return status == SampleStatus.READY;
    }

    public double averageFeature() {
        double sum = 0.0;
        for (double feature : features) {
            sum += feature;
        }
        return sum / features.length;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public SampleStatus getStatus() {
        return status;
    }

    public double[] getFeatures() {
        return Arrays.copyOf(features, features.length);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DataSample other)) {
            return false;
        }
        return id.equals(other.id)
                && label.equals(other.label)
                && status == other.status
                && Arrays.equals(features, other.features);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(id, label, status);
        result = 31 * result + Arrays.hashCode(features);
        return result;
    }

    @Override
    public String toString() {
        return "DataSample{id='" + id + "', label='" + label + "', status=" + status
                + ", features=" + Arrays.toString(features) + "}";
    }
}
