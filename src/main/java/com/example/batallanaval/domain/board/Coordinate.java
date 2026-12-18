package com.example.batallanaval.domain.board;

import java.io.Serializable;

/**
 * Board cell position (row and column, from 0 to 9).
 *
 * @param row board row
 * @param col board column
 */
public record Coordinate(int row, int col) implements Serializable {

    /** Board size: 10 rows by 10 columns. */
    public static final int BOARD_SIZE = 10;

    private static final long serialVersionUID = 1L;

    /**
     * Validates that the coordinate is inside the board.
     *
     * @param row board row
     * @param col board column
     * @throws IllegalArgumentException if row or column is out of range
     */
    public Coordinate {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            throw new IllegalArgumentException(
                    "Coordenada fuera del tablero: (" + row + ", " + col + ")");
        }
    }
}
