package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    // Подготовительная часть из задания
    @Test
    void testPreparatoryThreeCallables() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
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

            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }

            assertEquals(List.of(10, 20, 30), results);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testEmptyInput() throws InterruptedException {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processSequentially(List.of(), String::length).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), String::length, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testMultipleSuccessfulTasksAndInputNotModified() throws InterruptedException {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        List<String> input = new ArrayList<>(List.of("a", "bb", "ccc"));
        List<String> snapshot = List.copyOf(input);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> seqResults = processor.processSequentially(input, String::length);
            List<TaskResult<Integer>> concResults = processor.processConcurrently(input, String::length, executor);

            assertEquals(3, seqResults.size());
            assertEquals(3, concResults.size());

            for (int i = 0; i < 3; i++) {
                assertTrue(concResults.get(i).isSuccess());
                assertEquals(i, concResults.get(i).index());
                assertEquals(seqResults.get(i).value(), concResults.get(i).value());
            }
            assertEquals(snapshot, input);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testOrderPreservedWhenTasksFinishAtDifferentTimes() throws InterruptedException {
        BatchProcessor<Integer, String> processor = new BatchProcessor<>();
        CountDownLatch firstCanFinish = new CountDownLatch(1);
        CountDownLatch secondStarted = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    List.of(1, 2),
                    item -> {
                        if (item == 1) {
                            secondStarted.await();
                            firstCanFinish.await();
                            return "first";
                        } else {
                            secondStarted.countDown();
                            firstCanFinish.countDown();
                            return "second";
                        }
                    },
                    executor
            );

            assertEquals(2, results.size());
            assertEquals("first", results.get(0).value());
            assertEquals("second", results.get(1).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testSingleFailureDoesNotBreakOtherResults() throws InterruptedException {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        List<String> input = List.of("10", "bad", "30");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    input,
                    Integer::parseInt,
                    executor
            );

            assertTrue(results.get(0).isSuccess());
            assertEquals(10, results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(NumberFormatException.class, results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(30, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void testProcessorDoesNotShutdownCallerExecutor() throws InterruptedException {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2), x -> x * 2, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }
    }
}
