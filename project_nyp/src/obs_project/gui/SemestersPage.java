package obs_project.gui;

import obs_project.Person;
import obs_project.Section;
import obs_project.Semester;

import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.LocalDateTime;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — registration times were moved to RegistrationPage, renaming was added
// Adds, renames and ends semesters. The registration times are set on the registration page.
public class SemestersPage extends Page {
    private final SoftTable<Semester> table = new SoftTable<>(new String[]{"Semester", "Sections", "Registration"},
            new int[]{200, 90, 320}, semester -> new Object[]{semester.getName(), countSections(semester), RegistrationPage.registrationText(semester)});

    public SemestersPage(AppContext app, Person user) {
        super(app, user, "Semesters", "Registration times are set on the Registration page");
        add(table);
        Ui.RoundButton addButton = Ui.primary("Add semester");
        Ui.RoundButton edit = Ui.secondary("Edit");
        Ui.RoundButton end = Ui.secondary("End semester");
        addButton.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            Semester semester = table.requireSelected("Select a semester first!");
            if (semester != null) {
                openForm(semester);
            }
        });
        end.addActionListener(e -> endSelected());
        add(Ui.row(addButton, edit, end), BorderLayout.SOUTH);
    }

    private int countSections(Semester semester) {
        int count = 0;
        for (Section section : app.getSectionManager().getSections()) {
            if (section.getSemester() == semester) {
                count++;
            }
        }
        return count;
    }

    private void endSelected() {
        Semester semester = table.requireSelected("Select a semester first!");
        if (semester != null) {
            FormDialog.confirm(this, "End " + semester.getName(),
                    "Graded courses will move to the transcripts and waiting students will be dropped.\nThis cannot be undone.", "End semester",
                    () -> change(this, semester.getName() + " ended", () -> admin().endSemester(semester)));
        }
    }

    // semester is null when a new one is added.
    private void openForm(Semester semester) {
        FormDialog dialog = new FormDialog(this, semester == null ? "Add semester" : "Edit semester");
        JTextField nameField = Ui.textField(20);
        if (semester != null) {
            nameField.setText(semester.getName());
        }
        dialog.addRow("Name", nameField);
        dialog.open("Save", () -> change(dialog, semester == null ? "Semester saved, now set its registration time" : "Semester saved", () -> {
            if (semester != null) {
                admin().renameSemester(semester, nameField.getText().trim());
                return;
            }
            LocalDateTime now = LocalDateTime.now(); // the same start and end: registration is closed until it is set
            admin().addSemester(new Semester(nameField.getText().trim(), now, now));
        }));
    }

    @Override
    public void refresh() {
        table.setItems(app.getSectionManager().getSemesters());
    }
}
