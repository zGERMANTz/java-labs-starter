package edu.course.lab07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void createsValidSampleAndChecksReadyStatus() {
        DataSample sample = new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY);

        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
        assertTrue(sample.isReady());
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", "cam-1", 10, SampleStatus.RAW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "   ", "cam-1", 10, SampleStatus.RAW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "", 10, SampleStatus.RAW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "cam-1", 0, SampleStatus.RAW));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "cam-1", 10, null));
    }
}
