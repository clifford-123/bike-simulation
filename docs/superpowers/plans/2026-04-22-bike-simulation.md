# Bike Simulation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a CLI application that simulates a bike driving on a 7x7 grid, accepting commands from STDIN or a file, preventing the bike from leaving the grid.

**Architecture:** Object-oriented domain model showcasing encapsulation, polymorphism, abstraction, and the Command design pattern. Immutable value objects (Position, Bike) use proper classes with private fields and `equals`/`hashCode`. Commands implement a `Command` interface with polymorphic `execute()` — no switch statements for dispatch. A `Grid` interface enables dependency inversion. An `InputReader` interface with File and Stdin implementations demonstrates the Strategy pattern.

**OOP Patterns Demonstrated:**
- **Command Pattern** — polymorphic `execute()` on each command, no type-switching in Simulator
- **Strategy Pattern** — `InputReader` interface with File/Stdin implementations
- **Encapsulation** — private fields, public methods, no data leakage
- **Dependency Inversion** — Simulator depends on `Grid` interface, not concrete class
- **Immutable Value Objects** — Position and Bike are proper classes (not records) with defensive design
- **Single Responsibility** — each class has one job

**Tech Stack:** Java 26 (SDK only for production), Maven, JUnit 5 + Parameterized (testing)

---

## File Structure

```
bike-simulation/
├── pom.xml
├── src/
│   ├── main/java/com/bikesim/
│   │   ├── model/
│   │   │   ├── Direction.java        — Enum: NORTH/SOUTH/EAST/WEST with rotation + delta logic
│   │   │   ├── Position.java         — Immutable class: x, y coordinates with move()
│   │   │   └── Bike.java             — Immutable class: position + direction with forward/turn/gpsReport
│   │   ├── command/
│   │   │   ├── Command.java          — Interface: execute(Simulator) — the Command pattern
│   │   │   ├── PlaceCommand.java     — Calls simulator.place()
│   │   │   ├── ForwardCommand.java   — Calls simulator.moveForward()
│   │   │   ├── TurnLeftCommand.java  — Calls simulator.turnLeft()
│   │   │   ├── TurnRightCommand.java — Calls simulator.turnRight()
│   │   │   └── GpsReportCommand.java — Calls simulator.gpsReport()
│   │   ├── parser/
│   │   │   └── CommandParser.java    — Parses a string line into Optional<Command>
│   │   ├── simulation/
│   │   │   ├── Grid.java             — Interface: isValidPosition(Position)
│   │   │   ├── BoundedGrid.java      — Implementation: validates within width x height
│   │   │   └── Simulator.java        — Command receiver: manages bike state, enforces grid
│   │   ├── io/
│   │   │   ├── InputReader.java      — Interface: readLines() returns Stream<String>
│   │   │   ├── FileInputReader.java  — Strategy: reads from a file path
│   │   │   └── StdinInputReader.java — Strategy: reads from System.in
│   │   └── App.java                  — Entry point: wires dependencies, runs simulation
│   └── test/java/com/bikesim/
│       ├── model/
│       │   ├── DirectionTest.java
│       │   ├── PositionTest.java
│       │   └── BikeTest.java
│       ├── command/
│       │   └── CommandParserTest.java
│       ├── simulation/
│       │   ├── BoundedGridTest.java
│       │   └── SimulatorTest.java
│       └── AppIntegrationTest.java
```

---

### Task 1: Maven Project Setup

**Files:**
- Create: `pom.xml`

- [ ] **Step 1: Create pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.bikesim</groupId>
    <artifactId>bike-simulation</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>26</maven.compiler.source>
        <maven.compiler.target>26</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <junit.version>5.11.4</junit.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-jar-plugin</artifactId>
                <version>3.4.2</version>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>com.bikesim.App</mainClass>
                        </manifest>
                    </archive>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create directory structure**

```bash
mkdir -p src/main/java/com/bikesim/{model,command,parser,simulation,io}
mkdir -p src/test/java/com/bikesim/{model,command,simulation}
```

- [ ] **Step 3: Verify Maven compiles**

Run: `mvn compile`
Expected: BUILD SUCCESS (with warnings about no sources, which is fine)

- [ ] **Step 4: Commit**

```bash
git add pom.xml src/
git commit -m "chore: initialize Maven project with JUnit 5"
```

---

### Task 2: Direction Enum

