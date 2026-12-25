package obs_project;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [the group noticed that the second report was ignored, the AI wrote this test] — reviewed by <name>, 25.12.2026 — no changes so far
class ReportGeneratorTest {
    @Test
    void secondReportRequestWaitsInTheQueue() throws InterruptedException {
        Semester semester = TestData.openSemester("Fall");
        ArrayList<Section> firstList = new ArrayList<>();
        firstList.add(TestData.section("FIRST-1", TestData.course("FIRST", 3), 30, semester));
        ArrayList<Section> secondList = new ArrayList<>();
        secondList.add(TestData.section("SECOND-1", TestData.course("SECOND", 3), 30, semester));
        BlockingQueue<String> results = new LinkedBlockingQueue<>(); // the report thread puts the results here
        ReportGenerator reportGenerator = new ReportGenerator();

        reportGenerator.start(firstList, results::add);
        reportGenerator.start(secondList, results::add);

        // Waits at most 5 seconds for each report; the value is null if it does not arrive.
        String firstResult = results.poll(5, TimeUnit.SECONDS);
        String secondResult = results.poll(5, TimeUnit.SECONDS);

        assertNotNull(firstResult);
        assertNotNull(secondResult);
        assertTrue(firstResult.contains("FIRST-1"));
        assertTrue(secondResult.contains("SECOND-1"));
    }
}
