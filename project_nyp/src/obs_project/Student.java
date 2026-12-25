package obs_project;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// AI: Claude Code (Opus 5.6) [fields, constructor and getters/setters] — reviewed by <name>, 23.12.2026 — equals, hashCode and toString were removed, completedCourses was changed from a list to a Map
public class Student extends Person {
    private int year;
    private final Map<Course, LetterGrade> completedCourses;
    private final ArrayList<Enrollment> currentEnrollments;
    private final Transcript transcript;
    private String department; // empty until the admin chooses one

    public Student(String id, String name, String surname, String password, int year, Transcript transcript) {
        super(id, name, surname, password);
        this.year = year;
        this.completedCourses = new HashMap<>();
        this.currentEnrollments = new ArrayList<>();
        this.transcript = transcript;
        this.department = "";
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Map<Course, LetterGrade> getCompletedCourses() {
        return completedCourses;
    }

    public ArrayList<Enrollment> getCurrentEnrollments() {
        return currentEnrollments;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public Enrollment findActiveEnrollment(Section section) {
        for (Enrollment enrollment : currentEnrollments) {
            if (enrollment.getSection() == section && enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                return enrollment;
            }
        }
        return null;
    }

    public Transcript getTranscript() {
        return transcript;
    }

}
