package com.mazerunner;

import com.mazerunner.db.DatabaseHelper;
import com.mazerunner.ui.LoginScreen;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Initialize database (creates tables if not present)
        DatabaseHelper.getInstance().initialize();

        // Launch UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Runner");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            LoginScreen loginScreen = new LoginScreen(frame);
            frame.setContentPane(loginScreen);
            frame.pack();
            frame.setLocationRelativeTo(null); // center on screen
            frame.setVisible(true);
        });
    }
}