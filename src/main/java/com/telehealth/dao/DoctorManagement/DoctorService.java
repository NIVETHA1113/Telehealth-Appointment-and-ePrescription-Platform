package com.telehealth.dao.DoctorManagement;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.telehealth.entity.Doctor;
import com.telehealth.entity.Speciality;
import com.telehealth.exception.InvalidInputException;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.exception.TelehealthException;
import com.telehealth.util.DBConnection;

public class DoctorService
        implements IDoctorService, AutoCloseable {

    private final Connection connection;

    public DoctorService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // REGISTER DOCTOR
    // ==========================================

    @Override
    public boolean registerDoctor(
            Doctor doctor, List<Integer> specialityIds)
            throws SQLException, TelehealthException {

        // Validate doctor details
        if (doctor == null
                || isEmpty(doctor.getDoctorName())
                || isEmpty(doctor.getPhone())
                || isEmpty(doctor.getEmail())
                || doctor.getConsultationFee() == null
                || doctor.getConsultationFee()
                         .compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidInputException(
                "Please provide valid doctor details.");
        }

        // Validate speciality list
        if (specialityIds == null
                || specialityIds.isEmpty()) {

            throw new InvalidInputException(
                "Doctor must have at least one speciality.");
        }

        for (Integer specialityId : specialityIds) {

            if (specialityId == null) {

                throw new InvalidInputException(
                    "Invalid speciality ID.");
            }

            validateSpeciality(specialityId);
        }

        String sql = "INSERT INTO Doctor "
                + "(doctor_name, phone, email, consultation_fee) "
                + "VALUES (?, ?, ?, ?)";

        int originalId = doctor.getDoctorId();

        // Begin transaction
        connection.setAutoCommit(false);

        try {

            try (PreparedStatement ps =
                    connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, doctor.getDoctorName());
                ps.setString(2, doctor.getPhone());
                ps.setString(3, doctor.getEmail());
                ps.setBigDecimal(
                    4, doctor.getConsultationFee());

                ps.executeUpdate();

                // Retrieve generated doctor ID
                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        doctor.setDoctorId(rs.getInt(1));

                    } else {

                        throw new SQLException(
                            "Doctor ID could not be generated.");
                    }
                }
            }

            // Link doctor with selected specialities
            for (int specialityId : specialityIds) {

                linkDoctorSpeciality(
                    doctor.getDoctorId(), specialityId);
            }

            // Save all changes
            connection.commit();

            return true;

        } catch (SQLException | TelehealthException e) {

            // Undo all changes if any operation fails
            connection.rollback();

            doctor.setDoctorId(originalId);

            throw e;

        } finally {

            connection.setAutoCommit(true);
        }
    }


    // ==========================================
    // RETRIEVE ALL DOCTORS
    // ==========================================

    @Override
    public List<Doctor> getAllDoctors()
            throws SQLException {

        List<Doctor> doctors = new ArrayList<>();

        String sql = "SELECT * FROM Doctor";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                doctors.add(mapDoctor(rs));
            }
        }

        return doctors;
    }


    // ==========================================
    // SEARCH DOCTOR BY ID
    // ==========================================

    @Override
    public Doctor getDoctorById(int doctorId)
            throws SQLException, TelehealthException {

        String sql =
                "SELECT * FROM Doctor WHERE doctor_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapDoctor(rs);
                }
            }
        }

        throw new RecordNotFoundException(
            "Doctor not found with ID: " + doctorId);
    }


    // ==========================================
    // LINK DOCTOR AND SPECIALITY
    // ==========================================

    @Override
    public boolean linkDoctorSpeciality(
            int doctorId, int specialityId)
            throws SQLException, TelehealthException {

        // Validate doctor
        getDoctorById(doctorId);

        // Validate speciality
        validateSpeciality(specialityId);

        String sql =
                "INSERT INTO DoctorSpeciality "
                + "(doctor_id, speciality_id) VALUES (?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setInt(2, specialityId);

            return ps.executeUpdate() > 0;
        }
    }


    // ==========================================
    // RETRIEVE ALL SPECIALITIES
    // ==========================================

    @Override
    public List<Speciality> getAllSpecialities()
            throws SQLException {

        List<Speciality> specialities = new ArrayList<>();

        String sql = "SELECT * FROM Speciality";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Speciality speciality = new Speciality(

                    rs.getInt("speciality_id"),
                    rs.getString("speciality_name")
                );

                specialities.add(speciality);
            }
        }

        return specialities;
    }


    // ==========================================
    // VALIDATE SPECIALITY
    // ==========================================

    private void validateSpeciality(int specialityId)
            throws SQLException, RecordNotFoundException {

        String sql =
                "SELECT speciality_id FROM Speciality "
                + "WHERE speciality_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, specialityId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new RecordNotFoundException(
                        "Speciality not found: " + specialityId);
                }
            }
        }
    }


    // ==========================================
    // CONVERT RESULTSET INTO DOCTOR OBJECT
    // ==========================================

    private Doctor mapDoctor(ResultSet rs)
            throws SQLException {

        return new Doctor(

            rs.getInt("doctor_id"),
            rs.getString("doctor_name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getBigDecimal("consultation_fee")
        );
    }


    // ==========================================
    // VALIDATE STRING
    // ==========================================

    private boolean isEmpty(String value) {

        return value == null || value.isBlank();
    }


    // ==========================================
    // CLOSE DATABASE CONNECTION
    // ==========================================

    @Override
    public void close() throws SQLException {

        if (!connection.isClosed()) {

            connection.close();
        }
    }
}