package obs_project;

import java.time.LocalTime;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 22.12.2026 — equals, hashCode and toString were removed, hours were changed to LocalTime
public class TimeSlot {
    private final Day day;
    private final LocalTime startHour;
    private final LocalTime endHour;

    public TimeSlot(Day day, LocalTime startHour, LocalTime endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public Day getDay() {
        return day;
    }

    public LocalTime getStartHour() {
        return startHour;
    }

    public LocalTime getEndHour() {
        return endHour;
    }


}
