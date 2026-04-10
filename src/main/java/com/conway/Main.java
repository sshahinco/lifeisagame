package com.conway;

import com.conway.ui.GameWindow;

import javax.swing.*;

/**
 * Entry point. Launches the Conway's Game of Life UI.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.setVisible(true);
        });
    }
}
