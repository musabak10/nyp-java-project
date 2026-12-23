package obs_project;

import java.util.HashMap;
import java.util.Map;

// AI: Claude Code (Opus 5.6)
public class Transcript {
    private final Map<Course, LetterGrade> grades;

    public Transcript() {
        this.grades = new HashMap<>();
    }

    public Map<Course, LetterGrade> getGrades() {
        return grades;
    }
}
