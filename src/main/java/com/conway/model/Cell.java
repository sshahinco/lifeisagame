package com.conway.model;

/**
 * A live cell coordinate on the infinite grid.
 * Presence in the live-cell set means alive; absence means dead.
 */
public record Cell(int row, int col) {}
