package com.example.batallanaval.domain.persistence;

/**
 * Player data stored in a plain text file, as required by HU-5.
 *
 * @param nickname  player nickname
 * @param sunkShips number of enemy ships sunk by the player
 */
public record PlayerStats(String nickname, int sunkShips) {
    /**
     * Validates the player stats.
     *
     * @param nickname  player nickname
     * @param sunkShips number of enemy ships sunk by the player
     * @throws IllegalArgumentException if {@code nickname} is null/blank or {@code sunkShips} is negative
     */
    public PlayerStats {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("nickname must not be null or empty");
        }
        if (sunkShips < 0) {
            throw new IllegalArgumentException("sunkShips must not be negative");
        }
    }
}