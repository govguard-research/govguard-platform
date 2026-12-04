package io.govguard.harness;

import io.govguard.depguard.DependencyGraphRegistry;
import io.govguard.depguard.TokenBudgetBreakerState;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;

public class Sha256CsvBenchmarkRunner {

    public static void main(String[] args) throws Exception {
        SimpleMeterRegistry metrics = new SimpleMeterRegistry();
        DependencyGraphRegistry registry = new DependencyGraphRegistry(metrics);
        TokenBudgetBreakerState breaker = registry.registerDependency("enterprise-llm-gateway", 15000, 3, 200L);
        MockLlmLatencySimulator simulator = new MockLlmLatencySimulator(15L, 250L, 0.15, 0.10);

        List<Long> latenciesMs = new ArrayList<>();
        int allowed = 0;
        int rejected = 0;

        for (int i = 0; i < 200; i++) {
            long start = System.nanoTime();
            if (registry.isPathHealthy("enterprise-llm-gateway", 350)) {
                try {
                    simulator.invokeCompletion(350);
                    breaker.recordSuccess(0);
                    allowed++;
                } catch (Exception e) {
                    breaker.recordFailure();
                }
            } else {
                rejected++;
            }
            latenciesMs.add((System.nanoTime() - start) / 1_000_000L);
        }

        Collections.sort(latenciesMs);
        long p50 = latenciesMs.get((int) (latenciesMs.size() * 0.50));
        long p95 = latenciesMs.get((int) (latenciesMs.size() * 0.95));
        long p99 = latenciesMs.get((int) (latenciesMs.size() * 0.99));

        String csv = "requests,allowed,rejected,p50_ms,p95_ms,p99_ms\n"
                + String.format("200,%d,%d,%d,%d,%d\n", allowed, rejected, p50, p95, p99);

        Path outDir = Path.of("benchmarks");
        Files.createDirectories(outDir);
        Path csvFile = outDir.resolve("depguard_baseline_run1.csv");
        Files.writeString(csvFile, csv, StandardCharsets.UTF_8);

        byte[] digest = MessageDigest.getInstance("SHA-256").digest(csv.getBytes(StandardCharsets.UTF_8));
        String sha256 = HexFormat.of().formatHex(digest);
        Files.writeString(outDir.resolve("depguard_baseline_run1.csv.sha256"), sha256 + "  depguard_baseline_run1.csv\n");

        System.out.println("Benchmark CSV saved! SHA-256: " + sha256);
        System.out.print(csv);
    }
}
