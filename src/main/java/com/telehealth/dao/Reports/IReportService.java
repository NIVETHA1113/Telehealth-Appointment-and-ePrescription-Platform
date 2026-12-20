package com.telehealth.dao.Reports;

import java.sql.SQLException;

public interface IReportService {

    void appointmentsPerDoctorPerWeek()
            throws SQLException;

    void mostPrescribedMedicines()
            throws SQLException;

    void revenuePerSpeciality()
            throws SQLException;
}