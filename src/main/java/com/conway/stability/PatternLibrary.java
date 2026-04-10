package com.conway.stability;

import com.conway.model.Cell;

import java.util.Set;

/**
 * Known stable patterns in canonical form (min row and col both 0).
 * All rotations are included so orientation does not affect recognition.
 * Gliders are excluded — they travel indefinitely and are not stable.
 */
public final class PatternLibrary {

    private PatternLibrary() {}

    /** All known stable patterns in canonical form. */
    public static final Set<Set<Cell>> PATTERNS = Set.of(

        // ── Still lifes ────────────────────────────────────────────────────

        // Block (2×2 square)
        Set.of(new Cell(0,0), new Cell(0,1),
               new Cell(1,0), new Cell(1,1)),

        // Beehive
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,3),
               new Cell(2,1), new Cell(2,2)),

        // Beehive rotated 90°
        Set.of(new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,0), new Cell(2,2),
               new Cell(3,1)),

        // Loaf 0°
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,3),
               new Cell(2,1), new Cell(2,3),
               new Cell(3,2)),

        // Loaf 90°
        Set.of(new Cell(0,2),
               new Cell(1,1), new Cell(1,3),
               new Cell(2,0), new Cell(2,3),
               new Cell(3,1), new Cell(3,2)),

        // Loaf 180°
        Set.of(new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,0), new Cell(2,3),
               new Cell(3,1), new Cell(3,2)),

        // Loaf 270°
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,3),
               new Cell(2,0), new Cell(2,2),
               new Cell(3,1)),

        // Boat 0°  (##. / #.# / .#.)
        Set.of(new Cell(0,0), new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,1)),

        // Boat 90° (.## / #.# / .#.)
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,1)),

        // Boat 180° (.#. / #.# / .##)
        Set.of(new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,1), new Cell(2,2)),

        // Boat 270° (.#. / #.# / ##.)
        Set.of(new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,0), new Cell(2,1)),

        // Tub
        Set.of(new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,1)),

        // Pond (.##. / #..# / #..# / .##.) — 4-fold symmetric, one entry
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,3),
               new Cell(2,0), new Cell(2,3),
               new Cell(3,1), new Cell(3,2)),

        // Ship 0°/180° (##. / #.# / .##)
        Set.of(new Cell(0,0), new Cell(0,1),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,1), new Cell(2,2)),

        // Ship 90°/270° (.## / #.# / ##.)
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0), new Cell(1,2),
               new Cell(2,0), new Cell(2,1)),

        // ── Oscillators (blinker — period 2) ──────────────────────────────

        // Blinker horizontal (phase 1)
        Set.of(new Cell(0,0), new Cell(0,1), new Cell(0,2)),

        // Blinker vertical (phase 2)
        Set.of(new Cell(0,0), new Cell(1,0), new Cell(2,0)),

        // ── Oscillators (toad — period 2) ────────────────────────────────

        // Toad phase 1 (.### / ###.)
        Set.of(new Cell(0,1), new Cell(0,2), new Cell(0,3),
               new Cell(1,0), new Cell(1,1), new Cell(1,2)),

        // Toad phase 1 rotated 90° (#. / ## / ## / .#)
        Set.of(new Cell(0,0),
               new Cell(1,0), new Cell(1,1),
               new Cell(2,0), new Cell(2,1),
               new Cell(3,1)),

        // Toad phase 2 (..#. / #..# / #..# / .#..)
        Set.of(new Cell(0,2),
               new Cell(1,0), new Cell(1,3),
               new Cell(2,0), new Cell(2,3),
               new Cell(3,1)),

        // Toad phase 2 rotated 90°
        Set.of(new Cell(0,1), new Cell(0,2),
               new Cell(1,0),
               new Cell(2,3),
               new Cell(3,1), new Cell(3,2)),

        // ── Oscillators (beacon — period 2) ──────────────────────────────

        // Beacon phase 1
        Set.of(new Cell(0,0), new Cell(0,1),
               new Cell(1,0), new Cell(1,1),
               new Cell(2,2), new Cell(2,3),
               new Cell(3,2), new Cell(3,3)),

        // Beacon phase 2
        Set.of(new Cell(0,0), new Cell(0,1),
               new Cell(1,0),
               new Cell(2,3),
               new Cell(3,2), new Cell(3,3))
    );
}
