package com.example.batallanaval.domain.board;

import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.Ship;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.domain.shot.ShotResult;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.exception.InvalidShotException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * 10x10 board containing one player's fleet and the shots received.
 */
public class Board implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Complete fleet: 1 carrier, 2 submarines, 3 destroyers and 4 frigates. */
    private static final List<ShipType> FLEET = List.of(
            ShipType.CARRIER,
            ShipType.SUBMARINE, ShipType.SUBMARINE,
            ShipType.DESTROYER, ShipType.DESTROYER, ShipType.DESTROYER,
            ShipType.FRIGATE, ShipType.FRIGATE, ShipType.FRIGATE, ShipType.FRIGATE
    );

    private final List<Ship> ships = new ArrayList<>();
    private final Map<Coordinate, Ship> occupiedCells = new HashMap<>();
    private final Set<Coordinate> shots = new HashSet<>();

    /**
     * Places an already created ship on the board.
     *
     * @param ship ship to place
     * @throws InvalidPlacementException if any ship cell is already occupied
     */
    public void placeShip(Ship ship) throws InvalidPlacementException {
        if (!areFree(ship.getCells())) {
            throw new InvalidPlacementException("El barco " + ship.getType() + " se superpone con otro barco");
        }
        ships.add(ship);
        for (Coordinate cell : ship.getCells()) {
            occupiedCells.put(cell, ship);
        }
    }

    /**
     * Creates and places a ship from its type, start cell, and orientation.
     *
     * @param type        ship type
     * @param start       first cell of the ship
     * @param orientation ship direction
     * @throws InvalidPlacementException if the ship goes out of bounds or overlaps another ship
     */
    public void placeShip(ShipType type, Coordinate start, Orientation orientation) throws InvalidPlacementException {
        Ship ship;
        try {
            ship = Ship.create(type, start, orientation);
        } catch (IllegalArgumentException e) {
            throw new InvalidPlacementException("El barco " + type + " se sale del tablero", e);
        }
        placeShip(ship);
    }

    /**
     * Receives a shot on a board cell.
     *
     * @param target target cell
     * @return {@link ShotResult#WATER} if there is no ship,
     *         {@link ShotResult#HIT} if a ship was hit but not sunk,
     *         {@link ShotResult#SUNK} if the shot sank the ship
     * @throws InvalidShotException if the cell was already shot
     */
    public ShotResult receiveShot(Coordinate target) {
        if (shots.contains(target)) {
            throw new InvalidShotException("Ya se disparó en " + target);
        }
        shots.add(target);

        Ship ship = occupiedCells.get(target);
        if (ship == null) {
            return ShotResult.WATER;
        }
        ship.registerHit(target);
        return ship.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
    }

    /**
     * Checks whether a cell has already been shot.
     *
     * @param coordinate cell to check
     * @return {@code true} if the cell has already been shot
     */
    public boolean hasShot(Coordinate coordinate) {
        return shots.contains(coordinate);
    }

    /**
     * Returns the ship occupying a cell, if any.
     *
     * @param coordinate cell to check
     * @return an {@link Optional} containing the ship, or empty if no ship occupies the cell
     */
    public Optional<Ship> getShipAt(Coordinate coordinate) {
        return Optional.ofNullable(occupiedCells.get(coordinate));
    }

    /** @return an immutable copy of the ships placed on the board */
    public List<Ship> getShips() {
        return List.copyOf(ships);
    }

    /**
     * Checks whether the whole fleet has been sunk.
     *
     * @return {@code true} if there are ships and all of them are sunk
     */
    public boolean allShipsSunk() {
        return !ships.isEmpty() && ships.stream().allMatch(Ship::isSunk);
    }

    /**
     * Places the full fleet at random valid positions. Intended for an empty board.
     *
     * @param random random number generator (injected to allow deterministic tests)
     */
    public void placeRandomly(Random random) {
        for (ShipType type : FLEET) {
            boolean placed = false;
            while (!placed) {
                Coordinate start = new Coordinate(
                        random.nextInt(Coordinate.BOARD_SIZE),
                        random.nextInt(Coordinate.BOARD_SIZE));
                Orientation orientation = random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                try {
                    placeShip(type, start, orientation);
                    placed = true;
                } catch (InvalidPlacementException e) {
                    // Posición no válida: se intenta con otra al azar.
                }
            }
        }
    }

    /**
     * Checks whether all given cells are free.
     *
     * @param cells cells to validate
     * @return {@code true} if none of the cells are occupied
     */
    private boolean areFree(List<Coordinate> cells) {
        return cells.stream().noneMatch(occupiedCells::containsKey);
    }
}
