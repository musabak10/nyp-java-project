package obs_project;

import java.time.LocalDateTime;
import java.util.Map;

// AI: Claude Code (Opus 5.6) - except calculateCreditLimit
public class PrerequisiteChecker {
    public boolean prequisiteCheck(Student student, Section section) {
        return isRegistrationOpen(section.getSemester()) && hasPassedPrerequisites(student, section.getSectionCourse()) && isWithinCreditLimit(student, section);
    }

    public boolean isRegistrationOpen(Semester semester) {
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(semester.getRegistrationStart()) && !now.isAfter(semester.getRegistrationEnd());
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

    // Only active enrollments of the given semester count towards the limit.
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

    // DD and above is a passing grade, FD and FF are not.
    private boolean hasPassed(Student student, Course course) {
        for (Map.Entry<Course, LetterGrade> entry : student.getCompletedCourses().entrySet()) {
            if (entry.getKey().getCourseCode().equals(course.getCourseCode()) && entry.getValue().getCoefficient() >= LetterGrade.DD.getCoefficient()) {
                return true;
            }
        }
        return false;
    }
}
