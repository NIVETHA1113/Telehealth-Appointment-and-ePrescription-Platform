package com.telehealth.exception;

// cancelling an already completed appointment
public class InvalidAppointmentStateException
        extends TelehealthException {

    public InvalidAppointmentStateException(String message) {
        super(message);
    }
}