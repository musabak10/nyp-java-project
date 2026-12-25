package obs_project.gui;

import obs_project.Person;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Scenario 2: the report is prepared on the ReportGenerator thread, so the window never freezes.
public class ReportsPage extends Page {
    private final JTextArea reportArea = new JTextArea();
    private final JLabel status = Ui.label("No report yet", Font.BOLD, 13, Ui.MUTED);
    private int waiting; // requested but not finished, used only on the GUI thread
    private int finished;

    public ReportsPage(AppContext app, Person user) {
        super(app, user, "Reports", "Occupancy of sections, classrooms and instructors, with classroom conflicts");
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        reportArea.setForeground(Ui.INK);
        reportArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(reportArea);
        SoftTable.soften(scroll);
        add(scroll);
        Ui.RoundButton start = Ui.primary("Start report");
        start.addActionListener(e -> startReport());
        add(Ui.row(start, status), BorderLayout.SOUTH);
    }

    private void startReport() {
        waiting++;
        showWaiting();
        app.getReportGenerator().start(app.getSectionManager().getSections(), result -> SwingUtilities.invokeLater(() -> {
            waiting--;
            finished++;
            reportArea.setText(result.isEmpty() ? "There are no sections." : result);
            reportArea.setCaretPosition(0);
            if (waiting > 0) {
                showWaiting();
            } else {
                status.setText("Report " + finished + " is ready");
            }
        }));
    }

    private void showWaiting() {
        status.setText("Preparing report..." + (waiting > 1 ? " (" + (waiting - 1) + " more in the queue)" : ""));
    }

    @Override
    public void refresh() {
        // a report is prepared only when the button is pressed
    }
}
