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

    // Shared state across pages
    public String selectedService = "";
    public LocalDate selectedDate = null;
    public String selectedTime = "";
    public Patient currentPatient = null;
    public String generatedQueueNumber = "";
    public Appointment lastAppointment = null;

    // In-memory store (acts as our temporary database)
    private final Set<String> bookedSlots = new HashSet<>();
    private final List<Appointment> allAppointments = new ArrayList<>();

    // Panels
    private HomePanel homePanel;
    private DateTimePanel dateTimePanel;
    private PatientInfoPanel patientInfoPanel;
    private ReviewPanel reviewPanel;
    private MyAppointmentsPanel myApptsPanel;
    private AdminPanel adminPanel;

    public MainFrame() {
        setTitle("KTJ Dental Clinic Booking System");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set Window Icon
        ImageIcon icon = UIUtils.loadIcon("/ui/logo.png", 64, 64);
        if (icon != null) setIconImage(icon.getImage());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(UIUtils.BG_COLOR);

        homePanel = new HomePanel(this);
        dateTimePanel = new DateTimePanel(this);
        patientInfoPanel = new PatientInfoPanel(this);
        reviewPanel = new ReviewPanel(this);
        myApptsPanel = new MyAppointmentsPanel(this);
        adminPanel = new AdminPanel(this);

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(dateTimePanel, "DATETIME");
        mainPanel.add(patientInfoPanel, "INFO");
        mainPanel.add(reviewPanel, "REVIEW");
        mainPanel.add(myApptsPanel, "MYAPPTS");
        mainPanel.add(adminPanel, "ADMIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "HOME");
    }

    public void showPage(String pageName) {
        // Refresh page data before showing it
        switch (pageName) {
            case "DATETIME": dateTimePanel.refresh(); break;
            case "REVIEW":   reviewPanel.refresh(); break;
            case "MYAPPTS":  myApptsPanel.refresh(); break;
            case "ADMIN":    adminPanel.refresh(); break;
        }
        cardLayout.show(mainPanel, pageName);
    }

    // --- In-Memory Database Logic ---
    public boolean isSlotBooked(LocalDate date, String time) {
        return bookedSlots.contains(date.toString() + "|" + time);
    }

    public void saveAppointment(Appointment appointment) {
        allAppointments.add(appointment);
        bookedSlots.add(appointment.getDate().toString() + "|" + appointment.getTime());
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
        showPage("HOME");
    }
}