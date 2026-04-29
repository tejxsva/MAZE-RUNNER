package com.mazerunner.ui;

import com.mazerunner.db.DatabaseHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Registration panel — lets new users create an account.
 * On success, navigates back to LoginScreen.
 */
public class RegisterScreen extends JPanel {

    private static final Color BG_COLOR     = new Color(28, 32, 46);
    private static final Color PANEL_COLOR  = new Color(40, 46, 64);
    private static final Color ACCENT_COLOR = new Color(70, 180, 120);
    private static final Color TEXT_COLOR   = new Color(220, 225, 235);
    private static final Color ERROR_COLOR  = new Color(220, 80, 80);
    private static final Color FIELD_BG     = new Color(55, 62, 85);

    private final JFrame frame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JLabel errorLabel;

    public RegisterScreen(JFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(400, 520));
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel();
        card.setBackground(PANEL_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 40, 36, 40));
        card.setMaximumSize(new Dimension(320, 460));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Join Maze Runner");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(150, 158, 175));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField  = styledField();
        passwordField  = styledPasswordField();
        confirmField   = styledPasswordField();

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerBtn = styledButton("Register", ACCENT_COLOR);
        JButton backBtn     = styledButton("Back to Login", new Color(60, 68, 90));

        registerBtn.addActionListener(e -> doRegister());
        backBtn.addActionListener(e -> goToLogin());
        confirmField.addActionListener(e -> doRegister());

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
        card.add(Box.createVerticalStrut(14));
        card.add(labelFor("Confirm Password"));
        card.add(Box.createVerticalStrut(4));
        card.add(confirmField);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(backBtn);

        add(card);
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }
        if (username.length() < 3) {
            errorLabel.setText("Username must be at least 3 characters.");
            return;
        }
        if (password.length() < 4) {
            errorLabel.setText("Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            confirmField.setText("");
            return;
        }

        boolean success = DatabaseHelper.getInstance().register(username, password);
        if (success) {
            JOptionPane.showMessageDialog(frame,
                    "Account created! Please log in.",
                    "Welcome, " + username + "!",
                    JOptionPane.INFORMATION_MESSAGE);
            goToLogin();
        } else {
            errorLabel.setText("Username already taken. Try another.");
            usernameField.selectAll();
        }
    }

    private void goToLogin() {
        LoginScreen loginScreen = new LoginScreen(frame);
        frame.setContentPane(loginScreen);
        frame.revalidate();
    }

    // -------------------------------------------------------------------------
    // Styling helpers
    // -------------------------------------------------------------------------

    private JTextField styledField() {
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

    private JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField();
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