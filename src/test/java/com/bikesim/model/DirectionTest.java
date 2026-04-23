package com.bikesim.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @ParameterizedTest
    @CsvSource({
        "NORTH, WEST",
        "WEST, SOUTH",
        "SOUTH, EAST",
        "EAST, NORTH"
    })
    void turnLeft_rotatesCounterClockwise(Direction input, Direction expected) {
        assertEquals(expected, input.turnLeft());
    }

    @ParameterizedTest
    @CsvSource({
        "NORTH, EAST",
        "EAST, SOUTH",
        "SOUTH, WEST",
        "WEST, NORTH"
    })
    void turnRight_rotatesClockwise(Direction input, Direction expected) {
        assertEquals(expected, input.turnRight());
    }

    @ParameterizedTest
    @CsvSource({
        "NORTH, 0, 1",
        "SOUTH, 0, -1",
        "EAST, 1, 0",
        "WEST, -1, 0"
    })
    void deltaX_and_deltaY_returnCorrectOffsets(Direction dir, int expectedDx, int expectedDy) {
        assertEquals(expectedDx, dir.getDeltaX());
        assertEquals(expectedDy, dir.getDeltaY());
    }
}
