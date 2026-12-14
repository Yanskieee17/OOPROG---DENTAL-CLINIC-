package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import model.Appointment;
import util.UIUtils;

public class MyAppointmentsPanel extends JPanel {
    private final MainFrame frame;
    private JTextArea area;

    public MyAppointmentsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(UIUtils.createTitleLabel("My Recent Appointment"), BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setBorder(new LineBorder(UIUtils.BTN_BORDER));
        add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UIUtils.BG_COLOR);
        
        JButton back = UIUtils.createStyledButton("← Home");
        back.addActionListener(e -> frame.showPage("HOME"));
        
        JButton bookAgain = UIUtils.createStyledButton("Book Another");
        bookAgain.addActionListener(e -> frame.resetSystem());
        
        bottom.add(back, BorderLayout.WEST);
        bottom.add(bookAgain, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh() {
        StringBuilder sb = new StringBuilder();
        if (frame.lastAppointment == null) {
            sb.append("No recent appointment yet.\n");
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
        }
        area.setText(sb.toString());
    }
}