package obs_project.gui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Draws the Davutpasa Barracks (YTU Davutpasa Campus) with Java2D, so no image file is needed.
public class CampusPanel extends JPanel {
    // The scene is drawn in this size and scaled to cover the panel.
    private static final int WIDTH = 1300;
    private static final int HEIGHT = 740;
    private static final int GROUND = 560;
    private static final int CENTER = 800;

    private static final Color WALL = new Color(0xF4ECE4);
    private static final Color WALL_SHADE = new Color(0xE3D9DA);
    private static final Color TRIM = new Color(0xFFFBF6);
    private static final Color GLASS = new Color(0x6F7FA8);
    private static final Color ROOF = new Color(0xCF8B72);

    private final boolean soft; // a pale version for the screens after login
    private BufferedImage cache;

    public CampusPanel(boolean soft) {
        this.soft = soft;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        // Drawn once for each size, using the real pixels of a scaled screen.
        double screenScale = ((Graphics2D) g).getTransform().getScaleX();
        int width = (int) Math.ceil(getWidth() * screenScale);
        int height = (int) Math.ceil(getHeight() * screenScale);
        if (cache == null || cache.getWidth() != width || cache.getHeight() != height) {
            cache = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = Ui.smooth(cache.getGraphics());
            double scale = Math.max((double) width / WIDTH, (double) height / HEIGHT);
            g2.translate((width - WIDTH * scale) / 2, (height - HEIGHT * scale) / 2);
            g2.scale(scale, scale);
            drawScene(g2);
            if (soft) {
                g2.setColor(new Color(240, 247, 255, 120));
                g2.fillRect(0, 0, WIDTH, HEIGHT);
            }
            g2.dispose();
        }
        g.drawImage(cache, 0, 0, getWidth(), getHeight(), null);
    }

    private void drawScene(Graphics2D g) {
        drawSky(g);
        drawGround(g);
        drawBarracks(g);
        drawForecourt(g);
        drawGarden(g);
    }

