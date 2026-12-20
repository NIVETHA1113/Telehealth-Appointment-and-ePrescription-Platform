package com.telehealth.dao.PrescriptionManagement;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.telehealth.entity.Prescription;
import com.telehealth.entity.PrescriptionMedicine;
import com.telehealth.exception.InvalidAppointmentStateException;
import com.telehealth.exception.InvalidInputException;
import com.telehealth.exception.MedicineAllergyException;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.exception.TelehealthException;
import com.telehealth.util.DBConnection;

public class PrescriptionService
        implements IPrescriptionService, AutoCloseable {

    private final Connection connection;

    public PrescriptionService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // COMPLETE APPOINTMENT
    // ==========================================

    @Override
    public int completeAppointment(
            int appointmentId,
            String notes,
            List<PrescriptionMedicine> medicines)
            throws SQLException, TelehealthException {

        if (notes == null || notes.isBlank()) {

            throw new InvalidInputException(
                "Consultation notes are required.");
        }

        if (medicines == null || medicines.isEmpty()) {

            throw new InvalidInputException(
                "At least one medicine is required.");
        }

        connection.setAutoCommit(false);

        try {

            int patientId;
            String status;

            // Retrieve and lock appointment
            String appointmentSql =
                "SELECT patient_id, status FROM Appointment "
                + "WHERE appointment_id = ? FOR UPDATE";

            try (PreparedStatement ps =
                    connection.prepareStatement(appointmentSql)) {

                ps.setInt(1, appointmentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        throw new RecordNotFoundException(
                            "Appointment not found.");
                    }

                    patientId = rs.getInt("patient_id");
                    status = rs.getString("status");
                }
            }

            // Validate appointment status
            if (!status.equals("Booked")) {

                throw new InvalidAppointmentStateException(
                    "Only booked appointments can be completed.");
            }

            // Validate every prescribed medicine
            for (PrescriptionMedicine medicine : medicines) {

                validateMedicine(patientId, medicine);
            }


            // STEP 1: CREATE PRESCRIPTION

            int prescriptionId;

            String prescriptionSql =
                "INSERT INTO Prescription "
                + "(appointment_id, consultation_notes) "
                + "VALUES (?, ?)";

            try (PreparedStatement ps =
                    connection.prepareStatement(
                        prescriptionSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, appointmentId);
                ps.setString(2, notes);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {

                        throw new SQLException(
                            "Prescription ID not generated.");
                    }

                    prescriptionId = rs.getInt(1);
                }
            }


            // STEP 2: INSERT PRESCRIBED MEDICINES

            String medicineSql =
                "INSERT INTO PrescriptionMedicine "
                + "(prescription_id, medicine_id, dosage, "
                + "duration_days) VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps =
                    connection.prepareStatement(medicineSql)) {

                for (PrescriptionMedicine medicine : medicines) {

                    ps.setInt(1, prescriptionId);
                    ps.setInt(2, medicine.getMedicineId());
                    ps.setString(3, medicine.getDosage());
                    ps.setInt(4, medicine.getDurationDays());

                    ps.addBatch();
                }

                ps.executeBatch();
            }


            // STEP 3: UPDATE APPOINTMENT STATUS

            String updateSql =
                "UPDATE Appointment "
                + "SET status = 'Completed', "
                + "completed_at = NOW() "
                + "WHERE appointment_id = ?";

            try (PreparedStatement ps =
                    connection.prepareStatement(updateSql)) {

                ps.setInt(1, appointmentId);

                ps.executeUpdate();
            }


            // STEP 4: GENERATE INVOICE

            String invoiceSql =
                "INSERT INTO Invoice "
                + "(appointment_id, consultation_fee, "
                + "cancellation_fee) "
                + "SELECT appointment_id, consultation_fee, 0 "
                + "FROM Appointment WHERE appointment_id = ?";

            try (PreparedStatement ps =
                    connection.prepareStatement(invoiceSql)) {

                ps.setInt(1, appointmentId);

                ps.executeUpdate();
            }


            // Save all operations
            connection.commit();

            return prescriptionId;

        } catch (SQLException | TelehealthException e) {

            connection.rollback();

            throw e;

        } finally {

            connection.setAutoCommit(true);
        }
    }


    // ==========================================
    // VALIDATE MEDICINE AND CHECK ALLERGY
    // ==========================================

    private void validateMedicine(
            int patientId,
            PrescriptionMedicine medicine)
            throws SQLException, TelehealthException {

        if (medicine == null
                || medicine.getDosage() == null
                || medicine.getDosage().isBlank()
                || medicine.getDurationDays() <= 0) {

            throw new InvalidInputException(
                "Invalid medicine dosage or duration.");
        }

        String medicineName;

        // Check whether medicine exists
        String medicineSql =
            "SELECT medicine_name FROM Medicine "
            + "WHERE medicine_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(medicineSql)) {

            ps.setInt(1, medicine.getMedicineId());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new RecordNotFoundException(
                        "Medicine not found: "
                        + medicine.getMedicineId());
                }

                medicineName = rs.getString("medicine_name");
            }
        }

        // BR2 - Prevent allergic medicine prescription
        String allergySql =
            "SELECT * FROM PatientAllergy "
            + "WHERE patient_id = ? AND medicine_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(allergySql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, medicine.getMedicineId());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    throw new MedicineAllergyException(
                        "Patient is allergic to " + medicineName);
                }
            }
        }
    }


    // ==========================================
    // PATIENT PRESCRIPTION HISTORY
    // ==========================================

    @Override
    public List<Prescription> getPrescriptionHistory(
            int patientId)
            throws SQLException, TelehealthException {

        validatePatient(patientId);

        List<Prescription> prescriptions = new ArrayList<>();

        String sql =
            "SELECT p.* FROM Prescription p "
            + "JOIN Appointment a "
            + "ON p.appointment_id = a.appointment_id "
            + "WHERE a.patient_id = ? "
            + "ORDER BY p.prescribed_at DESC";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    prescriptions.add(new Prescription(

                        rs.getInt("prescription_id"),
                        rs.getInt("appointment_id"),
                        rs.getString("consultation_notes"),
                        rs.getTimestamp("prescribed_at")
                          .toLocalDateTime()
                    ));
                }
            }
        }

        return prescriptions;
    }


    // ==========================================
    // RETRIEVE PRESCRIBED MEDICINES
    // ==========================================

    @Override
    public List<PrescriptionMedicine> getPrescriptionMedicines(
            int prescriptionId)
            throws SQLException, TelehealthException {

        List<PrescriptionMedicine> medicines = new ArrayList<>();

        String sql =
            "SELECT * FROM PrescriptionMedicine "
            + "WHERE prescription_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, prescriptionId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    medicines.add(new PrescriptionMedicine(

                        rs.getInt("prescription_id"),
                        rs.getInt("medicine_id"),
                        rs.getString("dosage"),
                        rs.getInt("duration_days")
                    ));
                }
            }
        }

        if (medicines.isEmpty()) {

            throw new RecordNotFoundException(
                "No medicines found for this prescription.");
        }

        return medicines;
    }


    // ==========================================
    // VALIDATE PATIENT
    // ==========================================

    private void validatePatient(int patientId)
            throws SQLException, RecordNotFoundException {

        String sql =
            "SELECT patient_id FROM Patient "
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
    // CLOSE CONNECTION
    // ==========================================

    @Override
    public void close() throws SQLException {

        if (!connection.isClosed()) {

            connection.close();
        }
    }
}