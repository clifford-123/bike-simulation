package com.bikesim.command;

import com.bikesim.model.Direction;
import com.bikesim.parser.CommandParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    void parse_placeCommand_returnsPlaceWithCorrectValues() {
        Optional<Command> result = parser.parse("PLACE 1,2,NORTH");

        assertTrue(result.isPresent());
        assertInstanceOf(PlaceCommand.class, result.get());
        PlaceCommand place = (PlaceCommand) result.get();
        assertEquals(1, place.getPosition().getX());
        assertEquals(2, place.getPosition().getY());
        assertEquals(Direction.NORTH, place.getDirection());
    }

    @Test
    void parse_placeCommand_allDirections() {
        for (Direction dir : Direction.values()) {
            Optional<Command> result = parser.parse("PLACE 3,4," + dir.name());
            assertTrue(result.isPresent());
            assertInstanceOf(PlaceCommand.class, result.get());
            PlaceCommand place = (PlaceCommand) result.get();
            assertEquals(dir, place.getDirection());
        }
    }

    @Test
    void parse_forwardCommand() {
        Optional<Command> result = parser.parse("FORWARD");
        assertTrue(result.isPresent());
        assertInstanceOf(ForwardCommand.class, result.get());
    }

    @Test
    void parse_turnLeftCommand() {
        Optional<Command> result = parser.parse("TURN_LEFT");
        assertTrue(result.isPresent());
        assertInstanceOf(TurnLeftCommand.class, result.get());
    }

    @Test
    void parse_turnRightCommand() {
        Optional<Command> result = parser.parse("TURN_RIGHT");
        assertTrue(result.isPresent());
        assertInstanceOf(TurnRightCommand.class, result.get());
    }

    @Test
    void parse_gpsReportCommand() {
        Optional<Command> result = parser.parse("GPS_REPORT");
        assertTrue(result.isPresent());
        assertInstanceOf(GpsReportCommand.class, result.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "INVALID", "PLACE", "PLACE 1,2", "PLACE 1,2,DIAGONAL", "PLACE a,b,NORTH", "place 1,2,NORTH"})
    void parse_invalidInput_returnsEmpty(String input) {
        Optional<Command> result = parser.parse(input);
        assertTrue(result.isEmpty(), "Expected empty for input: " + input);
    }

    @Test
    void parse_nullInput_returnsEmpty() {
        assertTrue(parser.parse(null).isEmpty());
    }
}
