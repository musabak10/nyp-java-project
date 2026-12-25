package obs_project.gui;

import obs_project.Admin;
import obs_project.Enrollment;
import obs_project.EnrollmentStatus;
import obs_project.Person;
import obs_project.PrerequisiteChecker;
import obs_project.Section;
import obs_project.Semester;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// The registered students. The admin sees everybody and sets the registration times here,
// an academician sees only the students of the own sections.
public class RegistrationPage extends Page {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final int DEFAULT_OPEN_DAYS = 7;

    private final PrerequisiteChecker checker = new PrerequisiteChecker();
    private final SoftTable<Semester> periodTable = new SoftTable<>(new String[]{"Semester", "Registration start", "Registration end", "Registration"},
            new int[]{180, 160, 160, 110}, semester -> new Object[]{semester.getName(), dateText(semester, semester.getRegistrationStart()),
            dateText(semester, semester.getRegistrationEnd()), checker.isRegistrationOpen(semester) ? "Open" : "Closed"});
    private final SoftTable<Enrollment> studentTable = new SoftTable<>(new String[]{"Student id", "Name", "Section", "Course", "Semester", "Registered at", "Status"},
            new int[]{85, 140, 90, 180, 110, 125, 90}, enrollment -> new Object[]{enrollment.getStudent().getId(), fullName(enrollment.getStudent()),
            enrollment.getSection().getSectionId(), enrollment.getSection().getSectionCourse().getCourseCode() + " " + enrollment.getSection().getSectionCourse().getTitle(),
            enrollment.getSection().getSemester().getName(), FORMAT.format(enrollment.getDateOfEnrollment()), statusText(enrollment)});
    private final JTextField searchField = Ui.textField(14);
    private final JComboBox<Semester> semesterBox = Ui.comboBox(Semester::getName, "All");
    private final JLabel countLabel = Ui.label("", Font.BOLD, 13, Ui.INK);
    private boolean refreshing;

    public RegistrationPage(AppContext app, Person user) {
        super(app, user, "Registration", user instanceof Admin ? "Registration times and the registered students" : "Students who registered for your sections");
        JPanel students = new JPanel(new BorderLayout(0, 6));
        students.setOpaque(false);
        students.add(Ui.row(text("Student, section or course"), searchField, text("Semester"), semesterBox, countLabel), BorderLayout.NORTH);
        students.add(studentTable);
        add(students);
        semesterBox.addActionListener(e -> filter());
        onTextChange(searchField, this::filter);

        if (admin() != null) {
            Ui.RoundButton times = Ui.primary("Set registration time");
            Ui.RoundButton open = Ui.secondary("Open now");
            Ui.RoundButton close = Ui.secondary("Close now");
            times.addActionListener(e -> withSemester(this::openForm));
            open.addActionListener(e -> withSemester(this::openRegistration));
            close.addActionListener(e -> withSemester(this::closeRegistration));
            JPanel periods = new JPanel(new BorderLayout(0, 4));
            periods.setOpaque(false);
            periodTable.setPreferredSize(new Dimension(400, 150));
            periods.add(periodTable);
            periods.add(Ui.row(times, open, close), BorderLayout.SOUTH);
            header.add(periods, BorderLayout.SOUTH);
        }
    }

    private JLabel text(String text) {
        return Ui.label(text, Font.BOLD, 12, Ui.MUTED);
    }

    // A new semester has the same start and end, which means that the admin has not set the time yet.
    private static boolean isSet(Semester semester) {
        return semester.getRegistrationStart().isBefore(semester.getRegistrationEnd());
    }

    private static String dateText(Semester semester, LocalDateTime date) {
        return isSet(semester) ? FORMAT.format(date) : "not set";
    }

    // Shown to the students on the course page.
    static String registrationText(Semester semester) {
        LocalDateTime now = LocalDateTime.now();
        if (!isSet(semester)) {
            return "Registration time is not announced yet";
        }
        if (now.isBefore(semester.getRegistrationStart())) {
            return "Registration opens at " + FORMAT.format(semester.getRegistrationStart());
        }
        return (now.isAfter(semester.getRegistrationEnd()) ? "Registration closed at " : "Registration is open until ") + FORMAT.format(semester.getRegistrationEnd());
    }

