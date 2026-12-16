package com.example.batallanaval.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Barco de la flota: conoce sus casillas y cuáles de ellas ya fueron tocadas.
 */
public class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ShipType type;
    private final List<Coordinate> cells;
    private final Set<Coordinate> hits = new HashSet<>();

    /**
     * Crea un barco con las casillas indicadas.
     *
     * @param type  tipo de barco
     * @param cells casillas que ocupa; debe haber tantas como indique el tipo
     * @throws IllegalArgumentException si el tipo o las casillas son nulos, o si la cantidad no coincide con el tamaño del tipo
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
     * Crea un barco a partir de una casilla inicial y una orientación.
     *
     * @param type        tipo de barco
     * @param start       casilla inicial (la primera del barco)
     * @param orientation hacia dónde se extiende el barco
     * @return el barco creado
     * @throws IllegalArgumentException si alguna casilla queda fuera del tablero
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

    /**
     * @return tipo de barco
     */
    public ShipType getType() {
        return type;
    }

    /**
     * @return casillas que ocupa el barco (lista inmutable)
     */
    public List<Coordinate> getCells() {
        return cells;
    }

    /**
     * @param coordinate casilla a consultar
     * @return {@code true} si el barco ocupa esa casilla
     */
    public boolean occupies(Coordinate coordinate) {
        return cells.contains(coordinate);
    }

    /**
     * Registra un impacto en una casilla del barco. Repetir el impacto no tiene efecto.
     *
     * @param coordinate casilla impactada
     * @throws IllegalArgumentException si el barco no ocupa esa casilla
     */
    public void registerHit(Coordinate coordinate) {
        if (!occupies(coordinate)) {
            throw new IllegalArgumentException("El barco no ocupa la casilla " + coordinate);
        }
        hits.add(coordinate);
    }

    /**
     * @return {@code true} si todas las casillas del barco han sido tocadas
     */
    public boolean isSunk() {
        return hits.size() == cells.size();
    }
}
