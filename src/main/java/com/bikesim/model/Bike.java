package com.bikesim.model;

import java.util.Objects;

public final class Bike {

    private final Position position;
    private final Direction direction;

    public Bike(Position position, Direction direction) {
        this.position = Objects.requireNonNull(position, "position must not be null");
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public Bike forward() {
        Position newPosition = position.move(direction.getDeltaX(), direction.getDeltaY());
        return new Bike(newPosition, direction);
    }

    public Bike turnLeft() {
        return new Bike(position, direction.turnLeft());
    }

    public Bike turnRight() {
        return new Bike(position, direction.turnRight());
    }

    public String gpsReport() {
        return "%s, %s".formatted(position, direction);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bike other)) return false;
        return position.equals(other.position) && direction == other.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(position, direction);
    }

    @Override
    public String toString() {
        return "Bike{position=%s, direction=%s}".formatted(position, direction);
    }
}
