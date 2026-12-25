package obs_project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 25.12.2026 — the end of a semester was added, finished courses move to completedCourses
// Every public method that changes an enrollment is synchronized on this object. Checking the rules
// and increasing enrolledCount must be one step, otherwise two students can take the same last seat.
public class EnrollmentManager {
    private final ArrayList<Enrollment> enrollments;
    private final PrerequisiteChecker prerequisiteCheck;
    private final TimetableConflictChecker timetableCheck;
    private int simulationDelay; // milliseconds, 0 in normal use

    public EnrollmentManager(PrerequisiteChecker prerequisiteCheck, TimetableConflictChecker timetableCheck) {
        this.enrollments = new ArrayList<>();
        this.prerequisiteCheck = prerequisiteCheck;
        this.timetableCheck = timetableCheck;
        this.simulationDelay = 0;
    }

    public ArrayList<Enrollment> getEnrollments() {
        return enrollments;
    }

    public PrerequisiteChecker getPrerequisiteCheck() {
        return prerequisiteCheck;
    }

    public TimetableConflictChecker getTimetableCheck() {
        return timetableCheck;
    }

    public synchronized Enrollment enroll(Student student, Section section) {
        return doEnroll(student, section);
    }

    // Only for the simulation: shows what goes wrong without the lock.
    public Enrollment enrollUnsynchronized(Student student, Section section) {
        return doEnroll(student, section);
    }

    // Only for the simulation: waits between the quota check and the increase of enrolledCount.
    public void setSimulationDelay(int simulationDelay) {
        this.simulationDelay = simulationDelay;
    }

    // Adds the student to the waiting list of a full section.
    public synchronized Enrollment joinWaitlist(Student student, Section section) {
        checkRules(student, section);
        if (!isFull(section)) {
            throw new IllegalStateException("The section is not full, the student can enroll directly!");
        }
        return addEnrollment(student, section, EnrollmentStatus.WAITLISTED);
    }

