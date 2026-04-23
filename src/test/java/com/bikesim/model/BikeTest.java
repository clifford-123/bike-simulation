package com.bikesim.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BikeTest {

    @Test
    void forward_movesInFacingDirection() {
        Bike bike = new Bike(new Position(1, 2), Direction.NORTH);
        Bike moved = bike.forward();

        assertEquals(new Position(1, 3), moved.getPosition());
        assertEquals(Direction.NORTH, moved.getDirection());
    }

    @Test
    void forward_facingEast_movesRight() {
        Bike bike = new Bike(new Position(1, 2), Direction.EAST);
        Bike moved = bike.forward();

        assertEquals(new Position(2, 2), moved.getPosition());
        assertEquals(Direction.EAST, moved.getDirection());
    }

    @Test
    void forward_doesNotMutateOriginal() {
        Bike original = new Bike(new Position(0, 0), Direction.NORTH);
        original.forward();

        assertEquals(new Position(0, 0), original.getPosition());
        assertEquals(Direction.NORTH, original.getDirection());
    }

    @Test
    void turnLeft_changesDirectionOnly() {
        Bike bike = new Bike(new Position(3, 4), Direction.NORTH);
        Bike turned = bike.turnLeft();

        assertEquals(new Position(3, 4), turned.getPosition());
        assertEquals(Direction.WEST, turned.getDirection());
    }

    @Test
    void turnRight_changesDirectionOnly() {
        Bike bike = new Bike(new Position(3, 4), Direction.NORTH);
        Bike turned = bike.turnRight();

        assertEquals(new Position(3, 4), turned.getPosition());
        assertEquals(Direction.EAST, turned.getDirection());
    }

    @Test
    void gpsReport_formatsCorrectly() {
        Bike bike = new Bike(new Position(1, 5), Direction.NORTH);
        assertEquals("(1, 5), NORTH", bike.gpsReport());
    }

    @Test
    void forward_facingSouth_movesDown() {
        Bike bike = new Bike(new Position(3, 4), Direction.SOUTH);
        Bike moved = bike.forward();

        assertEquals(new Position(3, 3), moved.getPosition());
        assertEquals(Direction.SOUTH, moved.getDirection());
    }

    @Test
    void forward_facingWest_movesLeft() {
        Bike bike = new Bike(new Position(3, 4), Direction.WEST);
        Bike moved = bike.forward();

        assertEquals(new Position(2, 4), moved.getPosition());
        assertEquals(Direction.WEST, moved.getDirection());
    }

    @Test
    void turnLeft_doesNotMutateOriginal() {
        Bike original = new Bike(new Position(2, 3), Direction.EAST);
        original.turnLeft();

        assertEquals(new Position(2, 3), original.getPosition());
        assertEquals(Direction.EAST, original.getDirection());
    }

    @Test
    void turnRight_doesNotMutateOriginal() {
        Bike original = new Bike(new Position(2, 3), Direction.EAST);
        original.turnRight();

        assertEquals(new Position(2, 3), original.getPosition());
        assertEquals(Direction.EAST, original.getDirection());
    }

    @Test
    void equals_samePosAndDir_returnsTrue() {
        Bike a = new Bike(new Position(1, 2), Direction.EAST);
        Bike b = new Bike(new Position(1, 2), Direction.EAST);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentState_returnsFalse() {
        Bike a = new Bike(new Position(1, 2), Direction.EAST);
        Bike b = new Bike(new Position(1, 2), Direction.WEST);

        assertNotEquals(a, b);
    }
}
