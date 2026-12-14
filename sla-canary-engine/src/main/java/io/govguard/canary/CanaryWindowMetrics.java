package io.govguard.canary;

import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class CanaryWindowMetrics {

    public record TelemetryPoint(long timestampMillis, long latencyMillis, boolean isError) {}

    public record WindowSnapshot(
            long sampleCount,
            double errorRate,
            double burnRate,
            long p50Millis,
            long p95Millis,
            long p99Millis,
            double tailLatencyDriftRatio
    ) {}

    private final ConcurrentLinkedDeque<TelemetryPoint> observations = new ConcurrentLinkedDeque<>();
    private final double sloTarget;
    private final long baselineP99Millis;
    private final long maxRetentionMillis;

    public CanaryWindowMetrics(double sloTarget, long baselineP99Millis, long maxRetentionMillis) {
        if (sloTarget <= 0.0 || sloTarget >= 1.0) {
            throw new IllegalArgumentException("sloTarget must be between 0 and 1 (e.g., 0.999)");
        }
        this.sloTarget = sloTarget;
        this.baselineP99Millis = Math.max(1L, baselineP99Millis);
        this.maxRetentionMillis = maxRetentionMillis;
    }

    public void record(long timestampMillis, long latencyMillis, boolean isError) {
        observations.addLast(new TelemetryPoint(timestampMillis, latencyMillis, isError));
        evictExpired(timestampMillis - maxRetentionMillis);
    }

    private void evictExpired(long cutoffMillis) {
        while (true) {
            TelemetryPoint head = observations.peekFirst();
            if (head == null || head.timestampMillis() >= cutoffMillis) {
                break;
            }
            observations.pollFirst();
        }
    }

    public WindowSnapshot snapshot(long nowMillis, long windowDurationMillis) {
        long cutoff = nowMillis - windowDurationMillis;
        TelemetryPoint[] points = observations.toArray(new TelemetryPoint[0]);

        long[] latencies = new long[points.length];
        int count = 0;
        long errorCount = 0;

        for (TelemetryPoint p : points) {
            if (p.timestampMillis() >= cutoff && p.timestampMillis() <= nowMillis) {
                latencies[count++] = p.latencyMillis();
                if (p.isError()) {
                    errorCount++;
                }
            }
        }

        if (count == 0) {
            return new WindowSnapshot(0, 0.0, 0.0, 0L, 0L, 0L, 0.0);
        }

        long[] activeLatencies = Arrays.copyOf(latencies, count);
        Arrays.sort(activeLatencies);

        long p50 = percentile(activeLatencies, 0.50);
        long p95 = percentile(activeLatencies, 0.95);
        long p99 = percentile(activeLatencies, 0.99);

        double errorRate = (double) errorCount / count;
        double errorBudget = 1.0 - sloTarget;
        double burnRate = errorRate / errorBudget;
        double tailDrift = (double) (p99 - baselineP99Millis) / baselineP99Millis;

        return new WindowSnapshot(count, errorRate, burnRate, p50, p95, p99, tailDrift);
    }

    private static long percentile(long[] sorted, double p) {
        int idx = (int) Math.ceil(p * sorted.length) - 1;
        return sorted[Math.max(0, Math.min(idx, sorted.length - 1))];
    }
}
