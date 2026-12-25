package obs_project.gui;

import obs_project.Course;
import obs_project.Enrollment;
import obs_project.EnrollmentStatus;
import obs_project.GpaCalculator;
import obs_project.LetterGrade;
import obs_project.Person;
import obs_project.PrerequisiteChecker;
import obs_project.Section;
import obs_project.Student;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the grade box shows the grade of the selected student, current courses are listed too
// A student sees the own grades; an academician and the admin enter grades.
public class GradesPage extends Page {
    // One line of the student's list.
    private record GradeRow(Course course, String grade, String status) {
    }

    private final JLabel summary = Ui.label("", Font.BOLD, 13, Ui.INK);
    private final JComboBox<Section> sectionBox = Ui.comboBox(section -> section.getSectionId() + " " + section.getSectionCourse().getTitle());
    private final JComboBox<LetterGrade> gradeBox = Ui.comboBox(LetterGrade::name);
    private final SoftTable<GradeRow> courseTable = new SoftTable<>(new String[]{"Course", "Title", "Credits", "Grade", "Status"},
            new int[]{90, 260, 60, 60, 160}, row -> new Object[]{row.course().getCourseCode(), row.course().getTitle(), row.course().getCredits(), row.grade(), row.status()});
    private final SoftTable<Enrollment> studentTable = new SoftTable<>(new String[]{"Student id", "Name", "Year", "Grade", "Status"},
            new int[]{110, 230, 50, 90, 90}, enrollment -> new Object[]{enrollment.getStudent().getId(), fullName(enrollment.getStudent()),
            enrollment.getStudent().getYear(), enrollment.getGrade() == null ? "not entered" : enrollment.getGrade(),
            enrollment.getStatus() == EnrollmentStatus.ACTIVE ? "Active" : resultText(enrollment.getGrade())});
    private boolean refreshing;

    public GradesPage(AppContext app, Person user) {
        super(app, user, "Grades", user instanceof Student ? "Your completed and current courses" : "Grades are added to the transcript when the semester ends");
        if (student() != null) {
            header.add(Ui.row(summary), BorderLayout.SOUTH);
            add(courseTable);
            return;
        }
        for (LetterGrade grade : LetterGrade.values()) {
            gradeBox.addItem(grade);
        }
        gradeBox.setSelectedItem(null);
        sectionBox.addActionListener(e -> showStudents());
        // The box shows the grade of the selected student, so a wrong grade is not saved by mistake.
        studentTable.getTable().getSelectionModel().addListSelectionListener(e -> {
            Enrollment enrollment = studentTable.getSelected();
            gradeBox.setSelectedItem(enrollment == null ? null : enrollment.getGrade());
        });
        header.add(Ui.row(Ui.label("Section", Font.BOLD, 12, Ui.MUTED), sectionBox, summary), BorderLayout.SOUTH);
        add(studentTable);
        Ui.RoundButton save = Ui.primary("Save grade");
        save.addActionListener(e -> saveGrade());
        add(Ui.row(Ui.label("Grade of the selected student", Font.BOLD, 12, Ui.MUTED), gradeBox, save), BorderLayout.SOUTH);
    }

    private void saveGrade() {
        Enrollment enrollment = studentTable.requireSelected("Select a student first!");
        if (enrollment == null) {
            return;
        }
        LetterGrade grade = (LetterGrade) gradeBox.getSelectedItem();
        if (grade == null) {
            Toast.error(this, "Choose a grade first!");
            return;
        }
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            Toast.error(this, "The semester has ended, this grade cannot be changed!");
            return;
        }
        change(this, grade + " saved for " + fullName(enrollment.getStudent()), () -> {
            if (admin() != null) {
                admin().setGrade(enrollment.getStudent(), enrollment.getSection(), grade);
            } else {
                academician().setGrade(enrollment.getStudent(), enrollment.getSection(), grade);
            }
        });
    }

    @Override
    public void refresh() {
        if (student() != null) {
            showCourses();
            return;
        }
        refreshing = true;
        Object selected = sectionBox.getSelectedItem();
        sectionBox.removeAllItems();
        List<Section> sections = admin() != null ? app.getSectionManager().getSections() : academician().getSections();
        sections.forEach(sectionBox::addItem);
        if (selected != null) {
            sectionBox.setSelectedItem(selected);
        } else {
            for (Section section : sections) {
                if (!findStudents(section).isEmpty()) {
                    sectionBox.setSelectedItem(section); // the first section that has students
                    break;
                }
            }
        }
        refreshing = false;
        showStudents();
    }

    private void showCourses() {
        Map<Course, LetterGrade> grades = student().getCompletedCourses();
        double gpa = GpaCalculator.calculateGpa(grades);
        int credits = 0;
        List<GradeRow> rows = new ArrayList<>();
        for (Map.Entry<Course, LetterGrade> entry : grades.entrySet()) {
            credits += entry.getKey().getCredits();
            rows.add(new GradeRow(entry.getKey(), entry.getValue().name(), resultText(entry.getValue())));
        }
        rows.sort((first, second) -> first.course().getCourseCode().compareTo(second.course().getCourseCode()));
        // Current courses are listed first; their grades do not count in the GPA until the semester ends.
        int position = 0;
        for (Enrollment enrollment : student().getCurrentEnrollments()) {
            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                LetterGrade grade = enrollment.getGrade();
                rows.add(position++, new GradeRow(enrollment.getSection().getSectionCourse(), grade == null ? "-" : grade.name(),
                        grade == null ? "In progress" : "Entered, semester not ended"));
            }
        }
        summary.setText(String.format(Locale.US, "GPA %.2f     %d credits     Credit limit %d", gpa, credits, new PrerequisiteChecker().calculateCreditLimit(gpa)));
        courseTable.setItems(rows);
    }

    private void showStudents() {
        if (refreshing) {
            return;
        }
        Section section = (Section) sectionBox.getSelectedItem();
        List<Enrollment> found = findStudents(section);
        summary.setText(section == null ? "There are no sections" : found.isEmpty() ? "No students in this section" : found.size() + " students");
        studentTable.setItems(found);
    }

    private List<Enrollment> findStudents(Section section) {
        List<Enrollment> found = new ArrayList<>();
        for (Enrollment enrollment : app.getEnrollmentManager().getEnrollments()) {
            if (enrollment.getSection() == section
                    && (enrollment.getStatus() == EnrollmentStatus.ACTIVE || enrollment.getStatus() == EnrollmentStatus.COMPLETED)) {
                found.add(enrollment);
            }
        }
        return found;
    }
}
