package io.govguard.depguard;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class TokenBudgetBreakerState {

    public enum State { CLOSED, OPEN, HALF_OPEN }

    private final String dependencyId;
    private final int maxTokensPerMinute;
    private final int failureThreshold;
    private final long openDurationMillis;

    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private final AtomicLong tokensUsedInWindow = new AtomicLong(0);
    private final AtomicLong windowStartMillis = new AtomicLong(Instant.now().toEpochMilli());
    private final AtomicLong openedAtMillis = new AtomicLong(0);

    public TokenBudgetBreakerState(String dependencyId, int maxTokensPerMinute, int failureThreshold, long openDurationMillis) {
        this.dependencyId = dependencyId;
        this.maxTokensPerMinute = maxTokensPerMinute;
        this.failureThreshold = failureThreshold;
        this.openDurationMillis = openDurationMillis;
    }

    public synchronized boolean tryAcquire(int estimatedTokens) {
        long now = Instant.now().toEpochMilli();

        if (now - windowStartMillis.get() >= 60_000L) {
            windowStartMillis.set(now);
            tokensUsedInWindow.set(0);
        }

        if (state.get() == State.OPEN) {
            if (now - openedAtMillis.get() >= openDurationMillis) {
                state.set(State.HALF_OPEN);
            } else {
                return false;
            }
        }

        if (tokensUsedInWindow.get() + estimatedTokens > maxTokensPerMinute) {
            tripOpen(now);
            return false;
        }

        tokensUsedInWindow.addAndGet(estimatedTokens);
        return true;
    }

    public synchronized void recordSuccess(int actualTokensDelta) {
        if (actualTokensDelta > 0) {
            tokensUsedInWindow.addAndGet(actualTokensDelta);
        }
        consecutiveFailures.set(0);
        if (state.get() == State.HALF_OPEN) {
            state.set(State.CLOSED);
        }
    }

    public synchronized void recordFailure() {
        long now = Instant.now().toEpochMilli();
        if (consecutiveFailures.incrementAndGet() >= failureThreshold || state.get() == State.HALF_OPEN) {
            tripOpen(now);
        }
    }

    private void tripOpen(long timestampMillis) {
        state.set(State.OPEN);
        openedAtMillis.set(timestampMillis);
    }

    public State getState() { return state.get(); }
    public String getDependencyId() { return dependencyId; }
    public long getTokensUsedInWindow() { return tokensUsedInWindow.get(); }
}
