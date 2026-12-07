package io.govguard.depguard;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class DepGuardSyncTest {

    @Test
    void tripsOpenWhenTokenBudgetExceeded() {
        SimpleMeterRegistry metrics = new SimpleMeterRegistry();
        DependencyGraphRegistry registry = new DependencyGraphRegistry(metrics);
        registry.registerDependency("llm-gateway", 1000, 3, 10_000L);

        assertTrue(registry.isPathHealthy("llm-gateway", 600));
        assertFalse(registry.isPathHealthy("llm-gateway", 500));
    }

    @Test
    void isolatesUpstreamWhenDownstreamTripsOpen() {
        SimpleMeterRegistry metrics = new SimpleMeterRegistry();
        DependencyGraphRegistry registry = new DependencyGraphRegistry(metrics);

        TokenBudgetBreakerState downstream = registry.registerDependency("vector-db", 5000, 2, 10_000L);
        registry.registerDependency("rag-orchestrator", 5000, 2, 10_000L);
        registry.linkDependency("rag-orchestrator", "vector-db");

        downstream.recordFailure();
        downstream.recordFailure();

        assertEquals(TokenBudgetBreakerState.State.OPEN, downstream.getState());
        assertFalse(registry.isPathHealthy("rag-orchestrator", 100));
    }

    @Test
    void enforcesStrictTokenBudgetUnder100ConcurrentThreads() throws InterruptedException {
        SimpleMeterRegistry metrics = new SimpleMeterRegistry();
        TokenBudgetBreakerState breaker = new TokenBudgetBreakerState(
                "concurrent-llm", 10_000, 5, 10_000L, metrics);

        int threadCount = 100;
        int tokensPerRequest = 250; // Max 40 requests should succeed (40 * 250 = 10,000)
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        AtomicInteger admittedCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    if (breaker.tryAcquire(tokensPerRequest)) {
                        admittedCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        doneGate.await();
        pool.shutdown();

        assertEquals(40, admittedCount.get(), "Exactly 40 requests should fit within 10,000 token budget");
        assertEquals(10_000, breaker.getCurrentWindowTokens());
        assertEquals(TokenBudgetBreakerState.State.OPEN, breaker.getState());
    }
}
