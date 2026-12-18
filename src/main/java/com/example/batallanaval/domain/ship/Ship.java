package com.example.batallanaval.domain.ship;

import com.example.batallanaval.domain.board.Coordinate;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Fleet ship: knows the cells it occupies and which of them have been hit.
 */
public class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ShipType type;
    private final List<Coordinate> cells;
    private final Set<Coordinate> hits = new HashSet<>();

    /**
     * Creates a ship with the given cells.
     *
     * @param type  ship type
     * @param cells cells occupied by the ship; size must match the ship type size
     * @throws IllegalArgumentException if type/cells are null or the cell count does not match the type size
     */
    public Ship(ShipType type, List<Coordinate> cells) {
        if (type == null || cells == null) {
            throw new IllegalArgumentException("El tipo y las casillas del barco son obligatorios");
        }
        if (cells.size() != type.getSize()) {
            throw new IllegalArgumentException(
                    "Un " + type + " debe ocupar " + type.getSize() + " casillas, no " + cells.size());
        }
        this.type = type;
        this.cells = List.copyOf(cells);
    }

    /**
     * Creates a ship from a starting cell and an orientation.
     *
     * @param type        ship type
     * @param start       first cell of the ship
     * @param orientation ship direction
     * @return a new ship placed according to the given parameters
     * @throws IllegalArgumentException if the ship would go out of the board
     */
    public static Ship create(ShipType type, Coordinate start, Orientation orientation) {
        List<Coordinate> cells = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            int row = start.row() + (orientation == Orientation.VERTICAL ? i : 0);
            int col = start.col() + (orientation == Orientation.HORIZONTAL ? i : 0);
            cells.add(new Coordinate(row, col));
        }
        return new Ship(type, cells);
    }

    /** @return ship type */
    public ShipType getType() {
        return type;
    }

    /** @return immutable list of cells occupied by this ship */
    public List<Coordinate> getCells() {
        return cells;
    }

    /**
     * Checks whether this ship occupies the given coordinate.
     *
     * @param coordinate coordinate to check
     * @return {@code true} if the coordinate belongs to this ship
     */
    public boolean occupies(Coordinate coordinate) {
        return cells.contains(coordinate);
    }

    /**
     * Registers a hit on the given coordinate if it belongs to this ship.
     *
     * @param coordinate coordinate that was hit
     */
    public void registerHit(Coordinate coordinate) {
        if (!occupies(coordinate)) {
            throw new IllegalArgumentException("El barco no ocupa la casilla " + coordinate);
        }
        hits.add(coordinate);
    }

    /** @return {@code true} if all ship cells have been hit */
    public boolean isSunk() {
        return hits.size() == cells.size();
    }
}
