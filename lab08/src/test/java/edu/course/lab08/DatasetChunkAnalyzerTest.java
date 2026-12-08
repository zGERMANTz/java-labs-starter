package edu.course.lab08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatasetChunkAnalyzerTest {

    private final DatasetChunkAnalyzer analyzer = new DatasetChunkAnalyzer();

    @Test
    void computesSumAverageAndCountWithoutModifyingChunk() {
        double[] chunk = {2.0, 4.0, 6.0, 8.0};

        ChunkSummary summary = analyzer.apply(chunk);

        assertEquals(20.0, summary.getSum(), 1e-9);
        assertEquals(5.0, summary.getAverage(), 1e-9);
        assertEquals(4, summary.getCount());
        assertArrayEquals(new double[]{2.0, 4.0, 6.0, 8.0}, chunk, 1e-9);
    }

    @Test
    void rejectsNullEmptyAndNonFiniteChunks() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.apply(null));
        assertThrows(IllegalArgumentException.class, () -> analyzer.apply(new double[]{}));
        assertThrows(IllegalArgumentException.class, () -> analyzer.apply(new double[]{1.0, Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> analyzer.apply(new double[]{1.0, Double.POSITIVE_INFINITY}));
    }
}
