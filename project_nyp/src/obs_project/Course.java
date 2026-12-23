package obs_project;

import java.util.ArrayList;

public class Course {
    private final String courseCode;
    private String title;
    private int credits;
    private final ArrayList<Course> prerequisites;
    private String department; // empty for a common course

    public Course(String courseCode, String title, int credits) {
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.prerequisites = new ArrayList<>();
        this.department = "";
    }

    public String getCourseCode() {
        return courseCode;
    }

    // AI: Claude Code (Opus 5.6)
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
