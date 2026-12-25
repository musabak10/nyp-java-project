package obs_project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 25.12.2026 — grades of enrollments, departments and minimum years are saved too
// Every line of a file is one record and its fields are separated by ';'.
public class FileManager {
    private static final String SEPARATOR = ";";

    private final Path folder;
    private final LoginManager loginManager;
    private final SectionManager sectionManager;
    private final EnrollmentManager enrollmentManager;

    public FileManager(String folderName, LoginManager loginManager, SectionManager sectionManager, EnrollmentManager enrollmentManager) {
        this.folder = Path.of(folderName);
        this.loginManager = loginManager;
        this.sectionManager = sectionManager;
        this.enrollmentManager = enrollmentManager;
    }

    public void saveAll() throws IOException {
        Files.createDirectories(folder);
        // Nobody can enroll or drop while saving, so sections.txt and enrollments.txt always match.
        synchronized (enrollmentManager) {
            saveLogins();
            savePersons();
            saveSemesters();
            saveClassrooms();
            saveCourses();
            saveSections();
            saveGrades();
            saveEnrollments();
            saveDepartments();
            saveMinYears();
        }
    }

    // The order is important: sections need courses and academicians, enrollments need students and sections.
    public void loadAll() throws IOException {
        if (!Files.exists(folder)) {
            return; // first run, nothing has been saved yet
        }
        loginManager.getUsers().clear();
        sectionManager.getSections().clear();
        sectionManager.getSemesters().clear();
        sectionManager.getCourses().clear();
        sectionManager.getClassrooms().clear();
        sectionManager.getDepartments().clear();
        enrollmentManager.getEnrollments().clear();

        loadPersons(loadLogins());
        Map<String, Semester> semesters = loadSemesters();
        Map<String, Classroom> classrooms = loadClassrooms();
        Map<String, Course> courses = loadCourses();
        loadDepartments(courses);
        loadMinYears(courses);
        loadSections(courses, classrooms, semesters);
        loadGrades(courses);
        loadEnrollments();
    }

