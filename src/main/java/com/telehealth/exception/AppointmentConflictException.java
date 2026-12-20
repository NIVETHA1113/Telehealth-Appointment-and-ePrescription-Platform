package com.telehealth.exception;

// Used when a doctor already has an appointment at the requested time.
public class AppointmentConflictException
        extends TelehealthException {

    public AppointmentConflictException(String message) {
        super(message);
    }
}
