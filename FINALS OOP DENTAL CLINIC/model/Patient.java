package model;

public class Patient {
    private String patientId;
    private String fullName;
    private String address;
    private String contactNumber;
    private String email;

    public Patient(String patientId, String fullName, String address, String contactNumber, String email) {
        this.patientId = patientId;
        this.fullName = fullName;
        this.address = address;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public String getPatientId() { return patientId; }
    public String getFullName() { return fullName; }
    public String getAddress() { return address; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }
}