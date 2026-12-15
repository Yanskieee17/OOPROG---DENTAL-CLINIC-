package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Consumer;

public class UIUtils {
    public static final Color BG_COLOR = Color.WHITE;
    public static final Color TEXT_COLOR = Color.BLACK;
    public static final Color BTN_BG = new Color(245, 245, 245);
    public static final Color BTN_BORDER = new Color(180, 180, 180);
    public static final Color BTN_HOVER = new Color(225, 225, 225);

    public interface CalendarUpdater {
        void update();
    }

    public static JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(BTN_BG);
        btn.setForeground(TEXT_COLOR);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BTN_BORDER, 1),
            new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(BTN_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(BTN_BG);
            }
        });
        return btn;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));
        label.setForeground(TEXT_COLOR);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    public static ImageIcon loadIcon(String path, int w, int h) {
        try {
            java.net.URL url = UIUtils.class.getResource(path);
            if (url == null) return null;
            ImageIcon original = new ImageIcon(url);
            Image scaled = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }

    public static void setPlaceholder(JTextField textField, String placeholder) {
        textField.setForeground(Color.GRAY);
        textField.setText(placeholder);

        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
    }

    public static JPanel createCalendarPanel(LocalDate initialDate, Consumer<LocalDate> onDateSelected) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);

        LocalDate today = LocalDate.now();
        // 4-month booking limit (ex: Dec 16 -> max Apr 16)
        final LocalDate maxAllowedDate = today.plusMonths(4);

        final YearMonth[] currentMonth = {YearMonth.of(initialDate.getYear(), initialDate.getMonth())};
        final LocalDate[] selectedDate = {initialDate};

        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");
        prevBtn.setFocusPainted(false);
        nextBtn.setFocusPainted(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_COLOR);
        header.add(prevBtn, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);

        JPanel grid = new JPanel(new GridLayout(0, 7, 5, 5));
        grid.setBackground(BG_COLOR);

        final CalendarUpdater[] updateRef = new CalendarUpdater[1];
        
        updateRef[0] = new CalendarUpdater() {
            @Override
            public void update() {
                grid.removeAll();
                monthLabel.setText(currentMonth[0].getMonth().name() + " " + currentMonth[0].getYear());

                // Disable previous button if current month is before today's month
                YearMonth todayMonth = YearMonth.from(today);
                prevBtn.setEnabled(currentMonth[0].isAfter(todayMonth));

                // Disable next button if current month is at/after maxAllowedDate's month
                YearMonth maxMonth = YearMonth.from(maxAllowedDate);
                nextBtn.setEnabled(currentMonth[0].isBefore(maxMonth));

                String[] days = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
                for (String d : days) {
                    JLabel l = new JLabel(d, SwingConstants.CENTER);
                    l.setFont(new Font("Arial", Font.BOLD, 12));
                    grid.add(l);
                }

                LocalDate firstOfMonth = currentMonth[0].atDay(1);
                int offset = firstOfMonth.getDayOfWeek().getValue() % 7; 
                for (int i = 0; i < offset; i++) grid.add(new JLabel(""));

                for (int i = 1; i <= currentMonth[0].lengthOfMonth(); i++) {
                    LocalDate date = currentMonth[0].atDay(i);
                    JButton dayBtn = new JButton(String.valueOf(i));
                    dayBtn.setMargin(new Insets(2, 2, 2, 2));
                    dayBtn.setFocusPainted(false);
                    
                    // Disable if date is before today OR after maxAllowedDate
                    if (date.isBefore(today) || date.isAfter(maxAllowedDate)) {
                        dayBtn.setEnabled(false);
                        dayBtn.setForeground(Color.LIGHT_GRAY);
                        dayBtn.setBackground(new Color(250, 250, 250));
                        dayBtn.setBorder(new LineBorder(new Color(230, 230, 230)));
                    } else {
                        if (date.equals(selectedDate[0])) {
                            dayBtn.setBackground(Color.LIGHT_GRAY);
                            dayBtn.setBorder(new LineBorder(Color.BLACK, 2));
                        } else {
                            dayBtn.setBackground(Color.WHITE);
                            dayBtn.setBorder(new LineBorder(BTN_BORDER));
                        }

                        dayBtn.addActionListener(e -> {
                            selectedDate[0] = date;
                            updateRef[0].update(); 
                            onDateSelected.accept(date);
                        });
                    }
                    grid.add(dayBtn);
                }
                grid.revalidate();
                grid.repaint();
            }
        };

        prevBtn.addActionListener(e -> { currentMonth[0] = currentMonth[0].minusMonths(1); updateRef[0].update(); });
        nextBtn.addActionListener(e -> { currentMonth[0] = currentMonth[0].plusMonths(1); updateRef[0].update(); });

        updateRef[0].update(); 
        panel.add(header, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }
}