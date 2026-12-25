package obs_project.gui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// A soft message that appears at the top of the window and disappears by itself.
public class Toast extends JComponent {
    private static final Color ERROR_BACKGROUND = new Color(0xFBDEDC);
    private static final Color ERROR_TEXT = new Color(0x9A2F2D);
    private static final Color SUCCESS_BACKGROUND = new Color(0xDDF2E6);
    private static final Color SUCCESS_TEXT = new Color(0x23663F);

    private final Color background;
    private float alpha = 1f;

    private Toast(String message, Color background, Color textColor, int maxWidth) {
        this.background = background;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        String safe = message.replace("&", "&amp;").replace("<", "&lt;");
        JLabel label = Ui.label("<html>" + safe + "</html>", Font.BOLD, 13, textColor);
        int textWidth = label.getPreferredSize().width;
        if (textWidth > maxWidth - 44) {
            // 1 px in html is about 1.3 screen pixels
            label.setText("<html><div style='width:" + (int) ((maxWidth - 44) / 1.3) + "px'>" + safe + "</div></html>");
        }
        add(label);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                close();
            }
        });
    }

    public static void error(Component source, String message) {
        show(source, message, ERROR_BACKGROUND, ERROR_TEXT, 4500);
    }

    public static void success(Component source, String message) {
        show(source, message, SUCCESS_BACKGROUND, SUCCESS_TEXT, 2200);
    }

    public static void clear(Component source) {
        JRootPane rootPane = SwingUtilities.getRootPane(source);
        if (rootPane != null) {
            for (Component old : rootPane.getLayeredPane().getComponentsInLayer(JLayeredPane.POPUP_LAYER)) {
                if (old instanceof Toast toast) {
                    toast.close();
                }
            }
        }
    }

    private static void show(Component source, String message, Color background, Color textColor, int duration) {
        JRootPane rootPane = SwingUtilities.getRootPane(source);
        if (rootPane == null) {
            return;
        }
        clear(source);
        JLayeredPane layers = rootPane.getLayeredPane();
        Toast toast = new Toast(message, background, textColor, Math.min(560, layers.getWidth() - 40));
        Dimension size = toast.getPreferredSize();
        toast.setBounds((layers.getWidth() - size.width) / 2, 22, size.width, size.height);
        layers.add(toast, JLayeredPane.POPUP_LAYER);
        toast.validate();
        layers.repaint();

        Timer fade = new Timer(30, null);
        fade.setInitialDelay(duration);
        fade.addActionListener(e -> {
            toast.alpha -= 0.08f;
            if (toast.alpha <= 0 || toast.getParent() == null) {
                fade.stop();
                toast.close();
            }
            toast.repaint();
        });
        fade.start();
    }

    private void close() {
        if (getParent() != null) {
            Component parent = getParent();
            getParent().remove(this);
            parent.repaint();
        }
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = Ui.smooth(g);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(background);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
    }
}
