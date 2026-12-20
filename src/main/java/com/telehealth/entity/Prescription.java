package com.telehealth.entity;

import java.time.LocalDateTime;

public class Prescription {

    // Instance variables
    private int prescriptionId;
    private int appointmentId;
    private String consultationNotes;
    private LocalDateTime prescribedAt;

    // Default constructor
    public Prescription() {
    }

    // Parameterized constructor
    public Prescription(int prescriptionId, int appointmentId,
                        String consultationNotes,
                        LocalDateTime prescribedAt) {

        this.prescriptionId = prescriptionId;
        this.appointmentId = appointmentId;
        this.consultationNotes = consultationNotes;
        this.prescribedAt = prescribedAt;
    }


    // Getters and setters
    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getConsultationNotes() {
        return consultationNotes;
    }

    public void setConsultationNotes(String consultationNotes) {
        this.consultationNotes = consultationNotes;
    }

    public LocalDateTime getPrescribedAt() {
        return prescribedAt;
    }

    public void setPrescribedAt(LocalDateTime prescribedAt) {
        this.prescribedAt = prescribedAt;
    }

    @Override
    public String toString() {
        return "Prescription ID: " + prescriptionId
                + ", Appointment ID: " + appointmentId
                + ", Notes: " + consultationNotes
                + ", Prescribed At: " + prescribedAt;
    }
}