package obs_project;

import java.util.ArrayList;

public class SectionManager {
    private final ArrayList<Section> sections;
    private final ArrayList<Semester> semesters;
    private final ArrayList<Course> courses;
    private final ArrayList<Classroom> classrooms;
    private final ArrayList<String> departments;

    public SectionManager() {
        this.sections = new ArrayList<>();
        this.semesters = new ArrayList<>();
        this.courses = new ArrayList<>();
        this.classrooms = new ArrayList<>();
        this.departments = new ArrayList<>();
    }

    public ArrayList<Section> getSections() {
        return sections;
    }

    public ArrayList<Semester> getSemesters() {
        return semesters;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the list of departments was added
    public ArrayList<Course> getCourses() {
        return courses;
    }

    public ArrayList<Classroom> getClassrooms() {
        return classrooms;
    }

    public ArrayList<String> getDepartments() {
        return departments;
    }

    public void createSection(String sectionId, Course sectionCourse, Academician instructor, int quota, Semester semester) {
        sections.add(new Section(sectionId,sectionCourse,instructor,quota,null,semester));
    }

    // AI: Claude Code (Opus 5.6) [written by the group, the AI fixed the room check] — reviewed by <name>, 23.12.2026 — no changes so far
    public boolean updateSection(String sectionId, Course sectionCourse, Academician instructor, int quota, Classroom sectionClassroom, Semester semester) {
        Section section = searchSection(sectionId);
        if(section != null) {
            // The classroom is checked first, so nothing changes if it is not suitable.
            Semester oldSemester = section.getSemester();
            section.setSemester(semester);
            if(!assignClassroom(section, sectionClassroom)) {
                section.setSemester(oldSemester);
                return false;
            }
            section.setSectionId(sectionId);
            section.setSectionCourse(sectionCourse);
            section.setInstructor(instructor);
            section.setQuota(quota);
            return true;
        }else {
            return false;
        }
    }

    public Section searchSection(String sectionId) {
        for(Section section : sections ) {
            if(section.getSectionId().equals(sectionId)) {
                return section;
            }
        }
        return null;
    }

    public boolean deleteSection(String sectionId) {
        Section section = searchSection(sectionId);
        if(section != null) {
            sections.remove(section);
            section.setInstructor(null); // AI: Claude Code (Opus 5.6) [also leaves the instructor's list] — reviewed by <name>, 23.12.2026 — no changes so far
            return true;
        }else {
            return false;
        }
    }

    // AI: Claude Code (Opus 5.6) [written by the group, fixed by the AI] — reviewed by <name>, 23.12.2026 — no changes so far
    public boolean isClassroomSuitable(Section section) {
        if(section.getSectionClassroom() == null) {
            return true;
        }
        for (Section other : sections) {
            if (other != section && other.getSectionClassroom() != null
                    && other.getSemester().getName().equals(section.getSemester().getName())
                    && other.getSectionClassroom().getRoomId().equals(section.getSectionClassroom().getRoomId())) {
                for (TimeSlot slot : section.getTimeSlots()) {
                    for (TimeSlot otherSlot : other.getTimeSlots()) {
                        if (TimetableConflictChecker.overlaps(slot, otherSlot)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    // AI: Claude Code (Opus 5.6) [written by the group, fixed by the AI] — reviewed by <name>, 23.12.2026 — no changes so far
    public boolean assignClassroom(Section section,Classroom classroom) {
        Classroom oldClassroom = section.getSectionClassroom();
        section.setSectionClassroom(classroom);
        if(isClassroomSuitable(section)) {
            return true;
        }
        section.setSectionClassroom(oldClassroom);
        return false;
    }
}
