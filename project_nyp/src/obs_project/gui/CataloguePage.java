package obs_project.gui;

import obs_project.Classroom;
import obs_project.Course;
import obs_project.Person;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 25.12.2026 — departments, editing of classrooms and the minimum year were added
public class CataloguePage extends Page {
    private final SoftTable<Course> courseTable = new SoftTable<>(new String[]{"Code", "Title", "Credits", "Min year", "Department", "Prerequisites"}, new int[]{75, 150, 50, 60, 115, 85},
            course -> new Object[]{course.getCourseCode(), course.getTitle(), course.getCredits(),
                    course.getMinYear() == 0 ? "-" : course.getMinYear(), departmentText(course), prerequisiteText(course)});
    private final SoftTable<Classroom> roomTable = new SoftTable<>(new String[]{"Room", "Capacity", "Building"}, new int[]{80, 70, 130},
            room -> new Object[]{room.getRoomId(), room.getCapacity(), room.getBuilding()});

    private final SoftTable<String> departmentTable = new SoftTable<>(new String[]{"Department"}, new int[]{280}, department -> new Object[]{department});

    public CataloguePage(AppContext app, Person user) {
        super(app, user, "Courses and rooms", "A course without a department is common, every department can take it");
        Ui.RoundButton addCourse = Ui.primary("Add course");
        Ui.RoundButton editCourse = Ui.secondary("Edit");
        Ui.RoundButton deleteCourse = Ui.secondary("Delete");
        addCourse.addActionListener(e -> openCourseForm(null));
        editCourse.addActionListener(e -> {
            Course course = courseTable.requireSelected("Select a course first!");
            if (course != null) {
                openCourseForm(course);
            }
        });
        deleteCourse.addActionListener(e -> {
            Course course = courseTable.requireSelected("Select a course first!");
            if (course != null) {
                FormDialog.confirm(this, "Delete course", course.getCourseCode() + " " + course.getTitle() + " will be deleted.", "Delete",
                        () -> change(this, "Course deleted", () -> admin().deleteCourse(course)));
            }
        });

        Ui.RoundButton addRoom = Ui.primary("Add room");
        Ui.RoundButton editRoom = Ui.secondary("Edit");
        Ui.RoundButton deleteRoom = Ui.secondary("Delete");
        addRoom.addActionListener(e -> openRoomForm(null));
        editRoom.addActionListener(e -> {
            Classroom room = roomTable.requireSelected("Select a classroom first!");
            if (room != null) {
                openRoomForm(room);
            }
        });
        deleteRoom.addActionListener(e -> {
            Classroom room = roomTable.requireSelected("Select a classroom first!");
            if (room != null) {
                FormDialog.confirm(this, "Delete classroom", "Classroom " + room.getRoomId() + " will be deleted.", "Delete",
                        () -> change(this, "Classroom deleted", () -> admin().deleteClassroom(room)));
            }
        });

        JPanel both = new JPanel(new GridLayout(1, 2, 24, 0));
        both.setOpaque(false);
        both.add(part("Courses", courseTable, Ui.row(addCourse, editCourse, deleteCourse)));
        Ui.RoundButton addDepartment = Ui.primary("Add department");
        Ui.RoundButton editDepartment = Ui.secondary("Edit");
        Ui.RoundButton deleteDepartment = Ui.secondary("Delete");
        addDepartment.addActionListener(e -> openDepartmentForm(null));
        editDepartment.addActionListener(e -> {
            String department = departmentTable.requireSelected("Select a department first!");
            if (department != null) {
                openDepartmentForm(department);
            }
        });
        deleteDepartment.addActionListener(e -> {
            String department = departmentTable.requireSelected("Select a department first!");
            if (department != null) {
                FormDialog.confirm(this, "Delete department", department + " will be deleted.", "Delete",
                        () -> change(this, "Department deleted", () -> admin().deleteDepartment(department)));
            }
        });
        JPanel right = new JPanel(new GridLayout(2, 1, 0, 12));
        right.setOpaque(false);
        right.add(part("Classrooms", roomTable, Ui.row(addRoom, editRoom, deleteRoom)));
        right.add(part("Departments", departmentTable, Ui.row(addDepartment, editDepartment, deleteDepartment)));
        both.add(right);
        add(both);
    }

    private JPanel part(String title, Component table, JPanel buttons) {
        JPanel part = new JPanel(new BorderLayout(0, 6));
        part.setOpaque(false);
        part.add(Ui.label(title, Font.BOLD, 15, Ui.INK), BorderLayout.NORTH);
        part.add(table);
        part.add(buttons, BorderLayout.SOUTH);
        return part;
    }

    private static String prerequisiteText(Course course) {
        ArrayList<String> codes = new ArrayList<>();
        for (Course prerequisite : course.getPrerequisites()) {
            codes.add(prerequisite.getCourseCode());
        }
        return codes.isEmpty() ? "-" : String.join(", ", codes);
    }

