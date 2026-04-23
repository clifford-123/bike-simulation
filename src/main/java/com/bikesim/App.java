package com.bikesim;

import com.bikesim.command.Command;
import com.bikesim.io.FileInputReader;
import com.bikesim.io.InputReader;
import com.bikesim.io.StdinInputReader;
import com.bikesim.parser.CommandParser;
import com.bikesim.simulation.BoundedGrid;
import com.bikesim.simulation.Simulator;

import java.util.Optional;
import java.util.stream.Stream;

public class App {

    private static final int GRID_SIZE = 7;

    public static void main(String[] args) {
        InputReader inputReader = createInputReader(args);
        CommandParser parser = new CommandParser();
        Simulator simulator = new Simulator(new BoundedGrid(GRID_SIZE, GRID_SIZE), System.out);

        try (Stream<String> lines = inputReader.readLines()) {
            lines.forEach(line -> {
                Optional<Command> command = parser.parse(line);
                command.ifPresent(cmd -> cmd.execute(simulator));
            });
        }
    }

    private static InputReader createInputReader(String[] args) {
        if (args.length > 0) {
            return new FileInputReader(args[0]);
        }
        return new StdinInputReader();
    }
}
