package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import model.Appointment;
import util.UIUtils;

public class ReviewPanel extends JPanel {
    private final MainFrame frame;
    private JLabel nameVal, serviceVal, dateVal, timeVal, idVal, queueVal;

    public ReviewPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250)); 

        // Main Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(30, 45, 30, 45)
        ));

        // --- INNER CONTAINER FOR HEADER, DETAILS & NOTE ---
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);
        inner.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Header (Left aligned inside the centered block)
        JLabel title = new JLabel("Review Your Appointment");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel sub = new JLabel("Please double-check your details before confirming.");
        sub.setFont(new Font("Arial", Font.ITALIC, 13));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(5, 0, 15, 0));

        inner.add(title);
        inner.add(sub);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(460, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(sep);
        inner.add(Box.createRigidArea(new Dimension(0, 20)));

        // Details Grid
        JPanel detailsGrid = new JPanel(new GridLayout(6, 2, 15, 12));
        detailsGrid.setBackground(Color.WHITE);
        detailsGrid.setMaximumSize(new Dimension(460, 220));
        detailsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameVal = valueLabel();
        serviceVal = valueLabel();
        dateVal = valueLabel();
        timeVal = valueLabel();
        idVal = valueLabel();
        queueVal = valueLabel();

        detailsGrid.add(keyLabel("Full Name:"));
        detailsGrid.add(nameVal);
        detailsGrid.add(keyLabel("Service:"));
        detailsGrid.add(serviceVal);
        detailsGrid.add(keyLabel("Date:"));
        detailsGrid.add(dateVal);
        detailsGrid.add(keyLabel("Time:"));
        detailsGrid.add(timeVal);
        detailsGrid.add(keyLabel("Patient ID:"));
        detailsGrid.add(idVal);
        detailsGrid.add(keyLabel("Queue Number:"));
        detailsGrid.add(queueVal);

        inner.add(detailsGrid);
        inner.add(Box.createRigidArea(new Dimension(0, 20)));

        // Policy Note Box
        JPanel noteBox = new JPanel(new BorderLayout());
        noteBox.setBackground(new Color(248, 248, 248));
        noteBox.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 210, 210), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        noteBox.setMaximumSize(new Dimension(460, 60));
        noteBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel policyNote = new JLabel("<html><i>Note: Cancellation and rescheduling are only allowed 2 days before your appointment.</i></html>");
        policyNote.setFont(new Font("Arial", Font.PLAIN, 12));
        policyNote.setForeground(new Color(120, 120, 120));
        noteBox.add(policyNote, BorderLayout.CENTER);

        inner.add(noteBox);

        // Add inner block to card (centered)
        card.add(inner);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // --- BUTTONS (CENTERED UNDERNEATH) ---
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btns.setBackground(Color.WHITE);
        btns.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backBtn = UIUtils.createStyledButton("<- Edit Details");
        backBtn.addActionListener(e -> frame.showPage("INFO"));

        JButton confirmBtn = UIUtils.createStyledButton("Confirm Booking");
        confirmBtn.setBackground(new Color(200, 230, 200)); 
        confirmBtn.addActionListener(e -> handleConfirm());

        btns.add(backBtn);
        btns.add(confirmBtn);
        
        card.add(btns);

        add(card);
    }

    private JLabel keyLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 14));
        l.setForeground(Color.DARK_GRAY);
        return l;
    }

    private JLabel valueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Arial", Font.PLAIN, 15));
        l.setForeground(Color.BLACK);
        return l;
    }

    public void refresh() {
        nameVal.setText(frame.currentPatient.getFullName());
        serviceVal.setText(frame.selectedService);
        dateVal.setText(frame.selectedDate.toString());
        timeVal.setText(frame.selectedTime);
        idVal.setText(frame.currentPatient.getPatientId());
        queueVal.setText(frame.generatedQueueNumber);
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