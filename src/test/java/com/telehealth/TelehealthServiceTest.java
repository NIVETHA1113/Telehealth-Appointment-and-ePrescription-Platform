package com.telehealth;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.telehealth.dao.AppointmentManagement.AppointmentService;
import com.telehealth.dao.DoctorManagement.DoctorService;
import com.telehealth.dao.InvoiceManagement.InvoiceService;
import com.telehealth.dao.PatientManagement.PatientService;
import com.telehealth.dao.PrescriptionManagement.PrescriptionService;
import com.telehealth.dao.Reports.ReportService;
import com.telehealth.entity.Appointment;
import com.telehealth.entity.AppointmentStatus;
import com.telehealth.entity.Doctor;
import com.telehealth.entity.Invoice;
import com.telehealth.entity.Patient;
import com.telehealth.entity.PrescriptionMedicine;
import com.telehealth.exception.AppointmentConflictException;
import com.telehealth.exception.InvalidAppointmentStateException;
import com.telehealth.exception.InvalidInputException;
import com.telehealth.exception.MedicineAllergyException;
import com.telehealth.exception.RecordNotFoundException;
import com.telehealth.util.DBConnection;

public class TelehealthServiceTest {

    private Connection connection;

    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private PrescriptionService prescriptionService;
    private InvoiceService invoiceService;
    private ReportService reportService;

    private int patientId;
    private int doctorId;

    private final BigDecimal FEE = new BigDecimal("650.00");


    // ==========================================
    // SETUP BEFORE EVERY TEST
    // ==========================================

    @BeforeEach
    void setUp() throws Exception {

        connection = DBConnection.getConnection();

        // Ensure that tests use only the test database
        assertTrue(
            "TelehealthTestDB".equalsIgnoreCase(
                connection.getCatalog())
        );

        patientService = new PatientService();
        doctorService = new DoctorService();
        appointmentService = new AppointmentService();
        prescriptionService = new PrescriptionService();
        invoiceService = new InvoiceService();
        reportService = new ReportService();

        // Generate unique values for every test
        String unique = UUID.randomUUID()
                            .toString().substring(0, 8);

        // Create temporary patient
        Patient patient = new Patient(
            "Test Patient",
            25,
            "Female",
            "P" + unique,
            unique + "@patient.test"
        );

        assertTrue(patientService.registerPatient(patient));

        patientId = patient.getPatientId();

        // Create temporary doctor
        Doctor doctor = new Doctor(
            0,
            "Test Doctor " + unique,
            "D" + unique,
            unique + "@doctor.test",
            FEE
        );

        assertTrue(
            doctorService.registerDoctor(
                doctor, List.of(1)));

        doctorId = doctor.getDoctorId();

        // Patient is allergic to Amoxicillin
        patientService.addPatientAllergy(patientId, 2);
    }


    // ==========================================
    // TEST 1: VALID PATIENT REGISTRATION
    // ==========================================

    @Test
    void testPatientRegistration() throws Exception {

        Patient patient =
            patientService.getPatientById(patientId);

        assertNotNull(patient);

        assertTrue(patient.getPatientId() > 0);

        assertEquals(
            "Test Patient", patient.getPatientName());

        assertEquals(25, patient.getAge());
    }


    // ==========================================
    // TEST 2: INVALID PATIENT AGE
    // ==========================================

    @Test
    void testInvalidPatientAge() {

        Patient patient = new Patient(
            "Invalid Patient",
            -5,
            "Female",
            "9999999999",
            "invalid@example.com"
        );

        assertThrows(
            InvalidInputException.class,
            () -> patientService.registerPatient(patient)
        );
    }


    // ==========================================
    // TEST 3: PATIENT NOT FOUND
    // ==========================================

    @Test
    void testPatientNotFound() {

        assertThrows(
            RecordNotFoundException.class,
            () -> patientService.getPatientById(-1)
        );
    }


    // ==========================================
    // TEST 4: VALID APPOINTMENT BOOKING
    // ==========================================

