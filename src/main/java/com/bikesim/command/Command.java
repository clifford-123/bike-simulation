package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public interface Command {
    void execute(Simulator simulator);
}
