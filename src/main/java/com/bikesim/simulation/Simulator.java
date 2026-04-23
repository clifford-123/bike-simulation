package com.bikesim.simulation;

import com.bikesim.model.Bike;
import com.bikesim.model.Direction;
import com.bikesim.model.Position;

import java.io.PrintStream;

public class Simulator {

    private final Grid grid;
    private final PrintStream output;
    private Bike bike;

    public Simulator(Grid grid, PrintStream output) {
        this.grid = grid;
        this.output = output;
        this.bike = null;
    }

    public void place(Position position, Direction direction) {
        if (grid.isValidPosition(position)) {
            this.bike = new Bike(position, direction);
        }
    }

    public void moveForward() {
        if (!isPlaced()) return;

        Bike moved = bike.forward();
        if (grid.isValidPosition(moved.getPosition())) {
            this.bike = moved;
        }
    }

    public void turnLeft() {
        if (!isPlaced()) return;
        this.bike = bike.turnLeft();
    }

    public void turnRight() {
        if (!isPlaced()) return;
        this.bike = bike.turnRight();
    }

    public void gpsReport() {
        if (!isPlaced()) return;
        output.println(bike.gpsReport());
    }

    private boolean isPlaced() {
        return bike != null;
    }
}
