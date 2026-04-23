package com.bikesim.simulation;

import com.bikesim.model.Direction;
import com.bikesim.model.Position;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class SimulatorTest {

    private Simulator createSimulator(ByteArrayOutputStream out) {
        return new Simulator(new BoundedGrid(7, 7), new PrintStream(out));
    }

    @Test
    void place_validPosition_bikePlaced() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(1, 2), Direction.NORTH);
        sim.gpsReport();

        assertEquals("(1, 2), NORTH", out.toString().trim());
    }

    @Test
    void place_invalidPosition_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(7, 7), Direction.NORTH);
        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void moveForward_movesInFacingDirection() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 5), Direction.NORTH);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(0, 6), NORTH", out.toString().trim());
    }

    @Test
    void moveForward_atBoundary_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 6), Direction.NORTH);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(0, 6), NORTH", out.toString().trim());
    }

    @Test
    void moveForward_beforePlace_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.moveForward();
        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void turnLeft_changesDirection() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 0), Direction.NORTH);
        sim.turnLeft();
        sim.gpsReport();

        assertEquals("(0, 0), WEST", out.toString().trim());
    }

    @Test
    void turnRight_changesDirection() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 0), Direction.NORTH);
        sim.turnRight();
        sim.gpsReport();

        assertEquals("(0, 0), EAST", out.toString().trim());
    }

    @Test
    void turnLeft_beforePlace_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.turnLeft();
        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void place_canBeReissued() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 0), Direction.NORTH);
        sim.place(new Position(3, 3), Direction.SOUTH);
        sim.gpsReport();

        assertEquals("(3, 3), SOUTH", out.toString().trim());
    }

    @Test
    void validMovement_afterBoundaryCollision_stillWorks() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 6), Direction.NORTH);
        sim.moveForward();
        sim.turnRight();
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(1, 6), EAST", out.toString().trim());
    }

    @Test
    void moveForward_atSouthBoundary_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 0), Direction.SOUTH);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(0, 0), SOUTH", out.toString().trim());
    }

    @Test
    void moveForward_atEastBoundary_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(6, 3), Direction.EAST);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(6, 3), EAST", out.toString().trim());
    }

    @Test
    void moveForward_atWestBoundary_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 3), Direction.WEST);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(0, 3), WEST", out.toString().trim());
    }

    @Test
    void turnRight_beforePlace_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.turnRight();
        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void gpsReport_beforePlace_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void place_negativeCoordinates_ignored() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(-1, 3), Direction.NORTH);
        sim.gpsReport();

        assertEquals("", out.toString().trim());
    }

    @Test
    void place_afterMovement_resetsPosition() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(1, 1), Direction.NORTH);
        sim.moveForward();
        sim.moveForward();
        sim.place(new Position(5, 5), Direction.WEST);
        sim.gpsReport();

        assertEquals("(5, 5), WEST", out.toString().trim());
    }

    @Test
    void specExample1() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 5), Direction.NORTH);
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(0, 6), NORTH", out.toString().trim());
    }

    @Test
    void specExample2() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(0, 0), Direction.NORTH);
        sim.turnLeft();
        sim.gpsReport();

        assertEquals("(0, 0), WEST", out.toString().trim());
    }

    @Test
    void specExample3() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Simulator sim = createSimulator(out);

        sim.place(new Position(1, 2), Direction.EAST);
        sim.moveForward();
        sim.moveForward();
        sim.turnLeft();
        sim.moveForward();
        sim.gpsReport();

        assertEquals("(3, 3), NORTH", out.toString().trim());
    }
}
