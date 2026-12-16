package com.example.batallanaval.domain;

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
 * Tablero de 10 x 10 con la flota de un jugador y los disparos recibidos.
 */
public class Board implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Flota completa: 1 portaaviones, 2 submarinos, 3 destructores y 4 fragatas. */
    private static final List<ShipType> FLEET = List.of(
            ShipType.CARRIER,
            ShipType.SUBMARINE, ShipType.SUBMARINE,
            ShipType.DESTROYER, ShipType.DESTROYER, ShipType.DESTROYER,
            ShipType.FRIGATE, ShipType.FRIGATE, ShipType.FRIGATE, ShipType.FRIGATE);

    private final List<Ship> ships = new ArrayList<>();
    private final Map<Coordinate, Ship> occupiedCells = new HashMap<>();
    private final Set<Coordinate> shots = new HashSet<>();

    /**
     * Coloca un barco ya creado en el tablero.
     *
     * @param ship barco a colocar
     * @throws InvalidPlacementException si alguna de sus casillas ya está ocupada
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
     * Crea y coloca un barco a partir de su tipo, casilla inicial y orientación.
     *
     * @param type        tipo de barco
     * @param start       primera casilla del barco
     * @param orientation dirección del barco
     * @throws InvalidPlacementException si el barco se sale del tablero o se superpone con otro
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
     * Dispara en una casilla del tablero.
     *
     * @param target casilla objetivo
     * @return {@link ShotResult#WATER} si no hay barco, {@link ShotResult#HIT} si lo hay pero no se hundió,
     *         {@link ShotResult#SUNK} si el disparo hundió el barco
     * @throws InvalidShotException si ya se había disparado en esa casilla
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
     * @param coordinate casilla a consultar
     * @return {@code true} si ya se disparó en esa casilla
     */
    public boolean hasShot(Coordinate coordinate) {
        return shots.contains(coordinate);
    }

    /**
     * @param coordinate casilla a consultar
     * @return el barco que ocupa la casilla, si existe
     */
    public Optional<Ship> getShipAt(Coordinate coordinate) {
        return Optional.ofNullable(occupiedCells.get(coordinate));
    }

    /**
     * @return copia inmutable de los barcos colocados
     */
    public List<Ship> getShips() {
        return List.copyOf(ships);
    }

    /**
     * @return {@code true} si hay barcos y todos están hundidos (el jugador que los tenía perdió)
     */
    public boolean allShipsSunk() {
        return !ships.isEmpty() && ships.stream().allMatch(Ship::isSunk);
    }

    /**
     * Coloca toda la flota en posiciones aleatorias válidas. Pensado para un tablero vacío.
     *
     * @param random generador de números aleatorios (se recibe para poder repetir resultados en pruebas)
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

    private boolean areFree(List<Coordinate> cells) {
        return cells.stream().noneMatch(occupiedCells::containsKey);
    }
}
