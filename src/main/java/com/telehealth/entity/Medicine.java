package com.telehealth.entity;

public class Medicine {

    // Instance variables
    private int medicineId;
    private String medicineName;
    private String description;

    // Default constructor
    public Medicine() {
    }

    // Parameterized constructor
    public Medicine(int medicineId, String medicineName,
                    String description) {

        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.description = description;
    }

    // Getters and setters
    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Medicine ID: " + medicineId
                + ", Name: " + medicineName
                + ", Description: " + description;
    }
}