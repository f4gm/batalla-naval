package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.shot.ShotResult;
import com.example.batallanaval.domain.shot.ShotStrategy;
import com.example.batallanaval.domain.shot.Shot;

import java.util.ArrayList;
import java.util.List;

/**
 * Rules for a match between the human player and the machine: turns, shots, and victory.
 */
public class Game {

    private final Board playerBoard;
    private final Board machineBoard;
    private final ShotStrategy machineStrategy;
    private Turn turn = Turn.PLAYER;
    private GameStatus status = GameStatus.IN_PROGRESS;

    /**
     * Creates a new match.
     *
     * @param playerBoard     board containing the player's fleet (the machine shoots here)
     * @param machineBoard    board containing the machine's fleet (the player shoots here)
     * @param machineStrategy strategy used by the machine to choose shots
     * @throws IllegalArgumentException if any argument is null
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
     * Restores a match from a previously saved state.
     *
     * @param playerBoard     player's board
     * @param machineBoard    machine's board
     * @param machineStrategy strategy used by the machine to choose shots
     * @param turn            turn to restore
     * @param status          status to restore
     * @throws IllegalArgumentException if any argument is null
     */
    public Game(Board playerBoard, Board machineBoard, ShotStrategy machineStrategy, Turn turn, GameStatus status) {
        if (playerBoard == null || machineBoard == null || machineStrategy == null || turn == null || status == null) {
            throw new IllegalArgumentException("Los tableros, la estrategia, el turno y el estado son obligatorios");
        }
        this.playerBoard = playerBoard;
        this.machineBoard = machineBoard;
        this.machineStrategy = machineStrategy;
        this.turn = turn;
        this.status = status;
    }

    /**
     * Fires a player shot at the machine board.
     * <p>If the shot is water, the turn passes to the machine.</p>
     *
     * @param target target cell
     * @return shot result
     * @throws IllegalStateException if the match is finished or it is not the player's turn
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
     * Executes the full machine turn: shoots until it gets water or the match ends.
     *
     * @return shots fired by the machine, in order (coordinate + result)
     * @throws IllegalStateException if the match is finished or it is not the machine's turn
     */
    public List<Shot> playMachineTurn() {
        ensureInProgress();
        if (turn != Turn.MACHINE) {
            throw new IllegalStateException("No es el turno de la máquina");
        }
        List<Shot> results = new ArrayList<>();
        ShotResult result;
        do {
            Coordinate target = machineStrategy.nextShot(playerBoard);
            result = playerBoard.receiveShot(target);
            results.add(new Shot(target, result));
            if (playerBoard.allShipsSunk()) {
                status = GameStatus.MACHINE_WON;
                return results;
            }
        } while (result != ShotResult.WATER);
        turn = Turn.PLAYER;
        return results;
    }

    /** @return current turn owner */
    public Turn getTurn() {
        return turn;
    }

    /** @return current match status */
    public GameStatus getStatus() {
        return status;
    }

    /** @return player's board */
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /** @return machine's board */
    public Board getMachineBoard() {
        return machineBoard;
    }

    /**
     * Ensures the match is still in progress.
     *
     * @throws IllegalStateException if the match has already finished
     */
    private void ensureInProgress() {
        if (status != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("La partida ya terminó");
        }
    }
}
