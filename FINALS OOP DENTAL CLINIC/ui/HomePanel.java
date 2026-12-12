package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import util.UIUtils;

public class HomePanel extends JPanel {
    public HomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top Section: Logo & Title
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UIUtils.BG_COLOR);

        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ImageIcon icon = UIUtils.loadIcon("/ui/logo.png", 150, 150);
        if (icon != null) logoLabel.setIcon(icon);
        else logoLabel.setText("[Logo Not Found — place logo.png inside ui/]");

        JLabel title = new JLabel("Welcome to KTJ Dental Clinic");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 0, 5, 0));

        JLabel subtitle = new JLabel("Your smile, our priority — Book your appointment today!");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.DARK_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logoLabel);
        header.add(title);
        header.add(subtitle);

        // Center Section: Services Scrollable List
        JPanel services = new JPanel();
        services.setLayout(new BoxLayout(services, BoxLayout.Y_AXIS));
        services.setBackground(UIUtils.BG_COLOR);
        services.setBorder(new EmptyBorder(15, 0, 15, 0));

        String[] list = {"Brace", "Brace adjustment", "Extraction",
                         "Restoration", "Retainers", "Teeth Whitening"};
        for (String s : list) {
            JButton btn = UIUtils.createStyledButton(s);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(320, 42));
            btn.addActionListener(e -> {
                frame.selectedService = s;
                frame.showPage("DATETIME");
            });
            services.add(btn);
            services.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        JScrollPane scroll = new JScrollPane(services);
        scroll.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(UIUtils.BTN_BORDER), "Our Services"));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Bottom Section: Other Buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottom.setBackground(UIUtils.BG_COLOR);
        
        JButton myAppts = UIUtils.createStyledButton("My Recent Appointment");
        myAppts.addActionListener(e -> frame.showPage("MYAPPTS"));
        
        JButton admin = UIUtils.createStyledButton("Admin / Reports");
        admin.addActionListener(e -> frame.showPage("ADMIN"));
        
        bottom.add(myAppts);
        bottom.add(admin);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}