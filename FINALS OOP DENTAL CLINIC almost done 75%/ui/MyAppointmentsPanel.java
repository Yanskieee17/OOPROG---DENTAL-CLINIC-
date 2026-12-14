package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import model.Appointment;
import util.UIUtils;

public class MyAppointmentsPanel extends JPanel {
    private final MainFrame frame;
    private JTextArea area;
    private JButton editBtn, cancelBtn;

    public MyAppointmentsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250)); // NEW BACKGROUND
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = UIUtils.createTitleLabel("My Recent Appointment");
        title.setBackground(new Color(245, 247, 250));
        add(title, BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setBorder(new LineBorder(UIUtils.BTN_BORDER));
        add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(245, 247, 250)); // NEW BACKGROUND
        
        JButton back = UIUtils.createStyledButton("<- Home");
        back.addActionListener(e -> frame.showPage("HOME"));
        
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(new Color(245, 247, 250)); // NEW BACKGROUND
        
        editBtn = UIUtils.createStyledButton("RESCHEDULE");
        editBtn.setFont(new Font("Arial", Font.BOLD, 13)); 
        
        editBtn.addActionListener(e -> {
            if (frame.lastAppointment != null) {
                frame.editingAppointment = frame.lastAppointment;
                frame.selectedService = frame.lastAppointment.getService();
                frame.selectedDate = frame.lastAppointment.getDate();
                frame.selectedTime = frame.lastAppointment.getTime();
                frame.currentPatient = frame.lastAppointment.getPatient();
                frame.showPage("DATETIME");
            }
        });
        
        cancelBtn = UIUtils.createStyledButton("Cancel Booking");
        cancelBtn.addActionListener(e -> {
            if (frame.lastAppointment != null) {
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to cancel this appointment?", "Confirm Cancel", 
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    frame.removeAppointment(frame.lastAppointment);
                    frame.lastAppointment = null;
                    refresh();
                    JOptionPane.showMessageDialog(this, "Appointment Cancelled.");
                }
            }
        });

        actions.add(editBtn);
        actions.add(cancelBtn);
        
        bottom.add(back, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        StringBuilder sb = new StringBuilder();
        if (frame.lastAppointment == null) {
            sb.append("No recent appointment yet.\n");
            editBtn.setEnabled(false);
            cancelBtn.setEnabled(false);
        } else {
            Appointment a = frame.lastAppointment;
            sb.append("=== RECENT APPOINTMENT ===\n\n");
            sb.append("Patient ID  : ").append(a.getPatient().getPatientId()).append("\n");
            sb.append("Name        : ").append(a.getPatient().getFullName()).append("\n");
            sb.append("Service     : ").append(a.getService()).append("\n");
            sb.append("Date        : ").append(a.getDate()).append("\n");
            sb.append("Time        : ").append(a.getTime()).append("\n");
            sb.append("Queue Number: ").append(a.getQueueNumber()).append("\n");
            sb.append("Status      : ").append(a.getStatus()).append("\n");
            
            editBtn.setEnabled(a.getStatus() == Appointment.Status.PENDING);
            cancelBtn.setEnabled(a.getStatus() == Appointment.Status.PENDING);
        }
        area.setText(sb.toString());
    }
}