package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class AdminTest {
    private final LoginManager loginManager = new LoginManager();
    private final SectionManager sectionManager = new SectionManager();
    private final EnrollmentManager enrollmentManager = TestData.enrollmentManager();
    private final Admin admin = new Admin("admin", "1234", loginManager, sectionManager, enrollmentManager);

    // AI: Claude Code (Opus 5.6) [example, the values of this test were chosen by the AI] — reviewed by <name>, 25.12.2026 — no changes so far
    @Test
    void adminOpensRegistration() {
        Semester semester = TestData.closedSemester("Spring");
        Section section = TestData.section("BLM2012-1", TestData.course("BLM2012", 4), 30, semester);
        Student student = TestData.student("S1");
        assertThrows(IllegalStateException.class, () -> enrollmentManager.enroll(student, section));

        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(5);
        admin.setRegistrationPeriod(semester, start, end);
        Enrollment enrollment = enrollmentManager.enroll(student, section);

        assertEquals(EnrollmentStatus.ACTIVE, enrollment.getStatus());
    }

    @Test
    void instructorChange() {
        Academician oldInstructor = new Academician("A1", "Name", "Surname", "password");
        Academician newInstructor = new Academician("A2", "Name", "Surname", "password");
        Section section = TestData.section("BLM2012-1", TestData.course("BLM2012", 4), 30, TestData.openSemester("Fall"));
        Student student = TestData.student("S1");
        Enrollment enrollment = enrollmentManager.enroll(student, section);
        section.setInstructor(oldInstructor);
        oldInstructor.setGrade(student, section, LetterGrade.CC);
        section.setInstructor(newInstructor);
        newInstructor.setGrade(student, section, LetterGrade.BA);
        assertThrows(IllegalArgumentException.class, () -> oldInstructor.setGrade(student, section, LetterGrade.DD));
        assertEquals(LetterGrade.BA,enrollment.getGrade() );

    }
}
