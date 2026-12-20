package com.telehealth.dao.AppointmentManagement;

import java.io.IOException;         
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.telehealth.entity.Appointment;
import com.telehealth.entity.AppointmentStatus;
import com.telehealth.exception.AppointmentConflictException;
import com.telehealth.exception.InvalidAppointmentStateException;
import com.telehealth.exception.InvalidInputException;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.exception.TelehealthException;
import com.telehealth.util.DBConnection;

public class AppointmentService
        implements IAppointmentService, AutoCloseable {

    private final Connection connection;

    private static final BigDecimal CANCELLATION_FEE =
            new BigDecimal("100.00");

    public AppointmentService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // BOOK APPOINTMENT
    // ==========================================

    @Override
public int bookAppointment(
        int patientId,
        int doctorId,
        int specialityId,
        LocalDateTime appointmentDateTime)
        throws SQLException, TelehealthException {

    // Validate appointment date and time
    validateDateTime(appointmentDateTime);

    appointmentDateTime =
            appointmentDateTime.truncatedTo(ChronoUnit.SECONDS);
            //removes milliseconds/nanoseconds so the timestamp only keeps precision up to seconds

    // Validate patient
    validatePatient(patientId);

    // Begin transaction
    connection.setAutoCommit(false);

    try {

        // Lock doctor record
        lockDoctor(doctorId);

        // Validate doctor's speciality
        validateDoctorSpeciality(doctorId, specialityId);

        // BR1 - Prevent double booking
        checkAppointmentConflict(
            doctorId, appointmentDateTime, 0);

        // BR4 - Calculate consultation fee
        BigDecimal fee = calculateConsultationFee(
            patientId, doctorId, appointmentDateTime);

        // Call stored procedure
        String sql = "{CALL BookAppointment(?, ?, ?, ?, ?, ?)}";

        int appointmentId;

        try (CallableStatement cs =
                connection.prepareCall(sql)) {
         //  //CallableStatement is a JDBC interface specifically designed to execute procedures.           

            // Input parameters
            cs.setInt(1, patientId);
            cs.setInt(2, doctorId);
            cs.setInt(3, specialityId);

            cs.setTimestamp(
                4, Timestamp.valueOf(appointmentDateTime));

            cs.setBigDecimal(5, fee);

            // Output parameter which is the generated id after insert
            cs.registerOutParameter(6, Types.INTEGER);

            // Execute stored procedure
            cs.execute();

            // Retrieve generated appointment ID
            appointmentId = cs.getInt(6);

            if (appointmentId <= 0) {

                throw new SQLException(
                    "Appointment ID could not be generated.");
            }
        }

        // Save changes permanently
        connection.commit();

        return appointmentId;

    } catch (SQLException | TelehealthException e) {

        // Undo database changes if an error occurs
        connection.rollback();

        throw e;

    } finally {

        connection.setAutoCommit(true);
    }
}

    // ==========================================
    // RESCHEDULE APPOINTMENT
    // ==========================================

    @Override
    public boolean rescheduleAppointment(
            int appointmentId,
            LocalDateTime newDateTime)
            throws SQLException, TelehealthException {

        validateDateTime(newDateTime);

        newDateTime =
                newDateTime.truncatedTo(ChronoUnit.SECONDS);

        Appointment appointment =
                getAppointmentById(appointmentId);

        connection.setAutoCommit(false);

        try {

            lockDoctor(appointment.getDoctorId());

            appointment = getAppointmentById(appointmentId);

            validateBookedStatus(appointment);

            // Exclude the current appointment from conflict check
            checkAppointmentConflict(
                appointment.getDoctorId(),
                newDateTime,
                appointmentId);

            // Recalculate fee for the new appointment date
            BigDecimal fee = calculateConsultationFee(
                appointment.getPatientId(),
                appointment.getDoctorId(),
                newDateTime);

            String sql = "UPDATE Appointment "
                    + "SET appointment_datetime = ?, "
                    + "consultation_fee = ? "
                    + "WHERE appointment_id = ? "
                    + "AND status = 'Booked'";

            boolean updated;

            try (PreparedStatement ps =
                    connection.prepareStatement(sql)) {

                ps.setTimestamp(
                    1, Timestamp.valueOf(newDateTime));

                ps.setBigDecimal(2, fee);
                ps.setInt(3, appointmentId);

                updated = ps.executeUpdate() > 0;
            }

            if (!updated) {

                throw new InvalidAppointmentStateException(
                    "Appointment could not be rescheduled.");
            }

            connection.commit();

            return true;

        } catch (SQLException | TelehealthException e) {

            connection.rollback();
            throw e;

        } finally {

            connection.setAutoCommit(true);
        }
    }


    // ==========================================
    // CANCEL APPOINTMENT
    // ==========================================

    @Override
    public boolean cancelAppointment(int appointmentId)
            throws SQLException, TelehealthException {

        Appointment appointment =
                getAppointmentById(appointmentId);

        connection.setAutoCommit(false);

        try {

            lockDoctor(appointment.getDoctorId());

            appointment = getAppointmentById(appointmentId);

            validateBookedStatus(appointment);

            LocalDateTime now = LocalDateTime.now();

            if (!appointment.getAppointmentDateTime()
                            .isAfter(now)) {

                throw new InvalidAppointmentStateException(
                    "Past appointments cannot be cancelled.");
            }

            // BR3 - Calculate cancellation fee
            BigDecimal cancellationFee = BigDecimal.ZERO;

            if (appointment.getAppointmentDateTime()
                           .isBefore(now.plusHours(2))) {

                cancellationFee = CANCELLATION_FEE;
            }

            // Update appointment status
            String updateSql = "UPDATE Appointment "
                    + "SET status = 'Cancelled' "
                    + "WHERE appointment_id = ? "
                    + "AND status = 'Booked'";

            try (PreparedStatement ps =
                    connection.prepareStatement(updateSql)) {

                ps.setInt(1, appointmentId);

                if (ps.executeUpdate() == 0) {

                    throw new InvalidAppointmentStateException(
                        "Appointment could not be cancelled.");
                }
            }

            // Generate cancellation invoice
            String invoiceSql = "INSERT INTO Invoice "
                    + "(appointment_id, consultation_fee, "
                    + "cancellation_fee) VALUES (?, ?, ?)";

            try (PreparedStatement ps =
                    connection.prepareStatement(invoiceSql)) {

                ps.setInt(1, appointmentId);
                ps.setBigDecimal(2, BigDecimal.ZERO);
                ps.setBigDecimal(3, cancellationFee);

                ps.executeUpdate();
            }

            connection.commit();

            return true;

        } catch (SQLException | TelehealthException e) {

            connection.rollback();
            throw e;

        } finally {

            connection.setAutoCommit(true);
        }
    }


    // ==========================================
    // GET APPOINTMENT BY ID
    // ==========================================

    @Override
    public Appointment getAppointmentById(int appointmentId)
            throws SQLException, TelehealthException {

        String sql = "SELECT * FROM Appointment "
                + "WHERE appointment_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapAppointment(rs);
                }
            }
        }

        throw new RecordNotFoundException(
            "Appointment not found: " + appointmentId);
    }


    // ==========================================
    // RETRIEVE ALL APPOINTMENTS
    // ==========================================

    @Override
    public List<Appointment> getAllAppointments()
            throws SQLException {

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT * FROM Appointment "
                + "ORDER BY appointment_datetime";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                appointments.add(mapAppointment(rs));
            }
        }

        return appointments;
    }


    // ==========================================
    // PATIENT APPOINTMENT HISTORY
    // ==========================================

    @Override
    public List<Appointment> getAppointmentHistory(int patientId)
            throws SQLException, TelehealthException {

        validatePatient(patientId);

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT * FROM Appointment "
                + "WHERE patient_id = ? "
                + "ORDER BY appointment_datetime DESC";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    appointments.add(mapAppointment(rs));
                }
            }
        }

        return appointments;
    }


    // ==========================================
    // BR1 - APPOINTMENT CONFLICT DETECTION
    // ==========================================

    private void checkAppointmentConflict(
            int doctorId,
            LocalDateTime dateTime,
            int excludedAppointmentId)
            throws SQLException, AppointmentConflictException {

        String sql = "SELECT appointment_id FROM Appointment "
                + "WHERE doctor_id = ? "
                + "AND appointment_datetime = ? "
                + "AND status <> 'Cancelled' "
                + "AND appointment_id <> ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setTimestamp(2, Timestamp.valueOf(dateTime));
            ps.setInt(3, excludedAppointmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    throw new AppointmentConflictException(
                        "Doctor already has an appointment "
                        + "at the selected time.");
                }
            }
        }
    }


    // ==========================================
    // BR4 - CONSULTATION FEE CALCULATION
    // ==========================================

    private BigDecimal calculateConsultationFee(
            int patientId,
            int doctorId,
            LocalDateTime appointmentDateTime)
            throws SQLException, RecordNotFoundException {

        LocalDateTime now = LocalDateTime.now();

        String followUpSql =
                "SELECT appointment_id FROM Appointment "
                + "WHERE patient_id = ? "
                + "AND doctor_id = ? "
                + "AND status = 'Completed' "
                + "AND completed_at BETWEEN ? AND ? "
                + "AND completed_at >= ? "
                + "LIMIT 1";

        try (PreparedStatement ps =
                connection.prepareStatement(followUpSql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);

            ps.setTimestamp(
                3, Timestamp.valueOf(now.minusDays(7)));

            ps.setTimestamp(
                4, Timestamp.valueOf(now));

            ps.setTimestamp(
                5, Timestamp.valueOf(
                    appointmentDateTime.minusDays(7)));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // Eligible free follow-up
                    return BigDecimal.ZERO;
                }
            }
        }

        // Otherwise retrieve normal consultation fee
        String feeSql = "SELECT consultation_fee FROM Doctor "
                + "WHERE doctor_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(feeSql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getBigDecimal("consultation_fee");
                }
            }
        }

        throw new RecordNotFoundException(
            "Doctor not found: " + doctorId);
    }


    // ==========================================
    // VALIDATE PATIENT
    // ==========================================

    private void validatePatient(int patientId)
            throws SQLException, RecordNotFoundException {

        String sql = "SELECT patient_id FROM Patient "
                + "WHERE patient_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new RecordNotFoundException(
                        "Patient not found: " + patientId);
                }
            }
        }
    }


    // ==========================================
    // VALIDATE DOCTOR AND LOCK RECORD
    // ==========================================

    private void lockDoctor(int doctorId)
            throws SQLException, RecordNotFoundException {

        String sql = "SELECT doctor_id FROM Doctor "
                + "WHERE doctor_id = ? FOR UPDATE";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new RecordNotFoundException(
                        "Doctor not found: " + doctorId);
                }
            }
        }
    }


    // ==========================================
    // VALIDATE DOCTOR SPECIALITY
    // ==========================================

    private void validateDoctorSpeciality(
            int doctorId, int specialityId)
            throws SQLException, InvalidInputException {

        String sql = "SELECT doctor_id FROM DoctorSpeciality "
                + "WHERE doctor_id = ? AND speciality_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setInt(2, specialityId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new InvalidInputException(
                        "Doctor is not associated with "
                        + "the selected speciality.");
                }
            }
        }
    }


    // ==========================================
    // VALIDATE APPOINTMENT DATE AND TIME
    // ==========================================

    private void validateDateTime(LocalDateTime dateTime)
            throws InvalidInputException {

        if (dateTime == null
                || !dateTime.truncatedTo(ChronoUnit.SECONDS)
                            .isAfter(LocalDateTime.now())) {

            throw new InvalidInputException(
                "Appointment must be scheduled in the future.");
        }
    }


    // ==========================================
    // VALIDATE APPOINTMENT STATUS
    // ==========================================

    private void validateBookedStatus(Appointment appointment)
            throws InvalidAppointmentStateException {

        if (appointment.getStatus() != AppointmentStatus.Booked) {

            throw new InvalidAppointmentStateException(
                "Only booked appointments can be modified.");
        }
    }


    // ==========================================
    // CONVERT RESULTSET INTO APPOINTMENT OBJECT
    // ==========================================

    private Appointment mapAppointment(ResultSet rs)
            throws SQLException {

        Timestamp completedAt = rs.getTimestamp("completed_at");

        return new Appointment(

            rs.getInt("appointment_id"),
            rs.getInt("patient_id"),
            rs.getInt("doctor_id"),
            rs.getInt("speciality_id"),

            rs.getTimestamp("appointment_datetime")
              .toLocalDateTime(),

            AppointmentStatus.valueOf(
                rs.getString("status")),

            rs.getBigDecimal("consultation_fee"),

            completedAt == null
                ? null
                : completedAt.toLocalDateTime()
        );
    }


    // ==========================================
    // CLOSE CONNECTION
    // ==========================================

    @Override
    public void close() throws SQLException {

        if (!connection.isClosed()) {

            connection.close();
        }
    }
}