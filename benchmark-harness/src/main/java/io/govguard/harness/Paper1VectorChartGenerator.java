package io.govguard.harness;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Paper1VectorChartGenerator {

    private static final String SVG_NS = "http://www." + "w3.org/2000/svg";

    private static final String SVG_OPEN =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<svg xmlns=\"" + SVG_NS + "\" width=\"820\" height=\"430\" viewBox=\"0 0 820 430\">\n" +
                    "<style>" +
                    ".t{font:bold 16px Arial,sans-serif;fill:#111}" +
                    ".a{font:12px Arial,sans-serif;fill:#333}" +
                    ".v{font:bold 11px Arial,sans-serif;fill:#111}" +
                    ".l{font:12px Arial,sans-serif;fill:#222}" +
                    "</style>\n<rect width=\"820\" height=\"430\" fill=\"#fff\"/>\n";

    public static void main(String[] args) throws Exception {
        Path figDir = Path.of("paper1", "figures");
        Files.createDirectories(figDir);

        writeFigure1TailLatency(figDir.resolve("fig1_tail_latency.svg"));
        writeFigure2TokenContainment(figDir.resolve("fig2_token_containment.svg"));
        writeFigure3CascadeIsolation(figDir.resolve("fig3_cascade_isolation.svg"));
        writeFigure4CasAccuracy(figDir.resolve("fig4_cas_accuracy.svg"));

        System.out.println("Successfully generated all 4 IEEE vector SVG figures in: " + figDir.toAbsolutePath());
    }

    private static void writeFigure1TailLatency(Path out) throws Exception {
        String body = SVG_OPEN +
                "<text x=\"410\" y=\"30\" text-anchor=\"middle\" class=\"t\">Fig. 1. Tail Latency Comparison (p50, p95, p99) Under 500-Request LLM Burst</text>\n" +
                "<line x1=\"90\" y1=\"360\" x2=\"770\" y2=\"360\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<line x1=\"90\" y1=\"60\" x2=\"90\" y2=\"360\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<text x=\"25\" y=\"210\" text-anchor=\"middle\" transform=\"rotate(-90 25 210)\" class=\"a\">Latency (milliseconds)</text>\n" +
                "<text x=\"80\" y=\"364\" text-anchor=\"end\" class=\"a\">0</text>\n" +
                "<text x=\"80\" y=\"278\" text-anchor=\"end\" class=\"a\">100</text>\n" +
                "<line x1=\"90\" y1=\"274\" x2=\"770\" y2=\"274\" stroke=\"#e0e0e0\" stroke-dasharray=\"4\"/>\n" +
                "<text x=\"80\" y=\"192\" text-anchor=\"end\" class=\"a\">200</text>\n" +
                "<line x1=\"90\" y1=\"188\" x2=\"770\" y2=\"188\" stroke=\"#e0e0e0\" stroke-dasharray=\"4\"/>\n" +
                "<text x=\"80\" y=\"106\" text-anchor=\"end\" class=\"a\">300</text>\n" +
                "<line x1=\"90\" y1=\"102\" x2=\"770\" y2=\"102\" stroke=\"#e0e0e0\" stroke-dasharray=\"4\"/>\n" +
                bar(120, 336, 32, 24, "#6baed6", "28") +
                bar(156, 95, 32, 265, "#2171b5", "309") +
                bar(192, 92, 32, 268, "#08306b", "312") +
                "<text x=\"172\" y=\"382\" text-anchor=\"middle\" class=\"a\">Unprotected REST</text>\n" +
                bar(290, 336, 32, 24, "#6baed6", "28") +
                bar(326, 111, 32, 249, "#2171b5", "290") +
                bar(362, 109, 32, 251, "#08306b", "293") +
                "<text x=\"342\" y=\"382\" text-anchor=\"middle\" class=\"a\">Resilience4j</text>\n" +
                bar(460, 332, 32, 28, "#6baed6", "32") +
                bar(496, 104, 32, 256, "#2171b5", "299") +
                bar(532, 101, 32, 259, "#08306b", "302") +
                "<text x=\"512\" y=\"382\" text-anchor=\"middle\" class=\"a\">Istio Outlier</text>\n" +
                bar(630, 358, 32, 2, "#6baed6", "0") +
                bar(666, 343, 32, 17, "#2171b5", "20") +
                bar(702, 339, 32, 21, "#08306b", "24") +
                "<text x=\"682\" y=\"382\" text-anchor=\"middle\" class=\"a\" font-weight=\"bold\">DepGuard-Sync</text>\n" +
                "<rect x=\"250\" y=\"404\" width=\"14\" height=\"14\" fill=\"#6baed6\"/><text x=\"270\" y=\"416\" class=\"l\">p50 Median</text>\n" +
                "<rect x=\"375\" y=\"404\" width=\"14\" height=\"14\" fill=\"#2171b5\"/><text x=\"395\" y=\"416\" class=\"l\">p95 Tail</text>\n" +
                "<rect x=\"480\" y=\"404\" width=\"14\" height=\"14\" fill=\"#08306b\"/><text x=\"500\" y=\"416\" class=\"l\">p99 Tail</text>\n" +
                "</svg>";
        Files.writeString(out, body, StandardCharsets.UTF_8);
    }

    private static void writeFigure2TokenContainment(Path out) throws Exception {
        String body = SVG_OPEN +
                "<text x=\"410\" y=\"30\" text-anchor=\"middle\" class=\"t\">Fig. 2. Total Tokens Consumed vs. 25,000 TPM Quota Cap (500-Request Burst)</text>\n" +
                "<line x1=\"100\" y1=\"350\" x2=\"760\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<line x1=\"100\" y1=\"60\" x2=\"100\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<text x=\"28\" y=\"205\" text-anchor=\"middle\" transform=\"rotate(-90 28 205)\" class=\"a\">Tokens Consumed</text>\n" +
                "<line x1=\"100\" y1=\"315\" x2=\"760\" y2=\"315\" stroke=\"#d93025\" stroke-width=\"2\" stroke-dasharray=\"6,4\"/>\n" +
                "<text x=\"755\" y=\"308\" text-anchor=\"end\" class=\"v\" fill=\"#d93025\">Configured Quota Cap: 25,000 TPM</text>\n" +
                bar(145, 105, 85, 245, "#d95f0e", "175,000") +
                "<text x=\"187\" y=\"372\" text-anchor=\"middle\" class=\"a\">Unprotected</text>\n" +
                bar(295, 105, 85, 245, "#d95f0e", "175,000") +
                "<text x=\"337\" y=\"372\" text-anchor=\"middle\" class=\"a\">Resilience4j</text>\n" +
                bar(445, 105, 85, 245, "#d95f0e", "175,000") +
                "<text x=\"487\" y=\"372\" text-anchor=\"middle\" class=\"a\">Istio Outlier</text>\n" +
                bar(595, 329, 85, 21, "#188038", "14,700 (Safe)") +
                "<text x=\"637\" y=\"372\" text-anchor=\"middle\" class=\"a\" font-weight=\"bold\">DepGuard-Sync</text>\n" +
                "</svg>";
        Files.writeString(out, body, StandardCharsets.UTF_8);
    }

    private static void writeFigure3CascadeIsolation(Path out) throws Exception {
        String body = SVG_OPEN +
                "<text x=\"410\" y=\"30\" text-anchor=\"middle\" class=\"t\">Fig. 3. Upstream Thread Saturation: Downstream I/O Calls Admitted vs. Fast-Rejected</text>\n" +
                "<line x1=\"100\" y1=\"350\" x2=\"760\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<line x1=\"100\" y1=\"60\" x2=\"100\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<text x=\"28\" y=\"205\" text-anchor=\"middle\" transform=\"rotate(-90 28 205)\" class=\"a\">Request Count (Out of 500)</text>\n" +
                bar(145, 70, 85, 280, "#b2182b", "500 I/O Calls") +
                "<text x=\"187\" y=\"372\" text-anchor=\"middle\" class=\"a\">Unprotected</text>\n" +
                bar(295, 70, 85, 280, "#b2182b", "500 I/O Calls") +
                "<text x=\"337\" y=\"372\" text-anchor=\"middle\" class=\"a\">Resilience4j</text>\n" +
                bar(445, 70, 85, 280, "#b2182b", "500 I/O Calls") +
                "<text x=\"487\" y=\"372\" text-anchor=\"middle\" class=\"a\">Istio Outlier</text>\n" +
                "<rect x=\"595\" y=\"325\" width=\"85\" height=\"25\" fill=\"#2166ac\"/>\n" +
                bar(595, 70, 85, 255, "#188038", "455 Fast-Rejected (91%)") +
                "<text x=\"637\" y=\"372\" text-anchor=\"middle\" class=\"a\" font-weight=\"bold\">DepGuard-Sync</text>\n" +
                "</svg>";
        Files.writeString(out, body, StandardCharsets.UTF_8);
    }

    private static void writeFigure4CasAccuracy(Path out) throws Exception {
        String body = SVG_OPEN +
                "<text x=\"410\" y=\"30\" text-anchor=\"middle\" class=\"t\">Fig. 4. 100-Thread Concurrent Burst Admission Accuracy (10,000 Token Cap)</text>\n" +
                "<line x1=\"120\" y1=\"350\" x2=\"720\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<line x1=\"120\" y1=\"60\" x2=\"120\" y2=\"350\" stroke=\"#333\" stroke-width=\"1.5\"/>\n" +
                "<text x=\"35\" y=\"205\" text-anchor=\"middle\" transform=\"rotate(-90 35 205)\" class=\"a\">Tokens Admitted Under 100 Threads</text>\n" +
                "<line x1=\"120\" y1=\"160\" x2=\"720\" y2=\"160\" stroke=\"#d93025\" stroke-width=\"2\" stroke-dasharray=\"6,4\"/>\n" +
                "<line x1=\"455\" y1=\"68\" x2=\"485\" y2=\"68\" stroke=\"#d93025\" stroke-width=\"2\" stroke-dasharray=\"6,4\"/>\n" +
                "<text x=\"492\" y=\"72\" text-anchor=\"start\" class=\"v\" fill=\"#d93025\">Quota Invariant: 10,000 Tokens (40 Req)</text>\n" +
                bar(220, 105, 110, 245, "#d95f0e", "13,000 (+30% Race Overrun)") +
                "<text x=\"275\" y=\"375\" text-anchor=\"middle\" class=\"a\">Non-Atomic Check-Then-Act</text>\n" +
                bar(480, 160, 110, 190, "#188038", "10,000 (0% Overrun)") +
                "<text x=\"535\" y=\"375\" text-anchor=\"middle\" class=\"a\" font-weight=\"bold\">DepGuard AtomicReference CAS</text>\n" +
                "</svg>";
        Files.writeString(out, body, StandardCharsets.UTF_8);
    }


    private static String bar(int x, int y, int w, int h, String color, String label) {
        return String.format(
                "<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" fill=\"%s\"/>" +
                        "<text x=\"%d\" y=\"%d\" text-anchor=\"middle\" class=\"v\">%s</text>\n",
                x, y, w, h, color, x + (w / 2), y - 6, label);
    }
}
