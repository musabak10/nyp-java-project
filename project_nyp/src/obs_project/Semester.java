package obs_project;

import java.time.LocalDateTime;

// AI: Claude Code (Opus 5.6) [fields, constructor and getters/setters] — reviewed by <name>, 23.12.2026 — equals, hashCode and toString were removed
public class Semester {
    private String name;
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;

    public Semester(String name, LocalDateTime registrationStart, LocalDateTime registrationEnd) {
        this.name = name;
        this.registrationStart = registrationStart;
        this.registrationEnd = registrationEnd;
    }

    public String getName() {
        return name;
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getRegistrationStart() {
        return registrationStart;
    }

    public void setRegistrationStart(LocalDateTime registrationStart) {
        this.registrationStart = registrationStart;
    }

    public LocalDateTime getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(LocalDateTime registrationEnd) {
        this.registrationEnd = registrationEnd;
    }
}
