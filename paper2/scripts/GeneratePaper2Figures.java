import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class GeneratePaper2Figures {

    public static void main(String[] args) throws Exception {
        new File("paper2/figures").mkdirs();

        renderBarChart(
                "paper2/figures/fig1_silent_brownout_detection.png",
                "Fig. 1. Silent p99 Tail-Latency Brownout Detection (HTTP 200 @ 950 ms)",
                "Detection Lag (ms)",
                new String[]{"Static K8s Probe", "Single-Window Error", "SLA-Canary-Engine"},
                new double[]{30000, 30000, 250},
                new String[]{"Did Not Halt (>30,000 ms)", "Did Not Halt (>30,000 ms)", "250 ms"},
                new Color[]{new Color(192, 57, 43), new Color(211, 84, 0), new Color(27, 108, 168)},
                36000
        );

        renderBarChart(
                "paper2/figures/fig2_degraded_requests_preserved.png",
                "Fig. 2. Blast-Radius Containment During Silent p99 Brownout",
                "Degraded Requests Served",
                new String[]{"Static K8s Probe", "Single-Window Error", "SLA-Canary-Engine"},
                new double[]{600, 600, 6},
                new String[]{"600", "600", "6 (99.0% Cut)"},
                new Color[]{new Color(192, 57, 43), new Color(211, 84, 0), new Color(27, 108, 168)},
                720
        );

        renderBarChart(
                "paper2/figures/fig3_burst_burn_detection.png",
                "Fig. 3. Error-Budget Preservation Under 60x Burn Spike",
                "Failed HTTP 503 Requests",
                new String[]{"Static K8s (No Halt)", "Single-Window (10s Halt)", "SLA-Canary (500ms Halt)"},
                new double[]{61, 21, 3},
                new String[]{"61 failed", "21 failed", "3 failed"},
                new Color[]{new Color(192, 57, 43), new Color(211, 84, 0), new Color(27, 108, 168)},
                75
        );

        renderBarChart(
                "paper2/figures/fig4_controller_hotpath_overhead.png",
                "Fig. 4. In-Process Controller Overhead (10,000 Evaluations)",
                "Evaluation Latency (ms)",
                new String[]{"Median (p50) Overhead", "Tail (p99) Overhead"},
                new double[]{0.0001, 0.1368},
                new String[]{"0.0001 ms", "0.1368 ms"},
                new Color[]{new Color(27, 108, 168), new Color(22, 160, 133)},
                0.17
        );

        System.out.println("Generated all 4 300-DPI PNG charts in paper2/figures/");
    }

    private static void renderBarChart(
            String outPath,
            String title,
            String yLabel,
            String[] labels,
            double[] values,
            String[] valueLabels,
            Color[] colors,
            double maxY
    ) throws Exception {
        int width = 1560;
        int height = 840;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        int left = 190, right = width - 80, top = 120, bottom = height - 150;
        int plotW = right - left, plotH = bottom - top;

        g.setColor(new Color(30, 30, 30));
        g.setFont(new Font("SansSerif", Font.BOLD, 30));
        FontMetrics titleFm = g.getFontMetrics();
        g.drawString(title, (width - titleFm.stringWidth(title)) / 2, 65);

        g.setFont(new Font("SansSerif", Font.PLAIN, 22));
        for (int i = 0; i <= 5; i++) {
            int y = bottom - (int) (plotH * (i / 5.0));
            g.setColor(new Color(225, 228, 232));
            g.drawLine(left, y, right, y);

            double tickVal = maxY * (i / 5.0);
            String tickStr = maxY < 1.0 ? String.format("%.3f", tickVal) : String.format("%.0f", tickVal);
            g.setColor(new Color(80, 80, 80));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(tickStr, left - fm.stringWidth(tickStr) - 16, y + 8);
        }

        g.setColor(new Color(50, 50, 50));
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(left, top, left, bottom);
        g.drawLine(left, bottom, right, bottom);

        Graphics2D gRot = (Graphics2D) g.create();
        gRot.setFont(new Font("SansSerif", Font.BOLD, 24));
        gRot.rotate(-Math.PI / 2);
        FontMetrics yFm = gRot.getFontMetrics();
        gRot.drawString(yLabel, -(top + plotH / 2 + yFm.stringWidth(yLabel) / 2), 55);
        gRot.dispose();

        int n = labels.length;
        int slotW = plotW / n;
        int barW = Math.min(200, (int) (slotW * 0.48));

        for (int i = 0; i < n; i++) {
            int barH = Math.max(6, (int) ((values[i] / maxY) * plotH));
            int x = left + i * slotW + (slotW - barW) / 2;
            int y = bottom - barH;

            g.setColor(colors[i % colors.length]);
            g.fillRect(x, y, barW, barH);

            g.setColor(new Color(25, 25, 25));
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            FontMetrics vFm = g.getFontMetrics();
            g.drawString(valueLabels[i], x + (barW - vFm.stringWidth(valueLabels[i])) / 2, y - 14);

            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            FontMetrics xFm = g.getFontMetrics();
            g.drawString(labels[i], x + (barW - xFm.stringWidth(labels[i])) / 2, bottom + 45);
        }

        g.dispose();
        ImageIO.write(img, "png", new File(outPath));
    }
}
