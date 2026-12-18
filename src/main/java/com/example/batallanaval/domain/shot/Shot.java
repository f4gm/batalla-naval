package com.example.batallanaval.domain.shot;

import com.example.batallanaval.domain.board.Coordinate;

/**
 * A shot fired at a coordinate and its result.
 *
 * @param coordinate target coordinate
 * @param result     shot result
 */
public record Shot(Coordinate coordinate, ShotResult result) {
}