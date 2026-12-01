package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void findsValueInHashMapByDifferentBookInstanceWithSameIsbn() {
        HashMap<Book, String> shelves = new HashMap<>();
        Book original = new Book("978-0-13-468599-1", "Effective Java");
        Book lookup = new Book("978-0-13-468599-1", "Effective Java (3rd Edition)");

        shelves.put(original, "Shelf A-12");

        assertNotSame(original, lookup);
        assertEquals(original, lookup);
        assertEquals(original.hashCode(), lookup.hashCode());
        assertEquals("Shelf A-12", shelves.get(lookup));
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book first = new Book("978-0-13-468599-1", "Effective Java");
        Book second = new Book("978-0-59-600920-5", "Effective Java");

        assertNotEquals(first, second);
    }

    @Test
    void equalsReturnsFalseForNullAndDifferentType() {
        Book book = new Book("978-0-13-468599-1", "Effective Java");

        assertFalse(book.equals(null));
        assertFalse(book.equals("978-0-13-468599-1"));
    }

    @Test
    void equalsSatisfiesReflexiveSymmetricTransitiveContract() {
        Book a = new Book("978-0-13-468599-1", "Title 1");
        Book b = new Book("978-0-13-468599-1", "Title 2");
        Book c = new Book("978-0-13-468599-1", "Title 3");

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(b, c);
        assertEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Book(null, "Title"));
        assertThrows(IllegalArgumentException.class, () -> new Book("   ", "Title"));
        assertThrows(IllegalArgumentException.class, () -> new Book("123", null));
        assertThrows(IllegalArgumentException.class, () -> new Book("123", ""));
    }
}