    private void drawSky(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x6DB9F2), 0, 520, new Color(0xE4F7FA)));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(new Color(255, 255, 255, 45));
        g.fill(circle(1245, 70, 95));
        g.fill(circle(1245, 70, 65));
        g.setColor(new Color(0xFFF3D6));
        g.fill(circle(1245, 70, 38));

        drawCloud(g, 560, 120, 1.0);
        drawCloud(g, 120, 90, 0.8);
        drawCloud(g, 940, 60, 0.6);

        g.setColor(new Color(0xA6DDE8));
        int[][] buildings = {{30, 380, 60}, {95, 350, 45}, {150, 400, 70}, {560, 330, 50}, {1000, 365, 45},
                {1110, 330, 48}, {1165, 385, 60}, {1235, 350, 55}};
        for (int[] b : buildings) {
            g.fill(new RoundRectangle2D.Double(b[0], b[1], b[2], GROUND - b[1], 6, 6));
        }

        g.setColor(new Color(0x6FB4C4));
        g.fill(new Ellipse2D.Double(-140, 430, 420, 240));
        g.fill(new Ellipse2D.Double(1080, 420, 420, 260));
        g.setColor(new Color(0x7DBBA0));
        g.fill(new Ellipse2D.Double(60, 480, 330, 170));
        g.fill(new Ellipse2D.Double(1010, 490, 260, 150));
    }

    private void drawCloud(Graphics2D g, double x, double y, double scale) {
        Area cloud = new Area(new RoundRectangle2D.Double(x, y, 150 * scale, 32 * scale, 32 * scale, 32 * scale));
        cloud.add(new Area(circle(x + 52 * scale, y + 2 * scale, 28 * scale)));
        cloud.add(new Area(circle(x + 92 * scale, y + 6 * scale, 21 * scale)));
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(cloud);
    }

    private void drawGround(Graphics2D g) {
        g.setPaint(new GradientPaint(0, GROUND, new Color(0xB9C96B), 0, HEIGHT, new Color(0x93AE55)));
        g.fillRect(0, GROUND, WIDTH, HEIGHT - GROUND);
    }

    // Long two-storey wings with a tiled roof and a central block with three arches on each floor.
    private void drawBarracks(Graphics2D g) {
        drawWing(g, CENTER - 480, CENTER - 105);
        drawWing(g, CENTER + 105, CENTER + 480);

        int left = CENTER - 112;
        int width = 224;
        int top = 366;
        g.setColor(ROOF);
        g.fill(new Polygon(new int[]{left + 14, left + 46, left + width - 46, left + width - 14}, new int[]{top, top - 20, top - 20, top}, 4));
        g.setPaint(new GradientPaint(left, 0, TRIM, left + width, 0, WALL));
        g.fillRect(left, top, width, GROUND - top);
        g.setColor(WALL_SHADE);
        g.fillRect(left - 5, top + 9, width + 10, 4);
        g.fillRect(left, 462, width, 5);
        g.setColor(TRIM);
        g.fill(new RoundRectangle2D.Double(left - 8, top - 5, width + 16, 14, 5, 5));
        g.fillRect(left - 4, 455, width + 8, 8);

        for (int x : new int[]{left + 4, left + 68, left + width - 78, left + width - 14}) {
            g.setColor(WALL_SHADE);
            g.fillRect(x + 2, top + 13, 10, GROUND - top - 13);
            g.setColor(TRIM);
            g.fillRect(x, top + 13, 9, GROUND - top - 13);
        }
        drawArch(g, CENTER - 66, 392, 32, 58, false);
        drawArch(g, CENTER, 388, 38, 62, false);
        drawArch(g, CENTER + 66, 392, 32, 58, false);
        drawArch(g, CENTER - 66, 484, 34, GROUND - 484, true);
        drawArch(g, CENTER, 476, 46, GROUND - 476, true);
        drawArch(g, CENTER + 66, 484, 34, GROUND - 484, true);
    }

    private void drawWing(Graphics2D g, int left, int right) {
        int top = 408;
        g.setColor(ROOF);
        g.fill(new Polygon(new int[]{left - 8, left + 22, right - 10, right + 8}, new int[]{top, top - 24, top - 24, top}, 4));
        g.setColor(Ui.mix(ROOF, Color.WHITE, 0.18));
        for (int x = left + 26; x < right - 10; x += 14) {
            g.fillRect(x, top - 22, 3, 20);
        }
        g.setPaint(new GradientPaint(0, top, WALL, 0, GROUND, WALL_SHADE));
        g.fillRect(left, top, right - left, GROUND - top);
        g.setColor(TRIM);
        g.fill(new RoundRectangle2D.Double(left - 6, top - 3, right - left + 12, 9, 4, 4));
        g.fillRect(left, 480, right - left, 5);
        g.setColor(new Color(0xD3C8CC));
        g.fillRect(left, GROUND - 12, right - left, 12);

        int windowCount = 9;
        double step = (double) (right - left) / windowCount;
        for (int i = 0; i < windowCount; i++) {
            int x = (int) (left + step * (i + 0.5));
            drawArch(g, x, 426, 18, 40, false);
            drawArch(g, x, 500, 18, 38, false);
        }
    }

    // x is the center of the arch.
    private void drawArch(Graphics2D g, int x, int y, int width, int height, boolean door) {
        g.setColor(TRIM);
        g.fill(archShape(x, y - 4, width + 8, height + 4));
        g.setPaint(new GradientPaint(0, y, door ? new Color(0x4F5B80) : GLASS, 0, y + height, door ? new Color(0x39425F) : new Color(0x93A6C9)));
        g.fill(archShape(x, y, width, height));
        g.setColor(new Color(255, 255, 255, door ? 70 : 170));
        g.setStroke(new BasicStroke(door ? 1.4f : 1.6f));
        g.drawLine(x, y + 1, x, y + height);
        g.drawLine(x - width / 2, y + height / 2, x + width / 2, y + height / 2);
        if (!door) {
            g.setColor(TRIM);
            g.fillRect(x - width / 2 - 6, y + height, width + 12, 4);
        }
    }

    private Shape archShape(double x, double y, double width, double height) {
        Area arch = new Area(new Ellipse2D.Double(x - width / 2, y, width, width));
        arch.add(new Area(new Rectangle2D.Double(x - width / 2, y + width / 2, width, height - width / 2)));
        return arch;
    }

    // The paved square with the round pattern in front of the entrance.
    private void drawForecourt(Graphics2D g) {
        Path2D square = new Path2D.Double();
        square.moveTo(CENTER - 190, GROUND);
        square.lineTo(CENTER + 190, GROUND);
        square.curveTo(CENTER + 260, 620, CENTER + 420, 680, CENTER + 560, HEIGHT);
        square.lineTo(CENTER - 640, HEIGHT);
        square.curveTo(CENTER - 420, 680, CENTER - 260, 620, CENTER - 190, GROUND);
        g.setPaint(new GradientPaint(0, GROUND, new Color(0xF6EEE6), 0, HEIGHT, new Color(0xE6D8CF)));
        g.fill(square);

        Color[] rings = {new Color(0xD3BDB2), new Color(0xF3E8DF), new Color(0xDCC8BD), new Color(0xF6EDE5), new Color(0xCDB3A7)};
        for (int i = 0; i < rings.length; i++) {
            double w = 330 - i * 64;
            double h = 92 - i * 18;
            g.setColor(rings[i]);
            g.fill(new Ellipse2D.Double(CENTER - w / 2, 652 - h / 2, w, h));
        }
        g.setColor(new Color(255, 255, 255, 150));
        g.fillRect(CENTER - 130, GROUND, 260, 6);
        g.fillRect(CENTER - 142, GROUND + 6, 284, 6);
    }

    private void drawGarden(Graphics2D g) {
        drawPine(g, CENTER - 176, 578, 1.15);
        drawPine(g, CENTER + 178, 578, 1.15);
        drawPine(g, CENTER - 250, 590, 0.9);
        drawPine(g, CENTER + 262, 590, 0.95);
        drawTree(g, 90, 600, 1.1);
        drawTree(g, 205, 585, 0.85);
        drawTree(g, 1215, 600, 1.15);
        drawTree(g, 1130, 588, 0.8);
        drawTree(g, 330, 592, 0.8);

        int[][] bushes = {{60, 660, 46}, {390, 612, 20}, {435, 622, 26}, {1190, 655, 34}, {1250, 690, 50}, {1105, 628, 22}, {15, 705, 60}};
        for (int[] b : bushes) {
            drawBush(g, b[0], b[1], b[2]);
        }
        g.setColor(new Color(0x7F9A48));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[][] grass = {{150, 690}, {260, 650}, {230, 715}, {1160, 715}, {1060, 612}, {340, 640}};
        for (int[] p : grass) {
            g.drawLine(p[0], p[1], p[0] - 4, p[1] - 9);
            g.drawLine(p[0], p[1], p[0] + 1, p[1] - 11);
            g.drawLine(p[0], p[1], p[0] + 6, p[1] - 8);
        }
    }

    // x and y are the bottom of the trunk.
    private void drawPine(Graphics2D g, double x, double y, double scale) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.scale(scale, scale);
        g.setColor(new Color(40, 60, 50, 35));
        g.fill(new Ellipse2D.Double(-38, -5, 76, 11));
        g.setColor(new Color(0x7A5548));
        g.fill(new Polygon(new int[]{-5, 5, 3, -3}, new int[]{0, 0, -120, -120}, 4));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(0, -78, 24, -106);
        g.drawLine(0, -88, -24, -114);
        drawCrown(g, new int[][]{{-34, -122, 66, 30}, {30, -112, 60, 28}, {-4, -146, 78, 34}, {8, -170, 46, 24}}, new Color(0x3F7A5C));
        g.setTransform(old);
    }

    private void drawTree(Graphics2D g, double x, double y, double scale) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.scale(scale, scale);
        g.setColor(new Color(40, 60, 50, 35));
        g.fill(new Ellipse2D.Double(-34, -5, 68, 11));
        g.setColor(new Color(0x7A5548));
        g.fill(new Polygon(new int[]{-4, 4, 2, -2}, new int[]{0, 0, -80, -80}, 4));
        drawCrown(g, new int[][]{{-18, -58, 70, 32}, {18, -72, 66, 32}, {-6, -96, 62, 34}, {4, -116, 34, 22}}, new Color(0x9BA53F));
        g.setTransform(old);
    }

    // Every part is {center x, center y, width, height}; the lower half is darker.
    private void drawCrown(Graphics2D g, int[][] parts, Color color) {
        for (int[] p : parts) {
            Shape leaves = new RoundRectangle2D.Double(p[0] - p[2] / 2.0, p[1] - p[3] / 2.0, p[2], p[3], p[3], p[3]);
            g.setColor(color);
            g.fill(leaves);
            Area shade = new Area(leaves);
            shade.intersect(new Area(new Ellipse2D.Double(p[0] - p[2] * 0.7, p[1] + p[3] * 0.05, p[2] * 1.4, p[3])));
            g.setColor(Ui.mix(color, new Color(0x2B4A48), 0.22));
            g.fill(shade);
        }
    }

    private void drawBush(Graphics2D g, double x, double y, double radius) {
        Color color = new Color(0x8C9C3C);
        g.setColor(new Color(40, 60, 50, 35));
        g.fill(new Ellipse2D.Double(x - radius * 1.1, y + radius * 0.55, radius * 2.2, radius * 0.4));
        Shape bush = new Ellipse2D.Double(x - radius, y - radius * 0.75, radius * 2, radius * 1.5);
        g.setColor(color);
        g.fill(bush);
        Area shade = new Area(bush);
        shade.subtract(new Area(new Ellipse2D.Double(x - radius * 1.25, y - radius * 1.1, radius * 2.1, radius * 1.6)));
        g.setColor(Ui.mix(color, new Color(0x2B4A48), 0.25));
        g.fill(shade);
    }

    private Shape circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    }
}
