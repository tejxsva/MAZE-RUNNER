package com.mazerunner.game.cell;

import java.awt.*;

/**
 * Abstract base class for every tile in the maze grid.
 *
 * OOP concepts demonstrated:
 *   - Abstraction : callers treat all cells as MazeCell
 *   - Inheritance : concrete types extend this class
 *   - Polymorphism: draw() behaves differently per subclass
 */
public abstract class MazeCell {

    protected int row;
    protected int col;

    public MazeCell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Returns true if the player is allowed to walk onto this cell. */
    public abstract boolean isWalkable();

    /**
     * Draws this cell inside the given pixel rectangle.
     * Each subclass paints itself differently.
     */
    public abstract void draw(Graphics2D g, int x, int y, int size);

    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
}