    @Test
    void testAppointmentBooking() throws Exception {

        int appointmentId = bookAppointment(1);

        Appointment appointment =
            appointmentService.getAppointmentById(
                appointmentId);

        assertTrue(appointmentId > 0);

        assertEquals(
            AppointmentStatus.Booked,
            appointment.getStatus());

        assertEquals(patientId,
            appointment.getPatientId());

        assertEquals(doctorId,
            appointment.getDoctorId());

        assertEquals(FEE,
            appointment.getConsultationFee());
    }


    // ==========================================
    // TEST 5: DOUBLE BOOKING - BR1
    // ==========================================

    @Test
    void testDoubleBooking() throws Exception {

        LocalDateTime dateTime =
            LocalDateTime.now().plusDays(1).withNano(0);

        appointmentService.bookAppointment(
            patientId, doctorId, 1, dateTime);

        assertThrows(
            AppointmentConflictException.class,

            () -> appointmentService.bookAppointment(
                patientId, doctorId, 1, dateTime)
        );
    }


    // ==========================================
    // TEST 6: RESCHEDULE APPOINTMENT
    // ==========================================

    @Test
    void testRescheduleAppointment() throws Exception {

        int appointmentId = bookAppointment(1);

        LocalDateTime newDate =
            LocalDateTime.now().plusDays(3).withNano(0);

        assertTrue(
            appointmentService.rescheduleAppointment(
                appointmentId, newDate));

        Appointment appointment =
            appointmentService.getAppointmentById(
                appointmentId);

        assertEquals(
            newDate,
            appointment.getAppointmentDateTime());
    }


    // ==========================================
    // TEST 7: NORMAL CANCELLATION - BR3
    // ==========================================

    @Test
    void testNormalCancellation() throws Exception {

        int appointmentId = bookAppointment(1);

        assertTrue(
            appointmentService.cancelAppointment(
                appointmentId));

        Invoice invoice =
            invoiceService.getInvoiceByAppointmentId(
                appointmentId);

        assertEquals(
            new BigDecimal("0.00"),
            invoice.getCancellationFee());

        assertEquals(
            new BigDecimal("0.00"),
            invoice.getTotalAmount());

        assertEquals(
            AppointmentStatus.Cancelled,
            appointmentService.getAppointmentById(
                appointmentId).getStatus());
    }


    // ==========================================
    // TEST 8: LATE CANCELLATION - BR3
    // ==========================================

    @Test
    void testLateCancellation() throws Exception {

        int appointmentId =
            appointmentService.bookAppointment(
                patientId,
                doctorId,
                1,
                LocalDateTime.now().plusHours(1)
            );

        appointmentService.cancelAppointment(
            appointmentId);

        Invoice invoice =
            invoiceService.getInvoiceByAppointmentId(
                appointmentId);

        assertEquals(
            new BigDecimal("100.00"),
            invoice.getCancellationFee());

        assertEquals(
            new BigDecimal("100.00"),
            invoice.getTotalAmount());
    }


    // ==========================================
    // TEST 9: REPEATED CANCELLATION
    // ==========================================

    @Test
    void testRepeatedCancellation() throws Exception {

        int appointmentId = bookAppointment(1);

        appointmentService.cancelAppointment(
            appointmentId);

        assertThrows(
            InvalidAppointmentStateException.class,

            () -> appointmentService.cancelAppointment(
                appointmentId)
        );
    }


    // ==========================================
    // TEST 10: FREE FOLLOW-UP - BR4
    // ==========================================

    @Test
    void testFreeFollowUp() throws Exception {

        int firstAppointment = bookAppointment(1);

        completeAppointment(firstAppointment);

        int followUpId = bookAppointment(3);

        Appointment appointment =
            appointmentService.getAppointmentById(
                followUpId);

        assertEquals(
            new BigDecimal("0.00"),
            appointment.getConsultationFee());
    }


    // ==========================================
    // TEST 11: PAID FOLLOW-UP - BR4
    // ==========================================

    @Test
    void testPaidFollowUp() throws Exception {

        int firstAppointment = bookAppointment(1);

        completeAppointment(firstAppointment);

        int followUpId = bookAppointment(10);

        Appointment appointment =
            appointmentService.getAppointmentById(
                followUpId);

        assertEquals(
            FEE,
            appointment.getConsultationFee());
    }


