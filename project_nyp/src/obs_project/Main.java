package obs_project;

import obs_project.gui.AppContext;
import obs_project.gui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the files are loaded at the start and the GUI is opened
public class Main {
    public static void main(String[] args) {
        LoginManager loginManager = new LoginManager();
        SectionManager sectionManager = new SectionManager();
        EnrollmentManager enrollmentManager = new EnrollmentManager(
                new PrerequisiteChecker(), new TimetableConflictChecker());

        FileManager fileManager = new FileManager("data", loginManager, sectionManager, enrollmentManager);
        // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
        try {
            fileManager.loadAll();
        } catch (IOException | RuntimeException e) {
            // The program stops here, otherwise it would write empty lists over the broken files.
            JOptionPane.showMessageDialog(null, "The data files could not be read: " + e.getMessage());
            return;
        }

        // The first admin is created here because there is no other admin to add it.
        if (!loginManager.getUsers().containsKey("admin")) {
            Admin admin = new Admin("admin", "1234", loginManager, sectionManager, enrollmentManager);
            loginManager.getUsers().put(admin.getId(), admin);
        }

        // Every change in the GUI is saved immediately, so nothing has to be saved at the end.
        AppContext app = new AppContext(loginManager, sectionManager, enrollmentManager, fileManager);
        SwingUtilities.invokeLater(() -> new MainFrame(app).setVisible(true));
    }
}