**Files:**
- Create: `src/main/java/com/bikesim/model/Direction.java`
- Create: `src/test/java/com/bikesim/model/DirectionTest.java`

- [ ] **Step 1: Write the failing tests**

```java
package com.bikesim.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @ParameterizedTest
    @CsvSource({
        "NORTH, WEST",
        "WEST, SOUTH",
        "SOUTH, EAST",
        "EAST, NORTH"
    })
    void turnLeft_rotatesCounterClockwise(Direction input, Direction expected) {
        assertEquals(expected, input.turnLeft());
    }

    @ParameterizedTest
    @CsvSource({
        "NORTH, EAST",
        "EAST, SOUTH",
        "SOUTH, WEST",
        "WEST, NORTH"
    })
    void turnRight_rotatesClockwise(Direction input, Direction expected) {
        assertEquals(expected, input.turnRight());
    }

    @ParameterizedTest
    @CsvSource({
        "NORTH, 0, 1",
        "SOUTH, 0, -1",
        "EAST, 1, 0",
        "WEST, -1, 0"
    })
    void deltaX_and_deltaY_returnCorrectOffsets(Direction dir, int expectedDx, int expectedDy) {
        assertEquals(expectedDx, dir.getDeltaX());
        assertEquals(expectedDy, dir.getDeltaY());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.model.DirectionTest" -q`
Expected: COMPILATION ERROR (Direction does not exist)

- [ ] **Step 3: Write Direction enum**

```java
package com.bikesim.model;

public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0);

    private final int deltaX;
    private final int deltaY;

    Direction(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public int getDeltaX() {
        return deltaX;
    }

    public int getDeltaY() {
        return deltaY;
    }

    public Direction turnLeft() {
        return switch (this) {
            case NORTH -> WEST;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
            case EAST -> NORTH;
        };
    }

    public Direction turnRight() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.model.DirectionTest" -q`
