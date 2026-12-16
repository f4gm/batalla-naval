package com.example.batallanaval.domain.exception;

/**
 * Se lanza cuando se dispara en una casilla donde ya se disparó.
 * Es no marcada: la interfaz debe impedir este caso antes de llamar al tablero.
 */
public class InvalidShotException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descripción del problema
     */
    public InvalidShotException(String message) {
        super(message);
    }
}
