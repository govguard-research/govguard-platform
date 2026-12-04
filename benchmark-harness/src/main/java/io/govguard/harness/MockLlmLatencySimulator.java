package io.govguard.harness;

import java.util.concurrent.ThreadLocalRandom;

public class MockLlmLatencySimulator {

    private final long baseLatencyMs;
    private final long tailSpikeMs;
    private final double tailSpikeProbability;
    private final double faultProbability;

    public MockLlmLatencySimulator(long baseLatencyMs, long tailSpikeMs, double tailSpikeProbability, double faultProbability) {
        this.baseLatencyMs = baseLatencyMs;
        this.tailSpikeMs = tailSpikeMs;
        this.tailSpikeProbability = tailSpikeProbability;
        this.faultProbability = faultProbability;
    }

    public int invokeCompletion(int promptTokens) throws InterruptedException {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        long delay = baseLatencyMs + rng.nextLong(0, 15);
        if (rng.nextDouble() < tailSpikeProbability) {
            delay += tailSpikeMs;
        }
        Thread.sleep(delay);

        if (rng.nextDouble() < faultProbability) {
            throw new RuntimeException("Simulated upstream LLM HTTP 429/503 stall");
        }
        return promptTokens + rng.nextInt(80, 220);
    }
}
