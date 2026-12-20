USE TelehealthDB;

INSERT INTO Patient
(patient_name, age, gender, phone, email)
VALUES
('Arun Kumar', 25, 'Male', '9000000001', 'arun@example.com'),
('Priya Sharma', 32, 'Female', '9000000002', 'priya@example.com'),
('Karthik Raj', 45, 'Male', '9000000003', 'karthik@example.com'),
('Divya Sri', 28, 'Female', '9000000004', 'divya@example.com'),
('Meena Ravi', 52, 'Female', '9000000005', 'meena@example.com');

INSERT INTO Doctor
(doctor_name, phone, email, consultation_fee)
VALUES
('Dr. Ramesh', '9100000001', 'ramesh@example.com', 500),
('Dr. Lakshmi', '9100000002', 'lakshmi@example.com', 700),
('Dr. Suresh', '9100000003', 'suresh@example.com', 600),
('Dr. Anitha', '9100000004', 'anitha@example.com', 800),
('Dr. Vikram', '9100000005', 'vikram@example.com', 450);

INSERT INTO Speciality (speciality_name)
VALUES
('General Medicine'),
('Cardiology'),
('Dermatology'),
('Neurology'),
('Orthopaedics');

INSERT INTO Medicine
(medicine_name, description)
VALUES
('Paracetamol', 'Pain and fever relief'),
('Amoxicillin', 'Antibiotic'),
('Cetirizine', 'Antihistamine'),
('Ibuprofen', 'Anti-inflammatory medicine'),
('Omeprazole', 'Acid-reducing medicine');

INSERT INTO DoctorSpeciality
(doctor_id, speciality_id)
VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(1, 3),
(2, 1);

INSERT INTO PatientAllergy
(patient_id, medicine_id)
VALUES
(1, 2),
(2, 4),
(3, 1),
(4, 3),
(5, 5);

-- procedure to enter 15 appointment records
DELIMITER $$
CREATE PROCEDURE GenerateAppointments(IN total INT)
BEGIN

    DECLARE i INT DEFAULT 1;
    DECLARE selected_id INT;
    DECLARE fee DECIMAL(10,2);

    WHILE i <= total DO

        SET selected_id = MOD(i - 1, 5) + 1;

        SELECT consultation_fee INTO fee
        FROM Doctor
        WHERE doctor_id = selected_id;

        INSERT INTO Appointment
        (
            patient_id,
            doctor_id,
            speciality_id,
            appointment_datetime,
            status,
            consultation_fee
        )
        VALUES
        (
            selected_id,
            selected_id,
            selected_id,
            DATE_ADD(NOW(), INTERVAL i DAY),
            'Booked',
            fee
        );
        SET i = i + 1;
    END WHILE;
END $$
DELIMITER ;
CALL GenerateAppointments(15);


-- Mark five appointments as completed

UPDATE Appointment
SET status = 'Completed',
    appointment_datetime = DATE_SUB(NOW(), INTERVAL 3 DAY),
    completed_at = DATE_SUB(NOW(), INTERVAL 3 DAY)
WHERE appointment_id BETWEEN 1 AND 5;


-- Mark two appointments as cancelled

UPDATE Appointment
SET status = 'Cancelled'
WHERE appointment_id IN (6, 7);

SELECT status, COUNT(*) AS total
FROM Appointment
GROUP BY status;

INSERT INTO Prescription
(appointment_id, consultation_notes, prescribed_at)
VALUES
(1, 'Patient reported fever and fatigue.',
    DATE_SUB(NOW(), INTERVAL 3 DAY)),

(2, 'Routine cardiac consultation completed.',
    DATE_SUB(NOW(), INTERVAL 3 DAY)),

(3, 'Patient reported skin irritation.',
    DATE_SUB(NOW(), INTERVAL 3 DAY)),

(4, 'Patient reported mild headache.',
    DATE_SUB(NOW(), INTERVAL 3 DAY)),

(5, 'Patient reported joint discomfort.',
    DATE_SUB(NOW(), INTERVAL 3 DAY));
    
    INSERT INTO PrescriptionMedicine
(prescription_id, medicine_id, dosage, duration_days)
VALUES
(1, 1, 'Sample dosage A', 3),
(1, 3, 'Sample dosage B', 5),

(2, 5, 'Sample dosage A', 5),

(3, 3, 'Sample dosage B', 5),

(4, 1, 'Sample dosage A', 3),
(4, 5, 'Sample dosage B', 3),

(5, 4, 'Sample dosage A', 5);

INSERT INTO Invoice
(
    appointment_id,
    consultation_fee,
    cancellation_fee,
    invoice_date
)
SELECT
    appointment_id,
    consultation_fee,
    0,
    completed_at
FROM Appointment
WHERE status = 'Completed';
-- using insert into select helps us in retriving data from existing data

INSERT INTO Invoice
(appointment_id, consultation_fee, cancellation_fee)
VALUES
(6, 0, 100),	
(7, 0, 0);



SELECT * FROM Patient;

SELECT * FROM Doctor;

SELECT * FROM Speciality;

SELECT * FROM Medicine;

SELECT * FROM DoctorSpeciality;

SELECT * FROM PatientAllergy;

SELECT * FROM Appointment;