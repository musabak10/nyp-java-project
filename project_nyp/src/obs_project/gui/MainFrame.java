package obs_project.gui;

import obs_project.Person;

import javax.swing.JComponent;
import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the window is never larger than the screen
// The only window of the program. It shows the login screen or the home screen.
public class MainFrame extends JFrame {
    private final AppContext app;

    public MainFrame(AppContext app) {
        super("YTÜ Course Registration");
        this.app = app;
        setDefaultCloseOperation(EXIT_ON_CLOSE); // every change is already saved
        setIconImage(UniversityLogo.image(64));
        // Never larger than the screen, otherwise the buttons at the bottom cannot be seen.
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(960, screen.width), Math.min(600, screen.height)));
        setSize(Math.min(1280, screen.width), Math.min(780, screen.height));
        setLocationRelativeTo(null);
        showLogin();
    }

    private void showLogin() {
        LoginPanel login = new LoginPanel(app.getLoginManager(), this::showHome);
        showScreen(login);
        login.clear();
    }

    private void showHome(Person user) {
        showScreen(new HomePanel(app, user, this::showLogin));
    }

    private void showScreen(JComponent screen) {
        Toast.clear(getContentPane());
        setContentPane(screen);
        revalidate();
        repaint();
    }
}
