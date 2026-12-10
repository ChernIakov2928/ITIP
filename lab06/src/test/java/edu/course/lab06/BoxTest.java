package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class BoxTest {

    @Test
    void boxStoresString() {
        Box<String> stringBox = new Box<>();
        stringBox.set("Привет");
        assertEquals("Привет", stringBox.get());
    }

    @Test
    void boxStoresInteger() {
        Box<Integer> intBox = new Box<>();
        intBox.set(123);
        assertEquals(123, intBox.get());
    }
}
