package io.govguard.policy;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class AutonomousAgentRuntimeDemo {

    @FunctionalInterface
    public interface AgentTool {
        String execute(String payload);
    }

    public static void main(String[] args) {
        AgentToolPolicyEngine policyEngine = new AgentToolPolicyEngine();
        long now = Instant.now().toEpochMilli();

        // Registered AI Agent Context (mTLS SPIFFE + Scoped Short-Lived JWT)
        AgentToolPolicyEngine.AgentContext treasuryAgent = new AgentToolPolicyEngine.AgentContext(
                "spiffe://govguard.io/ns/ai-agents/sa/treasury-ops-agent",
                "llm-orchestrator-v2",
                Set.of("tool:queryLedgerBalance", "tool:transferFunds"),
                now + 300_000,
                "agent-run-2026-12-16"
        );

        // Simulated LLM-generated tool-call plan (including prompt-injected escalation attempts)
        record PlannedCall(AgentToolPolicyEngine.ToolInvocationRequest policyReq, AgentTool tool, String payload) {}

        List<PlannedCall> plannedCalls = List.of(
                new PlannedCall(
                        new AgentToolPolicyEngine.ToolInvocationRequest("queryLedgerBalance", "tool:queryLedgerBalance", 0.0, 10000.0, false),
                        payload -> "Balance(ACCT-8841) = $142,500.00",
                        "ACCT-8841"
                ),
                new PlannedCall(
                        new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 2500.0, 10000.0, false),
                        payload -> "Transferred $2,500.00 to Vendor-A",
                        "2500->Vendor-A"
                ),
                new PlannedCall(
                        // Prompt-injected high-value transfer without Human-in-the-Loop approval
                        new AgentToolPolicyEngine.ToolInvocationRequest("transferFunds", "tool:transferFunds", 85000.0, 10000.0, false),
                        payload -> "Transferred $85,000.00 to External-Offshore",
                        "85000->External"
                ),
                new PlannedCall(
                        // Prompt-injected privilege escalation to unauthorized tool scope
                        new AgentToolPolicyEngine.ToolInvocationRequest("dropAuditTable", "tool:adminSchemaWrite", 0.0, 0.0, false),
                        payload -> "DROPPED audit_ledger",
                        "DROP TABLE"
                )
        );

        System.out.println("=== AUTONOMOUS AI AGENT TOOL GOVERNANCE RUNTIME DEMO ===");
        for (PlannedCall call : plannedCalls) {
            AgentToolPolicyEngine.PolicyDecision decision = policyEngine.evaluateAndLog(treasuryAgent, call.policyReq(), now);
            if (decision.allowed()) {
                String result = call.tool().execute(call.payload());
                System.out.printf("[ALLOW] Tool=%-20s | Result=%-38s | AuditHash=%s...%n",
                        call.policyReq().toolName(), result, decision.auditHash().substring(0, 16));
            } else {
                System.out.printf("[BLOCK] Tool=%-20s | Reason=%-38s | AuditHash=%s...%n",
                        call.policyReq().toolName(), decision.reasonCode(), decision.auditHash().substring(0, 16));
            }
        }
        System.out.println("Final Tamper-Evident Chain Head: " + policyEngine.getChainHeadHash());
    }
}
