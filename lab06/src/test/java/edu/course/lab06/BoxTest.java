package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты подготовительной части ЛР 6 для Box<T>.
 */
class BoxTest {

    @Test
    void storesAndUpdatesStringWithoutCasting() {
        Box<String> box = new Box<>("initial");

        assertEquals("initial", box.get());

        box.set("updated");

        assertEquals("updated", box.get());
        // Некомпилируемый пример (ошибка компиляции — несовместимый тип int для Box<String>):
        // box.set(42);
    }

    @Test
    void storesAndUpdatesInteger() {
        Box<Integer> box = new Box<>(10);

        assertEquals(10, box.get());

        box.set(25);

        assertEquals(25, box.get());
    }

    @Test
    void supportsEqualityForSameValues() {
        Box<String> first = new Box<>("iris");
        Box<String> second = new Box<>("iris");
        Box<String> different = new Box<>("mnist");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
