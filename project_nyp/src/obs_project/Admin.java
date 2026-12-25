package obs_project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Random;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — name and surname were removed from the constructor
public class Admin extends Person {
    private final LoginManager loginManager;
    private final SectionManager sectionManager;
    private final EnrollmentManager enrollmentManager;

    public Admin(String id, String password, LoginManager loginManager, SectionManager sectionManager, EnrollmentManager enrollmentManager) {
        super(id,"System", "Admin", password);
        this.loginManager = loginManager;
        this.sectionManager = sectionManager;
        this.enrollmentManager = enrollmentManager;
    }

    public LoginManager getLoginManager() {
        return loginManager;
    }

    public SectionManager getSectionManager() {
        return sectionManager;
    }

    public EnrollmentManager getEnrollmentManager() {
        return enrollmentManager;
    }

    public void addStudent(Student student) {
        addUser(student);
    }

    public void addAcademician(Academician academician) {
        addUser(academician);
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public String createStudentId() {
        return createId("S");
    }

    public String createAcademicianId() {
        return createId("A");
    }

    // A letter and 6 random digits, for example S482913. Tried again if the id is already in use.
    private String createId(String letter) {
        Random random = new Random();
        String id;
        do {
            id = letter + (100000 + random.nextInt(900000));
        } while (loginManager.getUsers().containsKey(id));
        return id;
    }

    public void removeUser(Person person) {
        if (person instanceof Admin) {
            throw new IllegalArgumentException("An admin cannot be removed!");
        }
        if (person instanceof Student student) {
            enrollmentManager.removeStudent(student);
        } else if (person instanceof Academician academician) {
            for (Section section : new ArrayList<>(academician.getSections())) {
                section.setInstructor(null);
            }
        }
        loginManager.getUsers().remove(person.getId());
    }

    public void addDepartment(String name) {
        requireText(name, "Department name");
        for (String department : sectionManager.getDepartments()) {
            if (department.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("This department already exists: " + department);
            }
        }
        sectionManager.getDepartments().add(name);
    }

    // The name is stored in the people and the courses, so all of them are changed together.
    public void renameDepartment(String oldName, String newName) {
        requireText(newName, "Department name");
        for (String department : sectionManager.getDepartments()) {
            if (!department.equals(oldName) && department.equalsIgnoreCase(newName)) {
                throw new IllegalArgumentException("This department already exists: " + department);
            }
        }
        sectionManager.getDepartments().replaceAll(department -> department.equals(oldName) ? newName : department);
        for (Course course : sectionManager.getCourses()) {
            if (course.getDepartment().equals(oldName)) {
                course.setDepartment(newName);
            }
        }
        for (Person person : loginManager.getUsers().values()) {
            if (person instanceof Student student && student.getDepartment().equals(oldName)) {
                student.setDepartment(newName);
            } else if (person instanceof Academician academician && academician.getDepartment().equals(oldName)) {
                academician.setDepartment(newName);
            }
        }
    }

    public void deleteDepartment(String name) {
        for (Course course : sectionManager.getCourses()) {
            if (course.getDepartment().equals(name)) {
                throw new IllegalStateException("This department has a course: " + course.getCourseCode());
            }
        }
        for (Person person : loginManager.getUsers().values()) {
            if ((person instanceof Student student && student.getDepartment().equals(name))
                    || (person instanceof Academician academician && academician.getDepartment().equals(name))) {
                throw new IllegalStateException("This department has a member: " + person.getId());
            }
        }
        sectionManager.getDepartments().remove(name);
    }

    // The courses that the person takes or gives now must also be open to the new department.
    public void setDepartment(Person person, String department) {
        if (person instanceof Student student) {
            for (Enrollment enrollment : student.getCurrentEnrollments()) {
                checkDepartment(enrollment.getSection(), department, person);
            }
            student.setDepartment(department);
        } else if (person instanceof Academician academician) {
            for (Section section : academician.getSections()) {
                checkDepartment(section, department, person);
            }
            academician.setDepartment(department);
        }
    }

    private void checkDepartment(Section section, String department, Person person) {
        if (!section.getSectionCourse().isOpenTo(department)) {
            throw new IllegalStateException(person.getId() + " has the section " + section.getSectionId() + " of the department "
                    + section.getSectionCourse().getDepartment() + "!");
        }
    }

    public void addCourse(Course course) {
        requireText(course.getCourseCode(), "Course code");
        for (Course other : sectionManager.getCourses()) {
            if (other.getCourseCode().equals(course.getCourseCode())) {
                throw new IllegalArgumentException("This course code is already in use: " + course.getCourseCode());
            }
        }
        checkCourse(course, course.getTitle(), course.getCredits(), course.getPrerequisites());
        sectionManager.getCourses().add(course);
    }

    public void updateCourse(Course course, String title, int credits, ArrayList<Course> prerequisites, String department) {
        checkCourse(course, title, credits, prerequisites);
        checkMembers(course, department);
        course.setDepartment(department);
        course.setTitle(title);
        course.setCredits(credits);
        course.getPrerequisites().clear();
        course.getPrerequisites().addAll(prerequisites);
    }

    // The students and instructors of the course must belong to its new department.
    private void checkMembers(Course course, String department) {
        if (department.isEmpty()) {
            return;
        }
        for (Person person : loginManager.getUsers().values()) {
            boolean member = false;
            String personDepartment = "";
            if (person instanceof Student student) {
                personDepartment = student.getDepartment();
                for (Enrollment enrollment : student.getCurrentEnrollments()) {
                    member |= enrollment.getSection().getSectionCourse() == course;
                }
            } else if (person instanceof Academician academician) {
                personDepartment = academician.getDepartment();
                for (Section section : academician.getSections()) {
                    member |= section.getSectionCourse() == course;
                }
            }
            if (member && !personDepartment.equals(department)) {
                throw new IllegalStateException(person.getId() + " has this course but is not in the department " + department + "!");
            }
        }
    }

    public void deleteCourse(Course course) {
        for (Section section : sectionManager.getSections()) {
            if (section.getSectionCourse() == course) {
                throw new IllegalStateException("This course has a section: " + section.getSectionId());
            }
        }
        for (Course other : sectionManager.getCourses()) {
            if (other.getPrerequisites().contains(course)) {
                throw new IllegalStateException("This course is a prerequisite of " + other.getCourseCode() + "!");
            }
        }
        for (Person person : loginManager.getUsers().values()) {
            if (person instanceof Student student && student.getCompletedCourses().containsKey(course)) {
                throw new IllegalStateException("This course is in the transcript of " + student.getId() + "!");
            }
        }
        sectionManager.getCourses().remove(course);
    }

    public void addClassroom(Classroom classroom) {
        requireText(classroom.getRoomId(), "Room id");
        for (Classroom other : sectionManager.getClassrooms()) {
            if (other.getRoomId().equals(classroom.getRoomId())) {
                throw new IllegalArgumentException("This room id is already in use: " + classroom.getRoomId());
            }
        }
        if (classroom.getCapacity() <= 0) {
            throw new IllegalArgumentException("The capacity must be positive!");
        }
        sectionManager.getClassrooms().add(classroom);
    }

    public void updateClassroom(Classroom classroom, int capacity, String building) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("The capacity must be positive!");
        }
        for (Section section : sectionManager.getSections()) {
            if (section.getSectionClassroom() == classroom && section.getQuota() > capacity) {
                throw new IllegalStateException("Section " + section.getSectionId() + " in this classroom has the quota " + section.getQuota() + "!");
            }
        }
        classroom.setCapacity(capacity);
        classroom.setBuilding(building);
    }

    public void deleteClassroom(Classroom classroom) {
        for (Section section : sectionManager.getSections()) {
            if (section.getSectionClassroom() == classroom) {
                throw new IllegalStateException("This classroom is used by section " + section.getSectionId() + "!");
            }
        }
        sectionManager.getClassrooms().remove(classroom);
    }

    public void createSection(String sectionId, Course course, Academician instructor, int quota, Classroom classroom, Semester semester, ArrayList<TimeSlot> timeSlots) {
        requireText(sectionId, "Section id");
        if (sectionManager.searchSection(sectionId) != null) {
            throw new IllegalArgumentException("This section id is already in use: " + sectionId);
        }
        checkSection(course, instructor, quota, classroom, semester, timeSlots);
        sectionManager.createSection(sectionId, course, instructor, quota, semester);
        Section section = sectionManager.searchSection(sectionId);
        section.setTimeSlots(timeSlots);
        if (!sectionManager.assignClassroom(section, classroom)) {
            sectionManager.deleteSection(sectionId);
            throw new IllegalStateException("This classroom is used by another section at the same time!");
        }
    }

    public void updateSection(Section section, Course course, Academician instructor, int quota, Classroom classroom, Semester semester, ArrayList<TimeSlot> timeSlots) {
        checkSection(course, instructor, quota, classroom, semester, timeSlots);
        if (quota < section.getEnrolledCount()) {
            throw new IllegalArgumentException("The quota cannot be less than the enrolled students: " + section.getEnrolledCount());
        }
        if (enrollmentManager.hasStudents(section) && (course != section.getSectionCourse() || semester != section.getSemester())) {
            throw new IllegalStateException("The course and semester cannot change while the section has students!");
        }
        ArrayList<TimeSlot> oldTimeSlots = section.getTimeSlots();
        section.setTimeSlots(timeSlots);
        if (!sectionManager.updateSection(section.getSectionId(), course, instructor, quota, classroom, semester)) {
            section.setTimeSlots(oldTimeSlots);
            throw new IllegalStateException("This classroom is used by another section at the same time!");
        }
        enrollmentManager.fillFreeSeats(section);
    }

    public void deleteSection(Section section) {
        enrollmentManager.removeSection(section);
        sectionManager.deleteSection(section.getSectionId());
    }

    public void addSemester(Semester semester) {
        requireText(semester.getName(), "Semester name");
        for (Semester other : sectionManager.getSemesters()) {
            if (other.getName().equals(semester.getName())) {
                throw new IllegalArgumentException("This semester already exists: " + semester.getName());
            }
        }
        sectionManager.getSemesters().add(semester);
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public void renameSemester(Semester semester, String newName) {
        requireText(newName, "Semester name");
        for (Semester other : sectionManager.getSemesters()) {
            if (other != semester && other.getName().equals(newName)) {
                throw new IllegalArgumentException("This semester already exists: " + newName);
            }
        }
        semester.setName(newName);
    }

    public void setRegistrationPeriod(Semester semester, LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Registration start must be before the end!");
        }
        semester.setRegistrationStart(start);
        semester.setRegistrationEnd(end);
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
    public void endSemester(Semester semester) {
        enrollmentManager.endSemester(semester);
    }

    private void checkCourse(Course course, String title, int credits, ArrayList<Course> prerequisites) {
        requireText(title, "Course title");
        if (credits <= 0) {
            throw new IllegalArgumentException("The credits must be positive!");
        }
        for (Course prerequisite : prerequisites) {
            if (requires(prerequisite, course)) {
                throw new IllegalArgumentException(prerequisite.getCourseCode() + " already requires this course!");
            }
        }
    }

    private boolean requires(Course course, Course searched) {
        if (course == searched) {
            return true;
        }
        for (Course prerequisite : course.getPrerequisites()) {
            if (requires(prerequisite, searched)) {
                return true;
            }
        }
        return false;
    }

    private void checkSection(Course course, Academician instructor, int quota, Classroom classroom, Semester semester, ArrayList<TimeSlot> timeSlots) {
        if (course == null || semester == null) {
            throw new IllegalArgumentException("A section needs a course and a semester!");
        }
        if (instructor != null && !course.isOpenTo(instructor.getDepartment())) {
            throw new IllegalArgumentException("The instructor is not in the department of the course: " + course.getDepartment());
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("The quota must be positive!");
        }
        if (classroom != null && quota > classroom.getCapacity()) {
            throw new IllegalArgumentException("The quota is more than the classroom capacity: " + classroom.getCapacity());
        }
        for (int i = 0; i < timeSlots.size(); i++) {
            if (!timeSlots.get(i).getStartHour().isBefore(timeSlots.get(i).getEndHour())) {
                throw new IllegalArgumentException("A time slot must start before it ends!");
            }
            for (int j = i + 1; j < timeSlots.size(); j++) {
                if (TimetableConflictChecker.overlaps(timeSlots.get(i), timeSlots.get(j))) {
                    throw new IllegalArgumentException("The time slots of the section overlap!");
                }
            }
        }
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty!");
        }
    }

    private void addUser(Person person) {
        requireText(person.getId(), "Id");
        requireText(person.getName(), "Name");
        requireText(person.getSurname(), "Surname");
        requireText(person.getPassword(), "Password");
        if (loginManager.getUsers().containsKey(person.getId())) {
            throw new IllegalArgumentException("This id is already in use: " + person.getId());
        }
        loginManager.getUsers().put(person.getId(), person);
    }

    // AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — the grade is kept in the enrollment instead of completedCourses
    // The grade is kept in the enrollment and moved to completedCourses when the semester ends.
    public void setGrade(Student student, Section section, LetterGrade grade) {
        Enrollment enrollment = student.findActiveEnrollment(section);
        if (enrollment == null) {
            throw new IllegalArgumentException("The student is not enrolled in this section!");
        }
        enrollment.setGrade(grade);
    }
}
