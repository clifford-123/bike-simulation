package com.bikesim.command;

import com.bikesim.model.Direction;
import com.bikesim.model.Position;
import com.bikesim.simulation.Simulator;

public class PlaceCommand implements Command {

    private final Position position;
    private final Direction direction;

    public PlaceCommand(int x, int y, Direction direction) {
        this.position = new Position(x, y);
        this.direction = direction;
    }

    @Override
    public void execute(Simulator simulator) {
        simulator.place(position, direction);
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }
}
