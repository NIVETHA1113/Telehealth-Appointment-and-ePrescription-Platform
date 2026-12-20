package com.telehealth.entity;

public class Speciality {

    // Instance variables
    private int specialityId;
    private String specialityName;

    // Default constructor
    public Speciality() {
    }

    // Parameterized constructor
    public Speciality(int specialityId, String specialityName) {
        this.specialityId = specialityId;
        this.specialityName = specialityName;
    }


    // Getters and setters
    public int getSpecialityId() {
        return specialityId;
    }

    public void setSpecialityId(int specialityId) {
        this.specialityId = specialityId;
    }

    public String getSpecialityName() {
        return specialityName;
    }

    public void setSpecialityName(String specialityName) {
        this.specialityName = specialityName;
    }

    @Override
    public String toString() {
        return "Speciality ID: " + specialityId
                + ", Name: " + specialityName;
    }
}
