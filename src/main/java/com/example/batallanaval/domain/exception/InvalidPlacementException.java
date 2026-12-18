package com.example.batallanaval.domain.exception;

/**
 * Thrown when a ship cannot be placed because it is out of bounds or overlaps another ship.
 * <p>This is a checked exception: callers must decide how to report the problem to the user.</p>
 */
public class InvalidPlacementException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a descriptive message.
     *
     * @param message description of the placement problem
     */
    public InvalidPlacementException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a descriptive message and original cause.
     *
     * @param message description of the placement problem
     * @param cause   original exception
     */
    public InvalidPlacementException(String message, Throwable cause) {
        super(message, cause);
    }
}
