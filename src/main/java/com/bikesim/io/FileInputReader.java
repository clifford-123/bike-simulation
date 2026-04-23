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
