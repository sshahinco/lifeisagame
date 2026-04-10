package com.conway.stability;

import com.conway.model.Cell;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StabilityDetectorTest {

    // ── empty / trivial ──────────────────────────────────────────────────────

    @Test
    void emptyCells_notStable() {
        assertFalse(StabilityDetector.isStable(Set.of()));
    }

    // ── still lifes ──────────────────────────────────────────────────────────

    @Test
    void block_isStable() {
        Set<Cell> block = Set.of(
            new Cell(0, 0), new Cell(0, 1),
            new Cell(1, 0), new Cell(1, 1)
        );
        assertTrue(StabilityDetector.isStable(block));
    }

    @Test
    void block_isStable_atArbitraryPosition() {
        // Same block shifted far from origin — normalisation must handle this
        Set<Cell> block = Set.of(
            new Cell(100, 200), new Cell(100, 201),
            new Cell(101, 200), new Cell(101, 201)
        );
        assertTrue(StabilityDetector.isStable(block));
    }

    @Test
    void tub_isStable() {
        Set<Cell> tub = Set.of(
            new Cell(0, 1),
            new Cell(1, 0), new Cell(1, 2),
            new Cell(2, 1)
        );
        assertTrue(StabilityDetector.isStable(tub));
    }

    @Test
    void beehive_isStable() {
        Set<Cell> beehive = Set.of(
            new Cell(0, 1), new Cell(0, 2),
            new Cell(1, 0), new Cell(1, 3),
            new Cell(2, 1), new Cell(2, 2)
        );
        assertTrue(StabilityDetector.isStable(beehive));
    }

    @Test
    void boat_isStable() {
        Set<Cell> boat = Set.of(
            new Cell(0, 0), new Cell(0, 1),
            new Cell(1, 0), new Cell(1, 2),
            new Cell(2, 1)
        );
        assertTrue(StabilityDetector.isStable(boat));
    }

    // ── oscillators ──────────────────────────────────────────────────────────

    @Test
    void blinkerHorizontal_isStable() {
        Set<Cell> blinker = Set.of(
            new Cell(0, 0), new Cell(0, 1), new Cell(0, 2)
        );
        assertTrue(StabilityDetector.isStable(blinker));
    }

    @Test
    void blinkerVertical_isStable() {
        Set<Cell> blinker = Set.of(
            new Cell(0, 0), new Cell(1, 0), new Cell(2, 0)
        );
        assertTrue(StabilityDetector.isStable(blinker));
    }

    @Test
    void beacon_phase1_isStable() {
        Set<Cell> beacon = Set.of(
            new Cell(0, 0), new Cell(0, 1),
            new Cell(1, 0), new Cell(1, 1),
            new Cell(2, 2), new Cell(2, 3),
            new Cell(3, 2), new Cell(3, 3)
        );
        assertTrue(StabilityDetector.isStable(beacon));
    }

    // ── multiple clusters ────────────────────────────────────────────────────

    @Test
    void twoBlocks_bothStable() {
        // Two separate blocks far apart — both must match
        Set<Cell> cells = Set.of(
            new Cell(0, 0), new Cell(0, 1), new Cell(1, 0), new Cell(1, 1),
            new Cell(10, 10), new Cell(10, 11), new Cell(11, 10), new Cell(11, 11)
        );
        assertTrue(StabilityDetector.isStable(cells));
    }

    @Test
    void blockAndBlinker_bothStable() {
        Set<Cell> cells = Set.of(
            // block
            new Cell(0, 0), new Cell(0, 1), new Cell(1, 0), new Cell(1, 1),
            // horizontal blinker, well separated
            new Cell(10, 0), new Cell(10, 1), new Cell(10, 2)
        );
        assertTrue(StabilityDetector.isStable(cells));
    }

    @Test
    void oneStableOneUnknown_notStable() {
        Set<Cell> cells = Set.of(
            // block (known)
            new Cell(0, 0), new Cell(0, 1), new Cell(1, 0), new Cell(1, 1),
            // single live cell (unknown — will die next gen but not in library)
            new Cell(10, 10)
        );
        assertFalse(StabilityDetector.isStable(cells));
    }

    // ── unknown / active patterns ────────────────────────────────────────────

    @Test
    void singleCell_notStable() {
        assertFalse(StabilityDetector.isStable(Set.of(new Cell(0, 0))));
    }

    @Test
    void glider_notStable() {
        // Standard glider — a moving pattern, not in the library
        Set<Cell> glider = Set.of(
            new Cell(0, 1),
            new Cell(1, 2),
            new Cell(2, 0), new Cell(2, 1), new Cell(2, 2)
        );
        assertFalse(StabilityDetector.isStable(glider));
    }

    @Test
    void randomScatter_notStable() {
        // Arbitrary live cells with no recognised shape
        Set<Cell> cells = Set.of(
            new Cell(0, 0), new Cell(0, 3),
            new Cell(2, 1), new Cell(4, 4),
            new Cell(7, 2)
        );
        assertFalse(StabilityDetector.isStable(cells));
    }
}
