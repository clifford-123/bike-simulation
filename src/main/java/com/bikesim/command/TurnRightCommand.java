package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class TurnRightCommand implements Command {
    @Override
    public void execute(Simulator simulator) {
        simulator.turnRight();
    }
}
