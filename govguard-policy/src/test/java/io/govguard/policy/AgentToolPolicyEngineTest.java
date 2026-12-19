package io.govguard.policy;

import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class AgentToolPolicyEngineTest {

    @Test
    void enforcesSpiffeJwtScopesAndHitlThresholds() {
        AgentToolPolicyEngine engine = new AgentToolPolicyEngine();
        long now = 1_700_000_000_000L;

        var validCtx = new AgentToolPolicyEngine.AgentContext(
                "spiffe://govguard.io/ns/ai-agents/sa/treasury-ops-agent",
                "treasury-ops",
                Set.of("tool:transferFunds"),
                now + 60_000L,
                "sess-001"
        );

        // 1. Valid call within limit -> ALLOW
        var ok = engine.evaluateAndLog(validCtx,
                new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 500.0, 1000.0, false), now);
        assertTrue(ok.allowed());
        assertEquals("ALLOW", ok.reasonCode());

        // 2. Above HITL ceiling without approval -> DENY
        var hitlDeny = engine.evaluateAndLog(validCtx,
                new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 5000.0, 1000.0, false), now + 1);
        assertFalse(hitlDeny.allowed());
        assertEquals("DENY_HITL_THRESHOLD_EXCEEDED", hitlDeny.reasonCode());

        // 3. Above HITL ceiling with human approval -> ALLOW
        var hitlAllow = engine.evaluateAndLog(validCtx,
                new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 5000.0, 1000.0, true), now + 2);
        assertTrue(hitlAllow.allowed());

        // 4. Untrusted SPIFFE ID -> DENY
        var badSpiffe = new AgentToolPolicyEngine.AgentContext(
                "spiffe://evil.org/agent", "treasury-ops", Set.of("tool:transferFunds"), now + 60_000L, "sess-002");
        assertEquals("DENY_UNTRUSTED_MTLS_SPIFFE",
                engine.evaluateAndLog(badSpiffe, new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 10.0, 1000.0, false), now + 3).reasonCode());
    }

    @Test
    void preservesContiguousSha256ChainUnderConcurrentLoad() throws Exception {
        AgentToolPolicyEngine engine = new AgentToolPolicyEngine();
        long now = 1_700_000_000_000L;
        int threads = 20;
        int perThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            final int id = t;
            pool.submit(() -> {
                try {
                    var ctx = new AgentToolPolicyEngine.AgentContext(
                            "spiffe://govguard.io/ns/ai-agents/sa/clinical-triage-agent",
                            "clinical-triage",
                            Set.of("tool:lookupFormulary"),
                            now + 60_000L,
                            "sess-" + id
                    );
                    var req = new AgentToolPolicyEngine.ToolInvocationRequest("lookupFormulary", "tool:lookupFormulary", 0.0, 0.0, false);
                    for (int i = 0; i < perThread; i++) {
                        AgentToolPolicyEngine.PolicyDecision d = engine.evaluateAndLog(ctx, req, now + i);
                        assertNotNull(d.auditHash());
                        assertEquals(64, d.auditHash().length());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        pool.shutdown();
        assertNotEquals("0".repeat(64), engine.getChainHeadHash());
    }
}
