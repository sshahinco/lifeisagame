package com.conway.model;

import com.conway.rules.RuleEngine;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Stateless utility for advancing the game by one generation.
 * {@link #step} is a pure function — it never mutates the input set.
 */
public final class Generation {

    private static final int PARALLEL_THRESHOLD = 100;

    private Generation() {}

    /** Seeds a random initial generation within {@code [0, height) × [0, width)}. */
    public static Set<Cell> randomize(int height, int width, double density) {
        Random rng = new Random();
        Set<Cell> cells = new HashSet<>();
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (rng.nextDouble() < density) {
                    cells.add(new Cell(r, c));
                }
            }
        }
        return cells;
    }

    /** Advances {@code current} by one generation. The input set is never modified. */
    public static Set<Cell> step(Set<Cell> current, RuleEngine ruleEngine) {
        Set<Cell> candidates = candidates(current);
        return (candidates.size() > PARALLEL_THRESHOLD
                    ? candidates.parallelStream()
                    : candidates.stream())
                .filter(candidate -> {
                    boolean alive = current.contains(candidate);
                    int neighbors = liveNeighborCount(current, candidate.row(), candidate.col());
                    return ruleEngine.apply(alive, neighbors);
                })
                .collect(Collectors.toSet());
    }

    /** Returns the number of live neighbours of {@code (row, col)}. */
    static int liveNeighborCount(Set<Cell> cells, int row, int col) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                if (cells.contains(new Cell(row + dr, col + dc))) count++;
            }
        }
        return count;
    }

    /** Every live cell plus all their neighbours — the only candidates that can change state. */
    private static Set<Cell> candidates(Set<Cell> current) {
        Set<Cell> result = new HashSet<>();
        for (Cell c : current) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    result.add(new Cell(c.row() + dr, c.col() + dc));
                }
            }
        }
        return result;
    }
}
