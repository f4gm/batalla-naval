package com.example.batallanaval.domain;

import com.example.batallanaval.domain.ship.ShipType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipTypeTest {

    @Test
    void sizes_shouldMatchRules() {
        assertEquals(4, ShipType.CARRIER.getSize());
        assertEquals(3, ShipType.SUBMARINE.getSize());
        assertEquals(2, ShipType.DESTROYER.getSize());
        assertEquals(1, ShipType.FRIGATE.getSize());
    }
}
