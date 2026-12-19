package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class CallablePrep {

    private CallablePrep() {
    }

    public static List<Integer> runThreeCallables() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> first = () -> 10;
            Callable<Integer> second = () -> 20;
            Callable<Integer> third = () -> 30;

            List<Future<Integer>> futures = new ArrayList<>();
            futures.add(executor.submit(first));
            futures.add(executor.submit(second));
            futures.add(executor.submit(third));

            List<Integer> results = new ArrayList<>(futures.size());
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            executor.shutdown();
        }
    }
}
