package model;

import java.time.LocalDate;

public class Appointment {
    public enum Status { PENDING, COMPLETED, CANCELLED }

    private Patient patient;
    private String service;
    private LocalDate date;
    private String time;
    private String queueNumber;
    private Status status;

    public Appointment(Patient patient, String service, LocalDate date, String time, String queueNumber) {
        this.patient = patient;
        this.service = service;
        this.date = date;
        this.time = time;
        this.queueNumber = queueNumber;
        this.status = Status.PENDING; // Default status
    }

    public Patient getPatient() { return patient; }
    public String getService() { return service; }
    public LocalDate getDate() { return date; }
    public String getTime() { return time; }
    public String getQueueNumber() { return queueNumber; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}