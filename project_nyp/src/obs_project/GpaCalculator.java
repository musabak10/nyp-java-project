package obs_project;

import java.util.Map;

public class GpaCalculator {
    public static double calculateGpa(Map<Course, LetterGrade> grades) {
        double totalCredits = 0;
        double totalPoints = 0;
        for (Map.Entry<Course, LetterGrade> entry : grades.entrySet()) {
            int credits = entry.getKey().getCredits();
            totalPoints += credits * entry.getValue().getCoefficient();
            totalCredits += credits;
        }

        if (totalCredits == 0) {
            return 0.0;
        }
        return totalPoints / totalCredits;
    }

}
