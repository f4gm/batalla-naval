package com.example.batallanaval.domain;

/**
 * Tipos de barco de la flota y el número de casillas que ocupa cada uno.
 */
public enum ShipType {

    /** Portaaviones: 4 casillas. */
    CARRIER(4),

    /** Submarino: 3 casillas. */
    SUBMARINE(3),

    /** Destructor: 2 casillas. */
    DESTROYER(2),

    /** Fragata: 1 casilla. */
    FRIGATE(1);

    private final int size;

    ShipType(int size) {
        this.size = size;
    }

    /**
     * @return número de casillas que ocupa el barco
     */
    public int getSize() {
        return size;
    }
}
