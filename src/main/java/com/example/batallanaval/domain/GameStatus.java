package com.example.batallanaval.domain;

/**
 * Overall match status. A finished match does not return to in-progress.
 */
public enum GameStatus {

    /** The match is still in progress. */
    IN_PROGRESS,

    /** The player sank the entire machine fleet. */
    PLAYER_WON,

    /** The machine sank the entire player fleet. */
    MACHINE_WON
}
