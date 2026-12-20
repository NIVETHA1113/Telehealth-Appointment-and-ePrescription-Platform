USE TelehealthDB;

-- TEST 1: PRIMARY KEY Constraint
-- Purpose: Check whether duplicate patient IDs are rejected.
-- Expected Result: Duplicate entry error.
-- Reason: Patient ID 1 already exists in the database.

INSERT INTO Patient
(patient_id, patient_name, age, gender, phone, email)
VALUES
(1, 'Test Patient', 25, 'Male',
 '9999999991', 'test1@example.com');


-- TEST 2: UNIQUE Constraint
-- Purpose: Check whether duplicate email addresses are rejected.
-- Expected Result: Duplicate entry error.
-- Reason: arun@example.com already belongs to another patient.

INSERT INTO Patient
(patient_name, age, gender, phone, email)
VALUES
('Test Patient', 25, 'Male',
 '9999999992', 'arun@example.com');


-- TEST 3: NOT NULL Constraint
-- Purpose: Check whether a patient can be registered without a name.
-- Expected Result: Column patient_name cannot be null.
-- Reason: Patient name is a mandatory field.

INSERT INTO Patient
(patient_name, age, gender, phone, email)
VALUES
(NULL, 25, 'Male',
 '9999999993', 'test3@example.com');


-- TEST 4: CHECK Constraint
-- Purpose: Check whether a negative age is rejected.
-- Expected Result: CHECK constraint violation.
-- Reason: The patient's age must be greater than zero.

INSERT INTO Patient
(patient_name, age, gender, phone, email)
VALUES
('Test Patient', -5, 'Male',
 '9999999994', 'test4@example.com');


-- TEST 5: COMPOSITE FOREIGN KEY Constraint
-- Purpose: Check whether a doctor can be booked
-- for a speciality that is not assigned to them.
-- Expected Result: Foreign key constraint violation.
-- Reason: Doctor ID 1 is not assigned to speciality ID 5.

INSERT INTO Appointment
(patient_id, doctor_id, speciality_id,
 appointment_datetime, consultation_fee)
VALUES
(1, 1, 5, NOW(), 500);