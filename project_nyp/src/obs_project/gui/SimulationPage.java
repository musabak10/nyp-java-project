package obs_project.gui;

import obs_project.EnrollmentSimulation;
import obs_project.Person;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Scenario 1: shows what happens with and without the lock. The real data is not used.
public class SimulationPage extends Page {
    private static final int REPEAT_COUNT = 10;
    private static final int MAX_STUDENTS = 1000;
    private static final int MAX_DELAY = 20;

    private final JCheckBox synchronizedBox = new JCheckBox("Synchronized threads", true);
    private final JTextField studentField = Ui.textField(5);
    private final JTextField quotaField = Ui.textField(13);
    private final JTextField delayField = Ui.textField(3);
    private final Ui.RoundButton runButton = Ui.primary("Run simulation");
    private final Ui.RoundButton repeatButton = Ui.secondary("Run " + REPEAT_COUNT + " times");
    private final JLabel result = Ui.label("Press run to start", Font.BOLD, 14, Ui.MUTED);
    private final JLabel detail = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final Bars bars = new Bars();
    private final Timer repaintTimer = new Timer(40, e -> bars.repaint());

    public SimulationPage(AppContext app, Person user) {
        super(app, user, "Thread simulation", "Every student enrolls on its own thread at the same moment. The real data is not changed.");
        studentField.setText("200");
        quotaField.setText("60, 20, 30, 10, 40");
        delayField.setText("1");
        delayField.setToolTipText("Wait between the quota check and the increase; makes the problem easier to see");
        synchronizedBox.setOpaque(false);
        synchronizedBox.setFont(Ui.font(Font.BOLD, 13));
        synchronizedBox.setForeground(Ui.INK);
        synchronizedBox.setFocusPainted(false);
        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.setOpaque(false);
        controls.add(Ui.row(text("Students"), studentField, text("Quotas"), quotaField, text("Delay (ms)"), delayField));
        controls.add(Ui.row(synchronizedBox, runButton, repeatButton));
        header.add(controls, BorderLayout.SOUTH);
        add(bars);
        JPanel results = new JPanel(new GridLayout(2, 1, 0, 2));
        results.setOpaque(false);
        results.add(result);
        results.add(detail);
        add(results, BorderLayout.SOUTH);
        runButton.addActionListener(e -> start(1));
        repeatButton.addActionListener(e -> start(REPEAT_COUNT));
    }

    private JLabel text(String text) {
        return Ui.label(text, Font.BOLD, 12, Ui.MUTED);
    }

    private void start(int runCount) {
        int[] quotas;
        int studentCount;
        int delay;
        try {
            quotas = readQuotas();
            studentCount = readNumber(studentField, "Students", 1, MAX_STUDENTS);
            delay = readNumber(delayField, "Delay", 0, MAX_DELAY);
        } catch (IllegalArgumentException e) {
            Toast.error(this, e.getMessage());
            return;
        }
        boolean synchronizedRun = synchronizedBox.isSelected();
        setRunning(true);
        // The simulation waits for its threads, so it cannot run on the GUI thread.
        Thread thread = new Thread(() -> runSimulations(runCount, quotas, studentCount, delay, synchronizedRun), "Simulation");
        thread.setDaemon(true);
        thread.start();
    }

