package com.example.batallanaval.domain.persistence;

import com.example.batallanaval.persistence.ObjectStore;
import com.example.batallanaval.persistence.TextFileStore;
import com.example.batallanaval.persistence.exception.PersistenceException;

/**
 * File-based implementation of {@link GameSaveRepository}.
 * <p>
 * Stores the game state as a serialized file and the player stats as a plain
 * text file. Default paths are used unless custom paths are provided.
 * </p>
 */
public class FileGameSaveRepository implements GameSaveRepository {

    private static final String DEFAULT_STATE_PATH = "data/game_state.dat";
    private static final String DEFAULT_STATS_PATH = "data/player_stats.txt";
    private static final String NICKNAME_KEY = "nickname";
    private static final String SUNK_SHIPS_KEY = "sunkShips";

    private final ObjectStore objectStore;
    private final TextFileStore textFileStore;
    private final String statePath;
    private final String statsPath;

    /**
     * Creates a repository using the default save locations.
     *
     * @param objectStore   store used for serialized game state
     * @param textFileStore store used for plain-text player stats
     */
    public FileGameSaveRepository(ObjectStore objectStore, TextFileStore textFileStore) {
        this(objectStore, textFileStore, DEFAULT_STATE_PATH, DEFAULT_STATS_PATH);
    }

    /**
     * Creates a repository using custom save locations.
     *
     * @param objectStore   store used for serialized game state
     * @param textFileStore store used for plain-text player stats
     * @param statePath     path to the serialized game state file
     * @param statsPath     path to the plain-text player stats file
     * @throws IllegalArgumentException if any argument is null or any path is blank
     */
    public FileGameSaveRepository(
            ObjectStore objectStore,
            TextFileStore textFileStore,
            String statePath,
            String statsPath
    ) {
        if (objectStore == null || textFileStore == null) {
            throw new IllegalArgumentException("stores must not be null");
        }
        validatePath(statePath, "statePath");
        validatePath(statsPath, "statsPath");
        this.objectStore = objectStore;
        this.textFileStore = textFileStore;
        this.statePath = statePath;
        this.statsPath = statsPath;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code state} or {@code playerStats} is null
     */
    @Override
    public void save(GameState state, PlayerStats playerStats) throws PersistenceException {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        if (playerStats == null) {
            throw new IllegalArgumentException("playerStats must not be null");
        }
        objectStore.save(statePath, state);               // serializable (tableros/estado)
        textFileStore.save(statsPath, format(playerStats)); // plano (nickname + hundidos)
    }

    /** {@inheritDoc} */
    @Override
    public GameState loadState() throws PersistenceException {
        return objectStore.load(statePath, GameState.class);
    }

    /** {@inheritDoc} */
    @Override
    public PlayerStats loadPlayerStats() throws PersistenceException {
        return parse(textFileStore.read(statsPath));
    }

    /** {@inheritDoc} */
    @Override
    public boolean hasSavedGame() {
        return objectStore.exists(statePath) && textFileStore.exists(statsPath);
    }

    /** {@inheritDoc} */
    @Override
    public void delete() throws PersistenceException {
        // intenta borrar ambos; no ocultamos el primer error real
        PersistenceException first = null;
        try {
            objectStore.delete(statePath);
        } catch (PersistenceException e) {
            first = e;
        }
        try {
            textFileStore.delete(statsPath);
        } catch (PersistenceException e) {
            if (first != null) {
                first.addSuppressed(e);
                throw first;
            }
            throw e;
        }
        if (first != null) {
            throw first;
        }
    }

    /**
     * Formats player stats as plain text key-value lines.
     *
     * @param stats player stats to format
     * @return formatted text content
     */
    private String format(PlayerStats stats) {
        return NICKNAME_KEY + "=" + stats.nickname() + System.lineSeparator()
                + SUNK_SHIPS_KEY + "=" + stats.sunkShips() + System.lineSeparator();
    }

    /**
     * Parses player stats from plain text key-value lines.
     *
     * @param content plain text content to parse
     * @return parsed player stats
     * @throws PersistenceException if the content is missing required fields or has an invalid format
     */
    private PlayerStats parse(String content) throws PersistenceException {
        String nickname = null;
        Integer sunkShips = null;

        String[] lines = content.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("=", 2);
            if (parts.length != 2) {
                throw new PersistenceException("Invalid player stats line: " + trimmed);
            }
            String key = parts[0].trim();
            String value = parts[1].trim();

            if (NICKNAME_KEY.equals(key)) {
                nickname = value;
            } else if (SUNK_SHIPS_KEY.equals(key)) {
                try {
                    sunkShips = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new PersistenceException("Invalid sunkShips value: " + value, e);
                }
            }
        }

        if (nickname == null || nickname.trim().isEmpty() || sunkShips == null) {
            throw new PersistenceException("Missing nickname or sunkShips in saved stats");
        }
        if (sunkShips < 0) {
            throw new PersistenceException("sunkShips must not be negative: " + sunkShips);
        }
        return new PlayerStats(nickname, sunkShips);
    }

    /**
     * Validates that a path argument is not null or blank.
     *
     * @param path path value to validate
     * @param name argument name used in the error message
     * @throws IllegalArgumentException if the path is null or blank
     */
    private void validatePath(String path, String name) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be null or empty");
        }
    }
}