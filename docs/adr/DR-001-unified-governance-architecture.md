# ADR-001: Unified Multi-Module Architecture for Dependency-Aware Token-Budget & Zero-Trust Governance

- **Date:** 2026-12-01
- **Status:** Accepted
- **Author:** Ezhilarasan Chandrasekaran (Principal Architect, 16+ Years Distributed Backend Systems)

## Context
Across 16 years of architecting high-concurrency mission-critical systems in public-sector citizen portals, financial/insurance gateways, and enterprise microservices, three recurring failure modes emerge when integrating external REST dependencies and enterprise LLM inference APIs:
1. **Cascading Latency & Token-Budget Exhaustion:** Traditional circuit breakers (e.g., Resilience4j) track HTTP error rates but fail to isolate downstream dependency trees or enforce tokens-per-minute (TPM) inference budgets.
2. **Delayed Canary Rollbacks:** Static Kubernetes/API gateway health thresholds detect `p99` inference tail-latency degradation too late during high-stakes rollouts.
3. **High-Overhead Policy & Audit Enforcement:** External sidecar policy engines (e.g., OPA) introduce cross-process network hops and lack native cryptographic audit chaining for autonomous AI agent tool calls.

## Decision
We will engineer `govguard-platform` as a unified, pure Java 21 / Spring Boot 3.4 multi-module Maven monorepo containing three lightweight, embeddable Spring Boot starters (`depguard-sync`, `sla-canary-engine`, and `govguard-policy`) backed by a shared Micrometer + Docker Compose + OpenAI-compatible Mock LLM Latency Simulator harness (`benchmark-harness`).

## Consequences
- Zero Python or sidecar dependency overhead in JVM enterprise environments.
- Consistent `p50/p95/p99` latency, CPU/memory, and recovery-time telemetry across all three modules, exported to SHA-256 hashed benchmark CSVs for reproducible IEEE/ACM validation.
