package com.telehealth.dao.PatientManagement;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.telehealth.entity.Patient;
import com.telehealth.exception.InvalidInputException;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.exception.TelehealthException;
import com.telehealth.util.DBConnection;

public class PatientService
        implements IPatientService, AutoCloseable {
// Autocloseable closes the resources automatically to save space

    private final Connection connection; //final prevents reassignment

    public PatientService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // REGISTER PATIENT
    // ==========================================

    @Override
public boolean registerPatient(Patient patient)
        throws SQLException, TelehealthException {

    // Input validation
    if (patient == null
            || isEmpty(patient.getPatientName())
            || patient.getAge() <= 0
            || isEmpty(patient.getGender())
            || isEmpty(patient.getPhone())
            || isEmpty(patient.getEmail())) {

        throw new InvalidInputException(
            "Please provide valid patient details.");
    }

    String sql = "{CALL RegisterPatient(?, ?, ?, ?, ?, ?)}";

    try (CallableStatement cs =
            connection.prepareCall(sql)) {
        //CallableStatement is a JDBC interface specifically designed to execute procedures.

        // Input parameters
        cs.setString(1, patient.getPatientName());
        cs.setInt(2, patient.getAge());
        cs.setString(3, patient.getGender());
        cs.setString(4, patient.getPhone());
        cs.setString(5, patient.getEmail());

        // Register output parameter -> that is the generated id which is auto-generated
        cs.registerOutParameter(6, Types.INTEGER);

        // Execute stored procedure
        cs.execute();

        // Retrieve generated patient ID
        int generatedId = cs.getInt(6);

        patient.setPatientId(generatedId);

        return generatedId > 0;
    }
}

    // ==========================================
    // RETRIEVE ALL PATIENTS
    // ==========================================

    @Override
    public List<Patient> getAllPatients()
            throws SQLException {

        List<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM Patient";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);
                // PreparedStatement executes the SQL query.

             ResultSet rs = ps.executeQuery()) { //executeQuery() returns a ResultSet containing the retrieved records

            while (rs.next()) {

                // Using no-argument constructor
                Patient patient = new Patient();

                patient.setPatientId(
                    rs.getInt("patient_id"));

                patient.setPatientName(
                    rs.getString("patient_name"));

                patient.setAge(rs.getInt("age"));
                patient.setGender(rs.getString("gender"));
                patient.setPhone(rs.getString("phone"));
                patient.setEmail(rs.getString("email"));

                patients.add(patient);
            }
        }

        return patients;
    }


    // ==========================================
    // SEARCH PATIENT BY ID
    // ==========================================

    @Override
    public Patient getPatientById(int patientId)
            throws SQLException, TelehealthException {

        String sql =
                "SELECT * FROM Patient WHERE patient_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // Using parameterized constructor
                    return new Patient(

                        rs.getInt("patient_id"),
                        rs.getString("patient_name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("phone"),
                        rs.getString("email")
                    );
                }
            }
        }

        throw new RecordNotFoundException(
            "Patient not found with ID: " + patientId);
    }


    // ==========================================
    // REGISTER PATIENT ALLERGY
    // ==========================================

    @Override
    public boolean addPatientAllergy(
            int patientId, int medicineId)
            throws SQLException, TelehealthException {

        // Validate patient
        getPatientById(patientId);

        // Validate medicine
        String checkSql =
                "SELECT medicine_id FROM Medicine "
                + "WHERE medicine_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(checkSql)) {

            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new RecordNotFoundException(
                        "Medicine not found: " + medicineId);
                }
            }
        }

        String sql =
                "INSERT INTO PatientAllergy "
                + "(patient_id, medicine_id) VALUES (?, ?)";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, medicineId);

            return ps.executeUpdate() > 0;
        }
    }


    // ==========================================
    // HELPER METHOD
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
