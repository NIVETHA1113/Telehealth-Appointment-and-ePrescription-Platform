package com.telehealth.dao.PatientManagement;

import java.sql.SQLException;
import java.util.List;

import com.telehealth.entity.Patient;
import com.telehealth.exception.TelehealthException;

public interface IPatientService {

    boolean registerPatient(Patient patient)
            throws SQLException, TelehealthException;

    List<Patient> getAllPatients()
            throws SQLException;

    Patient getPatientById(int patientId)
            throws SQLException, TelehealthException;

    boolean addPatientAllergy(int patientId, int medicineId)
            throws SQLException, TelehealthException;
}