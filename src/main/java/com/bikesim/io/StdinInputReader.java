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
