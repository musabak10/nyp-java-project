package obs_project;

import java.time.LocalDateTime;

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

    // AI: Claude Code (Opus 5.6)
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