    // ==========================================
    // TEST 12: ALLERGIC MEDICINE - BR2
    // ==========================================

    @Test
    void testAllergicMedicine() throws Exception {

        int appointmentId = bookAppointment(1);

        assertThrows(
            MedicineAllergyException.class,

            () -> prescriptionService.completeAppointment(
                appointmentId,
                "Sample consultation",
                List.of(
                    new PrescriptionMedicine(
                        0, 2, "Sample dosage", 5)
                )
            )
        );

        // Appointment must remain Booked
        assertEquals(
            AppointmentStatus.Booked,
            appointmentService.getAppointmentById(
                appointmentId).getStatus());

        // No prescription should be generated
        assertTrue(
            prescriptionService.getPrescriptionHistory(
                patientId).isEmpty());

        // No invoice should be generated
        assertThrows(
            RecordNotFoundException.class,

            () -> invoiceService.getInvoiceByAppointmentId(
                appointmentId)
        );
    }


    // ==========================================
    // TEST 13: VALID PRESCRIPTION AND INVOICE
    // ==========================================

    @Test
    void testPrescriptionAndInvoice() throws Exception {

        int appointmentId = bookAppointment(1);

        int prescriptionId =
            completeAppointment(appointmentId);

        assertTrue(prescriptionId > 0);

        // Verify completed status
        assertEquals(
            AppointmentStatus.Completed,
            appointmentService.getAppointmentById(
                appointmentId).getStatus());

        // Verify prescribed medicine
        List<PrescriptionMedicine> medicines =
            prescriptionService.getPrescriptionMedicines(
                prescriptionId);

        assertEquals(1, medicines.size());

        assertEquals(
            1, medicines.get(0).getMedicineId());

        // Verify invoice
        Invoice invoice =
            invoiceService.getInvoiceByAppointmentId(
                appointmentId);

        assertNotNull(invoice);

        assertEquals(
            FEE, invoice.getConsultationFee());

        assertEquals(
            new BigDecimal("0.00"),
            invoice.getCancellationFee());

        assertEquals(
            FEE, invoice.getTotalAmount());
    }


    // ==========================================
    // TEST 14: WEEKLY APPOINTMENT REPORT
    // ==========================================

    @Test
    void testWeeklyAppointmentReport() throws Exception {

        bookAppointment(1);

        String doctorName =
            doctorService.getDoctorById(
                doctorId).getDoctorName();

        String report = captureReport(1);

        assertTrue(
            report.contains("WEEKLY APPOINTMENTS"));

        assertTrue(
            report.lines().anyMatch(line ->
                line.startsWith(doctorName)
                && line.trim().endsWith(" 1")
            )
        );
    }


    // ==========================================
    // TEST 15: MEDICINE AND REVENUE REPORTS
    // ==========================================

    @Test
    void testMedicineAndRevenueReports() throws Exception {

        int previousCount = getMedicineCount();

        BigDecimal previousRevenue = getRevenue();

        int appointmentId = bookAppointment(1);

        completeAppointment(appointmentId);

        // Verify medicine report
        String medicineReport = captureReport(2);

        assertTrue(
            medicineReport.contains(
                "MOST PRESCRIBED MEDICINES"));

        assertTrue(
            medicineReport.lines().anyMatch(line ->
                line.startsWith("Paracetamol")
                && line.trim().endsWith(
                    " " + (previousCount + 1))
            )
        );

        // Verify revenue report
        BigDecimal expectedRevenue =
            previousRevenue.add(FEE);

        String revenueReport = captureReport(3);

        assertTrue(
            revenueReport.contains(
                "REVENUE PER SPECIALITY"));

        assertTrue(
            revenueReport.lines().anyMatch(line ->
                line.startsWith("General Medicine")
                && line.trim().endsWith(
                    " " + expectedRevenue.toPlainString())
            )
        );
    }


    // ==========================================
    // HELPER: BOOK APPOINTMENT
    // ==========================================

    private int bookAppointment(int days)
            throws Exception {

        return appointmentService.bookAppointment(
            patientId,
            doctorId,
            1,
            LocalDateTime.now().plusDays(days)
        );
    }


    // ==========================================
    // HELPER: COMPLETE APPOINTMENT
    // ==========================================

