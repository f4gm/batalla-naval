package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.domain.shot.RandomShotStrategy;
import com.example.batallanaval.domain.shot.ShotResult;
import com.example.batallanaval.domain.shot.Shot;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void playerWaterShot_shouldPassTurnToMachine() throws InvalidPlacementException {
        Board machine = new Board();
        machine.placeShip(ShipType.FRIGATE, new Coordinate(9, 9), Orientation.HORIZONTAL);
        Game game = new Game(new Board(), machine, new RandomShotStrategy(new Random(1)));

        assertEquals(ShotResult.WATER, game.playerShoot(new Coordinate(0, 0)));
        assertEquals(Turn.MACHINE, game.getTurn());
    }

    @Test
    void playerHit_shouldKeepTurn() throws InvalidPlacementException {
        Board machine = new Board();
        machine.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);
        Game game = new Game(new Board(), machine, new RandomShotStrategy(new Random(1)));

        assertEquals(ShotResult.HIT, game.playerShoot(new Coordinate(0, 0)));
        assertEquals(Turn.PLAYER, game.getTurn());
    }

    @Test
    void playerShootOutOfTurn_shouldThrowIllegalStateException() throws InvalidPlacementException {
        Board machine = new Board();
        machine.placeShip(ShipType.FRIGATE, new Coordinate(9, 9), Orientation.HORIZONTAL);
        Game game = new Game(new Board(), machine, new RandomShotStrategy(new Random(1)));
        game.playerShoot(new Coordinate(0, 0));

        assertThrows(IllegalStateException.class, () -> game.playerShoot(new Coordinate(1, 1)));
    }

    @Test
    void playerSinksAllShips_shouldWinAndBlockFurtherShots() throws InvalidPlacementException {
        Board machine = new Board();
        machine.placeShip(ShipType.FRIGATE, new Coordinate(0, 0), Orientation.HORIZONTAL);
        Game game = new Game(new Board(), machine, new RandomShotStrategy(new Random(1)));

        assertEquals(ShotResult.SUNK, game.playerShoot(new Coordinate(0, 0)));
        assertEquals(GameStatus.PLAYER_WON, game.getStatus());
        assertThrows(IllegalStateException.class, () -> game.playerShoot(new Coordinate(1, 1)));
    }

    @Test
    void machineTurn_shouldEndOnWater() throws InvalidPlacementException {
        Board player = new Board();
        player.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);
        player.placeShip(ShipType.FRIGATE, new Coordinate(9, 9), Orientation.HORIZONTAL);
        Iterator<Coordinate> shots = List.of(new Coordinate(0, 0), new Coordinate(5, 5)).iterator();
        Game game = new Game(player, new Board(), target -> shots.next());
        game.playerShoot(new Coordinate(0, 0));

        assertEquals(Turn.MACHINE, game.getTurn());
        List<Shot> results = game.playMachineTurn();

        assertEquals(List.of(
                new Shot(new Coordinate(0, 0), ShotResult.HIT),
                new Shot(new Coordinate(5, 5), ShotResult.WATER)
        ), results);
        assertEquals(Turn.PLAYER, game.getTurn());
        assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
    }


    @Test
    void machineSinksAllShips_shouldWin() throws InvalidPlacementException {
        Board player = new Board();
        player.placeShip(ShipType.FRIGATE, new Coordinate(0, 0), Orientation.HORIZONTAL);
        Board machine = new Board();
        machine.placeShip(ShipType.FRIGATE, new Coordinate(9, 9), Orientation.HORIZONTAL);
        Game game = new Game(player, machine, target -> new Coordinate(0, 0));
        game.playerShoot(new Coordinate(0, 0));

        assertEquals(List.of(new Shot(new Coordinate(0, 0), ShotResult.SUNK)), game.playMachineTurn());
        assertEquals(GameStatus.MACHINE_WON, game.getStatus());
    }

    @Test
    void machineTurnOutOfTurn_shouldThrowIllegalStateException() {
        Game game = new Game(new Board(), new Board(), new RandomShotStrategy(new Random(1)));

        assertThrows(IllegalStateException.class, game::playMachineTurn);
    }
}
