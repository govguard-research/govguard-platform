# GovGuard-Platform (`DepGuard-Sync`)

**Dependency-Aware and Lock-Free Token-Budget Circuit Breaking for Distributed Microservices and Enterprise LLM Gateways**

* **Author & Principal Architect:** Ezhilarasan Chandrasekaran ([ORCID: 0009-0001-7856-8531](https://orcid.org))
* **Patent Status:** Patent Pending — U.S. Provisional Patent Application No. **64/213,679** (Filed Dec. 7, 2026)
* **License:** Apache License 2.0 (`LICENSE`)
* **IEEE Manuscript:** [`paper1/DepGuard_Sync_IEEE_CameraReady.pdf`](paper1/DepGuard_Sync_IEEE_CameraReady.pdf)

---

## 1. Overview & Motivation

Enterprise cloud systems in regulated sectors—including public-sector citizen portals, banking, and healthcare—increasingly orchestrate synchronous REST microservices alongside external Large Language Model (LLM) inference gateways, vector retrieval stores, and tool-calling APIs.

Conventional circuit breakers (**Resilience4j**) and service-mesh proxies (**Istio Envoy Outlier Detection**) fail to contain cascading failures in AI-native topologies due to three structural gaps:
1. **Transitive Dependency Blindness:** Upstream orchestrators continue admitting costly inference requests even after a downstream vector store or LLM gateway enters an open fault state.
2. **Token-Unit Economics Blindness:** Providers throttle on cumulative **Tokens-Per-Minute (TPM)** rather than HTTP request counts, allowing high-payload prompts to breach quotas and trigger HTTP 429 cascades without tripping consecutive-error counters.
3. **Synchronization Lock Contention:** Mutex-synchronized sliding-window counters introduce queuing jitter under burst concurrency.

**`DepGuard-Sync`** solves all three challenges on the pure JVM (Java 21 + Spring Boot 3.4) with zero sidecar overhead by combining:
* **Pre-Invocation Transitive Call-Graph Verification (`@DepGuardProtected`):** Short-circuits degraded downstream paths in \(O(\vert{}V\vert{} + \vert{}E\vert{})\) memory time prior to network socket allocation.
* **Lock-Free Compare-And-Swap (CAS) Token-Window Engine:** Enforces rolling 60,000 ms TPM budgets atomically via Java `AtomicReference.updateAndGet()` with 0% race-condition overrun.

---

## 2. Head-to-Head Empirical Benchmarks

All benchmark telemetry is generated deterministically by `benchmark-harness` under a **500-request burst workload** (350 tokens/request, 175,000 gross demanded tokens) against a **25,000 TPM quota cap** on Java 21.0.13 (macOS arm64).

* **SHA-256 Verification Digest (Raw Telemetry CSV):**  
  `3b58c6d4525ebb3fea7d94ff0b80af2ab9b6e2d650436872546095e90ef32a87`

| Resilience Strategy | Admitted | Fast-Rejected | p₅₀ Latency | p₉₉ Tail Latency | Tokens Consumed | Quota Compliance |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Unprotected REST** | 500 | 0 | 28 ms | 312 ms | 175,000 | 7.0x Overrun |
| **Resilience4j Count Breaker** | 500 | 0 | 28 ms | 293 ms | 175,000 | 7.0x Overrun |
| **Istio Outlier Detection** | 500 | 0 | 32 ms | 302 ms | 175,000 | 7.0x Overrun |
| **`DepGuard-Sync` (CAS)** | **42** | **455 (91%)** | **0 ms** | **24 ms (-91.8%)** | **14,700** | **100% Compliant** |

### Visual Benchmark Results (`paper1/figures/`)
* **Fig. 1 (`fig1_tail_latency.png`):** 91.8% reduction in p₉₉ tail latency (293--312 ms → 24 ms).
* **Fig. 2 (`fig2_token_containment.png`):** Strict containment beneath the 25,000 TPM cap (14,700 tokens vs. 175,000 tokens).
* **Fig. 3 (`fig3_cascade_isolation.png`):** 91.0% of excess burst calls fast-rejected in 0 ms prior to downstream I/O.
* **Fig. 4 (`fig4_cas_accuracy.png`):** 0% quota overrun across 100 concurrent burst threads (10,000-token invariant).

---

## 3. Repository Structure

```text
govguard-platform/
├── depguard-sync/          # Core Java 21 / Spring Boot 3.4 AOP interceptor, graph registry & lock-free CAS engine
├── benchmark-harness/      # Automated head-to-head simulation runner, SHA-256 verifier & 300-DPI chart generator
├── paper1/                 # Camera-ready IEEE LaTeX manuscript, compiled PDF & high-resolution figures
├── CITATION.cff            # Academic citation metadata (GitHub & Zenodo DOI integration)
└── LICENSE                 # Apache License 2.0
```

---

## 4. Quick Start & Reproducibility

### Build & Run Unit + 100-Thread Concurrency Tests
```bash
mvn clean test
```

### Execute Head-to-Head Benchmark & Verify SHA-256 Digest
```bash
mvn -pl benchmark-harness exec:java -Dexec.mainClass="io.govguard.harness.BenchmarkRunner"
```

---

## 5. Intellectual Property & Academic Citation

* **Patent Pending:** Ezhilarasan Chandrasekaran, *"Dependency-Aware and Lock-Free Token-Budget Circuit Breaking System and Method for Distributed Microservices and Enterprise Large Language Model Gateways,"* **U.S. Provisional Patent Application No. 64/213,679**, filed December 7, 2026.
* **Academic Paper:** Ezhilarasan Chandrasekaran, *"Dependency-Aware and Lock-Free Token-Budget Circuit Breaking for Distributed Microservices and Enterprise LLM Gateways,"* IEEE Manuscript (`paper1/DepGuard_Sync_IEEE_CameraReady.pdf`), 2026.

To cite this repository in BibTeX, click **"Cite this repository"** in the right-hand GitHub sidebar (`CITATION.cff`).
