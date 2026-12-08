package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Подготовительная часть ЛР 8: три Callable<Integer> на пуле из 2 потоков,
 * сохранение порядка Future и гарантированный shutdown в finally без Thread.sleep.
 */
class PreparatoryExecutorTest {

    @Test
    void runsThreeCallablesOnFixedPoolOfTwoAndShutsDownExecutorInFinally()
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Integer> collected = new ArrayList<>();

        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );

            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            for (Future<Integer> future : futures) {
                collected.add(future.get());
            }
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(List.of(10, 20, 30), collected);
        assertTrue(executor.isShutdown());
        assertTrue(executor.isTerminated());
    }
}
