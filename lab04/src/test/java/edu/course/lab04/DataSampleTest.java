package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void createsValidDataSampleAndComputesAverageFeature() {
        DataSample sample = new DataSample("S-1", "setosa", SampleStatus.RAW, new double[]{1.0, 2.0, 3.0});

        assertEquals("S-1", sample.getId());
        assertEquals("setosa", sample.getLabel());
        assertEquals(SampleStatus.RAW, sample.getStatus());
        assertFalse(sample.isReady());
        assertEquals(2.0, sample.averageFeature(), 1e-9);
    }

    @Test
    void changesStatusAndReportsReady() {
        DataSample sample = new DataSample("S-2", "versicolor", SampleStatus.RAW, new double[]{4.5, 5.5});

        sample.changeStatus(SampleStatus.READY);

        assertEquals(SampleStatus.READY, sample.getStatus());
        assertTrue(sample.isReady());
    }

    @Test
    void defensivelyCopiesFeaturesArrayOnConstructionAndAccess() {
        double[] input = {1.0, 2.0, 3.0};
        DataSample sample = new DataSample("S-3", "virginica", SampleStatus.VALIDATED, input);

        input[0] = 999.0;
        double[] exported = sample.getFeatures();
        exported[1] = -500.0;

        assertArrayEquals(new double[]{1.0, 2.0, 3.0}, sample.getFeatures(), 1e-9);
    }

    @Test
    void rejectsInvalidArguments() {
        double[] features = {1.0, 2.0};
        assertThrows(IllegalArgumentException.class, () -> new DataSample(null, "cat", SampleStatus.RAW, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("S-1", " ", SampleStatus.RAW, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("S-1", "cat", null, features));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("S-1", "cat", SampleStatus.RAW, null));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("S-1", "cat", SampleStatus.RAW, new double[]{}));

        DataSample valid = new DataSample("S-1", "cat", SampleStatus.RAW, features);
        assertThrows(IllegalArgumentException.class, () -> valid.changeStatus(null));
    }
}
