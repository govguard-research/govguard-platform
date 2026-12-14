package io.govguard.canary;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

public final class PredictiveCanaryController {

    public enum RolloutStage {
        STAGE_1_PCT(1),
        STAGE_5_PCT(5),
        STAGE_25_PCT(25),
        STAGE_100_PCT(100),
        HALTED_ROLLED_BACK(0);

        private final int trafficWeightPct;

        RolloutStage(int trafficWeightPct) {
            this.trafficWeightPct = trafficWeightPct;
        }

        public int trafficWeightPct() {
            return trafficWeightPct;
        }

        public RolloutStage nextStage() {
            return switch (this) {
                case STAGE_1_PCT -> STAGE_5_PCT;
                case STAGE_5_PCT -> STAGE_25_PCT;
                case STAGE_25_PCT, STAGE_100_PCT -> STAGE_100_PCT;
                case HALTED_ROLLED_BACK -> HALTED_ROLLED_BACK;
            };
        }
    }

    public record CanaryDecision(
            RolloutStage stage,
            String reason,
            long evaluatedAtMillis,
            CanaryWindowMetrics.WindowSnapshot shortWindow,
            CanaryWindowMetrics.WindowSnapshot longWindow
    ) {}

    private final CanaryWindowMetrics metrics;
    private final AtomicReference<RolloutStage> currentStage = new AtomicReference<>(RolloutStage.STAGE_1_PCT);

    private final long shortWindowMillis;
    private final long longWindowMillis;
    private final int minSampleGuard;
    private final double shortBurnThreshold;
    private final double longBurnThreshold;
    private final double maxTailDriftThreshold;

    public PredictiveCanaryController(
            CanaryWindowMetrics metrics,
            long shortWindowMillis,
            long longWindowMillis,
            int minSampleGuard,
            double shortBurnThreshold,
            double longBurnThreshold,
            double maxTailDriftThreshold
    ) {
        this.metrics = metrics;
        this.shortWindowMillis = shortWindowMillis;
        this.longWindowMillis = longWindowMillis;
        this.minSampleGuard = minSampleGuard;
        this.shortBurnThreshold = shortBurnThreshold;
        this.longBurnThreshold = longBurnThreshold;
        this.maxTailDriftThreshold = maxTailDriftThreshold;
    }

    public boolean routeToCanary() {
        int weight = currentStage.get().trafficWeightPct();
        if (weight <= 0) return false;
        if (weight >= 100) return true;
        return ThreadLocalRandom.current().nextInt(100) < weight;
    }

    public void recordCanaryOutcome(long nowMillis, long latencyMillis, boolean isError) {
        metrics.record(nowMillis, latencyMillis, isError);
    }

    public CanaryDecision evaluate(long nowMillis) {
        RolloutStage stage = currentStage.get();
        CanaryWindowMetrics.WindowSnapshot wShort = metrics.snapshot(nowMillis, shortWindowMillis);
        CanaryWindowMetrics.WindowSnapshot wLong = metrics.snapshot(nowMillis, longWindowMillis);

        if (stage == RolloutStage.HALTED_ROLLED_BACK) {
            return new CanaryDecision(stage, "ALREADY_HALTED", nowMillis, wShort, wLong);
        }

        // Volume guard prevents false halts on low-traffic jitter
        if (wShort.sampleCount() < minSampleGuard) {
            return new CanaryDecision(stage, "HOLD_INSUFFICIENT_SAMPLES", nowMillis, wShort, wLong);
        }

        boolean dualBurnBreach = wShort.burnRate() >= shortBurnThreshold
                && wLong.burnRate() >= longBurnThreshold;
        boolean tailBrownoutBreach = wShort.tailLatencyDriftRatio() >= maxTailDriftThreshold;

        if (dualBurnBreach || tailBrownoutBreach) {
            currentStage.set(RolloutStage.HALTED_ROLLED_BACK);
            String reason = dualBurnBreach ? "HALT_DUAL_WINDOW_BURN_RATE" : "HALT_P99_TAIL_BROWNOUT";
            return new CanaryDecision(RolloutStage.HALTED_ROLLED_BACK, reason, nowMillis, wShort, wLong);
        }

        return new CanaryDecision(stage, "HEALTHY_CONTINUE", nowMillis, wShort, wLong);
    }

    public RolloutStage promoteIfHealthy(long nowMillis) {
        CanaryDecision decision = evaluate(nowMillis);
        if ("HEALTHY_CONTINUE".equals(decision.reason())) {
            return currentStage.updateAndGet(RolloutStage::nextStage);
        }
        return decision.stage();
    }

    public RolloutStage stage() {
        return currentStage.get();
    }
}
