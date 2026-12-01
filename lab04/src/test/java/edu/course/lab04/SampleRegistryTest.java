package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleRegistryTest {

    @Test
    void findsSameValueUsingDistinctLogicallyEqualKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId putKey = new SampleId("iris", 42);
        SampleId lookupKey = new SampleId("iris", 42);
        DataSample sample = new DataSample("iris-42", "setosa", SampleStatus.READY, new double[]{5.1, 3.5, 1.4});

        registry.put(putKey, sample);

        assertNotSame(putKey, lookupKey);
        assertTrue(registry.containsKey(lookupKey));
        assertEquals(sample, registry.get(lookupKey));
        assertEquals(1, registry.size());
    }

    @Test
    void replacesValueForEqualKeyWithoutIncreasingSize() {
        SampleRegistry registry = new SampleRegistry();
        SampleId firstKey = new SampleId("mnist", 7);
        SampleId secondKey = new SampleId("mnist", 7);
        DataSample initial = new DataSample("mnist-7", "seven", SampleStatus.RAW, new double[]{0.1, 0.9});
        DataSample updated = new DataSample("mnist-7", "seven", SampleStatus.READY, new double[]{0.2, 0.8});

        assertNull(registry.put(firstKey, initial));
        DataSample previous = registry.put(secondKey, updated);

        assertEquals(initial, previous);
        assertEquals(1, registry.size());
        assertEquals(updated, registry.get(new SampleId("mnist", 7)));
    }

    @Test
    void storesDistinctValuesForUnequalSampleIdsWithSameHashCode() {
        SampleRegistry registry = new SampleRegistry();
        // В Java "Aa".hashCode() == "BB".hashCode() == 2112, поэтому хеш-коды ключей совпадают.
        SampleId firstKey = new SampleId("Aa", 1);
        SampleId secondKey = new SampleId("BB", 1);
        DataSample firstSample = new DataSample("aa-1", "classA", SampleStatus.READY, new double[]{1.0, 2.0});
        DataSample secondSample = new DataSample("bb-1", "classB", SampleStatus.VALIDATED, new double[]{3.0, 4.0});

        assertNotEquals(firstKey, secondKey);
        assertEquals(firstKey.hashCode(), secondKey.hashCode());

        registry.put(firstKey, firstSample);
        registry.put(secondKey, secondSample);

        assertEquals(2, registry.size());
        assertEquals(firstSample, registry.get(new SampleId("Aa", 1)));
        assertEquals(secondSample, registry.get(new SampleId("BB", 1)));
    }

    @Test
    void removesExistingKeyAndReturnsNullForMissingKey() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("imagenet", 100);
        DataSample sample = new DataSample("img-100", "cat", SampleStatus.READY, new double[]{0.5, 0.25});

        registry.put(id, sample);
        DataSample removed = registry.remove(new SampleId("imagenet", 100));

        assertEquals(sample, removed);
        assertFalse(registry.containsKey(id));
        assertNull(registry.get(id));
        assertNull(registry.remove(id));
        assertEquals(0, registry.size());
        assertTrue(registry.isEmpty());
    }

    @Test
    void rejectsNullKeysAndNullValues() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("iris", 1);
        DataSample sample = new DataSample("iris-1", "setosa", SampleStatus.RAW, new double[]{1.0});

        assertThrows(IllegalArgumentException.class, () -> registry.put(null, sample));
        assertThrows(IllegalArgumentException.class, () -> registry.put(id, null));
        assertThrows(IllegalArgumentException.class, () -> registry.get(null));
        assertThrows(IllegalArgumentException.class, () -> registry.remove(null));
        assertThrows(IllegalArgumentException.class, () -> registry.containsKey(null));
    }
}
