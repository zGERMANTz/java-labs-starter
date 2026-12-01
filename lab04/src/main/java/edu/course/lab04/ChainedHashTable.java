package edu.course.lab04;

/**
 * Учебная хеш-таблица с разрешением коллизий методом цепочек
 * для профильных типов SampleId -> DataSample (без дженериков).
 */
public class ChainedHashTable {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private static final class Entry {
        private final SampleId key;
        private DataSample value;
        private Entry next;

        private Entry(SampleId key, DataSample value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int size;

    public ChainedHashTable() {
        this(DEFAULT_CAPACITY);
    }

    public ChainedHashTable(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Initial capacity must be positive");
        }
        this.buckets = new Entry[initialCapacity];
        this.size = 0;
    }

    public DataSample put(SampleId key, DataSample value) {
        if (key == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        if (value == null) {
            throw new IllegalArgumentException("DataSample must not be null");
        }

        int index = bucketIndex(key, buckets.length);
        for (Entry current = buckets[index]; current != null; current = current.next) {
            if (current.key.equals(key)) {
                DataSample previousValue = current.value;
                current.value = value;
                return previousValue;
            }
        }

        if ((double) (size + 1) / buckets.length > LOAD_FACTOR) {
            resize();
            index = bucketIndex(key, buckets.length);
        }

        buckets[index] = new Entry(key, value, buckets[index]);
        size++;
        return null;
    }

    public DataSample get(SampleId key) {
        if (key == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }

        int index = bucketIndex(key, buckets.length);
        for (Entry current = buckets[index]; current != null; current = current.next) {
            if (current.key.equals(key)) {
                return current.value;
            }
        }
        return null;
    }

    public DataSample remove(SampleId key) {
        if (key == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }

        int index = bucketIndex(key, buckets.length);
        Entry previous = null;
        Entry current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(SampleId key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    int bucketCount() {
        return buckets.length;
    }

    private int bucketIndex(SampleId key, int capacity) {
        return Math.floorMod(key.hashCode(), capacity);
    }

    private void resize() {
        Entry[] newBuckets = new Entry[buckets.length * 2];
        for (Entry head : buckets) {
            Entry current = head;
            while (current != null) {
                Entry next = current.next;
                int newIndex = bucketIndex(current.key, newBuckets.length);
                current.next = newBuckets[newIndex];
                newBuckets[newIndex] = current;
                current = next;
            }
        }
        buckets = newBuckets;
    }
}
