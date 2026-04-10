package com.conway.ui;

import com.conway.model.Cell;
import com.conway.model.Generation;
import com.conway.rules.RuleEngine;
import com.conway.stability.StabilityDetector;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

/**
 * Main application window. Accepts simulation parameters, runs the simulation
 * on a background thread, and pushes each generation to {@link GamePanel}.
 */
public class GameWindow extends JFrame {

    private final GamePanel gamePanel = new GamePanel();
    private Thread simulationThread;

    public GameWindow() {
        setTitle("Conway's Game of Life");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ── controls ────────────────────────────────────────────────────────
        JTextField widthField   = new JTextField("20", 4);
        JTextField heightField  = new JTextField("20", 4);
        JTextField densityField = new JTextField("0.3", 4);
        JTextField delayField   = new JTextField("100", 4);
        JButton    startButton  = new JButton("Start");
        JButton    stopButton   = new JButton("Stop");
        stopButton.setEnabled(false);

        JPanel controls = new JPanel();
        controls.add(new JLabel("Starting grid width:"));  controls.add(widthField);
        controls.add(new JLabel("Starting grid height:")); controls.add(heightField);
        controls.add(new JLabel("Density:"));              controls.add(densityField);
        controls.add(new JLabel("Delay (ms):"));           controls.add(delayField);
        controls.add(startButton);
        controls.add(stopButton);

        add(controls,  BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        // ── start ────────────────────────────────────────────────────────────
        startButton.addActionListener(e -> {
            stopSimulation();

            int width, height;
            double density;
            long delay;
            try {
                width   = Integer.parseInt(widthField.getText().trim());
                height  = Integer.parseInt(heightField.getText().trim());
                density = Double.parseDouble(densityField.getText().trim());
                delay   = Long.parseLong(delayField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "All fields must be valid numbers.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (width <= 0 || height <= 0) {
                JOptionPane.showMessageDialog(this, "Width and height must be positive.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (density < 0 || density > 1) {
                JOptionPane.showMessageDialog(this, "Density must be between 0 and 1.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (delay < 0) {
                JOptionPane.showMessageDialog(this, "Delay must be non-negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Set<Cell>  initial    = Generation.randomize(height, width, density);
            RuleEngine ruleEngine = new RuleEngine();

            simulationThread = new Thread(() -> {
                Set<Cell> cells = initial;
                while (!Thread.currentThread().isInterrupted()) {
                    boolean extinct = cells.isEmpty();
                    boolean stable  = !extinct && StabilityDetector.isStable(cells);
                    gamePanel.update(cells, stable, extinct);
                    if (stable || extinct) break;
                    cells = Generation.step(cells, ruleEngine);
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            simulationThread.setDaemon(true);
            simulationThread.start();

            startButton.setEnabled(false);
            stopButton.setEnabled(true);
        });

        // ── stop ─────────────────────────────────────────────────────────────
        stopButton.addActionListener(e -> {
            stopSimulation();
            gamePanel.clear();
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        });

        setSize(900, 750);
        setLocationRelativeTo(null);
    }

    private void stopSimulation() {
        if (simulationThread != null) {
            simulationThread.interrupt();
            simulationThread = null;
        }
    }
}
