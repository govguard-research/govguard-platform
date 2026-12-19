# Contributing to GovGuard-Platform

Thank you for your interest in contributing to **GovGuard-Platform** (`depguard-sync`, `sla-canary-engine`, and `govguard-policy`).

## Running the Test Suite
All modules target **Java 21** and **Maven 3.9+**:

```bash
mvn test
```

## Reproducing Benchmarks
Deterministic benchmark runners are included in each module and emit SHA-256 verified CSV telemetry under `benchmarks/`:
- Module 1 (`depguard-sync`): `benchmarks/paper1_head_to_head.csv`
- Module 2 (`sla-canary-engine`): `benchmarks/sla_canary_benchmark.csv`
- Module 3 (`govguard-policy`): `benchmarks/govguard_policy_benchmark.csv`

## Reporting Issues & Submitting Pull Requests
1. Open a GitHub Issue describing the bug, edge case, or architectural enhancement.
2. Fork the repository and create a feature branch (`git checkout -b feat/your-change`).
3. Include JUnit 5 unit tests covering any new behavior and ensure `mvn test` passes cleanly.
4. Submit a Pull Request referencing the relevant issue. All contributions are licensed under **Apache-2.0**.
