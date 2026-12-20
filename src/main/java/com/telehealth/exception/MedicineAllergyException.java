package com.telehealth.exception;

// Used when a prescribed medicine conflicts with a patient's recorded allergies
public class MedicineAllergyException
        extends TelehealthException {

    public MedicineAllergyException(String message) {
        super(message);
    }
}