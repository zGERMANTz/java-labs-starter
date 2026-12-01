package edu.course.lab04;

import java.util.Objects;

/**
 * Неизменяемый составной ключ наблюдения: имя набора данных и номер наблюдения.
 * Оба поля участвуют и в equals, и в hashCode.
 */
public final class SampleId {

    private final String datasetName;
    private final int observationNumber;

    public SampleId(String datasetName, int observationNumber) {
        if (datasetName == null || datasetName.isBlank()) {
            throw new IllegalArgumentException("Dataset name must not be null or blank");
        }
        if (observationNumber < 0) {
            throw new IllegalArgumentException("Observation number must not be negative");
        }
        this.datasetName = datasetName;
        this.observationNumber = observationNumber;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public int getObservationNumber() {
        return observationNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SampleId other)) {
            return false;
        }
        return observationNumber == other.observationNumber
                && datasetName.equals(other.datasetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(datasetName, observationNumber);
    }

    @Override
    public String toString() {
        return "SampleId{datasetName='" + datasetName + "', observationNumber=" + observationNumber + "}";
    }
}
