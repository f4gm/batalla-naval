package com.example.batallanaval.service;

import com.example.batallanaval.domain.Game;
import com.example.batallanaval.domain.GameStatus;
import com.example.batallanaval.domain.Turn;
import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.persistence.FileGameSaveRepository;
import com.example.batallanaval.domain.persistence.GameState;
import com.example.batallanaval.domain.persistence.PlayerStats;
import com.example.batallanaval.domain.persistence.SavedGame;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.domain.shot.RandomShotStrategy;
import com.example.batallanaval.persistence.FileObjectStore;
import com.example.batallanaval.persistence.FileTextStore;
import com.example.batallanaval.persistence.exception.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionServiceTest {

    @TempDir
    Path tempDir;

    private GameSessionService service;
    private FileGameSaveRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileGameSaveRepository(
                new FileObjectStore(),
                new FileTextStore(),
                tempDir.resolve("game_state.dat").toString(),
                tempDir.resolve("player_stats.txt").toString()
        );
        service = new GameSessionService(repository);
    }

    @Test
    void findResumableGame_whenNoSaveExists_shouldReturnEmpty() throws PersistenceException {
        Optional<SavedGame> result = service.findResumableGame();

        assertTrue(result.isEmpty());
    }

    @Test
    void findResumableGame_whenSavedGameIsInProgress_shouldReturnIt() throws PersistenceException {
        GameState state = new GameState(new Board(), new Board(), Turn.PLAYER, GameStatus.IN_PROGRESS);
        PlayerStats stats = new PlayerStats("Juan", 1);
        repository.save(state, stats);

        Optional<SavedGame> result = service.findResumableGame();

        assertTrue(result.isPresent());
        assertEquals(GameStatus.IN_PROGRESS, result.get().state().getStatus());
        assertEquals("Juan", result.get().stats().nickname());
        assertEquals(1, result.get().stats().sunkShips());
    }

    @Test
    void findResumableGame_whenSavedGameIsFinished_shouldReturnEmpty() throws PersistenceException {
        repository.save(
                new GameState(new Board(), new Board(), Turn.PLAYER, GameStatus.PLAYER_WON),
                new PlayerStats("Juan", 10)
        );

        assertTrue(service.findResumableGame().isEmpty());

        repository.save(
                new GameState(new Board(), new Board(), Turn.PLAYER, GameStatus.MACHINE_WON),
                new PlayerStats("Juan", 2)
        );

        assertTrue(service.findResumableGame().isEmpty());
    }

    @Test
    void save_shouldPersistGameStateAndPlayerStats() throws PersistenceException, InvalidPlacementException {
        Board player = new Board();
        Board machine = new Board();
        machine.placeShip(ShipType.FRIGATE, new Coordinate(0, 0), Orientation.HORIZONTAL);

        Game game = new Game(player, machine, new RandomShotStrategy(new Random(0)));
        game.playerShoot(new Coordinate(0, 0)); // hunde la fragata -> gana el jugador

        service.save(game, "Ana");

        GameState loadedState = repository.loadState();
        PlayerStats loadedStats = repository.loadPlayerStats();

        assertEquals(GameStatus.PLAYER_WON, loadedState.getStatus());
        assertEquals("Ana", loadedStats.nickname());
        assertEquals(1, loadedStats.sunkShips()); // 1 barco enemigo hundido
    }

    @Test
    void restoreGame_shouldRebuildGameFromSavedState() {
        Board player = new Board();
        Board machine = new Board();
        GameState state = new GameState(player, machine, Turn.MACHINE, GameStatus.IN_PROGRESS);

        Game restored = service.restoreGame(state, new RandomShotStrategy(new Random(0)));

        assertEquals(Turn.MACHINE, restored.getTurn());
        assertEquals(GameStatus.IN_PROGRESS, restored.getStatus());
        assertSame(player, restored.getPlayerBoard());
        assertSame(machine, restored.getMachineBoard());
    }
}