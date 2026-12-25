package obs_project;

import java.time.LocalDateTime;
import java.time.LocalTime;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Creates the objects that the tests need, so every test stays short.
class TestData {
    static Student student(String id) {
        return new Student(id, "Name", "Surname", "password", 1, new Transcript());
    }

    static Course course(String code, int credits) {
        return new Course(code, "Title of " + code, credits);
    }

    // Registration started yesterday and ends tomorrow.
    static Semester openSemester(String name) {
        return new Semester(name, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
    }

    // Registration ended yesterday.
    static Semester closedSemester(String name) {
        return new Semester(name, LocalDateTime.now().minusDays(5), LocalDateTime.now().minusDays(1));
    }

    static Section section(String id, Course course, int quota, Semester semester) {
        return new Section(id, course, null, quota, null, semester);
    }

    static void addTime(Section section, Day day, String start, String end) {
        section.getTimeSlots().add(new TimeSlot(day, LocalTime.parse(start), LocalTime.parse(end)));
    }

    static EnrollmentManager enrollmentManager() {
        return new EnrollmentManager(new PrerequisiteChecker(), new TimetableConflictChecker());
    }
}
