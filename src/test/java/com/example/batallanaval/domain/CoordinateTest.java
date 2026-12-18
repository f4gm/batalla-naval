package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Coordinate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinateTest {

    @Test
    void validCoordinate_shouldBeCreated() {
        Coordinate c = new Coordinate(0, 9);

        assertEquals(0, c.row());
        assertEquals(9, c.col());
    }

    @Test
    void coordinatesWithSameValues_shouldBeEqual() {
        assertEquals(new Coordinate(2, 3), new Coordinate(2, 3));
    }

    @Test
    void rowOutOfBoard_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(10, 0));
    }

    @Test
    void negativeColumn_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(0, -1));
    }
}
