package obs_project;

import java.util.ArrayList;

// AI: Claude Code (Opus 5.6) [fields, constructor and getters/setters] — reviewed by <name>, 25.12.2026 — equals, hashCode and toString were removed
public class Course {
    private final String courseCode;
    private String title;
    private int credits;
    private final ArrayList<Course> prerequisites;
    private String department; // empty for a common course
    private int minYear; // 0 means that there is no year rule

    public Course(String courseCode, String title, int credits) {
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.prerequisites = new ArrayList<>();
        this.department = "";
        this.minYear = 0;
    }

    public String getCourseCode() {
        return courseCode;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // A common course is open to every department.
    public boolean isOpenTo(String otherDepartment) {
        return department.isEmpty() || department.equals(otherDepartment);
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 25.12.2026 — no changes so far
    public int getMinYear() {
        return minYear;
    }

    public void setMinYear(int minYear) {
        this.minYear = minYear;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public ArrayList<Course> getPrerequisites() {
        return prerequisites;
    }
}
