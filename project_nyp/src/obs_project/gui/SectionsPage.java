package obs_project.gui;

import obs_project.Academician;
import obs_project.Classroom;
import obs_project.Course;
import obs_project.Day;
import obs_project.Enrollment;
import obs_project.EnrollmentStatus;
import obs_project.LetterGrade;
import obs_project.Person;
import obs_project.PrerequisiteChecker;
import obs_project.Section;
import obs_project.Semester;
import obs_project.Student;
import obs_project.TimeSlot;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — only the buttons of the role are shown, semester tabs, passed courses and department editing were added
// Course search. Students enroll and drop here, the admin edits the sections in the same page.
public class SectionsPage extends Page {
    private final JTextField codeField = Ui.textField(9);
    private final JTextField instructorField = Ui.textField(10);
    private final JTextField departmentField = Ui.textField(10);
    private final JComboBox<Day> dayBox = Ui.comboBox(Day::name);
    private final JComboBox<Semester> semesterBox = Ui.comboBox(Semester::getName);
    private final SoftTable<Section> table;
    private final JPanel semesterTabs = Ui.row();
    private final JLabel registrationLabel = Ui.label("", Font.PLAIN, 13, Ui.MUTED);
    private boolean refreshing;

    public SectionsPage(AppContext app, Person user) {
        super(app, user, "Course search", "Search by course code, instructor or day");
        table = new SoftTable<>(new String[]{"Section", "Course", "Cr.", "Instructor", "Time", "Room", "Seats", "Semester", user instanceof Student ? "My status" : "Department"},
                new int[]{95, 180, 35, 105, 160, 55, 60, 110, 100},
                section -> new Object[]{section.getSectionId(),
                        section.getSectionCourse().getCourseCode() + " " + section.getSectionCourse().getTitle(),
                        section.getSectionCourse().getCredits(), fullName(section.getInstructor()), timeText(section),
                        section.getSectionClassroom() == null ? "-" : section.getSectionClassroom().getRoomId(),
                        section.getEnrolledCount() + " / " + section.getQuota(), section.getSemester().getName(),
                        user instanceof Student ? statusText(section) : departmentText(section.getSectionCourse())});

        dayBox.addItem(null);
        for (Day day : Day.values()) {
            dayBox.addItem(day);
        }
        dayBox.addActionListener(e -> filter());
        semesterBox.addActionListener(e -> filter());
        onTextChange(codeField, this::filter);
        onTextChange(instructorField, this::filter);
        onTextChange(departmentField, this::filter);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        JPanel filters = Ui.row(text("Code"), codeField, text("Instructor"), instructorField, text("Day"), dayBox);
        if (student() != null) {
            // A student sees one semester at a time.
            header.add(semesterTabs, BorderLayout.SOUTH);
            filters.add(registrationLabel);
        } else {
            filters.add(text("Semester"));
            filters.add(semesterBox);
        }
        if (admin() != null) {
            filters.add(Ui.row(text("Department"), departmentField)); // stay together on a narrow window
        }
        center.add(filters, BorderLayout.NORTH);
        center.add(table);
        add(center);

        Ui.RoundButton enroll = Ui.primary("Enroll");
        Ui.RoundButton waitlist = Ui.secondary("Join waitlist");
        Ui.RoundButton drop = Ui.secondary("Drop");
        Ui.RoundButton addButton = Ui.primary("Add section");
        Ui.RoundButton edit = Ui.secondary("Edit");
        Ui.RoundButton delete = Ui.secondary("Delete");
        enroll.addActionListener(e -> withSection(section -> change(this, "Enrolled in " + section.getSectionId(),
                () -> app.getEnrollmentManager().enroll(student(), section))));
        waitlist.addActionListener(e -> withSection(section -> change(this, "Added to the waitlist of " + section.getSectionId(),
                () -> app.getEnrollmentManager().joinWaitlist(student(), section))));
        drop.addActionListener(e -> withSection(this::drop));
        addButton.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> withSection(this::openForm));
        delete.addActionListener(e -> withSection(section -> FormDialog.confirm(this, "Delete section",
                "Section " + section.getSectionId() + " and its enrollments will be deleted.\nThis cannot be undone.", "Delete",
                () -> change(this, "Section deleted", () -> admin().deleteSection(section)))));
        // Only the buttons of the role are shown; an academician can only search.
        if (student() != null) {
            add(Ui.row(enroll, waitlist, drop), BorderLayout.SOUTH);
        } else if (admin() != null) {
            add(Ui.row(addButton, edit, delete), BorderLayout.SOUTH);
        }
    }

    private javax.swing.JLabel text(String text) {
        return Ui.label(text, Font.BOLD, 12, Ui.MUTED);
    }

    private void withSection(java.util.function.Consumer<Section> action) {
        Section section = table.requireSelected("Select a section first!");
        if (section != null) {
            action.accept(section);
        }
    }

    private void drop(Section section) {
        Enrollment enrollment = findEnrollment(section);
        if (enrollment == null) {
            Toast.error(this, "You are not enrolled in this section!");
            return;
        }
        change(this, "Dropped " + section.getSectionId(), () -> app.getEnrollmentManager().drop(enrollment));
    }

    private Enrollment findEnrollment(Section section) {
        if (student() != null) {
            for (Enrollment enrollment : student().getCurrentEnrollments()) {
                if (enrollment.getSection() == section) {
                    return enrollment;
                }
            }
        }
        return null;
    }

    private String statusText(Section section) {
        Enrollment enrollment = findEnrollment(section);
        if (enrollment != null) {
            if (enrollment.getStatus() == EnrollmentStatus.WAITLISTED) {
                return "Waiting";
            }
            return enrollment.getGrade() == null ? "Enrolled" : "Enrolled (" + enrollment.getGrade() + ")";
        }
        // A finished course is not in the current enrollments any more.
        for (Map.Entry<Course, LetterGrade> entry : student().getCompletedCourses().entrySet()) {
            if (entry.getKey().getCourseCode().equals(section.getSectionCourse().getCourseCode())) {
                return resultText(entry.getValue());
            }
        }
        return "";
    }

    @Override
    public void refresh() {
        refreshing = true;
        Object selected = semesterBox.getSelectedItem();
        semesterBox.removeAllItems();
        if (student() == null) {
            semesterBox.addItem(null); // all semesters
        }
        for (Semester semester : app.getSectionManager().getSemesters()) {
            semesterBox.addItem(semester);
        }
        semesterBox.setSelectedItem(selected == null && student() != null ? firstSemester() : selected);
        refreshing = false;
        filter();
    }

    // The semester with open registration, otherwise the first one.
    private Semester firstSemester() {
        List<Semester> semesters = app.getSectionManager().getSemesters();
        PrerequisiteChecker checker = new PrerequisiteChecker();
        for (Semester semester : semesters) {
            if (checker.isRegistrationOpen(semester)) {
                return semester;
            }
        }
        return semesters.isEmpty() ? null : semesters.get(0);
    }

    private void showSemesterTabs() {
        Semester selected = (Semester) semesterBox.getSelectedItem();
        semesterTabs.removeAll();
        for (Semester semester : app.getSectionManager().getSemesters()) {
            Ui.RoundButton tab = semester == selected ? Ui.primary(semester.getName()) : Ui.secondary(semester.getName());
            tab.addActionListener(e -> semesterBox.setSelectedItem(semester));
            semesterTabs.add(tab);
        }
        semesterTabs.revalidate();
        semesterTabs.repaint();
        registrationLabel.setText(selected == null ? "There are no semesters yet" : RegistrationPage.registrationText(selected));
    }

    private void filter() {
        if (refreshing) {
            return;
        }
        if (student() != null) {
            showSemesterTabs();
        }
        String code = searchText(codeField.getText().trim());
        String instructor = searchText(instructorField.getText().trim());
        String department = searchText(departmentField.getText().trim());
        Day day = (Day) dayBox.getSelectedItem();
        Semester semester = (Semester) semesterBox.getSelectedItem();
        List<Section> found = new ArrayList<>();
        for (Section section : app.getSectionManager().getSections()) {
            // Only the admin sees the courses of every department.
            if ((admin() != null || section.getSectionCourse().isOpenTo(departmentOf(user)))
                    && searchText(departmentText(section.getSectionCourse())).contains(department)
                    && searchText(section.getSectionCourse().getCourseCode()).contains(code)
                    && searchText(fullName(section.getInstructor())).contains(instructor)
                    && (day == null || isOnDay(section, day))
                    && (semester == null || section.getSemester() == semester)) {
                found.add(section);
            }
        }
        table.setItems(found);
    }

    private boolean isOnDay(Section section, Day day) {
        for (TimeSlot slot : section.getTimeSlots()) {
            if (slot.getDay() == day) {
                return true;
            }
        }
        return false;
    }

    // section is null when a new one is added.
    private void openForm(Section section) {
        FormDialog dialog = new FormDialog(this, section == null ? "Add section" : "Edit section " + section.getSectionId());
        JTextField idField = Ui.textField(20);
        JTextField quotaField = Ui.textField(20);
        JComboBox<Course> courseBox = Ui.comboBox(course -> course.getCourseCode() + " " + course.getTitle() + " - " + departmentText(course));
        JComboBox<Academician> academicianBox = Ui.comboBox(academician -> fullName(academician) + " (" + academician.getId() + ") " + academician.getDepartment());
        JComboBox<Classroom> roomBox = Ui.comboBox(room -> room.getRoomId() + " (" + room.getCapacity() + " seats)");
        JComboBox<Semester> formSemesterBox = Ui.comboBox(Semester::getName);
        app.getSectionManager().getCourses().forEach(courseBox::addItem);
        app.getSectionManager().getSemesters().forEach(formSemesterBox::addItem);
        academicianBox.addItem(null);
        for (Person person : app.getLoginManager().getUsers().values()) {
            if (person instanceof Academician academician) {
                academicianBox.addItem(academician);
            }
        }
        roomBox.addItem(null);
        app.getSectionManager().getClassrooms().forEach(roomBox::addItem);

        ArrayList<TimeSlot> slots = section == null ? new ArrayList<>() : section.getTimeSlots();
        ArrayList<SlotRow> slotRows = new ArrayList<>();
        JPanel slotPanel = new JPanel();
        slotPanel.setOpaque(false);
        slotPanel.setLayout(new javax.swing.BoxLayout(slotPanel, javax.swing.BoxLayout.Y_AXIS));
        for (int i = 0; i < Math.max(3, slots.size()); i++) {
            SlotRow row = new SlotRow(i < slots.size() ? slots.get(i) : null);
            slotRows.add(row);
            slotPanel.add(Ui.row(row.dayBox, row.startBox, row.endBox));
        }

        if (section != null) {
            idField.setText(section.getSectionId());
            idField.setEnabled(false);
            quotaField.setText(String.valueOf(section.getQuota()));
            courseBox.setSelectedItem(section.getSectionCourse());
            academicianBox.setSelectedItem(section.getInstructor());
            roomBox.setSelectedItem(section.getSectionClassroom());
            formSemesterBox.setSelectedItem(section.getSemester());
        }
        // The department belongs to the course, so it follows the selected course.
        JComboBox<String> departmentBox = Ui.departmentBox(app.getSectionManager().getDepartments(), "Common (every department)",
                section == null ? "" : section.getSectionCourse().getDepartment());
        courseBox.addActionListener(e -> departmentBox.setSelectedItem(((Course) courseBox.getSelectedItem()).getDepartment()));
        dialog.addRow("Section id", idField);
        dialog.addRow("Course", courseBox);
        if (section != null) {
            departmentBox.setToolTipText("Changes the department of the course, so its other sections change too");
            dialog.addRow("Course department", departmentBox);
        }
        dialog.addRow("Instructor", academicianBox);
        dialog.addRow("Quota", quotaField);
        dialog.addRow("Classroom", roomBox);
        dialog.addRow("Semester", formSemesterBox);
        dialog.addRow("Time slots", slotPanel);
        dialog.open("Save", () -> change(dialog, "Section saved", () -> {
            Course course = (Course) courseBox.getSelectedItem();
            Academician academician = (Academician) academicianBox.getSelectedItem();
            Classroom room = (Classroom) roomBox.getSelectedItem();
            Semester semester = (Semester) formSemesterBox.getSelectedItem();
            int quota = parseNumber(quotaField.getText(), "Quota");
            ArrayList<TimeSlot> newSlots = new ArrayList<>();
            for (SlotRow row : slotRows) {
                if (row.dayBox.getSelectedItem() != null) {
                    newSlots.add(new TimeSlot((Day) row.dayBox.getSelectedItem(), (LocalTime) row.startBox.getSelectedItem(), (LocalTime) row.endBox.getSelectedItem()));
                }
            }
            if (section == null) {
                admin().createSection(idField.getText().trim(), course, academician, quota, room, semester, newSlots);
            } else {
                updateSection(section, course, (String) departmentBox.getSelectedItem(), academician, quota, room, semester, newSlots);
            }
        }));
    }

    // Changes the section and the department of its course together. If one of them is not possible, nothing changes.
    private void updateSection(Section section, Course course, String department, Academician academician, int quota,
                               Classroom room, Semester semester, ArrayList<TimeSlot> slots) {
        String oldDepartment = course.getDepartment();
        Academician oldAcademician = section.getInstructor();
        try {
            if (!department.equals(oldDepartment)) {
                section.setInstructor(academician); // the new instructor is checked with the new department
                admin().updateCourse(course, course.getTitle(), course.getCredits(), new ArrayList<>(course.getPrerequisites()), department);
            }
            admin().updateSection(section, course, academician, quota, room, semester, slots);
        } catch (IllegalArgumentException | IllegalStateException e) {
            course.setDepartment(oldDepartment);
            section.setInstructor(oldAcademician);
            throw e;
        }
    }

    // One line of the time slot editor; "-" as the day means the line is not used.
    private static class SlotRow {
        private final JComboBox<Day> dayBox = Ui.comboBox(Day::name);
        private final JComboBox<LocalTime> startBox = Ui.comboBox(LocalTime::toString);
        private final JComboBox<LocalTime> endBox = Ui.comboBox(LocalTime::toString);

        private SlotRow(TimeSlot slot) {
            dayBox.addItem(null);
            for (Day day : Day.values()) {
                dayBox.addItem(day);
            }
            fill(startBox, slot == null ? LocalTime.of(9, 0) : slot.getStartHour());
            fill(endBox, slot == null ? LocalTime.of(12, 0) : slot.getEndHour());
            if (slot != null) {
                dayBox.setSelectedItem(slot.getDay());
            }
        }

        private void fill(JComboBox<LocalTime> box, LocalTime selected) {
            boolean listed = false;
            for (LocalTime time = LocalTime.of(8, 0); time.isBefore(LocalTime.of(22, 0)); time = time.plusMinutes(30)) {
                box.addItem(time);
                listed |= time.equals(selected);
            }
            if (!listed) {
                box.addItem(selected);
            }
            box.setSelectedItem(selected);
        }
    }
}
