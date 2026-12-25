package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class EnrollmentManagerTest {
    private final EnrollmentManager enrollmentManager = TestData.enrollmentManager();
    private final Semester semester = TestData.openSemester("Fall");
    private final Course course = TestData.course("BLM2012", 4);
    private final Student first = TestData.student("S1");
    private final Student second = TestData.student("S2");
    private final Student third = TestData.student("S3");

    @Test
    void fullSection() {
        Section section = TestData.section("BLM2012-1", course, 2, semester);
        enrollmentManager.enroll(first, section);
        enrollmentManager.enroll(second, section);

        assertThrows(IllegalStateException.class, () -> enrollmentManager.enroll(third, section));
        assertEquals(2, section.getEnrolledCount());
    }

    @Test
    void nonExistentSection() {
        assertThrows(IllegalArgumentException.class, () -> enrollmentManager.enroll(first, null));
    }

    @Test
    void countDecreasesAfterDrop() {
        Section section = TestData.section("BLM2012-1", course, 30, semester);
        Enrollment enrollment = enrollmentManager.enroll(first, section);
        assertEquals(1, section.getEnrolledCount());

        enrollmentManager.drop(enrollment);

        assertEquals(0, section.getEnrolledCount());
    }

    @Test
    void waitlistPromotion() {
        Section section = TestData.section("BLM2012-1", course, 1, semester);
        Enrollment enrolled = enrollmentManager.enroll(first, section);
        Enrollment waiting = enrollmentManager.joinWaitlist(second, section);

        enrollmentManager.drop(enrolled);
        assertEquals(1, section.getEnrolledCount());
        assertEquals(EnrollmentStatus.ACTIVE,waiting.getStatus());
    }

    @Test
    void otherDepartmentsCourse() {
        first.setDepartment("Bilgisayar Mühendisliği");
        course.setDepartment("Elektrik Mühendisliği");
        Section section = TestData.section("BLM2012-1", course, 30, semester);

        assertThrows(IllegalStateException.class, () -> enrollmentManager.enroll(first, section));
    }

    @Test
    void coursesMoveAtSemesterEnd() {
        Section section = TestData.section("BLM2012-1", course, 30, semester);
        Enrollment enrollment = enrollmentManager.enroll(first, section);
        enrollment.setGrade(LetterGrade.AA);

        enrollmentManager.endSemester(semester);

        assertEquals(LetterGrade.AA,first.getCompletedCourses().get(course));
        assertTrue(first.getCurrentEnrollments().isEmpty());
    }
}
