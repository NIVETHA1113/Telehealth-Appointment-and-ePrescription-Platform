package com.telehealth.dao.InvoiceManagement;

import java.sql.SQLException;
import java.util.List;

import com.telehealth.entity.Invoice;
import com.telehealth.exception.TelehealthException;

public interface IInvoiceService {

    Invoice getInvoiceByAppointmentId(int appointmentId)
            throws SQLException, TelehealthException;

    List<Invoice> getAllInvoices()
            throws SQLException;
}
