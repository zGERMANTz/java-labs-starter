package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты дополнительной части ЛР 6: copyAll с wildcards по правилу PECS.
 */
class CollectionUtilsTest {

    @Test
    void copiesSubtypesIntoSupertypeCollectionUsingPecs() {
        List<Integer> integers = List.of(1, 2, 3);
        Set<Double> doubles = new LinkedHashSet<>(List.of(4.5, 5.5));
        List<Number> destination = new ArrayList<>();

        CollectionUtils.copyAll(integers, destination);
        CollectionUtils.copyAll(doubles, destination);

        assertEquals(List.of(1, 2, 3, 4.5, 5.5), destination);
    }

    @Test
    void copiesDomainObjectsIntoObjectCollection() {
        DataSample first = new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.RAW);
        DataSample second = new DataSample("S-2", "dog", "cam-2", 128, SampleStatus.READY);
        List<DataSample> source = List.of(first, second);
        List<Object> destination = new ArrayList<>();

        CollectionUtils.copyAll(source, destination);

        assertEquals(List.of(first, second), destination);
    }

    @Test
    void handlesEmptySourceAndRejectsNullCollections() {
        List<Number> destination = new ArrayList<>(List.of(10));

        CollectionUtils.copyAll(List.<Integer>of(), destination);
        assertEquals(List.of(10), destination);

        assertThrows(IllegalArgumentException.class,
                () -> CollectionUtils.copyAll(null, destination));
        assertThrows(IllegalArgumentException.class,
                () -> CollectionUtils.copyAll(List.of(1), null));
    }
}
