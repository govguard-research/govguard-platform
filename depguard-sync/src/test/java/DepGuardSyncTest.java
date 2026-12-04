package io.govguard.depguard;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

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
}
