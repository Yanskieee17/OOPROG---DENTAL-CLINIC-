package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import util.UIUtils;

public class HomePanel extends JPanel {
    public HomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250)); 
        
        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setBackground(new Color(245, 247, 250)); 
        mainWrapper.setBorder(new EmptyBorder(20, 50, 20, 50));

        // --- HEADER SECTION ---
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(245, 247, 250)); 
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ImageIcon icon = UIUtils.loadIcon("/ui/logo.png", 120, 120); 
        if (icon == null) icon = UIUtils.loadIcon("/ui/logo.jpg", 120, 120);
        
        if (icon != null) {
            logoLabel.setIcon(icon);
        } else {
            logoLabel.setText("[Logo Not Found]");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        }

        JLabel title = new JLabel("KTJ Dental Clinic");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(10, 0, 5, 0));

        JLabel subtitle = new JLabel("Your smile, our priority — Book your appointment today!");
        subtitle.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitle.setForeground(Color.DARK_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logoLabel);
        header.add(title);
        header.add(subtitle);

        // --- CENTER SECTION (Services Grid) ---
        JPanel gridWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        gridWrapper.setBackground(new Color(245, 247, 250)); 

        JPanel servicesGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        servicesGrid.setBackground(new Color(245, 247, 250)); 
        servicesGrid.setPreferredSize(new Dimension(700, 400)); 

        String[] list = {
            "Brace", "Brace adjustment", "Extraction", "Restoration", 
            "Retainers", "Teeth Whitening", "Root Canal Therapy", 
            "Braces Removal", "Impacted Surgery", "Oral Rehab"
        };

        for (String s : list) {
            JPanel card = new JPanel(new BorderLayout(10, 0));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UIUtils.BTN_BORDER, 1, true),
                new EmptyBorder(10, 15, 10, 15)
            ));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JButton serviceNameBtn = new JButton("<html><u>" + s + "</u></html>");
            serviceNameBtn.setFont(new Font("Serif", Font.BOLD, 16));
            serviceNameBtn.setForeground(new Color(20, 20, 20));
            serviceNameBtn.setContentAreaFilled(false);
            serviceNameBtn.setBorderPainted(false);
            serviceNameBtn.setFocusPainted(false);
            serviceNameBtn.setHorizontalAlignment(SwingConstants.LEFT);
            serviceNameBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            JButton bookBtn = UIUtils.createStyledButton("BOOK");
            bookBtn.setFont(new Font("Arial", Font.BOLD, 12));
            bookBtn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 1),
                new EmptyBorder(3, 15, 3, 15) 
            ));

            JPanel buttonWrapper = new JPanel(new GridBagLayout());
            buttonWrapper.setBackground(Color.WHITE);
            buttonWrapper.add(bookBtn);
            
            Runnable bookAction = () -> {
                frame.currentPatient = null; 
                frame.generatedQueueNumber = "";
                frame.selectedService = s;
                frame.showPage("DATETIME");
            };

            serviceNameBtn.addActionListener(e -> bookAction.run());
            bookBtn.addActionListener(e -> bookAction.run());

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    bookAction.run();
                }
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(new Color(245, 245, 245));
                    buttonWrapper.setBackground(new Color(245, 245, 245));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(Color.WHITE);
                    buttonWrapper.setBackground(Color.WHITE);
                }
            });

            card.add(serviceNameBtn, BorderLayout.CENTER);
            card.add(buttonWrapper, BorderLayout.EAST); 
            servicesGrid.add(card);
        }

        JScrollPane scroll = new JScrollPane(servicesGrid);
        scroll.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(UIUtils.BTN_BORDER), "Our Services", 
            0, 0, new Font("Arial", Font.BOLD, 14))
        );
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(new Color(245, 247, 250)); 
        scroll.setPreferredSize(new Dimension(760, 350)); 
        
        gridWrapper.add(scroll);

        // --- BOTTOM SECTION ---
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottom.setBackground(new Color(245, 247, 250)); 
        
        JButton myAppts = UIUtils.createStyledButton("My Recent Appointment");
        myAppts.addActionListener(e -> frame.showPage("MYAPPTS"));
        
        // THE NEW ADMIN LOGIN BUTTON
        JButton adminLogin = UIUtils.createStyledButton("Admin Login");
        adminLogin.addActionListener(e -> frame.showPage("ADMIN_LOGIN"));
        
        bottom.add(myAppts);
        bottom.add(adminLogin);

        mainWrapper.add(header, BorderLayout.NORTH);
        mainWrapper.add(gridWrapper, BorderLayout.CENTER);
        mainWrapper.add(bottom, BorderLayout.SOUTH);

        add(mainWrapper, BorderLayout.CENTER);
    }
}