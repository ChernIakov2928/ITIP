package edu.course.lab08;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BatchProcessorTest {

    private final BatchProcessor processor = new BatchProcessor();
    private final ArrayStatsFunction statsFunction = new ArrayStatsFunction();
    private ExecutorService executor;

    @AfterEach
    void tearDown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    @Test
    void emptyList_returnsEmptyResults() throws InterruptedException {
        List<int[]> inputs = List.of();

        assertTrue(processor.processSequentially(inputs, statsFunction).isEmpty());

        executor = Executors.newFixedThreadPool(2);
        assertTrue(processor.processConcurrently(inputs, statsFunction, executor).isEmpty());
    }

    @Test
    void severalValidParts_computedCorrectly() throws InterruptedException {
        List<int[]> inputs = List.of(
                new int[]{1, 2, 3},
                new int[]{10, 20, 30},
                new int[]{5, 5, 5, 5}
        );

        List<TaskResult<ArrayStats>> seq = processor.processSequentially(inputs, statsFunction);
        assertEquals(3, seq.size());
        assertTrue(seq.stream().allMatch(TaskResult::isSuccess));

        assertEquals(6L, seq.get(0).value().sum());
        assertEquals(2.0, seq.get(0).value().average(), 0.001);
        assertEquals(60L, seq.get(1).value().sum());
        assertEquals(20.0, seq.get(1).value().average(), 0.001);

        executor = Executors.newFixedThreadPool(2);
        List<TaskResult<ArrayStats>> conc = processor.processConcurrently(inputs, statsFunction, executor);

        assertEquals(3, conc.size());
        assertTrue(conc.stream().allMatch(TaskResult::isSuccess));
        assertEquals(
                seq.stream().map(r -> r.value().sum()).toList(),
                conc.stream().map(r -> r.value().sum()).toList()
        );
    }

    @Test
    void invalidPart_doesNotBreakOthers() throws InterruptedException {
        List<int[]> inputs = Arrays.asList(
                new int[]{1, 2, 3},
                new int[]{}, // ошибка
                null, // ошибка
                new int[]{10, 20}
        );

        List<TaskResult<ArrayStats>> seq = processor.processSequentially(inputs, statsFunction);
        assertEquals(4, seq.size());
        assertTrue(seq.get(0).isSuccess());
        assertFalse(seq.get(1).isSuccess());
        assertFalse(seq.get(2).isSuccess());
        assertTrue(seq.get(3).isSuccess());

        executor = Executors.newFixedThreadPool(2);
        List<TaskResult<ArrayStats>> conc = processor.processConcurrently(inputs, statsFunction, executor);

        assertEquals(4, conc.size());
        assertTrue(conc.get(0).isSuccess());
        assertFalse(conc.get(1).isSuccess());
        assertFalse(conc.get(2).isSuccess());
        assertTrue(conc.get(3).isSuccess());
    }

    @Test
    void inputList_isNotModified() throws InterruptedException {
        List<int[]> inputs = new ArrayList<>(List.of(
                new int[]{1, 2},
                new int[]{3, 4}
        ));
        List<int[]> copy = new ArrayList<>(inputs);

        processor.processSequentially(inputs, statsFunction);

        executor = Executors.newFixedThreadPool(2);
        processor.processConcurrently(inputs, statsFunction, executor);

        assertEquals(copy, inputs);
    }

    @Test
    void executor_isNotShutdownByBatchProcessor() throws InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        processor.processConcurrently(List.of(new int[]{1}), statsFunction, executor);

        assertFalse(executor.isShutdown());

        executor.shutdownNow();
        assertTrue(executor.isShutdown());
    }
}
