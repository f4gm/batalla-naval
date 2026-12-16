package com.example.batallanaval.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Elige al azar una casilla en la que aún no se ha disparado.
 */
public class RandomShotStrategy implements ShotStrategy {

    private final Random random;

    /**
     * @param random generador de números aleatorios (se recibe para poder repetir resultados en pruebas)
     */
    public RandomShotStrategy(Random random) {
        this.random = random;
    }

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
