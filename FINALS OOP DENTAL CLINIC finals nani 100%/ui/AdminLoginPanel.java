package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import util.UIUtils;

public class AdminLoginPanel extends JPanel {
    private final MainFrame frame;
    private JPasswordField passwordField;

    public AdminLoginPanel(MainFrame frame) {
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

        JLabel title = new JLabel("Admin Login");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel prompt = new JLabel("Enter Admin Password:");
        prompt.setFont(new Font("Arial", Font.PLAIN, 14));
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = new JPasswordField(15);
        passwordField.setMaximumSize(new Dimension(200, 35));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setBorder(new LineBorder(UIUtils.BTN_BORDER));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton backBtn = UIUtils.createStyledButton("<- Back");
        backBtn.addActionListener(e -> frame.showPage("HOME"));

        JButton loginBtn = UIUtils.createStyledButton("Login");
        loginBtn.setBackground(new Color(200, 230, 200));
        
        // The login logic
        Runnable attemptLogin = () -> {
            String pass = new String(passwordField.getPassword());
            if (pass.equals("admin")) { // PASSWORD CHANGED TO 'admin'
                frame.isAdmin = true;
                passwordField.setText("");
                frame.showPage("ADMIN");
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect Password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        };

        // Attach the logic to the button
        loginBtn.addActionListener(e -> attemptLogin.run());

        // Attach the logic to the ENTER key on the password field
        passwordField.addActionListener(e -> attemptLogin.run());

        btnPanel.add(backBtn);
        btnPanel.add(loginBtn);

        card.add(title);
        card.add(prompt);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(passwordField);
        card.add(btnPanel);

        add(card);
    }
}