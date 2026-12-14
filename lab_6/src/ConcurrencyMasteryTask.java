import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// Завдання 1
public class ConcurrencyMasteryTask {

    // Поля для завдання 1
    private int unsafeCounter = 0;
    private int synchronizedCounter = 0;
    private final AtomicInteger atomicCounter = new AtomicInteger(0);
    private final Object lock = new Object();

    public static void main(String[] args) {
        ConcurrencyMasteryTask lab = new ConcurrencyMasteryTask();

        System.out.println("Running Task 1: Thread Synchronization");
        lab.task1_ThreadSynchronization();

        System.out.println("\nRunning Task 2: ExecutorService & Future");
        lab.task2_ExecutorServiceAndFuture();

        System.out.println("\nRunning Task 3: CompletableFuture Pipeline");
        lab.task3_CompletableFuturePipeline();

        System.out.println("\nRunning Task 4: Parallel Aggregation (allOf)");
        lab.task4_ParallelAggregationAllOf();

        System.out.println("\nRunning Task 5: Virtual Threads Processing");
        lab.task5_VirtualThreadsBatchProcessing();
    }


    public void task1_ThreadSynchronization() {
        final int threadsCount = 10;
        final int incrementsPerThread = 100_000;
        final int expected = threadsCount * incrementsPerThread;

        unsafeCounter = 0;
        synchronizedCounter = 0;
        atomicCounter.set(0);

        runInThreads(threadsCount, () -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                unsafeCounter++;
            }
        });

        runInThreads(threadsCount, () -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                synchronized (lock) {
                    synchronizedCounter++;
                }
            }
        });

        runInThreads(threadsCount, () -> {
            for (int i = 0; i < incrementsPerThread; i++) {
                atomicCounter.incrementAndGet();
            }
        });

        // 3. Результати
        System.out.println("Очікуване значення:              " + expected);
        System.out.println("Без синхронізації (race):        " + unsafeCounter
                + (unsafeCounter != expected ? "  - втрачено оновлень: " + (expected - unsafeCounter) : ""));
        System.out.println("Після виправлення (synchronized): " + synchronizedCounter);
        System.out.println("Після виправлення (AtomicInteger): " + atomicCounter.get());
    }

    private void runInThreads(int count, Runnable action) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Thread t = new Thread(action, "worker-" + i);
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Main thread interrupted while joining", e);
            }
        }
    }

    // Завдання 2
    public void task2_ExecutorServiceAndFuture() {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        Callable<Integer> slowTask = () -> {
            try {
                Thread.sleep(500);
                return 42;
            } catch (InterruptedException e) {
                System.out.println("[" + Thread.currentThread().getName() + "] Задачу перервано під час сну");
                Thread.currentThread().interrupt();
                throw e;
            }
        };

        Future<Integer> future = executor.submit(slowTask);

        try {
            Integer result = future.get(200, TimeUnit.MILLISECONDS);
            System.out.println("Результат: " + result);
        } catch (TimeoutException e) {
            System.out.println("Таймаут: задача не встигла за 200 мс, скасовуємо...");
            boolean cancelled = future.cancel(true); // true -> interrupt потоку-виконавця
            System.out.println("future.cancel(true) = " + cancelled
                    + ", isCancelled = " + future.isCancelled()
                    + ", isDone = " + future.isDone());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            future.cancel(true);
        } catch (ExecutionException e) {
            System.out.println("Помилка виконання задачі: " + e.getCause());
        } finally {
            // Коректна зупинка пулу
            executor.shutdown(); // нові задачі не приймаються, поточні завершуються
            try {
                if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                    System.out.println("Пул не зупинився вчасно, примусова зупинка...");
                    executor.shutdownNow();
                    if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                        System.out.println("Пул так і не зупинився.");
                    }
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            System.out.println("Пул зупинено: isTerminated = " + executor.isTerminated());
        }
    }

    // Завдання 3
    public void task3_CompletableFuturePipeline() {
        // Гілка 1: supplyAsync -> thenApplyAsync
        CompletableFuture<Integer> branchA = CompletableFuture
                .supplyAsync(() -> {
                    sleep(100);
                    System.out.println("[" + Thread.currentThread().getName() + "] Гілка A: отримано базове значення 10");
                    return 10;
                })
                .thenApplyAsync(x -> {
                    System.out.println("[" + Thread.currentThread().getName() + "] Гілка A: множимо на 3");
                    return x * 3;
                });

        // Гілка 2: незалежна задача
        CompletableFuture<Integer> branchB = CompletableFuture.supplyAsync(() -> {
            sleep(150);
            System.out.println("[" + Thread.currentThread().getName() + "] Гілка B: отримано значення 5");
            return 5;
        });

        // Об'єднання двох гілок + обробка помилки
        CompletableFuture<Integer> pipeline = branchA
                .thenCombineAsync(branchB, (a, b) -> {
                    System.out.println("[" + Thread.currentThread().getName() + "] Об'єднуємо: " + a + " + " + b);
                    return a + b;
                })
                .exceptionally(ex -> {
                    System.out.println("Помилка в конвеєрі: " + ex);
                    return -1; // значення за замовчуванням
                });

        System.out.println("Результуюче агреговане значення: " + pipeline.join());

        // Демонстрація exceptionally() на конвеєрі, де щось іде не так
        CompletableFuture<Integer> failing = CompletableFuture
                .supplyAsync(() -> {
                    if (true) throw new IllegalStateException("Штучна помилка у supplyAsync");
                    return 1;
                })
                .thenApplyAsync(x -> x * 2)
                .thenCombineAsync(CompletableFuture.supplyAsync(() -> 7), Integer::sum)
                .exceptionally(ex -> {
                    System.out.println("exceptionally() перехопив: " + ex.getClass().getSimpleName()
                            + " -> " + ex.getCause());
                    return -1;
                });

        System.out.println("Результат після помилки (fallback): " + failing.join());
    }

    // Завдання 4
    public void task4_ParallelAggregationAllOf() {
        Instant start = Instant.now();

        // 1. Чотири задачі з різними затримками
        List<CompletableFuture<Double>> futures = List.of(
                delayedValue(10.5, 300),
                delayedValue(20.0, 100),
                delayedValue(30.25, 400),
                delayedValue(40.75, 200)
        );

        CompletableFuture<Double> averageFuture = CompletableFuture
                .allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join) // миттєво: усі вже завершені
                        .toList())
                .thenApply(results -> {
                    System.out.println("Зібрані результати: " + results);
                    return results.stream()
                            .mapToDouble(Double::doubleValue)
                            .average()
                            .orElse(0.0);
                });

        double average = averageFuture.join();
        long ms = Duration.between(start, Instant.now()).toMillis();

        System.out.printf("Середнє значення: %.3f%n", average);
        System.out.println("Загальний час: ~" + ms + " мс (≈ найдовша затримка, а не сума: 1000 мс)");
    }

    private CompletableFuture<Double> delayedValue(double value, long delayMs) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(delayMs);
            System.out.println("[" + Thread.currentThread().getName() + "] Готово: " + value + " (затримка " + delayMs + " мс)");
            return value;
        });
    }

    // Завдання 5
    public void task5_VirtualThreadsBatchProcessing() {
        final int tasksCount = 5_000;
        AtomicInteger completed = new AtomicInteger();

        Instant start = Instant.now();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < tasksCount; i++) {
                final int id = i;
                executor.submit(() -> {
                    Thread.sleep(Duration.ofMillis(200));
                    completed.incrementAndGet();
                    return id;
                });
            }
        } // close() чекає на завершення всіх задач

        Duration elapsed = Duration.between(start, Instant.now());

        System.out.println("Виконано задач: " + completed.get() + " з " + tasksCount);
        System.out.println("Загальний час виконання батчу: " + elapsed.toMillis() + " мс");
        System.out.println("(для порівняння: послідовно було б " + (tasksCount * 200L) + " мс)");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}