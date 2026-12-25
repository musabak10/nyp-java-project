package obs_project;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the second report waits in a queue instead of being ignored
public class ReportGenerator {
    // A classroom is open 5 days a week, 09:00 - 18:00.
    private static final int WEEKLY_OPEN_MINUTES = 5 * 9 * 60;

    // A single thread prepares the reports one by one, in the order they were requested.
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "ReportGenerator");
        thread.setDaemon(true); // a waiting report thread does not keep the program open
        return thread;
    });

    // If a report is already being prepared, the new request waits in the queue.
    // onFinished runs on the report thread, so the GUI must use SwingUtilities.invokeLater in it.
    public void start(ArrayList<Section> sections, Consumer<String> onFinished) {
        // Copied at the time of the request, so adding or deleting a section does not break the report.
        List<Section> copy = new ArrayList<>(sections);
        executor.execute(() -> {
            String result;
            try {
                result = createReport(copy);
            } catch (RuntimeException e) {
                result = "The report could not be prepared: " + e.getMessage();
            }
            onFinished.accept(result);
        });
    }

    // Every semester is reported separately, because the same classroom is used again in each semester.
    public String createReport(List<Section> sections) {
        Map<String, List<Section>> sectionsBySemester = new LinkedHashMap<>();
        for (Section section : sections) {
            String semesterName = section.getSemester() == null ? "No semester" : section.getSemester().getName();
            sectionsBySemester.computeIfAbsent(semesterName, name -> new ArrayList<>()).add(section);
        }

        StringBuilder report = new StringBuilder();
        for (Map.Entry<String, List<Section>> entry : sectionsBySemester.entrySet()) {
            report.append("=== ").append(entry.getKey()).append(" ===\n");
            addSectionReport(report, entry.getValue());
            addClassroomReport(report, entry.getValue());
            addInstructorReport(report, entry.getValue());
            addConflictReport(report, entry.getValue());
            report.append("\n");
        }
        return report.toString();
    }

    private void addSectionReport(StringBuilder report, List<Section> sections) {
        report.append("Sections:\n");
        for (Section section : sections) {
            addOccupancyLine(report, section.getSectionId(), section.getEnrolledCount(), section.getQuota());
        }
    }

    private void addClassroomReport(StringBuilder report, List<Section> sections) {
        Map<String, Long> usedMinutes = new LinkedHashMap<>();
        for (Section section : sections) {
            if (section.getSectionClassroom() != null) {
                long minutes = 0;
                for (TimeSlot timeSlot : section.getTimeSlots()) {
                    minutes += Duration.between(timeSlot.getStartHour(), timeSlot.getEndHour()).toMinutes();
                }
                usedMinutes.merge(section.getSectionClassroom().getRoomId(), minutes, Long::sum);
            }
        }

        report.append("Classrooms (weekly):\n");
        for (Map.Entry<String, Long> entry : usedMinutes.entrySet()) {
            report.append(String.format(Locale.US, "  %s: %.1f / %.1f hours (%s)\n", entry.getKey(),
                    entry.getValue() / 60.0, WEEKLY_OPEN_MINUTES / 60.0, percent(entry.getValue(), WEEKLY_OPEN_MINUTES)));
        }
    }

    private void addInstructorReport(StringBuilder report, List<Section> sections) {
        // Grouped by the academician and not by the name, because two academicians can have the same name.
        Map<Academician, Integer> enrolled = new LinkedHashMap<>();
        Map<Academician, Integer> quotas = new LinkedHashMap<>();
        for (Section section : sections) {
            enrolled.merge(section.getInstructor(), section.getEnrolledCount(), Integer::sum);
            quotas.merge(section.getInstructor(), section.getQuota(), Integer::sum);
        }

        report.append("Instructors:\n");
        for (Academician instructor : enrolled.keySet()) {
            String name = instructor == null ? "No instructor"
                    : instructor.getName() + " " + instructor.getSurname() + " [" + instructor.getId() + "]";
            addOccupancyLine(report, name, enrolled.get(instructor), quotas.get(instructor));
        }
    }

    // Finds the sections that use the same classroom at the same time.
    private void addConflictReport(StringBuilder report, List<Section> sections) {
        report.append("Classroom conflicts:\n");
        boolean found = false;
        for (int i = 0; i < sections.size(); i++) {
            for (int j = i + 1; j < sections.size(); j++) {
                if (isDoubleBooked(sections.get(i), sections.get(j))) {
                    report.append("  ").append(sections.get(i).getSectionClassroom().getRoomId()).append(": ")
                            .append(sections.get(i).getSectionId()).append(" - ")
                            .append(sections.get(j).getSectionId()).append("\n");
                    found = true;
                }
            }
        }
        if (!found) {
            report.append("  None\n");
        }
    }

    private boolean isDoubleBooked(Section first, Section second) {
        if (first.getSectionClassroom() == null || second.getSectionClassroom() == null
                || !first.getSectionClassroom().getRoomId().equals(second.getSectionClassroom().getRoomId())) {
            return false;
        }
        for (TimeSlot firstSlot : first.getTimeSlots()) {
            for (TimeSlot secondSlot : second.getTimeSlots()) {
                if (TimetableConflictChecker.overlaps(firstSlot, secondSlot)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void addOccupancyLine(StringBuilder report, String name, int enrolled, int quota) {
        report.append("  ").append(name).append(": ").append(enrolled).append(" / ").append(quota)
                .append(" (").append(percent(enrolled, quota)).append(")\n");
    }

    private String percent(long part, long total) {
        if (total == 0) {
            return "-";
        }
        return String.format(Locale.US, "%.1f%%", 100.0 * part / total);
    }
}
