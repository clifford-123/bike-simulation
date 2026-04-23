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
                    +---------------+
                    |  <<interface>>|
                    |   Command     |
                    | +execute()    |
                    +-------+-------+
           +--------+------+------+--------+----------+
           |        |             |        |          |
       Place   Forward  TurnLeft TurnRight  GpsReport
       Command Command  Command  Command   Command
           |        |             |        |          |
           +--------+------+------+--------+----------+
                           | calls
                           v
                    +---------------+     +---------------+
                    |  Simulator    |---->| <<interface>> |
                    |  (receiver)   |     |    Grid       |
                    +-------+-------+     +-------+-------+
                            |                     |
                            v                     v
                    +---------------+     +---------------+
                    |    Bike       |     | BoundedGrid   |
                    +-------+-------+     +---------------+
                            |
                            v
                    +---------------+
                    |  Position     |
                    +-------+-------+
                            |
                            v
                    +---------------+
                    |  Direction    |
                    +---------------+
```

## Prerequisites

- Java 25+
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
| PLACE 0,5,NORTH / FORWARD / GPS_REPORT | (0, 6), NORTH |
| PLACE 0,0,NORTH / TURN_LEFT / GPS_REPORT | (0, 0), WEST |
| PLACE 1,2,EAST / FORWARD / FORWARD / TURN_LEFT / FORWARD / GPS_REPORT | (3, 3), NORTH |
