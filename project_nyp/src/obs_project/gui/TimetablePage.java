package obs_project.gui;

import obs_project.Day;
import obs_project.Enrollment;
import obs_project.EnrollmentStatus;
import obs_project.Person;
import obs_project.Section;
import obs_project.Semester;
import obs_project.TimeSlot;
import obs_project.TimetableConflictChecker;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalTime;
import java.util.ArrayList;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Weekly grid: the active enrollments of a student or the sections of an academician.
public class TimetablePage extends Page {
    private static final Color[] COLORS = {new Color(0xDCE8FB), new Color(0xDDF2E6), new Color(0xFCE9D4), new Color(0xE9E1F8), new Color(0xD8F0F3)};

    private final JComboBox<Semester> semesterBox = Ui.comboBox(Semester::getName);
    private final JLabel info = Ui.label("", Font.PLAIN, 13, Ui.MUTED);
    private final Grid grid = new Grid();
    private boolean refreshing;

    public TimetablePage(AppContext app, Person user) {
        super(app, user, "My timetable", "Conflicting sections are shown in red");
        semesterBox.addActionListener(e -> showSemester());
        header.add(Ui.row(semesterBox, info), BorderLayout.SOUTH);
        add(grid);
    }

    @Override
    public void refresh() {
        refreshing = true;
        Object selected = semesterBox.getSelectedItem();
        semesterBox.removeAllItems();
        app.getSectionManager().getSemesters().forEach(semesterBox::addItem);
        if (selected != null) {
            semesterBox.setSelectedItem(selected);
        } else if (!mySections().isEmpty()) {
            semesterBox.setSelectedItem(mySections().get(0).getSemester());
        }
        refreshing = false;
        showSemester();
    }

    private ArrayList<Section> mySections() {
        ArrayList<Section> sections = new ArrayList<>();
        if (student() != null) {
            for (Enrollment enrollment : student().getCurrentEnrollments()) {
                if (enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                    sections.add(enrollment.getSection());
                }
            }
        } else if (academician() != null) {
            sections.addAll(academician().getSections());
        }
        return sections;
    }

    private void showSemester() {
        if (refreshing) {
            return;
        }
        ArrayList<Section> sections = mySections();
        sections.removeIf(section -> section.getSemester() != semesterBox.getSelectedItem());
        int credits = 0;
        for (Section section : sections) {
            credits += section.getSectionCourse().getCredits();
        }
        grid.sections = sections;
        info.setText(sections.size() + " sections, " + credits + " credits");
        grid.repaint();
    }

    private static class Grid extends JComponent {
        private static final int LEFT = 52;
        private static final int TOP = 30;

        private final TimetableConflictChecker checker = new TimetableConflictChecker();
        private ArrayList<Section> sections = new ArrayList<>();

        private Grid() {
            setPreferredSize(new Dimension(600, 400));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int firstHour = 9;
            int lastHour = 18;
            for (Section section : sections) {
                for (TimeSlot slot : section.getTimeSlots()) {
                    firstHour = Math.min(firstHour, slot.getStartHour().getHour());
                    lastHour = Math.max(lastHour, slot.getEndHour().getHour() + (slot.getEndHour().getMinute() > 0 ? 1 : 0));
                }
            }
            double dayWidth = (getWidth() - LEFT) / (double) Day.values().length;
            double hourHeight = (getHeight() - TOP - 6) / (double) (lastHour - firstHour);

            g2.setFont(Ui.font(Font.BOLD, 13));
            g2.setColor(Ui.MUTED);
            for (Day day : Day.values()) {
                int textWidth = g2.getFontMetrics().stringWidth(day.name());
                g2.drawString(day.name(), (int) (LEFT + dayWidth * (day.ordinal() + 0.5) - textWidth / 2.0), 18);
            }
            g2.setFont(Ui.font(Font.PLAIN, 11));
            for (int hour = firstHour; hour <= lastHour; hour++) {
                int y = (int) (TOP + (hour - firstHour) * hourHeight);
                g2.setColor(Ui.LINE);
                g2.drawLine(LEFT, y, getWidth(), y);
                g2.setColor(Ui.MUTED);
                g2.drawString(String.format("%02d:00", hour), 6, y + 4);
            }

            for (int i = 0; i < sections.size(); i++) {
                Section section = sections.get(i);
                for (TimeSlot slot : section.getTimeSlots()) {
                    // Overlapping blocks are drawn next to each other.
                    int before = countOverlaps(slot, 0, i);
                    int all = before + 1 + countOverlaps(slot, i + 1, sections.size());
                    double width = (dayWidth - 8) / all;
                    int x = (int) (LEFT + dayWidth * slot.getDay().ordinal() + 4 + before * width);
                    int y = (int) (TOP + (hours(slot.getStartHour()) - firstHour) * hourHeight) + 2;
                    int height = (int) ((hours(slot.getEndHour()) - hours(slot.getStartHour())) * hourHeight) - 4;
                    drawBlock(g2, section, slot, x, y, (int) width - 3, height, hasConflict(section) && all > 1, COLORS[i % COLORS.length]);
                }
            }
            g2.dispose();
        }

        private void drawBlock(Graphics2D g, Section section, TimeSlot slot, int x, int y, int width, int height, boolean conflict, Color color) {
            Graphics2D g2 = (Graphics2D) g.create(x, y, Math.max(width, 1), Math.max(height, 1));
            g2.setColor(conflict ? new Color(0xF8CFCC) : color);
            g2.fillRoundRect(0, 0, width, height, 18, 18);
            if (conflict) {
                g2.setColor(Ui.RED);
                g2.drawRoundRect(0, 0, width - 1, height - 1, 18, 18);
            }
            g2.setColor(Ui.INK);
            g2.setFont(Ui.font(Font.BOLD, 12));
            g2.drawString(section.getSectionId(), 10, 18);
            g2.setFont(Ui.font(Font.PLAIN, 11));
            g2.drawString(section.getSectionCourse().getTitle(), 10, 34);
            String room = section.getSectionClassroom() == null ? "" : "  " + section.getSectionClassroom().getRoomId();
            g2.drawString(slot.getStartHour() + "-" + slot.getEndHour() + room, 10, 50);
            g2.dispose();
        }

        private int countOverlaps(TimeSlot slot, int from, int to) {
            int count = 0;
            for (int i = from; i < to; i++) {
                for (TimeSlot other : sections.get(i).getTimeSlots()) {
                    if (TimetableConflictChecker.overlaps(slot, other)) {
                        count++;
                    }
                }
            }
            return count;
        }

        private boolean hasConflict(Section section) {
            for (Section other : sections) {
                if (other != section && checker.hasConflict(section, other)) {
                    return true;
                }
            }
            return false;
        }

        private double hours(LocalTime time) {
            return time.getHour() + time.getMinute() / 60.0;
        }
    }
}
