package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class TimetableConflictCheckerTest {
    private final TimetableConflictChecker checker = new TimetableConflictChecker();
    private final Semester semester = TestData.openSemester("Fall");
    private final Section first = TestData.section("A-1", TestData.course("A", 3), 30, semester);
    private final Section second = TestData.section("B-1", TestData.course("B", 3), 30, semester);

    @Test
    void oneHourOverlap() {
        TestData.addTime(first, Day.MON, "11:00", "15:30");
        TestData.addTime(second, Day.MON, "13:00", "14:00");

        boolean result = checker.hasConflict(first, second);

        assertTrue(result);
    }

    @Test
    void backToBackSections() {
        TestData.addTime(first, Day.MON, "10:00", "13:00");
        TestData.addTime(second, Day.MON, "13:00", "16:00");

        boolean result = checker.hasConflict(first, second);

        assertFalse(result);
    }

    @Test
    void classroomDoubleBooking() {
        SectionManager sectionManager = new SectionManager();
        sectionManager.getSections().add(first);
        sectionManager.getSections().add(second);
        TestData.addTime(first, Day.MON, "10:00", "13:00");
        TestData.addTime(second, Day.MON, "12:00", "13:00");
        Classroom room = new Classroom("D-101", 60, "EEF");

        boolean firstResult = sectionManager.assignClassroom(first, room);
        boolean secondResult = sectionManager.assignClassroom(second, room);

        assertTrue(firstResult);
        assertFalse(secondResult);

        assertEquals(null,second.getSectionClassroom());
    }
}
