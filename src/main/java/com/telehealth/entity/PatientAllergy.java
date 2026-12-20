package com.telehealth.entity;

public class PatientAllergy {

    // Links patients with medicines they are allergic to
    private int patientId;
    private int medicineId;

    // Default constructor
    public PatientAllergy() {
    }

    // Parameterized constructor
    public PatientAllergy(int patientId, int medicineId) {
        this.patientId = patientId;
        this.medicineId = medicineId;
    }

    // Getters and setters
    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    @Override
    public String toString() {
        return "Patient ID: " + patientId
                + ", Allergic Medicine ID: " + medicineId;
    }
}