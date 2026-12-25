package obs_project.gui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Function;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — orange was changed to navy, the repaint error of the combo box arrow was fixed
// The colors and the rounded components that every screen shares.
public class Ui {
    public static final Color NAVY = new Color(0x3F5C9A);
    public static final Color INK = new Color(0x1D1C28);
    public static final Color MUTED = new Color(0x6C6B7B);
    public static final Color FIELD = new Color(0xECECF1);
    public static final Color LINE = new Color(0xE3E3EA);
    public static final Color SELECTED = new Color(0xE3EBF9);
    public static final Color GREEN = new Color(0x4FA57A);
    public static final Color RED = new Color(0xD9605E);

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, 1).deriveFont(size);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel label = new JLabel(text) {
            // A little wider, because the last letter can be cut on some screens.
            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                return new Dimension(size.width + size.width / 16 + 2, size.height);
            }
        };
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    public static JPanel row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            // Continues on a new line when the window is narrow, so no button is lost.
            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                Page page = (Page) SwingUtilities.getAncestorOfClass(Page.class, this);
                if (page == null || page.getWidth() == 0 || size.width <= page.getWidth()) {
                    return size;
                }
                int x = 8;
                int lineHeight = 0;
                int height = 4;
                for (Component component : getComponents()) {
                    Dimension item = component.getPreferredSize();
                    if (x > 8 && x + item.width + 8 > page.getWidth()) {
                        x = 8;
                        height += lineHeight + 4;
                        lineHeight = 0;
                    }
                    x += item.width + 8;
                    lineHeight = Math.max(lineHeight, item.height);
                }
                return new Dimension(page.getWidth(), height + lineHeight + 4);
            }
        };
        row.setOpaque(false);
        for (JComponent component : components) {
            row.add(component);
        }
        return row;
    }

    // White rounded card with a soft shadow.
    public static class Card extends JPanel {
        private static final int SHADOW = 8;
        private final int radius;

        public Card(int radius, int padding) {
            this.radius = radius;
            setOpaque(false);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(padding + SHADOW, padding + SHADOW, padding + SHADOW, padding + SHADOW));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            for (int i = 0; i < SHADOW; i++) {
                g2.setColor(new Color(30, 40, 80, 5));
                g2.fillRoundRect(i, i + 2, getWidth() - 2 * i, getHeight() - 2 * i - 2, radius + SHADOW, radius + SHADOW);
            }
            g2.setColor(getBackground());
            g2.fillRoundRect(SHADOW, SHADOW, getWidth() - 2 * SHADOW, getHeight() - 2 * SHADOW, radius, radius);
            g2.dispose();
        }
    }

    public static class RoundButton extends JButton {
        public RoundButton(String text, Color background, Color foreground) {
            super(text);
            setBackground(background);
            setForeground(foreground);
            setFont(font(Font.BOLD, 13));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            Color color = getBackground();
            if (!isEnabled()) {
                color = FIELD;
            } else if (getModel().isPressed()) {
                color = color.darker();
            } else if (getModel().isRollover()) {
                color = mix(color, INK, 0.08);
            }
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            if (isFocusOwner()) {
                g2.setColor(mix(color, INK, 0.45));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, getHeight() - 4, getHeight() - 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundButton primary(String text) {
        return new RoundButton(text, NAVY, Color.WHITE);
    }

    public static RoundButton secondary(String text) {
        return new RoundButton(text, FIELD, INK);
    }

    public static Color mix(Color first, Color second, double amount) {
        return new Color((int) (first.getRed() + (second.getRed() - first.getRed()) * amount),
                (int) (first.getGreen() + (second.getGreen() - first.getGreen()) * amount),
                (int) (first.getBlue() + (second.getBlue() - first.getBlue()) * amount));
    }

    // Used in the forms; the empty text means that no department is chosen.
    public static JComboBox<String> departmentBox(java.util.List<String> departments, String emptyText, String selected) {
        JComboBox<String> box = comboBox(department -> department.isEmpty() ? emptyText : department);
        box.addItem("");
        departments.forEach(box::addItem);
        box.setSelectedItem(selected);
        return box;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                paintField(g, this);
                super.paintComponent(g);
            }
        };
        styleField(field, 14);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                paintField(g, this);
                super.paintComponent(g);
            }
        };
        styleField(field, 14);
        return field;
    }

    public static void styleField(JTextField field, int left) {
        field.setOpaque(false);
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(INK);
        field.setDisabledTextColor(MUTED);
        field.setBorder(BorderFactory.createEmptyBorder(8, left, 8, 14));
    }

    public static void paintField(Graphics g, JComponent field) {
        Graphics2D g2 = smooth(g);
        int arc = Math.min(field.getHeight(), 36);
        g2.setColor(FIELD);
        g2.fillRoundRect(0, 0, field.getWidth(), field.getHeight(), arc, arc);
        if (field.isFocusOwner()) {
            g2.setColor(NAVY);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Double(1, 1, field.getWidth() - 2.5, field.getHeight() - 2.5, arc - 2, arc - 2));
        }
        g2.dispose();
    }

    // The model classes have no toString, so the text of an item is given with a function.
    public static <T> JComboBox<T> comboBox(Function<T, String> text) {
        return comboBox(text, "-");
    }

    // emptyText is shown for the null item.
    public static <T> JComboBox<T> comboBox(Function<T, String> text, String emptyText) {
        JComboBox<T> comboBox = new JComboBox<>() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(Math.max(super.getPreferredSize().width + 10, 120), 36);
            }

            @Override
            protected void paintComponent(Graphics g) {
                paintField(g, this);
                super.paintComponent(g);
            }
        };
        comboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    public void paint(Graphics g) {
                        Graphics2D g2 = smooth(g);
                        double x = getWidth() / 2.0 - 2;
                        double y = getHeight() / 2.0;
                        Path2D arrow = new Path2D.Double();
                        arrow.moveTo(x - 4, y - 2);
                        arrow.lineTo(x, y + 2);
                        arrow.lineTo(x + 4, y - 2);
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.draw(arrow);
                        g2.dispose();
                    }
                };
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setOpaque(false); // the button paints only the arrow, so the part behind it must be painted too
                return button;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                // the rounded background is painted by the combo box itself
            }
        });
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value == null ? emptyText : text.apply((T) value), index, false, false);
                setOpaque(index >= 0);
                setBackground(selected ? SELECTED : Color.WHITE);
                setForeground(comboBox.isEnabled() ? INK : MUTED);
                setBorder(BorderFactory.createEmptyBorder(index >= 0 ? 6 : 0, 8, index >= 0 ? 6 : 0, 8));
                return this;
            }
        });
        comboBox.setOpaque(false);
        comboBox.setFont(font(Font.PLAIN, 13));
        comboBox.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        comboBox.setMaximumRowCount(12);
        return comboBox;
    }
}
