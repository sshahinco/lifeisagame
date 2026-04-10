package com.conway.benchmark;

/**
 * Entry point for JMH benchmarks. Invoked by the Maven exec plugin via:
 *   mvn verify -P benchmark -DskipTests
 * or the shell alias: conwayBenchmark
 */
public class BenchmarkRunner {

    public static void main(String[] args) throws Exception {
        org.openjdk.jmh.Main.main(args);
    }
}
