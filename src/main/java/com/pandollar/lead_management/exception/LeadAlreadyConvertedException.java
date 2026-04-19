package com.pandollar.lead_management.exception;

public class LeadAlreadyConvertedException extends RuntimeException {
    public LeadAlreadyConvertedException(String message) {
        super(message);
    }
}
