package com.mazerunner.ui;

import com.mazerunner.db.DatabaseHelper;
import com.mazerunner.game.GameEngine;
import com.mazerunner.game.Level;
import com.mazerunner.game.Player;
import com.mazerunner.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * The main game panel.
 * - Renders the maze using GameEngine
 * - Handles arrow-key movement
 * - Shows level number, key count, restart button
 * - On level complete: saves progress, loads next level or shows win screen
 */
public class GameScreen extends JPanel implements GameEngine.GameListener {

    private static final int CELL_SIZE  = 40;
    private static final Color BG_COLOR = new Color(20, 24, 36);
    private static final Color HUD_BG   = new Color(28, 32, 46);
    private static final Color TEXT_COL = new Color(220, 225, 235);

    private final JFrame      frame;
    private final User        user;
    private final GameEngine  engine;

    // HUD labels (updated after each move)
    private JLabel levelLabel;
    private JLabel keysLabel;
    private JPanel mazePanel;

    public GameScreen(JFrame frame, User user) {
        this.frame  = frame;
        this.user   = user;
        this.engine = new GameEngine(this);

        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setFocusable(true);

        engine.loadLevel(user.getCurrentLevel());
        buildUI();
        bindKeys();
    }

    // -------------------------------------------------------------------------
    // UI construction
    // -------------------------------------------------------------------------

    private void buildUI() {
        // ── Top HUD ──
        JPanel hud = new JPanel(new BorderLayout());
        hud.setBackground(HUD_BG);
        hud.setBorder(new EmptyBorder(10, 16, 10, 16));

        levelLabel = new JLabel("Level " + engine.getLevel().getNumber());
        levelLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        levelLabel.setForeground(TEXT_COL);

        keysLabel = new JLabel("🗝  0");
        keysLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        keysLabel.setForeground(new Color(255, 200, 50));

        JButton restartBtn = hudButton("↺  Restart");
        restartBtn.addActionListener(e -> {
            engine.restartLevel();
            refreshMaze();
            updateHUD();
            requestFocusInWindow();
        });

        JButton homeBtn = hudButton("⌂  Home");
        homeBtn.addActionListener(e -> goHome());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(HUD_BG);
        right.add(keysLabel);
        right.add(restartBtn);
        right.add(homeBtn);

        hud.add(levelLabel, BorderLayout.WEST);
        hud.add(right, BorderLayout.EAST);

        // ── Maze panel (custom painted) ──
        mazePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                renderMaze((Graphics2D) g);
            }
        };
        mazePanel.setBackground(BG_COLOR);
        refreshMazePanelSize();

        add(hud,      BorderLayout.NORTH);
        add(mazePanel, BorderLayout.CENTER);
    }

    private void refreshMazePanelSize() {
        int cols  = engine.getLevel().getMaze().getCols();
        int rows  = engine.getLevel().getMaze().getRows();
        int w     = cols * CELL_SIZE;
        int h     = rows * CELL_SIZE;
        mazePanel.setPreferredSize(new Dimension(w, h));
    }

    // -------------------------------------------------------------------------
    // Rendering
    // -------------------------------------------------------------------------

    private void renderMaze(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw all cells
        engine.getLevel().getMaze().draw(g, 0, 0, CELL_SIZE);

        // Draw player on top
        Player p = engine.getPlayer();
        p.draw(g, p.getCol() * CELL_SIZE, p.getRow() * CELL_SIZE, CELL_SIZE);
    }

    // -------------------------------------------------------------------------
    // Keyboard input
    // -------------------------------------------------------------------------

    private void bindKeys() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP    -> engine.moveUp();
                    case KeyEvent.VK_DOWN  -> engine.moveDown();
                    case KeyEvent.VK_LEFT  -> engine.moveLeft();
                    case KeyEvent.VK_RIGHT -> engine.moveRight();
                    default -> { return; }
                }
                updateHUD();
                mazePanel.repaint();
            }
        });
    }

    // -------------------------------------------------------------------------
    // GameEngine.GameListener callbacks
    // -------------------------------------------------------------------------

    @Override
    public void onKeyCollected(int totalKeys) {
        keysLabel.setText("🗝  " + totalKeys);
    }

    @Override
    public void onDoorUnlocked() {
        mazePanel.repaint();
    }

    @Override
    public void onLevelComplete() {
        int nextLevel = engine.getLevel().nextLevelNumber();
        user.setCurrentLevel(nextLevel);
        DatabaseHelper.getInstance().saveProgress(user.getId(), nextLevel);

        showOverlay("Level Complete! 🎉", "Advancing to Level " + nextLevel + "…", () -> {
            engine.loadLevel(nextLevel);
            levelLabel.setText("Level " + nextLevel);
            keysLabel.setText("🗝  0");
            refreshMaze();
            requestFocusInWindow();
        });
    }

    @Override
    public void onGameFinished() {
        DatabaseHelper.getInstance().saveProgress(user.getId(), 1); // reset to level 1
        user.setCurrentLevel(1);

        showOverlay("You Win! 🏆", "You've completed all levels!", () -> goHome());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void updateHUD() {
        levelLabel.setText("Level " + engine.getLevel().getNumber());
        keysLabel.setText("🗝  " + engine.getPlayer().getKeys());
    }

    private void refreshMaze() {
        refreshMazePanelSize();
        mazePanel.revalidate();
        mazePanel.repaint();
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    private void goHome() {
        GameHomeScreen home = new GameHomeScreen(frame, user);
        frame.setContentPane(home);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
    }

    /** Shows a brief overlay dialog with a title + message, then runs a callback. */
    private void showOverlay(String title, String message, Runnable onClose) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
            onClose.run();
        });
    }

    private JButton hudButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(new Color(55, 62, 85));
        btn.setForeground(TEXT_COL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}