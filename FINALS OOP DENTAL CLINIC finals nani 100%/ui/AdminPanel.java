package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import model.Appointment;
import util.UIUtils;

public class AdminPanel extends JPanel {
    private final MainFrame frame;
    private JPanel listContainer;
    private JPanel reportContentPanel;
    private List<Appointment> cached;
    private Appointment selectedAppointment = null;
    private final List<JPanel> rowPanels = new ArrayList<>();

    public AdminPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250)); 
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Make tooltips stay visible for 10 seconds instead of default 4
        ToolTipManager.sharedInstance().setDismissDelay(10000);

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        JLabel title = UIUtils.createTitleLabel("Admin Dashboard - Appointments & Reports");
        headerPanel.add(title, BorderLayout.CENTER);
        
        JButton logout = UIUtils.createStyledButton("Logout");
        logout.setForeground(Color.RED);
        logout.setToolTipText("Log out of Admin Dashboard and return to Home Page.");
        logout.addActionListener(e -> {
            frame.isAdmin = false;
            frame.showPage("HOME");
        });
        headerPanel.add(logout, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- CENTER ---
        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 20, 0));
        centerSplit.setBackground(new Color(245, 247, 250));

        // LEFT CARD
        JPanel leftCard = new JPanel(new BorderLayout(0, 10));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel leftTitle = new JLabel("All Booked Appointments");
        leftTitle.setFont(new Font("Arial", Font.BOLD, 15));
        leftTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        leftCard.add(leftTitle, BorderLayout.NORTH);

        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(Color.WHITE);

        JScrollPane scrollList = new JScrollPane(listContainer);
        scrollList.setBorder(null);
        scrollList.getVerticalScrollBar().setUnitIncrement(16);
        leftCard.add(scrollList, BorderLayout.CENTER);

        // RIGHT CARD
        JPanel rightCard = new JPanel(new BorderLayout(0, 10));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel rightTitle = new JLabel("Daily & Monthly Summary Report");
        rightTitle.setFont(new Font("Arial", Font.BOLD, 15));
        rightTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        rightCard.add(rightTitle, BorderLayout.NORTH);

        reportContentPanel = new JPanel();
        reportContentPanel.setLayout(new BoxLayout(reportContentPanel, BoxLayout.Y_AXIS));
        reportContentPanel.setBackground(Color.WHITE);

        JScrollPane scrollReport = new JScrollPane(reportContentPanel);
        scrollReport.setBorder(null);
        scrollReport.getVerticalScrollBar().setUnitIncrement(16);
        rightCard.add(scrollReport, BorderLayout.CENTER);

        centerSplit.add(leftCard);
        centerSplit.add(rightCard);
        add(centerSplit, BorderLayout.CENTER);

        // --- BOTTOM BAR (4 ORGANIZED BUTTONS WITH ON-BUTTON TOOLTIPS) ---
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomBar.setBackground(new Color(245, 247, 250));

        JButton markDone = UIUtils.createStyledButton("Mark Completed");
        markDone.setToolTipText("Marks the selected appointment as COMPLETED (only allowed on the appointment day).");
        markDone.addActionListener(e -> markSelectedAsCompleted());

        JButton markMissed = UIUtils.createStyledButton("Mark Missed");
        markMissed.setToolTipText("Marks the selected patient as a NO-SHOW / Missed Appointment and records it in the daily report.");
        markMissed.addActionListener(e -> markSelectedAsMissed());

        JButton cancelBooking = UIUtils.createStyledButton("Cancel Booking");
        cancelBooking.setForeground(Color.RED);
        cancelBooking.setToolTipText("Admin Override: Cancel a patient's booking (e.g., when they call the clinic directly) and re-open the slot.");
        cancelBooking.addActionListener(e -> cancelSelectedBooking());

        JButton generateReport = UIUtils.createStyledButton("Generate Today's Report");
        generateReport.setToolTipText("Generates today's booking statistics, completed counts, and missed appointments.");
        generateReport.addActionListener(e -> generateSummaryReport());

        bottomBar.add(markDone);
        bottomBar.add(markMissed);
        bottomBar.add(cancelBooking);
        bottomBar.add(generateReport);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public void refresh() {
        listContainer.removeAll();
        reportContentPanel.removeAll();
        rowPanels.clear();
        selectedAppointment = null;

        cached = new ArrayList<>(frame.getAllAppointments());
        Collections.sort(cached, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                int dateCompare = a1.getDate().compareTo(a2.getDate());
                if (dateCompare != 0) return dateCompare;
                int timeCompare = a1.getTime().compareTo(a2.getTime());
                if (timeCompare != 0) return timeCompare;
                return a1.getQueueNumber().compareTo(a2.getQueueNumber());
            }
        });

        if (cached.isEmpty()) {
            JLabel empty = new JLabel("No appointments booked yet.");
            empty.setForeground(Color.GRAY);
            listContainer.add(empty);
        } else {
            for (int i = 0; i < cached.size(); i++) {
                Appointment a = cached.get(i);
                JPanel row = createAppointmentRow(i + 1, a);
                rowPanels.add(row);
                listContainer.add(row);
                listContainer.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        JLabel prompt = new JLabel("<html><i>Click 'Generate Today's Report' to see statistics.</i></html>");
        prompt.setForeground(Color.GRAY);
        reportContentPanel.add(prompt);

        listContainer.revalidate();
        listContainer.repaint();
        reportContentPanel.revalidate();
        reportContentPanel.repaint();
    }

    private JPanel createAppointmentRow(int index, Appointment a) {
        JPanel rowWrapper = new JPanel(new BorderLayout());
        rowWrapper.setBackground(Color.WHITE);
        rowWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        JPanel row = new JPanel(new GridLayout(3, 1, 2, 2));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(225, 225, 225), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel topLine = new JPanel(new BorderLayout());
        topLine.setBackground(Color.WHITE);

        String dateTimeHtml = String.format(
            "<html><b>%s</b> at <b>%s</b></html>",
            a.getDate().toString(), a.getTime()
        );
        JLabel dateTimeLabel = new JLabel(dateTimeHtml);
        dateTimeLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        dateTimeLabel.setForeground(Color.BLACK);

        boolean overdue = frame.isAppointmentOverdue(a);
        String statusText = overdue ? "OVERDUE" : a.getStatus().toString();
        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setForeground(overdue ? new Color(180, 0, 0) : Color.DARK_GRAY);

        topLine.add(dateTimeLabel, BorderLayout.WEST);
        topLine.add(statusLabel, BorderLayout.EAST);

        JLabel infoLabel = new JLabel(String.format(
            "#%d | %s - %s | %s | %s",
            index, a.getPatient().getPatientId(), a.getPatient().getFullName(),
            a.getService(), a.getQueueNumber()
        ));
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(Color.DARK_GRAY);

        JLabel contactLabel = new JLabel(String.format(
            "Contact: %s   |   Email: %s",
            a.getPatient().getContactNumber(), a.getPatient().getEmail()
        ));
        contactLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        contactLabel.setForeground(new Color(90, 90, 90));

        row.add(topLine);
        row.add(infoLabel);
        row.add(contactLabel);

        MouseAdapter selector = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedAppointment = a;
                highlightSelected(rowWrapper);
            }
        };
        row.addMouseListener(selector);
        topLine.addMouseListener(selector);
        dateTimeLabel.addMouseListener(selector);
        statusLabel.addMouseListener(selector);
        infoLabel.addMouseListener(selector);
        contactLabel.addMouseListener(selector);

        rowWrapper.add(row, BorderLayout.CENTER);
        rowWrapper.putClientProperty("innerRow", row);
        return rowWrapper;
    }

    private void highlightSelected(JPanel selectedWrapper) {
        for (JPanel wrapper : rowPanels) {
            JPanel inner = (JPanel) wrapper.getClientProperty("innerRow");
            wrapper.setBackground(Color.WHITE);
            inner.setBackground(Color.WHITE);
            inner.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(225, 225, 225), 1, true),
                new EmptyBorder(8, 12, 8, 12)
            ));
            for (Component c : inner.getComponents()) {
                c.setBackground(Color.WHITE);
                if (c instanceof JPanel) {
                    for (Component sub : ((JPanel) c).getComponents()) {
                        sub.setBackground(Color.WHITE);
                    }
                }
            }
        }

        if (selectedWrapper != null) {
            JPanel inner = (JPanel) selectedWrapper.getClientProperty("innerRow");
            selectedWrapper.setBackground(new Color(235, 240, 245));
            inner.setBackground(new Color(235, 240, 245));
            inner.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 2, true),
                new EmptyBorder(7, 11, 7, 11)
            ));
            for (Component c : inner.getComponents()) {
                c.setBackground(new Color(235, 240, 245));
                if (c instanceof JPanel) {
                    for (Component sub : ((JPanel) c).getComponents()) {
                        sub.setBackground(new Color(235, 240, 245));
                    }
                }
            }
        }
    }

    private void markSelectedAsCompleted() {
        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(this, 
                "Please click an appointment card on the left to select it first.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate today = LocalDate.now();
        if (!selectedAppointment.getDate().equals(today)) {
            JOptionPane.showMessageDialog(this, 
                "You can only mark an appointment as COMPLETED on the day of the appointment (" + selectedAppointment.getDate() + ").", 
                "Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedAppointment.getStatus() == Appointment.Status.COMPLETED) {
            JOptionPane.showMessageDialog(this, "This appointment is already completed.");
            return;
        }

        selectedAppointment.setStatus(Appointment.Status.COMPLETED);
        String key = frame.makeSlotKey(selectedAppointment.getDate(), selectedAppointment.getTime());
        int count = frame.slotCounts.getOrDefault(key, 0);
        if (count <= 1) frame.slotCounts.remove(key);
        else frame.slotCounts.put(key, count - 1);

        JOptionPane.showMessageDialog(this, 
            "Marked as COMPLETED: " + selectedAppointment.getPatient().getFullName() + 
            " (" + selectedAppointment.getTime() + ")", "Success", JOptionPane.INFORMATION_MESSAGE);
        refresh();
    }

    private void markSelectedAsMissed() {
        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(this, 
                "Please click an appointment card on the left to select it first.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedAppointment.getStatus() == Appointment.Status.COMPLETED) {
            JOptionPane.showMessageDialog(this, "Completed appointments cannot be marked as missed.");
            return;
        }
        if (selectedAppointment.getStatus() == Appointment.Status.NO_SHOW) {
            JOptionPane.showMessageDialog(this, "This appointment is already marked as MISSED.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark " + selectedAppointment.getPatient().getFullName() + " as MISSED APPOINTMENT?",
            "Confirm Missed", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        selectedAppointment.setStatus(Appointment.Status.NO_SHOW);
        String key = frame.makeSlotKey(selectedAppointment.getDate(), selectedAppointment.getTime());
        int count = frame.slotCounts.getOrDefault(key, 0);
        if (count <= 1) frame.slotCounts.remove(key);
        else frame.slotCounts.put(key, count - 1);

        JOptionPane.showMessageDialog(this, 
            "Marked as MISSED APPOINTMENT: " + selectedAppointment.getPatient().getFullName(),
            "Recorded", JOptionPane.INFORMATION_MESSAGE);
        refresh();
    }

    private void cancelSelectedBooking() {
        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(this, 
                "Please click an appointment card on the left to select it first.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedAppointment.getStatus() == Appointment.Status.COMPLETED) {
            JOptionPane.showMessageDialog(this, "Completed appointments cannot be cancelled.");
            return;
        }
        if (selectedAppointment.getStatus() == Appointment.Status.CANCELLED) {
            JOptionPane.showMessageDialog(this, "This appointment is already cancelled.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Admin Override: Cancel the booking of " + selectedAppointment.getPatient().getFullName() + 
            " (" + selectedAppointment.getDate() + " at " + selectedAppointment.getTime() + ")?\n" +
            "This will re-open the time slot for other patients.",
            "Confirm Admin Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;

        Appointment toRemove = selectedAppointment;
        frame.removeAppointment(toRemove);
        
        if (frame.lastAppointment == toRemove) {
            frame.lastAppointment = null;
        }

        JOptionPane.showMessageDialog(this, 
            "Booking CANCELLED and slot re-opened for: " + toRemove.getPatient().getFullName(),
            "Cancelled", JOptionPane.INFORMATION_MESSAGE);
        refresh();
    }

    private void generateSummaryReport() {
        reportContentPanel.removeAll();

        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.now();

        int todayTotal = 0;
        int todayCompleted = 0;
        int todayPending = 0;
        int todayMissed = 0;
        int monthTotal = 0;
        int overallPending = 0;
        int overallCompleted = 0;
        int overallMissed = 0;

        for (Appointment a : frame.getAllAppointments()) {
            if (YearMonth.from(a.getDate()).equals(currentMonth)) {
                monthTotal++;
            }
            if (a.getStatus() == Appointment.Status.PENDING) overallPending++;
            if (a.getStatus() == Appointment.Status.COMPLETED) overallCompleted++;
            if (a.getStatus() == Appointment.Status.NO_SHOW) overallMissed++;

            if (a.getDate().equals(today)) {
                todayTotal++;
                if (a.getStatus() == Appointment.Status.COMPLETED) todayCompleted++;
                if (a.getStatus() == Appointment.Status.PENDING) todayPending++;
                if (a.getStatus() == Appointment.Status.NO_SHOW) todayMissed++;
            }
        }

        reportContentPanel.add(createStatBox("Today's Total Bookings", String.valueOf(todayTotal)));
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        reportContentPanel.add(createStatBox("Today's Pending Appointment", String.valueOf(todayPending)));
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        reportContentPanel.add(createStatBox("Today's Completed Appointments", String.valueOf(todayCompleted)));
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        reportContentPanel.add(createStatBox("Patients that Missed Today's Appointment", String.valueOf(todayMissed)));
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        reportContentPanel.add(createStatBox("Bookings This Month (" + currentMonth + ")", String.valueOf(monthTotal)));
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel breakdownTitle = new JLabel("Overall System Status:");
        breakdownTitle.setFont(new Font("Arial", Font.BOLD, 13));
        reportContentPanel.add(breakdownTitle);
        reportContentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        JLabel breakdown = new JLabel(String.format(
            "<html>Total Completed: <b>%d</b><br>Total Pending: <b>%d</b><br>Total Missed Appointments: <b>%d</b></html>",
            overallCompleted, overallPending, overallMissed));
        breakdown.setFont(new Font("Arial", Font.PLAIN, 13));
        reportContentPanel.add(breakdown);

        reportContentPanel.revalidate();
        reportContentPanel.repaint();
    }

    private JPanel createStatBox(String label, String value) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(new Color(248, 248, 248));
        box.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(10, 15, 10, 15)
        ));
        box.setMaximumSize(new Dimension(400, 60));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Arial", Font.BOLD, 20));

        box.add(lbl, BorderLayout.WEST);
        box.add(val, BorderLayout.EAST);
        return box;
    }
}