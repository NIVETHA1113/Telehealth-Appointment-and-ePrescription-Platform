package com.telehealth.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {

    // Instance variables
    private int invoiceId;
    private int appointmentId;
    private BigDecimal consultationFee;
    private BigDecimal cancellationFee;

    // Generated column in MySQL
    private BigDecimal totalAmount;

    private LocalDateTime invoiceDate;

    // Default constructor
    public Invoice() {
    }

    // Parameterized constructor
    public Invoice(int invoiceId, int appointmentId,
                   BigDecimal consultationFee,
                   BigDecimal cancellationFee,
                   BigDecimal totalAmount,
                   LocalDateTime invoiceDate) {

        this.invoiceId = invoiceId;
        this.appointmentId = appointmentId;
        this.consultationFee = consultationFee;
        this.cancellationFee = cancellationFee;
        this.totalAmount = totalAmount;
        this.invoiceDate = invoiceDate;
    }

    // Getters and setters
    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public BigDecimal getCancellationFee() {
        return cancellationFee;
    }

    public void setCancellationFee(BigDecimal cancellationFee) {
        this.cancellationFee = cancellationFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    @Override
    public String toString() {
        return "Invoice ID: " + invoiceId
                + ", Appointment ID: " + appointmentId
                + ", Consultation Fee: " + consultationFee
                + ", Cancellation Fee: " + cancellationFee
                + ", Total Amount: " + totalAmount
                + ", Invoice Date: " + invoiceDate;
    }
}
