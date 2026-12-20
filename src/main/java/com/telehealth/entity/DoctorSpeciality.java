package com.telehealth.entity;

public class DoctorSpeciality {

    private int doctorId;
    private int specialityId;

    // Default constructor
    public DoctorSpeciality() {
    }

    // Parameterized constructor
    public DoctorSpeciality(int doctorId, int specialityId) {
        this.doctorId = doctorId;
        this.specialityId = specialityId;
    }

    // Getters and setters
    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public int getSpecialityId() {
        return specialityId;
    }

    public void setSpecialityId(int specialityId) {
        this.specialityId = specialityId;
    }

    @Override
    public String toString() {
        return "Doctor ID: " + doctorId
                + ", Speciality ID: " + specialityId;
    }
}