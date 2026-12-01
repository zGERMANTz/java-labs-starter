package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleIdTest {

    @Test
    void equalKeysHaveSameHashCode() {
        SampleId first = new SampleId("iris", 10);
        SampleId second = new SampleId("iris", 10);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void keysDifferingInDatasetOrObservationNumberAreNotEqual() {
        SampleId base = new SampleId("iris", 10);
        SampleId differentDataset = new SampleId("mnist", 10);
        SampleId differentNumber = new SampleId("iris", 11);

        assertNotEquals(base, differentDataset);
        assertNotEquals(base, differentNumber);
    }

    @Test
    void equalsReturnsFalseForNullAndObjectOfDifferentType() {
        SampleId id = new SampleId("iris", 1);

        assertFalse(id.equals(null));
        assertFalse(id.equals("iris:1"));
        assertFalse(id.equals(new Book("978-0-13-468599-1", "Effective Java")));
    }

    @Test
    void acceptsZeroObservationNumber() {
        SampleId id = new SampleId("cifar10", 0);

        assertEquals("cifar10", id.getDatasetName());
        assertEquals(0, id.getObservationNumber());
    }

    @Test
    void rejectsNullBlankDatasetNameOrNegativeObservationNumber() {
        assertThrows(IllegalArgumentException.class, () -> new SampleId(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new SampleId("  ", 1));
        assertThrows(IllegalArgumentException.class, () -> new SampleId("iris", -1));
    }
}
