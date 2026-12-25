package obs_project;

import java.util.ArrayList;

// AI: Claude Code (Opus 5.6) [fields, constructor and getters/setters] — reviewed by <name>, 23.12.2026 — equals, hashCode and toString were removed, instructorName was replaced with an Academician
public class Section {
    private String sectionId;
    private Course sectionCourse;
    private Academician instructor; // may be null
    private int quota;
    private int enrolledCount;

    public void setTimeSlots(ArrayList<TimeSlot> timeSlots) {
        this.timeSlots = timeSlots;
    }

    private ArrayList<TimeSlot> timeSlots;
    private Classroom sectionClassroom;
    private Semester semester;

    public Section(String sectionId, Course sectionCourse, Academician instructor, int quota, Classroom sectionClassroom, Semester semester) {
        this.sectionId = sectionId;
        this.sectionCourse = sectionCourse;
        this.quota = quota;
        this.enrolledCount = 0;
        this.timeSlots = new ArrayList<>();
        this.sectionClassroom = sectionClassroom;
        this.semester = semester;
        setInstructor(instructor);
    }

    public void setSectionId(String sectionId) {
        this.sectionId = sectionId;
    }

    public String getSectionId() {
        return sectionId;
    }

    public Course getSectionCourse() {
        return sectionCourse;
    }

    public void setSectionCourse(Course sectionCourse) {
        this.sectionCourse = sectionCourse;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public Academician getInstructor() {
        return instructor;
    }

    // Also updates the section lists of the old and the new instructor, so both sides always match.
    public void setInstructor(Academician instructor) {
        if (this.instructor != null) {
            this.instructor.getSections().remove(this);
        }
        this.instructor = instructor;
        if (instructor != null) {
            instructor.getSections().add(this);
        }
    }

    public int getQuota() {
        return quota;
    }

    public void setQuota(int quota) {
        this.quota = quota;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    public ArrayList<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public Classroom getSectionClassroom() {
        return sectionClassroom;
    }

    public void setSectionClassroom(Classroom sectionClassroom) {
        this.sectionClassroom = sectionClassroom;
    }

    public Semester getSemester() {
        return semester;
    }

    public void setSemester(Semester semester) {
        this.semester = semester;
    }
}