    private void runSimulations(int runCount, int[] quotas, int studentCount, int delay, boolean synchronizedRun) {
        int broken = 0;
        EnrollmentSimulation simulation = null;
        try {
            for (int i = 0; i < runCount; i++) {
                simulation = new EnrollmentSimulation(quotas, studentCount, delay);
                EnrollmentSimulation current = simulation;
                SwingUtilities.invokeLater(() -> bars.simulation = current);
                simulation.run(synchronizedRun);
                if (!simulation.isConsistent()) {
                    broken++;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        EnrollmentSimulation last = simulation;
        int brokenCount = broken;
        SwingUtilities.invokeLater(() -> showResult(last, runCount, brokenCount, synchronizedRun));
    }

    private void showResult(EnrollmentSimulation simulation, int runCount, int broken, boolean synchronizedRun) {
        setRunning(false);
        String mode = synchronizedRun ? "Synchronized: " : "Not synchronized: ";
        if (runCount > 1) {
            result.setText(mode + broken + " of " + runCount + " runs broke the data");
        } else {
            result.setText(mode + (broken == 0 ? "the data is consistent" : "the data is broken"));
        }
        result.setForeground(broken == 0 ? Ui.GREEN.darker() : Ui.RED.darker());
        detail.setText((runCount > 1 ? "Last run: " : "") + simulation.countOverQuotaSections() + " sections over quota, "
                + simulation.countWrongCounts() + " wrong counts, " + simulation.getRejectedCount() + " students rejected, "
                + simulation.getErrorCount() + " errors");
    }

    private void setRunning(boolean running) {
        runButton.setEnabled(!running);
        repeatButton.setEnabled(!running);
        synchronizedBox.setEnabled(!running);
        if (running) {
            result.setText("Running...");
            result.setForeground(Ui.MUTED);
            detail.setText(" ");
            repaintTimer.start();
        } else {
            repaintTimer.stop();
            bars.repaint();
        }
    }

    private int[] readQuotas() {
        String[] parts = quotaField.getText().split(",");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Write 5 quotas separated by commas!");
        }
        int[] quotas = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            quotas[i] = parseNumber(parts[i], "Quota");
            if (quotas[i] <= 0) {
                throw new IllegalArgumentException("The quota must be positive!");
            }
        }
        return quotas;
    }

    private int readNumber(JTextField field, String name, int min, int max) {
        int value = parseNumber(field.getText(), name);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + "!");
        }
        return value;
    }

    @Override
    public void refresh() {
        // the last result stays on the page
    }

    // One bar for each section: the outline is the quota, the part above it is over-enrollment.
    private static class Bars extends JComponent {
        private EnrollmentSimulation simulation;

        private Bars() {
            setPreferredSize(new Dimension(600, 260));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (simulation == null) {
                return;
            }
            Graphics2D g2 = Ui.smooth(g);
            int count = simulation.getSections().size();
            int highest = 1;
            for (int i = 0; i < count; i++) {
                highest = Math.max(highest, Math.max(simulation.getSections().get(i).getQuota(), simulation.getAcceptedCount(i)));
            }
            int base = getHeight() - 62;
            double unit = (base - 16) / (double) highest;
            double step = getWidth() / (double) count;
            int width = (int) Math.min(110, step - 30);
            for (int i = 0; i < count; i++) {
                int quota = simulation.getSections().get(i).getQuota();
                int accepted = simulation.getAcceptedCount(i);
                int counter = simulation.getSections().get(i).getEnrolledCount();
                int x = (int) (step * (i + 0.5) - width / 2.0);
                int quotaHeight = (int) (quota * unit);
                int acceptedHeight = (int) (accepted * unit);
                boolean over = accepted > quota;

                g2.setColor(Ui.FIELD);
                g2.fillRoundRect(x, base - quotaHeight, width, quotaHeight, 16, 16);
                g2.setColor(over ? new Color(0xE88A86) : new Color(0x86C6A4));
                g2.fillRoundRect(x, base - acceptedHeight, width, acceptedHeight, 16, 16);
                g2.setColor(Ui.INK);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 5f}, 0f));
                g2.drawLine(x - 8, base - quotaHeight, x + width + 8, base - quotaHeight);

                center(g2, simulation.getSections().get(i).getSectionId(), x + width / 2, base + 18, Font.BOLD, Ui.INK);
                center(g2, "Enrolled " + accepted + " / quota " + quota, x + width / 2, base + 35, Font.PLAIN, over ? Ui.RED.darker() : Ui.MUTED);
                center(g2, "enrolledCount = " + counter, x + width / 2, base + 52, Font.PLAIN, counter != accepted ? Ui.RED.darker() : Ui.MUTED);
            }
            g2.dispose();
        }

        private void center(Graphics2D g, String text, int x, int y, int style, Color color) {
            g.setFont(Ui.font(style, 12));
            g.setColor(color);
            g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, y);
        }
    }
}
