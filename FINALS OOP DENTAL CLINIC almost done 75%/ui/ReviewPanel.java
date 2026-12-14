package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import model.Appointment;
import util.UIUtils;

public class ReviewPanel extends JPanel {
    private final MainFrame frame;
    private JLabel nameLabel, serviceLabel, dateTimeLabel, idLabel, queueLabel;

    public ReviewPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250)); 

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(30, 40, 30, 40)
        ));

        JLabel title = new JLabel("Review Your Appointment");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel sub = new JLabel("Please double-check your details before confirming.");
        sub.setFont(new Font("Arial", Font.ITALIC, 14));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(new EmptyBorder(5, 0, 20, 0));

        card.add(title);
        card.add(sub);

        nameLabel = new JLabel(); serviceLabel = new JLabel();
        dateTimeLabel = new JLabel(); idLabel = new JLabel(); queueLabel = new JLabel();

        Font infoFont = new Font("Arial", Font.PLAIN, 16);
        JLabel[] labels = {nameLabel, serviceLabel, dateTimeLabel, idLabel, queueLabel};
        for (JLabel l : labels) {
            l.setFont(infoFont);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            l.setBorder(new EmptyBorder(5, 0, 5, 0));
            card.add(l);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btns.setBackground(Color.WHITE);
        btns.setBorder(new EmptyBorder(30, 0, 0, 0));

        // Removed characters that jGRASP might not support
        JButton backBtn = UIUtils.createStyledButton("Edit Details");
        backBtn.addActionListener(e -> frame.showPage("INFO"));

        JButton confirmBtn = UIUtils.createStyledButton("Confirm Booking");
        confirmBtn.setBackground(new Color(200, 230, 200)); 
        confirmBtn.addActionListener(e -> handleConfirm());

        btns.add(backBtn);
        btns.add(confirmBtn);
        card.add(btns);

        add(card);
    }

    public void refresh() {
        nameLabel.setText("Name: " + frame.currentPatient.getFullName());
        serviceLabel.setText("Service: " + frame.selectedService);
        dateTimeLabel.setText("Schedule: " + frame.selectedDate + " at " + frame.selectedTime);
        idLabel.setText("Patient ID: " + frame.currentPatient.getPatientId());
        queueLabel.setText("Queue Number: " + frame.generatedQueueNumber);
    }

    private void handleConfirm() {
        try {
            Appointment appt = new Appointment(
                frame.currentPatient, frame.selectedService,
                frame.selectedDate, frame.selectedTime, frame.generatedQueueNumber
            );
            
            if (frame.editingAppointment != null) {
                frame.removeAppointment(frame.editingAppointment);
                frame.editingAppointment = null;
            }

            frame.saveAppointment(appt);
            frame.lastAppointment = appt; 

            frame.showPage("CONFIRMATION");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}