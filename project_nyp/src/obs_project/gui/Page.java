package obs_project.gui;

import obs_project.Academician;
import obs_project.Admin;
import obs_project.Course;
import obs_project.LetterGrade;
import obs_project.Person;
import obs_project.Section;
import obs_project.Student;
import obs_project.TimeSlot;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Font;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — department and course result texts were added
// One page of the main screen. The same page is used by several roles, but it shows only the actions of the role.
public abstract class Page extends JPanel {
    protected final AppContext app;
    protected final Person user;
    protected final JPanel header;

    protected Page(AppContext app, Person user, String title, String subtitle) {
        super(new BorderLayout(0, 12));
        this.app = app;
        this.user = user;
        setOpaque(false);
        header = new JPanel(new BorderLayout(0, 2));
        header.setOpaque(false);
        header.add(Ui.label(title, Font.BOLD, 24, Ui.INK), BorderLayout.NORTH);
        header.add(Ui.label(subtitle, Font.PLAIN, 13, Ui.MUTED), BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);
    }

    // Reads the current data again. Called when the page opens and after every change.
    public abstract void refresh();

    protected boolean change(java.awt.Component source, String successMessage, Runnable action) {
        boolean done = app.execute(source, action);
        refresh();
        if (done) {
            Toast.success(this, successMessage);
        }
        return done;
    }

    protected Admin admin() {
        return user instanceof Admin admin ? admin : null;
    }

    protected Student student() {
        return user instanceof Student student ? student : null;
    }

    protected Academician academician() {
        return user instanceof Academician academician ? academician : null;
    }

    protected static String fullName(Person person) {
        return person == null ? "-" : person.getName() + " " + person.getSurname();
    }

    protected static String timeText(Section section) {
        ArrayList<String> texts = new ArrayList<>();
        for (TimeSlot slot : section.getTimeSlots()) {
            texts.add(slot.getDay() + " " + slot.getStartHour() + "-" + slot.getEndHour());
        }
        return texts.isEmpty() ? "-" : String.join(", ", texts);
    }

    protected static String departmentOf(Person person) {
        if (person instanceof Student student) {
            return student.getDepartment();
        }
        return person instanceof Academician academician ? academician.getDepartment() : "";
    }

    protected static String departmentText(Course course) {
        return course.getDepartment().isEmpty() ? "Common" : course.getDepartment();
    }

    // The result of a finished course with its letter grade, for example Passed (BB).
    protected static String resultText(LetterGrade grade) {
        boolean passed = grade.getCoefficient() >= LetterGrade.DD.getCoefficient();
        return (passed ? "Passed" : "Failed") + " (" + grade + ")";
    }

    // Lower case without Turkish marks, so "isik" and "IŞIK" both find Işık.
    protected static String searchText(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('ı', 'i').toLowerCase(Locale.ROOT);
    }

    // Calls the action after every change of the text.
    protected static void onTextChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    protected static int parseNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number!");
        }
    }
}
