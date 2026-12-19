package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class BatchProcessor {

    public <T, R> List<TaskResult<R>> processSequentially(
            List<T> inputs, TaskFunction<T, R> function) {

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());

        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public <T, R> List<TaskResult<R>> processConcurrently(
            List<T> inputs, TaskFunction<T, R> function, ExecutorService executor)
            throws InterruptedException {

        List<Callable<TaskResult<R>>> tasks = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            tasks.add(() -> {
                try {
                    R value = function.apply(inputs.get(index));
                    return TaskResult.success(index, value);
                } catch (Exception e) {
                    return TaskResult.failure(index, e);
                }
            });
        }

        List<Future<TaskResult<R>>> futures = executor.invokeAll(tasks);

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < futures.size(); i++) {
            try {
                results.add(futures.get(i).get());
            } catch (ExecutionException e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }
}
