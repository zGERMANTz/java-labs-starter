package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Учебные эксперименты из обязательной части ЛР 4:
 * 1) намеренная коллизия хеш-кодов;
 * 2) потеря записи при изменении полей изменяемого ключа после вставки в HashMap.
 */
class HashContractExperimentTest {

    /**
     * Тестовый ключ с намеренно одинаковым hashCode для проверки обработки коллизий.
     */
    private static final class CollidingKey {
        private final String datasetName;
        private final int observationNumber;

        private CollidingKey(String datasetName, int observationNumber) {
            this.datasetName = datasetName;
            this.observationNumber = observationNumber;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof CollidingKey other)) {
                return false;
            }
            return observationNumber == other.observationNumber
                    && Objects.equals(datasetName, other.datasetName);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Учебный изменяемый ключ. Используется исключительно в тестовом эксперименте.
     */
    private static final class MutableSampleKey {
        private String datasetName;
        private int observationNumber;

        private MutableSampleKey(String datasetName, int observationNumber) {
            this.datasetName = datasetName;
            this.observationNumber = observationNumber;
        }

        private void setDatasetName(String datasetName) {
            this.datasetName = datasetName;
        }

        private void setObservationNumber(int observationNumber) {
            this.observationNumber = observationNumber;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof MutableSampleKey other)) {
                return false;
            }
            return observationNumber == other.observationNumber
                    && Objects.equals(datasetName, other.datasetName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(datasetName, observationNumber);
        }
    }

    @Test
    void twoUnequalKeysWithIntentionallyIdenticalHashCodeStoreDifferentValues() {
        HashMap<CollidingKey, DataSample> map = new HashMap<>();
        CollidingKey firstKey = new CollidingKey("iris", 1);
        CollidingKey secondKey = new CollidingKey("mnist", 2);
        DataSample firstSample = new DataSample("iris-1", "setosa", SampleStatus.READY, new double[]{1.0, 2.0});
        DataSample secondSample = new DataSample("mnist-2", "two", SampleStatus.RAW, new double[]{0.0, 1.0});

        assertNotEquals(firstKey, secondKey);
        assertEquals(firstKey.hashCode(), secondKey.hashCode());

        map.put(firstKey, firstSample);
        map.put(secondKey, secondSample);

        assertEquals(2, map.size());
        assertEquals(firstSample, map.get(new CollidingKey("iris", 1)));
        assertEquals(secondSample, map.get(new CollidingKey("mnist", 2)));
    }

    @Test
    void mutatingKeyFieldAfterPutBreaksLookupInHashMap() {
        HashMap<MutableSampleKey, DataSample> map = new HashMap<>();
        MutableSampleKey key = new MutableSampleKey("iris", 1);
        DataSample sample = new DataSample("iris-1", "setosa", SampleStatus.READY, new double[]{5.1, 3.5});

        map.put(key, sample);
        assertEquals(sample, map.get(key));
        assertTrue(map.containsKey(key));

        int hashBefore = key.hashCode();
        key.setDatasetName("mnist");
        key.setObservationNumber(999);
        int hashAfter = key.hashCode();

        assertNotEquals(hashBefore, hashAfter);
        // Запись осталась в старой корзине, но новый hashCode указывает в другую корзину.
        assertEquals(1, map.size());
        assertNull(map.get(key));
        assertFalse(map.containsKey(key));
        // Даже поиск по старым значениям не находит объект, потому что equals внутри старой корзины вернет false.
        assertNull(map.get(new MutableSampleKey("iris", 1)));
    }
}
