package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class ForwardCommand implements Command {
    @Override
    public void execute(Simulator simulator) {
        simulator.moveForward();
    }
}
