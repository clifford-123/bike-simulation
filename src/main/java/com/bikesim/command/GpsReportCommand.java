package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class GpsReportCommand implements Command {
    @Override
    public void execute(Simulator simulator) {
        simulator.gpsReport();
    }
}
