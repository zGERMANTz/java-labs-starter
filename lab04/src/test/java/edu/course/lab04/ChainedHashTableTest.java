package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainedHashTableTest {

    @Test
    void putsAndGetsByLogicallyEqualSampleId() {
        ChainedHashTable table = new ChainedHashTable();
        DataSample sample = new DataSample("iris-1", "setosa", SampleStatus.READY, new double[]{5.1, 3.5});

        assertNull(table.put(new SampleId("iris", 1), sample));

        assertEquals(1, table.size());
        assertFalse(table.isEmpty());
        assertTrue(table.containsKey(new SampleId("iris", 1)));
        assertEquals(sample, table.get(new SampleId("iris", 1)));
    }

    @Test
    void replacesExistingValueWithoutIncreasingSize() {
        ChainedHashTable table = new ChainedHashTable();
        DataSample first = new DataSample("iris-1", "setosa", SampleStatus.RAW, new double[]{1.0});
        DataSample second = new DataSample("iris-1", "setosa", SampleStatus.READY, new double[]{2.0});

        table.put(new SampleId("iris", 1), first);
        DataSample previous = table.put(new SampleId("iris", 1), second);

        assertEquals(first, previous);
        assertEquals(1, table.size());
        assertEquals(second, table.get(new SampleId("iris", 1)));
    }

    @Test
    void resolvesHashCollisionsInsideSameBucketAndRemovesChainNodesCorrectly() {
        // При емкости 16 все три ключа попадают в одну корзину:
        // "Aa" и "BB" дают одинаковый hashCode, а номер 17 отличается на 16, поэтому индекс корзины совпадает.
        ChainedHashTable table = new ChainedHashTable(16);
        SampleId keyA = new SampleId("Aa", 1);
        SampleId keyB = new SampleId("BB", 1);
        SampleId keyC = new SampleId("Aa", 17);

        assertEquals(keyA.hashCode(), keyB.hashCode());
        assertEquals(Math.floorMod(keyA.hashCode(), 16), Math.floorMod(keyC.hashCode(), 16));

        DataSample sampleA = new DataSample("a", "A", SampleStatus.RAW, new double[]{1.0});
        DataSample sampleB = new DataSample("b", "B", SampleStatus.VALIDATED, new double[]{2.0});
        DataSample sampleC = new DataSample("c", "C", SampleStatus.READY, new double[]{3.0});

        table.put(keyA, sampleA);
        table.put(keyB, sampleB);
        table.put(keyC, sampleC);

        assertEquals(3, table.size());
        assertEquals(sampleA, table.get(new SampleId("Aa", 1)));
        assertEquals(sampleB, table.get(new SampleId("BB", 1)));
        assertEquals(sampleC, table.get(new SampleId("Aa", 17)));

        // Цепочка в корзине: keyC -> keyB -> keyA.
        // Проверяем удаление из середины (keyB), затем из головы (keyC) и последнего элемента (keyA).
        assertEquals(sampleB, table.remove(new SampleId("BB", 1)));
        assertEquals(2, table.size());
        assertNull(table.get(keyB));
        assertEquals(sampleA, table.get(keyA));
        assertEquals(sampleC, table.get(keyC));

        assertEquals(sampleC, table.remove(keyC));
        assertEquals(1, table.size());
        assertEquals(sampleA, table.get(keyA));

        assertEquals(sampleA, table.remove(keyA));
        assertNull(table.remove(keyA));
        assertTrue(table.isEmpty());
    }

    @Test
    void resizesAndPreservesAllEntriesWhenLoadFactorExceeded() {
        ChainedHashTable table = new ChainedHashTable(2);
        int totalEntries = 20;

        for (int i = 0; i < totalEntries; i++) {
            SampleId id = new SampleId("dataset-" + (i % 3), i);
            DataSample sample = new DataSample("id-" + i, "label-" + i, SampleStatus.READY, new double[]{i, i + 0.5});
            table.put(id, sample);
        }

        assertEquals(totalEntries, table.size());
        assertTrue(table.bucketCount() > 2);

        for (int i = 0; i < totalEntries; i++) {
            SampleId lookup = new SampleId("dataset-" + (i % 3), i);
            DataSample found = table.get(lookup);
            assertNotNull(found);
            assertEquals("id-" + i, found.getId());
        }
    }

    @Test
    void rejectsInvalidCapacityAndNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> new ChainedHashTable(0));
        assertThrows(IllegalArgumentException.class, () -> new ChainedHashTable(-5));

        ChainedHashTable table = new ChainedHashTable();
        SampleId id = new SampleId("iris", 1);
        DataSample sample = new DataSample("iris-1", "setosa", SampleStatus.RAW, new double[]{1.0});

        assertThrows(IllegalArgumentException.class, () -> table.put(null, sample));
        assertThrows(IllegalArgumentException.class, () -> table.put(id, null));
        assertThrows(IllegalArgumentException.class, () -> table.get(null));
        assertThrows(IllegalArgumentException.class, () -> table.remove(null));
        assertThrows(IllegalArgumentException.class, () -> table.containsKey(null));
    }
}
