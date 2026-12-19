package io.govguard.canary;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PredictiveCanaryControllerTest {

    @Test
    void haltsSilentP99TailBrownoutInSubSecondTime() {
        CanaryWindowMetrics metrics = new CanaryWindowMetrics(0.999, 45L, 60_000L);
        PredictiveCanaryController controller = new PredictiveCanaryController(
                metrics, 5_000L, 30_000L, 20, 14.4, 6.0, 0.50
        );

        long t0 = 1_000_000L;
        for (int i = 0; i < 25; i++) {
            controller.recordCanaryOutcome(t0 + (i * 10L), 950L, false);
        }

        PredictiveCanaryController.CanaryDecision decision = controller.evaluate(t0 + 250L);
        assertEquals(PredictiveCanaryController.RolloutStage.HALTED_ROLLED_BACK, decision.stage());
        assertEquals("HALT_P99_TAIL_BROWNOUT", decision.reason());
        assertFalse(controller.routeToCanary());
    }

    @Test
    void suppressesFalseRollbacksWhenSampleCountIsBelowGuard() {
        CanaryWindowMetrics metrics = new CanaryWindowMetrics(0.999, 45L, 60_000L);
        PredictiveCanaryController controller = new PredictiveCanaryController(
                metrics, 5_000L, 30_000L, 20, 14.4, 6.0, 0.50
        );

        long t0 = 2_000_000L;
        for (int i = 0; i < 5; i++) {
            controller.recordCanaryOutcome(t0 + (i * 100L), 40L, i == 0);
        }

        PredictiveCanaryController.CanaryDecision decision = controller.evaluate(t0 + 500L);
        assertEquals(PredictiveCanaryController.RolloutStage.STAGE_1_PCT, decision.stage());
        assertEquals("HOLD_INSUFFICIENT_SAMPLES", decision.reason());
    }

    @Test
    void haltsDualWindowBurnRateSpikeAndPromotesHealthyRollout() {
        CanaryWindowMetrics metrics = new CanaryWindowMetrics(0.999, 45L, 60_000L);
        PredictiveCanaryController controller = new PredictiveCanaryController(
                metrics, 5_000L, 30_000L, 20, 14.4, 6.0, 0.50
        );

        long t0 = 3_000_000L;
        for (int i = 0; i < 30; i++) {
            controller.recordCanaryOutcome(t0 + (i * 10L), 35L, false);
        }
        assertEquals(PredictiveCanaryController.RolloutStage.STAGE_5_PCT, controller.promoteIfHealthy(t0 + 350L));

        for (int i = 0; i < 40; i++) {
            controller.recordCanaryOutcome(t0 + 400L + (i * 2L), 40L, i % 10 == 0);
        }
        PredictiveCanaryController.CanaryDecision halt = controller.evaluate(t0 + 500L);
        assertEquals(PredictiveCanaryController.RolloutStage.HALTED_ROLLED_BACK, halt.stage());
        assertEquals("HALT_DUAL_WINDOW_BURN_RATE", halt.reason());
    }
}
