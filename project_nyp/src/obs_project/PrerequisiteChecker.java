package obs_project;

import java.time.LocalDateTime;
import java.util.Map;

// AI: Claude Code (Opus 5.6) [except calculateCreditLimit] — reviewed by <name>, 25.12.2026 — the minimum year rule was added
public class PrerequisiteChecker {
    public boolean prequisiteCheck(Student student, Section section) {
        return isRegistrationOpen(section.getSemester()) && meetsYearRule(student, section.getSectionCourse()) && hasPassedPrerequisites(student, section.getSectionCourse()) && isWithinCreditLimit(student, section);
    }

    public boolean isRegistrationOpen(Semester semester) {
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(semester.getRegistrationStart()) && !now.isAfter(semester.getRegistrationEnd());
    }


    // A course without a minimum year is open to every year.
    // AI: Claude Code (Opus 5.6) [the rule was decided by the group] — reviewed by <name>, 25.12.2026 — no changes so far
    public boolean meetsYearRule(Student student, Course course) {
        return course.getMinYear() == 0 || student.getYear() >= course.getMinYear();
    }

    public boolean hasPassedPrerequisites(Student student, Course course) {
        for (Course prerequisite : course.getPrerequisites()) {
            if (!hasPassed(student, prerequisite)) {
                return false;
            }
        }
        return true;
    }

    public boolean isWithinCreditLimit(Student student, Section section) {
        int creditLimit = calculateCreditLimit(GpaCalculator.calculateGpa(student.getCompletedCourses()));
        int currentCredits = calculateCurrentCredits(student, section.getSemester());
        return currentCredits + section.getSectionCourse().getCredits() <= creditLimit;
    }

    public int calculateCreditLimit(double gpa) {
        if(gpa >= 3.00) {
            return 28;
        } else {
            return 25;
        }
    }

    private int calculateCurrentCredits(Student student, Semester semester) {
        int total = 0;
        for (Enrollment enrollment : student.getCurrentEnrollments()) {
            Section enrolledSection = enrollment.getSection();
            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE && enrolledSection.getSemester().getName().equals(semester.getName())) {
                total += enrolledSection.getSectionCourse().getCredits();
            }
        }
        return total;
    }

    private boolean hasPassed(Student student, Course course) {
        for (Map.Entry<Course, LetterGrade> entry : student.getCompletedCourses().entrySet()) {
            if (entry.getKey().getCourseCode().equals(course.getCourseCode()) && entry.getValue().getCoefficient() >= LetterGrade.DD.getCoefficient()) {
                return true;
            }
        }
        return false;
    }
}
