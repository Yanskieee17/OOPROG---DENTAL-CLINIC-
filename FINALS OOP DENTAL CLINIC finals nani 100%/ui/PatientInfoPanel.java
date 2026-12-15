package ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Random;
import model.Patient;
import util.UIUtils;

public class PatientInfoPanel extends JPanel {
    private final MainFrame frame;
    private JTextField nameField, addressField, contactField, emailField;
    private JLabel nameErr, addrErr, contactErr, emailErr;
    private JCheckBox consentBox;

    public PatientInfoPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250)); 
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(UIUtils.createTitleLabel("Patient Information"), gbc);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE); 
        formPanel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(UIUtils.BTN_BORDER, 1), 
            "Please fill in your details", 
            TitledBorder.LEFT, TitledBorder.TOP, 
            new Font("Arial", Font.BOLD, 16)) 
        );

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(15, 20, 15, 20); 
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.gridwidth = 1;

        Font largeFont = new Font("Arial", Font.PLAIN, 16);

        nameField = new JTextField(30);
        addressField = new JTextField(30);
        contactField = new JTextField(30);
        emailField = new JTextField(30);
        
        JTextField[] fields = {nameField, addressField, contactField, emailField};
        for (JTextField f : fields) {
            f.setFont(largeFont);
            f.setPreferredSize(new Dimension(300, 40)); 
            f.setBorder(new LineBorder(UIUtils.BTN_BORDER));
        }

        UIUtils.setPlaceholder(nameField, "e.g., Juan Dela Cruz");
        UIUtils.setPlaceholder(addressField, "e.g., 123 Main St, City");
        UIUtils.setPlaceholder(contactField, "e.g., 09123456789");
        UIUtils.setPlaceholder(emailField, "e.g., juan@email.com");
        
        nameErr = errLabel(); addrErr = errLabel();
        contactErr = errLabel(); emailErr = errLabel();

        addRow(formPanel, fgbc, 0, "Full Name:", nameField, nameErr);
        addRow(formPanel, fgbc, 1, "Address:", addressField, addrErr);
        addRow(formPanel, fgbc, 2, "Contact Number:", contactField, contactErr);
        addRow(formPanel, fgbc, 3, "Email:", emailField, emailErr);

        gbc.gridy = 1; gbc.gridwidth = 3;
        add(formPanel, gbc);

        consentBox = new JCheckBox("<html><body style='width: 500px; font-family: Arial; font-size: 11px;'>"
            + "BY CHECKING, YOU CONSENT TO RECEIVE SMS MESSAGES FROM THIS BUSINESS VIA ACUITY SCHEDULING "
            + "REGARDING APPOINTMENT CONFIRMATIONS, REMINDERS, WAITLIST AVAILABILITY, AND SERVICE UPDATES. "
            + "MESSAGE FREQUENCY VARIES. MESSAGE AND DATA RATES MAY APPLY."
            + "</body></html>");
        consentBox.setBackground(new Color(245, 247, 250)); 
        consentBox.setFocusPainted(false);
        
        gbc.gridy = 2; 
        add(consentBox, gbc);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(245, 247, 250)); 
        bottom.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton backBtn = UIUtils.createStyledButton("<- Back");
        backBtn.addActionListener(e -> frame.showPage("DATETIME"));

        JButton nextBtn = UIUtils.createStyledButton("Confirm & Review ->");
        nextBtn.addActionListener(e -> handleConfirm(false));

        bottom.add(backBtn, BorderLayout.WEST);
        bottom.add(nextBtn, BorderLayout.EAST);

        gbc.gridy = 3; 
        add(bottom, gbc);

        setupKeyboardNavigation(nameField, addressField);
        setupKeyboardNavigation(addressField, contactField);
        setupKeyboardNavigation(contactField, emailField);
        setupKeyboardNavigation(emailField, consentBox); 

        // Pressing Enter in any text field triggers validation with Enter flag
        setupEnterKey(nameField);
        setupEnterKey(addressField);
        setupEnterKey(contactField);
        setupEnterKey(emailField);
    }

    public void refresh() {
        if (frame.currentPatient == null) {
            nameField.setText("e.g., Juan Dela Cruz");
            nameField.setForeground(Color.GRAY);
            addressField.setText("e.g., 123 Main St, City");
            addressField.setForeground(Color.GRAY);
            contactField.setText("e.g., 09123456789");
            contactField.setForeground(Color.GRAY);
            emailField.setText("e.g., juan@email.com");
            emailField.setForeground(Color.GRAY);
            consentBox.setSelected(false);
            
            nameErr.setText(" "); addrErr.setText(" ");
            contactErr.setText(" "); emailErr.setText(" ");
        } else {
            nameField.setForeground(Color.BLACK);
            nameField.setText(frame.currentPatient.getFullName());
            addressField.setForeground(Color.BLACK);
            addressField.setText(frame.currentPatient.getAddress());
            contactField.setForeground(Color.BLACK);
            contactField.setText(frame.currentPatient.getContactNumber());
            emailField.setForeground(Color.BLACK);
            emailField.setText(frame.currentPatient.getEmail());
            consentBox.setSelected(true);
        }
    }

    private void setupEnterKey(JTextField field) {
        field.addActionListener(e -> handleConfirm(true));
    }

    private void setupKeyboardNavigation(JComponent current, JComponent next) {
        current.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
        current.getActionMap().put("moveDown", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                next.requestFocusInWindow();
            }
        });
    }

    private JLabel errLabel() {
        JLabel l = new JLabel(" ");
        l.setForeground(Color.RED);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        return l;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field, JLabel err) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 14)); 
        panel.add(l, gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
        gbc.gridx = 2;
        panel.add(err, gbc);
    }

    private void handleConfirm(boolean fromEnterKey) {
        boolean ok = true;
        boolean hasEmpty = false;

        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();

        // Check Name
        if (name.isEmpty() || name.startsWith("e.g.,")) { 
            nameErr.setText("Required"); 
            ok = false; 
            hasEmpty = true;
        } else {
            nameErr.setText(" ");
        }

        // Check Address
        if (address.isEmpty() || address.startsWith("e.g.,")) { 
            addrErr.setText("Required"); 
            ok = false; 
            hasEmpty = true;
        } else {
            addrErr.setText(" ");
        }

        // Check Contact Number (Separate error for letters vs length)
        if (contact.isEmpty() || contact.startsWith("e.g.,")) { 
            contactErr.setText("Required"); 
            ok = false; 
            hasEmpty = true;
        } else if (!contact.matches("\\d+")) {
            // Has letters or symbols
            contactErr.setText("Numbers only (no letters/symbols)"); 
            ok = false; 
        } else if (!contact.matches("\\d{11}")) {
            // All digits, but wrong length
            contactErr.setText("Must be exactly 11 digits"); 
            ok = false; 
        } else {
            contactErr.setText(" ");
        }

        // Check Email
        if (email.isEmpty() || email.startsWith("e.g.,")) { 
            emailErr.setText("Required"); 
            ok = false; 
            hasEmpty = true;
        } else if (!email.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) { 
            emailErr.setText("Invalid email format"); 
            ok = false; 
        } else {
            emailErr.setText(" ");
        }

        // Check consent
        if (!consentBox.isSelected()) {
            JOptionPane.showMessageDialog(this, 
                "You must check the SMS consent box to proceed.", 
                "Consent Required", JOptionPane.WARNING_MESSAGE);
            ok = false;
        }

        // If Enter key was pressed and there are empty fields, show explicit popup
        if (fromEnterKey && hasEmpty) {
            JOptionPane.showMessageDialog(this, 
                "Please fill in all blank fields before proceeding.", 
                "Incomplete Details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!ok) return;

        String id = frame.currentPatient != null && frame.currentPatient.getPatientId() != null ? 
                    frame.currentPatient.getPatientId() : "PAT-" + (1000 + new Random().nextInt(9000));

        if (frame.editingAppointment != null) {
            if (!frame.editingAppointment.getDate().equals(frame.selectedDate) || 
                !frame.editingAppointment.getTime().equals(frame.selectedTime)) {
                frame.generatedQueueNumber = frame.getNextQueueNumber(frame.selectedDate, frame.selectedTime);
            } else {
                frame.generatedQueueNumber = frame.editingAppointment.getQueueNumber();
            }
        } else {
            frame.generatedQueueNumber = frame.getNextQueueNumber(frame.selectedDate, frame.selectedTime);
        }

        frame.currentPatient = new Patient(id, name, address, contact, email);
        frame.showPage("REVIEW");
    }
}