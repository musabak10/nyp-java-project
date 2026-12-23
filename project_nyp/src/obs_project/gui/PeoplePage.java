package obs_project.gui;

import obs_project.Academician;
import obs_project.Person;
import obs_project.Student;
import obs_project.Transcript;

import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Code (Opus 5.6)
// The menu opens it twice: once for the students and once for the academicians.
public class PeoplePage extends Page {
    private final boolean students;
    private final SoftTable<Person> table;
    private final JTextField nameSearch = Ui.textField(12);
    private final JTextField departmentSearch = Ui.textField(12);

    public PeoplePage(AppContext app, Person user, boolean students) {
        super(app, user, students ? "Students" : "Academicians", students ? "Add, edit and remove students" : "Add, edit and remove academicians");
        this.students = students;
        table = new SoftTable<>(new String[]{"Id", "Name", "Surname", "Department", students ? "Year" : "Sections"}, new int[]{100, 160, 160, 220, 60},
                person -> new Object[]{person.getId(), person.getName(), person.getSurname(), departmentOf(person).isEmpty() ? "-" : departmentOf(person),
                        person instanceof Student student ? student.getYear() : ((Academician) person).getSections().size()});
        add(table);
        onTextChange(nameSearch, this::refresh);
        onTextChange(departmentSearch, this::refresh);
        header.add(Ui.row(Ui.label("Name or id", Font.BOLD, 12, Ui.MUTED), nameSearch,
                Ui.label("Department", Font.BOLD, 12, Ui.MUTED), departmentSearch), BorderLayout.SOUTH);
        Ui.RoundButton addButton = Ui.primary(students ? "Add student" : "Add academician");
        Ui.RoundButton edit = Ui.secondary("Edit");
        Ui.RoundButton remove = Ui.secondary("Remove");
        addButton.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            Person person = table.requireSelected("Select a person first!");
            if (person != null) {
                openForm(person);
            }
        });
        remove.addActionListener(e -> remove());
        add(Ui.row(addButton, edit, remove), BorderLayout.SOUTH);
    }

    static String role(Person person) {
        return person instanceof Student ? "Student" : person instanceof Academician ? "Academician" : "Admin";
    }

    private void remove() {
        Person person = table.requireSelected("Select a person first!");
        if (person == null) {
            return;
        }
        String effect = person instanceof Student ? "The student's enrollments and grades will be deleted too."
                : "The sections of this person will have no instructor.";
        FormDialog.confirm(this, "Remove " + fullName(person), effect + "\nThis cannot be undone.", "Remove",
                () -> change(this, fullName(person) + " removed", () -> admin().removeUser(person)));
    }

    // person is null when a new one is added.
    private void openForm(Person person) {
        FormDialog dialog = new FormDialog(this, (person == null ? "Add " : "Edit ") + (students ? "student" : "academician"));
        JTextField idField = Ui.textField(20);
        JTextField nameField = Ui.textField(20);
        JTextField surnameField = Ui.textField(20);
        JPasswordField passwordField = Ui.passwordField(20);
        JComboBox<Integer> yearBox = Ui.comboBox(String::valueOf);
        for (int year = 1; year <= 4; year++) {
            yearBox.addItem(year);
        }
        // The id is given by the system, so it cannot be changed.
        idField.setText(students ? admin().createStudentId() : admin().createAcademicianId());
        idField.setEnabled(false);
        dialog.addRow("Id", idField);
        dialog.addRow("Name", nameField);
        dialog.addRow("Surname", surnameField);
        dialog.addRow(person == null ? "Password" : "New password (optional)", passwordField);
        JComboBox<String> departmentBox = Ui.departmentBox(app.getSectionManager().getDepartments(), "No department", departmentOf(person));
        dialog.addRow("Department", departmentBox);
        if (students) {
            dialog.addRow("Year", yearBox);
        }
        if (person != null) {
            idField.setText(person.getId());
            nameField.setText(person.getName());
            surnameField.setText(person.getSurname());
            if (person instanceof Student student) {
                yearBox.setSelectedItem(student.getYear());
            }
        }
        dialog.open("Save", () -> change(dialog, "Saved with the id " + idField.getText(), () -> {
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String department = (String) departmentBox.getSelectedItem();
            if (person == null && students) {
                Student student = new Student(idField.getText(), name, surname, password, (Integer) yearBox.getSelectedItem(), new Transcript());
                student.setDepartment(department);
                admin().addStudent(student);
            } else if (person == null) {
                Academician academician = new Academician(idField.getText(), name, surname, password);
                academician.setDepartment(department);
                admin().addAcademician(academician);
            } else {
                if (name.isEmpty() || surname.isEmpty()) {
                    throw new IllegalArgumentException("Name and surname cannot be empty!");
                }
                admin().setDepartment(person, department); // checked first, so nothing changes if it is not possible
                person.setName(name);
                person.setSurname(surname);
                if (!password.isBlank()) {
                    person.setPassword(password);
                }
                if (person instanceof Student student) {
                    student.setYear((Integer) yearBox.getSelectedItem());
                }
            }
        }));
    }

    @Override
    public void refresh() {
        String name = searchText(nameSearch.getText().trim());
        String department = searchText(departmentSearch.getText().trim());
        List<Person> people = new ArrayList<>();
        for (Person person : app.getLoginManager().getUsers().values()) {
            boolean listed = students ? person instanceof Student : person instanceof Academician;
            if (listed && searchText(person.getId() + " " + fullName(person)).contains(name) && searchText(departmentOf(person)).contains(department)) {
                people.add(person);
            }
        }
        people.sort((first, second) -> first.getId().compareTo(second.getId()));
        table.setItems(people);
    }
}
