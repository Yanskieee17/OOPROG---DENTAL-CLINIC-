package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import model.Appointment;
import util.UIUtils;

public class AdminPanel extends JPanel {
    private final MainFrame frame;
    private JTextArea reportArea;
    private JList<String> apptList;
    private DefaultListModel<String> listModel;
    private List<Appointment> cached;

    public AdminPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250)); 
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = UIUtils.createTitleLabel("Admin Panel - All Appointments & Daily Report");
        title.setBackground(new Color(245, 247, 250));
        add(title, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        apptList = new JList<>(listModel);
        apptList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        apptList.setBorder(new LineBorder(UIUtils.BTN_BORDER));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setBorder(new LineBorder(UIUtils.BTN_BORDER));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(apptList), new JScrollPane(reportArea));
        split.setResizeWeight(0.6); 
        add(split, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(245, 247, 250)); 

        // Changed to "Patient Portal" so admin can go back
        JButton back = UIUtils.createStyledButton("<- Patient Portal");
        back.addActionListener(e -> frame.showPage("HOME"));

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(new Color(245, 247, 250)); 

        JButton markDone = UIUtils.createStyledButton("Mark Completed");
        markDone.addActionListener(e -> changeStatus(Appointment.Status.COMPLETED));

        JButton markCancel = UIUtils.createStyledButton("Mark Cancelled");
        markCancel.addActionListener(e -> changeStatus(Appointment.Status.CANCELLED));

        JButton dailyReport = UIUtils.createStyledButton("Generate Today's Report");
        dailyReport.addActionListener(e -> generateDailyReport());
        
        // Logout Button
        JButton logout = UIUtils.createStyledButton("Logout");
        logout.setForeground(Color.RED);
        logout.addActionListener(e -> {
            frame.isAdmin = false;
            frame.showPage("HOME");
        });

        actionBtns.add(markDone);
        actionBtns.add(markCancel);
        actionBtns.add(dailyReport);
        actionBtns.add(logout);

        bottom.add(back, BorderLayout.WEST);
        bottom.add(actionBtns, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        listModel.clear();
        reportArea.setText("");
        
        cached = new ArrayList<>(frame.getAllAppointments());
        Collections.sort(cached, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                int dateCompare = a1.getDate().compareTo(a2.getDate());
                if (dateCompare != 0) return dateCompare;
                return a1.getTime().compareTo(a2.getTime());
            }
        });

        for (int i = 0; i < cached.size(); i++) {
            Appointment a = cached.get(i);
            listModel.addElement(String.format("#%d | %s - %s | %s | %s %s | %s | %s",
                i + 1, 
                a.getPatient().getPatientId(), 
                a.getPatient().getFullName(), 
                a.getService(),
                a.getDate(), 
                a.getTime(), 
                a.getQueueNumber(), 
                a.getStatus()));
        }
    }

    private void changeStatus(Appointment.Status s) {
        int idx = apptList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment from the list first.");
            return;
        }
        
        Appointment a = cached.get(idx);
        a.setStatus(s);
        
        // BUG 1 FIX: If completed or cancelled, FREE UP the slot so others can book it!
        if (s == Appointment.Status.COMPLETED || s == Appointment.Status.CANCELLED) {
            frame.bookedSlots.remove(a.getDate().toString() + "|" + a.getTime());
        } else if (s == Appointment.Status.PENDING) {
            // If admin reverts to pending, lock the slot again (if it's not already taken)
            if (!frame.isSlotBooked(a.getDate(), a.getTime())) {
                frame.bookedSlots.add(a.getDate().toString() + "|" + a.getTime());
            }
        }
        
        refresh();
    }

    private void generateDailyReport() {
        LocalDate today = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        sb.append("=== DAILY REPORT: ").append(today).append(" ===\n\n");

        int count = 0;
        for (Appointment a : frame.getAllAppointments()) {
            if (a.getDate().equals(today)) {
                count++;
                sb.append(String.format("Queue %s | %s | %s | %s\n",
                    a.getQueueNumber(), a.getPatient().getFullName(),
                    a.getService(), a.getStatus()));
            }
        }
        sb.append("\nTotal appointments today: ").append(count).append("\n");
        if (count == 0) sb.append("(No appointments scheduled for today)\n");
        reportArea.setText(sb.toString());
    }
}