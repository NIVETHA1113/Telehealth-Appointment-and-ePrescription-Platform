package com.telehealth.dao.InvoiceManagement;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.telehealth.entity.Invoice;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.exception.TelehealthException;
import com.telehealth.util.DBConnection;

public class InvoiceService
        implements IInvoiceService, AutoCloseable {

    private final Connection connection;

    public InvoiceService()
            throws SQLException, IOException {

        connection = DBConnection.getConnection();
    }


    // ==========================================
    // RETRIEVE INVOICE BY APPOINTMENT ID
    // ==========================================

    @Override
    public Invoice getInvoiceByAppointmentId(
            int appointmentId)
            throws SQLException, TelehealthException {

        String sql =
            "SELECT * FROM Invoice WHERE appointment_id = ?";

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapInvoice(rs);
                }
            }
        }

        throw new RecordNotFoundException(
            "Invoice not found for appointment: "
            + appointmentId);
    }


    // ==========================================
    // RETRIEVE ALL INVOICES
    // ==========================================

    @Override
    public List<Invoice> getAllInvoices()
            throws SQLException {

        List<Invoice> invoices = new ArrayList<>();

        String sql =
            "SELECT * FROM Invoice ORDER BY invoice_id";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                invoices.add(mapInvoice(rs));
            }
        }

        return invoices;
    }


    // ==========================================
    // MAP RESULTSET TO INVOICE
    // ==========================================

    private Invoice mapInvoice(ResultSet rs)
            throws SQLException {

        return new Invoice(

            rs.getInt("invoice_id"),
            rs.getInt("appointment_id"),
            rs.getBigDecimal("consultation_fee"),
            rs.getBigDecimal("cancellation_fee"),
            rs.getBigDecimal("total_amount"),
            rs.getTimestamp("invoice_date")
              .toLocalDateTime()
        );
    }


    @Override
    public void close() throws SQLException {

        if (!connection.isClosed()) {

            connection.close();
        }
    }
}