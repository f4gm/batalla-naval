package com.example.batallanaval.domain.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;

/**
 * Abstraction for saving and loading a Battleship match.
 * <p>
 * Implementations coordinate the serialized game state and the plain-text
 * player stats required by HU-5/HU-6.
 * </p>
 */
public interface GameSaveRepository {

    /**
     * Saves the current game state and player stats.
     *
     * @param state       serializable snapshot of the match
     * @param playerStats player data to store in plain text
     * @throws PersistenceException if the state or stats cannot be saved
     */
    void save(GameState state, PlayerStats playerStats) throws PersistenceException;

    /**
     * Loads the previously saved game state.
     *
     * @return restored game state
     * @throws PersistenceException if the state cannot be found, read, or deserialized
     */
    GameState loadState() throws PersistenceException;

    /**
     * Loads the previously saved player stats.
     *
     * @return restored player stats
     * @throws PersistenceException if the stats cannot be found, read, or parsed
     */
    PlayerStats loadPlayerStats() throws PersistenceException;

    /**
     * Checks whether a complete saved game exists.
     *
     * @return {@code true} if both state and player stats files exist; {@code false} otherwise
     */
    boolean hasSavedGame();

    /**
     * Deletes the saved game state and player stats.
     *
     * @throws PersistenceException if one or both files cannot be deleted
     */
    void delete() throws PersistenceException;
}