package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.persistence.FileObjectStore;
import com.example.batallanaval.persistence.FileTextStore;
import com.example.batallanaval.persistence.exception.PersistenceException;
import com.example.batallanaval.domain.persistence.FileGameSaveRepository;
import com.example.batallanaval.domain.persistence.GameState;
import com.example.batallanaval.domain.persistence.PlayerStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileGameSaveRepositoryTest {

    @TempDir
    Path tempDir;

    private FileGameSaveRepository repository;
    private String statePath;
    private String statsPath;

    @BeforeEach
    void setUp() {
        statePath = tempDir.resolve("game_state.dat").toString();
        statsPath = tempDir.resolve("player_stats.txt").toString();
        repository = new FileGameSaveRepository(
                new FileObjectStore(),
                new FileTextStore(),
                statePath,
                statsPath
        );
    }

    @Test
    void saveAndLoad_shouldRestoreStateAndPlayerStats() throws PersistenceException, InvalidPlacementException {
        Board player = new Board();
        Board machine = new Board();
        player.placeShip(ShipType.FRIGATE, new Coordinate(0, 0), Orientation.HORIZONTAL);
        machine.placeShip(ShipType.FRIGATE, new Coordinate(1, 1), Orientation.HORIZONTAL);

        // simulamos una jugada: el jugador dispara y falla
        machine.receiveShot(new Coordinate(5, 5));

        GameState state = new GameState(player, machine, Turn.MACHINE, GameStatus.IN_PROGRESS);
        PlayerStats stats = new PlayerStats("Juan", 0);

        repository.save(state, stats);

        GameState loadedState = repository.loadState();
        PlayerStats loadedStats = repository.loadPlayerStats();

        assertEquals(Turn.MACHINE, loadedState.getTurn());
        assertEquals(GameStatus.IN_PROGRESS, loadedState.getStatus());
        assertTrue(loadedState.getMachineBoard().hasShot(new Coordinate(5, 5))); // disparo guardado
        assertTrue(loadedState.getPlayerBoard().getShipAt(new Coordinate(0, 0)).isPresent()); // barco guardado

        assertEquals("Juan", loadedStats.nickname());
        assertEquals(0, loadedStats.sunkShips());
    }

    @Test
    void hasSavedGame_shouldReflectSaveAndDelete() throws PersistenceException {
        assertFalse(repository.hasSavedGame());

        repository.save(sampleState(), new PlayerStats("Ana", 2));
        assertTrue(repository.hasSavedGame());

        repository.delete();
        assertFalse(repository.hasSavedGame());
    }

    @Test
    void loadState_whenNoSaveExists_shouldThrowPersistenceException() {
        assertThrows(PersistenceException.class, () -> repository.loadState());
    }

    @Test
    void loadPlayerStats_whenContentIsCorrupted_shouldThrowPersistenceException() throws PersistenceException {
        // escribimos basura en el archivo plano para simular corrupción
        new FileTextStore().save(statsPath, "esto no es un formato valido");

        assertThrows(PersistenceException.class, () -> repository.loadPlayerStats());
    }

    private GameState sampleState() {
        Board player = new Board();
        Board machine = new Board();
        return new GameState(player, machine, Turn.PLAYER, GameStatus.IN_PROGRESS);
    }
}