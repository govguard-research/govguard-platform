package io.govguard.depguard;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DependencyGraphRegistry {

    private final Map<String, TokenBudgetBreakerState> breakers = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> downstreamDependencies = new ConcurrentHashMap<>();
    private final MeterRegistry meterRegistry;

    public DependencyGraphRegistry(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public TokenBudgetBreakerState registerDependency(String serviceId, int maxTpm, int failureThreshold, long openMs) {
        return breakers.computeIfAbsent(serviceId, id -> {
            TokenBudgetBreakerState breaker = new TokenBudgetBreakerState(id, maxTpm, failureThreshold, openMs);
            meterRegistry.gauge("depguard.breaker.tokens.used", breaker, TokenBudgetBreakerState::getTokensUsedInWindow);
            return breaker;
        });
    }

    public void linkDependency(String upstreamService, String downstreamService) {
        downstreamDependencies.computeIfAbsent(upstreamService, k -> ConcurrentHashMap.newKeySet()).add(downstreamService);
    }

    public boolean isPathHealthy(String serviceId, int estimatedTokens) {
        TokenBudgetBreakerState self = breakers.get(serviceId);
        if (self != null && !self.tryAcquire(estimatedTokens)) {
            meterRegistry.counter("depguard.breaker.rejected", "service", serviceId, "reason", "self_or_token_budget").increment();
            return false;
        }

        Set<String> children = downstreamDependencies.getOrDefault(serviceId, Set.of());
        for (String child : children) {
            TokenBudgetBreakerState childBreaker = breakers.get(child);
            if (childBreaker != null && childBreaker.getState() == TokenBudgetBreakerState.State.OPEN) {
                meterRegistry.counter("depguard.breaker.rejected", "service", serviceId, "reason", "downstream_cascade").increment();
                return false;
            }
        }
        return true;
    }
}
