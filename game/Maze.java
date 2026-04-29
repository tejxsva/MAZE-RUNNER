package com.mazerunner.game;

import com.mazerunner.game.cell.*;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds the 2D grid of MazeCell objects for one level.
 * Parses a text file from classpath resources and builds the grid.
 */
public class Maze {

    private MazeCell[][] grid;
    private int rows;
    private int cols;
    private int playerStartRow;
    private int playerStartCol;

    /**
     * Loads a maze from a resource file, e.g. "/levels/level1.txt".
     * Each character in the file maps to a MazeCell subclass.
     */
    public void loadFromResource(String resourcePath) {
        List<String> lines = readLines(resourcePath);
        rows = lines.size();
        cols = lines.stream().mapToInt(String::length).max().orElse(0);
        grid = new MazeCell[rows][cols];

        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            for (int c = 0; c < cols; c++) {
                char ch = c < line.length() ? line.charAt(c) : '.';
                grid[r][c] = createCell(ch, r, c);
                if (ch == 'P') {
                    playerStartRow = r;
                    playerStartCol = c;
                }
            }
        }
    }

    private MazeCell createCell(char ch, int r, int c) {
        return switch (ch) {
            case '#' -> new WallCell(r, c);
            case 'E' -> new ExitCell(r, c);
            case 'K' -> new KeyCell(r, c);
            case 'D' -> new DoorCell(r, c);
            default  -> new PathCell(r, c); // '.', 'P', and anything else
        };
    }

    /** Draws the entire maze grid at the given pixel origin. */
    public void draw(Graphics2D g, int originX, int originY, int cellSize) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int px = originX + c * cellSize;
                int py = originY + r * cellSize;
                grid[r][c].draw(g, px, py, cellSize);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Cell accessors
    // -------------------------------------------------------------------------

    public MazeCell getCell(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return null;
        return grid[row][col];
    }

    public boolean isWalkable(int row, int col) {
        MazeCell cell = getCell(row, col);
        return cell != null && cell.isWalkable();
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public int getRows()           { return rows; }
    public int getCols()           { return cols; }
    public int getPlayerStartRow() { return playerStartRow; }
    public int getPlayerStartCol() { return playerStartCol; }

    // -------------------------------------------------------------------------
    // Resource loading
    // -------------------------------------------------------------------------

    private List<String> readLines(String resourcePath) {
        List<String> lines = new ArrayList<>();
        try (InputStream is = Maze.class.getResourceAsStream(resourcePath)) {
            if (is == null) throw new RuntimeException("Level resource not found: " + resourcePath);
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read level: " + resourcePath, e);
        }
        return lines;
    }
}