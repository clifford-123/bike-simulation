package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class TurnLeftCommand implements Command {
    @Override
    public void execute(Simulator simulator) {
        simulator.turnLeft();
    }
}
