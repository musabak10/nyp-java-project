package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class GpaCalculatorTest {
    @Test
    void mixedTranscript() {
        Map<Course, LetterGrade> grades = new HashMap<>();
        grades.put(TestData.course("A", 3), LetterGrade.CC);
        grades.put(TestData.course("B", 1), LetterGrade.AA);
        grades.put(TestData.course("C", 2), LetterGrade.BA);
        double gpa = GpaCalculator.calculateGpa(grades);

        assertEquals(2.833, gpa, 0.001);
    }

    @Test
    void emptyTranscript() {
        double gpa = GpaCalculator.calculateGpa(new HashMap<>());
        assertEquals(0.000, gpa, 0.001);
    }

    @Test
    void repeatedCourseCountsOnlyTheLatestGrade() {
        Course course = TestData.course("BLM1011", 4);
        Semester semester = TestData.openSemester("Fall");
        Student student = TestData.student("S1");
        student.getCompletedCourses().put(course, LetterGrade.CC);
        EnrollmentManager enrollmentManager = TestData.enrollmentManager();
        Enrollment enrollment = enrollmentManager.enroll(student, TestData.section("BLM1011-1", course, 30, semester));
        enrollment.setGrade(LetterGrade.BA);
        enrollmentManager.endSemester(semester);

        double gpa = GpaCalculator.calculateGpa(student.getCompletedCourses());

        assertEquals(3.500, gpa, 0.001);
    }
}
