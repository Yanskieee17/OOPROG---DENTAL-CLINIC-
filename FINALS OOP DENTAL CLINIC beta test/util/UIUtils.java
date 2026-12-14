package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class UIUtils {
    public static final Color BG_COLOR = Color.WHITE;
    public static final Color TEXT_COLOR = Color.BLACK;
    public static final Color BTN_BG = new Color(245, 245, 245);
    public static final Color BTN_BORDER = new Color(180, 180, 180);
    public static final Color BTN_HOVER = new Color(225, 225, 225);

    public static JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(BTN_BG);
        btn.setForeground(TEXT_COLOR);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BTN_BORDER, 1),
            new EmptyBorder(6, 16, 6, 16)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(BTN_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(BTN_BG);
            }
        });
        return btn;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));
        label.setForeground(TEXT_COLOR);
        label.setBorder(new EmptyBorder(10, 0, 10, 0));
        return label;
    }

    // Reliable resource loading (works no matter where you run it from)
    public static ImageIcon loadIcon(String path, int w, int h) {
        try {
            java.net.URL url = UIUtils.class.getResource(path);
            if (url == null) return null;
            ImageIcon original = new ImageIcon(url);
            Image scaled = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }
}