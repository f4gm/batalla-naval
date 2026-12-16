package com.example.batallanaval.domain;

/**
 * Resultado de un disparo sobre el tablero.
 */
public enum ShotResult {

    /** No había ningún barco en la casilla. */
    WATER,

    /** Había un barco, pero aún no está hundido. */
    HIT,

    /** Con este disparo, el barco quedó completamente hundido. */
    SUNK
}
