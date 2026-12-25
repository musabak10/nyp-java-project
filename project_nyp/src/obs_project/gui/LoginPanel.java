package obs_project.gui;

import obs_project.LoginManager;
import obs_project.Person;

import javax.security.auth.login.LoginException;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the user icon was replaced with the university logo, orange was changed to navy
public class LoginPanel extends CampusPanel {
    private static final int CARD_WIDTH = 316;
    private static final int CARD_HEIGHT = 366;
    private static final int LOGO_SIZE = 104;

    private final LoginManager loginManager;
    private final Consumer<Person> onLogin;
    private final Ui.Card card;
    private final JComponent logo;
    private final JTextField idField;
    private final JPasswordField passwordField;
    private final JLabel brand;
    private final JLabel heading;
    private final JLabel subtitle;

    public LoginPanel(LoginManager loginManager, Consumer<Person> onLogin) {
        super(false);
        this.loginManager = loginManager;
        this.onLogin = onLogin;
        setLayout(null);

        logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                UniversityLogo.paint(g2, getWidth());
                g2.dispose();
            }
        };
        idField = Ui.textField(10);
        passwordField = Ui.passwordField(10);
        Ui.styleField(idField, 44);
        Ui.styleField(passwordField, 44);

        Ui.RoundButton loginButton = Ui.primary("LOGIN");
        loginButton.setPreferredSize(new Dimension(100, 40));
        loginButton.addActionListener(e -> login());
        idField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> login());

        card = new Ui.Card(44, 0);
        card.setLayout(null);
        JLabel title = Ui.label("Welcome", Font.BOLD, 20, Ui.INK);
        title.setHorizontalAlignment(JLabel.CENTER);
        JLabel hint = Ui.label("Sign in with your university id", Font.PLAIN, 12, Ui.MUTED);
        hint.setHorizontalAlignment(JLabel.CENTER);
        place(card, title, 20, 58, 276, 28);
        place(card, hint, 20, 86, 276, 20);
        JLabel userIcon = icon(true);
        JLabel lockIcon = icon(false);
        place(card, userIcon, 56, 132, 20, 20);
        place(card, idField, 44, 122, 228, 40);
        place(card, lockIcon, 56, 186, 20, 20);
        place(card, passwordField, 44, 176, 228, 40);
        place(card, loginButton, 44, 234, 228, 40);
        JLabel help = Ui.label("<html><center>Your account is created by the admin.</center></html>", Font.PLAIN, 11.5f, Ui.MUTED);
        help.setHorizontalAlignment(JLabel.CENTER);
        place(card, help, 30, 290, 256, 34);
        idField.setToolTipText("Student or staff id");
        passwordField.setToolTipText("Password");

        brand = Ui.label("YTÜ DAVUTPAŞA", Font.BOLD, 14, Ui.INK);
        heading = Ui.label("<html>Course<br>registration</html>", Font.BOLD, 46, Ui.INK);
        subtitle = Ui.label("<html>Choose your sections, follow your timetable<br>and see your grades in one place.</html>", Font.PLAIN, 14, new Color(0x3C4257));
        add(logo);
        add(card);
        add(brand);
        add(heading);
        add(subtitle);
    }

    private void place(JComponent parent, JComponent child, int x, int y, int width, int height) {
        child.setBounds(x, y, width, height);
        parent.add(child);
    }

    private void login() {
        try {
            Person person = loginManager.login(idField.getText().trim(), new String(passwordField.getPassword()));
            clear();
            onLogin.accept(person);
        } catch (LoginException e) {
            Toast.error(this, e.getMessage());
            passwordField.selectAll();
            passwordField.requestFocusInWindow();
        }
    }

    public void clear() {
        idField.setText("");
        passwordField.setText("");
        idField.requestFocusInWindow();
    }

    @Override
    public void doLayout() {
        int x = (int) (getWidth() * 0.18);
        int y = (getHeight() - CARD_HEIGHT) / 2 + 16;
        card.setBounds(x, y, CARD_WIDTH, CARD_HEIGHT);
        logo.setBounds(x + CARD_WIDTH / 2 - LOGO_SIZE / 2, y - 50, LOGO_SIZE, LOGO_SIZE);
        brand.setBounds((int) (getWidth() * 0.18) + 8, (int) (getHeight() * 0.135), 300, 24);
        int textX = (int) (getWidth() * 0.615);
        heading.setBounds(textX, (int) (getHeight() * 0.15), 420, 124);
        subtitle.setBounds(textX + 3, (int) (getHeight() * 0.15) + 126, 420, 42);
    }

    // The white rounded frame around the page; its lower part fades out.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Ui.smooth(g);
        int x = (int) (getWidth() * 0.095);
        int y = (int) (getHeight() * 0.085);
        g2.setPaint(new java.awt.GradientPaint(0, getHeight() * 0.35f, Color.WHITE, 0, getHeight() * 0.62f, new Color(255, 255, 255, 0)));
        g2.setStroke(new BasicStroke(7f));
        g2.draw(new RoundRectangle2D.Double(x, y, getWidth() - 2 * x, getHeight(), 90, 90));
        g2.dispose();
    }

    private JLabel icon(boolean user) {
        return new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                if (user) {
                    paintUser(g2, 10, 10, 18);
                } else {
                    paintLock(g2, 3, 1, 14, Ui.INK);
                }
                g2.dispose();
            }
        };
    }

    private static void paintUser(Graphics2D g, double x, double y, double size) {
        g.setColor(Ui.INK);
        g.fill(new Ellipse2D.Double(x - size * 0.24, y - size * 0.5, size * 0.48, size * 0.48));
        g.fill(new Arc2D.Double(x - size * 0.46, y + size * 0.04, size * 0.92, size * 0.92, 0, 180, Arc2D.PIE));
    }

    public static void paintLock(Graphics2D g, double x, double y, double size, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke((float) (size * 0.14)));
        g.draw(new Arc2D.Double(x + size * 0.22, y, size * 0.56, size * 0.8, 0, 180, Arc2D.OPEN));
        g.fill(new RoundRectangle2D.Double(x, y + size * 0.42, size, size * 0.8, size * 0.25, size * 0.25));
    }
}
