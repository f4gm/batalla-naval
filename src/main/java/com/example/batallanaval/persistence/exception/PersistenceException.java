package com.example.batallanaval.persistence.exception;

/**
 * Checked exception for persistence operations.
 * It wraps lower-level I/O failures and adds context about the operation.
 */
public class PersistenceException extends Exception {
    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
