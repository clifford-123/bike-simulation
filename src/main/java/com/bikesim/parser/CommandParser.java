package com.bikesim.parser;

import com.bikesim.command.*;
import com.bikesim.model.Direction;

import java.util.Optional;

public class CommandParser {

    public Optional<Command> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        String trimmed = line.trim();

        return switch (trimmed) {
            case "FORWARD" -> Optional.of(new ForwardCommand());
            case "TURN_LEFT" -> Optional.of(new TurnLeftCommand());
            case "TURN_RIGHT" -> Optional.of(new TurnRightCommand());
            case "GPS_REPORT" -> Optional.of(new GpsReportCommand());
            default -> parsePlaceCommand(trimmed);
        };
    }

    private Optional<Command> parsePlaceCommand(String line) {
        if (!line.startsWith("PLACE ")) {
            return Optional.empty();
        }

        String args = line.substring(6);
        String[] parts = args.split(",");
        if (parts.length != 3) {
            return Optional.empty();
        }

        try {
            int x = Integer.parseInt(parts[0].trim());
            int y = Integer.parseInt(parts[1].trim());
            Direction direction = Direction.valueOf(parts[2].trim());
            return Optional.of(new PlaceCommand(x, y, direction));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
