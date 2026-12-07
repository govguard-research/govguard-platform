package io.govguard.depguard;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class TokenBudgetBreakerState {

    public enum State { CLOSED, OPEN, HALF_OPEN }

    public record TokenWindow(long windowStartMillis, int tokensConsumed) {}

    private final String serviceId;
    private final int maxTokensPerMinute;
    private final int failureThreshold;
    private final long openDurationMillis;

    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong openedAtMillis = new AtomicLong(0);
    private final AtomicReference<TokenWindow> tokenWindow =
            new AtomicReference<>(new TokenWindow(System.currentTimeMillis(), 0));

    private final Counter rejectedRequestsCounter;
    private final Counter stateTransitionCounter;

    public TokenBudgetBreakerState(
            String serviceId,
            int maxTokensPerMinute,
            int failureThreshold,
            long openDurationMillis,
            MeterRegistry meterRegistry) {
        this.serviceId = serviceId;
        this.maxTokensPerMinute = maxTokensPerMinute;
        this.failureThreshold = failureThreshold;
        this.openDurationMillis = openDurationMillis;

        this.rejectedRequestsCounter = Counter.builder("depguard.requests.rejected")
                .tag("service", serviceId)
                .register(meterRegistry);
        this.stateTransitionCounter = Counter.builder("depguard.circuit.transitions")
                .tag("service", serviceId)
                .register(meterRegistry);
    }

    public TokenBudgetBreakerState(
            String serviceId,
            int maxTokensPerMinute,
            int failureThreshold,
            long openDurationMillis) {
        this(serviceId, maxTokensPerMinute, failureThreshold, openDurationMillis,
                new io.micrometer.core.instrument.simple.SimpleMeterRegistry());
    }

    public boolean tryAcquire(int estimatedTokens) {
        long now = System.currentTimeMillis();
        State current = state.get();

        if (current == State.OPEN) {
            if (now - openedAtMillis.get() >= openDurationMillis) {
                if (state.compareAndSet(State.OPEN, State.HALF_OPEN)) {
                    stateTransitionCounter.increment();
                }
            } else {
                rejectedRequestsCounter.increment();
                return false;
            }
        }

        if (!tryConsumeTokensAtomically(estimatedTokens, now)) {
            tripOpen(now);
            rejectedRequestsCounter.increment();
            return false;
        }
        return true;
    }

    private boolean tryConsumeTokensAtomically(int estimatedTokens, long now) {
        AtomicBoolean acquired = new AtomicBoolean(false);
        tokenWindow.updateAndGet(prev -> {
            long activeStart = prev.windowStartMillis();
            int activeTokens = prev.tokensConsumed();
            if (now - activeStart >= 60_000L) {
                activeStart = now;
                activeTokens = 0;
            }
            if (activeTokens + estimatedTokens <= maxTokensPerMinute) {
                acquired.set(true);
                return new TokenWindow(activeStart, activeTokens + estimatedTokens);
            }
            acquired.set(false);
            return new TokenWindow(activeStart, activeTokens);
        });
        return acquired.get();
    }

    public void recordSuccess(int actualAdditionalTokens) {
        if (actualAdditionalTokens > 0) {
            tryConsumeTokensAtomically(actualAdditionalTokens, System.currentTimeMillis());
        }
        consecutiveFailures.set(0);
        if (state.compareAndSet(State.HALF_OPEN, State.CLOSED)) {
            stateTransitionCounter.increment();
        }
    }

    public void recordFailure() {
        int failures = consecutiveFailures.incrementAndGet();
        if (failures >= failureThreshold || state.get() == State.HALF_OPEN) {
            tripOpen(System.currentTimeMillis());
        }
    }

    private void tripOpen(long now) {
        State prev = state.getAndSet(State.OPEN);
        openedAtMillis.set(now);
        if (prev != State.OPEN) {
            stateTransitionCounter.increment();
        }
    }

    public State getState() {
        return state.get();
    }

    public String getServiceId() {
        return serviceId;
    }

    public int getCurrentWindowTokens() {
        return tokenWindow.get().tokensConsumed();
    }

    public int getTokensUsedInWindow() {
        return tokenWindow.get().tokensConsumed();
    }

}
