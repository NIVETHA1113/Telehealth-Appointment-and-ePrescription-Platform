USE TelehealthDB;

CREATE OR REPLACE VIEW vw_AppointmentDetails AS
SELECT
    a.appointment_id,
    p.patient_name,
    d.doctor_name,
    s.speciality_name,
    a.appointment_datetime,
    a.status,
    a.consultation_fee
FROM Appointment a
JOIN Patient p
    ON a.patient_id = p.patient_id
JOIN Doctor d
    ON a.doctor_id = d.doctor_id
JOIN Speciality s
    ON a.speciality_id = s.speciality_id;
    
SELECT * FROM vw_AppointmentDetails;

-- R1 – Appointments per doctor per week
SELECT
    doctor_name,
    YEARWEEK(appointment_datetime, 3) AS appointment_week,
    -- YEARWEEK() is a MySQL function that returns the year and week number of a given date
    COUNT(*) AS total_appointments
FROM vw_AppointmentDetails
GROUP BY
    doctor_name,
    YEARWEEK(appointment_datetime, 3)
ORDER BY appointment_week, doctor_name;

-- R2 – Most prescribed medicines
SELECT
    m.medicine_id,
    m.medicine_name,
    COUNT(pm.prescription_id) AS times_prescribed
FROM Medicine m
JOIN PrescriptionMedicine pm
    ON m.medicine_id = pm.medicine_id
GROUP BY
    m.medicine_id,
    m.medicine_name
ORDER BY times_prescribed DESC, m.medicine_name;

-- R3 – Revenue per speciality
SELECT
    s.speciality_id,
    s.speciality_name,
    COALESCE(SUM(i.total_amount), 0) AS total_revenue
    -- COALESCE() function returns the first non-NULL value from its arguments.
FROM Speciality s
LEFT JOIN Appointment a
    ON s.speciality_id = a.speciality_id
LEFT JOIN Invoice i
    ON a.appointment_id = i.appointment_id
GROUP BY
    s.speciality_id,
    s.speciality_name
ORDER BY total_revenu0 DESC;

SHOW FULL TABLES
WHERE Table_type = 'VIEW';