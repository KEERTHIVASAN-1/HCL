package com.hclhostel.day14;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 4. Concurrency Essentials
 *    - Callable + Future: run a task on another thread and fetch its result.
 *    - CompletableFuture: build non-blocking pipelines of async steps.
 *    - When to use async.
 */
public final class ConcurrencyBasics {

    private ConcurrencyBasics() {
    }

    public static void run() throws Exception {
        System.out.println("\n=== 4. Concurrency (Callable/Future, CompletableFuture) ===");

        // ---- Callable + Future ----
        // Callable<T> is like Runnable but it RETURNS a value and may throw.
        // Future<T> is a handle to a result that is still being computed.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<String> allocateBeds = () -> {
                Thread.sleep(100); // pretend the work is slow (e.g. a database call)
                return "Allocated a bed in A-101";
            };
            Future<String> future = pool.submit(allocateBeds);
            System.out.println("Beds task submitted...");
            System.out.println("Future result : " + future.get()); // blocks until ready
        } finally {
            pool.shutdown(); // always release the pool
        }

        // ---- CompletableFuture: non-blocking pipeline ----
        // supplyAsync starts work; thenApply chains the next step once it is done.
        CompletableFuture<String> booking = CompletableFuture
                .supplyAsync(() -> "B-201")
                .thenApply(number -> "Room " + number + " reserved");
        System.out.println("Pipeline result: " + booking.join()); // join() waits for the pipeline

        // thenCombine runs two independent tasks and merges their results.
        CompletableFuture<Integer> totalBeds = CompletableFuture.supplyAsync(() -> 3);
        CompletableFuture<Integer> usedBeds = CompletableFuture.supplyAsync(() -> 1);
        CompletableFuture<String> summary = totalBeds.thenCombine(usedBeds,
                (total, used) -> (total - used) + " beds free");
        System.out.println("Combined result: " + summary.join());

        // ---- When to use async ----
        //  Use it for I/O-bound work (DB, HTTP, files) or independent tasks you can
        //  run in parallel, so a slow step does not block your main thread.
        //  Avoid it for tiny CPU-only tasks: managing threads costs more than it saves.
    }
}
