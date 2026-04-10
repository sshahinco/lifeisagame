package com.conway.benchmark;

import com.conway.model.Cell;
import com.conway.stability.StabilityDetector;
import org.openjdk.jmh.annotations.*;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Benchmarks {@link StabilityDetector#isStable} in two scenarios:
 * unstable (random scatter, short-circuits early) and stable (all blocks,
 * runs to completion). Parameterised by cluster count.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class StabilityDetectorBenchmark {

    @Param({"5", "20", "50"})
    private int clusterCount;

    private Set<Cell> unstable;
    private Set<Cell> stable;

    @Setup(Level.Iteration)
    public void setup() {
        Random rng = new Random(42);

        // Unstable: random scatter — detector short-circuits almost immediately
        unstable = new HashSet<>();
        while (unstable.size() < clusterCount * 10) {
            unstable.add(new Cell(rng.nextInt(2000) - 1000, rng.nextInt(2000) - 1000));
        }

        // Stable: non-overlapping 2×2 blocks spread across the grid
        // Each block is spaced 5 cells apart so clusters never touch
        stable = new HashSet<>();
        int spacing = 5;
        int perRow = (int) Math.ceil(Math.sqrt(clusterCount));
        int placed = 0;
        outer:
        for (int r = 0; placed < clusterCount; r++) {
            for (int c = 0; c < perRow && placed < clusterCount; c++) {
                int baseRow = r * spacing;
                int baseCol = c * spacing;
                stable.add(new Cell(baseRow,     baseCol));
                stable.add(new Cell(baseRow,     baseCol + 1));
                stable.add(new Cell(baseRow + 1, baseCol));
                stable.add(new Cell(baseRow + 1, baseCol + 1));
                placed++;
            }
        }
    }

    @Benchmark
    public boolean unstable() {
        return StabilityDetector.isStable(unstable);
    }

    @Benchmark
    public boolean stable() {
        return StabilityDetector.isStable(stable);
    }
}