    private static String statusText(Enrollment enrollment) {
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            return resultText(enrollment.getGrade());
        }
        return enrollment.getStatus() == EnrollmentStatus.ACTIVE ? "Enrolled" : "Waiting";
    }

    private void withSemester(Consumer<Semester> action) {
        Semester semester = periodTable.requireSelected("Select a semester first!");
        if (semester != null) {
            action.accept(semester);
        }
    }

    private void openRegistration(Semester semester) {
        if (checker.isRegistrationOpen(semester)) {
            Toast.error(this, "Registration is already open!");
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = semester.getRegistrationEnd().isAfter(now) ? semester.getRegistrationEnd() : now.plusDays(DEFAULT_OPEN_DAYS);
        change(this, "Registration is open until " + FORMAT.format(end), () -> admin().setRegistrationPeriod(semester, now, end));
    }

    private void closeRegistration(Semester semester) {
        if (!checker.isRegistrationOpen(semester)) {
            Toast.error(this, "Registration is not open!");
            return;
        }
        change(this, "Registration is closed", () -> admin().setRegistrationPeriod(semester, semester.getRegistrationStart(), LocalDateTime.now()));
    }

    private void openForm(Semester semester) {
        FormDialog dialog = new FormDialog(this, "Registration time of " + semester.getName());
        JTextField startField = Ui.textField(20);
        JTextField endField = Ui.textField(20);
        LocalDateTime now = LocalDateTime.now();
        startField.setText(FORMAT.format(isSet(semester) ? semester.getRegistrationStart() : now));
        endField.setText(FORMAT.format(isSet(semester) ? semester.getRegistrationEnd() : now.plusDays(DEFAULT_OPEN_DAYS)));
        dialog.addRow("Start (dd.mm.yyyy hh:mm)", startField);
        dialog.addRow("End (dd.mm.yyyy hh:mm)", endField);
        dialog.open("Save", () -> change(dialog, "Registration time saved",
                () -> admin().setRegistrationPeriod(semester, parseDate(startField.getText()), parseDate(endField.getText()))));
    }

    private LocalDateTime parseDate(String text) {
        try {
            return LocalDateTime.parse(text.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Write the date like 27.12.2026 09:00!");
        }
    }

    @Override
    public void refresh() {
        List<Semester> semesters = app.getSectionManager().getSemesters();
        periodTable.setItems(semesters);
        refreshing = true;
        Object selected = semesterBox.getSelectedItem();
        semesterBox.removeAllItems();
        semesterBox.addItem(null);
        semesters.forEach(semesterBox::addItem);
        semesterBox.setSelectedItem(selected);
        refreshing = false;
        filter();
    }

    private void filter() {
        if (refreshing) {
            return;
        }
        String search = searchText(searchField.getText().trim());
        List<Enrollment> found = new ArrayList<>();
        for (Enrollment enrollment : app.getEnrollmentManager().getEnrollments()) {
            Section section = enrollment.getSection();
            String text = enrollment.getStudent().getId() + " " + fullName(enrollment.getStudent()) + " " + section.getSectionId()
                    + " " + section.getSectionCourse().getCourseCode() + " " + section.getSectionCourse().getTitle();
            if (enrollment.getStatus() != EnrollmentStatus.DROPPED
                    && (admin() != null || section.getInstructor() == academician())
                    && (semesterBox.getSelectedItem() == null || section.getSemester() == semesterBox.getSelectedItem())
                    && searchText(text).contains(search)) {
                found.add(enrollment);
            }
        }
        found.sort((first, second) -> second.getDateOfEnrollment().compareTo(first.getDateOfEnrollment())); // the newest first
        countLabel.setText(found.size() + (found.size() == 1 ? " registration" : " registrations"));
        studentTable.setItems(found);
    }
}
