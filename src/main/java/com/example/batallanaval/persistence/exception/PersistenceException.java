package com.example.batallanaval.persistence.exception;

/**
 * Checked exception for persistence operations.
 * <p>
 * It wraps lower-level I/O or deserialization failures and adds context about
 * the operation that failed.
 * </p>
 */
public class PersistenceException extends Exception {
    /**
     * Creates an exception with a descriptive message.
     *
     * @param message description of the persistence failure
     */
    public PersistenceException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a descriptive message and the original cause.
     *
     * @param message description of the persistence failure
     * @param cause   original exception that triggered this failure
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
