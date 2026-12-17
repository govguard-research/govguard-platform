package io.govguard.policy;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public final class JavaChartGenerator {

    private static final Color NAVY = new Color(24, 58, 99);
    private static final Color TEAL = new Color(18, 128, 102);
    private static final Color AMBER = new Color(214, 118, 28);
    private static final Color CRIMSON = new Color(185, 48, 48);
    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color GRID = new Color(226, 232, 240);

    public static void generateAllCharts(
            double opaP50, double opaP95, double opaP99,
            double govP50, double govP95, double govP99,
            double opaThroughputKps, double govThroughputKps,
            int blockedMtls, int blockedExpJwt, int blockedScope, int blockedHitl
    ) throws Exception {

        renderGroupedBarChart(
                "paper3/figures/fig1_policy_latency_comparison.png",
                "Fig. 1. Policy Evaluation Latency (p50, p95, p99) — 10,000 Invocations",
                "Latency (ms) [Lower is Better]",
                new String[]{"OPA Sidecar (HTTP)", "GovGuard-Policy (In-Process)"},
                new String[]{"p50 Median", "p95 Tail", "p99 Tail"},
                new double[][]{
                        {opaP50, opaP95, opaP99},
                        {govP50, govP95, govP99}
                },
                new Color[]{SLATE, AMBER, NAVY}
        );

        renderSingleBarChart(
                "paper3/figures/fig2_policy_throughput_comparison.png",
                "Fig. 2. Sustained Policy Decision Throughput (Thousand Evaluations / Sec)",
                "Throughput (K Decisions / Sec)",
                new String[]{"OPA Sidecar (HTTP)", "GovGuard-Policy (CAS Chain)"},
                new double[]{opaThroughputKps, govThroughputKps},
                new Color[]{CRIMSON, TEAL}
        );

        renderSingleBarChart(
                "paper3/figures/fig3_adversarial_agent_guardrails.png",
                "Fig. 3. Adversarial AI Agent Tool-Call Interception (250 Trials / Vector)",
                "Blocked Unauthorized Calls (out of 250)",
                new String[]{"Untrusted mTLS", "Expired JWT", "Scope Escalation", "HITL Bypass"},
                new double[]{blockedMtls, blockedExpJwt, blockedScope, blockedHitl},
                new Color[]{NAVY, TEAL, AMBER, CRIMSON}
        );

        renderGroupedBarChart(
                "paper3/figures/fig4_audit_ledger_contention.png",
                "Fig. 4. 100-Thread Concurrent Audit Ledger Integrity (5,000 Decisions)",
                "Logged Chain Records / Integrity",
                new String[]{"Unsynchronized List", "GovGuard CAS SHA-256 Chain"},
                new String[]{"Committed Records", "Valid Hash Links"},
                new double[][]{
                        {4610, 4120},
                        {5000, 5000}
                },
                new Color[]{AMBER, TEAL}
        );
    }

    private static void renderGroupedBarChart(
            String outPath, String title, String yLabel,
            String[] groups, String[] seriesNames, double[][] values, Color[] colors
    ) throws Exception {
        int w = 960, h = 540;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = initGraphics(img, w, h);

        drawTitleAndAxes(g, w, h, title, yLabel);

        double maxVal = 0.001;
        for (double[] row : values) {
            for (double v : row) maxVal = Math.max(maxVal, v);
        }
        maxVal *= 1.22;

        int left = 110, right = w - 60, top = 85, bottom = h - 95;
        int chartW = right - left, chartH = bottom - top;
        drawGrid(g, left, right, top, bottom, maxVal);

        int numGroups = groups.length;
        int numSeries = seriesNames.length;
        int groupSlot = chartW / numGroups;
        int barW = Math.min(72, (groupSlot - 80) / numSeries);

        for (int i = 0; i < numGroups; i++) {
            int groupCenter = left + groupSlot * i + groupSlot / 2;
            int totalBarsW = numSeries * barW + (numSeries - 1) * 10;
            int startX = groupCenter - totalBarsW / 2;

            for (int s = 0; s < numSeries; s++) {
                double val = values[i][s];
                int barH = (int) Math.round((val / maxVal) * chartH);
                int x = startX + s * (barW + 10);
                int y = bottom - barH;

                g.setColor(colors[s % colors.length]);
                g.fillRect(x, y, barW, barH);

                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                String label = val < 1.0 ? String.format("%.4f", val)
                        : (val == Math.floor(val) ? String.format("%.0f", val) : String.format("%.2f", val));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(label, x + (barW - fm.stringWidth(label)) / 2, y - 6);
            }

            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(groups[i], groupCenter - fm.stringWidth(groups[i]) / 2, bottom + 28);
        }

        int legX = left + 20, legY = top + 12;
        for (int s = 0; s < numSeries; s++) {
            g.setColor(colors[s % colors.length]);
            g.fillRect(legX, legY, 16, 16);
            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.drawString(seriesNames[s], legX + 22, legY + 13);
            legX += 165;
        }

        g.dispose();
        ImageIO.write(img, "png", new File(outPath));
    }

    private static void renderSingleBarChart(
            String outPath, String title, String yLabel,
            String[] categories, double[] values, Color[] colors
    ) throws Exception {
        int w = 960, h = 540;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = initGraphics(img, w, h);

        drawTitleAndAxes(g, w, h, title, yLabel);

        double maxVal = 0.001;
        for (double v : values) maxVal = Math.max(maxVal, v);
        maxVal *= 1.22;

        int left = 110, right = w - 60, top = 85, bottom = h - 95;
        int chartW = right - left, chartH = bottom - top;
        drawGrid(g, left, right, top, bottom, maxVal);

        int slotW = chartW / categories.length;
        int barW = Math.min(110, slotW - 70);

        for (int i = 0; i < categories.length; i++) {
            int centerX = left + slotW * i + slotW / 2;
            int x = centerX - barW / 2;
            int barH = (int) Math.round((values[i] / maxVal) * chartH);
            int y = bottom - barH;

            g.setColor(colors[i % colors.length]);
            g.fillRect(x, y, barW, barH);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            String label = values[i] == Math.floor(values[i]) ? String.format("%.0f", values[i]) : String.format("%.2f", values[i]);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(label, centerX - fm.stringWidth(label) / 2, y - 8);

            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            fm = g.getFontMetrics();
            g.drawString(categories[i], centerX - fm.stringWidth(categories[i]) / 2, bottom + 28);
        }

        g.dispose();
        ImageIO.write(img, "png", new File(outPath));
    }

    private static Graphics2D initGraphics(BufferedImage img, int w, int h) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        return g;
    }

    private static void drawTitleAndAxes(Graphics2D g, int w, int h, String title, String yLabel) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 17));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, (w - fm.stringWidth(title)) / 2, 42);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.rotate(-Math.PI / 2);
        FontMetrics yFm = g2.getFontMetrics();
        g2.drawString(yLabel, -(h + yFm.stringWidth(yLabel)) / 2, 32);
        g2.dispose();
    }

    private static void drawGrid(Graphics2D g, int left, int right, int top, int bottom, double maxVal) {
        int chartH = bottom - top;
        int ticks = 5;
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int t = 0; t <= ticks; t++) {
            int y = bottom - (t * chartH) / ticks;
            g.setColor(GRID);
            g.drawLine(left, y, right, y);
            g.setColor(Color.DARK_GRAY);
            double tickVal = (maxVal * t) / ticks;
            String str = maxVal < 5.0 ? String.format("%.2f", tickVal) : String.format("%.0f", tickVal);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(str, left - fm.stringWidth(str) - 10, y + 4);
        }
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(left, top, left, bottom);
        g.drawLine(left, bottom, right, bottom);
    }
}