    private int completeAppointment(int appointmentId)
            throws Exception {

        return prescriptionService.completeAppointment(
            appointmentId,
            "Sample consultation notes",
            List.of(
                new PrescriptionMedicine(
                    0, 1, "Sample dosage", 3)
            )
        );
    }


    // ==========================================
    // HELPER: CAPTURE REPORT OUTPUT
    // ==========================================

    private String captureReport(int report)
            throws SQLException {

        ByteArrayOutputStream output =
            new ByteArrayOutputStream();

        PrintStream original = System.out;

        try (PrintStream captured =
                new PrintStream(output)) {

            System.setOut(captured);

            switch (report) {

                case 1:
                    reportService.appointmentsPerDoctorPerWeek();
                    break;

                case 2:
                    reportService.mostPrescribedMedicines();
                    break;

                case 3:
                    reportService.revenuePerSpeciality();
                    break;
            }

            captured.flush();

            return output.toString();

        } finally {

            System.setOut(original);
        }
    }


    // ==========================================
    // HELPER: GET EXISTING MEDICINE COUNT
    // ==========================================

    private int getMedicineCount()
            throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM PrescriptionMedicine "
            + "WHERE medicine_id = 1";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            rs.next();

            return rs.getInt(1);
        }
    }


    // ==========================================
    // HELPER: GET EXISTING REVENUE
    // ==========================================

    private BigDecimal getRevenue()
            throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(i.total_amount), 0) "
            + "FROM Invoice i "
            + "JOIN Appointment a "
            + "ON i.appointment_id = a.appointment_id "
            + "WHERE a.speciality_id = 1";

        try (PreparedStatement ps =
                connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            rs.next();

            return rs.getBigDecimal(1);
        }
    }


    // ==========================================
    // CLEANUP AFTER EVERY TEST
    // ==========================================

    @AfterEach
    void tearDown() throws Exception {

        try {

            if (connection != null
                    && !connection.isClosed()
                    && "TelehealthTestDB".equalsIgnoreCase(
                        connection.getCatalog())) {

                if (patientId > 0) {

                    deleteRecords(
                        "DELETE pm FROM PrescriptionMedicine pm "
                        + "JOIN Prescription p "
                        + "ON pm.prescription_id = p.prescription_id "
                        + "JOIN Appointment a "
                        + "ON p.appointment_id = a.appointment_id "
                        + "WHERE a.patient_id = ?", patientId);

                    deleteRecords(
                        "DELETE p FROM Prescription p "
                        + "JOIN Appointment a "
                        + "ON p.appointment_id = a.appointment_id "
                        + "WHERE a.patient_id = ?", patientId);

                    deleteRecords(
                        "DELETE i FROM Invoice i "
                        + "JOIN Appointment a "
                        + "ON i.appointment_id = a.appointment_id "
                        + "WHERE a.patient_id = ?", patientId);

                    deleteRecords(
                        "DELETE FROM Appointment "
                        + "WHERE patient_id = ?", patientId);

                    deleteRecords(
                        "DELETE FROM PatientAllergy "
                        + "WHERE patient_id = ?", patientId);

                    deleteRecords(
                        "DELETE FROM Patient "
                        + "WHERE patient_id = ?", patientId);
                }

                if (doctorId > 0) {

                    deleteRecords(
                        "DELETE FROM DoctorSpeciality "
                        + "WHERE doctor_id = ?", doctorId);

                    deleteRecords(
                        "DELETE FROM Doctor "
                        + "WHERE doctor_id = ?", doctorId);
                }
            }

        } finally {

            if (reportService != null)
                reportService.close();

            if (invoiceService != null)
                invoiceService.close();

            if (prescriptionService != null)
                prescriptionService.close();

            if (appointmentService != null)
                appointmentService.close();

            if (doctorService != null)
                doctorService.close();

            if (patientService != null)
                patientService.close();

            if (connection != null && !connection.isClosed())
                connection.close();
        }
    }


    // ==========================================
    // HELPER: DELETE TEMPORARY RECORDS
    // ==========================================

    private void deleteRecords(String sql, int id)
            throws SQLException {

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();
        }
    }
}