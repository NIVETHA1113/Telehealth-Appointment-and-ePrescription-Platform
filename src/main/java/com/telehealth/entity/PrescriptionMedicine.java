package com.telehealth.entity;

public class PrescriptionMedicine {

    // Junction entity connecting prescriptions and medicines
    private int prescriptionId;
    private int medicineId;
    private String dosage;
    private int durationDays;

    // Default constructor
    public PrescriptionMedicine() {
    }

    // Parameterized constructor
    public PrescriptionMedicine(int prescriptionId,
                                int medicineId,
                                String dosage,
                                int durationDays) {

        this.prescriptionId = prescriptionId;
        this.medicineId = medicineId;
        this.dosage = dosage;
        this.durationDays = durationDays;
    }

    // Getters and setters
    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    @Override
    public String toString() {
        return "Prescription ID: " + prescriptionId
                + ", Medicine ID: " + medicineId
                + ", Dosage: " + dosage
                + ", Duration: " + durationDays + " days";
    }
}