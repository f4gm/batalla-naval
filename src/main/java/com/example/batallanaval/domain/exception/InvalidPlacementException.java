package com.example.batallanaval.domain.exception;

/**
 * Se lanza cuando un barco no puede colocarse: se sale del tablero o se superpone con otro.
 * Es marcada: quien coloca un barco debe decidir cómo informar al jugador.
 */
public class InvalidPlacementException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descripción del problema
     */
    public InvalidPlacementException(String message) {
        super(message);
    }

    /**
     * @param message descripción del problema
     * @param cause   excepción original
     */
    public InvalidPlacementException(String message, Throwable cause) {
        super(message, cause);
    }
}
