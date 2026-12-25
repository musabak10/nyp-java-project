package obs_project.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Draws the ten-pointed star emblem of Yildiz Technical University.
public class UniversityLogo {
    private static final Color NAVY = new Color(0x1F2A5A);
    private static final Color GOLD = new Color(0xB59A6A);
    private static final int POINTS = 10;

    public static BufferedImage image(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Ui.smooth(image.getGraphics());
        paint(g, size);
        g.dispose();
        return image;
    }

    public static void paint(Graphics2D original, double size) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(size / 2, size / 2);
        g.scale(size / 200, size / 200); // the emblem is described in a 200 x 200 area
        fillCircle(g, 100, GOLD);
        fillCircle(g, 96.5, Color.WHITE);
        fillCircle(g, 71, GOLD);
        fillCircle(g, 67.5, NAVY);
        drawStar(g, 67);
        g.setColor(NAVY);
        drawArcText(g, "YILDIZ TEKNİK ÜNİVERSİTESİ", 76.5, true);
        drawArcText(g, "1911", 91.5, false);
        g.dispose();
    }

    private static void fillCircle(Graphics2D g, double radius, Color color) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(-radius, -radius, 2 * radius, 2 * radius));
    }

    // Every line connects a point with the fourth one after it; the middle part is left empty.
    private static void drawStar(Graphics2D g, double radius) {
        double step = 2 * Math.PI / POINTS;
        double distance = radius * Math.cos(2 * step);
        double end = radius * Math.sin(2 * step);
        double start = distance * Math.tan(step);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < POINTS; i++) {
            AffineTransform old = g.getTransform();
            g.rotate(i * step);
            g.draw(new Line2D.Double(start, -distance, end, -distance));
            g.draw(new Line2D.Double(-start, -distance, -end, -distance));
            g.setTransform(old);
        }
    }

    private static void drawArcText(Graphics2D g, String text, double radius, boolean top) {
        Font font = Ui.font(Font.BOLD, 20);
        GlyphVector glyphs = font.createGlyphVector(g.getFontRenderContext(), text);
        double total = glyphs.getGlyphPosition(glyphs.getNumGlyphs()).getX();
        for (int i = 0; i < glyphs.getNumGlyphs(); i++) {
            double x = glyphs.getGlyphPosition(i).getX();
            double width = glyphs.getGlyphMetrics(i).getAdvance();
            double angle = (x + width / 2 - total / 2) / radius;
            AffineTransform old = g.getTransform();
            g.rotate(top ? angle : -angle);
            g.translate(-width / 2 - x, top ? -radius : radius);
            g.fill(glyphs.getGlyphOutline(i));
            g.setTransform(old);
        }
    }
}
