package com.mazerunner.game.cell;

import java.awt.*;

/** An open floor tile — the player can walk here freely. */
public class PathCell extends MazeCell {

    private static final Color FLOOR_COLOR  = new Color(230, 225, 210);
    private static final Color BORDER_COLOR = new Color(210, 205, 190);

    public PathCell(int row, int col) {
        super(row, col);
    }

    @Override
    public boolean isWalkable() { return true; }

    @Override
    public void draw(Graphics2D g, int x, int y, int size) {
        g.setColor(FLOOR_COLOR);
        g.fillRect(x, y, size, size);
        g.setColor(BORDER_COLOR);
        g.drawRect(x, y, size, size);
    }
}