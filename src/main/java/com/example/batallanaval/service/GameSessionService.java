package com.example.batallanaval.service;

import com.example.batallanaval.domain.Game;
import com.example.batallanaval.domain.GameStatus;
import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.persistence.GameSaveRepository;
import com.example.batallanaval.domain.persistence.GameState;
import com.example.batallanaval.domain.persistence.PlayerStats;
import com.example.batallanaval.domain.persistence.SavedGame;
import com.example.batallanaval.domain.ship.Ship;
import com.example.batallanaval.domain.shot.ShotStrategy;
import com.example.batallanaval.persistence.exception.PersistenceException;

import java.util.Optional;

/**
 * Application service for starting, resuming, and saving a match.
 */
public class GameSessionService {

    private final GameSaveRepository repository;

    public GameSessionService(GameSaveRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Returns the saved game only when it exists and is still in progress.
     */
    public Optional<SavedGame> findResumableGame() throws PersistenceException {
        if (!repository.hasSavedGame()) {
            return Optional.empty();
        }
        GameState state = repository.loadState();
        if (state.getStatus() != GameStatus.IN_PROGRESS) {
            return Optional.empty(); // HU-6: finished game must not be resumed
        }
        PlayerStats stats = repository.loadPlayerStats();
        return Optional.of(new SavedGame(state, stats));
    }

    /**
     * Saves the current match after a move (HU-5).
     */
    public void save(Game game, String nickname) throws PersistenceException {
        if (game == null) {
            throw new IllegalArgumentException("game must not be null");
        }
        GameState state = new GameState(
                game.getPlayerBoard(),
                game.getMachineBoard(),
                game.getTurn(),
                game.getStatus()
        );
        int sunkShips = countSunkShips(game.getMachineBoard()); // enemy ships sunk by player
        repository.save(state, new PlayerStats(nickname, sunkShips));
    }

    /**
     * Restores a Game from a saved snapshot using a new machine strategy.
     */
    public Game restoreGame(GameState state, ShotStrategy strategy) {
        if (state == null || strategy == null) {
            throw new IllegalArgumentException("state and strategy must not be null");
        }
        return new Game(
                state.getPlayerBoard(),
                state.getMachineBoard(),
                strategy,
                state.getTurn(),
                state.getStatus()
        );
    }

    /**
     * Deletes the saved game (e.g. when starting a new one).
     */
    public void deleteSave() throws PersistenceException {
        repository.delete();
    }

    private int countSunkShips(Board board) {
        return (int) board.getShips().stream()
                .filter(Ship::isSunk)
                .count();
    }
}