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
