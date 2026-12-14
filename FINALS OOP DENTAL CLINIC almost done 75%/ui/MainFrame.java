package ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Appointment;
import model.Patient;
import util.UIUtils;
import java.time.LocalDate;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Shared state
    public String selectedService = "";
    public LocalDate selectedDate = null;
    public String selectedTime = "";
    public Patient currentPatient = null;
    public String generatedQueueNumber = "";
    public Appointment lastAppointment = null;
    public Appointment editingAppointment = null;
    
    // NEW: Security state
    public boolean isAdmin = false; 

    // In-memory store
    final Set<String> bookedSlots = new HashSet<>();
    private final List<Appointment> allAppointments = new ArrayList<>();

    // Panels
    private HomePanel homePanel;
    private DateTimePanel dateTimePanel;
    private PatientInfoPanel patientInfoPanel;
    private ReviewPanel reviewPanel;
    private ConfirmationPanel confirmationPanel; 
    private MyAppointmentsPanel myApptsPanel;
    private AdminLoginPanel adminLoginPanel; // NEW
    private AdminPanel adminPanel;

    public MainFrame() {
        setTitle("KTJ Dental Clinic Booking System");
        setSize(950, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon icon = UIUtils.loadIcon("/ui/logo.png", 64, 64);
        if (icon == null) icon = UIUtils.loadIcon("/ui/logo.jpg", 64, 64);
        if (icon != null) setIconImage(icon.getImage());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 247, 250));

        homePanel = new HomePanel(this);
        dateTimePanel = new DateTimePanel(this);
        patientInfoPanel = new PatientInfoPanel(this);
        reviewPanel = new ReviewPanel(this);
        confirmationPanel = new ConfirmationPanel(this); 
        myApptsPanel = new MyAppointmentsPanel(this);
        adminLoginPanel = new AdminLoginPanel(this); // NEW
        adminPanel = new AdminPanel(this);

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(dateTimePanel, "DATETIME");
        mainPanel.add(patientInfoPanel, "INFO");
        mainPanel.add(reviewPanel, "REVIEW");
        mainPanel.add(confirmationPanel, "CONFIRMATION"); 
        mainPanel.add(myApptsPanel, "MYAPPTS");
        mainPanel.add(adminLoginPanel, "ADMIN_LOGIN"); // NEW
        mainPanel.add(adminPanel, "ADMIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "HOME");
    }

    public void showPage(String pageName) {
        switch (pageName) {
            case "DATETIME":     dateTimePanel.refresh(); break;
            case "INFO":         patientInfoPanel.refresh(); break; 
            case "REVIEW":       reviewPanel.refresh(); break;
            case "CONFIRMATION": confirmationPanel.refresh(); break; 
            case "MYAPPTS":      myApptsPanel.refresh(); break;
            case "ADMIN":        
                if (!isAdmin) { // SECURITY CHECK
                    cardLayout.show(mainPanel, "ADMIN_LOGIN");
                    return;
                }
                adminPanel.refresh(); 
                break;
        }
        cardLayout.show(mainPanel, pageName);
    }

    public boolean isSlotBooked(LocalDate date, String time) {
        return bookedSlots.contains(date.toString() + "|" + time);
    }

    public void saveAppointment(Appointment appointment) {
        allAppointments.add(appointment);
        bookedSlots.add(appointment.getDate().toString() + "|" + appointment.getTime());
    }

    public void removeAppointment(Appointment appointment) {
        allAppointments.remove(appointment);
        bookedSlots.remove(appointment.getDate().toString() + "|" + appointment.getTime());
    }

    public List<Appointment> getAllAppointments() {
        return allAppointments;
    }

    public void resetSystem() {
        selectedService = "";
        selectedTime = "";
        selectedDate = null;
        currentPatient = null;
        generatedQueueNumber = "";
        editingAppointment = null;
        showPage("HOME");
    }
}