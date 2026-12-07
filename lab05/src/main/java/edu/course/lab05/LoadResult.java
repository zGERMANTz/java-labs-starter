package edu.course.lab05;

import java.util.List;
import java.util.Objects;

/**
 * Итог загрузки файла: неизменяемый список корректных наблюдений
 * и неизменяемый список ошибок валидации.
 */
public final class LoadResult {

    private final List<DataSample> samples;
    private final List<ValidationError> errors;

    public LoadResult(List<DataSample> samples, List<ValidationError> errors) {
        if (samples == null) {
            throw new IllegalArgumentException("Samples list must not be null");
        }
        if (errors == null) {
            throw new IllegalArgumentException("Errors list must not be null");
        }
        this.samples = List.copyOf(samples);
        this.errors = List.copyOf(errors);
    }

    public List<DataSample> getSamples() {
        return samples;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LoadResult other)) {
            return false;
        }
        return samples.equals(other.samples) && errors.equals(other.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(samples, errors);
    }

    @Override
    public String toString() {
        return "LoadResult{samples=" + samples.size() + ", errors=" + errors.size() + "}";
    }
}
