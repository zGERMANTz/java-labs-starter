package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void newStackIsEmptyAndHasZeroSize() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushesPeeksAndPopsStringsInLifoOrder() {
        Stack<String> stack = new Stack<>();

        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());

        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void worksWithIntegersAndDomainObjectsWithoutCasts() {
        Stack<Integer> numbers = new Stack<>();
        numbers.push(10);
        numbers.push(20);
        assertEquals(20, numbers.pop());
        assertEquals(10, numbers.peek());

        Stack<DataSample> samples = new Stack<>();
        DataSample first = new DataSample("S-1", "cat", "cam-1", 64, SampleStatus.RAW);
        DataSample second = new DataSample("S-2", "dog", "cam-2", 128, SampleStatus.READY);

        samples.push(first);
        samples.push(second);

        DataSample top = samples.pop();
        assertEquals("S-2", top.getId());
        assertEquals(first, samples.peek());
    }

    @Test
    void rejectsNullValueOnPush() {
        Stack<String> stack = new Stack<>();

        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }

    @Test
    void throwsNoSuchElementExceptionWhenPeekingOrPoppingEmptyStack() {
        Stack<Integer> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);

        stack.push(1);
        stack.pop();

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
    }
}
