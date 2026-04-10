package com.conway.benchmark;

import com.conway.model.Cell;
import com.conway.model.Generation;
import com.conway.rules.RuleEngine;
import org.openjdk.jmh.annotations.*;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Benchmarks {@link Generation#step}, parameterised by live cell count. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class GridBenchmark {

    @Param({"50", "200", "500"})
    private int cellCount;

    private Set<Cell> cells;
    private RuleEngine ruleEngine;

    @Setup(Level.Iteration)
    public void setup() {
        ruleEngine = new RuleEngine();
        Random rng = new Random(42);
        cells = new HashSet<>();
        while (cells.size() < cellCount) {
            cells.add(new Cell(rng.nextInt(1000) - 500, rng.nextInt(1000) - 500));
        }
    }

    @Benchmark
    public Set<Cell> step() {
        return Generation.step(cells, ruleEngine);
    }
}
