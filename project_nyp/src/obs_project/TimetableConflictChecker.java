package obs_project;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — overlaps was made public static
public class TimetableConflictChecker {
    // Sections of different semesters never conflict.
    public boolean hasConflict(Section first, Section second) {
        if (!first.getSemester().getName().equals(second.getSemester().getName())) {
            return false;
        }
        for (TimeSlot firstSlot : first.getTimeSlots()) {
            for (TimeSlot secondSlot : second.getTimeSlots()) {
                if (overlaps(firstSlot, secondSlot)) {
                    return true;
                }
            }
        }
        return false;
    }

    // A slot that starts exactly when the other one ends is not a conflict.
    public static boolean overlaps(TimeSlot first, TimeSlot second) {
        return first.getDay() == second.getDay() && first.getStartHour().isBefore(second.getEndHour()) && second.getStartHour().isBefore(first.getEndHour());
    }
}
