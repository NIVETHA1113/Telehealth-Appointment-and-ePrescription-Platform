package com.telehealth.dao.Reports;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.telehealth.util.DBConnection;

public class ReportService
        implements IReportService, AutoCloseable {

    private final Connection connection;

    public ReportService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // R1: APPOINTMENTS PER DOCTOR PER WEEK
    // ==========================================

    @Override
    public void appointmentsPerDoctorPerWeek()
            throws SQLException {

        String sql =
            "SELECT doctor_name, "
            + "YEARWEEK(appointment_datetime, 3) AS appointment_week, "
            + "COUNT(*) AS total_appointments "
            + "FROM vw_AppointmentDetails "
            + "GROUP BY doctor_name, "
            + "YEARWEEK(appointment_datetime, 3) "
            + "ORDER BY appointment_week, doctor_name";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            System.out.println(
                "\n===== WEEKLY APPOINTMENTS =====");

            System.out.printf("%-25s %-15s %-15s%n",
                "Doctor Name", "Week", "Appointments");

            System.out.println("-".repeat(55));

            while (rs.next()) {

                System.out.printf("%-25s %-15d %-15d%n",

                    rs.getString("doctor_name"),
                    rs.getInt("appointment_week"),
                    rs.getInt("total_appointments")
                );
            }
        }
    }


    // ==========================================
    // R2: MOST PRESCRIBED MEDICINES
    // ==========================================

    @Override
    public void mostPrescribedMedicines()
            throws SQLException {

        String sql =
            "SELECT m.medicine_id, m.medicine_name, "
            + "COUNT(pm.prescription_id) AS times_prescribed "
            + "FROM Medicine m "
            + "JOIN PrescriptionMedicine pm "
            + "ON m.medicine_id = pm.medicine_id "
            + "GROUP BY m.medicine_id, m.medicine_name "
            + "ORDER BY times_prescribed DESC, m.medicine_name";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            System.out.println(
                "\n===== MOST PRESCRIBED MEDICINES =====");

            System.out.printf("%-25s %-20s%n",
                "Medicine Name", "Times Prescribed");

            System.out.println("-".repeat(45));

            while (rs.next()) {

                System.out.printf("%-25s %-20d%n",

                    rs.getString("medicine_name"),
                    rs.getInt("times_prescribed")
                );
            }
        }
    }


    // ==========================================
    // R3: REVENUE PER SPECIALITY
    // ==========================================

    @Override
    public void revenuePerSpeciality()
            throws SQLException {

        String sql =
            "SELECT s.speciality_id, s.speciality_name, "
            + "COALESCE(SUM(i.total_amount), 0) AS total_revenue "
            + "FROM Speciality s "
            + "LEFT JOIN Appointment a "
            + "ON s.speciality_id = a.speciality_id "
            + "LEFT JOIN Invoice i "
            + "ON a.appointment_id = i.appointment_id "
            + "GROUP BY s.speciality_id, s.speciality_name "
            + "ORDER BY total_revenue DESC";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            System.out.println(
                "\n===== REVENUE PER SPECIALITY =====");

            System.out.printf("%-25s %-20s%n",
                "Speciality", "Revenue (INR)");

            System.out.println("-".repeat(45));

            while (rs.next()) {

                System.out.printf("%-25s %-20.2f%n",

                    rs.getString("speciality_name"),
                    rs.getBigDecimal("total_revenue")
                );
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