    // logins.txt -> id;password
    private void saveLogins() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Person person : loginManager.getUsers().values()) {
            lines.add(toLine(person.getId(), person.getPassword()));
        }
        write("logins.txt", lines);
    }

    private Map<String, String> loadLogins() throws IOException {
        Map<String, String> passwords = new HashMap<>();
        for (String[] fields : read("logins.txt")) {
            passwords.put(fields[0], fields[1]);
        }
        return passwords;
    }

    // persons.txt -> type;id;name;surname;year (year is empty if the person is not a student)
    private void savePersons() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Person person : loginManager.getUsers().values()) {
            String type = "ADMIN";
            String year = "";
            if (person instanceof Student student) {
                type = "STUDENT";
                year = String.valueOf(student.getYear());
            } else if (person instanceof Academician) {
                type = "ACADEMICIAN";
            }
            lines.add(toLine(type, person.getId(), person.getName(), person.getSurname(), year));
        }
        write("persons.txt", lines);
    }

    private void loadPersons(Map<String, String> passwords) throws IOException {
        for (String[] fields : read("persons.txt")) {
            String id = fields[1];
            String password = find(passwords, id, "login");
            Person person;
            if (fields[0].equals("STUDENT")) {
                person = new Student(id, fields[2], fields[3], password, Integer.parseInt(fields[4]), new Transcript());
            } else if (fields[0].equals("ACADEMICIAN")) {
                person = new Academician(id, fields[2], fields[3], password);
            } else {
                person = new Admin(id, password, loginManager, sectionManager, enrollmentManager);
            }
            loginManager.getUsers().put(id, person);
        }
    }

    // semesters.txt -> name;registrationStart;registrationEnd
    private void saveSemesters() throws IOException {
        Map<String, Semester> semesters = new LinkedHashMap<>();
        for (Semester semester : sectionManager.getSemesters()) {
            semesters.putIfAbsent(semester.getName(), semester);
        }
        for (Section section : sectionManager.getSections()) {
            if (section.getSemester() != null) {
                semesters.putIfAbsent(section.getSemester().getName(), section.getSemester());
            }
        }

        List<String> lines = new ArrayList<>();
        for (Semester semester : semesters.values()) {
            lines.add(toLine(semester.getName(), semester.getRegistrationStart().toString(), semester.getRegistrationEnd().toString()));
        }
        write("semesters.txt", lines);
    }

    private Map<String, Semester> loadSemesters() throws IOException {
        Map<String, Semester> semesters = new HashMap<>();
        for (String[] fields : read("semesters.txt")) {
            Semester semester = new Semester(fields[0], LocalDateTime.parse(fields[1]), LocalDateTime.parse(fields[2]));
            semesters.put(semester.getName(), semester);
            sectionManager.getSemesters().add(semester);
        }
        return semesters;
    }

    // classrooms.txt -> roomId;capacity;building
    private void saveClassrooms() throws IOException {
        Map<String, Classroom> classrooms = new LinkedHashMap<>();
        for (Classroom classroom : sectionManager.getClassrooms()) {
            classrooms.putIfAbsent(classroom.getRoomId(), classroom);
        }
        for (Section section : sectionManager.getSections()) {
            Classroom classroom = section.getSectionClassroom();
            if (classroom != null) {
                classrooms.putIfAbsent(classroom.getRoomId(), classroom);
            }
        }

        List<String> lines = new ArrayList<>();
        for (Classroom classroom : classrooms.values()) {
            lines.add(toLine(classroom.getRoomId(), String.valueOf(classroom.getCapacity()), classroom.getBuilding()));
        }
        write("classrooms.txt", lines);
    }

    private Map<String, Classroom> loadClassrooms() throws IOException {
        Map<String, Classroom> classrooms = new HashMap<>();
        for (String[] fields : read("classrooms.txt")) {
            Classroom classroom = new Classroom(fields[0], Integer.parseInt(fields[1]), fields[2]);
            classrooms.put(fields[0], classroom);
            sectionManager.getClassrooms().add(classroom);
        }
        return classrooms;
    }

    // courses.txt -> courseCode;title;credits;prerequisite1;prerequisite2;...
    private void saveCourses() throws IOException {
        Map<String, Course> courses = new LinkedHashMap<>();
        for (Course course : sectionManager.getCourses()) {
            collectCourse(course, courses);
        }
        for (Section section : sectionManager.getSections()) {
            collectCourse(section.getSectionCourse(), courses);
        }
        for (Person person : loginManager.getUsers().values()) {
            if (person instanceof Student student) {
                for (Course course : student.getCompletedCourses().keySet()) {
                    collectCourse(course, courses);
                }
            }
        }

        List<String> lines = new ArrayList<>();
        for (Course course : courses.values()) {
            List<String> fields = new ArrayList<>();
            fields.add(course.getCourseCode());
            fields.add(course.getTitle());
            fields.add(String.valueOf(course.getCredits()));
            for (Course prerequisite : course.getPrerequisites()) {
                fields.add(prerequisite.getCourseCode());
            }
            lines.add(toLine(fields.toArray(new String[0])));
        }
        write("courses.txt", lines);
    }

    // Adds the course together with its prerequisites.
    private void collectCourse(Course course, Map<String, Course> courses) {
        if (course == null || courses.containsKey(course.getCourseCode())) {
            return;
        }
        courses.put(course.getCourseCode(), course);
        for (Course prerequisite : course.getPrerequisites()) {
            collectCourse(prerequisite, courses);
        }
    }

    private Map<String, Course> loadCourses() throws IOException {
        List<String[]> records = read("courses.txt");
        Map<String, Course> courses = new HashMap<>();
        for (String[] fields : records) {
            Course course = new Course(fields[0], fields[1], Integer.parseInt(fields[2]));
            courses.put(fields[0], course);
            sectionManager.getCourses().add(course);
        }
        // All courses must exist before they can be linked to each other.
        for (String[] fields : records) {
            for (int i = 3; i < fields.length; i++) {
                courses.get(fields[0]).getPrerequisites().add(find(courses, fields[i], "course"));
            }
        }
        return courses;
    }

    // sections.txt -> sectionId;courseCode;instructorId;quota;enrolledCount;roomId;semesterName;day;start;end;day;start;end;...
    private void saveSections() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Section section : sectionManager.getSections()) {
            List<String> fields = new ArrayList<>();
            fields.add(section.getSectionId());
            fields.add(section.getSectionCourse() == null ? "" : section.getSectionCourse().getCourseCode());
            Academician instructor = section.getInstructor();
            // An instructor that is not in the system cannot be loaded again.
            boolean known = instructor != null && loginManager.getUsers().containsKey(instructor.getId());
            fields.add(known ? instructor.getId() : "");
            fields.add(String.valueOf(section.getQuota()));
            fields.add(String.valueOf(section.getEnrolledCount()));
            fields.add(section.getSectionClassroom() == null ? "" : section.getSectionClassroom().getRoomId());
            fields.add(section.getSemester() == null ? "" : section.getSemester().getName());
            for (TimeSlot timeSlot : section.getTimeSlots()) {
                fields.add(timeSlot.getDay().name());
                fields.add(timeSlot.getStartHour().toString());
                fields.add(timeSlot.getEndHour().toString());
            }
            lines.add(toLine(fields.toArray(new String[0])));
        }
        write("sections.txt", lines);
    }

    private void loadSections(Map<String, Course> courses, Map<String, Classroom> classrooms, Map<String, Semester> semesters) throws IOException {
        for (String[] fields : read("sections.txt")) {
            Course course = fields[1].isEmpty() ? null : find(courses, fields[1], "course");
            Classroom classroom = fields[5].isEmpty() ? null : find(classrooms, fields[5], "classroom");
            Semester semester = fields[6].isEmpty() ? null : find(semesters, fields[6], "semester");
            Academician instructor = fields[2].isEmpty() ? null : findAcademician(fields[2]);

            Section section = new Section(fields[0], course, instructor, Integer.parseInt(fields[3]), classroom, semester);
            section.setEnrolledCount(Integer.parseInt(fields[4]));
            for (int i = 7; i < fields.length; i += 3) {
                section.getTimeSlots().add(new TimeSlot(Day.valueOf(fields[i]), LocalTime.parse(fields[i + 1]), LocalTime.parse(fields[i + 2])));
            }
            sectionManager.getSections().add(section);
        }
    }

    // grades.txt -> studentId;courseCode;grade
    private void saveGrades() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Person person : loginManager.getUsers().values()) {
            if (person instanceof Student student) {
                for (Map.Entry<Course, LetterGrade> entry : student.getCompletedCourses().entrySet()) {
                    lines.add(toLine(student.getId(), entry.getKey().getCourseCode(), entry.getValue().name()));
                }
            }
        }
        write("grades.txt", lines);
    }

    private void loadGrades(Map<String, Course> courses) throws IOException {
        for (String[] fields : read("grades.txt")) {
            findStudent(fields[0]).getCompletedCourses().put(find(courses, fields[1], "course"), LetterGrade.valueOf(fields[2]));
        }
    }

    // enrollments.txt -> enrollmentID;studentId;sectionId;dateOfEnrollment;status;grade (grade is empty until it is entered)
    private void saveEnrollments() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Enrollment enrollment : enrollmentManager.getEnrollments()) {
            String studentId = enrollment.getStudent().getId();
            String sectionId = enrollment.getSection().getSectionId();
            // Enrollments of deleted sections and students are not saved.
            if (sectionManager.searchSection(sectionId) != null && loginManager.getUsers().containsKey(studentId)) {
                lines.add(toLine(enrollment.getEnrollmentID(), studentId, sectionId,
                        enrollment.getDateOfEnrollment().toString(), enrollment.getStatus().name(),
                        enrollment.getGrade() == null ? "" : enrollment.getGrade().name()));
            }
        }
        write("enrollments.txt", lines);
    }

    private void loadEnrollments() throws IOException {
        for (String[] fields : read("enrollments.txt")) {
            Student student = findStudent(fields[1]);
            Section section = sectionManager.searchSection(fields[2]);
            if (section == null) {
                throw new IOException("Unknown section in the files: " + fields[2]);
            }
            Enrollment enrollment = new Enrollment(fields[0], student, section,
                    LocalDateTime.parse(fields[3]), EnrollmentStatus.valueOf(fields[4]));
            // Files saved before the grade was added have only 5 fields.
            if (fields.length > 5 && !fields[5].isEmpty()) {
                enrollment.setGrade(LetterGrade.valueOf(fields[5]));
            }
            enrollmentManager.getEnrollments().add(enrollment);
            // Dropped and completed enrollments are kept only as history.
            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE || enrollment.getStatus() == EnrollmentStatus.WAITLISTED) {
                student.getCurrentEnrollments().add(enrollment);
            }
        }
    }

    // departments.txt -> DEPARTMENT;name or PERSON;id;department or COURSE;courseCode;department
    private void saveDepartments() throws IOException {
        List<String> lines = new ArrayList<>();
        for (String department : sectionManager.getDepartments()) {
            lines.add(toLine("DEPARTMENT", department));
        }
        for (Person person : loginManager.getUsers().values()) {
            if (person instanceof Student student && !student.getDepartment().isEmpty()) {
                lines.add(toLine("PERSON", person.getId(), student.getDepartment()));
            } else if (person instanceof Academician academician && !academician.getDepartment().isEmpty()) {
                lines.add(toLine("PERSON", person.getId(), academician.getDepartment()));
            }
        }
        for (Course course : sectionManager.getCourses()) {
            if (!course.getDepartment().isEmpty()) {
                lines.add(toLine("COURSE", course.getCourseCode(), course.getDepartment()));
            }
        }
        write("departments.txt", lines);
    }

    private void loadDepartments(Map<String, Course> courses) throws IOException {
        if (!Files.exists(folder.resolve("departments.txt"))) {
            return; // saved before the departments were added
        }
        for (String[] fields : read("departments.txt")) {
            if (fields[0].equals("DEPARTMENT")) {
                sectionManager.getDepartments().add(fields[1]);
            } else if (fields[0].equals("COURSE")) {
                find(courses, fields[1], "course").setDepartment(fields[2]);
            } else if (loginManager.getUsers().get(fields[1]) instanceof Academician academician) {
                academician.setDepartment(fields[2]);
            } else {
                findStudent(fields[1]).setDepartment(fields[2]);
            }
        }
    }

    // minyears.txt -> courseCode;minYear (only the courses that have a year rule)
    private void saveMinYears() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Course course : sectionManager.getCourses()) {
            if (course.getMinYear() > 0) {
                lines.add(toLine(course.getCourseCode(), String.valueOf(course.getMinYear())));
            }
        }
        write("minyears.txt", lines);
    }

    private void loadMinYears(Map<String, Course> courses) throws IOException {
        if (!Files.exists(folder.resolve("minyears.txt"))) {
            return; // saved before the year rule was added
        }
        for (String[] fields : read("minyears.txt")) {
            find(courses, fields[0], "course").setMinYear(Integer.parseInt(fields[1]));
        }
    }

    private Student findStudent(String id) throws IOException {
        if (loginManager.getUsers().get(id) instanceof Student student) {
            return student;
        }
        throw new IOException("Unknown student in the files: " + id);
    }

    private Academician findAcademician(String id) throws IOException {
        if (loginManager.getUsers().get(id) instanceof Academician academician) {
            return academician;
        }
        throw new IOException("Unknown academician in the files: " + id);
    }

    private <T> T find(Map<String, T> map, String key, String type) throws IOException {
        T value = map.get(key);
        if (value == null) {
            throw new IOException("Unknown " + type + " in the files: " + key);
        }
        return value;
    }

    private void write(String fileName, List<String> lines) throws IOException {
        Files.write(folder.resolve(fileName), lines);
    }

    private List<String[]> read(String fileName) throws IOException {
        List<String[]> records = new ArrayList<>();
        for (String line : Files.readAllLines(folder.resolve(fileName))) {
            if (!line.isEmpty()) {
                String[] fields = line.split(SEPARATOR, -1);
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = decode(fields[i]);
                }
                records.add(fields);
            }
        }
        return records;
    }

    private String toLine(String... fields) {
        List<String> encoded = new ArrayList<>();
        for (String field : fields) {
            encoded.add(field == null ? "" : encode(field));
        }
        return String.join(SEPARATOR, encoded);
    }

    // A ';' or a new line inside a value (for example in a password) would break the file format.
    private String encode(String field) {
        return field.replace("%", "%25").replace(";", "%3B").replace("\n", "%0A").replace("\r", "%0D");
    }

    private String decode(String field) {
        return field.replace("%0D", "\r").replace("%0A", "\n").replace("%3B", ";").replace("%25", "%");
    }
}
