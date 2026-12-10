package edu.course.lab06;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class StackTest {

    @Test
    void stackWorksWithDifferentTypes() {
        // Тест со строками
        Stack<String> stringStack = new Stack<>();
        stringStack.push("A");
        stringStack.push("B");
        assertEquals(2, stringStack.size());
        assertEquals("B", stringStack.pop()); // LIFO

        // Тест с числами
        Stack<Integer> intStack = new Stack<>();
        intStack.push(10);
        assertEquals(10, intStack.peek());
    }

    @Test
    void emptyStackThrowsExceptions() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());

        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
    }

    @Test
    void stackRejectsNull() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }
}
