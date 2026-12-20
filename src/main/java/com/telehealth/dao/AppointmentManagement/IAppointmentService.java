package com.telehealth.dao.AppointmentManagement;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.telehealth.entity.Appointment;
import com.telehealth.exception.TelehealthException;

public interface IAppointmentService {

    int bookAppointment(
            int patientId,
            int doctorId,
            int specialityId,
            LocalDateTime appointmentDateTime)
            throws SQLException, TelehealthException;

    boolean rescheduleAppointment(
            int appointmentId,
            LocalDateTime newDateTime)
            throws SQLException, TelehealthException;

    boolean cancelAppointment(int appointmentId)
            throws SQLException, TelehealthException;

    Appointment getAppointmentById(int appointmentId)
            throws SQLException, TelehealthException;

    List<Appointment> getAllAppointments()
            throws SQLException;

    List<Appointment> getAppointmentHistory(int patientId)
            throws SQLException, TelehealthException;
}