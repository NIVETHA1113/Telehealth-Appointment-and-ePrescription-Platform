USE TelehealthDB;

DELIMITER $$

CREATE PROCEDURE RegisterPatient(
    IN p_name VARCHAR(100),
    IN p_age INT,
    IN p_gender VARCHAR(20),
    IN p_phone VARCHAR(15),
    IN p_email VARCHAR(100),
    OUT p_patient_id INT
)
BEGIN

    INSERT INTO Patient
        (patient_name, age, gender, phone, email)
    VALUES
        (p_name, p_age, p_gender, p_phone, p_email);

    SET p_patient_id = LAST_INSERT_ID();
    -- Retrieves the auto-generated patient ID for the current connection

END $$

DELIMITER ;

CALL RegisterPatient(
    'Sneha Kumar',
    23,
    'Female',
    '9876543219',
    'sneha@example.com',
    @generated_id
);

SELECT @generated_id AS patient_id;

SELECT * FROM Patient;