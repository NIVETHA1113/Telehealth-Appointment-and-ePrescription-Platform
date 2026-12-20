package com.telehealth.dao.PrescriptionManagement;

import java.sql.SQLException;
import java.util.List;

import com.telehealth.entity.Prescription;
import com.telehealth.entity.PrescriptionMedicine;
import com.telehealth.exception.TelehealthException;

public interface IPrescriptionService {

    int completeAppointment(
            int appointmentId,
            String notes,
            List<PrescriptionMedicine> medicines)
            throws SQLException, TelehealthException;

    List<Prescription> getPrescriptionHistory(int patientId)
            throws SQLException, TelehealthException;

    List<PrescriptionMedicine> getPrescriptionMedicines(
            int prescriptionId)
            throws SQLException, TelehealthException;
}