    // course is null when a new one is added.
    private void openCourseForm(Course course) {
        FormDialog dialog = new FormDialog(this, course == null ? "Add course" : "Edit course");
        JTextField codeField = Ui.textField(20);
        JTextField titleField = Ui.textField(20);
        JTextField creditsField = Ui.textField(20);
        DefaultListModel<Course> model = new DefaultListModel<>();
        for (Course other : app.getSectionManager().getCourses()) {
            if (other != course) {
                model.addElement(other);
            }
        }
        JList<Course> prerequisiteList = new JList<>(model);
        prerequisiteList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focused) {
                Course item = (Course) value;
                super.getListCellRendererComponent(list, item.getCourseCode() + " " + item.getTitle(), index, false, false);
                setBackground(selected ? Ui.SELECTED : Color.WHITE);
                setForeground(Ui.INK);
                setFont(Ui.font(Font.PLAIN, 13));
                return this;
            }
        });
        // A click selects or removes one course without holding Ctrl.
        prerequisiteList.setSelectionModel(new javax.swing.DefaultListSelectionModel() {
            private boolean clicked; // the list repeats the call while the mouse moves

            @Override
            public void setValueIsAdjusting(boolean adjusting) {
                super.setValueIsAdjusting(adjusting);
                if (!adjusting) {
                    clicked = false;
                }
            }

            @Override
            public void setSelectionInterval(int first, int last) {
                if (clicked) {
                    return;
                }
                clicked = getValueIsAdjusting();
                if (isSelectedIndex(first)) {
                    removeSelectionInterval(first, last);
                } else {
                    addSelectionInterval(first, last);
                }
            }
        });
        if (course != null) {
            codeField.setText(course.getCourseCode());
            codeField.setEnabled(false);
            titleField.setText(course.getTitle());
            creditsField.setText(String.valueOf(course.getCredits()));
            for (Course prerequisite : course.getPrerequisites()) {
                int index = model.indexOf(prerequisite);
                if (index >= 0) {
                    prerequisiteList.addSelectionInterval(index, index);
                }
            }
        }
        JScrollPane scroll = new JScrollPane(prerequisiteList);
        SoftTable.soften(scroll);
        scroll.setPreferredSize(new Dimension(240, 110));
        dialog.addRow("Code", codeField);
        dialog.addRow("Title", titleField);
        dialog.addRow("Credits", creditsField);
        JComboBox<String> departmentBox = Ui.departmentBox(app.getSectionManager().getDepartments(), "Common (every department)", course == null ? "" : course.getDepartment());
        dialog.addRow("Department", departmentBox);
        JComboBox<Integer> minYearBox = Ui.comboBox(String::valueOf, "No year rule");
        minYearBox.addItem(null);
        for (int year = 1; year <= 4; year++) {
            minYearBox.addItem(year);
        }
        minYearBox.setSelectedItem(course == null || course.getMinYear() == 0 ? null : course.getMinYear());
        dialog.addRow("Minimum year", minYearBox);
        dialog.addRow("Prerequisites", scroll);
        dialog.open("Save", () -> change(dialog, "Course saved", () -> {
            int credits = parseNumber(creditsField.getText(), "Credits");
            String department = (String) departmentBox.getSelectedItem();
            int minYear = minYearBox.getSelectedItem() == null ? 0 : (Integer) minYearBox.getSelectedItem();
            ArrayList<Course> prerequisites = new ArrayList<>(prerequisiteList.getSelectedValuesList());
            if (course == null) {
                Course newCourse = new Course(codeField.getText().trim(), titleField.getText().trim(), credits);
                newCourse.getPrerequisites().addAll(prerequisites);
                newCourse.setDepartment(department);
                newCourse.setMinYear(minYear);
                admin().addCourse(newCourse);
            } else {
                admin().updateCourse(course, titleField.getText().trim(), credits, prerequisites, department);
                course.setMinYear(minYear); // set last, so nothing changes if the other values are wrong
            }
        }));
    }

    // department is null when a new one is added.
    private void openDepartmentForm(String department) {
        FormDialog dialog = new FormDialog(this, department == null ? "Add department" : "Edit department");
        JTextField nameField = Ui.textField(24);
        nameField.setText(department);
        dialog.addRow("Name", nameField);
        dialog.open("Save", () -> change(dialog, "Department saved", () -> {
            if (department == null) {
                admin().addDepartment(nameField.getText().trim());
            } else {
                admin().renameDepartment(department, nameField.getText().trim());
            }
        }));
    }

    // room is null when a new one is added.
    private void openRoomForm(Classroom room) {
        FormDialog dialog = new FormDialog(this, room == null ? "Add classroom" : "Edit classroom");
        JTextField idField = Ui.textField(20);
        JTextField capacityField = Ui.textField(20);
        JTextField buildingField = Ui.textField(20);
        if (room != null) {
            idField.setText(room.getRoomId());
            idField.setEnabled(false);
            capacityField.setText(String.valueOf(room.getCapacity()));
            buildingField.setText(room.getBuilding());
        }
        dialog.addRow("Room id", idField);
        dialog.addRow("Capacity", capacityField);
        dialog.addRow("Building", buildingField);
        dialog.open("Save", () -> change(dialog, "Classroom saved", () -> {
            int capacity = parseNumber(capacityField.getText(), "Capacity");
            String building = buildingField.getText().trim();
            if (room == null) {
                admin().addClassroom(new Classroom(idField.getText().trim(), capacity, building));
            } else {
                admin().updateClassroom(room, capacity, building);
            }
        }));
    }

    @Override
    public void refresh() {
        courseTable.setItems(app.getSectionManager().getCourses());
        roomTable.setItems(app.getSectionManager().getClassrooms());
        departmentTable.setItems(app.getSectionManager().getDepartments());
    }
}
