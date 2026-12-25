package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class SectionManagerTest {
    private final SectionManager sectionManager = new SectionManager();

    @Test
    void createAndSearchSection() {
        int quota = 1;
        sectionManager.createSection("G1", TestData.course("BLM2012", 4), null, quota, TestData.openSemester("Fall"));

        Section found = sectionManager.searchSection("G1");
        Section missing = sectionManager.searchSection("G9");

        assertNull(missing);
        assertEquals(quota, found.getQuota());
    }
}
