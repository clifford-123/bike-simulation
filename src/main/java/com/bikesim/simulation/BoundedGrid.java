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
