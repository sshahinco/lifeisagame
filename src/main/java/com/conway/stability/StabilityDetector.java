package com.conway.stability;

import com.conway.model.Cell;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Detects whether a generation has stabilised.
 * BFS finds connected clusters; each is normalised and matched against {@link PatternLibrary}.
 * Returns true only if every cluster is a known stable pattern.
 */
public final class StabilityDetector {

    private StabilityDetector() {}

    /** Returns true if every cluster in {@code cells} matches a known stable pattern. */
    public static boolean isStable(Set<Cell> cells) {
        if (cells.isEmpty()) return false;

        Set<Cell> unvisited = new HashSet<>(cells);

        while (!unvisited.isEmpty()) {
            Set<Cell> cluster = bfsCluster(unvisited, unvisited.iterator().next());
            unvisited.removeAll(cluster);

            Set<Cell> normalized = normalize(cluster);
            if (!PatternLibrary.PATTERNS.contains(normalized)) {
                return false;
            }
        }

        return true;
    }

    /** BFS from {@code start}, collecting all 8-directionally connected live cells. */
    private static Set<Cell> bfsCluster(Set<Cell> cells, Cell start) {
        Set<Cell> cluster = new HashSet<>();
        Queue<Cell> queue = new ArrayDeque<>();
        queue.add(start);
        cluster.add(start);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    Cell neighbor = new Cell(current.row() + dr, current.col() + dc);
                    if (cells.contains(neighbor) && cluster.add(neighbor)) {
                        queue.add(neighbor);
                    }
                }
            }
        }

        return cluster;
    }

    /** Translates a cluster so its minimum row and col are both 0. */
    private static Set<Cell> normalize(Set<Cell> cluster) {
        int minRow = cluster.stream().mapToInt(Cell::row).min().getAsInt();
        int minCol = cluster.stream().mapToInt(Cell::col).min().getAsInt();

        Set<Cell> normalized = new HashSet<>();
        for (Cell c : cluster) {
            normalized.add(new Cell(c.row() - minRow, c.col() - minCol));
        }
        return normalized;
    }
}