    public synchronized void drop(Enrollment enrollment) {
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new IllegalStateException("This enrollment is already dropped!");
        }
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            throw new IllegalStateException("A completed course cannot be dropped!");
        }
        boolean wasActive = enrollment.getStatus() == EnrollmentStatus.ACTIVE;
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollment.getStudent().getCurrentEnrollments().remove(enrollment);

        // A waitlisted student does not hold a seat, so only an active one frees it.
        if (wasActive) {
            Section section = enrollment.getSection();
            section.setEnrolledCount(section.getEnrolledCount() - 1);
            activateNextWaitlisted(section);
        }
    }

    // Drops every course of the student, so the seats become free, and forgets the records.
    public synchronized void removeStudent(Student student) {
        for (Enrollment enrollment : new ArrayList<>(student.getCurrentEnrollments())) {
            drop(enrollment);
        }
        enrollments.removeIf(enrollment -> enrollment.getStudent() == student);
    }

    // Must be called before a section is deleted, otherwise it stays in the lists of its students.
    public synchronized void removeSection(Section section) {
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getSection() == section) {
                enrollment.getStudent().getCurrentEnrollments().remove(enrollment);
            }
        }
        enrollments.removeIf(enrollment -> enrollment.getSection() == section);
        section.setEnrolledCount(0);
    }

    public synchronized boolean hasStudents(Section section) {
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getSection() == section && enrollment.getStatus() != EnrollmentStatus.DROPPED) {
                return true;
            }
        }
        return false;
    }

    // Used after the quota is increased.
    public synchronized void fillFreeSeats(Section section) {
        while (activateNextWaitlisted(section)) {
            // continues until the section is full or nobody suitable is waiting
        }
    }

    // Moves the graded courses of the semester from currentEnrollments to completedCourses.
    public synchronized void endSemester(Semester semester) {
        // Checked first, so nothing changes if a grade is missing.
        for (Enrollment enrollment : enrollments) {
            if (isInSemester(enrollment, semester) && enrollment.getStatus() == EnrollmentStatus.ACTIVE
                    && enrollment.getGrade() == null) {
                throw new IllegalStateException("The grade is missing! Student: " + enrollment.getStudent().getId()
                        + ", section: " + enrollment.getSection().getSectionId());
            }
        }

        for (Enrollment enrollment : enrollments) {
            if (isInSemester(enrollment, semester)) {
                if (enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                    completeCourse(enrollment);
                } else if (enrollment.getStatus() == EnrollmentStatus.WAITLISTED) {
                    enrollment.setStatus(EnrollmentStatus.DROPPED);
                }
                enrollment.getStudent().getCurrentEnrollments().remove(enrollment);
            }
        }
    }

    private void completeCourse(Enrollment enrollment) {
        Course course = enrollment.getSection().getSectionCourse();
        Map<Course, LetterGrade> completedCourses = enrollment.getStudent().getCompletedCourses();
        // If the course is repeated, only the latest grade counts.
        completedCourses.keySet().removeIf(completed -> completed.getCourseCode().equals(course.getCourseCode()));
        completedCourses.put(course, enrollment.getGrade());
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
    }

    private boolean isInSemester(Enrollment enrollment, Semester semester) {
        return enrollment.getSection().getSemester().getName().equals(semester.getName());
    }

    private Enrollment doEnroll(Student student, Section section) {
        checkRules(student, section);
        if (isFull(section)) {
            throw new IllegalStateException("The section is full!");
        }
        int enrolledCount = section.getEnrolledCount();
        waitForSimulation();
        section.setEnrolledCount(enrolledCount + 1);
        return addEnrollment(student, section, EnrollmentStatus.ACTIVE);
    }

    private void checkRules(Student student, Section section) {
        if (section == null) {
            throw new IllegalArgumentException("The section does not exist!");
        }
        if (!prerequisiteCheck.isRegistrationOpen(section.getSemester())) {
            throw new IllegalStateException("Registration is not open for this semester!");
        }
        if (!section.getSectionCourse().isOpenTo(student.getDepartment())) {
            throw new IllegalStateException("This course belongs to another department!");
        }
        if (isAlreadyEnrolled(student, section)) {
            throw new IllegalStateException("The student is already enrolled in this course!");
        }
        if (!prerequisiteCheck.meetsYearRule(student, section.getSectionCourse())) {
            throw new IllegalStateException("This course is only for year " + section.getSectionCourse().getMinYear() + " and above!");
        }
        if (!prerequisiteCheck.hasPassedPrerequisites(student, section.getSectionCourse())) {
            throw new IllegalStateException("The prerequisites of this course are not completed!");
        }
        if (!prerequisiteCheck.isWithinCreditLimit(student, section)) {
            throw new IllegalStateException("The credit limit is exceeded!");
        }
        if (hasTimetableConflict(student, section)) {
            throw new IllegalStateException("This section conflicts with the student's timetable!");
        }
    }

    private boolean isFull(Section section) {
        return section.getEnrolledCount() >= section.getQuota();
    }

    // Another section of the same course in the same semester also counts.
    private boolean isAlreadyEnrolled(Student student, Section section) {
        String courseCode = section.getSectionCourse().getCourseCode();
        String semesterName = section.getSemester().getName();
        for (Enrollment enrollment : student.getCurrentEnrollments()) {
            Section enrolledSection = enrollment.getSection();
            if (enrollment.getStatus() != EnrollmentStatus.DROPPED
                    && enrolledSection.getSectionCourse().getCourseCode().equals(courseCode)
                    && enrolledSection.getSemester().getName().equals(semesterName)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasTimetableConflict(Student student, Section section) {
        for (Enrollment enrollment : student.getCurrentEnrollments()) {
            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE
                    && timetableCheck.hasConflict(enrollment.getSection(), section)) {
                return true;
            }
        }
        return false;
    }

    private Enrollment addEnrollment(Student student, Section section, EnrollmentStatus status) {
        Enrollment enrollment = new Enrollment(UUID.randomUUID().toString(), student, section, LocalDateTime.now(), status);
        enrollments.add(enrollment);
        student.getCurrentEnrollments().add(enrollment);
        return enrollment;
    }

    // Gives the free seat to the first waitlisted student who can still take the section.
    private boolean activateNextWaitlisted(Section section) {
        if (isFull(section)) {
            return false;
        }
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStatus() == EnrollmentStatus.WAITLISTED
                    && enrollment.getSection() == section
                    && prerequisiteCheck.isWithinCreditLimit(enrollment.getStudent(), section)
                    && !hasTimetableConflict(enrollment.getStudent(), section)) {
                enrollment.setStatus(EnrollmentStatus.ACTIVE);
                section.setEnrolledCount(section.getEnrolledCount() + 1);
                return true;
            }
        }
        return false;
    }

    private void waitForSimulation() {
        if (simulationDelay > 0) {
            try {
                Thread.sleep(simulationDelay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
