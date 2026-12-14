package ui;

import javax.swing.*;
import java.awt.*;
import model.Appointment;
import util.UIUtils;

public class ReviewPanel extends JPanel {
    private final MainFrame frame;
    private JLabel nameLabel, serviceLabel, dateTimeLabel, idLabel, queueLabel;
    private JButton confirmBtn, bookAnotherBtn;

    public ReviewPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(UIUtils.BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        add(UIUtils.createTitleLabel("Review Your Appointment"), gbc);

        nameLabel = new JLabel();
        serviceLabel = new JLabel();
        dateTimeLabel = new JLabel();
        idLabel = new JLabel();
        queueLabel = new JLabel();

        gbc.gridy = 1; add(nameLabel, gbc);
        gbc.gridy = 2; add(serviceLabel, gbc);
        gbc.gridy = 3; add(dateTimeLabel, gbc);
        gbc.gridy = 4; add(idLabel, gbc);
        gbc.gridy = 5; add(queueLabel, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btns.setBackground(UIUtils.BG_COLOR);

        JButton backBtn = UIUtils.createStyledButton("← Edit Details");
        backBtn.addActionListener(e -> frame.showPage("INFO"));

        confirmBtn = UIUtils.createStyledButton("Confirm Booking ✓");
        confirmBtn.addActionListener(e -> handleConfirm());

        bookAnotherBtn = UIUtils.createStyledButton("Book Another Appointment");
        bookAnotherBtn.setVisible(false); // Hidden until confirm
        bookAnotherBtn.addActionListener(e -> frame.resetSystem());

        btns.add(backBtn);
        btns.add(confirmBtn);
        btns.add(bookAnotherBtn);

        gbc.gridy = 6; gbc.insets = new Insets(20, 10, 10, 10);
        add(btns, gbc);
    }

    public void refresh() {
        nameLabel.setText("Name: " + frame.currentPatient.getFullName());
        serviceLabel.setText("Service: " + frame.selectedService);
        dateTimeLabel.setText("Schedule: " + frame.selectedDate + " at " + frame.selectedTime);
        idLabel.setText("Patient ID: " + frame.currentPatient.getPatientId());
        queueLabel.setText("Assigned Queue Number: " + frame.generatedQueueNumber);

        // Reset button visibility in case of edits
        confirmBtn.setVisible(true);
        bookAnotherBtn.setVisible(false);
    }

    private void handleConfirm() {
        try {
            Appointment appt = new Appointment(
                frame.currentPatient, frame.selectedService,
                frame.selectedDate, frame.selectedTime, frame.generatedQueueNumber
            );
            
            frame.saveAppointment(appt);
            frame.lastAppointment = appt; // Save for "My Recent Appointment"

            JOptionPane.showMessageDialog(this,
                "Thank you for booking!\n\n" +
                "Patient ID: " + frame.currentPatient.getPatientId() + "\n" +
                "Queue Number: " + frame.generatedQueueNumber,
                "Success", JOptionPane.INFORMATION_MESSAGE);

            // Hide confirm, show "Book Another"
            confirmBtn.setVisible(false);
            bookAnotherBtn.setVisible(true);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Something went wrong: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}