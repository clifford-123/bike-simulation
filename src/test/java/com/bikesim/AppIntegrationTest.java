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

    @Test
    void outOfBoundsPlaceViaFullPipeline_ignored() {
        String input = "PLACE 7,3,NORTH\nGPS_REPORT\n";
        String output = runAppWithStdin(input);
        assertEquals("", output.trim());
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
