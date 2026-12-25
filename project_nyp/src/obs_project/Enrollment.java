package obs_project;

import java.time.LocalDateTime;

// AI: Claude Code (Opus 5.6) [fields, constructor and getters/setters] — reviewed by <name>, 23.12.2026 — equals, hashCode and toString were removed
public class Enrollment {
    private final String enrollmentID;
    private final Student student;
    private final Section section;
    private final LocalDateTime dateOfEnrollment;
    private EnrollmentStatus status;
    private LetterGrade grade; // null until the grade is entered

    public Enrollment(String enrollmentID, Student student, Section section, LocalDateTime dateOfEnrollment, EnrollmentStatus status) {
        this.enrollmentID = enrollmentID;
        this.student = student;
        this.section = section;
        this.dateOfEnrollment = dateOfEnrollment;
        this.status = status;
    }

    public String getEnrollmentID() {
        return enrollmentID;
    }

    public Student getStudent() {
        return student;
    }

    public Section getSection() {
        return section;
    }

    public LocalDateTime getDateOfEnrollment() {
        return dateOfEnrollment;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public LetterGrade getGrade() {
        return grade;
    }

    public void setGrade(LetterGrade grade) {
        this.grade = grade;
    }
}
