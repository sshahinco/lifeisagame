# Conway's Game of Life

## Index

- [Overview](#overview)
  - [How It Works](#how-it-works)
  - [Project Structure](#project-structure)
  - [The Rules](#the-rules)
- [Running](#running)
  - [Setup](#setup)
  - [conwayPlay](#conwayplay)
  - [conwayTest](#conwaytest)
  - [conwayBenchmark](#conwaybenchmark)
  - [conwayBenchmarkSave](#conwaybenchmarksave)
- [Process & Design Journal](#process--design-journal)
  - [Iteration 1 — Working Foundation](#iteration-1--working-foundation)
  - [Iteration 2 — Benchmarking Infrastructure](#iteration-2--benchmarking-infrastructure)
  - [Iteration 3 — Infinite Grid](#iteration-3--infinite-grid)
  - [Iteration 4 — Concurrent Step](#iteration-4--concurrent-step)
  - [Iteration 5 — Collapsed Rule Evaluation](#iteration-5--collapsed-rule-evaluation)
  - [Iteration 6 — Swing UI](#iteration-6--swing-ui)
  - [Iteration 7 — Stability Detection (Attempted, Removed)](#iteration-7--stability-detection-attempted-removed)
  - [Iteration 8 — Pattern-Recognition Stability Detector](#iteration-8--pattern-recognition-stability-detector)
  - [Iteration 9 — Stability Detector Performance Characterisation](#iteration-9--stability-detector-performance-characterisation)
  - [Iteration 10 — Pattern Library Corrections and Extinction Detection](#iteration-10--pattern-library-corrections-and-extinction-detection)
  - [Iteration 11 — Rules Package Cleanup and POM Hygiene](#iteration-11--rules-package-cleanup-and-pom-hygiene)
  - [Iteration 12 — Code Quality Pass](#iteration-12--code-quality-pass)
- [Benchmarks](#benchmarks)
  - [Iteration 1](#iteration-1)
  - [Iteration 3](#iteration-3)
  - [Iteration 4](#iteration-4)
  - [Iteration 5](#iteration-5)
  - [Iteration 8](#iteration-8)
  - [Iteration 9](#iteration-9)
  - [Iteration 11](#iteration-11)
  - [Iteration 12](#iteration-12)

---

## Overview

Conway's Game of Life is a zero-player cellular automaton devised by mathematician John Conway in 1970. A grid of cells evolves generation by generation according to four deterministic rules based solely on each cell's live neighbour count — no randomness, no input after the initial seed.

This implementation is a Java 25 Swing application. The simulation runs on an infinite sparse grid — only live cells are stored, so memory scales with population, not board size. Each generation is computed in parallel using a `ForkJoinPool`. The UI detects when all patterns have stabilised or gone extinct and surfaces that to the user with an overlay message.

### How It Works

1. The user sets grid width, height, density, and delay in the UI and presses **Start**.
2. An initial population is seeded randomly within the specified bounds.
3. On each tick, `Generation.step()` computes the next generation:
   - Collect every live cell plus all their neighbours as candidates.
   - For each candidate, count its live neighbours and apply the Conway rules.
   - Return the set of survivors and newborns.
4. After each step, `StabilityDetector.isStable()` checks whether every cluster of live cells matches a known pattern from `PatternLibrary`. PatternLibrary is a library created to check for patterns that repeat, whether they are still or oscillating (Glider patterns ignored by design, the explanation is shown later) If all clusters match, or all cells have died, the simulation stops and displays a message.

### Project Structure

```
src/
  main/java/com/conway/
    Main.java                   Entry point — launches Swing UI on the EDT
    model/
      Cell.java                 record(int row, int col) — a live cell coordinate
      Generation.java           randomize(), step(), liveNeighborCount()
    rules/
      RuleEngine.java           apply(alive, liveNeighbors) — two-line Conway logic
    stability/
      PatternLibrary.java       Set<Set<Cell>> of all known stable canonical patterns
      StabilityDetector.java    BFS clustering, normalisation, library matching
    ui/
      GameWindow.java           JFrame with controls and simulation background thread
      GamePanel.java            Custom JPanel — renders live cells as filled squares
  test/java/com/conway/
    model/GenerationTest.java
    rules/RuleEngineTest.java
    stability/StabilityDetectorTest.java
    benchmark/
      BenchmarkRunner.java
      GridBenchmark.java
      RuleEngineBenchmark.java
      StabilityDetectorBenchmark.java
```

### The Rules

1. A live cell with fewer than 2 live neighbours dies — underpopulation.
2. A live cell with 2 or 3 live neighbours survives.
3. A live cell with more than 3 live neighbours dies — overpopulation.
4. A dead cell with exactly 3 live neighbours becomes alive — reproduction.

In code, all four collapse to two expressions:

```java
if (alive) return liveNeighbors == 2 || liveNeighbors == 3;
return liveNeighbors == 3;
```

---

## Running

All commands are defined in `conway.sh`. You must be in the `conway` project directory before sourcing.

```bash
cd /path/to/conway
source util/conway.sh
```

To make them permanent, add both lines to your `~/.zshrc`:
---

### Running/Setup

Installs Java 25 (Amazon Corretto via SDKMAN) and Maven (via Homebrew). Run once on a new machine.

```
conwaySetup
```

Installs SDKMAN if not already present, then installs Corretto 25.0.2 and Maven. This matches the toolchain the project was developed with.

---

### conwayPlay

Builds the project and launches the Swing UI.

```
conwayPlay
```

If `java` or `mvn` are not found, `conwaySetup` runs automatically first. Compiles all source, packages a fat JAR at `target/conway.jar`, then runs it. Press **Start** to begin, **Stop** to reset.

---

### conwayTest

Runs the full unit test suite.

```
conwayTest
```

Covers `Generation` (neighbour counting, step correctness, immutability), `RuleEngine` (all four Conway rule paths), and `StabilityDetector` (still lifes, oscillators, multi-cluster grids, known non-stable patterns).

---

### conwayBenchmark

Runs all JMH benchmarks and writes results to `benchmark.json`.

```
conwayBenchmark
```

| Benchmark class | What it measures |
|-----------------|-----------------|
| `GridBenchmark` | `Generation.step()` at cell counts 50, 200, 500 |
| `RuleEngineBenchmark` | `RuleEngine.apply()` for each of the four rule paths |
| `StabilityDetectorBenchmark` | `StabilityDetector.isStable()` under stable and unstable grids at cluster counts 5, 20, 50 |

Each benchmark runs with 3 forked JVMs, 5 warmup iterations, and 10 measurement iterations per fork.

---

### conwayBenchmarkSave

Runs all benchmarks and prints a Markdown table to stdout ready to paste into `benchmark.md`.

```
conwayBenchmarkSave
```

---

## Process & Design Journal

This section tracks the reasoning behind each iteration: what was built, how it works, why decisions were made, and what open questions remain.

---

### Iteration 1 — Working Foundation

#### Goal
Get a minimal, correct, runnable simulation with a clean enough structure to grow from.

#### What We Built

| File | Responsibility |
|------|---------------|
| `Cell.java` | Enum representing a single cell's state (ALIVE / DEAD) |
| `Grid.java` | 2D array of cells; owns neighbour-counting and generation stepping |
| `Rule.java` | Functional interface — the extension point for all rule sets |
| `RuleEngine.java` | Applies a list of rules in order; first match wins |
| `ConwayRule.java` | Factory for the 4 standard Conway rules as individual `Rule` objects |
| `TerminalRenderer.java` | Clears the terminal with ANSI codes and draws the ASCII grid |
| `Game.java` | Owns the game loop: initialise → render → step → sleep → repeat |
| `Main.java` | Parses CLI args and wires everything together |

#### How It Works

1. `Main` parses flags (`--rows`, `--cols`, `--delay`, `--density`, `--max-gen`) and constructs a `Game`.
2. `Game` creates a `Grid`, randomises it at the given density, then loops: renders → steps → sleeps.
3. `Grid.step()` allocates a new `Cell[][]`, evaluates every cell using the `RuleEngine`, then replaces the grid — making rule application simultaneous.
4. `RuleEngine` iterates its `Rule` list; the first non-null return value determines next state.

#### Why These Decisions

**`Rule` as a `@FunctionalInterface`** — each rule is a small independent predicate. Lambdas, zero boilerplate.

**`RuleEngine` as a chain** — keeps rule logic out of the engine. The list structure also naturally extends to parallel evaluation in a later iteration.

**Separate `ConwayRule` factory** — each rule is an independent object, individually testable and swappable.

**Toroidal edges on `Grid`** — hard edges create artificial wall behaviour. Wrapping simulates a larger unbounded space and produces cleaner, more canonical patterns.

**Fat JAR via `maven-assembly-plugin`** — no frameworks, no containers. Just `java -jar conway.jar`.

#### Open Questions

- `Cell` as an enum carries overhead for a sparse coordinate model.
- `countAlive()` iterates the full grid every render cycle — O(n²).
- Toroidal wrapping is right for iteration 1 but infinite grid removes the need for it entirely.
- `while` loop in `Game.run()` blocks the thread; `ScheduledExecutorService` would be cleaner.

---

### Iteration 2 — Benchmarking Infrastructure

#### Goal
Make performance measurable and trackable across iterations so regressions are caught early and improvements are quantified.

#### What We Built

| File | Responsibility |
|------|---------------|
| `BenchmarkRunner.java` | Entry point for the benchmark JAR; delegates to `org.openjdk.jmh.Main` |
| `benchmark.md` | Per-iteration results log — one table per iteration for cross-iteration comparison |
| `benchmark-md-converter.py` | Reads JMH JSON output and emits a Markdown table |

#### Why These Decisions

**JMH over `System.nanoTime()`** — raw timing loops are unreliable in Java. The JIT may eliminate dead code or not have warmed up. JMH handles warmup phases, dead-code prevention, forked JVM processes, and statistical reporting. It is the standard tool used by the JDK team.

**Maven profile for benchmarks** — JMH adds ~3 MB of dependencies. Keeping it behind `-P benchmark` means `mvn package` stays lean. The benchmark JAR is produced separately.

**`benchmark.md` as a flat log** — version-controlled, human-readable, no tooling required. Regressions are immediately visible via `git diff`.

---

### Iteration 3 — Infinite Grid

#### Goal
Replace the fixed `Grid` with a sparse coordinate model — only live cells stored, giving a truly infinite plane.

#### What We Built

| File | Responsibility |
|------|---------------|
| `Cell.java` | Rewritten as `record(int row, int col)` — presence in the set means alive |
| `Generation.java` | Stateless utility: `randomize()` seeds, `step()` advances as a pure function |

**Deleted:** `Grid.java`, `Point.java`

#### Why `Generation` Instead of `Grid`

On an infinite grid, there is no grid. The game state *is* the set of live cells. A class called `Grid` wrapping a `Set<Cell>` would be a leaky abstraction. `Generation` is a stateless utility that takes a `Set<Cell>` and returns the next one. `Cell` is the what; `Generation` is the how.

#### Performance: Iteration 1 vs Iteration 3

| Iteration | Model | ~Live Cells | `step` cost |
|-----------|-------|-------------|-------------|
| 1 | `Cell[][]` | ~50 | 6.225 µs/op |
| 3 | `Set<Cell>` | 50 | 51.057 µs/op |

Iteration 3 is ~8× slower. `Cell[][]` is contiguous memory with O(1) array indexing. `Set<Cell>` lookups involve hashing and potential collision probing on every neighbour check (8 per candidate), plus object allocation pressure on the GC. The regression is the cost of correctness — the sparse model is the right model.

---

### Iteration 4 — Concurrent Step

#### Goal
Recover the performance regression from iteration 3 by evaluating candidates in parallel.

#### What Changed

`Generation.step()` replaced a sequential `for` loop with a `parallelStream` pipeline:

```java
return candidates(current)
        .parallelStream()
        .filter(candidate -> {
            boolean alive = current.contains(candidate);
            int neighbors = liveNeighborCount(current, candidate.row(), candidate.col());
            return ruleEngine.apply(alive, neighbors);
        })
        .collect(Collectors.toSet());
```

#### Why This Is Safe

`current` is never mutated during `step()` — all threads read the same frozen snapshot. Each candidate's next state depends only on its neighbours in `current`. `Collectors.toSet()` handles merging safely. The batch guarantee is preserved.

#### Performance: Iteration 3 vs Iteration 4

| cellCount | Sequential | Parallel | Speedup |
|-----------|------------|----------|---------|
| 50 | 51.057 µs | 58.183 µs | -14% (slower) |
| 200 | 347.786 µs | 214.249 µs | ~1.6× |
| 500 | 998.928 µs | 439.080 µs | ~2.3× |

At 50 cells, ForkJoinPool overhead exceeds the work saved. At 200+ cells, the work-to-overhead ratio justifies parallelism and the speedup compounds.

---

### Iteration 5 — Collapsed Rule Evaluation

#### Goal
Eliminate per-candidate rule chain overhead by replacing the loop with a direct boolean expression.

#### What Changed

```java
// Before — loop over List<Rule>
for (Rule rule : rules) {
    Boolean result = rule.apply(alive, liveNeighbors);
    if (result != null) return result;
}

// After — two lines
if (alive) return liveNeighbors == 2 || liveNeighbors == 3;
return liveNeighbors == 3;
```

The four Conway rules are exhaustive and mutually exclusive. The chain arrived at the same answer the long way around.

#### Performance: Iteration 4 vs Iteration 5

| Benchmark | Iteration 4 | Iteration 5 | Speedup |
|-----------|-------------|-------------|---------|
| step cellCount=200 | 214.249 µs | 147.385 µs | ~31% faster |
| overpopulation | 23.994 ns | 0.979 ns | ~24× faster |
| reproduction | 32.541 ns | 0.974 ns | ~33× faster |

All four rule paths drop to sub-nanosecond (~0.95 ns). The JIT reduces the expression to a handful of compare-and-branch instructions with no allocation or virtual dispatch.

---

### Iteration 6 — Swing UI

#### Goal
Replace the terminal renderer with a Swing UI, keeping simulation logic untouched.

#### What We Built

| File | Responsibility |
|------|---------------|
| `GameWindow.java` | JFrame with input fields and Start/Stop buttons; owns the simulation background thread |
| `GamePanel.java` | Custom JPanel; computes cell size from the bounding box each frame |

**Deleted:** `Game.java`, `TerminalRenderer.java`

**Simplified:** `Main.java` reduced to a single `SwingUtilities.invokeLater` call.

#### Why `rows`/`cols` → `height`/`width`

With a graphical UI, "rows" and "cols" are backend grid terms that don't match what a user sees on screen. Renaming aligns the language with the visual model.

---

### Iteration 7 — Stability Detection (Attempted, Removed)

#### Goal
Detect when the simulation has stabilised and surface that to the user.

#### Attempt 1 — Hash Comparison
Rolling window of 20 state hashes. Failed: `HashSet.hashCode()` is the sum of element hashes — two different configurations can produce the same sum, causing false positives.

#### Attempt 2 — Full Set Equality
Stored actual `Set<Cell>` copies and used `Set.equals()`. Failed: requires the entire global state to repeat. Gliders travel indefinitely, so the global set never repeats as long as one is alive.

#### Why It Was Dropped
The mismatch between "visually stable" and "mathematically stable" cannot be bridged with a global comparison. The feature was removed rather than introduce a heuristic that could mislead.

---

### Iteration 8 — Pattern-Recognition Stability Detector

#### Goal
Implement stability detection correctly by recognising individual clusters against a library of known patterns.

#### How It Works

1. **BFS clustering** — 8-directional BFS produces independent clusters.
2. **Coordinate normalisation** — each cluster is translated so its minimum row and column are both `0`. Position on the infinite grid becomes irrelevant.
3. **Library matching** — the normalised cluster is checked against `PatternLibrary`. `Cell` is a record so `Set.equals()` compares structurally.
4. **All-or-nothing verdict** — every cluster must match for the simulation to be declared stable.

#### Why Gliders Are Excluded
A glider is not stable. It travels indefinitely and never comes to rest. Including it would mean declaring a simulation with moving patterns as stable.

#### The Pattern Library
Still lifes (period 1): block, beehive, loaf, boat, tub, pond, ship.
Oscillators (period 2): blinker, toad, beacon — both phases each.

---

### Iteration 9 — Stability Detector Performance Characterisation

#### Goal
Quantify the actual cost of `StabilityDetector.isStable()` under stable and unstable grids.

#### What We Built

`StabilityDetectorBenchmark` — two methods: `unstable()` (random scatter, short-circuits early) and `stable()` (grid of blocks, runs to full completion). Parameterised by cluster count: 5, 20, 50.

#### What the Numbers Tell Us

Unstable is always faster — the detector hits an unrecognised cluster and exits immediately. Stable cost scales linearly with cluster count but is paid at most once. Both paths cost less than 0.1% of the 100 ms frame budget even at 50 clusters.

---

### Iteration 10 — Pattern Library Corrections and Extinction Detection

#### Goal
Fix incorrect pattern entries discovered through live testing, and handle the case where all cells die.

#### What Changed

**Pattern fixes:** Boat 90°, Boat 270°, Toad phase 2, and Toad phase 1 rotated 90° all had incorrect coordinate sets that prevented the stability detector from firing on settled grids.

**New patterns:** Pond (8-cell symmetric still life) and Ship (6-cell still life, both orientations).

**Extinction detection:** When `step()` returns an empty set, `GamePanel` now displays **"Conway's Game of Life is Now Extinct"** rather than going silently blank.

---

### Iteration 11 — Rules Package Cleanup and POM Hygiene

#### Goal
Remove abstractions that were never justified by the problem, and tidy up structural noise.

#### What Changed

**Deleted:** `Rule.java`, `ConwayRule.java`

**Simplified:** `RuleEngine` — removed `List<Rule>`, `addRule()`, `getRules()`; only `apply()` remains.

**Renamed:** `GridTest.java` → `GenerationTest.java`

**POM:** removed duplicate `<release>25</release>` entries; deleted stale `dependency-reduced-pom.xml`.

**PatternLibrary:** changed `List<Set<Cell>>` to `Set<Set<Cell>>` — `.contains()` is now O(1) instead of O(n). This change immediately surfaced a pre-existing duplicate loaf entry that was masking a missing rotation. Both were corrected.

#### Why the Rule Abstraction Was Wrong

`Rule` was a `@FunctionalInterface` returning nullable `Boolean` — `null` meant "pass to the next rule." `ConwayRule` built four lambdas and wired them into `RuleEngine` via `addRule()`. By iteration 5, `apply()` had been rewritten to hardcode the two boolean expressions, making the entire chain dead code.

Conway is a deterministic game with four fixed rules that are mathematically equivalent to two comparisons. The rules are not a variable. Abstracting something with one implementation that will never have a second is not design — it is speculative engineering. `RuleEngine` is a class that knows the Conway rules. That is all it has ever been.

#### Benchmark Methodology Change

All benchmark classes updated from `@Fork(1)` / 5 measurement iterations to `@Fork(3)` / 10 measurement iterations. Previous settings produced error margins that sometimes exceeded the score (e.g. `step cellCount=500`: score 442 µs, error ±328 µs). Three independent JVM forks eliminate the risk of a single fork's JIT decisions skewing the result.

---

### Iteration 12 — Code Quality Pass

#### Goal
Address correctness and clarity issues identified in a lead-engineer review: a crash vector in the UI, an unconditional parallel overhead at small populations, wrong visibility on an internal method, an unenforceable test, and a missing `final` on a sealed class.

#### What Changed

**`Generation.step()` — parallel threshold**

`parallelStream()` was called unconditionally. ForkJoinPool coordination overhead exceeds the work saved when the candidate set is small. A threshold was added: sequential below 100 candidates, parallel above.

```java
private static final int PARALLEL_THRESHOLD = 100;

Set<Cell> candidates = candidates(current);
return (candidates.size() > PARALLEL_THRESHOLD
            ? candidates.parallelStream()
            : candidates.stream())
        .filter(...)
        .collect(Collectors.toSet());
```

**`GameWindow` — input validation**

`Integer.parseInt()` / `Double.parseDouble()` would throw `NumberFormatException` on any non-numeric input, silently swallowing the exception inside Swing's event dispatch. A `try/catch` now wraps all four parses, with logical guards (positive dimensions, density 0–1, non-negative delay) and a `JOptionPane` error dialog on failure.

**`Generation.liveNeighborCount()` — package-private**

This method is an internal implementation detail of `step()`. Making it `public` implied it was part of the API contract. Visibility reduced to package-private; tests that exercised it directly remain valid because they are in the same package.

**`GenerationTest.stepDoesNotMutateInput` — real mutability check**

The input was constructed with `Set.of()`, which is already unmodifiable — any mutation attempt would throw before the assertion was reached. Changed to `new HashSet<>(List.of(...))` so the test actually enforces the contract.

**`RuleEngine` — marked `final`**

Stateless, no extension point intended. `final` communicates this to the reader and closes an accidental subclass gap.

#### Benchmark: Iteration 11 vs Iteration 12

The threshold cut-off is 100 candidates. With 50 live cells, a typical Conway grid generates ~200–350 candidates depending on clustering — already above the threshold. All three benchmarked sizes remain on the parallel path, so there is no measurable improvement at these cell counts. The numbers are stable within noise.

| cellCount | Iteration 11 | Iteration 12 | Delta |
|-----------|-------------|-------------|-------|
| 50 | 40.665 µs | 46.261 µs | +14% (noise) |
| 200 | 143.122 µs | 141.693 µs | −1% (noise) |
| 500 | 367.866 µs | 397.486 µs | +8% (noise) |

No regression, no gain — the parallel path is unchanged for populations this size. The threshold eliminates ForkJoinPool overhead only at very sparse populations (fewer than ~11 isolated live cells), which the benchmarks do not cover. This is a correctness fix — unconditional parallelism was the wrong default — not a performance optimisation.

---

## Benchmarks

### Iteration 1

Fixed grid, `Cell[][]`, sequential evaluation.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | size=8 | 4.068 | 0.134 | us/op |
| step | size=10 | 6.225 | 0.230 | us/op |
| step | size=12 | 8.804 | 0.224 | us/op |
| overpopulation | - | 23.708 | 0.217 | ns/op |
| reproduction | - | 33.565 | 3.278 | ns/op |
| survival | - | 5.733 | 0.202 | ns/op |
| underpopulation | - | 2.168 | 0.048 | ns/op |

### Iteration 3

Sparse `Set<Cell>`, infinite grid, sequential.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 51.057 | 4.401 | us/op |
| step | cellCount=200 | 347.786 | 13.449 | us/op |
| step | cellCount=500 | 998.928 | 11.469 | us/op |
| overpopulation | - | 25.440 | 13.115 | ns/op |
| reproduction | - | 32.584 | 2.115 | ns/op |
| survival | - | 5.960 | 1.964 | ns/op |
| underpopulation | - | 2.272 | 0.996 | ns/op |

### Iteration 4

`parallelStream` on the candidate set.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 58.183 | 40.867 | us/op |
| step | cellCount=200 | 214.249 | 177.491 | us/op |
| step | cellCount=500 | 439.080 | 125.487 | us/op |
| overpopulation | - | 23.994 | 0.724 | ns/op |
| reproduction | - | 32.541 | 2.007 | ns/op |
| survival | - | 5.591 | 0.322 | ns/op |
| underpopulation | - | 2.172 | 0.180 | ns/op |

### Iteration 5

Collapsed rule evaluation — rule chain replaced with two boolean expressions.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 50.008 | 36.335 | us/op |
| step | cellCount=200 | 147.385 | 60.772 | us/op |
| step | cellCount=500 | 378.506 | 80.438 | us/op |
| overpopulation | - | 0.979 | 0.302 | ns/op |
| reproduction | - | 0.974 | 0.308 | ns/op |
| survival | - | 0.937 | 0.008 | ns/op |
| underpopulation | - | 0.944 | 0.054 | ns/op |

### Iteration 8 

 Sherief's Post-Boat-Clarity Solution - Pattern-recognition stability detector added.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 40.706 | 1.836 | us/op |
| step | cellCount=200 | 137.899 | 43.080 | us/op |
| step | cellCount=500 | 369.402 | 31.042 | us/op |
| overpopulation | - | 0.941 | 0.055 | ns/op |
| reproduction | - | 0.977 | 0.362 | ns/op |
| survival | - | 0.979 | 0.317 | ns/op |
| underpopulation | - | 0.965 | 0.217 | ns/op |

### Iteration 9

 Sherief's Post-Boat-Clarity Solution - Stability detector benchmarked directly.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| stable | clusterCount=5 | 4.153 | 0.075 | us/op |
| stable | clusterCount=20 | 17.323 | 4.745 | us/op |
| stable | clusterCount=50 | 50.908 | 3.280 | us/op |
| unstable | clusterCount=5 | 1.193 | 0.060 | us/op |
| unstable | clusterCount=20 | 3.973 | 1.221 | us/op |
| unstable | clusterCount=50 | 8.445 | 0.252 | us/op |

### Iteration 11

Structural cleanup. Benchmark methodology corrected to `@Fork(3)` / 10 iterations — first iteration with reliable error margins.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 40.665 | 2.793 | us/op |
| step | cellCount=200 | 143.122 | 16.542 | us/op |
| step | cellCount=500 | 367.866 | 15.841 | us/op |
| overpopulation | - | 0.947 | 0.034 | ns/op |
| reproduction | - | 0.948 | 0.030 | ns/op |
| survival | - | 0.958 | 0.046 | ns/op |
| underpopulation | - | 0.942 | 0.027 | ns/op |
| stable | clusterCount=5 | 4.366 | 0.042 | us/op |
| stable | clusterCount=20 | 17.479 | 0.521 | us/op |
| stable | clusterCount=50 | 52.900 | 0.212 | us/op |
| unstable | clusterCount=5 | 1.115 | 0.031 | us/op |
| unstable | clusterCount=20 | 3.694 | 0.237 | us/op |
| unstable | clusterCount=50 | 8.145 | 0.229 | us/op |

### Iteration 12

Code quality pass. Parallel threshold added to `Generation.step()` — no measurable change at benchmarked sizes; all three cell counts remain above the 100-candidate threshold and continue using `parallelStream`.

| Benchmark | Params | Score | Error | Units |
|-----------|--------|-------|-------|-------|
| step | cellCount=50 | 46.261 | 6.561 | us/op |
| step | cellCount=200 | 141.693 | 12.862 | us/op |
| step | cellCount=500 | 397.486 | 44.058 | us/op |
| overpopulation | - | 0.953 | 0.039 | ns/op |
| reproduction | - | 0.972 | 0.062 | ns/op |
| survival | - | 0.957 | 0.045 | ns/op |
| underpopulation | - | 0.951 | 0.039 | ns/op |
| stable | clusterCount=5 | 4.464 | 0.205 | us/op |
| stable | clusterCount=20 | 17.881 | 1.054 | us/op |
| stable | clusterCount=50 | 53.543 | 1.954 | us/op |
| unstable | clusterCount=5 | 1.151 | 0.055 | us/op |
| unstable | clusterCount=20 | 3.639 | 0.062 | us/op |
| unstable | clusterCount=50 | 8.773 | 1.033 | us/op |
