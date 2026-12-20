package com.telehealth.main;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.telehealth.dao.AppointmentManagement.AppointmentService;
import com.telehealth.dao.DoctorManagement.DoctorService;
import com.telehealth.dao.InvoiceManagement.InvoiceService;
import com.telehealth.dao.PatientManagement.PatientService;
import com.telehealth.dao.PrescriptionManagement.PrescriptionService;
import com.telehealth.dao.Reports.ReportService;
import com.telehealth.entity.Appointment;
import com.telehealth.entity.Doctor;
import com.telehealth.entity.Invoice;
import com.telehealth.entity.Patient;
import com.telehealth.entity.Prescription;
import com.telehealth.entity.PrescriptionMedicine;
import com.telehealth.exception.TelehealthException;

public class MainModule {

    private static final Scanner sc = new Scanner(System.in);

    private static final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


    public static void main(String[] args) {

        try (
            PatientService patientService =
                new PatientService();

            DoctorService doctorService =
                new DoctorService();

            AppointmentService appointmentService =
                new AppointmentService();

            PrescriptionService prescriptionService =
                new PrescriptionService();

            InvoiceService invoiceService =
                new InvoiceService();

            ReportService reportService =
                new ReportService()
        ) {

            while (true) {

                displayMenu();

                try {

                    int choice = readInt("Enter your choice: ");

                    switch (choice) {

                        case 1:
                            registerPatient(patientService);
                            break;

                        case 2:
                            patientService.getAllPatients()
                                .forEach(p -> System.out.println(p));
                            break;

                        case 3:
                            addAllergy(patientService);
                            break;

                        case 4:
                            registerDoctor(doctorService);
                            break;

                        case 5:
                            doctorService.getAllDoctors()
                                .forEach(d -> System.out.println(d));
                            break;

                        case 6:
                            linkSpeciality(doctorService);
                            break;

                        case 7:
                            doctorService.getAllSpecialities()
                                .forEach(s -> System.out.println(s));
                            break;

                        case 8:
                            bookAppointment(appointmentService);
                            break;

                        case 9:
                            rescheduleAppointment(appointmentService);
                            break;

                        case 10:
                            cancelAppointment(appointmentService);
                            break;

                        case 11:
                            appointmentService.getAllAppointments()
                                .forEach(a -> System.out.println(a));
                            break;

                        case 12:
                            completeAppointment(prescriptionService);
                            break;

                        case 13:
                            viewAppointmentHistory(appointmentService);
                            break;

                        case 14:
                            viewPrescriptionHistory(prescriptionService);
                            break;

                        case 15:
                            viewInvoice(invoiceService);
                            break;

                        case 16:
                            invoiceService.getAllInvoices()
                                .forEach(i -> System.out.println(i));
                            break;

                        case 17:
                            reportService.appointmentsPerDoctorPerWeek();
                            break;

                        case 18:
                            reportService.mostPrescribedMedicines();
                            break;

                        case 19:
                            reportService.revenuePerSpeciality();
                            break;

                        case 0:
                            System.out.println(
                                "Thank you for using Telehealth!");
                            return;

                        default:
                            System.out.println(
                                "Invalid choice. Please try again.");
                    }

                } catch (TelehealthException e) {

                    System.out.println(
                        "Operation failed: " + e.getMessage());

                } catch (SQLException e) {

                    System.out.println(
                        "Database error: " + e.getMessage());

                } catch (NumberFormatException e) {

                    System.out.println(
                        "Please enter a valid number.");

                } catch (java.time.format.DateTimeParseException e) {

                    System.out.println(
                        "Invalid date. Use yyyy-MM-dd HH:mm.");

                }

            }

        } catch (Exception e) {

            System.out.println(
                "Application error: " + e.getMessage());

        } finally {

            sc.close();
        }
    }


    // ==========================================
    // DISPLAY MENU
    // ==========================================

