package obs_project.gui;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Rounded pop-up form. It stays open when saving fails, so the user can correct the values.
public class FormDialog extends JDialog {
    private final JPanel fields;
    private int rowCount;

    public FormDialog(Component owner, String title) {
        super(SwingUtilities.getWindowAncestor(owner), title, Dialog.ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Ui.Card card = new Ui.Card(36, 24);
        card.setLayout(new BorderLayout(0, 14));
        card.add(Ui.label(title, Font.BOLD, 19, Ui.INK), BorderLayout.NORTH);
        fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        card.add(fields);
        setContentPane(card);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void addRow(String text, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rowCount++;
        c.insets = new Insets(5, 0, 5, 14);
        c.anchor = GridBagConstraints.NORTHWEST;
        JLabel label = Ui.label(text, Font.BOLD, 12, Ui.MUTED);
        label.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 0, 0, 0));
        fields.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        fields.add(field, c);
    }

    // onSave returns true if the form can be closed.
    public void open(String saveText, BooleanSupplier onSave) {
        Ui.RoundButton cancel = Ui.secondary("Cancel");
        cancel.addActionListener(e -> dispose());
        Ui.RoundButton save = Ui.primary(saveText);
        save.addActionListener(e -> {
            if (onSave.getAsBoolean()) {
                dispose();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public static void confirm(Component owner, String title, String message, String yesText, Runnable onYes) {
        FormDialog dialog = new FormDialog(owner, title);
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 4));
        text.setOpaque(false);
        for (String line : message.split("\n")) {
            text.add(Ui.label(line, Font.PLAIN, 13, Ui.INK));
        }
        dialog.getContentPane().add(text, BorderLayout.CENTER);
        // Closed first, so an error message of the action is seen on the window behind.
        dialog.open(yesText, () -> {
            dialog.dispose();
            onYes.run();
            return true;
        });
    }
}
