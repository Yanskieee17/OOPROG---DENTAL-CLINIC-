package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import util.UIUtils;

public class DateTimePanel extends JPanel {
    private final MainFrame frame;
    private JSpinner dateSpinner;
    private JPanel timePanel;
    private JButton nextBtn;

    public DateTimePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(UIUtils.createTitleLabel("Select Date and Time"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIUtils.BG_COLOR);

        JPanel datePanel = new JPanel(new FlowLayout());
        datePanel.setBackground(UIUtils.BG_COLOR);
        datePanel.add(new JLabel("Choose Date: "));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setPreferredSize(new Dimension(150, 30));
        datePanel.add(dateSpinner);

        dateSpinner.addChangeListener(e -> {
            try {
                Date d = (Date) dateSpinner.getValue();
                frame.selectedDate = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                regenerateTimeSlots();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date selected.");
            }
        });

        timePanel = new JPanel(new GridLayout(0, 4, 10, 10));
        timePanel.setBackground(UIUtils.BG_COLOR);
        timePanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        content.add(datePanel);
        content.add(new JLabel("Available Time Slots (Red = Taken):"));
        content.add(timePanel);

        // Bottom Bar
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UIUtils.BG_COLOR);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton backBtn = UIUtils.createStyledButton("← Back");
        backBtn.addActionListener(e -> frame.showPage("HOME"));

        nextBtn = UIUtils.createStyledButton("Next →");
        nextBtn.setEnabled(false); // Disabled until time is picked
        nextBtn.addActionListener(e -> frame.showPage("INFO"));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setBackground(UIUtils.BG_COLOR);
        rightBtns.add(nextBtn);

        bottom.add(backBtn, BorderLayout.WEST);
        bottom.add(rightBtns, BorderLayout.EAST);

        add(new JScrollPane(content), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        frame.selectedTime = "";
        nextBtn.setEnabled(false);
        if (frame.selectedDate == null) {
            frame.selectedDate = LocalDate.now();
            dateSpinner.setValue(java.sql.Date.valueOf(frame.selectedDate));
        }
        regenerateTimeSlots();
    }

    private void regenerateTimeSlots() {
        timePanel.removeAll();
        frame.selectedTime = "";
        nextBtn.setEnabled(false);

        LocalDate date = frame.selectedDate;
        DayOfWeek day = date.getDayOfWeek();
        boolean isWeekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);

        LocalTime start, end;
        int step;
        if (isWeekend) {
            start = LocalTime.of(9, 0);
            end = LocalTime.of(16, 0);
            step = 30;
        } else {
            start = LocalTime.of(9, 30);
            end = LocalTime.of(15, 30);
            step = 90;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        LocalTime cur = start;
        while (cur.isBefore(end)) {
            String timeStr = cur.format(fmt);
            JButton btn = UIUtils.createStyledButton(timeStr);

            if (frame.isSlotBooked(date, timeStr)) {
                btn.setForeground(Color.RED);
                btn.setText(timeStr + " (Taken)");
                btn.setEnabled(false);
            } else {
                btn.addActionListener(e -> {
                    for (Component c : timePanel.getComponents()) {
                        if (c instanceof JButton) {
                            ((JButton) c).setBorder(new LineBorder(UIUtils.BTN_BORDER));
                            ((JButton) c).setBackground(UIUtils.BTN_BG);
                        }
                    }
                    btn.setBorder(new LineBorder(Color.BLACK, 2));
                    btn.setBackground(Color.LIGHT_GRAY);
                    frame.selectedTime = timeStr;
                    nextBtn.setEnabled(true); // Enable next button
                });
            }
            timePanel.add(btn);
            cur = cur.plusMinutes(step);
        }
        timePanel.revalidate();
        timePanel.repaint();
    }
}