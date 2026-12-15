package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import util.UIUtils;

public class DateTimePanel extends JPanel {
    private final MainFrame frame;
    private JPanel timePanel;
    private JButton nextBtn;
    private JLabel dateSelectedLabel;

    public DateTimePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250)); 
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = UIUtils.createTitleLabel("Select Date and Time");
        title.setBackground(new Color(245, 247, 250));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(245, 247, 250));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(new Color(245, 247, 250));

        dateSelectedLabel = new JLabel("Selected Date: " + (frame.selectedDate != null ? frame.selectedDate.toString() : LocalDate.now().toString()));
        dateSelectedLabel.setFont(new Font("Arial", Font.BOLD, 16));
        dateSelectedLabel.setForeground(new Color(0, 102, 204)); 
        dateSelectedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateSelectedLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel calendarWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER)); 
        calendarWrapper.setBackground(new Color(245, 247, 250));
        
        JPanel calendarContainer = new JPanel(new BorderLayout());
        calendarContainer.setBackground(Color.WHITE);
        calendarContainer.setBorder(BorderFactory.createTitledBorder(new LineBorder(UIUtils.BTN_BORDER), "Select Date (Up to 4 Months Ahead)"));
        calendarContainer.setPreferredSize(new Dimension(320, 250)); 
        
        JPanel calHolder = UIUtils.createCalendarPanel(
            frame.selectedDate != null ? frame.selectedDate : LocalDate.now(), 
            date -> {
                frame.selectedDate = date;
                dateSelectedLabel.setText("Selected Date: " + date.toString());
                regenerateTimeSlots();
            });
        calendarContainer.add(calHolder, BorderLayout.CENTER);
        calendarWrapper.add(calendarContainer);

        topSection.add(dateSelectedLabel);
        topSection.add(calendarWrapper);

        JPanel timeWrapper = new JPanel(new BorderLayout());
        timeWrapper.setBackground(new Color(245, 247, 250));
        timeWrapper.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 10));

        timePanel = new JPanel(new GridBagLayout());
        timePanel.setBackground(new Color(245, 247, 250));

        JScrollPane scroll = new JScrollPane(timePanel); 
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(new Color(245, 247, 250));

        JLabel redText = new JLabel("Available time slots (Max 3 per slot | Grey = Full / Past)");
        redText.setFont(new Font("Arial", Font.PLAIN, 12));
        redText.setForeground(Color.DARK_GRAY);
        redText.setHorizontalAlignment(SwingConstants.LEFT);
        redText.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 0));

        timeWrapper.add(scroll, BorderLayout.CENTER);
        timeWrapper.add(redText, BorderLayout.SOUTH);

        content.add(topSection);
        content.add(timeWrapper);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(245, 247, 250));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton backBtn = UIUtils.createStyledButton("<- Back");
        backBtn.addActionListener(e -> frame.showPage("HOME"));

        nextBtn = UIUtils.createStyledButton("Next ->");
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> frame.showPage("INFO"));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setBackground(new Color(245, 247, 250));
        rightBtns.add(nextBtn);

        bottom.add(backBtn, BorderLayout.WEST);
        bottom.add(rightBtns, BorderLayout.EAST);

        add(content, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        frame.selectedTime = "";
        nextBtn.setEnabled(false);
        if (frame.selectedDate == null) frame.selectedDate = LocalDate.now();
        dateSelectedLabel.setText("Selected Date: " + frame.selectedDate.toString());
        regenerateTimeSlots();
    }

    private void regenerateTimeSlots() {
        timePanel.removeAll();
        frame.selectedTime = "";
        nextBtn.setEnabled(false);

        LocalDate date = frame.selectedDate;
        LocalDate today = LocalDate.now();
        LocalDate maxAllowed = today.plusMonths(4);
        LocalTime now = LocalTime.now();

        // Safety check: block dates outside 4-month window
        if (date.isBefore(today) || date.isAfter(maxAllowed)) {
            JLabel blocked = new JLabel("This date is outside the allowed booking window (up to 4 months ahead).");
            blocked.setForeground(Color.RED);
            timePanel.add(blocked);
            timePanel.revalidate();
            timePanel.repaint();
            return;
        }

        DayOfWeek day = date.getDayOfWeek();
        boolean isWeekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);

        LocalTime start, end;
        int step;
        if (isWeekend) {
            start = LocalTime.of(9, 0);
            end = LocalTime.of(16, 30); 
            step = 30;
        } else {
            start = LocalTime.of(9, 30);
            end = LocalTime.of(15, 30);
            step = 90;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        LocalTime cur = start;
        int col = 0;
        int row = 0;

        while (cur.isBefore(end) || (isWeekend && cur.equals(end))) {
            String timeStr = cur.format(fmt);
            JButton btn = UIUtils.createStyledButton(timeStr);
            
            btn.setPreferredSize(new Dimension(140, 55)); 
            btn.setFont(new Font("Arial", Font.BOLD, 15)); 

            boolean isPast = date.equals(today) && cur.isBefore(now);
            int count = frame.getSlotCount(date, timeStr);
            boolean isFull = count >= 3;

            if (isPast) {
                btn.setForeground(Color.GRAY);
                btn.setBackground(new Color(235, 235, 235));
                btn.setText(timeStr + " (Past)");
                btn.setEnabled(false);
            } else if (isFull && !timeStr.equals(frame.selectedTime)) {
                btn.setForeground(Color.GRAY);
                btn.setBackground(new Color(230, 230, 230));
                btn.setText(timeStr + " (Full 3/3)");
                btn.setEnabled(false);
            } else {
                int left = 3 - count;
                btn.setText(timeStr + " (" + left + "/3)");
                
                if (timeStr.equals(frame.selectedTime)) {
                    btn.setBackground(Color.LIGHT_GRAY);
                    btn.setBorder(new LineBorder(Color.BLACK, 2));
                    nextBtn.setEnabled(true);
                }
                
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
                    nextBtn.setEnabled(true);
                });
            }
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = col;
            gbc.gridy = row;
            gbc.insets = new Insets(10, 10, 10, 10); 
            gbc.anchor = GridBagConstraints.NORTH; 
            timePanel.add(btn, gbc);

            col++;
            if (col == 4) {
                col = 0;
                row++;
            }
            cur = cur.plusMinutes(step);
        }
        
        GridBagConstraints gbcFiller = new GridBagConstraints();
        gbcFiller.gridy = row + 1;
        gbcFiller.weighty = 1.0;
        gbcFiller.fill = GridBagConstraints.VERTICAL;
        timePanel.add(Box.createVerticalGlue(), gbcFiller);

        timePanel.revalidate();
        timePanel.repaint();
    }
}