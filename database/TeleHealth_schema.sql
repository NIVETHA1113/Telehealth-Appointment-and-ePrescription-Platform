CREATE DATABASE IF NOT EXISTS TelehealthDB;
USE TelehealthDB;

-- 1. PATIENT TABLE

CREATE TABLE Patient (
    patient_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_name VARCHAR(100) NOT NULL,
    age INT
    NOT NULL CHECK (age > 0),
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE
);


-- 2. DOCTOR TABLE

CREATE TABLE Doctor (
    doctor_id INT PRIMARY KEY AUTO_INCREMENT,
    doctor_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    consultation_fee DECIMAL(10,2) NOT NULL
        CHECK (consultation_fee >= 0)
);


-- 3. SPECIALITY TABLE

CREATE TABLE Speciality (
    speciality_id INT PRIMARY KEY AUTO_INCREMENT,
    speciality_name VARCHAR(100) NOT NULL UNIQUE
);


-- 4. DOCTOR-SPECIALITY JUNCTION TABLE

CREATE TABLE DoctorSpeciality (
    doctor_id INT,
    speciality_id INT,

    PRIMARY KEY (doctor_id, speciality_id),

    FOREIGN KEY (doctor_id)
        REFERENCES Doctor(doctor_id),

    FOREIGN KEY (speciality_id)
        REFERENCES Speciality(speciality_id)
);


-- 5. MEDICINE TABLE

CREATE TABLE Medicine (
    medicine_id INT PRIMARY KEY AUTO_INCREMENT,
    medicine_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);


-- 6. PATIENT ALLERGY TABLE

CREATE TABLE PatientAllergy (
    patient_id INT,
    medicine_id INT,

    PRIMARY KEY (patient_id, medicine_id),

    FOREIGN KEY (patient_id)
        REFERENCES Patient(patient_id),

    FOREIGN KEY (medicine_id)
        REFERENCES Medicine(medicine_id)
);


-- 7. APPOINTMENT TABLE

CREATE TABLE Appointment (
    appointment_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    speciality_id INT NOT NULL,

    appointment_datetime DATETIME NOT NULL,

    status ENUM(
        'Booked',
        'Completed',
        'Cancelled'
    ) NOT NULL DEFAULT 'Booked',

    consultation_fee DECIMAL(10,2) NOT NULL
        CHECK (consultation_fee >= 0),

    completed_at DATETIME,

    FOREIGN KEY (patient_id)
        REFERENCES Patient(patient_id),

    FOREIGN KEY (doctor_id, speciality_id)
        REFERENCES DoctorSpeciality(
            doctor_id, speciality_id
        )
);


-- 8. PRESCRIPTION TABLE

CREATE TABLE Prescription (
    prescription_id INT PRIMARY KEY AUTO_INCREMENT,
    appointment_id INT NOT NULL UNIQUE,
    consultation_notes TEXT NOT NULL,

    prescribed_at DATETIME
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (appointment_id)
        REFERENCES Appointment(appointment_id)
);


-- 9. PRESCRIPTION-MEDICINE JUNCTION TABLE

CREATE TABLE PrescriptionMedicine (
    prescription_id INT,
    medicine_id INT,
    dosage VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL
        CHECK (duration_days > 0),

    PRIMARY KEY (prescription_id, medicine_id),

    FOREIGN KEY (prescription_id)
        REFERENCES Prescription(prescription_id),

    FOREIGN KEY (medicine_id)
        REFERENCES Medicine(medicine_id)
);


-- 10. INVOICE TABLE

CREATE TABLE Invoice (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    appointment_id INT NOT NULL UNIQUE,

    consultation_fee DECIMAL(10,2)
        NOT NULL DEFAULT 0
        CHECK (consultation_fee >= 0),

    cancellation_fee DECIMAL(10,2)
        NOT NULL DEFAULT 0
        CHECK (cancellation_fee >= 0),

    total_amount DECIMAL(10,2)
        GENERATED ALWAYS AS (
            consultation_fee + cancellation_fee
        ) STORED,
-- total_amount is a generated column whose value id calculated using other columns
-- STORED is used to physically store the data in the database

    invoice_date DATETIME
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (appointment_id)
        REFERENCES Appointment(appointment_id)
);


-- VERIFY CREATED TABLES

SHOW TABLES;