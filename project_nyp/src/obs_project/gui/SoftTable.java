package obs_project.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// A table that shows objects; the row function gives the texts of one object.
public class SoftTable<T> extends JScrollPane {
    private final ArrayList<T> items = new ArrayList<>();
    private final JTable table;
    private final AbstractTableModel model;

    public SoftTable(String[] columns, int[] widths, Function<T, Object[]> row) {
        model = new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return items.size();
            }

            @Override
            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return columns[column];
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                return row.apply(items.get(rowIndex))[columnIndex];
            }
        };
        table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(Ui.font(Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new CellRenderer(false));
        table.getTableHeader().setDefaultRenderer(new CellRenderer(true));
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        setViewportView(table);
        soften(this);
    }

    public void setItems(List<T> newItems) {
        T selected = getSelected();
        items.clear();
        items.addAll(newItems);
        model.fireTableDataChanged();
        int index = items.indexOf(selected);
        if (index >= 0) {
            table.setRowSelectionInterval(index, index);
        }
    }

    public T getSelected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= items.size() ? null : items.get(row);
    }

    // Shows a red message when nothing is selected.
    public T requireSelected(String message) {
        T selected = getSelected();
        if (selected == null) {
            Toast.error(this, message);
        }
        return selected;
    }

    public JTable getTable() {
        return table;
    }

    public static void soften(JScrollPane pane) {
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(Color.WHITE);
        pane.setBackground(Color.WHITE);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        for (JScrollBar bar : new JScrollBar[]{pane.getVerticalScrollBar(), pane.getHorizontalScrollBar()}) {
            bar.setUI(new SoftScrollBarUI());
            bar.setPreferredSize(new Dimension(10, 10));
            bar.setBackground(Color.WHITE);
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private final boolean header;

        private CellRenderer(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, false, row, column);
            label.setFont(Ui.font(header ? Font.BOLD : Font.PLAIN, header ? 12 : 13));
            label.setForeground(header ? Ui.MUTED : Ui.INK);
            label.setBackground(selected ? Ui.SELECTED : Color.WHITE);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE),
                    BorderFactory.createEmptyBorder(header ? 8 : 0, 8, header ? 8 : 0, 8)));
            label.setToolTipText(value == null || header ? null : value.toString());
            return label;
        }
    }

    private static class SoftScrollBarUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent component, Rectangle bounds) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent component, Rectangle bounds) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setColor(new Color(0xCFCFDA));
            g2.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
