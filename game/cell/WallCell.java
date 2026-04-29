package com.mazerunner.game.cell;

import java.awt.*;

/** A solid wall — the player cannot walk here. */
public class WallCell extends MazeCell {

    private static final Color WALL_COLOR  = new Color(45, 52, 70);
    private static final Color BORDER_COLOR = new Color(30, 35, 50);

    public WallCell(int row, int col) {
        super(row, col);
    }

    @Override
    public boolean isWalkable() { return false; }

    @Override
    public void draw(Graphics2D g, int x, int y, int size) {
        g.setColor(WALL_COLOR);
        g.fillRect(x, y, size, size);
        g.setColor(BORDER_COLOR);
        g.drawRect(x, y, size, size);
    }
}