package com.example.batallanaval.domain.persistence;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.GameStatus;
import com.example.batallanaval.domain.Turn;

import java.io.Serializable;

/**
 * Serializable snapshot of a match, used to resume the game later.
 * <p>
 * It contains the data needed to restore the game state: both boards, the
 * current turn, and the match status.
 * </p>
 */
public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Board playerBoard;
    private final Board machineBoard;
    private final Turn turn;
    private final GameStatus status;

    /**
     * Creates a snapshot of the current match state.
     *
     * @param playerBoard  player's board
     * @param machineBoard machine's board
     * @param turn         current turn
     * @param status       current match status
     */
    public GameState(Board playerBoard, Board machineBoard, Turn turn, GameStatus status) {
        this.playerBoard = playerBoard;
        this.machineBoard = machineBoard;
        this.turn = turn;
        this.status = status;
    }

    /** @return the player's board */
    public Board getPlayerBoard() {
        return playerBoard;
    }

    /** @return the machine's board */
    public Board getMachineBoard() {
        return machineBoard;
    }

    /** @return the current turn */
    public Turn getTurn() {
        return turn;
    }

    /** @return the current match status */
    public GameStatus getStatus() {
        return status;
    }
}