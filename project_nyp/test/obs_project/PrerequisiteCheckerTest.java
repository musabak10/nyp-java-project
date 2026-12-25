package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class PrerequisiteCheckerTest {
    private final PrerequisiteChecker checker = new PrerequisiteChecker();

    @Test
    void studentWithThePrerequisite() {
        Course required = TestData.course("BLM1011", 4);
        Course course = TestData.course("BLM3021", 4);
        course.getPrerequisites().add(required);
        Student student = TestData.student("S1");
        student.getCompletedCourses().put(required, LetterGrade.FF);

        boolean result = checker.hasPassedPrerequisites(student, course);

        assertFalse(result);
    }

    @Test
    void studentWithoutThePrerequisite() {
        Course required = TestData.course("BLM1011", 4);
        Course course = TestData.course("BLM3021", 4);
        course.getPrerequisites().add(required);
        Student student = TestData.student("S1");

        boolean result = checker.hasPassedPrerequisites(student, course);

        assertFalse(result);
    }

    @Test
    void overTheCreditLimit() {
        Semester semester = TestData.openSemester("Fall");
        Student student = TestData.student("S1");
        int activeCredits = 23;
        int newCredits = 5;
        Section current = TestData.section("X-1", TestData.course("X", activeCredits), 30, semester);
        TestData.enrollmentManager().enroll(student, current);
        Section added = TestData.section("Y-1", TestData.course("Y", newCredits), 30, semester);

        boolean result = checker.isWithinCreditLimit(student, added);

        assertFalse(result);
    }

    @Test
    void creditLimitForHighGpa() {
        int limit = checker.calculateCreditLimit(3.0);

        assertEquals(28, limit);
    }

    @Test
    void repeatingAFailedCourse() {
        Course course = TestData.course("BLM1011", 4);
        Student student = TestData.student("S1");
        student.getCompletedCourses().put(course, LetterGrade.FF);
        Section section = TestData.section("BLM1011-1", course, 30, TestData.openSemester("Fall"));

        Enrollment enrollment = TestData.enrollmentManager().enroll(student, section);

        assertEquals(EnrollmentStatus.ACTIVE, enrollment.getStatus());
    }
}
