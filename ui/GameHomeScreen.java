package com.mazerunner.ui;

import com.mazerunner.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Home screen shown after a successful login.
 * Displays the player's saved progress and lets them Play or Logout.
 */
public class GameHomeScreen extends JPanel {

    private static final Color BG_COLOR     = new Color(28, 32, 46);
    private static final Color PANEL_COLOR  = new Color(40, 46, 64);
    private static final Color ACCENT_COLOR = new Color(70, 130, 220);
    private static final Color TEXT_COLOR   = new Color(220, 225, 235);
    private static final Color MUTED_COLOR  = new Color(150, 158, 175);

    private final JFrame frame;
    private final User   user;

    public GameHomeScreen(JFrame frame, User user) {
        this.frame = frame;
        this.user  = user;
        setPreferredSize(new Dimension(400, 480));
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel();
        card.setBackground(PANEL_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 44, 40, 44));

        // Title & welcome
        JLabel title = new JLabel("🧩 Maze Runner");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome back, " + user.getUsername() + "!");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        welcome.setForeground(MUTED_COLOR);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Progress card
        JPanel progressCard = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        progressCard.setBackground(new Color(50, 58, 80));
        progressCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 110), 1),
                new EmptyBorder(10, 20, 10, 20)));
        progressCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel progressIcon = new JLabel("📍");
        progressIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        String levelText = user.getCurrentLevel() == 1
                ? "Start from Level 1"
                : "Resume from Level " + user.getCurrentLevel();
        JLabel progressLabel = new JLabel(levelText);
        progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        progressLabel.setForeground(new Color(120, 200, 150));

        progressCard.add(progressIcon);
        progressCard.add(progressLabel);

        // Controls hint
        JPanel hintsPanel = new JPanel();
        hintsPanel.setLayout(new BoxLayout(hintsPanel, BoxLayout.Y_AXIS));
        hintsPanel.setBackground(PANEL_COLOR);
        hintsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[][] hints = {
            {"⬆⬇⬅➡", "Arrow keys to move"},
            {"🗝", "Collect keys to open doors"},
            {"🚪", "Reach the green exit to advance"},
        };
        for (String[] hint : hints) {
            JLabel hintLabel = new JLabel(hint[0] + "  " + hint[1]);
            hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            hintLabel.setForeground(MUTED_COLOR);
            hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            hintsPanel.add(hintLabel);
            hintsPanel.add(Box.createVerticalStrut(3));
        }

        // Buttons
        JButton playBtn   = styledButton(
                user.getCurrentLevel() == 1 ? "▶  Play" : "▶  Resume Level " + user.getCurrentLevel(),
                ACCENT_COLOR);
        JButton logoutBtn = styledButton("Logout", new Color(60, 68, 90));

        playBtn.addActionListener(e -> startGame());
        logoutBtn.addActionListener(e -> logout());

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(welcome);
        card.add(Box.createVerticalStrut(24));
        card.add(progressCard);
        card.add(Box.createVerticalStrut(24));
        card.add(hintsPanel);
        card.add(Box.createVerticalStrut(30));
        card.add(playBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(logoutBtn);

        add(card);
    }

    private void startGame() {
        GameScreen gameScreen = new GameScreen(frame, user);
        frame.setContentPane(gameScreen);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        gameScreen.requestFocusInWindow();
    }

    private void logout() {
        LoginScreen loginScreen = new LoginScreen(frame);
        frame.setContentPane(loginScreen);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBackground(bg);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }
}