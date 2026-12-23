package obs_project;

import java.util.ArrayList;

public class Academician extends Person {
    private ArrayList<Section> sections;
    private String department; // empty until the admin chooses one

    public Academician(String id, String name, String surname, String password) {
        super(id, name, surname, password);
        this.sections = new ArrayList<Section>();
        this.department = "";
    }

    // AI: Claude Code (Opus 5.6)
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // AI: Claude Code (Opus 5.6)
    // Changed only by Section.setInstructor.
    public ArrayList<Section> getSections() {
        return sections;
    }

    // AI: Claude Code (Opus 5.6)
    // The grade is kept in the enrollment and moved to completedCourses when the semester ends.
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
