package edu.course.lab07;

import java.util.Objects;

/**
 * Профильная модель наблюдения (вариант ИИ) для Stream-аналитики в модуле lab07.
 * Автономна и не зависит от предыдущих Maven-модулей.
 */
public final class DataSample {

    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source, int featureCount, SampleStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Sample id must not be null or blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Label must not be null or blank");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Source must not be null or blank");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("Feature count must be positive");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }

        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public SampleStatus getStatus() {
        return status;
    }

    public boolean isReady() {
        return status == SampleStatus.READY;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DataSample other)) {
            return false;
        }
        return featureCount == other.featureCount
                && id.equals(other.id)
                && label.equals(other.label)
                && source.equals(other.source)
                && status == other.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, source, featureCount, status);
    }

    @Override
    public String toString() {
        return "DataSample{id='" + id + "', label='" + label + "', source='" + source
                + "', featureCount=" + featureCount + ", status=" + status + "}";
    }
}
