package com.telehealth.exception;

// Used when a patient, doctor, medicine or appointment ID does not exist.
public class RecordNotFoundException
        extends TelehealthException {

    public RecordNotFoundException(String message) {
        super(message);
    }
}