USE TelehealthDB;

DROP PROCEDURE IF EXISTS BookAppointment;

DELIMITER $$

CREATE PROCEDURE BookAppointment(

    IN p_patient_id INT,
    IN p_doctor_id INT,
    IN p_speciality_id INT,
    IN p_appointment_datetime DATETIME,
    IN p_consultation_fee DECIMAL(10,2),
    OUT p_appointment_id INT

)
BEGIN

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
        p_patient_id,
        p_doctor_id,
        p_speciality_id,
        p_appointment_datetime,
        'Booked',
        p_consultation_fee
    );

    SET p_appointment_id = LAST_INSERT_ID();

END $$

DELIMITER ;

CALL BookAppointment(
    1,
    1,
    1,
    DATE_ADD(NOW(), INTERVAL 2 DAY),
    500.00,
    @generated_appointment_id
);
SELECT @generated_appointment_id AS appointment_id;

SELECT * FROM appointment;	

