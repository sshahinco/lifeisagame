package com.conway.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RuleEngineTest {

    private final RuleEngine engine = new RuleEngine();

    // ── underpopulation (rule 1) ─────────────────────────────────────────────

    @Test
    void liveCellWith0Neighbours_dies() {
        assertFalse(engine.apply(true, 0));
    }

    @Test
    void liveCellWith1Neighbour_dies() {
        assertFalse(engine.apply(true, 1));
    }

    // ── survival (rule 2) ────────────────────────────────────────────────────

    @Test
    void liveCellWith2Neighbours_survives() {
        assertTrue(engine.apply(true, 2));
    }

    @Test
    void liveCellWith3Neighbours_survives() {
        assertTrue(engine.apply(true, 3));
    }

    // ── overpopulation (rule 3) ──────────────────────────────────────────────

    @Test
    void liveCellWith4Neighbours_dies() {
        assertFalse(engine.apply(true, 4));
    }

    @Test
    void liveCellWith8Neighbours_dies() {
        assertFalse(engine.apply(true, 8));
    }

    // ── reproduction (rule 4) ────────────────────────────────────────────────

    @Test
    void deadCellWith3Neighbours_becomesAlive() {
        assertTrue(engine.apply(false, 3));
    }

    @Test
    void deadCellWith2Neighbours_remainsDead() {
        assertFalse(engine.apply(false, 2));
    }

    @Test
    void deadCellWith4Neighbours_remainsDead() {
        assertFalse(engine.apply(false, 4));
    }

}
