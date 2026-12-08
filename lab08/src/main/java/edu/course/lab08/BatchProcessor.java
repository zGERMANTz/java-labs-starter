package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Последовательная и конкурентная обработка пакета независимых задач. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("Inputs list must not be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("Task function must not be null");
        }
        if (inputs.isEmpty()) {
            return List.of();
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return List.copyOf(results);
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        if (inputs == null) {
            throw new IllegalArgumentException("Inputs list must not be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("Task function must not be null");
        }
        if (executor == null) {
            throw new IllegalArgumentException("ExecutorService must not be null");
        }
        if (Thread.interrupted()) {
            throw new InterruptedException("Thread was interrupted before batch submission");
        }
        if (inputs.isEmpty()) {
            return List.of();
        }

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        try {
            for (T input : inputs) {
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }
        } catch (RuntimeException e) {
            cancelAll(futures);
            throw e;
        }

        List<TaskResult<R>> results = new ArrayList<>(futures.size());
        try {
            for (int i = 0; i < futures.size(); i++) {
                try {
                    R value = futures.get(i).get();
                    results.add(TaskResult.success(i, value));
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof Error error) {
                        cancelAll(futures);
                        throw error;
                    }
                    Exception exception = (cause instanceof Exception ex)
                            ? ex
                            : new RuntimeException("Task failed with unexpected throwable", cause);
                    results.add(TaskResult.failure(i, exception));
                }
            }
        } catch (InterruptedException e) {
            cancelAll(futures);
            throw e;
        }

        return List.copyOf(results);
    }

    private void cancelAll(List<Future<R>> futures) {
        for (Future<R> future : futures) {
            future.cancel(true);
        }
    }
}
