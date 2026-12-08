package edu.course.lab08;

import java.util.Objects;

/**
 * Неизменяемая сводка по одной числовой части набора данных: сумма, среднее и размер.
 */
public final class ChunkSummary {

    private final double sum;
    private final double average;
    private final int count;

    public ChunkSummary(double sum, double average, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Chunk count must be positive");
        }
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("Sum must be finite");
        }
        if (!Double.isFinite(average)) {
            throw new IllegalArgumentException("Average must be finite");
        }
        this.sum = sum;
        this.average = average;
        this.count = count;
    }

    public double getSum() {
        return sum;
    }

    public double getAverage() {
        return average;
    }

    public int getCount() {
        return count;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChunkSummary other)) {
            return false;
        }
        return count == other.count
                && Double.compare(other.sum, sum) == 0
                && Double.compare(other.average, average) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sum, average, count);
    }

    @Override
    public String toString() {
        return "ChunkSummary{sum=" + sum + ", average=" + average + ", count=" + count + "}";
    }
}
