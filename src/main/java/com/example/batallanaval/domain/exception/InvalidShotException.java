package com.example.batallanaval.domain.exception;

/**
 * Thrown when a shot targets a cell that was already shot.
 * <p>This is an unchecked exception: the UI/game flow should prevent this case before calling the board.</p>
 */
public class InvalidShotException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a descriptive message.
     *
     * @param message description of the invalid shot
     */
    public InvalidShotException(String message) {
        super(message);
    }
}
