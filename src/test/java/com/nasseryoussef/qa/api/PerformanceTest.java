package com.nasseryoussef.qa.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Coarse latency guards, not a load test: they catch a slow endpoint or a
 * connection that is being re-established on every call.
 */
@DisplayName("Response time")
class PerformanceTest {

    private static DemoApi api;

    @BeforeAll
    static void setUp() {
        api = DemoApi.create();
    }

    @Test
    @DisplayName("a single read arrives inside 800 ms")
    void singleReadBudget() {
        long start = System.nanoTime();
        HttpResponse<String> response = api.posts().rawGet(1);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        assertEquals(200, response.statusCode());
        assertTrue(elapsedMs < 800, "single read took " + elapsedMs + " ms");
    }

    @Test
    @DisplayName("twenty sequential reads keep the 95th percentile under 1,000 ms")
    void sequentialP95() {
        List<Long> timings = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            long start = System.nanoTime();
            assertEquals(200, api.posts().rawGet(i).statusCode());
            timings.add((System.nanoTime() - start) / 1_000_000);
        }
        Collections.sort(timings);
        long p95 = timings.get((int) Math.ceil(timings.size() * 0.95) - 1);
        assertTrue(p95 < 1000, "p95 was " + p95 + " ms over 20 reads");
    }

    @Test
    @DisplayName("ten concurrent reads all succeed")
    void concurrentReads() {
        List<CompletableFuture<HttpResponse<String>>> futures = IntStream.rangeClosed(1, 10)
                .mapToObj(id -> CompletableFuture.supplyAsync(() -> api.posts().rawGet(id)))
                .toList();
        for (CompletableFuture<HttpResponse<String>> future : futures) {
            assertEquals(200, future.join().statusCode());
        }
    }
}