    private static void displayMenu() {

        System.out.println(
            "\n==========================================");

        System.out.println(
            "       TELEHEALTH MANAGEMENT SYSTEM");

        System.out.println(
            "==========================================");

        System.out.println("\n--- PATIENT MANAGEMENT ---");
        System.out.println("1. Register Patient");
        System.out.println("2. View All Patients");
        System.out.println("3. Add Patient Allergy");

        System.out.println("\n--- DOCTOR MANAGEMENT ---");
        System.out.println("4. Register Doctor");
        System.out.println("5. View All Doctors");
        System.out.println("6. Link Doctor Speciality");
        System.out.println("7. View Specialities");

        System.out.println("\n--- APPOINTMENT MANAGEMENT ---");
        System.out.println("8. Book Appointment");
        System.out.println("9. Reschedule Appointment");
        System.out.println("10. Cancel Appointment");
        System.out.println("11. View All Appointments");

        System.out.println("\n--- PRESCRIPTION MANAGEMENT ---");
        System.out.println("12. Complete Appointment and Prescribe");
        System.out.println("13. View Patient Appointment History");
        System.out.println("14. View Patient Prescription History");

        System.out.println("\n--- INVOICE MANAGEMENT ---");
        System.out.println("15. View Invoice");
        System.out.println("16. View All Invoices");

        System.out.println("\n--- REPORTS ---");
        System.out.println("17. Weekly Appointment Report");
        System.out.println("18. Most Prescribed Medicines Report");
        System.out.println("19. Revenue Per Speciality Report");

        System.out.println("\n0. Exit");

        System.out.println(
            "==========================================");
    }


    // ==========================================
    // PATIENT REGISTRATION
    // ==========================================

    private static void registerPatient(
            PatientService service)
            throws SQLException, TelehealthException {

        String name = readString("Enter patient name: ");
        int age = readInt("Enter age: ");
        String gender = readString("Enter gender: ");
        String phone = readString("Enter phone: ");
        String email = readString("Enter email: ");

        Patient patient = new Patient(
            name, age, gender, phone, email);

        if (service.registerPatient(patient)) {

            System.out.println(
                "Patient registered successfully!");

            System.out.println(
                "Patient ID: " + patient.getPatientId());
        }
    }


    // ==========================================
    // ADD PATIENT ALLERGY
    // ==========================================

    private static void addAllergy(
            PatientService service)
            throws SQLException, TelehealthException {

        int patientId = readInt("Enter patient ID: ");

        int medicineId = readInt("Enter medicine ID: ");

        if (service.addPatientAllergy(patientId, medicineId)) {

            System.out.println("Allergy added successfully!");
        }
    }


    // ==========================================
    // REGISTER DOCTOR
    // ==========================================

    private static void registerDoctor(
            DoctorService service)
            throws SQLException, TelehealthException {

        String name = readString("Enter doctor name: ");
        String phone = readString("Enter phone: ");
        String email = readString("Enter email: ");

        BigDecimal fee = new BigDecimal(
            readString("Enter consultation fee: "));

        System.out.println("\nAvailable specialities:");

        service.getAllSpecialities()
            .forEach(s -> System.out.println(s));

        int count = readInt(
            "Enter number of specialities: ");

        List<Integer> specialityIds = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            specialityIds.add(
                readInt("Enter speciality ID: "));
        }

        Doctor doctor = new Doctor(
            0, name, phone, email, fee);

