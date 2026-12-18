package com.example.batallanaval.domain.ship;

/**
 * Fleet ship types and the number of board cells each one occupies.
 */
public enum ShipType {

    /** Aircraft carrier: occupies 4 cells. */
    CARRIER(4),

    /** Submarine: occupies 3 cells. */
    SUBMARINE(3),

    /** Destroyer: occupies 2 cells. */
    DESTROYER(2),

    /** Frigate: occupies 1 cell. */
    FRIGATE(1);

    private final int size;

    ShipType(int size) {
        this.size = size;
    }

    /** @return number of cells occupied by this ship type */
    public int getSize() {
        return size;
    }
}
