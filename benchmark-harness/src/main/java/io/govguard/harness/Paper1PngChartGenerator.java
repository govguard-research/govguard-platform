package io.govguard.harness;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

public class Paper1PngChartGenerator {

    private static final int SCALE = 3; // 3x supersampling (~300 DPI print quality)
    private static final int W = 820;
    private static final int H = 430;

    public static void main(String[] args) throws Exception {
        Path figDir = Path.of("paper1", "figures");
        Files.createDirectories(figDir);

        renderFig1(figDir.resolve("fig1_tail_latency.png"));
        renderFig2(figDir.resolve("fig2_token_containment.png"));
        renderFig3(figDir.resolve("fig3_cascade_isolation.png"));
        renderFig4(figDir.resolve("fig4_cas_accuracy.png"));

        System.out.println("Generated 4 high-resolution 300-DPI PNG figures in: " + figDir.toAbsolutePath());
    }

    private static BufferedImage newCanvas(Graphics2D[] outG) {
        BufferedImage img = new BufferedImage(W * SCALE, H * SCALE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.scale(SCALE, SCALE);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);
        outG[0] = g;
        return img;
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y, Font font, Color c) {
        g.setFont(font);
        g.setColor(c);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static void drawBar(Graphics2D g, int x, int y, int w, int h, Color fill, String val) {
        g.setColor(fill);
        g.fillRect(x, y, w, h);
        drawCentered(g, val, x + w / 2, y - 6, new Font("SansSerif", Font.BOLD, 11), Color.BLACK);
    }

    private static void renderFig1(Path out) throws Exception {
        Graphics2D[] holder = new Graphics2D[1];
        BufferedImage img = newCanvas(holder);
        Graphics2D g = holder[0];

        Font titleF = new Font("SansSerif", Font.BOLD, 15);
        Font axisF = new Font("SansSerif", Font.PLAIN, 12);
        drawCentered(g, "Fig. 1. Tail Latency Comparison (p50, p95, p99) Under 500-Request LLM Burst", 410, 30, titleF, Color.BLACK);

        g.setColor(Color.DARK_GRAY);
        g.drawLine(90, 360, 770, 360);
        g.drawLine(90, 60, 90, 360);

        Color c50 = new Color(0x6b, 0xae, 0xd6);
        Color c95 = new Color(0x21, 0x71, 0xb5);
        Color c99 = new Color(0x08, 0x30, 0x6b);

        drawBar(g, 120, 336, 32, 24, c50, "28");
        drawBar(g, 156, 95, 32, 265, c95, "309");
        drawBar(g, 192, 92, 32, 268, c99, "312");
        drawCentered(g, "Unprotected REST", 172, 382, axisF, Color.BLACK);

        drawBar(g, 290, 336, 32, 24, c50, "28");
        drawBar(g, 326, 111, 32, 249, c95, "290");
        drawBar(g, 362, 109, 32, 251, c99, "293");
        drawCentered(g, "Resilience4j", 342, 382, axisF, Color.BLACK);

        drawBar(g, 460, 332, 32, 28, c50, "32");
        drawBar(g, 496, 104, 32, 256, c95, "299");
        drawBar(g, 532, 101, 32, 259, c99, "302");
        drawCentered(g, "Istio Outlier", 512, 382, axisF, Color.BLACK);

        drawBar(g, 630, 357, 32, 3, c50, "0");
        drawBar(g, 666, 343, 32, 17, c95, "20");
        drawBar(g, 702, 339, 32, 21, c99, "24");
        drawCentered(g, "DepGuard-Sync", 682, 382, new Font("SansSerif", Font.BOLD, 12), Color.BLACK);

        g.setColor(c50); g.fillRect(250, 404, 14, 14);
        g.setColor(Color.BLACK); g.setFont(axisF); g.drawString("p50 Median (ms)", 270, 416);
        g.setColor(c95); g.fillRect(390, 404, 14, 14);
        g.setColor(Color.BLACK); g.drawString("p95 Tail (ms)", 410, 416);
        g.setColor(c99); g.fillRect(510, 404, 14, 14);
        g.setColor(Color.BLACK); g.drawString("p99 Tail (ms)", 530, 416);

        g.dispose();
        ImageIO.write(img, "png", out.toFile());
    }

    private static void renderFig2(Path out) throws Exception {
        Graphics2D[] holder = new Graphics2D[1];
        BufferedImage img = newCanvas(holder);
        Graphics2D g = holder[0];

        Font titleF = new Font("SansSerif", Font.BOLD, 15);
        Font axisF = new Font("SansSerif", Font.PLAIN, 12);
        drawCentered(g, "Fig. 2. Total Tokens Consumed vs. 25,000 TPM Quota Cap (500-Request Burst)", 410, 30, titleF, Color.BLACK);

        g.setColor(Color.DARK_GRAY);
        g.drawLine(100, 350, 760, 350);
        g.drawLine(100, 60, 100, 350);

        Color orange = new Color(0xd9, 0x5f, 0x0e);
        Color green = new Color(0x18, 0x80, 0x38);
        Color red = new Color(0xd9, 0x30, 0x25);

        drawBar(g, 145, 105, 85, 245, orange, "175,000");
        drawCentered(g, "Unprotected", 187, 372, axisF, Color.BLACK);
        drawBar(g, 295, 105, 85, 245, orange, "175,000");
        drawCentered(g, "Resilience4j", 337, 372, axisF, Color.BLACK);
        drawBar(g, 445, 105, 85, 245, orange, "175,000");
        drawCentered(g, "Istio Outlier", 487, 372, axisF, Color.BLACK);
        drawBar(g, 595, 329, 85, 21, green, "14,700 (Safe)");
        drawCentered(g, "DepGuard-Sync", 637, 372, new Font("SansSerif", Font.BOLD, 12), Color.BLACK);

        g.setColor(red);
        g.drawLine(100, 315, 760, 315);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("Configured Quota Cap: 25,000 TPM", 545, 308);

        g.dispose();
        ImageIO.write(img, "png", out.toFile());
    }

    private static void renderFig3(Path out) throws Exception {
        Graphics2D[] holder = new Graphics2D[1];
        BufferedImage img = newCanvas(holder);
        Graphics2D g = holder[0];

        Font titleF = new Font("SansSerif", Font.BOLD, 15);
        Font axisF = new Font("SansSerif", Font.PLAIN, 12);
        drawCentered(g, "Fig. 3. Upstream Thread Saturation: Downstream I/O Calls vs. Fast-Rejected", 410, 30, titleF, Color.BLACK);

        g.setColor(Color.DARK_GRAY);
        g.drawLine(100, 350, 760, 350);
        g.drawLine(100, 60, 100, 350);

        Color crimson = new Color(0xb2, 0x18, 0x2b);
        Color blue = new Color(0x21, 0x66, 0xac);
        Color green = new Color(0x18, 0x80, 0x38);

        drawBar(g, 145, 70, 85, 280, crimson, "500 I/O Calls");
        drawCentered(g, "Unprotected", 187, 372, axisF, Color.BLACK);
        drawBar(g, 295, 70, 85, 280, crimson, "500 I/O Calls");
        drawCentered(g, "Resilience4j", 337, 372, axisF, Color.BLACK);
        drawBar(g, 445, 70, 85, 280, crimson, "500 I/O Calls");
        drawCentered(g, "Istio Outlier", 487, 372, axisF, Color.BLACK);

        g.setColor(blue);
        g.fillRect(595, 325, 85, 25);
        drawBar(g, 595, 70, 85, 255, green, "455 Fast-Rejected (91%)");
        drawCentered(g, "DepGuard-Sync", 637, 372, new Font("SansSerif", Font.BOLD, 12), Color.BLACK);

        g.dispose();
        ImageIO.write(img, "png", out.toFile());
    }

    private static void renderFig4(Path out) throws Exception {
        Graphics2D[] holder = new Graphics2D[1];
        BufferedImage img = newCanvas(holder);
        Graphics2D g = holder[0];

        Font titleF = new Font("SansSerif", Font.BOLD, 15);
        Font axisF = new Font("SansSerif", Font.PLAIN, 12);
        drawCentered(g, "Fig. 4. 100-Thread Concurrent Burst Admission Accuracy (10,000 Token Cap)", 410, 30, titleF, Color.BLACK);

        g.setColor(Color.DARK_GRAY);
        g.drawLine(120, 350, 720, 350);
        g.drawLine(120, 60, 120, 350);

        Color orange = new Color(0xd9, 0x5f, 0x0e);
        Color green = new Color(0x18, 0x80, 0x38);
        Color red = new Color(0xd9, 0x30, 0x25);

        g.setColor(red);
        g.drawLine(120, 160, 720, 160);
        g.drawLine(455, 68, 485, 68);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("Quota Invariant: 10,000 Tokens (40 Req)", 492, 72);

        drawBar(g, 220, 105, 110, 245, orange, "13,000 (+30% Race Overrun)");
        drawCentered(g, "Non-Atomic Check-Then-Act", 275, 375, axisF, Color.BLACK);

        drawBar(g, 480, 160, 110, 190, green, "10,000 (0% Overrun)");
        drawCentered(g, "DepGuard AtomicReference CAS", 535, 375, new Font("SansSerif", Font.BOLD, 12), Color.BLACK);

        g.dispose();
        ImageIO.write(img, "png", out.toFile());
    }
}