        if (service.registerDoctor(doctor, specialityIds)) {

            System.out.println(
                "Doctor registered successfully!");

            System.out.println(
                "Doctor ID: " + doctor.getDoctorId());
        }
    }


    // ==========================================
    // LINK DOCTOR SPECIALITY
    // ==========================================

    private static void linkSpeciality(
            DoctorService service)
            throws SQLException, TelehealthException {

        int doctorId = readInt("Enter doctor ID: ");

        int specialityId = readInt("Enter speciality ID: ");

        if (service.linkDoctorSpeciality(
                doctorId, specialityId)) {

            System.out.println(
                "Speciality linked successfully!");
        }
    }


    // ==========================================
    // BOOK APPOINTMENT
    // ==========================================

    private static void bookAppointment(
            AppointmentService service)
            throws SQLException, TelehealthException {

        int patientId = readInt("Enter patient ID: ");

        int doctorId = readInt("Enter doctor ID: ");

        int specialityId = readInt("Enter speciality ID: ");

        LocalDateTime dateTime = readDateTime(
            "Enter appointment date (yyyy-MM-dd HH:mm): ");

        int appointmentId = service.bookAppointment(
            patientId, doctorId, specialityId, dateTime);

        System.out.println(
            "Appointment booked successfully!");

        System.out.println(
            "Appointment ID: " + appointmentId);

        Appointment appointment =
            service.getAppointmentById(appointmentId);

        System.out.println(
            "Consultation fee: "
            + appointment.getConsultationFee());
    }


    // ==========================================
    // RESCHEDULE APPOINTMENT
    // ==========================================

    private static void rescheduleAppointment(
            AppointmentService service)
            throws SQLException, TelehealthException {

        int appointmentId = readInt(
            "Enter appointment ID: ");

        LocalDateTime newDateTime = readDateTime(
            "Enter new date (yyyy-MM-dd HH:mm): ");

        if (service.rescheduleAppointment(
                appointmentId, newDateTime)) {

            System.out.println(
                "Appointment rescheduled successfully!");
        }
    }


    // ==========================================
    // CANCEL APPOINTMENT
    // ==========================================

    private static void cancelAppointment(
            AppointmentService service)
            throws SQLException, TelehealthException {

        int appointmentId = readInt(
            "Enter appointment ID: ");

        if (service.cancelAppointment(appointmentId)) {

            System.out.println(
                "Appointment cancelled successfully!");

            System.out.println(
                "View invoice to check cancellation charges.");
        }
    }


    // ==========================================
    // COMPLETE APPOINTMENT AND PRESCRIBE
    // ==========================================

    private static void completeAppointment(
            PrescriptionService service)
            throws SQLException, TelehealthException {

        int appointmentId = readInt(
            "Enter appointment ID: ");

        String notes = readString(
            "Enter consultation notes: ");

        int count = readInt(
            "Enter number of medicines: ");

        List<PrescriptionMedicine> medicines =
            new ArrayList<>();

        for (int i = 0; i < count; i++) {

            System.out.println("\nMedicine " + (i + 1));

            int medicineId = readInt(
                "Enter medicine ID: ");

            String dosage = readString(
                "Enter dosage: ");

            int duration = readInt(
                "Enter duration in days: ");

            medicines.add(new PrescriptionMedicine(
                0, medicineId, dosage, duration));
        }

        int prescriptionId = service.completeAppointment(
            appointmentId, notes, medicines);

        System.out.println(
            "Appointment completed successfully!");

        System.out.println(
            "Prescription ID: " + prescriptionId);

        System.out.println(
            "Invoice generated automatically!");
    }


    // ==========================================
    // VIEW APPOINTMENT HISTORY
    // ==========================================

    private static void viewAppointmentHistory(
            AppointmentService service)
            throws SQLException, TelehealthException {

        int patientId = readInt("Enter patient ID: ");

        List<Appointment> appointments =
            service.getAppointmentHistory(patientId);

        if (appointments.isEmpty()) {

            System.out.println("No appointments found.");

        } else {

            appointments.forEach(
                a -> System.out.println(a));
        }
    }


    // ==========================================
    // VIEW PRESCRIPTION HISTORY
    // ==========================================

    private static void viewPrescriptionHistory(
            PrescriptionService service)
            throws SQLException, TelehealthException {

        int patientId = readInt("Enter patient ID: ");

        List<Prescription> prescriptions =
            service.getPrescriptionHistory(patientId);

        if (prescriptions.isEmpty()) {

            System.out.println("No prescriptions found.");

            return;
        }

        for (Prescription prescription : prescriptions) {

            System.out.println("\n" + prescription);

            System.out.println("Prescribed medicines:");

            service.getPrescriptionMedicines(
                prescription.getPrescriptionId())
                .forEach(m -> System.out.println(m));
        }
    }


    // ==========================================
    // VIEW INVOICE
    // ==========================================

    private static void viewInvoice(
            InvoiceService service)
            throws SQLException, TelehealthException {

        int appointmentId = readInt(
            "Enter appointment ID: ");

        Invoice invoice =
            service.getInvoiceByAppointmentId(appointmentId);

        System.out.println("\n========== INVOICE ==========");

        System.out.println(
            "Invoice ID       : " + invoice.getInvoiceId());

        System.out.println(
            "Appointment ID   : " + invoice.getAppointmentId());

        System.out.println(
            "Consultation Fee : " + invoice.getConsultationFee());

        System.out.println(
            "Cancellation Fee : " + invoice.getCancellationFee());

        System.out.println(
            "Total Amount     : " + invoice.getTotalAmount());

        System.out.println(
            "Invoice Date     : " + invoice.getInvoiceDate());

        System.out.println("=============================");
    }


    // ==========================================
    // INPUT HELPER METHODS
    // ==========================================

    private static String readString(String message) {

        System.out.print(message);

        return sc.nextLine().trim();
    }


    private static int readInt(String message) {

        return Integer.parseInt(readString(message));
    }


    private static LocalDateTime readDateTime(String message) {

        return LocalDateTime.parse(
            readString(message), formatter);
    }
}