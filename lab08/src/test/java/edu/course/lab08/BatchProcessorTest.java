package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<double[], ChunkSummary> chunkProcessor = new BatchProcessor<>();
    private final DatasetChunkAnalyzer analyzer = new DatasetChunkAnalyzer();

    @Test
    void handlesEmptyInputForSequentialAndConcurrentProcessing() throws InterruptedException {
        List<double[]> empty = List.of();

        assertTrue(chunkProcessor.processSequentially(empty, analyzer).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ChunkSummary>> results =
                    chunkProcessor.processConcurrently(empty, analyzer, executor);

            assertTrue(results.isEmpty());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertTrue(executor.isShutdown());
    }

    @Test
    void processesMultipleValidChunksSequentiallyAndConcurrentlyWithSameResults()
            throws InterruptedException {
        List<double[]> chunks = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{10.0, 20.0},
                new double[]{-5.0, 5.0, 15.0, 25.0}
        );

        List<TaskResult<ChunkSummary>> sequential =
                chunkProcessor.processSequentially(chunks, analyzer);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<TaskResult<ChunkSummary>> concurrent;
        try {
            concurrent = chunkProcessor.processConcurrently(chunks, analyzer, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(3, sequential.size());
        assertEquals(3, concurrent.size());

        List<ChunkSummary> expected = List.of(
                new ChunkSummary(6.0, 2.0, 3),
                new ChunkSummary(30.0, 15.0, 2),
                new ChunkSummary(40.0, 10.0, 4)
        );

        for (int i = 0; i < expected.size(); i++) {
            assertTrue(sequential.get(i).isSuccess());
            assertEquals(i, sequential.get(i).index());
            assertEquals(expected.get(i), sequential.get(i).value());
            assertNull(sequential.get(i).error());

            assertTrue(concurrent.get(i).isSuccess());
            assertEquals(i, concurrent.get(i).index());
            assertEquals(expected.get(i), concurrent.get(i).value());
            assertNull(concurrent.get(i).error());
        }
    }

    @Test
    void preservesInputOrderWhenEarlierTaskFinishesLast() throws InterruptedException {
        BatchProcessor<Integer, String> processor = new BatchProcessor<>();
        CountDownLatch laterTasksFinished = new CountDownLatch(2);
        ConcurrentLinkedQueue<Integer> completionOrder = new ConcurrentLinkedQueue<>();

        TaskFunction<Integer, String> function = id -> {
            if (id == 0) {
                boolean released = laterTasksFinished.await(5, TimeUnit.SECONDS);
                if (!released) {
                    throw new IllegalStateException("Timed out waiting for later tasks");
                }
            }
            completionOrder.add(id);
            if (id != 0) {
                laterTasksFinished.countDown();
            }
            return "chunk-" + id;
        };

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<TaskResult<String>> results;
        try {
            results = processor.processConcurrently(List.of(0, 1, 2), function, executor);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        // Проверяем, что задача 0 действительно завершилась последней, но в результате стоит первой.
        List<Integer> completed = new ArrayList<>(completionOrder);
        assertEquals(3, completed.size());
        assertEquals(0, completed.get(2));

        assertEquals(3, results.size());
        assertEquals("chunk-0", results.get(0).value());
        assertEquals("chunk-1", results.get(1).value());
        assertEquals("chunk-2", results.get(2).value());
        assertEquals(0, results.get(0).index());
        assertEquals(1, results.get(1).index());
        assertEquals(2, results.get(2).index());
    }

    @Test
    void isolatesSingleFailingTaskWithoutLosingOtherResults() throws InterruptedException {
        List<double[]> chunks = new ArrayList<>();
        chunks.add(new double[]{2.0, 4.0});
        chunks.add(new double[]{}); // некорректная пустая часть
        chunks.add(new double[]{10.0, 20.0, 30.0});

        List<TaskResult<ChunkSummary>> sequential =
                chunkProcessor.processSequentially(chunks, analyzer);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<TaskResult<ChunkSummary>> concurrent;
        try {
            concurrent = chunkProcessor.processConcurrently(chunks, analyzer, executor);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        for (List<TaskResult<ChunkSummary>> results : List.of(sequential, concurrent)) {
            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(0, results.get(0).index());
            assertEquals(new ChunkSummary(6.0, 3.0, 2), results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertNull(results.get(1).value());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(2, results.get(2).index());
            assertEquals(new ChunkSummary(60.0, 20.0, 3), results.get(2).value());
        }
    }

    @Test
    void doesNotModifyInputListOrChunkArrays() throws InterruptedException {
        double[] first = {1.5, 2.5};
        double[] second = {3.0, 4.0, 5.0};
        List<double[]> input = new ArrayList<>(List.of(first, second));
        double[] firstCopy = Arrays.copyOf(first, first.length);
        double[] secondCopy = Arrays.copyOf(second, second.length);

        chunkProcessor.processSequentially(input, analyzer);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            chunkProcessor.processConcurrently(input, analyzer, executor);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(2, input.size());
        assertSame(first, input.get(0));
        assertSame(second, input.get(1));
        assertArrayEquals(firstCopy, first, 1e-9);
        assertArrayEquals(secondCopy, second, 1e-9);
    }

    @Test
    void doesNotShutDownCallerOwnedExecutorAndCallerShutsItDown() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            chunkProcessor.processConcurrently(List.of(new double[]{1.0, 3.0}), analyzer, executor);
            assertFalse(executor.isShutdown());

            // Повторное использование того же executor подтверждает, что BatchProcessor его не закрыл.
            List<TaskResult<ChunkSummary>> secondRun = chunkProcessor.processConcurrently(
                    List.of(new double[]{4.0, 6.0}), analyzer, executor);
            assertEquals(new ChunkSummary(10.0, 5.0, 2), secondRun.get(0).value());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertTrue(executor.isShutdown());
        assertTrue(executor.isTerminated());
    }

    @Test
    void cancelsUnfinishedFuturesAndPropagatesInterruptedException() throws InterruptedException {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        CountDownLatch taskStarted = new CountDownLatch(1);
        CountDownLatch blockTask = new CountDownLatch(1);
        CountDownLatch taskInterrupted = new CountDownLatch(1);
        AtomicReference<Throwable> callerFailure = new AtomicReference<>();

        TaskFunction<Integer, Integer> blockingTask = value -> {
            taskStarted.countDown();
            try {
                blockTask.await();
                return value;
            } catch (InterruptedException e) {
                taskInterrupted.countDown();
                Thread.currentThread().interrupt();
                throw e;
            }
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Thread caller = new Thread(() -> {
                try {
                    processor.processConcurrently(List.of(1, 2), blockingTask, executor);
                } catch (InterruptedException e) {
                    callerFailure.set(e);
                }
            });

            caller.start();
            assertTrue(taskStarted.await(5, TimeUnit.SECONDS));

            caller.interrupt();
            caller.join(5_000);

            assertFalse(caller.isAlive());
            assertInstanceOf(InterruptedException.class, callerFailure.get());
            assertTrue(taskInterrupted.await(5, TimeUnit.SECONDS));
        } finally {
            blockTask.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void rejectsNullArguments() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(1);
        try {
            assertThrows(IllegalArgumentException.class,
                    () -> chunkProcessor.processSequentially(null, analyzer));
            assertThrows(IllegalArgumentException.class,
                    () -> chunkProcessor.processSequentially(List.of(), null));
            assertThrows(IllegalArgumentException.class,
                    () -> chunkProcessor.processConcurrently(null, analyzer, executor));
            assertThrows(IllegalArgumentException.class,
                    () -> chunkProcessor.processConcurrently(List.of(), null, executor));
            assertThrows(IllegalArgumentException.class,
                    () -> chunkProcessor.processConcurrently(List.of(), analyzer, null));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
