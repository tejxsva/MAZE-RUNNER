package com.mazerunner.game;

import java.awt.*;

/**
 * Represents the player's position in the maze and how many keys they carry.
 * Encapsulates all player state with private fields and getters/setters.
 */
public class Player {

    private static final Color PLAYER_COLOR  = new Color(70, 130, 220);
    private static final Color PLAYER_BORDER = new Color(30, 80, 160);

    private int row;
    private int col;
    private int keys;

    public Player(int startRow, int startCol) {
        this.row  = startRow;
        this.col  = startCol;
        this.keys = 0;
    }

    // Movement
    public void moveTo(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Key inventory
    public void addKey()    { keys++; }
    public boolean hasKey() { return keys > 0; }
    public void useKey()    { if (keys > 0) keys--; }

    // Getters
    public int getRow()  { return row; }
    public int getCol()  { return col; }
    public int getKeys() { return keys; }

    /**
     * Draws the player as a circle centred inside the given tile rectangle.
     */
    public void draw(Graphics2D g, int x, int y, int size) {
        int pad = size / 6;
        g.setColor(PLAYER_COLOR);
        g.fillOval(x + pad, y + pad, size - pad * 2, size - pad * 2);
        g.setColor(PLAYER_BORDER);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x + pad, y + pad, size - pad * 2, size - pad * 2);
        g.setStroke(new BasicStroke(1f));
    }
}