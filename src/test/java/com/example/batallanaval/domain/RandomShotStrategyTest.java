package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.shot.RandomShotStrategy;
import com.example.batallanaval.domain.shot.ShotStrategy;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomShotStrategyTest {

    @Test
    void nextShot_shouldReturnCellNotShotYet() {
        Board board = new Board();
        board.receiveShot(new Coordinate(0, 0));
        ShotStrategy strategy = new RandomShotStrategy(new Random(1));

        Coordinate shot = strategy.nextShot(board);

        assertFalse(board.hasShot(shot));
    }

    @Test
    void fullBoardOfShots_shouldNeverRepeatACell() {
        Board board = new Board();
        ShotStrategy strategy = new RandomShotStrategy(new Random(7));
        Set<Coordinate> shotCells = new HashSet<>();

        for (int i = 0; i < Coordinate.BOARD_SIZE * Coordinate.BOARD_SIZE; i++) {
            Coordinate shot = strategy.nextShot(board);
            board.receiveShot(shot);
            assertTrue(shotCells.add(shot), "Se repitió la casilla " + shot);
        }

        assertEquals(100, shotCells.size());
    }

    @Test
    void noCellsLeft_shouldThrowIllegalStateException() {
        Board board = new Board();
        ShotStrategy strategy = new RandomShotStrategy(new Random(7));
        for (int i = 0; i < Coordinate.BOARD_SIZE * Coordinate.BOARD_SIZE; i++) {
            board.receiveShot(strategy.nextShot(board));
        }

        assertThrows(IllegalStateException.class, () -> strategy.nextShot(board));
    }
}
