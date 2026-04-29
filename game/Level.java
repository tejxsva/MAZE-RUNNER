package com.mazerunner.game;

/**
 * Holds metadata for a single level and owns its Maze.
 * Knows how to build the resource path from a level number.
 */
public class Level {

    private static final int MAX_LEVEL = 3; // increase as more .txt files are added

    private final int number;
    private final Maze maze;

    public Level(int number) {
        this.number = number;
        this.maze   = new Maze();
        maze.loadFromResource("/levels/level" + number + ".txt");
    }

    public int getNumber() { return number; }
    public Maze getMaze()  { return maze; }

    /** True if there is a next level available. */
    public boolean hasNext() { return number < MAX_LEVEL; }

    /** Returns the next level number (caller should check hasNext() first). */
    public int nextLevelNumber() { return number + 1; }

    public static int getMaxLevel() { return MAX_LEVEL; }
}