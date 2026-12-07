package edu.course.lab05;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void createsValidSampleAndChecksReadyStatus() {
        DataSample ready = new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY);
        DataSample raw = new DataSample("S-102", "dog", "camera-2", 64, SampleStatus.RAW);

        assertEquals("S-101", ready.getId());
        assertEquals("cat", ready.getLabel());
        assertEquals("camera-1", ready.getSource());
        assertEquals(128, ready.getFeatureCount());
        assertEquals(SampleStatus.READY, ready.getStatus());
        assertTrue(ready.isReady());
        assertFalse(raw.isReady());
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", "camera-1", 128, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(" ", "cat", "camera-1", 128, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "", "camera-1", 128, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "   ", 128, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera-1", 0, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera-1", -5, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", "camera-1", 128, null));
    }
}
