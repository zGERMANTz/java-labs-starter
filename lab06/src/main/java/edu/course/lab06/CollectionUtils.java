package edu.course.lab06;

import java.util.Collection;

/**
 * Утилита копирования коллекций для дополнительной части ЛР 6 (правило PECS).
 */
public final class CollectionUtils {

    private CollectionUtils() {
    }

    /**
     * Копирует все элементы из source (Producer: ? extends T)
     * в destination (Consumer: ? super T).
     */
    public static <T> void copyAll(
            Collection<? extends T> source,
            Collection<? super T> destination) {
        if (source == null) {
            throw new IllegalArgumentException("Source collection must not be null");
        }
        if (destination == null) {
            throw new IllegalArgumentException("Destination collection must not be null");
        }
        for (T element : source) {
            destination.add(element);
        }
    }
}
