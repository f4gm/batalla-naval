package com.example.batallanaval.domain.shot;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;

/**
 * Strategy contract for choosing the machine's next shot.
 * <p>Each implementation defines a different selection policy (random, smart, etc.).</p>
 */
public interface ShotStrategy {

    /**
     * Selects the next target coordinate.
     *
     * @param target board that will receive the shot
     * @return a coordinate that has not been shot yet
     * @throws IllegalStateException if there are no available cells left
     */
    Coordinate nextShot(Board target);
}
