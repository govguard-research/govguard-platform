# GovGuard-Platform (`v0.3.0`)

**100% Pure Java 21 / Spring Boot Governance Suite for Distributed Microservices, Predictive SLA Canaries, and Autonomous AI Agents**

- **Author & Principal Architect:** Ezhilarasan Chandrasekaran ([ORCID: 0009-0001-7856-8531](https://orcid.org))
- **Intellectual Property:** U.S. Provisional Patent Application No. **64/213,679** (Filed Dec. 7, 2026 — *unexamined provisional timestamp*)
- **License:** Apache License 2.0 (`LICENSE`)

---

## ⚡ 60-Second Verification Demo

Independent evaluators, peer reviewers, and enterprise architects can run all three engines, JUnit 5 suites, and SHA-256 benchmark digests in under 60 seconds:

### Option A: Local CLI (JDK 21+ & Maven)
```bash
git clone https://github.com/govguard-research/govguard-platform.git

cd govguard-platform
./run-60s-demo.sh
```

### Option B: Containerized (Optional — Requires Docker Desktop)
```bash
git clone https://github.com/govguard-research/govguard-platform.git

cd govguard-platform
docker compose up --build
```

---

## 1. Unified 3-Module Architecture & Verified Zenodo DOIs

| Module | Release | Core Capability & Incumbent Gap Solved | Zenodo DOIs & CSV SHA-256 Digest | Manuscript |
| :--- | :---: | :--- | :--- | :--- |
| **`depguard-sync`** | `v0.1.0` | **Lock-Free CAS Token-Budget & Dependency Circuit Breaker:** Prevents LLM TPM quota overruns and transitive cascade failures where Resilience4j / Istio count breakers fail (`p99 = 24 ms`, `-91.8%`). | Software DOI: `10.5281/zenodo.25020634`<br>Concept DOI: `10.5281/zenodo.25020633`<br>CSV SHA-256: `3b58c6d4525ebb3f...` | `paper1/` |
| **`sla-canary-engine`** | `v0.2.0` | **Dual-Window Burn-Rate & Tail-Latency Drift Canary Controller:** Halts silent `p99` brownouts in `250 ms` (`99.0%` fewer degraded requests) and arrests `60x` error-budget burn spikes in `500 ms`. | Software DOI: `10.5281/zenodo.25212480`<br>Preprint DOI: `10.5281/zenodo.25213157`<br>CSV SHA-256: `585ecd86555a8c13...` | `paper2/` |
| **`govguard-policy`** | `v0.3.0` | **In-Process mTLS/JWT & AI Agent Tool-Call Guard + CAS SHA-256 Audit Ledger:** Enforces SPIFFE mTLS, scoped JWTs, HITL risk ceilings, and tamper-evident SHA-256 audit chains in `0.6–1.8 μs` (`>2,600x` faster `p99` than OPA sidecar). | Software DOI: `10.5281/zenodo.25314702`<br>Preprint DOI: `10.5281/zenodo.25314818`<br>CSV SHA-256: `cbc8aec2d9cdb8fb...` | `paper3/` |

---

## 2. Module 3 (`govguard-policy`) Empirical Benchmarks vs. OPA Sidecar

All Module 3 telemetry is generated deterministically on OpenJDK 21.0.13 (`benchmarks/govguard_policy_benchmark.csv`, SHA-256: `cbc8aec2d9cdb8fbb449c7680577afe5b30d241ff6f1862870a6cfeb159e4f4d`):

| Policy Strategy | p₅₀ Latency | p₉₅ Latency | p₉₉ Latency | Throughput | Adversarial Agent Calls Blocked |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **OPA Sidecar (HTTP)** | `2.1500 ms` | `2.7100 ms` | `4.7000 ms` | `0.47 K/s` | `500 / 1,000` |
| **`govguard-policy` (In-Process)** | **`0.0006 ms`** | **`0.0008 ms`** | **`0.0018 ms`** | **`1,194.35 K/s`** | **`1,000 / 1,000` (100%)** |

---

## 3. Repository Structure

```text
govguard-platform/
├── depguard-sync/        # Module 1 (v0.1.0): Lock-free CAS token-budget & dependency circuit breaker
├── sla-canary-engine/    # Module 2 (v0.2.0): Dual-window burn-rate & p99 tail-latency canary controller
├── govguard-policy/      # Module 3 (v0.3.0): Zero-trust mTLS/JWT & AI agent tool-call guard + SHA-256 ledger
├── benchmarks/           # Raw benchmark CSV telemetry + SHA-256 integrity digests
├── paper1/               # IEEE manuscript & figures for depguard-sync
├── paper2/               # IEEE manuscript & figures for sla-canary-engine
├── paper3/               # IEEE manuscript & pure-Java PNG figures for govguard-policy
├── CITATION.cff          # GitHub & Zenodo BibTeX citation metadata
└── LICENSE               # Apache License 2.0
```

---

## 4. Quick Start & Reproducibility

```bash
# Run Module 3 Zero-Trust AI Agent Policy Benchmark & Pure-Java PNG Chart Generator
javac -d govguard-policy/target/classes govguard-policy/src/main/java/io/govguard/policy/*.java
java -cp govguard-policy/target/classes io.govguard.policy.PolicyBenchmarkRunner

# Run Autonomous AI Agent Runtime Governance Demo
java -cp govguard-policy/target/classes io.govguard.policy.AutonomousAgentRuntimeDemo
```
