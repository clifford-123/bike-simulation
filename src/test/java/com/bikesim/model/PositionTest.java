package com.bikesim.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void move_returnsNewPositionWithOffsetApplied() {
        Position start = new Position(2, 3);
        Position moved = start.move(1, 0);

        assertEquals(3, moved.getX());
        assertEquals(3, moved.getY());
    }

    @Test
    void move_doesNotMutateOriginal() {
        Position start = new Position(2, 3);
        start.move(1, 0);

        assertEquals(2, start.getX());
        assertEquals(3, start.getY());
    }

    @Test
    void move_handlesNegativeOffsets() {
        Position start = new Position(4, 5);
        Position moved = start.move(-1, -1);

        assertEquals(3, moved.getX());
        assertEquals(4, moved.getY());
    }

    @Test
    void equals_sameCoordinates_returnsTrue() {
        Position a = new Position(3, 4);
        Position b = new Position(3, 4);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentCoordinates_returnsFalse() {
        Position a = new Position(0, 0);
        Position b = new Position(1, 0);

        assertNotEquals(a, b);
    }

    @Test
    void toString_returnsReadableFormat() {
        Position pos = new Position(5, 6);
        assertEquals("(5, 6)", pos.toString());
    }
}
