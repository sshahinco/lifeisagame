package com.conway.model;

import com.conway.rules.RuleEngine;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GenerationTest {

    private final RuleEngine engine = new RuleEngine();

    // ── randomize ────────────────────────────────────────────────────────────

    @Test
    void randomize_zeroDensity_returnsEmpty() {
        assertTrue(Generation.randomize(10, 10, 0.0).isEmpty());
    }

    @Test
    void randomize_fullDensity_fillsGrid() {
        Set<Cell> cells = Generation.randomize(5, 5, 1.0);
        assertEquals(25, cells.size());
        for (int r = 0; r < 5; r++)
            for (int c = 0; c < 5; c++)
                assertTrue(cells.contains(new Cell(r, c)));
    }

    @Test
    void randomize_allCellsWithinBounds() {
        int height = 10, width = 15;
        for (Cell cell : Generation.randomize(height, width, 0.5)) {
            assertTrue(cell.row() >= 0 && cell.row() < height);
            assertTrue(cell.col() >= 0 && cell.col() < width);
        }
    }

    // ── neighbor counting ────────────────────────────────────────────────────

    @Test
    void noNeighbors_whenCellsIsEmpty() {
        assertEquals(0, Generation.liveNeighborCount(Set.of(), 2, 2));
    }

    @Test
    void countsAllEightNeighbors() {
        Set<Cell> cells = Set.of(
            new Cell(1, 1), new Cell(1, 2), new Cell(1, 3),
            new Cell(2, 1),                 new Cell(2, 3),
            new Cell(3, 1), new Cell(3, 2), new Cell(3, 3)
        );
        assertEquals(8, Generation.liveNeighborCount(cells, 2, 2));
    }

    @Test
    void countsPartialNeighbors() {
        Set<Cell> cells = Set.of(new Cell(0, 0), new Cell(0, 2));
        assertEquals(2, Generation.liveNeighborCount(cells, 0, 1));
    }

    // ── generation stepping ──────────────────────────────────────────────────

    @Test
    void blinkerOscillates() {
        // Horizontal blinker: (2,1), (2,2), (2,3)
        Set<Cell> gen0 = Set.of(new Cell(2, 1), new Cell(2, 2), new Cell(2, 3));
        Set<Cell> gen1 = Generation.step(gen0, engine);

        // Should become vertical blinker: (1,2), (2,2), (3,2)
        assertFalse(gen1.contains(new Cell(2, 1)));
        assertFalse(gen1.contains(new Cell(2, 3)));
        assertTrue(gen1.contains(new Cell(1, 2)));
        assertTrue(gen1.contains(new Cell(2, 2)));
        assertTrue(gen1.contains(new Cell(3, 2)));
        assertEquals(3, gen1.size());
    }

    @Test
    void blockIsStillLife() {
        // 2×2 block — stable pattern
        Set<Cell> block = Set.of(
            new Cell(1, 1), new Cell(1, 2),
            new Cell(2, 1), new Cell(2, 2)
        );
        Set<Cell> next = Generation.step(block, engine);
        assertEquals(block, next);
    }

    @Test
    void singleCellDies_underpopulation() {
        Set<Cell> single = Set.of(new Cell(5, 5));
        Set<Cell> next = Generation.step(single, engine);
        assertTrue(next.isEmpty());
    }

    @Test
    void emptyCellSet_remainsEmpty() {
        Set<Cell> next = Generation.step(Set.of(), engine);
        assertTrue(next.isEmpty());
    }

    @Test
    void stepDoesNotMutateInput() {
        Set<Cell> gen0 = new HashSet<>(List.of(new Cell(2, 1), new Cell(2, 2), new Cell(2, 3)));
        Generation.step(gen0, engine);
        assertEquals(3, gen0.size()); // input unchanged
    }
}
