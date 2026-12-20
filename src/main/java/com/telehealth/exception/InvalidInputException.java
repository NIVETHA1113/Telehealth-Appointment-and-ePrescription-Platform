package com.telehealth.exception;

// Used when the user provides invalid input, such as negative age or an empty prescription.
public class InvalidInputException
        extends TelehealthException {

    public InvalidInputException(String message) {
        super(message);
    }
}