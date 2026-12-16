package com.example.batallanaval.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de una partida entre el jugador y la máquina: turnos, disparos y victoria.
 */
public class Game {

    private final Board playerBoard;
    private final Board machineBoard;
    private final ShotStrategy machineStrategy;
    private Turn turn = Turn.PLAYER;
    private GameStatus status = GameStatus.IN_PROGRESS;

    /**
     * @param playerBoard     tablero con la flota del jugador (la máquina dispara aquí)
     * @param machineBoard    tablero con la flota de la máquina (el jugador dispara aquí)
     * @param machineStrategy estrategia con la que la máquina elige sus disparos
     * @throws IllegalArgumentException si alguno de los argumentos es nulo
     */
    public Game(Board playerBoard, Board machineBoard, ShotStrategy machineStrategy) {
        if (playerBoard == null || machineBoard == null || machineStrategy == null) {
            throw new IllegalArgumentException("Los tableros y la estrategia son obligatorios");
        }
        this.playerBoard = playerBoard;
        this.machineBoard = machineBoard;
        this.machineStrategy = machineStrategy;
    }

    /**
     * Dispara el jugador en el tablero de la máquina. Si el disparo es agua, el turno pasa a la máquina.
     *
     * @param target casilla objetivo
     * @return resultado del disparo
     * @throws IllegalStateException si la partida terminó o no es el turno del jugador
     */
    public ShotResult playerShoot(Coordinate target) {
        ensureInProgress();
        if (turn != Turn.PLAYER) {
            throw new IllegalStateException("No es el turno del jugador");
        }
        ShotResult result = machineBoard.receiveShot(target);
        if (machineBoard.allShipsSunk()) {
            status = GameStatus.PLAYER_WON;
        } else if (result == ShotResult.WATER) {
            turn = Turn.MACHINE;
        }
        return result;
    }

    /**
     * Ejecuta toda la jugada de la máquina: dispara hasta obtener agua o hasta terminar la partida.
     *
     * @return resultados de cada disparo de la máquina, en orden
     * @throws IllegalStateException si la partida terminó o no es el turno de la máquina
     */
    public List<ShotResult> playMachineTurn() {
        ensureInProgress();
        if (turn != Turn.MACHINE) {
            throw new IllegalStateException("No es el turno de la máquina");
        }
        List<ShotResult> results = new ArrayList<>();
        ShotResult result;
        do {
            Coordinate target = machineStrategy.nextShot(playerBoard);
            result = playerBoard.receiveShot(target);
            results.add(result);
            if (playerBoard.allShipsSunk()) {
                status = GameStatus.MACHINE_WON;
                return results;
            }
        } while (result != ShotResult.WATER);
        turn = Turn.PLAYER;
        return results;
    }

    /**
     * @return de quién es el turno actual
     */
    public Turn getTurn() {
        return turn;
    }

    /**
     * @return estado de la partida
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * @return tablero del jugador
     */
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /**
     * @return tablero de la máquina
     */
    public Board getMachineBoard() {
        return machineBoard;
    }

    private void ensureInProgress() {
        if (status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("La partida ya terminó");
        }
    }
}
