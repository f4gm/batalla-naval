package com.example.batallanaval.domain;

import java.io.Serializable;

/**
 * Posición de una casilla en el tablero (fila y columna, desde 0 hasta 9).
 *
 * @param row fila de la casilla
 * @param col columna de la casilla
 */
public record Coordinate(int row, int col) implements Serializable {

    /** Tamaño del tablero: 10 filas por 10 columnas. */
    public static final int BOARD_SIZE = 10;

    private static final long serialVersionUID = 1L;

    /**
     * Valida que la casilla esté dentro del tablero.
     *
     * @throws IllegalArgumentException si la fila o la columna están fuera de rango
     */
    public Coordinate {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            throw new IllegalArgumentException(
                    "Coordenada fuera del tablero: (" + row + ", " + col + ")");
        }
    }
}
