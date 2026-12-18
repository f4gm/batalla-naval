package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.exception.InvalidShotException;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.domain.shot.ShotResult;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void placedShip_shouldOccupyItsCells() throws InvalidPlacementException {
        Board board = new Board();

        board.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertTrue(board.getShipAt(new Coordinate(0, 1)).isPresent());
        assertTrue(board.getShipAt(new Coordinate(5, 5)).isEmpty());
    }

    @Test
    void overlappingShip_shouldThrowInvalidPlacementException() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.FRIGATE, new Coordinate(0, 1), Orientation.VERTICAL));
    }

    @Test
    void shipOutOfBoard_shouldThrowInvalidPlacementException() {
        Board board = new Board();

        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.CARRIER, new Coordinate(0, 8), Orientation.HORIZONTAL));
    }

    @Test
    void shotInWater_shouldReturnWater() {
        Board board = new Board();

        assertEquals(ShotResult.WATER, board.receiveShot(new Coordinate(9, 9)));
        assertTrue(board.hasShot(new Coordinate(9, 9)));
    }

    @Test
    void shotOnMultiCellShip_shouldReturnHit() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertEquals(ShotResult.HIT, board.receiveShot(new Coordinate(0, 0)));
    }

    @Test
    void lastShotOnShip_shouldReturnSunk() throws InvalidPlacementException {
        Board board = new Board();
        board.placeShip(ShipType.FRIGATE, new Coordinate(3, 3), Orientation.HORIZONTAL);

        assertEquals(ShotResult.SUNK, board.receiveShot(new Coordinate(3, 3)));
    }

    @Test
    void repeatedShot_shouldThrowInvalidShotException() {
        Board board = new Board();
        board.receiveShot(new Coordinate(0, 0));

        assertThrows(InvalidShotException.class, () -> board.receiveShot(new Coordinate(0, 0)));
    }

    @Test
    void allShipsSunk_shouldBeTrueOnlyAfterLastShip() throws InvalidPlacementException {
        Board board = new Board();
        assertFalse(board.allShipsSunk());

        board.placeShip(ShipType.FRIGATE, new Coordinate(3, 3), Orientation.HORIZONTAL);
        assertFalse(board.allShipsSunk());

        board.receiveShot(new Coordinate(3, 3));
        assertTrue(board.allShipsSunk());
    }

    @Test
    void emptyBoard_shouldNotBeAllSunk() {
        assertFalse(new Board().allShipsSunk());
    }

    @Test
    void randomPlacement_shouldPlaceTenShipsAndTwentyCellsWithoutOverlap() {
        Board board = new Board();

        board.placeRandomly(new Random(42));

        assertEquals(10, board.getShips().size());
        long occupied = 0;
        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                if (board.getShipAt(new Coordinate(row, col)).isPresent()) {
                    occupied++;
                }
            }
        }
        assertEquals(20, occupied);
    }
}
