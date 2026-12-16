package com.example.batallanaval.domain;

/**
 * Contrato para elegir la casilla de disparo de la máquina.
 * Cada implementación define una forma distinta de elegir (aleatoria, inteligente, etc.).
 */
public interface ShotStrategy {

    /**
     * @param target tablero contra el que se dispara
     * @return una casilla en la que aún no se ha disparado
     * @throws IllegalStateException si ya se disparó en todas las casillas
     */
    Coordinate nextShot(Board target);
}
