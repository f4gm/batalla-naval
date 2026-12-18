package com.example.batallanaval.domain;

import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.Ship;
import com.example.batallanaval.domain.ship.ShipType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShipTest {

    @Test
    void horizontalShip_shouldOccupyConsecutiveColumns() {
        Ship ship = Ship.create(ShipType.SUBMARINE, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertEquals(List.of(new Coordinate(0, 0), new Coordinate(0, 1), new Coordinate(0, 2)),
                ship.getCells());
    }

    @Test
    void verticalShip_shouldOccupyConsecutiveRows() {
        Ship ship = Ship.create(ShipType.SUBMARINE, new Coordinate(1, 5), Orientation.VERTICAL);

        assertEquals(List.of(new Coordinate(1, 5), new Coordinate(2, 5), new Coordinate(3, 5)),
                ship.getCells());
    }

    @Test
    void shipOutOfBoard_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> Ship.create(ShipType.CARRIER, new Coordinate(0, 8), Orientation.HORIZONTAL));
    }

    @Test
    void wrongNumberOfCells_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Ship(ShipType.DESTROYER, List.of(new Coordinate(0, 0))));
    }

    @Test
    void shipSinks_onlyWhenAllCellsAreHit() {
        Ship ship = Ship.create(ShipType.SUBMARINE, new Coordinate(0, 0), Orientation.HORIZONTAL);

        ship.registerHit(new Coordinate(0, 0));
        ship.registerHit(new Coordinate(0, 1));
        assertFalse(ship.isSunk());

        ship.registerHit(new Coordinate(0, 2));
        assertTrue(ship.isSunk());
    }

    @Test
    void repeatedHitOnSameCell_shouldNotSinkShip() {
        Ship ship = Ship.create(ShipType.DESTROYER, new Coordinate(4, 4), Orientation.VERTICAL);

        ship.registerHit(new Coordinate(4, 4));
        ship.registerHit(new Coordinate(4, 4));

        assertFalse(ship.isSunk());
    }

    @Test
    void frigate_shouldSinkWithOneHit() {
        Ship ship = Ship.create(ShipType.FRIGATE, new Coordinate(9, 9), Orientation.HORIZONTAL);

        ship.registerHit(new Coordinate(9, 9));

        assertTrue(ship.isSunk());
    }

    @Test
    void hitOutsideShip_shouldThrowException() {
        Ship ship = Ship.create(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertThrows(IllegalArgumentException.class,
                () -> ship.registerHit(new Coordinate(5, 5)));
    }
}
