package com.example.batallanaval.domain.shot;

import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Random shot strategy: picks a cell that has not been shot yet.
 */
public class RandomShotStrategy implements ShotStrategy {

    private final Random random;

    /**
     * Creates the strategy with a random generator.
     *
     * @param random random number generator (injected to allow deterministic tests)
     */
    public RandomShotStrategy(Random random) {
        this.random = random;
    }

    /** {@inheritDoc} */
    @Override
    public Coordinate nextShot(Board target) {
        List<Coordinate> available = new ArrayList<>();
        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                Coordinate candidate = new Coordinate(row, col);
                if (!target.hasShot(candidate)) {
                    available.add(candidate);
                }
            }
        }
        if (available.isEmpty()) {
            throw new IllegalStateException("No quedan casillas por disparar");
        }
        return available.get(random.nextInt(available.size()));
    }
}
