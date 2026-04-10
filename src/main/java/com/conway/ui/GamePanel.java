package com.conway.ui;

import com.conway.model.Cell;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

/**
 * Renders the live-cell set. Cell size is computed each frame from the bounding
 * box of live cells, so the view scales automatically with population size.
 */
public class GamePanel extends JPanel {

    private static final Color BACKGROUND  = Color.BLACK;
    private static final Color CELL_COLOR  = new Color(0, 200, 0);
    private static final Color OVERLAY_BG  = new Color(0, 0, 0, 160);
    private static final Color OVERLAY_FG  = Color.WHITE;
    private static final int   PADDING     = 10;

    private volatile Set<Cell> cells   = Set.of();
    private volatile boolean   stable  = false;
    private volatile boolean   extinct = false;

    public GamePanel() {
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(800, 600));
    }

    /** Called from the simulation thread. */
    public void update(Set<Cell> cells, boolean stable, boolean extinct) {
        this.cells   = cells;
        this.stable  = stable;
        this.extinct = extinct;
        repaint();
    }

    /** Resets the panel to blank. */
    public void clear() {
        this.cells   = Set.of();
        this.stable  = false;
        this.extinct = false;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Set<Cell> snapshot = cells;

        if (extinct) {
            String message = "Conway's Game of Life is Now Extinct";
            g.setColor(OVERLAY_BG);
            g.fillRect(0, getHeight() / 2 - 30, getWidth(), 60);
            g.setColor(OVERLAY_FG);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(message)) / 2;
            int textY = getHeight() / 2 + fm.getAscent() / 2 - 2;
            g.drawString(message, textX, textY);
            return;
        }

        if (snapshot.isEmpty()) return;

        int minRow = snapshot.stream().mapToInt(Cell::row).min().getAsInt();
        int maxRow = snapshot.stream().mapToInt(Cell::row).max().getAsInt();
        int minCol = snapshot.stream().mapToInt(Cell::col).min().getAsInt();
        int maxCol = snapshot.stream().mapToInt(Cell::col).max().getAsInt();

        int gridRows = maxRow - minRow + 1;
        int gridCols = maxCol - minCol + 1;

        int availWidth  = getWidth()  - 2 * PADDING;
        int availHeight = getHeight() - 2 * PADDING;

        int cellSize = Math.max(1, Math.min(availWidth / gridCols, availHeight / gridRows));

        // Centre the grid within the available space
        int offsetX = PADDING + (availWidth  - cellSize * gridCols) / 2;
        int offsetY = PADDING + (availHeight - cellSize * gridRows) / 2;

        // Leave a 1px gap between cells when they're large enough to show it
        int gap = cellSize > 3 ? 1 : 0;

        g.setColor(CELL_COLOR);
        for (Cell cell : snapshot) {
            int x = offsetX + (cell.col() - minCol) * cellSize;
            int y = offsetY + (cell.row() - minRow) * cellSize;
            g.fillRect(x, y, cellSize - gap, cellSize - gap);
        }

        if (stable) {
            String message = "Conway's Game of Life is Now Stable";
            g.setColor(OVERLAY_BG);
            g.fillRect(0, getHeight() / 2 - 30, getWidth(), 60);
            g.setColor(OVERLAY_FG);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(message)) / 2;
            int textY = getHeight() / 2 + fm.getAscent() / 2 - 2;
            g.drawString(message, textX, textY);
        }
    }
}

