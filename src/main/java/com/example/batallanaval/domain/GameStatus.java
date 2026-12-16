package com.example.batallanaval.domain;

/**
 * Estado general de la partida. Una partida terminada no vuelve a estar en curso.
 */
public enum GameStatus {

    /** La partida sigue en curso. */
    IN_PROGRESS,

    /** El jugador hundió toda la flota de la máquina. */
    PLAYER_WON,

    /** La máquina hundió toda la flota del jugador. */
    MACHINE_WON
}
