package edu.course.lab04;

import java.util.HashMap;

/**
 * Реестр наблюдений на основе композиции с HashMap<SampleId, DataSample>.
 */
public class SampleRegistry {

    private final HashMap<SampleId, DataSample> storage = new HashMap<>();

    public DataSample put(SampleId id, DataSample sample) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        if (sample == null) {
            throw new IllegalArgumentException("DataSample must not be null");
        }
        return storage.put(id, sample);
    }

    public DataSample get(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return storage.get(id);
    }

    public DataSample remove(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return storage.remove(id);
    }

    public boolean containsKey(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }

    public boolean isEmpty() {
        return storage.isEmpty();
    }
}
