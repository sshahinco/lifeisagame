package com.conway.benchmark;

import com.conway.rules.RuleEngine;
import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

/** Benchmarks {@link RuleEngine#apply} — one method per rule path. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(3)
public class RuleEngineBenchmark {

    private RuleEngine ruleEngine;

    @Setup
    public void setup() {
        ruleEngine = new RuleEngine();
    }

    /** Rule 1 path: live cell, 1 neighbor → dies (underpopulation). */
    @Benchmark
    public boolean underpopulation() {
        return ruleEngine.apply(true, 1);
    }

    /** Rule 2 path: live cell, 2 neighbors → survives. */
    @Benchmark
    public boolean survival() {
        return ruleEngine.apply(true, 2);
    }

    /** Rule 3 path: live cell, 4 neighbors → dies (overpopulation). */
    @Benchmark
    public boolean overpopulation() {
        return ruleEngine.apply(true, 4);
    }

    /** Rule 4 path: dead cell, 3 neighbors → becomes alive (reproduction). */
    @Benchmark
    public boolean reproduction() {
        return ruleEngine.apply(false, 3);
    }
}
