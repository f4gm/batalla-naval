package com.example.batallanaval.domain.shot;

/**
 * Result of a shot fired at a board cell.
 */
public enum ShotResult {

    /** There was no ship on the target cell. */
    WATER,

    /** A ship was hit, but it is not sunk yet. */
    HIT,

    /** The shot sank the ship completely. */
    SUNK
}
