package com.telehealth.dao.DoctorManagement;

import java.sql.SQLException;
import java.util.List;

import com.telehealth.entity.Doctor;
import com.telehealth.entity.Speciality;
import com.telehealth.exception.TelehealthException;

public interface IDoctorService {

    boolean registerDoctor(
            Doctor doctor, List<Integer> specialityIds)
            throws SQLException, TelehealthException;

    List<Doctor> getAllDoctors()
            throws SQLException;

    Doctor getDoctorById(int doctorId)
            throws SQLException, TelehealthException;

    boolean linkDoctorSpeciality(
            int doctorId, int specialityId)
            throws SQLException, TelehealthException;

    List<Speciality> getAllSpecialities()
            throws SQLException;
}
