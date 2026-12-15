package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import model.Appointment;
import util.UIUtils;

public class MyAppointmentsPanel extends JPanel {
    private final MainFrame frame;
    private JLabel idVal, nameVal, serviceVal, dateVal, timeVal, queueVal, statusVal;
    private JButton editBtn, cancelBtn;
    private JLabel noApptLabel;
    private JLabel policyNoteLabel;

    public MyAppointmentsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- CENTER: APPOINTMENT CARD ---
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(30, 45, 30, 45)
        ));

        JLabel title = new JLabel("My Recent Appointment");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("View, reschedule, or cancel your current booking.");
        sub.setFont(new Font("Arial", Font.ITALIC, 13));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(new EmptyBorder(5, 0, 20, 0));

        card.add(title);
        card.add(sub);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(450, 2));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        noApptLabel = new JLabel("No recent appointment yet.");
        noApptLabel.setFont(new Font("Arial", Font.BOLD, 16));
        noApptLabel.setForeground(Color.GRAY);
        noApptLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        noApptLabel.setBorder(new EmptyBorder(20, 0, 20, 0));

        JPanel detailsPanel = new JPanel(new GridLayout(7, 2, 15, 12));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setMaximumSize(new Dimension(450, 260));

        idVal = valueLabel();
        nameVal = valueLabel();
        serviceVal = valueLabel();
        dateVal = valueLabel();
        timeVal = valueLabel();
        queueVal = valueLabel();
        statusVal = valueLabel();

        detailsPanel.add(keyLabel("Patient ID:"));
        detailsPanel.add(idVal);
        detailsPanel.add(keyLabel("Full Name:"));
        detailsPanel.add(nameVal);
        detailsPanel.add(keyLabel("Service:"));
        detailsPanel.add(serviceVal);
        detailsPanel.add(keyLabel("Date:"));
        detailsPanel.add(dateVal);
        detailsPanel.add(keyLabel("Time:"));
        detailsPanel.add(timeVal);
        detailsPanel.add(keyLabel("Queue Number:"));
        detailsPanel.add(queueVal);
        detailsPanel.add(keyLabel("Status:"));
        detailsPanel.add(statusVal);

        card.add(noApptLabel);
        card.add(detailsPanel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        // Policy Note
        policyNoteLabel = new JLabel("<html><div style='width: 380px;'><i>Note: Cancellation and rescheduling are only allowed 2 days ahead of your appointment date.</i></div></html>");
        policyNoteLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        policyNoteLabel.setForeground(new Color(120, 120, 120));
        policyNoteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        policyNoteLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        card.add(policyNoteLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actions.setBackground(Color.WHITE);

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

        cancelBtn = UIUtils.createStyledButton("CANCEL APPOINTMENT");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.addActionListener(e -> {
            if (frame.lastAppointment != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel this appointment?",
                    "Confirm Cancel", JOptionPane.YES_NO_OPTION);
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
        card.add(actions);

        centerWrapper.add(card);

        // --- BOTTOM-LEFT: HOME BUTTON ---
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        bottomBar.setBackground(new Color(245, 247, 250));

        JButton back = UIUtils.createStyledButton("<- Home");
        back.addActionListener(e -> frame.showPage("HOME"));
        bottomBar.add(back);

        add(centerWrapper, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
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
        if (frame.lastAppointment == null) {
            noApptLabel.setVisible(true);
            policyNoteLabel.setVisible(false);
            idVal.setText("-");
            nameVal.setText("-");
            serviceVal.setText("-");
            dateVal.setText("-");
            timeVal.setText("-");
            queueVal.setText("-");
            statusVal.setText("-");
            editBtn.setEnabled(false);
            cancelBtn.setEnabled(false);
        } else {
            noApptLabel.setVisible(false);
            Appointment a = frame.lastAppointment;
            idVal.setText(a.getPatient().getPatientId());
            nameVal.setText(a.getPatient().getFullName());
            serviceVal.setText(a.getService());
            dateVal.setText(a.getDate().toString());
            timeVal.setText(a.getTime());
            queueVal.setText(a.getQueueNumber());
            statusVal.setText(a.getStatus().toString());

            boolean isPending = (a.getStatus() == Appointment.Status.PENDING);
            LocalDate today = LocalDate.now();
            boolean atLeastTwoDaysAhead = a.getDate().isAfter(today.plusDays(1));

            boolean canModify = isPending && atLeastTwoDaysAhead;
            editBtn.setEnabled(canModify);
            cancelBtn.setEnabled(canModify);

            policyNoteLabel.setVisible(true);
            if (isPending && !atLeastTwoDaysAhead) {
                policyNoteLabel.setForeground(new Color(180, 0, 0));
                policyNoteLabel.setText("<html><div style='width: 380px;'><i><b>Locked:</b> Cancellation and rescheduling are only allowed 2 days ahead of your appointment date.</i></div></html>");
            } else {
                policyNoteLabel.setForeground(new Color(120, 120, 120));
                policyNoteLabel.setText("<html><div style='width: 380px;'><i>Note: Cancellation and rescheduling are only allowed 2 days ahead of your appointment date.</i></div></html>");
            }
        }
    }
}