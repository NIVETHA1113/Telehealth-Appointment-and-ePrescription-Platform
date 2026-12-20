package com.telehealth.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Appointment {

    // Instance variables
    private int appointmentId;
    private int patientId;
    private int doctorId;
    private int specialityId;

    // Modern Java Date and Time API
    private LocalDateTime appointmentDateTime;

    // Enum provides type safety
    private AppointmentStatus status;

    // BigDecimal for monetary values
    private BigDecimal consultationFee;

    private LocalDateTime completedAt;

    // Default constructor
    public Appointment() {
    }

    // Parameterized constructor
    public Appointment(int appointmentId, int patientId,
                       int doctorId, int specialityId,
                       LocalDateTime appointmentDateTime,
                       AppointmentStatus status,
                       BigDecimal consultationFee,
                       LocalDateTime completedAt) {

        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.specialityId = specialityId;
        this.appointmentDateTime = appointmentDateTime;
        this.status = status;
        this.consultationFee = consultationFee;
        this.completedAt = completedAt;
    }


    // Getters and setters
    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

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

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public void setAppointmentDateTime(
            LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return "Appointment ID: " + appointmentId
                + ", Patient ID: " + patientId
                + ", Doctor ID: " + doctorId
                + ", Speciality ID: " + specialityId
                + ", Date and Time: " + appointmentDateTime
                + ", Status: " + status
                + ", Consultation Fee: " + consultationFee
                + ", Completed At: " + completedAt;
    }
}