package com.conway.rules;

/** Applies the Conway survival and reproduction rules. */
public final class RuleEngine {

    public boolean apply(boolean alive, int liveNeighbors) {
        if (alive) return liveNeighbors == 2 || liveNeighbors == 3;
        return liveNeighbors == 3;
    }
}
