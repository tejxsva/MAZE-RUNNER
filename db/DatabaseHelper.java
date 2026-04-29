package com.mazerunner.db;

import com.mazerunner.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

/**
 * Singleton that owns the SQLite connection and all SQL operations.
 * The rest of the game never writes SQL — it calls methods here.
 */
public class DatabaseHelper {

    private static final String DB_URL = "jdbc:sqlite:mazerunner.db";
    private static DatabaseHelper instance;
    private Connection connection;

    private DatabaseHelper() {}

    public static DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    /** Creates tables if they don't exist yet. Called once at startup. */
    public void initialize() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to open database: " + e.getMessage(), e);
        }
    }

    private void createTables() throws SQLException {
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                    id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT    NOT NULL UNIQUE,
                    password TEXT    NOT NULL
                );
                """;

        String createProgress = """
                CREATE TABLE IF NOT EXISTS progress (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id       INTEGER NOT NULL UNIQUE,
                    current_level INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createProgress);
        }
    }

    // -------------------------------------------------------------------------
    // Auth
    // -------------------------------------------------------------------------

    /**
     * Registers a new user. Returns true on success, false if username taken.
     */
    public boolean register(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            ps.executeUpdate();

            // Create a progress row starting at level 1
            int userId = getGeneratedId(ps);
            createProgressRow(userId);
            return true;
        } catch (SQLException e) {
            // SQLITE_CONSTRAINT (19) = unique violation → username taken
            return false;
        }
    }

    /**
     * Attempts login. Returns a User object on success, null on failure.
     */
    public User login(String username, String password) {
        String sql = """
                SELECT u.id, u.username, COALESCE(p.current_level, 1) AS current_level
                FROM users u
                LEFT JOIN progress p ON p.user_id = u.id
                WHERE u.username = ? AND u.password = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getInt("current_level"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Progress
    // -------------------------------------------------------------------------

    /** Saves the player's current level to the database. */
    public void saveProgress(int userId, int level) {
        String sql = """
                INSERT INTO progress (user_id, current_level) VALUES (?, ?)
                ON CONFLICT(user_id) DO UPDATE SET current_level = excluded.current_level
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, level);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void createProgressRow(int userId) throws SQLException {
        String sql = "INSERT OR IGNORE INTO progress (user_id, current_level) VALUES (?, 1)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private int getGeneratedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /**
     * SHA-256 hash of a password string.
     * Uses only Java's built-in MessageDigest — no extra libraries.
     */
    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}