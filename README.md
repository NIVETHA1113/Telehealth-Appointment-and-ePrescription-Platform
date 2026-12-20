# Telehealth Appointment and e-Prescription Platform

## 1. Project Overview

The Telehealth Appointment and e-Prescription Platform is a Java-based console application designed to manage patient registration, doctor registration, appointment scheduling, electronic prescriptions, invoice generation and healthcare management reports.

The application follows a layered architecture using Java, JDBC and MySQL. It incorporates object-oriented programming principles, database normalization, transaction management, stored procedures, custom exception handling and automated testing to ensure reliable and consistent operations.

This project was developed as part of the Hexaware Java Full Stack Engineering Training Program.

## 2. Project Objectives

- Manage patient and doctor information efficiently.
- Associate doctors with multiple medical specialities.
- Enable appointment booking, rescheduling and cancellation.
- Prevent conflicting doctor appointments.
- Prevent the prescription of medicines to which patients are allergic.
- Automate consultation fees, cancellation charges and invoice generation.
- Maintain patient appointment and prescription history.
- Generate meaningful healthcare management reports.
- Ensure application reliability through automated testing.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21+ | Application development |
| MySQL | Relational database management |
| JDBC | Java database connectivity |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| MySQL Workbench | Database design and ER modelling |
| Visual Studio Code | Development environment |
| Git and GitHub | Version control |

## 4. Application Architecture

The application follows a layered architecture that separates user interaction, business logic, entity representation and database connectivity.

**Application Flow:**

User → MainModule → Service Interface → Service Implementation → JDBC → MySQL Database

### Architecture Components

| Layer | Responsibility |
|---|---|
| Main Module | Console menu, user input and exception handling |
| Entity Layer | Represents database entities using Java classes |
| DAO / Service Layer | Implements business logic and database operations |
| Exception Layer | Handles application-specific exceptions |
| Utility Layer | Manages database configuration and connections |
| Database Layer | Stores application data and enforces relational constraints |
| Testing Layer | Verifies application functionality and business rules |

## 5. Functional Requirements

### FR1: Patient and Doctor Management

- Register new patients.
- Register new doctors.
- Retrieve patient and doctor details.
- Associate doctors with multiple specialities.
- Maintain patient medicine allergy information.

### FR2: Appointment Management

- Book appointments with registered doctors.
- Reschedule existing appointments.
- Cancel appointments.
- Prevent conflicting appointment bookings.
- Maintain appointment status and consultation charges.

### FR3: Consultation and e-Prescription Management

- Complete booked appointments.
- Record consultation notes.
- Generate electronic prescriptions.
- Associate multiple medicines with a prescription.
- Validate patient allergies before prescribing medicines.

### FR4: Patient History

- Retrieve patient appointment history.
- Retrieve prescription history.
- Display prescribed medicines, dosage and duration.

### FR5: Invoice Management

- Automatically generate invoices after consultation completion.
- Generate cancellation invoices when appointments are cancelled.
- Calculate consultation fees, cancellation fees and total amounts.
- Retrieve individual invoices and invoice records.

## 6. Business Rules

| Rule | Description | Implementation |
|---|---|---|
| BR1 | Prevent double booking | A doctor cannot have multiple active appointments at the same date and time. |
| BR2 | Medicine allergy prevention | Medicines associated with a patient's allergy records cannot be prescribed. |
| BR3 | Late cancellation charges | Appointments cancelled less than two hours before the scheduled time incur a cancellation fee of INR 100. |
| BR4 | Free follow-up consultation | Eligible follow-up appointments with the same doctor within seven days of a completed consultation are free of charge. |

### Appointment Lifecycle

- Booked → Completed
- Booked → Cancelled
- Booked → Booked (Rescheduled)

Completed and cancelled appointments cannot be rescheduled or cancelled again.

## 7. Database Design

Database Name: `TelehealthDB`

The database contains ten relational tables designed using normalization principles up to Third Normal Form (3NF).

| Table | Description |
|---|---|
| Patient | Stores patient information |
| Doctor | Stores doctor details and consultation fees |
| Speciality | Stores medical specialities |
| DoctorSpeciality | Maps doctors to their specialities |
| Medicine | Stores medicine information |
| PatientAllergy | Maps patients to medicines they are allergic to |
| Appointment | Stores appointment details and status |
| Prescription | Stores consultation notes and prescription details |
| PrescriptionMedicine | Maps prescriptions to medicines, dosage and duration |
| Invoice | Stores consultation charges and cancellation fees |

### Database Classification

- Master tables: Patient, Doctor, Speciality and Medicine.
- Transaction tables: Appointment, Prescription and Invoice.
- Junction tables: Doctor