package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import util.UIUtils;

public class ConfirmationPanel extends JPanel {
    private final MainFrame frame;
    private JLabel nameLabel, serviceLabel, dateTimeLabel, idLabel, queueLabel;

    public ConfirmationPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1, true),
            new EmptyBorder(40, 50, 40, 50)
        ));

        JLabel successTitle = new JLabel("APPOINTMENT CONFIRMED");
        successTitle.setFont(new Font("Arial", Font.BOLD, 22));
        successTitle.setForeground(new Color(0, 150, 0));
        successTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        successTitle.setBorder(new EmptyBorder(10, 0, 5, 0));

        JLabel subTitle = new JLabel("Thank you for booking with KTJ Dental Clinic.");
        subTitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subTitle.setForeground(Color.GRAY);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subTitle.setBorder(new EmptyBorder(0, 0, 20, 0));

        card.add(successTitle);
        card.add(subTitle);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(400, 2));
        card.add(sep);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        infoPanel.setBackground(Color.WHITE);

        nameLabel = new JLabel(); serviceLabel = new JLabel();
        dateTimeLabel = new JLabel(); idLabel = new JLabel(); queueLabel = new JLabel();

        Font infoFont = new Font("Arial", Font.PLAIN, 15);
        JLabel[] labels = {nameLabel, serviceLabel, dateTimeLabel, idLabel, queueLabel};
        for (JLabel l : labels) {
            l.setFont(infoFont);
            l.setForeground(Color.BLACK); 
        }

        infoPanel.add(nameLabel);
        infoPanel.add(serviceLabel);
        infoPanel.add(dateTimeLabel);
        infoPanel.add(idLabel);
        infoPanel.add(queueLabel); 

        card.add(infoPanel);
        card.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btns.setBackground(Color.WHITE);

        JButton bookAnotherBtn = UIUtils.createStyledButton("Book Another");
        bookAnotherBtn.addActionListener(e -> frame.resetSystem());
        
        JButton homeBtn = UIUtils.createStyledButton("Go to Home Page");
        homeBtn.setBackground(new Color(230, 230, 230));
        homeBtn.addActionListener(e -> frame.resetSystem());

        btns.add(bookAnotherBtn);
        btns.add(homeBtn);
        card.add(btns);

        add(card);
    }

    public void refresh() {
        if (frame.lastAppointment != null) {
            nameLabel.setText("Name: " + frame.lastAppointment.getPatient().getFullName());
            serviceLabel.setText("Service: " + frame.lastAppointment.getService());
            dateTimeLabel.setText("Schedule: " + frame.lastAppointment.getDate() + " at " + frame.lastAppointment.getTime());
            idLabel.setText("Patient ID: " + frame.lastAppointment.getPatient().getPatientId());
            queueLabel.setText("Queue Number: " + frame.lastAppointment.getQueueNumber());
        }
    }
}