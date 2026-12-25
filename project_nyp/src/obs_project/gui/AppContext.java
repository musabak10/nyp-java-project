package obs_project.gui;

import obs_project.EnrollmentManager;
import obs_project.FileManager;
import obs_project.LoginManager;
import obs_project.ReportGenerator;
import obs_project.SectionManager;

import java.awt.Component;
import java.io.IOException;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// The managers that every screen uses. Every change goes through execute, so it is always saved.
public class AppContext {
    private final LoginManager loginManager;
    private final SectionManager sectionManager;
    private final EnrollmentManager enrollmentManager;
    private final FileManager fileManager;
    private final ReportGenerator reportGenerator; // only one, because the report queue is inside it

    public AppContext(LoginManager loginManager, SectionManager sectionManager, EnrollmentManager enrollmentManager, FileManager fileManager) {
        this.loginManager = loginManager;
        this.sectionManager = sectionManager;
        this.enrollmentManager = enrollmentManager;
        this.fileManager = fileManager;
        this.reportGenerator = new ReportGenerator();
    }

    public LoginManager getLoginManager() {
        return loginManager;
    }

    public SectionManager getSectionManager() {
        return sectionManager;
    }

    public EnrollmentManager getEnrollmentManager() {
        return enrollmentManager;
    }

    public ReportGenerator getReportGenerator() {
        return reportGenerator;
    }

    // Runs the action and writes the files. If the action breaks a rule, a red message is shown,
    // nothing is saved and false is returned.
    public boolean execute(Component source, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Toast.error(source, e.getMessage());
            return false;
        } catch (RuntimeException e) {
            e.printStackTrace();
            Toast.error(source, "Unexpected error: " + e);
            return false;
        }
        try {
            fileManager.saveAll();
        } catch (IOException e) {
            Toast.error(source, "The change is made but could not be saved to the files: " + e.getMessage());
            return false;
        }
        return true;
    }
}
