package com.example.batallanaval.domain.persistence;

/**
 * Bundles a saved game state with its player stats.
 */
public record SavedGame(GameState state, PlayerStats stats) {
    public SavedGame {
        if (state == null || stats == null) {
            throw new IllegalArgumentException("state and stats must not be null");
        }
    }
}