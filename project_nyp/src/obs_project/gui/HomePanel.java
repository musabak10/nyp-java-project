package obs_project.gui;

import obs_project.Admin;
import obs_project.Person;
import obs_project.Student;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — locked pages were hidden completely
// The screen after login. The design is the same for every role, but the menu has only the pages the role can use.
public class HomePanel extends CampusPanel {
    private final Person user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final Map<String, Page> pages = new HashMap<>();
    private final Map<String, MenuButton> buttons = new HashMap<>();

    public HomePanel(AppContext app, Person user, Runnable onLogout) {
        super(true);
        this.user = user;
        setLayout(new BorderLayout(4, 0));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        boolean isAdmin = user instanceof Admin;
        boolean isStudent = user instanceof Student;
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        addPage("Course search", () -> new SectionsPage(app, user), true);
        addPage("My timetable", () -> new TimetablePage(app, user), !isAdmin);
        addPage("Grades", () -> new GradesPage(app, user), true);
        addPage("Students", () -> new PeoplePage(app, user, true), isAdmin);
        addPage("Academicians", () -> new PeoplePage(app, user, false), isAdmin);
        addPage("Courses and rooms", () -> new CataloguePage(app, user), isAdmin);
        addPage("Semesters", () -> new SemestersPage(app, user), isAdmin);
        addPage("Registration", () -> new RegistrationPage(app, user), !isStudent);
        addPage("Reports", () -> new ReportsPage(app, user), !isStudent);
        addPage("Thread simulation", () -> new SimulationPage(app, user), isAdmin);

        Ui.Card sidebar = new Ui.Card(36, 14);
        sidebar.setLayout(new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.add(profile(), BorderLayout.NORTH);
        sidebar.add(menu);
        Ui.RoundButton logout = Ui.secondary("Log out");
        logout.addActionListener(e -> onLogout.run());
        sidebar.add(logout, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);

        content.setOpaque(false);
        Ui.Card card = new Ui.Card(36, 20);
        card.setLayout(new BorderLayout());
        card.add(content);
        add(card);
        open("Course search");
    }

    private JPanel profile() {
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                int x = (getWidth() - 56) / 2;
                g2.setColor(Ui.NAVY);
                g2.fillOval(x, 0, 55, 55);
                g2.setColor(Color.WHITE);
                g2.setFont(Ui.font(Font.BOLD, 20));
                String initials = user.getName().substring(0, 1) + user.getSurname().substring(0, 1);
                g2.drawString(initials, x + 28 - g2.getFontMetrics().stringWidth(initials) / 2, 35);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(56, 60));
        JPanel profile = new JPanel(new BorderLayout(0, 2));
        profile.setOpaque(false);
        profile.add(avatar, BorderLayout.NORTH);
        javax.swing.JLabel name = Ui.label(Page.fullName(user), Font.BOLD, 15, Ui.INK);
        javax.swing.JLabel role = Ui.label(PeoplePage.role(user) + "  " + user.getId(), Font.PLAIN, 12, Ui.MUTED);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        role.setHorizontalAlignment(SwingConstants.CENTER);
        profile.add(name, BorderLayout.CENTER);
        profile.add(role, BorderLayout.SOUTH);
        return profile;
    }

    private void addPage(String name, Supplier<Page> creator, boolean allowed) {
        if (!allowed) {
            return;
        }
        MenuButton button = new MenuButton(name);
        button.addActionListener(e -> open(name));
        buttons.put(name, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(4));
        Page page = creator.get();
        pages.put(name, page);
        content.add(page, name);
    }

    public void open(String name) {
        for (Map.Entry<String, MenuButton> entry : buttons.entrySet()) {
            entry.getValue().setBackground(entry.getKey().equals(name) ? Ui.SELECTED : Color.WHITE);
        }
        Toast.clear(this);
        pages.get(name).refresh();
        cards.show(content, name);
    }

    private static class MenuButton extends Ui.RoundButton {
        private MenuButton(String text) {
            super(text, Color.WHITE, Ui.INK);
            setHorizontalAlignment(SwingConstants.LEFT);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(190, 40));
            setMinimumSize(new Dimension(100, 28)); // the menu shrinks on a small screen
        }
    }
}
