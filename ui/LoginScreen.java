package com.mazerunner.ui;

import com.mazerunner.db.DatabaseHelper;
import com.mazerunner.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login panel — first screen the user sees.
 * Swaps itself for GameHomeScreen on success, or shows RegisterScreen.
 */
public class LoginScreen extends JPanel {

    private static final Color BG_COLOR     = new Color(28, 32, 46);
    private static final Color PANEL_COLOR  = new Color(40, 46, 64);
    private static final Color ACCENT_COLOR = new Color(70, 130, 220);
    private static final Color TEXT_COLOR   = new Color(220, 225, 235);
    private static final Color ERROR_COLOR  = new Color(220, 80, 80);
    private static final Color FIELD_BG     = new Color(55, 62, 85);

    private final JFrame frame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginScreen(JFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(400, 480));
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel();
        card.setBackground(PANEL_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 40, 36, 40));
        card.setMaximumSize(new Dimension(320, 400));

        // Title
        JLabel title = new JLabel("🧩 Maze Runner");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(150, 158, 175));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields
        usernameField = styledField("Username");
        passwordField = new JPasswordField();
        stylePasswordField(passwordField, "Password");

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Buttons
        JButton loginBtn = styledButton("Login", ACCENT_COLOR);
        JButton registerBtn = styledButton("Create Account", new Color(60, 68, 90));

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> goToRegister());

        // Enter key on password field triggers login
        passwordField.addActionListener(e -> doLogin());

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(labelFor("Username"));
        card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(labelFor("Password"));
        card.add(Box.createVerticalStrut(4));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(registerBtn);

        add(card);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }

        User user = DatabaseHelper.getInstance().login(username, password);
        if (user == null) {
            errorLabel.setText("Invalid username or password.");
            passwordField.setText("");
        } else {
            errorLabel.setText(" ");
            GameHomeScreen homeScreen = new GameHomeScreen(frame, user);
            frame.setContentPane(homeScreen);
            frame.revalidate();
        }
    }

    private void goToRegister() {
        RegisterScreen registerScreen = new RegisterScreen(frame);
        frame.setContentPane(registerScreen);
        frame.revalidate();
    }

    // -------------------------------------------------------------------------
    // Styling helpers
    // -------------------------------------------------------------------------

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 110), 1),
                new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return f;
    }

    private void stylePasswordField(JPasswordField f, String placeholder) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT_COLOR);
        f.setCaretColor(TEXT_COLOR);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 110), 1),
                new EmptyBorder(8, 12, 8, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private JLabel labelFor(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(150, 158, 175));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
}