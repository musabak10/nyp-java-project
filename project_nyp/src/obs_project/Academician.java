package obs_project;

import java.util.ArrayList;

// AI: Claude Code (Opus 5.6) [class skeleton] — reviewed by <name>, 23.12.2026 — the list of sections was added by the group
public class Academician extends Person {
    private ArrayList<Section> sections;
    private String department; // empty until the admin chooses one

    public Academician(String id, String name, String surname, String password) {
        super(id, name, surname, password);
        this.sections = new ArrayList<Section>();
        this.department = "";
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — addSection was removed, only Section.setInstructor changes the list
    // Changed only by Section.setInstructor.
    public ArrayList<Section> getSections() {
        return sections;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the grade is kept in the enrollment instead of completedCourses
    public void setGrade(Student student, Section section, LetterGrade grade) {
        if (!sections.contains(section)) {
            throw new IllegalArgumentException("This section does not belong to the academician!");
        }
        Enrollment enrollment = student.findActiveEnrollment(section);
        if (enrollment == null) {
            throw new IllegalArgumentException("The student is not enrolled in this section!");
        }
        enrollment.setGrade(grade);
    }


}
