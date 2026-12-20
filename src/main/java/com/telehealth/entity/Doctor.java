package com.telehealth.entity;

import java.math.BigDecimal;

public class Doctor {

    // Private instance variables - Encapsulation
    private int doctorId;
    private String doctorName;
    private String phone;
    private String email;

    // BigDecimal ensures exact monetary calculations
    private BigDecimal consultationFee;

    // Default constructor
    public Doctor() {
    }

    // Parameterized constructor - Existing doctor
    public Doctor(int doctorId, String doctorName,
                  String phone, String email,
                  BigDecimal consultationFee) {

        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.phone = phone;
        this.email = email;
        this.consultationFee = consultationFee;
    }

    // Getters and Setters

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    // Method overriding - Display doctor details
    @Override
    public String toString() {
        return "Doctor ID: " + doctorId
                + ", Name: " + doctorName
                + ", Phone: " + phone
                + ", Email: " + email
                + ", Consultation Fee: " + consultationFee;
    }
}
