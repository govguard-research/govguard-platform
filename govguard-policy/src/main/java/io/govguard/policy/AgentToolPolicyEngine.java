package io.govguard.policy;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public final class AgentToolPolicyEngine {

    public record AgentContext(
            String spiffeWorkloadId,
            String subjectPrincipal,
            Set<String> jwtScopes,
            long jwtExpiryEpochMs,
            String agentSessionId
    ) {}

    public record ToolInvocationRequest(
            String toolName,
            String requiredScope,
            double transactionAmountUsd,
            double maxAllowedAmountUsd,
            boolean humanApprovalPresent
    ) {}

    public record PolicyDecision(
            boolean allowed,
            String reasonCode,
            String auditHash,
            long evaluationNanos
    ) {}

    private final Set<String> trustedSpiffeIds = ConcurrentHashMap.newKeySet();
    private final Map<String, Set<String>> allowedToolsByRole = new ConcurrentHashMap<>();
    private final AtomicReference<String> chainHeadHash = new AtomicReference<>("0".repeat(64));

    public AgentToolPolicyEngine() {
        trustedSpiffeIds.add("spiffe://govguard.io/ns/ai-agents/sa/clinical-triage-agent");
        trustedSpiffeIds.add("spiffe://govguard.io/ns/ai-agents/sa/treasury-ops-agent");
        allowedToolsByRole.put("treasury-ops", Set.of("queryLedgerBalance", "transferFunds", "generateComplianceReport"));
        allowedToolsByRole.put("clinical-triage", Set.of("lookupFormulary", "scheduleFollowUp"));
    }

    public PolicyDecision evaluateAndLog(AgentContext ctx, ToolInvocationRequest req, long nowEpochMs) {
        long startNanos = System.nanoTime();
        String decisionReason = "ALLOW";
        boolean allowed = true;

        if (ctx.spiffeWorkloadId() == null || !trustedSpiffeIds.contains(ctx.spiffeWorkloadId())) {
            allowed = false;
            decisionReason = "DENY_UNTRUSTED_MTLS_SPIFFE";
        } else if (nowEpochMs >= ctx.jwtExpiryEpochMs()) {
            allowed = false;
            decisionReason = "DENY_EXPIRED_JWT";
        } else if (ctx.jwtScopes() == null || !ctx.jwtScopes().contains(req.requiredScope())) {
            allowed = false;
            decisionReason = "DENY_MISSING_JWT_SCOPE";
        } else if (req.transactionAmountUsd() > req.maxAllowedAmountUsd() && !req.humanApprovalPresent()) {
            allowed = false;
            decisionReason = "DENY_HITL_THRESHOLD_EXCEEDED";
        }

        final boolean finalAllowed = allowed;
        final String finalReason = decisionReason;
        String newHash = chainHeadHash.updateAndGet(prevHash ->
                computeSha256(prevHash + "|" + nowEpochMs + "|" + ctx.agentSessionId() + "|" + req.toolName() + "|" + finalAllowed + "|" + finalReason)
        );

        long elapsedNanos = System.nanoTime() - startNanos;
        return new PolicyDecision(finalAllowed, finalReason, newHash, elapsedNanos);
    }

    public String getChainHeadHash() {
        return chainHeadHash.get();
    }

    public static String computeSha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