Expected: Tests run: 12, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/model/Direction.java src/test/java/com/bikesim/model/DirectionTest.java
git commit -m "feat: add Direction enum with rotation and delta logic"
```

---

### Task 3: Position Class (Immutable Value Object)

**Files:**
- Create: `src/main/java/com/bikesim/model/Position.java`
- Create: `src/test/java/com/bikesim/model/PositionTest.java`

- [ ] **Step 1: Write the failing tests**

```java
package com.bikesim.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void move_returnsNewPositionWithOffsetApplied() {
        Position start = new Position(2, 3);
        Position moved = start.move(1, 0);

        assertEquals(3, moved.getX());
        assertEquals(3, moved.getY());
    }

    @Test
    void move_doesNotMutateOriginal() {
        Position start = new Position(2, 3);
        start.move(1, 0);

        assertEquals(2, start.getX());
        assertEquals(3, start.getY());
    }

    @Test
    void move_handlesNegativeOffsets() {
        Position start = new Position(4, 5);
        Position moved = start.move(-1, -1);

        assertEquals(3, moved.getX());
        assertEquals(4, moved.getY());
    }

    @Test
    void equals_sameCoordinates_returnsTrue() {
        Position a = new Position(3, 4);
        Position b = new Position(3, 4);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentCoordinates_returnsFalse() {
        Position a = new Position(0, 0);
        Position b = new Position(1, 0);

        assertNotEquals(a, b);
    }

    @Test
    void toString_returnsReadableFormat() {
        Position pos = new Position(5, 6);
        assertEquals("(5, 6)", pos.toString());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.model.PositionTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write Position class**

```java
package com.bikesim.model;

import java.util.Objects;

public final class Position {

    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Position move(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position other)) return false;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(%d, %d)".formatted(x, y);
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.model.PositionTest" -q`
Expected: Tests run: 6, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/model/Position.java src/test/java/com/bikesim/model/PositionTest.java
git commit -m "feat: add immutable Position value object with equals/hashCode"
```

---

### Task 4: Bike Class (Immutable Value Object)

**Files:**
- Create: `src/main/java/com/bikesim/model/Bike.java`
- Create: `src/test/java/com/bikesim/model/BikeTest.java`

- [ ] **Step 1: Write the failing tests**

```java
package com.bikesim.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BikeTest {

    @Test
    void forward_movesInFacingDirection() {
        Bike bike = new Bike(new Position(1, 2), Direction.NORTH);
        Bike moved = bike.forward();

        assertEquals(new Position(1, 3), moved.getPosition());
        assertEquals(Direction.NORTH, moved.getDirection());
    }

    @Test
    void forward_facingEast_movesRight() {
        Bike bike = new Bike(new Position(1, 2), Direction.EAST);
        Bike moved = bike.forward();

        assertEquals(new Position(2, 2), moved.getPosition());
        assertEquals(Direction.EAST, moved.getDirection());
    }

    @Test
    void forward_doesNotMutateOriginal() {
        Bike original = new Bike(new Position(0, 0), Direction.NORTH);
        original.forward();

        assertEquals(new Position(0, 0), original.getPosition());
        assertEquals(Direction.NORTH, original.getDirection());
    }

    @Test
    void turnLeft_changesDirectionOnly() {
        Bike bike = new Bike(new Position(3, 4), Direction.NORTH);
        Bike turned = bike.turnLeft();

        assertEquals(new Position(3, 4), turned.getPosition());
        assertEquals(Direction.WEST, turned.getDirection());
    }

    @Test
    void turnRight_changesDirectionOnly() {
        Bike bike = new Bike(new Position(3, 4), Direction.NORTH);
        Bike turned = bike.turnRight();

        assertEquals(new Position(3, 4), turned.getPosition());
        assertEquals(Direction.EAST, turned.getDirection());
    }

    @Test
    void gpsReport_formatsCorrectly() {
        Bike bike = new Bike(new Position(1, 5), Direction.NORTH);
        assertEquals("(1, 5), NORTH", bike.gpsReport());
    }

    @Test
    void equals_samePosAndDir_returnsTrue() {
        Bike a = new Bike(new Position(1, 2), Direction.EAST);
        Bike b = new Bike(new Position(1, 2), Direction.EAST);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentState_returnsFalse() {
        Bike a = new Bike(new Position(1, 2), Direction.EAST);
        Bike b = new Bike(new Position(1, 2), Direction.WEST);

        assertNotEquals(a, b);
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.model.BikeTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write Bike class**

```java
package com.bikesim.model;

import java.util.Objects;

public final class Bike {

    private final Position position;
    private final Direction direction;

    public Bike(Position position, Direction direction) {
        this.position = Objects.requireNonNull(position, "position must not be null");
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public Bike forward() {
        Position newPosition = position.move(direction.getDeltaX(), direction.getDeltaY());
        return new Bike(newPosition, direction);
    }

    public Bike turnLeft() {
        return new Bike(position, direction.turnLeft());
    }

    public Bike turnRight() {
        return new Bike(position, direction.turnRight());
    }

    public String gpsReport() {
        return "%s, %s".formatted(position, direction);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bike other)) return false;
        return position.equals(other.position) && direction == other.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(position, direction);
    }

    @Override
    public String toString() {
        return "Bike{position=%s, direction=%s}".formatted(position, direction);
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.model.BikeTest" -q`
Expected: Tests run: 8, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/model/Bike.java src/test/java/com/bikesim/model/BikeTest.java
git commit -m "feat: add immutable Bike value object with forward, turn, and GPS report"
```

---

### Task 5: Grid Interface + BoundedGrid Implementation

**Files:**
- Create: `src/main/java/com/bikesim/simulation/Grid.java`
- Create: `src/main/java/com/bikesim/simulation/BoundedGrid.java`
- Create: `src/test/java/com/bikesim/simulation/BoundedGridTest.java`

- [ ] **Step 1: Write the failing tests**

```java
package com.bikesim.simulation;

import com.bikesim.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BoundedGridTest {

    private final Grid grid = new BoundedGrid(7, 7);

    @ParameterizedTest
    @CsvSource({"0,0", "6,6", "3,3", "0,6", "6,0"})
    void isValidPosition_insideBounds_returnsTrue(int x, int y) {
        assertTrue(grid.isValidPosition(new Position(x, y)));
    }

    @ParameterizedTest
    @CsvSource({"-1,0", "0,-1", "7,0", "0,7", "7,7", "-1,-1"})
    void isValidPosition_outsideBounds_returnsFalse(int x, int y) {
        assertFalse(grid.isValidPosition(new Position(x, y)));
    }

    @Test
    void differentSizedGrid_respectsCustomBounds() {
        Grid smallGrid = new BoundedGrid(3, 3);

        assertTrue(smallGrid.isValidPosition(new Position(0, 0)));
        assertTrue(smallGrid.isValidPosition(new Position(2, 2)));
        assertFalse(smallGrid.isValidPosition(new Position(3, 0)));
        assertFalse(smallGrid.isValidPosition(new Position(0, 3)));
    }

    @Test
    void getWidth_returnsConfiguredWidth() {
        BoundedGrid grid = new BoundedGrid(7, 5);
        assertEquals(7, grid.getWidth());
    }

    @Test
    void getHeight_returnsConfiguredHeight() {
        BoundedGrid grid = new BoundedGrid(7, 5);
        assertEquals(5, grid.getHeight());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.simulation.BoundedGridTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write Grid interface and BoundedGrid class**

```java
// Grid.java
package com.bikesim.simulation;

import com.bikesim.model.Position;

public interface Grid {

    boolean isValidPosition(Position position);
}
```

```java
// BoundedGrid.java
package com.bikesim.simulation;

import com.bikesim.model.Position;

public class BoundedGrid implements Grid {

    private final int width;
    private final int height;

    public BoundedGrid(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public boolean isValidPosition(Position position) {
        return position.getX() >= 0
            && position.getX() < width
            && position.getY() >= 0
            && position.getY() < height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.simulation.BoundedGridTest" -q`
Expected: Tests run: 13, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/simulation/Grid.java src/main/java/com/bikesim/simulation/BoundedGrid.java src/test/java/com/bikesim/simulation/BoundedGridTest.java
git commit -m "feat: add Grid interface and BoundedGrid with boundary validation"
```

---

### Task 6: Simulator (Command Receiver)

**Files:**
- Create: `src/main/java/com/bikesim/simulation/Simulator.java`
- Create: `src/test/java/com/bikesim/simulation/SimulatorTest.java`

The Simulator is the **receiver** in the Command pattern. It exposes public methods (`place`, `moveForward`, `turnLeft`, `turnRight`, `gpsReport`) that Command objects will call via polymorphic `execute()`. We build the Simulator first so Commands can depend on it.

- [ ] **Step 1: Write the failing tests**

```java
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

    // --- Direct method tests ---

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
        sim.gpsReport(); // no output — bike not placed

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

        sim.moveForward(); // no crash, just ignored
        sim.gpsReport();   // no output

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

        sim.turnLeft();  // no crash
        sim.gpsReport(); // no output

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
        sim.moveForward();  // blocked
        sim.turnRight();
        sim.moveForward();  // valid: move east
        sim.gpsReport();

        assertEquals("(1, 6), EAST", out.toString().trim());
    }

    // --- All four boundary edges ---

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

    // --- Spec examples (tested via direct method calls) ---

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
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.simulation.SimulatorTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write Simulator class**

```java
package com.bikesim.simulation;

import com.bikesim.model.Bike;
import com.bikesim.model.Direction;
import com.bikesim.model.Position;

import java.io.PrintStream;

public class Simulator {

    private final Grid grid;
    private final PrintStream output;
    private Bike bike;

    public Simulator(Grid grid, PrintStream output) {
        this.grid = grid;
        this.output = output;
        this.bike = null;
    }

    public void place(Position position, Direction direction) {
        if (grid.isValidPosition(position)) {
            this.bike = new Bike(position, direction);
        }
    }

    public void moveForward() {
        if (!isPlaced()) return;

        Bike moved = bike.forward();
        if (grid.isValidPosition(moved.getPosition())) {
            this.bike = moved;
        }
    }

    public void turnLeft() {
        if (!isPlaced()) return;
        this.bike = bike.turnLeft();
    }

    public void turnRight() {
        if (!isPlaced()) return;
        this.bike = bike.turnRight();
    }

    public void gpsReport() {
        if (!isPlaced()) return;
        output.println(bike.gpsReport());
    }

    private boolean isPlaced() {
        return bike != null;
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.simulation.SimulatorTest" -q`
Expected: Tests run: 16, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/simulation/Simulator.java src/test/java/com/bikesim/simulation/SimulatorTest.java
git commit -m "feat: add Simulator as command receiver with boundary enforcement"
```

---

### Task 7: Command Interface + Implementations (Command Pattern)

**Files:**
- Create: `src/main/java/com/bikesim/command/Command.java`
- Create: `src/main/java/com/bikesim/command/PlaceCommand.java`
- Create: `src/main/java/com/bikesim/command/ForwardCommand.java`
- Create: `src/main/java/com/bikesim/command/TurnLeftCommand.java`
- Create: `src/main/java/com/bikesim/command/TurnRightCommand.java`
- Create: `src/main/java/com/bikesim/command/GpsReportCommand.java`

Each Command has a polymorphic `execute(Simulator)` method. The Simulator never needs to know what type of command it is — it just calls `command.execute(this)`. This is the classic **Command design pattern**.

- [ ] **Step 1: Create the Command interface**

```java
package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public interface Command {

    void execute(Simulator simulator);
}
```

- [ ] **Step 2: Create PlaceCommand**

```java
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
```

- [ ] **Step 3: Create ForwardCommand**

```java
package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class ForwardCommand implements Command {

    @Override
    public void execute(Simulator simulator) {
        simulator.moveForward();
    }
}
```

- [ ] **Step 4: Create TurnLeftCommand**

```java
package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class TurnLeftCommand implements Command {

    @Override
    public void execute(Simulator simulator) {
        simulator.turnLeft();
    }
}
```

- [ ] **Step 5: Create TurnRightCommand**

```java
package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class TurnRightCommand implements Command {

    @Override
    public void execute(Simulator simulator) {
        simulator.turnRight();
    }
}
```

- [ ] **Step 6: Create GpsReportCommand**

```java
package com.bikesim.command;

import com.bikesim.simulation.Simulator;

public class GpsReportCommand implements Command {

    @Override
    public void execute(Simulator simulator) {
        simulator.gpsReport();
    }
}
```

- [ ] **Step 7: Verify it compiles**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 8: Commit**

```bash
git add src/main/java/com/bikesim/command/
git commit -m "feat: add Command interface with polymorphic execute (Command pattern)"
```

---

### Task 8: Command Parser

**Files:**
- Create: `src/main/java/com/bikesim/parser/CommandParser.java`
- Create: `src/test/java/com/bikesim/command/CommandParserTest.java`

- [ ] **Step 1: Write the failing tests**

```java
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
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.command.CommandParserTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write CommandParser**

```java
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
        } catch (NumberFormatException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.command.CommandParserTest" -q`
Expected: Tests run: 10, Failures: 0

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/parser/CommandParser.java src/test/java/com/bikesim/command/CommandParserTest.java
git commit -m "feat: add CommandParser with validation for all command types"
```

---

### Task 9: InputReader Interface + Implementations (Strategy Pattern)

**Files:**
- Create: `src/main/java/com/bikesim/io/InputReader.java`
- Create: `src/main/java/com/bikesim/io/FileInputReader.java`
- Create: `src/main/java/com/bikesim/io/StdinInputReader.java`

The `InputReader` interface demonstrates the **Strategy pattern** — the App doesn't know or care whether input comes from a file or STDIN. It just calls `readLines()`.

- [ ] **Step 1: Create InputReader interface**

```java
package com.bikesim.io;

import java.util.stream.Stream;

public interface InputReader {

    Stream<String> readLines();
}
```

- [ ] **Step 2: Create FileInputReader**

```java
package com.bikesim.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FileInputReader implements InputReader {

    private final Path filePath;

    public FileInputReader(String filePath) {
        this.filePath = Path.of(filePath);
    }

    @Override
    public Stream<String> readLines() {
        try {
            return Files.lines(filePath);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return Stream.empty();
        }
    }
}
```

- [ ] **Step 3: Create StdinInputReader**

```java
package com.bikesim.io;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Stream;

public class StdinInputReader implements InputReader {

    @Override
    public Stream<String> readLines() {
        return new BufferedReader(new InputStreamReader(System.in)).lines();
    }
}
```

- [ ] **Step 4: Verify it compiles**

Run: `mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/bikesim/io/
git commit -m "feat: add InputReader interface with File and Stdin strategies"
```

---

### Task 10: App Entry Point + Integration Tests

**Files:**
- Create: `src/main/java/com/bikesim/App.java`
- Create: `src/test/java/com/bikesim/AppIntegrationTest.java`

The App wires everything together: selects the right `InputReader` strategy, creates the `Simulator` with a `BoundedGrid`, and processes each parsed `Command` via polymorphic `execute()`.

- [ ] **Step 1: Write the failing integration tests**

```java
package com.bikesim;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AppIntegrationTest {

    @Test
    void runFromStdin_example1() {
        String input = "PLACE 0,5,NORTH\nFORWARD\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("(0, 6), NORTH", output.trim());
    }

    @Test
    void runFromStdin_example2() {
        String input = "PLACE 0,0,NORTH\nTURN_LEFT\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("(0, 0), WEST", output.trim());
    }

    @Test
    void runFromStdin_example3() {
        String input = "PLACE 1,2,EAST\nFORWARD\nFORWARD\nTURN_LEFT\nFORWARD\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("(3, 3), NORTH", output.trim());
    }

    @Test
    void runFromFile(@TempDir Path tempDir) throws IOException {
        Path inputFile = tempDir.resolve("commands.txt");
        Files.writeString(inputFile, "PLACE 0,5,NORTH\nFORWARD\nGPS_REPORT\n");

        String output = runAppWithFile(inputFile.toString());
        assertEquals("(0, 6), NORTH", output.trim());
    }

    @Test
    void invalidCommandsAreIgnored() {
        String input = "GARBAGE\nPLACE 1,1,EAST\nINVALID\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("(1, 1), EAST", output.trim());
    }

    @Test
    void commandsBeforePlaceAreIgnored() {
        String input = "FORWARD\nTURN_LEFT\nGPS_REPORT\nPLACE 0,0,NORTH\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("(0, 0), NORTH", output.trim());
    }

    @Test
    void multipleGpsReports() {
        String input = "PLACE 0,0,NORTH\nGPS_REPORT\nFORWARD\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        String[] lines = output.trim().split("\\R");
        assertEquals(2, lines.length);
        assertEquals("(0, 0), NORTH", lines[0]);
        assertEquals("(0, 1), NORTH", lines[1]);
    }

    private String runAppWithStdin(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out));
            App.main(new String[]{});
            return out.toString();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    private String runAppWithFile(String filePath) {
        PrintStream originalOut = System.out;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out));
            App.main(new String[]{filePath});
            return out.toString();
        } finally {
            System.setOut(originalOut);
        }
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest="com.bikesim.AppIntegrationTest" -q`
Expected: COMPILATION ERROR

- [ ] **Step 3: Write App entry point**

```java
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
```

Note the key OOP line: `cmd.execute(simulator)` — polymorphic dispatch. The App never checks what type of command it is. Each Command knows how to execute itself.

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest="com.bikesim.AppIntegrationTest" -q`
Expected: Tests run: 7, Failures: 0

- [ ] **Step 5: Run all tests**

Run: `mvn test -q`
Expected: Tests run: ~62, Failures: 0

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/bikesim/App.java src/test/java/com/bikesim/AppIntegrationTest.java
git commit -m "feat: add App entry point wiring InputReader strategy and Command pattern"
```

---

### Task 11: Build JAR and Write README

**Files:**
- Create: `README.md`

- [ ] **Step 1: Build the JAR**

Run: `mvn clean package -q`
Expected: BUILD SUCCESS, produces `target/bike-simulation-1.0-SNAPSHOT.jar`

- [ ] **Step 2: Verify JAR runs with STDIN**

```bash
echo "PLACE 1,2,EAST
FORWARD
FORWARD
TURN_LEFT
FORWARD
GPS_REPORT" | java -jar target/bike-simulation-1.0-SNAPSHOT.jar
```

Expected output: `(3, 3), NORTH`

- [ ] **Step 3: Verify JAR runs with file input**

```bash
echo "PLACE 0,5,NORTH
FORWARD
GPS_REPORT" > /tmp/test-commands.txt
java -jar target/bike-simulation-1.0-SNAPSHOT.jar /tmp/test-commands.txt
```

Expected output: `(0, 6), NORTH`

- [ ] **Step 4: Write README.md**

```markdown
# Bike Simulation

A command-line application that simulates a bike driving on a 7x7 grid.

## Design Approach

This solution is built around classic OOP principles and design patterns:

### Design Patterns

**Command Pattern** — Each user command (PLACE, FORWARD, TURN_LEFT, TURN_RIGHT, GPS_REPORT) is a class implementing the `Command` interface with a polymorphic `execute(Simulator)` method. The Simulator never inspects command types — it simply calls `command.execute(this)`, and each command knows how to interact with the Simulator. This makes adding new commands trivial: just implement the interface.

**Strategy Pattern** — Input handling is abstracted behind an `InputReader` interface with two implementations: `FileInputReader` and `StdinInputReader`. The `App` selects the appropriate strategy at startup without any conditional logic leaking into the processing pipeline.

### OOP Principles

- **Encapsulation** — `Position` and `Bike` are immutable classes with private fields, accessed only via getters. State transitions return new instances, never mutating the original.
- **Abstraction** — `Grid` is an interface; the concrete `BoundedGrid` can be swapped without changing dependent code.
- **Polymorphism** — Commands dispatch behaviour via interface methods, eliminating type-checking switches.
- **Single Responsibility** — Each class has one job: `Direction` handles rotation, `Position` handles coordinates, `Bike` handles movement, `CommandParser` handles parsing, `Simulator` handles state management.
- **Dependency Inversion** — `Simulator` depends on the `Grid` interface, not a concrete class.

### Class Diagram

```
                    ┌─────────────┐
                    │  «interface» │
                    │   Command    │
                    │ +execute()   │
                    └──────┬──────┘
           ┌───────┬───────┼───────┬──────────┐
           ▼       ▼       ▼       ▼          ▼
       Place   Forward  TurnLeft TurnRight  GpsReport
       Command Command  Command  Command   Command
           │       │       │       │          │
           └───────┴───────┴───────┴──────────┘
                           │ calls
                           ▼
                    ┌─────────────┐     ┌─────────────┐
                    │  Simulator  │────▶│ «interface»  │
                    │  (receiver) │     │    Grid      │
                    └──────┬──────┘     └──────┬──────┘
                           │                   │
                           ▼                   ▼
                    ┌─────────────┐     ┌─────────────┐
                    │    Bike     │     │ BoundedGrid  │
                    └──────┬──────┘     └─────────────┘
                           │
                           ▼
                    ┌─────────────┐
                    │  Position   │
                    └──────┬──────┘
                           │
                           ▼
                    ┌─────────────┐
                    │  Direction  │
                    └─────────────┘
```

## Prerequisites

- Java 26+
- Maven 3.9+

## Build

```bash
mvn clean package
```

## Run

**From STDIN:**

```bash
echo "PLACE 1,2,EAST
FORWARD
FORWARD
TURN_LEFT
FORWARD
GPS_REPORT" | java -jar target/bike-simulation-1.0-SNAPSHOT.jar
```

**From a file:**

```bash
java -jar target/bike-simulation-1.0-SNAPSHOT.jar commands.txt
```

## Run Tests

```bash
mvn test
```

## Examples

| Input | Output |
|-------|--------|
| `PLACE 0,5,NORTH` → `FORWARD` → `GPS_REPORT` | `(0, 6), NORTH` |
| `PLACE 0,0,NORTH` → `TURN_LEFT` → `GPS_REPORT` | `(0, 0), WEST` |
| `PLACE 1,2,EAST` → `FORWARD` → `FORWARD` → `TURN_LEFT` → `FORWARD` → `GPS_REPORT` | `(3, 3), NORTH` |
```

- [ ] **Step 5: Final commit**

```bash
git add README.md
git commit -m "docs: add README with design approach, class diagram, and run instructions"
```

---

## Summary

| Task | What | OOP Principle | Tests |
|------|------|---------------|-------|
| 1 | Maven project setup | — | — |
| 2 | Direction enum | Encapsulation (behaviour in enum) | 12 |
| 3 | Position class | Encapsulation, Immutability, equals/hashCode | 6 |
| 4 | Bike class | Encapsulation, Immutability, equals/hashCode | 8 |
| 5 | Grid interface + BoundedGrid | Abstraction, Dependency Inversion | 13 |
| 6 | Simulator (receiver) | Single Responsibility, state management | 16 |
| 7 | Command interface + 5 impls | **Command Pattern**, Polymorphism | — |
| 8 | CommandParser | Single Responsibility | 10 |
| 9 | InputReader + File/Stdin | **Strategy Pattern**, Abstraction | — |
| 10 | App + integration tests | Dependency wiring | 7 |
| 11 | Build JAR + README | Documentation | — |

**Total: ~72 tests, 11 tasks, ~11 commits**

**OOP Showcase:**
- ✅ Command Pattern (polymorphic execute, no type-switching)
- ✅ Strategy Pattern (InputReader with File/Stdin)
- ✅ Encapsulation (private fields, getters, no data leakage)
- ✅ Abstraction (Grid interface)
- ✅ Dependency Inversion (Simulator → Grid interface)
- ✅ Immutable Value Objects (Position, Bike — proper classes, not records)
- ✅ Single Responsibility (each class = one job)
- ✅ Proper equals/hashCode/toString
