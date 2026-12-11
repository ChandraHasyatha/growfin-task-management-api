package com.growfin.taskmanager.exception;

// Thrown when a request is valid but breaks a business rule
// (e.g. deleting a user who still has tasks IN_PROGRESS)
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}

