package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Random;
import model.Patient;
import util.UIUtils;

public class PatientInfoPanel extends JPanel {
    private final MainFrame frame;
    private JTextField nameField, addressField, contactField, emailField;
    private JLabel nameErr, addrErr, contactErr, emailErr;

    public PatientInfoPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(UIUtils.BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(UIUtils.createTitleLabel("Patient Information"), gbc);

        gbc.gridwidth = 1;
        nameField = new JTextField(20);
        addressField = new JTextField(20);
        contactField = new JTextField(20);
        emailField = new JTextField(20);
        
        nameErr = errLabel(); addrErr = errLabel();
        contactErr = errLabel(); emailErr = errLabel();

        addRow(gbc, 1, "Full Name:", nameField, nameErr);
        addRow(gbc, 2, "Address:", addressField, addrErr);
        addRow(gbc, 3, "Contact Number:", contactField, contactErr);
        addRow(gbc, 4, "Email:", emailField, emailErr);

        // Bottom Bar
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UIUtils.BG_COLOR);
        bottom.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton backBtn = UIUtils.createStyledButton("← Back");
        backBtn.addActionListener(e -> frame.showPage("DATETIME"));

        JButton nextBtn = UIUtils.createStyledButton("Confirm & Review →");
        nextBtn.addActionListener(e -> handleConfirm());

        bottom.add(backBtn, BorderLayout.WEST);
        bottom.add(nextBtn, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3;
        add(bottom, gbc);
    }

    private JLabel errLabel() {
        JLabel l = new JLabel(" ");
        l.setForeground(Color.RED);
        l.setFont(new Font("Arial", Font.PLAIN, 11));
        return l;
    }

    private void addRow(GridBagConstraints gbc, int row, String label, JTextField field, JLabel err) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        add(new JLabel(label), gbc);
        gbc.gridx = 1;
        field.setBorder(new LineBorder(UIUtils.BTN_BORDER));
        add(field, gbc);
        gbc.gridx = 2;
        add(err, gbc);
    }

    private void handleConfirm() {
        boolean ok = true;

        // Name Validation
        if (nameField.getText().trim().isEmpty()) {
            nameErr.setText("Required"); ok = false;
        } else nameErr.setText(" ");

        // Address Validation
        if (addressField.getText().trim().isEmpty()) {
            addrErr.setText("Required"); ok = false;
        } else addrErr.setText(" ");

        // Contact Validation (digits only, 7-15 length)
        String contact = contactField.getText().trim();
        if (contact.isEmpty()) {
            contactErr.setText("Required"); ok = false;
        } else if (!contact.matches("\\d{7,15}")) {
            contactErr.setText("Invalid format (7-15 digits)"); ok = false;
        } else contactErr.setText(" ");

        // Email Validation (basic regex)
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            emailErr.setText("Required"); ok = false;
        } else if (!email.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            emailErr.setText("Invalid email format"); ok = false;
        } else emailErr.setText(" ");

        if (!ok) return; // Stop if validation fails

        // Generate ID & Queue Number
        String id = "PAT-" + (1000 + new Random().nextInt(9000));
        frame.generatedQueueNumber = "Q-" + (10 + new Random().nextInt(90));
        frame.currentPatient = new Patient(id, nameField.getText().trim(),
            addressField.getText().trim(), contact, email);
            
        frame.showPage("REVIEW");
    }
}